import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.plugin.use.PluginDependency

plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        // Convention plugin declarations will be added in later task groups.
    }
}

fun DependencyHandler.pluginMarker(plugin: Provider<PluginDependency>) =
    plugin.map {
        "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version.requiredVersion}"
    }

dependencies {
    /*
     * External Gradle plugin marker dependencies are declared here so future
     * precompiled convention plugins can apply those plugins by ID.
     *
     * Built-in Gradle plugins such as java, java-library, application,
     * checkstyle, pmd, jacoco, and maven-publish do not need marker
     * dependencies.
     */

    implementation(pluginMarker(libs.plugins.spotbugs))
    implementation(pluginMarker(libs.plugins.spotless))
    implementation(pluginMarker(libs.plugins.dependency.check))
    implementation(pluginMarker(libs.plugins.dependency.updates))
    implementation(pluginMarker(libs.plugins.jib))
    implementation(pluginMarker(libs.plugins.spring.boot))
    implementation(pluginMarker(libs.plugins.spring.dependency.management))
    implementation(libs.flyway.core)
}
