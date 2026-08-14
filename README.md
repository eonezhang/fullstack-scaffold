# TripCRM Headless CMS Platform

TripCRM 是一个基于 Java 25、Spring Boot 和 Gradle 的无头 CMS 后端平台。当前代码重点覆盖多组织（multi-tenant）基础能力：用户注册与登录、组织申请审批、组织成员角色以及邀请加入流程。内容模型、文章编辑和媒体管理尚未在当前仓库实现。

## 服务组成

| 模块 | 职责 | 默认端口 |
| --- | --- | --- |
| `apps/api-gateway` | 对外统一入口、OAuth2/OIDC 登录、Redis WebSession、CSRF 和服务路由 | 8080 |
| `apps/auth-server` | 用户注册、密码认证、OAuth2 授权服务器、系统管理员和组织成员权限 | 9000 |
| `apps/cms-server` | 组织申请/审批、邀请、成员投影和 CMS 领域业务 | 9001 |
| `apps/cms-shared` | 跨服务共享的领域事件和集成消息模型 | - |

共享模块位于 `common/`，依赖约束位于 `platform/`，Gradle 约定插件位于 `build-logic/`。

## 核心业务流程

1. 用户通过 `/users/register` 注册账号。
2. 用户提交组织申请，系统管理员审批或驳回。
3. 审批通过后，CMS 通过 Redis Streams 和 Outbox/Inbox 机制请求 Auth 服务创建组织管理员成员关系。
4. 组织管理员创建邀请，被邀请用户通过一次性、限时 token 接受邀请并获得 `ADMIN` 或 `MEMBER` 角色。

网关将注册请求转发到 Auth 服务，将 `/organizations/**` 和 `/organization-invitations/**` 转发到 CMS 服务。各服务提供 `/health` 健康检查；网关另提供 `/tool` 工具页面。

## 技术栈

- Java 25、Gradle Kotlin DSL、Spring Boot
- Spring Security、OAuth2/OIDC、Spring Session Redis
- PostgreSQL、Spring Data JPA、Flyway
- Redis Streams，用于跨服务命令/结果消息
- DDD 分层和模块化边界
- JUnit、AssertJ、Mockito、Cucumber + Playwright E2E
- Checkstyle、PMD、SpotBugs、Spotless、JaCoCo

## 本地运行

前置条件：JDK 25（或可用的 Gradle toolchain）、Docker、Docker Compose。

启动 PostgreSQL 和 Redis：

```bash
docker compose up -d postgres redis
```

启动三个服务（分别执行）：

```bash
./gradlew :apps:auth-server:bootRun
./gradlew :apps:cms-server:bootRun
./gradlew :apps:api-gateway:bootRun
```

默认访问地址：`http://localhost:8080`（网关）、`http://localhost:9000`（Auth）、`http://localhost:9001`（CMS）。数据库和 Redis 连接可通过各服务 `application.yaml` 中的环境变量覆盖。

## 测试与校验

```bash
./scripts/backend_test.sh       # 快速单元测试
./scripts/backend_validation.sh # 完整后端校验
./scripts/ci_check.sh           # CI 等价校验
./gradlew startupSmokeTest      # 三个 Spring Boot 服务启动冒烟测试
```

端到端测试位于 `e2e/`，使用 Cucumber、Playwright 和 TypeScript：

```bash
cd e2e
npm install
npx playwright install
npm test
```

完整测试说明见 [`docs/testing.md`](docs/testing.md)，校验说明见 [`docs/validation.md`](docs/validation.md)，开发指南见 [`GUIDE.md`](GUIDE.md)。

## 项目结构

```text
apps/
  api-gateway/       # 对外网关
  auth-server/       # 认证、用户和成员权限
  cms-server/       # 组织与邀请领域
  cms-shared/        # 共享事件/消息
common/              # 通用 Java/Spring 支持
platform/            # 依赖约束
build-logic/         # Gradle 约定插件
config/              # Checkstyle/PMD/SpotBugs 配置
docker/              # PostgreSQL 初始化脚本
e2e/                 # Cucumber + Playwright 测试
```
