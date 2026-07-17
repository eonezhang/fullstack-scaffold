# Java Gradle Scaffold

Production-grade Gradle scaffold for Java applications and future multi-module Java projects.

## What this scaffold provides

- Gradle Kotlin DSL only
- Gradle Wrapper based execution
- Java 25 toolchain support
- `build-logic` included build for convention plugins
- Small module `build.gradle.kts` files
- Centralized dependency versions through `gradle/libs.versions.toml`
- Centralized repositories in `settings.gradle.kts`
- Repository governance with `RepositoriesMode.FAIL_ON_PROJECT_REPOS`
- Java application convention
- Java library convention
- Optional Spring Boot application convention
- Unit, integration, and functional test layers
- Checkstyle, PMD, SpotBugs, Spotless, and JaCoCo quality gates
- Local validation scripts
- GitHub Actions CI workflow

## Project layout

```text
.
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml
│   └── verification-metadata.xml
├── build-logic/
│   ├── settings.gradle.kts
│   ├── build.gradle.kts
│   └── src/main/kotlin/
├── app/
│   ├── build.gradle.kts
│   └── src/
├── config/
│   ├── checkstyle/
│   ├── pmd/
│   └── spotbugs/
├── scripts/
│   ├── backend_test.sh
│   ├── backend_validation.sh
│   └── ci_check.sh
├── docs/
│   ├── build.md
│   ├── testing.md
│   ├── release.md
│   ├── validation.md
│   └── dependency-governance.md
└── .github/workflows/
    └── ci.yml
```

## Quick start

Make sure the Gradle Wrapper and validation scripts are executable:

```bash
chmod +x gradlew
chmod +x scripts/*.sh
```

Check the Gradle version and Java runtime:

```bash
./gradlew --version
```

Run fast developer tests:

```bash
./scripts/backend_test.sh
```

Run full backend validation:

```bash
./scripts/backend_validation.sh
```

Run the CI-equivalent validation command locally:

```bash
./scripts/ci_check.sh
```

Run the slower dependency security audit separately:

```bash
./gradlew ciSecurity --no-parallel --no-configuration-cache
```

## Common Gradle commands

Run unit tests:

```bash
./gradlew test
```

Run integration tests:

```bash
./gradlew integrationTest
```

Run functional tests:

```bash
./gradlew functionalTest
```

Run all default verification gates:

```bash
./gradlew clean check
```

Run formatting checks:

```bash
./gradlew spotlessCheck
```

Apply formatting fixes:

```bash
./gradlew spotlessApply
```

Generate JaCoCo reports:

```bash
./gradlew jacocoTestReport
```

Generate full coverage for all modules and all test layers:

```bash
./gradlew jacocoAllModulesReport
```

## Docker images

Default Docker base images live in `gradle.properties`:

```properties
docker.base-image.java=registry://eclipse-temurin:25-jre
docker.base-image.spring-boot=registry://eclipse-temurin:25-jre
docker.base-image.java-local-tar=tar://base-image.tar
docker.base-image.java-local-daemon=docker://java-base:dev
```

Supported base image source types:

- `registry://...` for public or private registries
- `docker://...` for a base image that already exists in the local Docker daemon
- `tar://...` for a base image tarball on disk
- no prefix also works and is treated by Jib as a registry image

Relative `tar://` paths are resolved from the repository root so one root
catalog entry can be reused by every module.

Each Docker-enabled module can override the catalog key, the exact base image
source, or the target image name in its own `build.gradle.kts`.

Example:

```kotlin
dockerImage {
    baseImageName.set("spring-boot")
    imageName.set("docker.io/cn.tripcrm/webapp")
}
```

If a module needs a one-off base image source that is not in `gradle.properties`:

```kotlin
dockerImage {
    baseImageSource.set("registry://registry.company.example/runtime/java:25")
    imageName.set("docker.io/cn.tripcrm/webapp")
}
```

Use a local tarball:

```kotlin
dockerImage {
    baseImageSource.set("tar://base-image.tar")
    imageName.set("docker.io/cn.tripcrm/webapp")
}
```

Use a local Docker daemon image:

```kotlin
dockerImage {
    baseImageSource.set("docker://webapp-base:dev")
    imageName.set("docker.io/cn.tripcrm/webapp")
}
```

Legacy compatibility:

```kotlin
dockerImage {
    baseImage.set("eclipse-temurin:25-jre-alpine")
}
```

`baseImageSource` wins over `baseImage`, and `baseImage` wins over
`baseImageName`.

Private registry authentication still uses Jib's standard mechanisms such as
Docker config files and credential helpers.

The final tag is always the root `version` from `gradle.properties`, so
`imageName.set("docker.io/cn.tripcrm/webapp")` produces
`docker.io/cn.tripcrm/webapp:<version>`.

Build images:

```bash
./gradlew :app:buildLocalImage
./gradlew :webapp:buildRemoteImage
```

---

- Docker base image catalog belongs in root `gradle.properties` under `docker.base-image.<name>`. Catalog values may be plain registry refs or full Jib source strings such as `registry://...`, `docker://...`, and `tar://...`.
- Docker-enabled modules here should override `dockerImage.baseImageName`, `dockerImage.baseImageSource`, `dockerImage.baseImage`, or `dockerImage.imageName` in `build.gradle.kts` when needed. Precedence is `baseImageSource > baseImage > baseImageName`.
- Relative `tar://` base image paths in this repo are resolved from the repository root so one shared catalog entry can be reused by every module.
- Docker image tag must come from root `version` in `gradle.properties`, not a hardcoded module tag.
- Docker convention examples:

```properties
# root gradle.properties
docker.base-image.java=registry://eclipse-temurin:25-jre
docker.base-image.spring-boot=registry://eclipse-temurin:25-jre
docker.base-image.java-local-tar=tar://base-image.tar
docker.base-image.java-local-daemon=docker://java-base:dev
```

```kotlin
// preferred: shared catalog entry + explicit target image name
dockerImage {
    baseImageName.set("spring-boot")
    imageName.set("docker.io/cn/tripcrm/webapp")
}
```

```kotlin
// one-off private registry base image
dockerImage {
    baseImageSource.set("registry://registry.company.example/runtime/java:25")
    imageName.set("docker.io/cn/tripcrm/app")
}
```

```kotlin
// one-off local tar base image
dockerImage {
    baseImageSource.set("tar://base-image.tar")
    imageName.set("docker.io/cn/tripcrm/app")
}
```

```kotlin
// one-off local Docker daemon base image
dockerImage {
    baseImageSource.set("docker://java-base:dev")
    imageName.set("docker.io/cn/tripcrm/app")
}
```

```kotlin
// legacy compatibility only; prefer baseImageSource or baseImageName
dockerImage {
    baseImage.set("eclipse-temurin:25-jre-alpine")
}
```

- Docker convention anti-patterns: do not hardcode shared base images in module scripts; do not write `imageName.set("docker.io/cn/tripcrm/app:0.1.1-SNAPSHOT")`; do not use module-local relative `tar://` assumptions.

## Application module

The default application module is:

```text
app
```

The default entry point is configured in:

```text
app/build.gradle.kts
```

Current application main class:

```text
com.example.app.Main
```

Run the application:

```bash
./gradlew :app:run
```

## Webapp module

The Spring Boot web application module is:

```text
webapp
```

Start required external resources:

```bash
docker-compose up -d
```

Configure Flyway for the module in `webapp/build.gradle.kts`:

```kotlin
flywayApplication {
    dbName.set("webapp")
    migrationDirectory.set(layout.projectDirectory.dir("src/main/resources/db/migration"))
}
```

The extension also supports overriding `dbUrl`, `dbUsername`, and `dbPassword`
when a module needs non-default connection settings.

Run Flyway migrations for `webapp`:

```bash
./gradlew :webapp:flywayMigrate
```

Inspect migration status:

```bash
./gradlew :webapp:flywayInfo
```

Default Flyway and application DB settings:

```text
DB_URL=jdbc:postgresql://localhost:5432/webapp
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

Run the web application:

```bash
./gradlew :webapp:bootRun
```

## Add Flyway To New Module

Copy this into a new Spring Boot module:

```kotlin
plugins {
    id("spring-boot-application-conventions")
    id("flyway-application-conventions")
}

flywayApplication {
    dbName.set("new-module")
    migrationDirectory.set(layout.projectDirectory.dir("src/main/resources/db/migration"))
}
```

If the module uses a non-default database endpoint, override `dbUrl`, `dbUsername`, and `dbPassword` in the same `flywayApplication` block.

Flyway tasks:

```text
flywayMigrate
flywayValidate
flywayInfo
flywayRepair
```

## Build rules

- Use Kotlin DSL only.
- Do not add `build.gradle` or `settings.gradle` Groovy DSL files.
- Do not use `buildSrc`.
- Put shared Gradle behavior in `build-logic`.
- Keep module build files small.
- Do not declare repositories in modules.
- Do not hardcode dependency versions in module build files.
- Add dependency versions to `gradle/libs.versions.toml`.
- Add shared dependency constraints to the platform module when the platform module is present.
- Use the Gradle Wrapper for all local and CI commands.

## Documentation

Read the operational docs:

```text
docs/build.md
docs/testing.md
docs/validation.md
docs/release.md
docs/dependency-governance.md
CONTRIBUTING.md
```

## How to use platform modules to align dependency versions

```
dependencies {
    // for an application module, use implementation instead of api
    // internal-only libraries should use implementation instead of api
    implementation(platform(project(":platform")))

    // for a libary module, use api instead of implementation
    // Test-support modules should use testImplementation instead of api
    api(platform(project(":platform")))

}
```

## Dependency governance

```
./gradlew dependencies --write-locks
./gradlew --write-verification-metadata sha256 help
```

## Gradle Tips

stop daemon: `./gradlew --stop`
Regenerate the metadata for the dependencies your build actually resolves: `./gradlew --write-verification-metadata sha256 clean check`

Generate source metadata: `.\gradlew -I resolve-sources.init.gradle.kts --write-verification-metadata sha256 help`

Generate gradle src metadata: `.\gradlew -I resolve-gradle-distribution.init.gradle.kts --write-verification-metadata sha256 help`

## CI/CD pipeline tasks

Use two CI/CD task types:

- Regular PR/main gate: `./gradlew clean ciCheck`
- Dependency security audit: `./gradlew ciSecurity --no-parallel --no-configuration-cache`

`ciCheck` is the fast, repeatable gate for pull requests and main-branch validation. It runs `ciTest`, `ciQuality`, and scaffold validation. The root `check` task also depends on `ciCheck`, so `./gradlew clean check` remains a valid local equivalent.

`ciSecurity` is intentionally separate because dependency update reporting and OWASP Dependency Check are slower and are not compatible with this repo's default parallel/configuration-cache settings. Run it in a separate CI job, usually on a schedule or before releases, and avoid sharing the OWASP Dependency Check database between concurrent jobs.

OWASP Dependency Check reads the NVD API key from the Gradle property `nvdApiKey`. For CI, expose it as a secret environment variable named `ORG_GRADLE_PROJECT_nvdApiKey` so Gradle provides the same property without committing the key.

Formatting commands:

- `./gradlew spotlessCheck` checks formatting.
- `./gradlew spotlessApply` fixes formatting.
- udpate lockfile by

```
  ./gradlew \
    :app:dependencies \
    :common:common-core:dependencies \
    :common:common-spring:dependencies \
    :webapp:dependencies \
    --write-locks
```

OR

```build.gradle.kts(root)
val dependencyReportProjects =
    listOf(
        ":app",
        ":common:common-core",
        ":common:common-spring",
        ":webapp",
    )

tasks.named("dependencies") {
    dependsOn(dependencyReportProjects.map { "$it:dependencies" })
}
```

then run `  ./gradlew dependencies --write-locks`
