package com.ahmadmol.enmath.core.navigation

/** Feature modules of ARCHITECTURE_PLAN section 2. Navigation keys per area arrive with Navigation 3 (AD-05). */
enum class FeatureArea(val modulePath: String) {
    ENTRY(":feature:entry"),
    HOME(":feature:home"),
    CURRICULUM(":feature:curriculum"),
    PLAYER(":feature:player"),
    ASSESSMENT(":feature:assessment"),
    REVIEW(":feature:review"),
    GAMES(":feature:games"),
    TOOLS(":feature:tools"),
    PROGRESS(":feature:progress"),
    PLANNER(":feature:planner"),
    PROFILE(":feature:profile"),
    TEACHER(":feature:teacher"),
}
