package com.example.buildlogic;

import javax.inject.Inject;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.Property;

public abstract class FlywayApplicationExtension {
  private final Property<String> dbName;
  private final Property<String> dbUrl;
  private final Property<String> dbUsername;
  private final Property<String> dbPassword;
  private final DirectoryProperty migrationDirectory;

  @Inject
  public FlywayApplicationExtension(ObjectFactory objects) {
    this.dbName = objects.property(String.class);
    this.dbUrl = objects.property(String.class);
    this.dbUsername = objects.property(String.class);
    this.dbPassword = objects.property(String.class);
    this.migrationDirectory = objects.directoryProperty();
  }

  public Property<String> getDbName() {
    return dbName;
  }

  public Property<String> getDbUrl() {
    return dbUrl;
  }

  public Property<String> getDbUsername() {
    return dbUsername;
  }

  public Property<String> getDbPassword() {
    return dbPassword;
  }

  public DirectoryProperty getMigrationDirectory() {
    return migrationDirectory;
  }
}
