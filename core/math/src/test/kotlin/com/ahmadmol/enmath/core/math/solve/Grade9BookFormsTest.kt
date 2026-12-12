package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import com.ahmadmol.enmath.core.model.StudyStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Review round 3 (M1, M2, M3, m1), on the review's exact inputs: a Grade 9 student sees the Grade 9 book's forms and
 * methods; the Baccalaureate and the stage-free solver keep their output.
 */
class Grade9BookFormsTest {
    private fun solved(text: String, stage: StudyStage?): Outcome.Solved<Solution> {
        val o = MathEngine.solve(text, stage = stage)
        assertTrue("$text [$stage]: $o", o is Outcome.Solved)
        val s = o as Outcome.Solved
        assertTrue("$text [$stage]: every step verified", StepVerifier.guard(s) is Outcome.Solved)
        return s
    }

    private fun rules(o: Outcome.Solved<Solution>) = o.steps.map { it.ruleId }

    private fun answer(o: Outcome<Solution>) = GoldenSolveTest.answerText(o)

    private val arabic = Regex("[؀-ۿ]")

    private fun assertEnglishHasNoArabic(text: String, o: Outcome.Solved<Solution>) {
        for (s in o.steps) {
            val en = s.explanation.text(Lang.EN) + " | " + s.before.text(Lang.EN) + " | " + s.after.text(Lang.EN)
            assertFalse("$text: $en", arabic.containsMatchIn(en))
        }
    }

    /** Rule ids that only the Grade 9 book forms produce. */
    private val g9Only = setOf(
        "poly.write_squares",
        "poly.factor_difference_squares_ab",
        "poly.reduce_factors",
        "quadratic.square_root_base"
    )

    // ---- M1: first-degree inequalities end with the solved inequality ----

    private val inequalities = listOf(
        Triple("2x − 5 < 3x + 1", "x > −6", "]−6, +∞["),
        Triple("3x − 2 ≥ 5x + 4", "x ≤ −3", "]−∞, −3]"),
        Triple("x/2 − 1 < 1/2", "x < 3", "]−∞, 3["),
        Triple("2x − 5 ≤ 3/2 − 11x", "x ≤ 1/2", "]−∞, 1/2]"),
        Triple("4x − (2x − 1) > 3x + 2", "x < −1", "]−∞, −1["),
        Triple("(x + 4)/3 ≥ 1", "x ≥ −1", "[−1, +∞[")
    )

    @Test fun grade9InequalitiesEndWithTheSolvedFormOfTheBook() {
        val suffix = mapOf('>' to "gt", '≥' to "ge", '<' to "lt", '≤' to "le")
        for ((text, solvedForm, interval) in inequalities) {
            val o = solved(text, StudyStage.G9)
            val last = o.steps.last()
            assertEquals(text, "linear_inequality.solution_g9_" + suffix.getValue(solvedForm[2]), last.ruleId)
            assertTrue(text, last.after is Statement.Relation)
            assertEquals(text, solvedForm, last.after.text())
            val ar = last.explanation.text(Lang.AR)
            assertTrue(ar, "فحلول المتراجحة" in ar && "جميع قيم" in ar)
            for (s in o.steps) {
                for (lang in Lang.entries) {
                    val shown = s.after.text(lang) + " " + s.explanation.text(lang)
                    assertFalse("$text: $shown", "∞" in shown || "S =" in shown || "مجال" in shown)
                }
            }
            // The solution keeps its set.
            assertEquals(text, interval, answer(o))
            assertEnglishHasNoArabic(text, o)
        }
    }

    @Test fun baccalaureateAndNoStageKeepTheIntervalForInequalities() {
        for ((text, _, interval) in inequalities) {
            val none = solved(text, null)
            val bac = solved(text, StudyStage.BAC)
            assertEquals(text, rules(none), rules(bac))
            assertEquals(text, none.steps.map { it.after.text() }, bac.steps.map { it.after.text() })
            assertEquals(text, "linear_inequality.solution", none.steps.last().ruleId)
            assertEquals(text, "S = $interval", none.steps.last().after.text())
            assertTrue(rules(none).none { it.startsWith("linear_inequality.solution_g9") })
        }
    }

    @Test fun theGraderAcceptsTheSolvedInequalityAndTheIntervalFromAGrade9Student() {
        for (expected in listOf("]-6, +∞[", "x > -6")) {
            val spec = AnswerSpec.SolutionSet(expected, problem = "2x - 5 < 3x + 1")
            for (student in listOf("x > -6", "x > −6", "]-6, +∞[", "-6 < x")) {
                assertEquals("$expected / $student", GradeVerdict.CORRECT, MathEngine.grade(spec, student, StudyStage.G9).verdict)
            }
            assertEquals(GradeVerdict.INCORRECT, MathEngine.grade(spec, "x < -6", StudyStage.G9).verdict)
        }
    }

    // ---- M2: the book's methods before expanding ----

    @Test fun grade9UsesTheBookMethodsBeforeExpanding() {
        val cases = listOf(
            Triple(
                "9 − (2x − 1)^2 = 0",
                listOf("poly.factor_difference_squares_ab", "poly.reduce_factors", "poly.zero_product", "poly.solve_each", "poly.solution"),
                "{−1, 2}"
            ),
            Triple("(x − 1)^2 = 4", listOf("quadratic.square_root_base", "poly.solve_each", "poly.solution"), "{−1, 3}"),
            Triple(
                "(2x − 1)^2 − 9 = 0",
                listOf("poly.factor_difference_squares_ab", "poly.reduce_factors", "poly.zero_product", "poly.solve_each", "poly.solution"),
                "{−1, 2}"
            ),
            Triple(
                "(3x + 5)^2 − 4x^2 = 0",
                listOf(
                    "poly.write_squares",
                    "poly.factor_difference_squares_ab",
                    "poly.reduce_factors",
                    "poly.zero_product",
                    "poly.solve_each",
                    "poly.solution"
                ),
                "{−5, −1}"
            ),
            Triple(
                "x(x − 2) + 3(x − 2) = 0",
                listOf("poly.factor_common", "poly.zero_product", "poly.solve_each", "poly.solution"),
                "{−3, 2}"
            )
        )
        for ((text, expectedRules, set) in cases) {
            val o = solved(text, StudyStage.G9)
            assertEquals(text, expectedRules, rules(o))
            assertEquals(text, set, answer(o))
            assertEnglishHasNoArabic(text, o)
        }
    }

    @Test fun theBooksWorkedExampleNamesAAndB() {
        // Book p. 50: 9 − (2x − 1)² = 3² − (2x − 1)², a = 3, b = 2x − 1, then the zero-product property.
        val o = solved("9 − (2x − 1)^2 = 0", StudyStage.G9)
        val factor = o.steps.first()
        val ar = factor.explanation.text(Lang.AR)
        assertTrue(ar, "a = 3" in ar && "b = 2x − 1" in ar)
        // a then b in the book's order, b in its brackets: [3 − (2x − 1)][3 + (2x − 1)] = (4 − 2x)(2 + 2x).
        assertEquals("(3 − (2x − 1))(3 + (2x − 1)) = 0", factor.after.text())
        assertTrue(ar, "(3 − (2x − 1))(3 + (2x − 1))" in ar)
        assertEquals("(4 − 2x)(2 + 2x) = 0", o.steps[1].after.text())
        assertTrue("(4 − 2x)(2 + 2x)" in o.steps[1].explanation.text(Lang.AR))
        assertEquals("4 − 2x = 0 أو 2 + 2x = 0", o.steps[2].after.text())
        assertEquals("4 − 2x = 0 or 2 + 2x = 0", o.steps[2].after.text(Lang.EN))
        val zp = o.steps.first { it.ruleId == "poly.zero_product" }.explanation.text(Lang.AR)
        assertTrue(zp, "الجداء الصفري" in zp)
        // The other forms read in the order they are written.
        val book = mapOf(
            "(2x − 1)^2 − 9 = 0" to listOf("(2x − 1 − 3)(2x − 1 + 3) = 0", "(2x − 4)(2x + 2) = 0", "2x − 4 = 0 أو 2x + 2 = 0"),
            "(3x + 5)^2 − 4x^2 = 0" to listOf(
                "(3x + 5)² − (2x)² = 0",
                "(3x + 5 − 2x)(3x + 5 + 2x) = 0",
                "(x + 5)(5x + 5) = 0",
                "x + 5 = 0 أو 5x + 5 = 0"
            )
        )
        for ((text, rows) in book) {
            assertEquals(text, rows, solved(text, StudyStage.G9).steps.take(rows.size).map { it.after.text() })
        }
        // The common bracket of x(x − 2) + 3(x − 2) is taken out.
        val common = solved("x(x − 2) + 3(x − 2) = 0", StudyStage.G9).steps.first()
        assertEquals("(x − 2)(x + 3) = 0", common.after.text())
        // (A)² = k: A = −√k or A = √k.
        assertEquals("x − 1 = −2 أو x − 1 = 2", solved("(x − 1)^2 = 4", StudyStage.G9).steps.first().after.text())
    }

    @Test fun aSquareEqualToANegativeNumberHasNoSolutionWithTheReason() {
        val o = solved("(x − 1)^2 = −4", StudyStage.G9)
        assertEquals("∅", answer(o))
        assertEquals(listOf("quadratic.square_negative"), rules(o))
    }

    @Test fun baccalaureateAndNoStageKeepTheirMethodsForTheseEquations() {
        for (text in listOf(
            "9 − (2x − 1)^2 = 0",
            "(x − 1)^2 = 4",
            "(2x − 1)^2 − 9 = 0",
            "(3x + 5)^2 − 4x^2 = 0",
            "x(x − 2) + 3(x − 2) = 0"
        )) {
            val none = solved(text, null)
            val bac = solved(text, StudyStage.BAC)
            assertEquals(text, rules(none), rules(bac))
            assertEquals(text, answer(none), answer(bac))
            assertEquals(text, answer(solved(text, StudyStage.G9)), answer(none))
            assertEquals(text, "poly.standard_form", rules(none).first())
            assertTrue(text, rules(none).none { it in g9Only })
        }
    }

    // ---- M3: no trinomial factored without a method ----

    @Test fun grade9RefusesATrinomialWhoseLeadingCoefficientIsNotOne() {
        for (text in listOf("2x^2 + 7x + 3 = 0", "2x^2 + 3x - 2 = 0")) {
            assertEquals(text, "UNSUPPORTED solve.unsupported.stage_g9", answer(MathEngine.solve(text, stage = StudyStage.G9)))
        }
        for (stage in listOf(null, StudyStage.BAC)) {
            assertEquals("{−3, −1/2}", answer(solved("2x^2 + 7x + 3 = 0", stage)))
        }
    }
}
