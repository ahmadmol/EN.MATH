package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform

/**
 * Rational equations: the forbidden values (القيم التي تعدم المقام) as a domain step, multiplication of both sides
 * by the common denominator, the polynomial equation, then the roots that are forbidden values are rejected.
 */
internal object RationalEquation {
    fun isRational(rel: Relation, v: String): Boolean {
        val dens = X.denominators(rel.lhs, v) + X.denominators(rel.rhs, v)
        if (dens.isEmpty()) return false
        if (dens.any { X.poly(it, v) == null }) return false
        return polyParts(rel.lhs, v) && polyParts(rel.rhs, v)
    }

    /** Every leaf is a polynomial or a power of one (integer exponent). */
    private fun polyParts(e: Expr, v: String): Boolean = when (e) {
        is Expr.Num, is Expr.Var, is Expr.Const -> true
        is Expr.Add -> e.terms.all { polyParts(it, v) }
        is Expr.Mul -> e.factors.all { polyParts(it, v) }
        is Expr.Pow -> (e.exp as? Expr.Num)?.value?.isInteger == true && polyParts(e.base, v) || !e.contains(v)
        is Expr.Fn -> !e.contains(v)
    }

    /** Forbidden values of [rel]: real roots of its denominators. */
    fun forbidden(rel: Relation, v: String): List<Expr> {
        val out = ArrayList<Expr>()
        for (d in X.denominators(rel.lhs, v) + X.denominators(rel.rhs, v)) {
            val p = X.poly(d, v) ?: unsupported("form")
            out += Roots.real(p) ?: unsupported("degree")
        }
        return X.sortValues(out)
    }

    /** Shows the domain conditions; returns them (x ≠ a for each forbidden value). */
    fun domainStep(rel: Relation, v: String, w: Work): List<Relation> {
        val values = forbidden(rel, v)
        if (values.isEmpty()) return emptyList()
        val x = Expr.Var(v)
        val conds = values.map { Relation(x, RelOp.NE, it) }
        val dens = (X.denominators(rel.lhs, v) + X.denominators(rel.rhs, v)).map { X.s(it) }.distinct()
        val after: Statement = if (conds.size == 1) conds[0] else Statement.AllOf(conds)
        w.add(
            "rational.domain",
            rel,
            after,
            Transform.Recompute(SolveChecks.DOMAIN),
            "dens" to dens.joinToString(" ، ") { Fmt.t(it) + " ≠ 0" },
            "values" to Fmt.list(values),
            "x" to v
        )
        return conds
    }

    private data class Den(val constant: Rational, val factors: Map<UPoly, Int>)

    private fun den(p: UPoly): Den {
        if (p.degree <= 0) return Den(p[0], emptyMap())
        val f = Factorizer.factor(p)
        val m = LinkedHashMap<UPoly, Int>()
        for ((q, k) in f.factors) m[q] = (m[q] ?: 0) + k
        return Den(f.constant, m)
    }

    fun solve(rel: Relation, v: String, method: Method?, w: Work): Pair<RealSet, RealSet> {
        val conds = domainStep(rel, v, w)
        val forbiddenValues = conds.map { it.rhs }
        val domain = Sets.allBut(forbiddenValues)

        // Common denominator: each irreducible factor to its largest power.
        data class Term(val num: Expr, val den: Den)
        fun termsOf(side: Expr): List<Term> = X.terms(side).map { t ->
            val fr = Algebra.together(X.s(t))
            val dp = X.poly(fr.denominator, v) ?: unsupported("form")
            Term(fr.numerator, den(dp))
        }
        val lt = termsOf(rel.lhs)
        val rt = termsOf(rel.rhs)
        val lcd = LinkedHashMap<UPoly, Int>()
        for (t in lt + rt) for ((q, k) in t.den.factors) lcd[q] = maxOf(lcd[q] ?: 0, k)
        if (lcd.isEmpty()) unsupported("form")
        fun times(t: Term): Expr {
            val rest = lcd.mapNotNull { (q, k) -> (k - (t.den.factors[q] ?: 0)).takeIf { it > 0 }?.let { X.expr(q, v) to it } }
            val c = t.den.constant.reciprocal()
            val numS = X.s(t.num)
            val parts = ArrayList<Expr>()
            var coef = c
            val numIsNum = numS is Expr.Num
            if (numIsNum) coef *= (numS as Expr.Num).value
            if (!coef.isOne || (numIsNum && rest.isEmpty())) parts += Expr.Num(coef)
            if (!numIsNum) parts += numS
            for ((f, m) in rest) parts += if (m == 1) f else Expr.Pow(f, Expr.num(m))
            return when {
                parts.isEmpty() -> Expr.ONE
                parts.size == 1 -> parts[0]
                else -> Expr.Mul(parts)
            }
        }
        fun side(ts: List<Term>): Expr = if (ts.size == 1) times(ts[0]) else Expr.Add(ts.map(::times))
        val multiplied = Relation(side(lt), RelOp.EQ, side(rt))
        val lcdExpr = X.product(Rational.ONE, lcd.map { (q, k) -> X.expr(q, v) to k })
        w.add("rational.multiply", rel, multiplied, Transform.Recompute(SolveChecks.MULTIPLY), "lcd" to Fmt.t(lcdExpr))
        val p = X.poly(multiplied, v) ?: unsupported("form")
        val candidates: RealSet = if (p.isZero) {
            w.conclude("rational.identity", multiplied, RealSet.All, v)
            RealSet.All
        } else {
            Polynomial.solve(multiplied, v, method, w)
        }
        val final = Sets.minus(candidates, forbiddenValues)
        if (forbiddenValues.isNotEmpty()) {
            val rejected = when (candidates) {
                is RealSet.Finite -> candidates.values.filter { c -> forbiddenValues.any { X.same(it, c) } }
                else -> emptyList()
            }
            val rule = if (rejected.isEmpty()) "rational.check_accept" else "rational.check_reject"
            w.conclude(rule, Statement.AllOf(listOf(multiplied) + conds), final, v, "rejected" to Fmt.list(rejected), "x" to v)
        }
        w.conclude("rational.solution", rel, final, v)
        return final to domain
    }
}
