package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** How two subsets of ℝ differ. */
enum class SetRelation {
    EQUAL,

    /** Same pieces, but at least one endpoint included in one set and excluded in the other (bracket error). */
    ENDPOINTS_ONLY,

    /** The student's set is strictly inside the expected one (solutions missing). */
    SUBSET,

    /** The student's set strictly contains the expected one (extra solutions). */
    SUPERSET,

    /** Overlapping but neither inside the other. */
    OVERLAP,
    DISJOINT
}

/**
 * Exact comparison of finite unions of intervals and points. Endpoints are exact expressions evaluated at 50 digits;
 * values closer than 1e-30 are the same boundary. The sets are compared at every boundary and between boundaries,
 * which decides equality completely for such sets.
 */
object SetCompare {
    private val MC = MathContext(50, RoundingMode.HALF_EVEN)
    private val TOL = BigDecimal("1e-30")

    fun equal(a: RealSet, b: RealSet): Boolean = compare(a, b) == SetRelation.EQUAL

    /** Relation of [student] to [expected]. */
    fun compare(student: RealSet, expected: RealSet): SetRelation {
        val marks = merge(boundaries(student) + boundaries(expected))
        val probes = ArrayList<Pair<BigDecimal, Boolean>>() // (x, is a boundary)
        if (marks.isEmpty()) {
            probes += BigDecimal.ZERO to false
        } else {
            probes += marks.first().subtract(BigDecimal.ONE) to false
            for ((i, m) in marks.withIndex()) {
                probes += m to true
                if (i + 1 < marks.size) probes += m.add(marks[i + 1]).divide(BigDecimal(2), MC) to false
            }
            probes += marks.last().add(BigDecimal.ONE) to false
        }
        var onlyS = false
        var onlyE = false
        var both = false
        var gapDiffers = false
        for ((x, boundary) in probes) {
            val s = contains(student, x)
            val e = contains(expected, x)
            if (s && e) both = true
            if (s && !e) onlyS = true
            if (e && !s) onlyE = true
            if (s != e && !boundary) gapDiffers = true
        }
        return when {
            !onlyS && !onlyE -> SetRelation.EQUAL
            !gapDiffers && hasInterval(student) && hasInterval(expected) -> SetRelation.ENDPOINTS_ONLY
            onlyE && !onlyS -> SetRelation.SUBSET
            onlyS && !onlyE -> SetRelation.SUPERSET
            both -> SetRelation.OVERLAP
            else -> SetRelation.DISJOINT
        }
    }

    private fun hasInterval(s: RealSet) = s == RealSet.All || s is RealSet.Union && s.intervals.isNotEmpty()

    private fun value(e: Expr): BigDecimal? = Evaluator.evalOrNull(e, emptyMap(), MC)

    private fun boundaries(s: RealSet): List<BigDecimal> = when (s) {
        RealSet.Empty, RealSet.All -> emptyList()
        is RealSet.Finite -> s.values.mapNotNull(::value)
        is RealSet.Union -> s.points.mapNotNull(::value) + s.intervals.flatMap { iv ->
            listOfNotNull((iv.low as? Bound.Finite)?.value?.let(::value), (iv.high as? Bound.Finite)?.value?.let(::value))
        }
    }

    private fun merge(xs: List<BigDecimal>): List<BigDecimal> {
        val out = ArrayList<BigDecimal>()
        for (x in xs.sorted()) if (out.isEmpty() || x.subtract(out.last()).abs() > TOL) out += x
        return out
    }

    private fun same(a: BigDecimal, b: BigDecimal) = a.subtract(b).abs() <= TOL

    /** Membership with tolerance at the boundaries. */
    fun contains(s: RealSet, x: BigDecimal): Boolean = when (s) {
        RealSet.Empty -> false
        RealSet.All -> true
        is RealSet.Finite -> s.values.any { v -> value(v)?.let { same(it, x) } == true }
        is RealSet.Union -> s.points.any { v -> value(v)?.let { same(it, x) } == true } || s.intervals.any { inInterval(it, x) }
    }

    private fun inInterval(iv: Interval, x: BigDecimal): Boolean {
        val okLow = when (val l = iv.low) {
            Bound.NegInf -> true
            Bound.PosInf -> false
            is Bound.Finite -> value(l.value)?.let { v -> if (same(v, x)) l.closed else x > v } ?: false
        }
        val okHigh = when (val h = iv.high) {
            Bound.PosInf -> true
            Bound.NegInf -> false
            is Bound.Finite -> value(h.value)?.let { v -> if (same(v, x)) h.closed else x < v } ?: false
        }
        return okLow && okHigh
    }

    /** Values of a finite set as exact expressions, or null when the set is not finite. */
    fun finiteValues(s: RealSet): List<Expr>? = when (s) {
        RealSet.Empty -> emptyList()
        is RealSet.Finite -> s.values
        is RealSet.Union -> if (s.intervals.isEmpty()) s.points else null
        RealSet.All -> null
    }

    /** Union of two sets as written (no merging needed: comparisons work on membership). */
    fun union(a: RealSet, b: RealSet): RealSet {
        fun parts(s: RealSet): Pair<List<Interval>, List<Expr>> = when (s) {
            RealSet.Empty -> emptyList<Interval>() to emptyList()
            RealSet.All -> listOf(Interval(Bound.NegInf, Bound.PosInf)) to emptyList()
            is RealSet.Finite -> emptyList<Interval>() to s.values
            is RealSet.Union -> s.intervals to s.points
        }
        val (ia, pa) = parts(a)
        val (ib, pb) = parts(b)
        val points = (pa + pb).distinct()
        return when {
            ia.isEmpty() && ib.isEmpty() -> if (points.isEmpty()) RealSet.Empty else RealSet.Finite(points)
            else -> RealSet.Union(ia + ib, points)
        }
    }
}
