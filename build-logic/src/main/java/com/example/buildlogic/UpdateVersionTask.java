package com.example.buildlogic;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

@DisableCachingByDefault(because = "Updates the tracked root gradle.properties version entry.")
public abstract class UpdateVersionTask extends DefaultTask {
  @InputFile
  @PathSensitive(PathSensitivity.NONE)
  public abstract RegularFileProperty getPropertiesFile();

  @Input
  public abstract Property<VersionOperation> getOperation();

  @TaskAction
  public void updateVersion() {
    String currentVersionValue =
        VersionFileSupport.readConfiguredVersion(getPropertiesFile().get().getAsFile());
    VersionFileSupport.SemanticVersion currentVersion = VersionFileSupport.parse(currentVersionValue);

    VersionFileSupport.SemanticVersion nextVersion =
        switch (getOperation().get()) {
          case RELEASE -> releaseVersion(currentVersion);
          case BUMP_PATCH -> currentVersion.nextPatch();
          case BUMP_MINOR -> currentVersion.nextMinor();
          case BUMP_MAJOR -> currentVersion.nextMajor();
        };

    VersionFileSupport.writeConfiguredVersion(
        getPropertiesFile().get().getAsFile(),
        nextVersion.toString());
  }

  private static VersionFileSupport.SemanticVersion releaseVersion(
      VersionFileSupport.SemanticVersion currentVersion) {
    if (!currentVersion.snapshot()) {
      throw new GradleException(
          "releaseVersion requires a SNAPSHOT version, but found '" + currentVersion + "'.");
    }
    return currentVersion.release();
  }

  public enum VersionOperation {
    RELEASE,
    BUMP_PATCH,
    BUMP_MINOR,
    BUMP_MAJOR
  }
}
