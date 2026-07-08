  import java.net.URL
  import java.nio.file.Files
  import java.nio.file.StandardCopyOption

  gradle.settingsEvaluated {
      val gradleVersion = gradle.gradleVersion
      val url = URL("https://services.gradle.org/distributions/gradle-$gradleVersion-src.zip")
      val targetDir = File(rootDir, "build/tmp/gradle-src")
      targetDir.mkdirs()
      val targetFile = File(targetDir, "gradle-$gradleVersion-src.zip")

      if (!targetFile.exists()) {
          url.openStream().use { input ->
              Files.copy(input, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
          }
      }

      println("Resolved Gradle source distribution: ${targetFile.absolutePath}")
  }