package com.ahmadmol.enmath.core.math.steps

import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOp
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet

/**
 * Turns parsed nodes into statements and answer sets:
 * - `2x + 3 = 7` → [Statement.Relation] (raw sides, domain kept);
 * - `1 < x ≤ 3` → [Statement.AllOf] of two relations; systems (`;` or new lines) and `x+y=3, x−y=1` → [Statement.AllOf];
 * - `]1, 3] ∪ {5}`, `{−1, 2}`, `ℝ`, `∅`, `x = 2` → [RealSet] for answers.
 */
object Statements {
    fun relation(node: Node): Statement? = when (node) {
        is RelationNode -> {
            val rels = node.ops.indices.map { i ->
                Statement.Relation(ExprBuilder.build(node.operands[i]), node.ops[i], ExprBuilder.build(node.operands[i + 1]))
            }
            if (rels.any { it.op == RelOp.IN }) {
                null
            } else if (rels.size == 1) {
                rels[0]
            } else {
                Statement.AllOf(rels)
            }
        }
        is SystemNode -> all(node.items)
        is TupleNode -> if (!node.parenthesised) all(node.items) else null
        else -> null
    }

    private fun all(items: List<Node>): Statement? {
        val rels = items.map { relation(it) ?: return null }.flatMap {
            when (it) {
                is Statement.Relation -> listOf(it)
                is Statement.AllOf -> it.relations
                else -> return null
            }
        }
        return Statement.AllOf(rels)
    }

    /**
     * A one-variable answer as a set. Accepts set notation, intervals and unions, `ℝ`, `∅`, a single value, a
     * comma list of values, `x = a` / `x ∈ I`, `x < a`-style inequalities (as intervals). Null when not a set.
     */
    fun realSet(node: Node, variable: String = "x"): RealSet? = try {
        set(node, variable)
    } catch (_: NotAnExpressionException) {
        null
    }

    private fun value(n: Node): Expr = Simplifier.simplify(ExprBuilder.build(n))

    private fun bound(n: Node, closed: Boolean, low: Boolean): Bound {
        val inner = (n as? GroupNode)?.inner ?: n
        val inf = when {
            inner is ConstNode && inner.constant == MathConst.INFINITY -> if (low) Bound.NegInf else Bound.PosInf
            inner is PlusNode && (inner.operand as? ConstNode)?.constant == MathConst.INFINITY -> Bound.PosInf
            inner is NegNode && (inner.operand as? ConstNode)?.constant == MathConst.INFINITY -> Bound.NegInf
            else -> null
        }
        return inf ?: Bound.Finite(value(n), closed)
    }

    private fun set(node: Node, v: String): RealSet? = when (node) {
        is ConstNode -> when (node.constant) {
            MathConst.REALS -> RealSet.All
            MathConst.EMPTY_SET -> RealSet.Empty
            else -> RealSet.Finite(listOf(value(node)))
        }
        is SetNode -> if (node.elements.isEmpty()) {
            RealSet.Empty
        } else {
            RealSet.Finite(
                node.elements.map(::value).distinct().sortedBy(::numeric)
            )
        }
        is IntervalNode -> RealSet.Union(listOf(Interval(bound(node.low, node.lowClosed, true), bound(node.high, node.highClosed, false))))
        is SetOpNode -> {
            val l = set(node.left, v) ?: return null
            val r = set(node.right, v) ?: return null
            if (node.op == SetOp.UNION) union(l, r) else null
        }
        is TupleNode -> if (node.parenthesised) null else RealSet.Finite(node.items.map(::value).distinct().sortedBy(::numeric))
        is RelationNode -> fromRelation(node, v)
        else -> RealSet.Finite(listOf(value(node)))
    }

    private fun numeric(e: Expr): java.math.BigDecimal =
        com.ahmadmol.enmath.core.math.expr.Evaluator.evalOrNull(e) ?: java.math.BigDecimal.ZERO

    private fun union(a: RealSet, b: RealSet): RealSet {
        fun parts(s: RealSet): Pair<List<Interval>, List<Expr>> = when (s) {
            RealSet.Empty -> emptyList<Interval>() to emptyList()
            RealSet.All -> listOf(Interval(Bound.NegInf, Bound.PosInf)) to emptyList()
            is RealSet.Finite -> emptyList<Interval>() to s.values
            is RealSet.Union -> s.intervals to s.points
        }
        val (ia, pa) = parts(a)
        val (ib, pb) = parts(b)
        val intervals = ia + ib
        val points = (pa + pb).distinct()
        return if (intervals.isEmpty()) RealSet.Finite(points) else RealSet.Union(intervals, points)
    }

    /** `x = 3`, `x ∈ ]1, 2]`, `x > 2`, `1 < x ≤ 3` read as sets. */
    private fun fromRelation(node: RelationNode, v: String): RealSet? {
        val isVar = { n: Node -> (n as? com.ahmadmol.enmath.core.math.ast.VarNode)?.name == v }
        if (node.ops.size == 1) {
            val (l, r) = node.operands
            val op = node.ops[0]
            if (op == RelOp.IN && isVar(l)) return set(r, v)
            val (other, rel) = when {
                isVar(l) -> r to op
                isVar(r) -> l to op.flipped()
                else -> return null
            }
            val b = value(other)
            return when (rel) {
                RelOp.EQ -> RealSet.Finite(listOf(b))
                RelOp.LT -> RealSet.Union(listOf(Interval(Bound.NegInf, Bound.Finite(b, false))))
                RelOp.LE -> RealSet.Union(listOf(Interval(Bound.NegInf, Bound.Finite(b, true))))
                RelOp.GT -> RealSet.Union(listOf(Interval(Bound.Finite(b, false), Bound.PosInf)))
                RelOp.GE -> RealSet.Union(listOf(Interval(Bound.Finite(b, true), Bound.PosInf)))
                else -> null
            }
        }
        if (node.ops.size == 2 && isVar(node.operands[1])) {
            val (o1, o2) = node.ops
            val lowClosed = o1 == RelOp.LE
            val highClosed = o2 == RelOp.LE
            if (o1 !in setOf(RelOp.LT, RelOp.LE) || o2 !in setOf(RelOp.LT, RelOp.LE)) return null
            return RealSet.Union(
                listOf(Interval(Bound.Finite(value(node.operands[0]), lowClosed), Bound.Finite(value(node.operands[2]), highClosed)))
            )
        }
        return null
    }
}
