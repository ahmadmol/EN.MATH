package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property test of factoring (1,000 cases). */
class AlgebraFactorPropertyTest {
    private val n = 1000

    private fun nz(r: Random, range: Int) = PropertyText.nz(r, range)

    private fun linear(a: Int, b: Int) = PropertyText.linear(a, b)

    private fun solved(text: String, o: Outcome<Expr>) = PropertyText.solved(text, o)

    private fun shown(o: Outcome.Solved<Expr>) = PropertyText.shown(o)

    @Test fun factoringAProductOfRationalBinomialsFindsTwoBrackets() {
        val r = Random(4_417)
        repeat(n) {
            val a = nz(r, 4)
            val b = r.nextInt(-9, 10)
            val c = nz(r, 4)
            val d = r.nextInt(-9, 10)
            // (ax + b)(cx + d) = ac x² + (ad + bc) x + bd
            val text = PropertyText.quadratic(a * c, a * d + b * c, b * d)
            val o = solved(text, AlgebraSteps.factor(text))
            assertTrue(text, Equivalence.check(MathEngine.expression(text), o.value).isEquivalent)
            val brackets = factors(o.value).count { it.variables().isNotEmpty() }
            assertTrue("$text → ${shown(o)}", brackets >= 2)
        }
    }

    private fun factors(e: Expr): List<Expr> = when (e) {
        is Expr.Mul -> e.factors.flatMap(::factors)
        is Expr.Pow -> {
            val k = (e.exp as? Expr.Num)?.value
            if (k != null && k.isInteger) List(k.num.toInt()) { e.base } else listOf(e)
        }
        else -> listOf(e)
    }
}
