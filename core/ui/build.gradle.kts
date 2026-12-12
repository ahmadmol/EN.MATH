// :core:ui [Android] - Shared interaction renderers, math keyboard, companion (I-scripts).
plugins {
    id("enmath.android.library")
    id("enmath.compose")
}

android { namespace = "com.ahmadmol.enmath.core.ui" }

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
}
