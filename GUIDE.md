# 开发指南

## 前置条件

- JDK 25（或 Gradle 可用的 Java toolchain）
- Docker Engine 与 Docker Compose
- Bash、Git；运行 E2E 还需要 Node.js 和 npm

始终使用仓库提供的 `./gradlew` wrapper。

## 首次启动

```bash
docker compose up -d postgres redis
./gradlew :apps:auth-server:bootRun
./gradlew :apps:cms-server:bootRun
./gradlew :apps:api-gateway:bootRun
```

服务端口分别为 9000、9001 和 8080。网关入口为 `http://localhost:8080`。

## 模块职责

| 路径 | 用途 |
| --- | --- |
| `apps/auth-server` | 用户注册、登录、OAuth2 授权和组织成员权限 |
| `apps/api-gateway` | 网关路由、登录会话、Token Relay 和安全策略 |
| `apps/cms-server` | 组织生命周期、邀请和成员投影 |
| `apps/cms-shared` | 跨服务领域事件/集成消息 |
| `common/` | 通用核心与 Spring 支持 |
| `e2e/` | Cucumber + Playwright 端到端场景 |

CMS 领域代码按 `domain`、`application`、`infrastructure`、`ui` 分层。数据库迁移位于 `apps/cms-server/src/main/resources/db/migration`；Auth 服务的迁移位于其对应资源目录。

## 依赖与数据库变更

依赖版本统一维护在 `gradle/libs.versions.toml`，模块不得自行声明仓库或硬编码版本。数据库变更使用 Flyway，创建下一个 `V<number>__description.sql` 迁移，并保持 JPA 映射与数据库结构一致。

## 常用命令

```bash
./gradlew test
./gradlew integrationTest
./gradlew clean check
./gradlew spotlessApply
./gradlew startupSmokeTest
```

后端脚本和测试层说明分别见 `docs/validation.md` 与 `docs/testing.md`。停止本地依赖：

```bash
docker compose down
```

使用 `docker compose down -v` 会删除本地 PostgreSQL 数据卷，请谨慎执行。
