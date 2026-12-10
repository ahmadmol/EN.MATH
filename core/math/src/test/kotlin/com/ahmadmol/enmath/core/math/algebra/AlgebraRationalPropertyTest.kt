package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.render.LinearText
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property test of rational expressions (1,000 cases). */
class AlgebraRationalPropertyTest {
    private val n = 1000

    private fun nz(r: Random, range: Int) = PropertyText.nz(r, range)

    private fun linear(a: Int, b: Int) = PropertyText.linear(a, b)

    private fun solved(text: String, o: Outcome<Expr>) = PropertyText.solved(text, o)

    private fun shown(o: Outcome.Solved<Expr>) = PropertyText.shown(o)

    @Test fun rationalExpressionsCancelAndStateTheirExcludedValues() {
        val r = Random(77)
        repeat(n) {
            val a = r.nextInt(-6, 7)
            var c = r.nextInt(-6, 7)
            if (c == a) c = a + 1
            val b = r.nextInt(-6, 7)
            // (x − a)(x − b) over (x − a)(x − c), expanded
            val text = "(${PropertyText.quadratic(1, -(a + b), a * b)})/(${PropertyText.quadratic(1, -(a + c), a * c)})"
            val o = solved(text, AlgebraSteps.simplify(text))
            val excluded = AlgebraSteps.excludedValues(o).map { LinearText.of(it) }.toSet()
            assertEquals(text, setOf(a, c).map { LinearText.of(Lit.int(it.toBigInteger())) }.toSet(), excluded)
            assertTrue(text, Equivalence.check(MathEngine.expression(text), o.value).isEquivalent)
            // the common factor is gone: no square is left
            assertTrue("$text → ${shown(o)}", !shown(o).contains("x²"))
        }
    }
}
