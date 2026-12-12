// Android library module (core:data, core:designsystem, core:ui, feature:*).
run {
    pluginManager.apply("com.android.library")
    pluginManager.apply("org.jetbrains.kotlin.android")
}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    configureAndroidCommon(this)
    testOptions.targetSdk = libs.int("targetSdk")
    lint.targetSdk = libs.int("targetSdk")
}

dependencies {
    add("testImplementation", libs.findLibrary("junit").get())
}
