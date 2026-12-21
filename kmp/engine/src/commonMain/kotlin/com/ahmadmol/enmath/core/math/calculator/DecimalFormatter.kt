package com.ahmadmol.enmath.core.math.calculator

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Decimal display of the calculator. Rounds half up (school rounding) to a number of decimal places. Plain notation for
 * 10⁻⁷ ≤ |x| < 10¹⁵, otherwise scientific `m × 10ⁿ` with the same number of decimals in the mantissa. Digits are
 * Latin (D-007); the minus sign is `−`.
 */
object DecimalFormatter {
    private const val PLAIN_MAX_EXPONENT = 15
    private const val PLAIN_MIN_EXPONENT = -7
    private const val MINUS = "−"
    private val SUPERSCRIPTS = charArrayOf('⁰', '¹', '²', '³', '⁴', '⁵', '⁶', '⁷', '⁸', '⁹')

    data class Formatted(val text: String, val rounded: Boolean)

    fun format(x: BigDecimal, decimals: Int, fixed: Boolean = false): Formatted {
        if (x.signum() == 0) return Formatted(if (fixed && decimals > 0) "0." + "0".repeat(decimals) else "0", false)
        val exponent = x.precision() - x.scale() - 1
        if (exponent in PLAIN_MIN_EXPONENT until PLAIN_MAX_EXPONENT) {
            val r = x.setScale(decimals, RoundingMode.HALF_UP)
            if (r.signum() != 0) return Formatted(sign(r) + plain(r.abs(), fixed), r.compareTo(x) != 0)
        }
        return scientific(x, decimals, fixed)
    }

    private fun scientific(x: BigDecimal, decimals: Int, fixed: Boolean): Formatted {
        var exponent = x.precision() - x.scale() - 1
        var mantissa = x.abs().movePointLeft(exponent).setScale(decimals, RoundingMode.HALF_UP)
        if (mantissa >= BigDecimal.TEN) {
            exponent += 1
            mantissa = x.abs().movePointLeft(exponent).setScale(decimals, RoundingMode.HALF_UP)
        }
        val rounded = mantissa.movePointRight(exponent).compareTo(x.abs()) != 0
        val exp = (if (exponent < 0) "⁻" else "") + kotlin.math.abs(exponent).toString().map { SUPERSCRIPTS[it - '0'] }.joinToString("")
        return Formatted(sign(x) + plain(mantissa, fixed) + " × 10" + exp, rounded)
    }

    private fun sign(x: BigDecimal) = if (x.signum() < 0) MINUS else ""

    private fun plain(abs: BigDecimal, fixed: Boolean): String {
        val v = if (fixed) abs else abs.stripTrailingZeros()
        return if (v.scale() < 0) v.setScale(0).toPlainString() else v.toPlainString()
    }
}
