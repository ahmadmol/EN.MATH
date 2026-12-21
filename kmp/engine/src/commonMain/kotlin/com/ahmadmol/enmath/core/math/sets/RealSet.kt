package com.ahmadmol.enmath.core.math.sets

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import java.math.BigDecimal

/** End of an interval: a finite exact value (open or closed) or ±∞. */
sealed interface Bound {
    data class Finite(val value: Expr, val closed: Boolean) : Bound
    data object NegInf : Bound
    data object PosInf : Bound
}

data class Interval(val low: Bound, val high: Bound) {
    /**
     * Membership; a value within [tolerance] of a finite end counts as that end (open or closed), so an end such
     * as 23/12 or √2 evaluated at another precision than [x] is still read correctly.
     */
    fun contains(x: BigDecimal, tolerance: BigDecimal = BigDecimal.ZERO): Boolean {
        val okLow = when (low) {
            Bound.NegInf -> true
            Bound.PosInf -> false
            is Bound.Finite -> Evaluator.eval(low.value).let { if ((x - it).abs() <= tolerance) low.closed else x > it }
        }
        val okHigh = when (high) {
            Bound.PosInf -> true
            Bound.NegInf -> false
            is Bound.Finite -> Evaluator.eval(high.value).let { if ((x - it).abs() <= tolerance) high.closed else x < it }
        }
        return okLow && okHigh
    }

    /** French/Syrian notation: `]1, 3]`, `]−∞, 2[`. */
    fun text(): String {
        val l = when (low) {
            Bound.NegInf -> "]−∞"
            Bound.PosInf -> "]+∞"
            is Bound.Finite -> (if (low.closed) "[" else "]") + ExprPrinter.unicode(low.value)
        }
        val h = when (high) {
            Bound.PosInf -> "+∞["
            Bound.NegInf -> "−∞["
            is Bound.Finite -> ExprPrinter.unicode(high.value) + if (high.closed) "]" else "["
        }
        return "$l, $h"
    }
}

/**
 * A subset of ℝ as students write solution sets: a finite set `{−1, 3}`, a union of intervals, ∅ or ℝ.
 * Values are exact expressions in canonical form.
 */
sealed interface RealSet {
    data object Empty : RealSet
    data object All : RealSet
    data class Finite(val values: List<Expr>) : RealSet
    data class Union(val intervals: List<Interval>, val points: List<Expr> = emptyList()) : RealSet

    fun contains(x: BigDecimal, tolerance: BigDecimal = BigDecimal("1e-30")): Boolean = when (this) {
        Empty -> false
        All -> true
        is Finite -> values.any { (Evaluator.eval(it) - x).abs() <= tolerance }
        is Union -> intervals.any { it.contains(x, tolerance) } || points.any { (Evaluator.eval(it) - x).abs() <= tolerance }
    }

    fun text(): String = when (this) {
        Empty -> "∅"
        All -> "ℝ"
        is Finite -> values.joinToString(", ", "{", "}") { ExprPrinter.unicode(it) }
        is Union -> (intervals.map { it.text() } + points.map { "{" + ExprPrinter.unicode(it) + "}" }).joinToString(" ∪ ")
    }
}
