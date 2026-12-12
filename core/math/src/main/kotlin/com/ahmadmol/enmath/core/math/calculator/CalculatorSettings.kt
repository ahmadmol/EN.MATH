package com.ahmadmol.enmath.core.math.calculator

import com.ahmadmol.enmath.core.model.StudyStage

/** Unit of angles for sin, cos, tan and for the results of asin, acos, atan. An explicit `°` is always degrees. */
enum class AngleUnit { DEG, RAD }

/** EXACT shows fractions, radicals, π and e when the result has such a form; DECIMAL always shows the rounded decimal. */
enum class DisplayMode { EXACT, DECIMAL }

/**
 * Settings of the scientific calculator.
 * @property decimals number of digits after the decimal point in the displayed decimal (0..20); internal values keep
 * 34 significant digits.
 * @property fixed keep trailing zeros (`2.50` with 2 decimals) instead of trimming them (`2.5`).
 */
data class CalculatorSettings(
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val stage: StudyStage = StudyStage.G9,
    val display: DisplayMode = DisplayMode.EXACT,
    val decimals: Int = 10,
    val fixed: Boolean = false
) {
    init {
        require(decimals in 0..MAX_DECIMALS) { "decimals must be in 0..$MAX_DECIMALS" }
    }

    companion object {
        const val MAX_DECIMALS = 20

        /** Grade 9 works in degrees; the Baccalaureate in radians. */
        fun forStage(stage: StudyStage): CalculatorSettings =
            CalculatorSettings(angleUnit = if (stage == StudyStage.G9) AngleUnit.DEG else AngleUnit.RAD, stage = stage)
    }
}
