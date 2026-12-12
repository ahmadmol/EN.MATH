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

    /**
     * [unicode] with every sum in the order of the tree, not the textbook order: a step that writes the terms as the
     * book does (`(3 − (2x − 1))(3 + (2x − 1))`, `(4 − 2x)(2 + 2x)`, Grade 9 p. 50) keeps that order.
     */
    fun unicodeAsWritten(e: Expr): String = P(Style.UNICODE, asWritten = true).expr(e)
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
     * A positive number and the opposite of one term are written number first (`3 − x`, `25 − x²`, `5 − y`, not
     * `−x + 3`), whatever their order in the tree.
     */
    fun displayOrder(terms: List<Expr>): List<Expr> {
        val number = terms.firstOrNull { it is Num } as Num?
        val numberFirst = number != null &&
            terms.all { it.isConstant() } &&
            (number.value.signum > 0 || terms.all { it is Num || isRadical(it) })
        val sorted = terms.withIndex().sortedWith(
            compareByDescending<IndexedValue<Expr>> { displayDegree(it.value) }
                .thenBy { if ((it.value is Num) != numberFirst) 1 else 0 }
                .thenBy { it.index }
        ).map { it.value }
        if (terms.size == 2) {
            val n = terms.indexOfFirst { it is Num && it.value.signum > 0 }
            val other = terms.getOrNull(1 - n)
            if (n >= 0 && other is Mul && other.factors.size == 2 && other.factors[0] == Expr.MINUS_ONE && !other.isConstant()) {
                return listOf(terms[n], other)
            }
        }
        return sorted
    }

    /** Functions written with a name and brackets: `ln(x)`, `sin(2x)` (not `|x|`, `n!`, `e^x`). */
    internal fun isCall(e: Expr): Boolean = e is Fn && e.fn != Func.ABS && e.fn != Func.FACT && e.fn != Func.EXP && e.fn != Func.LOG_BASE

    /** `e^u`, which starts clearly after a bracket: `cos(x)e^(sin(x))`. */
    internal fun isPowerOfE(e: Expr): Boolean = e is Pow && e.base == Expr.E || e is Fn && e.fn == Func.EXP

    /** The variable a written factor ends with (`x`, `x²`, `2x`), to keep `x·x` from running together as `xx`. */
    internal fun endVariable(e: Expr): String? = when (e) {
        is Mul -> e.factors.lastOrNull()?.let(::endVariable)
        else -> plainVariable(e)
    }

    /** The variable a written factor starts with (`x`, `x²`, `x ln(x)`). */
    internal fun startVariable(e: Expr): String? = when (e) {
        is Mul -> e.factors.firstOrNull()?.let(::startVariable)
        else -> plainVariable(e)
    }

    private fun plainVariable(e: Expr): String? = when (e) {
        is Var -> e.name
        is Pow -> if (e.base is Var && (e.exp as? Num)?.value?.let { it.isInteger && it.signum > 0 } == true) (e.base as Var).name else null
        else -> null
    }

    private class P(val s: Style, val asWritten: Boolean = false) {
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
            (if (asWritten) e.terms else displayOrder(e.terms)).forEachIndexed { i, t ->
                val negative = isNegativeTerm(t)
                val body = term(if (negative) positivePart(t) else t)
                if (i == 0) {
                    sb.append(if (negative) minus + body else body)
                } else {
                    sb.append(if (negative) " $minus " else " + ").append(body)
                }
            }
            return sb.toString()
        }

        /**
         * −t without rewriting the rest of the term: `−1 · (x − 2)/6` prints `(x − 2)/6` after the minus, as written,
         * not `x/6 − 1/3` (review round 2, mn-01). Only the leading number changes sign.
         */
        fun positivePart(t: Expr): Expr {
            if (t !is Mul) return Simplifier.neg(t)
            val c = (t.factors.first() as Num).value
            val rest = t.factors.drop(1)
            return when {
                rest.isEmpty() -> Num(-c)
                -c != Rational.ONE -> Mul(listOf(Num(-c)) + rest)
                rest.size == 1 -> rest[0]
                else -> Mul(rest)
            }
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
            val numFactors = ArrayList<Expr>()
            if (!coef.num.isOne() || top.isEmpty()) {
                numParts += coef.num.toString()
                numFactors += Num(Rational.of(coef.num))
            }
            top.forEach {
                numParts += factor(it, top.size + numParts.size > 1)
                numFactors += it
            }
            val numerator = joinFactors(numParts, numFactors)
            val denParts = ArrayList<String>()
            val denFactors = ArrayList<Expr>()
            if (!coef.den.isOne()) {
                denParts += coef.den.toString()
                denFactors += Num(Rational.of(coef.den))
            }
            bottom.forEach {
                denParts += factor(it, true)
                denFactors += it
            }
            if (denParts.isEmpty()) return sign + numerator
            val denominator = joinFactors(denParts, denFactors)
            // A single denominator that is itself a product (x/(x(a + 1)), from an unsimplified tree) needs brackets too.
            // x√x printed for x^(3/2) is a product too: 1/((x² + 1)√(x² + 1)).
            val needsParens = denParts.size > 1 || bottom.any { it is Mul || halfPower(it) }
            val numText = if (s == Style.SYMPY || numParts.size > 1 && s != Style.UNICODE) "($numerator)" else numerator
            return sign + numText + "/" + if (needsParens) "($denominator)" else denominator
        }

        private fun java.math.BigInteger.isOne() = this == java.math.BigInteger.ONE

        private fun halfPower(e: Expr): Boolean = s == Style.UNICODE &&
            e is Pow &&
            (e.exp as? Num)?.value?.let { it.den == java.math.BigInteger.TWO && it.num > java.math.BigInteger.ONE } == true

        /**
         * Factors as a student reads them: `3x`, `2x(x + 1)`, `x ln(x)`, `3 sin(3x)`, with a visible `·` where
         * juxtaposition would mislead: `0·x`, `x·x`, `sin(3x)·x`, `e^x·x`.
         */
        fun joinFactors(parts: List<String>, factors: List<Expr>): String {
            if (s != Style.UNICODE) return parts.joinToString(times)
            val sb = StringBuilder()
            parts.forEachIndexed { i, p ->
                if (i > 0) sb.append(separator(parts[i - 1], factors[i - 1], p, factors[i]))
                sb.append(p)
            }
            return sb.toString()
        }

        private fun separator(prev: String, pf: Expr, p: String, f: Expr): String {
            val edge = endVariable(pf)
            return when {
                pf is Num && pf.value.isZero -> times
                edge != null && edge == startVariable(f) -> times
                pf is Pow && prev.contains('^') -> times
                isCall(pf) && !isCall(f) && !isPowerOfE(f) -> times
                isCall(f) -> " "
                implicit(prev, p) -> ""
                else -> times
            }
        }

        private fun implicit(prev: String, p: String): Boolean =
            p.first().let { it.isLetter() || it == '√' || it == '∛' || it == '(' || it == 'π' || it == '|' } &&
                !(prev.last().isLetter() && p.first().isLetter() && p.length > 1 && p.first() != 'π' && !p.startsWith("e^")) &&
                !p.first().isDigit()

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
            if (s == Style.UNICODE && ex is Num && ex.value.den == java.math.BigInteger.TWO && ex.value.signum > 0) {
                // x^(3/2) = x√x, (x + 1)^(5/2) = (x + 1)²√(x + 1): the book writes roots, not fractional
                // exponents (review round 2, mn-08).
                val k = Rational.of(ex.value.num.subtract(java.math.BigInteger.ONE).shiftRight(1))
                val whole = if (k.isOne) {
                    if (atomic(e.base)) term(e.base) else "(" + expr(e.base) + ")"
                } else {
                    power(Pow(e.base, Num(k)))
                }
                return whole + power(Pow(e.base, Num(Rational.HALF)))
            }
            if (s == Style.UNICODE && isCall(e.base) && ex is Num && ex.value.isInteger && ex.value.signum > 0) {
                // (ln x)², not ln(x)² (which reads as ln(x²))
                return "(" + callWithoutBrackets(e.base as Fn) + ")" + superscript(ex.value.num.toString())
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

        /** `ln x`, `sin x` for a one-letter or whole-number argument, as the books write it; otherwise `ln(x + 1)`. */
        fun callWithoutBrackets(f: Fn): String {
            val a = f.args.singleOrNull()
            val plain = a is Var || a is Const || a is Num && a.value.isInteger && a.value.signum >= 0
            return if (plain && f.fn != Func.NCR && f.fn != Func.NPR) f.fn.id + " " + term(a!!) else function(f)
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
                Func.LN -> when {
                    s == Style.SYMPY -> "log(${a[0]})"
                    // ln|x|, as the books write it, not ln(|x|) (review round 2, mn-10).
                    s == Style.UNICODE && (e.args[0] as? Fn)?.fn == Func.ABS -> "ln${a[0]}"
                    else -> "ln(${a[0]})"
                }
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
