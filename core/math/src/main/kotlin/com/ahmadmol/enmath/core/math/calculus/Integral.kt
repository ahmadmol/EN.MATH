package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.calculus.CalcText.msg
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs

/**
 * Definite integrals (التكامل المحدد) exactly by the fundamental theorem, ∫ₐᵇ f = F(b) − F(a), and the area between
 * a curve and the x-axis on [a, b] (sign changes handled: the integral of |f| piece by piece).
 *
 * Only integrands continuous on [a, b] are accepted (no improper integrals); roots used to split an area must be
 * found exactly (rational, quadratic surds of polynomial factors, kπ/12, ln of a rational), otherwise Unsupported.
 * The last step is checked by numerical quadrature (tanh-sinh in double precision, relative tolerance 1e-8).
 */
object Integral {
    fun definite(f: Expr, v: String, a: Expr, b: Expr): Outcome<Expr> {
        CalculusCheckers.ensure()
        if (f.variables().any { it != v } || a.variables().isNotEmpty() || b.variables().isNotEmpty()) {
            return CalcText.unsupported("other_variables")
        }
        return Antiderivative.run {
            val (lo, hi) = bounds(a, b)
            requireContinuous(f, v, lo, hi)
            val canon = Simplifier.simplify(f)
            absPieces(canon, v, a, b, lo, hi)?.let { return@run it }
            val builder = PrimitiveBuilder(v)
            val big = builder.top(canon)
            val value = fundamental(builder, canon, big, v, a, b)
            builder.steps += CalcText.step(
                "integral.result",
                canon,
                value,
                msg("integral.result", "a" to a, "b" to b, "integral" to Notation.integral(canon, v, a, b), "value" to value),
                Transform.Recompute(op("integral", v, a, b))
            )
            StepVerifier.guard(Outcome.Solved(value, builder.steps, "integral.fundamental_theorem"))
        }
    }

    /** Area (in area units) between the curve of f and the x-axis for a ≤ x ≤ b. */
    fun area(f: Expr, v: String, a: Expr, b: Expr): Outcome<Expr> {
        CalculusCheckers.ensure()
        if (f.variables().any { it != v } || a.variables().isNotEmpty() || b.variables().isNotEmpty()) {
            return CalcText.unsupported("other_variables")
        }
        return Antiderivative.run {
            val (lo, hi) = bounds(a, b)
            if (lo >= hi) throw CalcUnsupported("area_bounds")
            requireContinuous(f, v, lo, hi)
            val canon = Simplifier.simplify(f)
            val roots = exactRoots(canon, v, lo, hi)
            val builder = PrimitiveBuilder(v)
            val big = builder.top(canon)
            val cuts = listOf(a) + roots + listOf(b)
            val pieces = ArrayList<Expr>()
            for (i in 0 until cuts.size - 1) {
                val p = cuts[i]
                val q = cuts[i + 1]
                val mid = (Evaluator.eval(p).toDouble() + Evaluator.eval(q).toDouble()) / 2
                val sign = Evaluator.compile(canon, v)(mid)
                val piece = fundamental(builder, canon, big, v, p, q)
                builder.steps += CalcText.step(
                    "integral.piece",
                    canon,
                    piece,
                    msg(if (sign >= 0) "integral.piece_positive" else "integral.piece_negative", "a" to p, "b" to q, "value" to piece),
                    Transform.Recompute(op("integral", v, p, q))
                )
                pieces += if (sign >= 0) piece else Simplifier.neg(piece)
            }
            val area = LogForm.tidy(Simplifier.simplify(Simplifier.add(pieces)))
            builder.steps += CalcText.step(
                "integral.area",
                canon,
                area,
                msg("integral.area", "a" to a, "b" to b, "value" to area),
                Transform.Recompute(op("area", v, a, b))
            )
            StepVerifier.guard(Outcome.Solved(area, builder.steps, "integral.area"))
        }
    }

    /**
     * ∫ₐᵇ of an integrand with one |u|, u of the first degree (review round 2, mn-13): on each side of the root of u,
     * |u| is u or −u; the integral is split there by Chasles' relation and each piece computed by the fundamental
     * theorem. Null when the integrand is not of this kind.
     */
    private fun absPieces(f: Expr, v: String, a: Expr, b: Expr, lo: Double, hi: Double): Outcome<Expr>? {
        val inside = HashSet<Expr.Fn>()
        fun find(e: Expr) {
            if (e is Expr.Fn && e.fn == Func.ABS && e.contains(v)) inside += e
            when (e) {
                is Expr.Add -> e.terms.forEach(::find)
                is Expr.Mul -> e.factors.forEach(::find)
                is Expr.Pow -> {
                    find(e.base)
                    find(e.exp)
                }
                is Expr.Fn -> e.args.forEach(::find)
                else -> Unit
            }
        }
        find(f)
        val abs = inside.singleOrNull() ?: return null
        val u = abs.args[0]
        val p = UPoly.from(u, v)?.takeIf { it.degree == 1 } ?: return null
        val r = -p[0] / p[1]
        val rv = r.toDouble()
        val cuts = if (rv > lo && rv < hi) listOf(a, Expr.Num(r), b) else listOf(a, b)
        fun replace(e: Expr, by: Expr): Expr = when {
            e == abs -> by
            e is Expr.Add -> Expr.Add(e.terms.map { replace(it, by) })
            e is Expr.Mul -> Expr.Mul(e.factors.map { replace(it, by) })
            e is Expr.Pow -> Expr.Pow(replace(e.base, by), replace(e.exp, by))
            e is Expr.Fn -> Expr.Fn(e.fn, e.args.map { replace(it, by) })
            else -> e
        }
        val builder = PrimitiveBuilder(v)
        val values = ArrayList<Expr>()
        for (i in 0 until cuts.size - 1) {
            val pp = cuts[i]
            val qq = cuts[i + 1]
            val mid = (Evaluator.eval(pp).toDouble() + Evaluator.eval(qq).toDouble()) / 2
            val positive = p.evalDouble(mid) > 0
            val g = Simplifier.simplify(replace(f, if (positive) u else Simplifier.neg(u)))
            val (lowEnd, highEnd) = if (Evaluator.eval(pp).toDouble() <= Evaluator.eval(qq).toDouble()) pp to qq else qq to pp
            builder.steps += CalcText.step(
                "integral.abs_sign",
                f,
                g,
                msg(
                    if (positive) "integral.abs_positive" else "integral.abs_negative",
                    "u" to u,
                    "nu" to Simplifier.neg(u),
                    "a" to lowEnd,
                    "b" to highEnd,
                    "g" to g
                ),
                Transform.Recompute(op("same_on", v, lowEnd, highEnd))
            )
            val big = builder.top(g)
            values += fundamental(builder, g, big, v, pp, qq)
        }
        val value = LogForm.tidy(Simplifier.simplify(Simplifier.add(values)))
        val key = if (values.size == 2) "integral.result_chasles" else "integral.result"
        // Over a kink the quadrature is not accurate enough: the sum of the verified pieces is checked instead.
        val split = values.size == 2
        builder.steps += CalcText.step(
            "integral.result",
            if (split) Expr.Add(values) else f,
            value,
            msg(
                key,
                "a" to a,
                "b" to b,
                "r" to cuts.getOrElse(1) { a },
                "integral" to Notation.integral(f, v, a, b),
                "first" to Notation.integral(f, v, a, cuts[1]),
                "second" to Notation.integral(f, v, cuts[1], b),
                "values" to Simplifier.add(values).let { if (values.size == 2) Expr.Add(values) else it },
                "value" to value
            ),
            if (split) Transform.Rewrite else Transform.Recompute(op("integral", v, a, b))
        )
        return StepVerifier.guard(Outcome.Solved(value, builder.steps, "integral.fundamental_theorem"))
    }

    internal fun op(kind: String, v: String, a: Expr, b: Expr) = "$kind;$v;${ExprPrinter.ascii(a)};${ExprPrinter.ascii(b)}"

    private fun bounds(a: Expr, b: Expr): Pair<Double, Double> {
        val lo = Evaluator.evalOrNull(a)?.toDouble() ?: throw CalcUnsupported("integral_bounds")
        val hi = Evaluator.evalOrNull(b)?.toDouble() ?: throw CalcUnsupported("integral_bounds")
        return minOf(lo, hi) to maxOf(lo, hi)
    }

    /**
     * ∫ₐᵇ f(x) dx = [F(x)]ₐᵇ = F(b) − F(a) as a verified rewrite, the bounds substituted as the book writes them:
     * `2² + 2 − (0² + 0)`, `e¹ − e⁰`, `−cos(π) − (−cos(0))`. Returns the exact value.
     */
    private fun fundamental(builder: PrimitiveBuilder, f: Expr, big: Expr, v: String, a: Expr, b: Expr): Expr {
        val raw = Notation.difference(big, v, a, b)
        val value = LogForm.tidy(Simplifier.simplify(raw))
        Evaluator.evalOrNull(value) ?: throw CalcUnsupported("integral_not_continuous")
        builder.steps += CalcText.step(
            "integral.fundamental",
            raw,
            value,
            msg(
                "integral.fundamental",
                "a" to a,
                "b" to b,
                "integral" to Notation.integral(f, v, a, b),
                "bracket" to Notation.bracket(big, a, b),
                "value" to value
            )
        )
        return value
    }

    /** Rejects integrands with a singularity or a gap on [lo, hi] (sampled on two grids). */
    private fun requireContinuous(f: Expr, v: String, lo: Double, hi: Double) {
        val g = Evaluator.compile(f, v)
        fun maxAbs(n: Int, shift: Double): Double {
            var m = 0.0
            for (i in 0..n) {
                val t = if (i == 0 || i == n) i.toDouble() / n else (i + shift) / (n + 1)
                val y = g(lo + (hi - lo) * t)
                if (!y.isFinite()) throw CalcUnsupported("integral_not_continuous")
                m = maxOf(m, abs(y))
            }
            return m
        }
        val coarse = maxAbs(400, 0.5)
        val fine = maxAbs(40_000, 0.381966)
        if (fine > 4 * coarse + 1e-9) throw CalcUnsupported("integral_not_continuous")
    }

    /** Roots of f strictly inside (lo, hi) where f changes sign, in exact form, ascending. */
    private fun exactRoots(f: Expr, v: String, lo: Double, hi: Double): List<Expr> {
        val g = Evaluator.compile(f, v)
        val n = 4000
        val found = ArrayList<Double>()
        var prevX = lo
        var prev = g(lo)
        for (i in 1..n) {
            val xi = lo + (hi - lo) * i / n
            val yi = g(xi)
            if (yi == 0.0 && i < n) {
                // Exact zero on the grid: a sign change only if the neighbours differ in sign.
                val left = g(xi - (hi - lo) / (10.0 * n))
                val right = g(xi + (hi - lo) / (10.0 * n))
                if (left * right < 0) found += xi
            } else if (prev != 0.0 && yi != 0.0 && (prev < 0) != (yi < 0)) {
                var p = prevX
                var q = xi
                repeat(80) {
                    val m = (p + q) / 2
                    if ((g(m) < 0) == (g(p) < 0)) p = m else q = m
                }
                found += (p + q) / 2
            }
            prevX = xi
            prev = yi
        }
        val distinct = found.fold(ArrayList<Double>()) { acc, r ->
            if (acc.none { abs(it - r) < 1e-9 }) acc += r
            acc
        }
        return distinct.map { r -> identify(f, v, r) ?: throw CalcUnsupported("area_roots", "root near $r") }
    }

    /** An exact number at [r] where f vanishes: polynomial roots, rationals, kπ/12, ln of rationals. */
    private fun identify(f: Expr, v: String, r: Double): Expr? {
        val candidates = ArrayList<Expr>()
        UPoly.from(f, v)?.let { p ->
            p.rationalRoots().forEach { candidates += Expr.Num(it) }
            val rest = p.factor().rest
            if (rest.degree == 2) {
                val (c0, c1, c2) = Triple(rest[0], rest[1], rest[2])
                val disc = c1 * c1 - Rational.of(4) * c2 * c0
                if (disc.signum > 0) {
                    for (s in listOf(-1, 1)) {
                        candidates += Simplifier.simplify(
                            Simplifier.div(
                                Simplifier.add(Expr.Num(-c1), Simplifier.mul(Expr.num(s), Simplifier.pow(Expr.Num(disc), Expr.HALF))),
                                Expr.Num(
                                    c2 * Rational.TWO
                                )
                            )
                        )
                    }
                }
            }
        }
        for (q in 1..12) {
            val p = Math.round(r * q)
            candidates += Expr.Num(Rational.of(p, q.toLong()))
            val k = Math.round(r * q / Math.PI)
            candidates += Simplifier.mul(Expr.Num(Rational.of(k, q.toLong())), Expr.PI)
        }
        val er = kotlin.math.exp(r)
        for (q in 1..12) {
            val p = Math.round(er * q)
            if (p >
                0
            ) {
                candidates += Simplifier.apply(com.ahmadmol.enmath.core.math.ast.Func.LN, listOf(Expr.Num(Rational.of(p, q.toLong()))))
            }
        }
        val mc = MathContext(60)
        for (c in candidates) {
            val cv = Evaluator.evalOrNull(c, emptyMap(), mc) ?: continue
            if (abs(cv.toDouble() - r) > 1e-7) continue
            if (Simplifier.simplify(f.substitute(v, c)) == Expr.ZERO) return c
            val fv = Evaluator.evalOrNull(f, mapOf(v to cv), mc) ?: continue
            if (fv.abs() < BigDecimal("1e-45")) return c
        }
        return null
    }
}

/** Numerical integration for the checkers: tanh-sinh (double exponential) quadrature in double precision. */
internal object Quadrature {
    fun integrate(g: (Double) -> Double, a: Double, b: Double): Double? {
        if (a == b) return 0.0
        val half = (b - a) / 2
        val mid = (a + b) / 2
        var h = 0.5
        var previous: Double? = null
        repeat(8) {
            var sum = 0.0
            var k = 0
            while (true) {
                val t = k * h
                if (t > 4.0) break
                for (s in if (k == 0) listOf(1.0) else listOf(1.0, -1.0)) {
                    val ts = s * t
                    val u = Math.PI / 2 * Math.sinh(ts)
                    val xt = Math.tanh(u)
                    val w = Math.PI / 2 * Math.cosh(ts) / (Math.cosh(u) * Math.cosh(u))
                    val xx = mid + half * xt
                    if (xx <= a || xx >= b) continue
                    val y = g(xx)
                    if (!y.isFinite()) return null
                    sum += w * y
                }
                k++
            }
            val value = sum * h * half
            if (previous != null && abs(value - previous!!) <= 1e-12 * maxOf(1.0, abs(value))) return value
            previous = value
            h /= 2
        }
        return previous
    }
}

/** The book's notation for definite integrals, in the explanations: ∫₀² (2x + 1) dx, [x² + x]₀², F(2) − F(0). */
internal object Notation {
    private const val DIGITS = "0123456789"
    private const val SUB = "₀₁₂₃₄₅₆₇₈₉"
    private const val SUP = "⁰¹²³⁴⁵⁶⁷⁸⁹"

    /** A bound as a subscript or superscript when every character has one (0–9, −, e), else `_(…)` / `^(…)`. */
    private fun bound(e: Expr, upper: Boolean): String {
        val t = ExprPrinter.unicode(e)
        val sb = StringBuilder()
        for (ch in t) {
            val i = DIGITS.indexOf(ch)
            sb.append(
                when {
                    i >= 0 -> (if (upper) SUP else SUB)[i]
                    ch == '−' -> if (upper) '⁻' else '₋'
                    ch == 'e' && upper -> 'ᵉ'
                    else -> return (if (upper) "^" else "_") + (if (t.length == 1) t else "($t)")
                }
            )
        }
        return sb.toString()
    }

    private fun bounds(a: Expr, b: Expr) = bound(a, upper = false) + bound(b, upper = true)

    fun integral(f: Expr, v: String, a: Expr, b: Expr): String {
        val body = ExprPrinter.unicode(f)
        val shown = if (f is Expr.Add) "($body)" else body
        return "∫" + bounds(a, b) + " " + shown + " d" + v
    }

    fun bracket(big: Expr, a: Expr, b: Expr): String = "[" + ExprPrinter.unicode(big) + "]" + bounds(a, b)

    /**
     * F(b) − F(a) with the bounds substituted and nothing computed yet; the terms of F in the order of the book, the
     * subtracted F(a) in brackets when it is a sum or negative, |c| written c for a positive number c.
     */
    fun difference(big: Expr, v: String, a: Expr, b: Expr): Expr {
        val terms = if (big is Expr.Add) ExprPrinter.displayOrder(big.terms) else listOf(big)
        fun at(x: Expr): Expr {
            val ts = terms.map { cleanAbs(it.substitute(v, x)) }
            return if (ts.size == 1) ts[0] else Expr.Add(ts)
        }
        val fb = at(b)
        val fa = at(a)
        val negative = fa is Expr.Mul && (fa.factors.first() as? Expr.Num)?.value?.signum == -1
        val subtracted = when {
            fa is Expr.Add -> Expr.Mul(listOf(Expr.MINUS_ONE, fa))
            negative -> Expr.Mul(listOf(Expr.MINUS_ONE, Expr.Add(listOf(fa))))
            else -> Expr.Mul(listOf(Expr.MINUS_ONE, fa))
        }
        return Expr.Add((if (fb is Expr.Add) fb.terms else listOf(fb)) + subtracted)
    }

    private fun cleanAbs(e: Expr): Expr = when (e) {
        is Expr.Fn -> if (e.fn == com.ahmadmol.enmath.core.math.ast.Func.ABS &&
            e.arg.variables().isEmpty() &&
            (Evaluator.evalOrNull(e.arg)?.signum() ?: 0) > 0
        ) {
            cleanAbs(e.arg)
        } else {
            Expr.Fn(e.fn, e.args.map(::cleanAbs))
        }
        is Expr.Add -> Expr.Add(e.terms.map(::cleanAbs))
        is Expr.Mul -> Expr.Mul(e.factors.map(::cleanAbs))
        is Expr.Pow -> Expr.Pow(cleanAbs(e.base), cleanAbs(e.exp))
        else -> e
    }
}
