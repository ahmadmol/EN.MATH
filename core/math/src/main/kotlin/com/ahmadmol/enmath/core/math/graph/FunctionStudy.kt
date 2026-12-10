package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.calculus.Derivative
import com.ahmadmol.enmath.core.math.calculus.NotDifferentiableException
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs

/**
 * Function study (دراسة التابع, E03 step 7) for the Baccalaureate: domain, limits at the ends of the domain,
 * asymptotes, derivative, variation table, extrema, intercepts and inflection points.
 *
 * Exact wherever the engine can decide (rational functions, polynomials, the curriculum's e^x and ln x forms);
 * abscissas that need numeric solving are labelled approximate. Every limit is cross-checked numerically and the sign
 * of f′ is checked at several points of each interval; what cannot be verified is left out (a limit becomes
 * [YValue.Undetermined]) or the study returns [Outcome.Unsupported] with a message from the `graph` bundle (R-PRD-03).
 */
object FunctionStudy {
    private const val SEARCH = 100.0
    private const val SAMPLES = 4000
    private val MC = MathContext(50)
    private val ZERO_EPS = BigDecimal("1e-25")
    private val TOUCH_EPS = BigDecimal("1e-40")
    private val parser = MathParser()

    fun study(text: String, variable: String = "x", interval: Pair<String, String>? = null): Outcome<Study> {
        val f = parse(text) ?: return unsupported("graph.unsupported.not_a_function")
        val window = interval?.let { (a, b) ->
            val lo = parse(a) ?: return unsupported("graph.unsupported.not_a_function")
            val hi = parse(b) ?: return unsupported("graph.unsupported.not_a_function")
            Simplifier.simplify(lo) to Simplifier.simplify(hi)
        }
        return study(f, variable, window)
    }

    /** Domain only (for the graph screen's header and the sampler's breaks). */
    fun domain(f: Expr, variable: String = "x", window: Pair<Expr, Expr>? = null): Outcome<FunctionDomain> = guard {
        checkVariables(f, variable)
        Outcome.Solved(DomainFinder.find(f, variable, window), emptyList(), "graph.domain")
    }

    fun study(f: Expr, variable: String = "x", window: Pair<Expr, Expr>? = null): Outcome<Study> = guard {
        checkVariables(f, variable)
        val domain = DomainFinder.find(f, variable, window)
        if (domain.set == RealSet.Empty) throw GraphUnsupported("graph.unsupported.empty_domain")
        if (domain.periodic.isNotEmpty()) throw GraphUnsupported("graph.unsupported.periodic_needs_interval")
        // sin x, 2cos(3x) − 1 on ℝ: periodic, studied on one period chosen by the student (review round 2, mn-13).
        if (window == null && f.contains(variable) && periodic(f, variable)) {
            throw GraphUnsupported("graph.unsupported.periodic_needs_interval")
        }
        Outcome.Solved(Builder(f, variable, domain).build(), emptyList(), "graph.study")
    }

    /** True when every occurrence of [v] is inside sin, cos, tan or cot of a first-degree argument. */
    private fun periodic(e: Expr, v: String): Boolean = when {
        !e.contains(v) -> true
        e is Expr.Fn && e.fn in TRIG -> UPoly.from(e.args[0], v)?.degree == 1
        e is Expr.Add -> e.terms.all { periodic(it, v) }
        e is Expr.Mul -> e.factors.all { periodic(it, v) }
        e is Expr.Pow -> periodic(e.base, v) && !e.exp.contains(v)
        else -> false
    }

    private val TRIG = setOf(Func.SIN, Func.COS, Func.TAN, Func.COT)

    private fun parse(text: String): Expr? = when (val r = parser.parse(text)) {
        is ParseResult.Failed -> null
        is ParseResult.Ok -> try {
            ExprBuilder.build(r.node)
        } catch (_: NotAnExpressionException) {
            null
        }
    }

    private fun unsupported(key: String, args: Map<String, String> = emptyMap()) = Outcome.Unsupported(Message(key, args), key)

    private inline fun <T> guard(block: () -> Outcome<T>): Outcome<T> = try {
        block()
    } catch (e: GraphUnsupported) {
        unsupported(e.key, e.args)
    } catch (e: NotDifferentiableException) {
        unsupported("graph.unsupported.function", mapOf("fn" to (e.message ?: "")))
    }

    private fun checkVariables(f: Expr, v: String) {
        val others = f.variables() - v
        if (others.isNotEmpty()) {
            throw GraphUnsupported(
                "graph.unsupported.parameters",
                mapOf("names" to others.sorted().joinToString(", "))
            )
        }
    }

    /** One domain interval with its numeric ends (±∞ as infinities). */
    private class Piece(val interval: Interval, val lo: Double, val hi: Double)

    private class Point(val x: XValue.At, val derivative: DerivativeMark)

    private class Builder(private val f: Expr, private val v: String, private val domain: FunctionDomain) {
        private val fs = Simplifier.simplify(f)
        private val d1 = Derivative.of(f, v)
        private val fd = Evaluator.compile(f, v)
        private val d1d = Evaluator.compile(d1, v)
        private val d1Conditions = try {
            DomainFinder.conditions(d1, v)
        } catch (_: GraphUnsupported) {
            emptyList()
        }
        private val pieces: List<Piece> = when (val s = domain.set) {
            RealSet.All -> listOf(Piece(Interval(Bound.NegInf, Bound.PosInf), Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY))
            is RealSet.Union -> {
                if (s.points.isNotEmpty()) throw GraphUnsupported("graph.unsupported.domain")
                s.intervals.map { Piece(it, value(it.low), value(it.high)) }
            }
            else -> throw GraphUnsupported("graph.unsupported.domain")
        }
        private var approximate = false
        private var complete = true

        private fun value(b: Bound): Double = when (b) {
            Bound.NegInf -> Double.NEGATIVE_INFINITY
            Bound.PosInf -> Double.POSITIVE_INFINITY
            is Bound.Finite -> Evaluator.eval(b.value).toDouble()
        }

        private fun pieceOf(x: Double): Piece? = pieces.firstOrNull { x > it.lo && x < it.hi }

        private fun interior(x: Double): Boolean = pieces.any {
            x > it.lo + 1e-9 * maxOf(1.0, abs(x)) &&
                x < it.hi - 1e-9 * maxOf(1.0, abs(x))
        }

        /** Real zeros of [g] strictly inside the domain: exact if possible, otherwise numeric (approximate). */
        private fun zerosInside(g: Expr, gd: (Double) -> Double): List<XValue.At> {
            if (!g.contains(v) || identicallyZero(g)) return emptyList()
            Zeros.exact(g, v)?.let { roots -> return roots.filter { interior(it.value) }.map { XValue.At(it.exact, it.value) } }
            // A rational g vanishes only at zeros of its numerator: scan the square-free numerator by Horner instead
            // (every distinct root is then a sign change, double roots included).
            val scan: (Double) -> Double = polynomialNumerator(g)?.let { p ->
                val c = DoubleArray(p.degree + 1) { p[it].toDouble() }
                val horner = { x: Double -> c.foldRight(0.0) { a, acc -> acc * x + a } }
                horner
            } ?: gd
            val roots = pieces.flatMap { p ->
                val lo = maxOf(p.lo, -SEARCH)
                val hi = minOf(p.hi, SEARCH)
                if (lo >= hi) emptyList() else Zeros.numeric(scan, lo, hi, SAMPLES)
            }.filter { interior(it.value) }.mapNotNull { confirm(g, gd, it.value) }
            if (roots.any { it.exact == null }) approximate = true
            return roots.distinctBy { it.approx }
        }

        /**
         * A numeric zero kept only if 50-digit evaluation confirms it (a sign change, or a double root that stands out
         * from its neighbourhood, unlike a flat tail such as e^(−x)); snapped to an exact form when one checks out.
         */
        private fun confirm(g: Expr, gd: (Double) -> Double, r: Double): XValue.At? {
            val real = realZero(g, r)
            for (c in ExactForms.candidates(r)) {
                val symbolic = try {
                    Simplifier.simplify(ExactForms.expOfLn(Simplifier.simplify(g.substitute(v, c)))) == Expr.ZERO
                } catch (_: ArithmeticException) {
                    false
                }
                if (symbolic || (real && isZeroAt(g, gd, XValue.At(c, r)))) return XValue.At(c, Evaluator.eval(c).toDouble())
            }
            return if (real) XValue.At(null, r) else null
        }

        private fun polynomialNumerator(g: Expr): UPoly? = try {
            UPoly.from(Algebra.together(g).numerator, v)?.takeIf { it.degree > 0 }?.let { p -> p.divMod(p.gcd(p.derivative())).first }
        } catch (_: RuntimeException) {
            null
        }

        private fun realZero(g: Expr, r: Double): Boolean {
            val h = 1e-7 * maxOf(1.0, abs(r))
            val a = big(g, r - h)
            val b = big(g, r + h)
            val tiny = BigDecimal("1e-40")
            if (a != null && b != null && a.abs() > tiny && b.abs() > tiny && a.signum() != b.signum()) return true
            val at = big(g, r)?.abs() ?: return false
            val k = 1e-3 * maxOf(1.0, abs(r))
            val around = listOf(big(g, r - k), big(g, r + k)).map { it?.abs() ?: return false }
            return at < TOUCH_EPS && around.all { at < it.multiply(BigDecimal("1e-6")) }
        }

        private fun big(g: Expr, x: Double): BigDecimal? = try {
            Evaluator.evalOrNull(g, mapOf(v to bigDecimal(x)), MC)
        } catch (_: RuntimeException) {
            null
        }

        /** g = 0 on the whole domain (an unsimplified 0 such as the second derivative of x + 1 written as (x² − 1)/(x − 1)). */
        private fun identicallyZero(g: Expr): Boolean {
            val xs = pieces.flatMap { testPoints(it.lo, it.hi) }.filter { pieceOf(it) != null }
            if (xs.isEmpty()) return false
            return xs.all { x -> big(g, x)?.let { it.abs() < ZERO_EPS } == true }
        }

        private fun isZeroAt(g: Expr, gd: (Double) -> Double, x: XValue.At): Boolean {
            val e = x.exact ?: return abs(gd(x.approx)) < 1e-6
            val at = try {
                Simplifier.simplify(g.substitute(v, e))
            } catch (_: ArithmeticException) {
                return false
            }
            return Asymptotics.isZero(at)
        }

        private fun criticalPoints(): List<Point> {
            val zeros = zerosInside(d1, d1d).filter { x ->
                x.exact?.let { !DomainFinder.holdsAt(d1Conditions, v, it) } == true ||
                    isZeroAt(d1, d1d, x)
            }
                .mapNotNull { x ->
                    // A zero of the numerator of f′ where the formula of f′ is not defined: |x − 1| at 1 is a corner.
                    when (val mark = x.exact?.let(::derivativeMark) ?: DerivativeMark.ZERO) {
                        DerivativeMark.NONE -> null
                        else -> Point(x, mark)
                    }
                }
            val undefined = try {
                DomainFinder.boundaries(d1Conditions, v).first
            } catch (_: GraphUnsupported) {
                emptyList()
            }.filter { interior(it.value) && !DomainFinder.holdsAt(d1Conditions, v, it.exact!!) }
                .mapNotNull { r ->
                    derivativeMark(r.exact!!).takeIf { it != DerivativeMark.NONE }?.let { Point(XValue.At(r.exact, r.value), it) }
                }
            return (zeros + undefined).sortedBy { it.x.approx }
        }

        private val marksCache = HashMap<Expr, DerivativeMark>()

        /**
         * f′(c) for c in the domain: ZERO, NONE (defined, not zero) or UNDEFINED. Where the formula of f′ is not defined
         * at c (x·|x| at 0), f′(c) exists when both one-sided limits of f′ are finite and equal (f is continuous at c).
         */
        private fun derivativeMark(c: Expr): DerivativeMark = marksCache.getOrPut(c) {
            if (DomainFinder.holdsAt(d1Conditions, v, c)) {
                val x = XValue.At(c, Evaluator.eval(c).toDouble())
                return@getOrPut if (isZeroAt(d1, d1d, x)) DerivativeMark.ZERO else DerivativeMark.NONE
            }
            val cx = Evaluator.eval(c).toDouble()
            val eps = 1e-6 * maxOf(1.0, abs(cx))
            val sides = listOfNotNull(
                Approach.Left(c).takeIf { pieceOf(cx - eps) != null },
                Approach.Right(c).takeIf { pieceOf(cx + eps) != null }
            )
            val limits = sides.map { oneSided(d1, it) ?: return@getOrPut DerivativeMark.UNDEFINED }
            if (limits.isEmpty() || limits.distinct().size != 1) return@getOrPut DerivativeMark.UNDEFINED
            if (Asymptotics.isZero(limits[0])) DerivativeMark.ZERO else DerivativeMark.NONE
        }

        /** A finite one-sided limit, found exactly and confirmed numerically; null otherwise. */
        private fun oneSided(g: Expr, approach: Approach): Expr? {
            val lim = try {
                Asymptotics(v, approach).limit(Simplifier.simplify(g))
            } catch (_: RuntimeException) {
                return null
            }
            val value = (lim as? Limit.Finite)?.value ?: return null
            return if (NumericCheck.limit(g, v, approach, YValue.Exact(value))) Simplifier.simplify(value) else null
        }

        private fun bigDecimal(x: Double) = BigDecimal(x)

        private fun derivativeSign(x: Double): Int? {
            val d = Evaluator.evalOrNull(d1, mapOf(v to bigDecimal(x)), MC) ?: return null
            return if (d.abs() < ZERO_EPS) 0 else d.signum()
        }

        private fun testPoints(lo: Double, hi: Double): List<Double> = when {
            lo.isInfinite() && hi.isInfinite() -> listOf(-1000.0, -10.0, 0.4142135623, 10.0, 1000.0)
            lo.isInfinite() -> listOf(1.0, 10.0, 100.0, 1000.0).map { hi - it * maxOf(1.0, abs(hi)) }
            hi.isInfinite() -> listOf(1.0, 10.0, 100.0, 1000.0).map { lo + it * maxOf(1.0, abs(lo)) }
            else -> listOf(0.2, 0.4142135623, 0.6, 0.8).map { lo + (hi - lo) * it }
        }

        private fun intervalSign(lo: Double, hi: Double): Int {
            val signs = testPoints(lo, hi).mapNotNull(::derivativeSign).toSet()
            if (signs.isEmpty()) throw GraphUnsupported("graph.unsupported.not_verified")
            if (signs == setOf(0)) {
                // f′ may be an unsimplified 0 that still contains x (f = (3x − 3)/(1 − x)): isZero takes constants only.
                val zero = if (d1.contains(v)) identicallyZero(d1) else Asymptotics.isZero(d1)
                if (!zero) throw GraphUnsupported("graph.unsupported.not_verified")
                return 0
            }
            val nonZero = signs - 0
            if (nonZero.size != 1) throw GraphUnsupported("graph.unsupported.not_verified")
            return nonZero.first()
        }

        fun limit(approach: Approach): YValue {
            val lim = try {
                Asymptotics(v, approach).limit(fs)
            } catch (_: Undetermined) {
                null
            } catch (_: ArithmeticException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
            val y = when (lim) {
                null -> YValue.Undetermined
                Limit.PlusInfinity -> YValue.PlusInfinity
                Limit.MinusInfinity -> YValue.MinusInfinity
                is Limit.Finite -> YValue.Exact(lim.value)
            }
            if (y == YValue.Undetermined || !NumericCheck.limit(f, v, approach, y)) {
                complete = false
                return YValue.Undetermined
            }
            return y
        }

        private fun valueAt(x: XValue.At): YValue {
            val e = x.exact ?: return fd(x.approx).let { if (it.isNaN()) YValue.Undetermined else YValue.Approx(it) }
            val y = try {
                Simplifier.simplify(f.substitute(v, e))
            } catch (_: ArithmeticException) {
                return YValue.Undetermined
            }
            val check = Evaluator.evalOrNull(f, mapOf(v to Evaluator.eval(e, mc = MC)), MC)
            val exact = Evaluator.evalOrNull(y, mc = MC)
            if (check == null ||
                exact == null ||
                check.subtract(exact).abs() > BigDecimal("1e-20").multiply(exact.abs().max(BigDecimal.ONE))
            ) {
                return if (exact != null) YValue.Approx(exact.toDouble()) else YValue.Undetermined
            }
            return YValue.Exact(ExactForms.tidy(y))
        }

        fun build(): Study {
            // Columns: domain ends, forbidden values, critical points, points where f′ is not defined.
            val xs = ArrayList<Point>()
            for (p in pieces) {
                (p.interval.low as? Bound.Finite)?.let { xs += Point(XValue.At(it.value, p.lo), DerivativeMark.NONE) }
                (p.interval.high as? Bound.Finite)?.let { xs += Point(XValue.At(it.value, p.hi), DerivativeMark.NONE) }
            }
            xs += criticalPoints()
            val finite = ArrayList<Point>()
            for (p in xs.sortedBy { it.x.approx }) {
                val last = finite.lastOrNull()
                if (last != null && abs(last.x.approx - p.x.approx) <= 1e-10 * maxOf(1.0, abs(p.x.approx))) {
                    if (last.derivative == DerivativeMark.NONE && p.derivative != DerivativeMark.NONE) finite[finite.size - 1] = p
                } else {
                    finite += p
                }
            }
            val xValues = ArrayList<XValue>()
            if (pieces.first().lo.isInfinite()) xValues += XValue.MinusInfinity
            xValues += finite.map { it.x }
            if (pieces.last().hi.isInfinite()) xValues += XValue.PlusInfinity
            val marks = finite.associate { it.x to it.derivative }

            fun num(x: XValue) = when (x) {
                XValue.MinusInfinity -> Double.NEGATIVE_INFINITY
                XValue.PlusInfinity -> Double.POSITIVE_INFINITY
                is XValue.At -> x.approx
            }
            val intervals = xValues.zipWithNext().map { (a, b) ->
                val lo = num(a)
                val hi = num(b)
                val mid = when {
                    lo.isInfinite() && hi.isInfinite() -> 0.0
                    lo.isInfinite() -> hi - 1
                    hi.isInfinite() -> lo + 1
                    else -> (lo + hi) / 2
                }
                if (pieceOf(mid) == null) {
                    TableInterval(0, Variation.OUTSIDE_DOMAIN)
                } else {
                    val s = intervalSign(lo, hi)
                    TableInterval(
                        s,
                        if (s > 0) {
                            Variation.INCREASING
                        } else if (s < 0) {
                            Variation.DECREASING
                        } else {
                            Variation.CONSTANT
                        }
                    )
                }
            }
            val columns = xValues.mapIndexed { i, x ->
                val left = intervals.getOrNull(i - 1)?.takeIf { it.variation != Variation.OUTSIDE_DOMAIN }
                val right = intervals.getOrNull(i)?.takeIf { it.variation != Variation.OUTSIDE_DOMAIN }
                when (x) {
                    XValue.MinusInfinity -> TableColumn(x, limit(Approach.MinusInfinity))
                    XValue.PlusInfinity -> TableColumn(x, limit(Approach.PlusInfinity))
                    is XValue.At -> {
                        val inDomain =
                            x.exact?.let { e ->
                                pieces.any { p -> contains(p.interval, x.approx) } &&
                                    DomainFinder.holdsAt(DomainFinder.conditions(f, v), v, e)
                            }
                                ?: (pieceOf(x.approx) != null)
                        var mark = marks[x] ?: DerivativeMark.NONE
                        if (inDomain && mark == DerivativeMark.NONE && x.exact != null) mark = derivativeMark(x.exact)
                        if (inDomain) {
                            val ext = if (left != null && right != null) {
                                when {
                                    left.derivativeSign > 0 && right.derivativeSign < 0 -> ExtremumKind.MAXIMUM
                                    left.derivativeSign < 0 && right.derivativeSign > 0 -> ExtremumKind.MINIMUM
                                    else -> null
                                }
                            } else {
                                null
                            }
                            TableColumn(x, valueAt(x), derivative = mark, extremum = ext)
                        } else {
                            val e = x.exact
                            TableColumn(
                                x,
                                null,
                                leftLimit = left?.let { if (e == null) YValue.Undetermined else limit(Approach.Left(e)) },
                                rightLimit = right?.let { if (e == null) YValue.Undetermined else limit(Approach.Right(e)) },
                                derivative = mark
                            )
                        }
                    }
                }
            }
            val table = VariationTable(v, columns, intervals)
            val asymptotes = verticalAsymptotes(columns) + sideAsymptotes(Side.MINUS_INFINITY) + sideAsymptotes(Side.PLUS_INFINITY)
            val extrema = columns.mapNotNull { c -> c.extremum?.let { Extremum(CurvePoint(c.x as XValue.At, c.value!!), it) } }
            val yIntercept = yIntercept()
            val xIntercepts = zerosInside(fs, fd).filter { isZeroAt(f, fd, it) }.map { CurvePoint(it, YValue.Exact(Expr.ZERO)) } +
                closedEndZeros()
            val inflections = inflections()
            if (columns.any { (it.x as? XValue.At)?.exact == null && it.x is XValue.At }) approximate = true
            return Study(
                function = f,
                variable = v,
                domain = domain,
                derivative = d1,
                table = table,
                asymptotes = asymptotes,
                yIntercept = yIntercept,
                xIntercepts = xIntercepts.sortedBy { it.x.approx },
                extrema = extrema,
                inflections = inflections,
                approximate = approximate,
                complete = complete
            )
        }

        private fun contains(i: Interval, x: Double): Boolean {
            val okLow = when (val b = i.low) {
                Bound.NegInf -> true
                Bound.PosInf -> false
                is Bound.Finite -> Evaluator.eval(b.value).toDouble().let { if (b.closed) x >= it - 1e-12 else x > it + 1e-12 }
            }
            val okHigh = when (val b = i.high) {
                Bound.PosInf -> true
                Bound.NegInf -> false
                is Bound.Finite -> Evaluator.eval(b.value).toDouble().let { if (b.closed) x <= it + 1e-12 else x < it - 1e-12 }
            }
            return okLow && okHigh
        }

        /** Zeros of f at closed ends of the domain (√x at 0), which [zerosInside] leaves out. */
        private fun closedEndZeros(): List<CurvePoint> = pieces.flatMap { p ->
            listOf(p.interval.low, p.interval.high).filterIsInstance<Bound.Finite>().filter { it.closed }
        }.distinct().mapNotNull { b ->
            val x = XValue.At(b.value, Evaluator.eval(b.value).toDouble())
            if (isZeroAt(f, fd, x)) CurvePoint(x, YValue.Exact(Expr.ZERO)) else null
        }

        private fun verticalAsymptotes(columns: List<TableColumn>): List<Asymptote> = columns.mapNotNull { c ->
            val x = (c.x as? XValue.At)?.exact ?: return@mapNotNull null
            val infinite = listOfNotNull(c.leftLimit, c.rightLimit).any { it == YValue.PlusInfinity || it == YValue.MinusInfinity }
            if (infinite) Asymptote.Vertical(x) else null
        }

        private fun sideAsymptotes(side: Side): List<Asymptote> {
            val unbounded = if (side == Side.PLUS_INFINITY) pieces.last().hi.isInfinite() else pieces.first().lo.isInfinite()
            if (!unbounded) return emptyList()
            val approach = if (side == Side.PLUS_INFINITY) Approach.PlusInfinity else Approach.MinusInfinity
            val s = try {
                Asymptotics(v, approach).expand(fs)
            } catch (_: RuntimeException) {
                return emptyList()
            }
            val lead = s.lead
            if (s.error != null && s.error >= Scale.ONE) return emptyList()
            fun belowOne() = s.terms.firstOrNull { it.s < Scale.ONE }?.let { Asymptotics.sign(it.c) } ?: 0
            if (lead == null || lead.s <= Scale.ONE) {
                val y = lead?.takeIf { it.s == Scale.ONE }?.c ?: Expr.ZERO
                if (!NumericCheck.limit(f, v, approach, YValue.Exact(y))) return emptyList()
                // A line is not an asymptote of itself (f(x) = 5, or (x² − 1)/(x − 1) = x + 1 off x = 1).
                if (identicallyZero(Simplifier.sub(f, y))) return emptyList()
                return listOf(Asymptote.Horizontal(y, side, belowOne()))
            }
            if (lead.s != Scale.T || s.terms.any { it.s > Scale.ONE && it.s < Scale.T }) return emptyList()
            val slope = if (side == Side.PLUS_INFINITY) lead.c else Simplifier.neg(lead.c)
            val intercept = s.coefficient(Scale.ONE) ?: Expr.ZERO
            val gap = Simplifier.sub(f, Simplifier.add(Simplifier.mul(slope, Expr.Var(v)), intercept))
            if (!NumericCheck.limit(gap, v, approach, YValue.Exact(Expr.ZERO)) || identicallyZero(gap)) return emptyList()
            // |x| is y = x for x > 0: the curve lies on the line there, which is not called an asymptote (review round 2, mn-22).
            val sign = if (side == Side.PLUS_INFINITY) 1.0 else -1.0
            if ((3..9).all { k -> big(gap, sign * Math.pow(10.0, k.toDouble()))?.let { it.abs() < ZERO_EPS } == true }) return emptyList()
            return listOf(Asymptote.Oblique(slope, intercept, side, belowOne()))
        }

        private fun yIntercept(): CurvePoint? {
            if (pieces.none { contains(it.interval, 0.0) }) return null
            if (!DomainFinder.holdsAt(DomainFinder.conditions(f, v), v, Expr.ZERO)) return null
            val x = XValue.At(Expr.ZERO, 0.0)
            return CurvePoint(x, valueAt(x))
        }

        private fun inflections(): List<CurvePoint> {
            val d2 = try {
                Derivative.of(d1, v)
            } catch (_: RuntimeException) {
                return emptyList()
            }
            val d2d = Evaluator.compile(d2, v)
            return zerosInside(d2, d2d).filter { x ->
                val h = 1e-4 * maxOf(1.0, abs(x.approx))
                val a = d2d(x.approx - h)
                val b = d2d(x.approx + h)
                val tangent = x.exact?.let { derivativeMark(it) != DerivativeMark.UNDEFINED } ?: true
                tangent && !a.isNaN() && !b.isNaN() && a * b < 0 && isZeroAt(d2, d2d, x)
            }.map { CurvePoint(it, valueAt(it)) }
        }
    }
}
