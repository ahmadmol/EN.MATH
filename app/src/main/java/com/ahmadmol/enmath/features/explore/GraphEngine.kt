package com.ahmadmol.enmath.features.explore

import com.ahmadmol.enmath.core.data.MathInput
import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.graph.FunctionDomain
import com.ahmadmol.enmath.core.math.graph.FunctionStudy
import com.ahmadmol.enmath.core.math.graph.GraphSampler
import com.ahmadmol.enmath.core.math.graph.Plot
import com.ahmadmol.enmath.core.math.graph.Study
import com.ahmadmol.enmath.core.math.graph.Viewport
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

fun interface GraphFunction {
    fun evaluate(x: Double): Double?
}

interface GraphEngine {
    fun evaluate(expression: String, x: Double): Double?
    fun prepare(expression: String): GraphFunction? = GraphFunction { evaluate(expression, it) }
}

/**
 * A curve y = f(x) prepared once by the `:core:math` engine: the parsed expression, its compiled evaluator (NaN
 * outside the domain) and the domain's boundary points, which always break the drawn polyline.
 */
class EngineCurve internal constructor(val expr: Expr, private val f: (Double) -> Double, private val domain: FunctionDomain?) :
    GraphFunction {
    /** Periodic exclusions (zeros of cos in tan x…) as (base, period) pairs, checked before evaluating. */
    private val excluded: List<Pair<Double, Double>> = domain?.periodic.orEmpty().mapNotNull { p ->
        val base = Evaluator.evalOrNull(p.base)?.toDouble() ?: return@mapNotNull null
        val period = Evaluator.evalOrNull(p.period)?.toDouble()?.takeIf { it > 0 } ?: return@mapNotNull null
        base to period
    }

    override fun evaluate(x: Double): Double? {
        if (!x.isFinite()) return null
        for ((base, period) in excluded) {
            val k = (x - base) / period
            if (abs(k - k.roundToLong()) * period < 1e-9) return null
        }
        return f(x).takeIf(Double::isFinite)
    }

    /** Adaptive sampling over [viewport]: segments are broken at poles, jumps and the edges of the domain. */
    fun plot(viewport: Viewport): Plot = GraphSampler.sample(f, viewport, breaks(viewport))

    internal fun breaks(viewport: Viewport): DoubleArray {
        val d = domain ?: return DoubleArray(0)
        val out = ArrayList<Double>()
        fun add(e: Expr) {
            Evaluator.evalOrNull(e)?.toDouble()?.takeIf { it > viewport.xMin && it < viewport.xMax }?.let(out::add)
        }
        when (val s = d.set) {
            is RealSet.Union -> {
                s.intervals.forEach { i ->
                    (i.low as? Bound.Finite)?.let { add(it.value) }
                    (i.high as? Bound.Finite)?.let { add(it.value) }
                }
                s.points.forEach(::add)
            }
            else -> Unit
        }
        for (p in d.periodic) {
            val base = Evaluator.evalOrNull(p.base)?.toDouble() ?: continue
            val period = Evaluator.evalOrNull(p.period)?.toDouble()?.takeIf { it > 0 } ?: continue
            val from = ceil((viewport.xMin - base) / period).toInt()
            val to = floor((viewport.xMax - base) / period).toInt()
            if (to - from > 400) continue
            for (k in from..to) out += base + k * period
        }
        return out.sorted().toDoubleArray()
    }
}

/**
 * The graph tool on the E03 maths engine: any function of x the engine reads (polynomials, rational functions,
 * roots, |x|, eˣ, ln, log, trigonometric functions…) is compiled once and sampled adaptively, with its domain.
 */
class MathGraphEngine : GraphEngine {
    override fun evaluate(expression: String, x: Double): Double? = prepare(expression)?.evaluate(x)

    override fun prepare(expression: String): EngineCurve? {
        val expr = expression(expression) ?: return null
        val domain = (FunctionStudy.domain(expr, VARIABLE) as? Outcome.Solved)?.value
        if (domain?.set == RealSet.Empty) return null
        return EngineCurve(expr, Evaluator.compile(expr, VARIABLE), domain)
    }

    /** دراسة التابع: domain, limits, derivative, variations, asymptotes. Periodic functions are studied on [−π, π]. */
    fun study(expression: String): Outcome<Study> {
        val text = text(expression) ?: return MathEngine.study(expression)
        val whole = MathEngine.study(text, VARIABLE)
        val periodic = (whole as? Outcome.Unsupported)?.reason?.key == "graph.unsupported.periodic_needs_interval"
        return if (periodic) MathEngine.study(text, VARIABLE, "-pi" to "pi") else whole
    }

    companion object {
        const val VARIABLE = "x"

        private fun text(expression: String): String? {
            if (expression.length > 120) return null
            val s = MathInput.graphExpression(expression)
            return s.takeIf { it.isNotBlank() && it.length <= 100 }
        }

        internal fun expression(expression: String): Expr? {
            val text = text(expression) ?: return null
            val expr = try {
                MathEngine.expression(text)
            } catch (_: Exception) {
                return null
            } catch (_: StackOverflowError) {
                return null
            }
            val vars = expr.variables()
            if (vars.any { it != VARIABLE }) return null
            // A constant must have a real value: 1/0 or √−1 is not a function to draw.
            if (vars.isEmpty() && Evaluator.evalOrNull(expr) == null) return null
            return expr
        }
    }
}

/** Grammar support does not depend on whether an individual coordinate is in the domain. */
fun graphSupported(expression: String): Boolean = MathGraphEngine.expression(expression) != null
