package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Exact solution sets of polynomial relations in one variable with rational coefficients, for the grader's own
 * comparisons (it does not depend on the solvers). Supported when every real root is rational, or the degree is 2
 * (roots by the discriminant); null otherwise. The result is checked by the caller where it matters.
 */
internal object PolySolve {
    private val MC = MathContext(50, RoundingMode.HALF_EVEN)

    fun roots(p: UPoly): List<Expr>? {
        if (p.degree <= 0) return emptyList()
        val rational = p.rationalRoots()
        if (rational.size == p.realRootCount()) return rational.map { Expr.Num(it) }
        if (p.degree == 2) {
            val a = p[2]
            val b = p[1]
            val c = p[0]
            val delta = b * b - Rational.of(4) * a * c
            if (delta.signum < 0) return emptyList()
            val sq = Simplifier.pow(Expr.Num(delta), Expr.HALF)
            val twoA = Expr.Num(Rational.of(2) * a)
            val r1 = Simplifier.div(Simplifier.sub(Expr.Num(-b), sq), twoA)
            val r2 = Simplifier.div(Simplifier.add(Expr.Num(-b), sq), twoA)
            return listOf(r1, r2).sortedBy { Evaluator.eval(it, emptyMap(), MC) }
        }
        return null
    }

    fun solutionSet(r: Statement.Relation, v: String): RealSet? {
        val d = Simplifier.simplify(r.difference)
        if (d.variables().any { it != v }) return null
        val p = UPoly.from(d, v) ?: return null
        if (p.isZero) return if (r.op in setOf(RelOp.EQ, RelOp.LE, RelOp.GE)) RealSet.All else RealSet.Empty
        val roots = roots(p) ?: return null
        val values = roots.map { Evaluator.eval(it, emptyMap(), MC) }
        fun holds(x: BigDecimal): Boolean {
            val y = p.c.foldRight(BigDecimal.ZERO) { a, acc -> acc.multiply(x, MC).add(a.toBigDecimal(MC), MC) }
            val s = if (y.abs() < BigDecimal("1e-40")) 0 else y.signum()
            return when (r.op) {
                RelOp.EQ -> s == 0
                RelOp.NE -> s != 0
                RelOp.LT -> s < 0
                RelOp.LE -> s <= 0
                RelOp.GT -> s > 0
                RelOp.GE -> s >= 0
                RelOp.IN -> false
            }
        }
        if (r.op == RelOp.EQ) return if (roots.isEmpty()) RealSet.Empty else RealSet.Finite(roots)
        // Pieces: gap 0, root 0, gap 1, root 1, …, gap k (even index = open gap, odd index = a root).
        val pieces = ArrayList<Boolean>()
        if (values.isEmpty()) {
            pieces += holds(BigDecimal.ZERO)
        } else {
            pieces += holds(values.first().subtract(BigDecimal.ONE))
            for (i in values.indices) {
                pieces += holds(values[i])
                val next = if (i + 1 <
                    values.size
                ) {
                    values[i].add(values[i + 1]).divide(BigDecimal(2), MC)
                } else {
                    values[i].add(BigDecimal.ONE)
                }
                pieces += holds(next)
            }
        }
        val intervals = ArrayList<Interval>()
        val points = ArrayList<Expr>()
        var i = 0
        while (i < pieces.size) {
            if (!pieces[i]) {
                i++
                continue
            }
            var j = i
            while (j + 1 < pieces.size && pieces[j + 1]) j++
            if (i == j && i % 2 == 1) {
                points += roots[i / 2]
            } else {
                val low = when {
                    i == 0 -> Bound.NegInf
                    i % 2 == 1 -> Bound.Finite(roots[i / 2], true)
                    else -> Bound.Finite(roots[i / 2 - 1], false)
                }
                val high = when {
                    j == pieces.size - 1 -> Bound.PosInf
                    j % 2 == 1 -> Bound.Finite(roots[j / 2], true)
                    else -> Bound.Finite(roots[j / 2], false)
                }
                intervals += Interval(low, high)
            }
            i = j + 1
        }
        return when {
            intervals.isEmpty() && points.isEmpty() -> RealSet.Empty
            intervals.size == 1 && intervals[0].low == Bound.NegInf && intervals[0].high == Bound.PosInf -> RealSet.All
            intervals.isEmpty() -> RealSet.Finite(points)
            else -> RealSet.Union(intervals, points)
        }
    }
}
