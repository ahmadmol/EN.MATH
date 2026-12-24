package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/** One family of solutions `x = base + k·period`, k ∈ ℤ. */
data class TrigFamily(val base: Expr, val period: Expr)

/** The general solution of a trigonometric equation and its solutions on `[0, 2π[`; no family: no solution. */
data class TrigSolution(val variable: String, val parameter: String, val families: List<TrigFamily>, val principal: List<Expr>)

/**
 * Trigonometric equations of the Baccalaureate in one unknown: `sin u = c`, `cos u = c`, `tan u = c` with c in the
 * table of remarkable values, `sin u = sin w`, `cos u = cos w`, `sin u = ±cos w`, second-degree equations in one of
 * them (with `sin² + cos² = 1` and `cos 2u` when needed) and products equal to 0; u and w are linear in the unknown.
 *
 * Every step is verified: algebra by [StepVerifier], and a step to a general solution by [TrigCheck], which finds the
 * roots of both statements numerically on a window of two turns each way and compares them.
 */
object Trig {
    fun solve(text: String): Outcome<TrigSolution> {
        TrigCheck.ensure()
        return when (val r = readEquation(text)) {
            is Outcome.Unsupported -> r
            is Outcome.Solved -> try {
                val rel = r.value
                val v = (rel.lhs.variables() + rel.rhs.variables()).singleOrNull() ?: unsupported("variables")
                val w = Work()
                val value = Run(v, w).all(rel)
                SolveChecks.guard(Outcome.Solved(value, w.steps + w.hidden, "trig")).let { g ->
                    if (g is Outcome.Solved) Outcome.Solved(value, w.steps, "trig") else g
                }
            } catch (e: SolveException) {
                Outcome.Unsupported(Message(e.key, e.args), e.log)
            } catch (e: ArithmeticException) {
                Outcome.Unsupported(Message("solve.unsupported.trig_form"), "arithmetic: ${e.message}")
            }
        }
    }

    /** True when [text] is an equation with sin, cos or tan of its unknown. */
    fun applies(text: String): Boolean = (readEquation(text) as? Outcome.Solved)?.value?.let { r ->
        (r.lhs.variables() + r.rhs.variables()).any { v -> atoms(r.lhs, v).isNotEmpty() || atoms(r.rhs, v).isNotEmpty() }
    } ?: false

    private val FUNCS = listOf(Func.SIN, Func.COS, Func.TAN)

    internal fun atoms(e: Expr, v: String, out: MutableSet<Expr.Fn> = LinkedHashSet()): MutableSet<Expr.Fn> {
        when (e) {
            is Expr.Fn -> {
                if (e.fn in FUNCS && e.contains(v)) out += e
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

    private fun pi(n: Long, d: Long): Expr = X.s(Simplifier.mul(Expr.num(n, d), Expr.PI))

    /** The angle of the table with f(angle) = c: in [−π/2, π/2] for sin and tan, in [0, π] for cos. */
    internal fun angle(f: Func, c: Expr): Expr? {
        val table = listOf(0L to 1L, 1L to 6L, 1L to 4L, 1L to 3L, 1L to 2L, 2L to 3L, 3L to 4L, 5L to 6L, 1L to 1L)
        val candidates = when (f) {
            Func.COS -> table
            Func.SIN -> table.take(5).flatMap { (n, d) -> listOf(n to d, -n to d) }
            else -> table.take(4).flatMap { (n, d) -> listOf(n to d, -n to d) }
        }
        return candidates.map { (n, d) -> pi(n, d) }.firstOrNull { a -> X.same(X.s(Expr.Fn(f, listOf(a))), c) }
    }

    /** One solution: [v] is the unknown, [w] collects the steps. */
    private class Run(val v: String, val w: Work) {
        val k = if (v == "k") "n" else "k"
        val turn = pi(2, 1)

        fun all(rel: Relation): TrigSolution {
            val found = families(rel)
            val families = found.fold(emptyList<TrigFamily>()) { acc, f -> if (acc.any { same(it, f) }) acc else acc + f }
            if (families.isEmpty()) {
                w.hidden += step("trig.check", rel, Statement.Solutions(v, RealSet.Empty))
                return TrigSolution(v, k, emptyList(), emptyList())
            }
            val general = any(families.map(::relation))
            if (w.steps.last().after != general) w.steps += step("trig.together", rel, general)
            w.hidden += step("trig.check", rel, general)
            val values = principal(families)
            val set = if (values.isEmpty()) RealSet.Empty else RealSet.Finite(values)
            w.steps += step("trig.principal", general, Statement.Solutions(v, set))
            return TrigSolution(v, k, families, values)
        }

        fun relation(f: TrigFamily) = Relation(Expr.Var(v), RelOp.EQ, plusTurns(f.base, f.period), asWritten = true)

        /** `base + 2kπ` as the book writes it, without a zero base. */
        private fun plusTurns(base: Expr, period: Expr): Expr {
            val turns = Expr.Mul(listOf(X.s(Simplifier.div(period, Expr.PI)), Expr.Var(k), Expr.PI).filter { it != Expr.ONE })
            return if (X.s(base) == Expr.ZERO) turns else Expr.Add(X.terms(unknownFirst(base)) + turns)
        }

        /** `2x + π/3`: these lines are printed as written, so the unknown is put first here. */
        private fun unknownFirst(e: Expr): Expr = if (e is Expr.Add) Expr.Add(e.terms.sortedBy { !it.contains(v) }) else e

        private fun any(rs: List<Relation>): Statement = if (rs.size == 1) rs[0] else Statement.AnyOf(rs)

        private fun step(rule: String, before: Statement, after: Statement, vararg args: Pair<String, String>) =
            Step(rule, before, after, Message("solve.$rule", mapOf("x" to v, "k" to k) + args), Transform.Recompute(TrigCheck.ID))

        private fun same(a: TrigFamily, b: TrigFamily): Boolean {
            if (!X.same(a.period, b.period)) return false
            val turns = X.value(X.s(Simplifier.sub(a.base, b.base))).toDouble() / X.value(a.period).toDouble()
            return abs(turns - Math.rint(turns)) < 1e-12
        }

        private fun principal(families: List<TrigFamily>): List<Expr> {
            val out = ArrayList<Expr>()
            for (f in families) {
                val b = X.value(f.base).toDouble()
                val p = X.value(f.period).toDouble()
                val from = ceil(minOf(-b / p, (2 * PI - b) / p) - 1).toInt()
                val to = floor(maxOf(-b / p, (2 * PI - b) / p) + 1).toInt()
                for (i in from..to) {
                    val x = b + i * p
                    if (x > -1e-9 && x < 2 * PI - 1e-9) out += X.s(Simplifier.add(f.base, Simplifier.mul(Expr.num(i), f.period)))
                }
            }
            return X.sortValues(out)
        }

        // ---- the forms ----

        fun families(rel0: Relation, depth: Int = 0): List<TrigFamily> {
            if (depth > 4 || X.denominators(rel0.lhs, v).isNotEmpty() || X.denominators(rel0.rhs, v).isNotEmpty()) unsupported("trig_form")
            var rel = rel0
            twoFunctions(rel)?.let { return it }
            product(rel, depth)?.let { return it }
            rel = oneFunction(rel)
            val atom = (atoms(X.s(rel.lhs), v) + atoms(X.s(rel.rhs), v)).singleOrNull() ?: unsupported("trig_form")
            linear(atom.arg)
            val poly = X.poly(X.replace(X.s(rel.difference), atom, Expr.Var("t")), "t")
            if (poly != null && poly.degree == 2) return quadratic(rel, atom, depth)
            val end = Linear.isolateAtom(rel, atom, v, w, "trig") as? Linear.End.Isolated ?: unsupported("trig_form")
            return value(end.relation, atom)
        }

        /** `f(u) = c` with a number c. */
        private fun value(rel: Relation, atom: Expr.Fn): List<TrigFamily> {
            val c = X.s(rel.rhs)
            if (atom.fn != Func.TAN && abs(X.value(c).toDouble()) > 1 + 1e-12) {
                w.steps += step("trig.outside", rel, Statement.Solutions(v, RealSet.Empty), "atom" to Fmt.t(atom), "c" to Fmt.t(c))
                return emptyList()
            }
            val a = angle(atom.fn, c) ?: unsupported("trig_value", "c" to Fmt.t(c))
            val u = atom.arg
            val known = Relation(atom, RelOp.EQ, Expr.Fn(atom.fn, listOf(a)))
            val quarter = pi(1, 2)
            // sin u = 0, ±1 and cos u = 0, ±1 are read on the circle: one family, not two.
            val direct = when {
                atom.fn == Func.TAN -> null
                X.sign(c) == 0 -> (if (atom.fn == Func.SIN) Expr.ZERO else quarter) to pi(1, 1)
                X.same(c, Expr.ONE) || X.same(c, Expr.MINUS_ONE) -> a to turn
                else -> null
            }
            if (direct != null) {
                return solveFor(rel, u, listOf(direct), "trig.circle", "atom" to Fmt.t(atom), "c" to Fmt.t(c))
            }
            w.add("trig.table", rel, known, Transform.Rewrite, "c" to Fmt.t(c), "f" to atom.fn.name.lowercase(), "a" to Fmt.t(a))
            return split(known, atom.fn, u, a)
        }

        /** `f(u) = f(a)`: the two families of sin and cos, the one of tan. */
        private fun split(rel: Relation, f: Func, u: Expr, a: Expr): List<TrigFamily> = when (f) {
            Func.SIN -> solveFor(rel, u, listOf(a to turn, X.s(Simplifier.sub(Expr.PI, a)) to turn), "trig.sin")
            Func.COS -> solveFor(rel, u, listOf(a to turn, X.s(Simplifier.neg(a)) to turn), "trig.cos")
            else -> solveFor(rel, u, listOf(a to pi(1, 1)), "trig.tan")
        }

        /** From `u = a + period·k` for each pair to the families of x. A pair in which x cancels is impossible or refused. */
        private fun solveFor(rel: Relation, u: Expr, pairs: List<Pair<Expr, Expr>>, rule: String, vararg args: Pair<String, String>): List<TrigFamily> {
            val shown = any(pairs.map { (a, p) -> Relation(unknownFirst(u), RelOp.EQ, plusTurns(a, p), asWritten = true) })
            w.steps += step(rule, rel, shown, "u" to Fmt.t(u), *args)
            val out = ArrayList<TrigFamily>()
            for ((a, p) in pairs) {
                val c = Algebra.coefficients(X.s(Simplifier.sub(u, a)), v)?.takeIf { it.size <= 2 } ?: unsupported("trig_form")
                if (c.size < 2) {
                    val turns = X.value(c[0]).toDouble() / X.value(p).toDouble()
                    if (abs(turns - Math.rint(turns)) < 1e-12) unsupported("trig_form")
                    continue
                }
                val inv = Simplifier.pow(c[1], Expr.MINUS_ONE)
                val period = X.s(Simplifier.mul(inv, p))
                out += TrigFamily(
                    X.s(Algebra.expand(Simplifier.mul(Expr.MINUS_ONE, c[0], inv))),
                    if (X.sign(period) < 0) X.s(Simplifier.neg(period)) else period
                )
            }
            if (out.isEmpty()) {
                w.steps += step("trig.none", shown, Statement.Solutions(v, RealSet.Empty))
            } else {
                val next = any(out.map(::relation))
                if (next.text() != shown.text()) w.steps += step(if (out.size < pairs.size) "trig.solve_one" else "trig.solve_x", shown, next)
            }
            return out
        }

        private fun linear(u: Expr) {
            val c = Algebra.coefficients(u, v)
            if (c == null || c.size != 2 || c[1] !is Expr.Num || c[0].variables().isNotEmpty()) unsupported("trig_form")
        }

        /** `sin u = ± sin w`, `cos u = ± cos w`, `sin u = ± cos w`, also with a numeric w as in `cos x = cos(π/5)`. */
        private fun twoFunctions(rel: Relation): List<TrigFamily>? {
            val given = rel.lhs is Expr.Fn && rel.rhs is Expr.Fn && rel.lhs.fn in FUNCS && rel.rhs.fn in FUNCS
            val a: Expr.Fn
            val b: Expr.Fn
            val sign: Int
            if (given && ((rel.lhs as Expr.Fn).arg.contains(v) != (rel.rhs as Expr.Fn).arg.contains(v))) {
                // One side is a number: keep the angle the student wrote.
                val left = rel.lhs.arg.contains(v)
                a = if (left) rel.lhs else rel.rhs
                b = if (left) rel.rhs else rel.lhs
                sign = 1
                if (a.fn != b.fn && Func.TAN in listOf(a.fn, b.fn)) return null
            } else {
                val terms = (X.s(rel.difference) as? Expr.Add)?.terms?.takeIf { it.size == 2 } ?: return null
                val (c1, f1) = Simplifier.splitCoefficient(terms[0])
                val (c2, f2) = Simplifier.splitCoefficient(terms[1])
                if (f1 !is Expr.Fn || f2 !is Expr.Fn || c1.abs() != c2.abs()) return null
                if (listOf(f1, f2).any { it.fn != Func.SIN && it.fn != Func.COS || !it.contains(v) }) return null
                val swap = if (f1.fn != f2.fn) f2.fn == Func.SIN else atoms(rel.lhs, v).let { f1 !in it && f2 in it }
                a = if (swap) f2 else f1
                b = if (swap) f1 else f2
                sign = if ((c1 / c2).signum < 0) 1 else -1
            }
            linear(a.arg)
            if (b.arg.contains(v)) linear(b.arg)
            val half = pi(1, 2)
            val target = X.s(
                when {
                    a.fn == b.fn && sign > 0 -> b.arg
                    a.fn == Func.COS && b.fn == Func.COS -> Simplifier.sub(Expr.PI, b.arg)
                    a.fn == b.fn -> Simplifier.neg(b.arg)
                    sign > 0 -> Simplifier.sub(half, b.arg)
                    else -> Simplifier.sub(b.arg, half)
                }
            )
            if (a.fn != b.fn && a.fn != Func.SIN) unsupported("trig_form")
            var cur = rel
            val moved = Relation(a, RelOp.EQ, if (sign > 0) b else X.s(Simplifier.neg(b)))
            if (moved.text() != rel.text()) {
                w.add("trig.move", cur, moved)
                cur = moved
            }
            val next = Relation(a, RelOp.EQ, Expr.Fn(a.fn, listOf(target)))
            if (next.text() != cur.text()) {
                w.add("trig.same_function", cur, next, Transform.Rewrite, "b" to Fmt.t(cur.rhs), "f" to Fmt.t(next.rhs))
                cur = next
            }
            return split(cur, a.fn, a.arg, target)
        }

        /** `A·B = 0`. */
        private fun product(rel: Relation, depth: Int): List<TrigFamily>? {
            if ((X.s(rel.rhs) as? Expr.Num)?.value?.isZero != true) return null
            val factors = (rel.lhs as? Expr.Mul)?.factors?.filter { it.contains(v) }?.takeIf { it.size > 1 } ?: return null
            if (factors.any { atoms(it, v).any { a -> a.fn == Func.TAN } || atoms(it, v).isEmpty() }) return null
            val items = factors.map { Relation(it, RelOp.EQ, Expr.ZERO) }
            w.add("trig.zero_product", rel, Statement.AnyOf(items), Transform.ZeroProduct)
            return items.flatMap { families(it, depth + 1) }
        }

        /** Writes sin², cos² and cos 2u with one function, when two functions occur. */
        private fun oneFunction(rel: Relation): Relation {
            var cur = rel
            val found = atoms(X.s(rel.lhs), v) + atoms(X.s(rel.rhs), v)
            if (found.size == 1) return rel
            if (found.size > 3 || found.any { it.fn == Func.TAN }) unsupported("trig_form")
            val double = found.firstOrNull { d -> d.fn == Func.COS && found.any { o -> o != d && X.s(Simplifier.mul(Expr.TWO, o.arg)) == d.arg } }
            if (double != null) {
                val other = found.first { it != double }
                val square = Simplifier.pow(other, Expr.TWO)
                val by = if (other.fn == Func.COS) {
                    Simplifier.sub(Simplifier.mul(Expr.TWO, square), Expr.ONE)
                } else {
                    Simplifier.sub(Expr.ONE, Simplifier.mul(Expr.TWO, square))
                }
                val next = zeroForm(cur, X.replace(X.s(cur.difference), double, by))
                w.add("trig.double_angle", cur, next, Transform.Rewrite, "d" to Fmt.t(double), "by" to Fmt.t(X.s(by)))
                cur = next
            }
            val left = atoms(X.s(cur.lhs), v)
            if (left.size == 2) {
                val d = X.s(cur.difference)
                for (a in left) {
                    val o = left.first { it != a }
                    val square = X.s(Simplifier.pow(a, Expr.TWO))
                    val by = Simplifier.sub(Expr.ONE, Simplifier.pow(o, Expr.TWO))
                    val replaced = X.replace(d, square, by)
                    if (a.arg != o.arg || atoms(replaced, v).size != 1) continue
                    val next = zeroForm(cur, replaced)
                    w.add("trig.pythagoras", cur, next, Transform.Rewrite, "a" to Fmt.t(square), "by" to Fmt.t(X.s(by)))
                    return next
                }
                unsupported("trig_form")
            }
            return cur
        }

        private fun zeroForm(rel: Relation, difference: Expr) = Relation(X.s(Algebra.expand(difference)), rel.op, Expr.ZERO)

        /** `a·f² + b·f + c = 0` through `t = f`, with |t| ≤ 1 for sin and cos. */
        private fun quadratic(rel: Relation, atom: Expr.Fn, depth: Int): List<TrigFamily> {
            var cur = rel
            val std = Relation(X.s(Algebra.expand(rel.difference)), RelOp.EQ, Expr.ZERO)
            if ((X.s(rel.rhs) as? Expr.Num)?.value?.isZero != true) {
                w.add("trig.standard_form", rel, std)
                cur = std
            }
            val t = if (v == "t") "s" else "t"
            val poly = X.poly(X.replace(std.lhs, atom, Expr.Var(t)), t) ?: unsupported("trig_form")
            val tRel = Relation(poly.toExpr(t), RelOp.EQ, Expr.ZERO)
            w.add("trig.substitute", cur, tRel, Transform.Substitute(t, atom), "t" to t, "atom" to Fmt.t(atom))
            val set = w.within(com.ahmadmol.enmath.core.math.steps.SetRole.VALUES) { Polynomial.solve(tRel, t, null, w, conclude = false) }
            val ts = (set as? RealSet.Finite)?.values ?: emptyList()
            if (ts.isEmpty()) {
                w.steps += step("trig.no_t", cur, Statement.Solutions(v, RealSet.Empty), "t" to t)
                return emptyList()
            }
            val items = ts.map { Relation(atom, RelOp.EQ, it) }
            w.steps += step("trig.back", cur, any(items), "t" to t, "atom" to Fmt.t(atom))
            return items.flatMap { value(it, atom) }
        }
    }
}

/** An equation as typed; the reason when it is not one. */
internal fun readEquation(text: String): Outcome<Relation> {
    val r = com.ahmadmol.enmath.core.math.MathEngine.parse(text)
    val node = when (r) {
        is com.ahmadmol.enmath.core.math.parse.ParseResult.Ok -> r.node
        is com.ahmadmol.enmath.core.math.parse.ParseResult.Failed ->
            return Outcome.Unsupported(Message(r.error.code.key, r.error.args + ("pos" to (r.error.start + 1).toString())))
    }
    val rel = try {
        com.ahmadmol.enmath.core.math.steps.Statements.relation(node) as? Relation
    } catch (_: com.ahmadmol.enmath.core.math.expr.NotAnExpressionException) {
        null
    }
    if (rel == null || rel.op != RelOp.EQ) return Outcome.Unsupported(Message("solve.unsupported.not_an_equation"))
    return Outcome.Solved(X.flat(rel), emptyList(), "read")
}

/**
 * Checks a step of a trigonometric solution without trusting the solver: the real numbers that satisfy the two
 * statements are found on a window (sign changes and touching points of `left − right` on a fine grid, or the values
 * of `x = a + k·p` for whole k) and must be the same. A finite solution set speaks of `[0, 2π[` only.
 */
internal object TrigCheck {
    const val ID = "solve.trig"
    private const val LO = -13.1
    private const val HI = 13.3
    private const val GRID = 12000

    init {
        StepVerifier.registerChecker(ID, ::check)
    }

    fun ensure() = SolveChecks.ensure()

    private fun check(s: Step): String? {
        val v = listOf(s.before, s.after).flatMap(::relations).firstNotNullOfOrNull { r ->
            (r.lhs.variables() + r.rhs.variables()).firstOrNull { it != "k" && it != "n" }
        } ?: listOf(s.before, s.after).flatMap(::relations).firstNotNullOfOrNull { (it.lhs.variables() + it.rhs.variables()).firstOrNull() }
            ?: return "no unknown"
        val finite = (s.after as? Statement.Solutions)?.set as? RealSet.Finite
        val firstTurn = finite != null || s.ruleId == "trig.principal"
        val lo = if (firstTurn) -1e-7 else LO
        val hi = if (firstTurn) 2 * PI - 1e-7 else HI
        val b = roots(s.before, v, lo, hi) ?: return "the first statement cannot be read"
        val a = finite?.values?.map { X.value(it).toDouble() }?.sorted() ?: roots(s.after, v, lo, hi) ?: return "the result cannot be read"
        if (a.size != b.size) return "${b.size} solutions became ${a.size}"
        return if (a.zip(b).all { (x, y) -> abs(x - y) < 1e-5 }) null else "the solutions differ"
    }

    private fun relations(s: Statement): List<Relation> = when (s) {
        is Relation -> listOf(s)
        is Statement.AnyOf -> s.relations
        else -> emptyList()
    }

    private fun roots(s: Statement, v: String, lo: Double, hi: Double): List<Double>? {
        if (s is Statement.Solutions) return if (s.set == RealSet.Empty) emptyList() else null
        val rs = relations(s).takeIf { it.isNotEmpty() } ?: return null
        val all = rs.flatMap { r ->
            val extra = (r.lhs.variables() + r.rhs.variables() - v).toList()
            when (extra.size) {
                0 -> scan(r.difference, v, lo, hi)
                1 -> lines(r.difference, v, extra[0], lo, hi) ?: return null
                else -> return null
            }
        }.filter { it > lo && it < hi }.sorted()
        return all.filterIndexed { i, x -> i == 0 || x - all[i - 1] > 1e-5 }
    }

    /** x for every whole k in `a·x + b·k + c = 0`; an equation in which x cancels has no x of its own. */
    private fun lines(d: Expr, v: String, k: String, lo: Double, hi: Double): List<Double>? {
        fun at(x: Int, n: Int) = Evaluator.evalOrNull(d.substitute(v, Expr.num(x)).substitute(k, Expr.num(n)))?.toDouble()
        val c = at(0, 0) ?: return null
        val a = (at(1, 0) ?: return null) - c
        val b = (at(0, 1) ?: return null) - c
        val probe = at(3, 5) ?: return null
        if (abs(probe - (3 * a + 5 * b + c)) > 1e-9) return null
        if (abs(a) < 1e-12) return if ((-200..200).any { abs(b * it + c) < 1e-9 }) null else emptyList()
        return (-400..400).map { -(b * it + c) / a }.filter { it > lo && it < hi }
    }

    private fun scan(d: Expr, v: String, lo: Double, hi: Double): List<Double> {
        val f = Evaluator.compile(d, v)
        val h = (hi - lo) / GRID
        val out = ArrayList<Double>()
        var x0 = lo
        var y0 = f(x0)
        var slope = 0.0
        for (i in 1..GRID) {
            val x1 = lo + i * h
            val y1 = f(x1)
            if (y0.isFinite() && y1.isFinite()) {
                if (y1 == 0.0) {
                    out += x1
                } else if (y0 != 0.0 && (y0 < 0) != (y1 < 0)) {
                    var a = x0
                    var b = x1
                    repeat(60) {
                        val m = (a + b) / 2
                        if ((f(m) < 0) == (y0 < 0)) a = m else b = m
                    }
                    if (abs(f((a + b) / 2)) < 1e-6) out += (a + b) / 2
                } else {
                    // |f| went down, then up: a double root touches 0 there.
                    val now = abs(y1) - abs(y0)
                    if (slope < 0 && now >= 0) touch(f, x0 - h, x1)?.let { out += it }
                }
            }
            slope = abs(y1) - abs(y0)
            x0 = x1
            y0 = y1
        }
        return out
    }

    private fun touch(f: (Double) -> Double, from: Double, to: Double): Double? {
        var a = from
        var b = to
        repeat(80) {
            val p = a + (b - a) / 3
            val q = b - (b - a) / 3
            if (abs(f(p)) < abs(f(q))) b = q else a = p
        }
        val x = (a + b) / 2
        return x.takeIf { abs(f(it)) < 1e-11 }
    }
}

/**
 * `ax² + bx + c = 0` with real coefficients in the complex numbers: with Δ < 0 the two conjugate roots
 * `(−b ± i√(−Δ))/(2a)`. The imaginary unit is written with the letter i. Real roots are left to [Solver].
 */
object ComplexQuadratic {
    private const val I = "i"

    fun solve(text: String): Outcome<List<Expr>> {
        ensure()
        val rel = when (val r = readEquation(text)) {
            is Outcome.Unsupported -> return r
            is Outcome.Solved -> r.value
        }
        val v = (rel.lhs.variables() + rel.rhs.variables()).singleOrNull()?.takeIf { it != I }
            ?: return Outcome.Unsupported(Message("solve.unsupported.complex_form"))
        val p = X.poly(rel, v)?.takeIf { it.degree == 2 } ?: return Outcome.Unsupported(Message("solve.unsupported.complex_form"))
        val delta = Roots.delta(p[2], p[1], p[0])
        val w = Work()
        if (delta.signum >= 0) {
            return try {
                val set = Polynomial.solve(rel, v, Method.DISCRIMINANT, w)
                SolveChecks.guard(Outcome.Solved((set as RealSet.Finite).values, w.steps, "complex"))
            } catch (e: SolveException) {
                Outcome.Unsupported(Message(e.key, e.args), e.log)
            }
        }
        val std = Relation(p.toExpr(v), RelOp.EQ, Expr.ZERO)
        if (std.text() != rel.text()) w.add("complex.standard_form", rel, std)
        val (a, b, c) = Triple(p[2], p[1], p[0])
        w.add(
            "quadratic.delta", std, Relation(Expr.Var("Δ"), RelOp.EQ, Expr.Num(delta)), Transform.Recompute(SolveChecks.DISCRIMINANT),
            "a" to Fmt.t(a), "b" to Fmt.t(b), "c" to Fmt.t(c),
            "calc" to Fmt.p(b) + "² − 4·" + Fmt.p(a) + "·" + Fmt.p(c), "delta" to Fmt.t(delta)
        )
        val root = Roots.sqrt(-delta)
        val im = X.s(Simplifier.mul(root, Expr.Var(I)))
        w.add(
            "complex.square", Relation(Expr.Var("Δ"), RelOp.EQ, Expr.Num(delta)), Relation(Expr.Var("Δ"), RelOp.EQ, Expr.Pow(im, Expr.TWO)),
            Transform.Recompute(ID), "delta" to Fmt.t(delta), "im" to Fmt.t(im)
        )
        val two = Rational.TWO * a
        val re = Expr.Num(-b / two)
        val part = X.s(Simplifier.mul(Expr.Num((Rational.ONE / two).abs()), root, Expr.Var(I)))
        // The algebraic form as the book writes it: the real part first, `1 − 2i`.
        val zs = listOf(X.s(Simplifier.neg(part)), part).map { if (b.isZero) it else Expr.Add(listOf(re, it)) }
        w.add(
            "complex.roots", std, Statement.AnyOf(zs.map { Relation(Expr.Var(v), RelOp.EQ, it, asWritten = true) }), Transform.Recompute(ID),
            "x" to v, "b" to Fmt.t(-b), "im" to Fmt.t(im), "a2" to Fmt.t(two)
        )
        return SolveChecks.guard(Outcome.Solved(zs, w.steps, "complex"))
    }

    private const val ID = "solve.complex"

    init {
        StepVerifier.registerChecker(ID, ::check)
    }

    private fun ensure() = SolveChecks.ensure()

    /** (real part, coefficient of i) after i² = −1, i³ = −i, i⁴ = 1. */
    private fun parts(e: Expr): Pair<Expr, Expr>? {
        val c = Algebra.coefficients(Algebra.expand(e), I)?.takeIf { it.size <= 5 } ?: return null
        fun at(n: Int) = c.getOrElse(n) { Expr.ZERO }
        return X.s(Simplifier.add(Simplifier.sub(at(0), at(2)), at(4))) to X.s(Simplifier.sub(at(1), at(3)))
    }

    private fun zero(e: Expr): Boolean = parts(e)?.let { (r, i) -> X.valueOrNull(r)?.toDouble()?.let { abs(it) < 1e-25 } == true && X.valueOrNull(i)?.toDouble()?.let { abs(it) < 1e-25 } == true } == true

    private fun check(s: Step): String? {
        val b = s.before as? Relation ?: return "needs an equation"
        val roots = s.after as? Statement.AnyOf
            ?: return if (zero(Simplifier.sub(b.rhs, (s.after as Relation).rhs))) null else "the square is not Δ"
        if (roots.relations.size != 2) return "two roots expected"
        for (r in roots.relations) {
            val v = (r.lhs as? Expr.Var)?.name ?: return "a root must read x = value"
            if (!zero(b.difference.substitute(v, r.rhs))) return "${r.text()} is not a root"
        }
        return if (zero(Simplifier.sub(roots.relations[0].rhs, roots.relations[1].rhs))) "the roots are the same" else null
    }
}
