// :core:designsystem [Android] - Design tokens, theme and components (I01, after G-D3).
plugins {
    id("enmath.android.library")
    id("enmath.compose")
}

android { namespace = "com.ahmadmol.enmath.core.designsystem" }

dependencies {
    implementation(project(":core:model"))
}
