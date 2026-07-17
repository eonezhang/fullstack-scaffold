package cn.tripcrm.build.buildlogic.flyway

import javax.inject.Inject
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property

abstract class FlywayApplicationExtension @Inject constructor(objects: ObjectFactory) {
    val dbName: Property<String> = objects.property(String::class.java)
    val dbUrl: Property<String> = objects.property(String::class.java)
    val dbUsername: Property<String> = objects.property(String::class.java)
    val dbPassword: Property<String> = objects.property(String::class.java)
    val migrationDirectory: DirectoryProperty = objects.directoryProperty()
}
