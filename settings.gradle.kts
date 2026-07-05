pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        mavenCentral()
    }
}

rootProject.name = "java-gradle-scaffold"

includeBuild("build-logic")

include("platform")
include("app")
include("common:common-core")
include("common:common-spring")
include("webapp")
