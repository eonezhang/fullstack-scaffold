import org.gradle.api.artifacts.VersionCatalogsExtension

/*
 * Reactive Spring Cloud Gateway application convention.
 *
 * Gateway modules share the executable Spring Boot, Java quality, testing,
 * and Docker defaults, but intentionally do not receive MVC, JPA, Flyway, or
 * application-domain dependencies.
 */
pluginManager.apply("spring-boot-application-conventions")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("implementation", libs.findLibrary("spring-cloud-starter-gateway-server-webflux").get())
    add("implementation", libs.findLibrary("spring-boot-starter-security").get())
    add("implementation", libs.findLibrary("spring-boot-starter-oauth2-client").get())
    add("implementation", libs.findLibrary("spring-boot-starter-data-redis").get())
    add("implementation", libs.findLibrary("spring-session-data-redis").get())

    add("testImplementation", libs.findLibrary("spring-security-test").get())
}
