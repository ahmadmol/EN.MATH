package com.ahmadmol.enmath.core.math.review

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.graph.DerivativeMark
import com.ahmadmol.enmath.core.math.graph.Variation
import com.ahmadmol.enmath.core.math.graph.VariationTable
import com.ahmadmol.enmath.core.math.graph.XValue
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.render.LinearText
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Exports 100 worked solutions (Arabic and English) for the Math LXD review of E03.
 * Run: `LXD_SAMPLE=1 ./gradlew :core:math:test --tests "*LxdSampleExport"`; output in `build/lxd/sample.md`.
 */
class LxdSampleExport {
    private fun show(s: Statement): String = if (s is Statement.Expression) LinearText.of(s.expr) else s.text()

    /**
     * جدول التغيرات as a Markdown table: x, the sign of f′ (0 where it vanishes, ‖ where it is not defined) and the
     * variations of f (values, limits, ↗ ↘; ‖ at a forbidden value, with the one-sided limits on each side).
     */
    private fun variationTable(t: VariationTable): String {
        val xs = ArrayList<String>()
        val ds = ArrayList<String>()
        val fs = ArrayList<String>()
        t.columns.forEachIndexed { i, c ->
            val infinite = c.x == XValue.MinusInfinity || c.x == XValue.PlusInfinity
            val defined = c.value != null && !infinite
            xs += c.x.text()
            ds += when {
                infinite -> ""
                !defined || c.derivative == DerivativeMark.UNDEFINED -> "‖"
                c.derivative == DerivativeMark.ZERO -> "0"
                else -> ""
            }
            fs += when {
                infinite || defined -> c.value?.text() ?: ""
                else -> listOfNotNull(c.leftLimit?.text(), "‖", c.rightLimit?.text()).joinToString(" ")
            }
            if (i < t.intervals.size) {
                val iv = t.intervals[i]
                xs += ""
                ds += when {
                    iv.variation == Variation.OUTSIDE_DOMAIN -> "‖"
                    iv.derivativeSign > 0 -> "+"
                    iv.derivativeSign < 0 -> "−"
                    else -> "0"
                }
                fs += when (iv.variation) {
                    Variation.INCREASING -> "↗"
                    Variation.DECREASING -> "↘"
                    Variation.CONSTANT -> "→"
                    Variation.OUTSIDE_DOMAIN -> "‖"
                }
            }
        }
        fun line(cells: List<String>) = cells.joinToString(" | ", "| ", " |\n")
        return "جدول التغيرات:\n\n" + line(listOf(t.variable) + xs) + line(List(xs.size + 1) { "---" }) +
            line(listOf("f′(${t.variable})") + ds) + line(listOf("f(${t.variable})") + fs)
    }

    @Test fun export() {
        assumeTrue(System.getenv("LXD_SAMPLE") == "1")
        val cases: List<Pair<String, () -> Outcome<*>>> = listOf(
            // Grade 9 algebra (25)
            "3 + 4 × (5 − 2)^2", "2/3 + 5/6", "(3/4) ÷ (9/8)", "2^3 × 2^(−5)", "√12 + √27", "√50 − 3√2", "√3 × √15",
            "5/√5", "2/(√3 − 1)", "(√5 + 1)/(√5 − 1)"
        ).map { t -> "simplify: $t" to { MathEngine.simplifySteps(t) } } +
            listOf("3(2x − 5)", "(x + 3)(x − 2)", "(2x + 1)^2", "(x − 4)^2", "(3x − 2)(3x + 2)", "(x + 1)(x^2 − x + 1)")
                .map { t -> "expand: $t" to { MathEngine.expand(t) } } +
            listOf("6x^2 − 9x", "x^2 − 16", "4x^2 + 12x + 9", "x^2 − 5x + 6", "2x^2 + 7x + 3", "x^3 + 2x^2 − x − 2", "x^2 − 12")
                .map { t -> "factor: $t" to { MathEngine.factor(t) } } +
            listOf("(x^2 − 4)/(x^2 + 4x + 4)", "1/(x − 1) − 1/(x + 1)").map { t -> "simplify: $t" to { MathEngine.simplifySteps(t) } } +
            // Equations, inequalities, systems (40)
            listOf(
                "3x − 7 = 2x + 5", "2(x − 3) + 4 = 5x − 8", "x/2 + x/3 = 10", "(x + 1)/4 − (x − 2)/6 = 1", "4x − 2 = 4x + 1",
                "2x − 5 < 3x + 1", "−3x + 6 ≥ 0", "x/3 − 1 ≤ (x + 2)/2",
                "x^2 − 5x + 6 = 0", "2x^2 + 3x − 2 = 0", "x^2 + 4x − 1 = 0", "x^2 − 6x + 9 = 0", "x^2 + x + 1 = 0", "3x^2 − 12 = 0",
                "x^2 − 7x = 0", "(2x − 1)(x + 3) = 0", "x^3 − 4x = 0", "(x + 2)/(x − 1) = 3", "1/x + 1/(x − 2) = 0",
                "x + y = 5; 2x − y = 1", "3x + 2y = 7; 5x − 3y = −1", "x + y + z = 6; x − y + z = 2; 2x + y − z = 1",
                "x^2 − 3x − 4 > 0", "(x − 1)(x + 2) ≤ 0", "(2x − 1)/(x + 3) ≥ 0", "−x^2 + 4 < 0",
                "e^(2x − 1) = e^(x + 3)", "e^x = 5", "ln(x) = 2", "ln(2x − 1) = ln(x + 3)", "e^(2x) − 3e^x + 2 = 0",
                "ln(x)^2 − ln(x) − 2 = 0", "e^x > 2", "ln(x − 1) < 0", "x^4 − 5x^2 + 4 = 0", "x^4 − x^2 − 12 = 0",
                "|2x − 3| = 5", "|x + 1| < 4", "|3x − 6| ≥ 3", "x^2 − 2x − 8 = 0"
            ).map { t -> "solve: $t" to { MathEngine.solve(t) } } +
            listOf("x + y = 5; 2x − y = 1" to "elimination", "x^2 + 4x − 1 = 0" to "canonical_form", "x^2 − 5x + 6 = 0" to "factoring")
                .map { (t, m) ->
                    "solve [$m]: $t" to { MathEngine.solve(t, method = com.ahmadmol.enmath.core.math.solve.Method.of(m)) }
                } +
            // Calculus and sequences (32)
            listOf(
                "x^3 − 3x^2 + 2", "(2x + 1)^3", "x e^x", "(x + 1)/(x − 1)", "ln(x^2 + 1)", "√(2x + 1)", "e^(−x^2)", "sin(2x) cos x",
                "x ln x − x", "(x^2 + 1)/x"
            ).map { t -> "derivative: $t" to { MathEngine.derivative(t) } } +
            listOf(
                Triple("(x^2 − 1)/(x − 1)", "1", 0), Triple("(√(x + 1) − 1)/x", "0", 0), Triple("(2x^2 + 3)/(x^2 − 1)", "+oo", 1),
                Triple("√(x^2 + 1) − x", "+oo", 1), Triple("sin(3x)/x", "0", 0), Triple("(e^x − 1)/x", "0", 0),
                Triple("x e^(−x)", "+oo", 1), Triple("ln(x)/x", "+oo", 1), Triple("x ln x", "0", 2), Triple("1/(x − 2)", "2", 3)
            ).map { (t, p, k) ->
                "limit: $t, x → $p" to {
                    val point = when (k) {
                        1 -> LimitPoint.PlusInfinity
                        else -> LimitPoint.At(MathEngine.expression(p))
                    }
                    val side = if (k ==
                        2
                    ) {
                        com.ahmadmol.enmath.core.math.calculus.Side.RIGHT
                    } else {
                        com.ahmadmol.enmath.core.math.calculus.Side.BOTH
                    }
                    MathEngine.limit(t, "x", point, side)
                }
            } +
            listOf("3x^2 − 4x + 1", "(2x + 1)^4", "2x/(x^2 + 1)", "e^(3x − 1)", "cos(2x)", "1/(2x + 5)", "x(x^2 + 1)^3", "1/√(x + 1)")
                .map { t -> "antiderivative: $t" to { MathEngine.antiderivative(t) } } +
            listOf(Triple("2x + 1", "0", "2"), Triple("e^x", "0", "1"), Triple("1/x", "1", "e"), Triple("sin x", "0", "π"))
                .map { (t, a, b) -> "integral: $t from $a to $b" to { MathEngine.integral(t, "x", a, b) } } +
            // Function studies (3)
            listOf("x^3 − 3x", "(x^2 − 1)/(x − 2)", "x e^(−x)").map { t -> "study: $t" to { MathEngine.study(t) } }
        val out = StringBuilder("# E03: 100 worked solutions for the Math LXD review\n\n")
        cases.forEachIndexed { i, (title, run) ->
            out.append("## ${i + 1}. $title\n\n")
            when (
                val o = try {
                    run()
                } catch (
                    e: Exception
                ) {
                    Outcome.Unsupported(
                        com.ahmadmol.enmath.core.math.i18n.Message(
                            "unsupported.out_of_scope",
                            mapOf(
                                "what" to e.toString()
                            )
                        )
                    )
                }
            ) {
                is Outcome.Solved<*> -> {
                    out.append("method: `${o.method}`\n\n")
                    if (o.steps.isNotEmpty()) out.append("| # | rule | before → after | شرح | explanation |\n|---|---|---|---|---|\n")
                    o.steps.forEachIndexed { j, s ->
                        val cell = { x: String -> x.replace("|", "\\|").replace("\n", " ") }
                        out.append("| ${j + 1} | `${s.ruleId}` | ${cell(show(s.before))} → ${cell(show(s.after))} | ")
                        out.append("${cell(s.explanation.text(Lang.AR))} | ${cell(s.explanation.text(Lang.EN))} |\n")
                    }
                    if (o.value is com.ahmadmol.enmath.core.math.graph.Study) {
                        val st = o.value as com.ahmadmol.enmath.core.math.graph.Study
                        st.explanation().forEach { m -> out.append("- ${m.text(Lang.AR)}\n") }
                        out.append("\n").append(variationTable(st.table))
                    }
                }
                is Outcome.Unsupported -> out.append("**Unsupported:** ${o.reason.text(Lang.AR)} / ${o.reason.text(Lang.EN)}\n")
            }
            out.append("\n")
        }
        File("build/lxd").mkdirs()
        File("build/lxd/sample.md").writeText(out.toString())
        println("LXD sample: ${cases.size} cases")
    }
}
