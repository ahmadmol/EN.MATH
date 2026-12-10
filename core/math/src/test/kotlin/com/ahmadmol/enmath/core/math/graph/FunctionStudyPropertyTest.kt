package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property tests of the function study, 1,000 iterations each. */
class FunctionStudyPropertyTest {
    private fun study(text: String): Study = (FunctionStudy.study(GraphGen.parse(text)) as? Outcome.Solved)?.value
        ?: throw AssertionError("$text: no study")

    @Test fun criticalPointsAndArrowsAreConsistent() {
        val r = Random(42)
        val mc = MathContext(40)
        var done = 0
        while (done < 1000) {
            val (text, fd) = if (r.nextInt(3) == 0) {
                GraphGen.rational(r)?.let { it.first to it.second } ?: continue
            } else {
                GraphGen.poly(r, r.nextInt(2, 5))
            }
            val s = study(text)
            for (c in s.table.columns) {
                val x = c.x as? XValue.At ?: continue
                if (c.derivative != DerivativeMark.ZERO) continue
                val e = x.exact
                if (e != null) {
                    val v = Evaluator.eval(s.derivative, mapOf("x" to Evaluator.eval(e, mc = mc)), mc)
                    assertTrue("$text: f′(${x.text()}) = $v", v.abs() < BigDecimal("1e-25"))
                } else {
                    assertTrue("$text: f′(${x.approx}) not ≈ 0", abs(Evaluator.compile(s.derivative, "x")(x.approx)) < 1e-6)
                }
            }
            // The arrows: f sampled inside each interval moves in the direction shown.
            val finite = s.table.columns.mapNotNull { (it.x as? XValue.At)?.approx }
            val xs = s.table.columns.map {
                when (val x = it.x) {
                    XValue.MinusInfinity -> (finite.minOrNull() ?: 0.0) - 30.0
                    XValue.PlusInfinity -> (finite.maxOrNull() ?: 0.0) + 30.0
                    is XValue.At -> x.approx
                }
            }
            s.table.intervals.forEachIndexed { i, t ->
                val lo = xs[i]
                val hi = xs[i + 1]
                if (t.variation == Variation.OUTSIDE_DOMAIN || hi - lo < 1e-6) return@forEachIndexed
                val ys = List(8) { fd(lo + (hi - lo) * (0.05 + 0.9 * it / 7)) }
                for (k in 1 until ys.size) {
                    val dy = ys[k] - ys[k - 1]
                    val tol = 1e-9 * maxOf(1.0, abs(ys[k]))
                    when (t.variation) {
                        Variation.INCREASING -> assertTrue("$text: not increasing on ($lo, $hi)", dy > -tol)
                        Variation.DECREASING -> assertTrue("$text: not decreasing on ($lo, $hi)", dy < tol)
                        Variation.CONSTANT -> assertEquals(ys[k - 1], ys[k], tol)
                        Variation.OUTSIDE_DOMAIN -> Unit
                    }
                }
            }
            done++
        }
    }
}
