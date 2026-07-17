import cn.tripcrm.build.buildlogic.docker.DockerConventionExtension
import com.google.cloud.tools.jib.gradle.JibExtension
import org.gradle.api.GradleException

pluginManager.apply("com.google.cloud.tools.jib")

val supportedBaseImageSourceSchemes = setOf("registry", "docker", "tar")

fun String.toImageComponent(): String =
    lowercase()
        .replace(Regex("[^a-z0-9._-]+"), "-")
        .trim('.', '-', '_')
        .ifBlank { "app" }

fun String.baseImageSourceScheme(): String? =
    Regex("^([a-zA-Z][a-zA-Z0-9+.-]*)://")
        .find(this.trim())
        ?.groupValues
        ?.get(1)

fun Project.resolveBaseImageSource(rawSource: String): String {
    val source = rawSource.trim()
    if (source.isEmpty()) {
        throw GradleException("Docker base image source must not be blank for project $path.")
    }

    return when (val scheme = source.baseImageSourceScheme()) {
        null -> source
        "registry", "docker" -> source
        "tar" -> {
            val sourcePath = source.removePrefix("tar://")
            val tarFile = rootProject.file(sourcePath)
            if (!tarFile.isFile) {
                throw GradleException(
                    "Docker base image tar '$source' for project $path was not found at " +
                        "${tarFile.absolutePath}. Relative tar:// paths are resolved from " +
                        "${rootProject.projectDir}.",
                )
            }
            "tar://${tarFile.invariantSeparatorsPath}"
        }
        else ->
            throw GradleException(
                "Unsupported docker base image source scheme '$scheme' for project $path. " +
                    "Supported schemes: ${
                        supportedBaseImageSourceSchemes.joinToString(", ") { "$it://" }
                    }.",
            )
    }
}

fun Project.defaultImageName(): String {
    val namespaceSegments =
        group.toString()
            .takeIf { it.isNotBlank() && it != "unspecified" }
            ?.split('.', ':', '/')
            ?.map { it.toImageComponent() }
            ?.filter { it.isNotBlank() }
            ?.ifEmpty { listOf(rootProject.name.toImageComponent()) }
            ?: listOf(rootProject.name.toImageComponent())

    val projectSegments =
        path.removePrefix(":")
            .split(':')
            .map { it.toImageComponent() }
            .filter { it.isNotBlank() }

    val repository = (namespaceSegments + projectSegments).joinToString("/")
    return "docker.io/$repository"
}

val dockerImage = extensions.create<DockerConventionExtension>("dockerImage")
val configuredBaseImages =
    properties.entries
        .asSequence()
        .mapNotNull { entry ->
            val key = entry.key as? String ?: return@mapNotNull null
            if (!key.startsWith("docker.base-image.")) {
                return@mapNotNull null
            }

            key.removePrefix("docker.base-image.") to entry.value.toString()
        }.toMap()

dockerImage.baseImages.convention(configuredBaseImages)
dockerImage.baseImageName.convention("java")
dockerImage.imageName.convention(provider { defaultImageName() })
dockerImage.imageTag.convention(
    providers
        .gradleProperty("version")
        .orElse(provider { version.toString() }),
)
dockerImage.user.convention("65532:65532")
dockerImage.jvmFlags.convention(
    listOf(
        "-Dfile.encoding=UTF-8",
        "-XX:+UseContainerSupport",
        "-XX:InitialRAMPercentage=50.0",
        "-XX:MaxRAMPercentage=75.0",
        "-XX:+ExitOnOutOfMemoryError",
    ),
)
dockerImage.labels.convention(
    provider {
        mapOf(
            "org.opencontainers.image.title" to name,
            "org.opencontainers.image.description" to (description ?: name),
            "org.opencontainers.image.version" to dockerImage.imageTag.get(),
            "org.opencontainers.image.vendor" to group.toString(),
        )
    },
)
val resolvedCatalogBaseImageSource =
    dockerImage.baseImageName
        .map { baseImageName ->
            dockerImage.baseImages.get()[baseImageName]
                ?: throw GradleException(
                    "Unknown docker base image '$baseImageName' for project $path. " +
                        "Add docker.base-image.$baseImageName to gradle.properties or override " +
                        "dockerImage.baseImageSource in ${projectDir.resolve("build.gradle.kts")}.",
                )
        }.map { configuredSource ->
            resolveBaseImageSource(configuredSource)
        }
val resolvedLegacyBaseImageSource =
    dockerImage.baseImage.map { configuredBaseImage ->
        resolveBaseImageSource(configuredBaseImage)
    }
val resolvedConfiguredBaseImageSource =
    dockerImage.baseImageSource.map { configuredBaseImageSource ->
        resolveBaseImageSource(configuredBaseImageSource)
    }
val resolvedBaseImageSource =
    resolvedConfiguredBaseImageSource
        .orElse(resolvedLegacyBaseImageSource)
        .orElse(resolvedCatalogBaseImageSource)
val resolvedTargetImage =
    dockerImage.imageName.zip(dockerImage.imageTag) { imageName, imageTag ->
        "$imageName:$imageTag"
    }

extensions.configure<JibExtension>("jib") {
    from {
        setImage(resolvedBaseImageSource)
    }

    to {
        setImage(resolvedTargetImage)
    }

    container {
        setUser(dockerImage.user.get())
        labels.set(dockerImage.labels)
        setJvmFlags(dockerImage.jvmFlags)
    }
}

tasks.register("buildLocalImage") {
    group = "container"
    description = "Builds the application image into the local Docker daemon using Jib."
    dependsOn(tasks.named("jibDockerBuild"))
}

tasks.register("buildRemoteImage") {
    group = "container"
    description = "Builds and pushes the application image to the configured remote registry using Jib."
    dependsOn(tasks.named("jib"))
}

tasks.named("jib") {
    notCompatibleWithConfigurationCache("Jib remote image builds are not configuration-cache compatible.")
}

tasks.named("jibDockerBuild") {
    notCompatibleWithConfigurationCache("Jib Docker daemon builds are not configuration-cache compatible.")
}

tasks.named("jibBuildTar") {
    notCompatibleWithConfigurationCache("Jib tarball builds are not configuration-cache compatible.")
}
