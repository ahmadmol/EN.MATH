package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.grade.exam.ExamGrader
import com.ahmadmol.enmath.core.math.grade.exam.MarkScheme
import com.ahmadmol.enmath.core.math.grade.exam.Part
import com.ahmadmol.enmath.core.math.grade.exam.PartReason
import com.ahmadmol.enmath.core.math.grade.exam.PartSpec
import com.ahmadmol.enmath.core.math.grade.exam.StepMark
import com.ahmadmol.enmath.core.math.grade.exam.Submission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** A Bac-style composite question on f(x) = x² − 4x + 3. */
class ExamGraderTest {
    private val scheme = MarkScheme(
        listOf(
            // a) the discriminant
            Part("a", 1.0, PartSpec.fixed(AnswerSpec.Number("4"))),
            // b) the roots, from a) (follow-through allowed)
            Part(
                "b",
                2.0,
                PartSpec { d -> AnswerSpec.SolutionSet(PartSpec.fill("{(4 - √{a})/2, (4 + √{a})/2}", d)) },
                dependsOn = listOf("a"),
                followThrough = true
            ),
            // c) factored form
            Part("c", 1.0, PartSpec.fixed(AnswerSpec.Expression("(x-1)(x-3)", listOf(FormPolicy.Factored))), formCredit = 0.5),
            // d) sign: where f(x) < 0
            Part("d", 1.0, PartSpec.fixed(AnswerSpec.SolutionSet("]1, 3[", forms = listOf(FormPolicy.IntervalNotation)))),
            // e) solve 2x + 3 = 7, one mark for the step 2x = 4
            Part(
                "e",
                2.0,
                PartSpec.fixed(AnswerSpec.SolutionSet("{2}")),
                steps = listOf(StepMark("2x = 4", 1.0, PartSpec.fixed(AnswerSpec.EquivalentRelation("2x = 4"))))
            ),
            // f) uses b); the scheme declares no follow-through for it (rule FT-EXCEPTION)
            Part("f", 1.0, PartSpec.fixed(AnswerSpec.Number("3")), dependsOn = listOf("b"), followThrough = false)
        )
    )

    private fun grade(vararg s: Pair<String, Submission>) = ExamGrader.grade(scheme, s.toMap())

    @Test fun allCorrectEarnsFullMarks() {
        val r = grade(
            "a" to Submission("4"),
            "b" to Submission("x = 1 or x = 3"),
            "c" to Submission("(x-3)(x-1)"),
            "d" to Submission("]1, 3["),
            "e" to Submission("x = 2"),
            "f" to Submission("3")
        )
        assertEquals(8.0, r.total, 0.0)
        assertEquals(8.0, r.earned, 0.0)
        r.parts.forEach { assertEquals(PartReason.FULL, it.reason) }
    }

    @Test fun followThroughAwardsALaterPartComputedFromAWrongEarlierAnswer() {
        val r = grade("a" to Submission("8"), "b" to Submission("{2 - √2, 2 + √2}"), "f" to Submission("5"))
        assertEquals(0.0, r.part("a").earned, 0.0)
        assertEquals(PartReason.FOLLOW_THROUGH, r.part("b").reason)
        assertEquals(2.0, r.part("b").earned, 0.0)
        // f declares no follow-through: b's value is not the reference, so f is marked against the reference only.
        assertEquals(PartReason.DEPENDENCY, r.part("f").reason)
        assertEquals(0.0, r.part("f").earned, 0.0)
    }

    @Test fun wrongWorkFromAWrongEarlierAnswerEarnsNothing() {
        val r = grade("a" to Submission("8"), "b" to Submission("{0, 5}"))
        assertEquals(PartReason.INCORRECT, r.part("b").reason)
        assertEquals(0.0, r.part("b").earned, 0.0)
    }

    @Test fun formPartialAndStepMarks() {
        val r = grade(
            "c" to Submission("x^2-4x+3"),
            "d" to Submission("[1, 3]"),
            "e" to Submission("x = 3", working = listOf("2x + 3 = 7", "2x = 4", "x = 3"))
        )
        assertEquals(PartReason.FORM, r.part("c").reason)
        assertEquals(0.5, r.part("c").earned, 0.0)
        assertEquals(PartReason.PARTIAL, r.part("d").reason)
        assertEquals(0.5, r.part("d").earned, 0.0)
        assertEquals(PartReason.STEPS, r.part("e").reason)
        assertEquals(1.0, r.part("e").earned, 0.0)
        assertEquals(listOf("2x = 4"), r.part("e").stepsAwarded)
        assertEquals(PartReason.BLANK, r.part("a").reason)
    }

    // ---- FORM-NOT-RESTATEMENT in an exam (approved by the owner on 2026-12-12) ----

    /** Solve 2x + 3 = 7 (2 marks), one mark for the step 2x = 4. */
    private val copyScheme = MarkScheme(
        listOf(
            Part(
                "e",
                2.0,
                PartSpec.fixed(AnswerSpec.SolutionSet("{2}", problem = "2x + 3 = 7")),
                steps = listOf(StepMark("2x = 4", 1.0, PartSpec.fixed(AnswerSpec.EquivalentRelation("2x = 4"))))
            )
        )
    )

    @Test fun aCopiedAnswerEarnsNothingButACorrectStepKeepsItsMark() {
        for (copy in listOf("2x + 3 = 7", "7 = 3 + 2x")) {
            val r = ExamGrader.grade(copyScheme, mapOf("e" to Submission(copy, working = listOf("2x + 3 = 7", "2x = 4"))))
            val e = r.part("e")
            assertEquals(copy, FormPolicy.NotRestatement, e.result?.unmetForm)
            assertEquals(copy, PartReason.STEPS, e.reason)
            assertEquals(copy, 1.0, e.earned, 0.0)
            assertEquals(copy, listOf("2x = 4"), e.stepsAwarded)
        }
    }

    @Test fun aCopiedAnswerWithNoCorrectStepEarnsZero() {
        for (sub in listOf(
            Submission("2x + 3 = 7"),
            Submission("7 = 3 + 2x", working = listOf("2x + 3 = 7")),
            Submission("2x + 3 = 7", working = listOf("2x = 10"))
        )) {
            val e = ExamGrader.grade(copyScheme, mapOf("e" to sub)).part("e")
            assertEquals(sub.toString(), PartReason.INCORRECT, e.reason)
            assertEquals(sub.toString(), 0.0, e.earned, 0.0)
            assertEquals(sub.toString(), emptyList<String>(), e.stepsAwarded)
            assertEquals(sub.toString(), FormPolicy.NotRestatement, e.result?.unmetForm)
            assertEquals(sub.toString(), "grade.form.not_restatement_relation", e.feedback.key)
        }
    }

    @Test fun unreadableAndAmbiguousAnswersEarnNoMarksButSayWhy() {
        val r = grade("a" to Submission("4+"), "c" to Submission("(x-1)(x-3"))
        assertEquals(PartReason.UNREADABLE, r.part("a").reason)
        assertEquals(PartReason.UNREADABLE, r.part("c").reason)
    }

    @Test fun marksAreRoundedDownToTheGranularity() {
        val s = MarkScheme(listOf(Part("a", 1.0, PartSpec.fixed(AnswerSpec.Values(listOf("1", "2", "3"))))), granularity = 0.25)
        val r = ExamGrader.grade(s, mapOf("a" to Submission("1, 2")))
        assertEquals(0.5, r.earned, 0.0)
    }

    @Test fun schemeRejectsForwardDependencies() {
        assertThrows(IllegalArgumentException::class.java) {
            MarkScheme(
                listOf(
                    Part("a", 1.0, PartSpec.fixed(AnswerSpec.Number("1")), dependsOn = listOf("b")),
                    Part("b", 1.0, PartSpec.fixed(AnswerSpec.Number("1")))
                )
            )
        }
    }

    @Test fun referencesAreBuiltThroughDependencies() {
        assertEquals("{(4 - √(4))/2, (4 + √(4))/2}", scheme.references.getValue("b"))
    }
}
