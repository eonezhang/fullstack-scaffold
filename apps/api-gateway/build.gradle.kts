import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.testing.Test

plugins {
    id("spring-cloud-gateway-conventions")
}

description = "API Gateway for the application."

springBoot {
    mainClass.set("cn.tripcrm.apigateway.ApiGatewayApplication")
}

dependencies {
    implementation(platform(project(":platform")))
    testImplementation(platform(project(":platform")))

    implementation(project(":common:common-spring"))

    testImplementation(libs.spring.boot.starter.test)
    integrationTestImplementation(libs.testcontainers.junit.jupiter)
}

val integrationTestSourceSet = the<SourceSetContainer>().named("integrationTest").get()

tasks.register<Test>("startupSmokeTest") {
    description = "Runs api-gateway startup smoke tests."
    group = "verification"

    testClassesDirs = integrationTestSourceSet.output.classesDirs
    classpath = integrationTestSourceSet.runtimeClasspath

    filter {
        includeTestsMatching("cn.tripcrm.apigateway.ApiGatewayStartupIntegrationTest")
    }

    shouldRunAfter(tasks.named("test"))
}
