package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.calculus.Props.coef
import com.ahmadmol.enmath.core.math.calculus.Props.nz
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/** d/dx of the antiderivative found by the pattern table is the function, on random functions of the table. */
class AntiderivativePropertyTest {
    private fun term(r: Random): String {
        val a = nz(r, 4)
        val b = coef(r)
        val k = nz(r)
        return when (r.nextInt(11)) {
            0 -> "${coef(r)}*x^3+${coef(r)}*x^2+${coef(r)}*x+${coef(r)}"
            1 -> "$k*($a*x+$b)^${listOf(-3, -2, 2, 3, 4).random(r)}"
            2 -> "$k*sqrt($a*x+$b)"
            3 -> "$k/($a*x+$b)"
            4 -> "$k*e^($a*x+$b)"
            5 -> "$k*sin($a*x+$b)"
            6 -> "$k*cos($a*x+$b)"
            7 -> "$k*x*(x^2+${r.nextInt(1, 6)})^${r.nextInt(2, 5)}"
            8 -> "$k*x/(x^2+${r.nextInt(1, 6)})"
            9 -> "$k*x*e^(x^2)"
            else -> "$k*x/sqrt(x^2+${r.nextInt(1, 6)})"
        }
    }

    @Test fun derivativeOfTheAntiderivativeIsTheFunction() {
        val r = Random(1210)
        val failures = ArrayList<String>()
        repeat(Props.ITERATIONS) {
            val text = if (r.nextInt(3) == 0) "${term(r)}+${term(r)}" else term(r)
            val f = Props.e(text)
            when (val o = Antiderivative.of(f, "x")) {
                is Outcome.Solved -> if (!Props.sameFunction(Derivative.of(o.value, "x"), f)) failures += "$text: ${Props.show(o.value)}"
                is Outcome.Unsupported -> failures += "$text: unsupported ${o.reason.key} ${o.log.take(120)}"
            }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }
}
