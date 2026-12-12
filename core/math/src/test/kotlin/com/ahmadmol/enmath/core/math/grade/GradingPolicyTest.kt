package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.grade.exam.ExamGrader
import com.ahmadmol.enmath.core.math.grade.exam.FollowThroughGuard
import com.ahmadmol.enmath.core.math.grade.exam.Forfeit
import com.ahmadmol.enmath.core.math.grade.exam.MarkScheme
import com.ahmadmol.enmath.core.math.grade.exam.Part
import com.ahmadmol.enmath.core.math.grade.exam.PartReason
import com.ahmadmol.enmath.core.math.grade.exam.PartSpec
import com.ahmadmol.enmath.core.math.grade.exam.StepMark
import com.ahmadmol.enmath.core.math.grade.exam.Submission
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.grade.misconception.Misconceptions
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** One test (or more) per rule of ENMATH_PROGRAM/GRADING_POLICY.md. */
class GradingPolicyTest {
    private fun number(v: String) = PartSpec.fixed(AnswerSpec.Number(v))

    /** `{dep} + k` as a number spec. */
    private fun plus(dep: String, k: Int) = PartSpec { d -> AnswerSpec.Number(PartSpec.fill("{$dep} + $k", d)) }

    // ---- CLARIFY-ONLY-AMBIGUOUS ----

    @Test fun ambiguousInputIsClarifiedWhateverItsLiteralReadingIsWorth() {
        // Both readings of 1/2x: the literal one (x/2) and the other one (1/(2x)).
        for (expected in listOf("x/2", "1/(2x)", "x+7")) {
            val r = Grader.check(AnswerSpec.Expression(expected), "1/2x")
            assertEquals(expected, GradeVerdict.CLARIFY, r.verdict)
            assertTrue(r.warnings.isNotEmpty())
            assertEquals(0.0, r.score, 0.0)
        }
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Number("2"), "12/2(3)").verdict)
        // The notation is what counts: 12/2(1) is 6 either way, and is still sent back for brackets.
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Number("6"), "12/2(1)").verdict)
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.SolutionSet("{1/2}"), "x = 1/2x").verdict)
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Point("(3, 1)"), "(6/2(1), 1)").verdict)
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Values(listOf("3", "1")), "6/2(1), 1").verdict)
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Expression("√2·x"), "√2x").verdict)
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Expression("e^(2x)"), "e^2x").verdict)
    }

    @Test fun unusualButUnambiguousInputIsGradedNormally() {
        val cases = mapOf(
            "x+1" to listOf("x++1", "x + 1", "x+١", "(x)+(1)", "1+x"),
            "x/6" to listOf("x÷6", "x/6", "(1/6)x", "x·(1/6)"),
            "2x" to listOf("x×2", "2*x", "2·x")
        )
        for ((expected, inputs) in cases) {
            for (t in inputs) {
                val r = Grader.check(AnswerSpec.Expression(expected), t)
                assertNotEquals("$t", GradeVerdict.CLARIFY, r.verdict)
                assertEquals("$t", GradeVerdict.CORRECT, r.verdict)
            }
        }
    }

    @Test fun textThatDoesNotParseIsUnreadableNotClarify() {
        for (t in listOf("x+", "(x+1", "2*$", "س+1")) {
            assertEquals(t, GradeVerdict.UNREADABLE, Grader.check(AnswerSpec.Expression("x+1"), t).verdict)
        }
    }

    // ---- CLARIFY-FREE (exam) ----

    @Test fun anAmbiguousAnswerIsPendingAndCostsNoMarks() {
        val scheme = MarkScheme(listOf(Part("a", 2.0, number("2")), Part("b", 1.0, number("1"))))
        // 12/2(3) reads as 18 or as 2.
        val r = ExamGrader.grade(scheme, mapOf("a" to Submission("12/2(3)"), "b" to Submission("1")))
        assertEquals(PartReason.CLARIFY, r.part("a").reason)
        assertTrue(r.part("a").pending)
        assertFalse(r.isFinal)
        assertEquals(listOf("a"), r.pending)
        assertEquals(0.0, r.lost, 0.0)
        // After clarification the part is graded as if it had been written clearly in the first place.
        val clarified = ExamGrader.grade(scheme, mapOf("a" to Submission("12/(2*3)"), "b" to Submission("1")))
        assertTrue(clarified.isFinal)
        assertEquals(3.0, clarified.earned, 0.0)
        val other = ExamGrader.grade(scheme, mapOf("a" to Submission("(12/2)*3"), "b" to Submission("1")))
        assertEquals(1.0, other.earned, 0.0)
        assertEquals(2.0, other.lost, 0.0)
    }

    @Test fun stepMarksDoNotHideAnAmbiguousAnswer() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 2.0, number("6"), steps = listOf(StepMark("12/2", 1.0, PartSpec.fixed(AnswerSpec.Number("12/2")))))
            )
        )
        val r = ExamGrader.grade(scheme, mapOf("a" to Submission("12/2(1)", working = listOf("12/2"))))
        assertEquals(PartReason.CLARIFY, r.part("a").reason)
        assertEquals(0.0, r.lost, 0.0)
    }

    @Test fun anAmbiguousWorkingLineIsClarifiedOnlyWhenAStepMarkIsAtStake() {
        val scheme = MarkScheme(
            listOf(
                Part(
                    "a",
                    2.0,
                    PartSpec.fixed(AnswerSpec.SolutionSet("{2}")),
                    steps = listOf(StepMark("2x = 4", 1.0, PartSpec.fixed(AnswerSpec.EquivalentRelation("2x = 4"))))
                )
            )
        )
        val wrong = ExamGrader.grade(scheme, mapOf("a" to Submission("x = 3", working = listOf("4/2x = 1"))))
        assertEquals(PartReason.CLARIFY, wrong.part("a").reason)
        assertFalse(wrong.isFinal)
        // The final answer is right: nothing depends on the ambiguous line.
        val right = ExamGrader.grade(scheme, mapOf("a" to Submission("x = 2", working = listOf("4/2x = 1"))))
        assertEquals(PartReason.FULL, right.part("a").reason)
        assertTrue(right.isFinal)
        // The step is already awarded by another line: nothing is at stake either.
        val stepFound = ExamGrader.grade(scheme, mapOf("a" to Submission("x = 3", working = listOf("2x = 4", "4/2x = 1"))))
        assertEquals(PartReason.STEPS, stepFound.part("a").reason)
    }

    @Test fun partsThatDependOnAnAmbiguousPartWaitForIt() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 1.0, number("6")),
                Part("b", 1.0, plus("a", 1), listOf("a")),
                Part("c", 1.0, plus("b", 1), listOf("b")),
                Part("d", 1.0, number("5"))
            )
        )
        val r = ExamGrader.grade(
            scheme,
            mapOf("a" to Submission("12/2(1)"), "b" to Submission("19"), "c" to Submission("20"), "d" to Submission("4"))
        )
        assertEquals(PartReason.CLARIFY, r.part("a").reason)
        assertEquals(PartReason.PENDING, r.part("b").reason)
        assertEquals(PartReason.PENDING, r.part("c").reason)
        assertEquals(PartReason.INCORRECT, r.part("d").reason)
        assertEquals(listOf("a", "b", "c"), r.pending)
        assertEquals(1.0, r.lost, 0.0)
        // A dependant that is right against the reference does not wait.
        val right = ExamGrader.grade(scheme, mapOf("a" to Submission("12/2(1)"), "b" to Submission("7")))
        assertEquals(PartReason.FULL, right.part("b").reason)
        // Clarified as 18 (wrong): b and c follow through, so a is the only loss.
        val clarified = ExamGrader.grade(
            scheme,
            mapOf("a" to Submission("(12/2)*3"), "b" to Submission("19"), "c" to Submission("20"), "d" to Submission("5"))
        )
        assertEquals(1.0, clarified.lost, 0.0)
        assertEquals(PartReason.FOLLOW_THROUGH, clarified.part("c").reason)
    }

    // ---- FORM-EXPLICIT and FORM-CREDIT ----

    @Test fun withoutAListedFormAnyEquivalentAnswerIsFullyCorrect() {
        val cases = mapOf(
            AnswerSpec.Number("1/2") to listOf("2/4", "0.5", "3/6", "1/2"),
            AnswerSpec.Expression("x^2+x") to listOf("x(x+1)", "(x+1)x", "x+x^2"),
            AnswerSpec.Number("2√3") to listOf("√12", "2√3"),
            AnswerSpec.SolutionSet("]1, 3]") to listOf("1 < x ≤ 3", "]1, 3]")
        )
        for ((spec, inputs) in cases) {
            for (t in inputs) assertEquals("$spec $t", GradeVerdict.CORRECT, Grader.check(spec, t).verdict)
        }
    }

    @Test fun aListedFormEarnsTheSchemesFormCredit() {
        val spec = PartSpec.fixed(AnswerSpec.Number("1/2", forms = listOf(FormPolicy.ReducedFraction)))
        val subs = mapOf("a" to Submission("2/4"))
        assertEquals(1.0, ExamGrader.grade(MarkScheme(listOf(Part("a", 2.0, spec))), subs).earned, 0.0)
        assertEquals(0.5, ExamGrader.grade(MarkScheme(listOf(Part("a", 2.0, spec)), formCredit = 0.25), subs).earned, 0.0)
        assertEquals(0.0, ExamGrader.grade(MarkScheme(listOf(Part("a", 2.0, spec)), formCredit = 0.0), subs).earned, 0.0)
        // A part may override the scheme's fraction.
        val own = ExamGrader.grade(MarkScheme(listOf(Part("a", 2.0, spec, formCredit = 0.75)), formCredit = 0.25), subs)
        assertEquals(1.5, own.earned, 0.0)
        assertEquals(PartReason.FORM, own.part("a").reason)
        // Unlisted forms are never penalised.
        val free = ExamGrader.grade(MarkScheme(listOf(Part("a", 2.0, number("1/2")))), subs)
        assertEquals(PartReason.FULL, free.part("a").reason)
    }

    @Test fun formCreditNeverEarnsLessThanTheStepsShown() {
        val scheme = MarkScheme(
            listOf(
                Part(
                    "a",
                    2.0,
                    PartSpec.fixed(AnswerSpec.Expression("(x-1)(x+1)", listOf(FormPolicy.Factored))),
                    steps = listOf(StepMark("x² − 1", 1.5, PartSpec.fixed(AnswerSpec.Expression("x^2-1"))))
                )
            )
        )
        val r = ExamGrader.grade(scheme, mapOf("a" to Submission("x^2-1", working = listOf("x^2-1"))))
        assertEquals(1.5, r.earned, 0.0)
        assertEquals(PartReason.STEPS, r.part("a").reason)
    }

    // ---- UNSOLVED-ZERO ----

    @Test fun anUnsolvedRelationEarnsNothingButStepMarksAreKept() {
        val solved = PartSpec.fixed(AnswerSpec.SolutionSet("{2}", forms = listOf(FormPolicy.Solved)))
        val scheme = MarkScheme(
            listOf(Part("a", 2.0, solved, steps = listOf(StepMark("2x = 4", 1.0, PartSpec.fixed(AnswerSpec.EquivalentRelation("2x = 4"))))))
        )
        val bare = ExamGrader.grade(scheme, mapOf("a" to Submission("2x = 4")))
        // The final answer itself earns nothing (no form credit), the step it also is keeps its mark.
        assertEquals(PartReason.STEPS, bare.part("a").reason)
        assertEquals(1.0, bare.earned, 0.0)
        val r = Grader.check(AnswerSpec.SolutionSet("{2}", forms = listOf(FormPolicy.Solved)), "2x = 4")
        assertEquals(GradeVerdict.INCORRECT, r.verdict)
        assertEquals(FormPolicy.Solved, r.unmetForm)
        val noSteps = MarkScheme(listOf(Part("a", 2.0, solved)))
        assertEquals(0.0, ExamGrader.grade(noSteps, mapOf("a" to Submission("2x = 4"))).earned, 0.0)
    }

    @Test fun anUnsolvedComponentEarnsNothingAndTheSolvedOnesTheirShare() {
        val set = Grader.check(AnswerSpec.SolutionSet("{2, 3}"), "x = 2 or 2x = 6")
        assertEquals(GradeVerdict.PARTIAL, set.verdict)
        assertEquals(0.5, set.score, 1e-12)
        assertEquals(FormPolicy.Solved, set.unmetForm)
        // The unknown on both sides is not solved either.
        assertEquals(GradeVerdict.PARTIAL, Grader.check(AnswerSpec.SolutionSet("{1, 2}"), "x = 2 or x = 2x - 1").verdict)
        val wrongSolved = Grader.check(AnswerSpec.SolutionSet("{2, 3}"), "x = 5 or 2x = 6")
        assertEquals(GradeVerdict.INCORRECT, wrongSolved.verdict)
        val redundant = Grader.check(AnswerSpec.SolutionSet("{2, 3}"), "x = 2 ; x = 3 ; 2x = 6")
        assertEquals(GradeVerdict.PARTIAL, redundant.verdict)
        assertEquals(2.0 / 3, redundant.score, 1e-12)
        val values = Grader.check(AnswerSpec.Values(listOf("2", "3")), "2, 2x = 6")
        assertEquals(GradeVerdict.PARTIAL, values.verdict)
        assertEquals(0.5, values.score, 1e-12)
        assertEquals(GradeVerdict.INCORRECT, values.items[1].verdict)
        val point = Grader.check(AnswerSpec.Point("(1, 2)"), "x = 1, 2y = 4")
        assertEquals(GradeVerdict.PARTIAL, point.verdict)
        assertEquals(0.5, point.score, 1e-12)
        assertEquals(FormPolicy.Solved, point.unmetForm)
        // Every component unsolved: nothing.
        assertEquals(GradeVerdict.INCORRECT, Grader.check(AnswerSpec.Values(listOf("3")), "2x = 6").verdict)
        assertEquals(GradeVerdict.INCORRECT, Grader.check(AnswerSpec.Point("(1, 2)"), "2x = 2, 2y = 4").verdict)
    }

    // ---- FT-CARRY, FT-CHAIN, FT-EXCEPTION ----

    @Test fun followThroughIsOnByDefaultAndChains() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 1.0, number("5")),
                Part("b", 1.0, plus("a", 1), listOf("a")),
                Part("c", 1.5, plus("b", 2), listOf("b")),
                Part("d", 2.0, PartSpec { d -> AnswerSpec.Number(PartSpec.fill("2*{c} - {a}", d)) }, listOf("a", "c"))
            )
        )
        // a = 7 (wrong) → b = 8 → c = 10 → d = 2·10 − 7 = 13, all from the student's own values.
        val r = ExamGrader.grade(
            scheme,
            mapOf("a" to Submission("7"), "b" to Submission("8"), "c" to Submission("10"), "d" to Submission("13"))
        )
        assertEquals(1.0, r.lost, 0.0)
        listOf("b", "c", "d").forEach {
            assertEquals(it, PartReason.FOLLOW_THROUGH, r.part(it).reason)
            assertTrue(r.part(it).followedThrough)
        }
    }

    @Test fun anErrorInTwoIndependentPartsIsPenalisedTwice() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 1.0, number("5")),
                Part("b", 2.0, number("3")),
                Part("c", 1.0, PartSpec { d -> AnswerSpec.Number(PartSpec.fill("{a} + {b}", d)) }, listOf("a", "b"))
            )
        )
        val r = ExamGrader.grade(scheme, mapOf("a" to Submission("6"), "b" to Submission("4"), "c" to Submission("10")))
        assertEquals(3.0, r.lost, 0.0)
        assertEquals(PartReason.FOLLOW_THROUGH, r.part("c").reason)
        // A fresh error in c on top of them costs c as well.
        val again = ExamGrader.grade(scheme, mapOf("a" to Submission("6"), "b" to Submission("4"), "c" to Submission("11")))
        assertEquals(4.0, again.lost, 0.0)
    }

    @Test fun partialCreditAndStepsAreAlsoJudgedAgainstTheStudentsOwnValues() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 1.0, number("2")),
                Part(
                    "b",
                    2.0,
                    PartSpec { d -> AnswerSpec.Values(listOf(PartSpec.fill("{a}", d), PartSpec.fill("{a} + 1", d))) },
                    listOf("a")
                ),
                Part(
                    "c",
                    2.0,
                    PartSpec { d -> AnswerSpec.Number(PartSpec.fill("10*{a}", d)) },
                    listOf("a"),
                    steps = listOf(StepMark("5·a", 1.0, PartSpec { d -> AnswerSpec.Number(PartSpec.fill("5*{a}", d)) }))
                )
            )
        )
        // a = 4 (wrong): b should be 4, 5 from it; the student has 4 right only. c's step 5·4 = 20 is right.
        val r = ExamGrader.grade(
            scheme,
            mapOf("a" to Submission("4"), "b" to Submission("4, 9"), "c" to Submission("41", working = listOf("20")))
        )
        assertEquals(PartReason.PARTIAL, r.part("b").reason)
        assertEquals(1.0, r.part("b").earned, 0.0)
        assertTrue(r.part("b").followedThrough)
        assertEquals(PartReason.STEPS, r.part("c").reason)
        assertEquals(1.0, r.part("c").earned, 0.0)
    }

    @Test fun theSchemeCanWithholdFollowThrough() {
        val trivialIfZero = FollowThroughGuard { own -> if (own["a"]?.trim() == "0") Forfeit.TRIVIAL else null }
        val easierIfSquare = FollowThroughGuard { own -> if (own["a"]?.trim() == "4") Forfeit.SIMPLIFIED else null }
        val scheme = MarkScheme(
            listOf(
                Part("a", 1.0, number("3")),
                Part("b", 1.0, PartSpec { d -> AnswerSpec.Number(PartSpec.fill("7*{a}", d)) }, listOf("a"), guard = trivialIfZero),
                Part("c", 1.0, PartSpec { d -> AnswerSpec.Number(PartSpec.fill("√{a}", d)) }, listOf("a"), guard = easierIfSquare),
                Part("d", 1.0, plus("a", 1), listOf("a"), followThrough = false)
            )
        )
        val zero = ExamGrader.grade(
            scheme,
            mapOf(
                "a" to Submission("0"),
                "b" to Submission("0"),
                "c" to Submission("0"),
                "d" to Submission("1")
            )
        )
        assertEquals(PartReason.DEPENDENCY, zero.part("b").reason)
        assertEquals("grade.exam.dependency_trivial", zero.part("b").feedback.key)
        assertEquals(PartReason.FOLLOW_THROUGH, zero.part("c").reason)
        assertEquals(PartReason.DEPENDENCY, zero.part("d").reason)
        assertEquals("grade.exam.dependency", zero.part("d").feedback.key)
        val four = ExamGrader.grade(scheme, mapOf("a" to Submission("4"), "b" to Submission("28"), "c" to Submission("2")))
        assertEquals(PartReason.FOLLOW_THROUGH, four.part("b").reason)
        assertEquals(PartReason.DEPENDENCY, four.part("c").reason)
        assertEquals("grade.exam.dependency_simplified", four.part("c").feedback.key)
        // Right against the reference is always full marks, whatever the scheme declares.
        val right = ExamGrader.grade(scheme, mapOf("a" to Submission("0"), "d" to Submission("4")))
        assertEquals(PartReason.FULL, right.part("d").reason)
    }

    @Test fun blankUnreadableOrUnusableEarlierAnswersGiveNoValueToFollowThroughFrom() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 1.0, number("4")),
                Part("b", 1.0, PartSpec { d -> AnswerSpec.Number(PartSpec.fill("√{a}", d)) }, listOf("a"))
            )
        )
        val blank = ExamGrader.grade(scheme, mapOf("b" to Submission("3")))
        assertEquals(PartReason.BLANK, blank.part("a").reason)
        assertEquals(PartReason.INCORRECT, blank.part("b").reason)
        assertEquals(PartReason.FULL, ExamGrader.grade(scheme, mapOf("b" to Submission("2"))).part("b").reason)
        val unreadable = ExamGrader.grade(scheme, mapOf("a" to Submission("4+"), "b" to Submission("3")))
        assertEquals(PartReason.UNREADABLE, unreadable.part("a").reason)
        assertEquals(PartReason.INCORRECT, unreadable.part("b").reason)
        // a = −9: the reference formula has no real value there; grading must not crash and b gets no follow-through.
        val meaningless = ExamGrader.grade(scheme, mapOf("a" to Submission("-9"), "b" to Submission("3")))
        assertEquals(PartReason.INCORRECT, meaningless.part("b").reason)
    }

    // ---- QF-DENOM and COORD-SWAP ----

    @Test fun theTwoNewErrorClassificationsAreWired() {
        for (id in listOf(MisconceptionId.QUADRATIC_FORMULA_DENOMINATOR, MisconceptionId.COORDINATE_SWAP)) {
            for (lang in Lang.entries) assertTrue("${id.hintKey} ${lang.code}", MathText.has(id.hintKey, lang))
        }
        assertTrue(Misconceptions.all().any { it.id == MisconceptionId.QUADRATIC_FORMULA_DENOMINATOR })
        val qf = Grader.check(AnswerSpec.SolutionSet("{1/2, 3}", problem = "2x^2-7x+3=0"), "{1, 6}")
        assertEquals(MisconceptionId.QUADRATIC_FORMULA_DENOMINATOR, qf.misconception)
        assertEquals("grade.misc.qf_denom", qf.feedback.key)
        val swap = Grader.check(AnswerSpec.Point("(3, -1)"), "x = -1, y = 3")
        assertEquals(MisconceptionId.COORDINATE_SWAP, swap.misconception)
        assertEquals("grade.misc.coord_swap", swap.feedback.key)
        // The classification reaches the exam report.
        val exam = ExamGrader.grade(
            MarkScheme(listOf(Part("p", 1.0, PartSpec.fixed(AnswerSpec.Point("(3, -1)"))))),
            mapOf(
                "p" to Submission("(-1, 3)")
            )
        )
        assertEquals(MisconceptionId.COORDINATE_SWAP, exam.part("p").result?.misconception)
        assertEquals("grade.misc.coord_swap", exam.part("p").feedback.key)
    }
}
