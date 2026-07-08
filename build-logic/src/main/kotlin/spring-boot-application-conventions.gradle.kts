import com.example.buildlogic.DockerConventionExtension
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    id("java-common-conventions")
    id("java-testing-conventions")
    id("java-quality-conventions")
    id("docker-conventions")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

/*
 * Spring Boot application convention.
 *
 * This convention is intentionally opt-in.
 * Plain Java applications should use java-application-conventions instead.
 *
 * Consuming modules own Spring Boot application-specific details such as:
 *
 * springBoot {
 *     mainClass.set("com.example.app.Application")
 * }
 *
 * or:
 *
 * tasks.named<BootJar>("bootJar") {
 *     mainClass.set("com.example.app.Application")
 * }
 *
 * This convention does not generate Spring source code and does not force
 * every Java application module to become a Spring Boot application.
 */

extensions.configure<DockerConventionExtension>("dockerImage") {
    baseImageName.convention("spring-boot")
}

tasks.named<BootJar>("bootJar") {
    archiveClassifier.set("")
}

/*
 * Keep the plain jar disabled for Spring Boot application modules by default.
 * The executable bootJar is the primary artifact for a Boot application.
 */
tasks.named<Jar>("jar") {
    enabled = false
}

/*
 * Test defaults are also configured by java-testing-conventions.
 * They are repeated here only as safe Spring Boot module defaults in case
 * future plugin composition changes.
 */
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
