package com.ahmadmol.enmath.core.math.number

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

/** Exact rational number in lowest terms with a positive denominator. Immutable. */
class Rational private constructor(val num: BigInteger, val den: BigInteger) : Comparable<Rational> {
    val isZero: Boolean get() = num.signum() == 0
    val isOne: Boolean get() = num == BigInteger.ONE && den == BigInteger.ONE
    val isInteger: Boolean get() = den == BigInteger.ONE
    val signum: Int get() = num.signum()

    operator fun plus(o: Rational): Rational = of(num * o.den + o.num * den, den * o.den)
    operator fun minus(o: Rational): Rational = of(num * o.den - o.num * den, den * o.den)
    operator fun times(o: Rational): Rational = of(num * o.num, den * o.den)
    operator fun div(o: Rational): Rational {
        if (o.isZero) throw ArithmeticException("Division by zero")
        return of(num * o.den, den * o.num)
    }
    operator fun unaryMinus(): Rational = Rational(num.negate(), den)

    fun abs(): Rational = if (num.signum() < 0) -this else this
    fun reciprocal(): Rational = ONE / this

    /** Integer power; negative exponents invert. Large exponents are refused to keep work bounded. */
    fun pow(e: Int): Rational {
        require(kotlin.math.abs(e) <= MAX_EXPONENT) { "Exponent too large" }
        if (e == 0) return ONE
        val p = of(num.pow(kotlin.math.abs(e)), den.pow(kotlin.math.abs(e)))
        return if (e < 0) p.reciprocal() else p
    }

    fun floor(): BigInteger {
        val (q, r) = num.divideAndRemainder(den).let { it[0] to it[1] }
        return if (r.signum() < 0) q - BigInteger.ONE else q
    }

    fun ceil(): BigInteger = -((-this).floor())

    fun toBigDecimal(mc: MathContext = MC34): BigDecimal = BigDecimal(num).divide(BigDecimal(den), mc)

    fun toDouble(): Double = if (num.bitLength() < 52 && den.bitLength() < 52) {
        num.toDouble() / den.toDouble()
    } else {
        toBigDecimal(MathContext.DECIMAL64).toDouble()
    }

    /** Returns the value as an Int when it is an integer that fits; null otherwise. */
    fun toIntOrNull(): Int? = if (isInteger && num.bitLength() < 31) num.toInt() else null

    /** True when the decimal expansion terminates (denominator has only the prime factors 2 and 5). */
    fun hasTerminatingDecimal(): Boolean {
        var d = den
        val two = BigInteger.TWO
        val five = BigInteger.valueOf(5)
        while (d.mod(two).signum() == 0) d /= two
        while (d.mod(five).signum() == 0) d /= five
        return d == BigInteger.ONE
    }

    override fun compareTo(other: Rational): Int = (num * other.den).compareTo(other.num * den)
    override fun equals(other: Any?): Boolean = other is Rational && num == other.num && den == other.den
    override fun hashCode(): Int = num.hashCode() * 31 + den.hashCode()
    override fun toString(): String = if (isInteger) num.toString() else "$num/$den"

    companion object {
        const val MAX_EXPONENT = 4096
        val MC34: MathContext = MathContext(34, RoundingMode.HALF_EVEN)
        val ZERO = Rational(BigInteger.ZERO, BigInteger.ONE)
        val ONE = Rational(BigInteger.ONE, BigInteger.ONE)
        val TWO = Rational(BigInteger.TWO, BigInteger.ONE)
        val MINUS_ONE = Rational(BigInteger.ONE.negate(), BigInteger.ONE)
        val HALF = Rational(BigInteger.ONE, BigInteger.TWO)

        fun of(n: BigInteger, d: BigInteger = BigInteger.ONE): Rational {
            if (d.signum() == 0) throw ArithmeticException("Zero denominator")
            if (n.signum() == 0) return ZERO
            val g = n.gcd(d)
            var nn = n / g
            var dd = d / g
            if (dd.signum() < 0) {
                nn = nn.negate()
                dd = dd.negate()
            }
            return Rational(nn, dd)
        }

        fun of(n: Long, d: Long = 1): Rational = of(BigInteger.valueOf(n), BigInteger.valueOf(d))
        fun of(n: Int): Rational = of(n.toLong())

        /** Parses an unsigned decimal literal such as `2.50` or `12` exactly. */
        fun parseDecimal(digits: String): Rational {
            val dot = digits.indexOf('.')
            if (dot < 0) return of(BigInteger(digits))
            val whole = digits.substring(0, dot).ifEmpty { "0" }
            val frac = digits.substring(dot + 1)
            if (frac.isEmpty()) return of(BigInteger(whole))
            return of(BigInteger(whole + frac), BigInteger.TEN.pow(frac.length))
        }

        fun of(value: BigDecimal): Rational = if (value.scale() <= 0) {
            of(value.toBigIntegerExact())
        } else {
            of(value.unscaledValue(), BigInteger.TEN.pow(value.scale()))
        }
    }
}
