# 测试指南

## 后端测试层

| 类型 | 位置 | 命令 | 用途 |
| --- | --- | --- | --- |
| 单元测试 | 各模块 `src/test/java` | `./gradlew test` | 领域逻辑和服务级隔离测试 |
| 集成测试 | 各模块 `src/integrationTest/java` | `./gradlew integrationTest` | Spring 启动、数据库和模块 wiring |
| 启动冒烟 | 根项目任务 | `./gradlew startupSmokeTest` | 验证 Auth、Gateway、CMS 可启动 |
| E2E | `e2e/features` | `cd e2e && npm test` | Cucumber + Playwright 验证完整 HTTP 流程 |

当前 E2E 场景覆盖用户注册、组织申请/审批/驳回以及组织邀请和接受。运行 E2E 前需启动 PostgreSQL、Redis 和三个服务，并参考 `e2e/.env.example` 配置认证信息。

## 测试约定

后端使用 JUnit Jupiter、AssertJ 和 Mockito；集成测试可以使用 Testcontainers PostgreSQL。测试报告位于对应模块的 `build/reports/tests` 和 `build/test-results`，JaCoCo 报告位于 `build/reports/jacoco`。

新增测试应放在受测模块中，遵循现有包结构和领域边界。涉及 Spring Boot 配置、数据库迁移、安全配置或共享消息基础设施的改动，必须补跑 `startupSmokeTest`。
