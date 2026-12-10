package com.ahmadmol.enmath.core.math.expr

import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.number.Rational

/** Expansion, common denominators and coefficient extraction on canonical expressions. */
object Algebra {
    private const val MAX_TERMS = 4_000
    private const val MAX_EXPAND_POWER = 40

    /** Distributes products over sums and expands positive integer powers of sums: `(x+1)²` → `x² + 2x + 1`. */
    fun expand(e: Expr): Expr = expandCanonical(Simplifier.simplify(e))

    private fun expandCanonical(e: Expr): Expr = when (e) {
        is Add -> Simplifier.add(e.terms.map(::expandCanonical))
        is Mul -> e.factors.map(::expandCanonical).fold(Expr.ONE as Expr) { acc, f -> multiplyOut(acc, f) }
        is Pow -> {
            val base = expandCanonical(e.base)
            val n = (e.exp as? Num)?.value?.toIntOrNull()
            if (base is Add && n != null && n in 2..MAX_EXPAND_POWER) {
                var acc: Expr = base
                repeat(n - 1) { acc = multiplyOut(acc, base) }
                acc
            } else {
                Simplifier.pow(base, e.exp)
            }
        }
        else -> e
    }

    private fun terms(e: Expr): List<Expr> = if (e is Add) e.terms else listOf(e)

    private fun multiplyOut(a: Expr, b: Expr): Expr {
        val ta = terms(a)
        val tb = terms(b)
        if (ta.size * tb.size > MAX_TERMS) return Simplifier.mul(listOf(a, b))
        val out = ArrayList<Expr>(ta.size * tb.size)
        for (x in ta) for (y in tb) out += Simplifier.mul(listOf(x, y))
        return Simplifier.add(out)
    }

    /** Numerator and denominator of a canonical expression over one common denominator (`together`). */
    data class Fraction(val numerator: Expr, val denominator: Expr)

    fun together(e: Expr): Fraction {
        val c = Simplifier.simplify(e)
        val parts = terms(c).map(::splitFraction)
        // Common denominator: each base to its largest exponent.
        val maxExp = LinkedHashMap<Expr, Rational>()
        for ((_, den) in parts) for ((b, k) in den) maxExp[b] = maxOf(maxExp[b] ?: Rational.ZERO, k)
        val numerators = parts.map { (num, den) ->
            val missing = maxExp.map { (b, k) -> Simplifier.pow(b, Num(k - (den[b] ?: Rational.ZERO))) }
            expand(Simplifier.mul(listOf(num) + missing))
        }
        val numerator = expand(Simplifier.add(numerators))
        val denominator = Simplifier.mul(maxExp.map { (b, k) -> Simplifier.pow(b, Num(k)) })
        return Fraction(numerator, denominator)
    }

    /** A term as numerator × Π base^(−k): returns the numerator and the denominator bases with k > 0. */
    private fun splitFraction(t: Expr): Pair<Expr, Map<Expr, Rational>> {
        val factors = if (t is Mul) t.factors else listOf(t)
        val num = ArrayList<Expr>()
        val den = LinkedHashMap<Expr, Rational>()
        var coef = Rational.ONE
        for (f in factors) {
            val ex = (f as? Pow)?.exp as? Num
            when {
                f is Num -> {
                    coef *= Rational.of(f.value.num)
                    if (!f.value.isInteger) den[Num(Rational.of(f.value.den))] = Rational.ONE
                }
                f is Pow && ex != null && ex.value.signum < 0 && ex.value.isInteger -> den[f.base] = -ex.value
                else -> num += f
            }
        }
        return Simplifier.mul(listOf(Num(coef)) + num) to den
    }

    /** True when [e] is a polynomial in [variable] whose coefficients do not contain [variable]. */
    fun isPolynomialIn(e: Expr, variable: String): Boolean = when (e) {
        is Expr.Var, is Num, is Expr.Const -> true
        is Add -> e.terms.all { isPolynomialIn(it, variable) }
        is Mul -> e.factors.all { isPolynomialIn(it, variable) }
        is Pow -> if (!e.base.contains(variable)) {
            !e.exp.contains(variable)
        } else {
            val n = (e.exp as? Num)?.value
            n != null && n.isInteger && n.signum > 0 && isPolynomialIn(e.base, variable)
        }
        is Expr.Fn -> !e.contains(variable)
    }

    /**
     * Coefficients of a polynomial in [variable] (index = degree) after expansion; coefficients may contain other
     * variables. Null when [e] is not a polynomial in [variable].
     */
    fun coefficients(e: Expr, variable: String): List<Expr>? {
        if (!isPolynomialIn(e, variable)) return null
        val ex = expand(e)
        val byDegree = sortedMapOf<Int, MutableList<Expr>>()
        for (t in terms(ex)) {
            val (deg, rest) = degreeOf(t, variable) ?: return null
            byDegree.getOrPut(deg) { ArrayList() } += rest
        }
        val top = byDegree.keys.maxOrNull() ?: 0
        val out = (0..top).map { d -> byDegree[d]?.let { Simplifier.add(it) } ?: Expr.ZERO }
        return if (out.isEmpty()) listOf(Expr.ZERO) else out
    }

    /** (degree in v, coefficient) of a single expanded term. */
    private fun degreeOf(t: Expr, v: String): Pair<Int, Expr>? {
        val factors = if (t is Mul) t.factors else listOf(t)
        var deg = 0
        val rest = ArrayList<Expr>()
        for (f in factors) {
            when {
                f is Expr.Var && f.name == v -> deg += 1
                f is Pow && f.base is Expr.Var && (f.base as Expr.Var).name == v -> {
                    val n = (f.exp as? Num)?.value?.toIntOrNull()?.takeIf { it > 0 } ?: return null
                    deg += n
                }
                f.contains(v) -> return null
                else -> rest += f
            }
        }
        return deg to Simplifier.mul(rest)
    }

    /** Rational coefficients when [e] is a polynomial in [variable] with rational coefficients only. */
    fun rationalCoefficients(e: Expr, variable: String): List<Rational>? =
        coefficients(e, variable)?.map { (it as? Num)?.value ?: return null }
}
