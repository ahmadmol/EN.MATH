package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.features.solver.MathSolverEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The solver screen answers with the E03 engine, not only the curated demo inputs. */
class MathSolverEngineTest {
    @Test
    fun anyLinearEquationIsSolvedWithRealSteps() {
        val s = MathSolverEngine(StudyStage.G9).solve("3x - 5 = 2x + 7")
        assertFalse(s.isDemo)
        assertTrue(s.answer.orEmpty(), s.answer.orEmpty().contains("12"))
        assertTrue(s.steps.isNotEmpty())
        assertTrue(s.steps.all { it.explanation.ar.isNotBlank() && it.explanation.en.isNotBlank() })
    }

    @Test
    fun grade9QuadraticUsesFactoringNotTheDiscriminant() {
        val s = MathSolverEngine(StudyStage.G9).solve("x^2 - 9 = 0")
        assertFalse(s.isDemo)
        assertTrue(s.answer.orEmpty(), s.answer.orEmpty().contains("3"))
        val text = s.steps.joinToString("\n") { it.explanation.ar }
        assertFalse(text, text.contains("المميز"))
    }

    @Test
    fun expressionsAreSimplifiedAndDerivativesComputed() {
        val e = MathSolverEngine(null).solve("(x + 1)^2 - x^2")
        assertNotNull(e.answer)
        assertFalse(e.isDemo)
        val d = MathSolverEngine(StudyStage.BAC).solve("d/dx(x^3)")
        assertEquals("derivatives", d.topicId)
        assertTrue(d.answer.orEmpty(), d.answer.orEmpty().contains("3x²"))
    }

    @Test
    fun outOfScopeInputGivesNoGuessAndAReason() {
        val engine = MathSolverEngine(StudyStage.G9)
        val s = engine.solve("x^4 - 5x^2 + 4 = 0")
        assertNull(s.answer)
        assertNotNull(engine.lastReason)
    }

    @Test
    fun curatedDemoExamplesStillWorkAndStayMarked() {
        val s = MathSolverEngine(StudyStage.BAC).solve("det[[1,2],[3,4]]")
        assertTrue(s.isDemo)
        assertEquals("−2", s.answer)
    }
}
