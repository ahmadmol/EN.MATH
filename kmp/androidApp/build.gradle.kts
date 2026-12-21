plugins {
    alias(libs.plugins.android.app)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.ahmadmol.enmath.android"
    // Compose 1.13 needs API 37.1 to compile against
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "com.ahmadmol.enmath"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 300
        versionName = "3.0.0-l3"
    }
    buildTypes {
        getByName("debug") {
            // phone QA: installed as an update of the app on the test phone (com.ahmadmol.enmath.l3, same debug key),
            // keeping its data; adds the character lab (src/debug)
            applicationIdSuffix = ".l3"
            versionNameSuffix = "-debug"
        }
        getByName("release") {
            isDebuggable = false
            isMinifyEnabled = true      // R8: shrink, optimise, obfuscate
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // test release: signed with the local debug key until the store key is added, and installed beside the
            // existing EN.MATH app (com.ahmadmol.enmath) instead of replacing it or touching its data
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".l3"
            versionNameSuffix = "-qa"
        }
    }
    lint { checkReleaseBuilds = false }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaBytecode.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaBytecode.get())
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":data"))  // the composition root injects the device store (specs/profile-persistence.md)
    implementation(libs.android.activity)
}
