package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement

/**
 * Solving method the caller may ask for. Null lets the solver pick the method the textbook uses for the shape:
 * factoring for `ax² + bx = 0`, `ax² + c = 0`, perfect squares and products; the discriminant otherwise; the
 * substitution `t = x²` for biquadratic equations; substitution for 2×2 systems; elimination for 3×3 systems.
 */
enum class Method(val id: String) {
    DISCRIMINANT("discriminant"),
    FACTORING("factoring"),
    CANONICAL_FORM("canonical_form"),
    SUBSTITUTION("substitution"),
    ELIMINATION("elimination");

    companion object {
        fun of(id: String?): Method? = if (id.isNullOrBlank()) null else entries.firstOrNull { it.id == id || it.name == id }
    }
}

/**
 * A verified answer with the data a screen needs besides the steps: the sign table of an inequality and the
 * domain (مجموعة التعريف) when the problem had conditions.
 */
data class Solution(val answer: Statement, val signTable: SignTable? = null, val domain: RealSet? = null)

enum class Sign(val symbol: String) { PLUS("+"), MINUS("−") }

/** What a row shows under a critical point: nothing, 0, or the double bar ‖ of a forbidden value. */
enum class Mark(val symbol: String) { NONE(""), ZERO("0"), UNDEFINED("‖") }

/**
 * One row of a sign table: [signs] has one entry per interval (critical points + 1), [marks] one entry per
 * critical point. [factor] is the expression of the row (a factor, raised to [exponent]); [denominator] is true
 * for factors of the denominator.
 */
data class SignRow(val factor: Expr, val exponent: Int, val denominator: Boolean, val signs: List<Sign>, val marks: List<Mark>) {
    fun label(): String {
        val base = ExprPrinter.unicode(factor)
        return if (exponent == 1) base else ExprPrinter.unicode(Expr.Pow(factor, Expr.num(exponent)))
    }
}

/**
 * جدول الإشارات of a product or quotient of linear and quadratic factors, as data for the UI: the critical
 * points in increasing order (exact values), one row per factor and the result row with the zeros (0) and the
 * forbidden values (‖). Built and verified by [SignTables.of].
 */
data class SignTable(val variable: String, val expression: Expr, val points: List<Expr>, val rows: List<SignRow>, val result: SignRow) {
    val zeros: List<Expr> get() = points.filterIndexed { i, _ -> result.marks[i] == Mark.ZERO }
    val forbidden: List<Expr> get() = points.filterIndexed { i, _ -> result.marks[i] == Mark.UNDEFINED }

    /** Plain-text rendering (tests, logs, screen readers fall back to it). */
    fun text(): String {
        val head = listOf(variable, "−∞") + points.map { ExprPrinter.unicode(it) } + "+∞"
        val lines = (rows + result).map { r ->
            val cells = ArrayList<String>()
            for (i in r.signs.indices) {
                cells += r.signs[i].symbol
                if (i < r.marks.size) cells += r.marks[i].symbol.ifEmpty { "|" }
            }
            r.label() + " : " + cells.joinToString(" ")
        }
        return (listOf(head.joinToString(" ")) + lines).joinToString("\n")
    }
}
