package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.calculus.BookForm
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import kotlin.math.abs

/**
 * f′ of a study as the book writes it, and what its sign depends on (display only).
 * - a polynomial f′ is factored when it has a rational root: `3(x + 1)(x − 1)`;
 * - otherwise one fraction with a factored numerator and the common factor e^u in front:
 *   `(x² − 4x + 1)/(x − 2)²`, `(1 − x)e^(−x)` ([BookForm.combine]).
 * The shown form is used only when it agrees with the derivative at sample points; otherwise the canonical form is
 * shown (R-PRD-03: nothing unverified reaches the student).
 */
internal object StudyDerivative {
    private val POINTS = doubleArrayOf(-3.7, -2.15, -1.3, -0.45, 0.6, 1.35, 1.9, 2.45, 3.3, 4.6, 7.2)

    fun bookForm(d: Expr, v: String): Expr {
        val s = try {
            Simplifier.simplify(d)
        } catch (_: ArithmeticException) {
            return d
        }
        val shown = try {
            UPoly.from(s, v)?.let { factored(it, v) } ?: BookForm.combine(s, v)
        } catch (_: RuntimeException) {
            s
        }
        return if (shown != s && sameValue(shown, d, v)) shown else s
    }

    private fun factored(p: UPoly, v: String): Expr {
        if (p.degree < 2) return p.toExpr(v)
        val fz = p.factor()
        if (fz.linear.isEmpty()) return p.toExpr(v)
        var c = fz.constant
        val out = ArrayList<Expr>()
        for ((r, m) in fz.linear) {
            val base = Simplifier.add(Simplifier.mul(Expr.Num(Rational.of(r.den)), Expr.Var(v)), Expr.Num(Rational.of(-r.num)))
            c /= Rational.of(r.den).pow(m)
            out += if (m == 1) base else Expr.Pow(base, Expr.num(m))
        }
        if (fz.rest.degree > 0) {
            val prim = UPoly.of(fz.rest.primitiveIntegers().map { Rational.of(it) })
            c *= fz.rest.leading / prim.leading
            out += prim.toExpr(v)
        }
        val factors = if (c.isOne) out else listOf<Expr>(Expr.Num(c)) + out
        return if (factors.size == 1) factors[0] else Expr.Mul(factors)
    }

    private fun sameValue(a: Expr, b: Expr, v: String): Boolean = try {
        val fa = Evaluator.compile(a, v)
        val fb = Evaluator.compile(b, v)
        var agree = 0
        for (x in POINTS) {
            val ya = fa(x)
            val yb = fb(x)
            if (!ya.isFinite() || !yb.isFinite()) continue
            if (abs(ya - yb) > 1e-9 * maxOf(1.0, abs(yb))) return false
            agree++
        }
        agree >= 3
    } catch (_: RuntimeException) {
        false
    }

    /** f′ = [positive] × [carrier] with [positive] > 0 on the domain: the sign of f′ is the sign of [carrier]. */
    data class SignReason(val carrier: Expr, val positive: Expr)

    /**
     * Splits the shown f′ into factors that are positive on the domain (a positive number, e^u, an even power or a
     * square root in the denominator, a polynomial without real roots and with a positive leading coefficient) and
     * the rest. Null when nothing is positive or when the rest is a constant.
     */
    fun signReason(shown: Expr, v: String): SignReason? {
        var coef = Rational.ONE
        val positive = ArrayList<Expr>()
        val top = ArrayList<Expr>()
        val bottom = ArrayList<Expr>()
        for (f in if (shown is Expr.Mul) shown.factors else listOf(shown)) {
            val k = ((f as? Expr.Pow)?.exp as? Expr.Num)?.value
            when {
                f is Expr.Num -> coef *= f.value
                f is Expr.Pow && k != null && k.signum < 0 -> {
                    val b = if (k == Rational.MINUS_ONE) f.base else Expr.Pow(f.base, Expr.Num(-k))
                    if (positiveBelow(f.base, -k, v)) positive += b else bottom += b
                }
                positiveAbove(f, v) -> positive += f
                else -> top += f
            }
        }
        if (top.isEmpty() && bottom.isEmpty()) return null
        if (!coef.abs().isOne) positive.add(0, Expr.Num(coef.abs()))
        if (positive.isEmpty()) return null
        val rest = top + bottom.map { Expr.Pow(it, Expr.MINUS_ONE) }
        val body = if (rest.size == 1) rest[0] else Expr.Mul(rest)
        val carrier = if (coef.signum < 0) Expr.Mul(listOf(Expr.MINUS_ONE, body)) else body
        return SignReason(carrier, if (positive.size == 1) positive[0] else Expr.Mul(positive))
    }

    private fun positiveAbove(f: Expr, v: String): Boolean = when {
        f is Expr.Pow && f.base == Expr.E -> true
        f is Expr.Fn && f.fn == com.ahmadmol.enmath.core.math.ast.Func.EXP -> true
        f is Expr.Pow && f.exp is Expr.Num -> noRealRootPositive(f.base, v)
        else -> noRealRootPositive(f, v)
    }

    /** b^k in a denominator: never zero on the domain, so positive when k is even or a square root. */
    private fun positiveBelow(b: Expr, k: Rational, v: String): Boolean =
        k.isInteger && k.num.toInt() % 2 == 0 || k == Rational.HALF || positiveAbove(b, v) || positiveAbove(Expr.Pow(b, Expr.Num(k)), v)

    private fun noRealRootPositive(e: Expr, v: String): Boolean {
        val p = UPoly.from(e, v) ?: return false
        return p.degree >= 2 && p.realRootCount() == 0 && p.leading.signum > 0
    }
}
