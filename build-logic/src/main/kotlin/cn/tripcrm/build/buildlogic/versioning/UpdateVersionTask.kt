package cn.tripcrm.build.buildlogic.versioning

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Updates the tracked root gradle.properties version entry.")
abstract class UpdateVersionTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val propertiesFile: RegularFileProperty

    @get:Input
    abstract val operation: Property<VersionOperation>

    @TaskAction
    fun updateVersion() {
        val properties = propertiesFile.get().asFile
        val currentVersion = VersionFileSupport.parse(VersionFileSupport.readConfiguredVersion(properties))
        val nextVersion =
            when (operation.get()) {
                VersionOperation.RELEASE -> releaseVersion(currentVersion)
                VersionOperation.BUMP_PATCH -> currentVersion.nextPatch()
                VersionOperation.BUMP_MINOR -> currentVersion.nextMinor()
                VersionOperation.BUMP_MAJOR -> currentVersion.nextMajor()
            }

        VersionFileSupport.writeConfiguredVersion(properties, nextVersion.toString())
    }

    private fun releaseVersion(
        currentVersion: VersionFileSupport.SemanticVersion,
    ): VersionFileSupport.SemanticVersion {
        if (!currentVersion.snapshot) {
            throw GradleException(
                "releaseVersion requires a SNAPSHOT version, but found '$currentVersion'.",
            )
        }
        return currentVersion.release()
    }

    enum class VersionOperation {
        RELEASE,
        BUMP_PATCH,
        BUMP_MINOR,
        BUMP_MAJOR,
    }
}
