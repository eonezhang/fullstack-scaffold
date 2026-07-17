import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion

pluginManager.apply("java")

extensions.configure<JavaPluginExtension> {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"

    /*
     * Use --release to make the produced bytecode and accessible JDK APIs
     * match the declared Java baseline.
     */
    options.release.set(25)

    /*
     * Enable broad compiler diagnostics without making warnings fail the build.
     * -Xlint:-processing avoids noisy annotation-processing warnings in modules
     * that do not use annotation processors.
     */
    options.compilerArgs.addAll(
        listOf(
            "-Xlint:all",
            "-Xlint:-processing",
        ),
    )
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

/*
 * Safe common test defaults:
 * - Does not add dependencies.
 * - Does not create custom source sets.
 * - Does not wire extra lifecycle tasks.
 * - Only configures existing Test tasks created by the Java plugin.
 */
tasks.withType<Test>().configureEach {
    useJUnitPlatform()

    reports {
        html.required.set(true)
        junitXml.required.set(true)
    }

    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showExceptions = true
        showCauses = true
        showStackTraces = true
    }
}
