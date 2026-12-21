package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.LinearCheck
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigInteger

/**
 * جملة معادلتين (2×2, by substitution or elimination) and three equations in three unknowns (elimination), with
 * exact rational arithmetic, as the textbook writes them: every row operation is its own row («نطرح المعادلة (1)
 * من المعادلة (2)»), a value found is put back into an equation by name. Every step rewrites the whole system; the
 * verifier checks each rewrite by ranks. Without a method, substitution is used when a coefficient is ±1 and
 * elimination otherwise.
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

        fun replace(index: Int, r: Relation): List<Relation> = rels.toMutableList().also { it[index] = r }
    }

    fun solve(sys: Statement.AllOf, method: Method?, w: Work): Statement.Points {
        val vars = sys.relations.flatMap { it.lhs.variables() + it.rhs.variables() }.distinct().sorted()
        val n = vars.size
        if (n !in 2..3 || sys.relations.size != n) unsupported("system_size")
        val rows = sys.relations.map { row(it, vars) }
        val st = State(w, vars)
        st.rels = sys.relations
        st.set("system.normalize", rows.map { relation(it, vars) })
        val unitCoefficient = rows.any { r -> r.primitive().a.any { it.abs().isOne } }
        val chosen = method ?: if (n == 2 && unitCoefficient) Method.SUBSTITUTION else Method.ELIMINATION
        val result = when {
            chosen == Method.SUBSTITUTION && n == 2 -> substitution(rows, st)
            chosen == Method.ELIMINATION && n == 2 -> elimination2(rows, st)
            chosen == Method.ELIMINATION && n == 3 -> elimination3(rows, st)
            else -> unsupported("method", "method" to chosen.id)
        }
        val rule = when {
            result.infinite -> "system.infinite"
            result.points.isEmpty() -> "system.none"
            else -> "system.solution"
        }
        // The answer follows the last rows (x = 1, y = 2), as the student writes it.
        val values = result.points.singleOrNull()
        val candidates = listOfNotNull(
            values?.let { p -> Statement.AllOf(vars.map { Relation(Expr.Var(it), RelOp.EQ, p.getValue(it)) }) },
            st.all(),
            sys
        )
        val before = candidates.first { c ->
            StepVerifier.verify(Step(rule, c, result, Message(rule), Transform.Conclude)) == null ||
                c === sys
        }
        w.add(rule, before, result, Transform.Conclude)
        return result
    }

    private fun points(vars: List<String>, values: Map<String, Rational>) =
        Statement.Points(vars, listOf(vars.associateWith { Expr.Num(values.getValue(it)) as Expr }))

    /** Runs the first-degree steps on one equation of the system, keeping the other relations. */
    private fun solveInSystem(st: State, index: Int, v: String): Linear.End {
        val sub = Work()
        val end = Linear.steps(st.rels[index], v, sub)
        for (s in sub.steps) {
            val next = st.replace(index, s.after as Relation)
            val before = st.all()
            st.rels = next
            st.w.steps += Step("system.solve_one", before, st.all(), s.explanation, Transform.Rewrite)
        }
        return end
    }

    private fun degenerate(end: Linear.End.Constant, vars: List<String>) = Statement.Points(vars, emptyList(), infinite = end.holds)

    /** The row with the known values put in: `x + 2 + 3 = 6` for y = 2, z = 3. */
    private fun substituted(r: Row, values: Map<String, Rational>, vars: List<String>): Relation {
        val terms = vars.indices.filter { !r.a[it].isZero }.map { i ->
            values[vars[i]]?.let { Expr.Num(r.a[i] * it) } ?: Simplifier.mul(Expr.Num(r.a[i]), Expr.Var(vars[i]))
        }
        val lhs = when (terms.size) {
            0 -> Expr.ZERO
            1 -> terms[0]
            else -> Expr.Add(terms)
        }
        return Relation(lhs, RelOp.EQ, Expr.Num(r.b))
    }

    private fun known(values: Map<String, Rational>, vars: List<String>): Array<Pair<String, String>> =
        Fmt.listArgs("values", vars.filter { it in values }.map { "$it = " + Fmt.t(values.getValue(it)) })

    /** Puts the known values into equation [index] and solves it for its last unknown [v]. */
    private fun backSubstitute(st: State, rows: List<Row>, index: Int, values: MutableMap<String, Rational>, v: String) {
        val vars = st.vars
        val rel = substituted(rows[index], values, vars)
        st.set("system.back_substitute_eq", st.replace(index, rel), *known(values, vars), "n" to (index + 1).toString(), "u" to v)
        when (val end = solveInSystem(st, index, v)) {
            is Linear.End.Isolated -> values[v] = (X.s(end.relation.rhs) as Expr.Num).value
            is Linear.End.Constant -> unsupported("system")
        }
    }

    /** `b/a − (c/a)·y` written as the book does: `5 − y`, `(7 − 3x)/2`. */
    private fun isolated(r: Row, j: Int, k: Int, vars: List<String>): Expr {
        val aj = r.a[j]
        val sign = Rational.of(aj.signum.toLong())
        val num = r.b * sign
        val coef = -r.a[k] * sign
        val terms = ArrayList<Expr>()
        if (!num.isZero) terms += Expr.Num(num)
        if (!coef.isZero) terms += Simplifier.mul(Expr.Num(coef), Expr.Var(vars[k]))
        val top = when (terms.size) {
            0 -> Expr.ZERO
            1 -> terms[0]
            else -> Expr.Add(terms)
        }
        val d = aj.abs()
        return when {
            d.isOne -> top
            top is Expr.Add -> Expr.Mul(listOf(top, Expr.Pow(Expr.Num(d), Expr.MINUS_ONE)))
            else -> X.s(Simplifier.div(top, Expr.Num(d)))
        }
    }

    private fun substitution(rows: List<Row>, st: State): Statement.Points {
        val vars = st.vars
        // Prefer a coefficient ±1 to isolate (textbook practice), else the smallest one.
        val candidates = (0..1).flatMap { i -> (0..1).map { j -> i to j } }.filter { (i, j) -> !rows[i].a[j].isZero }
        if (candidates.isEmpty()) unsupported("system")
        val (i, j) = candidates.minBy { (i, j) -> rows[i].a[j].abs().let { if (it.isOne) Rational.ZERO else it } }
        val k = 1 - j
        val o = 1 - i
        val xk = Expr.Var(vars[k])
        val e = isolated(rows[i], j, k, vars)
        val iso = Relation(Expr.Var(vars[j]), RelOp.EQ, e)
        st.set("system.isolate", st.replace(i, iso), "v" to vars[j], "n" to (i + 1).toString())
        val terms = ArrayList<Expr>()
        for (idx in 0..1) {
            val c = rows[o].a[idx]
            if (c.isZero) continue
            terms += if (idx == j) (if (c.isOne) e else Expr.Mul(listOf(Expr.Num(c), e))) else Simplifier.mul(Expr.Num(c), xk)
        }
        val lhs = if (terms.size == 1) terms[0] else Expr.Add(terms)
        st.set("system.substitute", st.replace(o, Relation(lhs, RelOp.EQ, Expr.Num(rows[o].b))), "v" to vars[j], "n" to (o + 1).toString())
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
                    "u" to vars[j],
                    "iso" to iso.text(),
                    "result" to Fmt.t(vj)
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
                val values = linkedMapOf(vars[k] to vk)
                // Put the value back into the first equation, as written before the multiplication.
                st.rels = st.replace(0, relation(rows[0], vars))
                backSubstitute(st, rows, 0, values, vars[j])
                points(vars, values)
            }
        }
    }

    private fun lcm(a: BigInteger, b: BigInteger): BigInteger = a / a.gcd(b) * b

    /**
     * Equation [target] minus a multiple of equation [pivot], so that column [c] vanishes: «نطرح المعادلة (1) من
     * المعادلة (2)», «نطرح من المعادلة (3) المعادلة (1) مضروبةً بـ 2», or both scaled when the ratio is not whole.
     */
    private fun rowOp(st: State, rows: MutableList<Row>, target: Int, pivot: Int, c: Int) {
        val pa = rows[pivot].a[c]
        val ar = rows[target].a[c]
        if (ar.isZero) return
        val q = ar / pa
        val args = arrayListOf("p" to (pivot + 1).toString(), "r" to (target + 1).toString(), "v" to st.vars[c])
        val rule: String
        if (q.isInteger) {
            rows[target] = rows[target] + rows[pivot] * (-q)
            rule = when {
                q.isOne -> "system.subtract"
                q == Rational.MINUS_ONE -> "system.add_rows"
                q.signum > 0 -> "system.subtract_multiple"
                else -> "system.add_multiple"
            }
            args += "k" to Fmt.t(q.abs())
        } else {
            val m = pa.abs()
            val k = ar * Rational.of(pa.signum.toLong())
            rows[target] = rows[target] * m + rows[pivot] * (-k)
            rule = if (k.signum > 0) "system.combine" else "system.combine_add"
            args += "m" to Fmt.t(m)
            args += "k" to Fmt.t(k.abs())
        }
        st.set(rule, rows.map { relation(it, st.vars) }, *args.toTypedArray())
    }

    private fun unique(rows: List<Row>, n: Int): Boolean {
        val m = rows.map { it.a + it.b }
        val (ra, rb) = LinearCheck.ranks(m)
        return ra == n && rb == n
    }

    private fun elimination3(rows0: List<Row>, st: State): Statement.Points {
        val vars = st.vars
        val rows = rows0.map { it.primitive() }.toMutableList()
        st.set("system.integer_coefficients", rows.map { relation(it, vars) })
        if (!unique(rows, 3)) return eliminationGeneral(rows, st)
        // 1. The first equation keeps x, with a coefficient ±1 when one exists; x leaves the other two.
        val p = (0 until 3).filter { !rows[it].a[0].isZero }.minBy { rows[it].a[0].abs().let { a -> if (a.isOne) Rational.ZERO else a } }
        if (p != 0) {
            val t = rows[p]
            rows[p] = rows[0]
            rows[0] = t
            st.set("system.reorder", rows.map { relation(it, vars) }, "n" to (p + 1).toString(), "v" to vars[0])
        }
        for (r in 1..2) rowOp(st, rows, r, 0, 0)
        // 2. Equations (2) and (3) in y and z.
        val values = linkedMapOf<String, Rational>()
        fun unknowns(r: Row) = (1..2).filter { !r.a[it].isZero && vars[it] !in values }
        fun solveRow(i: Int) {
            val u = unknowns(rows[i]).single()
            val end = solveInSystem(st, i, vars[u]) as? Linear.End.Isolated ?: unsupported("system")
            values[vars[u]] = (X.s(end.relation.rhs) as Expr.Num).value
        }
        val single = (1..2).firstOrNull { unknowns(rows[it]).size == 1 }
        val first: Int
        if (single != null) {
            first = single
        } else {
            val c = 1
            val piv = (1..2).minBy { rows[it].a[c].abs().let { a -> if (a.isOne) Rational.ZERO else a } }
            val other = 3 - piv
            rowOp(st, rows, other, piv, c)
            first = other
        }
        solveRow(first)
        val second = 3 - first
        if (unknowns(rows[second]).isNotEmpty()) {
            val u = unknowns(rows[second]).single()
            if (rows[second].a.indices.any { it != u && it != 0 && !rows[second].a[it].isZero }) {
                backSubstitute(st, rows, second, values, vars[u])
            } else {
                solveRow(second)
            }
        }
        // 3. Back into the first equation.
        backSubstitute(st, rows, 0, values, vars[0])
        return points(vars, values)
    }

    /** No unique solution: elimination down to a contradiction (0 = c) or to fewer equations than unknowns. */
    private fun eliminationGeneral(rows: MutableList<Row>, st: State): Statement.Points {
        val vars = st.vars
        val n = 3
        var pivotRow = 0
        for (c in 0 until n) {
            val candidates = (pivotRow until n).filter { !rows[it].a[c].isZero }
            if (candidates.isEmpty()) continue
            val p = candidates.minBy { rows[it].a[c].abs().let { a -> if (a.isOne) Rational.ZERO else a } }
            if (p != pivotRow) {
                val t = rows[p]
                rows[p] = rows[pivotRow]
                rows[pivotRow] = t
                st.set("system.reorder", rows.map { relation(it, vars) }, "n" to (p + 1).toString(), "v" to vars[c])
            }
            for (r in pivotRow + 1 until n) rowOp(st, rows, r, pivotRow, c)
            pivotRow++
            if (pivotRow == n) break
        }
        if (rows.any { it.zeroLeft && !it.b.isZero }) return Statement.Points(vars, emptyList())
        return Statement.Points(vars, emptyList(), infinite = true)
    }
}
