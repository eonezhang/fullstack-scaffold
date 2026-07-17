plugins {
    `java-platform`
}

description = "Internal dependency platform for aligning dependency versions across project modules."

javaPlatform {
    allowDependencies()
}

dependencies {
    api(platform(libs.spring.boot.dependencies))

    constraints {
        api(libs.junit.jupiter)
        api(libs.junit.jupiter.api)
        api(libs.junit.jupiter.engine)
        api(libs.junit.jupiter.params)
        api(libs.junit.platform.launcher)
        api(libs.assertj.core)
        api(libs.mockito.core)
        api(libs.mockito.junit.jupiter)
        api(libs.archunit.junit5)
        api(libs.jackson.databind)
        api(libs.jackson.datatype.jsr310)
        api(libs.jakarta.persistence.api)
        api(libs.hibernate.core)
        api(libs.slf4j.api)
        api(libs.logback.classic)
        api(libs.logback.core)
        api(libs.spring.context)
        api(libs.spring.web)
        api(libs.testcontainers.junit.jupiter)
        api(libs.testcontainers.postgresql)
        api(libs.postgresql)
        api(libs.flyway.core)
        api(libs.flyway.database.postgresql)
        api(libs.mapstruct)
        api(libs.mapstruct.processor)
        api(libs.springdoc.openapi)
    }
}
