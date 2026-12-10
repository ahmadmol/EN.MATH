package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.model.StudyStage
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MJ-02 (review round 2): stage-aware methods. For a Grade 9 student the solver factors and uses the zero-product
 * property (خاصية الجداء الصفري), never the discriminant; families not found in the Grade 9 book are refused with
 * `solve.unsupported.stage_g9*`. Without a stage, or for the Baccalaureate, the choice is unchanged.
 */
class StageMethodsTest {
    private fun solved(text: String, stage: StudyStage?): Outcome.Solved<Solution> {
        val o = MathEngine.solve(text, stage = stage)
        assertTrue("$text [$stage]: $o", o is Outcome.Solved)
        return o as Outcome.Solved
    }

    private fun answer(o: Outcome<Solution>) = GoldenSolveTest.answerText(o)

    private fun rules(o: Outcome.Solved<Solution>) = o.steps.map { it.ruleId }

    private fun usesDiscriminant(o: Outcome.Solved<Solution>) =
        rules(o).any { it.startsWith("quadratic.delta") || it.startsWith("quadratic.two_roots") || it.startsWith("quadratic.canonical") } ||
            o.steps.any { "Δ" in it.explanation.text(Lang.AR) }

    @Test fun grade9FactorsAndUsesTheZeroProductProperty() {
        for ((text, expected) in listOf(
            "x^2 - 5x + 6 = 0" to "{2, 3}",
            "2x^2 + 3x - 2 = 0" to "{−2, 1/2}",
            "x^2 - 2x - 8 = 0" to "{−2, 4}",
            "x^2 - 9 = 0" to "{−3, 3}",
            "x^2 - 6x + 9 = 0" to "{3}",
            "3x^2 - 12x = 0" to "{0, 4}",
            "(x - 1)(x + 2)(x - 3) = 0" to "{−2, 1, 3}",
            "x^3 - 4x = 0" to "{−2, 0, 2}",
            "(3x + 5)^2 - 4x^2 = 0" to "{−5, −1}",
            "9 - (2x - 1)^2 = 0" to "{−1, 2}"
        )) {
            val o = solved(text, StudyStage.G9)
            assertEquals(text, expected, answer(o))
            assertFalse("$text: G9 must not use the discriminant: ${rules(o)}", usesDiscriminant(o))
            if (o.value.answer.text().count { it == ',' } >= 1) {
                assertTrue("$text: ${rules(o)}", "poly.zero_product" in rules(o))
                val zp = o.steps.first { it.ruleId == "poly.zero_product" }.explanation.text(Lang.AR)
                assertTrue(zp, "خاصية الجداء الصفري" in zp)
            }
        }
    }

    @Test fun grade9SolvesXSquaredEqualsAWithoutTheDiscriminant() {
        val o = solved("x^2 = 11", StudyStage.G9)
        assertEquals("{−√11, √11}", answer(o))
        assertFalse(usesDiscriminant(o))
        assertEquals("∅", answer(solved("x^2 + 4 = 0", StudyStage.G9)))
    }

    @Test fun baccalaureateAndNoStageKeepTheirChoice() {
        for (stage in listOf(null, StudyStage.BAC)) {
            val o = solved("x^2 - 5x + 6 = 0", stage)
            assertTrue(rules(o).toString(), "quadratic.delta" in rules(o))
            // Obvious factoring stays factoring.
            assertFalse(usesDiscriminant(solved("x^2 - 9 = 0", stage)))
            assertFalse(usesDiscriminant(solved("x^2 - 6x + 9 = 0", stage)))
            assertEquals("{1 − √2, 1 + √2}", answer(solved("x^2 - 2x - 1 = 0", stage)))
        }
    }

    @Test fun grade9RefusesTheDiscriminantAndTheFamiliesOutsideItsBook() {
        fun refused(text: String, key: String, method: Method? = null) {
            val o = MathEngine.solve(text, method = method, stage = StudyStage.G9)
            assertEquals(text, "UNSUPPORTED solve.unsupported.$key", answer(o))
        }
        refused("x^2 - 2x - 1 = 0", "stage_g9_quadratic")
        refused("x^2 + x + 1 = 0", "stage_g9_quadratic")
        refused("(x^2 + x + 1)(x - 1) = 0", "stage_g9_quadratic")
        refused("x^2 - 5x + 6 = 0", "stage_g9_method", Method.DISCRIMINANT)
        refused("x^2 - 5x + 6 = 0", "stage_g9_method", Method.CANONICAL_FORM)
        refused("-x^2 + 4 < 0", "stage_g9")
        refused("(x - 1)(x + 2) >= 0", "stage_g9")
        refused("1/(x - 1) = 2", "stage_g9")
        refused("(x + 1)/(x - 2) <= 0", "stage_g9")
        refused("|x - 1| = 2", "stage_g9")
        refused("x^4 - 5x^2 + 4 = 0", "stage_g9")
        refused("x^3 - 6x^2 + 11x - 6 = 0", "stage_g9")
        refused("x + y + z = 6; x - y = 0; y + z = 4", "stage_g9")
        refused("e^x = 2", "stage_g9")
    }

    @Test fun grade9KeepsLinearProblemsAndTwoByTwoSystems() {
        assertEquals("{3}", answer(solved("2x - 1 = 5", StudyStage.G9)))
        assertEquals("]3, +∞[", answer(solved("2x - 1 > 5", StudyStage.G9)))
        assertEquals("(1, 1)", answer(solved("x + y = 2; x - y = 0", StudyStage.G9)))
    }

    /** Random quadratics a(x − r)(x − s) expanded: G9 factors them, with the same answer as the stage-free solver. */
    @Test fun randomFactorableQuadraticsAreFactoredInGrade9() {
        val rnd = Random(902)
        repeat(200) {
            val a = listOf(1, 1, 1, 2, -1, 3)[rnd.nextInt(6)]
            val r = rnd.nextInt(-9, 10)
            val s = rnd.nextInt(-9, 10)
            val b = -a * (r + s)
            val c = a * r * s
            val text = "${a}x^2 + ($b)x + ($c) = 0"
            val g9 = solved(text, StudyStage.G9)
            assertFalse("$text: ${rules(g9)}", usesDiscriminant(g9))
            assertEquals(text, answer(MathEngine.solve(text)), answer(g9))
        }
    }

    @Test fun scopeListsTheStageMethods() {
        val scope = MathEngine.supportedScope()
        val g9 = scope.forStage(StudyStage.G9).map { it.id }
        for (id in listOf("solve.sign_table", "solve.rational", "solve.abs", "solve.biquadratic", "solve.exp_log")) {
            assertFalse(id, id in g9)
        }
        val quadratic = scope.item("solve.quadratic")!!
        assertFalse("discriminant" in quadratic.methodsFor(StudyStage.G9))
        assertTrue("discriminant" in quadratic.methodsFor(StudyStage.BAC))
        assertTrue(StudyStage.G9 in quadratic.unverified)
        assertTrue(StudyStage.BAC in scope.item("solve.biquadratic")!!.unverified)
    }
}
