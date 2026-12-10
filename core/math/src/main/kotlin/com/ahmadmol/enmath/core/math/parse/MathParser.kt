package com.ahmadmol.enmath.core.math.parse

import com.ahmadmol.enmath.core.math.ast.AbsNode
import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.CallNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.DegreeNode
import com.ahmadmol.enmath.core.math.ast.FactorialNode
import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.FunctionRefNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOp
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.Span
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.number.Rational

/**
 * Options for [MathParser]. Variables follow D-007: Latin letters (and Greek for angles); Arabic letters are an
 * error with a hint, never silently mapped.
 */
data class ParseOptions(
    /** Single letters read as function references when written directly before `(`, as in `f(x) = …`. */
    val functionNames: Set<String> = setOf("f", "g", "h"),
    val maxDepth: Int = 200,
    val maxLength: Int = 2_000
)

/**
 * Pratt parser for school mathematics (ARCHITECTURE_PLAN §6.1): precedence, implicit products, unary minus,
 * functions with and without brackets (`sin 2x`), `|x|`, roots, powers and superscripts, factorial, degrees,
 * relations and chains, French intervals (`]1, 3]`), sets, unions, points and systems.
 *
 * Precedence, lowest first: `∪ ∩` < `+ −` < `× ÷` and implicit products (left to right) < unary minus < `^`
 * (right to left) < postfix (`!`, `²`, `°`). So `-x²` is `-(x²)`, `2^3^2` is `2^9`, `1/2x` is `(1/2)·x`
 * (with a warning), and `sin 2x` is `sin(2x)` while `sin x cos x` is `sin(x)·cos(x)`.
 */
class MathParser(private val options: ParseOptions = ParseOptions()) {
    fun parse(input: String): ParseResult {
        if (input.length > options.maxLength) return ParseResult.Failed(ParseError(ParseErrorCode.TOO_DEEP, 0, input.length))
        return try {
            val tokens = splitIdentifiers(Lexer(input).tokens())
            val impl = Impl(tokens, options)
            val node = impl.top()
            ParseResult.Ok(node, impl.warnings.toList())
        } catch (e: ParseException) {
            ParseResult.Failed(e.error)
        }
    }

    /** Parses or throws [IllegalArgumentException] with the English message; for tests and trusted content. */
    fun parseOrThrow(input: String): Node = when (val r = parse(input)) {
        is ParseResult.Ok -> r.node
        is ParseResult.Failed -> throw IllegalArgumentException(
            r.error.message(com.ahmadmol.enmath.core.math.i18n.Lang.EN) + " in: " + input
        )
    }

    private class Impl(private val tokens: List<Token>, private val options: ParseOptions) {
        private var pos = 0
        private var absDepth = 0
        private var depth = 0
        val warnings = ArrayList<Pair<ParseWarning, Int>>()

        private fun peek(k: Int = 0): Token = tokens[minOf(pos + k, tokens.size - 1)]
        private fun advance(): Token = tokens[pos].also { if (pos < tokens.size - 1) pos++ }

        private fun fail(code: ParseErrorCode, t: Token, vararg args: Pair<String, String>): Nothing =
            throw ParseException(ParseError(code, t.span.start, maxOf(t.span.end, t.span.start + 1), args.toMap()))

        private fun unexpected(t: Token): Nothing = when (t.type) {
            T.EOF -> fail(ParseErrorCode.MISSING_OPERAND, t)
            T.RPAREN, T.RBRACE -> fail(ParseErrorCode.UNMATCHED_CLOSE, t, "token" to t.text)
            else -> fail(ParseErrorCode.UNEXPECTED_TOKEN, t, "token" to t.text)
        }

        fun top(): Node {
            while (peek().type == T.SEMI) advance()
            if (peek().type == T.EOF) fail(ParseErrorCode.EMPTY, peek())
            val items = arrayListOf(statement())
            while (peek().type == T.SEMI) {
                advance()
                if (peek().type == T.EOF) break
                items += statement()
            }
            if (peek().type != T.EOF) unexpected(peek())
            return if (items.size == 1) items[0] else SystemNode(items, items.first().span to items.last().span)
        }

        private fun statement(): Node {
            val first = relation()
            if (peek().type != T.COMMA) return first
            val items = arrayListOf(first)
            while (peek().type == T.COMMA) {
                advance()
                items += relation()
            }
            return TupleNode(items, items.first().span to items.last().span, parenthesised = false)
        }

        private fun relation(): Node {
            val first = expr(0)
            if (peek().type != T.REL) return first
            val ops = ArrayList<RelOp>()
            val operands = arrayListOf(first)
            while (peek().type == T.REL) {
                ops += relOp(advance().text)
                operands += expr(0)
            }
            return RelationNode(ops, operands, first.span to operands.last().span)
        }

        private fun relOp(text: String): RelOp = RelOp.entries.first { it.symbol == text }

        private enum class Kind { NONE, BINARY, POSTFIX, IMPLICIT }

        private fun isFunctionWord(t: Token) = t.type == T.IDENT && (FUNCTION_WORDS.containsKey(t.text.lowercase()))

        private fun startsImplicit(t: Token, bare: Boolean): Boolean = when (t.type) {
            T.IDENT -> !(bare && isFunctionWord(t))
            T.LPAREN, T.SQRT, T.CBRT, T.PI -> true
            T.BAR -> absDepth == 0
            else -> false
        }

        private fun infix(t: Token, bare: Boolean): Pair<Int, Kind> = when (t.type) {
            T.UNION, T.INTERSECTION -> 5 to Kind.BINARY
            T.PLUS, T.MINUS -> 10 to Kind.BINARY
            T.MUL, T.DIV -> if (bare) 0 to Kind.NONE else 20 to Kind.BINARY
            T.POW -> 30 to Kind.BINARY
            T.SUPERSCRIPT, T.BANG, T.DEGREE -> 40 to Kind.POSTFIX
            else -> if (startsImplicit(t, bare)) 20 to Kind.IMPLICIT else 0 to Kind.NONE
        }

        /** [bare]: parsing the argument of a function written without brackets (`sin 2x`). */
        private fun expr(rbp: Int, bare: Boolean = false): Node {
            if (++depth > options.maxDepth) fail(ParseErrorCode.TOO_DEEP, peek())
            try {
                var left = nud(advance())
                while (true) {
                    val t = peek()
                    val (lbp, kind) = infix(t, bare)
                    if (kind == Kind.NONE || lbp <= rbp) break
                    left = led(t, left, kind, bare)
                }
                return left
            } finally {
                depth--
            }
        }

        private fun led(t: Token, left: Node, kind: Kind, bare: Boolean): Node {
            if (kind == Kind.IMPLICIT) {
                val right = expr(20, bare)
                if (left is RootNode && left.radicand !is GroupNode) warnings += ParseWarning.ROOT_BEFORE_PRODUCT to t.span.start
                return BinaryNode(BinOp.MUL, left, right, left.span to right.span, implicit = true)
            }
            advance()
            return when (t.type) {
                T.PLUS -> expr(10, bare).let { BinaryNode(BinOp.ADD, left, it, left.span to it.span) }
                T.MINUS -> expr(10, bare).let { BinaryNode(BinOp.SUB, left, it, left.span to it.span) }
                T.MUL -> expr(20, bare).let { BinaryNode(BinOp.MUL, left, it, left.span to it.span) }
                T.DIV -> {
                    val right = expr(20, bare)
                    if (startsImplicit(peek(), bare)) warnings += ParseWarning.IMPLICIT_AFTER_DIVISION to peek().span.start
                    BinaryNode(BinOp.DIV, left, right, left.span to right.span)
                }
                T.POW -> {
                    logPower(left, t)
                    val right = expr(29)
                    if (right !is GroupNode && startsImplicit(peek(), bare)) {
                        warnings += ParseWarning.EXPONENT_BEFORE_PRODUCT to peek().span.start
                    }
                    BinaryNode(BinOp.POW, left, right, left.span to right.span)
                }
                T.SUPERSCRIPT -> {
                    logPower(left, t)
                    BinaryNode(BinOp.POW, left, superscriptNode(t), left.span to t.span)
                }
                T.BANG -> FactorialNode(left, left.span to t.span)
                T.DEGREE -> DegreeNode(left, left.span to t.span)
                T.UNION -> expr(5).let { SetOpNode(SetOp.UNION, left, it, left.span to it.span) }
                T.INTERSECTION -> expr(5).let { SetOpNode(SetOp.INTERSECTION, left, it, left.span to it.span) }
                else -> unexpected(t)
            }
        }

        /** `ln(x)^2` is read `(ln x)²`, but a student may mean `ln(x²)` (review round 2, mn-25). */
        private fun logPower(left: Node, t: Token) {
            if (left is CallNode && left.power == null && (left.fn == Func.LN || left.fn == Func.LOG)) {
                warnings += ParseWarning.LOG_POWER to t.span.start
            }
        }

        private fun superscriptNode(t: Token): Node {
            val text = t.text
            val negative = text.startsWith("-")
            val digits = text.trimStart('-', '+')
            if (digits.isEmpty() || !digits.all { it.isDigit() }) fail(ParseErrorCode.BAD_NUMBER, t)
            val n = NumberNode(digits, Rational.parseDecimal(digits), false, t.span)
            return if (negative) NegNode(n, t.span) else n
        }

        private fun nud(t: Token): Node = when (t.type) {
            T.NUMBER -> NumberNode(t.text, t.value!!, t.isDecimal, t.span)
            T.IDENT -> identifier(t)
            T.MINUS -> expr(25).let { NegNode(it, t.span to it.span) }
            T.PLUS -> expr(25).let { PlusNode(it, t.span to it.span) }
            T.LPAREN -> parenthesised(t)
            T.LBRACKET, T.RBRACKET -> bracketed(t)
            T.LBRACE -> braced(t)
            T.BAR -> absolute(t)
            T.SQRT, T.CBRT -> {
                val radicand = expr(29)
                RootNode(radicand, if (t.type == T.CBRT) 3 else null, t.span to radicand.span)
            }
            T.PI -> ConstNode(MathConst.PI, t.span)
            T.INFINITY -> ConstNode(MathConst.INFINITY, t.span)
            T.REALS -> ConstNode(MathConst.REALS, t.span)
            T.EMPTY -> ConstNode(MathConst.EMPTY_SET, t.span)
            else -> unexpected(t)
        }

        private fun parenthesised(open: Token): Node {
            if (peek().type == T.RPAREN) fail(ParseErrorCode.MISSING_OPERAND, peek())
            val saved = absDepth
            absDepth = 0
            val first = expr(0)
            val items = arrayListOf(first)
            while (peek().type == T.COMMA) {
                advance()
                items += expr(0)
            }
            absDepth = saved
            if (peek().type != T.RPAREN) {
                if (peek().type == T.EOF) fail(ParseErrorCode.MISSING_CLOSE, open, "open" to "(")
                unexpected(peek())
            }
            val close = advance()
            val span = open.span to close.span
            return if (items.size == 1) GroupNode(first, '(', span) else TupleNode(items, span, parenthesised = true)
        }

        private fun bracketed(open: Token): Node {
            val lowClosed = open.type == T.LBRACKET
            val saved = absDepth
            absDepth = 0
            val low = expr(0)
            when (peek().type) {
                T.COMMA, T.SEMI -> {
                    advance()
                    val high = expr(0)
                    absDepth = saved
                    val close = peek()
                    val highClosed = when (close.type) {
                        T.RBRACKET -> true
                        T.LBRACKET -> false
                        T.EOF -> fail(ParseErrorCode.MISSING_CLOSE, open, "open" to open.text)
                        else -> fail(ParseErrorCode.BAD_INTERVAL, close)
                    }
                    advance()
                    return IntervalNode(low, high, lowClosed, highClosed, open.span to close.span)
                }
                T.RBRACKET -> {
                    absDepth = saved
                    if (!lowClosed) fail(ParseErrorCode.BAD_INTERVAL, open)
                    val close = advance()
                    return GroupNode(low, '[', open.span to close.span)
                }
                T.EOF -> fail(ParseErrorCode.MISSING_CLOSE, open, "open" to open.text)
                else -> fail(ParseErrorCode.BAD_INTERVAL, peek())
            }
        }

        private fun braced(open: Token): Node {
            if (peek().type == T.RBRACE) return SetNode(emptyList(), open.span to advance().span)
            val saved = absDepth
            absDepth = 0
            val items = arrayListOf(expr(0))
            while (peek().type == T.COMMA || peek().type == T.SEMI) {
                advance()
                items += expr(0)
            }
            absDepth = saved
            if (peek().type != T.RBRACE) {
                if (peek().type == T.EOF) fail(ParseErrorCode.MISSING_CLOSE, open, "open" to "{")
                unexpected(peek())
            }
            return SetNode(items, open.span to advance().span)
        }

        private fun absolute(open: Token): Node {
            if (peek().type == T.BAR) fail(ParseErrorCode.MISSING_OPERAND, peek())
            absDepth++
            val inner = expr(0)
            absDepth--
            if (peek().type != T.BAR) fail(ParseErrorCode.ABS_NOT_CLOSED, open)
            return AbsNode(inner, open.span to advance().span)
        }

        private fun identifier(t: Token): Node {
            val word = t.text
            val lower = word.lowercase()
            FUNCTION_WORDS[lower]?.let { return function(t, it) }
            when (lower) {
                "pi" -> return ConstNode(MathConst.PI, t.span)
                "inf", "infinity" -> return ConstNode(MathConst.INFINITY, t.span)
            }
            if (word == "e") return ConstNode(MathConst.E, t.span)
            val next = peek()
            val adjacent = next.type == T.LPAREN && next.span.start == t.span.end
            if ((word == "C" || word == "P") && next.type == T.LPAREN) {
                val save = pos
                val saveWarnings = warnings.size
                val group = parenthesised(advance())
                if (group is TupleNode && group.items.size == 2) {
                    return CallNode(if (word == "C") Func.NCR else Func.NPR, group.items, t.span to group.span)
                }
                pos = save
                while (warnings.size > saveWarnings) warnings.removeAt(warnings.size - 1)
            }
            if (word in options.functionNames && adjacent) {
                val group = parenthesised(advance())
                val arg = (group as? GroupNode)?.inner ?: fail(ParseErrorCode.ARITY, t, "name" to word, "n" to "1")
                return FunctionRefNode(word, arg, t.span to group.span)
            }
            return VarNode(word, t.span)
        }

        private fun function(t: Token, word: FnWord): Node {
            var power: Node? = null
            if (peek().type == T.SUPERSCRIPT) {
                power = superscriptNode(advance())
            } else if (peek().type == T.POW) {
                advance()
                power = expr(35)
            }
            var fn = word.fn
            if (power != null && isMinusOne(power) && fn != null && INVERSES.containsKey(fn)) {
                fn = INVERSES.getValue(fn)
                power = null
            }
            val args: List<Node>
            val endSpan: Span
            if (peek().type == T.LPAREN) {
                val open = advance()
                if (peek().type == T.RPAREN) fail(ParseErrorCode.MISSING_OPERAND, peek())
                val saved = absDepth
                absDepth = 0
                val list = arrayListOf(expr(0))
                while (peek().type == T.COMMA) {
                    advance()
                    list += expr(0)
                }
                absDepth = saved
                if (peek().type != T.RPAREN) {
                    if (peek().type == T.EOF) fail(ParseErrorCode.MISSING_CLOSE, open, "open" to "(")
                    unexpected(peek())
                }
                endSpan = advance().span
                args = list
            } else {
                val nt = peek()
                if (nt.type == T.EOF || nt.type in CLOSERS) fail(ParseErrorCode.MISSING_OPERAND, nt)
                val arg = expr(19, bare = true)
                args = listOf(arg)
                endSpan = arg.span
            }
            val span = t.span to endSpan
            val node: Node = when {
                word.root != null -> {
                    if (word.root == ROOT_N) {
                        if (args.size != 2) fail(ParseErrorCode.ARITY, t, "name" to t.text, "n" to "2")
                        val idx = (args[1] as? NumberNode)?.value?.toIntOrNull()?.takeIf { it >= 2 }
                            ?: fail(ParseErrorCode.UNEXPECTED_TOKEN, t, "token" to t.text)
                        RootNode(args[0], idx, span)
                    } else {
                        if (args.size != 1) fail(ParseErrorCode.ARITY, t, "name" to t.text, "n" to "1")
                        RootNode(args[0], word.root.takeIf { it != 2 }, span)
                    }
                }
                fn == Func.ABS -> {
                    if (args.size != 1) fail(ParseErrorCode.ARITY, t, "name" to t.text, "n" to "1")
                    AbsNode(args[0], span)
                }
                else -> {
                    val f = fn!!
                    if (args.size != f.arity) fail(ParseErrorCode.ARITY, t, "name" to t.text, "n" to f.arity.toString())
                    CallNode(f, args, span)
                }
            }
            return if (power == null) node else BinaryNode(BinOp.POW, node, power, node.span to power.span)
        }

        private fun isMinusOne(n: Node): Boolean = n is NegNode &&
            n.operand.let { it is NumberNode && it.value.isOne } ||
            n is GroupNode &&
            isMinusOne(n.inner)
    }

    internal data class FnWord(val fn: Func?, val root: Int? = null)

    companion object {
        private const val ROOT_N = -1
        private val CLOSERS = setOf(T.RPAREN, T.RBRACKET, T.RBRACE, T.COMMA, T.SEMI, T.REL, T.PLUS, T.MUL, T.DIV, T.POW)
        private val INVERSES = mapOf(Func.SIN to Func.ASIN, Func.COS to Func.ACOS, Func.TAN to Func.ATAN)

        internal val FUNCTION_WORDS: Map<String, FnWord> = mapOf(
            "sin" to FnWord(Func.SIN),
            "cos" to FnWord(Func.COS),
            "tan" to FnWord(Func.TAN),
            "tg" to FnWord(Func.TAN),
            "cot" to FnWord(Func.COT),
            "cotan" to FnWord(Func.COT),
            "asin" to FnWord(Func.ASIN),
            "arcsin" to FnWord(Func.ASIN),
            "acos" to FnWord(Func.ACOS),
            "arccos" to FnWord(Func.ACOS),
            "atan" to FnWord(Func.ATAN),
            "arctan" to FnWord(Func.ATAN),
            "ln" to FnWord(Func.LN),
            "log" to FnWord(Func.LOG),
            "exp" to FnWord(Func.EXP),
            "abs" to FnWord(Func.ABS),
            "sqrt" to FnWord(null, 2),
            "cbrt" to FnWord(null, 3),
            "root" to FnWord(null, ROOT_N)
        )

        private val WORDS: List<String> = (FUNCTION_WORDS.keys + listOf("pi", "infinity", "inf")).sortedByDescending { it.length }

        /** Splits identifiers into known words and single letters: `sinx` → `sin x`, `xy` → `x y`, `2pi` keeps `pi`. */
        internal fun splitIdentifiers(tokens: List<Token>): List<Token> {
            val out = ArrayList<Token>(tokens.size)
            for (t in tokens) {
                if (t.type != T.IDENT || t.text.length == 1) {
                    out += t
                    continue
                }
                var i = 0
                val s = t.text
                while (i < s.length) {
                    val w = WORDS.firstOrNull { s.regionMatches(i, it, 0, it.length, ignoreCase = true) }
                    val len = w?.length ?: 1
                    out += Token(T.IDENT, s.substring(i, i + len), Span(t.span.start + i, t.span.start + i + len))
                    i += len
                }
            }
            return out
        }
    }
}
