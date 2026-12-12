// :core:content [pure JVM] - Content schema v2, skill graph and validator (E04).
plugins { id("enmath.jvm.library") }

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:math"))
}
