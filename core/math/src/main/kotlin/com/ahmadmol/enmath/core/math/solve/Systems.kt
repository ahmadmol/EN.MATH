package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigInteger

/**
 * جملة معادلتين (2×2, by substitution or elimination) and three equations in three unknowns (elimination), with
 * exact rational arithmetic. Every step rewrites the whole system; the verifier checks each rewrite by ranks.
 */
internal object Systems {
    data class Row(val a: List<Rational>, val b: Rational) {
        operator fun times(k: Rational) = Row(a.map { it * k }, b * k)
        operator fun plus(o: Row) = Row(a.zip(o.a).map { (x, y) -> x + y }, b + o.b)
        val zeroLeft: Boolean get() = a.all { it.isZero }

        /** Integer coefficients without a common factor, first non-zero coefficient positive. */
        fun primitive(): Row {
            val all = a + b
            val l = X.lcmDen(all)
            var r = this * Rational.of(l)
            val g = (r.a + r.b).filter { !it.isZero }.fold(BigInteger.ZERO) { acc, x -> acc.gcd(x.num) }
            if (g.signum() != 0 && g != BigInteger.ONE) r = r * Rational.of(BigInteger.ONE, g)
            val first = r.a.firstOrNull { !it.isZero } ?: r.b
            return if (first.signum < 0) r * Rational.MINUS_ONE else r
        }
    }

    fun relation(r: Row, vars: List<String>): Relation {
        val terms = vars.indices.filter { !r.a[it].isZero }.map { Simplifier.mul(Expr.Num(r.a[it]), Expr.Var(vars[it])) }
        val lhs = when (terms.size) {
            0 -> Expr.Mul(listOf(Expr.ZERO, Expr.Var(vars[0])))
            1 -> terms[0]
            else -> Expr.Add(terms)
        }
        return Relation(lhs, RelOp.EQ, Expr.Num(r.b))
    }

    private fun row(rel: Relation, vars: List<String>): Row {
        if (rel.op != RelOp.EQ) unsupported("system")
        var rest: Expr = Algebra.expand(X.s(rel.difference))
        val a = ArrayList<Rational>()
        for (v in vars) {
            val c = Algebra.coefficients(rest, v) ?: unsupported("system")
            if (c.size > 2) unsupported("system")
            a += (c.getOrElse(1) { Expr.ZERO } as? Expr.Num)?.value ?: unsupported("system")
            rest = c[0]
        }
        val k = (X.s(rest) as? Expr.Num)?.value ?: unsupported("system")
        return Row(a, -k)
    }

    private class State(val w: Work, val vars: List<String>) {
        var rels: List<Relation> = emptyList()

        fun all() = Statement.AllOf(rels)

        fun set(rule: String, next: List<Relation>, vararg args: Pair<String, String>) {
            val before = all()
            val after = Statement.AllOf(next)
            if (before.text() != after.text()) w.add(rule, before, after, Transform.Rewrite, *args)
            rels = next
        }
    }

    fun solve(sys: Statement.AllOf, method: Method?, w: Work): Statement.Points {
        val vars = sys.relations.flatMap { it.lhs.variables() + it.rhs.variables() }.distinct().sorted()
        val n = vars.size
        if (n !in 2..3 || sys.relations.size != n) unsupported("system_size")
        val rows = sys.relations.map { row(it, vars) }
        val st = State(w, vars)
        st.rels = sys.relations
        st.set("system.normalize", rows.map { relation(it, vars) })
        val chosen = method ?: if (n == 2) Method.SUBSTITUTION else Method.ELIMINATION
        val result = when {
            chosen == Method.SUBSTITUTION && n == 2 -> substitution(rows, st)
            chosen == Method.ELIMINATION && n == 2 -> elimination2(rows, st)
            chosen == Method.ELIMINATION && n == 3 -> elimination3(rows, st)
            else -> unsupported("method", "method" to chosen.id)
        }
        w.add(
            when {
                result.infinite -> "system.infinite"
                result.points.isEmpty() -> "system.none"
                else -> "system.solution"
            },
            sys,
            result,
            Transform.Conclude
        )
        return result
    }

    private fun points(vars: List<String>, values: Map<String, Rational>) =
        Statement.Points(vars, listOf(vars.associateWith { Expr.Num(values.getValue(it)) as Expr }))

    /** Runs the first-degree steps on one equation of the system, keeping the other relations. */
    private fun solveInSystem(st: State, index: Int, v: String): Linear.End {
        val sub = Work()
        val end = Linear.steps(st.rels[index], v, sub)
        for (s in sub.steps) {
            val next = st.rels.toMutableList().also { it[index] = s.after as Relation }
            val before = st.all()
            st.rels = next
            st.w.steps += Step("system.solve_one", before, st.all(), s.explanation, Transform.Rewrite)
        }
        return end
    }

    private fun degenerate(end: Linear.End.Constant, vars: List<String>) = Statement.Points(vars, emptyList(), infinite = end.holds)

    private fun substitution(rows: List<Row>, st: State): Statement.Points {
        val vars = st.vars
        // Prefer a coefficient ±1 to isolate (textbook practice), else the smallest one.
        val candidates = (0..1).flatMap { i -> (0..1).map { j -> i to j } }.filter { (i, j) -> !rows[i].a[j].isZero }
        if (candidates.isEmpty()) unsupported("system")
        val (i, j) = candidates.minBy { (i, j) -> rows[i].a[j].abs().let { if (it.isOne) Rational.ZERO else it } }
        val k = 1 - j
        val o = 1 - i
        val xj = Expr.Var(vars[j])
        val xk = Expr.Var(vars[k])
        val e = X.s(Simplifier.div(Simplifier.sub(Expr.Num(rows[i].b), Simplifier.mul(Expr.Num(rows[i].a[k]), xk)), Expr.Num(rows[i].a[j])))
        val iso = Relation(xj, RelOp.EQ, e)
        st.set("system.isolate", st.rels.toMutableList().also { it[i] = iso }, "v" to vars[j], "n" to (i + 1).toString())
        val terms = ArrayList<Expr>()
        for (idx in 0..1) {
            val c = rows[o].a[idx]
            if (c.isZero) continue
            terms += if (idx == j) Expr.Mul(listOf(Expr.Num(c), e)) else Simplifier.mul(Expr.Num(c), xk)
        }
        val lhs = if (terms.size == 1) terms[0] else Expr.Add(terms)
        st.set("system.substitute", st.rels.toMutableList().also { it[o] = Relation(lhs, RelOp.EQ, Expr.Num(rows[o].b)) }, "v" to vars[j])
        return when (val end = solveInSystem(st, o, vars[k])) {
            is Linear.End.Constant -> degenerate(end, vars)
            is Linear.End.Isolated -> {
                val vk = (X.s(end.relation.rhs) as Expr.Num).value
                val vj = (X.s(e.substitute(vars[k], Expr.Num(vk))) as Expr.Num).value
                val values = mapOf(vars[k] to vk, vars[j] to vj)
                st.set(
                    "system.back_substitute",
                    vars.map { Relation(Expr.Var(it), RelOp.EQ, Expr.Num(values.getValue(it))) },
                    "v" to vars[k],
                    "value" to Fmt.t(vk),
                    "u" to vars[j]
                )
                points(vars, values)
            }
        }
    }

    private fun elimination2(rows0: List<Row>, st: State): Statement.Points {
        val vars = st.vars
        val rows = rows0.map { it.primitive() }
        st.set("system.integer_coefficients", rows.map { relation(it, vars) })
        // Eliminate the variable whose coefficients give the smallest multipliers.
        val j = (0..1).filter { !rows[0].a[it].isZero && !rows[1].a[it].isZero }.minByOrNull { idx ->
            val l = lcm(rows[0].a[idx].num.abs(), rows[1].a[idx].num.abs())
            l / rows[0].a[idx].num.abs() + l / rows[1].a[idx].num.abs()
        }
        if (j == null) {
            // One equation already lacks a variable: solve it directly.
            return substitution(rows, st)
        }
        val a1 = rows[0].a[j]
        val a2 = rows[1].a[j]
        val l = lcm(a1.num.abs(), a2.num.abs())
        val k1 = Rational.of(l / a1.num.abs())
        val k2 = Rational.of(l / a2.num.abs()) * Rational.of((-(a1.signum * a2.signum)).toLong())
        val r1 = rows[0] * k1
        val r2 = rows[1] * k2
        st.set("system.multiply", listOf(relation(r1, vars), relation(r2, vars)), "k1" to Fmt.t(k1), "k2" to Fmt.t(k2), "v" to vars[j])
        val sum = r1 + r2
        st.set("system.add", listOf(relation(r1, vars), relation(sum, vars)), "v" to vars[j])
        val k = 1 - j
        return when (val end = solveInSystem(st, 1, vars[k])) {
            is Linear.End.Constant -> degenerate(end, vars)
            is Linear.End.Isolated -> {
                val vk = (X.s(end.relation.rhs) as Expr.Num).value
                val vj = (rows[0].b - rows[0].a[k] * vk) / rows[0].a[j]
                val values = mapOf(vars[k] to vk, vars[j] to vj)
                st.set(
                    "system.back_substitute",
                    vars.map { Relation(Expr.Var(it), RelOp.EQ, Expr.Num(values.getValue(it))) },
                    "v" to vars[k],
                    "value" to Fmt.t(vk),
                    "u" to vars[j]
                )
                points(vars, values)
            }
        }
    }

    private fun lcm(a: BigInteger, b: BigInteger): BigInteger = a / a.gcd(b) * b

    private fun elimination3(rows0: List<Row>, st: State): Statement.Points {
        val vars = st.vars
        val n = 3
        val rows = rows0.map { it.primitive() }.toMutableList()
        st.set("system.integer_coefficients", rows.map { relation(it, vars) })
        var pivotRow = 0
        val pivots = ArrayList<Int>()
        for (c in 0 until n) {
            val candidates = (pivotRow until n).filter { !rows[it].a[c].isZero }
            if (candidates.isEmpty()) continue
            val p = candidates.minBy { rows[it].a[c].abs().let { a -> if (a.isOne) Rational.ZERO else a } }
            if (p != pivotRow) {
                val t = rows[p]
                rows[p] = rows[pivotRow]
                rows[pivotRow] = t
            }
            val pr = rows[pivotRow]
            var changed = false
            for (r in pivotRow + 1 until n) {
                val a = rows[r].a[c]
                if (a.isZero) continue
                rows[r] = (rows[r] * pr.a[c] + pr * (-a)).primitive()
                changed = true
            }
            if (changed) st.set("system.eliminate", rows.map { relation(it, vars) }, "v" to vars[c], "n" to (pivotRow + 1).toString())
            pivots += c
            pivotRow++
            if (pivotRow == n) break
        }
        if (rows.any { it.zeroLeft && !it.b.isZero }) return Statement.Points(vars, emptyList())
        if (pivots.size < n) return Statement.Points(vars, emptyList(), infinite = true)
        // Back substitution, last equation first.
        val values = HashMap<String, Rational>()
        for (r in n - 1 downTo 0) {
            val row = rows[r]
            val c = pivots[r]
            var rhs = row.b
            for (k in c + 1 until n) rhs -= row.a[k] * values.getValue(vars[k])
            values[vars[c]] = rhs / row.a[c]
            val shown = rows.indices.map { idx ->
                val col = pivots[idx]
                if (values.containsKey(
                        vars[col]
                    )
                ) {
                    Relation(Expr.Var(vars[col]), RelOp.EQ, Expr.Num(values.getValue(vars[col])))
                } else {
                    relation(rows[idx], vars)
                }
            }
            st.set("system.back_substitute3", shown, "v" to vars[c], "value" to Fmt.t(values.getValue(vars[c])))
        }
        st.set("system.order", vars.map { Relation(Expr.Var(it), RelOp.EQ, Expr.Num(values.getValue(it))) })
        return points(vars, values)
    }
}
