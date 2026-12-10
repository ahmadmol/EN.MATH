package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly

/**
 * The form in which the book writes a derivative (display only; the value equals the canonical form):
 * - polynomials and sums of table derivatives: expanded, by decreasing degree;
 * - quotients and products: one fraction over the common denominator (powers kept: `(x − 1)²`, `√(x + 1)`), with
 *   a common factor e^u or (polynomial)^k put in front (`(x + 1)e^x`) and common polynomial factors cancelled;
 *   the numerator is **factored when it has a rational root and degree ≥ 2** (`x(x − 2)/(x − 1)²`, clearer for
 *   the sign table), otherwise expanded (`(x² − 2x − 1)/(x − 1)²`);
 * - composite functions: the factors of the rule are kept (`6x(x² + 1)²`, `2(1 + tan²(2x))`), with the content
 *   of polynomial factors taken out (`2(x + 1)`, not `2x + 2`).
 */
internal object BookForm {
    fun derivative(raw: Expr, v: String, rule: String): Expr = when (rule) {
        "polynomial", "sum", "table", "constant" -> Simplifier.simplify(raw)
        "quotient", "reciprocal", "product" -> {
            val s = Simplifier.simplify(raw)
            UPoly.from(s, v)?.toExpr(v) ?: combine(s, v)
        }
        else -> contents(raw, v)
    }

    /** One fraction with the common factors in front; [s] is canonical. */
    fun combine(s: Expr, v: String): Expr {
        val sum = if (s is Expr.Add) s else Algebra.expand(s)
        if (sum !is Expr.Add) return contents(sum, v)
        val parts = sum.terms.map { factorsOf(listOf(it), v) }
        val bases = LinkedHashSet<Expr>().apply { parts.forEach { addAll(it.powers.keys) } }
        val common = LinkedHashMap<Expr, Rational>()
        for (b in bases) {
            if (!b.contains(v)) continue
            val m = parts.minOf { it.powers[b] ?: Rational.ZERO }
            if (m.signum != 0) common[b] = m
        }
        // Positive common factors are taken out only when one of them is e^u or a polynomial power.
        val takePositive = common.any { (b, k) -> k.signum > 0 && (b is Expr.Add || isExp(b)) }
        if (!takePositive) common.entries.removeIf { it.value.signum > 0 }
        if (common.isEmpty()) return s
        var rest = Algebra.expand(
            Simplifier.add(
                parts.map { p ->
                    Simplifier.mul(
                        listOf(Expr.Num(p.coef)) +
                            (p.powers.keys + common.keys).map { b ->
                                Simplifier.pow(b, Expr.Num((p.powers[b] ?: Rational.ZERO) - (common[b] ?: Rational.ZERO)))
                            }
                    )
                }
            )
        )
        // Cancel polynomial factors of the denominator.
        var p = UPoly.from(rest, v)
        if (p != null && !p.isZero) {
            for (b in common.keys.toList()) {
                val bp = UPoly.from(b, v) ?: continue
                if (bp.degree < 1) continue
                while (common.getValue(b) <= Rational.MINUS_ONE) {
                    val (q, r) = p!!.divMod(bp)
                    if (!r.isZero) break
                    p = q
                    common[b] = common.getValue(b) + Rational.ONE
                }
            }
            rest = p!!.toExpr(v)
        }
        val (c, numFactors) = numerator(rest, v)
        val top = numFactors + common.filter { it.value.signum > 0 }.map { (b, k) -> Simplifier.pow(b, Expr.Num(k)) }
        val bottom = common.filter { it.value.signum < 0 }.map { (b, k) -> Simplifier.pow(b, Expr.Num(-k)) }
        return build(c, top, bottom)
    }

    /** Keeps the factors of a product, each simplified, with the content of polynomial factors in front. */
    fun contents(raw: Expr, v: String): Expr {
        val flat = ArrayList<Expr>()
        fun take(e: Expr) {
            if (e is Expr.Mul) e.factors.forEach(::take) else flat += e
        }
        take(raw)
        val simplified = ArrayList<Expr>()
        flat.map(Simplifier::simplify).forEach { s -> if (s is Expr.Mul) simplified += s.factors else simplified += s }
        if (simplified.size == 1 && simplified[0] is Expr.Add) return simplified[0]
        val f = factorsOf(simplified, v)
        val top = ArrayList<Expr>()
        val bottom = ArrayList<Expr>()
        for ((b, k) in f.powers) {
            if (k.signum > 0) {
                top += Simplifier.pow(b, Expr.Num(k))
            } else if (k.signum < 0) {
                bottom += Simplifier.pow(b, Expr.Num(-k))
            }
        }
        return build(f.coef, top, bottom)
    }

    /**
     * (constant, factors) of a numerator: fractional coefficients cleared (`(3x + 2)/2`, not `3x/2 + 1`), rational
     * roots taken out when the degree is ≥ 2, otherwise as is.
     */
    private fun numerator(e0: Expr, v: String): Pair<Rational, List<Expr>> {
        val (scale, e) = clearDenominators(e0)
        val (c, f) = numeratorIntegral(e, v)
        return c / scale to f
    }

    private fun clearDenominators(e: Expr): Pair<Rational, Expr> {
        if (e !is Expr.Add) return Rational.ONE to e
        var l = java.math.BigInteger.ONE
        for (t in e.terms) {
            val c = Simplifier.splitCoefficient(t).first
            l = com.ahmadmol.enmath.core.math.number.IntegerMath.lcm(l, c.den)
        }
        if (l == java.math.BigInteger.ONE) return Rational.ONE to e
        val k = Rational.of(l)
        return k to Simplifier.add(e.terms.map { Simplifier.mul(Expr.Num(k), it) })
    }

    private fun numeratorIntegral(e: Expr, v: String): Pair<Rational, List<Expr>> {
        val p = UPoly.from(e, v)
        if (p == null) {
            val f = factorsOf(listOf(e), v)
            if (e is Expr.Add) return Rational.ONE to listOf(e)
            return f.coef to f.powers.map { (b, k) -> Simplifier.pow(b, Expr.Num(k)) }
        }
        if (p.degree <= 0) return p[0] to emptyList()
        val fz = p.factor()
        if (p.degree < 2 || fz.linear.isEmpty()) return Rational.ONE to listOf(p.toExpr(v))
        var c = fz.constant
        val out = ArrayList<Expr>()
        for ((r, m) in fz.linear) {
            val base = Simplifier.add(Simplifier.mul(Expr.Num(Rational.of(r.den)), Expr.Var(v)), Expr.Num(Rational.of(-r.num)))
            c /= Rational.of(r.den).pow(m)
            out += Simplifier.pow(base, Expr.num(m))
        }
        if (fz.rest.degree > 0) {
            val ints = fz.rest.primitiveIntegers()
            val prim = UPoly.of(ints.map { Rational.of(it) })
            c *= fz.rest.leading / prim.leading
            out += prim.toExpr(v)
        }
        return c to out
    }

    private fun build(coef: Rational, top: List<Expr>, bottom: List<Expr>): Expr {
        val num = top.filter { it != Expr.ONE }.sortedBy(::category)
        val den = bottom.filter { it != Expr.ONE }.sortedBy(::category).map { b ->
            if (b is Expr.Pow && b.exp is Expr.Num) Expr.Pow(b.base, Expr.Num(-(b.exp as Expr.Num).value)) else Expr.Pow(b, Expr.MINUS_ONE)
        }
        return Shown.mul(listOf<Expr>(Expr.Num(coef)) + num + den)
    }

    private fun isExp(b: Expr) = b is Expr.Pow && b.base == Expr.E

    private fun category(e: Expr): Int {
        val b = if (e is Expr.Pow && e.exp is Expr.Num) e.base else e
        return when {
            b is Expr.Var -> 0
            b is Expr.Add -> 1
            isExp(b) -> 3
            else -> 2
        }
    }

    private class Factors(var coef: Rational, val powers: LinkedHashMap<Expr, Rational>)

    /** coefficient × Π base^k of a product; polynomial bases are made primitive with a positive leading coefficient. */
    private fun factorsOf(factors: List<Expr>, v: String): Factors {
        val out = Factors(Rational.ONE, LinkedHashMap())
        fun take(x: Expr) {
            when {
                x is Expr.Mul -> x.factors.forEach(::take)
                x is Expr.Num -> out.coef *= x.value
                x is Expr.Pow && x.exp is Expr.Num -> add(out, x.base, (x.exp as Expr.Num).value, v)
                isExp(x) -> {
                    // e^(k·u) with an integer k ≥ 2 is (e^u)^k, so that e^x is a common factor of e^x and e^(2x).
                    val ex = (x as Expr.Pow).exp
                    val k = ((ex as? Expr.Mul)?.factors?.firstOrNull() as? Expr.Num)?.value
                    if (k != null && k.isInteger && k.signum > 0) {
                        add(out, Expr.Pow(Expr.E, Simplifier.mul(ex, Expr.Num(k.reciprocal()))), k, v)
                    } else {
                        add(out, x, Rational.ONE, v)
                    }
                }
                else -> add(out, x, Rational.ONE, v)
            }
        }
        factors.forEach(::take)
        return out
    }

    private fun add(out: Factors, base: Expr, k: Rational, v: String) {
        var b = base
        if (!b.contains(v)) {
            if (b is Expr.Num) {
                out.coef *= (Simplifier.numberPower(b.value, k) as? Expr.Num)?.value ?: run {
                    out.powers.merge(b, k, Rational::plus)
                    return
                }
                return
            }
        }
        if (b is Expr.Add && k.isInteger) {
            val p = UPoly.from(b, v)
            if (p != null && p.degree >= 1) {
                val ints = p.primitiveIntegers()
                val sign = if (ints.last().signum() < 0) -1L else 1L
                val prim = UPoly.of(ints.map { Rational.of(it) * Rational.of(sign) })
                out.coef *= (p.leading / prim.leading).pow(k.toIntOrNull() ?: 1)
                b = prim.toExpr(v)
            }
        }
        out.powers.merge(b, k, Rational::plus)
    }
}
