plugins {
    id("java-library-conventions")
    id("java-testing-conventions")
    id("java-quality-conventions")
}

description = "Framework-light shared utilities, exceptions, and JPA base infrastructure."

dependencies {
    api(platform(project(":platform")))
    testImplementation(platform(project(":platform")))

    api(libs.jackson.databind)
    api(libs.jakarta.persistence.api)
    api(libs.hibernate.core)
    api(libs.slf4j.api)

    implementation(libs.jackson.datatype.jsr310)
}
