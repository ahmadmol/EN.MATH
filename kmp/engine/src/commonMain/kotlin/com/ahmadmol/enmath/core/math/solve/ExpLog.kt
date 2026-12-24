package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform

/** A polynomial relation of any degree in one variable, solved as a sub-problem (no `S` row of its own). */
internal object PolyRelation {
    fun solve(rel: Relation, v: String, w: Work, method: Method? = null): RealSet {
        val p = X.poly(rel, v)
        if (rel.op == RelOp.EQ) {
            if (p == null && Linear.isLinear(rel, v)) return Linear.solve(rel, v, w, conclude = false)
            return Polynomial.solve(rel, v, method, w, conclude = false)
        }
        if (p == null) {
            if (Linear.isLinear(rel, v)) return Linear.solve(rel, v, w, conclude = false)
            unsupported("form")
        }
        return if (p.degree <= 1) Linear.solve(rel, v, w, conclude = false) else Inequalities.solve(rel, v, w, conclude = false).first
    }
}

/**
 * Exponential and logarithmic equations and inequalities (Bac): `e^u = e^v`, `e^u = c`, `ln u = ln v`, `ln u = k`,
 * sums of logarithms `m·ln u + n·ln v = k` joined into one, and second-degree equations in `e^x` or `ln x` through `t = e^x` (t > 0) or `t = ln x`, with the domain shown.
 * Inequalities use the monotonicity of exp and ln, not the equality rules.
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

    /** `e^k` as the book writes it: `e²`, `e⁻¹ = 1/e`, `e⁰ = 1`. */
    private fun ePow(k: Expr): String {
        val r = (k as? Expr.Num)?.value
        val power = if (r != null && r.isInteger) {
            "e" + r.num.toString().map { c -> if (c == '-') '⁻' else "⁰¹²³⁴⁵⁶⁷⁸⁹"[c - '0'] }.joinToString("")
        } else {
            "e^(" + Fmt.t(k) + ")"
        }
        val value = Fmt.t(X.s(Simplifier.pow(Expr.E, k)))
        return if (value == power || power == "e¹") value else "$power = $value"
    }

    // ---- exponential ----

    private fun exp(rel: Relation, v: String, w: Work): RealSet {
        val l = X.s(rel.lhs)
        val r = X.s(rel.rhs)
        val atoms = expAtoms(l, v) + expAtoms(r, v)
        atoms.forEach { polyArg((it as Expr.Pow).exp, v) }
        val eq = rel.op == RelOp.EQ
        // e^u op e^w
        if (l is Expr.Pow && l.base == Expr.E && r is Expr.Pow && r.base == Expr.E) {
            val next = Relation(l.exp, rel.op, r.exp)
            w.add(if (eq) "exp.equal" else "exp.compare", rel, next, Transform.ApplyBoth("ln"))
            val set = PolyRelation.solve(next, v, w)
            w.finish("exp.solution", set, v, listOf(next, rel))
            return set
        }
        if (atoms.size == 1) {
            val atom = atoms.first() as Expr.Pow
            val end = Linear.isolateAtom(rel, atom, v, w, "exp")
            if (end != null) {
                return when (end) {
                    is Linear.End.Constant -> {
                        val s = if (end.holds) RealSet.All else RealSet.Empty
                        w.finish("exp.solution", s, v, listOf(end.relation, rel))
                        s
                    }
                    is Linear.End.Isolated -> {
                        val s = isolatedExp(end.relation, atom, v, w)
                        w.finish("exp.solution", s, v, listOf(end.relation, rel))
                        s
                    }
                }
            }
        }
        if (eq) {
            val ap = Atoms.exp(X.s(rel.difference), v)
            if (ap != null && ap.poly.degree == 2) {
                val set = substitution(rel, ap, v, w, "exp") { ti, item -> backExp(item, ti, ap.atom, v, w) }
                w.finish("exp.solution", set, v, listOf(rel))
                return set
            }
        }
        unsupported("form")
    }

    /** `e^u op k`: positive k → u op ln k (ln is strictly increasing); otherwise e^u > 0 decides. */
    private fun isolatedExp(r: Relation, atom: Expr.Pow, v: String, w: Work): RealSet {
        val k = X.s(r.rhs)
        if (X.sign(k) <= 0) {
            val set = if (r.op == RelOp.GT || r.op == RelOp.GE || r.op == RelOp.NE) RealSet.All else RealSet.Empty
            val key = if (set == RealSet.All) "exp.positive_all" else "exp.positive"
            w.finish(key, set, v, listOf(r), "k" to Fmt.t(k), "x" to v, "rel" to Fmt.rel(r))
            return set
        }
        val next = Relation(atom.exp, r.op, lnOf(k))
        if (r.op == RelOp.EQ) {
            takeLn(r, next, atom, k, w)
        } else {
            w.add("exp.take_ln_compare", r, next, Transform.ApplyBoth("ln"), "k" to Fmt.t(k))
        }
        return PolyRelation.solve(next, v, w)
    }

    private fun backExp(item: Relation, ti: Expr, atom: Expr, v: String, w: Work): RealSet {
        if (X.sign(ti) <= 0) {
            w.within(SetRole.BRANCH) { w.conclude("exp.reject_t", item, RealSet.Empty, v, "k" to Fmt.t(ti), "t" to "t") }
            return RealSet.Empty
        }
        val u = (atom as Expr.Pow).exp
        val next = Relation(u, RelOp.EQ, lnOf(ti))
        takeLn(item, next, atom, ti, w)
        return if (u == Expr.Var(v)) RealSet.Finite(listOf(next.rhs)) else Linear.solve(next, v, w, conclude = false)
    }

    /**
     * `P(T) = 0` with T = e^(gx) or ln u of degree 2: `t = T`, solve in t (no `S` row: the roots of t are not the
     * answer), then back to x for each root. [back] solves `T = tᵢ`.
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
        // Already `P(T) = 0` (only the order of the terms differs): no row.
        val already = (rel.rhs as? Expr.Num)?.value?.isZero == true &&
            (X.s(Simplifier.sub(rel.lhs, shownPoly)) as? Expr.Num)?.value?.isZero == true
        if (!already && std.text() != rel.text()) {
            w.add("$kind.standard_form", rel, std)
            cur = std
        }
        val tRel = Relation(ap.poly.toExpr(t), RelOp.EQ, Expr.ZERO)
        w.add("$kind.substitute", cur, tRel, Transform.Substitute(t, ap.atom), "t" to t, "atom" to Fmt.t(ap.atom))
        val tSet = Polynomial.solve(tRel, t, null, w, conclude = false)
        val ts = (tSet as? RealSet.Finite)?.values ?: emptyList()
        if (ts.isEmpty()) {
            w.finish("$kind.no_t", RealSet.Empty, v, listOf(cur), "t" to t)
            return RealSet.Empty
        }
        val items = ts.map { Relation(ap.atom, RelOp.EQ, it) }
        val accepted = if (kind == "exp") ts.filter { X.sign(it) > 0 } else ts
        val rule = when {
            kind != "exp" -> "$kind.back"
            accepted.size == ts.size -> "$kind.back"
            else -> "$kind.back_reject"
        }
        val args = arrayOf("t" to t, "atom" to Fmt.t(ap.atom), *Fmt.listArgs("ts", accepted.map { Fmt.t(it) }))
        if (items.size == 2) {
            w.add(rule, cur, Statement.AnyOf(items), Transform.ZeroProduct, *args)
        } else {
            w.add(rule, cur, items[0], Transform.Recompute(SolveChecks.SAME_ROOTS), *args)
        }
        return Sets.union(items.map { back(it.rhs, it) })
    }

    /**
     * `e^u = k ⇔ u = ln k`, with the unknown's own u (not the letter u of the rule) and, when ln k simplifies
     * (`ln 1 = 0`, `ln 4 = 2 ln 2`, `ln(1/2) = −ln 2`), that simplification on the same row (review round 2, mn-09, mn-23).
     */
    private fun takeLn(before: Relation, next: Relation, atom: Expr, k: Expr, w: Work) {
        val plain = Fmt.t(Expr.Fn(Func.LN, listOf(k)))
        val value = Fmt.t(next.rhs)
        val args = arrayOf("k" to Fmt.t(k), "atom" to Fmt.t(atom), "u" to Fmt.t(next.lhs), "lnk" to plain, "ln" to value)
        w.add(if (value == plain) "exp.take_ln_u" else "exp.take_ln_value", before, next, Transform.ApplyBoth("ln"), *args)
    }

    /** ln k as the textbook leaves it: −ln n for k = 1/n, m·ln b for k = bᵐ (ln 4 = 2 ln 2), 0 for k = 1. */
    private fun lnOf(k: Expr): Expr {
        val r = (k as? Expr.Num)?.value
        if (r != null && r.signum > 0 && (r.num == java.math.BigInteger.ONE || r.den == java.math.BigInteger.ONE)) {
            val n = if (r.den == java.math.BigInteger.ONE) r.num else r.den
            val sign = if (r.den == java.math.BigInteger.ONE) 1 else -1
            val (b, m) = perfectPower(n)
            val ln = Simplifier.mul(
                Expr.num(sign * m),
                Expr.Fn(Func.LN, listOf(Expr.Num(com.ahmadmol.enmath.core.math.number.Rational.of(b))))
            )
            return X.s(ln)
        }
        return X.s(Expr.Fn(Func.LN, listOf(k)))
    }

    /** n = bᵐ with the largest m (n itself and 1 when n is not a perfect power). */
    private fun perfectPower(n: java.math.BigInteger): Pair<java.math.BigInteger, Int> {
        if (n <= java.math.BigInteger.ONE) return n to 1
        for (m in n.bitLength() downTo 2) {
            val b = com.ahmadmol.enmath.core.math.number.IntegerMath.exactRoot(n, m) ?: continue
            return b to m
        }
        return n to 1
    }

    // ---- logarithm ----

    private fun log(rel: Relation, v: String, w: Work): Pair<RealSet, RealSet> {
        val args = X.lnArgs(rel.lhs, v) + X.lnArgs(rel.rhs, v)
        args.forEach { polyArg(it, v) }
        val conds = args.map { X.s(it) }.distinct().map { Relation(it, RelOp.GT, Expr.ZERO) }
        val condStatement: Statement = if (conds.size == 1) conds[0] else Statement.AllOf(conds)
        w.add(
            "log.domain",
            rel,
            condStatement,
            Transform.Recompute(SolveChecks.DOMAIN),
            *Fmt.listArgs("conds", conds.map { it.text() })
        )
        val domain = conds.fold(RealSet.All as RealSet) { acc, c -> Sets.intersect(acc, positiveSet(c.lhs, v)) }
        w.within(SetRole.DOMAIN) { w.conclude("log.domain_set", condStatement, domain, v) }
        val l = X.s(rel.lhs)
        val r = X.s(rel.rhs)
        val eq = rel.op == RelOp.EQ
        if (l is Expr.Fn && l.fn == Func.LN && r is Expr.Fn && r.fn == Func.LN) {
            val next = Relation(l.arg, rel.op, r.arg)
            w.add(if (eq) "log.equal" else "log.compare", rel, next, Transform.ApplyBoth("exp"))
            return finish(rel, next, PolyRelation.solve(next, v, w), conds, domain, v, w) to domain
        }
        val atoms = lnAtoms(l, v) + lnAtoms(r, v)
        // ln x − ln 2 = 3 and 3 ln x = ln 8 are read as sums of logarithms: x = 2e³, x³ = 8.
        val withNumber = listOf(l, r).any { e -> X.terms(e).any { t -> !t.contains(v) && hasLn(t) } }
        val early = if (withNumber) join(rel, l, r, v, w) else null
        if (early == null && atoms.size == 1) {
            val atom = atoms.first() as Expr.Fn
            val end = Linear.isolateAtom(rel, atom, v, w, "log")
            if (end is Linear.End.Isolated) {
                val iso = end.relation
                val k = X.s(iso.rhs)
                val ek = X.s(Simplifier.pow(Expr.E, k))
                val next = Relation(atom.arg, iso.op, ek)
                if (iso.op == RelOp.EQ) {
                    w.add("log.take_exp", iso, next, Transform.ApplyBoth("exp"), "k" to Fmt.t(k), "ek" to ePow(k))
                } else {
                    // k = ln(e^k), then ln is strictly increasing on ]0, +∞[.
                    val lnForm = Relation(iso.lhs, iso.op, Expr.Fn(Func.LN, listOf(ek)))
                    w.add("log.write_ln", iso, lnForm, Transform.Rewrite, "k" to Fmt.t(k), "ln" to Fmt.t(lnForm.rhs))
                    w.add("log.compare_ln", lnForm, next, Transform.ApplyBoth("exp"))
                }
                return finish(rel, next, PolyRelation.solve(next, v, w), conds, domain, v, w) to domain
            }
        }
        if (eq && early == null) {
            val ap = Atoms.ln(X.s(rel.difference), v)
            if (ap != null && ap.poly.degree == 2) {
                val u = (ap.atom as Expr.Fn).arg
                val set = substitution(rel, ap, v, w, "log") { ti, item ->
                    val next = Relation(u, RelOp.EQ, X.s(Simplifier.pow(Expr.E, ti)))
                    w.add("log.take_exp", item, next, Transform.ApplyBoth("exp"), "k" to Fmt.t(ti), "ek" to ePow(ti))
                    if (u == Expr.Var(v)) RealSet.Finite(listOf(next.rhs)) else PolyRelation.solve(next, v, w)
                }
                return finish(rel, null, set, conds, domain, v, w) to domain
            }
        }
        val joined = early ?: join(rel, l, r, v, w) ?: unsupported("form")
        val next = Relation((joined.lhs as Expr.Fn).arg, joined.op, (joined.rhs as Expr.Fn).arg)
        w.add(if (eq) "log.equal" else "log.compare", joined, next, Transform.ApplyBoth("exp"))
        return finish(rel, next, PolyRelation.solve(next, v, w), conds, domain, v, w) to domain
    }

    private fun hasLn(e: Expr): Boolean = when (e) {
        is Expr.Fn -> e.fn == Func.LN
        is Expr.Mul -> e.factors.any(::hasLn)
        else -> false
    }

    /**
     * `m·ln u + n·ln v + … op k` with whole coefficients as `ln A op ln B`: the terms with a minus sign go to the other
     * side, then `m·ln a = ln aᵐ` and `ln a + ln b = ln(ab)`; a number k is ln(eᵏ). Null when a term is of another kind.
     */
    private fun join(rel: Relation, l: Expr, r: Expr, v: String, w: Work): Relation? {
        class Term(val c: Int, val arg: Expr)
        fun read(e: Expr, sign: Int): List<Term>? = X.terms(Algebra.expand(e)).filter { it != Expr.ZERO }.map { t ->
            val (c, rest) = Simplifier.splitCoefficient(t)
            when {
                t is Expr.Num -> Term(sign, Simplifier.pow(Expr.E, t))
                rest is Expr.Fn && rest.fn == Func.LN && c.isInteger -> Term(sign * (c.toIntOrNull()?.takeIf { it in -4..4 } ?: return null), rest.arg)
                else -> return null
            }
        }
        val first = read(l, 1) ?: return null
        val second = read(r, -1) ?: return null
        val all = first + second
        // A number stays positive on its side as ln(eᵏ); every logarithm goes where its coefficient is positive.
        val left = all.filter { it.c > 0 }
        val right = all.filter { it.c < 0 }.map { Term(-it.c, it.arg) }
        fun sum(ts: List<Term>): Expr = ts.map { t ->
            val n = Expr.num(t.c)
            val k = if (t.arg is Expr.Pow && t.arg.base == Expr.E && !t.arg.exp.contains(v)) t.arg.exp else if (t.arg == Expr.E) Expr.ONE else null
            if (k != null) X.s(Simplifier.mul(n, k)) else if (t.c == 1) Expr.Fn(Func.LN, listOf(t.arg)) else Expr.Mul(listOf(n, Expr.Fn(Func.LN, listOf(t.arg))))
        }.let { if (it.isEmpty()) Expr.ZERO else if (it.size == 1) it[0] else Expr.Add(it) }
        fun product(ts: List<Term>): Expr = ts.sortedBy { it.arg.contains(v) }.map { if (it.c == 1) it.arg else Expr.Pow(it.arg, Expr.num(it.c)) }
            .let { if (it.isEmpty()) Expr.ONE else if (it.size == 1) it[0] else Expr.Mul(it) }
        if (left.isEmpty() && right.isEmpty()) return null
        val moved = Relation(sum(left), rel.op, sum(right))
        var cur = rel
        if (first.any { it.c < 0 } || second.any { it.c > 0 }) {
            w.add("log.move", rel, moved, Transform.Recompute(SolveChecks.SAME_LOGS))
            cur = moved
        }
        val one = Relation(Expr.Fn(Func.LN, listOf(product(left))), rel.op, Expr.Fn(Func.LN, listOf(product(right))))
        w.add("log.join", cur, one, Transform.Recompute(SolveChecks.SAME_LOGS), "a" to Fmt.t(product(left)), "b" to Fmt.t(product(right)))
        return one
    }

    /** The domain as the student writes it: `x > 1/2`, `1 < x < 3`; null when it is not one interval. */
    private fun domainRelations(domain: RealSet, v: String): List<Relation>? {
        val iv = (domain as? RealSet.Union)?.takeIf { it.intervals.size == 1 && it.points.isEmpty() }?.intervals?.single() ?: return null
        val x = Expr.Var(v)
        val out = ArrayList<Relation>()
        (iv.low as? Bound.Finite)?.let { out += Relation(x, if (it.closed) RelOp.GE else RelOp.GT, it.value) }
        (iv.high as? Bound.Finite)?.let { out += Relation(x, if (it.closed) RelOp.LE else RelOp.LT, it.value) }
        return out.takeIf { it.isNotEmpty() }
    }

    /** Keeps the candidates that lie in the domain: the one `S` row of a logarithmic problem. */
    private fun finish(
        rel: Relation,
        reduced: Relation?,
        set: RealSet,
        conds: List<Relation>,
        domain: RealSet,
        v: String,
        w: Work
    ): RealSet {
        val final = Sets.intersect(set, domain)
        val values = (set as? RealSet.Finite)?.values
        val rejected = values?.filter { c -> (final as? RealSet.Finite)?.values?.none { X.same(it, c) } ?: true } ?: emptyList()
        val kept = (final as? RealSet.Finite)?.values ?: emptyList()
        val last = (w.steps.lastOrNull()?.after as? Relation)?.takeIf { (it.lhs.variables() + it.rhs.variables()) == setOf(v) }
        val dRels = domainRelations(domain, v)
        val candidates = listOfNotNull(
            if (last != null && dRels != null) Statement.AllOf(listOf(last) + dRels) else null,
            reduced?.let { Statement.AllOf(listOf(it) + conds) },
            Statement.AllOf(listOf(rel) + conds),
            rel
        )
        val args = arrayOf(
            *Fmt.listArgs("kept", kept.map { Fmt.t(it) }),
            *Fmt.listArgs("rejected", rejected.map { Fmt.t(it) }),
            "domain" to domain.text()
        )
        when {
            set == RealSet.Empty -> w.finish("log.solution", final, v, candidates, *args)
            values == null -> w.finish("log.check_domain", final, v, candidates, *args, lastFirst = false)
            rejected.isNotEmpty() -> w.finish("log.check_domain_reject", final, v, candidates, *args, lastFirst = false)
            kept.isEmpty() -> w.finish("log.solution", final, v, candidates, *args)
            else -> w.finish(if (kept.size == 1) "log.check_domain_one" else "log.check_domain_all", final, v, candidates, *args)
        }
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
