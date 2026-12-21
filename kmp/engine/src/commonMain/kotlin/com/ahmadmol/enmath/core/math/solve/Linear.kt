package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.model.StudyStage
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

    /**
     * Solves a first-degree equation or inequality in [v]. With [conclude] the last row is `S = …`; without, an
     * equation `0x = c` still ends with its reason (مستحيلة / محققة أيًّا كان x) as a branch.
     */
    fun solve(rel: Relation, v: String, w: Work, conclude: Boolean = true): RealSet {
        val end = steps(rel, v, w)
        val set = setOf(end, rel.op)
        val kind = if (rel.op == RelOp.EQ) "linear" else "linear_inequality"
        if (end is End.Constant) {
            val rule = kind + if (end.holds) ".always" else ".impossible"
            val args = arrayOf("x" to v, "rel" to end.relation.text())
            if (conclude) {
                w.finish(rule, set, v, listOf(end.relation, rel), *args)
            } else {
                w.within(SetRole.BRANCH) { w.conclude(rule, end.relation, set, v, *args) }
            }
        } else if (conclude && kind == "linear_inequality" && w.stage == StudyStage.G9 && w.role == SetRole.SOLUTIONS) {
            bookConclusion(rel, (end as End.Isolated).relation, v, w)
        } else if (conclude) {
            w.finish("$kind.solution", set, v, listOf(rel))
        }
        return set
    }

    /**
     * Grade 9 (algebra book pp. 53–56): the answer is the solved inequality itself, not an interval; the last row
     * reads «فحلول المتراجحة … هي جميع قيم x الأكبر تمامًا من −3». The row rewrites the problem into `x op a`, so the
     * verifier checks that both have the same solutions; the [Solution] keeps the set (review round 3, M1).
     */
    private fun bookConclusion(rel: Relation, solved: Relation, v: String, w: Work) {
        val suffix = when (solved.op) {
            RelOp.GT -> "gt"
            RelOp.GE -> "ge"
            RelOp.LT -> "lt"
            RelOp.LE -> "le"
            else -> "ne"
        }
        w.add(
            "linear_inequality.solution_g9_$suffix",
            rel,
            solved,
            Transform.Rewrite,
            "rel" to rel.text(),
            "x" to v,
            "a" to Fmt.t(solved.rhs)
        )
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

    /** Factors of a raw product, nested products flattened. */
    private fun factorsOf(e: Expr): List<Expr> = if (e is Expr.Mul) e.factors.flatMap(::factorsOf) else listOf(e)

    /**
     * A raw term as (rational coefficient, rest) when its numeric part is plain numbers and number⁻¹: `−(x − 2)/6` →
     * (−1/6, x − 2). Null when the term has another shape.
     */
    private fun numericSplit(t: Expr): Pair<Rational, List<Expr>>? {
        var c = Rational.ONE
        val rest = ArrayList<Expr>()
        for (f in factorsOf(t)) {
            when {
                f is Expr.Num -> c *= f.value
                f is Expr.Pow && f.base is Expr.Num && (f.exp as? Expr.Num)?.value?.isInteger == true -> {
                    val k = (f.exp as Expr.Num).value.toIntOrNull() ?: return null
                    c *= (f.base as Expr.Num).value.pow(k)
                }
                f.variables().isEmpty() -> return null
                else -> rest += f
            }
        }
        return c to rest
    }

    private fun withCoefficient(c: Rational, rest: List<Expr>): Expr = when {
        rest.isEmpty() -> Expr.Num(c)
        rest.size == 1 && rest[0] is Expr.Add -> if (c.isOne) rest[0] else Expr.Mul(listOf(Expr.Num(c), rest[0]))
        else -> X.s(Expr.Mul(listOf(Expr.Num(c)) + rest))
    }

    /** k times a side, term by term, keeping the brackets of the textbook: `12 · (x − 2)/6` → `2(x − 2)`. */
    private fun timesSide(k: Rational, side: Expr): Expr {
        val terms = X.terms(side).map { t ->
            val split = numericSplit(t)
            if (split == null) Simplifier.mul(Expr.Num(k), X.s(t)) else withCoefficient(k * split.first, split.second)
        }
        return X.flat(if (terms.size == 1) terms[0] else Expr.Add(terms))
    }

    /** Removes the brackets of `c(…)` terms without collecting: `3(x + 1) − 2(x − 2)` → `3x + 3 − 2x + 4`. */
    private fun distribute(side: Expr): Expr? {
        var changed = false
        val out = ArrayList<Expr>()
        for (t in X.terms(side)) {
            val split = numericSplit(t)
            if (split != null && split.second.size == 1 && split.second[0] is Expr.Add) {
                val inner = X.terms(split.second[0]).map { X.s(Simplifier.mul(Expr.Num(split.first), it)) }
                if (inner.any { X.terms(Algebra.expand(it)).size > 1 }) return null
                out += inner
                changed = true
            } else {
                out += t
            }
        }
        if (!changed) return null
        return if (out.size == 1) out[0] else Expr.Add(out)
    }

    private fun hasBrackets(e: Expr): Boolean = X.terms(e).any { t -> numericSplit(t)?.second?.any { it is Expr.Add } ?: (t is Expr.Mul) }

    /** The steps up to `x op value`, in [v] itself. */
    fun steps(rel: Relation, v: String, w: Work): End {
        var cur = rel
        val isEq = rel.op == RelOp.EQ
        val kind = if (isEq) "linear" else "linear_inequality"
        // 1. Clear denominators.
        if (hasFractions(rel.lhs) || hasFractions(rel.rhs)) {
            val l = lcd(rel, v)
            if (l > BigInteger.ONE) {
                val k = Rational.of(l)
                val next = Relation(timesSide(k, cur.lhs), cur.op, timesSide(k, cur.rhs))
                w.add("$kind.lcd", cur, next, Transform.MultiplyBoth(Expr.Num(k)), "k" to Fmt.t(k))
                cur = next
            }
        }
        // 2. Remove the brackets, then collect like terms in each side.
        val dl = distribute(cur.lhs)
        val dr = distribute(cur.rhs)
        if (dl != null || dr != null) {
            val next = Relation(dl ?: cur.lhs, cur.op, dr ?: cur.rhs)
            if (next.text() != cur.text()) {
                w.add("$kind.expand", cur, next)
                cur = next
            }
        }
        val expanded = Relation(Algebra.expand(cur.lhs), cur.op, Algebra.expand(cur.rhs))
        if (expanded.text() != cur.text()) {
            w.add(if (hasBrackets(cur.lhs) || hasBrackets(cur.rhs)) "$kind.expand" else "$kind.reduce", cur, expanded)
        }
        cur = expanded
        return isolate(cur, v, w, kind) { it }
    }

    /**
     * Moves the terms (one row with every moved term, its sign changed), collects, and divides, on a relation whose
     * sides are expanded polynomials of degree ≤ 1 in [x] after the terms cancel. [back] turns the working variable
     * into what is displayed (an atom).
     */
    private fun isolate(start: Relation, x: String, w: Work, kind: String, back: (Expr) -> Expr): End {
        var cur = start
        val shown = { r: Relation -> Relation(back(r.lhs), r.op, back(r.rhs)) }
        // The unknown is already gone (`4 = 4`, `1 = 0`): nothing to move, the relation itself is the conclusion.
        if (cur.lhs.variables().isEmpty() && cur.rhs.variables().isEmpty()) {
            val holds = Sets.holds(X.sign(X.s(Simplifier.sub(cur.lhs, cur.rhs))), cur.op)
            return End.Constant(holds, shown(cur))
        }
        val cl = Algebra.coefficients(cur.lhs, x) ?: unsupported("form")
        val cr = Algebra.coefficients(cur.rhs, x) ?: unsupported("form")
        val b1 = cl[0]
        val b2 = cr[0]
        val term = X.s(Simplifier.add(Simplifier.neg(Simplifier.sub(cur.rhs, b2)), Simplifier.neg(b1)))
        if (term != Expr.ZERO) {
            val next = Relation(X.s(Simplifier.add(cur.lhs, term)), cur.op, X.s(Simplifier.add(cur.rhs, term)))
            val lhs = if (next.lhs == Expr.ZERO) Expr.Mul(listOf(Expr.ZERO, Expr.Var(x))) else next.lhs
            val reduced = shown(Relation(lhs, next.op, next.rhs))
            // The transposition as the student writes it: x-terms on the left, numbers on the right, signs changed.
            val lt = X.terms(cur.lhs).filter { it != Expr.ZERO }
            val rt = X.terms(cur.rhs).filter { it != Expr.ZERO }
            val left = lt.filter { it.contains(x) } + rt.filter { it.contains(x) }.map { X.s(Simplifier.neg(it)) }
            val right = rt.filter { !it.contains(x) } + lt.filter { !it.contains(x) }.map { X.s(Simplifier.neg(it)) }
            val moved = Relation(
                when (left.size) {
                    0 -> Expr.Mul(listOf(Expr.ZERO, Expr.Var(x)))
                    1 -> left[0]
                    else -> Expr.Add(left)
                },
                cur.op,
                when (right.size) {
                    0 -> Expr.ZERO
                    1 -> right[0]
                    else -> Expr.Add(right)
                }
            )
            val xArg = "x" to Fmt.t(back(Expr.Var(x)))
            if ((left.size > 1 || right.size > 1) && shown(moved).text() != reduced.text()) {
                w.add("$kind.collect", shown(cur), shown(moved), Transform.AddBoth(back(term)), xArg)
                w.add("$kind.reduce", shown(moved), reduced)
            } else {
                w.add("$kind.collect", shown(cur), reduced, Transform.AddBoth(back(term)), xArg)
            }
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
            val rule = when {
                cur.op == RelOp.EQ -> "$kind.divide"
                negative -> "$kind.divide_negative"
                else -> "$kind.divide"
            }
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
