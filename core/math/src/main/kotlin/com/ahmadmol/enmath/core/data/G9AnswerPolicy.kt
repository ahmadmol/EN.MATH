package com.ahmadmol.enmath.core.data

import java.math.BigInteger

/** Value class of a grade-9 number token. Integers are also rational; this reports the smallest exact class. */
enum class G9NumberKind { INTEGER, RATIONAL, IRRATIONAL }

/**
 * Exact rational checks for grade-9 pilots and prototype games.
 * Equivalence uses cross-multiplication. Simplification additionally requires lowest terms.
 * No raw-string match and no floating tolerance.
 */
object G9AnswerPolicy {
    fun classify(token: String): G9NumberKind? {
        val normalized = MathInput.normalize(token)
        if (normalized.isEmpty()) return null
        if (normalized == "π" || normalized == "pi") return G9NumberKind.IRRATIONAL
        radical(normalized)?.let { value ->
            return if (perfectSquare(value)) G9NumberKind.INTEGER else G9NumberKind.IRRATIONAL
        }
        val parsed = parseRational(normalized) ?: return null
        val numerator = if (parsed.second.signum() < 0) parsed.first.negate() else parsed.first
        val denominator = parsed.second.abs()
        val reducedDenominator = denominator.divide(numerator.gcd(denominator))
        return if (reducedDenominator == BigInteger.ONE) G9NumberKind.INTEGER else G9NumberKind.RATIONAL
    }

    /** True when two written fractions name the same rational, including 1/2 and 2/4. */
    fun equivalentFractions(left: String, right: String): Boolean {
        val a = parseFraction(left) ?: return false
        val b = parseFraction(right) ?: return false
        return a.first.multiply(b.second) == b.first.multiply(a.second)
    }

    fun equivalentToFraction(input: String, numerator: Int, denominator: Int): Boolean {
        if (denominator == 0) return false
        val parsed = parseFraction(input) ?: return false
        return parsed.first.multiply(denominator.toBigInteger()) == parsed.second.multiply(numerator.toBigInteger())
    }

    /** Lowest terms with a positive denominator. 2/4 is equivalent to 1/2 and is not reduced. */
    fun isReducedFraction(value: String): Boolean {
        val parsed = parseFraction(value) ?: return false
        return parsed.second.signum() > 0 && parsed.first.gcd(parsed.second) == BigInteger.ONE
    }

    /** Accepts only the positive reduced form of the target fraction. */
    fun simplifiesTo(input: String, numerator: Int, denominator: Int): Boolean {
        if (numerator <= 0 || denominator <= 0 || !isReducedFraction(input)) return false
        val parsed = parseFraction(input) ?: return false
        return parsed.first.signum() > 0 &&
            parsed.first.multiply(denominator.toBigInteger()) == parsed.second.multiply(numerator.toBigInteger())
    }

    /** A prototype round advances only after the current answer is mathematically accepted. */
    fun prototypeRoundMayAdvance(answerAccepted: Boolean) = answerAccepted

    private fun radical(normalized: String): BigInteger? = when {
        normalized.startsWith("√") -> normalized.removePrefix("√").toBigIntegerOrNull()
        normalized.startsWith("sqrt(") && normalized.endsWith(")") ->
            normalized.removePrefix("sqrt(").removeSuffix(")").toBigIntegerOrNull()
        else -> null
    }

    private fun perfectSquare(value: BigInteger): Boolean {
        if (value.signum() < 0 || value.bitLength() > 62) return false
        val number = value.toLong()
        var root = 0L
        while (root <= 100_000 && root * root <= number) {
            if (root * root == number) return true
            root++
        }
        return false
    }

    private fun parseRational(normalized: String): Pair<BigInteger, BigInteger>? {
        parseFraction(normalized)?.let { return it }
        Regex("(-?[0-9]+)\\.([0-9]+)").matchEntire(normalized)?.let { decimal ->
            val scale = BigInteger.TEN.pow(decimal.groupValues[2].length)
            val digits = (decimal.groupValues[1] + decimal.groupValues[2]).toBigIntegerOrNull() ?: return null
            return digits to scale
        }
        Regex("-?[0-9]+").matchEntire(normalized)?.let { integer ->
            return integer.value.toBigInteger() to BigInteger.ONE
        }
        return null
    }

    private fun parseFraction(value: String): Pair<BigInteger, BigInteger>? {
        val normalized = MathInput.normalize(value)
        val fraction = Regex("(-?[0-9]+)/(-?[0-9]+)").matchEntire(normalized) ?: return null
        val denominator = fraction.groupValues[2].toBigIntegerOrNull() ?: return null
        if (denominator.signum() == 0) return null
        val numerator = fraction.groupValues[1].toBigIntegerOrNull() ?: return null
        return numerator to denominator
    }
}
