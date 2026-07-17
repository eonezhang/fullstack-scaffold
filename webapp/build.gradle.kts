plugins {
    id("spring-boot-application-conventions")
    id("flyway-application-conventions")
}

description = "Spring Boot web application with JPA-backed user, role, and permission management."

springBoot {
    mainClass.set("com.example.webapp.WebappApplication")
}

// dockerImage {
//     baseImageSource.set("tar://base-image.tar")
//     imageName.set("docker.io/cn/tripcrm/webapp")
// }

flywayApplication {
    dbName.set("webapp")
    migrationDirectory.set(layout.projectDirectory.dir("src/main/resources/db/migration"))
}

dependencies {
    implementation(platform(project(":platform")))
    testImplementation(platform(project(":platform")))

    implementation(project(":common:common-core"))
    implementation(project(":common:common-spring"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.modulith.starter.core)
    // implementation(libs.swagger.annotations.jakarta)
    implementation(libs.springdoc.openapi)

    implementation(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.modulith.starter.test)
    testImplementation(libs.archunit.junit5)
    integrationTestImplementation(libs.spring.boot.starter.test)
    integrationTestImplementation(libs.testcontainers.junit.jupiter)
    integrationTestImplementation(libs.testcontainers.postgresql)
    functionalTestImplementation(libs.spring.boot.starter.test)
    functionalTestImplementation(libs.testcontainers.junit.jupiter)
    functionalTestImplementation(libs.testcontainers.postgresql)
}
