package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.expr.Raw
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.render.isDenominator
import com.ahmadmol.enmath.core.math.render.splitSign
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigInteger

/**
 * Rational expressions in one variable: excluded values first (a verified conclusion of «denominator = 0»), then
 * the product and quotient rules, the common denominator of a sum, factoring of numerators and denominators, and
 * cancelling of common factors.
 */
internal object RationalSteps {
    /** A fraction as lists of factors. */
    private data class Frac(val num: List<Expr>, val den: List<Expr>, val negative: Boolean = false) {
        fun toExpr(): Expr {
            val top = num.filterNot { it == Expr.ONE }
            val body: Expr = if (den.isEmpty()) {
                Factoring.productOf(top.ifEmpty { listOf(Expr.ONE) })
            } else {
                val d = if (den.size == 1) den[0] else Mul(den)
                Mul(top.ifEmpty { listOf(Expr.ONE) } + Pow(d, Expr.MINUS_ONE))
            }
            return if (negative) negate(body) else body
        }

        companion object {
            fun of(t: Expr): Frac {
                val (neg, body) = splitSign(t)
                val num = ArrayList<Expr>()
                val den = ArrayList<Expr>()
                for (f in factorsOf(body)) {
                    if (f is Pow && (f.exp as? Num)?.value?.let { it.signum < 0 && it.isInteger } == true) {
                        val k = -(f.exp as Num).value
                        val bases = factorsOf(f.base)
                        for (b in bases) den += if (k.isOne) b else Pow(b, Num(k))
                    } else {
                        num += f
                    }
                }
                return Frac(num, den, neg)
            }
        }
    }

    fun simplify(input: Expr, v: String, log: StepLog): Expr {
        excludedValues(input, v, log)
        var e = reciprocals(input, log)
        e = if (e is Add) combineSum(e, v, log) else multiplyOut(e, log)
        return single(Frac.of(e), log)
    }

    // ---- excluded values: every denominator ≠ 0

    private fun denominators(e: Expr, out: MutableList<Expr>) {
        when (e) {
            is Pow -> {
                val ex = (e.exp as? Num)?.value
                if (ex != null && ex.signum < 0 && e.base.variables().isNotEmpty()) {
                    out += factorsOf(e.base).filterNot { isDenominator(it) }.ifEmpty { listOf(e.base) }
                }
                denominators(e.base, out)
            }
            is Add -> e.terms.forEach { denominators(it, out) }
            is Mul -> e.factors.forEach { denominators(it, out) }
            else -> Unit
        }
    }

    fun excludedValues(input: Expr, v: String, log: StepLog): List<Expr> {
        val dens = ArrayList<Expr>()
        denominators(input, dens)
        // x⁸ ≠ 0 is x ≠ 0: each base once, without its power.
        val polys = dens.map { d ->
            val k = ((d as? Pow)?.exp as? Num)?.value
            if (d is Pow && k != null && k.isInteger && k.signum > 0) d.base else d
        }.filter { it.variables().isNotEmpty() }.distinctBy { Simplifier.simplify(it) }
        if (polys.isEmpty()) return emptyList()
        val product = if (polys.size == 1) polys[0] else Mul(polys)
        val poly = UPoly.from(Simplifier.simplify(product), v) ?: throw OutOfScopeException("algebra.unsupported.not_polynomial")
        val roots = realRoots(poly)
        val set = if (roots.isEmpty()) RealSet.Empty else RealSet.Finite(roots)
        val message = if (roots.isEmpty()) {
            Message("algebra.rational.no_excluded")
        } else {
            Message("algebra.rational.excluded", mapOf("values" to roots.joinToString(", ") { "$v ≠ " + text(it) }))
        }
        log.side(
            Step(
                "algebra.rational.excluded",
                Statement.Relation(product, RelOp.EQ, Expr.ZERO),
                Statement.Solutions(v, set),
                message,
                Transform.Conclude
            )
        )
        return roots
    }

    private fun realRoots(p: UPoly): List<Expr> {
        val f = p.factor()
        val roots = ArrayList<Expr>()
        f.linear.forEach { (r, _) -> roots += Num(r) }
        val rest = f.rest
        when {
            rest.degree <= 0 -> Unit
            rest.degree == 2 -> {
                val a = rest[2]
                val b = rest[1]
                val c = rest[0]
                val disc = b * b - Rational.of(4) * a * c
                if (disc.signum > 0) {
                    for (s in listOf(-1, 1)) {
                        val root = Raw.div(
                            Raw.add(Num(-b), Raw.mul(Num(Rational.of(s.toLong())), Raw.sqrt(Num(disc)))),
                            Num(
                                Rational.TWO * a
                            )
                        )
                        roots += Simplifier.simplify(root)
                    }
                }
            }
            rest.realRootCount() > 0 -> throw OutOfScopeException("algebra.unsupported.excluded_values")
        }
        return roots.sortedBy { Evaluator.eval(it) }
    }

    // ---- ÷ (c/d) → × (d/c)

    private fun reciprocals(e: Expr, log: StepLog): Expr {
        var changed = false
        fun walk(x: Expr): Expr = when (x) {
            is Pow -> {
                val b = x.base
                if (x.exp == Expr.MINUS_ONE && b is Mul && b.factors.any(::isDenominator)) {
                    changed = true
                    val top = b.factors.filterNot(::isDenominator)
                    val bottom = b.factors.filter(::isDenominator).map { (it as Pow).base }
                    val topExpr = if (top.isEmpty()) {
                        Expr.ONE
                    } else if (top.size == 1) {
                        top[0]
                    } else {
                        Mul(top)
                    }
                    Mul(bottom + Pow(topExpr, Expr.MINUS_ONE))
                } else {
                    Pow(walk(x.base), x.exp)
                }
            }
            is Add -> Add(x.terms.map(::walk))
            is Mul -> Mul(x.factors.map(::walk))
            else -> x
        }
        val out = walk(e)
        if (changed) log.rewrite(out, "algebra.rational.reciprocal", Message("algebra.rational.reciprocal"))
        return out
    }

    /** Several fractions multiplied: one fraction, numerators times numerators over denominators times denominators. */
    private fun multiplyOut(e: Expr, log: StepLog): Expr {
        val f = Frac.of(e)
        val out = f.toExpr()
        val fractionFactors = factorsOf(splitSign(e).second).count { it is Mul && it.factors.any(::isDenominator) }
        if (fractionFactors >= 2) log.rewrite(out, "algebra.rational.multiply", Message("algebra.rational.multiply"))
        return out
    }

    // ---- sum of fractions over a common denominator

    private class Parts(val coef: Rational, val bases: LinkedHashMap<Expr, Pair<Expr, Int>>)

    private fun decompose(list: List<Expr>): Parts {
        var coef = Rational.ONE
        val bases = LinkedHashMap<Expr, Pair<Expr, Int>>()
        fun add(b: Expr, k: Int) {
            val key = Simplifier.simplify(b)
            bases[key] = (bases[key]?.first ?: b) to ((bases[key]?.second ?: 0) + k)
        }
        for (f in list) {
            val v = Lit.value(f)
            when {
                v != null -> coef *= v
                f is Add -> add(f, 1)
                f is Pow &&
                    f.base is Add &&
                    (f.exp as? Num)?.value?.toIntOrNull()?.let {
                        it > 0
                    } == true -> add(f.base, (f.exp as Num).value.toIntOrNull()!!)
                else -> {
                    val m = Monomial.of(f)
                    if (m == null || m.powers.any { (b, k) -> b is Num || !k.isInteger || k.signum <= 0 }) {
                        add(f, 1)
                    } else {
                        coef *= m.coef
                        m.powers.forEach { (b, k) -> add(b, k.num.toInt()) }
                    }
                }
            }
        }
        return Parts(coef, bases)
    }

    private fun build(coef: Rational, bases: Collection<Pair<Expr, Int>>): List<Expr> {
        val out = ArrayList<Expr>()
        if (!coef.isOne) out += Lit.of(coef)
        for ((b, k) in bases) if (k > 0) out += if (k == 1) b else Pow(b, Num(Rational.of(k.toLong())))
        return out
    }

    private fun factorDenominators(terms: MutableList<Frac>, log: StepLog) {
        for (i in terms.indices) {
            for (j in terms[i].den.indices) {
                val d = terms[i].den[j]
                if (d !is Add) continue
                val wrap = { part: Expr ->
                    val copy = terms.toMutableList()
                    copy[i] = copy[i].copy(den = copy[i].den.toMutableList().also { it[j] = part })
                    Add(copy.map { it.toExpr() })
                }
                val factored = Factoring.factor(d, log, wrap) ?: continue
                terms[i] = terms[i].copy(den = terms[i].den.toMutableList().also { it[j] = factored })
            }
            terms[i] = terms[i].copy(den = terms[i].den.flatMap { if (it is Mul) factorsOf(it) else listOf(it) })
        }
    }

    private fun combineSum(e: Add, v: String, log: StepLog): Expr {
        val terms = termsOf(e).map(Frac::of).toMutableList()
        factorDenominators(terms, log)
        val parts = terms.map { decompose(it.den) }
        if (parts.any { !it.coef.isInteger && it.coef != Rational.ONE }) throw OutOfScopeException("algebra.unsupported.not_polynomial")
        var lcdCoef = BigInteger.ONE
        parts.forEach { lcdCoef = IntegerMath.lcm(lcdCoef, it.coef.num.abs()) }
        val lcdBases = LinkedHashMap<Expr, Pair<Expr, Int>>()
        for (p in parts) for ((k, pair) in p.bases) if ((lcdBases[k]?.second ?: 0) < pair.second) lcdBases[k] = pair
        val lcdFactors = build(Rational.of(lcdCoef), lcdBases.values)
        val lcd = Factoring.productOf(lcdFactors)
        val numerators = ArrayList<Expr>()
        val rewritten = terms.mapIndexed { i, t ->
            val missing = ArrayList<Expr>()
            val k = lcdCoef / parts[i].coef.num.abs()
            if (k != BigInteger.ONE) missing += Lit.int(k)
            for ((key, pair) in lcdBases) {
                val have = parts[i].bases[key]?.second ?: 0
                val need = pair.second - have
                if (need > 0) missing += if (need == 1) pair.first else Pow(pair.first, Num(Rational.of(need.toLong())))
            }
            val numFactors = t.num.filterNot { it == Expr.ONE } + missing
            val sign = t.negative.xor(parts[i].coef.signum < 0)
            val n: Expr = when (numFactors.size) {
                0 -> Expr.ONE
                1 -> numFactors[0]
                else -> Mul(numFactors)
            }
            numerators += if (sign) negate(n) else n
            Frac(numFactors.ifEmpty { listOf(Expr.ONE) }, lcdFactors, sign)
        }
        val sameDenominators =
            terms.all { t -> t.den.size == lcdFactors.size } &&
                parts.all { it.bases.keys == lcdBases.keys && it.coef.abs() == Rational.of(lcdCoef) }
        if (!sameDenominators) {
            log.rewrite(
                Add(
                    rewritten.map {
                        it.toExpr()
                    }
                ),
                "algebra.rational.common_denominator",
                Message(
                    "algebra.rational.common_denominator",
                    mapOf(
                        "d" to text(lcd)
                    )
                )
            )
        }
        val numerator = Add(numerators)
        val combined = Mul(listOf(numerator, Pow(lcd, Expr.MINUS_ONE)))
        log.rewrite(combined, "algebra.rational.combine", Message("algebra.rational.combine"))
        val steps = Engine().run(numerator)
        steps.forEach { log.rewrite(Mul(listOf(it.after, Pow(lcd, Expr.MINUS_ONE))), it.ruleId, it.message) }
        val simplified = steps.lastOrNull()?.after ?: numerator
        if (simplified == Expr.ZERO) {
            log.rewrite(Expr.ZERO, "algebra.rational.zero", Message("algebra.rational.zero"))
            return Expr.ZERO
        }
        return Mul(factorsOf(simplified) + Pow(lcd, Expr.MINUS_ONE))
    }

    // ---- one fraction: factor, then cancel

    private fun single(f0: Frac, log: StepLog): Expr {
        var f = f0
        val wrapNum = { i: Int, part: Expr -> f.copy(num = f.num.toMutableList().also { it[i] = part }).toExpr() }
        for (i in f.num.indices) {
            val p = f.num[i]
            if (p !is Add) continue
            val factored = Factoring.factor(p, log) { part -> wrapNum(i, part) } ?: continue
            f = f.copy(num = f.num.toMutableList().also { it[i] = factored })
        }
        for (j in f.den.indices) {
            val p = f.den[j]
            if (p !is Add) continue
            val factored =
                Factoring.factor(p, log) { part -> f.copy(den = f.den.toMutableList().also { it[j] = part }).toExpr() } ?: continue
            f = f.copy(den = f.den.toMutableList().also { it[j] = factored })
        }
        f = Frac(f.num.flatMap(::factorsOf), f.den.flatMap(::factorsOf), f.negative)
        val current = f.toExpr()
        if (f.den.isEmpty()) return current
        val num = decompose(f.num)
        val den = decompose(f.den)
        var negative = f.negative
        val cancelled = ArrayList<Expr>()
        for ((key, pair) in num.bases) {
            val other = den.bases[key]
            if (other != null) {
                val c = minOf(pair.second, other.second)
                num.bases[key] = pair.first to pair.second - c
                den.bases[key] = other.first to other.second - c
                repeat(c) { cancelled += pair.first }
                continue
            }
            val oppositeKey = Simplifier.simplify(Simplifier.neg(key))
            val opp = den.bases[oppositeKey]
            if (opp != null) {
                val c = minOf(pair.second, opp.second)
                num.bases[key] = pair.first to pair.second - c
                den.bases[oppositeKey] = opp.first to opp.second - c
                if (c % 2 == 1) negative = !negative
                repeat(c) { cancelled += pair.first }
            }
        }
        val ratio = num.coef / den.coef
        val coefChanged = ratio.num.abs() != num.coef.num.abs() || ratio.den != den.coef.num.abs()
        if (cancelled.isEmpty() && !coefChanged) return current
        val top = build(Rational.of(ratio.num.abs()), num.bases.values)
        val bottom = build(Rational.of(ratio.den), den.bases.values)
        if (ratio.signum < 0) negative = !negative
        val result = Frac(
            top.ifEmpty { listOf(Expr.ONE) },
            if (bottom.isEmpty() ||
                bottom == listOf(Expr.ONE)
            ) {
                emptyList()
            } else {
                bottom
            },
            negative
        ).toExpr()
        val message = if (cancelled.isEmpty()) {
            Message("algebra.rational.reduce_coefficients")
        } else {
            Message("algebra.rational.cancel", mapOf("f" to cancelled.distinct().joinToString(", ") { text(it) }))
        }
        log.rewrite(result, "algebra.rational.cancel", message)
        return result
    }
}
