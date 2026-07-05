# Contributing

## Before making changes

Use the Gradle Wrapper only:

```bash
./gradlew --version
```

Do not use a globally installed `gradle` command.

## Local validation before push

Before pushing changes, run:

```bash
./scripts/backend_validation.sh
```

This runs:

```bash
./gradlew clean check integrationTest
```

For a CI-equivalent check, run:

```bash
./scripts/ci_check.sh
```

This runs:

```bash
./gradlew clean check
```

## Fast validation during development

Use this while iterating:

```bash
./scripts/backend_test.sh
```

This runs:

```bash
./gradlew test
```

## Required checks before opening a pull request

Run these commands locally:

```bash
./scripts/backend_test.sh
./scripts/backend_validation.sh
./scripts/ci_check.sh
```

The pull request is not ready if any command fails.

## Build file rules

Use Gradle Kotlin DSL only.

Allowed:

```text
settings.gradle.kts
build.gradle.kts
*.gradle.kts
```

Not allowed:

```text
settings.gradle
build.gradle
*.gradle
```

Do not create `buildSrc`.

Use:

```text
build-logic/
```

for shared Gradle convention plugins.

## Dependency rules

Do not hardcode dependency versions in module build files.

Allowed:

```kotlin
dependencies {
    implementation(libs.slf4j.api)
    testImplementation(libs.junit.jupiter)
}
```

Not allowed:

```kotlin
dependencies {
    implementation("org.slf4j:slf4j-api:2.0.18")
}
```

Version updates must be made in:

```text
gradle/libs.versions.toml
```

When the platform module is present, shared dependency constraints must be updated there as well.

## Repository rules

Repositories are centralized in:

```text
settings.gradle.kts
```

Do not add repositories inside:

```text
app/build.gradle.kts
platform/build.gradle.kts
future-module/build.gradle.kts
```

The build is configured to fail when subprojects declare repositories.

## Quality gate rules

Do not bypass quality gates to make a build pass.

Fix the source issue or update the rule intentionally.

Quality configuration lives under:

```text
config/checkstyle/
config/pmd/
config/spotbugs/
```

Formatting should be fixed with:

```bash
./gradlew spotlessApply
```

Then validate again:

```bash
./scripts/backend_validation.sh
```

## Test rules

Use the correct test layer:

| Test type | Source set | Command |
|---|---|---|
| Unit test | `src/test/java` | `./gradlew test` |
| Integration test | `src/integrationTest/java` | `./gradlew integrationTest` |
| Functional test | `src/functionalTest/java` | `./gradlew functionalTest` |

Integration tests must not require external services unless the test setup is explicitly added and documented.

Functional tests are currently executable placeholders and are not part of the default `check` lifecycle.

## CI failure handling

When CI fails:

1. Reproduce locally with:

   ```bash
   ./scripts/ci_check.sh
   ```

2. Fix the smallest responsible defect.
3. Run:

   ```bash
   ./scripts/backend_validation.sh
   ./scripts/ci_check.sh
   ```

4. Push only after local validation passes.

## Release and publishing changes

Do not add publishing to the CI workflow.

Release and publishing workflows must remain separate from regular CI.

See:

```text
docs/release.md
```
