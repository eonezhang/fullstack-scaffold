import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.testing.Test

plugins {
    id("spring-boot-application-conventions")
    id("flyway-application-conventions")
}

description = "CMS server."

springBoot {
    mainClass.set("cn.tripcrm.cmsserver.CmsServerApplication")
}

flywayApplication {
    dbName.set("cms_server")
    migrationDirectory.set(layout.projectDirectory.dir("src/main/resources/db/migration"))
}

dependencies {
    implementation(platform(project(":platform")))
    testImplementation(platform(project(":platform")))

    implementation(project(":common:common-core"))
    implementation(project(":common:common-spring"))

    implementation(project(":apps:cms-shared"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.oauth2.resource.server)
    implementation(libs.spring.boot.starter.data.redis)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.spring.modulith.starter.core)
    implementation(libs.springdoc.openapi)

    implementation(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.spring.modulith.starter.test)
    testImplementation(libs.archunit.junit5)
    integrationTestImplementation(libs.spring.boot.starter.test)
    integrationTestImplementation(libs.testcontainers.junit.jupiter)
    integrationTestImplementation(libs.testcontainers.postgresql)
    functionalTestImplementation(libs.spring.boot.starter.test)
    functionalTestImplementation(libs.testcontainers.junit.jupiter)
    functionalTestImplementation(libs.testcontainers.postgresql)
}

val integrationTestSourceSet = the<SourceSetContainer>().named("integrationTest").get()

tasks.register<Test>("startupSmokeTest") {
    description = "Runs cms-server startup smoke tests."
    group = "verification"

    testClassesDirs = integrationTestSourceSet.output.classesDirs
    classpath = integrationTestSourceSet.runtimeClasspath

    filter {
        includeTestsMatching("cn.tripcrm.cmsserver.CmsServerStartupIntegrationTest")
    }

    shouldRunAfter(tasks.named("test"))
}
