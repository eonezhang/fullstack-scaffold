package com.example.buildlogic;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

@DisableCachingByDefault(because = "Reads a tracked version file and only prints its contents.")
public abstract class PrintVersionTask extends DefaultTask {
  @InputFile
  @PathSensitive(PathSensitivity.NONE)
  public abstract RegularFileProperty getPropertiesFile();

  @TaskAction
  public void printVersion() {
    String currentVersion = VersionFileSupport.readConfiguredVersion(getPropertiesFile().get().getAsFile());
    System.out.println(currentVersion);
  }
}
