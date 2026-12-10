package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.calculus.CalcText.msg
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier

/**
 * Derivative with the textbook rules as steps (E03 step 6): sum, constant multiple, power, product, quotient,
 * composite functions (u^n, √u, 1/u, e^u, a^u, ln u, ln|u|, sin u, cos u, tan u).
 *
 * The function is decomposed as the student wrote it (a quotient stays a quotient), after a light normalisation
 * that only folds numbers and flattens sums and products. Every rule application is a
 * `Recompute("derivative")` step checked by [StepVerifier]; the last step rewrites the rule's result into the form
 * the book writes ([BookForm]).
 */
object DerivativeSteps {
    fun of(f: Expr, v: String = "x"): Outcome<Expr> {
        CalculusCheckers.ensure()
        if (f.variables().any { it != v }) return CalcText.unsupported("other_variables")
        return try {
            val b = Builder(v)
            val e = Normal.of(f, v)
            val raw = b.top(e)
            val final = BookForm.derivative(raw, v, b.topRule)
            if (ExprPrinter.unicode(final) != ExprPrinter.unicode(raw)) {
                b.steps += CalcText.step("derivative.simplify", raw, final, msg(simplifyKey(b.topRule), "d" to final))
            }
            StepVerifier.guard(Outcome.Solved(final, b.steps, "derivative.rules"))
        } catch (u: CalcUnsupported) {
            CalcText.unsupported(u.key, u.detail)
        } catch (e: ArithmeticException) {
            CalcText.unsupported("derivative_undefined", e.message ?: "")
        } catch (e: NotDifferentiableException) {
            CalcText.unsupported("derivative_function", e.message ?: "")
        }
    }

    private fun simplifyKey(rule: String) = when (rule) {
        Builder.QUOTIENT, Builder.RECIPROCAL -> "derivative.simplify_fraction"
        Builder.PRODUCT -> "derivative.simplify_factor"
        else -> "derivative.simplify"
    }

    /** Application of one rule: id, raw result and explanation; children's steps are already emitted. */
    private class Applied(val rule: String, val after: Expr, val explanation: com.ahmadmol.enmath.core.math.i18n.Message)

    private class Builder(val v: String) {
        val steps = ArrayList<Step>()
        var topRule = ""
        private var count = 0

        fun top(e: Expr): Expr {
            val a = apply(e)
            topRule = a.rule
            emit(e, a)
            return a.after
        }

        private fun emit(e: Expr, a: Applied) {
            if (++count > MAX_STEPS) throw CalcUnsupported("too_long")
            steps += CalcText.step("derivative.${a.rule}", e, a.after, a.explanation, Transform.Recompute("derivative"))
        }

        /** Canonical derivative of [e]; emits the steps of [e] unless its derivative is read from the table. */
        fun d(e: Expr): Expr {
            if (!e.contains(v)) return Expr.ZERO
            if (isBasic(e)) return Derivative.of(e, v)
            val a = apply(e)
            emit(e, a)
            return Simplifier.simplify(a.after)
        }

        private fun isAtom(e: Expr): Boolean = when (e) {
            is Expr.Var -> true
            is Expr.Pow -> e.base == Expr.Var(v) && e.exp is Expr.Num || e.base == Expr.E && e.exp == Expr.Var(v)
            is Expr.Fn -> e.fn in TABLE && e.arg == Expr.Var(v)
            else -> false
        }

        /** Read directly from the table of derivatives: c·x^n, c·√x, c·e^x, c·ln x, c·sin x, linear functions. */
        fun isBasic(e: Expr): Boolean {
            if (!e.contains(v)) return true
            if (isAtom(e)) return true
            if (e is Expr.Mul) {
                val varying = e.factors.filter { it.contains(v) }
                return varying.size == 1 && isAtom(varying[0])
            }
            val p = UPoly.from(e, v)
            return p != null && p.degree <= 1
        }

        fun apply(e: Expr): Applied {
            if (!e.contains(v)) return Applied(CONSTANT, Expr.ZERO, msg("derivative.constant", "f" to e))
            if (isBasic(e)) return Applied(TABLE_RULE, Derivative.of(e, v), msg("derivative.table", "f" to e, "d" to Derivative.of(e, v)))
            return when (e) {
                is Expr.Add -> sum(e)
                is Expr.Mul -> product(e)
                is Expr.Pow -> power(e)
                is Expr.Fn -> function(e)
                else -> throw CalcUnsupported("derivative_function", e.toString())
            }
        }

        private fun sum(e: Expr.Add): Applied {
            val p = UPoly.from(e, v)
            if (p != null) {
                val d = p.derivative().toExpr(v)
                return Applied(POLYNOMIAL, d, msg("derivative.polynomial", "f" to e, "d" to d))
            }
            val parts = e.terms.map { d(it) }
            val after = Shown.add(parts)
            return Applied(SUM, after, msg("derivative.sum", "f" to e, "d" to after))
        }

        private fun product(e: Expr.Mul): Applied {
            var c: Expr = Expr.ONE
            val top = ArrayList<Expr>()
            val bottom = ArrayList<Expr>()
            for (f in e.factors) {
                when {
                    !f.contains(v) -> c = Shown.mul(c, f)
                    f is Expr.Pow && (f.exp as? Expr.Num)?.value?.signum == -1 ->
                        bottom +=
                            Simplifier.pow(f.base, Expr.Num(-(f.exp as Expr.Num).value))
                    else -> top += f
                }
            }
            if (bottom.isNotEmpty() && top.isNotEmpty()) {
                val u = Shown.mul(listOf(c) + top)
                val w = Shown.mul(bottom)
                val du = d(u)
                val dw = d(w)
                val after = Shown.div(Shown.sub(Shown.mul(du, w), Shown.mul(u, dw)), Shown.pow(w, 2))
                return Applied(QUOTIENT, after, msg("derivative.quotient", "u" to u, "w" to w, "du" to du, "dw" to dw))
            }
            if (bottom.isNotEmpty()) {
                // k / w
                val w = Shown.mul(bottom)
                val dw = d(w)
                val after = Shown.div(Shown.neg(Shown.mul(c, dw)), Shown.pow(w, 2))
                return Applied(RECIPROCAL, after, msg("derivative.reciprocal", "k" to c, "w" to w, "dw" to dw))
            }
            if (top.size == 1) {
                // c·g: the rule of g with the constant carried along.
                val inner = apply(top[0])
                val after = Shown.mul(c, inner.after)
                return Applied(inner.rule, after, inner.explanation)
            }
            val u = Shown.mul(c, top[0])
            val w = Shown.mul(top.drop(1))
            val du = d(u)
            val dw = d(w)
            val after = Shown.add(Shown.mul(du, w), Shown.mul(u, dw))
            return Applied(PRODUCT, after, msg("derivative.product", "u" to u, "w" to w, "du" to du, "dw" to dw))
        }

        private fun power(e: Expr.Pow): Applied {
            val b = e.base
            val n = e.exp
            if (n is Expr.Num && b.contains(v)) {
                val u = b
                val du = d(u)
                val q = n.value
                return when {
                    q == Rational.HALF -> {
                        val after = Shown.div(du, Shown.mul(Expr.TWO, e))
                        Applied(SQRT, after, msg("derivative.sqrt", "u" to u, "du" to du))
                    }
                    q == Rational.MINUS_ONE -> {
                        val after = Shown.div(Shown.neg(du), Shown.pow(u, 2))
                        Applied(RECIPROCAL, after, msg("derivative.reciprocal", "k" to Expr.ONE, "w" to u, "dw" to du))
                    }
                    else -> {
                        val after = Shown.mul(n, Simplifier.pow(u, Expr.Num(q - Rational.ONE)), du)
                        Applied(POWER_CHAIN, after, msg("derivative.power_chain", "u" to u, "n" to n, "du" to du))
                    }
                }
            }
            if (b == Expr.E) {
                val du = d(n)
                return Applied(EXP, Shown.mul(du, e), msg("derivative.exp", "u" to n, "du" to du))
            }
            if (!b.contains(v)) {
                val du = d(n)
                val lnA = Simplifier.apply(Func.LN, listOf(b))
                return Applied(EXP_BASE, Shown.mul(du, lnA, e), msg("derivative.exp_base", "a" to b, "u" to n, "du" to du))
            }
            throw CalcUnsupported("derivative_variable_exponent", e.toString())
        }

        private fun function(e: Expr.Fn): Applied {
            val u = e.arg
            if (e.fn == Func.LN && u is Expr.Fn && u.fn == Func.ABS) {
                val w = u.arg
                val dw = d(w)
                return Applied(LN, Shown.div(dw, w), msg("derivative.ln_abs", "u" to w, "du" to dw))
            }
            if (e.fn !in TABLE) throw CalcUnsupported("derivative_function", e.fn.id)
            val du = d(u)
            return when (e.fn) {
                Func.SIN -> Applied(SIN, Shown.mul(du, Expr.Fn(Func.COS, listOf(u))), msg("derivative.sin", "u" to u, "du" to du))
                Func.COS -> Applied(
                    COS,
                    Shown.neg(Shown.mul(du, Expr.Fn(Func.SIN, listOf(u)))),
                    msg("derivative.cos", "u" to u, "du" to du)
                )
                Func.TAN -> {
                    val sec2 = Shown.add(Expr.ONE, Expr.Pow(Expr.Fn(Func.TAN, listOf(u)), Expr.TWO))
                    Applied(TAN, Shown.mul(du, sec2), msg("derivative.tan", "u" to u, "du" to du))
                }
                else -> Applied(LN, Shown.div(du, u), msg("derivative.ln", "u" to u, "du" to du))
            }
        }

        companion object {
            const val MAX_STEPS = 40
            const val CONSTANT = "constant"
            const val TABLE_RULE = "table"
            const val POLYNOMIAL = "polynomial"
            const val SUM = "sum"
            const val PRODUCT = "product"
            const val QUOTIENT = "quotient"
            const val RECIPROCAL = "reciprocal"
            const val POWER_CHAIN = "power_chain"
            const val SQRT = "sqrt"
            const val EXP = "exp"
            const val EXP_BASE = "exp_base"
            const val LN = "ln"
            const val SIN = "sin"
            const val COS = "cos"
            const val TAN = "tan"
            val TABLE = setOf(Func.SIN, Func.COS, Func.TAN, Func.LN)
        }
    }
}

/**
 * Light normalisation of a raw expression before a rule is chosen: numbers are folded, nested sums and products are
 * flattened, `(u^m)^n` with integer n becomes `u^(mn)`, and polynomial sums are put in canonical order. Quotients,
 * products of sums and powers of sums are kept as written.
 */
internal object Normal {
    fun of(e: Expr, v: String): Expr = when (e) {
        is Expr.Num, is Expr.Var, is Expr.Const -> e
        else -> if (!e.contains(v)) Simplifier.simplify(e) else structured(e, v)
    }

    private fun structured(e: Expr, v: String): Expr = when (e) {
        is Expr.Add -> {
            val terms = ArrayList<Expr>()
            fun take(t: Expr) {
                if (t is Expr.Add) t.terms.forEach(::take) else terms += of(t, v)
            }
            e.terms.forEach(::take)
            val sum = Shown.add(terms)
            if (UPoly.from(sum, v) != null &&
                terms.all { it !is Expr.Mul || it.factors.none { f -> f is Expr.Add || f is Expr.Pow && f.base is Expr.Add } }
            ) {
                Simplifier.simplify(sum)
            } else {
                foldConstants(sum)
            }
        }
        is Expr.Mul -> {
            val factors = ArrayList<Expr>()
            fun take(f: Expr) {
                if (f is Expr.Mul) f.factors.forEach(::take) else factors += of(f, v)
            }
            e.factors.forEach(::take)
            var c: Expr = Expr.ONE
            val rest = ArrayList<Expr>()
            for (f in factors) if (f.contains(v)) rest += f else c = Simplifier.mul(c, f)
            // A monomial c·x^n is read as one term.
            val merged = if (rest.all { it == Expr.Var(v) || it is Expr.Pow && it.base == Expr.Var(v) && it.exp is Expr.Num }) {
                listOf(Simplifier.mul(rest))
            } else {
                rest
            }
            Shown.mul(listOf(c) + merged)
        }
        is Expr.Pow -> {
            val b = of(e.base, v)
            val x = of(e.exp, v)
            when {
                x is Expr.Num && (b is Expr.Num || b is Expr.Pow && b.exp is Expr.Num && x.value.isInteger) -> Simplifier.pow(b, x)
                x is Expr.Num && b is Expr.Pow && b.exp is Expr.Num && Simplifier.isNonNegative(b.base) -> Simplifier.pow(b, x)
                else -> Expr.Pow(b, x)
            }
        }
        is Expr.Fn -> when (e.fn) {
            Func.EXP -> Expr.Pow(Expr.E, of(e.arg, v))
            else -> Expr.Fn(e.fn, e.args.map { of(it, v) })
        }
        else -> e
    }

    private fun foldConstants(sum: Expr): Expr {
        if (sum !is Expr.Add) return sum
        val constants = sum.terms.filter { it is Expr.Num }
        if (constants.size < 2) return sum
        val c = Simplifier.add(constants)
        return Shown.add(sum.terms.filter { it !is Expr.Num } + c)
    }
}
