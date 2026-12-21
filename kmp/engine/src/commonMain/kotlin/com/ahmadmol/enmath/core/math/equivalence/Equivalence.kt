package com.ahmadmol.enmath.core.math.equivalence

import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.random.Random

/** Where a variable may take values. Bounds are inclusive unless marked open; [integer] for indices such as n. */
data class VarRange(
    val low: Double = -10.0,
    val high: Double = 10.0,
    val lowOpen: Boolean = false,
    val highOpen: Boolean = false,
    val integer: Boolean = false
) {
    fun contains(v: Double): Boolean =
        (if (lowOpen) v > low else v >= low) && (if (highOpen) v < high else v <= high) && (!integer || v == Math.floor(v))

    companion object {
        val REALS = VarRange()
        val POSITIVE = VarRange(0.0, 10.0, lowOpen = true)
        val NATURAL = VarRange(0.0, 30.0, integer = true)
    }
}

enum class Verdict { EQUIVALENT, NOT_EQUIVALENT, UNKNOWN }

/**
 * How the verdict was reached. G-ARCH control (2): random numeric agreement alone does not prove equivalence, so
 * [NUMERIC] is reported as such and the caller's policy decides whether to accept it; [SYMBOLIC] is a proof on the
 * common domain; [COUNTEREXAMPLE] is a proof of difference (confirmed at higher precision).
 */
enum class Method { SYMBOLIC, NUMERIC, COUNTEREXAMPLE, NONE }

data class EquivalenceResult(
    val verdict: Verdict,
    val method: Method,
    /** False when a sampled point is in the domain of exactly one side (`(x²−1)/(x−1)` vs `x+1` at x = 1 is not sampled, so null). */
    val sameDomain: Boolean?,
    val counterexample: Map<String, BigDecimal>? = null,
    val points: Int = 0
) {
    val isEquivalent get() = verdict == Verdict.EQUIVALENT
    val isProven get() = method == Method.SYMBOLIC || method == Method.COUNTEREXAMPLE
}

/**
 * `equivalent(a, b, domain)` (ARCHITECTURE_PLAN §6.1): canonical comparison, then expansion and a common
 * denominator, then 20 sampled points evaluated at 40 digits on the given domain.
 */
object Equivalence {
    private const val POINTS = 20
    private const val MAX_TRIES = 400
    private val MC = MathContext(40, RoundingMode.HALF_EVEN)
    private val MC_CONFIRM = MathContext(70, RoundingMode.HALF_EVEN)
    private val TOL = BigDecimal("1e-28")
    private val SPECIAL = listOf(0.0, 1.0, -1.0, 2.0, -2.0, 0.5, -0.5, 3.0, -3.0, 10.0)

    fun check(a: Expr, b: Expr, domain: Map<String, VarRange> = emptyMap(), seed: Long = 20_261_209L): EquivalenceResult {
        val vars = (a.variables() + b.variables()).sorted()
        val symbolic = symbolicZero(a, b)
        val sample = sample(a, b, vars, domain, seed)
        if (symbolic) return EquivalenceResult(Verdict.EQUIVALENT, Method.SYMBOLIC, sample.sameDomain, null, sample.points)
        if (sample.counterexample != null) {
            return EquivalenceResult(Verdict.NOT_EQUIVALENT, Method.COUNTEREXAMPLE, sample.sameDomain, sample.counterexample, sample.points)
        }
        if (sample.points >= POINTS || vars.isEmpty() && sample.points > 0) {
            return EquivalenceResult(Verdict.EQUIVALENT, Method.NUMERIC, sample.sameDomain, null, sample.points)
        }
        return EquivalenceResult(Verdict.UNKNOWN, Method.NONE, sample.sameDomain, null, sample.points)
    }

    /** True when a − b simplifies to 0 directly, after expansion, or over a common denominator. */
    fun symbolicZero(a: Expr, b: Expr): Boolean {
        val d = Simplifier.simplify(Simplifier.sub(Simplifier.simplify(a), Simplifier.simplify(b)))
        if (d == Expr.ZERO) return true
        return try {
            if (Algebra.expand(d) == Expr.ZERO) return true
            val f = Algebra.together(d)
            Algebra.expand(f.numerator) == Expr.ZERO
        } catch (_: ArithmeticException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private class Sample(val points: Int, val sameDomain: Boolean?, val counterexample: Map<String, BigDecimal>?)

    private fun sample(a: Expr, b: Expr, vars: List<String>, domain: Map<String, VarRange>, seed: Long): Sample {
        val rnd = Random(seed)
        var ok = 0
        var oneSided = false
        var tries = 0
        if (vars.isEmpty()) {
            val va = Evaluator.evalOrNull(a, emptyMap(), MC)
            val vb = Evaluator.evalOrNull(b, emptyMap(), MC)
            if (va == null || vb == null) return Sample(0, (va == null) == (vb == null), null)
            if (!close(va, vb)) return confirm(a, b, emptyMap())?.let { Sample(1, true, it) } ?: Sample(1, true, null)
            return Sample(1, true, null)
        }
        while (ok < POINTS && tries < MAX_TRIES) {
            val env = vars.associateWith { v -> BigDecimal(pick(rnd, domain[v] ?: VarRange.REALS, tries)) }
            tries++
            val va = Evaluator.evalOrNull(a, env, MC)
            val vb = Evaluator.evalOrNull(b, env, MC)
            if ((va == null) != (vb == null)) oneSided = true
            if (va == null || vb == null) continue
            ok++
            if (!close(va, vb)) {
                confirm(a, b, env)?.let { return Sample(ok, if (oneSided) false else null, it) }
            }
        }
        return Sample(ok, if (oneSided) false else null, null)
    }

    private fun confirm(a: Expr, b: Expr, env: Map<String, BigDecimal>): Map<String, BigDecimal>? {
        val va = Evaluator.evalOrNull(a, env, MC_CONFIRM) ?: return null
        val vb = Evaluator.evalOrNull(b, env, MC_CONFIRM) ?: return null
        return if (close(va, vb)) null else env
    }

    private fun close(x: BigDecimal, y: BigDecimal): Boolean {
        val scale = maxOf(BigDecimal.ONE, x.abs(), y.abs())
        return x.subtract(y).abs() <= TOL.multiply(scale)
    }

    /** First the usual special points, then random values; rational-looking values avoid accidental zeros. */
    private fun pick(rnd: Random, r: VarRange, i: Int): Double {
        if (i < SPECIAL.size && r.contains(SPECIAL[i])) return SPECIAL[i]
        repeat(50) {
            val v = if (r.integer) {
                (r.low.toInt() + rnd.nextInt(maxOf(1, (r.high - r.low).toInt() + 1))).toDouble()
            } else {
                val lo = maxOf(r.low, -1e6)
                val hi = minOf(r.high, 1e6)
                val raw = lo + rnd.nextDouble() * (hi - lo)
                Rational.of(Math.round(raw * 97).toLong(), 97).toDouble()
            }
            if (r.contains(v)) return v
        }
        return (r.low + r.high) / 2
    }
}
