# Release and Publishing Guide

## Current policy

Regular CI does not publish artifacts.

The CI workflow only validates the build:

```bash
./scripts/ci_check.sh
```

Publishing must be handled by a separate release workflow.

## Versioning

Project version is defined in the root build file:

```text
build.gradle.kts
```

Current development version format:

```text
0.1.0-SNAPSHOT
```

Recommended version format:

```text
MAJOR.MINOR.PATCH
```

Use snapshot versions for active development:

```text
0.1.0-SNAPSHOT
```

Use release versions for published releases:

```text
0.1.0
```

## Snapshot vs release repositories

The publishing convention supports separate repository configuration for snapshots and releases.

Gradle properties:

```properties
publishing.releaseRepositoryUrl=https://repo.example.com/releases
publishing.snapshotRepositoryUrl=https://repo.example.com/snapshots
publishing.username=your-username
publishing.password=your-password
```

Environment variables:

```bash
PUBLISHING_RELEASE_REPOSITORY_URL
PUBLISHING_SNAPSHOT_REPOSITORY_URL
PUBLISHING_USERNAME
PUBLISHING_PASSWORD
MAVEN_USERNAME
MAVEN_PASSWORD
```

Do not commit credentials.

## Publishing convention

Publishing behavior is opt-in through:

```text
java-publishing-conventions.gradle.kts
```

A publishable module must explicitly apply:

```kotlin
plugins {
    id("java-publishing-conventions")
}
```

Application modules are not published by default.

Library modules may opt in when they are intended to be consumed by other projects.

## Local publication check

After applying the publishing convention to a publishable module, inspect publishing tasks:

```bash
./gradlew tasks --all | grep -i publish
```

Publish to the local build repository fallback:

```bash
./gradlew publish
```

If no external repository properties are configured, the convention publishes to a local repository under the module build directory.

## Release workflow strategy

Keep release workflow separate from CI.

Recommended release workflow steps:

1. Checkout repository.
2. Set up Java 25.
3. Validate Gradle Wrapper.
4. Run:

   ```bash
   ./scripts/ci_check.sh
   ```

5. Set release version.
6. Configure release repository credentials through GitHub Actions secrets.
7. Run the publish task.
8. Create a Git tag.
9. Upload release notes if required.

## What must not be done in CI

Do not add these to `.github/workflows/ci.yml`:

```bash
./gradlew publish
./gradlew publishToMavenLocal
```

Do not add deployment steps to the CI workflow.

Do not require repository credentials in the CI workflow.

## Platform/BOM publishing

When the platform module is present and configured for publication, it can be published as an internal BOM.

The platform module should own dependency constraints.

The version catalog should continue to own dependency and plugin versions.

Publishing the platform should remain opt-in.

## Signing

Signing is not configured in the scaffold by default.

If signing is required later:

- keep signing keys out of source control
- load signing secrets from environment variables or CI secrets
- apply signing only in the release workflow
- do not require signing for normal local validation
