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

    /** a ∩ b, or null when a boundary cannot be evaluated. */
    fun intersect(a: RealSet, b: RealSet): RealSet? = combine(a, b) { x, y -> x && y }

    /** a − b (ℝ − {1}, ℝ \ {1}), or null when a boundary cannot be evaluated. */
    fun difference(a: RealSet, b: RealSet): RealSet? = combine(a, b) { x, y -> x && !y }

    /** ℝ − a. */
    fun complement(a: RealSet): RealSet? = combine(RealSet.All, a) { x, y -> x && !y }

    /** Points the two sets disagree on, when they differ only at isolated points; null otherwise. */
    fun isolatedDifference(student: RealSet, expected: RealSet): Pair<List<Expr>, List<Expr>>? {
        val marks = marks(student, expected) ?: return null
        val extra = ArrayList<Expr>()
        val missing = ArrayList<Expr>()
        for ((i, m) in marks.withIndex()) {
            val s = contains(student, m.first)
            val e = contains(expected, m.first)
            if (s == e) continue
            // A hole: both sides of the point agree and are inside the same set.
            val left = if (i == 0) m.first.subtract(BigDecimal.ONE) else m.first.add(marks[i - 1].first).divide(BigDecimal(2), MC)
            val right = if (i == marks.size - 1) m.first.add(BigDecimal.ONE) else m.first.add(marks[i + 1].first).divide(BigDecimal(2), MC)
            val isolated = contains(student, left) && contains(expected, left) && contains(student, right) && contains(expected, right)
            if (!isolated) return null
            if (s) extra += m.second else missing += m.second
        }
        if (extra.isEmpty() && missing.isEmpty()) return null
        // Everything else must agree (between the marks).
        if (compare(SetCompare.withPoints(student, extra, missing), expected) != SetRelation.EQUAL) return null
        return extra to missing
    }

    private fun withPoints(s: RealSet, remove: List<Expr>, add: List<Expr>): RealSet {
        val removed = if (remove.isEmpty()) s else difference(s, RealSet.Finite(remove)) ?: s
        return if (add.isEmpty()) removed else union(removed, RealSet.Finite(add))
    }

    /** Sorted distinct boundaries of both sets, with an exact value for each; null when one cannot be evaluated. */
    private fun marks(a: RealSet, b: RealSet): List<Pair<BigDecimal, Expr>>? {
        fun exprs(s: RealSet): List<Expr> = when (s) {
            RealSet.Empty, RealSet.All -> emptyList()
            is RealSet.Finite -> s.values
            is RealSet.Union -> s.points + s.intervals.flatMap { iv ->
                listOfNotNull((iv.low as? Bound.Finite)?.value, (iv.high as? Bound.Finite)?.value)
            }
        }
        val all = (exprs(a) + exprs(b)).map { e -> (value(e) ?: return null) to e }.sortedBy { it.first }
        val out = ArrayList<Pair<BigDecimal, Expr>>()
        for (p in all) if (out.isEmpty() || p.first.subtract(out.last().first).abs() > TOL) out += p
        return out
    }

    /**
     * The set of x where [op] (membership in [a], membership in [b]) holds. Both sets are finite unions of intervals
     * and points, so membership is constant between consecutive boundaries: probing each boundary and each gap
     * decides the result exactly. Boundaries keep their exact values.
     */
    private fun combine(a: RealSet, b: RealSet, op: (Boolean, Boolean) -> Boolean): RealSet? {
        val m = marks(a, b) ?: return null
        fun inside(x: BigDecimal) = op(contains(a, x), contains(b, x))
        if (m.isEmpty()) return if (inside(BigDecimal.ZERO)) RealSet.All else RealSet.Empty
        val k = m.size
        val gap = (0..k).map { i ->
            val x = when (i) {
                0 -> m[0].first.subtract(BigDecimal.ONE)
                k -> m[k - 1].first.add(BigDecimal.ONE)
                else -> m[i - 1].first.add(m[i].first).divide(BigDecimal(2), MC)
            }
            inside(x)
        }
        val point = m.map { inside(it.first) }
        val intervals = ArrayList<Interval>()
        val points = ArrayList<Expr>()
        var start: Bound? = if (gap[0]) Bound.NegInf else null
        for (j in 0 until k) {
            val v = m[j].second
            val next = gap[j + 1]
            if (start != null) {
                when {
                    point[j] && next -> Unit
                    point[j] -> {
                        intervals += Interval(start, Bound.Finite(v, true))
                        start = null
                    }
                    else -> {
                        intervals += Interval(start, Bound.Finite(v, false))
                        start = if (next) Bound.Finite(v, false) else null
                    }
                }
            } else {
                when {
                    point[j] && next -> start = Bound.Finite(v, true)
                    point[j] -> points += v
                    next -> start = Bound.Finite(v, false)
                }
            }
        }
        if (start != null) intervals += Interval(start, Bound.PosInf)
        return when {
            intervals.isEmpty() && points.isEmpty() -> RealSet.Empty
            intervals.isEmpty() -> RealSet.Finite(points)
            points.isEmpty() && intervals.size == 1 && intervals[0].low == Bound.NegInf && intervals[0].high == Bound.PosInf -> RealSet.All
            else -> RealSet.Union(intervals, points)
        }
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
