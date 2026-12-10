package com.ahmadmol.enmath.core.math.grade.interact

import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.math.grade.Forms
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.grade.Nodes
import com.ahmadmol.enmath.core.math.grade.PolySolve
import com.ahmadmol.enmath.core.math.grade.Reading
import com.ahmadmol.enmath.core.math.grade.SetCompare
import com.ahmadmol.enmath.core.math.grade.StudentInput
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier

/** What a line of working aims at; decides what "progress" means. */
enum class Goal {
    /** Solve an equation or inequality: the unknown occurs less and less, until it is isolated. */
    SOLVE,

    /** Simplify an expression: the written expression does not grow. */
    SIMPLIFY,

    /** Expand: fewer products and powers of brackets. */
    EXPAND,

    /** Factor: fewer terms at the top level. */
    FACTOR
}

/** One line of a student's working, read as an expression, a relation (or alternatives), or a solution set. */
internal sealed interface Line {
    val node: Node

    data class Expression(override val node: Node, val expr: Expr) : Line
    data class Rel(override val node: Node, val statement: Statement) : Line
    data class Solutions(override val node: Node, val set: RealSet) : Line
}

/** Reading and comparing lines of working (step_builder, find_error). */
internal object Lines {
    fun read(node: Node, goal: Goal, v: String): Line? {
        StudentInput.exprOrNull(node)?.let { return Line.Expression(node, it) }
        if (goal == Goal.SOLVE && Forms.meets(FormPolicy.Solved, node, com.ahmadmol.enmath.core.math.grade.FormContext(variable = v))) {
            StudentInput.set(node, v)?.let { return Line.Solutions(node, it) }
        }
        val st = StudentInput.statement(node) ?: return null
        if (goal == Goal.SOLVE && st is Statement.AllOf && st.relations.all { r -> (r.lhs.variables() + r.rhs.variables()) == setOf(v) }) {
            // `x − 2 = 0; x − 3 = 0` in one unknown: alternatives («أو»), not a system.
            return Line.Rel(node, Statement.AnyOf(st.relations))
        }
        return Line.Rel(node, st)
    }

    /** Both readings of a line with `±` (`x = ±3`) form one solution set; otherwise the single reading. */
    fun read(readings: List<Reading.Ok>, goal: Goal, v: String): Line? {
        if (readings.size == 1) return read(readings[0].node, goal, v)
        val sets = readings.map { StudentInput.set(it.node, v) ?: return null }
        return Line.Solutions(readings[0].node, sets.reduce(SetCompare::union))
    }

    /** The solution set of a statement in one unknown, when the grader can compute it exactly. */
    private fun solutions(st: Statement, v: String): RealSet? = when (st) {
        is Statement.Relation -> PolySolve.solutionSet(st, v)
        is Statement.AnyOf -> st.relations.map { PolySolve.solutionSet(it, v) ?: return null }.reduce(SetCompare::union)
        else -> null
    }

    /** True when [next] follows from [prev] (same value on the domain, or the same solutions). */
    fun follows(prev: Line, next: Line, v: String, domain: Map<String, VarRange>): Boolean = when {
        prev is Line.Expression && next is Line.Expression -> Equivalence.check(prev.expr, next.expr, domain).isEquivalent
        prev is Line.Rel && next is Line.Solutions -> Grader.concludes(prev.statement, v, next.set)
        prev is Line.Solutions && next is Line.Solutions -> SetCompare.equal(prev.set, next.set)
        prev is Line.Rel && next is Line.Rel -> relationsAgree(prev.statement, next.statement, v, domain)
        else -> false
    }

    private fun relationsAgree(a: Statement, b: Statement, v: String, domain: Map<String, VarRange>): Boolean {
        if (a is Statement.Relation && b is Statement.Relation && StepVerifier.sameRelation(a, b, domain) == null) return true
        if (a is Statement.AllOf && b is Statement.AllOf) {
            return StepVerifier.verify(Step("grade.line", a, b, Message("grade.check"), Transform.Rewrite), domain) == null
        }
        val sa = solutions(a, v)
        val sb = solutions(b, v)
        if (sa != null && sb != null) return SetCompare.equal(sa, sb)
        if (sb != null) return Grader.concludes(a, v, sb)
        if (sa != null) return Grader.concludes(b, v, sa)
        return false
    }

    /** Distance to the goal (smaller is closer); a valid line that increases it makes no progress. */
    fun measure(line: Line, goal: Goal, v: String): Int {
        val n = line.node
        return when (goal) {
            Goal.SOLVE -> if (line is Line.Solutions) 0 else Nodes.walk(n).count { it is VarNode && it.name == v }
            Goal.SIMPLIFY -> Nodes.size(n)
            Goal.EXPAND -> Nodes.walk(n).count {
                it is BinaryNode &&
                    it.op == BinOp.MUL &&
                    (Nodes.isSumGroup(it.left) || Nodes.isSumGroup(it.right)) ||
                    it is BinaryNode &&
                    it.op == BinOp.POW &&
                    Nodes.isSumGroup(it.left) ||
                    it is NegNode &&
                    Nodes.isSumGroup(it.operand)
            }
            Goal.FACTOR -> Nodes.terms(Nodes.strip(n)).size
        }
    }

    /** Text without spaces, to recognise a line copied again. */
    fun key(text: String): String = text.filterNot { it.isWhitespace() }
}
