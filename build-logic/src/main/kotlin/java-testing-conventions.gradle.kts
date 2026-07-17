import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.language.base.plugins.LifecycleBasePlugin

pluginManager.apply("java-common-conventions")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    "testImplementation"(libs.findLibrary("junit-jupiter").get())
    "testImplementation"(libs.findLibrary("assertj-core").get())
    "testImplementation"(libs.findLibrary("mockito-junit-jupiter").get())

    "testRuntimeOnly"(libs.findLibrary("junit-jupiter-engine").get())
    "testRuntimeOnly"(libs.findLibrary("junit-platform-launcher").get())
}

val sourceSets = extensions.getByType<SourceSetContainer>()

val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).get()

val integrationTestSourceSet = sourceSets.create("integrationTest") {
    java.srcDir("src/integrationTest/java")
    resources.srcDir("src/integrationTest/resources")

    compileClasspath += mainSourceSet.output
    runtimeClasspath += output + compileClasspath
}

val functionalTestSourceSet = sourceSets.create("functionalTest") {
    java.srcDir("src/functionalTest/java")
    resources.srcDir("src/functionalTest/resources")

    compileClasspath += mainSourceSet.output
    runtimeClasspath += output + compileClasspath
}

configurations.named(integrationTestSourceSet.implementationConfigurationName) {
    extendsFrom(configurations.named("testImplementation").get())
}

configurations.named(integrationTestSourceSet.runtimeOnlyConfigurationName) {
    extendsFrom(configurations.named("testRuntimeOnly").get())
}

configurations.named(functionalTestSourceSet.implementationConfigurationName) {
    extendsFrom(configurations.named("testImplementation").get())
}

configurations.named(functionalTestSourceSet.runtimeOnlyConfigurationName) {
    extendsFrom(configurations.named("testRuntimeOnly").get())
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()

    reports {
        html.required.set(true)
        junitXml.required.set(true)
    }

    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
        showExceptions = true
        showCauses = true
        showStackTraces = true
        showStandardStreams = false
    }
}

tasks.named<Test>("test") {
    description = "Runs unit tests."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
}

val integrationTest by tasks.registering(Test::class) {
    description = "Runs integration tests."
    group = LifecycleBasePlugin.VERIFICATION_GROUP

    testClassesDirs = integrationTestSourceSet.output.classesDirs
    classpath = integrationTestSourceSet.runtimeClasspath

    shouldRunAfter(tasks.named("test"))
}

val functionalTest by tasks.registering(Test::class) {
    description = "Runs functional tests."
    group = LifecycleBasePlugin.VERIFICATION_GROUP

    testClassesDirs = functionalTestSourceSet.output.classesDirs
    classpath = functionalTestSourceSet.runtimeClasspath

    shouldRunAfter(integrationTest)
}

/*
 * integrationTest is part of the standard verification lifecycle.
 *
 * functionalTest is intentionally registered but not wired into check by
 * default. Functional tests often require an externally running application,
 * browser automation, Docker, or other environment-specific dependencies.
 */
tasks.named("check") {
    dependsOn(integrationTest)
}
