package com.example.buildlogic;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.gradle.api.GradleException;

public final class VersionFileSupport {
  private static final Pattern VERSION_PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)\\.(\\d+)(-SNAPSHOT)?$");
  private static final Pattern VERSION_LINE_PATTERN = Pattern.compile("^\\s*version\\s*=(.*)$");

  private VersionFileSupport() { }

  public static String readConfiguredVersion(File propertiesFile) {
    List<VersionLine> versionLines = loadVersionLines(propertiesFile);
    if (versionLines.isEmpty()) {
      throw new GradleException(
          "Expected exactly one 'version=' entry in " + propertiesFile.getAbsolutePath() + ", but none were found.");
    }
    if (versionLines.size() > 1) {
      throw new GradleException(
          "Expected exactly one 'version=' entry in "
              + propertiesFile.getAbsolutePath()
              + ", but found "
              + versionLines.size()
              + ".");
    }

    String value = versionLines.get(0).value().trim();
    validateVersion(value, propertiesFile);
    return value;
  }

  public static void writeConfiguredVersion(File propertiesFile, String newVersion) {
    validateVersion(newVersion, propertiesFile);
    List<VersionLine> versionLines = loadVersionLines(propertiesFile);
    if (versionLines.isEmpty()) {
      throw new GradleException(
          "Expected exactly one 'version=' entry in " + propertiesFile.getAbsolutePath() + ", but none were found.");
    }
    if (versionLines.size() > 1) {
      throw new GradleException(
          "Expected exactly one 'version=' entry in "
              + propertiesFile.getAbsolutePath()
              + ", but found "
              + versionLines.size()
              + ".");
    }

    try {
      String originalContent = Files.readString(propertiesFile.toPath(), StandardCharsets.UTF_8);
      List<String> lines = Files.readAllLines(propertiesFile.toPath(), StandardCharsets.UTF_8);
      lines.set(versionLines.get(0).index(), "version=" + newVersion);
      String lineSeparator = originalContent.contains("\r\n") ? "\r\n" : "\n";
      String rewrittenContent = String.join(lineSeparator, lines);
      if (originalContent.endsWith("\r\n")) {
        rewrittenContent += "\r\n";
      } else if (originalContent.endsWith("\n")) {
        rewrittenContent += "\n";
      }
      Files.writeString(propertiesFile.toPath(), rewrittenContent, StandardCharsets.UTF_8);
    } catch (IOException exception) {
      throw new GradleException("Failed to write version to " + propertiesFile.getAbsolutePath() + ".", exception);
    }
  }

  public static SemanticVersion parse(String versionValue) {
    Matcher matcher = VERSION_PATTERN.matcher(versionValue);
    if (!matcher.matches()) {
      throw new GradleException(
          "Version '" + versionValue + "' must match 'major.minor.patch' or 'major.minor.patch-SNAPSHOT'.");
    }

    return new SemanticVersion(
        Integer.parseInt(matcher.group(1)),
        Integer.parseInt(matcher.group(2)),
        Integer.parseInt(matcher.group(3)),
        "-SNAPSHOT".equals(matcher.group(4)));
  }

  private static List<VersionLine> loadVersionLines(File propertiesFile) {
    if (!propertiesFile.isFile()) {
      throw new GradleException("Missing gradle.properties at " + propertiesFile.getAbsolutePath() + ".");
    }

    try {
      List<String> lines = Files.readAllLines(propertiesFile.toPath(), StandardCharsets.UTF_8);
      List<VersionLine> versionLines = new ArrayList<>();
      for (int index = 0; index < lines.size(); index++) {
        Matcher matcher = VERSION_LINE_PATTERN.matcher(lines.get(index));
        if (matcher.matches()) {
          versionLines.add(new VersionLine(index, matcher.group(1)));
        }
      }
      return versionLines;
    } catch (IOException exception) {
      throw new GradleException("Failed to read " + propertiesFile.getAbsolutePath() + ".", exception);
    }
  }

  private static void validateVersion(String versionValue, File propertiesFile) {
    if (!VERSION_PATTERN.matcher(versionValue).matches()) {
      throw new GradleException(
          "Version '"
              + versionValue
              + "' in "
              + propertiesFile.getAbsolutePath()
              + " must match 'major.minor.patch' or 'major.minor.patch-SNAPSHOT'.");
    }
  }

  private record VersionLine(int index, String value) { }

  public record SemanticVersion(int major, int minor, int patch, boolean snapshot) {
    public SemanticVersion release() {
      return new SemanticVersion(major, minor, patch, false);
    }

    public SemanticVersion nextPatch() {
      return new SemanticVersion(major, minor, patch + 1, true);
    }

    public SemanticVersion nextMinor() {
      return new SemanticVersion(major, minor + 1, 0, true);
    }

    public SemanticVersion nextMajor() {
      return new SemanticVersion(major + 1, 0, 0, true);
    }

    @Override
    public String toString() {
      return major + "." + minor + "." + patch + (snapshot ? "-SNAPSHOT" : "");
    }
  }
}
