package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.render.Bidi
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.model.StudyStage
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

/** Thrown inside the solvers for out-of-scope input; the facade turns it into `Outcome.Unsupported`. */
internal class SolveException(val key: String, val args: Map<String, String> = emptyMap(), val log: String = "") : RuntimeException(key)

internal fun unsupported(key: String, vararg args: Pair<String, String>): Nothing =
    throw SolveException("solve.unsupported.$key", args.toMap())

/**
 * Steps of one solution. Rule ids are `area.rule`; their explanation key is `solve.area.rule`.
 *
 * Only the last row of a solution is written `S = …` ([finish]); a step inside a solution that concludes on a set
 * (a branch of a split, the roots of an auxiliary unknown) uses the current [role]. [hidden] steps are verified with
 * the others but not shown: the conclusion on the original problem, which checks the whole chain at once.
 */
internal class Work(
    /** Stage whose methods the solver must keep to (null: no restriction). */
    val stage: StudyStage? = null
) {
    val steps = ArrayList<Step>()
    val hidden = ArrayList<Step>()

    /** Role of the sets concluded by [conclude] (a sub-problem concludes on a branch, not on `S`). */
    var role: SetRole = SetRole.SOLUTIONS

    fun add(rule: String, before: Statement, after: Statement, t: Transform = Transform.Rewrite, vararg args: Pair<String, String>) {
        steps += Step(rule, before, after, Message("solve.$rule", args.toMap()), t)
    }

    /** A conclusion inside the solution, with the current [role]. */
    fun conclude(rule: String, before: Statement, set: RealSet, variable: String, vararg args: Pair<String, String>) {
        val after = Statement.Solutions(variable, set, role)
        val last = steps.lastOrNull()
        if (last != null && last.transform == Transform.Conclude && last.before == before && last.after == after) return
        add(rule, before, after, Transform.Conclude, *args)
    }

    /** Runs [block] with conclusions in [r] (branches, auxiliary unknowns). */
    fun <T> within(r: SetRole, block: () -> T): T {
        val saved = role
        role = r
        try {
            return block()
        } finally {
            role = saved
        }
    }

    /** True when the last row already gives the answer [set] as `S = …`. */
    fun finished(set: RealSet): Boolean {
        val a = steps.lastOrNull()?.after as? Statement.Solutions ?: return false
        return a.role == SetRole.SOLUTIONS && a.set == set && steps.last().transform == Transform.Conclude
    }

    /**
     * The one `S = …` row at the end. Its before is the first statement of [candidates], after the last row's own
     * result, from which the answer follows (verified here, so the row reads as the next line of the working); a
     * sub-problem (role other than [SetRole.SOLUTIONS]) concludes on its role instead. Nothing is added when the last
     * row already concluded on [set].
     */
    fun finish(
        rule: String,
        set: RealSet,
        variable: String,
        candidates: List<Statement>,
        vararg args: Pair<String, String>,
        lastFirst: Boolean = true
    ) {
        if (role != SetRole.SOLUTIONS) {
            val before =
                (listOfNotNull(steps.lastOrNull()?.after) + candidates).firstOrNull { it !is Statement.Solutions && it !is Statement.Table }
                    ?: candidates.last()
            conclude(rule, before, set, variable, *args)
            return
        }
        if (finished(set)) return
        val after = Statement.Solutions(variable, set)
        val last = listOfNotNull(steps.lastOrNull()?.after).filter { (variablesOf(it) - variable).isEmpty() }
        val options = if (lastFirst) last + finiteForm(set, variable) + candidates else candidates + last + finiteForm(set, variable)
        val before =
            options.firstOrNull { b -> b !is Statement.Solutions && b !is Statement.Table && b !is Statement.Points && verifies(b, after) }
                ?: candidates.last()
        add(rule, before, after, Transform.Conclude, *args)
    }

    private fun variablesOf(s: Statement): Set<String> = when (s) {
        is Relation -> s.lhs.variables() + s.rhs.variables()
        is Statement.AnyOf -> s.relations.flatMap { it.lhs.variables() + it.rhs.variables() }.toSet()
        is Statement.AllOf -> s.relations.flatMap { it.lhs.variables() + it.rhs.variables() }.toSet()
        is Statement.Expression -> s.expr.variables()
        else -> emptySet()
    }

    private fun verifies(before: Statement, after: Statement): Boolean {
        val step = Step("solve.finish", before, after, Message("solve.finish"), Transform.Conclude)
        return try {
            com.ahmadmol.enmath.core.math.verify.StepVerifier.verify(step) == null && SolveChecks.concludeExtra(step) == null
        } catch (_: ArithmeticException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun finiteForm(set: RealSet, v: String): List<Statement> {
        val values = (set as? RealSet.Finite)?.values ?: return emptyList()
        if (values.isEmpty()) return emptyList()
        val rels = values.map { Relation(Expr.Var(v), RelOp.EQ, it) }
        return listOf(if (rels.size == 1) rels[0] else Statement.AnyOf(rels))
    }

    /** A verified but hidden conclusion (the original problem and its answer). */
    fun check(before: Statement, after: Statement) {
        hidden += Step("solve.check", before, after, Message("solve.check"), Transform.Conclude)
    }
}

internal object Fmt {
    fun t(e: Expr): String = ExprPrinter.unicode(e)

    /** [t] in the order the step wrote the terms (see [Relation.asWritten]). */
    fun written(e: Expr): String = ExprPrinter.unicodeAsWritten(e)
    fun t(r: Rational): String = ExprPrinter.unicode(Expr.Num(r))

    /** A number as it is substituted in a formula: negative numbers get brackets, `(−3)`. */
    fun p(r: Rational): String = if (r.signum < 0 || !r.isInteger) "(" + t(r) + ")" else t(r)
    fun p(e: Expr): String = if (e is Expr.Num) {
        p(e.value)
    } else if (e is Expr.Add || t(e).startsWith("−")) {
        "(" + t(e) + ")"
    } else {
        t(e)
    }

    fun list(values: List<Expr>): String = values.joinToString(" ، ") { t(it) }

    /**
     * A list argument in both languages: `name` for Arabic (`0 و 2`, `a ، b و c`) and `name_en` for English
     * (`0 and 2`); the English template uses `{name_en}`, so no Arabic joiner reaches the English text. Each Arabic
     * item is isolated left-to-right (`−1` keeps its sign on the left), and the list reads from right to left.
     */
    fun listArgs(name: String, items: List<String>): Array<Pair<String, String>> = arrayOf(
        name to join(items.map { Bidi.isolate(it) }, " ، ", " و "),
        "${name}_en" to join(items, ", ", " and ")
    )

    private fun join(items: List<String>, sep: String, last: String): String =
        if (items.size <= 1) items.joinToString("") else items.dropLast(1).joinToString(sep) + last + items.last()
    fun rel(r: Relation): String = r.text()
}

internal object X {
    val MC: MathContext = MathContext(50, RoundingMode.HALF_EVEN)
    private val TOL = BigDecimal("1e-30")

    fun s(e: Expr): Expr = Simplifier.simplify(e)
    fun n(r: Rational): Expr = Expr.Num(r)
    fun n(i: Int): Expr = Expr.num(i)
    fun v(name: String): Expr = Expr.Var(name)
    fun rel(l: Expr, op: RelOp, r: Expr) = Relation(l, op, r)

    fun value(e: Expr): BigDecimal = Evaluator.eval(e, emptyMap(), MC)
    fun valueOrNull(e: Expr): BigDecimal? = try {
        Evaluator.evalOrNull(e, emptyMap(), MC)
    } catch (_: IllegalArgumentException) {
        null
    }

    fun sign(e: Expr): Int {
        val x = value(e)
        return if (x.abs() < TOL) 0 else x.signum()
    }

    fun same(a: Expr, b: Expr): Boolean = (value(a) - value(b)).abs() < TOL
    fun compare(a: Expr, b: Expr): Int = if (same(a, b)) 0 else value(a).compareTo(value(b))

    fun sortValues(values: List<Expr>): List<Expr> {
        val out = ArrayList<Expr>()
        for (x in values.sortedWith { a, b -> compare(a, b) }) if (out.none { same(it, x) }) out += x
        return out
    }

    fun finite(values: List<Expr>): RealSet = sortValues(values).let { if (it.isEmpty()) RealSet.Empty else RealSet.Finite(it) }

    /** Polynomial in [v] with rational coefficients, or null. */
    fun poly(e: Expr, v: String): UPoly? = try {
        UPoly.from(s(e), v)
    } catch (_: ArithmeticException) {
        null
    }

    fun poly(r: Relation, v: String): UPoly? = poly(r.difference, v)

    fun lcmDen(values: List<Rational>): BigInteger = values.fold(BigInteger.ONE) { acc, r -> IntegerMath.lcm(acc, r.den) }

    /** Raw product that prints as the textbook writes it: `2(x − 1)(x + 3)²`. */
    fun product(constant: Rational, factors: List<Pair<Expr, Int>>): Expr {
        val parts = ArrayList<Expr>()
        if (!constant.isOne || factors.isEmpty()) parts += n(constant)
        for ((f, m) in factors) parts += if (m == 1) f else Expr.Pow(f, n(m))
        return if (parts.size == 1) parts[0] else Expr.Mul(parts)
    }

    /** True when [e] (raw) contains a function or power that makes it transcendental in [v]. */
    fun hasFn(e: Expr, v: String, fn: Func): Boolean = when (e) {
        is Expr.Fn -> (e.fn == fn && e.contains(v)) || e.args.any { hasFn(it, v, fn) }
        is Expr.Add -> e.terms.any { hasFn(it, v, fn) }
        is Expr.Mul -> e.factors.any { hasFn(it, v, fn) }
        is Expr.Pow -> hasFn(e.base, v, fn) || hasFn(e.exp, v, fn)
        else -> false
    }

    fun hasExp(e: Expr, v: String): Boolean = when (e) {
        is Expr.Pow -> (e.exp.contains(v)) || hasExp(e.base, v)
        is Expr.Fn -> e.fn == Func.EXP && e.contains(v) || e.args.any { hasExp(it, v) }
        is Expr.Add -> e.terms.any { hasExp(it, v) }
        is Expr.Mul -> e.factors.any { hasExp(it, v) }
        else -> false
    }

    /** Denominators of a raw expression that contain [v]: bases of negative integer powers. */
    fun denominators(e: Expr, v: String, out: MutableList<Expr> = ArrayList()): MutableList<Expr> {
        when (e) {
            is Expr.Pow -> {
                val k = (e.exp as? Expr.Num)?.value
                if (k != null && k.signum < 0 && e.base.contains(v)) out += e.base
                denominators(e.base, v, out)
                denominators(e.exp, v, out)
            }
            is Expr.Add -> e.terms.forEach { denominators(it, v, out) }
            is Expr.Mul -> e.factors.forEach { denominators(it, v, out) }
            is Expr.Fn -> e.args.forEach { denominators(it, v, out) }
            else -> Unit
        }
        return out
    }

    /** Arguments of ln that contain [v]. */
    fun lnArgs(e: Expr, v: String, out: MutableList<Expr> = ArrayList()): MutableList<Expr> {
        when (e) {
            is Expr.Fn -> {
                if (e.fn == Func.LN && e.contains(v)) out += e.arg
                e.args.forEach { lnArgs(it, v, out) }
            }
            is Expr.Pow -> {
                lnArgs(e.base, v, out)
                lnArgs(e.exp, v, out)
            }
            is Expr.Add -> e.terms.forEach { lnArgs(it, v, out) }
            is Expr.Mul -> e.factors.forEach { lnArgs(it, v, out) }
            else -> Unit
        }
        return out
    }

    /** Top-level terms of a raw sum, nested sums flattened (`a − (b + c)` keeps `−(b + c)` as one term). */
    fun terms(e: Expr): List<Expr> = if (e is Expr.Add) e.terms.flatMap { terms(it) } else listOf(e)

    /** Replaces every subtree equal to [target] (after simplification) by [by]. */
    fun replace(e: Expr, target: Expr, by: Expr): Expr {
        if (e == target) return by
        return when (e) {
            is Expr.Add -> Expr.Add(e.terms.map { replace(it, target, by) })
            is Expr.Mul -> Expr.Mul(e.factors.map { replace(it, target, by) })
            is Expr.Pow -> Expr.Pow(replace(e.base, target, by), replace(e.exp, target, by))
            is Expr.Fn -> Expr.Fn(e.fn, e.args.map { replace(it, target, by) })
            else -> e
        }
    }

    /** Nested sums of the raw input flattened for display: `(a + b) + c` → `a + b + c`; nothing else changes. */
    fun flat(e: Expr): Expr = when (e) {
        is Expr.Add -> Expr.Add(e.terms.flatMap { t -> flat(t).let { if (it is Expr.Add) it.terms else listOf(it) } })
        is Expr.Mul -> Expr.Mul(e.factors.map(::flat))
        is Expr.Pow -> Expr.Pow(flat(e.base), flat(e.exp))
        is Expr.Fn -> Expr.Fn(e.fn, e.args.map(::flat))
        else -> e
    }

    fun flat(r: Relation): Relation = Relation(flat(r.lhs), r.op, flat(r.rhs))

    /** Polynomial with integer coefficients, positive leading coefficient, as an expression. */
    fun expr(p: UPoly, v: String): Expr = p.toExpr(v)

    fun isProduct(e: Expr, v: String): Boolean {
        val f = if (e is Expr.Mul) e.factors else return e is Expr.Pow && e.base.contains(v) && e.base is Expr.Add
        return f.count { it.contains(v) } >= 2 ||
            f.any { it is Expr.Pow && it.base.contains(v) && (it.exp as? Expr.Num)?.value?.isInteger == true }
    }
}

/** Factorisation over ℚ with primitive integer factors, as the textbook writes it: `6x² − x − 2 = (2x + 1)(3x − 2)`. */
internal object Factorizer {
    data class Factored(val constant: Rational, val factors: List<Pair<UPoly, Int>>) {
        fun expr(v: String): Expr = X.product(constant, factors.map { X.expr(it.first, v) to it.second })
        val maxDegree: Int get() = factors.maxOfOrNull { it.first.degree } ?: 0
    }

    fun primitive(p: UPoly): Pair<Rational, UPoly> {
        if (p.degree <= 0) return p[0] to UPoly.ONE
        val ints = p.primitiveIntegers()
        var q = UPoly.of(ints.map { Rational.of(it) })
        if (q.leading.signum < 0) q = -q
        return (p.leading / q.leading) to q
    }

    fun factor(p: UPoly): Factored {
        require(!p.isZero)
        val f = p.factor()
        var constant = f.constant
        val out = ArrayList<Pair<UPoly, Int>>()
        for ((r, m) in f.linear) {
            val lin = UPoly.of(listOf(-Rational.of(r.num), Rational.of(r.den)))
            constant /= Rational.of(r.den).pow(m)
            out += lin to m
        }
        if (f.rest.degree > 0) {
            val (c, q) = primitive(f.rest)
            constant *= c
            out += q to 1
        }
        return Factored(constant, out)
    }
}

/** Exact real roots, ascending, written as in the textbook: `(3 − √5)/2`. */
internal object Roots {
    /** p + q√m with m square-free > 1, as `(A + B√m)/C` with integers. */
    fun surd(p: Rational, q: Rational, m: BigInteger): Expr {
        val root = Simplifier.pow(Expr.Num(Rational.of(m)), Expr.HALF)
        if (p.isZero) return Simplifier.mul(Expr.Num(q), root)
        val c = X.lcmDen(listOf(p, q))
        val a = p * Rational.of(c)
        val b = q * Rational.of(c)
        val numer = Expr.Add(listOf(Expr.Num(a), Simplifier.mul(Expr.Num(b), root)))
        return if (c == BigInteger.ONE) numer else Expr.Mul(listOf(numer, Expr.Pow(Expr.Num(Rational.of(c)), Expr.MINUS_ONE)))
    }

    /** √r as k√m / d: (k/d, m) with m square-free; m = 1 for a rational root. */
    fun sqrtParts(r: Rational): Pair<Rational, BigInteger> {
        require(r.signum >= 0)
        if (r.isZero) return Rational.ZERO to BigInteger.ONE
        val (k, m) = IntegerMath.extractPower(r.num * r.den, 2)
        return Rational.of(k, r.den) to m
    }

    fun sqrt(r: Rational): Expr {
        val (k, m) = sqrtParts(r)
        return if (m == BigInteger.ONE) Expr.Num(k) else surd(Rational.ZERO, k, m)
    }

    /** Δ = b² − 4ac. */
    fun delta(a: Rational, b: Rational, c: Rational): Rational = b * b - Rational.of(4) * a * c

    /** Real roots of ax² + bx + c (a ≠ 0), ascending, distinct. */
    fun quadratic(a: Rational, b: Rational, c: Rational): List<Expr> {
        val d = delta(a, b, c)
        if (d.signum < 0) return emptyList()
        val p = -b / (Rational.TWO * a)
        if (d.isZero) return listOf(Expr.Num(p))
        val (k, m) = sqrtParts(d)
        val q = k / (Rational.TWO * a).abs()
        if (m == BigInteger.ONE) return listOf(Expr.Num(p - q), Expr.Num(p + q))
        return listOf(surd(p, -q, m), surd(p, q, m))
    }

    /** Exact real roots of [p], or null when a factor of degree ≥ 3 with real roots is left. */
    fun real(p: UPoly): List<Expr>? {
        if (p.isZero) return null
        val f = Factorizer.factor(p)
        val out = ArrayList<Expr>()
        for ((q, _) in f.factors) {
            when {
                q.degree == 1 -> out += Expr.Num(-q[0] / q[1])
                q.degree == 2 -> out += quadratic(q[2], q[1], q[0])
                q.realRootCount() == 0 -> Unit
                q.degree == 4 && q[1].isZero && q[3].isZero -> {
                    for (t in quadratic(q[4], q[2], q[0])) {
                        if (X.sign(t) > 0) {
                            val r = Simplifier.pow(t, Expr.HALF)
                            out += Simplifier.neg(r)
                            out += r
                        } else if (X.sign(t) == 0) {
                            out += Expr.ZERO
                        }
                    }
                }
                else -> return null
            }
        }
        return X.sortValues(out)
    }
}

/** Finite unions of intervals with exact bounds, for intersections and unions of solution sets. */
internal object Sets {
    /** `lo == null` is −∞, `hi == null` is +∞; a point is `[a, a]`. */
    data class Part(val lo: Expr?, val loClosed: Boolean, val hi: Expr?, val hiClosed: Boolean)

    private fun cmpLo(a: Part, b: Part): Int = when {
        a.lo == null && b.lo == null -> 0
        a.lo == null -> -1
        b.lo == null -> 1
        else -> X.compare(a.lo, b.lo).takeIf { it != 0 } ?: (
            if (a.loClosed == b.loClosed) {
                0
            } else if (a.loClosed) {
                -1
            } else {
                1
            }
            )
    }

    fun parts(s: RealSet): List<Part> = when (s) {
        RealSet.Empty -> emptyList()
        RealSet.All -> listOf(Part(null, false, null, false))
        is RealSet.Finite -> s.values.map { Part(it, true, it, true) }
        is RealSet.Union -> s.intervals.map { iv ->
            Part(
                (iv.low as? Bound.Finite)?.value,
                (iv.low as? Bound.Finite)?.closed ?: false,
                (iv.high as? Bound.Finite)?.value,
                (iv.high as? Bound.Finite)?.closed ?: false
            )
        } + s.points.map { Part(it, true, it, true) }
    }

    private fun valid(p: Part): Boolean {
        if (p.lo == null || p.hi == null) return true
        val c = X.compare(p.lo, p.hi)
        return c < 0 || (c == 0 && p.loClosed && p.hiClosed)
    }

    fun normalize(input: List<Part>): List<Part> {
        val sorted = input.filter(::valid).sortedWith(::cmpLo)
        val out = ArrayList<Part>()
        for (p in sorted) {
            val last = out.lastOrNull()
            if (last == null) {
                out += p
                continue
            }
            val touches = when {
                last.hi == null -> true
                p.lo == null -> true
                else -> {
                    val c = X.compare(p.lo, last.hi)
                    c < 0 || (c == 0 && (last.hiClosed || p.loClosed))
                }
            }
            if (!touches) {
                out += p
                continue
            }
            val hiCmp = when {
                last.hi == null -> 1
                p.hi == null -> -1
                else -> X.compare(last.hi, p.hi)
            }
            out[out.size - 1] = when {
                hiCmp > 0 -> last
                hiCmp < 0 -> last.copy(hi = p.hi, hiClosed = p.hiClosed)
                else -> last.copy(hiClosed = last.hiClosed || p.hiClosed)
            }
        }
        return out
    }

    private fun intersect(a: Part, b: Part): Part {
        val (lo, loClosed) = when {
            a.lo == null -> b.lo to b.loClosed
            b.lo == null -> a.lo to a.loClosed
            else -> when (Integer.signum(X.compare(a.lo, b.lo))) {
                1 -> a.lo to a.loClosed
                -1 -> b.lo to b.loClosed
                else -> a.lo to (a.loClosed && b.loClosed)
            }
        }
        val (hi, hiClosed) = when {
            a.hi == null -> b.hi to b.hiClosed
            b.hi == null -> a.hi to a.hiClosed
            else -> when (Integer.signum(X.compare(a.hi, b.hi))) {
                -1 -> a.hi to a.hiClosed
                1 -> b.hi to b.hiClosed
                else -> a.hi to (a.hiClosed && b.hiClosed)
            }
        }
        return Part(lo, loClosed, hi, hiClosed)
    }

    fun intersect(a: RealSet, b: RealSet): RealSet {
        val out = ArrayList<Part>()
        for (p in parts(a)) for (q in parts(b)) out += intersect(p, q)
        return of(normalize(out))
    }

    fun union(a: RealSet, b: RealSet): RealSet = of(normalize(parts(a) + parts(b)))

    fun union(sets: List<RealSet>): RealSet = of(normalize(sets.flatMap(::parts)))

    /** ℝ minus the given points. */
    fun allBut(points: List<Expr>): RealSet {
        val ps = X.sortValues(points)
        if (ps.isEmpty()) return RealSet.All
        val out = ArrayList<Part>()
        out += Part(null, false, ps[0], false)
        ps.zipWithNext().forEach { (a, b) -> out += Part(a, false, b, false) }
        out += Part(ps.last(), false, null, false)
        return of(out)
    }

    fun minus(s: RealSet, points: List<Expr>): RealSet = intersect(s, allBut(points))

    fun of(parts: List<Part>): RealSet {
        if (parts.isEmpty()) return RealSet.Empty
        if (parts.size == 1 && parts[0].lo == null && parts[0].hi == null) return RealSet.All
        val points = parts.filter { it.lo != null && it.hi != null && it.loClosed && it.hiClosed && X.same(it.lo, it.hi) }
        val intervals = parts - points.toSet()
        if (intervals.isEmpty()) return RealSet.Finite(points.map { it.lo!! })
        return RealSet.Union(
            intervals.map {
                Interval(
                    it.lo?.let { lo -> Bound.Finite(lo, it.loClosed) } ?: Bound.NegInf,
                    it.hi?.let { hi -> Bound.Finite(hi, it.hiClosed) } ?: Bound.PosInf
                )
            },
            points.map { it.lo!! }
        )
    }

    /** `x op a` as a set. */
    fun ray(op: RelOp, a: Expr): RealSet = when (op) {
        RelOp.EQ -> RealSet.Finite(listOf(a))
        RelOp.LT -> of(listOf(Part(null, false, a, false)))
        RelOp.LE -> of(listOf(Part(null, false, a, true)))
        RelOp.GT -> of(listOf(Part(a, false, null, false)))
        RelOp.GE -> of(listOf(Part(a, true, null, false)))
        RelOp.NE -> allBut(listOf(a))
        RelOp.IN -> throw IllegalArgumentException("∈")
    }

    /** Truth of `c op 0` for a constant sign c. */
    fun holds(sign: Int, op: RelOp): Boolean = when (op) {
        RelOp.EQ -> sign == 0
        RelOp.NE -> sign != 0
        RelOp.LT -> sign < 0
        RelOp.LE -> sign <= 0
        RelOp.GT -> sign > 0
        RelOp.GE -> sign >= 0
        RelOp.IN -> false
    }

    /** Polynomial or algebra of the coefficients of a polynomial difference (helper for callers). */
    fun coefficients(e: Expr, v: String): List<Expr>? = Algebra.coefficients(X.s(e), v)
}
