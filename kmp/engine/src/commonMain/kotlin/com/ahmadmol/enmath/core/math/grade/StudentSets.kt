package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOp
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statements

/** A student's one-variable answer read as a set. */
internal sealed interface SetRead {
    data class Ok(val set: RealSet) : SetRead

    /**
     * Conditions separated by commas (`x > 1, x > 3`) whose two readings, "and" and "or", are different meaningful
     * sets: the student is asked which one is meant (rule CONNECTIVES).
     */
    data class Ambiguous(val and: RealSet, val or: RealSet) : SetRead
    data object No : SetRead
}

/**
 * Reading of a solution-set answer (GRADING_POLICY.md, rules SET-NOTATION and CONNECTIVES), on top of
 * [Statements.realSet]:
 * - set operations: `ℝ − {1}` (also typed `ℝ\{1}`, `R − {1}`), `A ∪ B`, `A ∩ B`; `R` alone is `ℝ`;
 * - conditions: `x ≠ 1` (ℝ − {1}), `3 ≥ x > 1` (a double inequality read from the other side), `x ∈ ℝ − {1}`;
 * - a list separated by commas or semicolons: values and equalities form a union (`x = 1, x = 2`); conditions form an
 *   intersection when that is the only meaningful reading (`x > 0, x ≠ 1`; `x ≠ 1, x ≠ 2`), a union when the
 *   intersection is empty (`x < 1, x > 3`), and are ambiguous otherwise.
 */
internal object StudentSets {
    fun read(node: Node, v: String): SetRead {
        val b = Forms.setBody(node)
        return try {
            when (b) {
                is TupleNode -> if (b.parenthesised) SetRead.No else list(b.items, v)
                is SystemNode -> list(b.items, v)
                else -> single(b, v)?.let { SetRead.Ok(it) } ?: SetRead.No
            }
        } catch (_: NotAnExpressionException) {
            SetRead.No
        } catch (_: ArithmeticException) {
            SetRead.No
        }
    }

    fun set(node: Node, v: String): RealSet? = (read(node, v) as? SetRead.Ok)?.set

    /** True for a condition on the unknown (`x > 1`, `x ≠ 2`, `1 < x ≤ 3`); false for values, equalities and sets. */
    fun isCondition(node: Node): Boolean {
        val b = Forms.setBody(node)
        return b is RelationNode && b.ops.any { it != RelOp.EQ && it != RelOp.IN }
    }

    private fun list(items: List<Node>, v: String): SetRead {
        val sets = items.map { single(Forms.setBody(it), v) ?: return SetRead.No }
        val or = sets.reduce(SetCompare::union)
        if (items.size < 2 || !items.all(::isCondition)) return SetRead.Ok(or)
        val and = sets.drop(1).fold(sets[0] as RealSet?) { acc, s -> acc?.let { SetCompare.intersect(it, s) } } ?: return SetRead.Ok(or)
        return when {
            SetCompare.equal(and, or) -> SetRead.Ok(and)
            // A list of conditions never means ℝ or ∅: the other reading is the one meant.
            SetCompare.equal(or, RealSet.All) && !SetCompare.equal(and, RealSet.All) -> SetRead.Ok(and)
            SetCompare.equal(and, RealSet.Empty) && !SetCompare.equal(or, RealSet.Empty) -> SetRead.Ok(or)
            else -> SetRead.Ambiguous(and, or)
        }
    }

    private fun isVar(n: Node, v: String) = (n as? VarNode)?.name == v

    /** `ℝ`, `R`, `∅`, `{…}`, intervals and their unions, intersections and differences. */
    private fun setLike(n: Node, v: String): Boolean = when (n) {
        is GroupNode -> n.open == '(' && setLike(n.inner, v)
        is ConstNode -> n.constant == MathConst.REALS || n.constant == MathConst.EMPTY_SET
        is VarNode -> n.name == "R" && v != "R"
        is SetNode, is IntervalNode, is SetOpNode -> true
        is BinaryNode -> n.op == BinOp.SUB && setLike(n.left, v) && setLike(n.right, v)
        else -> false
    }

    private fun single(n: Node, v: String): RealSet? = (if (setLike(n, v)) algebra(n, v) else other(n, v))?.takeIf(::closed)

    private fun algebra(n: Node, v: String): RealSet? = when (n) {
        is GroupNode -> algebra(n.inner, v)
        is VarNode -> RealSet.All
        is SetOpNode -> {
            val l = if (setLike(n.left, v)) algebra(n.left, v) else other(n.left, v)
            val r = if (setLike(n.right, v)) algebra(n.right, v) else other(n.right, v)
            if (l == null || r == null) {
                null
            } else if (n.op == SetOp.UNION) {
                SetCompare.union(l, r)
            } else {
                SetCompare.intersect(l, r)
            }
        }
        is BinaryNode -> {
            val l = algebra(n.left, v)
            val r = algebra(n.right, v)
            if (l == null || r == null) null else SetCompare.difference(l, r)
        }
        else -> Statements.realSet(n, v)
    }

    private fun other(n: Node, v: String): RealSet? {
        if (n !is RelationNode) return Statements.realSet(n, v)
        if (n.ops.size == 1) {
            val (l, r) = n.operands
            val op = n.ops[0]
            if (op == RelOp.IN && isVar(l, v)) return if (setLike(r, v)) algebra(r, v) else Statements.realSet(r, v)
            if (op == RelOp.NE) {
                val other = when {
                    isVar(l, v) -> r
                    isVar(r, v) -> l
                    else -> return null
                }
                val point = Statements.realSet(other, v) as? RealSet.Finite ?: return null
                return SetCompare.complement(point)
            }
        }
        if (n.ops.size == 2 && isVar(n.operands[1], v) && n.ops.all { it == RelOp.GT || it == RelOp.GE }) {
            // 3 ≥ x > 1 is 1 < x ≤ 3.
            val reversed = RelationNode(
                n.ops.reversed().map { it.flipped() },
                n.operands.reversed(),
                n.span
            )
            return Statements.realSet(reversed, v)
        }
        return Statements.realSet(n, v)
    }

    private fun closed(s: RealSet): Boolean = when (s) {
        RealSet.Empty, RealSet.All -> true
        is RealSet.Finite -> s.values.all { it.variables().isEmpty() }
        is RealSet.Union -> s.points.all { it.variables().isEmpty() } &&
            s.intervals.all { iv -> listOf(iv.low, iv.high).all { b -> b !is Bound.Finite || b.value.variables().isEmpty() } }
    }
}
