// :core:data [Android] - Room, DataStore, repositories and LegacyImporter (E02).
plugins {
    id("enmath.android.library")
}

android { namespace = "com.ahmadmol.enmath.core.data" }

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:common"))
}
