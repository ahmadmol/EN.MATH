package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.grade.exam.ExamGrader
import com.ahmadmol.enmath.core.math.grade.exam.MarkScheme
import com.ahmadmol.enmath.core.math.grade.exam.Part
import com.ahmadmol.enmath.core.math.grade.exam.PartReason
import com.ahmadmol.enmath.core.math.grade.exam.PartSpec
import com.ahmadmol.enmath.core.math.grade.exam.StepMark
import com.ahmadmol.enmath.core.math.grade.exam.Submission
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.model.StudyStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Review round 2: student notation, copied questions, antiderivatives and stage-aware hints (GRADING_POLICY.md). */
class GradeNotationTest {
    private fun set(expected: String, student: String, problem: String? = null) =
        Grader.check(AnswerSpec.SolutionSet(expected, problem = problem), student)

    // ---- MJ-04, MJ-05, MJ-10: set notation and connectives ----

    @Test fun conditionsAndSetDifferencesAreSolvedAnswers() {
        val notOne = "]-∞, 1[ ∪ ]1, +∞["
        for (s in listOf("x ≠ 1", "1 ≠ x", "ℝ − {1}", "ℝ\\{1}", "ℝ \\ {1}", "R − {1}", "IR-{1}", "x ∈ ℝ − {1}", "]-∞, 1[ U ]1, +∞[")) {
            assertEquals(s, GradeVerdict.CORRECT, set(notOne, s).verdict)
        }
        assertEquals(GradeVerdict.CORRECT, set("]1, 3]", "3 ≥ x > 1").verdict)
        assertEquals(GradeVerdict.CORRECT, set("]1, 3]", "x > 1 و x ≤ 3").verdict)
        assertEquals(GradeVerdict.CORRECT, set("]1, 3]", "x > 1 and x ≤ 3").verdict)
        assertEquals(GradeVerdict.CORRECT, set(notOne, "x < 1 أو x > 1").verdict)
        // «و» between values lists them; between conditions it is an intersection.
        assertEquals(GradeVerdict.CORRECT, set("{1, 2}", "x = 1 و x = 2").verdict)
        assertEquals(GradeVerdict.INCORRECT, set("]-∞, 1[ ∪ ]3, +∞[", "x < 1 و x > 3").verdict)
    }

    @Test fun aCommaListOfConditionsIsAskedAboutOnlyWhenBothReadingsMeanSomething() {
        assertEquals(GradeVerdict.CORRECT, set("]1, 3]", "x > 1, x ≤ 3").verdict)
        assertEquals(GradeVerdict.CORRECT, set("]-∞, 1[ ∪ ]3, +∞[", "x < 1, x > 3").verdict)
        val r = set("]3, +∞[", "x > 1, x > 3")
        assertEquals(GradeVerdict.CLARIFY, r.verdict)
        assertEquals("grade.clarify.connective", r.feedback.key)
        assertEquals(0.0, r.score, 0.0)
    }

    @Test fun aWrongExcludedValueIsNamedInTheHint() {
        val extra = set("]-∞, 1[ ∪ ]1, +∞[", "ℝ")
        assertEquals(GradeVerdict.PARTIAL, extra.verdict)
        assertEquals("grade.set.exclude", extra.feedback.key)
        assertEquals("1", extra.feedback.args["values"])
        val missing = set("ℝ", "ℝ − {1}")
        assertEquals("grade.set.include", missing.feedback.key)
    }

    // ---- SG-4, SG-5, mn-16, mn-17: notations that are asked about ----

    @Test fun englishIntervalsAreAskedAboutWithTheSyrianNotation() {
        val r = set("]2, +∞[", "(2, +∞)")
        assertEquals(GradeVerdict.CLARIFY, r.verdict)
        assertEquals("grade.clarify.interval_notation", r.feedback.key)
        assertEquals("]2, +∞[", r.interpretation)
        assertEquals(GradeVerdict.CORRECT, r.interpreted)
        assertEquals(GradeVerdict.INCORRECT, set("]2, +∞[", "(3, +∞)").interpreted)
        assertTrue(MathText.format(r.feedback.key, Lang.AR, r.feedback.args).contains("]2, +∞["))
    }

    @Test fun spaceSeparatedValuesAndACapitalLetterAreAskedAbout() {
        assertEquals("grade.clarify.separator", set("{2, 3}", "2 3").feedback.key)
        val r = Grader.check(AnswerSpec.Expression("2x+1"), "2X + 1")
        assertEquals(GradeVerdict.CLARIFY, r.verdict)
        assertEquals("grade.clarify.letter_case", r.feedback.key)
    }

    // ---- MJ-06: points ----

    @Test fun theSolutionSetOfASystemIsAPoint() {
        for (s in listOf("S = {(2, 3)}", "{(2, 3)}", "(x, y) = (2, 3)", "(y, x) = (3, 2)", "(2; 3)")) {
            assertEquals(s, GradeVerdict.CORRECT, Grader.check(AnswerSpec.Point("(2, 3)"), s).verdict)
        }
        assertEquals(MisconceptionId.COORDINATE_SWAP, Grader.check(AnswerSpec.Point("(2, 3)"), "S = {(3, 2)}").misconception)
    }

    // ---- MJ-09: decimal comma ----

    @Test fun aDecimalCommaIsReadWhereItCanOnlyBeADecimal() {
        assertEquals(GradeVerdict.CORRECT, Grader.check(AnswerSpec.Number("1.5"), "1,5").verdict)
        assertEquals(GradeVerdict.CORRECT, Grader.check(AnswerSpec.Number("1.5"), "١,٥").verdict)
        assertEquals("grade.clarify.decimal_comma", Grader.check(AnswerSpec.Number("1.5"), "1, 5").feedback.key)
        // In a list the comma separates, unless only the decimal reading has the right count (then it is asked).
        assertEquals(GradeVerdict.CORRECT, set("{1, 5}", "1,5").verdict)
        assertEquals(GradeVerdict.CLARIFY, set("{1.5}", "1,5").verdict)
        assertEquals(GradeVerdict.CORRECT, set("{1.5, 2}", "{1,5 ; 2}").verdict)
        assertEquals(GradeVerdict.CORRECT, Grader.check(AnswerSpec.Point("(1.5, 2)"), "(1,5; 2)").verdict)
    }

    // ---- MJ-08: Δ and labelled lines ----

    @Test fun aLabelledValueIsGradedByItsValue() {
        assertEquals(GradeVerdict.CORRECT, Grader.check(AnswerSpec.Number("25"), "Δ = 25").verdict)
        assertEquals(GradeVerdict.CORRECT, Grader.check(AnswerSpec.Number("1"), "Δ = b² − 4ac = 1").verdict)
        assertEquals(GradeVerdict.INCORRECT, Grader.check(AnswerSpec.Number("25"), "Δ = 24").verdict)
        assertEquals(GradeVerdict.CORRECT, Grader.check(AnswerSpec.Expression("x^2+6x+9"), "A = x² + 6x + 9").verdict)
    }

    @Test fun aDiscriminantStepIsMarkedFromAWorkingLine() {
        val scheme = MarkScheme(
            listOf(
                Part(
                    "a",
                    3.0,
                    PartSpec.fixed(AnswerSpec.SolutionSet("{2, 3}", problem = "x^2-5x+6=0")),
                    steps = listOf(StepMark("delta", 1.0, PartSpec.fixed(AnswerSpec.Number("1"))))
                )
            )
        )
        val r = ExamGrader.grade(scheme, mapOf("a" to Submission("{7}", working = listOf("Δ = 25 − 24 = 1", "x = 7"))))
        assertEquals(listOf("delta"), r.part("a").stepsAwarded)
        assertEquals(1.0, r.part("a").earned, 0.0)
    }

    // ---- MJ-07: FORM-NOT-RESTATEMENT ----

    @Test fun aCopiedQuestionEarnsNothingWithAClearHint() {
        val r = Grader.check(AnswerSpec.Expression("x^2+6x+9", listOf(FormPolicy.Expanded), problem = "(x+3)^2"), "(3 + x)²")
        assertEquals(GradeVerdict.INCORRECT, r.verdict)
        assertEquals(FormPolicy.NotRestatement, r.unmetForm)
        assertEquals("grade.form.not_restatement", r.feedback.key)
        val eq = set("{2, 3}", "0 = x² − 5x + 6", problem = "x^2-5x+6=0")
        assertEquals("grade.form.not_restatement_relation", eq.feedback.key)
        assertEquals(0.0, eq.score, 0.0)
    }

    @Test fun anExamOfCopiedQuestionsScoresZero() {
        val problems = listOf("(x+3)^2" to "x^2+6x+9", "(x-1)^2" to "x^2-2x+1", "(2x+1)^2" to "4x^2+4x+1")
        val scheme = MarkScheme(
            problems.mapIndexed { i, (p, e) ->
                Part("p$i", 2.0, PartSpec.fixed(AnswerSpec.Expression(e, listOf(FormPolicy.Expanded), problem = p)), formCredit = 0.5)
            } + Part("s", 2.0, PartSpec.fixed(AnswerSpec.SolutionSet("]-∞, 2[", problem = "2x-1<3")))
        )
        val subs = problems.mapIndexed { i, (p, _) -> "p$i" to Submission(p) }.toMap() + ("s" to Submission("2x - 1 < 3"))
        val r = ExamGrader.grade(scheme, subs)
        assertEquals(0.0, r.earned, 0.0)
        r.parts.forEach { assertEquals(it.partId, PartReason.INCORRECT, it.reason) }
    }

    // ---- MJ-11: antiderivatives ----

    @Test fun anyAntiderivativeIsAcceptedAndTheDerivativeIsCheckedExactly() {
        val spec = AnswerSpec.Antiderivative("3x^2 - 4x + 1")
        for (s in listOf("x^3 - 2x^2 + x", "x^3 - 2x^2 + x + C", "x^3 - 2x^2 + x + c", "x^3 - 2x^2 + x + 5", "F(x) = x³ − 2x² + x + k")) {
            val r = Grader.check(spec, s)
            assertEquals(s, GradeVerdict.CORRECT, r.verdict)
            assertTrue(s, r.proven)
        }
        val wrong = Grader.check(spec, "x^3 - 2x^2")
        assertEquals(GradeVerdict.INCORRECT, wrong.verdict)
        assertEquals("grade.antiderivative.derivative", wrong.feedback.key)
        val all = AnswerSpec.Antiderivative("3x^2 - 4x + 1", constantRequired = true)
        assertEquals(GradeVerdict.CORRECT, Grader.check(all, "x^3 - 2x^2 + x + c").verdict)
        val bare = Grader.check(all, "x^3 - 2x^2 + x")
        assertEquals(GradeVerdict.CORRECT_BUT_FORM, bare.verdict)
        assertEquals(FormPolicy.ArbitraryConstant, bare.unmetForm)
        assertTrue(all.expectedText.endsWith("+ c"))
    }

    // ---- mn-14, mn-26: hints ----

    @Test fun theSignHintSpeaksOfBracketsOnlyWhenTheProblemHasThem() {
        val plain = set("]2, +∞[", "x > -2", problem = "-2x < -4")
        assertEquals(MisconceptionId.SIGN, plain.misconception)
        assertEquals("grade.misc.sign_plain", plain.feedback.key)
    }

    @Test fun quadraticFormulaHintsFollowTheStudyStage() {
        val spec = AnswerSpec.SolutionSet("{2, 3}", problem = "x^2-5x+6=0")
        val bac = Grader.check(spec, "{-2, -3}")
        assertEquals(MisconceptionId.QUADRATIC_FORMULA_SIGN, bac.misconception)
        assertEquals("grade.misc.qf_sign", bac.feedback.key)
        assertEquals(bac, Grader.check(spec, "{-2, -3}", StudyStage.BAC))
        val g9 = Grader.check(spec, "{-2, -3}", StudyStage.G9)
        assertEquals(MisconceptionId.QUADRATIC_FORMULA_SIGN, g9.misconception)
        assertEquals("grade.misc.qf_sign_g9", g9.feedback.key)
        assertEquals("grade.misc.qf_sign_g9", MathEngine.grade(spec, "{-2, -3}", StudyStage.G9).feedback.key)
    }
}
