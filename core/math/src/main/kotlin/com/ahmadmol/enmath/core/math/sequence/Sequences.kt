package com.ahmadmol.enmath.core.math.sequence

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.calculus.BookForm
import com.ahmadmol.enmath.core.math.calculus.CalcText
import com.ahmadmol.enmath.core.math.calculus.CalcText.msg
import com.ahmadmol.enmath.core.math.calculus.CalcUnsupported
import com.ahmadmol.enmath.core.math.calculus.CalculusCheckers
import com.ahmadmol.enmath.core.math.calculus.Limit
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.calculus.Shown
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier

/** Arithmetic (حسابية), geometric (هندسية) or neither, with the general term (الحد العام) uₙ as a function of n. */
sealed interface SequenceKind {
    data class Arithmetic(val firstIndex: Int, val first: Expr, val difference: Expr, val generalTerm: Expr) : SequenceKind
    data class Geometric(val firstIndex: Int, val first: Expr, val ratio: Expr, val generalTerm: Expr) : SequenceKind
    data object Neither : SequenceKind
}

/** Strict monotonicity of a sequence from its first index on. */
enum class Monotonicity { INCREASING, DECREASING, CONSTANT }

/**
 * Sequences (المتتاليات) of the Baccalaureate: terms of explicit uₙ and of recursive uₙ₊₁ = f(uₙ); arithmetic and
 * geometric sequences (recognised from uₙ or from terms; general term; common difference or ratio; sum of
 * consecutive terms); limits (qⁿ, and explicit sequences through the limit of the function of n); monotonicity
 * by the sign of uₙ₊₁ − uₙ or by comparing uₙ₊₁/uₙ with 1 for positive terms. The index variable is [N].
 * Every step is verified: rewrites for equivalence on the natural numbers, sums by explicit summation, signs at
 * n = n₀ … n₀ + 400 and at large n.
 */
object Sequences {
    const val N = "n"
    private const val MAX_TERMS = 60
    private val NATURAL = mapOf(N to VarRange(0.0, 40.0, integer = true))

    /** uₖ of the explicit sequence uₙ. */
    fun term(u: Expr, k: Int, n: String = N): Outcome<Expr> = run(n) { steps ->
        val raw = u.substitute(n, Expr.num(k))
        val value = exact(raw)
        steps += CalcText.step("sequence.term", raw, value, msg("sequence.term_sub", "k" to k, "ks" to sub(k), "value" to value))
        value
    }

    /**
     * The terms u_first … u_upTo of uₙ₊₁ = next, where [next] is written with [previous] for uₙ (and may use n).
     */
    fun recursive(next: Expr, previous: String, first: Expr, firstIndex: Int, upTo: Int, n: String = N): Outcome<List<Expr>> =
        run(n) { steps ->
            if (upTo < firstIndex || upTo - firstIndex > MAX_TERMS) throw CalcUnsupported("sequence_too_many")
            val terms = arrayListOf(exact(first))
            for (i in firstIndex until upTo) {
                val raw = next.substitute(previous, terms.last()).substitute(n, Expr.num(i))
                val value = exact(raw)
                if (value.size() > 60) throw CalcUnsupported("sequence_too_large")
                steps +=
                    CalcText.step("sequence.recursive", raw, value, msg("sequence.recursive_sub", "ks" to sub(i + 1), "value" to value))
                terms += value
            }
            terms
        }

    /** Arithmetic or geometric test on the explicit uₙ: uₙ₊₁ − uₙ constant, or uₙ₊₁/uₙ constant. */
    fun kindOf(u: Expr, n: String = N, firstIndex: Int = 0): Outcome<SequenceKind> = run(n) { steps -> classify(u, n, firstIndex, steps) }

    /** Recognises an arithmetic or a geometric sequence from consecutive terms u_firstIndex, u_firstIndex+1, … */
    fun fromTerms(terms: List<Expr>, firstIndex: Int = 0, n: String = N): Outcome<SequenceKind> = run(n) { steps ->
        if (terms.size < 3) throw CalcUnsupported("sequence_few_terms")
        val t = terms.map { exact(it) }
        val diffs = t.zipWithNext().mapIndexed { i, (p, q) ->
            val raw = Shown.sub(q, p)
            val d = exact(raw)
            steps +=
                CalcText.step(
                    "sequence.difference",
                    raw,
                    d,
                    msg(
                        "sequence.difference_sub",
                        "ks" to sub(firstIndex + i),
                        "k1s" to sub(firstIndex + i + 1),
                        "value" to d
                    )
                )
            d
        }
        val p = Expr.num(firstIndex)
        val nn = Expr.Var(n)
        val kind: SequenceKind = if (diffs.all { it == diffs[0] }) {
            val raw = Shown.add(t[0], Shown.mul(Shown.sub(nn, p), diffs[0]))
            val general = Simplifier.simplify(raw)
            steps += CalcText.step("sequence.arithmetic", raw, general, msg("sequence.arithmetic", "r" to diffs[0], "u" to general))
            SequenceKind.Arithmetic(firstIndex, t[0], diffs[0], general)
        } else if (t.none { it == Expr.ZERO }) {
            val ratios = t.zipWithNext().mapIndexed { i, (a, b) ->
                val raw = Shown.div(b, a)
                val q = exact(raw)
                steps +=
                    CalcText.step(
                        "sequence.ratio",
                        raw,
                        q,
                        msg(
                            "sequence.ratio_sub",
                            "ks" to sub(firstIndex + i),
                            "k1s" to sub(firstIndex + i + 1),
                            "value" to q
                        )
                    )
                q
            }
            if (ratios.all { it == ratios[0] }) {
                val raw = Shown.mul(t[0], Expr.Pow(ratios[0], Shown.sub(nn, p)))
                val general = Simplifier.simplify(raw)
                steps += CalcText.step("sequence.geometric", raw, general, msg("sequence.geometric", "q" to ratios[0], "u" to general))
                SequenceKind.Geometric(firstIndex, t[0], ratios[0], general)
            } else {
                SequenceKind.Neither
            }
        } else {
            SequenceKind.Neither
        }
        val general = when (kind) {
            is SequenceKind.Arithmetic -> kind.generalTerm
            is SequenceKind.Geometric -> kind.generalTerm
            SequenceKind.Neither -> null
        }
        if (general != null) {
            t.forEachIndexed { i, ti ->
                val raw = general.substitute(n, Expr.num(firstIndex + i))
                steps +=
                    CalcText.step(
                        "sequence.check_term",
                        raw,
                        ti,
                        msg("sequence.check_term_sub", "ks" to sub(firstIndex + i), "value" to ti)
                    )
            }
        }
        kind
    }

    /** S = u_from + … + u_to ([to] may contain n, e.g. n or n − 1). */
    fun sum(u: Expr, from: Int, to: Expr, n: String = N): Outcome<Expr> = run(n) { steps ->
        val kind = classify(u, n, from, steps)
        val count = Simplifier.simplify(Shown.add(Shown.sub(to, Expr.num(from)), Expr.ONE))
        val first = exact(u.substitute(n, Expr.num(from)))
        val value: Expr = when (kind) {
            is SequenceKind.Arithmetic -> {
                val last = Simplifier.simplify(u.substitute(n, to))
                val raw = Shown.div(Shown.mul(count, Shown.add(first, last)), Expr.TWO)
                val s = factored(Simplifier.simplify(raw), n)
                steps +=
                    CalcText.step(
                        "sequence.sum_arithmetic",
                        raw,
                        s,
                        msg(
                            "sequence.sum_arithmetic",
                            "count" to count,
                            "first" to first,
                            "last" to last,
                            "value" to s
                        )
                    )
                s
            }
            is SequenceKind.Geometric -> {
                if (kind.ratio == Expr.ONE) {
                    Simplifier.mul(count, first)
                } else {
                    val raw = Shown.mul(first, Shown.div(Shown.sub(Expr.ONE, Expr.Pow(kind.ratio, count)), Shown.sub(Expr.ONE, kind.ratio)))
                    val s = Simplifier.simplify(raw)
                    steps +=
                        CalcText.step(
                            "sequence.sum_geometric",
                            raw,
                            s,
                            msg(
                                "sequence.sum_geometric",
                                "count" to count,
                                "first" to first,
                                "q" to kind.ratio,
                                "value" to s
                            )
                        )
                    s
                }
            }
            SequenceKind.Neither -> {
                val last = (Simplifier.simplify(to) as? Expr.Num)?.value?.toIntOrNull() ?: throw CalcUnsupported("sequence_sum")
                if (last < from || last - from > 200) throw CalcUnsupported("sequence_sum")
                val raw = Shown.add((from..last).map { u.substitute(n, Expr.num(it)) })
                val s = exact(raw)
                steps += CalcText.step("sequence.sum_terms", raw, s, msg("sequence.sum_terms", "value" to s))
                s
            }
        }
        steps += CalcText.step(
            "sequence.sum",
            u,
            value,
            msg("sequence.sum_sub", "froms" to sub(from), "tos" to sub(to), "value" to value),
            Transform.Recompute("seqsum;$n;$from;${ExprPrinter.ascii(to)}")
        )
        value
    }

    /** lim uₙ as n → +∞. */
    fun limit(u: Expr, n: String = N): Outcome<LimitValue> {
        CalculusCheckers.ensure()
        if (u.variables().any { it != n }) return CalcText.unsupported("other_variables")
        return Limit.ofSequence(u, n)
    }

    /** Monotonicity from [from] on: sign of uₙ₊₁ − uₙ, or uₙ₊₁/uₙ compared with 1 when the terms are positive. */
    fun monotonicity(u: Expr, from: Int = 0, n: String = N): Outcome<Monotonicity> = run(n) { steps ->
        val nn = Expr.Var(n)
        val next = u.substitute(n, Shown.add(nn, Expr.ONE))
        val rawDiff = Shown.sub(next, u)
        val diff = BookForm.combine(Simplifier.simplify(rawDiff), n)
        val dSign = SignTest.forAll(diff, n, from)
        if (dSign != null) {
            steps += CalcText.step("sequence.difference_n", rawDiff, diff, msg("sequence.difference_n", "d" to diff))
            steps += signStep(diff, Expr.ZERO, dSign, n, from, "sequence.sign_difference")
            return@run monotone(dSign)
        }
        // Ratio for positive terms.
        val uSign = SignTest.forAll(Simplifier.simplify(u), n, from) ?: throw CalcUnsupported("sequence_monotonicity")
        if (uSign <= 0) throw CalcUnsupported("sequence_monotonicity")
        val rawRatio = Shown.div(next, u)
        val ratio = BookForm.combine(Simplifier.simplify(rawRatio), n)
        val rSign =
            SignTest.forAll(Simplifier.simplify(Simplifier.sub(ratio, Expr.ONE)), n, from) ?: throw CalcUnsupported("sequence_monotonicity")
        steps += signStep(Simplifier.simplify(u), Expr.ZERO, 1, n, from, "sequence.positive")
        steps += CalcText.step("sequence.ratio_n", rawRatio, ratio, msg("sequence.ratio_n", "r" to ratio))
        steps += signStep(ratio, Expr.ONE, rSign, n, from, "sequence.sign_ratio")
        monotone(rSign)
    }

    private fun monotone(sign: Int) = when {
        sign > 0 -> Monotonicity.INCREASING
        sign < 0 -> Monotonicity.DECREASING
        else -> Monotonicity.CONSTANT
    }

    private fun signStep(lhs: Expr, rhs: Expr, sign: Int, n: String, from: Int, rule: String): Step {
        val op = when {
            sign > 0 -> RelOp.GT
            sign < 0 -> RelOp.LT
            else -> RelOp.EQ
        }
        val key = if (rule == "sequence.positive") {
            rule
        } else {
            rule + when {
                sign > 0 -> "_positive"
                sign < 0 -> "_negative"
                else -> "_zero"
            }
        }
        return Step(
            rule,
            Statement.Expression(lhs),
            Statement.Relation(lhs, op, rhs),
            msg(key, "e" to lhs, "from" to from),
            Transform.Recompute("sign;$n;$from")
        )
    }

    /** An index as a subscript, `u₀`, `uₙ₊₁` (review round 2, mn-05); `u_(…)` when a character has no subscript form. */
    private fun sub(index: Any): String {
        val text = if (index is Expr) ExprPrinter.unicode(index) else index.toString()
        val map = mapOf(
            '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄', '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈',
            '9' to '₉',
            'n' to 'ₙ', '+' to '₊', '−' to '₋', '-' to '₋', ' ' to null
        )
        if (text.any { it !in map }) return "_($text)"
        return text.mapNotNull { map[it] }.joinToString("")
    }

    private fun classify(u: Expr, n: String, from: Int, steps: MutableList<Step>): SequenceKind {
        val nn = Expr.Var(n)
        val next = u.substitute(n, Shown.add(nn, Expr.ONE))
        val rawDiff = Shown.sub(next, u)
        val d = Simplifier.simplify(rawDiff)
        val first = exact(u.substitute(n, Expr.num(from)))
        if (!d.contains(n)) {
            steps += CalcText.step("sequence.difference_n", rawDiff, d, msg("sequence.arithmetic_n", "r" to d))
            return SequenceKind.Arithmetic(from, first, d, Simplifier.simplify(u))
        }
        // Neither: say why (the difference, then the ratio, depends on n), as the book does for n².
        steps += CalcText.step("sequence.difference_n", rawDiff, d, msg("sequence.not_arithmetic_n", "d" to d))
        if (first != Expr.ZERO) {
            val rawRatio = Shown.div(next, u)
            val q = Simplifier.simplify(rawRatio)
            if (!q.contains(n) && q != Expr.ZERO) {
                steps.removeAt(steps.size - 1)
                steps += CalcText.step("sequence.ratio_n", rawRatio, q, msg("sequence.geometric_n", "q" to q))
                return SequenceKind.Geometric(from, first, q, Simplifier.simplify(u))
            }
            steps += CalcText.step("sequence.ratio_n", rawRatio, q, msg("sequence.not_geometric_n", "q" to q))
        }
        return SequenceKind.Neither
    }

    /** A polynomial in n that splits over ℚ as c·Π(qn − p)^m (n(n + 1)/2, (n + 1)², −n(n − 6)); otherwise as it is. */
    private fun factored(e: Expr, n: String): Expr {
        val p = UPoly.from(e, n) ?: return e
        if (p.degree < 2) return e
        val f = p.factor()
        if (f.rest.degree > 0) return e
        var c = f.constant
        val factors = ArrayList<Expr>()
        for ((r, m) in f.linear) {
            val q = Rational.of(r.den)
            c /= q.pow(m)
            val lin = Simplifier.simplify(Shown.sub(Shown.mul(Expr.Num(q), Expr.Var(n)), Expr.Num(r * q)))
            factors += if (m == 1) lin else Expr.Pow(lin, Expr.num(m))
        }
        val body = Shown.mul(factors.sortedBy { if (it is Expr.Var) 0 else 1 })
        return when {
            c == Rational.ONE -> body
            c == Rational.MINUS_ONE -> Shown.neg(body)
            c.isInteger -> Shown.mul(Expr.Num(c), body)
            else -> Shown.div(Shown.mul(Expr.Num(Rational.of(c.num)), body), Expr.Num(Rational.of(c.den)))
        }
    }

    private fun exact(e: Expr): Expr {
        val s = Simplifier.simplify(e)
        if (s.variables().isEmpty()) Evaluator.evalOrNull(s) ?: throw CalcUnsupported("sequence_undefined")
        return s
    }

    private inline fun <T> run(n: String, block: (MutableList<Step>) -> T): Outcome<T> {
        CalculusCheckers.ensure()
        val steps = ArrayList<Step>()
        return try {
            val value = block(steps)
            StepVerifier.guard(Outcome.Solved(value, steps, "sequence"), mapOf(n to NATURAL.getValue(N)))
        } catch (u: CalcUnsupported) {
            CalcText.unsupported(u.key, u.detail)
        } catch (e: ArithmeticException) {
            CalcText.unsupported("sequence_undefined", e.message ?: "")
        }
    }
}

/** Sign of an expression in n for every integer n ≥ n₀, read from its factors; null when not decided. */
internal object SignTest {
    fun forAll(e: Expr, n: String, from: Int): Int? {
        if (!e.contains(n)) return Evaluator.evalOrNull(e)?.signum()
        val factors = if (e is Expr.Mul) e.factors else listOf(e)
        var sign = 1
        for (f in factors) {
            val s = factorSign(f, n, from) ?: return null
            if (s == 0) return 0
            sign *= s
        }
        return sign
    }

    private fun factorSign(f: Expr, n: String, from: Int): Int? {
        if (!f.contains(n)) return Evaluator.evalOrNull(f)?.signum()
        if (f is Expr.Pow) {
            val k = (f.exp as? Expr.Num)?.value
            if (f.base == Expr.E) return 1
            if (!f.base.contains(n)) {
                val b = Evaluator.evalOrNull(f.base) ?: return null
                return if (b.signum() > 0) 1 else null
            }
            if (k != null) {
                val s = factorSign(f.base, n, from) ?: return null
                return if (k.isInteger && k.num.testBit(0)) {
                    s
                } else if (s > 0 || k.isInteger) {
                    (if (s == 0) 0 else 1)
                } else {
                    null
                }
            }
            return null
        }
        val p = UPoly.from(f, n) ?: return null
        return polySign(p, from)
    }

    /** +1 (−1) when P(n₀ + t) has all coefficients ≥ 0 (≤ 0) and a non-zero constant term. */
    fun polySign(p: UPoly, from: Int): Int? {
        val shift = UPoly.of(listOf(Rational.of(from), Rational.ONE))
        var q = UPoly.ZERO
        for (i in p.c.indices.reversed()) q = q * shift + UPoly.constant(p[i])
        if (q.isZero) return 0
        val c = q.c
        return when {
            c.all { it.signum >= 0 } && c[0].signum > 0 -> 1
            c.all { it.signum <= 0 } && c[0].signum < 0 -> -1
            else -> null
        }
    }
}
