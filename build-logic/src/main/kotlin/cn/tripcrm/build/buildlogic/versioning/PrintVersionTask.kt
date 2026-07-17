package cn.tripcrm.build.buildlogic.versioning

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Reads a tracked version file and only prints its contents.")
abstract class PrintVersionTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val propertiesFile: RegularFileProperty

    @TaskAction
    fun printVersion() {
        println(VersionFileSupport.readConfiguredVersion(propertiesFile.get().asFile))
    }
}
