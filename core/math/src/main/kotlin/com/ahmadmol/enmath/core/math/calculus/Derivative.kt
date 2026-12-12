package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.expr.Simplifier.add
import com.ahmadmol.enmath.core.math.expr.Simplifier.div
import com.ahmadmol.enmath.core.math.expr.Simplifier.mul
import com.ahmadmol.enmath.core.math.expr.Simplifier.neg
import com.ahmadmol.enmath.core.math.expr.Simplifier.pow

/** The expression contains a function whose derivative is not in the curriculum (factorial, C(n, k)). */
class NotDifferentiableException(message: String) : IllegalArgumentException(message)

/**
 * Derivative by the textbook rules, returning the canonical form. No steps here; the step-by-step version lives in
 * the calculus steps (E03 step 6) and is checked by [com.ahmadmol.enmath.core.math.verify.StepVerifier].
 * (tan x)' is written 1 + tan²x, as in the Syrian Baccalaureate book.
 */
object Derivative {
    fun of(e: Expr, v: String): Expr = d(Simplifier.simplify(e), v)

    private fun d(e: Expr, v: String): Expr {
        if (!e.contains(v)) return Expr.ZERO
        return when (e) {
            is Expr.Var -> Expr.ONE
            is Expr.Num, is Expr.Const -> Expr.ZERO
            is Expr.Add -> add(e.terms.map { d(it, v) })
            is Expr.Mul -> add(
                e.factors.indices.map { i ->
                    mul(e.factors.mapIndexed { j, f -> if (i == j) d(f, v) else f })
                }
            )
            is Expr.Pow -> power(e, v)
            is Expr.Fn -> function(e, v)
        }
    }

    private fun power(e: Expr.Pow, v: String): Expr {
        val b = e.base
        val n = e.exp
        return when {
            !n.contains(v) -> mul(n, pow(b, add(n, Expr.MINUS_ONE)), d(b, v))
            b == Expr.E -> mul(e, d(n, v))
            !b.contains(v) -> mul(e, Simplifier.apply(Func.LN, listOf(b)), d(n, v))
            // u^w = e^(w ln u)
            else -> mul(e, add(mul(d(n, v), Simplifier.apply(Func.LN, listOf(b))), mul(n, d(b, v), pow(b, Expr.MINUS_ONE))))
        }
    }

    private fun function(e: Expr.Fn, v: String): Expr {
        val u = e.arg
        val du = d(u, v)
        val one = Expr.ONE
        val outer: Expr = when (e.fn) {
            Func.SIN -> Simplifier.apply(Func.COS, listOf(u))
            Func.COS -> neg(Simplifier.apply(Func.SIN, listOf(u)))
            Func.TAN -> add(one, pow(Simplifier.apply(Func.TAN, listOf(u)), Expr.TWO))
            Func.COT -> neg(add(one, pow(Simplifier.apply(Func.COT, listOf(u)), Expr.TWO)))
            Func.LN -> pow(u, Expr.MINUS_ONE)
            Func.LOG -> div(one, mul(u, Simplifier.apply(Func.LN, listOf(Expr.num(10)))))
            Func.EXP -> pow(Expr.E, u)
            Func.ABS -> div(u, Simplifier.apply(Func.ABS, listOf(u)))
            Func.ASIN -> pow(add(one, neg(pow(u, Expr.TWO))), Expr.num(-1, 2))
            Func.ACOS -> neg(pow(add(one, neg(pow(u, Expr.TWO))), Expr.num(-1, 2)))
            Func.ATAN -> pow(add(one, pow(u, Expr.TWO)), Expr.MINUS_ONE)
            Func.FACT, Func.NCR, Func.NPR, Func.LOG_BASE -> throw NotDifferentiableException(e.fn.id)
        }
        return mul(outer, du)
    }
}
