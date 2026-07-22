import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.jvm.tasks.Jar
import org.gradle.plugin.devel.tasks.ValidatePlugins
import org.gradle.plugin.use.PluginDependency
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `kotlin-dsl`
}

fun DependencyHandler.pluginArtifact(
    plugin: Provider<PluginDependency>,
    group: String,
    artifact: String,
) = plugin.map {
    "$group:$artifact:${it.version.requiredVersion}"
}

dependencies {
    /*
     * External Gradle plugin implementation artifacts are declared here so
     * convention plugins can apply those plugins by ID without relying on
     * generated plugin-spec builders.
     *
     * Built-in Gradle plugins such as java, java-library, application,
     * checkstyle, pmd, jacoco, and maven-publish do not need marker
     * dependencies.
     */

    implementation(pluginArtifact(libs.plugins.spotbugs, "com.github.spotbugs.snom", "spotbugs-gradle-plugin"))
    implementation(pluginArtifact(libs.plugins.spotless, "com.diffplug.spotless", "spotless-plugin-gradle"))
    implementation(libs.guava)
    implementation(pluginArtifact(libs.plugins.dependency.check, "org.owasp", "dependency-check-gradle"))
    implementation(pluginArtifact(libs.plugins.dependency.updates, "com.github.ben-manes", "gradle-versions-plugin"))
    implementation(
        pluginArtifact(
            libs.plugins.git.hooks,
            "com.github.jakemarsden.git-hooks",
            "com.github.jakemarsden.git-hooks.gradle.plugin",
        ),
    )
    implementation(pluginArtifact(libs.plugins.jib, "com.google.cloud.tools", "jib-gradle-plugin"))
    implementation(pluginArtifact(libs.plugins.spring.boot, "org.springframework.boot", "spring-boot-gradle-plugin"))
    implementation(
        pluginArtifact(
            libs.plugins.spring.dependency.management,
            "io.spring.gradle",
            "dependency-management-plugin",
        ),
    )
    implementation(libs.flyway.core)
}

/*
 * Gradle 9.5.x can leave the Kotlin DSL classes directory empty for this
 * included build while the plugin jar itself is complete. Validate the jar
 * contents so the plugin-development check still runs against real classes.
 */
tasks.named<ValidatePlugins>("validatePlugins") {
    val pluginJar = tasks.named<Jar>("jar")
    dependsOn(pluginJar)
    classes.setFrom(pluginJar.map { zipTree(it.archiveFile.get().asFile) })
}

tasks.named<KotlinCompile>("compilePluginsBlocks") {
    dependsOn(tasks.named("generateExternalPluginSpecBuilders"))
    setSource(layout.buildDirectory.dir("generated-sources/kotlin-dsl-external-plugin-spec-builders/kotlin"))
}

tasks.named<KotlinCompile>("compileKotlin") {
    dependsOn(
        tasks.named("generateExternalPluginSpecBuilders"),
        tasks.named("generatePrecompiledScriptPluginAccessors"),
        tasks.named("generateScriptPluginAdapters"),
    )
    setSource(
        layout.projectDirectory.dir("src/main/kotlin"),
        layout.buildDirectory.dir("generated-sources/kotlin-dsl-external-plugin-spec-builders/kotlin"),
        layout.buildDirectory.dir("generated-sources/kotlin-dsl-accessors/kotlin"),
        layout.buildDirectory.dir("generated-sources/kotlin-dsl-plugins/kotlin"),
    )
}
