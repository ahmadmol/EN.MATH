package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property test of the asymptotes found by the function study, 1,000 iterations. */
class AsymptotePropertyTest {
    private fun study(text: String): Study = (FunctionStudy.study(GraphGen.parse(text)) as? Outcome.Solved)?.value
        ?: throw AssertionError("$text: no study")

    @Test fun asymptotesHoldNumerically() {
        val r = Random(99)
        var done = 0
        while (done < 1000) {
            val (text, fd, poles) = GraphGen.rational(r) ?: continue
            val s = study(text)
            for (a in s.asymptotes) {
                when (a) {
                    is Asymptote.Vertical -> {
                        val x = Evaluator.eval(a.x).toDouble()
                        assertTrue("$text: no pole at $x", abs(fd(x - 1e-7)) > 1e4 || abs(fd(x + 1e-7)) > 1e4)
                    }
                    is Asymptote.Horizontal -> {
                        val x = if (a.side == Side.PLUS_INFINITY) 1e7 else -1e7
                        assertEquals("$text: horizontal", Evaluator.eval(a.y).toDouble(), fd(x), 1e-2)
                    }
                    is Asymptote.Oblique -> {
                        val x = if (a.side == Side.PLUS_INFINITY) 1e7 else -1e7
                        val line = Evaluator.eval(a.slope).toDouble() * x + Evaluator.eval(a.intercept).toDouble()
                        assertEquals("$text: oblique", line, fd(x), 1e-2)
                    }
                }
            }
            val vertical = s.asymptotes.filterIsInstance<Asymptote.Vertical>().map { Evaluator.eval(it.x).toDouble() }
            for (a in poles) assertTrue("$text: pole $a is not a vertical asymptote", vertical.any { abs(it - a) < 1e-12 })
            // deg P ≤ deg Q + 1: a horizontal or oblique asymptote at both ends.
            val sides = s.asymptotes.filter { it !is Asymptote.Vertical }.size
            if (s.table.columns.first().value != YValue.PlusInfinity && s.table.columns.first().value != YValue.MinusInfinity) {
                assertTrue("$text: no side asymptote", sides >= 1)
            }
            done++
        }
    }
}
