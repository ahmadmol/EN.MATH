package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.ast.RelOp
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
 * The Grade 9 book's methods on the equation as it is written, tried before expanding (review round 3, M2):
 * - `(A)² = k` (p. 49): `A = −√k` or `A = √k` when k > 0, no solution when k < 0;
 * - `P² − Q² = 0`, including `k − A² = 0` and `A² − k = 0` (p. 50, `9 − (2x − 1)² = 0`): the identity
 *   `a² − b² = (a − b)(a + b)`, then خاصة الجداء الصفري;
 * - a visible common bracket, `x(x − 2) + 3(x − 2) = 0`: take it out, then the zero-product property.
 * Null when none applies (nothing is added to the working then).
 */
internal object BookForms {
    fun solve(rel: Relation, v: String, w: Work, top: Boolean): RealSet? {
        if (rel.op != RelOp.EQ) return null
        return squareEqualsNumber(rel, v, w, top) ?: differenceOfSquares(rel, v, w, top) ?: commonFactor(rel, v, w, top)
    }

    private fun squareBase(e: Expr): Expr? = (e as? Expr.Pow)?.takeIf { it.exp == Expr.TWO }?.base

    private fun linear(e: Expr, v: String): UPoly? = X.poly(e, v)?.takeIf { it.degree == 1 }

    private fun sum(terms: List<Expr>): Expr = when (terms.size) {
        0 -> Expr.ZERO
        1 -> terms[0]
        else -> Expr.Add(terms)
    }

    // ---- (A)² = k ----

    private fun squareEqualsNumber(rel: Relation, v: String, w: Work, top: Boolean): RealSet? {
        val (square, other) = when {
            squareBase(rel.lhs) != null && !rel.rhs.contains(v) -> rel.lhs to rel.rhs
            squareBase(rel.rhs) != null && !rel.lhs.contains(v) -> rel.rhs to rel.lhs
            else -> return null
        }
        val a = squareBase(square)!!
        val la = linear(a, v) ?: return null
        val k = (X.s(other) as? Expr.Num)?.value ?: return null
        if (k.isZero) return null
        if (k.signum < 0) {
            Polynomial.end(w, top, "quadratic.square_negative", RealSet.Empty, v, rel, "k" to Fmt.t(k))
            return RealSet.Empty
        }
        val x = Expr.Var(v)
        val r = Roots.sqrt(k)
        val negR = X.s(Simplifier.neg(r))
        val alts = Statement.AnyOf(listOf(Relation(a, RelOp.EQ, negR), Relation(a, RelOp.EQ, r)))
        val args = arrayOf("k" to Fmt.t(k), "r" to Fmt.t(r), "x" to v, "a" to Fmt.t(a))
        if (a == x) {
            w.add("quadratic.square_root", rel, alts, Transform.ZeroProduct, *args)
            return X.finite(listOf(negR, r))
        }
        w.add("quadratic.square_root_base", rel, alts, Transform.ZeroProduct, *args)
        val roots = listOf(negR, r).map { X.s(Simplifier.div(Simplifier.sub(it, Expr.Num(la[0])), Expr.Num(la[1]))) }
        w.add("poly.solve_each", alts, Statement.AnyOf(roots.map { Relation(x, RelOp.EQ, it) }), Transform.Rewrite)
        return X.finite(roots)
    }

    // ---- P² − Q² = 0 ----

    /**
     * A raw term as ±B² (B with a rational coefficient): `9` → (+, 3), `−4x²` → (−, 2x), `−(2x − 1)²` → (−, 2x − 1).
     */
    private fun signedSquare(t: Expr): Pair<Int, Expr>? {
        var c = Rational.ONE
        val rest = ArrayList<Expr>()
        fun take(f: Expr) {
            when (f) {
                is Expr.Mul -> f.factors.forEach(::take)
                is Expr.Num -> c *= f.value
                else -> rest += f
            }
        }
        take(t)
        if (c.isZero || rest.size > 1) return null
        val (k, m) = Roots.sqrtParts(c.abs())
        if (m != BigInteger.ONE) return null
        val base = when {
            rest.isEmpty() -> Expr.Num(k)
            else -> {
                val b = squareBase(rest[0]) ?: return null
                if (k.isOne) b else Expr.Mul(listOf(Expr.Num(k), b))
            }
        }
        return c.signum to base
    }

    /**
     * The sum of [terms] with like terms collected, in the order the degrees first appear: `3 − 2x + 1` → `4 − 2x`
     * (as the book writes it). Null when a term is not a polynomial in [v].
     */
    private fun collect(terms: List<Expr>, v: String): Expr? {
        val total = X.poly(sum(terms), v) ?: return null
        val order = ArrayList<Int>()
        for (t in terms) {
            val d = X.poly(t, v)?.degree ?: return null
            if (d >= 0 && d !in order) order += d
        }
        val x = Expr.Var(v)
        val parts = order.mapNotNull { d ->
            val c = total.c.getOrNull(d) ?: return@mapNotNull null
            if (c.isZero) null else X.s(Simplifier.mul(Expr.Num(c), Simplifier.pow(x, Expr.num(d))))
        }
        return sum(parts)
    }

    private fun differenceOfSquares(rel: Relation, v: String, w: Work, top: Boolean): RealSet? {
        if (X.s(rel.rhs) != Expr.ZERO) return null
        val terms = X.terms(rel.lhs)
        if (terms.size != 2) return null
        val squares = terms.map { signedSquare(it) ?: return null }
        val p = squares.firstOrNull { it.first > 0 }?.second ?: return null
        val q = squares.firstOrNull { it.first < 0 }?.second ?: return null
        // A bracket must be squared: x² − 9 keeps the identity on the expanded form, as before.
        if (p !is Expr.Add && q !is Expr.Add) return null
        if ((X.poly(p, v)?.degree ?: return null) > 1 || (X.poly(q, v)?.degree ?: return null) > 1) return null
        val pTerms = X.terms(p).map(X::s)
        val qTerms = X.terms(q).map(X::s)
        val minus = collect(pTerms + qTerms.map { X.s(Simplifier.neg(it)) }, v) ?: return null
        val plus = collect(pTerms + qTerms, v) ?: return null
        if (!minus.contains(v) || !plus.contains(v)) return null

        var cur = rel
        // `4x²` is written `(2x)²`; a number keeps its form (a = 3 is named in the next row).
        val written = Relation(
            Expr.Add(
                terms.mapIndexed { i, t ->
                    val (sign, b) = squares[i]
                    when {
                        b is Expr.Num -> t
                        sign > 0 -> Expr.Pow(b, Expr.TWO)
                        else -> Expr.Mul(listOf(Expr.MINUS_ONE, Expr.Pow(b, Expr.TWO)))
                    }
                }
            ),
            RelOp.EQ,
            Expr.ZERO
        )
        if (written.text() != cur.text()) {
            w.add("poly.write_squares", cur, written, Transform.Rewrite, "f" to Fmt.t(written.lhs))
            cur = written
        }
        // (a − b)(a + b) as the book writes it first, a then b in the given order, b keeping its brackets:
        // [3 − (2x − 1)][3 + (2x − 1)], then (4 − 2x)(2 + 2x) (p. 50). These rows and the factors after them are
        // printed as written, not reordered by degree.
        val minusOpen = sum(
            pTerms + if (q is Expr.Add) listOf(Expr.Mul(listOf(Expr.MINUS_ONE, q))) else qTerms.map { X.s(Simplifier.neg(it)) }
        )
        val plusOpen = sum(pTerms + if (q is Expr.Add) listOf(q) else qTerms)
        val open = Relation(Expr.Mul(listOf(minusOpen, plusOpen)), RelOp.EQ, Expr.ZERO, asWritten = true)
        w.add(
            "poly.factor_difference_squares_ab",
            cur,
            open,
            Transform.Rewrite,
            "a" to Fmt.t(p),
            "b" to Fmt.t(q),
            "f" to Fmt.written(open.lhs)
        )
        cur = open
        val form = Relation(Expr.Mul(listOf(minus, plus)), RelOp.EQ, Expr.ZERO, asWritten = true)
        if (form.text() != cur.text()) {
            w.add("poly.reduce_factors", cur, form, Transform.Rewrite, "f" to Fmt.written(form.lhs))
            cur = form
        }
        return Polynomial.zeroProduct(cur, listOf(minus to 1, plus to 1), v, w, top, asWritten = true)
    }

    // ---- a common bracket ----

    private class Term(val c: Rational, val factors: List<Pair<Expr, Int>>)

    private fun split(t: Expr): Term? {
        var c = Rational.ONE
        val out = ArrayList<Pair<Expr, Int>>()
        var ok = true
        fun take(f: Expr) {
            when {
                f is Expr.Mul -> f.factors.forEach(::take)
                f is Expr.Num -> c *= f.value
                f is Expr.Pow && f.exp is Expr.Num -> {
                    val n = (f.exp as Expr.Num).value.toIntOrNull()
                    if (n != null && n > 0) out += f.base to n else ok = false
                }
                else -> out += f to 1
            }
        }
        take(t)
        return if (ok) Term(c, out) else null
    }

    private fun commonFactor(rel: Relation, v: String, w: Work, top: Boolean): RealSet? {
        if (X.s(rel.rhs) != Expr.ZERO) return null
        val raw = X.terms(rel.lhs)
        if (raw.size < 2) return null
        val terms = raw.map { split(it) ?: return null }
        // A bracket that contains the unknown and appears in every term.
        val f = terms[0].factors.map { it.first }.firstOrNull { b ->
            b is Expr.Add && b.contains(v) && terms.all { t -> t.factors.any { X.s(it.first) == X.s(b) } }
        } ?: return null
        val key = X.s(f)
        val m = terms.minOf { t -> t.factors.filter { X.s(it.first) == key }.sumOf { it.second } }
        val cofactors = terms.map { t ->
            var left = m
            val rest = ArrayList<Pair<Expr, Int>>()
            for ((b, e) in t.factors) {
                if (left > 0 && X.s(b) == key) {
                    val used = minOf(left, e)
                    left -= used
                    if (e > used) rest += b to (e - used)
                } else {
                    rest += b to e
                }
            }
            X.product(t.c, rest)
        }
        val cofactor = collect(cofactors, v) ?: return null
        if (!cofactor.contains(v)) return null
        val form = Relation(Expr.Mul(listOf(X.product(Rational.ONE, listOf(f to m)), cofactor)), RelOp.EQ, Expr.ZERO)
        w.add("poly.factor_common", rel, form, Transform.Rewrite, "f" to Fmt.t(form.lhs))
        return Polynomial.zeroProduct(form, listOf(f to m, cofactor to 1), v, w, top)
    }
}
