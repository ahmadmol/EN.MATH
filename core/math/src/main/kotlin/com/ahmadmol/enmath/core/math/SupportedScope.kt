package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.model.StudyStage

/** One supported problem family. [id] is stable: content (E04) and analytics refer to it. */
data class ScopeItem(
    val id: String,
    val area: String,
    val stages: Set<StudyStage>,
    val methods: List<String> = emptyList(),
    /** Shapes of this family that return `Unsupported` on purpose, written for the UI and reviewers. */
    val outOfScope: List<String> = emptyList()
)

/**
 * What the engine supports, read by the UI to choose keypad keys and to word "not supported" (E03 step 10).
 * Kept in step with `ENMATH_PROGRAM/SUPPORTED_SCOPE.md`; a test checks that every solver family is listed.
 */
data class SupportedScope(val version: Int, val items: List<ScopeItem>, val keypad: Map<StudyStage, List<String>>) {
    fun item(id: String): ScopeItem? = items.firstOrNull { it.id == id }

    fun forStage(stage: StudyStage): List<ScopeItem> = items.filter { stage in it.stages }

    companion object {
        private val BOTH = setOf(StudyStage.G9, StudyStage.BAC)
        private val G9 = setOf(StudyStage.G9)
        private val BAC = setOf(StudyStage.BAC)

        /** Methods are space separated; out-of-scope shapes are separated by `;`. */
        private fun item(id: String, stages: Set<StudyStage>, methods: String = "", out: String = "") = ScopeItem(
            id = id,
            area = id.substringBefore('.'),
            stages = stages,
            methods = methods.split(' ').filter { it.isNotBlank() },
            outOfScope = out.split(';').map { it.trim() }.filter { it.isNotEmpty() }
        )

        private val ITEMS = listOf(
            item("parse", BOTH, out = "Arabic letters as variables; matrices; complex numbers"),
            item("calculator", BOTH, methods = "exact decimal deg rad ans memory"),
            item("algebra.arithmetic", G9, methods = "order_of_operations fractions powers"),
            item("algebra.radicals", G9, methods = "simplify collect rationalize conjugate"),
            item("algebra.expand", G9, methods = "distribute identities"),
            item(
                "algebra.factor",
                G9,
                methods = "common_factor identities grouping trinomial",
                out = "polynomials irreducible over Q; trinomials with radical coefficients"
            ),
            item("algebra.rational", G9, methods = "excluded_values cancel common_denominator", out = "several variables"),
            item("solve.linear", BOTH),
            item("solve.linear_inequality", BOTH),
            item("solve.quadratic", BOTH, methods = "discriminant factoring canonical_form"),
            item("solve.polynomial", BOTH, methods = "factoring", out = "degree 3 or more without rational roots"),
            item("solve.rational", BOTH, methods = "excluded_values"),
            item("solve.system", BOTH, methods = "substitution elimination", out = "more than 3 unknowns; non-linear systems"),
            item("solve.sign_table", BOTH, methods = "sign_table"),
            item("solve.exp_log", BAC, methods = "substitution", out = "inequalities quadratic in e^x; sums of ln to combine"),
            item("solve.biquadratic", BOTH, methods = "substitution"),
            item("solve.abs", BOTH, out = "|A| = |B|"),
            item("calculus.derivative", BAC, methods = "rules chain", out = "x^x; inverse trig"),
            item(
                "calculus.limit",
                BAC,
                methods = "substitution factor conjugate dominant_term famous_limits growth",
                out = "L'Hôpital; oscillating limits"
            ),
            item(
                "calculus.antiderivative",
                BAC,
                methods = "pattern_table",
                out = "integration by parts; partial fractions with several factors"
            ),
            item("calculus.integral", BAC, methods = "fundamental_theorem area"),
            item("sequence", BAC, methods = "arithmetic geometric recursive limit monotonicity"),
            item("graph.study", BOTH, methods = "domain asymptotes variation_table inflection"),
            item("grade", BOTH, methods = "forms misconceptions mark_scheme interactions")
        )

        private val G9_KEYS = listOf("digits", "+−×÷", "frac", "pow", "sqrt", "cbrt", "abs", "( )", "π", "sin cos tan", "°", "= < ≤ > ≥")
        private val BAC_KEYS = listOf("digits", "+−×÷", "frac", "pow", "sqrt", "abs", "( )", "π", "e", "ln", "exp", "sin cos tan") +
            listOf("∞", "intervals ] [", "∪", "n!", "C(n,k)", "= < ≤ > ≥")

        val CURRENT = SupportedScope(version = 1, items = ITEMS, keypad = mapOf(StudyStage.G9 to G9_KEYS, StudyStage.BAC to BAC_KEYS))
    }
}
