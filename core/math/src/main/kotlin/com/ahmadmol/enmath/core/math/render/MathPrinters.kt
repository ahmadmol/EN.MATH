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
    const val LRI = '⁦'
    const val PDI = '⁩'

    private val ARABIC = Regex("[\\u0600-\\u06FF]")
    private val MATH_RUN = Regex("[A-Za-z0-9²³ⁿ⁻¹₀₁₂ₙˣ′ℝℤℕπ∞√∫∑∈∉≤≥≠→×÷+−=<>^*/%_.,:;(){}\\[\\]| \\t∪∩±≈∅-]+")
    private val MATH_SIGNAL = Regex("[A-Za-zℝℤℕπ∞√∫∑∈∉≤≥≠→×÷=<>^∪∩±≈]")

    /** Wraps one maths string. */
    fun isolate(math: String): String = "$LRI$math$PDI"

    /**
     * Wraps every maths run of an Arabic sentence; text without Arabic letters is returned unchanged.
     * Based on `MathRender.isolateMathInArabic` in `:app`, plus `∪ ∩ ± ≈ ∅`, which the `:app` version misses
     * (`]−∞, 2[ ∪ ]3, +∞[` came out reversed; the `:app` fix waits for the owner, it is production code).
     */
    fun isolateMathInArabic(value: String): String {
        if (!ARABIC.containsMatchIn(value)) return value
        return MATH_RUN.replace(value) { match ->
            val text = match.value
            if (!MATH_SIGNAL.containsMatchIn(text)) {
                text
            } else {
                val start = text.indexOfFirst { !it.isWhitespace() }
                val end = text.indexOfLast { !it.isWhitespace() }
                text.substring(0, start) + LRI + text.substring(start, end + 1) + PDI + text.substring(end + 1)
            }
        }
    }

    /** The text without isolation marks (for comparisons and logs). */
    fun strip(value: String): String = value.filterNot { it == LRI || it == PDI }
}
