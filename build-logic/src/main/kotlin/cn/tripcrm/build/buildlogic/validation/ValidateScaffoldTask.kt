package cn.tripcrm.build.buildlogic.validation

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Validates repository structure and has no outputs.")
abstract class ValidateScaffoldTask : DefaultTask() {
    @get:Internal
    abstract val rootDirectory: DirectoryProperty

    @TaskAction
    fun validateScaffold() {
        val root = rootDirectory.get().asFile
        val forbiddenGradleFiles =
            root
                .walkTopDown()
                .onEnter { directory ->
                    directory.name !in setOf("build", ".gradle")
                }
                .filter { file ->
                    file.isFile && file.name in setOf("build.gradle", "settings.gradle")
                }
                .map { file -> file.relativeTo(root).path }
                .toList()

        if (forbiddenGradleFiles.isNotEmpty()) {
            throw GradleException(
                "Groovy Gradle files are not allowed: ${forbiddenGradleFiles.joinToString()}",
            )
        }

        val buildSrcDir = root.resolve("buildSrc")
        if (buildSrcDir.exists()) {
            throw GradleException("buildSrc is not allowed. Use build-logic included build instead.")
        }
    }
}
