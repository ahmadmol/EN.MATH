pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "ENMATH-L3"
include(":core", ":engine", ":math", ":ex", ":data", ":shared", ":androidApp")
include(":sec:entry")
include(":sec:home")
include(":sec:learn")
include(":sec:player")
include(":sec:tools")
include(":sec:assess")
include(":sec:review")
include(":sec:plan")
include(":sec:progress")
include(":sec:games")
include(":sec:me")
include(":sec:system")
