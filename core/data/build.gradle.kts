// :core:data [Android] - Room, DataStore, repositories and LegacyImporter (E02).
plugins {
    id("enmath.android.library")
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
}

android {
    namespace = "com.ahmadmol.enmath.core.data"
    testOptions.unitTests.isIncludeAndroidResources = true
    // MigrationTestHelper reads the exported schema files as test assets.
    sourceSets.getByName("test").assets.srcDir("$projectDir/schemas")
}

// AC-E02-01: every schema version is exported and kept in Git; migrations are tested against these files.
room3 { schemaDirectory("$projectDir/schemas") }

dependencies {
    api(project(":core:model"))
    implementation(project(":core:common"))
    implementation(project(":core:gamification"))
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(project(":core:testing"))
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.room3.testing)
}
