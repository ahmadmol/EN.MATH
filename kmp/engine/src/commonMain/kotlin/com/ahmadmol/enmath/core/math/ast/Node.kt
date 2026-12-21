package com.ahmadmol.enmath.core.math.ast

import com.ahmadmol.enmath.core.math.number.Rational

/** Position in the original input, in UTF-16 units: [start, end). */
data class Span(val start: Int, val end: Int) {
    infix fun to(other: Span) = Span(minOf(start, other.start), maxOf(end, other.end))
}

/** Built-in functions. [arity] 2 means the function takes two arguments (`log(b, x)`, `C(n, k)`). */
enum class Func(val id: String, val arity: Int = 1) {
    SIN("sin"),
    COS("cos"),
    TAN("tan"),
    COT("cot"),
    ASIN("asin"),
    ACOS("acos"),
    ATAN("atan"),
    LN("ln"),
    LOG("log"),
    LOG_BASE("logb", 2),
    EXP("exp"),
    ABS("abs"),
    NCR("C", 2),
    NPR("P", 2),
    FACT("fact")
}

enum class MathConst { PI, E, INFINITY, REALS, EMPTY_SET }

enum class BinOp { ADD, SUB, MUL, DIV, POW }

enum class RelOp(val symbol: String) {
    EQ("="),
    NE("≠"),
    LT("<"),
    LE("≤"),
    GT(">"),
    GE("≥"),
    IN("∈")
    ;

    /** The relation read right to left (`a < b` is `b > a`). */
    fun flipped(): RelOp = when (this) {
        LT -> GT
        LE -> GE
        GT -> LT
        GE -> LE
        else -> this
    }

    /** The relation after multiplying both sides by a negative number. */
    fun reversedBySign(): RelOp = flipped()
}

enum class SetOp { UNION, INTERSECTION }

/**
 * Faithful syntax tree of what the student wrote. Keeps literal forms (`2/4`, `0.50`, brackets) for form
 * policies and for display; [com.ahmadmol.enmath.core.math.expr.Expr] is the algebraic form.
 */
sealed interface Node {
    val span: Span
}

data class NumberNode(val text: String, val value: Rational, val isDecimal: Boolean, override val span: Span) : Node

data class VarNode(val name: String, override val span: Span) : Node

data class ConstNode(val constant: MathConst, override val span: Span) : Node

data class NegNode(val operand: Node, override val span: Span) : Node

data class PlusNode(val operand: Node, override val span: Span) : Node

data class BinaryNode(val op: BinOp, val left: Node, val right: Node, override val span: Span, val implicit: Boolean = false) : Node

data class CallNode(val fn: Func, val args: List<Node>, override val span: Span, val power: Node? = null) : Node

/** User function reference such as `f(x)`, kept for definitions like `f(x) = x² + 1`. */
data class FunctionRefNode(val name: String, val arg: Node, override val span: Span) : Node

/** `√x` (index null) or `∛x` / `root(x, n)`. */
data class RootNode(val radicand: Node, val index: Int?, override val span: Span) : Node

data class AbsNode(val inner: Node, override val span: Span) : Node

data class GroupNode(val inner: Node, val open: Char, override val span: Span) : Node

data class FactorialNode(val operand: Node, override val span: Span) : Node

/** `30°`: an angle in degrees. */
data class DegreeNode(val operand: Node, override val span: Span) : Node

/** Chained relation `a < b ≤ c`: operands.size == ops.size + 1. */
data class RelationNode(val ops: List<RelOp>, val operands: List<Node>, override val span: Span) : Node

data class IntervalNode(val low: Node, val high: Node, val lowClosed: Boolean, val highClosed: Boolean, override val span: Span) : Node

data class SetNode(val elements: List<Node>, override val span: Span) : Node

data class SetOpNode(val op: SetOp, val left: Node, val right: Node, override val span: Span) : Node

/** Comma-separated items at the top level or a point `(1, 2)`. */
data class TupleNode(val items: List<Node>, override val span: Span, val parenthesised: Boolean) : Node

/** Several relations separated by `;` or new lines: a system. */
data class SystemNode(val items: List<Node>, override val span: Span) : Node
