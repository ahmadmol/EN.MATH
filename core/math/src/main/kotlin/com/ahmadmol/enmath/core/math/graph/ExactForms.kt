package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToLong
import kotlin.math.sqrt

/** Exact forms for numbers found numerically, and short forms for exact values. */
internal object ExactForms {
    /**
     * Curriculum numbers close to [x]: p/q (q ≤ 12), ±√(p/q), kπ/12, ln n and e^(k/2). The caller keeps a candidate
     * only after it has checked it exactly (60-digit zero test), so a wrong guess is never shown.
     */
    fun candidates(x: Double): List<Expr> {
        if (x.isNaN() || x.isInfinite() || abs(x) > 1e6) return emptyList()
        val tol = 1e-8 * maxOf(1.0, abs(x))
        val out = LinkedHashSet<Expr>()
        fun near(value: Double) = abs(value - x) <= tol
        for (q in 1L..12L) {
            val p = (x * q).roundToLong()
            if (near(p.toDouble() / q)) out += Expr.Num(Rational.of(p, q))
        }
        val sq = x * x
        for (q in 1L..12L) {
            val p = (sq * q).roundToLong()
            if (p > 0 && near(sqrt(p.toDouble() / q) * (if (x < 0) -1 else 1))) {
                val r = Simplifier.pow(Expr.Num(Rational.of(p, q)), Expr.HALF)
                out += if (x < 0) Simplifier.neg(r) else r
            }
        }
        val k = (x * 12 / PI).roundToLong()
        if (k != 0L && near(k * PI / 12)) out += Simplifier.mul(Expr.Num(Rational.of(k, 12)), Expr.PI)
        for (n in 2..20) {
            if (near(ln(n.toDouble()))) out += Simplifier.apply(Func.LN, listOf(Expr.num(n)))
            if (near(-ln(n.toDouble()))) out += Simplifier.neg(Simplifier.apply(Func.LN, listOf(Expr.num(n))))
        }
        for (h in -6L..6L) {
            if (h != 0L && near(exp(h / 2.0))) out += Simplifier.pow(Expr.E, Expr.Num(Rational.of(h, 2)))
        }
        return out.toList()
    }

    /** The shortest of e, its expansion and its form with a rational denominator (a/(p + q√n) → conjugate). */
    fun tidy(raw: Expr): Expr {
        val e = runCatching { expOfLn(raw) }.getOrDefault(raw)
        val forms = arrayListOf(e)
        runCatching { Algebra.expand(e) }.getOrNull()?.let { forms += it }
        runCatching {
            val f = Algebra.together(e)
            val num = Algebra.expand(f.numerator)
            val den = Algebra.expand(f.denominator)
            val conj = conjugate(den)
            if (conj == null) {
                forms += Algebra.expand(Simplifier.div(num, den))
            } else {
                val d = Algebra.expand(Simplifier.mul(den, conj))
                if (!d.containsIrrational()) forms += Algebra.expand(Simplifier.div(Algebra.expand(Simplifier.mul(num, conj)), d))
            }
        }
        val value = Evaluator.evalOrNull(e) ?: return e
        return forms.filter { f ->
            Evaluator.evalOrNull(f)?.let {
                it.subtract(value).abs().toDouble() <=
                    1e-25 * maxOf(1.0, value.abs().toDouble())
            } ==
                true
        }
            .minByOrNull { ExprPrinter.unicode(it).length } ?: e
    }

    /** e^(c·ln n) → n^c for rational c and n: e^(−2 ln 2) = 1/4. */
    fun expOfLn(e: Expr): Expr = when (e) {
        is Expr.Add -> Simplifier.add(e.terms.map(::expOfLn))
        is Expr.Mul -> Simplifier.mul(e.factors.map(::expOfLn))
        is Expr.Pow -> {
            val ex = expOfLn(e.exp)
            val parts = (ex as? Expr.Mul)?.factors ?: listOf(ex)
            val ln = parts.singleOrNull { it is Expr.Fn && it.fn == Func.LN && it.args[0] is Expr.Num } as Expr.Fn?
            val rest = parts.filter { it !== ln }
            if (e.base == Expr.E && ln != null && rest.all { it is Expr.Num }) {
                Simplifier.pow(ln.args[0], Simplifier.mul(rest.ifEmpty { listOf(Expr.ONE) }))
            } else {
                Simplifier.pow(expOfLn(e.base), ex)
            }
        }
        else -> e
    }

    private fun Expr.containsIrrational(): Boolean = when (this) {
        is Expr.Num -> false
        is Expr.Add -> terms.any { it.containsIrrational() }
        is Expr.Mul -> factors.any { it.containsIrrational() }
        else -> true
    }

    /** p − q√n for p + q√n (two terms, one rational); null otherwise. */
    private fun conjugate(den: Expr): Expr? {
        val t = (den as? Expr.Add)?.terms ?: return null
        if (t.size != 2) return null
        val (a, b) = if (t[0] is Expr.Num) {
            t[0] to t[1]
        } else if (t[1] is Expr.Num) {
            t[1] to t[0]
        } else {
            return null
        }
        return Simplifier.sub(a, b)
    }
}
