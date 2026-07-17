# Build Guide

## Required command style

Use the Gradle Wrapper:

```bash
./gradlew <task>
```

Do not use:

```bash
gradle <task>
```

## Check Gradle and Java

```bash
./gradlew --version
```

The scaffold is designed for Java 25 through Gradle Java Toolchains.

## Build composition

The root build is defined by:

```text
settings.gradle.kts
build.gradle.kts
gradle.properties
```

The root settings file owns:

- root project name
- plugin repositories
- dependency repositories
- included builds
- module inclusion
- repository governance

The root build file stays minimal.

Shared build behavior must not be placed in the root build file unless it is truly root-level behavior.

## Included build: build-logic

Shared Gradle logic lives in:

```text
build-logic/
```

The root settings file includes it with:

```kotlin
includeBuild("build-logic")
```

The `build-logic` project owns convention plugins.

Do not use `buildSrc`.

## Convention plugins

Convention plugins live in:

```text
build-logic/src/main/kotlin/
```

Support types for extensions, tasks, and command runners live in package
folders below:

```text
build-logic/src/main/kotlin/com/example/buildlogic/
```

Keep precompiled script plugins as the public Gradle plugin surface. Add
packaged Kotlin support code only when a convention needs a custom task,
extension, or helper that would make the script hard to maintain.

Current convention plugins:

```text
versioning-conventions.gradle.kts
java-ci-conventions.gradle.kts
git-hooks-conventions.gradle.kts
java-common-conventions.gradle.kts
java-application-conventions.gradle.kts
java-library-conventions.gradle.kts
java-testing-conventions.gradle.kts
java-quality-conventions.gradle.kts
java-publishing-conventions.gradle.kts
spring-boot-application-conventions.gradle.kts
docker-conventions.gradle.kts
flyway-application-conventions.gradle.kts
```

## Convention plugin responsibilities

| Plugin | Responsibility |
|---|---|
| `versioning-conventions` | Version printing and controlled version bumps against `gradle.properties` |
| `java-ci-conventions` | Root CI aggregation, dependency locking, JaCoCo aggregation, dependency reports |
| `git-hooks-conventions` | Shared Git hook installation for root quality and test checks |
| `java-common-conventions` | Java plugin, Java 25 toolchain, UTF-8 compilation, compiler warnings, reproducible archives |
| `java-application-conventions` | Plain Java application behavior |
| `java-library-conventions` | Java library behavior with `api` / `implementation` separation |
| `java-testing-conventions` | JUnit Platform, unit tests, integration tests, functional tests |
| `java-quality-conventions` | Checkstyle, PMD, SpotBugs, Spotless, JaCoCo |
| `java-publishing-conventions` | Optional Maven publishing |
| `spring-boot-application-conventions` | Optional Spring Boot application behavior |
| `docker-conventions` | Jib image defaults and image build aliases |
| `flyway-application-conventions` | Module-local Flyway tasks and migration defaults |

## Version catalog

Dependency and plugin versions live in:

```text
gradle/libs.versions.toml
```

Use catalog aliases instead of hardcoded versions.

Example:

```kotlin
dependencies {
    implementation(libs.slf4j.api)
    testImplementation(libs.junit.jupiter)
}
```

Do not write:

```kotlin
dependencies {
    implementation("org.slf4j:slf4j-api:2.0.18")
}
```

## Repository governance

Repositories are declared centrally in:

```text
settings.gradle.kts
```

The build uses:

```kotlin
repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
```

This means module-level repositories are not allowed.

Do not add this to a module:

```kotlin
repositories {
    mavenCentral()
}
```

## Module rules

### Application module

The default application module is:

```text
app
```

It applies:

```kotlin
plugins {
    id("java-application-conventions")
    id("java-testing-conventions")
    id("java-quality-conventions")
}
```

The application main class is configured by the module:

```kotlin
application {
    mainClass.set("com.example.app.Main")
}
```

Do not hardcode the main class inside the convention plugin.

### Library module

A future Java library module should apply:

```kotlin
plugins {
    id("java-library-conventions")
    id("java-testing-conventions")
    id("java-quality-conventions")
}
```

Use `api` only for dependencies that are part of the public contract.

Prefer `implementation` for internal dependencies.

### Spring Boot application module

Spring Boot is opt-in.

A Spring Boot module should apply:

```kotlin
plugins {
    id("spring-boot-application-conventions")
}
```

Do not apply Spring Boot globally.

Do not force all Java applications to become Spring Boot applications.

### Platform module

When the platform module is present, use it to manage shared dependency constraints for all modules.

Application and library modules should consume it with:

```kotlin
dependencies {
    implementation(platform(project(":platform")))
}
```

Shared dependency versions still belong in:

```text
gradle/libs.versions.toml
```

The platform module owns dependency constraints.

## Common build commands

List projects:

```bash
./gradlew projects
```

List tasks:

```bash
./gradlew tasks --all
```

Compile and test:

```bash
./gradlew clean test
```

Run full verification:

```bash
./gradlew clean check
```

Run the application:

```bash
./gradlew :app:run
```

## Build performance defaults

Configured in:

```text
gradle.properties
```

Expected defaults:

```properties
org.gradle.caching=true
org.gradle.configuration-cache=true
org.gradle.parallel=true
org.gradle.warning.mode=all
```

Do not add convention plugin logic that breaks configuration cache without a documented reason.

Avoid:

- resolving dependencies during configuration
- running external processes during configuration
- broad `afterEvaluate` usage
- eager task creation when `tasks.register` or `tasks.named` can be used
