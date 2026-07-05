import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoReport
import org.owasp.dependencycheck.gradle.extension.DependencyCheckExtension

plugins {
    base
    jacoco

    id("com.github.ben-manes.versions")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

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
    description = "Runs dependency verification, vulnerability scanning, and update reporting."
}

val gradleWrapper =
    if (System.getProperty("os.name").startsWith("Windows")) {
        rootProject.file("gradlew.bat").absolutePath
    } else {
        rootProject.file("gradlew").absolutePath
    }

val dependencyUpdateReport = tasks.register<Exec>("dependencyUpdateReport") {
    group = "verification"
    description = "Generates the dependency update report using the Gradle Versions plugin."

    workingDir(rootProject.projectDir)
    commandLine(
        gradleWrapper,
        "--no-daemon",
        "--no-parallel",
        "--no-configuration-cache",
        "--warning-mode=none",
        "dependencyUpdates",
    )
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

val dependencyCheckProjects = mutableSetOf<String>()

subprojects {
    val javaProject = this
    pluginManager.withPlugin("java") {
        pluginManager.apply("org.owasp.dependencycheck")
        dependencyCheckProjects.add(javaProject.path)

        extensions.configure<DependencyCheckExtension> {
            format = "ALL"
            failBuildOnCVSS = 7.0F
            scanConfigurations =
                listOf(
                    "runtimeClasspath",
                    "testRuntimeClasspath",
                    "integrationTestRuntimeClasspath",
                    "functionalTestRuntimeClasspath",
                )
        }

        tasks.named("dependencyCheckAnalyze") {
            notCompatibleWithConfigurationCache("OWASP Dependency Check analyze task is not configuration-cache compatible.")
        }

        configureJacocoAggregation(javaProject, jacocoAllModulesReport)
        wireCiTest(ciTest, javaProject)
        wireCiQuality(ciQuality, javaProject)
    }
}

val dependencyVulnerabilityScan = tasks.register<Exec>("dependencyVulnerabilityScan") {
    group = "verification"
    description = "Runs dependency vulnerability scanning across Java modules."
    notCompatibleWithConfigurationCache("Runs nested Gradle builds for OWASP dependency analysis.")
    workingDir(rootProject.projectDir)
    commandLine(
        buildList {
            add(gradleWrapper)
            add("--no-daemon")
            add("--no-configuration-cache")
            add("--warning-mode=none")
            addAll(dependencyCheckProjects.sorted().map { "$it:dependencyCheckAnalyze" })
        },
    )
}

ciSecurity.configure {
    dependsOn(dependencyVulnerabilityScan)
    dependsOn(dependencyUpdateReport)
}

tasks.register("ciCheck") {
    group = "verification"
    description = "Runs aggregate multi-module CI verification."
    dependsOn(ciTest)
    dependsOn(ciQuality)
    dependsOn(ciSecurity)
    tasks.findByName("validateScaffold")?.let { dependsOn(it) }
}

tasks.named("check") {
    dependsOn("ciCheck")
}

fun Project.configureJacocoAggregation(
    javaProject: Project,
    aggregateReport: TaskProvider<JacocoReport>,
) {
    aggregateReport.configure {
        dependsOn(javaProject.tasks.named("jacocoAllTestReport"))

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

fun Project.wireCiTest(ciTestTask: TaskProvider<Task>, javaProject: Project) {
    ciTestTask.configure {
        dependsOn(javaProject.tasks.named("test"))

        javaProject.tasks.findByName("integrationTest")?.let { dependsOn(it) }
        javaProject.tasks.findByName("functionalTest")?.let { dependsOn(it) }
    }
}

fun Project.wireCiQuality(ciQualityTask: TaskProvider<Task>, javaProject: Project) {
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
        for (taskName in qualityTaskNames) {
            javaProject.tasks.findByName(taskName)?.let { dependsOn(it) }
        }
    }
}
