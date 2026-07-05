# Validation Guide

## Validation scripts

The scaffold provides three validation scripts:

```text
scripts/backend_test.sh
scripts/backend_validation.sh
scripts/ci_check.sh
```

Make them executable:

```bash
chmod +x scripts/*.sh
```

All scripts:

- resolve the project root from the script location
- use `./gradlew`
- fail immediately when Gradle fails
- print clear section headers
- are suitable for local validation, CI, Codex, and cc-sdd gates

## Fast developer validation

Run:

```bash
./scripts/backend_test.sh
```

This executes:

```bash
./gradlew test
```

Use this command while actively editing Java code or tests.

Expected scope:

- compile test sources
- run unit tests
- provide fast feedback

It does not run the full quality gate.

## Full backend validation

Run:

```bash
./scripts/backend_validation.sh
```

This executes:

```bash
./gradlew clean check integrationTest
```

Use this before pushing.

Expected scope:

- clean build outputs
- compile main sources
- compile test sources
- run unit tests
- run integration tests
- run Checkstyle
- run PMD
- run SpotBugs
- run Spotless check
- generate JaCoCo reports

## CI-equivalent validation

Run:

```bash
./scripts/ci_check.sh
```

This executes:

```bash
./gradlew clean check
```

Use this to reproduce CI locally.

This should match the GitHub Actions validation path.

## Recommended local workflow

During development:

```bash
./scripts/backend_test.sh
```

Before commit:

```bash
./scripts/backend_validation.sh
```

Before push or pull request:

```bash
./scripts/ci_check.sh
```

## Direct Gradle validation commands

Run unit tests:

```bash
./gradlew clean test
```

Run full verification:

```bash
./gradlew clean check
```

Run integration tests directly:

```bash
./gradlew integrationTest
```

Run functional tests directly:

```bash
./gradlew functionalTest
```

## Quality validation commands

Run formatting check:

```bash
./gradlew spotlessCheck
```

Apply formatting:

```bash
./gradlew spotlessApply
```

Run Checkstyle:

```bash
./gradlew checkstyleMain checkstyleTest
```

Run PMD:

```bash
./gradlew pmdMain pmdTest
```

Run SpotBugs:

```bash
./gradlew spotbugsMain spotbugsTest
```

Generate JaCoCo report:

```bash
./gradlew jacocoTestReport
```

Generate aggregate JaCoCo coverage for all modules and all test layers:

```bash
./gradlew jacocoAllModulesReport
```

## CI workflow

CI workflow file:

```text
.github/workflows/ci.yml
```

CI runs:

```bash
./scripts/ci_check.sh
```

CI uploads test and quality reports only when failure occurs.

CI does not publish artifacts.

CI does not deploy applications.

## Validation failure handling

When a validation command fails:

1. Read the first failing task.
2. Fix the smallest responsible defect.
3. Do not disable the failing gate.
4. Re-run the failing command.
5. Re-run:

   ```bash
   ./scripts/backend_validation.sh
   ```

6. Re-run:

   ```bash
   ./scripts/ci_check.sh
   ```

## AI / Codex / cc-sdd gate usage

Use these commands as implementation gates:

Fast task-level check:

```bash
./scripts/backend_test.sh
```

Full task-group check:

```bash
./scripts/backend_validation.sh
```

Final implementation check:

```bash
./scripts/ci_check.sh
```

A task should not be considered complete if its required validation command fails.

Do not mark a task as done by skipping or weakening validation.
