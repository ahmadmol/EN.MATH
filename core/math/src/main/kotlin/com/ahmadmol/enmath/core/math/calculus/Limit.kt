package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.calculus.CalcText.msg
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import java.math.MathContext

/** Where the variable tends. */
sealed interface LimitPoint {
    data class At(val value: Expr) : LimitPoint
    data object PlusInfinity : LimitPoint
    data object MinusInfinity : LimitPoint
}

/** From which side a finite point is approached (ignored at ±∞). */
enum class Side { BOTH, LEFT, RIGHT }

/** Value of a limit. */
sealed interface LimitValue {
    data class Finite(val value: Expr) : LimitValue
    data object PlusInfinity : LimitValue
    data object MinusInfinity : LimitValue
    data object DoesNotExist : LimitValue
}

/**
 * Limits (النهايات) with the textbook method: direct substitution when the function is continuous at the point;
 * otherwise the limit rules on sums, products, quotients and composite functions, with the sign of 0 (0⁺ / 0⁻)
 * for a non-zero number over 0. When an indeterminate form appears (0/0, ∞/∞, ∞ − ∞, 0 × ∞) the techniques are
 * tried in this order: factor and cancel (rational functions), conjugate (square roots), dominant term
 * (polynomials, rational functions, powers and square roots at ±∞), famous limits (sin u/u, tan u/u,
 * (e^u − 1)/u, ln(1 + u)/u, (1 − cos u)/u², and the growth comparisons xⁿe^(−x), e^x/xⁿ, ln x/xⁿ, xⁿ ln x at 0⁺,
 * xⁿe^x at −∞). Anything else is [Outcome.Unsupported].
 *
 * A two-sided limit at a point where the function is defined on one side only is the limit on that side (the
 * domain of the function). Every claim `lim … = …` is a `Recompute("limit;v;point;side")` step checked
 * numerically by [LimitCheck]; every rewrite of the function is checked for equivalence near the point.
 */
object Limit {
    fun of(f: Expr, v: String, point: LimitPoint, side: Side = Side.BOTH): Outcome<LimitValue> {
        CalculusCheckers.ensure()
        if (f.variables().any { it != v }) return CalcText.unsupported("other_variables")
        if (point is LimitPoint.At && point.value.variables().isNotEmpty()) return CalcText.unsupported("other_variables")
        return solve(f, v, point, if (point is LimitPoint.At) side else Side.BOTH, sequence = false)
    }

    /** Limit of the sequence uₙ (n integer → +∞); qⁿ with q ≤ −1 has no limit. */
    internal fun ofSequence(u: Expr, n: String): Outcome<LimitValue> {
        CalculusCheckers.ensure()
        return solve(u, n, LimitPoint.PlusInfinity, Side.BOTH, sequence = true)
    }

    private fun solve(f: Expr, v: String, point: LimitPoint, side0: Side, sequence: Boolean): Outcome<LimitValue> {
        val e = try {
            Simplifier.simplify(f)
        } catch (_: ArithmeticException) {
            return CalcText.unsupported("limit_undefined")
        }
        var side = side0
        val steps = ArrayList<Step>()
        if (point is LimitPoint.At && side == Side.BOTH) {
            val a = Evaluator.evalOrNull(point.value, emptyMap(), MC) ?: return CalcText.unsupported("limit_undefined")
            val right = definedNear(e, v, a, 1)
            val left = definedNear(e, v, a, -1)
            side = when {
                right && left -> Side.BOTH
                right -> Side.RIGHT
                left -> Side.LEFT
                else -> return CalcText.unsupported("limit_domain")
            }
        }
        val domain = mapOf(v to domainNear(point, side))
        // x/√x is √x before any rule: the cancellation is shown, not done silently (review round 2, mn-12).
        if (!sequence && cancels(f, v) && ExprPrinter.unicode(f) != ExprPrinter.unicode(e)) {
            steps += CalcText.step("limit.simplify", f, e, msg("limit.simplify", "g" to e))
        }
        return try {
            val s = Solver(v, point, side, sequence, steps)
            val value = s.top(e)
            StepVerifier.guard(Outcome.Solved(value, steps, "limit.rules"), domain)
        } catch (_: NeedsSides) {
            // A non-zero number over 0 whose sign differs on the two sides: one-sided limits.
            oneSided(e, v, point, sequence, steps, domain)
        } catch (u: CalcUnsupported) {
            CalcText.unsupported(u.key, u.detail)
        } catch (ex: ArithmeticException) {
            CalcText.unsupported("limit_technique", ex.message ?: "")
        }
    }

    /** A product with a denominator in [v] (x/√x, x²/x): simplifying it cancels a factor. */
    private fun cancels(f: Expr, v: String): Boolean = f is Expr.Mul &&
        f.factors.any { it is Expr.Pow && it.base.contains(v) && (it.exp as? Expr.Num)?.value?.signum == -1 } &&
        f.factors.any { !(it is Expr.Pow && (it.exp as? Expr.Num)?.value?.signum == -1) && it.contains(v) }

    /** The limits on the right and on the left; a side that no rule handles makes the whole limit unsupported. */
    private fun oneSided(
        e: Expr,
        v: String,
        point: LimitPoint,
        sequence: Boolean,
        steps: ArrayList<Step>,
        domain: Map<String, VarRange>
    ): Outcome<LimitValue> = try {
        steps.clear()
        val rs = Solver(v, point, Side.RIGHT, sequence, steps)
        val r = rs.top(e)
        val ls = Solver(v, point, Side.LEFT, sequence, steps)
        val l = ls.top(e)
        val value = if (r == l) r else LimitValue.DoesNotExist
        val shown = if (r == l) rs.shown(r) else LimitNotation.NO_LIMIT
        // The limit is not at 2⁺ or 2⁻ but at 2; an infinite one-sided limit makes x = 2 a vertical asymptote.
        val infinite = listOf(r, l).any { it == LimitValue.PlusInfinity || it == LimitValue.MinusInfinity }
        val key = when {
            r == l -> "limit.both_sides_equal"
            infinite -> "limit.no_limit_asymptote"
            else -> "limit.no_limit"
        }
        steps += CalcText.step(
            "limit.both_sides",
            e,
            shown,
            msg(key, "f" to e, "point" to rs.pointBare(), "right" to rs.shown(r), "left" to ls.shown(l)),
            Transform.Recompute(rs.op(Side.BOTH))
        )
        StepVerifier.guard(Outcome.Solved(value, steps, "limit.one_sided"), domain)
    } catch (_: NeedsSides) {
        CalcText.unsupported("limit_technique", "sides")
    } catch (u: CalcUnsupported) {
        CalcText.unsupported(u.key, u.detail)
    } catch (ex: ArithmeticException) {
        CalcText.unsupported("limit_technique", ex.message ?: "")
    }

    internal val MC = MathContext(80)

    /** Defined at two of a ± 10⁻³, 10⁻⁵, 10⁻⁹, 10⁻³⁰ (e^(1/x) overflows at the closest points but is defined). */
    private fun definedNear(e: Expr, v: String, a: BigDecimal, dir: Int): Boolean = listOf("1e-3", "1e-5", "1e-9", "1e-30").count { h ->
        Evaluator.evalOrNull(e, mapOf(v to a.add(BigDecimal(h).multiply(BigDecimal(dir)), MC)), MC) != null
    } >= 2

    private fun domainNear(point: LimitPoint, side: Side): VarRange = when (point) {
        LimitPoint.PlusInfinity -> VarRange(1.5, 1000.0)
        LimitPoint.MinusInfinity -> VarRange(-1000.0, -1.5)
        is LimitPoint.At -> {
            val a = Evaluator.eval(point.value).toDouble()
            when (side) {
                Side.RIGHT -> VarRange(a, a + 1, lowOpen = true)
                Side.LEFT -> VarRange(a - 1, a, highOpen = true)
                Side.BOTH -> VarRange(a - 1, a + 1)
            }
        }
    }
}

internal class NeedsSides : RuntimeException("one-sided limits needed")

/** Internal limit value: a finite value with the sign of the approach when it is 0, ±∞, or no limit (sequences). */
private sealed interface LV {
    data class Fin(val value: Expr, val sign: Int = 0) : LV {
        val isZero get() = value == Expr.ZERO
    }

    data object PInf : LV
    data object NInf : LV
    data object Dne : LV
}

private class Solver(val v: String, val point: LimitPoint, val side: Side, val sequence: Boolean, val steps: MutableList<Step>) {
    private val x = Expr.Var(v)
    private var depth = 0
    private val atInfinity = point !is LimitPoint.At
    private val a: Expr? = (point as? LimitPoint.At)?.value
    private val mc = MathContext(80)
    private val aNum: BigDecimal? = a?.let { Evaluator.eval(it, emptyMap(), mc) }

    fun op(s: Side = side): String {
        val p = when (point) {
            is LimitPoint.At -> ExprPrinter.ascii(point.value)
            LimitPoint.PlusInfinity -> "+oo"
            LimitPoint.MinusInfinity -> "-oo"
        }
        val sd = if (sequence) "seq" else s.name.lowercase()
        return "limit;$v;$p;$sd"
    }

    fun pointText(): String = when (point) {
        is LimitPoint.At -> ExprPrinter.unicode(point.value) + when (side) {
            Side.RIGHT -> "⁺"
            Side.LEFT -> "⁻"
            Side.BOTH -> ""
        }
        LimitPoint.PlusInfinity -> "+∞"
        LimitPoint.MinusInfinity -> "−∞"
    }

    /** The point without the side (`2`, not `2⁺`): a function is continuous, or has a limit, at 2. */
    fun pointBare(): String = when (point) {
        is LimitPoint.At -> ExprPrinter.unicode(point.value)
        LimitPoint.PlusInfinity -> "+∞"
        LimitPoint.MinusInfinity -> "−∞"
    }

    fun shown(value: LimitValue): Expr = when (value) {
        is LimitValue.Finite -> value.value
        LimitValue.PlusInfinity -> LimitNotation.PLUS_INFINITY
        LimitValue.MinusInfinity -> LimitNotation.MINUS_INFINITY
        LimitValue.DoesNotExist -> LimitNotation.NO_LIMIT
    }

    private fun shown(value: LV, signed: Boolean = false): Expr = when (value) {
        is LV.Fin -> if (signed &&
            value.isZero &&
            value.sign != 0
        ) {
            (if (value.sign > 0) LimitNotation.ZERO_PLUS else LimitNotation.ZERO_MINUS)
        } else {
            value.value
        }
        LV.PInf -> LimitNotation.PLUS_INFINITY
        LV.NInf -> LimitNotation.MINUS_INFINITY
        LV.Dne -> LimitNotation.NO_LIMIT
    }

    fun top(e: Expr): LimitValue {
        val r = lim(e, show = true)
        val last = (steps.lastOrNull()?.before as? com.ahmadmol.enmath.core.math.steps.Statement.Expression)?.expr
        if (last == null || ExprPrinter0.differs(last, e)) {
            claim("result", e, r, msg(keyOf("result"), "f" to e, "point" to pointText(), "value" to shown(r)))
        }
        return when (r) {
            is LV.Fin -> LimitValue.Finite(r.value)
            LV.PInf -> LimitValue.PlusInfinity
            LV.NInf -> LimitValue.MinusInfinity
            LV.Dne -> LimitValue.DoesNotExist
        }
    }

    // ---- steps ----

    private fun claim(rule: String, e: Expr, value: LV, explanation: Message, signed: Boolean = false) {
        if (steps.size > MAX_STEPS) throw CalcUnsupported("too_long")
        val step = CalcText.step("limit.$rule", e, shown(value, signed), explanation, Transform.Recompute(op()))
        // A limit already stated on this side (√(x² + 1) → +∞ before and after the conjugate) is not repeated.
        if (steps.any { it.before == step.before && it.after == step.after && it.transform == step.transform }) return
        steps += step
    }

    private fun claimSame(rule: String, e: Expr, g: Expr, explanation: Message) {
        steps += CalcText.step("limit.$rule", e, g, explanation, Transform.Recompute(op()))
    }

    private fun rewrite(rule: String, e: Expr, g: Expr, explanation: Message) {
        if (steps.size > MAX_STEPS) throw CalcUnsupported("too_long")
        steps += CalcText.step("limit.$rule", e, g, explanation)
    }

    private fun m(key: String, vararg args: Pair<String, Any>) = msg(keyOf(key), "point" to pointText(), *args)

    /** The sequence wording (`n → +∞`) of a limit text when there is one (review round 2, mn-05). */
    private fun keyOf(key: String): String =
        if (sequence && MathText.has("calc.limit.seq.$key", Lang.AR)) "limit.seq.$key" else "limit.$key"

    // ---- numeric helpers ----

    /** Sign of e near the point on this side (+1, −1), or 0 when it changes or cannot be read. */
    private fun signNear(e: Expr): Int {
        val signs = approach().mapNotNull { p -> Evaluator.evalOrNull(e, mapOf(v to p), mc)?.signum() }
        if (signs.size < 2) return 0
        return if (signs.all { it > 0 }) {
            1
        } else if (signs.all { it < 0 }) {
            -1
        } else {
            0
        }
    }

    private fun approach(): List<BigDecimal> = when (point) {
        LimitPoint.PlusInfinity -> listOf("1e3", "1e4", "1e5").map(::BigDecimal)
        LimitPoint.MinusInfinity -> listOf("-1e3", "-1e4", "-1e5").map(::BigDecimal)
        is LimitPoint.At -> {
            val hs = listOf("1e-8", "1e-14", "1e-20").map(::BigDecimal)
            when (side) {
                Side.RIGHT -> hs.map { aNum!!.add(it, mc) }
                Side.LEFT -> hs.map { aNum!!.subtract(it, mc) }
                Side.BOTH -> hs.map { aNum!!.add(it, mc) } + hs.map { aNum!!.subtract(it, mc) }
            }
        }
    }

    private fun zero(e: Expr): LV.Fin = LV.Fin(Expr.ZERO, signNear(e))

    private fun fin(value: Expr, e: Expr): LV.Fin {
        val s = Simplifier.simplify(value)
        return if (s == Expr.ZERO) zero(e) else LV.Fin(s)
    }

    private fun signOf(value: LV): Int = when (value) {
        is LV.Fin -> if (value.isZero) value.sign else (Evaluator.evalOrNull(value.value)?.signum() ?: 0)
        LV.PInf -> 1
        LV.NInf -> -1
        LV.Dne -> 0
    }

    private fun infinity(sign: Int): LV = if (sign > 0) {
        LV.PInf
    } else if (sign < 0) {
        LV.NInf
    } else {
        throw CalcUnsupported("limit_sign")
    }

    // ---- the limit ----

    fun lim(e: Expr, show: Boolean, signed: Boolean = false): LV {
        if (++depth > MAX_DEPTH) throw CalcUnsupported("limit_technique", "too deep")
        try {
            if (!e.contains(v)) return LV.Fin(Simplifier.simplify(e))
            continuity(e)?.let { value ->
                if (show) claim("substitution", e, value, substitution(e, value, signed), signed)
                return value
            }
            val r = when (e) {
                is Expr.Var -> if (point == LimitPoint.PlusInfinity) LV.PInf else LV.NInf
                is Expr.Add -> sum(e, show)
                is Expr.Mul -> productOrQuotient(e, show)
                is Expr.Pow -> power(e, show)
                is Expr.Fn -> function(e, show)
                else -> throw CalcUnsupported("limit_technique", e.toString())
            }
            return r
        } finally {
            depth--
        }
    }

    /**
     * A denominator that tends to 0 is described by its sign near the point («عندما x → 2⁺ يكون x − 2 > 0»), not
     * as continuity at 2⁺; otherwise the function is continuous at the point (without the side) and we substitute.
     */
    private fun substitution(e: Expr, value: LV.Fin, signed: Boolean): Message = when {
        signed && value.isZero && value.sign > 0 -> m("zero_positive", "f" to e)
        signed && value.isZero && value.sign < 0 -> m("zero_negative", "f" to e)
        else -> msg("limit.substitution", "point" to pointBare(), "f" to e, "value" to value.value)
    }

    private fun isAtom(e: Expr): Boolean {
        if (!e.contains(v) || e == x) return true
        if (!atInfinity) return false
        val g = if (e is Expr.Mul && e.factors.size == 2 && !e.factors[0].contains(v)) e.factors[1] else e
        return g == x || g is Expr.Pow && g.base == x && g.exp is Expr.Num
    }

    /** Value by substitution when e is defined and continuous at the finite point on this side. */
    private fun continuity(e: Expr): LV.Fin? {
        if (a == null || hasVariableExponent(e)) return null
        val raw = e.substitute(v, a)
        Evaluator.evalOrNull(raw, emptyMap(), mc) ?: return null
        val value = try {
            Simplifier.simplify(raw)
        } catch (_: ArithmeticException) {
            return null
        }
        val target = Evaluator.evalOrNull(value, emptyMap(), mc) ?: return null
        val dirs = when (side) {
            Side.RIGHT -> listOf(1)
            Side.LEFT -> listOf(-1)
            Side.BOTH -> listOf(1, -1)
        }
        for (d in dirs) {
            for (h in listOf("1e-30", "1e-15")) {
                val p = aNum!!.add(BigDecimal(h).multiply(BigDecimal(d)), mc)
                val y = Evaluator.evalOrNull(e, mapOf(v to p), mc) ?: return null
                if (y.subtract(target, mc).abs() > BigDecimal("1e-10").multiply(BigDecimal.ONE.max(target.abs()))) return null
            }
        }
        return if (value == Expr.ZERO) zero(e) else LV.Fin(value)
    }

    private fun hasVariableExponent(e: Expr): Boolean = when (e) {
        is Expr.Pow -> e.base.contains(v) && e.exp.contains(v) || hasVariableExponent(e.base) || hasVariableExponent(e.exp)
        is Expr.Add -> e.terms.any(::hasVariableExponent)
        is Expr.Mul -> e.factors.any(::hasVariableExponent)
        is Expr.Fn -> e.args.any(::hasVariableExponent)
        else -> false
    }

    // ---- sums ----

    private fun sum(e: Expr.Add, show: Boolean): LV {
        val parts = e.terms.map { lim(it, show = !isAtom(it)) }
        if (parts.any { it == LV.Dne }) {
            if (parts.count { it == LV.Dne } == 1 && parts.all { it == LV.Dne || it is LV.Fin }) {
                if (show) claim("sum", e, LV.Dne, m("sum", "f" to e, "value" to LimitNotation.NO_LIMIT))
                return LV.Dne
            }
            throw CalcUnsupported("limit_technique", "oscillation")
        }
        val plus = parts.any { it == LV.PInf }
        val minus = parts.any { it == LV.NInf }
        val value: LV = when {
            plus && minus -> return indeterminateSum(e, show)
            plus -> LV.PInf
            minus -> LV.NInf
            else -> fin(Simplifier.add(parts.map { (it as LV.Fin).value }), e)
        }
        if (show) claim("sum", e, value, m("sum", "f" to e, "value" to shown(value)))
        return value
    }

    private fun indeterminateSum(e: Expr.Add, show: Boolean): LV {
        // 1. Rational functions: same denominator, or the dominant term of a polynomial.
        if (isRational(e)) {
            val fr = Algebra.together(e)
            if (fr.denominator == Expr.ONE) {
                val p = UPoly.from(fr.numerator, v)!!
                val lead = Simplifier.mul(Expr.Num(p.leading), Simplifier.pow(x, Expr.num(p.degree)))
                claimSame("dominant_term", e, lead, m("dominant_term", "f" to e, "lead" to lead, "form" to "∞ − ∞"))
                val value = lim(lead, show = true)
                if (show) claim("result", e, value, m("result", "f" to e, "value" to shown(value)))
                return value
            }
            val g = Shown.div(fr.numerator, fr.denominator)
            rewrite("same_denominator", e, g, m("same_denominator", "g" to g, "form" to "∞ − ∞"))
            return conclude(e, g, show)
        }
        // 2. A dominant term among powers, logarithms and exponentials: factor it.
        if (atInfinity || isRightOfZero()) {
            factorDominant(e)?.let { g ->
                rewrite("factor_dominant", e, g, m("factor_dominant", "g" to g, "form" to "∞ − ∞"))
                return conclude(e, g, show)
            }
        }
        // 3. Conjugate of a square root (the dominant terms cancel).
        conjugate(e)?.let { g ->
            rewrite("conjugate", e, g, m("conjugate", "g" to g, "form" to "∞ − ∞"))
            return conclude(e, g, show)
        }
        throw CalcUnsupported("limit_technique", "∞ − ∞ in $e")
    }

    /** lim e = lim g after a verified rewrite; states the result for e. */
    private fun conclude(e: Expr, g: Expr, show: Boolean, signed: Boolean = false): LV {
        val value = lim(Simplifier.simplify(g), show = true, signed = signed)
        if (show) claim("result", e, value, m("result", "f" to e, "value" to shown(value, signed)), signed)
        return value
    }

    private fun isRightOfZero() = a == Expr.ZERO && side == Side.RIGHT

    private fun isRational(e: Expr): Boolean = when (e) {
        is Expr.Num, is Expr.Var -> true
        is Expr.Const -> true
        is Expr.Add -> e.terms.all(::isRational)
        is Expr.Mul -> e.factors.all(::isRational)
        is Expr.Pow -> e.exp is Expr.Num && (e.exp as Expr.Num).value.isInteger && isRational(e.base)
        is Expr.Fn -> !e.contains(v)
    } &&
        e.variables().all { it == v } &&
        rationalCoefficients(e)

    private fun rationalCoefficients(e: Expr): Boolean {
        val fr = Algebra.together(e)
        return UPoly.from(fr.numerator, v) != null && UPoly.from(Algebra.expand(fr.denominator), v) != null
    }

    // ---- products and quotients ----

    private fun productOrQuotient(e: Expr.Mul, show: Boolean): LV {
        squeeze(e, show)?.let { return it }
        val num = ArrayList<Expr>()
        val den = ArrayList<Expr>()
        for (f in e.factors) {
            val k = ((f as? Expr.Pow)?.exp as? Expr.Num)?.value
            if (f is Expr.Pow && k != null && k.signum < 0 && f.base.contains(v)) den += Simplifier.pow(f.base, Expr.Num(-k)) else num += f
        }
        if (den.isEmpty()) return product(e, show)
        val n = Shown.mul(num)
        val d = Shown.mul(den)
        return quotient(e, n, d, show)
    }

    /**
     * مبرهنة الإحاطة (BAC part 1, lesson «مبرهنات المقارنة», printed p. 43–45: `x sin(1/x)` at 0, `sin x / x` at +∞):
     * one factor sin u or cos u that has no limit by the rules, times a part g that tends to 0. Since
     * |sin u| ≤ 1, |f − 0| ≤ |g|, and |g| → 0, so f → 0. Null when the shape does not match.
     */
    private fun squeeze(e: Expr.Mul, show: Boolean): LV? {
        val bounded = e.factors.filter { it is Expr.Fn && (it.fn == Func.SIN || it.fn == Func.COS) && it.contains(v) }
        if (bounded.size != 1) return null
        val b = bounded[0]
        // A factor with a limit (sin x at 0) follows the usual rules.
        if (quiet { lim(b, show = false) } != null) return null
        val rest = Simplifier.mul(e.factors.filter { it !== b })
        if (!rest.contains(v)) return null
        val lr = quiet { lim(rest, show = false) } as? LV.Fin ?: return null
        if (!lr.isZero) return null
        val bound = Expr.Fn(Func.ABS, listOf(rest))
        val value = zero(e)
        if (show) {
            claim("squeeze_bound", bound, LV.Fin(Expr.ZERO), m("squeeze_bound", "f" to e, "u" to b, "g" to bound, "x" to v))
            claim("squeeze", e, value, m("squeeze", "f" to e, "g" to bound, "x" to v))
        }
        return value
    }

    private fun quotientOf(e: Expr): Pair<Expr, Expr> {
        val factors = if (e is Expr.Mul) e.factors else listOf(e)
        val num = ArrayList<Expr>()
        val den = ArrayList<Expr>()
        for (f in factors) {
            val k = ((f as? Expr.Pow)?.exp as? Expr.Num)?.value
            if (f is Expr.Pow && k != null && k.signum < 0 && f.base.contains(v)) den += Simplifier.pow(f.base, Expr.Num(-k)) else num += f
        }
        return Simplifier.mul(num) to Simplifier.mul(den)
    }

    private fun quotient(e: Expr, n: Expr, d: Expr, show: Boolean): LV {
        val ln = lim(n, show = !isAtom(n))
        val ld = lim(d, show = !isAtom(d), signed = true)
        if (ln == LV.Dne || ld == LV.Dne) throw CalcUnsupported("limit_technique", "oscillation")
        val value: LV = when {
            ld is LV.Fin && !ld.isZero -> when (ln) {
                is LV.Fin -> fin(Simplifier.div(ln.value, ld.value), e)
                else -> infinity(signOf(ln) * signOf(ld))
            }
            ld is LV.Fin -> when {
                ln is LV.Fin && ln.isZero -> return indeterminateQuotient(e, n, d, "0/0", show)
                else -> {
                    if (ld.sign == 0) {
                        if (side == Side.BOTH && !atInfinity) throw NeedsSides()
                        throw CalcUnsupported("limit_sign")
                    }
                    val r = infinity(signOf(ln) * ld.sign)
                    if (show) {
                        claim(
                            "over_zero",
                            e,
                            r,
                            m(
                                if (ld.sign > 0) "over_zero_positive" else "over_zero_negative",
                                "f" to e,
                                "num" to shown(ln),
                                "value" to shown(r)
                            )
                        )
                    }
                    return r
                }
            }
            else -> when (ln) {
                is LV.Fin -> {
                    val s = signOf(ln) * signOf(ld)
                    if (ln.isZero) zero(e) else LV.Fin(Expr.ZERO, s)
                }
                else -> return indeterminateQuotient(e, n, d, "∞/∞", show)
            }
        }
        if (show) claim("quotient", e, value, m("quotient", "f" to e, "value" to shown(value)))
        return value
    }

    private fun indeterminateQuotient(e: Expr, n: Expr, d: Expr, form: String, show: Boolean): LV {
        // 1. Rational functions.
        if (isRational(e)) {
            if (!atInfinity && form == "0/0") {
                cancelAt(e)?.let { (factored, g) ->
                    rewrite("factor", e, factored, m("factor", "g" to factored, "form" to form, "a" to a!!, "root" to rootFactor()))
                    rewrite("cancel", factored, g, m("cancel", "point" to pointBare(), "g" to g, "root" to rootFactor()))
                    return conclude(e, g, show)
                }
            }
            if (atInfinity) {
                val fr = Algebra.together(e)
                val pn = UPoly.from(fr.numerator, v)!!
                val pd = UPoly.from(Algebra.expand(fr.denominator), v)!!
                val lead = Shown.div(
                    Simplifier.mul(Expr.Num(pn.leading), Simplifier.pow(x, Expr.num(pn.degree))),
                    Simplifier.mul(Expr.Num(pd.leading), Simplifier.pow(x, Expr.num(pd.degree)))
                )
                claimSame("dominant_quotient", e, lead, m("dominant_quotient", "f" to e, "lead" to lead, "form" to form))
                val g = Simplifier.simplify(lead)
                if (ExprPrinter0.differs(lead, g)) rewrite("simplify", lead, g, m("simplify", "g" to g))
                val value = lim(g, show = true)
                if (show) claim("result", e, value, m("result", "f" to e, "value" to shown(value)))
                return value
            }
        }
        // 2. Conjugate (0/0 only; ∞/∞ with square roots is done by the dominant term).
        if (form == "0/0") {
            conjugateQuotient(n, d)?.let { g ->
                rewrite("conjugate", e, g, m("conjugate", "g" to g, "form" to form))
                if (!atInfinity) {
                    cancelAt(g)?.let { (_, h) ->
                        rewrite("cancel", g, h, m("cancel", "point" to pointBare(), "g" to h, "root" to rootFactor()))
                        return conclude(e, h, show)
                    }
                }
                return conclude(e, g, show)
            }
        }
        // 3. Famous limits at a point where u → 0.
        famous(e, n, d, show)?.let { return it }
        // 4. Growth comparisons and dominant terms at ±∞ or 0⁺.
        growthSteps(e, form, show)?.let { return it }
        if (atInfinity || isRightOfZero()) {
            radicals(e)?.let { g ->
                rewrite("radicals", e, g, m("radicals", "g" to g))
                return conclude(e, g, show)
            }
            dominantQuotient(n, d)?.let { g ->
                rewrite("factor_dominant", e, g, m("factor_dominant", "g" to g, "form" to form))
                return conclude(e, g, show)
            }
        }
        throw CalcUnsupported("limit_technique", "$form in $e")
    }

    private fun product(e: Expr.Mul, show: Boolean): LV {
        val parts = e.factors.map { lim(it, show = !isAtom(it)) }
        if (parts.any { it == LV.Dne }) {
            val others = parts.filter { it != LV.Dne }
            if (parts.count { it == LV.Dne } == 1 && others.all { it is LV.Fin && !it.isZero }) {
                if (show) claim("product", e, LV.Dne, m("product", "f" to e, "value" to LimitNotation.NO_LIMIT))
                return LV.Dne
            }
            throw CalcUnsupported("limit_technique", "oscillation")
        }
        val zero = parts.any { it is LV.Fin && it.isZero }
        val inf = parts.any { it !is LV.Fin }
        if (zero && inf) {
            // The form as the factors are written: x·e^(−x) is ∞ × 0, x·ln(x) at 0⁺ is 0 × ∞.
            val form = parts.mapNotNull { if (it is LV.Fin) (if (it.isZero) "0" else null) else "∞" }.joinToString(" × ")
            return indeterminateProduct(e, form, show)
        }
        val value: LV = if (inf) {
            infinity(parts.fold(1) { s, p -> s * signOf(p) })
        } else {
            fin(Simplifier.mul(parts.map { (it as LV.Fin).value }), e)
        }
        if (show) claim("product", e, value, m("product", "f" to e, "value" to shown(value)))
        return value
    }

    private fun indeterminateProduct(e: Expr.Mul, form: String, show: Boolean): LV {
        growthSteps(e, form, show)?.let { return it }
        // A radical difference times something: conjugate of that factor.
        for (f in e.factors) {
            if (f !is Expr.Add) continue
            val g = conjugate(f) ?: continue
            val h = Shown.mul(e.factors.map { if (it === f) g else it })
            rewrite("conjugate", e, h, m("conjugate", "g" to h, "form" to form))
            return conclude(e, h, show)
        }
        if (atInfinity || isRightOfZero()) {
            radicals(e)?.let { g ->
                rewrite("radicals", e, g, m("radicals", "g" to g))
                return conclude(e, g, show)
            }
        }
        // 0 × ∞ written as a quotient 0/0: x·sin(1/x) = sin(1/x)/(1/x).
        val zeroFactor = e.factors.firstOrNull { f -> f.contains(v) && (quiet { lim(f, show = false) } as? LV.Fin)?.isZero == true }
        if (zeroFactor != null) {
            val rest = Simplifier.mul(e.factors.filter { it !== zeroFactor })
            val inv = Simplifier.pow(rest, Expr.MINUS_ONE)
            if (inv is Expr.Pow || inv is Expr.Mul) {
                val g = Shown.div(zeroFactor, inv)
                rewrite("as_quotient", e, g, m("as_quotient", "g" to g, "form" to form))
                famous(g, zeroFactor, inv, show = true)?.let { value ->
                    if (show) claim("result", e, value, m("result", "f" to e, "value" to shown(value)))
                    return value
                }
            }
        }
        throw CalcUnsupported("limit_technique", "0 × ∞ in $e")
    }

    /** Runs a computation without keeping its steps. */
    private fun <T> quiet(block: () -> T): T? {
        val n = steps.size
        return try {
            block()
        } catch (_: CalcUnsupported) {
            null
        } catch (_: NeedsSides) {
            null
        } finally {
            while (steps.size > n) steps.removeAt(steps.size - 1)
        }
    }

    // ---- powers and functions ----

    private fun power(e: Expr.Pow, show: Boolean): LV {
        val b = e.base
        val ex = e.exp
        if (ex is Expr.Num && b.contains(v)) {
            val k = ex.value
            if (k.signum < 0) return quotient(e, Expr.ONE, Simplifier.pow(b, Expr.Num(-k)), show)
            val lb = lim(b, show = !isAtom(b))
            val value: LV = when (lb) {
                is LV.Fin -> {
                    if (lb.isZero) {
                        val s = if (k.isInteger) (if (k.num.testBit(0)) lb.sign else 1) else 1
                        if (!k.isInteger && lb.sign < 0) throw CalcUnsupported("limit_domain")
                        LV.Fin(Expr.ZERO, s)
                    } else {
                        val p = Simplifier.pow(lb.value, ex)
                        Evaluator.evalOrNull(p) ?: throw CalcUnsupported("limit_domain")
                        LV.Fin(Simplifier.simplify(p))
                    }
                }
                LV.PInf -> LV.PInf
                LV.NInf -> if (k.isInteger) (if (k.num.testBit(0)) LV.NInf else LV.PInf) else throw CalcUnsupported("limit_domain")
                LV.Dne -> throw CalcUnsupported("limit_technique", "oscillation")
            }
            // √u, ∛u are composite functions in the book; (x − 1)² is a power.
            val key = if (k.isInteger) "power" else "root"
            if (show && !isAtom(e)) claim("power", e, value, m(key, "f" to e, "u" to b, "lu" to shown(lb), "value" to shown(value)))
            return value
        }
        if (b == Expr.E) {
            val lu = lim(ex, show = !isAtom(ex))
            val value: LV = when (lu) {
                is LV.Fin -> LV.Fin(Simplifier.pow(Expr.E, lu.value))
                LV.PInf -> LV.PInf
                LV.NInf -> LV.Fin(Expr.ZERO, 1)
                LV.Dne -> throw CalcUnsupported("limit_technique", "oscillation")
            }
            if (show) {
                val explanation = if (ex == x) {
                    m("reference", "f" to e, "value" to shown(value))
                } else {
                    m("exp", "f" to e, "u" to ex, "lu" to shown(lu), "value" to shown(value))
                }
                claim("exp", e, value, explanation)
            }
            return value
        }
        if (!b.contains(v)) {
            // qᵘ with a constant base.
            val q = Evaluator.evalOrNull(b, emptyMap(), mc) ?: throw CalcUnsupported("limit_domain")
            val lu = lim(ex, show = !isAtom(ex))
            val value: LV = when {
                lu is LV.Fin -> LV.Fin(Simplifier.simplify(Simplifier.pow(b, lu.value)))
                q.signum() > 0 && q.compareTo(BigDecimal.ONE) == 0 -> LV.Fin(Expr.ONE)
                q.signum() > 0 && (q > BigDecimal.ONE) == (lu == LV.PInf) -> LV.PInf
                q.signum() > 0 -> LV.Fin(Expr.ZERO, 1)
                sequence && lu == LV.PInf && ex == x -> if (q.abs() < BigDecimal.ONE) LV.Fin(Expr.ZERO) else LV.Dne
                else -> throw CalcUnsupported("limit_domain")
            }
            if (show) {
                claim(
                    "geometric",
                    e,
                    value,
                    m(
                        when {
                            !sequence -> "exp_base"
                            value == LV.Dne -> "seq.sequence_qn_none"
                            else -> "sequence_qn"
                        },
                        "f" to e,
                        "q" to b,
                        "value" to shown(value)
                    )
                )
            }
            return value
        }
        throw CalcUnsupported("limit_technique", "variable exponent")
    }

    private fun function(e: Expr.Fn, show: Boolean): LV {
        val u = e.arg
        val lu = lim(u, show = !isAtom(u))
        val value: LV = when (e.fn) {
            Func.LN -> when {
                lu is LV.Fin && lu.isZero && lu.sign > 0 -> LV.NInf
                lu is LV.Fin && !lu.isZero && signOf(lu) > 0 -> LV.Fin(Simplifier.simplify(Simplifier.apply(Func.LN, listOf(lu.value))))
                lu == LV.PInf -> LV.PInf
                else -> throw CalcUnsupported("limit_domain")
            }
            Func.ABS -> when (lu) {
                is LV.Fin -> if (lu.isZero) {
                    LV.Fin(
                        Expr.ZERO,
                        1
                    )
                } else {
                    LV.Fin(Simplifier.simplify(Simplifier.apply(Func.ABS, listOf(lu.value))))
                }
                LV.PInf, LV.NInf -> LV.PInf
                LV.Dne -> throw CalcUnsupported("limit_technique", "oscillation")
            }
            Func.SIN, Func.COS, Func.TAN, Func.ATAN, Func.EXP -> when (lu) {
                is LV.Fin -> {
                    val y = Simplifier.simplify(Simplifier.apply(e.fn, listOf(lu.value)))
                    Evaluator.evalOrNull(y) ?: throw CalcUnsupported("limit_domain")
                    if (y == Expr.ZERO) zero(e) else LV.Fin(y)
                }
                else -> throw CalcUnsupported("limit_technique", "oscillation")
            }
            else -> throw CalcUnsupported("limit_technique", e.fn.id)
        }
        if (show) {
            // ln x at +∞ or 0⁺ is a reference limit of the book, not a composite function with u = x.
            val explanation = when {
                u == x && e.fn == Func.LN && lu is LV.Fin -> m("reference_ln_zero", "f" to e, "value" to shown(value))
                u == x -> m("reference", "f" to e, "value" to shown(value))
                else -> m("composite", "f" to e, "u" to u, "lu" to shown(lu, true), "value" to shown(value))
            }
            claim("composite", e, value, explanation)
        }
        return value
    }

    // ---- techniques ----

    private fun rootFactor(): Expr = Simplifier.sub(x, a!!)

    /** (factored form, cancelled form) of a rational e at the point a by (x − a)^m; null when nothing cancels. */
    private fun cancelAt(e: Expr): Pair<Expr, Expr>? {
        val r = (Simplifier.simplify(a!!) as? Expr.Num)?.value ?: return null
        val (n0, d0) = quotientOf(e)
        val pn = UPoly.from(Algebra.expand(n0), v)
        val nonPolyN = if (pn == null) n0 else null
        val pd = UPoly.from(Algebra.expand(d0), v)

        // Numerator: polynomial (or a polynomial times something non-zero at a); denominator likewise.
        fun split(e: Expr): Pair<UPoly, Expr>? {
            UPoly.from(Algebra.expand(e), v)?.let { return it to Expr.ONE }
            val fs = if (e is Expr.Mul) e.factors else listOf(e)
            var poly = UPoly.ONE
            val rest = ArrayList<Expr>()
            for (f in fs) {
                val p = UPoly.from(f, v)
                if (p != null) poly *= p else rest += f
            }
            return if (poly.degree >= 1) poly to Simplifier.mul(rest) else null
        }
        val (np, nr) = (if (pn != null) pn to Expr.ONE else split(nonPolyN!!)) ?: return null
        val (dp, dr) = (if (pd != null) pd to Expr.ONE else split(d0)) ?: return null
        val mN = np.multiplicity(r)
        val mD = dp.multiplicity(r)
        val k = minOf(mN, mD)
        if (k < 1) return null
        val lin = UPoly.of(listOf(-r, Rational.ONE))
        val nq = np.divMod(lin.pow(k)).first
        val dq = dp.divMod(lin.pow(k)).first
        val root = Shown.pow(rootFactor(), k)
        val factored = Shown.div(Shown.mul(root, nq.toExpr(v), nr), Shown.mul(root, dq.toExpr(v), dr))
        val g = Shown.div(Shown.mul(nq.toExpr(v), nr), Shown.mul(dq.toExpr(v), dr))
        return factored to g
    }

    /** For a sum A + B with a square-root term A: (A² − B²)/(A − B). */
    private fun conjugate(e: Expr): Expr? {
        if (e !is Expr.Add) return null
        val radical = e.terms.firstOrNull(::hasSqrt) ?: return null
        val rest = Simplifier.add(e.terms.filter { it !== radical })
        val num = Algebra.expand(Simplifier.sub(Simplifier.pow(radical, Expr.TWO), Simplifier.pow(rest, Expr.TWO)))
        if (hasSqrt(num)) return null
        val conj = Shown.sub(radical, rest)
        return Shown.div(num, conj)
    }

    private fun hasSqrt(t: Expr): Boolean = when (t) {
        is Expr.Pow -> (t.exp as? Expr.Num)?.value?.den == java.math.BigInteger.TWO && t.base.contains(v)
        is Expr.Mul -> t.factors.any(::hasSqrt)
        is Expr.Add -> t.terms.any(::hasSqrt)
        else -> false
    }

    /** N/D with a radical sum in N or D: multiply both by the conjugate of that sum. */
    private fun conjugateQuotient(n: Expr, d: Expr): Expr? {
        fun find(e: Expr): Pair<Expr, Expr>? {
            val fs = if (e is Expr.Mul) e.factors else listOf(e)
            val s = fs.firstOrNull { it is Expr.Add && hasSqrt(it) } ?: return null
            return s to Simplifier.mul(fs.filter { it !== s })
        }
        find(n)?.let { (s, rest) ->
            val add = s as Expr.Add
            val radical = add.terms.first(::hasSqrt)
            val other = Simplifier.add(add.terms.filter { it !== radical })
            val diff = Algebra.expand(Simplifier.sub(Simplifier.pow(radical, Expr.TWO), Simplifier.pow(other, Expr.TWO)))
            if (hasSqrt(diff)) return null
            return Shown.div(Shown.mul(diff, rest), Shown.mul(d, Shown.sub(radical, other)))
        }
        find(d)?.let { (s, rest) ->
            val add = s as Expr.Add
            val radical = add.terms.first(::hasSqrt)
            val other = Simplifier.add(add.terms.filter { it !== radical })
            val diff = Algebra.expand(Simplifier.sub(Simplifier.pow(radical, Expr.TWO), Simplifier.pow(other, Expr.TWO)))
            if (hasSqrt(diff)) return null
            return Shown.div(Shown.mul(n, Shown.sub(radical, other)), Shown.mul(diff, rest))
        }
        return null
    }

    // ---- famous limits ----

    private enum class Famous(val key: String, val value: Rational) {
        SIN("famous_sin", Rational.ONE),
        TAN("famous_tan", Rational.ONE),
        EXP("famous_exp", Rational.ONE),
        LN("famous_ln", Rational.ONE),
        COS("famous_cos", Rational.HALF)
    }

    /**
     * 0/0 with a factor F(u), u → 0, from the table: e = (F(u)/u^k)·(u^k·rest). The first factor is the famous limit,
     * the second is computed by the limit rules.
     */
    private fun famous(e: Expr, n: Expr, d: Expr, show: Boolean): LV? {
        if (atInfinity && !isFamousArgumentAtInfinity(e)) return null
        for (inNumerator in listOf(true, false)) {
            val host = if (inNumerator) n else d
            val fs = if (host is Expr.Mul) host.factors else listOf(host)
            for (f in fs) {
                val (kind, u) = famousFactor(f) ?: continue
                val lu = quiet { lim(u, show = false) } as? LV.Fin ?: continue
                if (!lu.isZero) continue
                val k = if (kind == Famous.COS) 2 else 1
                val uk = Shown.pow(u, k)
                val restOfHost = Simplifier.mul(fs.filter { it !== f })
                val core = if (inNumerator) Shown.div(f, uk) else Shown.div(uk, f)
                val shownOther = if (inNumerator) Shown.div(Shown.mul(uk, restOfHost), d) else Shown.div(n, Shown.mul(uk, restOfHost))
                val other = Simplifier.simplify(shownOther)
                // sin(3x)/x = 3 × sin(3x)/(3x): the famous quotient is kept whole as one factor. When the function is
                // already the famous quotient ((e^x − 1)/x), there is nothing to rewrite.
                if (other != Expr.ONE) {
                    val parts = when {
                        !other.contains(v) -> listOf(other, core)
                        other is Expr.Pow && (other.exp as? Expr.Num)?.value?.signum == -1 -> listOf(
                            core,
                            Expr.Mul(listOf(Expr.ONE, other))
                        )
                        else -> listOf(core, other)
                    }
                    val g = Expr.Mul(parts)
                    val text = parts.joinToString(" × ") { ExprPrinter.unicode(it) }
                    rewrite("famous_rewrite", e, g, m("famous_rewrite", "g" to text, "u" to u))
                }
                val coreValue = LV.Fin(Expr.Num(if (inNumerator) kind.value else kind.value.reciprocal()))
                claim(kind.key, core, coreValue, m(kind.key, "f" to core, "u" to u, "value" to coreValue.value))
                val ov = lim(other, show = true)
                val value = when (ov) {
                    is LV.Fin -> fin(Simplifier.mul(coreValue.value, ov.value), e)
                    LV.Dne -> throw CalcUnsupported("limit_technique", "oscillation")
                    else -> infinity(signOf(ov) * signOf(coreValue))
                }
                if (show && ExprPrinter0.differs(core, e)) {
                    // «إذن نهاية sin(3x)/x هي 3 × 1 = 3»: the product of the two limits is written out.
                    val explanation = if (ov is LV.Fin && !ov.isZero && ov.value != Expr.ONE && value is LV.Fin) {
                        m("result_product", "f" to e, "a" to ov.value, "b" to coreValue.value, "value" to shown(value))
                    } else {
                        m("result", "f" to e, "value" to shown(value))
                    }
                    claim("result", e, value, explanation)
                }
                return value
            }
        }
        return null
    }

    private fun isFamousArgumentAtInfinity(e: Expr) = e.contains(v)

    private fun famousFactor(f: Expr): Pair<Famous, Expr>? = when {
        f is Expr.Fn && f.fn == Func.SIN -> Famous.SIN to f.arg
        f is Expr.Fn && f.fn == Func.TAN -> Famous.TAN to f.arg
        f is Expr.Fn && f.fn == Func.LN -> Famous.LN to Simplifier.sub(f.arg, Expr.ONE)
        f is Expr.Add && f.terms.size == 2 && f.terms.contains(Expr.MINUS_ONE) -> {
            val other = f.terms.first { it != Expr.MINUS_ONE }
            if (other is Expr.Pow && other.base == Expr.E) Famous.EXP to other.exp else null
        }
        f is Expr.Add && f.terms.size == 2 && f.terms.contains(Expr.ONE) -> {
            val other = f.terms.first { it != Expr.ONE }
            val (c, t) = Simplifier.splitCoefficient(other)
            if (c == Rational.MINUS_ONE && t is Expr.Fn && t.fn == Func.COS) Famous.COS to t.arg else null
        }
        else -> null
    }

    // ---- growth comparisons ----

    /** coef·x^p·(ln x)^q·e^(r·x); null when e is not such a product. */
    private data class Growth(val coef: Expr, val p: Rational, val q: Int, val r: Rational)

    private fun growthOf(e: Expr): Growth? {
        var coef: Expr = Expr.ONE
        var p = Rational.ZERO
        var q = 0
        var r = Rational.ZERO
        val fs = if (e is Expr.Mul) e.factors else listOf(e)
        for (f in fs) {
            when {
                !f.contains(v) -> coef = Simplifier.mul(coef, f)
                f == x -> p += Rational.ONE
                f is Expr.Pow && f.base == x && f.exp is Expr.Num -> p += (f.exp as Expr.Num).value
                f is Expr.Fn && f.fn == Func.LN && f.arg == x -> q += 1
                f is Expr.Pow && f.exp is Expr.Num && (f.base as? Expr.Fn)?.let { it.fn == Func.LN && it.arg == x } == true ->
                    q += (f.exp as Expr.Num).value.toIntOrNull() ?: return null
                f is Expr.Pow && f.base == Expr.E -> {
                    val lin = UPoly.from(f.exp, v) ?: return null
                    if (lin.degree > 1) return null
                    r += lin[1]
                    coef = Simplifier.mul(coef, Simplifier.pow(Expr.E, Expr.Num(lin[0])))
                }
                else -> return null
            }
        }
        return Growth(coef, p, q, r)
    }

    /** The limit of a growth product by the comparison theorems; null when e is not one or no comparison is needed. */
    private fun growth(e: Expr): LV? {
        val g = growthOf(e) ?: return null
        val c = Evaluator.evalOrNull(g.coef, emptyMap(), mc)?.signum() ?: return null
        if (c == 0) return null
        val sign: Int
        val tendsToInfinity: Boolean
        when (point) {
            LimitPoint.PlusInfinity -> {
                val key = when {
                    g.r.signum != 0 -> g.r.signum
                    g.p.signum != 0 -> g.p.signum
                    else -> Integer.signum(g.q)
                }
                if (key == 0) return null
                tendsToInfinity = key > 0
                sign = c
            }
            LimitPoint.MinusInfinity -> {
                if (g.q != 0 || !g.p.isInteger) return null
                val key = when {
                    g.r.signum != 0 -> -g.r.signum
                    else -> g.p.signum
                }
                if (key == 0) return null
                tendsToInfinity = key > 0
                sign = c * if (g.p.num.testBit(0)) -1 else 1
            }
            is LimitPoint.At -> {
                if (!isRightOfZero()) return null
                val key = when {
                    g.p.signum != 0 -> -g.p.signum
                    else -> Integer.signum(g.q)
                }
                if (key == 0) return null
                tendsToInfinity = key > 0
                sign = c * if (g.q % 2 != 0) -1 else 1
            }
        }
        return if (tendsToInfinity) infinity(sign) else LV.Fin(Expr.ZERO, sign)
    }

    /**
     * A growth comparison as the book writes it: the indeterminate form is named, a product x^p·e^(−rx) is first
     * written as the quotient x^p/e^(rx), and the reference limit is cited («نعلم أن eˣ/x → +∞ عندما x → +∞»).
     */
    private fun growthSteps(e: Expr, form: String, show: Boolean): LV? {
        val value = growth(e) ?: return null
        val g = growthOf(e)!!
        var target = e
        var targetForm = form
        if (point == LimitPoint.PlusInfinity && g.r.signum < 0 && g.p.signum > 0 && g.q == 0) {
            // c·x^p·e^(−r·x) = c·x^p / e^(r·x)
            val top = Shown.mul(g.coef, Simplifier.pow(x, Expr.Num(g.p)))
            val q = Shown.mul(top, Expr.Pow(Simplifier.pow(Expr.E, Simplifier.mul(Expr.Num(-g.r), x)), Expr.MINUS_ONE))
            rewrite("as_quotient", e, q, m("as_quotient", "g" to q, "form" to form))
            target = q
            targetForm = "∞/∞"
        }
        val ref = reference(g)
        val explanation = when {
            ref == null -> m("growth", "f" to target, "form" to targetForm, "value" to shown(value))
            !ExprPrinter0.differs(ref.first, target) ->
                m("growth_is_reference", "f" to target, "form" to targetForm, "value" to shown(value))
            else -> m(
                "growth_reference",
                "f" to target,
                "form" to targetForm,
                "ref" to ref.first,
                "refValue" to shown(ref.second),
                "value" to shown(value)
            )
        }
        claim("growth", target, value, explanation)
        if (show && target !== e) claim("result", e, value, m("result", "f" to e, "value" to shown(value)))
        return value
    }

    /**
     * The reference limit of the book behind a growth comparison, with its value: eˣ/xⁿ → +∞ and (ln x)/xⁿ → 0 at
     * +∞, xⁿeˣ → 0 at −∞, xⁿ·ln x → 0 at 0⁺ (written with the exponents of the function). Null for other shapes.
     */
    private fun reference(g: Growth): Pair<Expr, LV>? {
        fun xp(p: Rational) = Simplifier.pow(x, Expr.Num(p))
        fun ex(r: Rational) = Simplifier.pow(Expr.E, Simplifier.mul(Expr.Num(r), x))
        return when (point) {
            LimitPoint.PlusInfinity -> when {
                g.q == 0 && g.r.signum != 0 && g.p.signum == -g.r.signum ->
                    Shown.mul(ex(g.r.abs()), Expr.Pow(xp(g.p.abs()), Expr.MINUS_ONE)) to LV.PInf
                g.q == 1 && g.r.signum == 0 && g.p.signum < 0 ->
                    Shown.mul(Expr.Fn(com.ahmadmol.enmath.core.math.ast.Func.LN, listOf(x)), Expr.Pow(xp(-g.p), Expr.MINUS_ONE)) to
                        LV.Fin(Expr.ZERO)
                else -> null
            }
            LimitPoint.MinusInfinity -> if (g.q == 0 && g.r.signum > 0 && g.p.signum > 0 && g.p.isInteger) {
                Shown.mul(xp(g.p), ex(g.r)) to LV.Fin(Expr.ZERO)
            } else {
                null
            }
            is LimitPoint.At -> if (g.q == 1 && g.r.signum == 0 && g.p.signum > 0) {
                Shown.mul(xp(g.p), Expr.Fn(com.ahmadmol.enmath.core.math.ast.Func.LN, listOf(x))) to LV.Fin(Expr.ZERO)
            } else {
                null
            }
        }
    }

    /** Dominance order of a growth product at the point (larger dominates). */
    private fun rank(g: Growth): List<Rational> = when (point) {
        LimitPoint.PlusInfinity -> listOf(g.r, g.p, Rational.of(g.q))
        LimitPoint.MinusInfinity -> listOf(-g.r, g.p, Rational.of(g.q))
        is LimitPoint.At -> listOf(-g.p, Rational.of(g.q), Rational.ZERO)
    }

    private fun compareRank(a: List<Rational>, b: List<Rational>): Int {
        for (i in a.indices) {
            val c = a[i].compareTo(b[i])
            if (c != 0) return c
        }
        return 0
    }

    /** The term of a sum that dominates all others (unique), or null. */
    private fun dominantTerm(s: Expr): Expr? {
        val terms = if (s is Expr.Add) s.terms else listOf(s)
        val gs = terms.map { growthOf(it) ?: return null }
        val best = gs.indices.maxWithOrNull { i, j -> compareRank(rank(gs[i]), rank(gs[j])) } ?: return null
        if (gs.indices.count { compareRank(rank(gs[it]), rank(gs[best])) == 0 } > 1) return null
        return terms[best]
    }

    /** e = T·(1 + Σ t/T) for the dominant term T of the sum e. */
    private fun factorDominant(e: Expr.Add): Expr? {
        val t = dominantTerm(e) ?: return null
        val inner = e.terms.map { if (it === t) Expr.ONE else Simplifier.simplify(Simplifier.div(it, t)) }
        return Shown.mul(t, Shown.add(inner))
    }

    /** N/D = (T_N/T_D)·((N/T_N)/(D/T_D)) for the dominant terms of N and D. */
    private fun dominantQuotient(n: Expr, d: Expr): Expr? {
        val tn = dominantTerm(n) ?: return null
        val td = dominantTerm(d) ?: return null
        if (n !is Expr.Add && d !is Expr.Add) return null
        fun rest(s: Expr, t: Expr): Expr = if (s is Expr.Add) {
            Simplifier.add(
                s.terms.map {
                    if (it ===
                        t
                    ) {
                        Expr.ONE
                    } else {
                        Simplifier.simplify(Simplifier.div(it, t))
                    }
                }
            )
        } else {
            Expr.ONE
        }
        val ratio = Simplifier.simplify(Simplifier.div(tn, td))
        return Shown.mul(ratio, Shown.div(rest(n, tn), rest(d, td)))
    }

    /**
     * At ±∞, √P with P a polynomial of degree d is written |x|^(d/2)·√(P/x^d) (x > 0: x^(d/2); x < 0 and d/2
     * an integer: (−x)^(d/2)), so that the dominant power is visible.
     */
    private fun radicals(e: Expr): Expr? {
        if (!atInfinity) return null
        var changed = false
        fun walk(t: Expr): Expr = when (t) {
            is Expr.Pow -> {
                val k = (t.exp as? Expr.Num)?.value
                val p = UPoly.from(t.base, v)
                if (k != null && !k.isInteger && p != null && p.degree >= 1 && t.base is Expr.Add) {
                    val deg = Rational.of(p.degree)
                    val inner = Algebra.expand(Simplifier.mul(t.base, Simplifier.pow(x, Expr.Num(-deg))))
                    val outerExp = deg * k
                    if (point == LimitPoint.MinusInfinity) {
                        if (p.degree % 2 != 0 || !outerExp.isInteger) {
                            t
                        } else {
                            changed = true
                            Shown.mul(Simplifier.pow(Simplifier.neg(x), Expr.Num(outerExp)), Expr.Pow(inner, t.exp))
                        }
                    } else {
                        changed = true
                        Shown.mul(Simplifier.pow(x, Expr.Num(outerExp)), Expr.Pow(inner, t.exp))
                    }
                } else {
                    Expr.Pow(walk(t.base), t.exp)
                }
            }
            is Expr.Mul -> Shown.mul(t.factors.map(::walk))
            is Expr.Add -> Shown.add(t.terms.map(::walk))
            is Expr.Fn -> Expr.Fn(t.fn, t.args.map(::walk))
            else -> t
        }
        val g = walk(e)
        if (!changed) return null
        // Collect the powers of x and factor the dominant power out of the sums.
        val s = Simplifier.simplify(g)
        val (n, d) = quotientOf(s)
        fun factored(t: Expr): Expr {
            if (t !is Expr.Add) return t
            val pw = t.terms.mapNotNull { term -> powerOf(term) }.maxOrNull() ?: return t
            if (t.terms.any { powerOf(it) == null }) return t
            val xp = Simplifier.pow(x, Expr.Num(pw))
            return Shown.mul(xp, Simplifier.add(t.terms.map { Simplifier.simplify(Simplifier.div(it, xp)) }))
        }
        val fn = factored(n)
        val fd = factored(d)
        return Shown.div(fn, fd)
    }

    /** The power p of x in a term c·x^p·(factors with a finite non-zero limit), or null. */
    private fun powerOf(t: Expr): Rational? {
        val fs = if (t is Expr.Mul) t.factors else listOf(t)
        var p = Rational.ZERO
        for (f in fs) {
            when {
                !f.contains(v) -> Unit
                f == x -> p += Rational.ONE
                f is Expr.Pow && f.base == x && f.exp is Expr.Num -> p += (f.exp as Expr.Num).value
                f is Expr.Pow &&
                    f.base is Expr.Mul &&
                    (f.exp as? Expr.Num)?.value?.isInteger == true &&
                    Simplifier.simplify(f.base) == Simplifier.neg(x) ->
                    p += (f.exp as Expr.Num).value
                else -> {
                    val l = quiet { lim(f, show = false) } as? LV.Fin ?: return null
                    if (l.isZero) return null
                }
            }
        }
        return p
    }

    companion object {
        const val MAX_STEPS = 60
        const val MAX_DEPTH = 24
    }
}
