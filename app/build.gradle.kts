// Opt-in host rendering only. No screenshot engine enters the installed application.
buildscript {
    if (gradle.startParameter.projectProperties["g9Render"] == "true") {
        repositories { google(); mavenCentral() }
        dependencies { classpath("com.android.compose.screenshot:screenshot-test-gradle-plugin:0.0.1-alpha16") }
    }
}

plugins {
    id("enmath.android.application")
    id("enmath.compose")
    alias(libs.plugins.roborazzi)
}

// E01: baselines live in the repo; `test` verifies them, -Proborazzi.test.record=true re-records.
roborazzi { outputDir.set(file("src/test/screenshots")) }

val g9Render = providers.gradleProperty("g9Render").orNull == "true"
val qaDataBuildTypes = setOf("debug", "w1Qa")
// Keep verification usable on a full workspace drive without deleting existing artifacts.
providers.gradleProperty("qaBuildDir").orNull?.let { layout.buildDirectory.set(file(it)) }

android {
    if (g9Render) experimentalProperties["android.experimental.enableScreenshotTest"] = true
    namespace = "com.ahmadmol.enmath"
    defaultConfig {
        applicationId = "com.ahmadmol.enmath"
        versionCode = 8
        versionName = "1.1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        val release = getByName("release") {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        create("benchmark") {
            initWith(release)
            applicationIdSuffix = ".benchmark"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            proguardFiles("proguard-benchmark.pro")
            testProguardFiles("proguard-instrumentation.pro")
        }
        create("w1Qa") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".w1qa"
            versionNameSuffix = "-w1qa"
            matchingFallbacks += listOf("debug")
        }
    }
    testBuildType = "benchmark"
    sourceSets.getByName("debug").java.srcDir("src/uiFixtures/kotlin")
    // S00: QA-only jank probe (exported receiver) never compiled into release; release has a no-op stub.
    listOf("debug", "w1Qa", "benchmark").forEach { sourceSets.getByName(it).java.srcDir("src/qaProbe/java") }
    // E02 (DECISIONS 2026-12-09, decision 3): QA-only profile data screen (export, import, delete). debug and w1Qa
    // only, never release or benchmark. Its manifest joins the same build types in `onVariants` below.
    qaDataBuildTypes.forEach { sourceSets.getByName(it).java.srcDir("src/qaData/kotlin") }
    // QA-only question banks (unreviewed G9 draft bank): debug and w1Qa, never release or benchmark (R-PRD-05).
    qaDataBuildTypes.forEach { sourceSets.getByName(it).assets.srcDir("src/qaContent/assets") }
    sourceSets.getByName("androidTest").java.srcDir("src/uiFixtures/kotlin")
    // E01 (B-01): the Robolectric host journeys are part of the normal `test` task; no flag needed.
    testOptions.unitTests.isIncludeAndroidResources = true
    sourceSets.getByName("testDebug").java.srcDir("src/hostQa/kotlin")
    sourceSets.getByName("testRelease").java.srcDir("src/hostQaRelease/kotlin")
    bundle { language { enableSplit = false } }
}

if (g9Render) apply(plugin = "com.android.compose.screenshot")

if (g9Render) {
    // AGP 8.9 exposes the SDK stub jar as bootClasspath. The current standalone renderer
    // needs Layoutlib's rewritten framework classes (_Original_Build etc.) ahead of it.
    val framework = configurations.create("g9RenderFramework")
    dependencies.add(framework.name, libs.layoutlib)
    tasks.matching { it.name.endsWith("ScreenshotTest") }.configureEach {
        val getter = javaClass.methods.find { it.name == "getTestEngineInput" && it.parameterCount == 0 }
        if (getter != null) {
            val input = getter.invoke(this)
            val files = input.javaClass.getMethod("getLayoutlibClassPath").invoke(input) as org.gradle.api.file.ConfigurableFileCollection
            val existing = files.from.toList()
            files.setFrom(framework, existing)
        }
    }
}

// QA-only version codes allow an isolated baseline -> final upgrade without uninstalling.
androidComponents.onVariants(androidComponents.selector().withBuildType("w1Qa")) { variant ->
    variant.outputs.forEach { output ->
        output.versionCode.set(providers.gradleProperty("w1QaVersionCode").map(String::toInt).orElse(2))
    }
}

// E02: the QA data screen's manifest (one exported activity) joins only the build types that compile its code.
androidComponents.onVariants { variant ->
    if (variant.buildType in qaDataBuildTypes) variant.sources.manifests.addStaticManifestFile("src/qaData/AndroidManifest.xml")
}

dependencies {
    // Pure code moved out of :app in E01 (packages unchanged).
    implementation(project(":core:model"))
    implementation(project(":core:math"))
    implementation(project(":core:gamification"))
    implementation(project(":core:common")) // ArabicMojibake (moved in E02 for the LegacyImporter, B-03)
    implementation(project(":core:data")) // E02: Room, DataStore, LegacyImporter, gems ledger (SQLiteLocalGems)
    testImplementation(project(":core:testing")) // legacy-v1 fixtures (B-04)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.profileinstaller) // installs src/main/baseline-prof.txt on sideloaded installs
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    add("benchmarkImplementation", libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    if (g9Render) add("screenshotTestImplementation", libs.screenshot.validation.api)
}
