package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.calculus.Props.coef
import com.ahmadmol.enmath.core.math.calculus.Props.nz
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/** The verified derivative with steps equals the core rule-based derivative, on random functions. */
class DerivativePropertyTest {
    private fun inner(r: Random): String = when (r.nextInt(4)) {
        0 -> "(${nz(r)}*x+${coef(r)})"
        1 -> "(${nz(r, 3)}*x^2+${coef(r)}*x+${coef(r)})"
        2 -> "x"
        else -> "(x^2+${r.nextInt(1, 6)})"
    }

    private fun atom(r: Random): String = when (r.nextInt(9)) {
        0 -> "${nz(r)}*x^${r.nextInt(1, 6)}"
        1 -> "${inner(r)}^${r.nextInt(2, 5)}"
        2 -> "sqrt(x^2+${r.nextInt(1, 9)})"
        3 -> "e^${inner(r)}"
        4 -> "sin${inner(r)}"
        5 -> "cos${inner(r)}"
        6 -> "ln(x^2+${r.nextInt(1, 9)})"
        7 -> "${nz(r)}/(x^2+${r.nextInt(1, 9)})"
        else -> "${coef(r)}*x+${coef(r)}"
    }

    private fun function(r: Random): String = when (r.nextInt(4)) {
        0 -> atom(r)
        1 -> "${atom(r)}+${atom(r)}"
        2 -> "(${atom(r)})*(${atom(r)})"
        else -> "(${atom(r)})/(x^2+${r.nextInt(1, 9)})"
    }

    @Test fun stepsAgreeWithTheCoreDerivative() {
        val r = Random(20261210)
        val failures = ArrayList<String>()
        repeat(Props.ITERATIONS) {
            val text = function(r)
            val f = Props.e(text)
            when (val o = DerivativeSteps.of(f, "x")) {
                is Outcome.Solved -> if (!Props.sameFunction(o.value, Derivative.of(f, "x"))) failures += "$text: ${Props.show(o.value)}"
                is Outcome.Unsupported -> failures += "$text: unsupported ${o.reason.key} ${o.log.take(120)}"
            }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }
}
