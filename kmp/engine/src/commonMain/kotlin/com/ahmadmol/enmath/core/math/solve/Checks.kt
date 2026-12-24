package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** A polynomial in one "atom": x itself, e^(gx) or ln(u). Used for substitutions and their checks. */
internal object Atoms {
    data class AtomPoly(val atom: Expr, val poly: UPoly)

    private fun termsOf(e: Expr): List<Expr> = if (e is Expr.Add) e.terms else listOf(e)

    /** Splits a canonical term into (rational coefficient, rest). */
    private fun coef(t: Expr): Pair<Rational, List<Expr>> {
        val fs = if (t is Expr.Mul) t.factors else listOf(t)
        var c = Rational.ONE
        val rest = ArrayList<Expr>()
        for (f in fs) if (f is Expr.Num) c *= f.value else rest += f
        return c to rest
    }

    /** a·e^(2gx) + b·e^(gx) + c → (e^(gx), at² + bt + c). Null when the expression is not of that kind. */
    fun exp(e: Expr, v: String): AtomPoly? {
        val ex = try {
            Algebra.expand(e)
        } catch (_: ArithmeticException) {
            return null
        }
        val parts = ArrayList<Pair<Rational, Rational>>() // (coefficient, k) for c·e^(kx)
        for (t in termsOf(ex)) {
            val (c, rest) = coef(t)
            when {
                rest.isEmpty() -> parts += c to Rational.ZERO
                rest.size == 1 && rest[0] is Expr.Pow && (rest[0] as Expr.Pow).base == Expr.E -> {
                    val arg = (rest[0] as Expr.Pow).exp
                    val k = Algebra.rationalCoefficients(arg, v)?.takeIf { it.size == 2 && it[0].isZero }?.get(1) ?: return null
                    if (arg.variables() != setOf(v)) return null
                    parts += c to k
                }
                else -> return null
            }
        }
        val ks = parts.map { it.second }.filter { !it.isZero }
        if (ks.isEmpty()) return null
        val g = ks.minBy { it.abs() }.abs()
        val coeffs = sortedMapOf<Int, Rational>()
        for ((c, k) in parts) {
            val d = k / g
            if (!d.isInteger || d.signum < 0) return null
            val i = d.toIntOrNull() ?: return null
            if (i > 4) return null
            coeffs[i] = (coeffs[i] ?: Rational.ZERO) + c
        }
        val top = coeffs.keys.max()
        val p = UPoly.of((0..top).map { coeffs[it] ?: Rational.ZERO })
        return AtomPoly(X.s(Expr.Pow(Expr.E, Simplifier.mul(Expr.Num(g), Expr.Var(v)))), p)
    }

    /** a·ln(u)² + b·ln(u) + c → (ln u, at² + bt + c). */
    fun ln(e: Expr, v: String): AtomPoly? {
        val ex = try {
            Algebra.expand(e)
        } catch (_: ArithmeticException) {
            return null
        }
        var atom: Expr? = null
        val coeffs = sortedMapOf<Int, Rational>()
        for (t in termsOf(ex)) {
            val (c, rest) = coef(t)
            val (base, k) = when {
                rest.isEmpty() -> null to 0
                rest.size == 1 && rest[0] is Expr.Fn && (rest[0] as Expr.Fn).fn == Func.LN -> rest[0] to 1
                rest.size == 1 && rest[0] is Expr.Pow -> {
                    val p = rest[0] as Expr.Pow
                    val n = (p.exp as? Expr.Num)?.value?.toIntOrNull()
                    if (p.base is Expr.Fn && (p.base as Expr.Fn).fn == Func.LN && n != null && n in 1..4) p.base to n else return null
                }
                else -> return null
            }
            if (base != null) {
                if (atom == null) {
                    atom = base
                } else if (atom != base) {
                    return null
                }
                if (!base.contains(v)) return null
            }
            coeffs[k] = (coeffs[k] ?: Rational.ZERO) + c
        }
        val a = atom ?: return null
        val top = coeffs.keys.max()
        return AtomPoly(a, UPoly.of((0..top).map { coeffs[it] ?: Rational.ZERO }))
    }

    /** The expression as a polynomial in x, in e^(gx) or in ln(u). */
    fun any(e: Expr, v: String): AtomPoly? = X.poly(e, v)?.let { AtomPoly(Expr.Var(v), it) } ?: exp(X.s(e), v) ?: ln(X.s(e), v)
}

/**
 * Recompute checkers of the solvers (registered with [StepVerifier.registerChecker]) and the extra checks of
 * [guard]. Each checker re-derives the step from its statements; it never trusts the solver.
 */
internal object SolveChecks {
    private val MC = MathContext(60, RoundingMode.HALF_EVEN)
    private val TOL = BigDecimal("1e-30")
    private val ROOT_TOL = BigDecimal("1e-20")

    const val DISCRIMINANT = "solve.discriminant"
    const val SAME_ROOTS = "solve.same_roots"
    const val EACH = "solve.each"
    const val MULTIPLY = "solve.multiply"
    const val DOMAIN = "solve.domain"
    const val ABS = "solve.abs"
    const val SIGN_TABLE = "solve.sign_table"
    const val SAME_LOGS = "solve.same_logs"

    init {
        StepVerifier.registerChecker(DISCRIMINANT, ::discriminant)
        StepVerifier.registerChecker(SAME_ROOTS, ::sameRoots)
        StepVerifier.registerChecker(EACH, ::each)
        StepVerifier.registerChecker(MULTIPLY, ::multiply)
        StepVerifier.registerChecker(DOMAIN, ::domain)
        StepVerifier.registerChecker(ABS, ::abs)
        StepVerifier.registerChecker(SIGN_TABLE, ::signTable)
        StepVerifier.registerChecker(SAME_LOGS, ::sameLogs)
    }

    fun ensure() = Unit

    /** [StepVerifier.guard] plus the solver-level checks: completeness of filtered roots and definedness of intervals. */
    fun <T> guard(outcome: Outcome<T>): Outcome<T> {
        val g = StepVerifier.guard(outcome)
        if (g !is Outcome.Solved) return g
        val failures = g.steps.mapIndexedNotNull { i, s ->
            val r = try {
                if (s.transform == Transform.Conclude) concludeExtra(s) else null
            } catch (e: ArithmeticException) {
                "arithmetic: ${e.message}"
            } catch (e: IllegalArgumentException) {
                "argument: ${e.message}"
            }
            r?.let { "step ${i + 1} ${s.ruleId}: $it" }
        }
        if (failures.isEmpty()) return g
        return Outcome.Unsupported(
            com.ahmadmol.enmath.core.math.i18n.Message("unsupported.verification_failed"),
            failures.joinToString("; ")
        )
    }

    private fun variableOf(vararg ss: Statement): String? {
        val vars = sortedSetOf<String>()
        fun add(r: Relation) {
            vars += r.lhs.variables()
            vars += r.rhs.variables()
        }
        for (s in ss) {
            when (s) {
                is Relation -> add(s)
                is Statement.AnyOf -> s.relations.forEach(::add)
                is Statement.AllOf -> s.relations.forEach(::add)
                else -> Unit
            }
        }
        return vars.singleOrNull()
    }

    private fun relations(s: Statement): List<Relation>? = when (s) {
        is Relation -> listOf(s)
        is Statement.AnyOf -> s.relations
        is Statement.AllOf -> s.relations
        else -> null
    }

    // ---- recompute checkers ----

    private fun discriminant(s: Step): String? {
        val b = s.before as? Relation ?: return "needs an equation"
        val a = s.after as? Relation ?: return "needs Δ = value"
        if (b.op != RelOp.EQ || a.op != RelOp.EQ) return "needs equations"
        if ((a.lhs as? Expr.Var)?.name != "Δ") return "left side must be Δ"
        val v = variableOf(b) ?: return "one variable expected"
        val p = X.poly(b, v)?.takeIf { it.degree == 2 } ?: return "not a quadratic equation"
        val d = Roots.delta(p[2], p[1], p[0])
        val given = (X.s(a.rhs) as? Expr.Num)?.value ?: return "Δ must be a number"
        return if (given == d) null else "Δ is $d"
    }

    private fun squareFree(p: UPoly): UPoly {
        val g = p.gcd(p.derivative())
        return (if (g.degree <= 0) p else p.divMod(g).first).monic()
    }

    /** Pairs of equations with the same real roots: equivalent relations, or proportional square-free parts. */
    private fun sameRoots(s: Step): String? {
        val bs = relations(s.before) ?: return "needs relations"
        val ass = relations(s.after) ?: return "needs relations"
        if (s.before::class != s.after::class) {
            // One equation → alternatives (or back): compare the product of the alternatives.
            if (s.before is Relation && s.after is Statement.AnyOf) return sameRootsOne(s.before as Relation, ass)
            if (s.before is Relation && s.after is Relation) return sameRootsOne(s.before as Relation, ass)
            return "different kinds of statement"
        }
        if (bs.size != ass.size) return "number of relations differs"
        for ((x, y) in bs.zip(ass)) {
            if (StepVerifier.sameRelation(x, y, emptyMap()) == null) continue
            val r = sameRootsOne(x, listOf(y))
            if (r != null) return r
        }
        return null
    }

    private fun sameRootsOne(b: Relation, alts: List<Relation>): String? {
        if (b.op != RelOp.EQ || alts.any { it.op != RelOp.EQ }) return "equations expected"
        val v = variableOf(b, Statement.AnyOf(alts)) ?: return "one variable expected"
        val pb = Atoms.any(b.difference, v) ?: return "not a polynomial"
        var product = UPoly.ONE
        for (r in alts) {
            val pa = Atoms.any(r.difference, v) ?: return "not a polynomial"
            if (pa.atom != pb.atom) return "different substitution"
            product *= pa.poly
        }
        if (pb.poly.isZero || product.isZero) return "zero polynomial"
        return if (squareFree(pb.poly) == squareFree(product)) null else "the roots differ"
    }

    /**
     * `left − right` keeps its value wherever the first relation is defined (ln a + ln b = ln(ab) needs a > 0 and
     * b > 0, so the second one may be defined at more points). Sampled on both sides of 0 at 60 digits.
     */
    private fun sameLogs(s: Step): String? {
        val b = s.before as? Relation ?: return "needs relations"
        val a = s.after as? Relation ?: return "needs relations"
        if (a.op != b.op) return "relation changed"
        val v = variableOf(b, a) ?: return "one variable expected"
        var checked = 0
        val probes = (1..160).map { BigDecimal(it).multiply(BigDecimal("0.137")) } + (1..12).map { BigDecimal(it * it * 11) }
        for (p in probes.flatMap { listOf(it, it.negate()) }) {
            val env = mapOf(v to p)
            val x = Evaluator.evalOrNull(b.difference, env, MC) ?: continue
            val y = Evaluator.evalOrNull(a.difference, env, MC) ?: return "undefined at $v = $p"
            if (x.subtract(y).abs() > TOL.multiply(maxOf(BigDecimal.ONE, x.abs()))) return "the sides differ at $v = $p"
            if (++checked >= 40) break
        }
        return if (checked >= 4) null else "too few points in the domain"
    }

    /** Pairwise equivalent relations in alternatives or in conditions. */
    private fun each(s: Step): String? {
        val b = s.before
        val a = s.after
        val ok = (b is Statement.AnyOf && a is Statement.AnyOf) || (b is Statement.AllOf && a is Statement.AllOf)
        if (!ok) return "needs two lists of the same kind"
        val bs = relations(b)!!
        val ass = relations(a)!!
        if (bs.size != ass.size) return "number of relations differs"
        for ((x, y) in bs.zip(ass)) StepVerifier.sameRelation(x, y, emptyMap())?.let { return it }
        return null
    }

    private fun uPoly(e: Expr, v: String): UPoly? = try {
        X.poly(e, v)
    } catch (_: IllegalArgumentException) {
        null
    }

    /** after = D · before with D a polynomial that does not vanish where the before-equation is defined. */
    private fun multiply(s: Step): String? {
        val b = s.before as? Relation ?: return "needs relations"
        val a = s.after as? Relation ?: return "needs relations"
        if (b.op != RelOp.EQ || a.op != RelOp.EQ) return "equations expected"
        val v = variableOf(b, a) ?: return "one variable expected"
        val fb = Algebra.together(X.s(b.difference))
        val fa = Algebra.together(X.s(a.difference))
        val nb = uPoly(fb.numerator, v) ?: return "not rational"
        val db = uPoly(fb.denominator, v) ?: return "not rational"
        val na = uPoly(fa.numerator, v) ?: return "not rational"
        val da = uPoly(fa.denominator, v) ?: return "not rational"
        if (nb.isZero && na.isZero) return null
        if (nb.isZero || na.isZero) return "only one of the equations is an identity"
        val (q, r) = (na * db).divMod(da * nb)
        if (!r.isZero) return "the new equation is not a multiple of the old one"
        var d = q
        val forbidden = X.denominators(b.lhs, v) + X.denominators(b.rhs, v)
        for (f in forbidden) {
            val fp = uPoly(f, v) ?: return "denominator not polynomial"
            var g = d.gcd(fp)
            while (g.degree > 0) {
                d = d.divMod(g).first
                g = d.gcd(fp)
            }
        }
        return if (d.degree == 0 && !d[0].isZero || d.degree > 0 && d.realRootCount() == 0) null else "the factor can vanish on the domain"
    }

    /** Conditions of the domain recomputed from the problem: denominators ≠ 0 (solved) and ln arguments > 0. */
    private fun domain(s: Step): String? {
        val b = relations(s.before) ?: return "needs relations"
        val conds = relations(s.after) ?: return "needs conditions"
        val v = variableOf(s.before) ?: return "one variable expected"
        val forbidden = ArrayList<Expr>()
        val lnArgs = ArrayList<Expr>()
        for (r in b) {
            for (side in listOf(r.lhs, r.rhs)) {
                for (d in X.denominators(side, v)) {
                    val p = uPoly(d, v) ?: return "denominator not polynomial"
                    forbidden += Roots.real(p) ?: return "denominator roots"
                }
                X.lnArgs(side, v, lnArgs)
            }
        }
        val ne = conds.filter { it.op == RelOp.NE }
        val values = ne.map {
            if ((it.lhs as? Expr.Var)?.name != v || it.rhs.variables().isNotEmpty()) return "conditions must read x ≠ value"
            it.rhs
        }
        val want = X.sortValues(forbidden)
        val got = X.sortValues(values)
        if (want.size != got.size || want.zip(got).any { (p, q) -> !X.same(p, q) }) return "forbidden values differ"
        val others = conds.filter { it.op != RelOp.NE }
        val expected = lnArgs.distinctBy { X.s(it) }.map { Relation(it, RelOp.GT, Expr.ZERO) }
        if (others.size != expected.size) return "conditions differ"
        for (e in expected) if (others.none { StepVerifier.sameRelation(e, it, emptyMap()) == null }) return "missing condition ${e.text()}"
        return null
    }

    /** |A| op c with a constant c ≥ 0, split as in the textbook. */
    private fun abs(s: Step): String? {
        val b = s.before as? Relation ?: return "needs a relation"
        val l = X.s(b.lhs)
        if (l !is Expr.Fn || l.fn != Func.ABS) return "left side must be an absolute value"
        if (b.rhs.variables().isNotEmpty()) return "right side must be constant"
        val a = l.arg
        val c = X.s(b.rhs)
        val sc = X.sign(c)
        if (sc < 0) return "negative right side has no split"
        val mc = X.s(Simplifier.neg(c))
        val expected: Statement = if (sc == 0) {
            when (b.op) {
                RelOp.EQ, RelOp.LE -> Relation(a, RelOp.EQ, Expr.ZERO)
                RelOp.GT, RelOp.NE -> Relation(a, RelOp.NE, Expr.ZERO)
                else -> return "no split for this relation"
            }
        } else {
            when (b.op) {
                RelOp.EQ -> Statement.AnyOf(listOf(Relation(a, RelOp.EQ, c), Relation(a, RelOp.EQ, mc)))
                RelOp.LT -> Statement.AllOf(listOf(Relation(a, RelOp.GT, mc), Relation(a, RelOp.LT, c)))
                RelOp.LE -> Statement.AllOf(listOf(Relation(a, RelOp.GE, mc), Relation(a, RelOp.LE, c)))
                RelOp.GT -> Statement.AnyOf(listOf(Relation(a, RelOp.LT, mc), Relation(a, RelOp.GT, c)))
                RelOp.GE -> Statement.AnyOf(listOf(Relation(a, RelOp.LE, mc), Relation(a, RelOp.GE, c)))
                else -> return "no split for this relation"
            }
        }
        val got = s.after
        if (expected::class != got::class) return "wrong kind of split"
        val er = relations(expected)!!
        val gr = relations(got)!!
        if (er.size != gr.size) return "wrong number of cases"
        for (e in er) if (gr.none { StepVerifier.sameRelation(e, it, emptyMap()) == null }) return "missing case ${e.text()}"
        return null
    }

    /**
     * A sign table recomputed cell by cell: the sign of every row label at a point inside each interval, its mark
     * at each point (`0` where it vanishes, `‖` where it is undefined), the last row equal to the left side of the
     * inequality, and the points exactly the zeros and forbidden values of that side.
     */
    private fun signTable(s: Step): String? {
        val b = s.before as? Relation ?: return "needs an inequality"
        val t = s.after as? Statement.Table ?: return "needs a table"
        val v = t.variable
        if (t.rows.isEmpty()) return "no rows"
        val pts = t.points.map { X.valueOrNull(it) ?: return "a point is not a number" }
        if (pts.zipWithNext().any { (p, q) -> p >= q }) return "points are not increasing"
        val n = pts.size
        val probes = ArrayList<BigDecimal>()
        if (n == 0) {
            probes += BigDecimal.ZERO
        } else {
            probes += pts.first().subtract(BigDecimal.ONE)
            pts.zipWithNext().forEach { (p, q) -> probes += p.add(q).divide(BigDecimal(2), MC) }
            probes += pts.last().add(BigDecimal.ONE)
        }
        fun at(e: Expr, x: BigDecimal): BigDecimal? = Evaluator.evalOrNull(e, mapOf(v to x), MC)
        for (row in t.rows) {
            if (row.cells.size != 2 * n + 1) return "row ${row.label} has ${row.cells.size} cells"
            for (i in 0..n) {
                val y = at(row.label, probes[i]) ?: return "row ${row.label} is undefined inside an interval"
                if (y.abs() < TOL) return "row ${row.label} vanishes inside an interval"
                val want = if (y.signum() > 0) "+" else "−"
                if (row.cells[2 * i] != want) return "row ${row.label}: sign on interval ${i + 1} should be $want"
            }
            for (j in 0 until n) {
                // Exact at the point: a rounded 1/3 would put a huge finite value on a pole.
                val point = t.points[j]
                val exact = if (StepVerifier.exactlyUndefined(
                        row.label,
                        v,
                        point
                    )
                ) {
                    null
                } else {
                    Simplifier.simplify(row.label.substitute(v, point))
                }
                val y = exact?.let { (it as? Expr.Num)?.value?.toBigDecimal(MC) ?: Evaluator.evalOrNull(it, emptyMap(), MC) }
                val want = when {
                    exact == null || y == null -> "‖"
                    y.abs() < TOL -> "0"
                    else -> ""
                }
                if (row.cells[2 * j + 1] != want) return "row ${row.label}: mark at ${t.points[j]} should be '$want'"
            }
        }
        val result = t.rows.last().label
        val side = b.difference
        for (x in probes) {
            val p = at(result, x) ?: return "last row undefined"
            val q = at(side, x) ?: return "left side undefined"
            if (p.subtract(q).abs() > TOL.multiply(maxOf(BigDecimal.ONE, p.abs()))) return "the last row is not the left side"
        }
        val fr = Algebra.together(X.s(result))
        val num = uPoly(fr.numerator, v) ?: return "the last row is not rational"
        val den = uPoly(fr.denominator, v) ?: return "the last row is not rational"
        val both = num * den
        if (both.isZero) return "zero row"
        // Every point is a zero or a forbidden value of the side as written (a cancelled factor such as x in −3x/x
        // stays forbidden), and every zero or pole of the reduced side is a point.
        val last = t.rows.last().cells
        for (j in 0 until n) if (last[2 * j + 1].isEmpty()) return "${t.points[j]} is neither a zero nor a forbidden value"
        val sf = squareFree(both)
        if (sf.degree > 0) {
            val sfe = sf.toExpr(v)
            val hit = pts.count { p -> at(sfe, p)?.let { it.abs() < ROOT_TOL } ?: false }
            if (hit != sf.realRootCount()) return "the points are not the zeros and forbidden values"
        }
        return null
    }

    // ---- extra checks on final answers ----

    private fun truth(r: Relation, x: BigDecimal, v: String): Boolean? {
        val env = mapOf(v to x)
        val l = Evaluator.evalOrNull(r.lhs, env, MC) ?: return null
        val rr = Evaluator.evalOrNull(r.rhs, env, MC) ?: return null
        val d = l.subtract(rr, MC)
        val zero = d.signum() == 0 || d.abs() <= TOL.multiply(maxOf(BigDecimal.ONE, l.abs(), rr.abs())) && !genuinelyTiny(l, rr, d)
        return when (r.op) {
            RelOp.EQ -> zero
            RelOp.NE -> !zero
            RelOp.LT -> !zero && d.signum() < 0
            RelOp.LE -> zero || d.signum() < 0
            RelOp.GT -> !zero && d.signum() > 0
            RelOp.GE -> zero || d.signum() > 0
            RelOp.IN -> null
        }
    }

    /** Same rule as the step verifier: values far below the rounding noise are genuine, not zeros. */
    private fun genuinelyTiny(l: BigDecimal, r: BigDecimal, d: BigDecimal): Boolean {
        val tiny = BigDecimal("1e-30")
        if (l.signum() != 0 && r.signum() != 0 && l.abs() < tiny && r.abs() < tiny) return d.abs() > TOL.multiply(maxOf(l.abs(), r.abs()))
        return false
    }

    internal fun concludeExtra(s: Step): String? {
        val sol = s.after as? Statement.Solutions ?: return null
        val rs = relations(s.before) ?: return null
        val v = sol.variable
        // 1. Completeness when roots of one polynomial equation are filtered by conditions.
        if (s.before is Statement.AllOf && rs.count { it.op == RelOp.EQ } == 1) {
            val eq = rs.first { it.op == RelOp.EQ }
            val p = X.poly(eq, v)
            if (p != null && !p.isZero) {
                val roots = Roots.real(p) ?: return "cannot list the roots to check completeness"
                if (roots.size != p.realRootCount()) return "root count mismatch"
                val kept = roots.filter { r -> rs.all { truth(it, X.value(r), v) == true } }
                val listed = when (val set = sol.set) {
                    is RealSet.Finite -> set.values
                    RealSet.Empty -> emptyList()
                    else -> return "a finite set is expected"
                }
                val k = X.sortValues(kept)
                val l = X.sortValues(listed)
                if (k.size != l.size || k.zip(l).any { (x, y) -> !X.same(x, y) }) return "kept roots differ from the listed ones"
            }
        }
        // 2. Every interval of the answer lies where the problem is defined.
        val set = sol.set
        val intervals = when (set) {
            RealSet.All -> listOf(null to null)
            is RealSet.Union -> set.intervals.map {
                (it.low as? Bound.Finite)?.value?.let(X::value) to (it.high as? Bound.Finite)?.value?.let(X::value)
            }
            else -> emptyList()
        }
        for ((lo, hi) in intervals) {
            val probes = ArrayList<BigDecimal>()
            val eps = BigDecimal("1e-6")
            when {
                lo != null && hi != null -> {
                    probes += lo.add(eps)
                    probes += hi.subtract(eps)
                    probes += lo.add(hi).divide(BigDecimal(2), MC)
                }
                lo != null -> listOf("1e-6", "0.5", "3", "40").forEach { probes += lo.add(BigDecimal(it)) }
                hi != null -> listOf("1e-6", "0.5", "3", "40").forEach { probes += hi.subtract(BigDecimal(it)) }
                else -> listOf("-40", "-3", "-0.5", "0", "0.5", "3", "40").forEach { probes += BigDecimal(it) }
            }
            for (x in probes) {
                if (!set.contains(x)) continue
                val defined = rs.all { r -> r.lhs.variables().union(r.rhs.variables()).isEmpty() || truth(r, x, v) != null }
                if (!defined) return "the answer contains $v = ${x.round(MathContext(8))} where the problem is undefined"
            }
        }
        return null
    }
}
