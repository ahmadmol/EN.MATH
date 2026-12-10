package com.ahmadmol.enmath.core.math.verify

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Independent check of every step and of the final answer (ARCHITECTURE_PLAN §6.1 `verify`, R-PRD-03).
 * It does not trust the solver: each [Transform] is re-derived from the statements themselves. A solver passes its
 * outcome through [guard]; any failure turns the outcome into [Outcome.Unsupported] with an internal log, so a
 * step that failed verification is never shown.
 */
object StepVerifier {
    private val MC = MathContext(60, RoundingMode.HALF_EVEN)
    private val POLE = BigDecimal("1e30")
    private val NEAR_ZERO = BigDecimal("1e-90")
    private val MC_HIGH = MathContext(100, RoundingMode.HALF_EVEN)
    private val ZERO_TOL = BigDecimal("1e-35")
    private val EXTRA_POINTS = listOf(
        "0.12", "-0.37", "0.71", "-0.62", "0.43", "-0.91",
        "6.3", "7.45", "8.6", "9.75", "11.2", "13.7", "17.3", "-5.3", "-6.85", "-8.4", "-10.6", "-13.9", "-17.6", "-21.9"
    )

    /** Extra checkers for [Transform.Recompute] operations, keyed by operation name. Return null when fine. */
    private val checkers = linkedMapOf<String, (Step) -> String?>(
        "derivative" to { s -> derivativeCheck(s) },
        "antiderivative" to { s -> antiderivativeCheck(s) }
    )

    /**
     * Registers the checker of a [Transform.Recompute] operation. An operation may carry parameters after a `;`
     * (`limit;x;2;right`): the checker registered under the part before the first `;` receives the step and reads
     * them from the operation itself.
     */
    fun registerChecker(operation: String, check: (Step) -> String?) {
        synchronized(checkers) { checkers[operation] = check }
    }

    /** Null when the step is verified; otherwise the reason (internal, English). */
    fun verify(step: Step, domain: Map<String, VarRange> = emptyMap()): String? = try {
        check(step, domain)
    } catch (e: ArithmeticException) {
        "arithmetic: ${e.message}"
    } catch (e: IllegalArgumentException) {
        "argument: ${e.message}"
    }

    fun <T> guard(outcome: Outcome<T>, domain: Map<String, VarRange> = emptyMap()): Outcome<T> {
        if (outcome !is Outcome.Solved) return outcome
        val failures = outcome.steps.mapIndexedNotNull { i, s -> verify(s, domain)?.let { "step ${i + 1} ${s.ruleId}: $it" } }
        if (failures.isEmpty()) return outcome
        return Outcome.Unsupported(Message("unsupported.verification_failed"), failures.joinToString("; "))
    }

    private fun equivalent(a: Expr, b: Expr, domain: Map<String, VarRange>): Boolean = Equivalence.check(a, b, domain).isEquivalent

    private fun check(step: Step, domain: Map<String, VarRange>): String? {
        val b = step.before
        val a = step.after
        return when (val t = step.transform) {
            Transform.Rewrite -> rewrite(b, a, domain)
            is Transform.AddBoth -> {
                if (b !is Relation || a !is Relation) return "AddBoth needs relations"
                if (a.op != b.op) return "relation changed"
                if (!equivalent(a.lhs, Simplifier.add(b.lhs, t.term), domain) ||
                    !equivalent(a.rhs, Simplifier.add(b.rhs, t.term), domain)
                ) {
                    return "sides do not match the added term"
                }
                null
            }
            is Transform.MultiplyBoth -> {
                if (b !is Relation || a !is Relation) return "MultiplyBoth needs relations"
                val k = Simplifier.simplify(t.factor)
                if (k.variables().isNotEmpty()) return "factor depends on a variable"
                val kv = Evaluator.evalOrNull(k, emptyMap(), MC) ?: return "factor undefined"
                if (kv.abs() < ZERO_TOL) return "factor is zero"
                val expected = if (kv.signum() < 0) b.op.reversedBySign() else b.op
                if (a.op != expected) return "relation should be ${expected.symbol}"
                if (!equivalent(a.lhs, Simplifier.mul(k, b.lhs), domain) || !equivalent(a.rhs, Simplifier.mul(k, b.rhs), domain)) {
                    return "sides are not multiplied by the factor"
                }
                null
            }
            is Transform.ApplyBoth -> applyBoth(b, a, t.function, domain)
            Transform.ZeroProduct -> zeroProduct(b, a, domain)
            is Transform.Substitute -> {
                if (b !is Relation || a !is Relation) return "Substitute needs relations"
                val back = Relation(a.lhs.substitute(t.name, t.definition), a.op, a.rhs.substitute(t.name, t.definition))
                sameRelation(b, back, domain)
            }
            Transform.Conclude -> conclude(b, a, domain)
            is Transform.Recompute -> {
                val checker = synchronized(checkers) { checkers[t.operation] ?: checkers[t.operation.substringBefore(';')] }
                    ?: return "no checker for ${t.operation}"
                checker(step)
            }
        }
    }

    private fun rewrite(b: Statement, a: Statement, domain: Map<String, VarRange>): String? = when {
        b is Statement.Expression && a is Statement.Expression ->
            if (equivalent(b.expr, a.expr, domain)) null else "expressions are not equivalent"
        b is Relation && a is Relation -> sameRelation(b, a, domain)
        b is Statement.AllOf && a is Statement.AllOf -> linearSystemsEquivalent(b.relations, a.relations)
        b is Statement.AnyOf && a is Statement.AnyOf ->
            if (b.relations.size == a.relations.size && b.relations.zip(a.relations).all { (x, y) -> sameRelation(x, y, domain) == null }) {
                null
            } else {
                "alternatives differ"
            }
        else -> "rewrite between different kinds of statement"
    }

    /**
     * Two relations are the same when L'−R' = k·(L−R) for a constant k ≠ 0 (k > 0 keeps an inequality, k < 0 flips
     * it), or when the sides are swapped with the relation read the other way.
     */
    fun sameRelation(b: Relation, a: Relation, domain: Map<String, VarRange>): String? {
        val db = Simplifier.simplify(b.difference)
        val da = Simplifier.simplify(a.difference)
        if (db == Expr.ZERO && da == Expr.ZERO) return if (a.op == b.op) null else "relation changed"
        val k = constantRatio(da, db, domain) ?: return "the new relation is not a constant multiple of the old one"
        val expected = when {
            k.signum() > 0 -> b.op
            else -> b.op.reversedBySign()
        }
        return if (a.op == expected) null else "relation should be ${expected.symbol}"
    }

    /** k with num = k·den as functions, when k is a non-zero constant; null otherwise. */
    private fun constantRatio(num: Expr, den: Expr, domain: Map<String, VarRange>): BigDecimal? {
        val ratio = Simplifier.simplify(Simplifier.div(num, den))
        if (ratio.variables().isEmpty()) {
            val v = Evaluator.evalOrNull(ratio, emptyMap(), MC) ?: return null
            return v.takeIf { it.abs() > ZERO_TOL }
        }
        // Numeric: find k at one point, then prove num ≡ k·den.
        val vars = (num.variables() + den.variables()).sorted()
        for (x in listOf("1.3", "2.7", "-0.6", "0.41", "-3.2", "5.5")) {
            val env = vars.associateWith { BigDecimal(x) }
            val dv = Evaluator.evalOrNull(den, env, MC) ?: continue
            val nv = Evaluator.evalOrNull(num, env, MC) ?: continue
            if (dv.abs() < ZERO_TOL) continue
            val k = nv.divide(dv, MC)
            if (k.abs() < ZERO_TOL) return null
            val kExpr = Expr.Num(Rational.of(k.round(MathContext(30))))
            return if (equivalent(num, Simplifier.mul(kExpr, den), domain)) k else null
        }
        return null
    }

    private fun applyBoth(b: Statement, a: Statement, fn: String, domain: Map<String, VarRange>): String? {
        if (b !is Relation || a !is Relation) return "ApplyBoth needs relations"
        val f: (Expr) -> Expr = when (fn) {
            "ln" -> { e -> Simplifier.apply(com.ahmadmol.enmath.core.math.ast.Func.LN, listOf(e)) }
            "exp" -> { e -> Simplifier.pow(Expr.E, e) }
            "cube" -> { e -> Simplifier.pow(e, Expr.num(3)) }
            "cbrt" -> { e -> Simplifier.pow(e, Expr.num(1, 3)) }
            else -> return "unknown function $fn"
        }
        if (a.op != b.op) return "increasing functions keep the relation"
        val okL =
            equivalent(a.lhs, f(b.lhs), domain) || equivalent(Simplifier.sub(a.lhs, a.rhs), Simplifier.sub(f(b.lhs), f(b.rhs)), domain)
        if (!okL) return "sides are not $fn of the previous sides"
        return null
    }

    private fun zeroProduct(b: Statement, a: Statement, domain: Map<String, VarRange>): String? {
        if (b !is Relation || b.op != RelOp.EQ || a !is Statement.AnyOf) return "zero product needs an equation and alternatives"
        if (a.relations.any { it.op != RelOp.EQ }) return "alternatives must be equations"
        val product = Simplifier.mul(a.relations.map { Simplifier.simplify(it.difference) })
        return if (constantRatio(product, Simplifier.simplify(b.difference), domain) !=
            null
        ) {
            null
        } else {
            "factors do not multiply to the equation"
        }
    }

    // ---- final answers ----

    private fun conclude(b: Statement, a: Statement, domain: Map<String, VarRange>): String? = when {
        a is Statement.Solutions && b is Relation -> solutionsOf(listOf(b), any = false, a.variable, a.set, domain)
        a is Statement.Solutions && b is Statement.AnyOf -> solutionsOf(b.relations, any = true, a.variable, a.set, domain)
        a is Statement.Solutions && b is Statement.AllOf -> solutionsOf(b.relations, any = false, a.variable, a.set, domain)
        a is Statement.Points && b is Statement.AllOf -> pointsOf(b.relations, a)
        else -> "unsupported conclusion"
    }

    private fun holds(r: Relation, env: Map<String, BigDecimal>): Boolean? {
        val l = Evaluator.evalOrNull(r.lhs, env, MC) ?: return null
        val rr = Evaluator.evalOrNull(r.rhs, env, MC) ?: return null
        val d = l.subtract(rr, MC)
        val zero = d.signum() == 0 ||
            d.abs() <= ZERO_TOL.multiply(maxOf(BigDecimal.ONE, l.abs(), rr.abs())) &&
            !genuinelyTiny(l, rr, d) &&
            !tinyAgainstZero(r, l, rr, env)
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

    /**
     * Two sides that are both tiny but not zero are compared relatively: `e^(−2470)` against `e^(−1231)` at a far
     * probe point is not an equality. (A tiny value against an exact 0 stays a zero: it may be rounding noise.)
     */
    private fun genuinelyTiny(l: BigDecimal, r: BigDecimal, d: BigDecimal): Boolean {
        if (l.signum() != 0 &&
            r.signum() != 0 &&
            l.abs() < TINY &&
            r.abs() < TINY
        ) {
            return d.abs() > ZERO_TOL.multiply(maxOf(l.abs(), r.abs()))
        }
        return false
    }

    private val TINY = BigDecimal("1e-30")

    /**
     * A tiny side against an exact 0 is a zero only when it is rounding noise of larger terms (`3·(1/3) − 1`). A side
     * whose own terms are tiny is a genuinely non-zero value: `e^(2x) + 3e^x` at x = −1234.5, `x⁴` at x = 10⁻⁹.
     */
    private fun tinyAgainstZero(r: Relation, l: BigDecimal, rr: BigDecimal, env: Map<String, BigDecimal>): Boolean {
        val (side, value) = when {
            rr.signum() == 0 && l.signum() != 0 -> r.lhs to l
            l.signum() == 0 && rr.signum() != 0 -> r.rhs to rr
            else -> return false
        }
        if (value.abs() >= TINY) return false
        val scale = termScale(side, env) ?: return false
        return value.abs() > ZERO_TOL.multiply(scale)
    }

    /** Size of the terms that make up [e]: the rounding noise of its value is relative to it. */
    private fun termScale(e: Expr, env: Map<String, BigDecimal>): BigDecimal? = when (e) {
        is Expr.Add -> e.terms.map { termScale(it, env) ?: return null }.maxOrNull()
        is Expr.Mul -> e.factors.fold(BigDecimal.ONE) { acc, f -> acc.multiply(termScale(f, env) ?: return null, MC) }
        is Expr.Pow -> {
            val n = (e.exp as? Expr.Num)?.value?.toIntOrNull()
            when {
                n != null && n > 0 -> termScale(e.base, env)?.pow(n, MC)
                e.base.variables().isEmpty() -> Evaluator.evalOrNull(e, env, MC)?.abs() // e^u, a^u: relative noise only
                else -> Evaluator.evalOrNull(e, env, MC)?.abs()?.max(BigDecimal.ONE)
            }
        }
        is Expr.Fn -> Evaluator.evalOrNull(e, env, MC)?.abs()?.max(BigDecimal.ONE)
        else -> Evaluator.evalOrNull(e, env, MC)?.abs()
    }

    private fun truth(rs: List<Relation>, any: Boolean, env: Map<String, BigDecimal>): Boolean? {
        val values = rs.map { holds(it, env) }
        if (any) {
            return if (values.any { it == true }) {
                true
            } else if (values.all { it == false }) {
                false
            } else {
                null
            }
        }
        return if (values.any { it == null }) null else values.all { it == true }
    }

    private fun solutionsOf(rs: List<Relation>, any: Boolean, v: String, set: RealSet, domain: Map<String, VarRange>): String? {
        // 1. Every listed value satisfies the problem exactly where possible.
        val listed = when (set) {
            is RealSet.Finite -> set.values
            is RealSet.Union -> set.points
            else -> emptyList()
        }
        for (x in listed) {
            val env = mapOf(v to Evaluator.eval(x, emptyMap(), MC))
            if (truth(rs, any, env) != true) return "value $x does not satisfy the problem"
            if (rs.all { it.op == RelOp.EQ } && !any && rs.size == 1) {
                val residual = Simplifier.simplify(rs[0].difference.substitute(v, x))
                if (residual.variables().isEmpty() && residual != Expr.ZERO && Algebra.expand(residual) != Expr.ZERO) {
                    val num = Evaluator.evalOrNull(residual, emptyMap(), MC) ?: return "value $x leaves an undefined residual"
                    if (num.abs() > ZERO_TOL) return "value $x leaves residual $residual"
                }
            }
        }
        // 2. Completeness for polynomial equations: Sturm count of distinct real roots.
        if (rs.size == 1 && rs[0].op == RelOp.EQ && !any) {
            val poly = polynomialOf(rs[0], v)
            if (poly != null) {
                val count = if (poly.isZero) -1 else poly.realRootCount()
                val listedCount = when (set) {
                    is RealSet.Finite -> set.values.size
                    RealSet.Empty -> 0
                    RealSet.All -> -1
                    else -> -2
                }
                // A denominator in x may cancel in the canonical form ((2x + 1)x²/(3x)): its zeros are not solutions.
                val cancelled = hasVariableDenominator(rs[0].lhs, v) || hasVariableDenominator(rs[0].rhs, v)
                if (if (cancelled) listedCount > count else count != listedCount) {
                    return "expected $count real solution(s), listed $listedCount"
                }
            }
        }
        // 3. Sampling: membership agrees with the truth of the problem around every boundary and between them.
        val probes = probePoints(set, rs, v)
        for (p in probes) {
            val x = p.x
            // An exact boundary where the problem is undefined (a pole, the edge of ln's domain) is never a solution.
            if (p.exact != null && set.contains(x) && undefinedAt(rs, v, p.exact)) {
                return "set contains $v = ${x.round(MathContext(8))}, where the problem is undefined"
            }
            val env = mapOf(v to x)
            val truth = truth(rs, any, env) ?: continue
            val r = domain[v]
            if (r != null && !r.contains(x.toDouble())) continue
            if (truth != set.contains(x)) {
                // A rounded boundary such as 1/3 may sit on a pole or on the edge of a logarithm's domain, where the
                // problem is undefined and its computed value depends on the rounding.
                if (p.exact != null && unstable(rs, v, p.exact)) continue
                return "set disagrees with the problem at $v = ${x.round(MathContext(8))}"
            }
        }
        return null
    }

    private fun hasVariableDenominator(e: Expr, v: String): Boolean = when (e) {
        is Expr.Pow ->
            (e.exp as? Expr.Num)?.value?.signum?.let { it < 0 } == true &&
                e.base.contains(v) ||
                hasVariableDenominator(e.base, v) ||
                hasVariableDenominator(e.exp, v)
        is Expr.Add -> e.terms.any { hasVariableDenominator(it, v) }
        is Expr.Mul -> e.factors.any { hasVariableDenominator(it, v) }
        is Expr.Fn -> e.args.any { hasVariableDenominator(it, v) }
        else -> false
    }

    /** The problem has no stable value at the exact point [at]: undefined there, or changing with the working precision. */
    private fun unstable(rs: List<Relation>, v: String, at: Expr): Boolean {
        for (r in rs) {
            val low = differenceAt(r, v, at, MC) ?: return true
            val high = differenceAt(r, v, at, MC_HIGH) ?: return true
            if (low.subtract(high, MC).abs() > BigDecimal("1e-20").multiply(maxOf(BigDecimal.ONE, high.abs()))) return true
        }
        return false
    }

    /** Undefined at the exact point [at]: no value at 100 digits, or a pole (the value blows up with the precision). */
    private fun undefinedAt(rs: List<Relation>, v: String, at: Expr): Boolean = rs.any { r ->
        if (exactlyUndefined(r.lhs, v, at) || exactlyUndefined(r.rhs, v, at)) return@any true
        val high = differenceAt(r, v, at, MC_HIGH) ?: return@any true
        high.abs() > POLE && unstable(listOf(r), v, at)
    }

    /** A denominator is 0, an even root's radicand is negative, or a logarithm's argument is ≤ 0, exactly at [at]. */
    internal fun exactlyUndefined(e: Expr, v: String, at: Expr): Boolean {
        fun signAt(u: Expr): Int? {
            val value = Simplifier.simplify(u.substitute(v, at))
            return (value as? Expr.Num)?.value?.signum
                ?: Evaluator.evalOrNull(value, emptyMap(), MC_HIGH)?.let { if (it.abs() < NEAR_ZERO) 0 else it.signum() }
        }
        if (!e.contains(v)) return false
        return when (e) {
            is Expr.Pow -> {
                val ex = (e.exp as? Expr.Num)?.value
                val evenRoot = ex != null && !ex.isInteger && !ex.den.testBit(0)
                val sign = if (ex != null && (ex.signum < 0 || evenRoot)) signAt(e.base) else null
                (sign != null && (ex!!.signum < 0 && sign == 0 || evenRoot && sign < 0)) ||
                    exactlyUndefined(e.base, v, at) ||
                    exactlyUndefined(e.exp, v, at)
            }
            is Expr.Fn -> (e.fn == Func.LN || e.fn == Func.LOG) &&
                (signAt(e.args[0])?.let { it <= 0 } == true) ||
                e.args.any { exactlyUndefined(it, v, at) }
            is Expr.Add -> e.terms.any { exactlyUndefined(it, v, at) }
            is Expr.Mul -> e.factors.any { exactlyUndefined(it, v, at) }
            else -> false
        }
    }

    private fun differenceAt(r: Relation, v: String, at: Expr, mc: MathContext): BigDecimal? {
        val env = mapOf(v to (Evaluator.evalOrNull(at, emptyMap(), mc) ?: return null))
        val l = Evaluator.evalOrNull(r.lhs, env, mc) ?: return null
        val rr = Evaluator.evalOrNull(r.rhs, env, mc) ?: return null
        return l.subtract(rr, mc)
    }

    /** A sample point; [exact] is set for a boundary known exactly (an end of the answer or a rational root). */
    private class Probe(val x: BigDecimal, val exact: Expr? = null)

    private fun polynomialOf(r: Relation, v: String): UPoly? {
        val d = Simplifier.simplify(r.difference)
        UPoly.from(d, v)?.let { return it }
        return null
    }

    private fun probePoints(set: RealSet, rs: List<Relation>, v: String): List<Probe> {
        val marks = sortedSetOf<BigDecimal>()
        val exact = HashMap<BigDecimal, Expr>()
        fun add(e: Expr) {
            Evaluator.evalOrNull(e, emptyMap(), MC)?.let {
                marks += it
                exact.putIfAbsent(it, e)
            }
        }
        when (set) {
            is RealSet.Finite -> set.values.forEach(::add)
            is RealSet.Union -> {
                set.points.forEach(::add)
                set.intervals.forEach { iv ->
                    (iv.low as? Bound.Finite)?.let { add(it.value) }
                    (iv.high as? Bound.Finite)?.let { add(it.value) }
                }
            }
            else -> Unit
        }
        // Rational roots of polynomial sides give the problem's own boundaries.
        for (r in rs) {
            polynomialOf(r, v)?.rationalRoots()?.forEach { add(Expr.Num(it)) }
        }
        val out = ArrayList<Probe>()
        val eps = BigDecimal("1e-9")
        val list = marks.toList()
        for (m in list) {
            out += Probe(m, exact[m])
            out += Probe(m.add(eps))
            out += Probe(m.subtract(eps))
        }
        list.zipWithNext().forEach { (p, q) -> out += Probe(p.add(q).divide(BigDecimal(2), MC)) }
        val far = listOf("-1000000", "-1234.5", "-17.25", "-2.5", "-0.31", "0", "0.37", "1.9", "3.7", "21.5", "4321.5", "1000000")
        far.forEach { out += Probe(BigDecimal(it)) }
        return out
    }

    private fun pointsOf(rs: List<Relation>, a: Statement.Points): String? {
        for (p in a.points) {
            val env = p.mapValues { Evaluator.eval(it.value, emptyMap(), MC) }
            if (rs.any { holds(it, env) != true }) return "point does not satisfy the system"
        }
        // Linear systems: a unique solution needs full rank; no solution / infinitely many are checked by rank too.
        val matrix = LinearCheck.augmented(rs, a.variables) ?: return null
        val (rankA, rankAug) = LinearCheck.ranks(matrix)
        return when {
            a.infinite -> if (rankA == rankAug && rankA < a.variables.size) null else "system does not have infinitely many solutions"
            a.points.isEmpty() -> if (rankA < rankAug) null else "system has a solution"
            else -> if (rankA == a.variables.size && rankAug == rankA) null else "solution is not unique"
        }
    }

    private fun linearSystemsEquivalent(b: List<Relation>, a: List<Relation>): String? {
        val vars = (b + a).flatMap { (it.lhs.variables() + it.rhs.variables()) }.distinct().sorted()
        val mb = LinearCheck.augmented(b, vars) ?: return "not a linear system"
        val ma = LinearCheck.augmented(a, vars) ?: return "not a linear system"
        val rb = LinearCheck.ranks(mb).second
        val ra = LinearCheck.ranks(ma).second
        val rboth = LinearCheck.ranks(mb + ma).second
        return if (rb == ra && ra == rboth) null else "the new system is not equivalent"
    }

    // ---- calculus checks by numeric differentiation at high precision ----

    private fun derivativeCheck(s: Step): String? {
        val f = (s.before as? Statement.Expression)?.expr ?: return "derivative needs expressions"
        val d = (s.after as? Statement.Expression)?.expr ?: return "derivative needs expressions"
        return compareDerivative(f, d)
    }

    private fun antiderivativeCheck(s: Step): String? {
        val f = (s.before as? Statement.Expression)?.expr ?: return "antiderivative needs expressions"
        val big = (s.after as? Statement.Expression)?.expr ?: return "antiderivative needs expressions"
        return compareDerivative(big, f)
    }

    /**
     * True when d is the derivative of f: central differences at 80 digits, 12 points. The points after the first 14
     * are only reached for functions defined on a short interval or a half-line far from 0 (√(1 − x²), ln(x − 4)).
     */
    fun compareDerivative(f: Expr, d: Expr): String? {
        val vars = (f.variables() + d.variables())
        if (vars.size > 1) return "more than one variable"
        val v = vars.firstOrNull() ?: return if (Equivalence.check(d, Expr.ZERO).isEquivalent) null else "derivative of a constant is 0"
        val mc = MathContext(80, RoundingMode.HALF_EVEN)
        val h = BigDecimal("1e-25")
        var checked = 0
        for (x in listOf("0.3", "1.7", "-0.8", "2.4", "-2.9", "0.55", "3.3", "-1.45", "4.1", "0.9", "-3.7", "1.15", "5.2", "-0.15") +
            EXTRA_POINTS) {
            val x0 = BigDecimal(x)
            val fp = Evaluator.evalOrNull(f, mapOf(v to x0.add(h)), mc) ?: continue
            val fm = Evaluator.evalOrNull(f, mapOf(v to x0.subtract(h)), mc) ?: continue
            val dv = Evaluator.evalOrNull(d, mapOf(v to x0), mc) ?: continue
            val numeric = fp.subtract(fm, mc).divide(h.multiply(BigDecimal(2)), mc)
            val tol = BigDecimal("1e-20").multiply(maxOf(BigDecimal.ONE, dv.abs()))
            if (numeric.subtract(dv, mc).abs() > tol) return "derivative differs at $v = $x"
            checked++
            if (checked >= 12) break
        }
        return if (checked >= 6) null else "too few points in the domain"
    }
}

/** Exact rank computations for linear systems (verification of 2×2 and 3×3 systems). */
internal object LinearCheck {
    /** Rows [a1 … an | b] for relations Σ ai·xi = b; null when a relation is not linear with rational coefficients. */
    fun augmented(rs: List<Relation>, vars: List<String>): List<List<Rational>>? = rs.map { r ->
        if (r.op != RelOp.EQ) return null
        val d = Algebra.expand(Simplifier.simplify(r.difference))
        val row = ArrayList<Rational>()
        var rest: Expr = d
        for (v in vars) {
            val c = Algebra.coefficients(rest, v) ?: return null
            if (c.size > 2) return null
            val a = (c.getOrElse(1) { Expr.ZERO } as? Expr.Num)?.value ?: return null
            row += a
            rest = c[0]
        }
        val const = (Simplifier.simplify(rest) as? Expr.Num)?.value ?: return null
        row += -const
        row
    }

    /** (rank of coefficients, rank of augmented). */
    fun ranks(m: List<List<Rational>>): Pair<Int, Int> {
        if (m.isEmpty()) return 0 to 0
        val n = m[0].size - 1
        return rank(m.map { it.subList(0, n) }) to rank(m)
    }

    fun rank(m0: List<List<Rational>>): Int {
        val m = m0.map { it.toMutableList() }.toMutableList()
        if (m.isEmpty()) return 0
        val cols = m[0].size
        var r = 0
        for (c in 0 until cols) {
            val pivot = (r until m.size).firstOrNull { !m[it][c].isZero } ?: continue
            m[r] = m[pivot].also { m[pivot] = m[r] }
            for (i in m.indices) {
                if (i == r || m[i][c].isZero) continue
                val f = m[i][c] / m[r][c]
                for (j in c until cols) m[i][j] = m[i][j] - f * m[r][j]
            }
            r++
            if (r == m.size) break
        }
        return r
    }
}
