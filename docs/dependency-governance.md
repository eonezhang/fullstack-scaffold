# Dependency Governance

## Purpose

This project uses dependency governance to make dependency usage explicit, reviewable, and reproducible.

The scaffold uses these mechanisms:

- Central repositories in `settings.gradle.kts`
- Version catalog in `gradle/libs.versions.toml`
- Dependency verification metadata in `gradle/verification-metadata.xml`
- Dependency locking through Gradle lock files
- No dynamic dependency versions
- No repositories inside subprojects

## Repository policy

Repositories are declared centrally in:

```text
settings.gradle.kts
```

Subprojects must not declare repositories.

This project should use:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        mavenCentral()
    }
}
```

Do not add this to module build files:

```kotlin
repositories {
    mavenCentral()
}
```

## Version catalog policy

Dependency and plugin versions belong in:

```text
gradle/libs.versions.toml
```

Use aliases from the version catalog.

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
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.0")
}
```

## Dynamic versions are not allowed

Do not use:

```text
+
latest.release
latest.integration
```

Examples of disallowed dependencies:

```kotlin
dependencies {
    implementation("org.slf4j:slf4j-api:+")
    implementation("com.example:library:latest.release")
}
```

Use fixed versions in `gradle/libs.versions.toml`.

## Dependency verification

Dependency verification protects the build from unexpected dependency artifact changes.

Verification metadata file:

```text
gradle/verification-metadata.xml
```

The scaffold may start with a placeholder verification metadata file.

The placeholder does not verify dependencies.

Real verification starts only after Gradle generates actual checksums.

## Generate dependency verification metadata

Run:

```bash
./gradlew --write-verification-metadata sha256 help
```

This command resolves dependencies and writes SHA-256 verification metadata to:

```text
gradle/verification-metadata.xml
```

After running the command:

1. Open `gradle/verification-metadata.xml`.
2. Review added components and checksums.
3. Confirm that all resolved dependencies are expected.
4. Commit the metadata file.

## Update dependency verification metadata

Run this when:

- adding a new dependency
- upgrading a dependency version
- upgrading a Gradle plugin version
- changing repositories
- changing dependency constraints

Command:

```bash
./gradlew --write-verification-metadata sha256 help
```

Then validate:

```bash
./gradlew clean check
```

## Dependency verification failure handling

If dependency verification fails:

1. Do not disable verification to make the build pass.
2. Identify the dependency or artifact that failed.
3. Confirm that the dependency is expected.
4. Confirm that the repository source is expected.
5. Regenerate verification metadata only after review:

   ```bash
   ./gradlew --write-verification-metadata sha256 help
   ```

6. Review the diff in:

   ```text
   gradle/verification-metadata.xml
   ```

7. Run:

   ```bash
   ./gradlew clean check
   ```

## Dependency locking

Dependency locking makes resolved dependency versions reproducible.

Lock files should be committed.

Use dependency locking when:

- dependencies are added
- dependency versions are upgraded
- transitive dependencies change
- Gradle plugin versions change
- dependency constraints change

## Generate or update dependency locks

Run:

```bash
./gradlew dependencies --write-locks
```

After running the command:

1. Review generated or updated lock files.
2. Confirm that changed versions are expected.
3. Commit the lock files.

## Dependency locking workflow

When adding or upgrading a dependency:

1. Update:

   ```text
   gradle/libs.versions.toml
   ```

2. Update platform constraints if the project has a `platform` module.

3. Generate or update lock files:

   ```bash
   ./gradlew dependencies --write-locks
   ```

4. Generate or update verification metadata:

   ```bash
   ./gradlew --write-verification-metadata sha256 help
   ```

5. Run full validation:

   ```bash
   ./scripts/backend_validation.sh
   ```

6. Run CI-equivalent validation:

   ```bash
   ./scripts/ci_check.sh
   ```

7. Review all dependency-related diffs before committing.

## Platform module policy

When the `platform` module is present, it owns shared dependency constraints.

Application and library modules should consume the platform.

Example:

```kotlin
dependencies {
    implementation(platform(project(":platform")))
}
```

The version catalog still owns dependency versions.

The platform module owns alignment and constraints.

## Review checklist for dependency changes

Before merging a dependency change, verify:

- The dependency is necessary.
- The dependency version is declared in `gradle/libs.versions.toml`.
- No module build file hardcodes a version.
- No subproject declares a repository.
- No dynamic versions are used.
- Dependency locks are updated.
- Verification metadata is updated.
- `./gradlew clean check` passes.
- `./scripts/ci_check.sh` passes.

## Required commands

Generate verification metadata:

```bash
./gradlew --write-verification-metadata sha256 help
```

Generate dependency locks:

```bash
./gradlew dependencies --write-locks
```

Run full validation:

```bash
./gradlew clean check
```

Run project validation script:

```bash
./scripts/backend_validation.sh
```

Run CI-equivalent validation:

```bash
./scripts/ci_check.sh
```
