package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import kotlin.math.abs

/** Visible window of the graph in maths units, and its size in pixels (sets the sampling tolerance). */
data class Viewport(
    val xMin: Double,
    val xMax: Double,
    val yMin: Double,
    val yMax: Double,
    val widthPx: Int = 1080,
    val heightPx: Int = 1080
) {
    init {
        require(xMax > xMin && yMax > yMin && widthPx > 0 && heightPx > 0) { "empty viewport" }
    }
}

/** A polyline to draw without lifting the pen. Coordinates are in maths units; y is clamped a few screens away. */
class PlotSegment(val xs: DoubleArray, val ys: DoubleArray) {
    val size: Int get() = xs.size
}

/** The sampled curve: segments are broken at discontinuities, poles and the edges of the domain. */
class Plot(val segments: List<PlotSegment>, val pointCount: Int, val capped: Boolean)

/**
 * @property maxPoints cap on evaluated points kept for drawing.
 * @property maxDepth maximum bisection depth per initial interval.
 * @property pixelTolerance largest distance, in pixels, between the curve and the chord that is drawn.
 */
data class SamplingOptions(val maxPoints: Int = 4000, val maxDepth: Int = 10, val pixelTolerance: Double = 0.5)

/**
 * Adaptive sampling of y = f(x) over a viewport (E03 step 7). Pure and allocation-light so the app can run it on
 * `Dispatchers.Default` for every pan and zoom:
 * - f is compiled once to a Double function ([Evaluator.compile]); NaN means undefined;
 * - each initial interval is bisected while the midpoint is more than [SamplingOptions.pixelTolerance] pixels off
 *   the chord, near the edge of the domain, or across a large jump;
 * - a large jump between neighbours is bisected towards the jump: if it survives down to the precision of Double it
 *   is a discontinuity (pole, jump) and the polyline is broken there, so no false vertical line is drawn;
 * - known breaks (forbidden values and poles from the study) always break the polyline.
 */
object GraphSampler {
    fun sample(
        f: Expr,
        variable: String,
        viewport: Viewport,
        breaks: DoubleArray = DoubleArray(0),
        options: SamplingOptions = SamplingOptions()
    ): Plot = sample(Evaluator.compile(f, variable), viewport, breaks, options)

    /** Sampling with the study's forbidden values and periodic poles as known breaks. */
    fun sample(study: Study, viewport: Viewport, options: SamplingOptions = SamplingOptions()): Plot =
        sample(study.function, study.variable, viewport, breaksOf(study, viewport), options)

    fun breaksOf(study: Study, viewport: Viewport): DoubleArray {
        val out = ArrayList<Double>()
        for (c in study.table.columns) {
            val x = c.x as? XValue.At ?: continue
            if (c.value == null && x.approx > viewport.xMin && x.approx < viewport.xMax) out += x.approx
        }
        for (p in study.domain.periodic) {
            out += DomainFinder.periodicPoints(p, viewport.xMin, viewport.xMax).map { it.value }
        }
        return out.sorted().toDoubleArray()
    }

    fun sample(
        fn: (Double) -> Double,
        viewport: Viewport,
        breaks: DoubleArray = DoubleArray(0),
        options: SamplingOptions = SamplingOptions()
    ): Plot = Sampler(fn, viewport, breaks, options).run()

    private class Sampler(val f: (Double) -> Double, val vp: Viewport, val breaks: DoubleArray, val o: SamplingOptions) {
        private var xs = DoubleArray(1024)
        private var ys = DoubleArray(1024)
        private var n = 0
        private var capped = false
        private val sy = vp.heightPx / (vp.yMax - vp.yMin)
        private val height = vp.yMax - vp.yMin
        private val clampLow = vp.yMin - 4 * height
        private val clampHigh = vp.yMax + 4 * height
        private val jumpPx = vp.heightPx * 0.05

        private fun emit(x: Double, y: Double) {
            if (n == xs.size) {
                xs = xs.copyOf(n * 2)
                ys = ys.copyOf(n * 2)
            }
            xs[n] = x
            ys[n] = y
            n++
        }

        private fun offscreenSameSide(a: Double, b: Double, c: Double) =
            (a > vp.yMax && b > vp.yMax && c > vp.yMax) || (a < vp.yMin && b < vp.yMin && c < vp.yMin)

        private fun refine(a: Double, fa: Double, b: Double, fb: Double, depth: Int) {
            if (n >= o.maxPoints) {
                capped = true
                return
            }
            val m = (a + b) * 0.5
            val fm = f(m)
            val nanA = fa.isNaN()
            val nanB = fb.isNaN()
            val nanM = fm.isNaN()
            if (nanA && nanB && nanM) return
            val edge = nanA || nanB || nanM
            val limit = if (edge) o.maxDepth + 12 else o.maxDepth
            if (depth >= limit) return
            val need = edge ||
                (
                    !offscreenSameSide(fa, fm, fb) &&
                        (abs(fm - (fa + fb) * 0.5) * sy > o.pixelTolerance || abs(fb - fa) * sy > jumpPx)
                    )
            if (!need) return
            refine(a, fa, m, fm, depth + 1)
            emit(m, fm)
            refine(m, fm, b, fb, depth + 1)
        }

        private fun clamp(y: Double) = y.coerceIn(clampLow, clampHigh)

        /**
         * True when the change between a and b survives bisection towards it: a discontinuity. Values are compared
         * clamped a few screens away, so a steep but continuous branch next to a pole is not taken for a jump.
         */
        private fun isJump(a0: Double, fa0: Double, b0: Double, fb0: Double): Boolean {
            var a = a0
            var fa = clamp(fa0)
            var b = b0
            var fb = clamp(fb0)
            repeat(64) {
                val m = (a + b) * 0.5
                if (m <= a || m >= b) return abs(fb - fa) * sy > o.pixelTolerance
                val fm = f(m).let { if (it.isNaN()) it else clamp(it) }
                if (fm.isNaN()) return true
                if (abs(fm - fa) >= abs(fb - fm)) {
                    b = m
                    fb = fm
                } else {
                    a = m
                    fa = fm
                }
            }
            return abs(fb - fa) * sy > o.pixelTolerance
        }

        fun run(): Plot {
            val intervals = (vp.widthPx / 4).coerceIn(64, 512)
            val dx = (vp.xMax - vp.xMin) / intervals
            var a = vp.xMin
            var fa = f(a)
            emit(a, fa)
            for (i in 1..intervals) {
                val b = if (i == intervals) vp.xMax else vp.xMin + i * dx
                val fb = f(b)
                refine(a, fa, b, fb, 0)
                emit(b, fb)
                a = b
                fa = fb
            }
            return Plot(split(), n, capped)
        }

        private fun split(): List<PlotSegment> {
            val segments = ArrayList<PlotSegment>()
            var start = -1
            var breakIndex = 0
            fun close(end: Int) {
                if (start >= 0 && end - start >= 2) {
                    val sx = xs.copyOfRange(start, end)
                    val syv = DoubleArray(end - start) { ys[start + it].coerceIn(clampLow, clampHigh) }
                    segments += PlotSegment(sx, syv)
                }
                start = -1
            }
            for (i in 0 until n) {
                val y = ys[i]
                if (y.isNaN() || y.isInfinite()) {
                    close(i)
                    continue
                }
                if (start >= 0) {
                    val px = xs[i - 1]
                    val py = ys[i - 1]
                    while (breakIndex < breaks.size && breaks[breakIndex] <= px) breakIndex++
                    val knownBreak = breakIndex < breaks.size && breaks[breakIndex] < xs[i]
                    if (knownBreak || (abs(clamp(y) - clamp(py)) * sy > jumpPx && isJump(px, py, xs[i], y))) close(i)
                }
                if (start < 0) start = i
            }
            close(n)
            return segments
        }
    }
}
