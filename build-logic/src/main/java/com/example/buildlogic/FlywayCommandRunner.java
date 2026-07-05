package com.example.buildlogic;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;

public final class FlywayCommandRunner {
  private FlywayCommandRunner() { }

  public static void main(String[] args) {
    if (args.length != 5) {
      throw new IllegalArgumentException(
          "Expected command, dbUrl, dbUsername, dbPassword, migrationPath.");
    }

    Flyway flyway =
        Flyway.configure()
            .dataSource(args[1], args[2], args[3])
            .locations("filesystem:" + args[4])
            .validateMigrationNaming(true)
            .cleanDisabled(true)
            .load();

    switch (args[0]) {
      case "migrate" -> flyway.migrate();
      case "validate" -> flyway.validate();
      case "info" -> printInfo(flyway.info().all());
      case "repair" -> flyway.repair();
      default -> throw new IllegalArgumentException("Unsupported Flyway command: " + args[0]);
    }
  }

  private static void printInfo(MigrationInfo[] migrations) {
    for (MigrationInfo migration : migrations) {
      System.out.println(
          String.join(
              " | ",
              migration.getType().toString(),
              migration.getVersion() == null ? "" : migration.getVersion().toString(),
              migration.getDescription(),
              migration.getState().toString()));
    }
  }
}
