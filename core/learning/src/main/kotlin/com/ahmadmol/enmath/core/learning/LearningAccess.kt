package com.ahmadmol.enmath.core.learning

/**
 * R-PRD-01 as code: core learning activities never depend on hearts, energy or gems.
 * E05 extends this module with the exercise, path and mastery engines.
 */
enum class LearningActivity(val core: Boolean) {
    EXPLANATION(true),
    PRACTICE(true),
    MISTAKE_REVIEW(true),
    CURRICULUM_PATH(true),
    OPTIONAL_CHALLENGE(false),
}

object LearningAccess {
    /** Gems are never a gate (R-PRD-06); the parameter exists so callers cannot pass them by accident elsewhere. */
    @Suppress("UNUSED_PARAMETER")
    fun allowed(activity: LearningActivity, energy: Int, gems: Int): Boolean = activity.core || energy > 0
}
