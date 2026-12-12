package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.model.StudyStage
import java.math.BigInteger

/**
 * Polynomial equations: the second degree (المميز، التحليل، الشكل القانوني), products equal to zero
 * (جداء عوامل معدوم), higher degrees that factor over ℚ, and biquadratic equations by `t = x²`.
 *
 * With `conclude` the last row is `S = …`; a sub-problem (the equation in t, the equation after clearing the
 * denominators) ends with its roots, or with the reason it has none.
 */
internal object Polynomial {
    /** Solves a polynomial equation; with [conclude] the last row gives `S` for [rel]. */
    fun solve(rel: Relation, v: String, method: Method?, w: Work, conclude: Boolean = true): RealSet {
        val p = X.poly(rel, v) ?: unsupported("form")
        if (p.degree <= 1) {
            if (method != null) unsupported("method", "method" to method.id)
            return Linear.solve(rel, v, w, conclude)
        }
        val productInput = X.s(rel.rhs) == Expr.ZERO && X.isProduct(rel.lhs, v)
        // Grade 9: the book's own methods on the written form come before expanding (review round 3, M2).
        val book = if (w.stage == StudyStage.G9 && method == null && !productInput) BookForms.solve(rel, v, w, conclude) else null
        val set = book ?: when {
            productInput && (method == null || method == Method.FACTORING) -> zeroProduct(rel, rawFactors(rel.lhs, v), v, w, conclude)
            p.degree == 2 -> quadratic(rel, v, method, w, conclude)
            p.degree == 4 && p[1].isZero && p[3].isZero && (method == null || method == Method.SUBSTITUTION) -> biquadratic(
                rel,
                v,
                w,
                conclude
            )
            method == null || method == Method.FACTORING -> factored(rel, v, w, conclude)
            else -> unsupported("method", "method" to method.id)
        }
        if (conclude) w.finish("poly.solution", set, v, listOf(rel))
        return set
    }

    /** A row that ends a (sub-)problem on [set]: `S = …` at the top level, a branch otherwise. */
    internal fun end(w: Work, top: Boolean, rule: String, set: RealSet, v: String, before: Statement, vararg args: Pair<String, String>) {
        if (top) {
            w.finish(rule, set, v, listOf(before), *args)
        } else {
            w.within(SetRole.BRANCH) { w.conclude(rule, before, set, v, *args) }
        }
    }

    /** `P = 0` with P written with integer coefficients and a positive leading coefficient. */
    fun standard(rel: Relation, v: String, w: Work): Pair<Relation, UPoly> {
        var p = X.poly(rel, v) ?: unsupported("form")
        val scale = Rational.of(X.lcmDen(p.c)) * Rational.of(p.leading.signum.toLong())
        p = p * scale
        val std = Relation(p.toExpr(v), RelOp.EQ, Expr.ZERO)
        if (std.text() != rel.text()) w.add("poly.standard_form", rel, std)
        return std to p
    }

    private fun rawFactors(e: Expr, v: String): List<Pair<Expr, Int>> {
        val out = ArrayList<Pair<Expr, Int>>()
        fun take(f: Expr) {
            when {
                f is Expr.Mul -> f.factors.forEach(::take)
                !f.contains(v) -> Unit
                f is Expr.Pow && (f.exp as? Expr.Num)?.value?.let { it.isInteger && it.signum > 0 } == true ->
                    out += f.base to (f.exp as Expr.Num).value.toIntOrNull()!!
                else -> out += f to 1
            }
        }
        take(e)
        return out
    }

    // ---- second degree ----

    private fun quadratic(rel: Relation, v: String, method: Method?, w: Work, top: Boolean): RealSet {
        val (std, p) = standard(rel, v, w)
        val a = p[2]
        val b = p[1]
        val c = p[0]
        val d = Roots.delta(a, b, c)
        val rationalRoots = d.signum >= 0 && Roots.sqrtParts(d).second == BigInteger.ONE
        val g9 = w.stage == StudyStage.G9
        // Grade 9: factoring and the zero-product property only; the discriminant is a Baccalaureate method.
        if (g9 && method != null && method != Method.FACTORING) unsupported("stage_g9_method")
        val chosen = method ?: when {
            g9 || c.isZero || b.isZero || d.isZero -> Method.FACTORING
            else -> Method.DISCRIMINANT
        }
        return when (chosen) {
            Method.DISCRIMINANT -> discriminant(std, p, v, w, top)
            Method.CANONICAL_FORM -> canonical(std, p, v, w, top)
            Method.FACTORING -> when {
                b.isZero && !c.isZero && !rationalRoots -> squareRoot(std, p, v, w, top)
                rationalRoots -> factorAndSolve(std, p, v, w, top)
                b.isZero -> squareRoot(std, p, v, w, top)
                g9 -> unsupported("stage_g9_quadratic")
                else -> unsupported("not_factorable")
            }
            else -> unsupported("method", "method" to chosen.id)
        }
    }

    fun discriminant(std: Relation, p: UPoly, v: String, w: Work, top: Boolean = true): RealSet {
        val a = p[2]
        val b = p[1]
        val c = p[0]
        val d = Roots.delta(a, b, c)
        val calc = Fmt.p(b) + "² − 4·" + Fmt.p(a) + "·" + Fmt.p(c)
        w.add(
            "quadratic.delta",
            std,
            Relation(Expr.Var("Δ"), RelOp.EQ, Expr.Num(d)),
            Transform.Recompute(SolveChecks.DISCRIMINANT),
            "a" to Fmt.t(a),
            "b" to Fmt.t(b),
            "c" to Fmt.t(c),
            "calc" to calc,
            "delta" to Fmt.t(d)
        )
        val x = Expr.Var(v)
        return when (d.signum) {
            -1 -> {
                end(w, top, "quadratic.no_root", RealSet.Empty, v, std, "delta" to Fmt.t(d))
                RealSet.Empty
            }
            0 -> {
                val x0 = Expr.Num(-b / (Rational.TWO * a))
                w.add(
                    "quadratic.double_root",
                    std,
                    Relation(x, RelOp.EQ, x0),
                    Transform.Recompute(SolveChecks.SAME_ROOTS),
                    "x0" to Fmt.t(x0),
                    "calc" to Fmt.t(-b) + "/" + Fmt.t(Rational.TWO * a),
                    "x" to v
                )
                RealSet.Finite(listOf(x0))
            }
            else -> {
                val roots = Roots.quadratic(a, b, c)
                val (k, m) = Roots.sqrtParts(d)
                val a2 = Fmt.t(Rational.TWO * a)
                val sqRaw = if (m == BigInteger.ONE) Fmt.t(k) else "√" + Fmt.t(d)
                val sqSimple = if (m != BigInteger.ONE && !k.isOne) Fmt.t(Roots.sqrt(d)) else null
                fun calc(sign: String, root: Expr): String {
                    fun one(sq: String) = if (b.isZero) {
                        (if (sign == "−") "−" else "") + sq + "/" + a2
                    } else {
                        "(" + Fmt.t(-b) + " " + sign + " " + sq + ")/" + a2
                    }
                    return one(sqRaw) + (sqSimple?.let { " = " + one(it) } ?: "") + " = " + Fmt.t(root)
                }
                val alts = Statement.AnyOf(roots.map { Relation(x, RelOp.EQ, it) })
                w.add(
                    "quadratic.two_roots",
                    std,
                    alts,
                    Transform.ZeroProduct,
                    "x" to v,
                    "x1" to calc("−", roots[0]),
                    "x2" to calc("+", roots[1])
                )
                RealSet.Finite(roots)
            }
        }
    }

    private fun canonical(std: Relation, p: UPoly, v: String, w: Work, top: Boolean): RealSet {
        val a = p[2]
        val b = p[1]
        val c = p[0]
        val alpha = -b / (Rational.TWO * a)
        val beta = c - b * b / (Rational.of(4) * a)
        val x = Expr.Var(v)
        val shift = X.s(Simplifier.sub(x, Expr.Num(alpha)))
        val square = Expr.Pow(shift, Expr.TWO)
        val scaled = X.product(a, listOf(shift to 2))
        val form = if (beta.isZero) scaled else Expr.Add(listOf(scaled, Expr.Num(beta)))
        var cur = Relation(form, RelOp.EQ, Expr.ZERO)
        w.add(
            "quadratic.canonical_form",
            std,
            cur,
            Transform.Rewrite,
            "alpha" to Fmt.t(alpha),
            "beta" to Fmt.t(beta),
            "a" to Fmt.t(a),
            "f" to "f(" + Fmt.t(alpha) + ")"
        )
        if (!beta.isZero) {
            val next = Relation(scaled, RelOp.EQ, Expr.Num(-beta))
            w.add("quadratic.canonical_move", cur, next, Transform.AddBoth(Expr.Num(-beta)))
            cur = next
        }
        val k = -beta / a
        if (!a.isOne) {
            val next = Relation(square, RelOp.EQ, Expr.Num(k))
            w.add("quadratic.canonical_divide", cur, next, Transform.MultiplyBoth(Expr.Num(a.reciprocal())), "a" to Fmt.t(a))
            cur = next
        }
        return when (k.signum) {
            -1 -> {
                end(w, top, "quadratic.canonical_negative", RealSet.Empty, v, cur, "k" to Fmt.t(k))
                RealSet.Empty
            }
            0 -> {
                w.add("quadratic.canonical_zero", cur, Relation(x, RelOp.EQ, Expr.Num(alpha)), Transform.Recompute(SolveChecks.SAME_ROOTS))
                RealSet.Finite(listOf(Expr.Num(alpha)))
            }
            else -> {
                val r = Roots.sqrt(k)
                val alts = Statement.AnyOf(
                    listOf(
                        Relation(shift, RelOp.EQ, X.s(Simplifier.neg(r))),
                        Relation(shift, RelOp.EQ, r)
                    )
                )
                w.add(
                    "quadratic.canonical_root",
                    cur,
                    alts,
                    Transform.ZeroProduct,
                    "k" to Fmt.t(k),
                    "r" to Fmt.t(r),
                    "shift" to Fmt.t(shift)
                )
                val roots = Roots.quadratic(a, b, c)
                val solved = Statement.AnyOf(roots.map { Relation(x, RelOp.EQ, it) })
                w.add("poly.solve_each", alts, solved, Transform.Rewrite)
                RealSet.Finite(roots)
            }
        }
    }

    /** `ax² + c = 0` with −c/a not a rational square: `x² = k` then `x = ±√k`. */
    private fun squareRoot(std: Relation, p: UPoly, v: String, w: Work, top: Boolean): RealSet {
        val a = p[2]
        val c = p[0]
        val x = Expr.Var(v)
        val sq = Expr.Pow(x, Expr.TWO)
        var cur = std
        val scaled = X.s(Simplifier.mul(Expr.Num(a), sq))
        val moved = Relation(scaled, RelOp.EQ, Expr.Num(-c))
        w.add("quadratic.isolate_square", cur, moved, Transform.AddBoth(Expr.Num(-c)))
        cur = moved
        val k = -c / a
        if (!a.isOne) {
            val next = Relation(sq, RelOp.EQ, Expr.Num(k))
            w.add("linear.divide", cur, next, Transform.MultiplyBoth(Expr.Num(a.reciprocal())), "a" to Fmt.t(a))
            cur = next
        }
        if (k.signum < 0) {
            end(w, top, "quadratic.square_negative", RealSet.Empty, v, cur, "k" to Fmt.t(k))
            return RealSet.Empty
        }
        val r = Roots.sqrt(k)
        val roots = listOf(X.s(Simplifier.neg(r)), r)
        w.add(
            "quadratic.square_root",
            cur,
            Statement.AnyOf(roots.map { Relation(x, RelOp.EQ, it) }),
            Transform.ZeroProduct,
            "k" to Fmt.t(k),
            "r" to Fmt.t(r),
            "x" to v
        )
        return RealSet.Finite(roots)
    }

    // ---- factoring, one move per row ----

    private data class Factoring(val form: Relation, val constant: Rational, val factors: List<Pair<Expr, Int>>)

    /**
     * Factors `P = 0` (integer coefficients) as the textbook does, one move per row: the common factor first
     * (`3x² − 12 = 3(x² − 4)`, `x³ − 4x = x(x² − 4)`), then the identity or the trinomial (`3(x − 2)(x + 2)`), or the
     * rational roots for a higher degree.
     */
    private fun factorSteps(std: Relation, p: UPoly, v: String, w: Work): Factoring {
        val x = Expr.Var(v)
        val ints = p.primitiveIntegers()
        val k = (0..p.degree).first { !p[it].isZero }
        var q = UPoly.of(ints.map { Rational.of(it) }.drop(k))
        if (q.leading.signum < 0) q = -q
        val constant0 = p.leading / q.leading
        val head = ArrayList<Pair<Expr, Int>>()
        if (k > 0) head += x to k
        var cur = std
        val common = !constant0.isOne || k > 0
        if (common && q.degree >= 1) {
            val form = Relation(X.product(constant0, head + (X.expr(q, v) to 1)), RelOp.EQ, Expr.ZERO)
            if (form.text() != cur.text()) {
                w.add("poly.factor_common", cur, form, Transform.Rewrite, "f" to Fmt.t(form.lhs))
                cur = form
            }
        }
        if (q.degree <= 1) {
            val factors = head + (if (q.degree == 1) listOf(X.expr(q, v) to 1) else emptyList())
            return Factoring(cur, constant0, factors)
        }
        val f = Factorizer.factor(q)
        if (f.factors.size == 1 && f.factors[0].second == 1) {
            // q does not factor over ℚ: it stays a factor.
            if (f.factors[0].first.degree > 2 && f.factors[0].first.realRootCount() > 0) unsupported("degree")
            return Factoring(cur, constant0, head + (X.expr(q, v) to 1))
        }
        if (f.factors.any { it.first.degree > 2 && it.first.realRootCount() > 0 }) unsupported("degree")
        if (q.degree >= 3) {
            // The Grade 9 book solves products that are already factored or factor by a common factor or an
            // identity; finding a rational root of a cubic is not in it.
            if (w.stage == StudyStage.G9) unsupported("stage_g9")
            val roots = q.rationalRoots()
            if (q.degree == 3 && roots.isNotEmpty()) return divideOut(cur, constant0, head, q, roots[0], v, w)
            val constant = constant0 * f.constant
            val factors = head + f.factors.map { X.expr(it.first, v) to it.second }
            val form = Relation(X.product(constant, factors), RelOp.EQ, Expr.ZERO)
            val args = arrayOf(
                *Fmt.listArgs("roots", roots.map { Fmt.t(it) }),
                "count" to roots.size.toString(),
                "roots_and" to roots.joinToString(" و") { Fmt.t(it) },
                "f" to Fmt.t(form.lhs)
            )
            w.add(if (roots.size > 1) "poly.factor_roots_many" else "poly.factor_roots", cur, form, Transform.Rewrite, *args)
            return Factoring(form, constant, factors)
        }
        val (rule, parts, args) = quadraticRule(q, f, v)
        // The Grade 9 book shows no method that factors a trinomial whose x² coefficient is not 1 (review round 3, M3):
        // refused rather than factored without a visible method.
        if (rule == "poly.factor_trinomial_general" && w.stage == StudyStage.G9) unsupported("stage_g9")
        val constant = constant0 * f.constant
        val factors = head + parts
        val form = Relation(X.product(constant, factors), RelOp.EQ, Expr.ZERO)
        w.add(rule, cur, form, Transform.Rewrite, *args.toTypedArray(), "f" to Fmt.t(form.lhs))
        return Factoring(form, constant, factors)
    }

    /** The identity or the trinomial rule that factors the second-degree [q] (primitive, positive leading). */
    private fun quadraticRule(
        q: UPoly,
        f: Factorizer.Factored,
        v: String
    ): Triple<String, List<Pair<Expr, Int>>, List<Pair<String, String>>> {
        var parts = f.factors.map { X.expr(it.first, v) to it.second }
        val args = ArrayList<Pair<String, String>>()
        val rule = when {
            f.factors.size == 1 -> "poly.factor_square"
            q[1].isZero -> {
                parts = parts.reversed() // (a − b)(a + b)
                "poly.factor_difference_squares"
            }
            q[2].isOne -> {
                val roots = f.factors.map { -it.first[0] / it.first[1] }
                args += "s" to Fmt.t(q[1])
                args += "p" to Fmt.t(q[0])
                args += "m" to Fmt.t(-roots[0])
                args += "n" to Fmt.t(-roots[1])
                "poly.factor_trinomial"
            }
            else -> "poly.factor_trinomial_general"
        }
        return Triple(rule, parts, args)
    }

    /**
     * A cubic with a rational root r, as the book does it: r is a root, so P divides by (x − r); the quotient
     * (division or identification of coefficients) is of degree 2 and is factored on the next row (review round 2, mn-03).
     */
    private fun divideOut(
        cur: Relation,
        constant0: Rational,
        head: List<Pair<Expr, Int>>,
        q: UPoly,
        r: Rational,
        v: String,
        w: Work
    ): Factoring {
        val lin = UPoly.of(listOf(Rational.of(-r.num), Rational.of(r.den)))
        val (quot, rem) = q.divMod(lin)
        if (!rem.isZero) unsupported("degree")
        val (c2, q2) = Factorizer.primitive(quot)
        var constant = constant0 * c2
        val linE = X.expr(lin, v)
        val q2E = X.expr(q2, v)
        val form = Relation(X.product(constant, head + (linE to 1) + (q2E to 1)), RelOp.EQ, Expr.ZERO)
        w.add(
            "poly.factor_divide",
            cur,
            form,
            Transform.Rewrite,
            "r" to Fmt.t(Expr.Num(r)),
            "d" to Fmt.t(linE),
            "q" to Fmt.t(q2E),
            "f" to Fmt.t(form.lhs),
            "x" to v
        )
        val f2 = Factorizer.factor(q2)
        if (f2.factors.size == 1 && f2.factors[0].second == 1) return Factoring(form, constant, head + (linE to 1) + (q2E to 1))
        val (rule, parts, args) = quadraticRule(q2, f2, v)
        constant *= f2.constant
        // Equal factors are gathered into a power: (x − 1)(x − 1)(x + 2) = (x − 1)²(x + 2).
        val merged = LinkedHashMap<String, Pair<Expr, Int>>()
        for ((e, m) in listOf(linE to 1) + parts) {
            val key = Fmt.t(e)
            merged[key] = e to ((merged[key]?.second ?: 0) + m)
        }
        val factors = head + merged.values
        val next = Relation(X.product(constant, factors), RelOp.EQ, Expr.ZERO)
        w.add(rule, form, next, Transform.Rewrite, *args.toTypedArray(), "f" to Fmt.t(next.lhs))
        return Factoring(next, constant, factors)
    }

    /** Second degree with rational roots: factor, then the zero-product rule. */
    private fun factorAndSolve(std: Relation, p: UPoly, v: String, w: Work, top: Boolean): RealSet {
        val f = factorSteps(std, p, v, w)
        return zeroProduct(f.form, f.factors, v, w, top)
    }

    /** Degree ≥ 3 (or a biquadratic by factoring): factor over ℚ, then the zero-product rule. */
    private fun factored(rel: Relation, v: String, w: Work, top: Boolean): RealSet {
        val (std, p) = standard(rel, v, w)
        val f = factorSteps(std, p, v, w)
        if (f.factors.size == 1 && f.factors[0].second == 1 && (X.poly(f.factors[0].first, v)?.degree ?: 0) > 2) unsupported("degree")
        return zeroProduct(f.form, f.factors, v, w, top)
    }

    /** `f1^m1 · f2^m2 ⋯ = 0` → `f1 = 0 or f2 = 0 …`, each factor solved. */
    internal fun zeroProduct(
        rel: Relation,
        factors: List<Pair<Expr, Int>>,
        v: String,
        w: Work,
        top: Boolean,
        asWritten: Boolean = false
    ): RealSet {
        if (factors.isEmpty()) unsupported("form")
        val x = Expr.Var(v)
        val polys = factors.map { (f, _) -> X.poly(f, v) ?: unsupported("form") }
        if (polys.any { it.degree < 1 }) unsupported("form")
        if (factors.size == 1) {
            val (f, m) = factors[0]
            val q = polys[0]
            if (q.degree == 1) {
                val root = Expr.Num(-q[0] / q[1])
                val rule = if (m > 1) "poly.power_zero" else "poly.zero_factor"
                val t = if (m > 1) Transform.Recompute(SolveChecks.SAME_ROOTS) else Transform.Rewrite
                w.add(rule, rel, Relation(x, RelOp.EQ, root), t, "f" to Fmt.t(f), "x" to v, "r" to Fmt.t(root))
                return RealSet.Finite(listOf(root))
            }
            val base = Relation(f, RelOp.EQ, Expr.ZERO)
            if (base.text() != rel.text()) {
                if (m > 1) {
                    w.add("poly.power_zero_factor", rel, base, Transform.Recompute(SolveChecks.SAME_ROOTS), "f" to Fmt.t(f))
                } else {
                    w.add("poly.zero_factor_constant", rel, base, Transform.Rewrite, "f" to Fmt.t(f))
                }
            }
            return solve(base, v, null, w, conclude = false)
        }
        val items = factors.map { (f, m) -> Relation(if (m == 1) f else Expr.Pow(f, Expr.num(m)), RelOp.EQ, Expr.ZERO, asWritten) }
        val alts = Statement.AnyOf(items)
        w.add("poly.zero_product", rel, alts, Transform.ZeroProduct)
        // Linear factors are solved at once; higher factors keep their relation and are solved after.
        val solvedItems = factors.mapIndexed { i, (f, _) ->
            val q = polys[i]
            if (q.degree == 1) Relation(x, RelOp.EQ, Expr.Num(-q[0] / q[1])) else Relation(f, RelOp.EQ, Expr.ZERO)
        }
        val solved = Statement.AnyOf(solvedItems)
        if (solved.text() != alts.text()) {
            val anyPower = factors.any { it.second > 1 }
            w.add("poly.solve_each", alts, solved, if (anyPower) Transform.Recompute(SolveChecks.SAME_ROOTS) else Transform.Rewrite)
        }
        val sets = ArrayList<RealSet>()
        factors.forEachIndexed { i, _ ->
            val q = polys[i]
            sets += if (q.degree == 1) {
                RealSet.Finite(listOf(Expr.Num(-q[0] / q[1])))
            } else {
                solve(solvedItems[i], v, null, w, conclude = false)
            }
        }
        return Sets.union(sets)
    }

    // ---- biquadratic ----

    private fun biquadratic(rel: Relation, v: String, w: Work, top: Boolean): RealSet {
        val (std, p) = standard(rel, v, w)
        val t = if (v == "t") "u" else "t"
        val x = Expr.Var(v)
        val x2 = Expr.Pow(x, Expr.TWO)
        val tp = UPoly.of(listOf(p[0], p[2], p[4]))
        val tRel = Relation(tp.toExpr(t), RelOp.EQ, Expr.ZERO)
        w.add("biquadratic.substitute", std, tRel, Transform.Substitute(t, x2), "t" to t, "x" to v)
        val tSet = solve(tRel, t, null, w, conclude = false)
        val ts = (tSet as? RealSet.Finite)?.values ?: emptyList()
        if (ts.isEmpty()) {
            end(w, top, "biquadratic.no_t", RealSet.Empty, v, std, "t" to t)
            return RealSet.Empty
        }
        val backItems = ts.map { Relation(x2, RelOp.EQ, it) }
        val positive = ts.filter { X.sign(it) >= 0 }
        val rule = if (positive.size == ts.size) "biquadratic.back" else "biquadratic.back_reject"
        val args = arrayOf("t" to t, "x" to v, *Fmt.listArgs("ts", positive.map { Fmt.t(it) }))
        if (ts.size == 2) {
            w.add(rule, std, Statement.AnyOf(backItems), Transform.ZeroProduct, *args)
        } else {
            w.add(rule, std, backItems[0], Transform.Recompute(SolveChecks.SAME_ROOTS), *args)
        }
        val sets = ArrayList<RealSet>()
        for (item in backItems) {
            val ti = item.rhs
            when (X.sign(ti)) {
                -1 -> {
                    w.within(SetRole.BRANCH) {
                        w.conclude(
                            "biquadratic.negative",
                            item,
                            RealSet.Empty,
                            v,
                            "t" to Fmt.t(ti),
                            "tv" to t,
                            "x" to v
                        )
                    }
                    sets += RealSet.Empty
                }
                0 -> {
                    val r = Relation(x, RelOp.EQ, Expr.ZERO)
                    w.add("biquadratic.zero", item, r, Transform.Recompute(SolveChecks.SAME_ROOTS), "x" to v)
                    sets += RealSet.Finite(listOf(Expr.ZERO))
                }
                else -> {
                    val r = (ti as? Expr.Num)?.let { Roots.sqrt(it.value) } ?: Expr.Pow(ti, Expr.HALF)
                    val neg = if (r is Expr.Pow) Expr.Mul(listOf(Expr.MINUS_ONE, r)) else X.s(Simplifier.neg(r))
                    w.add(
                        "quadratic.square_root",
                        item,
                        Statement.AnyOf(listOf(Relation(x, RelOp.EQ, neg), Relation(x, RelOp.EQ, r))),
                        Transform.ZeroProduct,
                        "k" to Fmt.t(ti),
                        "r" to Fmt.t(r),
                        "x" to v
                    )
                    sets += RealSet.Finite(listOf(neg, r))
                }
            }
        }
        return Sets.union(sets)
    }

    /** Used by the other solvers: coefficients of a polynomial side. */
    fun coefficients(e: Expr, v: String): List<Expr>? = Algebra.coefficients(X.s(e), v)
}
