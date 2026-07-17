import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.Delete
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoReport
import org.owasp.dependencycheck.gradle.extension.DependencyCheckExtension

pluginManager.apply("base")
pluginManager.apply("jacoco")
pluginManager.apply("com.github.ben-manes.versions")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val nvdApiKey = providers.gradleProperty("nvdApiKey")

extensions.configure<JacocoPluginExtension> {
    toolVersion = libs.findVersion("jacoco").get().requiredVersion
}

allprojects {
    dependencyLocking {
        lockAllConfigurations()
    }
}

val ciTest = tasks.register("ciTest") {
    group = "verification"
    description = "Runs unit, integration, and functional tests across all Java modules."
}

val ciQuality = tasks.register("ciQuality") {
    group = "verification"
    description = "Runs formatting and static-analysis verification across all Java modules."
}

val ciSecurity = tasks.register("ciSecurity") {
    group = "verification"
    description = "Runs slower dependency security and update-reporting tasks."
}

val dependencyUpdateReport = tasks.register("dependencyUpdateReport") {
    group = "verification"
    description = "Generates the dependency update report using the Gradle Versions plugin."
    dependsOn(tasks.named("dependencyUpdates"))
}

tasks.named("dependencyUpdates") {
    notCompatibleWithConfigurationCache("Gradle Versions plugin task is not configuration-cache compatible.")
}

val jacocoAllModulesReport by tasks.registering(JacocoReport::class) {
    group = "verification"
    description = "Generates an aggregate JaCoCo report for all Java modules and test layers."

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
}

val dependencyVulnerabilityScan = tasks.register("dependencyVulnerabilityScan") {
    group = "verification"
    description = "Runs dependency vulnerability scanning across Java modules."
}

subprojects {
    val javaProject = this
    pluginManager.withPlugin("java") {
        pluginManager.apply("org.owasp.dependencycheck")

        extensions.configure<DependencyCheckExtension> {
            format = "ALL"
            failBuildOnCVSS = 7.0F
            nvd.apiKey.set(nvdApiKey)
            scanConfigurations =
                listOf(
                    "runtimeClasspath",
                    "testRuntimeClasspath",
                    "integrationTestRuntimeClasspath",
                    "functionalTestRuntimeClasspath",
                )
        }

        tasks.named("dependencyCheckAnalyze") {
            notCompatibleWithConfigurationCache(
                "OWASP Dependency Check analyze task is not configuration-cache compatible.",
            )
        }

        configureJacocoAggregation(javaProject, jacocoAllModulesReport)
        wireCiTest(ciTest, javaProject)
        wireCiQuality(ciQuality, javaProject)
        dependencyVulnerabilityScan.configure {
            dependsOn(javaProject.tasks.named("dependencyCheckAnalyze"))
        }
    }
}

ciSecurity.configure {
    dependsOn(dependencyVulnerabilityScan)
    dependsOn(dependencyUpdateReport)
}

val cleanBinFolders =
    tasks.register<Delete>("cleanBinFolders") {
        group = "build"
        description =
            "Deletes stray IDE 'bin' output folders (e.g. from the VS Code Java language server) across all modules."
        delete(allprojects.map { it.layout.projectDirectory.dir("bin") })
        delete(rootProject.layout.projectDirectory.dir("build-logic/bin"))
    }

tasks.named("clean") {
    dependsOn(cleanBinFolders)
}

tasks.register("ciCheck") {
    group = "verification"
    description = "Runs the regular CI gate: tests, formatting, and static analysis."
    dependsOn(ciTest)
    dependsOn(ciQuality)
    tasks.findByName("validateScaffold")?.let { dependsOn(it) }
}

tasks.named("check") {
    dependsOn("ciCheck")
}

fun configureJacocoAggregation(
    javaProject: Project,
    aggregateReport: TaskProvider<JacocoReport>,
) {
    aggregateReport.configure {
        dependsOn(javaProject.tasks.matching { it.name == "jacocoAllTestReport" })

        val sourceSets = javaProject.extensions.getByType<SourceSetContainer>()
        val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME)

        classDirectories.from(mainSourceSet.map { it.output.classesDirs })
        sourceDirectories.from(mainSourceSet.map { it.allSource.srcDirs })
        executionData.from(
            javaProject.layout.buildDirectory.dir("jacoco").map { directory ->
                javaProject.fileTree(directory) {
                    include("*.exec")
                }
            },
        )
    }
}

fun wireCiTest(ciTestTask: TaskProvider<Task>, javaProject: Project) {
    val testTasks =
        javaProject.tasks.withType<Test>().matching {
            it.name in setOf("test", "integrationTest", "functionalTest")
        }

    ciTestTask.configure {
        dependsOn(testTasks)
    }
}

fun wireCiQuality(ciQualityTask: TaskProvider<Task>, javaProject: Project) {
    val qualityTaskNames =
        setOf(
            "spotlessCheck",
            "checkstyleMain",
            "checkstyleTest",
            "checkstyleIntegrationTest",
            "checkstyleFunctionalTest",
            "pmdMain",
            "pmdTest",
            "pmdIntegrationTest",
            "pmdFunctionalTest",
            "spotbugsMain",
            "spotbugsTest",
            "spotbugsIntegrationTest",
            "spotbugsFunctionalTest",
        )

    ciQualityTask.configure {
        dependsOn(javaProject.tasks.matching { it.name in qualityTaskNames })
    }
}
