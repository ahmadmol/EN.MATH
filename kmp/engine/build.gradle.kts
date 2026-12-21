import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :engine - the maths engine (parse, simplify, solve, grade, calculus, graph, steps) from the legacy
// :core:math on main, moved unchanged. Pure Kotlin on the JVM (java.math.BigDecimal / BigInteger), so it targets
// Android and desktop only, the two targets this app has. Messages load from commonMain/resources.
plugins {
    alias(libs.plugins.kmp)
    alias(libs.plugins.android.kmp)
}

kotlin {
    android {
        namespace = "com.ahmadmol.enmath.engine"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaBytecode.get())) }
    }
    jvm("desktop") { compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaBytecode.get())) } }
    sourceSets {
        val desktopTest by getting {
            dependencies {
                implementation(kotlin("test-junit"))
                implementation("junit:junit:4.13.2")
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    maxHeapSize = "1g"
    val keys = listOf("oracle.export", "oracle.seed", "oracle.count", "golden.record")
    keys.forEach { key -> providers.systemProperty(key).orNull?.let { systemProperty(key, it) } }
}
