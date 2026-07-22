import com.github.jakemarsden.githooksgradleplugin.GitHooksExtension

plugins {
    id("com.github.jakemarsden.git-hooks")
}

val resolvedHooksDirectory =
    providers.exec {
        commandLine("git", "rev-parse", "--git-path", "hooks")
    }.standardOutput.asText.map { hooksPath ->
        file(hooksPath.trim())
    }


extensions.configure<GitHooksExtension>("gitHooks") {
    setHooks(
        mapOf(
            "pre-commit" to "spotlessApply checkstyleMain ciQuality startupSmokeTest test",
            "pre-push" to "ciTest",
        ),
    )
    hooksDirectory.set(layout.dir(resolvedHooksDirectory))
    setGradleCommand("./gradlew")
}
