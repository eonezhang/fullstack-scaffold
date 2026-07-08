  import org.gradle.api.artifacts.component.ModuleComponentIdentifier
  import org.gradle.jvm.JvmLibrary
  import org.gradle.language.base.artifact.SourcesArtifact

  gradle.projectsEvaluated {
      allprojects {
          configurations
              .matching { it.isCanBeResolved }
              .forEach { cfg ->
                  try {
                      val componentIds = cfg.incoming.resolutionResult
                          .allComponents
                          .mapNotNull { it.id as? ModuleComponentIdentifier }

                      if (componentIds.isNotEmpty()) {
                          dependencies.createArtifactResolutionQuery()
                              .forComponents(componentIds)
                              .withArtifacts(JvmLibrary::class.java, SourcesArtifact::class.java)
                              .execute()
                      }
                  } catch (_: Exception) {
                      // ignore non-JVM or incompatible configurations
                  }
              }
      }
  }