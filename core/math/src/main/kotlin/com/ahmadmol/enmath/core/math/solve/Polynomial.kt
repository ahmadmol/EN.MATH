package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigInteger

/**
 * Polynomial equations: the second degree (المميز، التحليل، الشكل القانوني), products equal to zero
 * (جداء عوامل معدوم), higher degrees that factor over ℚ, and biquadratic equations by `t = x²`.
 */
internal object Polynomial {
    /** Solves a polynomial equation and concludes on [rel]. */
    fun solve(rel: Relation, v: String, method: Method?, w: Work, conclude: Boolean = true): RealSet {
        val p = X.poly(rel, v) ?: unsupported("form")
        if (p.degree <= 1) {
            if (method != null) unsupported("method", "method" to method.id)
            return Linear.solve(rel, v, w, conclude)
        }
        val productInput = X.s(rel.rhs) == Expr.ZERO && X.isProduct(rel.lhs, v)
        val set = when {
            productInput && (method == null || method == Method.FACTORING) -> zeroProduct(rel, rawFactors(rel.lhs, v), v, w)
            p.degree == 2 -> quadratic(rel, v, method, w)
            p.degree == 4 && p[1].isZero && p[3].isZero && (method == null || method == Method.SUBSTITUTION) -> biquadratic(rel, v, w)
            method == null || method == Method.FACTORING -> factored(rel, v, w)
            else -> unsupported("method", "method" to method.id)
        }
        if (conclude) w.conclude("poly.solution", rel, set, v)
        return set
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

    private fun quadratic(rel: Relation, v: String, method: Method?, w: Work): RealSet {
        val (std, p) = standard(rel, v, w)
        val a = p[2]
        val b = p[1]
        val c = p[0]
        val d = Roots.delta(a, b, c)
        val rationalRoots = d.signum >= 0 && Roots.sqrtParts(d).second == BigInteger.ONE
        val chosen = method ?: when {
            c.isZero || b.isZero || d.isZero -> Method.FACTORING
            else -> Method.DISCRIMINANT
        }
        return when (chosen) {
            Method.DISCRIMINANT -> discriminant(std, p, v, w)
            Method.CANONICAL_FORM -> canonical(std, p, v, w)
            Method.FACTORING -> when {
                b.isZero && !c.isZero && !rationalRoots -> squareRoot(std, p, v, w)
                rationalRoots -> factorLinear(std, p, v, w)
                b.isZero -> squareRoot(std, p, v, w)
                else -> unsupported("not_factorable")
            }
            else -> unsupported("method", "method" to chosen.id)
        }
    }

    fun discriminant(std: Relation, p: UPoly, v: String, w: Work): RealSet {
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
        return when (d.signum) {
            -1 -> {
                w.conclude("quadratic.no_root", std, RealSet.Empty, v, "delta" to Fmt.t(d))
                RealSet.Empty
            }
            0 -> {
                val x0 = Expr.Num(-b / (Rational.TWO * a))
                val set = RealSet.Finite(listOf(x0))
                w.conclude(
                    "quadratic.double_root",
                    std,
                    set,
                    v,
                    "x0" to Fmt.t(x0),
                    "b" to Fmt.p(b),
                    "a2" to Fmt.t(Rational.TWO * a),
                    "x" to v
                )
                set
            }
            else -> {
                val roots = Roots.quadratic(a, b, c)
                val (k, m) = Roots.sqrtParts(d)
                val sq = if (m == BigInteger.ONE) Fmt.t(k) else "√" + Fmt.t(d)
                val alts = Statement.AnyOf(roots.map { Relation(Expr.Var(v), RelOp.EQ, it) })
                w.add(
                    "quadratic.two_roots",
                    std,
                    alts,
                    Transform.ZeroProduct,
                    "x" to v,
                    "b" to Fmt.t(-b),
                    "sq" to sq,
                    "a2" to Fmt.t(Rational.TWO * a),
                    "x1" to Fmt.t(roots[0]),
                    "x2" to Fmt.t(roots[1])
                )
                RealSet.Finite(roots)
            }
        }
    }

    private fun canonical(std: Relation, p: UPoly, v: String, w: Work): RealSet {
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
        w.add("quadratic.canonical_form", std, cur, Transform.Rewrite, "alpha" to Fmt.t(alpha), "beta" to Fmt.t(beta), "a" to Fmt.t(a))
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
                w.conclude("quadratic.canonical_negative", cur, RealSet.Empty, v, "k" to Fmt.t(k))
                RealSet.Empty
            }
            0 -> {
                val set = RealSet.Finite(listOf(Expr.Num(alpha)))
                w.conclude("quadratic.canonical_zero", cur, set, v)
                set
            }
            else -> {
                val r = Roots.sqrt(k)
                val alts = Statement.AnyOf(
                    listOf(
                        Relation(shift, RelOp.EQ, X.s(Simplifier.neg(r))),
                        Relation(shift, RelOp.EQ, r)
                    )
                )
                w.add("quadratic.canonical_root", cur, alts, Transform.ZeroProduct, "k" to Fmt.t(k), "r" to Fmt.t(r))
                val roots = Roots.quadratic(a, b, c)
                val solved = Statement.AnyOf(roots.map { Relation(x, RelOp.EQ, it) })
                w.add("poly.solve_each", alts, solved, Transform.Rewrite)
                RealSet.Finite(roots)
            }
        }
    }

    /** `ax² + c = 0` with −c/a not a rational square: `x² = k` then `x = ±√k`. */
    private fun squareRoot(std: Relation, p: UPoly, v: String, w: Work): RealSet {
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
            w.conclude("quadratic.square_negative", cur, RealSet.Empty, v, "k" to Fmt.t(k))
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

    private fun factorRule(p: UPoly, f: Factorizer.Factored): String = when {
        p[0].isZero -> "poly.factor_common"
        f.factors.size == 1 && f.factors[0].second == 2 -> "poly.factor_square"
        p.degree == 2 && p[1].isZero -> "poly.factor_difference_squares"
        p.degree == 2 -> "poly.factor_trinomial"
        else -> "poly.factor_roots"
    }

    /** Second degree with rational roots: factor, then the zero-product rule. */
    private fun factorLinear(std: Relation, p: UPoly, v: String, w: Work): RealSet {
        val f = Factorizer.factor(p)
        val form = Relation(f.expr(v), RelOp.EQ, Expr.ZERO)
        w.add(factorRule(p, f), std, form, Transform.Rewrite, "f" to Fmt.t(f.expr(v)))
        return zeroProduct(form, f.factors.map { X.expr(it.first, v) to it.second }, v, w, constant = f.constant)
    }

    /** Degree ≥ 3 (or a biquadratic by factoring): factor over ℚ, then the zero-product rule. */
    private fun factored(rel: Relation, v: String, w: Work): RealSet {
        val (std, p) = standard(rel, v, w)
        val f = Factorizer.factor(p)
        if (f.maxDegree > 2 && f.factors.any { it.first.degree > 2 && it.first.realRootCount() > 0 }) unsupported("degree")
        if (f.factors.size == 1 && f.factors[0].second == 1) {
            val q = f.factors[0].first
            if (q.degree > 2) unsupported("degree")
        }
        val roots = p.rationalRoots()
        val form = Relation(f.expr(v), RelOp.EQ, Expr.ZERO)
        w.add(factorRule(p, f), std, form, Transform.Rewrite, "f" to Fmt.t(f.expr(v)), "roots" to roots.joinToString(" ، ") { Fmt.t(it) })
        return zeroProduct(form, f.factors.map { X.expr(it.first, v) to it.second }, v, w, constant = f.constant)
    }

    /** `f1^m1 · f2^m2 ⋯ = 0` → `f1 = 0 or f2 = 0 …`, each factor solved. */
    private fun zeroProduct(rel: Relation, factors: List<Pair<Expr, Int>>, v: String, w: Work, constant: Rational = Rational.ONE): RealSet {
        if (factors.isEmpty()) unsupported("form")
        val x = Expr.Var(v)
        val polys = factors.map { (f, _) -> X.poly(f, v) ?: unsupported("form") }
        if (polys.any { it.degree < 1 }) unsupported("form")
        if (factors.size == 1) {
            val (f, m) = factors[0]
            val q = polys[0]
            if (q.degree == 1) {
                val root = Expr.Num(-q[0] / q[1])
                val set = RealSet.Finite(listOf(root))
                w.conclude("poly.power_zero", rel, set, v, "f" to Fmt.t(f), "m" to m.toString())
                return set
            }
            if (m > 1) {
                val base = Relation(f, RelOp.EQ, Expr.ZERO)
                w.add("poly.power_zero_factor", rel, base, Transform.Recompute(SolveChecks.SAME_ROOTS), "f" to Fmt.t(f))
                return solve(base, v, null, w)
            }
            return solve(Relation(f, RelOp.EQ, Expr.ZERO), v, null, w)
        }
        val items = factors.map { (f, m) -> Relation(if (m == 1) f else Expr.Pow(f, Expr.num(m)), RelOp.EQ, Expr.ZERO) }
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
                solve(solvedItems[i], v, null, w)
            }
        }
        return Sets.union(sets)
    }

    // ---- biquadratic ----

    private fun biquadratic(rel: Relation, v: String, w: Work): RealSet {
        val (std, p) = standard(rel, v, w)
        val t = if (v == "t") "u" else "t"
        val x = Expr.Var(v)
        val x2 = Expr.Pow(x, Expr.TWO)
        val tp = UPoly.of(listOf(p[0], p[2], p[4]))
        val tRel = Relation(tp.toExpr(t), RelOp.EQ, Expr.ZERO)
        w.add("biquadratic.substitute", std, tRel, Transform.Substitute(t, x2), "t" to t, "x" to v)
        val tSet = solve(tRel, t, null, w)
        val ts = (tSet as? RealSet.Finite)?.values ?: emptyList()
        if (ts.isEmpty()) {
            w.conclude("biquadratic.no_t", std, RealSet.Empty, v, "t" to t)
            return RealSet.Empty
        }
        val backItems = ts.map { Relation(x2, RelOp.EQ, it) }
        if (ts.size == 2) {
            w.add("biquadratic.back", std, Statement.AnyOf(backItems), Transform.ZeroProduct, "t" to t, "x" to v)
        } else {
            w.add("biquadratic.back", std, backItems[0], Transform.Recompute(SolveChecks.SAME_ROOTS), "t" to t, "x" to v)
        }
        val sets = ArrayList<RealSet>()
        for (item in backItems) {
            val ti = item.rhs
            when (X.sign(ti)) {
                -1 -> {
                    w.conclude("biquadratic.negative", item, RealSet.Empty, v, "t" to Fmt.t(ti))
                    sets += RealSet.Empty
                }
                0 -> {
                    val r = Relation(x, RelOp.EQ, Expr.ZERO)
                    w.add("biquadratic.zero", item, r, Transform.Recompute(SolveChecks.SAME_ROOTS))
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
