// Android application module: SDK levels, Java/Kotlin targets.
run {
    pluginManager.apply("com.android.application")
    pluginManager.apply("org.jetbrains.kotlin.android")
}

extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
    configureAndroidCommon(this)
    defaultConfig.targetSdk = libs.int("targetSdk")
}
