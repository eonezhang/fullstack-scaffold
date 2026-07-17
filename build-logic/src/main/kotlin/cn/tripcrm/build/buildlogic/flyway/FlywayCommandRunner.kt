package cn.tripcrm.build.buildlogic.flyway

import org.flywaydb.core.Flyway
import org.flywaydb.core.api.MigrationInfo

object FlywayCommandRunner {
    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size == 5) {
            "Expected command, dbUrl, dbUsername, dbPassword, migrationPath."
        }

        val flyway =
            Flyway
                .configure()
                .dataSource(args[1], args[2], args[3])
                .locations("filesystem:${args[4]}")
                .validateMigrationNaming(true)
                .cleanDisabled(true)
                .load()

        when (args[0]) {
            "migrate" -> flyway.migrate()
            "validate" -> flyway.validate()
            "info" -> printInfo(flyway.info().all())
            "repair" -> flyway.repair()
            else -> throw IllegalArgumentException("Unsupported Flyway command: ${args[0]}")
        }
    }

    private fun printInfo(migrations: Array<MigrationInfo>) {
        for (migration in migrations) {
            println(
                listOf(
                    migration.type.toString(),
                    migration.version?.toString().orEmpty(),
                    migration.description,
                    migration.state.toString(),
                ).joinToString(" | "),
            )
        }
    }
}
