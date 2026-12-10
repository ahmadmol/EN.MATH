package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigInteger

/**
 * المعادلة والمتراجحة من الدرجة الأولى بمجهول واحد: multiply by the LCD of the denominators, expand, move the
 * terms, divide by the coefficient (flipping an inequality for a negative one). Also isolates one "atom"
 * (`e^u`, `ln u`, `|u|`) that occurs linearly.
 */
internal object Linear {
    private const val ATOM = "§"

    sealed interface End {
        /** `x op value`. */
        data class Isolated(val relation: Relation) : End

        /** 0·x op c: always true or never true. */
        data class Constant(val holds: Boolean, val relation: Relation) : End
    }

    fun isLinear(rel: Relation, v: String): Boolean {
        if (!Algebra.isPolynomialIn(rel.lhs, v) || !Algebra.isPolynomialIn(rel.rhs, v)) return false
        val c = Algebra.coefficients(X.s(rel.difference), v) ?: return false
        return c.size <= 2 && c.all { it.variables().isEmpty() }
    }

    /** Solves a first-degree equation or inequality in [v] and concludes. */
    fun solve(rel: Relation, v: String, w: Work, conclude: Boolean = true): RealSet {
        val end = steps(rel, v, w)
        val set = setOf(end, rel.op)
        if (conclude) w.conclude(if (rel.op == RelOp.EQ) "linear.solution" else "linear_inequality.solution", rel, set, v)
        return set
    }

    fun setOf(end: End, op: RelOp): RealSet = when (end) {
        is End.Constant -> if (end.holds) RealSet.All else RealSet.Empty
        is End.Isolated -> Sets.ray(end.relation.op, end.relation.rhs)
    }

    /** Terms of a side with fractional coefficients: the LCD of their denominators, or 1. */
    private fun lcd(rel: Relation, v: String): BigInteger {
        var l = BigInteger.ONE
        for (side in listOf(rel.lhs, rel.rhs)) {
            for (t in X.terms(side)) {
                val ex = Algebra.expand(t)
                for (u in X.terms(ex)) {
                    val (c, _) = Simplifier.splitCoefficient(u)
                    l = com.ahmadmol.enmath.core.math.number.IntegerMath.lcm(l, c.den)
                }
            }
        }
        return l
    }

    private fun hasFractions(e: Expr): Boolean = when (e) {
        is Expr.Num -> !e.value.isInteger
        is Expr.Pow -> (e.exp as? Expr.Num)?.value?.signum?.let { it < 0 } == true || hasFractions(e.base)
        is Expr.Add -> e.terms.any(::hasFractions)
        is Expr.Mul -> e.factors.any(::hasFractions)
        is Expr.Fn -> false
        else -> false
    }

    /** The steps up to `x op value`, in [v] itself. */
    fun steps(rel: Relation, v: String, w: Work): End {
        var cur = rel
        val isEq = rel.op == RelOp.EQ
        val kind = if (isEq) "linear" else "linear_inequality"
        // 1. Clear denominators.
        if (hasFractions(rel.lhs) || hasFractions(rel.rhs)) {
            val l = lcd(rel, v)
            if (l > BigInteger.ONE) {
                val k = Expr.Num(Rational.of(l))
                val side = { e: Expr -> Simplifier.add(X.terms(e).map { Simplifier.mul(k, X.s(it)) }) }
                val next = Relation(side(cur.lhs), cur.op, side(cur.rhs))
                w.add("$kind.lcd", cur, next, Transform.MultiplyBoth(k), "k" to Fmt.t(k))
                cur = next
            }
        }
        // 2. Expand and reduce each side.
        val expanded = Relation(Algebra.expand(cur.lhs), cur.op, Algebra.expand(cur.rhs))
        if (expanded.text() != cur.text()) {
            w.add("$kind.expand", cur, expanded)
        }
        cur = expanded
        return isolate(cur, v, w, kind) { it }
    }

    /**
     * Moves the terms and divides, on a relation whose sides are expanded polynomials of degree ≤ 1 in [x]
     * after the terms cancel. [back] turns the working variable into what is displayed (an atom).
     */
    private fun isolate(start: Relation, x: String, w: Work, kind: String, back: (Expr) -> Expr): End {
        var cur = start
        val shown = { r: Relation -> Relation(back(r.lhs), r.op, back(r.rhs)) }
        val cl = Algebra.coefficients(cur.lhs, x) ?: unsupported("form")
        val cr = Algebra.coefficients(cur.rhs, x) ?: unsupported("form")
        val b1 = cl[0]
        val b2 = cr[0]
        val term = X.s(Simplifier.add(Simplifier.neg(Simplifier.sub(cur.rhs, b2)), Simplifier.neg(b1)))
        if (term != Expr.ZERO) {
            val next = Relation(X.s(Simplifier.add(cur.lhs, term)), cur.op, X.s(Simplifier.add(cur.rhs, term)))
            val lhs = if (next.lhs == Expr.ZERO) Expr.Mul(listOf(Expr.ZERO, Expr.Var(x))) else next.lhs
            val shownNext = Relation(lhs, next.op, next.rhs)
            w.add("$kind.collect", shown(cur), shown(shownNext), Transform.AddBoth(back(term)), "x" to Fmt.t(back(Expr.Var(x))))
            cur = next
        }
        val coeffs = Algebra.coefficients(cur.lhs, x) ?: unsupported("form")
        if (coeffs.size > 2 || coeffs.any { it.variables().isNotEmpty() } || cur.rhs.variables().isNotEmpty()) unsupported("form")
        val a = coeffs.getOrElse(1) { Expr.ZERO }
        val c = X.s(cur.rhs)
        if (a == Expr.ZERO || X.sign(a) == 0) {
            val holds = Sets.holds(-X.sign(c), cur.op)
            val zeroForm = Relation(Expr.Mul(listOf(Expr.ZERO, Expr.Var(x))), cur.op, c)
            return End.Constant(holds, shown(zeroForm))
        }
        if (a != Expr.ONE) {
            val k = X.s(Simplifier.pow(a, Expr.MINUS_ONE))
            val negative = X.sign(a) < 0
            val op = if (negative) cur.op.reversedBySign() else cur.op
            val next = Relation(Expr.Var(x), op, X.s(Simplifier.mul(k, c)))
            val rule = if (negative && cur.op != RelOp.EQ) "$kind.divide_negative" else "$kind.divide"
            w.add(rule, shown(cur), shown(next), Transform.MultiplyBoth(k), "a" to Fmt.t(a))
            cur = next
        }
        return End.Isolated(shown(cur))
    }

    /** `ax + b op c` → `x op' value` without steps (used after splits that are checked pairwise). */
    fun direct(rel: Relation, v: String): Relation {
        val c = Algebra.coefficients(X.s(rel.difference), v) ?: unsupported("form")
        if (c.size != 2 || c.any { it.variables().isNotEmpty() }) unsupported("form")
        val a = c[1]
        val value = X.s(Simplifier.div(Simplifier.neg(c[0]), a))
        val op = if (X.sign(a) < 0) rel.op.reversedBySign() else rel.op
        return Relation(Expr.Var(v), op, value)
    }

    /**
     * Isolates [atom] in a relation where it occurs linearly (`3e^(2x) − 1 = 5` → `e^(2x) = 2`). Null when the
     * relation is not linear in the atom.
     */
    fun isolateAtom(rel: Relation, atom: Expr, v: String, w: Work, kind: String): End? {
        val lhs = X.replace(X.s(rel.lhs), atom, Expr.Var(ATOM))
        val rhs = X.replace(X.s(rel.rhs), atom, Expr.Var(ATOM))
        if (lhs.contains(v) || rhs.contains(v)) return null
        val l = Algebra.expand(lhs)
        val r = Algebra.expand(rhs)
        val cl = Algebra.coefficients(l, ATOM) ?: return null
        val cr = Algebra.coefficients(r, ATOM) ?: return null
        if (cl.size > 2 || cr.size > 2) return null
        val start = Relation(l, rel.op, r)
        val back = { e: Expr -> X.s(e.substitute(ATOM, atom)) }
        val shownStart = Relation(back(start.lhs), rel.op, back(start.rhs))
        if (shownStart.text() != rel.text()) w.add("$kind.reduce", rel, shownStart)
        return isolate(start, ATOM, w, kind, back)
    }
}
