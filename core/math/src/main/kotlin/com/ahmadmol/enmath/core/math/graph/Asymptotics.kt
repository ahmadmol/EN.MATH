package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigDecimal
import java.math.MathContext

/** This engine cannot decide the limit (oscillation, a scale it does not model, cancellation beyond its order). */
internal class Undetermined(message: String) : RuntimeException(message)

/** Where the variable goes: x → −∞, x → +∞, x → a⁻ or x → a⁺. */
sealed interface Approach {
    data object MinusInfinity : Approach
    data object PlusInfinity : Approach
    data class Left(val a: Expr) : Approach
    data class Right(val a: Expr) : Approach
}

/** A limit: ±∞, or a finite exact value approached from above (+1), below (−1) or unknown/exactly (0). */
sealed interface Limit {
    data object PlusInfinity : Limit
    data object MinusInfinity : Limit
    data class Finite(val value: Expr, val side: Int) : Limit
}

/** Growth scale t^p · e^(q·t) · (ln t)^r as t → +∞; ordered by growth. */
internal data class Scale(val q: Rational, val p: Rational, val r: Int) : Comparable<Scale> {
    override fun compareTo(other: Scale): Int =
        q.compareTo(other.q).takeIf { it != 0 } ?: p.compareTo(other.p).takeIf { it != 0 } ?: r.compareTo(other.r)

    operator fun times(o: Scale) = Scale(q + o.q, p + o.p, r + o.r)

    fun inverse() = Scale(-q, -p, -r)

    fun pow(k: Rational): Scale {
        val rk = Rational.of(r.toLong()) * k
        if (!rk.isInteger) throw Undetermined("fractional power of ln")
        return Scale(q * k, p * k, rk.num.toInt())
    }

    fun pow(k: Int): Scale = pow(Rational.of(k))

    companion object {
        val ONE = Scale(Rational.ZERO, Rational.ZERO, 0)
        val T = Scale(Rational.ZERO, Rational.ONE, 0)
        val INV_T = Scale(Rational.ZERO, Rational.MINUS_ONE, 0)
        val LN = Scale(Rational.ZERO, Rational.ZERO, 1)
    }
}

internal data class Term(val c: Expr, val s: Scale)

/**
 * Truncated asymptotic expansion Σ cᵢ·scaleᵢ + O([error]) as t → +∞, with exact constant coefficients and scales in
 * decreasing order. [error] null means the expansion is exact.
 */
internal class Series(val terms: List<Term>, val error: Scale?) {
    val lead: Term? get() = terms.firstOrNull()
    val isExactZero: Boolean get() = terms.isEmpty() && error == null

    /** Scale of the whole series (its lead, or its error when no term is known). */
    val order: Scale? get() = lead?.s ?: error

    fun coefficient(s: Scale): Expr? = terms.firstOrNull { it.s == s }?.c

    override fun toString() = terms.joinToString(" + ") { "(${it.c})·${it.s}" } + (error?.let { " + O($it)" } ?: "")
}

/**
 * Limits by asymptotic expansion (ARCHITECTURE_PLAN §6, graph): x is replaced by t, −t or a ± 1/t and the function
 * is expanded as t → +∞ in the scale t^p·e^(qt)·(ln t)^r. This decides rational functions exactly and the common
 * cases with e^x, ln x, roots, sin/cos/atan of a convergent argument (sin x / x at 0, x ln(1 + 1/x) at +∞). Anything
 * else throws [Undetermined]; the caller then shows no limit rather than a guess.
 */
internal class Asymptotics(private val variable: String, approach: Approach) {
    private val x: Series = when (approach) {
        Approach.PlusInfinity -> Series(listOf(Term(Expr.ONE, Scale.T)), null)
        Approach.MinusInfinity -> Series(listOf(Term(Expr.MINUS_ONE, Scale.T)), null)
        is Approach.Right -> add(constant(approach.a), Series(listOf(Term(Expr.ONE, Scale.INV_T)), null))
        is Approach.Left -> add(constant(approach.a), Series(listOf(Term(Expr.MINUS_ONE, Scale.INV_T)), null))
    }

    fun expand(e: Expr): Series = when (e) {
        is Expr.Num, is Expr.Const -> constant(e)
        is Expr.Var -> if (e.name == variable) x else throw Undetermined("parameter ${e.name}")
        is Expr.Add -> e.terms.fold(ZERO) { acc, t -> add(acc, expand(t)) }
        is Expr.Mul -> e.factors.fold(ONE) { acc, f -> mul(acc, expand(f)) }
        is Expr.Pow -> power(e)
        is Expr.Fn -> function(e)
    }

    fun limit(e: Expr): Limit = limitOf(expand(e))

    private fun power(e: Expr.Pow): Series {
        if (!e.contains(variable)) return constant(e)
        if (!e.exp.contains(variable)) {
            val k = (e.exp as? Expr.Num)?.value ?: throw Undetermined("irrational exponent")
            return pow(expand(e.base), k)
        }
        if (e.base == Expr.E) return exp(expand(e.exp))
        return exp(mul(expand(e.exp), ln(expand(e.base))))
    }

    private fun function(e: Expr.Fn): Series {
        if (!e.contains(variable)) return constant(e)
        val a = expand(e.arg)
        return when (e.fn) {
            Func.EXP -> exp(a)
            Func.LN -> ln(a)
            Func.LOG -> mul(ln(a), constant(Simplifier.pow(Simplifier.apply(Func.LN, listOf(Expr.num(10))), Expr.MINUS_ONE)))
            Func.SIN -> sin(a)
            Func.COS -> cos(a)
            Func.TAN -> mul(sin(a), inverse(cos(a)))
            Func.COT -> mul(cos(a), inverse(sin(a)))
            Func.ATAN -> atan(a)
            Func.ABS -> abs(a)
            else -> throw Undetermined("function ${e.fn.id}")
        }
    }

    // ---- constants ----

    private fun constant(c: Expr): Series {
        val s = Simplifier.simplify(c)
        return if (isZero(s)) ZERO else Series(listOf(Term(s, Scale.ONE)), null)
    }

    private fun single(c: Expr, s: Scale) = if (isZero(c)) ZERO else Series(listOf(Term(c, s)), null)

    // ---- arithmetic ----

    private fun normalize(map: Map<Scale, Expr>, error: Scale?): Series {
        val terms = map.entries.asSequence()
            .filter { (s, _) -> error == null || s > error }
            .map { (s, c) -> Term(tidy(c), s) }
            .filter { !isZero(it.c) }
            .sortedByDescending { it.s }
            .toList()
        if (terms.size <= MAX_TERMS) return Series(terms, error)
        return Series(terms.take(MAX_TERMS), maxOf(error ?: terms[MAX_TERMS].s, terms[MAX_TERMS].s))
    }

    fun add(a: Series, b: Series): Series {
        val map = LinkedHashMap<Scale, Expr>()
        for (t in a.terms + b.terms) map[t.s] = map[t.s]?.let { Simplifier.add(it, t.c) } ?: t.c
        return normalize(map, maxOrNull(a.error, b.error))
    }

    fun mul(a: Series, b: Series): Series {
        if (a.isExactZero || b.isExactZero) return ZERO
        val map = LinkedHashMap<Scale, Expr>()
        for (s in a.terms) {
            for (t in b.terms) {
                val k = s.s * t.s
                val c = Simplifier.mul(s.c, t.c)
                map[k] = map[k]?.let { Simplifier.add(it, c) } ?: c
            }
        }
        val e1 = a.error?.let { ea -> b.order?.let { it * ea } }
        val e2 = b.error?.let { eb -> a.order?.let { it * eb } }
        return normalize(map, maxOrNull(e1, e2))
    }

    private fun scaleBy(a: Series, c: Expr, s: Scale): Series = mul(a, Series(listOf(Term(c, s)), null))

    private fun neg(a: Series) = scaleBy(a, Expr.MINUS_ONE, Scale.ONE)

    private fun leadOf(a: Series): Term = a.lead ?: throw Undetermined("cancellation beyond the expansion order")

    /** a = lead·(1 + w) with w → 0; returns w. */
    private fun relative(a: Series, lead: Term): Series {
        val inv = Simplifier.pow(lead.c, Expr.MINUS_ONE)
        val rest = a.terms.drop(1).map { Term(Simplifier.mul(it.c, inv), it.s * lead.s.inverse()) }
        return Series(rest, a.error?.let { it * lead.s.inverse() })
    }

    /** Σ coef(j)·w^j for j = 0..N, plus the truncation error, for w → 0. */
    private fun powerSeries(w: Series, coef: (Int) -> Rational?): Series {
        var acc = ZERO
        var wj = ONE
        val wOrder = w.order
        for (j in 0..SERIES_ORDER) {
            val c = coef(j)
            if (c != null && !c.isZero) acc = add(acc, scaleBy(wj, Expr.Num(c), Scale.ONE))
            if (w.isExactZero) return acc
            wj = mul(wj, w)
            if (wj.isExactZero) return acc
        }
        val tail = wOrder?.pow(SERIES_ORDER + 1) ?: return acc
        return add(acc, Series(emptyList(), tail))
    }

    fun inverse(a: Series): Series {
        val lead = leadOf(a)
        val w = relative(a, lead)
        val geometric = powerSeries(w) { j -> if (j % 2 == 0) Rational.ONE else Rational.MINUS_ONE }
        return scaleBy(geometric, Simplifier.pow(lead.c, Expr.MINUS_ONE), lead.s.inverse())
    }

    fun pow(a: Series, k: Rational): Series {
        if (k.isZero) return ONE
        if (a.isExactZero) {
            if (k.signum > 0) return ZERO
            throw Undetermined("0 to a negative power")
        }
        if (k.isInteger && k.signum > 0 && k.num.toInt() <= SMALL_POWER) {
            var r = ONE
            repeat(k.num.toInt()) { r = mul(r, a) }
            return r
        }
        val lead = leadOf(a)
        if (!k.isInteger && !k.den.testBit(0) && sign(lead.c) < 0) throw Undetermined("even root of a negative")
        val c = Simplifier.pow(lead.c, Expr.Num(k))
        val w = relative(a, lead)
        val binomial = powerSeries(w) { j ->
            var b = Rational.ONE
            for (i in 0 until j) b = b * (k - Rational.of(i.toLong())) / Rational.of((i + 1).toLong())
            b
        }
        return scaleBy(binomial, c, lead.s.pow(k))
    }

    fun exp(a: Series): Series {
        if (a.error != null && a.error >= Scale.ONE) throw Undetermined("exponent known only up to O(1)")
        var q = Rational.ZERO
        var p = Rational.ZERO
        var c0: Expr = Expr.ZERO
        val small = ArrayList<Term>()
        val lead = a.lead
        if (lead != null && lead.s > Scale.ONE && lead.s != Scale.T && lead.s != Scale.LN && sign(lead.c) < 0) {
            // e^(−t²), e^(−√t): smaller than every e^(−q·t) (resp. every t^(−p)); keep only that bound.
            return Series(emptyList(), if (lead.s > Scale.T) FLAT_EXP else FLAT_POWER)
        }
        for (t in a.terms) {
            when {
                t.s == Scale.T -> q += (t.c as? Expr.Num)?.value ?: throw Undetermined("e^(c·x) with irrational c")
                t.s == Scale.LN -> p += (t.c as? Expr.Num)?.value ?: throw Undetermined("t^c with irrational c")
                t.s == Scale.ONE -> c0 = t.c
                t.s < Scale.ONE -> small += t
                else -> throw Undetermined("e^(${t.s}) is outside the scale")
            }
        }
        val s = Series(small, a.error)
        val expSmall = powerSeries(s) { j -> Rational.of(1L, factorialLong(j)) }
        return scaleBy(expSmall, Simplifier.pow(Expr.E, c0), Scale(q, p, 0))
    }

    fun ln(a: Series): Series {
        val lead = leadOf(a)
        if (sign(lead.c) <= 0) throw Undetermined("ln of a non-positive expression")
        if (lead.s.r != 0) throw Undetermined("ln ln t")
        val parts = Series(
            listOfNotNull(
                Term(Expr.Num(lead.s.q), Scale.T).takeIf { !lead.s.q.isZero },
                Term(Expr.Num(lead.s.p), Scale.LN).takeIf { !lead.s.p.isZero },
                Term(Simplifier.apply(Func.LN, listOf(lead.c)), Scale.ONE).takeIf { !isZero(it.c) }
            ),
            null
        )
        val w = relative(a, lead)
        val log1p = powerSeries(w) { j -> if (j == 0) null else Rational.of(if (j % 2 == 1) 1L else -1L, j.toLong()) }
        return add(parts, log1p)
    }

    private fun convergent(a: Series): Pair<Expr, Series> {
        if (a.terms.any { it.s > Scale.ONE } || (a.error != null && a.error >= Scale.ONE)) {
            throw Undetermined("oscillating trigonometric function")
        }
        val c0 = a.coefficient(Scale.ONE) ?: Expr.ZERO
        return c0 to Series(a.terms.filter { it.s < Scale.ONE }, a.error)
    }

    private fun sinCosSmall(s: Series): Pair<Series, Series> {
        val sinS = powerSeries(s) { j -> if (j % 2 == 1) Rational.of(if ((j / 2) % 2 == 0) 1L else -1L, factorialLong(j)) else null }
        val cosS = powerSeries(s) { j -> if (j % 2 == 0) Rational.of(if ((j / 2) % 2 == 0) 1L else -1L, factorialLong(j)) else null }
        return sinS to cosS
    }

    fun sin(a: Series): Series {
        val (c0, s) = convergent(a)
        val (sinS, cosS) = sinCosSmall(s)
        return add(
            scaleBy(cosS, Simplifier.apply(Func.SIN, listOf(c0)), Scale.ONE),
            scaleBy(sinS, Simplifier.apply(Func.COS, listOf(c0)), Scale.ONE)
        )
    }

    fun cos(a: Series): Series {
        val (c0, s) = convergent(a)
        val (sinS, cosS) = sinCosSmall(s)
        return add(
            scaleBy(cosS, Simplifier.apply(Func.COS, listOf(c0)), Scale.ONE),
            scaleBy(sinS, Simplifier.neg(Simplifier.apply(Func.SIN, listOf(c0))), Scale.ONE)
        )
    }

    private fun atanSmall(u: Series): Series =
        powerSeries(u) { j -> if (j % 2 == 1) Rational.of(if ((j / 2) % 2 == 0) 1L else -1L, j.toLong()) else null }

    fun atan(a: Series): Series {
        val lead = a.lead
        if (lead != null && lead.s > Scale.ONE) {
            val half = Simplifier.mul(Expr.Num(Rational.of(sign(lead.c).toLong(), 2L)), Expr.PI)
            return add(constant(half), neg(atanSmall(inverse(a))))
        }
        val (c0, s) = convergent(a)
        // atan(c0 + s) = atan(c0) + atan(s / (1 + c0² + c0·s))
        val denominator = add(constant(Simplifier.add(Expr.ONE, Simplifier.pow(c0, Expr.TWO))), scaleBy(s, c0, Scale.ONE))
        return add(constant(Simplifier.apply(Func.ATAN, listOf(c0))), atanSmall(mul(s, inverse(denominator))))
    }

    fun abs(a: Series): Series {
        if (a.isExactZero) return ZERO
        return if (sign(leadOf(a).c) < 0) neg(a) else a
    }

    companion object {
        private const val MAX_TERMS = 8
        private const val SERIES_ORDER = 7
        private const val SMALL_POWER = 6
        private val MC = MathContext(60)
        private val EPS = BigDecimal("1e-40")
        val ZERO = Series(emptyList(), null)
        private val FLAT_EXP = Scale(Rational.of(-1000), Rational.ZERO, 0)
        private val FLAT_POWER = Scale(Rational.ZERO, Rational.of(-1000), 0)
        val ONE = Series(listOf(Term(Expr.ONE, Scale.ONE)), null)

        private fun maxOrNull(a: Scale?, b: Scale?): Scale? = when {
            a == null -> b
            b == null -> a
            else -> maxOf(a, b)
        }

        private fun factorialLong(n: Int): Long = (2..n).fold(1L) { acc, i -> acc * i }

        /** Canonical constant, expanded when that makes it smaller. */
        fun tidy(c: Expr): Expr {
            if (c is Expr.Num || c.size() < 6) return c
            val e = try {
                Algebra.expand(c)
            } catch (_: RuntimeException) {
                c
            }
            return if (e.size() < c.size()) e else c
        }

        /** Exactly zero, or zero to 40 digits when the canonical form does not show it (`ln 6 − ln 2 − ln 3`). */
        fun isZero(c: Expr): Boolean {
            if (c is Expr.Num) return c.value.isZero
            if (c is Expr.Add && tidy(c) == Expr.ZERO) return true
            val v = Evaluator.evalOrNull(c, mc = MC) ?: return false
            return v.abs() < EPS
        }

        fun sign(c: Expr): Int {
            if (isZero(c)) return 0
            return (Evaluator.evalOrNull(c, mc = MC) ?: throw Undetermined("constant has no value: $c")).signum()
        }

        fun limitOf(s: Series): Limit {
            val lead =
                s.lead ?: if (s.error == null || s.error < Scale.ONE) return Limit.Finite(Expr.ZERO, 0) else throw Undetermined("no term")
            return when {
                lead.s > Scale.ONE -> if (sign(lead.c) > 0) Limit.PlusInfinity else Limit.MinusInfinity
                lead.s == Scale.ONE -> {
                    val next = s.terms.getOrNull(1)
                    Limit.Finite(lead.c, next?.let { sign(it.c) } ?: 0)
                }
                else -> Limit.Finite(Expr.ZERO, sign(lead.c))
            }
        }
    }
}
