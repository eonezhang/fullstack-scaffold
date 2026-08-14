import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.SourceSetContainer
import cn.tripcrm.build.buildlogic.docker.DockerConventionExtension
import org.gradle.api.tasks.bundling.Jar
import org.springframework.boot.gradle.tasks.bundling.BootJar
import org.springframework.boot.gradle.tasks.run.BootRun

pluginManager.apply("java-common-conventions")
pluginManager.apply("java-testing-conventions")
pluginManager.apply("java-quality-conventions")
pluginManager.apply("docker-conventions")
pluginManager.apply("org.springframework.boot")
pluginManager.apply("io.spring.dependency-management")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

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

dependencies {
    add("developmentOnly", libs.findLibrary("spring-boot-devtools").get())
}

val sourceSets = extensions.getByType<SourceSetContainer>()

tasks.named<BootRun>("bootRun") {
    sourceResources(sourceSets.named("main").get())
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
