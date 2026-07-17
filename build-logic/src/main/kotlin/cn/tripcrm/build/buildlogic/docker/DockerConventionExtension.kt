package cn.tripcrm.build.buildlogic.docker

import javax.inject.Inject
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property

abstract class DockerConventionExtension @Inject constructor(objects: ObjectFactory) {
    val baseImages: MapProperty<String, String> =
        objects.mapProperty(String::class.java, String::class.java)
    val baseImageName: Property<String> = objects.property(String::class.java)
    val baseImageSource: Property<String> = objects.property(String::class.java)
    val baseImage: Property<String> = objects.property(String::class.java)
    val imageName: Property<String> = objects.property(String::class.java)
    val imageTag: Property<String> = objects.property(String::class.java)
    val user: Property<String> = objects.property(String::class.java)
    val jvmFlags: ListProperty<String> = objects.listProperty(String::class.java)
    val labels: MapProperty<String, String> =
        objects.mapProperty(String::class.java, String::class.java)
}
