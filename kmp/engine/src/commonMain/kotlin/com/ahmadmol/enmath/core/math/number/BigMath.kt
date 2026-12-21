package com.ahmadmol.enmath.core.math.number

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

/**
 * Real functions in BigDecimal for equivalence checks, counterexample confirmation and exact-looking display.
 * Each function works with guard digits and rounds to the requested context. Domain errors throw
 * [ArithmeticException]; callers treat them as "undefined at this point".
 */
object BigMath {
    private const val PI_TEXT =
        "3.14159265358979323846264338327950288419716939937510582097494459230781640628620899862803482534211706798214808651"
    private const val LN2_TEXT =
        "0.69314718055994530941723212145817656807550013436025525412068000949339362196969471560586332699641868754200148102"
    val PI_FULL = BigDecimal(PI_TEXT)
    private val LN2_FULL = BigDecimal(LN2_TEXT)
    private val TWO = BigDecimal(2)

    fun pi(mc: MathContext): BigDecimal = PI_FULL.round(mc)
    fun e(mc: MathContext): BigDecimal = exp(BigDecimal.ONE, mc)

    private fun guard(mc: MathContext, extra: Int = 12) = MathContext(mc.precision + extra, RoundingMode.HALF_EVEN)

    fun sqrt(x: BigDecimal, mc: MathContext): BigDecimal {
        if (x.signum() < 0) throw ArithmeticException("sqrt of negative")
        if (x.signum() == 0) return BigDecimal.ZERO
        return x.sqrt(mc)
    }

    fun exp(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        if (x.signum() == 0) return BigDecimal.ONE
        if (x.abs() > BigDecimal(100_000)) throw ArithmeticException("exp overflow")
        // Reduce: exp(x) = exp(x / 2^k)^(2^k)
        var k = 0
        var r = x
        while (r.abs() > BigDecimal("0.5")) {
            r = r.divide(TWO, g)
            k++
        }
        var term = BigDecimal.ONE
        var sum = BigDecimal.ONE
        var n = 1
        val eps = BigDecimal.ONE.movePointLeft(g.precision + 2)
        while (true) {
            term = term.multiply(r, g).divide(BigDecimal(n), g)
            sum = sum.add(term, g)
            if (term.abs() < eps) break
            n++
        }
        repeat(k) { sum = sum.multiply(sum, g) }
        return sum.round(mc)
    }

    fun ln(x: BigDecimal, mc: MathContext): BigDecimal {
        if (x.signum() <= 0) throw ArithmeticException("ln of non-positive")
        val g = guard(mc, 16)
        if (x.compareTo(BigDecimal.ONE) == 0) return BigDecimal.ZERO
        // x = m * 2^k with m in [0.5, 1.5)
        var m = x
        var k = 0
        val big = BigDecimal("1.5")
        val small = BigDecimal("0.5")
        while (m > big) {
            m = m.divide(TWO, g)
            k++
        }
        while (m < small) {
            m = m.multiply(TWO, g)
            k--
        }
        // ln(m) = 2 atanh((m-1)/(m+1))
        val y = m.subtract(BigDecimal.ONE, g).divide(m.add(BigDecimal.ONE, g), g)
        val y2 = y.multiply(y, g)
        var term = y
        var sum = y
        var n = 1
        val eps = BigDecimal.ONE.movePointLeft(g.precision + 2)
        while (true) {
            term = term.multiply(y2, g)
            n += 2
            val add = term.divide(BigDecimal(n), g)
            sum = sum.add(add, g)
            if (add.abs() < eps) break
        }
        val lnM = sum.multiply(TWO, g)
        return lnM.add(LN2_FULL.multiply(BigDecimal(k), g), g).round(mc)
    }

    /** Reduces x to [-pi, pi]. */
    private fun reduce(x: BigDecimal, g: MathContext): BigDecimal {
        if (x.abs() > BigDecimal("1e12")) throw ArithmeticException("trig argument too large")
        val twoPi = PI_FULL.multiply(TWO)
        val q = x.divide(twoPi, g).setScale(0, RoundingMode.HALF_EVEN)
        return x.subtract(twoPi.multiply(q), g)
    }

    fun sin(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        val r = reduce(x, g)
        return series(r, g, odd = true).round(mc)
    }

    fun cos(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        val r = reduce(x, g)
        return series(r, g, odd = false).round(mc)
    }

    fun tan(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        val c = cos(x, g)
        if (c.abs() < BigDecimal.ONE.movePointLeft(mc.precision - 4)) throw ArithmeticException("tan undefined")
        return sin(x, g).divide(c, mc)
    }

    private fun series(r: BigDecimal, g: MathContext, odd: Boolean): BigDecimal {
        val r2 = r.multiply(r, g)
        var term = if (odd) r else BigDecimal.ONE
        var sum = term
        var n = if (odd) 1 else 0
        val eps = BigDecimal.ONE.movePointLeft(g.precision + 2)
        while (true) {
            term = term.multiply(r2, g).negate().divide(BigDecimal((n + 1).toLong() * (n + 2)), g)
            n += 2
            sum = sum.add(term, g)
            if (term.abs() < eps) break
        }
        return sum
    }

    fun atan(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc, 16)
        if (x.signum() < 0) return atan(x.negate(), mc).negate()
        if (x > BigDecimal.ONE) {
            // atan(x) = pi/2 - atan(1/x)
            return PI_FULL.divide(TWO, g).subtract(atan(BigDecimal.ONE.divide(x, g), g), g).round(mc)
        }
        // Halve the argument twice: atan(x) = 2 atan(x / (1 + sqrt(1 + x^2)))
        var y = x
        var mult = 1
        repeat(3) {
            y = y.divide(BigDecimal.ONE.add(sqrt(BigDecimal.ONE.add(y.multiply(y, g), g), g), g), g)
            mult *= 2
        }
        val y2 = y.multiply(y, g)
        var term = y
        var sum = y
        var n = 1
        val eps = BigDecimal.ONE.movePointLeft(g.precision + 2)
        while (true) {
            term = term.multiply(y2, g).negate()
            n += 2
            val add = term.divide(BigDecimal(n), g)
            sum = sum.add(add, g)
            if (add.abs() < eps) break
        }
        return sum.multiply(BigDecimal(mult), g).round(mc)
    }

    fun asin(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        if (x.abs() > BigDecimal.ONE) throw ArithmeticException("asin domain")
        if (x.abs().compareTo(BigDecimal.ONE) == 0) return PI_FULL.divide(TWO, g).multiply(BigDecimal(x.signum())).round(mc)
        val c = sqrt(BigDecimal.ONE.subtract(x.multiply(x, g), g), g)
        return atan(x.divide(c, g), mc)
    }

    fun acos(x: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        return PI_FULL.divide(TWO, g).subtract(asin(x, g), g).round(mc)
    }

    /** x^y for real x, y. Negative bases only with a rational exponent of odd denominator ([oddRoot]). */
    fun pow(x: BigDecimal, y: BigDecimal, mc: MathContext): BigDecimal {
        val g = guard(mc)
        if (y.signum() == 0) return BigDecimal.ONE
        if (x.signum() == 0) {
            if (y.signum() > 0) return BigDecimal.ZERO
            throw ArithmeticException("0 to a negative power")
        }
        if (y.stripTrailingZeros().scale() <= 0 && y.abs() < BigDecimal(10_000)) {
            val n = y.toBigIntegerExact().toInt()
            val p = x.pow(kotlin.math.abs(n), g)
            return if (n < 0) BigDecimal.ONE.divide(p, mc) else p.round(mc)
        }
        if (x.signum() < 0) throw ArithmeticException("negative base with a real exponent")
        return exp(y.multiply(ln(x, g), g), mc)
    }

    /** Real root x^(p/q) including negative x when q is odd. */
    fun rationalPow(x: BigDecimal, p: BigInteger, q: BigInteger, mc: MathContext): BigDecimal {
        val g = guard(mc)
        if (q == BigInteger.ONE) return pow(x, BigDecimal(p), mc)
        if (x.signum() < 0) {
            if (!q.testBit(0)) throw ArithmeticException("even root of negative")
            val abs = rationalPow(x.negate(), p, q, g)
            return (if (p.testBit(0)) abs.negate() else abs).round(mc)
        }
        if (x.signum() == 0) {
            if (p.signum() > 0) return BigDecimal.ZERO
            throw ArithmeticException("0 to a negative power")
        }
        if (q == BigInteger.TWO && p == BigInteger.ONE) return sqrt(x, mc)
        val exponent = BigDecimal(p).divide(BigDecimal(q), g)
        return exp(exponent.multiply(ln(x, g), g), mc)
    }
}
