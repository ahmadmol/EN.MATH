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

/** A solution-set answer read by [StudentInput.readSet]; [nodes] are the parsed parts, for forms and detection. */
internal sealed interface SetAnswer {
    data class Bad(val result: GradeResult) : SetAnswer
    data class Ok(val set: RealSet, val nodes: List<Node>, val warnings: List<ParseWarning>) : SetAnswer
    data class Ambiguous(val read: SetRead.Ambiguous, val nodes: List<Node>, val warnings: List<ParseWarning>) : SetAnswer
    data class NotSet(val nodes: List<Node>, val warnings: List<ParseWarning>) : SetAnswer
}

internal object StudentInput {

    /** «و» / and between parts of an answer (also glued to the next Latin symbol: `x > 1 وx ≤ 3`). */
    private val AND_WORD = Regex("\\s+(?:and|AND)\\s+|\\s+و\\s*(?![\\u0621-\\u064A])")
    private val OR_WORD = Regex("\\s+(?:or|OR|أو)\\s+")

    /** Words students type between answers: `x = 1 or x = 2` / `x = 1 أو x = 2` → `x = 1 ; x = 2`. */
    fun normalise(text: String): String = text.replace('∆', 'Δ').replace(OR_WORD, " ; ").replace(AND_WORD, " , ").trim()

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
     * A one-variable answer as a set: everything [Statements.realSet] reads, lists of answers (`x = 1; x = 2`,
     * `x = 1, x = 2`), `S = …`, and the notations of [StudentSets] (`ℝ − {1}`, `x ≠ 1`, `3 ≥ x > 1`, …). Null when it
     * is not a set, a value contains a variable, or a list of conditions is ambiguous.
     */
    fun set(node: Node, v: String): RealSet? = StudentSets.set(node, v)

    /**
     * A solution-set answer as typed (rules SET-NOTATION and CONNECTIVES): set notation is read first
     * ([Notation.sets]); «أو» / or joins alternatives (union); «و» / and joins conditions (intersection: `x > 1 و x ≤ 3`
     * is `]1, 3]`) or lists values and sets (`x = 1 و x = 2` is `{1, 2}`).
     */
    fun readSet(text: String, v: String): SetAnswer {
        val t = Notation.sets(text)
        val plain = readAll(t)
        plain.filterIsInstance<Reading.Bad>().firstOrNull()?.let { return SetAnswer.Bad(it.result) }
        val oks = plain.map { it as Reading.Ok }
        val nodes = oks.map { it.node }
        val warnings = oks.flatMap { it.warnings }.distinct()
        if (!AND_WORD.containsMatchIn(t)) {
            val reads = nodes.map { StudentSets.read(it, v) }
            reads.filterIsInstance<SetRead.Ambiguous>().firstOrNull()?.let { return SetAnswer.Ambiguous(it, nodes, warnings) }
            if (reads.all { it is SetRead.Ok }) {
                return SetAnswer.Ok(reads.map { (it as SetRead.Ok).set }.reduce(SetCompare::union), nodes, warnings)
            }
            return SetAnswer.NotSet(nodes, warnings)
        }
        var total: RealSet = RealSet.Empty
        val pieceNodes = ArrayList<Node>()
        for (alternative in t.split(OR_WORD)) {
            val parts = alternative.split(AND_WORD).filter { it.isNotBlank() }
            val sets = ArrayList<RealSet>()
            var conditions = true
            for (part in parts) {
                val rs = readAll(part)
                rs.filterIsInstance<Reading.Bad>().firstOrNull()?.let { return SetAnswer.Bad(it.result) }
                val ns = rs.map { (it as Reading.Ok).node }
                pieceNodes += ns
                conditions = conditions && ns.all(StudentSets::isCondition)
                val reads = ns.map { StudentSets.read(it, v) }
                reads.filterIsInstance<SetRead.Ambiguous>().firstOrNull()?.let { return SetAnswer.Ambiguous(it, nodes, warnings) }
                if (!reads.all { it is SetRead.Ok }) return SetAnswer.NotSet(nodes, warnings)
                sets += reads.map { (it as SetRead.Ok).set }.reduce(SetCompare::union)
            }
            if (sets.isEmpty()) return SetAnswer.NotSet(nodes, warnings)
            val combined = if (conditions && sets.size > 1) {
                sets.drop(1).fold(sets[0] as RealSet?) { acc, s -> acc?.let { SetCompare.intersect(it, s) } }
                    ?: return SetAnswer.NotSet(nodes, warnings)
            } else {
                sets.reduce(SetCompare::union)
            }
            total = SetCompare.union(total, combined)
        }
        return SetAnswer.Ok(total, pieceNodes, warnings)
    }

    /**
     * The value of a labelled line (rule LABELLED-VALUE): `Δ = 25`, `A = 2x + 1`, `f(2) = 5`, also as a chain
     * `Δ = (−5)² − 4·1·6 = 1`, where the value is the last member. [isLabel] decides whether the first member is a
     * name (or the question copied) and not part of the answer. Null when [node] is not such a line.
     */
    fun labelled(node: Node, isLabel: (Node) -> Boolean): Node? {
        if (node !is RelationNode || node.ops.any { it != RelOp.EQ }) return null
        if (!isLabel(node.operands[0])) return null
        return node.operands.last()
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
