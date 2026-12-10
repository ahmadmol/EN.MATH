package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform

/** A polynomial relation of any degree in one variable: equation, first-degree or sign-table inequality. */
internal object PolyRelation {
    fun solve(rel: Relation, v: String, w: Work, method: Method? = null): RealSet {
        val p = X.poly(rel, v)
        if (rel.op == RelOp.EQ) {
            if (p == null && Linear.isLinear(rel, v)) return Linear.solve(rel, v, w)
            return Polynomial.solve(rel, v, method, w)
        }
        if (p == null) {
            if (Linear.isLinear(rel, v)) return Linear.solve(rel, v, w)
            unsupported("form")
        }
        return if (p.degree <= 1) Linear.solve(rel, v, w) else Inequalities.solve(rel, v, w).first
    }
}

/**
 * Exponential and logarithmic equations and inequalities (Bac): `e^u = e^v`, `e^u = c`, `ln u = ln v`, `ln u = k`,
 * and second-degree equations in `e^x` or `ln x` through `t = e^x` (t > 0) or `t = ln x`, with the domain shown.
 */
internal object ExpLog {
    fun applies(rel: Relation, v: String): Boolean =
        X.hasFn(rel.lhs, v, Func.LN) || X.hasFn(rel.rhs, v, Func.LN) || X.hasExp(rel.lhs, v) || X.hasExp(rel.rhs, v)

    fun solve(rel: Relation, v: String, w: Work): Pair<RealSet, RealSet?> {
        val hasLn = X.hasFn(rel.lhs, v, Func.LN) || X.hasFn(rel.rhs, v, Func.LN)
        val hasExp = X.hasExp(rel.lhs, v) || X.hasExp(rel.rhs, v)
        if (hasLn && hasExp) unsupported("form")
        if (X.denominators(rel.lhs, v).isNotEmpty() || X.denominators(rel.rhs, v).isNotEmpty()) unsupported("form")
        return if (hasLn) log(rel, v, w) else exp(rel, v, w) to null
    }

    private fun expAtoms(e: Expr, v: String, out: MutableSet<Expr> = LinkedHashSet()): MutableSet<Expr> {
        when (e) {
            is Expr.Pow -> {
                if (e.base == Expr.E && e.exp.contains(v)) out += e
                expAtoms(e.base, v, out)
                expAtoms(e.exp, v, out)
            }
            is Expr.Add -> e.terms.forEach { expAtoms(it, v, out) }
            is Expr.Mul -> e.factors.forEach { expAtoms(it, v, out) }
            is Expr.Fn -> e.args.forEach { expAtoms(it, v, out) }
            else -> Unit
        }
        return out
    }

    private fun lnAtoms(e: Expr, v: String, out: MutableSet<Expr> = LinkedHashSet()): MutableSet<Expr> {
        when (e) {
            is Expr.Fn -> {
                if (e.fn == Func.LN && e.contains(v)) out += e
                e.args.forEach { lnAtoms(it, v, out) }
            }
            is Expr.Pow -> {
                lnAtoms(e.base, v, out)
                lnAtoms(e.exp, v, out)
            }
            is Expr.Add -> e.terms.forEach { lnAtoms(it, v, out) }
            is Expr.Mul -> e.factors.forEach { lnAtoms(it, v, out) }
            else -> Unit
        }
        return out
    }

    private fun polyArg(u: Expr, v: String) {
        val p = X.poly(u, v) ?: unsupported("form")
        if (p.degree > 2) unsupported("degree")
    }

    // ---- exponential ----

    private fun exp(rel: Relation, v: String, w: Work): RealSet {
        val l = X.s(rel.lhs)
        val r = X.s(rel.rhs)
        val atoms = expAtoms(l, v) + expAtoms(r, v)
        atoms.forEach { polyArg((it as Expr.Pow).exp, v) }
        // e^u op e^w
        if (l is Expr.Pow && l.base == Expr.E && r is Expr.Pow && r.base == Expr.E) {
            val next = Relation(l.exp, rel.op, r.exp)
            w.add("exp.equal", rel, next, Transform.ApplyBoth("ln"))
            val set = PolyRelation.solve(next, v, w)
            w.conclude("exp.solution", rel, set, v)
            return set
        }
        if (atoms.size == 1) {
            val atom = atoms.first() as Expr.Pow
            val end = Linear.isolateAtom(rel, atom, v, w, "exp")
            if (end != null) {
                val set = when (end) {
                    is Linear.End.Constant -> {
                        val s = if (end.holds) RealSet.All else RealSet.Empty
                        w.conclude("exp.solution", rel, s, v)
                        s
                    }
                    is Linear.End.Isolated -> isolatedExp(end.relation, atom, v, w)
                }
                w.conclude("exp.solution", rel, set, v)
                return set
            }
        }
        if (rel.op == RelOp.EQ) {
            val ap = Atoms.exp(X.s(rel.difference), v)
            if (ap != null && ap.poly.degree == 2) {
                val set = substitution(rel, ap, v, w, "exp") { ti, eq -> backExp(eq, ti, ap.atom, v, w) }
                w.conclude("exp.solution", rel, set, v)
                return set
            }
        }
        unsupported("form")
    }

    /** `e^u op k`: positive k → u op ln k; otherwise e^u > 0 decides. */
    private fun isolatedExp(r: Relation, atom: Expr.Pow, v: String, w: Work): RealSet {
        val k = X.s(r.rhs)
        if (X.sign(k) <= 0) {
            val set = if (r.op == RelOp.GT || r.op == RelOp.GE || r.op == RelOp.NE) RealSet.All else RealSet.Empty
            w.conclude("exp.positive", r, set, v, "k" to Fmt.t(k))
            return set
        }
        val next = Relation(atom.exp, r.op, lnOf(k))
        w.add("exp.take_ln", r, next, Transform.ApplyBoth("ln"), "k" to Fmt.t(k))
        return PolyRelation.solve(next, v, w)
    }

    private fun backExp(eq: Relation, ti: Expr, atom: Expr, v: String, w: Work): RealSet {
        if (X.sign(ti) <= 0) {
            w.conclude("exp.positive", eq, RealSet.Empty, v, "k" to Fmt.t(ti))
            return RealSet.Empty
        }
        val u = (atom as Expr.Pow).exp
        val next = Relation(u, RelOp.EQ, lnOf(ti))
        w.add("exp.take_ln", eq, next, Transform.ApplyBoth("ln"), "k" to Fmt.t(ti))
        return if (u == Expr.Var(v)) RealSet.Finite(listOf(next.rhs)) else Linear.solve(next, v, w)
    }

    /**
     * `P(T) = 0` with T = e^(gx) or ln u of degree 2: `t = T`, solve in t, then back to x for each root.
     * [back] solves `T = tᵢ`.
     */
    private fun substitution(
        rel: Relation,
        ap: Atoms.AtomPoly,
        v: String,
        w: Work,
        kind: String,
        back: (Expr, Relation) -> RealSet
    ): RealSet {
        val t = if (v == "t") "u" else "t"
        val shownPoly = X.s(ap.poly.toExpr(t).substitute(t, ap.atom))
        var cur = rel
        val std = Relation(shownPoly, RelOp.EQ, Expr.ZERO)
        if (std.text() != rel.text()) {
            w.add("$kind.standard_form", rel, std)
            cur = std
        }
        val tRel = Relation(ap.poly.toExpr(t), RelOp.EQ, Expr.ZERO)
        w.add("$kind.substitute", cur, tRel, Transform.Substitute(t, ap.atom), "t" to t, "atom" to Fmt.t(ap.atom))
        val tSet = Polynomial.solve(tRel, t, null, w)
        val ts = (tSet as? RealSet.Finite)?.values ?: emptyList()
        if (ts.isEmpty()) {
            w.conclude("$kind.no_t", cur, RealSet.Empty, v, "t" to t)
            return RealSet.Empty
        }
        val items = ts.map { Relation(ap.atom, RelOp.EQ, it) }
        if (items.size == 2) {
            w.add("$kind.back", cur, Statement.AnyOf(items), Transform.ZeroProduct, "t" to t, "atom" to Fmt.t(ap.atom))
        } else {
            w.add("$kind.back", cur, items[0], Transform.Recompute(SolveChecks.SAME_ROOTS), "t" to t, "atom" to Fmt.t(ap.atom))
        }
        return Sets.union(items.map { back(it.rhs, it) })
    }

    /** ln k, written −ln n for k = 1/n as in the textbook. */
    private fun lnOf(k: Expr): Expr {
        val r = (k as? Expr.Num)?.value
        if (r != null && r.num == java.math.BigInteger.ONE && r.den > java.math.BigInteger.ONE) {
            return X.s(Simplifier.neg(Expr.Fn(Func.LN, listOf(Expr.Num(com.ahmadmol.enmath.core.math.number.Rational.of(r.den))))))
        }
        return X.s(Expr.Fn(Func.LN, listOf(k)))
    }

    // ---- logarithm ----

    private fun log(rel: Relation, v: String, w: Work): Pair<RealSet, RealSet> {
        val args = X.lnArgs(rel.lhs, v) + X.lnArgs(rel.rhs, v)
        args.forEach { polyArg(it, v) }
        val conds = args.map { X.s(it) }.distinct().map { Relation(it, RelOp.GT, Expr.ZERO) }
        val condStatement: Statement = if (conds.size == 1) conds[0] else Statement.AllOf(conds)
        w.add("log.domain", rel, condStatement, Transform.Recompute(SolveChecks.DOMAIN), "conds" to conds.joinToString(" ، ") { it.text() })
        val domain = conds.fold(RealSet.All as RealSet) { acc, c -> Sets.intersect(acc, positiveSet(c.lhs, v)) }
        w.conclude("log.domain_set", Statement.AllOf(conds), domain, v)
        val l = X.s(rel.lhs)
        val r = X.s(rel.rhs)
        if (l is Expr.Fn && l.fn == Func.LN && r is Expr.Fn && r.fn == Func.LN) {
            val next = Relation(l.arg, rel.op, r.arg)
            w.add("log.equal", rel, next, Transform.ApplyBoth("exp"))
            return finish(rel, next, PolyRelation.solve(next, v, w), conds, domain, v, w) to domain
        }
        val atoms = lnAtoms(l, v) + lnAtoms(r, v)
        if (atoms.size == 1) {
            val atom = atoms.first() as Expr.Fn
            val end = Linear.isolateAtom(rel, atom, v, w, "log")
            if (end is Linear.End.Isolated) {
                val k = X.s(end.relation.rhs)
                val ek = X.s(Simplifier.pow(Expr.E, k))
                val next = Relation(atom.arg, end.relation.op, ek)
                w.add("log.take_exp", end.relation, next, Transform.ApplyBoth("exp"), "k" to Fmt.t(k))
                return finish(rel, next, PolyRelation.solve(next, v, w), conds, domain, v, w) to domain
            }
        }
        if (rel.op == RelOp.EQ) {
            val ap = Atoms.ln(X.s(rel.difference), v)
            if (ap != null && ap.poly.degree == 2) {
                val u = (ap.atom as Expr.Fn).arg
                val set = substitution(rel, ap, v, w, "log") { ti, eq ->
                    val next = Relation(u, RelOp.EQ, X.s(Simplifier.pow(Expr.E, ti)))
                    w.add("log.take_exp", eq, next, Transform.ApplyBoth("exp"), "k" to Fmt.t(ti))
                    if (u == Expr.Var(v)) RealSet.Finite(listOf(next.rhs)) else PolyRelation.solve(next, v, w)
                }
                val final = Sets.intersect(set, domain)
                w.conclude("log.solution", rel, final, v)
                return final to domain
            }
        }
        unsupported("form")
    }

    /** Keeps the candidates that lie in the domain, then concludes on the problem. */
    private fun finish(
        rel: Relation,
        reduced: Relation,
        set: RealSet,
        conds: List<Relation>,
        domain: RealSet,
        v: String,
        w: Work
    ): RealSet {
        val final = Sets.intersect(set, domain)
        w.conclude("log.check_domain", Statement.AllOf(listOf(reduced) + conds), final, v)
        w.conclude("log.solution", rel, final, v)
        return final
    }

    /** {x : u(x) > 0} for a polynomial u of degree ≤ 2. */
    fun positiveSet(u: Expr, v: String): RealSet {
        val p = X.poly(u, v) ?: unsupported("form")
        if (p.degree <= 0) return if (p[0].signum > 0) RealSet.All else RealSet.Empty
        val table = SignTables.build(u, v)
        return SignTables.solutionSet(table, RelOp.GT)
    }
}
