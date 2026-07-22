# Scaffold User Guide

This repository is a Java 25 Gradle scaffold for plain Java applications,
shared libraries, and Spring Boot services. It uses Gradle Kotlin DSL,
convention plugins, layered tests, centralized dependency management, and
automated quality checks.

## Prerequisites

- JDK 25, or a locally installed JDK that Gradle can use through toolchains
- Docker Engine and Docker Compose for the PostgreSQL-backed `webapp`
- Git and a shell that can run Bash scripts

Check the Java and Gradle environment from the repository root:

```bash
./gradlew --version
```

On a fresh checkout, make the wrapper and helper scripts executable:

```bash
chmod +x gradlew scripts/*.sh
```

Always use `./gradlew`; the wrapper pins the Gradle version used by the
project.

## First Run

Run the fast test loop:

```bash
./scripts/backend_test.sh
```

Start PostgreSQL when working on the Spring Boot web application:

```bash
docker compose up -d postgres
docker compose ps
```

The default database connection is:

| Setting | Default |
| --- | --- |
| Database | `webapp` |
| User | `postgres` |
| Password | `postgres` |
| Host and port | `localhost:5432` |

Start the web application:

```bash
./gradlew :webapp:bootRun
```

It listens on `http://localhost:8080`. Flyway applies migrations from
`webapp/src/main/resources/db/migration` when the application starts.

The database settings can be overridden without editing source files:

```bash
DB_URL=jdbc:postgresql://localhost:5432/webapp \
DB_USERNAME=postgres \
DB_PASSWORD=postgres \
SERVER_PORT=8081 \
./gradlew :webapp:bootRun
```

Stop PostgreSQL when it is no longer needed:

```bash
docker compose down
```

Use `docker compose down -v` only when you intentionally want to delete the
local PostgreSQL volume and all local database data.

## Repository Layout

| Path | Purpose |
| --- | --- |
| `app/` | Minimal plain Java application used as a starting point |
| `webapp/` | Spring Boot HTTP application with JPA, Flyway, and modular domains |
| `common/common-core/` | Framework-light shared utilities, exceptions, JSON, and JPA support |
| `common/common-spring/` | Shared Spring web and domain-event integration |
| `platform/` | Shared dependency constraints and BOM-style platform |
| `build-logic/` | Reusable Gradle convention plugins; do not use `buildSrc` |
| `gradle/libs.versions.toml` | Dependency and plugin version catalog |
| `config/` | Checkstyle, PMD, and SpotBugs configuration |
| `scripts/` | Local test and validation entry points |
| `docs/` | Detailed build, testing, validation, release, and dependency guidance |

The root settings file includes the current modules. Add a new module there,
then give it a small module-level `build.gradle.kts` that applies the
appropriate convention plugins.

## Development Workflow

### Add application code

Use `app/` for a standalone JVM application. Its entry point is configured in
`app/build.gradle.kts`.

Use `webapp/` for HTTP, persistence, and Spring Boot work. Keep domain code
organized by feature or bounded context. The existing OMS example separates
domain, application, infrastructure, and UI packages under
`webapp/src/main/java/com/example/webapp/oms`.

### Add dependencies

1. Add the version to `gradle/libs.versions.toml`.
2. Add the dependency through a catalog alias in the relevant module.
3. Update dependency locks with:

   ```bash
   ./gradlew dependencies --write-locks
   ```

4. Update verification metadata when required:

   ```bash
   ./gradlew --write-verification-metadata sha256 help
   ```

Do not add repositories or hardcoded dependency versions to module build
files.

### Add database changes

Create the next Flyway migration in:

```text
webapp/src/main/resources/db/migration/V<number>__<description>.sql
```

Use an additive, reviewed migration for schema changes. Keep JPA mappings and
migrations aligned; the application uses `ddl-auto: validate` and does not
create or update the schema automatically.

## Tests And Validation

The scaffold has three test layers:

| Layer | Location | Command | Typical use |
| --- | --- | --- | --- |
| Unit | `src/test/java` | `./gradlew test` | Isolated business logic |
| Integration | `src/integrationTest/java` | `./gradlew integrationTest` | Application and module wiring |
| Functional | `src/functionalTest/java` | `./gradlew functionalTest` | End-to-end behavior and external runtime needs |

Use these validation levels:

```bash
# Fast feedback while editing
./scripts/backend_test.sh

# Full local backend validation before a commit
./scripts/backend_validation.sh

# CI-equivalent validation before pushing
./scripts/ci_check.sh
```

Useful focused tasks:

```bash
./gradlew spotlessApply       # Format Java and Gradle Kotlin DSL files
./gradlew spotlessCheck       # Verify formatting only
./gradlew startupSmokeTest    # Boot auth-server, api-gateway, and cms-server smoke tests
./gradlew jacocoTestReport    # Generate module coverage reports
./gradlew jacocoAllModulesReport
./gradlew validateScaffold
```

Use `./gradlew startupSmokeTest` after backend changes that could affect
Spring Boot startup, dependency wiring, database migrations, security
configuration, or shared infrastructure used by `apps/auth-server`,
`apps/api-gateway`, and `apps/cms-server`.

Reports are written below each module's `build/reports` and `build/test-results`
directories.

## Build And Run Artifacts

Build the project:

```bash
./gradlew clean build
```

Run the plain Java application:

```bash
./gradlew :app:run
```

Build container images through Jib:

```bash
./gradlew :app:jibDockerBuild
./gradlew :webapp:jibDockerBuild
```

The image name and base image are configured by each module and
`gradle.properties`. Image tags come from the root project version.

## Sample API Smoke Test

With PostgreSQL and `webapp` running, the scaffold exposes these sample
resources:

```text
/api/users
/api/roles
/api/permissions
/api/oms/orders
```

For example:

```bash
curl -i http://localhost:8080/api/users
curl -i http://localhost:8080/api/roles
curl -i http://localhost:8080/api/permissions
```

Consult the controllers and request/response records in `webapp` for the
current payload contracts.

## Versioning And Release

Inspect the current version:

```bash
./gradlew printVersion
```

Development versions use the `-SNAPSHOT` suffix. The versioning convention
also provides `bumpMajor`, `bumpMinor`, `bumpPatch`, and `releaseVersion`.

Normal CI validates the repository but does not publish or deploy artifacts.
Publishing is opt-in for library modules and should be performed through a
separate release workflow with credentials supplied by the environment.

## Troubleshooting

- **Wrapper is not executable:** run `chmod +x gradlew`.
- **Wrong Java version:** install JDK 25 and verify with `./gradlew --version`.
- **Database connection refused:** start PostgreSQL with `docker compose up -d postgres` and check `docker compose ps`.
- **Migration validation failure:** inspect the latest SQL migration and the corresponding JPA mappings; do not switch Hibernate to automatic schema creation.
- **Formatting or static-analysis failure:** run the failing task directly, fix the reported source, then rerun `./scripts/backend_validation.sh`.
- **Stale local build output:** run `./gradlew clean`.

## Further Reading

- [`README.md`](README.md) for the scaffold overview
- [`docs/build.md`](docs/build.md) for Gradle conventions and Docker configuration
- [`docs/testing.md`](docs/testing.md) for test-layer details
- [`docs/validation.md`](docs/validation.md) for CI and quality gates
- [`docs/dependency-governance.md`](docs/dependency-governance.md) for dependency updates and verification
- [`docs/release.md`](docs/release.md) for publishing and release workflows
