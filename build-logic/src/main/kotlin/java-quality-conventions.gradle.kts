import com.diffplug.gradle.spotless.SpotlessExtension
import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsExtension
import com.github.spotbugs.snom.SpotBugsTask
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.quality.Checkstyle
import org.gradle.api.plugins.quality.CheckstyleExtension
import org.gradle.api.plugins.quality.Pmd
import org.gradle.api.plugins.quality.PmdExtension
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.testing.Test
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    id("java-common-conventions")

    checkstyle
    pmd
    jacoco

    id("com.github.spotbugs")
    id("com.diffplug.spotless")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val sourceSets = extensions.getByType<SourceSetContainer>()

val checkstyleConfigFile = rootProject.layout.projectDirectory.file("config/checkstyle/checkstyle.xml")
val checkstyleSuppressionsFile = rootProject.layout.projectDirectory.file("config/checkstyle/suppressions.xml")
val pmdRulesetFile = rootProject.layout.projectDirectory.file("config/pmd/ruleset.xml")
val spotbugsExcludeFile = rootProject.layout.projectDirectory.file("config/spotbugs/exclude.xml")

extensions.configure<CheckstyleExtension> {
    toolVersion = libs.findVersion("checkstyle").get().requiredVersion
    configFile = checkstyleConfigFile.asFile
    configProperties["checkstyle.suppressions.file"] = checkstyleSuppressionsFile.asFile.absolutePath
    isIgnoreFailures = false
    maxWarnings = 0
}

extensions.configure<PmdExtension> {
    toolVersion = libs.findVersion("pmd").get().requiredVersion
    ruleSetFiles = files(pmdRulesetFile)
    ruleSets = emptyList()
    isConsoleOutput = true
    isIgnoreFailures = false
}

extensions.configure<SpotBugsExtension> {
    effort.set(Effort.MAX)
    reportLevel.set(Confidence.MEDIUM)
    excludeFilter.set(spotbugsExcludeFile)
    ignoreFailures.set(false)
    showProgress.set(false)
}

extensions.configure<SpotlessExtension> {
    java {
        target("src/**/*.java")

        removeUnusedImports()
        forbidWildcardImports()
        /*
         * googleJavaFormat gives deterministic Java formatting without requiring
         * every module to define formatting rules independently.
         */
        googleJavaFormat()

        replaceRegex(
            "space inside empty record body",
            """(\brecord\b[\s\S]*?\)) \{\}""",
            "$1 { }",
        )

        formatAnnotations()
        trimTrailingWhitespace()
        endWithNewline()
    }

    kotlinGradle {
        target("*.gradle.kts")
        trimTrailingWhitespace()
        endWithNewline()
    }

    format("misc") {
        target(
            "*.md",
            "*.yml",
            "*.yaml",
            "*.xml",
            "*.sh",
            "*.gradle.kts",
            "gradle/**/*.toml",
            "*.md",
            ".gitignore",
            ".editorconfig",
        )
        trimTrailingWhitespace()
        endWithNewline()
    }
}

extensions.configure<JacocoPluginExtension> {
    toolVersion = libs.findVersion("jacoco").get().requiredVersion
}

tasks.withType<Test>().configureEach {
    extensions.configure<JacocoTaskExtension> {
        destinationFile = layout.buildDirectory.file("jacoco/${name}.exec").get().asFile
    }
}

tasks.withType<Checkstyle>().configureEach {
    reports.getByName("xml").required.set(true)
    reports.getByName("html").required.set(true)
}

tasks.withType<Pmd>().configureEach {
    reports.getByName("xml").required.set(true)
    reports.getByName("html").required.set(true)
}

tasks.withType<SpotBugsTask>().configureEach {
    reports.create("xml").required.set(true)
    reports.create("html").required.set(true)
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.named<Test>("test"))

    val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME)
    executionData.from(layout.buildDirectory.file("jacoco/test.exec"))
    classDirectories.from(mainSourceSet.map { it.output.classesDirs })
    sourceDirectories.from(mainSourceSet.map { it.allSource.srcDirs })

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
}

tasks.register<JacocoReport>("jacocoAllTestReport") {
    group = "verification"
    description = "Generates a JaCoCo report from test, integrationTest, and functionalTest."

    val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME)
    val allTestTasks = tasks.withType<Test>()

    dependsOn(allTestTasks)
    executionData.from(
        layout.buildDirectory.dir("jacoco").map { directory ->
            fileTree(directory) {
                include("*.exec")
            }
        },
    )
    classDirectories.from(mainSourceSet.map { it.output.classesDirs })
    sourceDirectories.from(mainSourceSet.map { it.allSource.srcDirs })

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
}

tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn(tasks.named<JacocoReport>("jacocoTestReport"))

    /*
     * Coverage thresholds are intentionally not enforced in the scaffold stage.
     * Add violationRules after real production code and coverage policy exist.
     */
}

tasks.named("check") {
    dependsOn(
        tasks.named("spotlessCheck"),
        tasks.named("checkstyleMain"),
        tasks.named("checkstyleTest"),
        tasks.named("pmdMain"),
        tasks.named("pmdTest"),
        tasks.named("spotbugsMain"),
        tasks.named("spotbugsTest"),
        tasks.named("jacocoTestReport"),
    )
}
