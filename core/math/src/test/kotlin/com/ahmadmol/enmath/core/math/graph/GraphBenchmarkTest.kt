package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Timing of the graph on a 1080 px viewport [−10, 10]². Target: under 8 ms per typical function for
 * parse + compile + sample. Numbers go to `build/benchmarks/graph.txt`; the test fails only on a gross regression
 * (median above 50 ms), so a slow CI machine does not break the build.
 */
class GraphBenchmarkTest {
    private val functions = listOf("x^3 − 3x", "(x^2 − 1)/(x − 2)", "x e^(−x)", "ln(x)/x", "tan(x)")
    private val viewport = Viewport(-10.0, 10.0, -10.0, 10.0, 1080, 1080)
    private val parser = MathParser()

    private fun sampleOnce(text: String): Plot {
        val f = ExprBuilder.build((parser.parse(text) as ParseResult.Ok).node)
        return GraphSampler.sample(f, "x", viewport)
    }

    private fun median(runs: Int, block: () -> Unit): Double {
        val times = DoubleArray(runs) {
            val t = System.nanoTime()
            block()
            (System.nanoTime() - t) / 1e6
        }
        times.sort()
        return times[runs / 2]
    }

    @Test fun samplingIsFast() {
        repeat(30) { functions.forEach { sampleOnce(it) } }
        functions.filter { it != "tan(x)" }.forEach { text -> repeat(5) { FunctionStudy.study(text) } }
        val lines = ArrayList<String>()
        lines += "function\tsample_median_ms\tpoints\tsegments\tstudy_median_ms"
        val slow = ArrayList<String>()
        for (text in functions) {
            val plot = sampleOnce(text)
            val sampleMs = median(101) { sampleOnce(text) }
            val studyMs = if (text == "tan(x)") {
                median(21) { FunctionStudy.study(text, interval = "−π/2" to "π/2") }
            } else {
                median(21) { check(FunctionStudy.study(text) is Outcome.Solved) }
            }
            lines += "%s\t%.3f\t%d\t%d\t%.3f".format(text, sampleMs, plot.pointCount, plot.segments.size, studyMs)
            if (sampleMs > 50.0) slow += "$text: $sampleMs ms"
        }
        val out = File("build/benchmarks").apply { mkdirs() }.resolve("graph.txt")
        out.writeText(lines.joinToString("\n", postfix = "\n"))
        println(lines.joinToString("\n"))
        assertTrue("gross regression: $slow", slow.isEmpty())
    }
}
