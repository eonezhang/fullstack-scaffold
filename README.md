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
