package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.render.LinearText
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property test: every shown step follows from the one before (1,000 cases). */
class AlgebraStepChainPropertyTest {
    private val n = 1000

    private fun nz(r: Random, range: Int) = PropertyText.nz(r, range)

    private fun linear(a: Int, b: Int) = PropertyText.linear(a, b)

    private fun solved(text: String, o: Outcome<Expr>) = PropertyText.solved(text, o)

    private fun shown(o: Outcome.Solved<Expr>) = PropertyText.shown(o)

    @Test fun everyShownStepFollowsFromTheOneBefore() {
        val r = Random(5)
        repeat(n) {
            val k = nz(r, 9)
            val text = when (r.nextInt(4)) {
                0 -> "√${k * k * r.nextInt(2, 8)} + ${nz(r, 5)}√${r.nextInt(2, 8)}"
                1 -> "${nz(r, 9)}/(${r.nextInt(1, 6)} + √${listOf(2, 3, 5, 6, 7)[r.nextInt(5)]})"
                2 -> "(${linear(nz(r, 4), nz(r, 9))})² − (${linear(nz(r, 4), nz(r, 9))})(${linear(nz(r, 4), nz(r, 9))})"
                else -> "${r.nextInt(1, 30)} − ${r.nextInt(1, 9)} × (${nz(r, 9)} + ${r.nextInt(1, 5)}²)"
            }
            val o = solved(text, if (text.contains("/(")) AlgebraSteps.rationalize(text) else AlgebraSteps.simplify(text))
            var last: Expr? = null
            for (s in o.steps) {
                val b = (s.before as? Statement.Expression)?.expr ?: continue
                val a = (s.after as Statement.Expression).expr
                if (last != null) assertEquals(text, last, b)
                assertTrue("$text: ${s.ruleId}", LinearText.of(a) != LinearText.of(b))
                last = a
            }
        }
    }
}
