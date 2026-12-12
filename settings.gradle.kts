pluginManagement {
    includeBuild("build-logic")
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (providers.gradleProperty("g9Render").orNull == "true") {
            providers.gradleProperty("g9RenderRepo").orNull?.let { mirror -> maven { url = uri(mirror) } }
        }
        google(); mavenCentral()
    }
}
rootProject.name = "EN.MATH"
include(":app")
include(":macrobenchmark")

// E01 module skeleton (ARCHITECTURE_PLAN §2). Screens stay in :app until G-D3 (strangler, AD-10).
include(":core:common")
include(":core:content")
include(":core:data")
include(":core:designsystem")
include(":core:gamification")
include(":core:learning")
include(":core:math")
include(":core:model")
include(":core:navigation")
include(":core:testing")
include(":core:ui")
include(":feature:assessment")
include(":feature:curriculum")
include(":feature:entry")
include(":feature:games")
include(":feature:home")
include(":feature:planner")
include(":feature:player")
include(":feature:profile")
include(":feature:progress")
include(":feature:review")
include(":feature:teacher")
include(":feature:tools")
