// Enables Compose on an Android application or library module that already applied its base plugin.
pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

extensions.configure<com.android.build.api.dsl.CommonExtension<*, *, *, *, *, *>>("android") {
    buildFeatures.compose = true
}

dependencies {
    val bom = platform(libs.findLibrary("androidx-compose-bom").get())
    add("implementation", bom)
    add("testImplementation", bom)
    // The Compose compiler needs the runtime on every module it compiles (E01: empty library modules have no other Compose dependency).
    add("implementation", libs.findLibrary("androidx-compose-runtime").get())
}
