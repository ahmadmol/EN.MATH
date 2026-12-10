package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.ParseError
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.parse.ParseWarning
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statements

/** Reading of what the student typed, before grading. */
internal sealed interface Reading {
    data class Ok(val node: Node, val warnings: List<ParseWarning>) : Reading
    data class Bad(val result: GradeResult) : Reading
}

internal object StudentInput {
    private val OR = Regex("\\s+(or|OR|أو)\\s+")
    private val AND = Regex("\\s+(and|AND|و)\\s+")

    /** Words students type between answers: `x = 1 or x = 2` / `x = 1 أو x = 2` → `x = 1 ; x = 2`. */
    fun normalise(text: String): String = text.replace(OR, " ; ").replace(AND, " , ").trim()

    fun unreadable(e: ParseError): GradeResult =
        GradeResult(GradeVerdict.UNREADABLE, Message(e.code.key, e.args + ("pos" to (e.start + 1).toString())), parseError = e)

    fun read(text: String): Reading = when (val r = MathEngine.parse(normalise(text))) {
        is ParseResult.Failed -> Reading.Bad(unreadable(r.error))
        is ParseResult.Ok -> Reading.Ok(r.node, r.warnings.map { it.first }.distinct())
    }

    /** Readings of a text with one `±`: both signs (`x = ±2` → `x = 2` and `x = −2`). */
    fun readAll(text: String): List<Reading> {
        val t = normalise(text)
        val count = t.count { it == '±' }
        if (count != 1) return listOf(read(t))
        return listOf(read(t.replace('±', '+')), read(t.replace('±', '-')))
    }

    /** Content (trusted) text: throws IllegalArgumentException with the parse message when it is wrong. */
    fun trusted(text: String): Node = MathEngine.parseNode(text)

    fun exprOrNull(n: Node): Expr? = try {
        ExprBuilder.build(n)
    } catch (_: NotAnExpressionException) {
        null
    }

    /**
     * A one-variable answer as a set: everything [Statements.realSet] reads, plus lists of answers
     * (`x = 1; x = 2`, `x = 1, x = 2`) and `S = …`. Null when it is not a set or a value contains a variable.
     */
    fun set(node: Node, v: String): RealSet? {
        val b = Forms.setBody(node)
        val items = when (b) {
            is TupleNode -> if (b.parenthesised) return null else b.items
            is SystemNode -> b.items
            else -> listOf(b)
        }
        var out: RealSet = RealSet.Empty
        for (item in items) {
            val s = Statements.realSet(Forms.setBody(item), v) ?: return null
            if (!closed(s)) return null
            out = if (items.size == 1) s else SetCompare.union(out, s)
        }
        return out
    }

    private fun closed(s: RealSet): Boolean = when (s) {
        RealSet.Empty, RealSet.All -> true
        is RealSet.Finite -> s.values.all { it.variables().isEmpty() }
        is RealSet.Union -> s.points.all { it.variables().isEmpty() } &&
            s.intervals.all { iv ->
                listOf(iv.low, iv.high).all { b -> b !is com.ahmadmol.enmath.core.math.sets.Bound.Finite || b.value.variables().isEmpty() }
            }
    }

    /** A relation or a system as a statement, or null. */
    fun statement(node: Node): Statement? = try {
        Statements.relation(node)
    } catch (_: NotAnExpressionException) {
        null
    }

    /** Items of a list answer: `{1, 2}`, `1, 2`, `1; 2`, `x = 1, x = 2` (right-hand sides). */
    fun items(node: Node): List<Node> {
        val b = Forms.setBody(node)
        val raw = when (b) {
            is com.ahmadmol.enmath.core.math.ast.SetNode -> b.elements
            is TupleNode -> if (b.parenthesised) listOf(b) else b.items
            is SystemNode -> b.items
            else -> listOf(b)
        }
        return raw.map { n ->
            if (n is RelationNode && n.ops == listOf(RelOp.EQ) && n.operands[0] is VarNode) n.operands[1] else n
        }
    }
}
