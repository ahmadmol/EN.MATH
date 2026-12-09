// :core:math [pure JVM] - Math engine (E03). Holds the exact grade-9 answer policy moved from :app in E01.
plugins { id("enmath.jvm.library") }

dependencies {
    api(project(":core:model"))
}
