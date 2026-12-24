package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.ast.AbsNode
import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.CallNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.DegreeNode
import com.ahmadmol.enmath.core.math.ast.FactorialNode
import com.ahmadmol.enmath.core.math.ast.FunctionRefNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode

/**
 * How students write answers on paper, read before parsing (GRADING_POLICY.md, rules SET-NOTATION, POINT-NOTATION,
 * DECIMAL-COMMA, INTERVAL-NOTATION, LETTER-CASE). Only the grader uses these readings; the parser itself is unchanged
 * for every other feature.
 */
internal object Notation {
    private fun isDigit(c: Char?) = c != null && (c in '0'..'9' || c in '٠'..'٩' || c in '۰'..'۹')

    private const val D = "[0-9٠-٩۰-۹]"
    private const val NUM = "[-−+]?$D+(?:[.٫]$D+)?"

    private val IR = Regex("(?<![A-Za-z])IR(?![A-Za-z])")

    /** `U` (or `u`) typed between two sets: `]−∞, 1[ U ]1, +∞[`. */
    private val U = Regex("(?<=[\\]\\[}ℝ∅)])\\s*[Uu]\\s*(?=[\\]\\[{ℝ∅(])")

    /**
     * Set answers as written in class: `ℝ\{1}` and `ℝ ∖ {1}` are `ℝ − {1}`, `IR` is `ℝ`, a `U` between two sets is
     * `∪`. (`R` alone is read as ℝ by [StudentSets].)
     */
    fun sets(text: String): String {
        var t = text.replace('\\', '−').replace('∖', '−')
        t = IR.replace(t, "ℝ")
        return U.replace(t, " ∪ ")
    }

    /** `(1; 2)`: a semicolon between the coordinates of a point (French style) is a comma. */
    fun pointSemicolons(text: String): String {
        val sb = StringBuilder(text)
        var depth = 0
        for ((i, c) in text.withIndex()) {
            when (c) {
                '(' -> depth++
                ')' -> depth--
                ';', '؛' -> if (depth > 0) sb.setCharAt(i, ',')
            }
        }
        return sb.toString()
    }

    /** True when a semicolon separates the items (`{1,5 ; 2}`, `(1,5 ; 2)`): commas are then decimal commas. */
    fun semicolonSeparated(text: String): Boolean = text.any { it == ';' || it == '؛' }

    // ---- decimal comma (rule DECIMAL-COMMA) ----

    /** Positions of commas written between two digits with no space (`1,5`, `١,٥`), outside brackets when [topLevel]. */
    fun tightCommas(text: String, topLevel: Boolean = false): List<Int> {
        var depth = 0
        val out = ArrayList<Int>()
        for ((i, c) in text.withIndex()) {
            when (c) {
                '(', '[', '{' -> depth++
                ')', ']', '}' -> depth--
                ',' -> if ((!topLevel || depth == 0) && isDigit(text.getOrNull(i - 1)) && isDigit(text.getOrNull(i + 1))) out += i
            }
        }
        return out
    }

    /**
     * [text] with the commas at [positions] read as decimal points, or null when a comma cannot be one (`1,4,9`:
     * the digits would belong to two decimals at once).
     */
    fun asDecimal(text: String, positions: List<Int>): String? {
        if (positions.isEmpty()) return null
        val chosen = positions.toSet()
        val sb = StringBuilder(text)
        for (p in positions) {
            var i = p - 1
            while (i >= 0 && isDigit(text[i])) i--
            if (i >= 0 && (text[i] == '.' || text[i] == '٫' || i in chosen)) return null
            var j = p + 1
            while (j < text.length && isDigit(text[j])) j++
            if (j < text.length && (text[j] == '.' || text[j] == '٫' || j in chosen)) return null
            sb.setCharAt(p, '.')
        }
        return sb.toString()
    }

    /** `1, 5` as the whole answer: two plain numbers around a comma and a space. */
    fun spacedPair(text: String): Boolean = Regex("^\\s*[-−+]?$D+\\s*,\\s+$D+\\s*$").matches(text)

    /** `2 3` or `{2 3}`: numbers separated by spaces only. */
    fun spaceSeparated(text: String): Boolean = Regex("^\\s*\\{?\\s*$NUM(?:\\s+$NUM)+\\s*\\}?\\s*$").matches(text)

    // ---- English interval brackets (rule INTERVAL-NOTATION) ----

    /**
     * `(2, +∞)`, `(1, 3]`, `[1, 3)`: interval brackets in the English style rewritten in the Syrian (French) notation
     * `]2, +∞[`, `]1, 3]`, `[1, 3[`. Null when there are none, or when the text mixes in French brackets.
     */
    fun englishIntervals(text: String): String? {
        class Open(val index: Int, val c: Char, var commas: Int = 0)
        val stack = ArrayDeque<Open>()
        val sb = StringBuilder(text)
        var changed = false
        for ((i, c) in text.withIndex()) {
            when (c) {
                '(', '[', '{' -> stack.addLast(Open(i, c))
                ',', ';', '؛' -> stack.lastOrNull()?.let { it.commas++ }
                ')', ']', '}' -> {
                    val o = stack.removeLastOrNull() ?: return null
                    if (o.c == '{' || c == '}') {
                        if (o.c != '{' || c != '}') return null
                        continue
                    }
                    if (o.commas == 1 && (o.c == '(' || c == ')')) {
                        sb.setCharAt(o.index, if (o.c == '(') ']' else '[')
                        sb.setCharAt(i, if (c == ')') '[' else ']')
                        changed = true
                    }
                }
            }
        }
        return if (changed && stack.isEmpty()) sb.toString() else null
    }

    // ---- letter case (rule LETTER-CASE) ----

    /** An upper-case letter used where the question's variable is the lower-case one (`2X + 1` for `2x + 1`). */
    fun caseSlip(node: Node, allowed: Set<String>): String? =
        Nodes.walk(node).filterIsInstance<VarNode>().map { it.name }.firstOrNull { n ->
            n.length == 1 && n[0].isUpperCase() && n !in allowed && n.lowercase() in allowed
        }

    // ---- restatement (rule FORM-NOT-RESTATEMENT) ----

    /**
     * A key of what [n] says as written, up to spacing, redundant brackets, the spelling of operators, the order of
     * terms and factors, and the side a relation is written from. Two texts with the same key are the same
     * statement copied (`(x+3)^2` and `(3 + x)²`); an equivalent rewriting (`(x+3)(x+3)`) has another key.
     */
    fun key(n: Node): String = when (n) {
        is GroupNode -> key(n.inner)
        is PlusNode -> key(n.operand)
        is NumberNode -> (if (n.isDecimal) "d" else "n") + n.value
        is VarNode -> "v" + n.name
        is ConstNode -> "c" + n.constant
        is NegNode -> if (Nodes.isSumGroup(n.operand)) "neg(" + key(n.operand) + ")" else sum(n)
        is BinaryNode -> when (n.op) {
            BinOp.ADD, BinOp.SUB -> sum(n)
            BinOp.MUL -> Nodes.factors(n).flatMap { f ->
                Nodes.strip(f).let {
                    if (it is BinaryNode &&
                        it.op == BinOp.MUL
                    ) {
                        Nodes.factors(it)
                    } else {
                        listOf(it)
                    }
                }
            }
                .map(::key).sorted().joinToString(",", "prod[", "]")
            BinOp.DIV -> "div(" + key(n.left) + "," + key(n.right) + ")"
            BinOp.POW -> "pow(" + key(n.left) + "," + key(n.right) + ")"
        }
        is CallNode -> n.fn.id + n.args.joinToString(",", "(", ")", transform = ::key) + (n.power?.let { "^" + key(it) } ?: "")
        is FunctionRefNode -> n.name + "(" + key(n.arg) + ")"
        is RootNode -> "root" + (n.index ?: 2) + "(" + key(n.radicand) + ")"
        is AbsNode -> "abs(" + key(n.inner) + ")"
        is FactorialNode -> "fact(" + key(n.operand) + ")"
        is DegreeNode -> "deg(" + key(n.operand) + ")"
        is RelationNode -> relationKey(n)
        is IntervalNode -> (if (n.lowClosed) "[" else "]") + key(n.low) + "," + key(n.high) + (if (n.highClosed) "]" else "[")
        is SetNode -> n.elements.map(::key).sorted().joinToString(",", "{", "}")
        is SetOpNode -> n.op.name + "(" + key(n.left) + "," + key(n.right) + ")"
        is TupleNode -> n.items.joinToString(",", if (n.parenthesised) "(" else "list(", ")", transform = ::key)
        is SystemNode -> n.items.map(::key).sorted().joinToString(";", "sys(", ")")
    }

    private fun sum(n: Node): String = Nodes.terms(n).map { (neg, t) ->
        (if (neg) "-" else "+") + key(t)
    }.sorted().joinToString(",", "sum[", "]")

    private fun relationKey(n: RelationNode): String {
        if (n.ops.size == 1) {
            val (l, r) = n.operands.map(::key)
            return when (n.ops[0]) {
                RelOp.EQ, RelOp.NE -> listOf(l, r).sorted().joinToString(n.ops[0].symbol, "rel(", ")")
                RelOp.GT -> "rel($r<$l)"
                RelOp.GE -> "rel($r≤$l)"
                else -> "rel($l${n.ops[0].symbol}$r)"
            }
        }
        return n.operands.indices.joinToString("", "rel(", ")") { i -> key(n.operands[i]) + (n.ops.getOrNull(i)?.symbol ?: "") }
    }

    /** True when [student] is [problem] copied back, and [problem] is not itself written as the answer. */
    fun restates(student: Node, problem: Node?, expected: Node): Boolean {
        if (problem == null) return false
        val p = key(problem)
        return key(student) == p && key(expected) != p
    }
}
