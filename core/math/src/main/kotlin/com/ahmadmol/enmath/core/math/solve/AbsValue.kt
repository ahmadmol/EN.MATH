package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform

/** القيمة المطلقة: `|ax + b| op c` (after isolating the absolute value): split into two cases or a double inequality. */
internal object AbsValue {
    fun applies(rel: Relation, v: String): Boolean = X.hasFn(rel.lhs, v, Func.ABS) || X.hasFn(rel.rhs, v, Func.ABS)

    private fun atoms(e: Expr, v: String, out: MutableSet<Expr> = LinkedHashSet()): MutableSet<Expr> {
        when (e) {
            is Expr.Fn -> {
                if (e.fn == Func.ABS && e.contains(v)) out += e
                e.args.forEach { atoms(it, v, out) }
            }
            is Expr.Pow -> {
                atoms(e.base, v, out)
                atoms(e.exp, v, out)
            }
            is Expr.Add -> e.terms.forEach { atoms(it, v, out) }
            is Expr.Mul -> e.factors.forEach { atoms(it, v, out) }
            else -> Unit
        }
        return out
    }

    fun solve(rel: Relation, v: String, w: Work): RealSet {
        val found = atoms(X.s(rel.lhs), v) + atoms(X.s(rel.rhs), v)
        if (found.size != 1) unsupported("form")
        val atom = found.first() as Expr.Fn
        val inner = atom.arg
        if (!Linear.isLinear(Relation(inner, RelOp.EQ, Expr.ZERO), v) || X.poly(inner, v)?.degree != 1) unsupported("form")
        val end = Linear.isolateAtom(rel, atom, v, w, "abs") ?: unsupported("form")
        val set = when (end) {
            is Linear.End.Constant -> if (end.holds) RealSet.All else RealSet.Empty
            is Linear.End.Isolated -> isolated(end.relation, inner, v, w)
        }
        w.finish("abs.solution", set, v, listOf(rel))
        return set
    }

    private fun isolated(r: Relation, a: Expr, v: String, w: Work): RealSet {
        val c = X.s(r.rhs)
        val sc = X.sign(c)
        val op = r.op
        if (sc < 0 || (sc == 0 && (op == RelOp.LT || op == RelOp.GE))) {
            val all = op == RelOp.GT || op == RelOp.GE || op == RelOp.NE
            val set = if (all) RealSet.All else RealSet.Empty
            // The conclusion is said in words (mn-06): no number satisfies it, or every real number does.
            val key = (if (sc < 0) "abs.negative" else "abs.zero") + if (all) "_all" else ""
            w.finish(key, set, v, listOf(r), "c" to Fmt.t(c), "x" to v, "rel" to Fmt.rel(r))
            return set
        }
        val mc = X.s(Simplifier.neg(c))
        if (sc == 0) {
            val next = Relation(a, if (op == RelOp.GT || op == RelOp.NE) RelOp.NE else RelOp.EQ, Expr.ZERO)
            w.add("abs.zero_split", r, next, Transform.Recompute(SolveChecks.ABS))
            return Linear.solve(next, v, w, conclude = false)
        }
        val (split, isAll) = when (op) {
            RelOp.EQ -> listOf(Relation(a, RelOp.EQ, c), Relation(a, RelOp.EQ, mc)) to false
            RelOp.LT -> listOf(Relation(a, RelOp.GT, mc), Relation(a, RelOp.LT, c)) to true
            RelOp.LE -> listOf(Relation(a, RelOp.GE, mc), Relation(a, RelOp.LE, c)) to true
            RelOp.GT -> listOf(Relation(a, RelOp.LT, mc), Relation(a, RelOp.GT, c)) to false
            RelOp.GE -> listOf(Relation(a, RelOp.LE, mc), Relation(a, RelOp.GE, c)) to false
            else -> unsupported("form")
        }
        val splitStatement: Statement = if (isAll) Statement.AllOf(split) else Statement.AnyOf(split)
        val rule = when (op) {
            RelOp.EQ -> "abs.split_equation"
            RelOp.LT, RelOp.LE -> "abs.split_less"
            else -> "abs.split_greater"
        }
        val strict = op == RelOp.LT || op == RelOp.GT
        w.add(
            rule,
            r,
            splitStatement,
            Transform.Recompute(SolveChecks.ABS),
            "c" to Fmt.t(c),
            "a" to Fmt.t(a),
            "op" to op.symbol,
            "lop" to if (op == RelOp.EQ) {
                "="
            } else if (strict) {
                "<"
            } else {
                "≤"
            }
        )
        val solved = split.map { Linear.direct(it, v) }
        val solvedStatement: Statement = if (isAll) Statement.AllOf(solved) else Statement.AnyOf(solved)
        w.add(
            if (op ==
                RelOp.EQ
            ) {
                "abs.solve_each"
            } else {
                "abs.solve_each_inequality"
            },
            splitStatement,
            solvedStatement,
            Transform.Recompute(SolveChecks.EACH)
        )
        val sets = solved.map { Sets.ray(it.op, it.rhs) }
        return if (isAll) sets.reduce(Sets::intersect) else Sets.union(sets)
    }
}
