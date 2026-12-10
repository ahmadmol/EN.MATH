package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.ceil
import kotlin.math.floor

/** The function or question is outside what the graph package decides exactly; [key] is in the `graph` bundle. */
internal class GraphUnsupported(val key: String, val args: Map<String, String> = emptyMap()) : RuntimeException(key)

/**
 * Domain of f (مجموعة التعريف) from the raw expression, which keeps every subexpression of the input:
 * denominators ≠ 0, even roots ≥ 0, ln/log arguments > 0, asin/acos arguments in [−1, 1], real powers with a
 * positive base, tan and cot away from their poles. Each condition g ⋄ 0 is solved exactly by [Zeros]; the sign
 * between consecutive zeros is read at one point, and every zero is tested exactly.
 */
internal object DomainFinder {
    enum class Kind { POSITIVE, NON_NEGATIVE, NON_ZERO }

    data class Condition(val g: Expr, val kind: Kind)

    private val MC = MathContext(50)
    private val EPS = BigDecimal("1e-30")

    fun conditions(f: Expr, v: String): List<Condition> {
        val out = LinkedHashSet<Condition>()
        collect(f, v, out)
        return out.toList()
    }

    private fun collect(e: Expr, v: String, out: MutableSet<Condition>) {
        if (!e.contains(v)) return
        when (e) {
            is Expr.Num, is Expr.Const, is Expr.Var -> Unit
            is Expr.Add -> e.terms.forEach { collect(it, v, out) }
            is Expr.Mul -> e.factors.forEach { collect(it, v, out) }
            is Expr.Pow -> {
                collect(e.base, v, out)
                collect(e.exp, v, out)
                val q = (e.exp as? Expr.Num)?.value
                when {
                    q != null -> if (e.base.contains(v)) {
                        if (!q.isInteger && !q.den.testBit(0)) {
                            out += Condition(e.base, if (q.signum < 0) Kind.POSITIVE else Kind.NON_NEGATIVE)
                        } else if (q.signum < 0) {
                            out += Condition(e.base, Kind.NON_ZERO)
                        }
                    }
                    e.base == Expr.E -> Unit
                    e.base.contains(v) -> out += Condition(e.base, Kind.POSITIVE)
                    (Evaluator.evalOrNull(e.base)?.signum() ?: 0) <= 0 -> throw GraphUnsupported("graph.unsupported.domain")
                }
            }
            is Expr.Fn -> {
                e.args.forEach { collect(it, v, out) }
                val a = e.arg
                when (e.fn) {
                    Func.LN, Func.LOG -> out += Condition(a, Kind.POSITIVE)
                    Func.ASIN, Func.ACOS -> {
                        out += Condition(Simplifier.sub(Expr.ONE, Simplifier.simplify(a)), Kind.NON_NEGATIVE)
                        out += Condition(Simplifier.add(Expr.ONE, Simplifier.simplify(a)), Kind.NON_NEGATIVE)
                    }
                    Func.TAN -> out += Condition(Expr.Fn(Func.COS, listOf(a)), Kind.NON_ZERO)
                    Func.COT -> out += Condition(Expr.Fn(Func.SIN, listOf(a)), Kind.NON_ZERO)
                    Func.FACT, Func.NCR, Func.NPR, Func.LOG_BASE -> throw GraphUnsupported(
                        "graph.unsupported.function",
                        mapOf(
                            "fn" to e.fn.id
                        )
                    )
                    else -> Unit
                }
            }
        }
    }

    /** Exact boundary points of the conditions and the periodic exclusions; throws when a condition is not solvable. */
    fun boundaries(conds: List<Condition>, v: String): Pair<List<Root>, List<PeriodicExclusion>> {
        val points = ArrayList<Root>()
        val periodic = LinkedHashSet<PeriodicExclusion>()
        for (c in conds) {
            val g = Simplifier.simplify(c.g)
            val zeros = Zeros.exact(g, v)
            if (zeros != null) {
                points += zeros
                continue
            }
            val p = if (c.kind == Kind.NON_ZERO) periodicZeros(g, v) else null
            if (p != null) periodic += p else throw GraphUnsupported("graph.unsupported.domain")
        }
        return points.sortedBy { it.value } to periodic.toList()
    }

    /** Zeros of c·sin(αx + β) or c·cos(αx + β) (α, β constants) as x = base + k·period. */
    fun periodicZeros(g: Expr, v: String): PeriodicExclusion? {
        val factors = (g as? Expr.Mul)?.factors ?: listOf(g)
        val trig = factors.filter { it.contains(v) }.singleOrNull() as? Expr.Fn ?: return null
        if (trig.fn != Func.SIN && trig.fn != Func.COS) return null
        val c = Algebra.coefficients(trig.arg, v) ?: return null
        if (c.size != 2 || c.any { it.contains(v) }) return null
        val alpha = c[1]
        val alphaValue = Evaluator.evalOrNull(alpha)?.toDouble() ?: return null
        if (alphaValue == 0.0) return null
        val shift = if (trig.fn == Func.SIN) Expr.ZERO else Simplifier.mul(Expr.HALF, Expr.PI)
        val period = Simplifier.simplify(Simplifier.div(Expr.PI, Simplifier.apply(Func.ABS, listOf(alpha))))
        var base = Simplifier.simplify(Simplifier.div(Simplifier.sub(shift, c[0]), alpha))
        val periodValue = Evaluator.eval(period).toDouble()
        val k = floor((Evaluator.eval(base).toDouble() / periodValue) + 1e-12)
        if (k !=
            0.0
        ) {
            base = Simplifier.sub(base, Simplifier.mul(Expr.Num(com.ahmadmol.enmath.core.math.number.Rational.of(k.toLong())), period))
        }
        return PeriodicExclusion(base, period)
    }

    /** The periodic points base + k·period inside [lo, hi]. */
    fun periodicPoints(p: PeriodicExclusion, lo: Double, hi: Double): List<Root> {
        val b = Evaluator.eval(p.base).toDouble()
        val t = Evaluator.eval(p.period).toDouble()
        val k0 = ceil((lo - b) / t - 1e-9).toLong()
        val k1 = floor((hi - b) / t + 1e-9).toLong()
        if (k1 - k0 > 10_000) throw GraphUnsupported("graph.unsupported.domain")
        return (k0..k1).map { k ->
            val e = Simplifier.add(p.base, Simplifier.mul(Expr.Num(com.ahmadmol.enmath.core.math.number.Rational.of(k)), p.period))
            Root(e, b + k * t)
        }
    }

    /** All conditions hold at the exact point [x]. */
    fun holdsAt(conds: List<Condition>, v: String, x: Expr): Boolean = conds.all { c ->
        val g = try {
            Simplifier.simplify(c.g.substitute(v, x))
        } catch (_: ArithmeticException) {
            return false
        }
        val sign = when {
            g is Expr.Num -> g.value.signum
            else -> {
                val value = Evaluator.evalOrNull(g, mc = MC) ?: return false
                if (value.abs() < EPS) 0 else value.signum()
            }
        }
        when (c.kind) {
            Kind.POSITIVE -> sign > 0
            Kind.NON_NEGATIVE -> sign >= 0
            Kind.NON_ZERO -> sign != 0
        }
    }

    /** All conditions hold at a generic numeric point (not a boundary), and f has a value there. */
    fun holdsNear(conds: List<Condition>, f: Expr, v: String, x: BigDecimal): Boolean {
        val env = mapOf(v to x)
        if (Evaluator.evalOrNull(f, env, MC) == null) return false
        return conds.all { c ->
            val g = Evaluator.evalOrNull(c.g, env, MC) ?: return false
            when (c.kind) {
                Kind.POSITIVE -> g.signum() > 0
                Kind.NON_NEGATIVE -> g.signum() >= 0
                Kind.NON_ZERO -> g.abs() > EPS
            }
        }
    }

    fun find(f: Expr, v: String, window: Pair<Expr, Expr>? = null): FunctionDomain {
        val conds = conditions(f, v)
        val (rawPoints, periodic) = boundaries(conds, v)
        val lo = window?.first?.let { Evaluator.eval(it).toDouble() }
        val hi = window?.second?.let { Evaluator.eval(it).toDouble() }
        if (lo != null && hi != null && lo >= hi) throw GraphUnsupported("graph.unsupported.domain")
        val inner = rawPoints + if (window != null) periodic.flatMap { periodicPoints(it, lo!!, hi!!) } else emptyList()
        val points = dedupe(inner.filter { (lo == null || it.value > lo + 1e-12) && (hi == null || it.value < hi - 1e-12) })
        val allConds = if (window == null) {
            conds.filter { c -> periodic.isEmpty() || !isTrigCondition(c, v) }
        } else {
            conds
        }
        val set = assemble(f, v, allConds, points, window?.let { Root(it.first, lo!!) to Root(it.second, hi!!) })
        return FunctionDomain(set, if (window == null) periodic else emptyList())
    }

    private fun isTrigCondition(c: Condition, v: String): Boolean =
        c.kind == Kind.NON_ZERO && periodicZeros(Simplifier.simplify(c.g), v) != null

    private fun dedupe(rs: List<Root>): List<Root> {
        val out = ArrayList<Root>()
        for (r in rs.sortedBy { it.value }) {
            val same =
                out.lastOrNull()?.let { kotlin.math.abs(it.value - r.value) <= 1e-12 * maxOf(1.0, kotlin.math.abs(r.value)) } ?: false
            if (!same) out += r
        }
        return out
    }

    private sealed interface Piece {
        val defined: Boolean

        data class Point(val root: Root, override val defined: Boolean) : Piece
        data class Gap(val low: Root?, val high: Root?, override val defined: Boolean) : Piece
    }

    private fun sample(low: Root?, high: Root?): BigDecimal = when {
        low == null && high == null -> BigDecimal("0.4142135623")
        low == null -> BigDecimal(high!!.value - 1.0 - kotlin.math.abs(high.value) * 0.5)
        high == null -> BigDecimal(low.value + 1.0 + kotlin.math.abs(low.value) * 0.5)
        else -> BigDecimal(low.value + (high.value - low.value) * 0.4142135623)
    }

    private fun assemble(f: Expr, v: String, conds: List<Condition>, points: List<Root>, ends: Pair<Root, Root>?): RealSet {
        val pieces = ArrayList<Piece>()
        fun gap(a: Root?, b: Root?) = Piece.Gap(a, b, holdsNear(conds, f, v, sample(a, b)))
        fun point(r: Root) = Piece.Point(r, holdsAt(conds, v, r.exact!!))
        if (ends != null) pieces += point(ends.first)
        var previous: Root? = ends?.first
        for (p in points) {
            pieces += gap(previous, p)
            pieces += point(p)
            previous = p
        }
        pieces += gap(previous, ends?.second)
        if (ends != null) pieces += point(ends.second)

        val intervals = ArrayList<Interval>()
        val isolated = ArrayList<Expr>()
        var i = 0
        while (i < pieces.size) {
            if (!pieces[i].defined) {
                i++
                continue
            }
            var j = i
            while (j + 1 < pieces.size && pieces[j + 1].defined) j++
            val first = pieces[i]
            val last = pieces[j]
            if (i == j && first is Piece.Point) {
                isolated += first.root.exact!!
            } else {
                val low = when (first) {
                    is Piece.Point -> Bound.Finite(first.root.exact!!, true)
                    is Piece.Gap -> first.low?.let { Bound.Finite(it.exact!!, false) } ?: Bound.NegInf
                }
                val high = when (last) {
                    is Piece.Point -> Bound.Finite(last.root.exact!!, true)
                    is Piece.Gap -> last.high?.let { Bound.Finite(it.exact!!, false) } ?: Bound.PosInf
                }
                intervals += Interval(low, high)
            }
            i = j + 1
        }
        return when {
            intervals.isEmpty() && isolated.isEmpty() -> RealSet.Empty
            isolated.isEmpty() && intervals.singleOrNull()?.let { it.low == Bound.NegInf && it.high == Bound.PosInf } == true -> RealSet.All
            intervals.isEmpty() -> RealSet.Finite(isolated)
            else -> RealSet.Union(intervals, isolated)
        }
    }
}
