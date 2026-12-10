package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.steps.Step
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Numerical checker of `Recompute("limit;v;point;side")` steps (point: a number in ASCII, `+oo` or `-oo`; side:
 * `both`, `left`, `right`, or `seq` for a sequence). `before` is the function; `after` is the claimed value — a
 * number, one of the [LimitNotation] markers (+∞, −∞, 0⁺, 0⁻, «غير موجودة») — or another function of v, meaning that both
 * functions have the same limit.
 *
 * The function is evaluated at 160 significant digits at points approaching the limit: a ± 10⁻ᵏ for
 * k = 3, 4, 5, 6, 8, 12, 16, 24, 32, 48, 64, or x = ±10, ±20, ±50, ±100, ±300, then ±10ᵏ for
 * k = 3, 4, 5, 6, 8, 12, 16, 24, 32, 48, 64 (for sequences even and odd n separately, see [seq]). Points where the
 * function cannot be evaluated (overflow of e^x beyond x = 10⁵, trigonometric arguments beyond 10¹²) are skipped;
 * at least three points are required. Acceptance, honestly stated:
 * - finite L: |f − L| ≤ 10⁻¹²·max(1, |L|) at the closest point, and the error does not grow from the farthest
 *   point to the closest (up to 10⁻¹²⁰ of rounding); so a limit approached more slowly than that (1/ln x) is rejected, never accepted;
 * - +∞ (−∞): along the longest tail of at least three points the values increase (decrease) strictly, end positive
 *   (negative), and the last is at least ten times the first of the tail in absolute value;
 * - 0⁺ / 0⁻: limit 0 as above, with every value of the sign;
 * - ∄: the two sides (or even and odd terms) satisfy different claims, or one side has an infinite limit and the
 *   other a finite one;
 * - another function: both functions satisfy the same claim (same finite limit within 10⁻¹⁰, or the same infinity).
 * This is evidence at high precision, not a proof; every claim it accepts was produced by a curriculum rule.
 */
internal object LimitCheck {
    private val MC = MathContext(160, RoundingMode.HALF_EVEN)
    private val ROUNDING = BigDecimal("1e-120")
    private val NEAR = listOf(3, 4, 5, 6, 8, 12, 16, 24, 32, 48, 64)
    private val FAR: List<BigDecimal> = listOf(
        "10", "20", "50", "100", "300", "1e3", "1e4", "1e5", "1e6", "1e8", "1e12", "1e16", "1e24", "1e32", "1e48", "1e64"
    )
        .map(::BigDecimal)

    private sealed interface Claim {
        data class Finite(val value: BigDecimal, val sign: Int = 0) : Claim
        data object PlusInf : Claim
        data object MinusInf : Claim
        data object NoLimit : Claim
    }

    fun check(step: Step): String? {
        val p = CalculusCheckers.params(step)
        if (p.size != 4) return "limit needs v, point, side"
        val v = p[1]
        val f = CalculusCheckers.expr(step.before) ?: return "limit needs an expression"
        val after = CalculusCheckers.expr(step.after) ?: return "limit needs a value"
        val sequences = when (p[3]) {
            "seq" -> seq(p[2]).let { listOf(it.first, it.second) }
            "both" -> listOf(points(p[2], 1), points(p[2], -1))
            "right" -> listOf(points(p[2], 1))
            "left" -> listOf(points(p[2], -1))
            else -> return "unknown side ${p[3]}"
        }
        if (p[3] == "both" && (p[2] == "+oo" || p[2] == "-oo")) return verifySide(f, after, v, sequences[0])
        if (after is Expr.Var && after.name == LimitNotation.NO_LIMIT.name) {
            if (sequences.size != 2) return "no limit needs two sides"
            val a = classify(f, v, sequences[0])
            val b = classify(f, v, sequences[1])
            if (a == null || b == null) return "one side has no clear behaviour"
            return if (differ(a, b)) null else "both sides have the same limit"
        }
        for (s in sequences) verifySide(f, after, v, s)?.let { return it }
        return null
    }

    private fun verifySide(f: Expr, after: Expr, v: String, xs: List<BigDecimal>): String? {
        if (after.contains(v)) {
            val a = classify(f, v, xs) ?: return "the function has no clear limit"
            val b = classify(after, v, xs) ?: return "the other function has no clear limit"
            return if (!differ(a, b)) null else "the two functions have different limits"
        }
        val claim = claimOf(after) ?: return "value is not a number"
        val values = values(f, v, xs)
        if (values.size < 3) return "too few points where the function is defined"
        return if (holds(claim, values)) null else "the values do not approach $after"
    }

    private fun claimOf(after: Expr): Claim? = when ((after as? Expr.Var)?.name) {
        LimitNotation.PLUS_INFINITY.name -> Claim.PlusInf
        LimitNotation.MINUS_INFINITY.name -> Claim.MinusInf
        LimitNotation.ZERO_PLUS.name -> Claim.Finite(BigDecimal.ZERO, 1)
        LimitNotation.ZERO_MINUS.name -> Claim.Finite(BigDecimal.ZERO, -1)
        LimitNotation.NO_LIMIT.name -> Claim.NoLimit
        else -> if (after.variables().isEmpty()) Evaluator.evalOrNull(after, emptyMap(), MC)?.let { Claim.Finite(it) } else null
    }

    private fun holds(claim: Claim, ys: List<BigDecimal>): Boolean = when (claim) {
        is Claim.Finite -> {
            val tol = BigDecimal("1e-12").multiply(BigDecimal.ONE.max(claim.value.abs()))
            val errs = ys.map { it.subtract(claim.value, MC).abs() }
            // "Does not grow" up to the rounding of the 160-digit evaluation (a constant −1 may end at −0.99…98).
            errs.last() <= tol &&
                errs.last() <= errs.first().add(ROUNDING.multiply(BigDecimal.ONE.max(claim.value.abs()))) &&
                (claim.sign == 0 || ys.all { it.signum() == claim.sign })
        }
        Claim.PlusInf -> monotone(ys, 1)
        Claim.MinusInf -> monotone(ys, -1)
        Claim.NoLimit -> false
    }

    /**
     * Strictly monotone towards ±∞ along the longest tail of the points (at least three), ending at least ten times
     * the tail's first value (so that x² − 50x, which decreases first, and ln x, which grows slowly, are both seen).
     */
    private fun monotone(all: List<BigDecimal>, dir: Int): Boolean {
        if (all.size < 3 || all.last().signum() != dir) return false
        var start = all.size - 1
        while (start > 0 && all[start].subtract(all[start - 1], MC).signum() == dir) start--
        val ys = all.subList(start, all.size)
        if (ys.size < 3) return false
        return ys.last().abs() >= BigDecimal.TEN.multiply(BigDecimal.ONE.max(ys.first().abs()))
    }

    /** The behaviour of f along the points: a finite limit (estimated), +∞ or −∞; null when unclear. */
    private fun classify(f: Expr, v: String, xs: List<BigDecimal>): Claim? {
        val ys = values(f, v, xs)
        if (ys.size < 3) return null
        if (monotone(ys, 1)) return Claim.PlusInf
        if (monotone(ys, -1)) return Claim.MinusInf
        val last = ys.last()
        val prev = ys[ys.size - 2]
        val scale = BigDecimal.ONE.max(last.abs())
        if (last.subtract(prev, MC).abs() > BigDecimal("1e-12").multiply(scale)) return null
        return Claim.Finite(last)
    }

    private fun differ(a: Claim, b: Claim): Boolean = when {
        a is Claim.Finite && b is Claim.Finite -> a.value.subtract(b.value, MC).abs() >
            BigDecimal("1e-10").multiply(BigDecimal.ONE.max(a.value.abs()))
        else -> a != b
    }

    private fun values(f: Expr, v: String, xs: List<BigDecimal>): List<BigDecimal> = xs.mapNotNull { x ->
        try {
            Evaluator.evalOrNull(f, mapOf(v to x), MC)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun points(point: String, dir: Int): List<BigDecimal> = when (point) {
        "+oo" -> FAR
        "-oo" -> FAR.map { it.negate() }
        else -> {
            val a = Evaluator.eval(CalculusCheckers.parse(point), emptyMap(), MC)
            NEAR.map { a.add(BigDecimal.ONE.scaleByPowerOfTen(-it).multiply(BigDecimal(dir)), MC) }
        }
    }

    /**
     * Even and odd terms of a sequence: n = 10, 100, 1000, 2000, 4000, 9998 (where qⁿ with q < 0 can still be
     * evaluated) then 10ᵏ, and the next integer of each.
     */
    private fun seq(point: String): Pair<List<BigDecimal>, List<BigDecimal>> {
        require(point == "+oo") { "sequences tend to +∞" }
        val even = listOf(10, 100, 1000, 2000, 4000, 9998).map { BigDecimal(it) } + FAR.filter { it > BigDecimal(10_000) }
        return even to even.map { it.add(BigDecimal.ONE) }
    }
}
