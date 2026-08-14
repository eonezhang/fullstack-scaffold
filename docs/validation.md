# 校验指南

## 推荐流程

开发过程中运行快速测试：

```bash
./scripts/backend_test.sh
```

提交前运行完整后端校验：

```bash
./scripts/backend_validation.sh
```

推送前运行 CI 等价校验：

```bash
./scripts/ci_check.sh
```

涉及 Spring Boot 启动、依赖注入、数据库迁移、安全配置或 Auth/Gateway/CMS 共享基础设施的改动，还应运行：

```bash
./gradlew startupSmokeTest
```

## 直接任务

```bash
./gradlew clean check
./gradlew integrationTest
./gradlew spotlessCheck
./gradlew spotlessApply
./gradlew checkstyleMain checkstyleTest
./gradlew pmdMain pmdTest
./gradlew spotbugsMain spotbugsTest
./gradlew jacocoTestReport
```

脚本会从自身位置解析项目根目录，并使用 Gradle wrapper。E2E 校验不属于默认 Gradle `check`，需要在 `e2e/` 中单独执行 `npm test`。
