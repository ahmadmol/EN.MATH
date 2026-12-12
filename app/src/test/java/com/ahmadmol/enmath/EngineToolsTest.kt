package com.ahmadmol.enmath

import androidx.lifecycle.SavedStateHandle
import com.ahmadmol.enmath.core.math.calculator.AngleUnit
import com.ahmadmol.enmath.core.math.calculator.CalcResult
import com.ahmadmol.enmath.core.math.calculator.DisplayMode
import com.ahmadmol.enmath.core.math.graph.Viewport
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.features.explore.MathGraphEngine
import com.ahmadmol.enmath.features.explore.graphSupported
import com.ahmadmol.enmath.features.explore.variationRows
import com.ahmadmol.enmath.features.solver.LineVerdict
import com.ahmadmol.enmath.features.solver.MathSolverEngine
import com.ahmadmol.enmath.features.solver.SolverInput
import com.ahmadmol.enmath.features.solver.WorkChecker
import com.ahmadmol.enmath.features.tools.CalculatorViewModel
import com.ahmadmol.enmath.core.math.calculus.Side
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Tools tab on the E03 engine: calculator, graph and study, solver calculus routes, «تحقق من حلّي». */
class EngineToolsTest {
    private fun calculator() = CalculatorViewModel(SavedStateHandle())

    private fun CalculatorViewModel.type(vararg keys: String) = keys.forEach(::key)

    @Test fun calculatorGivesExactFractionsAndTogglesToDecimal() {
        val vm = calculator()
        vm.type("1", "/", "3", "+", "1", "/", "6")
        assertEquals("1/3+1/6", vm.ui.value.input)
        assertTrue(vm.evaluate() is CalcResult.Value)
        assertEquals("1/2", vm.ui.value.resultText)
        assertTrue(vm.ui.value.canToggle)
        vm.toggleDisplay()
        assertEquals(DisplayMode.DECIMAL, vm.ui.value.display)
        assertEquals("0.5", vm.ui.value.resultText)
        vm.toggleDisplay()
        assertEquals("1/2", vm.ui.value.resultText)
        assertEquals("1/3+1/6", vm.ui.value.historyLines(Lang.AR).single().input)
    }

    @Test fun calculatorKeepsRootsAndPiExactAndRoundsTheDecimal() {
        val vm = calculator()
        vm.edit("√8")
        vm.evaluate()
        assertEquals("2√2", vm.ui.value.resultText)
        vm.toggleDisplay()
        assertTrue(vm.ui.value.resultText!!, vm.ui.value.resultText!!.startsWith("≈ 2.828"))
    }

    @Test fun calculatorShowsTheEngineMessageForInvalidInput() {
        val vm = calculator()
        vm.edit("2+*3")
        assertTrue(vm.evaluate() is CalcResult.Error)
        assertNull(vm.ui.value.resultText)
        assertTrue(vm.ui.value.errorText(Lang.AR)!!.contains("الموضع"))
        assertTrue(vm.ui.value.errorText(Lang.EN)!!.contains("position"))
        vm.edit("1/0")
        vm.evaluate()
        assertNotNull(vm.ui.value.errorText(Lang.AR))
        assertEquals(2, vm.ui.value.historyLines(Lang.EN).count { it.error })
    }

    @Test fun calculatorAngleFollowsTheStageUntilTheStudentChooses() {
        val vm = calculator()
        vm.useStage(StudyStage.BAC)
        assertEquals(AngleUnit.RAD, vm.ui.value.angle)
        vm.useStage(StudyStage.G9)
        assertEquals(AngleUnit.DEG, vm.ui.value.angle)
        vm.type("sin", "3", "0", ")")
        vm.evaluate()
        assertEquals("1/2", vm.ui.value.resultText)
        vm.toggleAngle()
        vm.useStage(StudyStage.G9)
        assertEquals(AngleUnit.RAD, vm.ui.value.angle)
    }

    @Test fun everyCalculatorKeyInsertsSomethingTheEngineReads() {
        val inserts = CalculatorViewModel.KEYS.flatten()
            .filterNot { it == CalculatorViewModel.BACKSPACE || it == CalculatorViewModel.CLEAR }
        for (key in inserts) {
            val vm = calculator()
            val text = when (key) {
                "x²", "xʸ" -> "3" + (CalculatorViewModel.KEY_TEXT[key]) + (if (key == "xʸ") "2" else "")
                "n!" -> "4!"
                "nCr" -> "C(5,2)"
                "," -> "C(5,2)"
                "°" -> "sin(30°)"
                "(", ")" -> "(2)"
                "÷" -> "6÷3"
                "×" -> "2×3"
                "−" -> "5−3"
                "+" -> "5+3"
                "." -> "0.5"
                "Ans" -> "Ans+1"
                else -> (CalculatorViewModel.KEY_TEXT[key] ?: key) + (if ((CalculatorViewModel.KEY_TEXT[key] ?: "").endsWith("(")) "1)" else "")
            }
            vm.edit(text)
            assertTrue("$key → $text: ${vm.evaluate()}", vm.ui.value.result is CalcResult.Value)
        }
    }

    @Test fun graphSamplingBreaksAtThePoleOfOneOverX() {
        val curve = MathGraphEngine().prepare("1/x")!!
        val plot = curve.plot(Viewport(-5.0, 5.0, -5.0, 5.0, 400, 400))
        assertTrue(plot.segments.size >= 2)
        assertTrue(plot.segments.none { s -> (0 until s.size - 1).any { s.xs[it] < 0 && s.xs[it + 1] > 0 } })
        assertNull(curve.evaluate(0.0))
        assertEquals(0.5, curve.evaluate(2.0)!!, 1e-12)
    }

    @Test fun lnIsUndefinedForNonPositiveX() {
        val engine = MathGraphEngine()
        val ln = engine.prepare("ln(x)")!!
        for (x in listOf(-2.0, -0.5, 0.0)) assertNull("ln($x)", ln.evaluate(x))
        assertEquals(0.0, ln.evaluate(1.0)!!, 1e-12)
        val plot = ln.plot(Viewport(-5.0, 5.0, -5.0, 5.0, 400, 400))
        assertTrue(plot.segments.isNotEmpty())
        assertTrue(plot.segments.all { s -> (0 until s.size).all { s.xs[it] > 0 } })
    }

    @Test fun graphReadsEngineFunctionsAndRejectsOtherInput() {
        val g = MathGraphEngine()
        assertEquals(Math.E, g.evaluate("e^x", 1.0)!!, 1e-12)
        assertEquals(3.0, g.evaluate("abs(x)", -3.0)!!, 1e-12)
        assertEquals(1.0, g.evaluate("(x^2-1)/(x+1)", 2.0)!!, 1e-12)
        assertNull(g.evaluate("sqrt(x)", -1.0))
        assertNull(g.evaluate("tan(x)", Math.PI / 2))
        assertTrue(graphSupported("y = 1/(x-2)"))
        for (bad in listOf("x = 2", "eval('x')", "x+y", "2+*x", "1/0")) assertFalse(bad, graphSupported(bad))
    }

    @Test fun functionStudyGivesDomainLimitsAndVariations() {
        val s = MathGraphEngine().study("1/x")
        assertTrue(s is Outcome.Solved)
        val study = (s as Outcome.Solved).value
        val text = study.explanation().map { it.text(Lang.AR) }
        assertTrue(text.first(), text.first().contains("]0, +∞["))
        assertTrue(text.any { "مقارب شاقولي" in it })
        val rows = variationRows(study)
        assertEquals(3, rows.size)
        assertTrue(rows[2].second, rows[2].second.contains("↘"))
        assertTrue(MathGraphEngine().study("sin(x)") is Outcome.Solved)
    }

    @Test fun solverComputesLimitsWithTheEngine() {
        val engine = MathSolverEngine(StudyStage.BAC)
        val s = engine.solve("lim x→1 (x^2-1)/(x-1)")
        assertFalse(s.isDemo)
        assertEquals("limits", s.topicId)
        assertEquals("2", s.answer)
        assertTrue(s.steps.size >= 2)
        assertEquals("2", engine.solve("lim x→1(x^2-1)/(x-1)").answer)
        assertEquals("+∞", engine.solve("lim x→0⁺ 1/x").answer)
        assertEquals("−∞", engine.solve("lim x→0^- 1/x").answer)
        assertEquals("0", engine.solve("lim x→+∞ 1/x").answer)
        assertEquals(Side.RIGHT, SolverInput.limit("lim x→0+ 1/x")!!.side)
        assertEquals(Side.BOTH, SolverInput.limit("lim x→1 -x")!!.side)
    }

    @Test fun solverIntegratesWithTheEngine() {
        val engine = MathSolverEngine(StudyStage.BAC)
        val s = engine.solve("∫ 2x dx")
        assertFalse(s.isDemo)
        assertEquals("integrals", s.topicId)
        assertEquals("x² + C", s.answer)
        assertEquals("x² + C", engine.solve("∫2xdx").answer)
        assertEquals("1", engine.solve("∫_0^1 2x dx").answer)
        assertEquals("1/3", engine.solve("∫_{0}^{1} x^2 dx").answer)
        val d = engine.solve("d/dx(x^2)")
        assertFalse(d.isDemo)
        assertEquals("2x", d.answer)
    }

    @Test fun checkMySolutionMarksEveryValidLine() {
        val r = WorkChecker.check("2x + 3 = 7", listOf("2x = 7 - 3", "2x = 4", "x = 2"), StudyStage.G9)
        assertEquals(true, r.correct)
        assertEquals(listOf(LineVerdict.VALID, LineVerdict.VALID, LineVerdict.VALID), r.lines.map { it.verdict })
        assertTrue(r.overall.ar.isNotBlank())
    }

    @Test fun checkMySolutionStopsAtTheWrongMiddleLine() {
        val r = WorkChecker.check("2x + 3 = 7", listOf("2x = 4", "x = 8", "x = 2"), StudyStage.G9)
        assertEquals(false, r.correct)
        assertEquals(listOf(LineVerdict.VALID, LineVerdict.WRONG, LineVerdict.NOT_CHECKED), r.lines.map { it.verdict })
        assertTrue(r.lines[1].message!!.ar, r.lines[1].message!!.ar.contains("2"))
    }

    @Test fun checkMySolutionHandlesQuadraticsUnfinishedWorkAndUnsolvableProblems() {
        val q = WorkChecker.check("x^2 - 5x + 6 = 0", listOf("(x-2)(x-3)=0", "x-2=0 or x-3=0", "x=2 or x=3"), StudyStage.G9)
        assertEquals(true, q.correct)
        val partial = WorkChecker.check("2x + 3 = 7", listOf("2x = 4"), StudyStage.G9)
        assertEquals(false, partial.correct)
        assertEquals(LineVerdict.VALID, partial.lines.single().verdict)
        val none = WorkChecker.check("", listOf("x = 1"), null)
        assertNull(none.correct)
    }
}
