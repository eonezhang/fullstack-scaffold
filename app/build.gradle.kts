plugins {
    id("java-application-conventions")
    id("java-testing-conventions")
    id("java-quality-conventions")
}

application {
    mainClass.set("com.example.app.Main")
}

dependencies {
    implementation(platform(project(":platform")))
    testImplementation(platform(project(":platform")))
}
