// :core:model [pure JVM] - Shared value types and enums. Holds the pure models moved from :app in E01,
// and since E02 the storage contracts (Profile, ProfileScope, repository interfaces) that :core:data implements.
plugins { id("enmath.jvm.library") }

dependencies {
    api(libs.kotlinx.coroutines.core) // Flow in the repository contracts; multiplatform-ready
}
