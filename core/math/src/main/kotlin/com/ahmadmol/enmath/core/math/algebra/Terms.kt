package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.render.LinearText
import com.ahmadmol.enmath.core.math.render.splitSign
import java.math.BigInteger

/** Division by zero or an even root of a negative number met while computing a step. */
internal class UndefinedException(message: String) : RuntimeException(message)

/**
 * Display conventions of the step engine (raw [Expr] trees, never canonicalised behind the student's back):
 * - a fraction literal is `Mul(Num n, Pow(Num d, −1))` and may be unreduced (`6/8`); a reduced fraction keeps the
 *   same shape so it stays a separate factor in a product (`1/2 × 3/4`);
 * - `Mul(−1, x)` is `−x`; a negative literal is `Num(−3)`;
 * - a factor `Pow(b, −1)` of a product is a denominator.
 */
internal object Lit {
    val HALF_EXP = Num(Rational.HALF)

    fun int(n: BigInteger): Expr = Num(Rational.of(n))
    fun int(n: Long): Expr = Num(Rational.of(n))

    /** Fraction literal n/d as shown, unreduced when asked; the sign goes to the numerator. */
    fun fraction(n: BigInteger, d: BigInteger): Expr {
        if (d.signum() == 0) throw UndefinedException("division by zero")
        val nn = if (d.signum() < 0) n.negate() else n
        val dd = d.abs()
        return if (dd == BigInteger.ONE) int(nn) else Mul(listOf(int(nn), Pow(int(dd), Expr.MINUS_ONE)))
    }

    /** The reduced literal of [r]. */
    fun of(r: Rational): Expr = fraction(r.num, r.den)

    /** Numerator and denominator as written: `6/8` → (6, 8); integers → (n, 1); `−x` of a literal → (−n, d). */
    fun parts(e: Expr): Pair<BigInteger, BigInteger>? {
        if (e is Num) return e.value.num to e.value.den
        if (e is Mul && e.factors.size == 2) {
            val n = (e.factors[0] as? Num)?.value
            val p = e.factors[1] as? Pow
            if (n != null && n.isInteger && p != null && p.exp == Expr.MINUS_ONE) {
                val d = (p.base as? Num)?.value
                if (d != null && d.isInteger) return n.num to d.num
            }
            if (e.factors[0] == Expr.MINUS_ONE) return parts(e.factors[1])?.let { (a, b) -> a.negate() to b }
        }
        return null
    }

    fun isLiteral(e: Expr): Boolean = parts(e)?.let { it.second.signum() != 0 } == true

    fun value(e: Expr): Rational? = parts(e)?.let { (n, d) ->
        if (d.signum() ==
            0
        ) {
            throw UndefinedException("division by zero")
        } else {
            Rational.of(n, d)
        }
    }

    fun isFractionLiteral(e: Expr): Boolean =
        e is Mul && e.factors.size == 2 && e.factors[0] is Num && parts(e) != null && e.factors[0] != Expr.MINUS_ONE

    /** A literal shown in lowest terms with a positive denominator. */
    fun isReduced(e: Expr): Boolean {
        val (n, d) = parts(e) ?: return true
        if (e is Num) return true
        if (e is Mul &&
            e.factors[0] == Expr.MINUS_ONE &&
            parts(e.factors[1]) != null
        ) {
            return value(e.factors[1])!!.signum > 0 && isReduced(e.factors[1])
        }
        return d > BigInteger.ONE && n.gcd(d) == BigInteger.ONE
    }

    /** `√b` or `∛b` of a positive integer literal: an irreducible radical atom. */
    fun isSurd(e: Expr): Boolean {
        if (e !is Pow) return false
        val ex = (e.exp as? Num)?.value ?: return false
        val b = (e.base as? Num)?.value ?: return false
        return b.isInteger && b.signum > 0 && ex.num == BigInteger.ONE && (ex.den == BigInteger.TWO || ex.den == BigInteger.valueOf(3))
    }

    fun sqrt(n: BigInteger): Expr = Pow(int(n), HALF_EXP)

    /** Largest s with s² | n (n > 0). */
    fun squarePart(n: BigInteger): BigInteger = IntegerMath.extractPower(n, 2).first

    fun exactSqrt(n: BigInteger): BigInteger? = if (n.signum() < 0) null else IntegerMath.exactRoot(n, 2)
}

/** Paths into raw trees and replacement with splicing of sums into sums and plain products into products. */
internal object Paths {
    fun children(e: Expr): List<Expr> = when (e) {
        is Add -> e.terms
        is Mul -> e.factors
        is Pow -> listOf(e.base, e.exp)
        is Expr.Fn -> e.args
        else -> emptyList()
    }

    fun withChildren(e: Expr, c: List<Expr>): Expr = when (e) {
        is Add -> Add(c)
        is Mul -> Mul(c)
        is Pow -> Pow(c[0], c[1])
        is Expr.Fn -> Expr.Fn(e.fn, c)
        else -> e
    }

    fun at(e: Expr, path: List<Int>): Expr = path.fold(e) { cur, i -> children(cur)[i] }

    /** A product that can be written inline inside another product without changing what is shown. */
    fun splicesIntoProduct(m: Mul): Boolean = m.factors.none {
        it is Pow && it.exp == Expr.MINUS_ONE || it is Num && (it.value.signum < 0 || !it.value.isInteger)
    } &&
        m.factors.firstOrNull() != Expr.ONE

    fun replace(e: Expr, path: List<Int>, value: Expr): Expr {
        if (path.isEmpty()) return value
        val kids = children(e)
        val i = path[0]
        val newChild = replace(kids[i], path.drop(1), value)
        val out = ArrayList<Expr>(kids.size + 4)
        for ((j, k) in kids.withIndex()) {
            if (j != i) {
                out += k
                continue
            }
            if (path.size == 1 && e is Add && newChild is Add) {
                out += newChild.terms
            } else if (path.size == 1 &&
                e is Mul &&
                newChild is Mul &&
                splicesIntoProduct(newChild) &&
                !(e.factors.size == 2 && e.factors[0] == Expr.MINUS_ONE)
            ) {
                out += newChild.factors
            } else {
                out += newChild
            }
        }
        if (e is Mul && out.size == 1) return out[0]
        if (e is Add && out.size == 1) return out[0]
        return withChildren(e, out)
    }

    /** Silent normal form: nested sums are flattened, plain nested products too. Display does not change. */
    fun flatten(e: Expr): Expr = when (e) {
        is Add -> Add(e.terms.map(::flatten).flatMap { if (it is Add) it.terms else listOf(it) })
        is Mul -> {
            val fs = e.factors.map(::flatten)
            val keepSign = fs.size == 2 && fs[0] == Expr.MINUS_ONE
            Mul(
                fs.flatMap {
                    if (!keepSign &&
                        it is Mul &&
                        splicesIntoProduct(it) &&
                        !(it.factors[0] == Expr.MINUS_ONE)
                    ) {
                        it.factors
                    } else {
                        listOf(it)
                    }
                }
            )
        }
        is Pow -> Pow(flatten(e.base), flatten(e.exp))
        is Expr.Fn -> Expr.Fn(e.fn, e.args.map(::flatten))
        else -> e
    }
}

/**
 * A monomial c · Π bᵏ read from a raw product: numbers, fraction literals, variables, constants, radicals of
 * integers and their powers (negative exponents are denominators). Built back in textbook order: coefficient,
 * constants, variables alphabetically, radicals, then denominators.
 */
internal class Monomial(val coef: Rational, val powers: Map<Expr, Rational>) {
    /** The part without the coefficient, used to recognise like terms. */
    val key: Expr? get() = if (powers.isEmpty()) null else build(Rational.ONE, powers)

    fun toExpr(): Expr = build(coef, powers)

    companion object {
        fun of(e: Expr): Monomial? {
            var coef = Rational.ONE
            val powers = LinkedHashMap<Expr, Rational>()
            fun take(f: Expr, k: Rational): Boolean {
                Lit.value(f)?.let { v ->
                    if (!k.isInteger) return false
                    if (v.isZero && k.signum < 0) throw UndefinedException("division by zero")
                    coef *= v.pow(k.num.toInt())
                    return true
                }
                when (f) {
                    is Expr.Var, is Expr.Const -> powers[f] = (powers[f] ?: Rational.ZERO) + k
                    is Mul -> return f.factors.all { take(it, k) }
                    is Pow -> {
                        val ex = (f.exp as? Num)?.value ?: return false
                        val b = f.base
                        when {
                            Lit.isSurd(f) -> {
                                val key = b
                                powers[key] = (powers[key] ?: Rational.ZERO) + ex * k
                            }
                            Lit.isLiteral(b) && ex.isInteger -> return take(b, ex * k)
                            b is Expr.Var || b is Expr.Const -> powers[b] = (powers[b] ?: Rational.ZERO) + ex * k
                            (b is Mul || b is Pow) && ex.isInteger -> return take(b, ex * k)
                            else -> return false
                        }
                    }
                    else -> return false
                }
                return true
            }
            if (!take(e, Rational.ONE)) return null
            // Radicals of integers: whole powers go to the coefficient.
            val out = LinkedHashMap<Expr, Rational>()
            for ((b, k) in powers) {
                if (k.isZero) continue
                val n = (b as? Num)?.value
                if (n != null) {
                    // b^k with k = q/den: write k = whole + rest, rest in [0, 1).
                    val whole = k.floor()
                    val rest = k - Rational.of(whole)
                    coef *= n.pow(whole.toInt())
                    if (!rest.isZero) out[b] = rest
                } else {
                    out[b] = k
                }
            }
            return Monomial(coef, out)
        }

        private fun order(b: Expr): Pair<Int, String> = when (b) {
            is Expr.Const -> 0 to b.kind.name
            is Expr.Var -> 1 to b.name
            is Num -> 2 to b.value.toString().padStart(12, '0')
            else -> 3 to b.toString()
        }

        fun build(coef: Rational, powers: Map<Expr, Rational>): Expr {
            if (coef.isZero) return Expr.ZERO
            val top = ArrayList<Expr>()
            val bottom = ArrayList<Expr>()
            for ((b, k) in powers.entries.sortedWith(compareBy({ order(it.key).first }, { order(it.key).second }))) {
                when {
                    k.isZero -> Unit
                    k.signum > 0 -> top += if (k.isOne) b else Pow(b, Num(k))
                    else -> bottom += if (k == Rational.MINUS_ONE) b else Pow(b, Num(-k))
                }
            }
            val factors = ArrayList<Expr>()
            if (top.isEmpty() && bottom.isEmpty()) return Lit.of(coef)
            if (bottom.isEmpty()) {
                if (!coef.isOne) factors += Num(coef)
                factors += top
            } else {
                // c·top / bottom: the coefficient's denominator joins the bottom.
                if (!coef.num.abs().equals(BigInteger.ONE) ||
                    top.isEmpty()
                ) {
                    factors += Num(Rational.of(coef.num))
                } else if (coef.signum < 0) {
                    factors += Expr.MINUS_ONE
                }
                factors += top
                val den = ArrayList<Expr>()
                if (coef.den != BigInteger.ONE) den += Num(Rational.of(coef.den))
                den += bottom
                factors += Pow(if (den.size == 1) den[0] else Mul(den), Expr.MINUS_ONE)
            }
            return if (factors.size == 1) factors[0] else Mul(factors)
        }
    }
}

internal fun text(e: Expr): String = LinearText.of(e)

/** Terms of a sum (a single term otherwise), with nested sums flattened. */
internal fun termsOf(e: Expr): List<Expr> = if (e is Add) e.terms.flatMap(::termsOf) else listOf(e)

internal fun factorsOf(e: Expr): List<Expr> = if (e is Mul) e.factors.flatMap(::factorsOf) else listOf(e)

/** `−t` written as a display term: signs are folded (`−(−3)` → `3`, `−(2x)` → `−2x`). */
internal fun negate(t: Expr): Expr {
    val (neg, body) = splitSign(t)
    if (neg) return body
    if (t is Num) return Num(-t.value)
    if (t is Mul && t.factors.first() is Num) {
        val c = (t.factors.first() as Num).value
        return Mul(listOf(Num(-c)) + t.factors.drop(1))
    }
    return Mul(listOf(Expr.MINUS_ONE, t))
}

/** Product of display factors with the sign pulled to the front: `(−3)·(−2)` → `3 × 2`, `2·(−x)` → `−2x`. */
internal fun signedProduct(factors: List<Expr>): Expr {
    var negative = false
    val out = ArrayList<Expr>()
    for (f in factors) {
        val (neg, body) = splitSign(f)
        if (neg) negative = !negative
        if (body is Mul && Paths.splicesIntoProduct(body)) out += body.factors else out += body
    }
    if (out.size > 1) out.removeAll { it == Expr.ONE }
    if (out.isEmpty()) out += Expr.ONE
    val body = if (out.size == 1) out[0] else Mul(out)
    return if (!negative) body else negate(body)
}

/** Polynomial degree used to order terms for display. */
internal fun displayOrder(terms: List<Expr>): List<Expr> = ExprPrinter.displayOrder(terms)

internal fun hasVariableDenominator(e: Expr): Boolean = when (e) {
    is Pow -> {
        val ex = (e.exp as? Num)?.value
        (ex != null && ex.signum < 0 && e.base.variables().isNotEmpty()) || hasVariableDenominator(e.base)
    }
    is Add -> e.terms.any(::hasVariableDenominator)
    is Mul -> e.factors.any(::hasVariableDenominator)
    is Expr.Fn -> e.args.any(::hasVariableDenominator)
    else -> false
}

/** A denominator that is a sum containing a variable: needs the rational-expression procedure. */
internal fun hasPolynomialDenominator(e: Expr): Boolean = when (e) {
    is Pow -> {
        val ex = (e.exp as? Num)?.value
        (ex != null && ex.signum < 0 && e.base.variables().isNotEmpty() && containsSum(e.base)) || hasPolynomialDenominator(e.base)
    }
    is Add -> e.terms.any(::hasPolynomialDenominator)
    is Mul -> e.factors.any(::hasPolynomialDenominator)
    is Expr.Fn -> e.args.any(::hasPolynomialDenominator)
    else -> false
}

internal fun containsSum(e: Expr): Boolean = when (e) {
    is Add -> true
    is Mul -> e.factors.any(::containsSum)
    is Pow -> containsSum(e.base)
    else -> false
}
