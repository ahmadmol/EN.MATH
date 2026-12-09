plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidx.room3) apply false
    id("enmath.module-boundaries")
}

// ktlint, strict (no baseline), on every module except the legacy :app. E02 moves code out of :app into
// core/feature modules, where it must arrive clean. A line-keyed baseline over :app broke on every edit.
val ktlintVersion = libs.versions.ktlint.get()
subprojects {
    if (!buildFile.exists() || path == ":app") return@subprojects
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(ktlintVersion)
        android.set(true)
        filter { exclude { it.file.path.contains("${File.separator}build${File.separator}") } }
    }
}

// One local gate (QA_STRATEGY section 5, AC-G-01): style, lint, every unit test incl. Roborazzi verify,
// module boundaries, build-logic tests and the R8 release build. Run at checkpoints, not on every commit.
tasks.register("ciCheck") {
    group = "verification"
    description = "ktlint, lint (debug+release), all unit and screenshot tests, module boundaries, device-test compile, assembleRelease"
    dependsOn(
        "checkModuleBoundaries",
        gradle.includedBuild("build-logic").task(":convention:test"),
        ":app:assembleRelease",
        ":app:lintRelease",
        ":app:compileBenchmarkAndroidTestKotlin",
        ":macrobenchmark:assembleBenchmark",
    )
    subprojects.filter { it.buildFile.exists() }.forEach { dependsOn("${it.path}:check") }
}
