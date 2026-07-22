import cn.tripcrm.build.buildlogic.validation.ValidateScaffoldTask

plugins {
    alias(libs.plugins.flyway) apply false
    id("versioning-conventions")
    id("java-ci-conventions")
    id("git-hooks-conventions")
}

val dependencyReportProjects =
    listOf(
        ":app",
        ":webapp",
        ":common:common-core",
        ":common:common-spring",
    )

tasks.named("dependencies") {
    dependsOn(dependencyReportProjects.map { "$it:dependencies" })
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

group = providers.gradleProperty("group").get()
version = providers.gradleProperty("version").get()

tasks.register<ValidateScaffoldTask>("validateScaffold") {
    group = "verification"
    description = "Runs scaffold-level validation checks that do not require module implementation yet."
    rootDirectory.set(layout.projectDirectory)
}

tasks.register("startupSmokeTest") {
    group = "verification"
    description = "Runs startup smoke tests for auth-server, api-gateway, and cms-server."
    dependsOn(
        ":apps:auth-server:startupSmokeTest",
        ":apps:api-gateway:startupSmokeTest",
        ":apps:cms-server:startupSmokeTest",
    )
}
