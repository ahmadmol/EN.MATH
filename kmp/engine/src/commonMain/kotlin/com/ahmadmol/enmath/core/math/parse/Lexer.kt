package com.ahmadmol.enmath.core.math.parse

import com.ahmadmol.enmath.core.math.ast.Span
import com.ahmadmol.enmath.core.math.number.Rational

internal enum class T {
    NUMBER,
    IDENT,
    PLUS,
    MINUS,
    MUL,
    DIV,
    POW,
    SUPERSCRIPT,
    BANG,
    DEGREE,
    LPAREN,
    RPAREN,
    LBRACKET,
    RBRACKET,
    LBRACE,
    RBRACE,
    BAR,
    COMMA,
    SEMI,
    REL,
    UNION,
    INTERSECTION,
    SQRT,
    CBRT,
    INFINITY,
    PI,
    REALS,
    EMPTY,
    EOF
}

internal data class Token(val type: T, val text: String, val span: Span, val value: Rational? = null, val isDecimal: Boolean = false)

/**
 * Tokeniser that reads the student's text as typed: Arabic-Indic and Persian digits, `٫` decimal separator,
 * `،` and `؛` separators, `× ÷ · − ≤ ≥ ≠`, superscript digits and the usual ASCII spellings.
 */
internal class Lexer(private val src: String) {
    private var i = 0

    fun tokens(): List<Token> {
        val out = ArrayList<Token>()
        while (true) {
            val t = next()
            out += t
            if (t.type == T.EOF) return out
        }
    }

    private fun digitValue(c: Char): Int = when (c) {
        in '0'..'9' -> c - '0'
        in '٠'..'٩' -> c - '٠'
        in '۰'..'۹' -> c - '۰'
        else -> -1
    }

    private fun isDigit(c: Char) = digitValue(c) >= 0
    private fun isDecimalPoint(c: Char) = c == '.' || c == '٫'

    private fun superscriptValue(c: Char): Char? = when (c) {
        '⁰' -> '0'
        '¹' -> '1'
        '²' -> '2'
        '³' -> '3'
        in '⁴'..'⁹' -> '0' + (c - '⁰')
        '⁻' -> '-'
        '⁺' -> '+'
        else -> null
    }

    /** Latin letters, Greek small letters (angles) and Δ (the discriminant, written `Δ = b² − 4ac` in the books). */
    private fun isLetter(c: Char): Boolean = c in 'a'..'z' || c in 'A'..'Z' || c in 'α'..'ω' && c != 'π' || c == 'Δ'

    private fun isArabicLetter(c: Char): Boolean = c in 'ء'..'ي'

    private fun err(code: ParseErrorCode, start: Int, end: Int = start + 1, vararg args: Pair<String, String>): Nothing =
        throw ParseException(ParseError(code, start, end, args.toMap()))

    private fun next(): Token {
        while (i < src.length && (src[i] == ' ' || src[i] == '\t' || src[i] == ' ' || src[i] in BIDI_MARKS)) i++
        if (i >= src.length) return Token(T.EOF, "", Span(src.length, src.length))
        val start = i
        val c = src[i]
        fun single(type: T): Token {
            i++
            return Token(type, c.toString(), Span(start, i))
        }
        fun two(type: T, text: String): Token {
            i += 2
            return Token(type, text, Span(start, i))
        }
        if (isDigit(c) || isDecimalPoint(c) && i + 1 < src.length && isDigit(src[i + 1])) return number()
        superscriptValue(c)?.let { return superscript() }
        if (isLetter(c)) return ident()
        if (isArabicLetter(c)) err(ParseErrorCode.ARABIC_LETTER, start)
        val nextC = src.getOrNull(i + 1)
        return when (c) {
            '+' -> single(T.PLUS)
            '-', '−', '–' -> single(T.MINUS)
            '*' -> if (nextC == '*') two(T.POW, "^") else single(T.MUL)
            '×', '·', '⋅', '∙' -> single(T.MUL)
            '/', '÷', '∕', '⁄' -> single(T.DIV)
            '^' -> single(T.POW)
            '!' -> if (nextC == '=') two(T.REL, "≠") else single(T.BANG)
            '(' -> single(T.LPAREN)
            ')' -> single(T.RPAREN)
            '[' -> single(T.LBRACKET)
            ']' -> single(T.RBRACKET)
            '{' -> single(T.LBRACE)
            '}' -> single(T.RBRACE)
            '|' -> single(T.BAR)
            ',', '،' -> single(T.COMMA)
            ';', '؛', '\n', '\r' -> {
                i++
                while (i < src.length && (src[i] == '\n' || src[i] == '\r')) i++
                Token(T.SEMI, ";", Span(start, i))
            }
            '=' -> if (nextC == '=') two(T.REL, "=") else single(T.REL)
            '<' -> if (nextC == '=') two(T.REL, "≤") else single(T.REL)
            '>' -> if (nextC == '=') two(T.REL, "≥") else single(T.REL)
            '≤', '⩽' -> Token(T.REL, "≤", Span(start, ++i))
            '≥', '⩾' -> Token(T.REL, "≥", Span(start, ++i))
            '≠' -> Token(T.REL, "≠", Span(start, ++i))
            '∈' -> Token(T.REL, "∈", Span(start, ++i))
            '°' -> single(T.DEGREE)
            '∪' -> single(T.UNION)
            '∩' -> single(T.INTERSECTION)
            '√' -> single(T.SQRT)
            '∛' -> single(T.CBRT)
            '∞' -> single(T.INFINITY)
            'π' -> single(T.PI)
            'ℝ' -> single(T.REALS)
            '∅' -> single(T.EMPTY)
            else -> err(ParseErrorCode.UNEXPECTED_CHAR, start, start + 1, "char" to c.toString())
        }
    }

    private fun number(): Token {
        val start = i
        val digits = StringBuilder()
        var decimal = false
        while (i < src.length) {
            val c = src[i]
            when {
                isDigit(c) -> digits.append('0' + digitValue(c))
                isDecimalPoint(c) && !decimal && i + 1 < src.length && isDigit(src[i + 1]) -> {
                    decimal = true
                    digits.append('.')
                }
                isDecimalPoint(c) -> err(ParseErrorCode.BAD_NUMBER, start, i + 1)
                else -> break
            }
            i++
        }
        val text = digits.toString()
        return Token(T.NUMBER, text, Span(start, i), Rational.parseDecimal(text), decimal)
    }

    private fun superscript(): Token {
        val start = i
        val sb = StringBuilder()
        while (i < src.length) {
            val v = superscriptValue(src[i]) ?: break
            sb.append(v)
            i++
        }
        val text = sb.toString()
        if (text.none { it.isDigit() }) err(ParseErrorCode.BAD_NUMBER, start, i)
        return Token(T.SUPERSCRIPT, text, Span(start, i))
    }

    private fun ident(): Token {
        val start = i
        while (i < src.length && isLetter(src[i])) i++
        return Token(T.IDENT, src.substring(start, i), Span(start, i))
    }

    companion object {
        /** Directional marks that may surround maths pasted from RTL text; ignored. */
        val BIDI_MARKS = setOf('‎', '‏', '⁦', '⁧', '⁨', '⁩', '‪', '‫', '‬', '‭', '‮')
    }
}
