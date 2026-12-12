package com.ahmadmol.enmath.core.math.render

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.render.MathNode.Fenced
import com.ahmadmol.enmath.core.math.render.MathNode.FunctionName
import com.ahmadmol.enmath.core.math.render.MathNode.Operator
import com.ahmadmol.enmath.core.math.render.MathNode.Row

/**
 * One-line textbook text of a layout tree (`x² + 3x − 1`, `(2√3)/3` as `2√3/3`, `]1, 3]`), used for step lists,
 * logs and golden tests. The text reads back through the parser to the same value.
 */
object LinearText {
    fun of(e: Expr): String = of(MathLayouts.fromExpr(e))

    fun of(n: Node): String = of(MathLayouts.fromNode(n))

    fun of(n: MathNode): String = when (n) {
        is Row -> row(n.children)
        is MathNode.Number -> n.text
        is MathNode.Identifier -> n.name
        is FunctionName -> n.name
        is MathNode.Text -> n.text
        is Operator -> n.symbol
        is MathNode.Fraction -> numerator(n.numerator) + "/" + denominator(n.denominator)
        is MathNode.Superscript -> base(n.base) + exponent(n.exponent)
        is MathNode.Subscript -> of(n.base) + subscript(n.subscript)
        is MathNode.Root -> root(n)
        is Fenced -> n.open + of(n.content) + n.close
        is MathNode.Abs -> "|" + of(n.content) + "|"
    }

    private fun row(children: List<MathNode>): String {
        val sb = StringBuilder()
        var prev: MathNode? = null
        for (c in children) {
            if (c is Operator) {
                when (c.role) {
                    OperatorRole.INFIX, OperatorRole.RELATION -> sb.append(' ').append(c.symbol).append(' ')
                    OperatorRole.SEPARATOR -> sb.append(c.symbol).append(' ')
                    OperatorRole.PREFIX, OperatorRole.POSTFIX -> sb.append(c.symbol)
                }
            } else {
                // sin x; and 3 sin(3x), x ln(x) rather than 3sin(3x), xln(x)
                if (prev != null && isFunctionHead(prev) && c !is Fenced) sb.append(' ')
                if (prev != null && prev !is Operator && isFunctionHead(c)) sb.append(' ')
                sb.append(of(c))
            }
            prev = c
        }
        return sb.toString()
    }

    private fun isFunctionHead(n: MathNode): Boolean =
        n is FunctionName || n is MathNode.Superscript && n.base is FunctionName || n is MathNode.Subscript && n.base is FunctionName

    private fun hasOperator(n: MathNode): Boolean = n is Row && n.children.any { it is Operator }

    private fun numerator(n: MathNode): String = if (hasOperator(n) || n is MathNode.Fraction) "(" + of(n) + ")" else of(n)

    private fun denominator(n: MathNode): String = if (n is Row || n is MathNode.Fraction) "(" + of(n) + ")" else of(n)

    private fun base(n: MathNode): String = when (n) {
        is MathNode.Number, is MathNode.Identifier, is FunctionName, is Fenced, is MathNode.Abs -> of(n)
        else -> "(" + of(n) + ")"
    }

    private const val SUP = "⁰¹²³⁴⁵⁶⁷⁸⁹"
    private const val SUB = "₀₁₂₃₄₅₆₇₈₉"

    private fun exponent(e: MathNode): String {
        if (e is MathNode.Number && e.text.all { it.isDigit() }) return e.text.map { SUP[it - '0'] }.joinToString("")
        if (e is Row && e.children.size == 2) {
            val (op, num) = e.children
            if (op is Operator && op.symbol == "−" && num is MathNode.Number && num.text.all { it.isDigit() }) {
                return "⁻" + num.text.map { SUP[it - '0'] }.joinToString("")
            }
        }
        val text = of(e)
        val atomic = e is MathNode.Number || e is MathNode.Identifier || e is Fenced
        return "^" + if (atomic) text else "($text)"
    }

    private fun subscript(s: MathNode): String =
        if (s is MathNode.Number && s.text.all { it.isDigit() }) s.text.map { SUB[it - '0'] }.joinToString("") else "_(" + of(s) + ")"

    private fun root(r: MathNode.Root): String {
        val inner = of(r.radicand)
        val wrapped = if (r.radicand is MathNode.Number || r.radicand is MathNode.Identifier || r.radicand is Fenced) inner else "($inner)"
        return when ((r.index as? MathNode.Number)?.text) {
            null -> "√$wrapped"
            "2" -> "√$wrapped"
            "3" -> "∛$wrapped"
            "4" -> "∜$wrapped"
            else -> "root($inner, ${of(r.index!!)})"
        }
    }
}

/** LaTeX for debugging and web previews of a layout tree. */
object Latex {
    fun of(e: Expr): String = of(MathLayouts.fromExpr(e))

    fun of(n: Node): String = of(MathLayouts.fromNode(n))

    private val OPERATORS = mapOf(
        "−" to "-",
        "×" to "\\times",
        "·" to "\\cdot",
        "÷" to "\\div",
        "≠" to "\\neq",
        "≤" to "\\leq",
        "≥" to "\\geq",
        "∈" to "\\in",
        "∉" to "\\notin",
        "∪" to "\\cup",
        "∩" to "\\cap",
        "±" to "\\pm",
        "°" to "^{\\circ}"
    )
    private val IDENTIFIERS = mapOf("π" to "\\pi", "∞" to "\\infty", "ℝ" to "\\mathbb{R}", "∅" to "\\varnothing")
    private val FUNCTIONS = mapOf(
        "sin" to "\\sin",
        "cos" to "\\cos",
        "tan" to "\\tan",
        "cot" to "\\cot",
        "ln" to "\\ln",
        "log" to "\\log",
        "exp" to "\\exp",
        "asin" to "\\arcsin",
        "acos" to "\\arccos",
        "atan" to "\\arctan"
    )
    private val FENCES = mapOf("{" to "\\{", "}" to "\\}")

    fun of(n: MathNode): String = when (n) {
        is Row -> row(n.children)
        is MathNode.Number -> n.text
        is MathNode.Identifier -> IDENTIFIERS[n.name] ?: if (n.name.length == 1) n.name else "\\mathrm{${n.name}}"
        is FunctionName -> FUNCTIONS[n.name] ?: "\\operatorname{${n.name}}"
        is MathNode.Text -> "\\text{${n.text}}"
        is Operator -> OPERATORS[n.symbol] ?: n.symbol
        is MathNode.Fraction -> "\\frac{${of(n.numerator)}}{${of(n.denominator)}}"
        is MathNode.Superscript -> "{${of(n.base)}}^{${of(n.exponent)}}"
        is MathNode.Subscript -> "{${of(n.base)}}_{${of(n.subscript)}}"
        is MathNode.Root -> if (n.index == null) "\\sqrt{${of(n.radicand)}}" else "\\sqrt[${of(n.index)}]{${of(n.radicand)}}"
        is Fenced -> "\\left" + (FENCES[n.open] ?: n.open) + of(n.content) + "\\right" + (FENCES[n.close] ?: n.close)
        is MathNode.Abs -> "\\left|" + of(n.content) + "\\right|"
    }

    private fun row(children: List<MathNode>): String {
        val sb = StringBuilder()
        for (c in children) {
            val t = of(c)
            // A command followed by a letter needs a separating space: \sin x, \pi r.
            if (sb.isNotEmpty() && Regex("\\\\[A-Za-z]+$").containsMatchIn(sb) && t.firstOrNull()?.isLetter() == true) sb.append(' ')
            if (c is Operator &&
                (c.role == OperatorRole.INFIX || c.role == OperatorRole.RELATION)
            ) {
                sb.append(' ').append(t).append(' ')
            } else {
                sb.append(t)
            }
            if (c is Operator && c.role == OperatorRole.SEPARATOR) sb.append(' ')
        }
        return sb.toString().trim()
    }
}

/**
 * Bidirectional isolation of mathematics inside Arabic text (D-007: Latin symbols, digits 0–9). Each maths run is
 * wrapped in LRI U+2066 … PDI U+2069 so `x ∈ [0, +∞[` keeps its left-to-right order inside a right-to-left line.
 */
object Bidi {
    const val LRI = '\u2066'
    const val RLI = '\u2067'
    const val FSI = '\u2068'
    const val PDI = '\u2069'

    /** Wraps one maths string. */
    fun isolate(math: String): String = "$LRI$math$PDI"

    /** Wraps an Arabic phrase (RLI … PDI), so it keeps its right-to-left order even inside a maths isolate. */
    fun isolateArabic(text: String): String = "$RLI$text$PDI"

    /**
     * Wraps every maths run of an Arabic sentence; text without Arabic letters is returned unchanged, and text
     * already inside an isolate (LRI, RLI or FSI … PDI) is kept as it is, so the function is idempotent.
     *
     * A maths run is everything between Arabic text, «», line breaks and bidi controls: Latin and Greek letters,
     * digits, `−` (so `−2` keeps its sign on the left), operators and symbols such as `Δ · ⇔ ⇒ ∘ ′ ₁ ₂ | ‖`.
     * A run is cut, and the cut character left in the Arabic sentence, at
     * - a bracket `(` `)` `{` `}` whose partner is outside the run: in `x = 3 (جذر مضاعف)` the brackets belong to
     *   the Arabic text, and the isolate is `x = 3`;
     * - sentence punctuation followed by a space (`.` `:` `;` `!` `?`), so two formulas of one sentence
     *   (`c = 6: Δ = 1`) are read one after the other from right to left. A comma stays in the run: `x = 3, y = 5`
     *   and `]1, 3]` are one formula.
     * Leading and trailing spaces and punctuation stay outside the isolate.
     *
     * Based on `MathRender.isolateMathInArabic` in `:app`, which misses `−`, `Δ`, `·`, `⇔` and the bracket rule
     * (MJ-01 of review round 2); the `:app` copy waits for the owner, it is production code.
     */
    fun isolateMathInArabic(value: String): String {
        if (value.none { isArabicLetter(it) }) return value
        val out = StringBuilder(value.length + 16)
        val run = StringBuilder()
        var depth = 0
        for (c in value) {
            when {
                depth > 0 -> {
                    out.append(c)
                    if (c == LRI || c == RLI || c == FSI) {
                        depth++
                    } else if (c == PDI) {
                        depth--
                    }
                }
                c == LRI || c == RLI || c == FSI -> {
                    wrapRun(run, out)
                    out.append(c)
                    depth = 1
                }
                breaksRun(c) -> {
                    wrapRun(run, out)
                    out.append(c)
                }
                else -> run.append(c)
            }
        }
        wrapRun(run, out)
        return out.toString()
    }

    /** The text without isolation marks (for comparisons and logs). */
    fun strip(value: String): String = value.filterNot { it == LRI || it == RLI || it == FSI || it == PDI }

    /** An Arabic letter (not punctuation or digits): the text is an Arabic sentence. */
    fun isArabicLetter(c: Char): Boolean = c in '\u0620'..'\u064A' ||
        c in '\u066E'..'\u06D3' ||
        c in '\u06FA'..'\u06FC' ||
        c in '\u0750'..'\u077F' ||
        c in '\u08A0'..'\u08FF' ||
        c in '\uFB50'..'\uFDFF' ||
        c in '\uFE70'..'\uFEFC'

    private fun isArabicScript(c: Char): Boolean = c in '\u0600'..'\u06FF' || isArabicLetter(c)

    /** LRM, RLM, ALM, the embeddings and overrides, and the isolates. */
    private const val CONTROLS = "\u200E\u200F\u061C\u202A\u202B\u202C\u202D\u202E\u2066\u2067\u2068\u2069"

    private fun breaksRun(c: Char): Boolean = isArabicScript(c) || c == '«' || c == '»' || c == '\n' || c == '\r' || c in CONTROLS

    private const val EDGE = ".,:;!?"
    private const val NOT_SIGNAL = ".,:;!?()[]{}\"'"

    private fun isSignal(c: Char): Boolean = !c.isWhitespace() && c !in NOT_SIGNAL

    private fun wrapRun(run: StringBuilder, out: StringBuilder) {
        if (run.isEmpty()) return
        val s = run.toString()
        run.setLength(0)
        val cuts = HashSet<Int>()
        val open = ArrayDeque<Int>()
        for (i in s.indices) {
            val c = s[i]
            when (c) {
                '(', '{' -> open.addLast(i)
                ')', '}' -> if (open.isNotEmpty() && s[open.last()] == (if (c == ')') '(' else '{')) open.removeLast() else cuts += i
            }
            val next = s.getOrNull(i + 1)
            if (c in ".:;!?" && (next == null || next.isWhitespace())) cuts += i
        }
        cuts += open
        var start = 0
        for (i in 0..s.length) {
            if (i == s.length || i in cuts) {
                wrapPiece(s.substring(start, i), out)
                if (i < s.length) out.append(s[i])
                start = i + 1
            }
        }
    }

    private fun wrapPiece(piece: String, out: StringBuilder) {
        var a = 0
        var b = piece.length
        while (a < b && (piece[a].isWhitespace() || piece[a] in EDGE)) a++
        while (b > a && (piece[b - 1].isWhitespace() || piece[b - 1] in EDGE)) b--
        if ((a until b).none { isSignal(piece[it]) }) {
            out.append(piece)
            return
        }
        out.append(piece, 0, a).append(LRI).append(piece, a, b).append(PDI).append(piece, b, piece.length)
    }
}
