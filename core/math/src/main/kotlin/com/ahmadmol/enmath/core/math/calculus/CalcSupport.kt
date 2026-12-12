package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext

/** Thrown inside the calculus builders when no curriculum rule applies; turned into [Outcome.Unsupported]. */
internal class CalcUnsupported(val key: String, val detail: String = "") : RuntimeException(key)

/** Messages of the `calculus` bundle; every key starts with `calc.`. Arguments are printed in textbook form. */
internal object CalcText {
    fun msg(key: String, vararg args: Pair<String, Any>): Message = Message(
        "calc.$key",
        args.associate { (k, v) -> k to if (v is Expr) ExprPrinter.unicode(v) else v.toString() }
    )

    fun unsupported(key: String, log: String = ""): Outcome.Unsupported = Outcome.Unsupported(msg("unsupported.$key"), log)

    fun step(ruleId: String, before: Expr, after: Expr, explanation: Message, transform: Transform = Transform.Rewrite) =
        Step(ruleId, Statement.Expression(before), Statement.Expression(after), explanation, transform)
}

/**
 * Display-friendly builders: like [com.ahmadmol.enmath.core.math.expr.Raw] they never distribute or reorder, but
 * they flatten nested sums and products, fold numbers into one leading coefficient and drop neutral elements, so
 * that a rule's raw result reads like the textbook line (`2x·(x − 1) − x²`).
 */
internal object Shown {
    fun add(vararg t: Expr): Expr = add(t.toList())

    fun add(terms: List<Expr>): Expr {
        val out = ArrayList<Expr>()
        for (t in terms) {
            when {
                t is Expr.Add -> out += t.terms
                t is Expr.Num && t.value.isZero -> Unit
                else -> out += t
            }
        }
        return when (out.size) {
            0 -> Expr.ZERO
            1 -> out[0]
            else -> Expr.Add(out)
        }
    }

    fun mul(vararg f: Expr): Expr = mul(f.toList())

    fun mul(factors: List<Expr>): Expr {
        var c = Rational.ONE
        val rest = ArrayList<Expr>()
        fun take(f: Expr) {
            when (f) {
                is Expr.Num -> c *= f.value
                is Expr.Mul -> f.factors.forEach(::take)
                else -> rest += f
            }
        }
        factors.forEach(::take)
        if (c.isZero) return Expr.ZERO
        if (rest.isEmpty()) return Expr.Num(c)
        if (c.isOne) return if (rest.size == 1) rest[0] else Expr.Mul(rest)
        return Expr.Mul(listOf(Expr.Num(c)) + rest)
    }

    /**
     * a × b as the rule writes it, each operand kept whole (`2x × x`, `x × 1/x`, `−sin(2x) × sin(x)` with the sign
     * in front), so that the printer can show the product of the two parts; a number is folded as in [mul].
     */
    fun times(a: Expr, b: Expr): Expr {
        if (a is Expr.Num || b is Expr.Num) return mul(a, b)
        val (sa, ra) = unsigned(a)
        val (sb, rb) = unsigned(b)
        // A lone 1/v is kept as the fraction 1/v next to the other factor.
        val right = if (rb is Expr.Pow && (rb.exp as? Expr.Num)?.value?.signum == -1) Expr.Mul(listOf(Expr.ONE, rb)) else rb
        val body = Expr.Mul(listOf(ra, right))
        return if (sa * sb < 0) Expr.Mul(listOf(Expr.MINUS_ONE, body)) else body
    }

    private fun unsigned(e: Expr): Pair<Int, Expr> {
        val c = ((e as? Expr.Mul)?.factors?.firstOrNull() as? Expr.Num)?.value
        if (c == null || c.signum >= 0) return 1 to e
        return -1 to mul(listOf<Expr>(Expr.Num(-c)) + (e as Expr.Mul).factors.drop(1))
    }

    /** −b keeping a product made by [times] whole (`2x × x − (x² + 1) × 1`). */
    fun minus(b: Expr): Expr = when {
        b is Expr.Mul && b.factors.size == 2 && b.factors[0] == Expr.MINUS_ONE -> b.factors[1]
        b is Expr.Mul && b.factors.none { it is Expr.Num } -> Expr.Mul(listOf(Expr.MINUS_ONE, b))
        else -> neg(b)
    }

    fun neg(e: Expr): Expr = mul(Expr.MINUS_ONE, e)

    fun sub(a: Expr, b: Expr): Expr = add(a, neg(b))

    fun div(a: Expr, b: Expr): Expr = when {
        b == Expr.ONE -> a
        b is Expr.Num -> mul(Expr.Num(b.value.reciprocal()), a)
        else -> mul(a, Expr.Pow(b, Expr.MINUS_ONE))
    }

    fun pow(b: Expr, n: Int): Expr = when (n) {
        1 -> b
        else -> if (b is Expr.Pow &&
            b.exp is Expr.Num
        ) {
            Simplifier.pow(b.base, Simplifier.mul(b.exp, Expr.num(n)))
        } else {
            Expr.Pow(b, Expr.num(n))
        }
    }
}

/**
 * Markers printed in steps for values that are not real numbers. They are variables only in name. "No limit" is
 * written as the words of the book («غير موجودة»), not with the symbol ∄ (the app is Arabic-first; the step row
 * shows it in both languages, the English explanation says "has no limit").
 */
object LimitNotation {
    val PLUS_INFINITY = Expr.Var("+∞")
    val MINUS_INFINITY = Expr.Var("−∞")
    val ZERO_PLUS = Expr.Var("0⁺")
    val ZERO_MINUS = Expr.Var("0⁻")
    val NO_LIMIT = Expr.Var("غير موجودة")
    internal val ALL = setOf(PLUS_INFINITY.name, MINUS_INFINITY.name, ZERO_PLUS.name, ZERO_MINUS.name, NO_LIMIT.name)
}

internal object Numbers {
    /** The rational with denominator ≤ [maxDen] closest to [x], when it is within [tol] of x. */
    fun rationalNear(x: BigDecimal, maxDen: Long = 2000, tol: BigDecimal = BigDecimal("1e-25")): Rational? {
        val mc = MathContext(60)
        var h0 = BigInteger.ZERO
        var h1 = BigInteger.ONE
        var k0 = BigInteger.ONE
        var k1 = BigInteger.ZERO
        var r = x
        repeat(40) {
            val a = r.setScale(0, java.math.RoundingMode.FLOOR).toBigInteger()
            val h2 = a * h1 + h0
            val k2 = a * k1 + k0
            if (k2 > BigInteger.valueOf(maxDen)) return null
            val q = Rational.of(h2, k2)
            if (q.toBigDecimal(mc).subtract(x, mc).abs() <= tol) return q
            h0 = h1
            h1 = h2
            k0 = k1
            k1 = k2
            val frac = r.subtract(BigDecimal(a), mc)
            if (frac.signum() == 0) return q
            r = BigDecimal.ONE.divide(frac, mc)
        }
        return null
    }
}
