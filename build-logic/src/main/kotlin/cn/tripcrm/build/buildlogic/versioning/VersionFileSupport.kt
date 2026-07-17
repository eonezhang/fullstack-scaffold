package cn.tripcrm.build.buildlogic.versioning

import java.io.File
import org.gradle.api.GradleException

object VersionFileSupport {
    private val versionPattern = Regex("""^(\d+)\.(\d+)\.(\d+)(-SNAPSHOT)?$""")
    private val versionLinePattern = Regex("""^\s*version\s*=(.*)$""")

    fun readConfiguredVersion(propertiesFile: File): String {
        val versionLines = loadVersionLines(propertiesFile)
        requireSingleVersionLine(versionLines, propertiesFile)

        val value = versionLines.single().value.trim()
        validateVersion(value, propertiesFile)
        return value
    }

    fun writeConfiguredVersion(propertiesFile: File, newVersion: String) {
        validateVersion(newVersion, propertiesFile)
        val versionLines = loadVersionLines(propertiesFile)
        requireSingleVersionLine(versionLines, propertiesFile)

        val originalContent = propertiesFile.readText()
        val lines = propertiesFile.readLines().toMutableList()
        lines[versionLines.single().index] = "version=$newVersion"

        val lineSeparator = if (originalContent.contains("\r\n")) "\r\n" else "\n"
        var rewrittenContent = lines.joinToString(lineSeparator)
        rewrittenContent +=
            when {
                originalContent.endsWith("\r\n") -> "\r\n"
                originalContent.endsWith("\n") -> "\n"
                else -> ""
            }

        propertiesFile.writeText(rewrittenContent)
    }

    fun parse(versionValue: String): SemanticVersion {
        val match =
            versionPattern.matchEntire(versionValue)
                ?: throw GradleException(
                    "Version '$versionValue' must match " +
                        "'major.minor.patch' or 'major.minor.patch-SNAPSHOT'.",
                )

        return SemanticVersion(
            major = match.groupValues[1].toInt(),
            minor = match.groupValues[2].toInt(),
            patch = match.groupValues[3].toInt(),
            snapshot = match.groupValues[4] == "-SNAPSHOT",
        )
    }

    private fun loadVersionLines(propertiesFile: File): List<VersionLine> {
        if (!propertiesFile.isFile) {
            throw GradleException("Missing gradle.properties at ${propertiesFile.absolutePath}.")
        }

        return propertiesFile
            .readLines()
            .mapIndexedNotNull { index, line ->
                versionLinePattern.matchEntire(line)?.let { VersionLine(index, it.groupValues[1]) }
            }
    }

    private fun requireSingleVersionLine(versionLines: List<VersionLine>, propertiesFile: File) {
        when (versionLines.size) {
            1 -> return
            0 ->
                throw GradleException(
                    "Expected exactly one 'version=' entry in ${propertiesFile.absolutePath}, " +
                        "but none were found.",
                )
            else ->
                throw GradleException(
                    "Expected exactly one 'version=' entry in ${propertiesFile.absolutePath}, " +
                        "but found ${versionLines.size}.",
                )
        }
    }

    private fun validateVersion(versionValue: String, propertiesFile: File) {
        if (!versionPattern.matches(versionValue)) {
            throw GradleException(
                "Version '$versionValue' in ${propertiesFile.absolutePath} must match " +
                    "'major.minor.patch' or 'major.minor.patch-SNAPSHOT'.",
            )
        }
    }

    private data class VersionLine(val index: Int, val value: String)

    data class SemanticVersion(
        val major: Int,
        val minor: Int,
        val patch: Int,
        val snapshot: Boolean,
    ) {
        fun release(): SemanticVersion = copy(snapshot = false)

        fun nextPatch(): SemanticVersion = copy(patch = patch + 1, snapshot = true)

        fun nextMinor(): SemanticVersion = copy(minor = minor + 1, patch = 0, snapshot = true)

        fun nextMajor(): SemanticVersion = copy(major = major + 1, minor = 0, patch = 0, snapshot = true)

        override fun toString(): String = "$major.$minor.$patch${if (snapshot) "-SNAPSHOT" else ""}"
    }
}
