plugins {
    id("java-library-conventions")
    id("java-testing-conventions")
    id("java-quality-conventions")
}

description = "Spring integration for shared common infrastructure."

dependencies {
    api(platform(project(":platform")))
    testImplementation(platform(project(":platform")))

    api(project(":common:common-core"))
    api(libs.spring.web)
    api(libs.spring.boot.starter.aspectj)

    implementation(libs.spring.context)

    compileOnly(libs.spring.boot.webflux)
    compileOnly(libs.spring.webflux)

    testImplementation(libs.spring.boot.webflux)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.webflux)
}
