plugins {
    alias(libs.plugins.flyway) apply false
    id("java-ci-conventions")
}

/*
 * Root build file.
 *
 * Keep this file intentionally minimal.
 *
 * Shared build behavior belongs in build-logic convention plugins.
 * Module-specific configuration belongs in each module's build.gradle.kts.
 * Dependency and plugin versions belong in gradle/libs.versions.toml.
 */

group = "com.example.scaffold"
version = "0.1.0-SNAPSHOT"

tasks.register("validateScaffold") {
    group = "verification"
    description = "Runs scaffold-level validation checks that do not require module implementation yet."
    notCompatibleWithConfigurationCache("Performs direct root-directory validation during task execution.")

    doLast {
        val forbiddenGradleFiles = fileTree(rootDir) {
            include("**/build.gradle")
            include("**/settings.gradle")
            exclude("**/build/**")
            exclude("**/.gradle/**")
        }.files

        check(forbiddenGradleFiles.isEmpty()) {
            "Groovy Gradle files are not allowed: ${
                forbiddenGradleFiles.joinToString { it.relativeTo(rootDir).path }
            }"
        }

        val buildSrcDir = rootDir.resolve("buildSrc")
        check(!buildSrcDir.exists()) {
            "buildSrc is not allowed. Use build-logic included build instead."
        }
    }
}
