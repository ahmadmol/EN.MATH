package com.ahmadmol.enmath.core.math.render

/**
 * Layout tree for `MathLayout` (built in Compose in I01) and for speech. It is presentation, not algebra: a node
 * says what to draw (a row, a fraction bar, a raised exponent, a radical sign) and keeps only the semantic hints
 * that drawing and speech need ([OperatorRole], [FenceRole]). Built from what the student typed
 * ([MathLayouts.fromNode]) or from an expression ([MathLayouts.fromExpr]).
 */
sealed interface MathNode {
    /** Children drawn left to right; adjacent factors without an [Operator] are an implicit product. */
    data class Row(val children: List<MathNode>) : MathNode

    /** Digits 0–9 with an optional `.` (D-007), never signed: a sign is an [Operator]. */
    data class Number(val text: String) : MathNode

    /** A variable or a named constant: `x`, `π`, `e`, `∞`, `ℝ`, `∅`. */
    data class Identifier(val name: String) : MathNode

    data class Operator(val symbol: String, val role: OperatorRole = OperatorRole.INFIX) : MathNode

    /** `sin`, `cos`, `tan`, `cot`, `ln`, `log`, `C`, … drawn upright. */
    data class FunctionName(val name: String) : MathNode

    data class Text(val text: String) : MathNode

    data class Fraction(val numerator: MathNode, val denominator: MathNode) : MathNode

    data class Superscript(val base: MathNode, val exponent: MathNode) : MathNode

    data class Subscript(val base: MathNode, val subscript: MathNode) : MathNode

    /** `√x` when [index] is null, otherwise the n-th root. */
    data class Root(val radicand: MathNode, val index: MathNode? = null) : MathNode

    /** Brackets around [content]: `( )`, `[ ]`, `{ }`, or interval brackets such as `] ]`. */
    data class Fenced(val open: String, val close: String, val content: MathNode, val role: FenceRole = FenceRole.GROUP) : MathNode

    data class Abs(val content: MathNode) : MathNode
}

enum class OperatorRole {
    /** `+ − × ÷ ∪ ∩ ±` between operands. */
    INFIX,

    /** A sign before its operand: `−x`, `+3`. */
    PREFIX,

    /** `!` and `°` after their operand. */
    POSTFIX,

    /** `,` or `;` between items. */
    SEPARATOR,

    /** `= ≠ < ≤ > ≥ ∈`. */
    RELATION
}

enum class FenceRole {
    /** Grouping brackets. */
    GROUP,

    /** Arguments of a function: `sin(x)`. */
    CALL,

    /** A French interval `]a, b]`: closed at an end whose bracket faces the number. */
    INTERVAL,

    /** A set `{a, b}`. */
    SET,

    /** A point or pair `(1, 2)`. */
    POINT
}

internal fun row(vararg nodes: MathNode): MathNode = row(nodes.toList())

/** A row, flattening nested rows; a single child is returned as is. */
internal fun row(nodes: List<MathNode>): MathNode {
    val out = ArrayList<MathNode>()
    for (n in nodes) if (n is MathNode.Row) out += n.children else out += n
    return if (out.size == 1) out[0] else MathNode.Row(out)
}
