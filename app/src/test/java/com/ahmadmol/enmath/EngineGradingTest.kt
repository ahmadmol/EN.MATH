package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.model.QuestionKind
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class EngineGradingTest {
    private fun bank() = OriginalDraftBank.parse(File("src/qaContent/assets/content/g9_original_draft_v1.json").readText())

    @Test fun equivalentExpressionsAndDecimalCommaAreAccepted() {
        assertEquals(GradeVerdict.CORRECT, EngineGrading.grade(AnswerSpec.Expression("x+1"), "1+x").verdict)
        assertEquals(GradeVerdict.CORRECT, EngineGrading.grade(AnswerSpec.Number("1/2"), "0,5").verdict)
        assertEquals(GradeVerdict.CORRECT, EngineGrading.grade(AnswerSpec.Number("0.5"), "1/2").verdict)
        assertEquals(GradeVerdict.CORRECT, EngineGrading.grade(AnswerSpec.Number("3/5"), "٣/٥").verdict)
    }

    @Test fun unreducedFractionGetsAFormMessageNotAPlainWrong() {
        val q = Grade9Pilot.questions.first { it.answer == "3/4" }
        val form = EngineGrading.pilot(q, "6/8")
        assertEquals(GradeVerdict.CORRECT_BUT_FORM, form.verdict)
        assertFalse(form.correct)
        assertFalse(Grade9Pilot.correct(q, "6/8"))
        assertTrue(Grade9Pilot.correct(q, "3/4"))
        assertTrue(Grade9Pilot.correct(q, "٣/٤"))
        val wrong = EngineGrading.pilot(q, "2/3")
        assertEquals(GradeVerdict.INCORRECT, wrong.verdict)
        assertTrue(wrong.feedback.ar.isNotBlank())
        assertTrue(wrong.feedback.ar.any { it in 'ء'..'ي' })
        assertNotEquals(form.feedback.ar, wrong.feedback.ar)
    }

    @Test fun bacNumericAndExpressionAnswersUseTheEngine() {
        val half = ProductSeed.questions.first { it.answer == "0.5" && it.kind == QuestionKind.Numeric }
        assertTrue(LearningRules.correct(half, "1/2"))
        assertTrue(LearningRules.correct(half, "0,5"))
        assertFalse(LearningRules.correct(half, "2"))
        val derivative = ProductSeed.questions.first { it.answer == "2x" }
        assertTrue(LearningRules.correct(derivative, "2*x"))
        assertTrue(LearningRules.correct(derivative, "x+x"))
        val primitive = ProductSeed.questions.first { it.answer == "x^2+C" }
        assertTrue(LearningRules.correct(primitive, "x^2+c"))
        assertFalse(LearningRules.correct(primitive, "2x"))
        // Every numeric/expression BAC demo answer is readable by the engine.
        ProductSeed.questions.filter { it.kind == QuestionKind.Numeric || it.kind == QuestionKind.Expression }
            .forEach { assertNotNull(it.id, EngineGrading.bacSpec(it)); assertTrue(it.id, LearningRules.correct(it, it.answer)) }
    }

    @Test fun bacChoicesAreShuffledStablyAndTheCorrectOptionIsTracked() {
        val choices = ProductSeed.questions.filter { it.kind == QuestionKind.Choice }
        assertTrue(choices.isNotEmpty())
        val firstIndexes = choices.map { it.options.indexOf(it.answer) }
        assertTrue(firstIndexes.all { it >= 0 })
        assertTrue("correct option is not always first", firstIndexes.any { it != 0 })
        choices.forEach { q ->
            val original = listOf(q.answer, "2", "10", "−1").distinct()
            assertEquals(original.toSet(), q.options.toSet())
            assertEquals(q.options, EngineGrading.shuffledOptions(q.id, original))
            assertTrue(LearningRules.correct(q, q.answer))
            assertFalse(LearningRules.correct(q, q.options.first { it != q.answer }))
        }
    }

    @Test fun gradableDraftQuestionsLeaveTeacherReview() {
        val bank = bank()
        val gradable = bank.questions.filter { EngineGrading.draftSpec(it) != null }
        val inputs = bank.questions.filter { it.interaction == DraftInteraction.SHORT_INPUT || it.interaction == DraftInteraction.FILL_BLANK }
        assertTrue("engine grades ${gradable.size} of ${inputs.size}", gradable.size >= inputs.size * 3 / 4)
        gradable.forEach { q -> assertEquals(q.id, DraftGrade.CORRECT, OriginalDraftGrader.grade(q, q.answer)) }
        val factor = bank.questions.single { it.answer == "6(x+2)" }
        assertEquals(DraftGrade.CORRECT, OriginalDraftGrader.grade(factor, "6(2+x)"))
        assertEquals(DraftGrade.INCORRECT, OriginalDraftGrader.grade(factor, "6x+12"))
        val square = bank.questions.single { it.answer == "x²+8x+16" }
        assertEquals(DraftGrade.CORRECT, OriginalDraftGrader.grade(square, "16+8x+x^2"))
        val roots = bank.questions.single { it.answer == "-2 و3" }
        assertEquals(DraftGrade.CORRECT, OriginalDraftGrader.grade(roots, "3, -2"))
        val wrong = EngineGrading.draft(factor, "6x+13")!!
        assertEquals(GradeVerdict.INCORRECT, wrong.verdict)
        assertTrue(wrong.feedback.ar.isNotBlank())
        // Words, proofs and worked problems stay with the teacher.
        bank.questions.filter { it.interaction == DraftInteraction.WORKED_PROBLEM }.forEach {
            assertEquals(DraftGrade.NEEDS_TEACHER_REVIEW, OriginalDraftGrader.grade(it, it.answer))
        }
        assertNull(EngineGrading.draftSpec(bank.questions.first { it.answer == "دائرة" && it.interaction == DraftInteraction.SHORT_INPUT }))
    }

    @Test fun reducedFormIsRequiredWhenThePromptAsksForIt() {
        val q = bank().questions.single { it.answer == "3/8" && it.interaction == DraftInteraction.SHORT_INPUT }
        assertEquals(listOf(FormPolicy.ReducedFraction), (EngineGrading.draftSpec(q) as AnswerSpec.Number).forms)
        assertEquals(GradeVerdict.CORRECT_BUT_FORM, EngineGrading.draft(q, "6/16")!!.verdict)
        assertEquals(DraftGrade.INCORRECT, OriginalDraftGrader.grade(q, "6/16"))
        assertTrue(NaturePracticeGrader.correct("G9-A-U01-L01-Q02", "3/8"))
        assertFalse(NaturePracticeGrader.correct("G9-A-U01-L01-Q02", "6/16"))
    }
}
