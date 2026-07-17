pluginManager.apply("java-common-conventions")
pluginManager.apply("java-library")

/*
 * Library convention for reusable Java modules.
 *
 * The java-library plugin provides api / implementation dependency separation.
 *
 * Consuming modules should declare dependencies using:
 *
 * dependencies {
 *     api(...)
 *     implementation(...)
 *     testImplementation(...)
 * }
 *
 * Use api only for dependencies that are part of the module's public contract.
 * Prefer implementation for internal dependencies.
 */
