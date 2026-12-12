// Feature module: Android library + Compose. Depends on core:* only; feature->feature is
// rejected by the :checkModuleBoundaries task (ARCHITECTURE_PLAN section 2).
run {
    pluginManager.apply("enmath.android.library")
    pluginManager.apply("enmath.compose")
}

dependencies {
    add("implementation", project(":core:model"))
    add("implementation", project(":core:designsystem"))
    add("implementation", project(":core:navigation"))
    add("implementation", libs.findLibrary("androidx-compose-ui").get())
    add("implementation", libs.findLibrary("androidx-compose-material3").get())
}
