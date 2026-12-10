package com.ahmadmol.enmath.core.math.expr

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Const
import com.ahmadmol.enmath.core.math.expr.Expr.Fn
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.expr.Expr.Var
import com.ahmadmol.enmath.core.math.number.Rational

/**
 * Linear text forms of an expression. Every form except [sympy] is read back by
 * [com.ahmadmol.enmath.core.math.parse.MathParser] to the same canonical value.
 * - [unicode]: textbook-like (`x² + 3x − 1`, `2√3`, `√2/2`), used in steps and messages;
 * - [ascii]: keyboard form (`x^2 + 3*x - 1`, `2*sqrt(3)`);
 * - [sympy]: for the external oracle.
 * Terms of a sum are shown by decreasing degree with the constant last, as in the textbooks.
 */
object ExprPrinter {
    enum class Style { UNICODE, ASCII, SYMPY }

    fun unicode(e: Expr): String = print(e, Style.UNICODE)
    fun ascii(e: Expr): String = print(e, Style.ASCII)
    fun sympy(e: Expr): String = print(e, Style.SYMPY)

    fun print(e: Expr, style: Style): String = P(style).expr(e)

    /** Degree used to order terms for display: polynomial degree, then everything else. */
    fun displayDegree(e: Expr): Double = when (e) {
        is Num -> 0.0
        is Const -> 0.0
        is Var -> 1.0
        is Pow -> {
            val ex = e.exp
            if (ex is Num && !e.base.isConstant()) {
                ex.value.toDouble() * displayDegree(e.base)
            } else if (e.base.isConstant()) {
                0.0
            } else {
                0.5
            }
        }
        is Mul -> e.factors.sumOf { displayDegree(it) }
        is Add -> e.terms.maxOf { displayDegree(it) }
        is Fn -> if (e.args.all { it.isConstant() }) 0.0 else 0.5
    }

    private fun Expr.isConstant(): Boolean = variables().isEmpty()

    private fun isRadical(e: Expr): Boolean = when (e) {
        is Pow -> e.base is Num && (e.exp as? Num)?.value?.isInteger == false
        is Mul -> e.factors.all { it is Num || isRadical(it) }
        else -> false
    }

    /**
     * Terms by decreasing degree, the number last (`x² − 3x + 2`). In a sum of constants a positive number, or a
     * number next to radicals, comes first, as textbooks write roots: `3 − √5`, `−1 − √5`, `1 + ln(2)`, `e² − 3`.
     */
    fun displayOrder(terms: List<Expr>): List<Expr> {
        val number = terms.firstOrNull { it is Num } as Num?
        val numberFirst = number != null &&
            terms.all { it.isConstant() } &&
            (number.value.signum > 0 || terms.all { it is Num || isRadical(it) })
        return terms.withIndex().sortedWith(
            compareByDescending<IndexedValue<Expr>> { displayDegree(it.value) }
                .thenBy { if ((it.value is Num) != numberFirst) 1 else 0 }
                .thenBy { it.index }
        ).map { it.value }
    }

    private class P(val s: Style) {
        val minus = if (s == Style.UNICODE) "−" else "-"
        val times = when (s) {
            Style.UNICODE -> "·"
            else -> "*"
        }

        fun expr(e: Expr): String = when (e) {
            is Add -> sum(e)
            else -> term(e)
        }

        fun sum(e: Add): String {
            val sb = StringBuilder()
            displayOrder(e.terms).forEachIndexed { i, t ->
                val negative = isNegativeTerm(t)
                val body = term(if (negative) Simplifier.neg(t) else t)
                if (i == 0) {
                    sb.append(if (negative) minus + body else body)
                } else {
                    sb.append(if (negative) " $minus " else " + ").append(body)
                }
            }
            return sb.toString()
        }

        fun isNegativeTerm(t: Expr): Boolean = when (t) {
            is Num -> t.value.signum < 0
            is Mul -> (t.factors.first() as? Num)?.value?.signum?.let { it < 0 } == true
            else -> false
        }

        /** A product or atom, without a leading sign unless it is negative. */
        fun term(e: Expr): String = when (e) {
            is Num -> number(e.value)
            is Var -> e.name
            is Const -> constant(e)
            is Pow -> power(e)
            is Fn -> function(e)
            is Mul -> product(e)
            is Add -> "(" + sum(e) + ")"
        }

        fun number(r: Rational): String {
            val text = if (r.isInteger) r.num.toString() else "${r.num}/${r.den}"
            val signed = if (r.signum < 0) minus + text.removePrefix("-") else text
            return if (s == Style.SYMPY && !r.isInteger) "($signed)" else signed
        }

        fun constant(c: Const) = when (s) {
            Style.UNICODE -> if (c.kind == Expr.ConstKind.PI) "π" else "e"
            Style.ASCII -> if (c.kind == Expr.ConstKind.PI) "pi" else "e"
            Style.SYMPY -> if (c.kind == Expr.ConstKind.PI) "pi" else "E"
        }

        fun product(e: Mul): String {
            var coef = Rational.ONE
            val top = ArrayList<Expr>()
            val bottom = ArrayList<Expr>()
            for (f in e.factors) {
                when {
                    f is Num -> coef *= f.value
                    f is Pow && (f.exp as? Num)?.value?.signum?.let { it < 0 } == true -> {
                        val ex = (f.exp as Num).value
                        bottom += if (ex == Rational.MINUS_ONE) f.base else Pow(f.base, Num(-ex))
                    }
                    else -> top += f
                }
            }
            val sign = if (coef.signum < 0) minus else ""
            coef = coef.abs()
            val numParts = ArrayList<String>()
            if (!coef.num.isOne() || top.isEmpty()) numParts += coef.num.toString()
            top.forEach { numParts += factor(it, top.size + numParts.size > 1) }
            val numerator = joinFactors(numParts, top)
            val denParts = ArrayList<String>()
            if (!coef.den.isOne()) denParts += coef.den.toString()
            bottom.forEach { denParts += factor(it, true) }
            if (denParts.isEmpty()) return sign + numerator
            val denominator = joinFactors(denParts, bottom)
            // A raw (unsimplified) tree can carry a whole product as one denominator factor: (x(x + 1))^-1.
            val productBelow = bottom.singleOrNull() is Mul
            val needsParens = denParts.size > 1 || productBelow || s == Style.SYMPY && bottom.isNotEmpty()
            val numText = if (s == Style.SYMPY || numParts.size > 1 && s != Style.UNICODE) "($numerator)" else numerator
            return sign + numText + "/" + if (needsParens) "($denominator)" else denominator
        }

        private fun java.math.BigInteger.isOne() = this == java.math.BigInteger.ONE

        fun joinFactors(parts: List<String>, factors: List<Expr>): String {
            if (s != Style.UNICODE) return parts.joinToString(times)
            val sb = StringBuilder()
            parts.forEachIndexed { i, p ->
                if (i > 0) {
                    val prev = parts[i - 1]
                    val implicit = p.first().let { it.isLetter() || it == '√' || it == '∛' || it == '(' || it == 'π' || it == '|' } &&
                        !(prev.last().isLetter() && p.first().isLetter() && p.length > 1 && p.first() != 'π' && !p.startsWith("e^")) &&
                        !p.first().isDigit()
                    if (!implicit) sb.append(times)
                }
                sb.append(p)
            }
            return sb.toString()
        }

        /** A factor inside a product: sums get brackets. */
        fun factor(f: Expr, inProduct: Boolean): String = when (f) {
            is Add -> "(" + sum(f) + ")"
            is Num -> if (f.value.signum < 0 || !f.value.isInteger) "(" + number(f.value) + ")" else number(f.value)
            else -> term(f)
        }

        fun atomic(e: Expr): Boolean = e is Var ||
            e is Const ||
            (e is Num && e.value.isInteger && e.value.signum >= 0) ||
            (e is Fn && e.fn != Func.FACT)

        fun power(e: Pow): String {
            val ex = e.exp
            if (ex is Num && s != Style.SYMPY) {
                val q = ex.value
                if (q.signum < 0) return product(Mul(listOf(Expr.ONE, e)))
                if (q.num == java.math.BigInteger.ONE && (q.den.toInt() == 2 || q.den.toInt() == 3)) {
                    val r = e.base
                    val inner = if (r is Var ||
                        r is Const ||
                        r is Num &&
                        r.value.isInteger &&
                        r.value.signum >= 0
                    ) {
                        term(r)
                    } else {
                        "(" + expr(r) + ")"
                    }
                    return when (s) {
                        Style.UNICODE -> (if (q.den.toInt() == 2) "√" else "∛") + inner
                        else -> (if (q.den.toInt() == 2) "sqrt(" else "cbrt(") + expr(r) + ")"
                    }
                }
            }
            val base = if (atomic(e.base)) term(e.base) else "(" + expr(e.base) + ")"
            val op = if (s == Style.SYMPY) "**" else "^"
            if (ex is Num &&
                ex.value.isInteger &&
                ex.value.signum > 0 &&
                s == Style.UNICODE
            ) {
                return base + superscript(ex.value.num.toString())
            }
            val exText = if (ex is Var ||
                ex is Const ||
                ex is Num &&
                ex.value.isInteger &&
                ex.value.signum > 0
            ) {
                term(ex)
            } else {
                "(" + expr(ex) + ")"
            }
            return base + op + exText
        }

        fun superscript(digits: String) = digits.map { SUPERSCRIPTS[it - '0'] }.joinToString("")

        fun function(e: Fn): String {
            val a = e.args.map(::expr)
            return when (e.fn) {
                Func.ABS -> if (s == Style.SYMPY) "Abs(${a[0]})" else "|${a[0]}|"
                Func.FACT -> if (s == Style.SYMPY) {
                    "factorial(${a[0]})"
                } else if (atomic(e.args[0])) {
                    "${a[0]}!"
                } else {
                    "(${a[0]})!"
                }
                Func.LN -> if (s == Style.SYMPY) "log(${a[0]})" else "ln(${a[0]})"
                Func.LOG -> if (s == Style.SYMPY) "log(${a[0]}, 10)" else "log(${a[0]})"
                Func.NCR -> if (s == Style.SYMPY) "binomial(${a[0]}, ${a[1]})" else "C(${a[0]}, ${a[1]})"
                Func.NPR -> if (s == Style.SYMPY) "ff(${a[0]}, ${a[1]})" else "P(${a[0]}, ${a[1]})"
                Func.LOG_BASE -> if (s == Style.SYMPY) "log(${a[1]}, ${a[0]})" else "ln(${a[1]})/ln(${a[0]})"
                Func.EXP -> if (s == Style.SYMPY) "exp(${a[0]})" else "e^(${a[0]})"
                else -> e.fn.id + "(" + a[0] + ")"
            }
        }
    }

    private val SUPERSCRIPTS = charArrayOf('⁰', '¹', '²', '³', '⁴', '⁵', '⁶', '⁷', '⁸', '⁹')
}
