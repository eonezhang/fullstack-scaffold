import cn.tripcrm.build.buildlogic.flyway.FlywayApplicationExtension
import cn.tripcrm.build.buildlogic.flyway.FlywayCommandRunner
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer

pluginManager.apply("java-common-conventions")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val sourceSets = extensions.getByType<SourceSetContainer>()
val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).get()
val flywayRunnerClasspath = files(
    FlywayCommandRunner::class.java.protectionDomain.codeSource.location,
    kotlin.jvm.internal.Intrinsics::class.java.protectionDomain.codeSource.location,
)
val flywayApplication = extensions.create<FlywayApplicationExtension>("flywayApplication")

flywayApplication.dbName.convention(name)
flywayApplication.dbUrl.convention(
    providers.environmentVariable("DB_URL").orElse(
        flywayApplication.dbName.map { "jdbc:postgresql://localhost:5432/$it" },
    ),
)
flywayApplication.dbUsername.convention(
    providers.environmentVariable("DB_USERNAME").orElse("postgres"),
)
flywayApplication.dbPassword.convention(
    providers.environmentVariable("DB_PASSWORD").orElse("postgres"),
)
flywayApplication.migrationDirectory.convention(
    layout.projectDirectory.dir("src/main/resources/db/migration"),
)

dependencies {
    "implementation"(libs.findLibrary("flyway-core").get())
    "implementation"(libs.findLibrary("flyway-database-postgresql").get())
    "runtimeOnly"(libs.findLibrary("postgresql").get())
}

fun registerFlywayTask(
    taskName: String,
    taskDescription: String,
    flywayCommand: String,
) = tasks.register<JavaExec>(taskName) {
    group = "Flyway"
    description = taskDescription
    classpath = flywayRunnerClasspath + mainSourceSet.runtimeClasspath
    mainClass.set(FlywayCommandRunner::class.java.name)
    args(
        flywayCommand,
        flywayApplication.dbUrl.get(),
        flywayApplication.dbUsername.get(),
        flywayApplication.dbPassword.get(),
        flywayApplication.migrationDirectory.get().asFile.absolutePath,
    )
}

registerFlywayTask("flywayMigrate", "Migrates the schema to the latest version.", "migrate")
registerFlywayTask("flywayValidate", "Validates applied migrations against resolved ones.", "validate")
registerFlywayTask("flywayInfo", "Prints migration status information.", "info")
registerFlywayTask("flywayRepair", "Repairs the Flyway schema history table.", "repair")
