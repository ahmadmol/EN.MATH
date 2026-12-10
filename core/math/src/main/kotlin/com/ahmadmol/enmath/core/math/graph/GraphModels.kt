package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.RealSet
import java.util.Locale

/** x ≠ base + k·period for every integer k (zeros of cos in tan x, of sin in cot x or 1/sin x). */
data class PeriodicExclusion(val base: Expr, val period: Expr) {
    fun text(): String = "x ≠ " + ExprPrinter.unicode(base) + if (period == Expr.PI) " + kπ" else " + k·" + ExprPrinter.unicode(period)
}

/**
 * Domain (مجموعة التعريف) of a function: [set] minus the [periodic] exclusions. When the study was asked on an
 * interval, [set] is already restricted to it and the periodic points inside it are removed from [set].
 */
data class FunctionDomain(val set: RealSet, val periodic: List<PeriodicExclusion> = emptyList()) {
    fun text(): String = set.text() + periodic.joinToString("") { " ، " + it.text() }

    /** Keyboard form for golden files: `]-oo,2[ U ]2,+oo[`, `R`, `{0}`, values in SymPy syntax. */
    fun signature(): String = when (val s = set) {
        RealSet.Empty -> "EMPTY"
        RealSet.All -> "R"
        is RealSet.Finite -> s.values.joinToString(" U ") { "{" + ExprPrinter.sympy(it) + "}" }
        is RealSet.Union -> (
            s.intervals.map { i ->
                val l = when (val b = i.low) {
                    Bound.NegInf -> "]-oo"
                    Bound.PosInf -> "]+oo"
                    is Bound.Finite -> (if (b.closed) "[" else "]") + ExprPrinter.sympy(b.value)
                }
                val h = when (val b = i.high) {
                    Bound.PosInf -> "+oo["
                    Bound.NegInf -> "-oo["
                    is Bound.Finite -> ExprPrinter.sympy(b.value) + if (b.closed) "]" else "["
                }
                "$l,$h"
            } + s.points.map { "{" + ExprPrinter.sympy(it) + "}" }
            ).joinToString(" U ")
    } + periodic.joinToString("") { " \\ {" + ExprPrinter.sympy(it.base) + "+k*" + ExprPrinter.sympy(it.period) + "}" }
}

/** An abscissa in the variation table or of a point: exact when [exact] is set, otherwise numeric (approximate). */
sealed interface XValue {
    data object MinusInfinity : XValue
    data object PlusInfinity : XValue
    data class At(val exact: Expr?, val approx: Double) : XValue

    fun text(): String = when (this) {
        MinusInfinity -> "−∞"
        PlusInfinity -> "+∞"
        is At -> exact?.let(ExprPrinter::unicode) ?: approxText(approx)
    }

    fun signature(): String = when (this) {
        MinusInfinity -> "-oo"
        PlusInfinity -> "+oo"
        is At -> exact?.let(ExprPrinter::sympy) ?: ("~" + String.format(Locale.ROOT, "%.9g", approx))
    }
}

/** A value of f in the table: exact, approximate, ±∞ (a limit), or undetermined (not shown, R-PRD-03). */
sealed interface YValue {
    data object PlusInfinity : YValue
    data object MinusInfinity : YValue
    data class Exact(val value: Expr) : YValue
    data class Approx(val value: Double) : YValue
    data object Undetermined : YValue

    fun text(): String = when (this) {
        PlusInfinity -> "+∞"
        MinusInfinity -> "−∞"
        is Exact -> ExprPrinter.unicode(value)
        is Approx -> approxText(value)
        Undetermined -> "?"
    }

    fun signature(): String = when (this) {
        PlusInfinity -> "+oo"
        MinusInfinity -> "-oo"
        is Exact -> ExprPrinter.sympy(value)
        is Approx -> "~" + String.format(Locale.ROOT, "%.9g", value)
        Undetermined -> "?"
    }
}

internal fun approxText(v: Double): String = "≈ " + String.format(Locale.ROOT, "%.4f", v).trimEnd('0').trimEnd('.').replace("-", "−")

enum class DerivativeMark { NONE, ZERO, UNDEFINED }

enum class ExtremumKind { MAXIMUM, MINIMUM }

enum class Variation { INCREASING, DECREASING, CONSTANT, OUTSIDE_DOMAIN }

/**
 * A column of the variation table: a boundary of the domain, a critical point, a point where f′ is not defined, or
 * ±∞. [value] is f(x) when x is in the domain, or the limit at ±∞. [leftLimit] / [rightLimit] are the one-sided
 * limits at a point outside the domain (forbidden value, open end).
 */
data class TableColumn(
    val x: XValue,
    val value: YValue?,
    val leftLimit: YValue? = null,
    val rightLimit: YValue? = null,
    val derivative: DerivativeMark = DerivativeMark.NONE,
    val extremum: ExtremumKind? = null
)

/** Between two consecutive columns: the sign of f′ (+1, −1, 0) and the arrow of f. */
data class TableInterval(val derivativeSign: Int, val variation: Variation)

/** جدول التغيرات as data: columns.size == intervals.size + 1. */
data class VariationTable(val variable: String, val columns: List<TableColumn>, val intervals: List<TableInterval>) {
    init {
        require(columns.size == intervals.size + 1) { "a table has one interval between two columns" }
    }

    /**
     * Compact keyboard form for golden files and the SymPy oracle, e.g.
     * `x=-oo: lim=-oo | + | x=-1: f=2 f'=0 max | - | x=1: f=-2 f'=0 min | + | x=+oo: lim=+oo`.
     */
    fun signature(): String {
        val parts = ArrayList<String>()
        columns.forEachIndexed { i, c ->
            val bits = ArrayList<String>()
            val infinite = c.x == XValue.MinusInfinity || c.x == XValue.PlusInfinity
            c.value?.let { bits += (if (infinite) "lim=" else "f=") + it.signature() }
            c.leftLimit?.let { bits += "lim-=" + it.signature() }
            c.rightLimit?.let { bits += "lim+=" + it.signature() }
            if (c.derivative == DerivativeMark.ZERO) bits += "f'=0"
            if (c.derivative == DerivativeMark.UNDEFINED) bits += "f'=undef"
            c.extremum?.let { bits += if (it == ExtremumKind.MAXIMUM) "max" else "min" }
            parts += "x=" + c.x.signature() + ": " + bits.joinToString(" ")
            if (i < intervals.size) {
                val t = intervals[i]
                parts += when (t.variation) {
                    Variation.OUTSIDE_DOMAIN -> "out"
                    Variation.CONSTANT -> "0"
                    Variation.INCREASING -> "+"
                    Variation.DECREASING -> "-"
                }
            }
        }
        return parts.joinToString(" | ")
    }
}

enum class Side { MINUS_INFINITY, PLUS_INFINITY }

/**
 * Asymptote of the curve. [position] tells whether the curve is above (+1) or below (−1) a horizontal or oblique
 * asymptote near that side, 0 when it is not known or alternates.
 */
sealed interface Asymptote {
    data class Vertical(val x: Expr) : Asymptote
    data class Horizontal(val y: Expr, val side: Side, val position: Int) : Asymptote
    data class Oblique(val slope: Expr, val intercept: Expr, val side: Side, val position: Int) : Asymptote

    fun signature(): String = when (this) {
        is Vertical -> "V:" + ExprPrinter.sympy(x)
        is Horizontal -> "H" + sideSign(side) + ":" + ExprPrinter.sympy(y)
        is Oblique -> "O" + sideSign(side) + ":" + ExprPrinter.sympy(slope) + "," + ExprPrinter.sympy(intercept)
    }

    private fun sideSign(s: Side) = if (s == Side.PLUS_INFINITY) "+" else "-"
}

/** A point of the curve; exact coordinates when [x] / [y] are exact. */
data class CurvePoint(val x: XValue.At, val y: YValue) {
    val isExact: Boolean get() = x.exact != null && y is YValue.Exact

    fun text(): String = "(" + x.text() + ", " + y.text() + ")"

    fun signature(): String = x.signature() + "," + y.signature()
}

data class Extremum(val point: CurvePoint, val kind: ExtremumKind)

/**
 * Study of a function (دراسة التابع): domain, derivative, variation table, asymptotes, intercepts with the axes,
 * local extrema and inflection points. [approximate] is true when some abscissa was found numerically (labelled
 * approximate in the UI); [complete] is false when some limit could not be determined and is left out.
 */
data class Study(
    val function: Expr,
    val variable: String,
    val domain: FunctionDomain,
    val derivative: Expr,
    val table: VariationTable,
    val asymptotes: List<Asymptote>,
    val yIntercept: CurvePoint?,
    val xIntercepts: List<CurvePoint>,
    val extrema: List<Extremum>,
    val inflections: List<CurvePoint>,
    val approximate: Boolean,
    val complete: Boolean
) {
    /** The study written out line by line (domain, limits, asymptotes, derivative, variations, extrema, points). */
    fun explanation(): List<com.ahmadmol.enmath.core.math.i18n.Message> = StudyText.lines(this)
}
