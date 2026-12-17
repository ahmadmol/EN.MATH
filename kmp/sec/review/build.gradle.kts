import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kmp)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "com.ahmadmol.enmath.l3.sec.review"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        
        compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaBytecode.get())) }
    }
    jvm("desktop") { compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaBytecode.get())) } }
    compilerOptions { freeCompilerArgs.addAll("-Xexpect-actual-classes", "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi") }
    sourceSets {
        commonMain.dependencies {
            api(project(":core"))
            api(project(":math"))
            api(project(":ex"))
            implementation(project(":sec:player"))  // smart review plays its questions in the real player
        }
        val desktopMain by getting {
            dependencies {
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("l3.out", rootProject.layout.projectDirectory.dir("build").asFile.absolutePath)
    providers.gradleProperty("l3only").orNull?.let { systemProperty("l3.only", it) }
    providers.gradleProperty("l3dark").orNull?.let { systemProperty("l3.dark", it) }
    providers.gradleProperty("l3states").orNull?.let { systemProperty("l3states", it) }
    maxHeapSize = "1g"
    outputs.upToDateWhen { false }
}
