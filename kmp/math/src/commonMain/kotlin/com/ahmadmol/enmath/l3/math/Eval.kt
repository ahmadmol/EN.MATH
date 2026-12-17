package com.ahmadmol.enmath.l3.math

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

/*
 * EM.evalLin without eval: the same textual rewrite as core.js (sqrt → Math.sqrt, pi → Math.PI, ^ → **, implicit
 * products), then the result is evaluated the way `Function('x', 'return (…)')(x)` would: a small JavaScript
 * expression evaluator (sloppy mode) over numbers, x, Math.sqrt, Math.PI, + − × ÷ **, comparisons, ++/--, `=` and
 * the comma operator. Whatever JS rejects (a SyntaxError, an unknown name such as `e`, `sin`, `inf`, `|x|`) gives NaN.
 */

internal fun jsRewrite(s: String): String = s
    .replace("sqrt", "Math.sqrt").replace("pi", "Math.PI").replace("^", "**")
    .replace(Regex("""(\d)(x|\()"""), "$1*$2")
    .replace(Regex("""\)(\(|x|\d)"""), ")*$1")
    .replace(Regex("""x(\d|\()"""), "x*$1")

private class JsErr : RuntimeException()

private class JsEval(val src: String, var x: Double) {
    private val globals = HashMap<String, Double>()
    private var i = 0
    private var tok = ""
    private var kind = ' ' // n number, i identifier, p punctuator, e end
    private var num = 0.0

    private fun err(): Nothing = throw JsErr()

    private fun isIdStart(c: Char) = c.isLetter() && c.code < 128 || c == '_' || c == '$'
    private fun isIdPart(c: Char) = isIdStart(c) || c in '0'..'9'

    private fun next() {
        while (i < src.length && src[i].isWhitespace()) i++
        if (i >= src.length) { kind = 'e'; tok = ""; return }
        val c = src[i]
        if (c in '0'..'9' || (c == '.' && i + 1 < src.length && src[i + 1] in '0'..'9')) {
            val st = i
            if (c == '0' && i + 1 < src.length && src[i + 1] in '0'..'9') {
                // legacy octal (sloppy mode) or a NonOctalDecimalIntegerLiteral
                i++
                while (i < src.length && src[i] in '0'..'9') i++
                val digits = src.substring(st, i)
                if (i < src.length && (src[i] == '.' || isIdPart(src[i]))) err()
                num = if (digits.all { it in '0'..'7' }) digits.fold(0.0) { a, ch -> a * 8 + (ch - '0') } else digits.toDouble()
                kind = 'n'; tok = digits; return
            }
            while (i < src.length && src[i] in '0'..'9') i++
            if (i < src.length && src[i] == '.') { i++; while (i < src.length && src[i] in '0'..'9') i++ }
            if (i < src.length && (src[i] == 'e' || src[i] == 'E')) {
                var j = i + 1
                if (j < src.length && (src[j] == '+' || src[j] == '-')) j++
                if (j < src.length && src[j] in '0'..'9') { i = j; while (i < src.length && src[i] in '0'..'9') i++ }
            }
            if (i < src.length && isIdPart(src[i])) err()
            tok = src.substring(st, i); num = tok.toDouble(); kind = 'n'; return
        }
        if (isIdStart(c)) {
            val st = i
            while (i < src.length && isIdPart(src[i])) i++
            tok = src.substring(st, i); kind = 'i'; return
        }
        for (p in PUNCT) if (src.startsWith(p, i)) { tok = p; i += p.length; kind = 'p'; return }
        err()
    }

    fun run(): Double {
        next()
        if (kind == 'e') err()
        val v = comma()
        if (kind != 'e') err()
        return v
    }

    private fun at(p: String) = kind == 'p' && tok == p

    private fun comma(): Double {
        var v = assign()
        while (at(",")) { next(); v = assign() }
        return v
    }

    /** an operand that may be assigned to (an identifier) */
    private var lastIdent: String? = null

    private fun assign(): Double {
        val v = bitOr()
        if (at("=")) {
            val id = lastIdent ?: err()
            next()
            val r = assign()
            if (id == "x") x = r else if (id != "Math") globals[id] = r else err()
            lastIdent = null
            return r
        }
        return v
    }

    private fun b(v: Boolean) = if (v) 1.0 else 0.0

    private fun int32(v: Double): Int = if (!v.isFinite()) 0 else (v.rem(4294967296.0)).toLong().toInt()

    /** `|` (from a |x| key next to a number) and `&`: ToInt32 bitwise, as JS */
    private fun bitOr(): Double {
        var v = bitAnd()
        while (at("|")) { next(); val r = bitAnd(); v = (int32(v) or int32(r)).toDouble(); lastIdent = null }
        return v
    }

    private fun bitAnd(): Double {
        var v = equality()
        while (at("&")) { next(); val r = equality(); v = (int32(v) and int32(r)).toDouble(); lastIdent = null }
        return v
    }

    private fun equality(): Double {
        var v = relational()
        while (kind == 'p' && tok in setOf("==", "!=", "===", "!==")) {
            val op = tok; next(); val r = relational()
            v = when (op) { "==", "===" -> b(v == r); else -> b(v != r) }
            lastIdent = null
        }
        return v
    }

    private fun relational(): Double {
        var v = additive()
        while (kind == 'p' && tok in setOf("<", ">", "<=", ">=")) {
            val op = tok; next(); val r = additive()
            v = when (op) { "<" -> b(v < r); ">" -> b(v > r); "<=" -> b(v <= r); else -> b(v >= r) }
            lastIdent = null
        }
        return v
    }

    private fun additive(): Double {
        var v = multiplicative()
        while (at("+") || at("-")) {
            val op = tok; next(); val r = multiplicative()
            v = if (op == "+") v + r else v - r
            lastIdent = null
        }
        return v
    }

    private fun multiplicative(): Double {
        var v = exponent()
        while (at("*") || at("/") || at("%")) {
            val op = tok; next(); val r = exponent()
            v = when (op) { "*" -> v * r; "/" -> v / r; else -> v.rem(r) }
            lastIdent = null
        }
        return v
    }

    /** ExponentiationExpression: UpdateExpression ** ExponentiationExpression (a unary operand is a SyntaxError) */
    private fun exponent(): Double {
        val unary = kind == 'p' && tok in setOf("-", "+", "!")
        val v = unary()
        if (at("**")) {
            if (unary) err()
            next()
            val r = exponent()
            lastIdent = null
            return jsPow(v, r)
        }
        return v
    }

    private fun unary(): Double {
        if (kind == 'p') when (tok) {
            "-" -> { next(); val v = unary(); lastIdent = null; return -v }
            "+" -> { next(); val v = unary(); lastIdent = null; return v }
            "!" -> { next(); val v = unary(); lastIdent = null; return b(v == 0.0 || v.isNaN()) }
            "++", "--" -> {
                val op = tok; next()
                if (kind != 'i') err()
                val id = tok; next()
                val nv = read(id) + if (op == "++") 1 else -1
                write(id, nv); lastIdent = null; return nv
            }
        }
        return postfix()
    }

    private fun postfix(): Double {
        val v = primary()
        if (at("++") || at("--")) {
            val id = lastIdent ?: err()
            write(id, v + if (tok == "++") 1 else -1)
            next(); lastIdent = null
            return v
        }
        return v
    }

    private fun read(id: String): Double = when (id) {
        "x" -> x
        else -> globals[id] ?: err()
    }

    private fun write(id: String, v: Double) { if (id == "x") x = v else if (id == "Math") err() else globals[id] = v }

    private fun primary(): Double {
        lastIdent = null
        when (kind) {
            'n' -> { val v = num; next(); return v }
            'p' -> if (tok == "(") {
                next(); val v = comma()
                if (!at(")")) err()
                next(); lastIdent = null; return v
            } else err()
            'i' -> {
                val id = tok; next()
                if (id == "Math") {
                    if (!at(".")) return Double.NaN
                    next()
                    if (kind != 'i') err()
                    val m = tok; next()
                    if (at("(")) {
                        next()
                        val args = ArrayList<Double>()
                        if (!at(")")) { args += assign(); while (at(",")) { next(); args += assign() } }
                        if (!at(")")) err()
                        next()
                        return when (m) { "sqrt" -> sqrt(args.firstOrNull() ?: Double.NaN); else -> err() }
                    }
                    return if (m == "PI") kotlin.math.PI else Double.NaN
                }
                // member access on anything else (e.g. x.y) is undefined → NaN in arithmetic
                val v = read(id)
                if (at(".")) { next(); if (kind != 'i') err(); next(); return Double.NaN }
                if (at("(")) err() // calling a number
                lastIdent = id
                return v
            }
            else -> err()
        }
    }

    companion object {
        val PUNCT = listOf("===", "!==", "**", "++", "--", "<=", ">=", "==", "!=", "+", "-", "*", "/", "%", "(", ")", ",", "<", ">", "=", "!", ".", "|", "&")
    }
}

/** Math.pow / ** semantics */
private fun jsPow(a: Double, b: Double): Double {
    if (b.isNaN()) return Double.NaN
    if (b == 0.0) return 1.0
    if ((a == 1.0 || a == -1.0) && b.isInfinite()) return Double.NaN
    return a.pow(b)
}

internal fun evalLinImpl(s: String, x: Double): Double =
    try { JsEval("(" + jsRewrite(s) + ")", x).run() } catch (e: JsErr) { Double.NaN } catch (e: RuntimeException) { Double.NaN }

internal fun equivImpl(a: String, b: String, xs: List<Double>): Boolean = xs.all { x ->
    val u = evalLinImpl(a, x); val v = evalLinImpl(b, x)
    u.isFinite() && v.isFinite() && abs(u - v) < 1e-9 * maxOf(1.0, abs(v))
}
