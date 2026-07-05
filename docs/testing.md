# Testing Guide

## Test layers

The scaffold has three test layers.

| Layer | Source set | Task | Default lifecycle |
|---|---|---|---|
| Unit tests | `src/test/java` | `test` | Included in `check` |
| Integration tests | `src/integrationTest/java` | `integrationTest` | Included in `check` |
| Functional tests | `src/functionalTest/java` | `functionalTest` | Not included in `check` by default |

## Unit tests

Unit tests live under:

```text
app/src/test/java
```

Run unit tests:

```bash
./gradlew test
```

The fast developer validation script also runs unit tests:

```bash
./scripts/backend_test.sh
```

Use unit tests for:

- pure Java logic
- deterministic behavior
- small class-level checks
- no external services
- no network
- no Docker
- no database dependency

Current sample unit test:

```text
app/src/test/java/com/example/app/MainTest.java
```

## Integration tests

Integration tests live under:

```text
app/src/integrationTest/java
```

Run integration tests:

```bash
./gradlew integrationTest
```

Run unit and integration tests through full validation:

```bash
./gradlew clean check
```

Integration tests are wired into the `check` lifecycle.

Use integration tests for:

- module-level behavior
- application-level wiring
- internal component integration
- future database or service integration after test infrastructure is added

Current rule:

- no Docker required
- no Testcontainers required
- no external database required
- no external services required

Current sample integration test:

```text
app/src/integrationTest/java/com/example/app/MainIntegrationTest.java
```

## Functional tests

Functional tests live under:

```text
app/src/functionalTest/java
```

Run functional tests:

```bash
./gradlew functionalTest
```

Functional tests are currently executable placeholders.

They are not part of the default `check` lifecycle because real functional tests often need:

- a running application
- browser automation
- Docker
- external services
- environment configuration

Current sample functional test:

```text
app/src/functionalTest/java/com/example/app/MainFunctionalTest.java
```

## Test framework

The scaffold uses:

- JUnit Jupiter
- AssertJ
- Mockito JUnit Jupiter

Dependencies are configured by:

```text
java-testing-conventions.gradle.kts
```

Versions are declared in:

```text
gradle/libs.versions.toml
```

## Test logging

The testing convention configures test logging for:

- passed tests
- failed tests
- skipped tests
- full exception output
- causes
- stack traces

## Reports

Test reports are generated under each module:

```text
app/build/reports/tests/
app/build/test-results/
```

JaCoCo reports are generated under:

```text
app/build/reports/jacoco/
```

Generate coverage report:

```bash
./gradlew jacocoTestReport
```

## Adding a new unit test

Create a test under:

```text
<module>/src/test/java
```

Run:

```bash
./gradlew test
```

Then run:

```bash
./scripts/backend_validation.sh
```

## Adding a new integration test

Create a test under:

```text
<module>/src/integrationTest/java
```

Run:

```bash
./gradlew integrationTest
```

Then run:

```bash
./gradlew clean check
```

## Adding a new functional test

Create a test under:

```text
<module>/src/functionalTest/java
```

Run:

```bash
./gradlew functionalTest
```

Do not add functional tests to `check` until the runtime requirements are stable and documented.

## Optional ArchUnit usage

ArchUnit is available through the version catalog.

Use it when architecture boundaries exist.

Recommended location for architecture tests:

```text
src/test/java
```

or:

```text
src/integrationTest/java
```

Choose `src/test/java` if the rule is fast.

Choose `src/integrationTest/java` if the rule scans many classes or becomes slow.
