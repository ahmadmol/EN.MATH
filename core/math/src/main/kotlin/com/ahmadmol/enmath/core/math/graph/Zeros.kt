package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import kotlin.math.abs

/** A real number found as a zero: exact when [exact] is set, otherwise numeric (approximate) with [value]. */
internal data class Root(val exact: Expr?, val value: Double)

/**
 * Real zeros of an expression in one variable.
 * - [exact]: polynomials (rational roots, quadratic and biquadratic radicals), rational functions, products,
 *   powers, |u|, ln/log/atan/asin/acos of u, common factors (e^(−x)·(1 − x)) and `a·T + b` with T = ln(u), log(u),
 *   e^u for linear u. Null when another method would be needed.
 * - [numeric]: sign changes on a grid refined by bisection; the result is labelled approximate by the caller.
 */
internal object Zeros {
    private const val MAX_DEPTH = 6

    fun exact(g: Expr, v: String): List<Root>? = try {
        solve(Simplifier.simplify(g), v, 0)?.let(::dedupe)
    } catch (_: ArithmeticException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun root(e: Expr): Root? {
        val s = Simplifier.simplify(e)
        val value = Evaluator.evalOrNull(s)?.toDouble() ?: return null
        return Root(s, value)
    }

    private fun dedupe(rs: List<Root>): List<Root> {
        val out = ArrayList<Root>()
        for (r in rs.sortedBy { it.value }) if (out.none { abs(it.value - r.value) <= 1e-12 * maxOf(1.0, abs(r.value)) }) out += r
        return out
    }

    private fun solve(g: Expr, v: String, depth: Int): List<Root>? {
        if (depth > MAX_DEPTH) return null
        if (!g.contains(v)) return if (Asymptotics.isZero(g)) null else emptyList()
        return when (g) {
            is Expr.Var -> listOf(Root(Expr.ZERO, 0.0))
            is Expr.Mul -> {
                val out = ArrayList<Root>()
                for (f in g.factors) out += solve(f, v, depth + 1) ?: return null
                out
            }
            is Expr.Pow -> {
                val k = (g.exp as? Expr.Num)?.value
                when {
                    g.base == Expr.E -> emptyList()
                    !g.base.contains(v) -> if ((Evaluator.evalOrNull(g.base)?.signum() ?: 0) > 0) emptyList() else null
                    k == null -> null
                    k.signum > 0 -> solve(g.base, v, depth + 1)
                    else -> emptyList()
                }
            }
            is Expr.Fn -> when (g.fn) {
                Func.ABS, Func.ATAN, Func.ASIN -> solve(g.arg, v, depth + 1)
                Func.LN, Func.LOG, Func.ACOS -> solve(Simplifier.sub(g.arg, Expr.ONE), v, depth + 1)
                Func.EXP -> emptyList()
                else -> null
            }
            is Expr.Add -> sum(g, v, depth)
            else -> null
        }
    }

    private fun sum(g: Expr.Add, v: String, depth: Int): List<Root>? {
        UPoly.from(g, v)?.let { return polynomialRoots(it) }
        symbolicLowDegree(g, v)?.let { return it }
        commonFactor(g)?.let { return solve(it, v, depth + 1) }
        val fraction = try {
            Algebra.together(g)
        } catch (_: RuntimeException) {
            null
        }
        if (fraction != null && fraction.denominator != Expr.ONE && fraction.numerator != g) {
            return solve(fraction.numerator, v, depth + 1)
        }
        return linearInAtom(g, v, depth)
    }

    /** Distinct real roots of a polynomial, exact; null for an irreducible factor of degree ≥ 3 with real roots. */
    fun polynomialRoots(p: UPoly): List<Root>? {
        if (p.degree <= 0) return emptyList()
        val f = p.factor()
        val out = ArrayList<Root>()
        for ((r, _) in f.linear) out += Root(Expr.Num(r), r.toDouble())
        val rest = f.rest
        when {
            rest.degree <= 0 -> Unit
            rest.degree == 2 -> out += quadratic(rest[2], rest[1], rest[0]).mapNotNull(::root)
            rest.degree == 4 && rest[1].isZero && rest[3].isZero -> {
                for (y in quadratic(rest[4], rest[2], rest[0])) {
                    val yv = Evaluator.evalOrNull(y)?.signum() ?: return null
                    if (yv > 0) {
                        val s = Simplifier.pow(y, Expr.HALF)
                        out += listOfNotNull(root(s), root(Simplifier.neg(s)))
                    } else if (yv == 0) {
                        out += Root(Expr.ZERO, 0.0)
                    }
                }
            }
            rest.realRootCount() == 0 -> Unit
            else -> return null
        }
        return out
    }

    /** Real roots of a·y² + b·y + c (a ≠ 0) as exact canonical expressions. */
    fun quadratic(a: Rational, b: Rational, c: Rational): List<Expr> {
        val d = b * b - Rational.of(4) * a * c
        if (d.signum < 0) return emptyList()
        val twoA = Expr.Num(Rational.TWO * a)
        if (d.isZero) return listOf(Expr.Num(-b / (Rational.TWO * a)))
        val sq = Simplifier.pow(Expr.Num(d), Expr.HALF)
        return listOf(Simplifier.neg(sq), sq).map { Simplifier.div(Simplifier.add(Expr.Num(-b), it), twoA) }
    }

    /** Degree 1 or 2 with constant (possibly irrational) coefficients: √2·x − 1, x² − πx. */
    private fun symbolicLowDegree(g: Expr, v: String): List<Root>? {
        if (!Algebra.isPolynomialIn(g, v)) return null
        val c = Algebra.coefficients(g, v) ?: return null
        if (c.any { it.contains(v) }) return null
        return when (c.size) {
            2 -> listOfNotNull(root(Simplifier.neg(Simplifier.div(c[0], c[1]))))
            3 -> {
                val d = Simplifier.sub(Simplifier.pow(c[1], Expr.TWO), Simplifier.mul(Expr.num(4), c[2], c[0]))
                when (Asymptotics.sign(d)) {
                    -1 -> emptyList()
                    0 -> listOfNotNull(root(Simplifier.neg(Simplifier.div(c[1], Simplifier.mul(Expr.TWO, c[2])))))
                    else -> {
                        val sq = Simplifier.pow(d, Expr.HALF)
                        val twoA = Simplifier.mul(Expr.TWO, c[2])
                        listOf(Simplifier.neg(sq), sq).mapNotNull { root(Simplifier.div(Simplifier.sub(it, c[1]), twoA)) }
                    }
                }
            }
            else -> null
        }
    }

    /** g = common · rest when the terms of g share a factor (a power of a base or an e^u); null otherwise. */
    fun commonFactor(g: Expr.Add): Expr? {
        fun factors(t: Expr): Map<Expr, Rational> {
            val m = LinkedHashMap<Expr, Rational>()
            for (f in (t as? Expr.Mul)?.factors ?: listOf(t)) {
                when {
                    f is Expr.Num -> Unit
                    f is Expr.Pow && f.exp is Expr.Num && f.base != Expr.E -> m[f.base] = (f.exp as Expr.Num).value
                    else -> m[f] = Rational.ONE
                }
            }
            return m
        }
        val all = g.terms.map(::factors)
        val common = all.first().filter { (b, k) ->
            all.all { m ->
                val other = m[b]
                other != null && other.signum == k.signum
            }
        }.mapValues { (b, k) ->
            all.map { it.getValue(b) }.let { ks -> if (k.signum > 0) ks.min() else ks.max() }
        }
        if (common.isEmpty()) return null
        val factor = Simplifier.mul(common.map { (b, k) -> Simplifier.pow(b, Expr.Num(k)) })
        val inverse = Simplifier.pow(factor, Expr.MINUS_ONE)
        val rest = Simplifier.add(g.terms.map { Simplifier.mul(it, inverse) })
        if (rest == g) return null
        return Expr.Mul(listOf(factor, rest))
    }

    /** g = a·T + b with one atom T ∈ {ln u, log u, e^u} and u linear in [v]. */
    private fun linearInAtom(g: Expr.Add, v: String, depth: Int): List<Root>? {
        var atom: Expr? = null
        var a: Expr = Expr.ZERO
        var b: Expr = Expr.ZERO
        for (t in g.terms) {
            if (!t.contains(v)) {
                b = Simplifier.add(b, t)
                continue
            }
            val (coef, rest) = splitConstant(t, v)
            if (atom == null) {
                atom = rest
            } else if (atom != rest) {
                return null
            }
            a = Simplifier.add(a, coef)
        }
        val at = atom ?: return null
        if (Asymptotics.isZero(a)) return null
        val target = Simplifier.neg(Simplifier.div(b, a))
        val (inner, value) = when {
            at is Expr.Fn && at.fn == Func.LN -> at.arg to Simplifier.pow(Expr.E, target)
            at is Expr.Fn && at.fn == Func.LOG -> at.arg to Simplifier.pow(Expr.num(10), target)
            at is Expr.Pow && at.base == Expr.E -> {
                val sign = Evaluator.evalOrNull(target)?.signum() ?: return null
                if (sign <= 0) return emptyList()
                at.exp to Simplifier.apply(Func.LN, listOf(target))
            }
            at is Expr.Pow && at.exp is Expr.Num && at.base.contains(v) -> {
                val out = ArrayList<Root>()
                for (u in powerPreimages(target, (at.exp as Expr.Num).value) ?: return null) {
                    out += solveFor(at.base, u, v) ?: return null
                }
                return out
            }
            else -> return null
        }
        return solveFor(inner, value, v)
    }

    /** The real u with u^r = k (r rational ≠ 0): none, one or two values. Null when the sign of k is unknown. */
    private fun powerPreimages(k: Expr, r: Rational): List<Expr>? {
        val sign = if (Asymptotics.isZero(k)) 0 else Evaluator.evalOrNull(k)?.signum() ?: return null
        val inverse = Expr.Num(r.reciprocal())
        val evenNum = !r.num.testBit(0)
        val evenDen = !r.den.testBit(0)
        return when {
            sign == 0 -> if (r.signum > 0) listOf(Expr.ZERO) else emptyList()
            evenNum -> if (sign < 0) emptyList() else Simplifier.pow(k, inverse).let { listOf(Simplifier.neg(it), it) }
            evenDen && sign < 0 -> emptyList()
            sign < 0 -> listOf(Simplifier.neg(Simplifier.pow(Simplifier.neg(k), inverse)))
            else -> listOf(Simplifier.pow(k, inverse))
        }
    }

    /** Solutions of inner(x) = value for inner linear (any constants) or polynomial (rational value). */
    private fun solveFor(inner: Expr, value: Expr, v: String): List<Root>? {
        val coeffs = Algebra.coefficients(inner, v) ?: return null
        if (coeffs.size == 2 && coeffs.none { it.contains(v) } && !Asymptotics.isZero(coeffs[1])) {
            return listOfNotNull(root(Simplifier.div(Simplifier.sub(value, coeffs[0]), coeffs[1])))
        }
        val p = UPoly.from(inner, v) ?: return null
        val r = (value as? Expr.Num)?.value ?: return null
        return polynomialRoots(p - UPoly.constant(r))
    }

    private fun splitConstant(t: Expr, v: String): Pair<Expr, Expr> {
        val factors = (t as? Expr.Mul)?.factors ?: listOf(t)
        val c = factors.filter { !it.contains(v) }
        val rest = factors.filter { it.contains(v) }
        return Simplifier.mul(c) to (if (rest.size == 1) rest[0] else Expr.Mul(rest))
    }

    /**
     * Zeros of [f] on [lo, hi] by sign changes on [samples] points, refined by bisection. Sign changes across a
     * discontinuity (the value does not go to 0) are rejected.
     */
    fun numeric(f: (Double) -> Double, lo: Double, hi: Double, samples: Int = 4000): List<Root> {
        val xs = DoubleArray(samples + 1) { lo + (hi - lo) * it / samples }
        val ys = DoubleArray(samples + 1) { f(xs[it]) }
        val out = ArrayList<Root>()
        for (i in 0..samples) {
            val y = ys[i]
            if (y == 0.0) {
                // An exact zero counts only when it is isolated (not an underflow plateau).
                val before = ys.getOrNull(i - 1)
                val after = ys.getOrNull(i + 1)
                if (before != null &&
                    after != null &&
                    before != 0.0 &&
                    after != 0.0 &&
                    !before.isNaN() &&
                    !after.isNaN()
                ) {
                    out += Root(null, xs[i])
                }
                continue
            }
            if (i == 0) continue
            val py = ys[i - 1]
            if (py.isNaN() || y.isNaN() || py == 0.0 || (py < 0) == (y < 0)) continue
            var a = xs[i - 1]
            var b = xs[i]
            var fa = py
            repeat(200) {
                val m = (a + b) / 2
                if (m <= a || m >= b) return@repeat
                val fm = f(m)
                if (fm.isNaN()) return@repeat
                if ((fm < 0) == (fa < 0)) {
                    a = m
                    fa = fm
                } else {
                    b = m
                }
            }
            val r = (a + b) / 2
            val fr = f(r)
            if (!fr.isNaN() && abs(fr) < 1e-7 * maxOf(1.0, abs(py), abs(y))) out += Root(null, r)
        }
        return out
    }
}
