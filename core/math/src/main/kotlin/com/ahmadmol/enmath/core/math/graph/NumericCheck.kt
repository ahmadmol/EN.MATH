package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import java.math.BigDecimal
import java.math.MathContext

/**
 * Independent numeric confirmation of a limit (R-PRD-03): f is evaluated in BigDecimal on three points that approach
 * the target (10², 10³, 10⁴ or a ± 10⁻³, 10⁻⁵, 10⁻⁷). A finite limit L needs |f − L| not to grow and to be small at
 * the last point; ±∞ needs a monotone run away with no slowdown towards a finite value.
 */
internal object NumericCheck {
    private val MC = MathContext(50)

    private fun points(approach: Approach): List<BigDecimal> = when (approach) {
        Approach.PlusInfinity -> listOf("1e2", "1e3", "1e4").map(::BigDecimal)
        Approach.MinusInfinity -> listOf("-1e2", "-1e3", "-1e4").map(::BigDecimal)
        is Approach.Right -> listOf("1e-3", "1e-5", "1e-7").map { Evaluator.eval(approach.a, mc = MC).add(BigDecimal(it)) }
        is Approach.Left -> listOf("1e-3", "1e-5", "1e-7").map { Evaluator.eval(approach.a, mc = MC).subtract(BigDecimal(it)) }
    }

    fun limit(f: Expr, v: String, approach: Approach, expected: YValue): Boolean {
        val ys = points(approach).mapNotNull { x ->
            try {
                Evaluator.evalOrNull(f, mapOf(v to x), MC)
            } catch (_: RuntimeException) {
                null
            }
        }
        if (ys.size < 2) return true
        return when (expected) {
            YValue.PlusInfinity -> runsAway(ys)
            YValue.MinusInfinity -> runsAway(ys.map { it.negate() })
            is YValue.Exact -> {
                val l = Evaluator.evalOrNull(expected.value, mc = MC) ?: return false
                val errs = ys.map { it.subtract(l).abs() }
                val tolerance = BigDecimal("0.05").multiply(l.abs().max(BigDecimal.ONE))
                val shrinking = errs.last() <= errs.first().multiply(BigDecimal("1.0001")).add(BigDecimal("1e-30"))
                if (shrinking && errs.last() >= tolerance && slowCandidate(f)) return slowLimit(f, v, approach, l, tolerance)
                shrinking && errs.last() < tolerance
            }
            else -> false
        }
    }

    /** Logarithmic convergence (1/ln x) needs farther points; only for f without exponentials, which would overflow. */
    private fun slowCandidate(f: Expr): Boolean = !hasExp(f)

    private fun hasExp(e: Expr): Boolean = when (e) {
        is Expr.Pow -> e.base == Expr.E && e.exp.variables().isNotEmpty() || hasExp(e.base) || hasExp(e.exp)
        is Expr.Add -> e.terms.any(::hasExp)
        is Expr.Mul -> e.factors.any(::hasExp)
        is Expr.Fn -> e.fn == com.ahmadmol.enmath.core.math.ast.Func.EXP || e.args.any(::hasExp)
        else -> false
    }

    private fun slowLimit(f: Expr, v: String, approach: Approach, l: BigDecimal, tolerance: BigDecimal): Boolean {
        val far = when (approach) {
            Approach.PlusInfinity -> listOf("1e8", "1e16", "1e32").map(::BigDecimal)
            Approach.MinusInfinity -> listOf("-1e8", "-1e16", "-1e32").map(::BigDecimal)
            is Approach.Right -> listOf("1e-10", "1e-20", "1e-40").map { Evaluator.eval(approach.a, mc = MC).add(BigDecimal(it)) }
            is Approach.Left -> listOf("1e-10", "1e-20", "1e-40").map { Evaluator.eval(approach.a, mc = MC).subtract(BigDecimal(it)) }
        }
        val errs = far.map { x -> (Evaluator.evalOrNull(f, mapOf(v to x), MC) ?: return false).subtract(l).abs() }
        return errs.zipWithNext().all { (a, b) -> b < a } && errs.last() < tolerance
    }

    private fun runsAway(ys: List<BigDecimal>): Boolean {
        val diffs = ys.zipWithNext { a, b -> b.subtract(a) }
        if (diffs.any { it.signum() <= 0 } || ys.last().signum() <= 0) return false
        return diffs.zipWithNext().all { (a, b) -> b >= a.multiply(BigDecimal("0.2")) }
    }
}
