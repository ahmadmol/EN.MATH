package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.model.StudyStage

/** One supported problem family. [id] is stable: content (E04) and analytics refer to it. */
data class ScopeItem(
    val id: String,
    val area: String,
    val stages: Set<StudyStage>,
    val methods: List<String> = emptyList(),
    /** Shapes of this family that return `Unsupported` on purpose, written for the UI and reviewers. */
    val outOfScope: List<String> = emptyList(),
    /** Methods for a stage when they differ from [methods] (Grade 9 factors, it does not use the discriminant). */
    val stageMethods: Map<StudyStage, List<String>> = emptyMap(),
    /**
     * Stages for which the curriculum evidence of this item (or of one of its methods) is not established: kept,
     * but listed in `review_needed.tsv` (category curriculum) until a qualified teacher confirms it.
     */
    val unverified: Set<StudyStage> = emptySet()
) {
    /** The methods the engine uses for [stage]. */
    fun methodsFor(stage: StudyStage): List<String> = stageMethods[stage] ?: methods
}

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
        private fun words(s: String) = s.split(' ').filter { it.isNotBlank() }

        private fun item(
            id: String,
            stages: Set<StudyStage>,
            methods: String = "",
            out: String = "",
            g9Methods: String? = null,
            unverified: Set<StudyStage> = emptySet()
        ) = ScopeItem(
            id = id,
            area = id.substringBefore('.'),
            stages = stages,
            methods = words(methods),
            outOfScope = out.split(';').map { it.trim() }.filter { it.isNotEmpty() },
            stageMethods = g9Methods?.let { mapOf(StudyStage.G9 to words(it)) } ?: emptyMap(),
            unverified = unverified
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
                out = "polynomials irreducible over Q; trinomials with radical coefficients",
                // The G9 book factors with a common factor and the three identities; x² + sx + p by two numbers is
                // not shown in it (review_needed.tsv: solve.poly.factor_trinomial).
                unverified = G9
            ),
            item("algebra.rational", G9, methods = "excluded_values cancel common_denominator", out = "several variables"),
            item("solve.linear", BOTH),
            item("solve.linear_inequality", BOTH),
            item(
                "solve.quadratic",
                BOTH,
                methods = "factoring discriminant canonical_form",
                out = "Grade 9: trinomials that do not factor over Q (they need the discriminant)",
                g9Methods = "factoring zero_product square_root",
                unverified = G9
            ),
            item(
                "solve.polynomial",
                BOTH,
                methods = "factoring rational_roots",
                out = "degree 3 or more without rational roots; Grade 9: finding a rational root of a cubic",
                g9Methods = "factoring zero_product"
            ),
            item("solve.rational", BAC, methods = "excluded_values"),
            item(
                "solve.system",
                BOTH,
                methods = "substitution elimination",
                out = "more than 3 unknowns; non-linear systems; Grade 9: 3 unknowns"
            ),
            item("solve.sign_table", BAC, methods = "sign_table"),
            item("solve.exp_log", BAC, methods = "substitution", out = "inequalities quadratic in e^x; sums of ln to combine"),
            item("solve.biquadratic", BAC, methods = "substitution", unverified = BAC),
            item("solve.abs", BAC, out = "|A| = |B|"),
            item("calculus.derivative", BAC, methods = "rules chain", out = "x^x; inverse trig"),
            item(
                "calculus.limit",
                BAC,
                methods = "substitution factor conjugate dominant_term famous_limits growth squeeze",
                out = "L'Hôpital; oscillating limits other than a bounded sin u or cos u times a factor that tends to 0"
            ),
            item(
                "calculus.antiderivative",
                BAC,
                methods = "pattern_table",
                out = "integration by parts; partial fractions with several factors"
            ),
            item("calculus.integral", BAC, methods = "fundamental_theorem area chasles_abs"),
            item("sequence", BAC, methods = "arithmetic geometric recursive limit monotonicity"),
            item("graph.study", BOTH, methods = "domain asymptotes variation_table inflection"),
            item("grade", BOTH, methods = "forms misconceptions mark_scheme interactions")
        )

        private val G9_KEYS = listOf("digits", "+−×÷", "frac", "pow", "sqrt", "cbrt", "abs", "( )", "π", "sin cos tan", "°", "= < ≤ > ≥")
        private val BAC_KEYS = listOf("digits", "+−×÷", "frac", "pow", "sqrt", "abs", "( )", "π", "e", "ln", "exp", "sin cos tan") +
            listOf("∞", "intervals ] [", "∪", "n!", "C(n,k)", "= < ≤ > ≥")

        val CURRENT = SupportedScope(version = 2, items = ITEMS, keypad = mapOf(StudyStage.G9 to G9_KEYS, StudyStage.BAC to BAC_KEYS))
    }
}
