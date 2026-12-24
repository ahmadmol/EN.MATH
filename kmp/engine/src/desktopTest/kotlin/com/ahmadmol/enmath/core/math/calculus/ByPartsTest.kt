package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Integration by parts: the steps a student reads, and the derivative of every result. */
class ByPartsTest {
    private fun solved(text: String): Outcome.Solved<Expr> = when (val o = MathEngine.antiderivative(text)) {
        is Outcome.Solved -> o
        is Outcome.Unsupported -> error("$text: ${o.reason.key} ${o.log}")
    }

    @Test fun theChoiceComesFirstAndTheResultLast() {
        val s = solved("x*e^x").steps
        assertEquals(listOf("antiderivative.by_parts", "antiderivative.table_direct", "antiderivative.by_parts_result", "antiderivative.result"), s.map { it.ruleId }.map { if (it == "antiderivative.table_exp") "antiderivative.table_direct" else it })
        assertEquals("Integration by parts: we take u = x and v′ = e^x, so u′ = 1 and v = e^x. It remains to find an antiderivative of u′·v = e^x.", s[0].explanation.text(Lang.EN))
        for (f in listOf("x*e^x", "x^2*sin(x)", "x*ln(x)", "ln(2*x+1)")) {
            assertTrue(f, solved(f).steps.all { "{" !in it.explanation.text(Lang.AR) && "{" !in it.explanation.text(Lang.EN) })
        }
        assertEquals(2, solved("x^2*e^x").steps.count { it.ruleId == "antiderivative.by_parts" })
    }

    @Test fun derivativeOfTheResultIsTheFunction() {
        val r = Random(2212)
        val bad = ArrayList<String>()
        repeat(150) {
            val a = Props.nz(r, 4); val b = r.nextInt(-3, 4); val k = Props.nz(r)
            val p = listOf("x", "x^2", "x^3", "($a*x+$b)", "(x^2+$b)", "(x^2-x)").random(r)
            val t = when (r.nextInt(5)) {
                0 -> "$k*$p*e^($a*x+$b)"
                1 -> "$k*$p*sin($a*x+$b)"
                2 -> "$k*$p*cos($a*x+$b)"
                3 -> "$k*$p*ln(x)"
                else -> "$k*x^${r.nextInt(0, 3)}*ln(${1 + r.nextInt(3)}*x+${r.nextInt(1, 5)})"
            }
            when (val o = MathEngine.antiderivative(t)) {
                is Outcome.Solved -> if (!Props.sameFunction(Derivative.of(o.value, "x"), Props.e(t))) bad += "$t: ${Props.show(o.value)}"
                is Outcome.Unsupported -> bad += "$t: ${o.reason.key} ${o.log.take(120)}"
            }
        }
        assertTrue(bad.take(20).joinToString("\n"), bad.isEmpty())
    }

    @Test fun whatIsStillOutsideTheTool() {
        for (t in listOf("e^x*sin(x)", "e^(x^2)", "x*tan(x)", "x^5*e^x")) assertTrue(t, MathEngine.antiderivative(t) is Outcome.Unsupported)
    }
}
