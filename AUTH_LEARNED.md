# Auth Server 与 API Gateway OAuth2/OIDC 配置经验

本文记录 `apps/auth-server` 与 `apps/api-gateway` 在 OAuth2/OIDC 集成中已经踩过的坑，以及后续修改时必须遵守的检查项，避免再次出现登录回调被重定向到 `/login?error` 的问题。

## 1. 回调失败不要只看 redirect URI

`/login/oauth2/code/{registrationId}` 是 API Gateway 的 OAuth2 Client 回调入口。回调进入后至少会经历以下步骤：

1. API Gateway 从 `GATEWAY_SESSION` 中读取之前保存的 `state`、`nonce`、PKCE `code_verifier`。
2. API Gateway 使用 authorization code 请求 Auth Server 的 `/oauth2/token`。
3. Auth Server 颁发 access token 和 ID token。
4. API Gateway 作为 OIDC Client 调用 Auth Server 的 `/userinfo`。
5. 任一步失败，Spring Security 都可能把浏览器重定向到 `/login?error`。

因此排查 `/login?error` 时，不能只检查 `redirect_uri`。必须确认 token 是否已签发，以及 `/userinfo` 是否可用。

## 2. API Gateway 与 Auth Server 的客户端配置必须成对维护

API Gateway 配置位置：

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          sas:
            provider: sas
            client-id: apigateway
            client-secret: apisecret
            authorization-grant-type: authorization_code
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
            scope:
              - openid
              - profile
        provider:
          sas:
            issuer-uri: http://localhost:9000
```

Auth Server 的 `RegisteredClient` 必须匹配：

- `clientId`: `apigateway`
- `clientSecret`: 与 Gateway 的 `client-secret` 匹配，且以 Spring Security 支持的 encoder 格式存储
- `clientAuthenticationMethod`: `client_secret_basic`
- `authorizationGrantType`: 至少包含 `authorization_code`
- `redirectUri`: `http://localhost:8080/login/oauth2/code/sas`
- `scope`: 至少包含 Gateway 请求的 `openid`、`profile`

如果本地数据库中已经存在 `apigateway`，启动初始化逻辑通常不会自动修复旧数据。改动 client 配置后，要同步检查数据库中的 `oauth2_registered_client`。

检查 SQL：

```bash
docker exec java-gradle-scaffold-postgres psql -U postgres -d auth_server \
  -c "select client_id, client_authentication_methods, authorization_grant_types, redirect_uris, scopes from oauth2_registered_client where client_id='apigateway';"
```

## 3. `state` 依赖 Gateway Session，不能复制回调 URL 单独测试

OAuth2 回调 URL 中的 `state` 必须和 Gateway session 中保存的授权请求一致。直接复制类似下面的 URL 到另一个浏览器、无痕窗口、curl，都会因为缺少原始 `GATEWAY_SESSION` 而失败：

```text
http://localhost:8080/login/oauth2/code/sas?code=...&state=...
```

正确的调试方式：

- 从 `http://localhost:8080/oauth2/authorization/sas` 开始完整流程。
- 保留同一个浏览器会话。
- 使用 curl 调试时必须用 cookie jar 保存并回传 cookie。

示例：

```bash
curl -c /tmp/gw-cookies.txt -b /tmp/gw-cookies.txt -i \
  http://localhost:8080/oauth2/authorization/sas
```

## 4. OIDC `/userinfo` 是登录成功链路的一部分

Gateway 请求了 `openid` scope 后，它不是只依赖 token endpoint。Spring Security OIDC login 还会加载 OIDC 用户信息，可能访问 `/userinfo`。

如果 Auth Server 已经签发了 access token 和 ID token，但 Gateway 仍然跳 `/login?error`，优先检查 `/userinfo`：

```bash
curl -i -H "Authorization: Bearer <access-token>" \
  http://localhost:9000/userinfo
```

本项目已出现过的真实问题：

- `JwtClaimsConfiguration` 将 `user_id` 作为 `Long` 写入 JWT claims。
- `JdbcOAuth2AuthorizationService` 会把 token claims 持久化到 `oauth2_authorization`。
- 自定义 `JsonMapper` 的 `BasicPolymorphicTypeValidator` 没有允许 `Long.class`。
- `/userinfo` 重新读取 JDBC authorization 时反序列化失败。
- Gateway 最终把 callback 重定向到 `/login?error`。

修复原则：

- 自定义写入 token claims 的类型，必须能被 OAuth authorization JDBC JSON mapper 反序列化。
- 如果 claims 中保存了非字符串类型，例如 `Long`、集合、自定义 principal，必须在 mapper 的 allow-list 或 mixin 中覆盖。
- 为 mapper 添加回归测试，至少覆盖 `metadata.token.claims` 中的自定义 claim。

## 5. Auth Server issuer 必须稳定一致

Auth Server 的 issuer 会出现在 discovery metadata、token `iss` claim、Gateway provider 校验中。

默认值：

```yaml
AUTH_SERVER_ISSUER: http://localhost:9000
OIDC_ISSUER_URI: http://localhost:9000
```

两边必须一致。常见错误：

- Auth Server 用容器内地址，Gateway 用宿主机地址。
- 浏览器访问 `localhost`，服务端配置成 `127.0.0.1` 或 Docker service name。
- 反向代理下没有正确配置 `forward-headers-strategy` 和外部 issuer。

检查：

```bash
curl -s http://localhost:9000/.well-known/openid-configuration
```

确认返回的 `issuer`、`authorization_endpoint`、`token_endpoint`、`jwks_uri` 都是 Gateway 能访问且与配置一致的地址。

## 6. Auth Server 应忽略 `/.well-known/**` 的浏览器工具探测

浏览器和开发者工具可能会自动请求 `/.well-known/**` 下的工具探测地址，例如 Chrome DevTools 相关探测。Auth Server 同时又会暴露 OIDC discovery endpoint：

```text
/.well-known/openid-configuration
```

如果没有明确处理 `/.well-known/**`，这些浏览器工具请求可能进入认证链路、触发登录重定向、污染日志，甚至让排查 OAuth2/OIDC 问题时误判为 discovery 或认证配置异常。

配置原则：

- Auth Server 对 `/.well-known/**` 应该明确 `permitAll` 或在合适位置 ignore，避免被表单登录和普通浏览器安全链路拦截。
- OIDC discovery endpoint 必须保持匿名可访问。
- 对不存在的 `/.well-known/**` 工具探测地址，应返回清晰的 404 或静默处理，不应跳转到 `/login`。
- 排查登录问题时，不要把浏览器自动发起的 `/.well-known/**` 请求和 OAuth2 主流程请求混在一起判断。

建议验证：

```bash
curl -i http://localhost:9000/.well-known/openid-configuration
curl -i http://localhost:9000/.well-known/appspecific/com.chrome.devtools.json
```

预期结果：

- `/.well-known/openid-configuration` 返回 200，并包含 `issuer`、`authorization_endpoint`、`token_endpoint`、`jwks_uri`。
- 浏览器工具探测地址不应返回 302 到 `/login`。

## 7. 变更后的最小验证清单

每次修改 Auth Server 或 API Gateway 的 OAuth2/OIDC 配置后，至少执行：

```bash
./gradlew :apps:auth-server:test --tests cn.tripcrm.authserver.infrastructure.security.AuthenticatedUserPrincipalJsonTest
./gradlew startupSmokeTest
```

人工联调时按顺序确认：

1. `GET /oauth2/authorization/sas` 返回 302 到 Auth Server。
2. Redirect URL 中包含 `state`、`nonce`、`code_challenge`。
3. 登录后 `oauth2_authorization` 中出现 authorization code、access token、ID token。
4. 使用 access token 调 `/userinfo` 返回 200。
5. Gateway callback 不再跳 `/login?error`。

## 8. 日志与数据排查建议

临时打开安全日志：

```bash
./gradlew :apps:auth-server:bootRun --args='--logging.level.org.springframework.security=TRACE'
./gradlew :apps:api-gateway:bootRun --args='--logging.level.org.springframework.security=TRACE|DEBUG'
```

检查最近是否已签发 token：

```bash
docker exec java-gradle-scaffold-postgres psql -U postgres -d auth_server \
  -c "select authorization_code_issued_at, access_token_issued_at, oidc_id_token_issued_at, access_token_scopes from oauth2_authorization order by authorization_code_issued_at desc nulls last limit 5;"
```

如果 token 已签发但 Gateway 仍失败，优先看 `/userinfo` 与 Gateway 日志；如果 token 没签发，优先看 client secret、redirect URI、PKCE、authorization code 是否过期或重复使用。
