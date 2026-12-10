package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.grade.exam.ExamGrader
import com.ahmadmol.enmath.core.math.grade.exam.MarkScheme
import com.ahmadmol.enmath.core.math.grade.exam.Part
import com.ahmadmol.enmath.core.math.grade.exam.PartSpec
import com.ahmadmol.enmath.core.math.grade.exam.Submission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Review round 3, B1: a letter inside a student's solution set crashed the grader. */
class LetterInSetTest {
    private val inputs = listOf("{a, 2}", "{2, y}", "{x, 3}", "{2, 3, b}", "{2i, -2i}", "{2-√2i, 2+√2i}")

    @Test fun aLetterInASetIsGradedNotThrown() {
        for (t in inputs) {
            val r = MathEngine.grade(AnswerSpec.SolutionSet("{2, 3}"), t)
            assertNotEquals(t, GradeVerdict.CORRECT, r.verdict)
            assertEquals(t, 0.0, r.score, 0.0)
        }
    }

    @Test fun oneBadPartDoesNotStopTheExam() {
        val scheme = MarkScheme(
            listOf(
                Part("a", 2.0, PartSpec.fixed(AnswerSpec.SolutionSet("{2, 3}"))),
                Part("b", 1.0, PartSpec.fixed(AnswerSpec.Number("4")))
            )
        )
        val r = ExamGrader.grade(scheme, mapOf("a" to Submission("{2-√2i, 2+√2i}"), "b" to Submission("4")))
        assertEquals(1.0, r.earned, 0.0)
    }
}
