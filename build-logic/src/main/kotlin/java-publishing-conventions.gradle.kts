import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

pluginManager.apply("maven-publish")

val releaseRepositoryUrl = providers
    .gradleProperty("publishing.releaseRepositoryUrl")
    .orElse(providers.environmentVariable("PUBLISHING_RELEASE_REPOSITORY_URL"))

val snapshotRepositoryUrl = providers
    .gradleProperty("publishing.snapshotRepositoryUrl")
    .orElse(providers.environmentVariable("PUBLISHING_SNAPSHOT_REPOSITORY_URL"))

val repositoryUsername = providers
    .gradleProperty("publishing.username")
    .orElse(providers.environmentVariable("PUBLISHING_USERNAME"))
    .orElse(providers.environmentVariable("MAVEN_USERNAME"))

val repositoryPassword = providers
    .gradleProperty("publishing.password")
    .orElse(providers.environmentVariable("PUBLISHING_PASSWORD"))
    .orElse(providers.environmentVariable("MAVEN_PASSWORD"))

plugins.withType<JavaPlugin>().configureEach {
    extensions.configure<JavaPluginExtension> {
        withSourcesJar()
        withJavadocJar()
    }

    extensions.configure<PublishingExtension> {
        publications {
            register<MavenPublication>("mavenJava") {
                from(components["java"])

                pom {
                    name.set(project.name)
                    description.set("Maven publication for ${project.path}")
                }
            }
        }
    }
}

extensions.configure<PublishingExtension> {
    repositories {
        maven {
            name = if (version.toString().endsWith("-SNAPSHOT")) {
                "snapshot"
            } else {
                "release"
            }

            url = uri(
                if (version.toString().endsWith("-SNAPSHOT")) {
                    snapshotRepositoryUrl.orNull
                        ?: layout.buildDirectory.dir("repo/snapshots").get().asFile.toURI().toString()
                } else {
                    releaseRepositoryUrl.orNull
                        ?: layout.buildDirectory.dir("repo/releases").get().asFile.toURI().toString()
                },
            )

            credentials {
                username = repositoryUsername.orNull
                password = repositoryPassword.orNull
            }
        }
    }
}
