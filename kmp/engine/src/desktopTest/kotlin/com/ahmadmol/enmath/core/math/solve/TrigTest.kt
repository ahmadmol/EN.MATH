package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Trigonometric equations, sums of logarithms and quadratics in the complex numbers. */
class TrigTest {
    private fun trig(t: String) = MathEngine.trig(t).let { it as? Outcome.Solved ?: error("$t: ${(it as Outcome.Unsupported).reason.key} ${it.log}") }

    /** `π/6 + 2kπ, 5π/6 + 2kπ | π/6, 5π/6` */
    private fun text(t: String): String {
        val o = trig(t)
        for (s in o.steps) for (l in listOf(Lang.AR, Lang.EN)) assertTrue("${s.ruleId}: ${s.explanation.text(l)}", s.explanation.text(l).let { "{" !in it && "solve." !in it })
        val general = o.steps.dropLast(1).lastOrNull()?.after?.text(Lang.EN) ?: "∅"
        return general + " | " + o.value.principal.joinToString(", ") { ExprPrinter.unicode(it) }
    }

    @Test fun generalAndPrincipalSolutions() {
        val cases = mapOf(
            "sin(x)=1/2" to "x = π/6 + 2kπ or x = 5π/6 + 2kπ | π/6, 5π/6",
            "2*cos(x)+1=0" to "x = 2π/3 + 2kπ or x = −2π/3 + 2kπ | 2π/3, 4π/3",
            "tan(x)=1" to "x = π/4 + kπ | π/4, 5π/4",
            "cos(2*x)=1" to "x = kπ | 0, π",
            "cos(x)=0" to "x = π/2 + kπ | π/2, 3π/2",
            "sin(2*x+pi/3)=sqrt(3)/2" to "x = kπ or x = π/6 + kπ | 0, π/6, π, 7π/6",
            "sin(x)=cos(x)" to "x = π/4 + kπ | π/4, 5π/4",
            "sin(x)+cos(x)=0" to "x = 3π/4 + kπ | 3π/4, 7π/4",
            "cos(x)=cos(pi/5)" to "x = π/5 + 2kπ or x = −π/5 + 2kπ | π/5, 9π/5",
            "sin(3*x)=sin(x)" to "x = kπ or x = π/4 + kπ/2 | 0, π/4, 3π/4, π, 5π/4, 7π/4",
            "sin(2*x)=cos(x)" to "x = π/6 + 2kπ/3 or x = π/2 + 2kπ | π/6, π/2, 5π/6, 3π/2",
            "2*sin(x)^2-sin(x)-1=0" to "x = −π/6 + 2kπ or x = 7π/6 + 2kπ or x = π/2 + 2kπ | π/2, 7π/6, 11π/6",
            "2*sin(x)^2+3*cos(x)-3=0" to "x = π/3 + 2kπ or x = −π/3 + 2kπ or x = 2kπ | 0, π/3, 5π/3",
            "cos(2*x)+3*cos(x)+2=0" to "x = π + 2kπ or x = 2π/3 + 2kπ or x = −2π/3 + 2kπ | 2π/3, π, 4π/3",
            "sin(x)*(2*cos(x)-1)=0" to "x = kπ or x = π/3 + 2kπ or x = −π/3 + 2kπ | 0, π/3, π, 5π/3",
            "tan(x)^2=3" to "x = −π/3 + kπ or x = π/3 + kπ | π/3, 2π/3, 4π/3, 5π/3",
            "sin(t/2)=-1/2" to "t = −π/3 + 4kπ or t = 7π/3 + 4kπ | "
        )
        for ((q, want) in cases) assertEquals(q, want, text(q))
        for (q in listOf("sin(x)=2", "cos(x)^2+cos(x)+1=0")) assertTrue(q, trig(q).value.families.isEmpty())
    }

    @Test fun whatIsOutsideGivesAReason() {
        for ((q, key) in mapOf("sin(x)=1/3" to "trig_value", "sin(x)=x" to "trig_form", "sin(x)" to "not_an_equation", "sin(x)=sin(x)" to "trig_form", "x+1=2" to "trig_form"))
            assertEquals(q, "solve.unsupported.$key", (MathEngine.trig(q) as Outcome.Unsupported).reason.key)
        assertTrue(Trig.applies("sin(x)=1/2")); assertTrue(!Trig.applies("x^2=1"))
    }

    /** Every x of the solution satisfies the equation, and a scan of [0, 2π[ finds no other one. */
    @Test fun randomEquationsKeepAllTheirSolutions() {
        val r = Random(77)
        val fs = mapOf<String, (Double) -> Double>("sin" to ::sin, "cos" to ::cos, "tan" to ::tan)
        val values = mapOf("sin" to listOf("0", "1/2", "-1/2", "sqrt(2)/2", "-sqrt(3)/2", "1", "-1"), "tan" to listOf("0", "1", "-1", "sqrt(3)", "-sqrt(3)/3"))
        var solved = 0
        repeat(40) {
            val f = fs.keys.random(r)
            val a = r.nextInt(1, 4)
            val c = r.nextInt(-3, 4)
            val v = values.getValue(if (f == "tan") f else "sin").random(r)
            val q = "$f($a*x+$c*pi/6)=$v"
            val target = fs.getValue(f)
            val value = com.ahmadmol.enmath.core.math.expr.Evaluator.eval(MathEngine.expression(v)).toDouble()
            val got = trig(q).value.principal.map { com.ahmadmol.enmath.core.math.expr.Evaluator.eval(it).toDouble() }
            for (x in got) assertTrue("$q at $x", abs(target(a * x + c * PI / 6) - value) < 1e-9)
            // Every solution is a multiple of π/72 here, so the count over those points is complete.
            val all = (0 until 144).count { n -> abs(target(a * n * PI / 72 + c * PI / 6) - value) < 1e-9 }
            assertEquals(q, all, got.size)
            solved++
        }
        assertEquals(40, solved)
    }

    @Test fun theCheckerRefusesAWrongStep() {
        fun st(t: String) = (readEquation(t) as Outcome.Solved).value
        fun step(b: String, a: Statement) = Step("trig.sin", st(b), a, com.ahmadmol.enmath.core.math.i18n.Message("solve.trig.sin"), Transform.Recompute(TrigCheck.ID))
        TrigCheck.ensure(); trig("sin(x)=0")
        assertEquals(null, StepVerifier.verify(step("sin(x)=1/2", Statement.AnyOf(listOf(st("x=pi/6+2*k*pi"), st("x=5*pi/6+2*k*pi"))))))
        assertNotNull("a lost family", StepVerifier.verify(step("sin(x)=1/2", st("x=pi/6+2*k*pi"))))
        assertNotNull("a wrong period", StepVerifier.verify(step("sin(x)=0", st("x=2*k*pi"))))
        assertNotNull("a double root is a root", StepVerifier.verify(step("cos(x)^2-2*cos(x)+1=0", st("x=pi+2*k*pi"))))
    }

    @Test fun sumsOfLogarithms() {
        val cases = mapOf(
            "ln(x)+ln(x+1)=ln(6)" to "S = {2}", "2*ln(x)=ln(x+2)" to "S = {2}", "ln(x)-ln(2)=3" to "S = {2e³}", "3*ln(x)=ln(8)" to "S = {2}",
            "ln(x-1)-ln(x)=1" to "S = ∅", "ln(x+1)+ln(x-1)=ln(3)" to "S = {2}", "ln(x)=ln(x+1)-ln(2)" to "S = {1}", "ln(x)+ln(2)=ln(x-4)" to "S = ∅",
            "ln(x)+ln(x-1)<ln(6)" to "S = ]1, 3[", "ln(x)+ln(3)=ln(12)" to "S = {4}"
        )
        for ((q, want) in cases) assertEquals(q, want, (MathEngine.solve(q) as Outcome.Solved).value.answer.text(Lang.EN))
        assertTrue(MathEngine.solve("ln(x)+ln(x+1)=1") is Outcome.Unsupported)
    }

    @Test fun complexRoots() {
        fun roots(q: String) = (MathEngine.complexRoots(q) as Outcome.Solved).let { o -> o.steps.last().after.text(Lang.EN) }
        assertEquals("z = 1 − 2i or z = 1 + 2i", roots("z^2-2*z+5=0"))
        assertEquals("x = −1/2 − i√3/2 or x = −1/2 + i√3/2", roots("x^2+x+1=0"))
        assertEquals("x = −2i or x = 2i", roots("x^2+4=0"))
        assertEquals("x = 1 − i√2 or x = 1 + i√2", roots("-x^2+2*x-3=0"))
        assertEquals("S = {1, 2}", roots("z^2-3*z+2=0"))
        assertTrue(MathEngine.complexRoots("z^3=1") is Outcome.Unsupported)
        val r = Random(5)
        repeat(60) {
            val (a, b, c) = Triple(listOf(1, 2, 3, -1).random(r), r.nextInt(-6, 7), r.nextInt(-9, 10))
            assertTrue("$a $b $c", MathEngine.complexRoots("$a*z^2+$b*z+$c=0") is Outcome.Solved)
        }
    }
}
