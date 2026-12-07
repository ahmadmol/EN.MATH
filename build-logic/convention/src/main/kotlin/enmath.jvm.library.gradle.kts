// Pure Kotlin/JVM module (no android.*). Ready for a later kotlin("multiplatform") switch.
run {
    pluginManager.apply("java-library")
    pluginManager.apply("org.jetbrains.kotlin.jvm")
}

configurePureJvm()

dependencies {
    add("testImplementation", libs.findLibrary("junit").get())
}
