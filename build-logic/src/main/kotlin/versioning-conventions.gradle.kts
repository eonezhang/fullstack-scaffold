import cn.tripcrm.build.buildlogic.versioning.PrintVersionTask
import cn.tripcrm.build.buildlogic.versioning.UpdateVersionTask
import cn.tripcrm.build.buildlogic.versioning.UpdateVersionTask.VersionOperation
import cn.tripcrm.build.buildlogic.versioning.VersionFileSupport

pluginManager.apply("base")

val rootPropertiesFile = rootProject.file("gradle.properties")

val configuredVersion = VersionFileSupport.readConfiguredVersion(rootPropertiesFile)

rootProject.version = configuredVersion
allprojects {
    version = rootProject.version
}

tasks.register<PrintVersionTask>("printVersion") {
    group = "versioning"
    description = "Prints the current project version."
    propertiesFile.set(rootPropertiesFile)
}

tasks.register<UpdateVersionTask>("releaseVersion") {
    group = "versioning"
    description = "Converts the current SNAPSHOT version to a release version."
    propertiesFile.set(rootPropertiesFile)
    operation.set(VersionOperation.RELEASE)
}

tasks.register<UpdateVersionTask>("bumpPatch") {
    group = "versioning"
    description = "Bumps patch version and marks it as SNAPSHOT."
    propertiesFile.set(rootPropertiesFile)
    operation.set(VersionOperation.BUMP_PATCH)
}

tasks.register<UpdateVersionTask>("bumpMinor") {
    group = "versioning"
    description = "Bumps minor version, resets patch, and marks it as SNAPSHOT."
    propertiesFile.set(rootPropertiesFile)
    operation.set(VersionOperation.BUMP_MINOR)
}

tasks.register<UpdateVersionTask>("bumpMajor") {
    group = "versioning"
    description = "Bumps major version, resets minor and patch, and marks it as SNAPSHOT."
    propertiesFile.set(rootPropertiesFile)
    operation.set(VersionOperation.BUMP_MAJOR)
}
