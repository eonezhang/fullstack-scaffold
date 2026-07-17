import cn.tripcrm.build.buildlogic.docker.DockerConventionExtension

pluginManager.apply("java-common-conventions")
pluginManager.apply("docker-conventions")
pluginManager.apply("application")

/*
 * Application convention for executable Java modules.
 *
 * The consuming module owns application-specific details such as:
 *
 * application {
 *     mainClass.set("com.example.app.Main")
 * }
 *
 * This convention intentionally does not hardcode a main class because the
 * scaffold may be used for different application modules.
 */

extensions.configure<DockerConventionExtension>("dockerImage") {
    baseImageName.convention("java")
}
