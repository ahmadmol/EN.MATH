package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.math.BigDecimal
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Seeded property tests of the sampler and the domain, 1,000 iterations each. */
class GraphPropertyTest {
    private fun parse(text: String) = GraphGen.parse(text)

    private fun rational(r: Random) = GraphGen.rational(r)

    private val viewport = Viewport(-10.0, 10.0, -10.0, 10.0)

    @Test fun noFalseVerticalLinesAndNoFalseBreaks() {
        val r = Random(20261210)
        var done = 0
        while (done < 1000) {
            val (text, _, poles) = rational(r) ?: continue
            val plot = GraphSampler.sample(parse(text), "x", viewport)
            for (s in plot.segments) {
                for (a in poles) {
                    if (s.xs.first() < a && a < s.xs.last()) fail("$text: segment crosses the pole $a")
                }
            }
            // Away from the poles f is continuous: one segment per gap between poles inside the viewport.
            val inside = poles.count { it > viewport.xMin && it < viewport.xMax }
            assertTrue("$text: ${plot.segments.size} segments for $inside poles", plot.segments.size <= inside + 1)
            assertTrue("$text: too many points", plot.pointCount <= SamplingOptions().maxPoints + 600)
            done++
        }
    }

    private val forms = listOf<(Random) -> String>(
        { r -> "sqrt(${r.nextInt(-4, 5).takeIf { it != 0 } ?: 1}x + ${r.nextInt(-6, 7)})" },
        { r -> "ln(x^2 − ${r.nextInt(0, 10)})" },
        { r -> "1/(x − ${r.nextInt(-5, 6)}) + sqrt(x + ${r.nextInt(0, 9)})" },
        { r -> "ln((x − ${r.nextInt(-5, 0)})/(x − ${r.nextInt(1, 6)}))" },
        { r -> "sqrt(${r.nextInt(1, 30)} − x^2)" },
        { r -> "x/ln(x + ${r.nextInt(0, 4)})" },
        { r -> "e^(1/(x − ${r.nextInt(-4, 5)}))" },
        { r -> "sqrt((x − ${r.nextInt(-6, 0)})(x − ${r.nextInt(0, 7)}))" }
    )

    @Test fun domainIsSound() {
        val r = Random(7)
        repeat(1000) {
            val text = forms[r.nextInt(forms.size)](r)
            val f = parse(text)
            val d = (FunctionStudy.domain(f) as? Outcome.Solved)?.value ?: fail("$text: no domain").let { return }
            val fd = Evaluator.compile(f, "x")
            repeat(60) {
                val x = r.nextDouble(-12.0, 12.0)
                val y = fd(x)
                val defined = !y.isNaN() && !y.isInfinite()
                val inSet = d.set.contains(BigDecimal(x))
                if (defined != inSet) {
                    // Only a point at a boundary may disagree (Double rounding); check slightly inside both sides.
                    val near = listOf(x - 1e-6, x + 1e-6).map { fd(it).let { v -> !v.isNaN() } to d.set.contains(BigDecimal(it)) }
                    if (near.all { it.first == it.second }) return@repeat
                    fail("$text: x = $x, f defined = $defined, in ${d.text()} = $inSet")
                }
            }
        }
    }
}
