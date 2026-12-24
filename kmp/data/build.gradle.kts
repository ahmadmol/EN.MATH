import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :data: local storage (SQLDelight). Implements the Store contract that :core declares; the app's composition root injects it.
plugins {
    alias(libs.plugins.kmp)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.sqldelight)
}

kotlin {
    android {
        namespace = "com.ahmadmol.enmath.l3.data"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaBytecode.get())) }
    }
    jvm("desktop") { compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaBytecode.get())) } }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
        }
        androidMain.dependencies { implementation(libs.sqldelight.android) }
        val desktopMain by getting { dependencies { implementation(libs.sqldelight.jvm) } }
        val desktopTest by getting { dependencies { implementation(kotlin("test")) } }
    }
}

sqldelight {
    databases {
        create("L3Db") { packageName.set("com.ahmadmol.enmath.l3.data.db") }
        // the questions, apart from the student's data: rebuilt from the bundled content, so it needs no migrations
        create("ContentDb") { packageName.set("com.ahmadmol.enmath.l3.data.content"); srcDirs.setFrom("src/commonMain/content") }
    }
}
