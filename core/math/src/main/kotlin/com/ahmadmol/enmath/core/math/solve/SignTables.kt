package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigDecimal

/**
 * جدول الإشارات of a product or quotient of linear and quadratic factors. [of] returns the table only after it was
 * verified: every factor row and the result row are checked as solution sets of `factor > 0`, `f > 0`, `f < 0`
 * and `f = 0` by the step verifier.
 */
object SignTables {
    fun of(text: String, variable: String? = null): Outcome<SignTable> = try {
        val e = MathEngine.expression(text)
        val v = variable ?: e.variables().singleOrNull() ?: unsupported("variables")
        of(e, v)
    } catch (e: SolveException) {
        Outcome.Unsupported(Message(e.key, e.args))
    } catch (e: IllegalArgumentException) {
        Outcome.Unsupported(Message("solve.unsupported.not_understood"), e.message ?: "")
    } catch (e: com.ahmadmol.enmath.core.math.parse.ParseException) {
        Outcome.Unsupported(Message("solve.unsupported.not_understood"), e.message ?: "")
    }

    fun of(expr: Expr, variable: String): Outcome<SignTable> = try {
        SolveChecks.ensure()
        val table = build(expr, variable)
        SolveChecks.guard(Outcome.Solved(table, checks(table), "sign_table"))
    } catch (e: SolveException) {
        Outcome.Unsupported(Message(e.key, e.args))
    } catch (e: ArithmeticException) {
        Outcome.Unsupported(Message("solve.unsupported.form"), e.message ?: "")
    }

    private data class Factor(val base: Expr, val exponent: Int, val denominator: Boolean)

    private fun factorsOf(f: Expr, v: String): Pair<Rational, List<Factor>> {
        var constant = Rational.ONE
        val out = ArrayList<Factor>()
        fun poly(base: Expr, k: Int) {
            val p = X.poly(base, v) ?: unsupported("form")
            if (p.degree <= 0) {
                constant *= p[0].pow(k)
                return
            }
            if (p.degree <= 2) {
                out += Factor(base, kotlin.math.abs(k), k < 0)
                return
            }
            val fz = Factorizer.factor(p)
            if (fz.factors.any { it.first.degree > 2 && it.first.realRootCount() > 0 }) unsupported("degree")
            constant *= fz.constant.pow(k)
            for ((q, m) in fz.factors) {
                if (q.degree > 2) {
                    // No real roots: constant sign, kept as one row.
                    out += Factor(X.expr(q, v), kotlin.math.abs(m * k), k < 0)
                } else {
                    out += Factor(X.expr(q, v), kotlin.math.abs(m * k), k < 0)
                }
            }
        }
        fun take(e: Expr, k: Int) {
            when {
                e is Expr.Num -> constant *= e.value.pow(k)
                e is Expr.Mul -> e.factors.forEach { take(it, k) }
                e is Expr.Pow && (e.exp as? Expr.Num)?.value?.isInteger == true && e.base.contains(v) ->
                    take(e.base, k * (e.exp as Expr.Num).value.toIntOrNull()!!)
                e is Expr.Pow && !e.contains(v) -> {
                    val value = X.s(e)
                    if (value is Expr.Num) constant *= value.value.pow(k) else unsupported("form")
                }
                X.poly(e, v) != null -> poly(e, k)
                else -> {
                    // A sum with fractions: over one denominator.
                    val fr = Algebra.together(X.s(e))
                    if (X.poly(fr.numerator, v) == null || X.poly(fr.denominator, v) == null) unsupported("form")
                    poly(fr.numerator, k)
                    take(fr.denominator, -k)
                }
            }
        }
        take(f, 1)
        return constant to out
    }

    private val ONE_BD = BigDecimal.ONE

    internal fun build(f: Expr, v: String): SignTable {
        val (constant, factors) = factorsOf(f, v)
        if (factors.isEmpty()) unsupported("form")
        if (constant.isZero) unsupported("form")
        val points = X.sortValues(factors.flatMap { Roots.real(X.poly(it.base, v)!!) ?: unsupported("degree") })
        val pv = points.map(X::value)
        val tests = ArrayList<BigDecimal>()
        if (pv.isEmpty()) {
            tests += BigDecimal.ZERO
        } else {
            tests += pv.first().subtract(ONE_BD)
            pv.zipWithNext().forEach { (a, b) -> tests += a.add(b).divide(BigDecimal(2), X.MC) }
            tests += pv.last().add(ONE_BD)
        }
        fun signAt(e: Expr, x: BigDecimal): Int {
            val y = Evaluator.eval(e, mapOf(v to x), X.MC)
            return if (y.abs() < BigDecimal("1e-30")) 0 else y.signum()
        }
        val rows = ArrayList<SignRow>()
        if (constant.signum < 0) {
            rows += SignRow(Expr.Num(constant), 1, false, tests.map { Sign.MINUS }, points.map { Mark.NONE })
        }
        for (fc in factors) {
            val signs = tests.map { x ->
                val s = signAt(fc.base, x)
                if (s == 0) throw ArithmeticException("zero inside an interval")
                if (s > 0 || fc.exponent % 2 == 0) Sign.PLUS else Sign.MINUS
            }
            val marks = pv.map { x -> if (signAt(fc.base, x) == 0) Mark.ZERO else Mark.NONE }
            rows += SignRow(fc.base, fc.exponent, fc.denominator, signs, marks)
        }
        val resultSigns = tests.indices.map { i ->
            if (rows.count { it.signs[i] == Sign.MINUS } % 2 == 0) Sign.PLUS else Sign.MINUS
        }
        val resultMarks = points.indices.map { j ->
            when {
                rows.any { it.denominator && it.marks[j] == Mark.ZERO } -> Mark.UNDEFINED
                rows.any { it.marks[j] == Mark.ZERO } -> Mark.ZERO
                else -> Mark.NONE
            }
        }
        if (rows.size == 1 && constant.isOne && factors.size == 1 && factors[0].exponent == 1 && !factors[0].denominator) rows.clear()
        // A single power (x − 1)²: the row of the factor x − 1, then the square in the last row, not the same row twice
        // (review round 2, mn-24).
        if (rows.size == 1 && constant.isOne && factors.size == 1 && factors[0].exponent > 1 && !factors[0].denominator) {
            val base = factors[0].base
            val signs = tests.map { x -> if (signAt(base, x) > 0) Sign.PLUS else Sign.MINUS }
            rows[0] = SignRow(base, 1, false, signs, rows[0].marks)
        }
        val num = factors.filter { !it.denominator }.map { it.base to it.exponent }
        val den = factors.filter { it.denominator }.map { it.base to it.exponent }
        val top = X.product(constant, num)
        val expr = if (den.isEmpty()) top else Expr.Mul(listOf(top, Expr.Pow(X.product(Rational.ONE, den), Expr.MINUS_ONE)))
        return SignTable(v, expr, points, rows, SignRow(f, 1, false, resultSigns, resultMarks))
    }

    /** The table as a step statement the UI can draw: the factor rows, then the result row. */
    internal fun statement(t: SignTable): Statement.Table {
        fun row(r: SignRow, label: Expr): Statement.Table.Row {
            val cells = ArrayList<String>()
            for (i in r.signs.indices) {
                cells += r.signs[i].symbol
                if (i < r.marks.size) cells += r.marks[i].symbol
            }
            return Statement.Table.Row(label, cells)
        }
        val rows = t.rows.map { row(it, if (it.exponent == 1) it.factor else Expr.Pow(it.factor, Expr.num(it.exponent))) }
        return Statement.Table(t.variable, t.points, rows + row(t.result, t.result.factor))
    }

    /** The set where a row has sign [want]; zeros of the row are added when [withZeros]. */
    internal fun rowSet(t: SignTable, row: SignRow, want: Sign?, withZeros: Boolean): RealSet {
        val parts = ArrayList<Sets.Part>()
        val n = t.points.size
        for (i in 0..n) {
            if (want == null || row.signs[i] != want) continue
            parts += Sets.Part(if (i == 0) null else t.points[i - 1], false, if (i == n) null else t.points[i], false)
        }
        for (j in 0 until n) {
            val include = when (row.marks[j]) {
                Mark.ZERO -> withZeros
                Mark.UNDEFINED -> false
                Mark.NONE -> want != null && row.signs[j] == want && row.signs[j + 1] == want
            }
            if (include) parts += Sets.Part(t.points[j], true, t.points[j], true)
        }
        return Sets.of(Sets.normalize(parts))
    }

    /** Set of `f op 0` read from the result row. */
    internal fun solutionSet(t: SignTable, op: RelOp): RealSet = when (op) {
        RelOp.GT -> rowSet(t, t.result, Sign.PLUS, false)
        RelOp.GE -> rowSet(t, t.result, Sign.PLUS, true)
        RelOp.LT -> rowSet(t, t.result, Sign.MINUS, false)
        RelOp.LE -> rowSet(t, t.result, Sign.MINUS, true)
        RelOp.EQ -> rowSet(t, t.result, null, true)
        RelOp.NE -> Sets.union(rowSet(t, t.result, Sign.PLUS, false), rowSet(t, t.result, Sign.MINUS, false))
        RelOp.IN -> unsupported("form")
    }

    private fun checks(t: SignTable): List<Step> {
        val out = ArrayList<Step>()
        val v = t.variable
        fun conclude(rule: String, r: Relation, set: RealSet) {
            out += Step(rule, r, Statement.Solutions(v, set), Message("solve.$rule"), Transform.Conclude)
        }
        if (ExprPrintEq.differ(t.result.factor, t.expression)) {
            out +=
                Step(
                    "sign_table.factor",
                    Statement.Expression(t.result.factor),
                    Statement.Expression(t.expression),
                    Message("solve.sign_table.factor")
                )
        }
        for (row in t.rows) {
            if (row.factor.variables().isEmpty()) continue
            val e = if (row.exponent == 1) row.factor else Expr.Pow(row.factor, Expr.num(row.exponent))
            conclude("sign_table.row", Relation(e, RelOp.GT, Expr.ZERO), rowSet(t, row, Sign.PLUS, false))
        }
        val f = t.result.factor
        conclude("sign_table.positive", Relation(f, RelOp.GT, Expr.ZERO), solutionSet(t, RelOp.GT))
        conclude("sign_table.negative", Relation(f, RelOp.LT, Expr.ZERO), solutionSet(t, RelOp.LT))
        conclude("sign_table.zeros", Relation(f, RelOp.EQ, Expr.ZERO), solutionSet(t, RelOp.EQ))
        return out
    }
}

internal object ExprPrintEq {
    fun differ(a: Expr, b: Expr): Boolean = Fmt.t(a) != Fmt.t(b)
}

/** Polynomial and rational inequalities solved with a sign table. */
internal object Inequalities {
    /**
     * The textbook order: move everything to the left side, factor, find the roots of each factor and the forbidden
     * values, draw the sign table (a step the UI renders), read `S` from its last row.
     */
    fun solve(rel: Relation, v: String, w: Work, conclude: Boolean = true): Pair<RealSet, SignTable> {
        var cur = rel
        if (X.s(rel.rhs) != Expr.ZERO) {
            val diff = X.s(rel.difference)
            val shown = if (X.denominators(rel.lhs, v).isEmpty() && X.denominators(rel.rhs, v).isEmpty()) {
                Algebra.expand(diff)
            } else {
                val fr = Algebra.together(diff)
                if (X.s(fr.denominator) ==
                    Expr.ONE
                ) {
                    fr.numerator
                } else {
                    Expr.Mul(listOf(fr.numerator, Expr.Pow(fr.denominator, Expr.MINUS_ONE)))
                }
            }
            val next = Relation(shown, rel.op, Expr.ZERO)
            w.add("inequality.move", cur, next, Transform.AddBoth(X.s(Simplifier.neg(rel.rhs))))
            cur = next
        }
        val table = when (val o = SignTables.of(cur.lhs, v)) {
            is Outcome.Solved -> o.value
            is Outcome.Unsupported -> throw SolveException(o.reason.key, o.reason.args, o.log)
        }
        if (ExprPrintEq.differ(cur.lhs, table.expression)) {
            val next = Relation(table.expression, cur.op, Expr.ZERO)
            w.add("inequality.factor", cur, next, Transform.Rewrite, "f" to Fmt.t(table.expression))
            cur = next
        }
        roots(table, v, w)
        val args = arrayOf(*Fmt.listArgs("forbidden", table.forbidden.map { Fmt.t(it) }), "x" to v)
        w.add(
            if (table.forbidden.isEmpty()) "inequality.sign_table" else "inequality.sign_table_forbidden",
            cur,
            SignTables.statement(table),
            Transform.Recompute(SolveChecks.SIGN_TABLE),
            *args
        )
        val set = SignTables.solutionSet(table, cur.op)
        val rule = "inequality.solution_" + when (cur.op) {
            RelOp.GT -> "gt"
            RelOp.GE -> "ge"
            RelOp.LT -> "lt"
            RelOp.LE -> "le"
            else -> "ne"
        }
        if (conclude) {
            w.finish(rule, set, v, listOf(cur, rel), lastFirst = false)
        } else {
            w.within(SetRole.BRANCH) { w.conclude(rule, cur, set, v) }
        }
        return set to table
    }

    /** One row per factor: its roots (the zeros of the left side) or, for a denominator, the forbidden values. */
    private fun roots(t: SignTable, v: String, w: Work) {
        val x = Expr.Var(v)
        val factors = if (t.rows.isEmpty()) listOf(t.result) else t.rows.filter { it.factor.variables().isNotEmpty() }
        for (row in factors) {
            val f = row.factor
            // A factor that is the unknown itself needs no step (`x = 0 → x = 0`, review round 2, mn-24).
            if (f == x && !row.denominator) continue
            val q = X.poly(f, v) ?: continue
            val den = row.denominator
            val eq = Relation(f, RelOp.EQ, Expr.ZERO)
            when (q.degree) {
                1 -> {
                    val r = Expr.Num(-q[0] / q[1])
                    w.add(
                        if (den) "inequality.forbidden" else "inequality.root",
                        eq,
                        Relation(x, RelOp.EQ, r),
                        Transform.Rewrite,
                        "f" to Fmt.t(f),
                        "r" to Fmt.t(r),
                        "x" to v
                    )
                }
                2 -> {
                    val (a, b, c) = Triple(q[2], q[1], q[0])
                    val d = Roots.delta(a, b, c)
                    val roots = Roots.quadratic(a, b, c)
                    val args = arrayOf(
                        "f" to Fmt.t(f),
                        "calc" to Fmt.p(b) + "² − 4·" + Fmt.p(a) + "·" + Fmt.p(c),
                        "delta" to Fmt.t(d),
                        "a" to Fmt.t(a),
                        "x" to v,
                        *Fmt.listArgs("roots", roots.map { Fmt.t(it) })
                    )
                    val kind = if (den) "inequality.forbidden" else "inequality.root"
                    // ax² + c has two terms: x² = −c/a, not the discriminant of a trinomial (review round 2, mn-02).
                    val binomial = if (b.isZero) "_binomial" else ""
                    val k = -c / a
                    val more = arrayOf("k" to Fmt.t(k), "r" to (roots.lastOrNull()?.let { Fmt.t(it) } ?: ""))
                    when (roots.size) {
                        2 -> w.add(
                            if (binomial.isEmpty()) "${kind}s_quadratic" else "${kind}s$binomial",
                            eq,
                            Statement.AnyOf(
                                roots.map {
                                    Relation(x, RelOp.EQ, it)
                                }
                            ),
                            Transform.ZeroProduct,
                            *args,
                            *more
                        )
                        1 -> w.add(
                            "${kind}_double$binomial",
                            eq,
                            Relation(x, RelOp.EQ, roots[0]),
                            Transform.Recompute(SolveChecks.SAME_ROOTS),
                            *args,
                            *more
                        )
                        else -> w.within(SetRole.BRANCH) { w.conclude("inequality.no_root$binomial", eq, RealSet.Empty, v, *args, *more) }
                    }
                }
                else -> Unit
            }
        }
    }
}
