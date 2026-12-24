package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** a Canvas in viewBox units (w × h), width-filling, with the clay painter (text in STIX / Inter) */
@Composable
internal fun VCanvas(vw: Float, vh: Float, modifier: Modifier = Modifier, clip: Boolean = false, paint: Clay.(L3Colors) -> Unit) {
    val tm = rememberTextMeasurer()
    val f = L3.f; val c = L3.c
    Canvas(modifier.fillMaxWidth().aspectRatio(vw / vh)) {
        val k = size.width / vw
        val body: DrawScope.() -> Unit = { scale(k, k, Offset.Zero) { Clay(this, tm, f.math, f.latin).paint(c) } }
        if (clip) clipRect { body() } else body()
    }
}

/** .graph-wrap: surface card, 1px line, 16 radius, 8 padding (games restyle it per game) */
@Composable
internal fun Wrap(
    modifier: Modifier = Modifier, border: Color = L3.c.line, pad: PaddingValues = PaddingValues(8.dp),
    bg: (DrawScope.() -> Unit)? = null, lift: Boolean = false, glow: (DrawScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit,
) {
    val c = L3.c; val sh = RoundedCornerShape(16.dp)
    var m = modifier.fillMaxWidth()
    if (glow != null) m = m.drawBehind(glow)
    if (lift) m = m.hl(sh, c)
    m = m.clip(sh).background(c.surface)
    if (bg != null) m = m.drawBehind(bg)
    m = m.border(1.dp, border, sh)
    // the padding sits inside the 1 px border, which takes room in CSS (a Compose border does not)
    Column(m.padding(1.dp).padding(pad), content = content)
}

/* ═══════════ number line (EMM.numberLine, games style): W 320 × 64, pad 18 ═══════════ */

@Composable
internal fun NumLine(xs: List<Double>, labels: List<String>, mark: List<String>?, key: Any?) {
    val gc = Tint.c; val dark = L3.c.dark
    val okP = kfProgress(key, 600, run = mark != null)
    val badP = kfProgress(key, 400, run = mark != null)
    VCanvas(320f, 64f) { c ->
        val W = 320f; val pad = 18f; val mn = -2.0; val mx = 2.0
        fun sx(x: Double) = (pad + (x - mn) / (mx - mn) * (W - 2 * pad)).toFloat()
        d.drawLine(c.axis, Offset(pad - 10, 34f), Offset(W - pad + 10, 34f), 1.6f)
        Pa("M${n(W - pad + 12)} 34l-7 -4v8z", c.axis); Pa("M${n(pad - 12)} 34l7 -4v8z", c.axis)
        for (x in -2..2) {
            d.drawLine(c.axis, Offset(sx(x.toDouble()), 29f), Offset(sx(x.toDouble()), 39f), 1.4f)
            Tx(sx(x.toDouble()), 56f, if (x < 0) "−${-x}" else "$x", c.ink3, 10.5f, w = 500, lat = true)
        }
        xs.forEachIndexed { i, x ->
            val cls = mark?.getOrNull(i)?.takeIf { it.isNotEmpty() } ?: "gm-c"
            val cx = sx(x)
            val (fill, stroke, sw) = when (cls) {
                "ok" -> Triple(c.ok, c.ok, 2.5f); "bad" -> Triple(c.bad, c.bad, 2.5f)
                else -> Triple(c.surface, if (dark) gc.gc else gc.gcd, 2.2f)
            }
            // gm-drop / gm-wob, transform-origin at the point's bottom centre
            val ps = when (cls) { "ok" -> pose("gm-drop", okP(), Mo.spring2); "bad" -> pose("gm-wob", badP(), E_EASE); else -> Pose() }
            d.withTransform({ translate(ps.tx, ps.ty); scale(ps.sx, ps.sy, Offset(cx, 40f)) }) {
                drawCircle(fill, 6f, Offset(cx, 34f), alpha = ps.op)
                drawCircle(stroke, 6f, Offset(cx, 34f), alpha = ps.op, style = Stroke(sw))
            }
            Tx(cx, 18f, labels[i], if (dark) gc.gcl else gc.gcd, 13f, w = 700, lat = true)
        }
    }
}

/* ═══════════ function plot (EMM.plot): pad 22, grid, arrowed axes, labels, curves ═══════════ */

internal class PFn(val f: (Double) -> Double, val a: Double? = null, val b: Double? = null)
internal class PLine(val x1: Double, val y1: Double, val x2: Double, val y2: Double)
internal class PPt(val x: Double, val y: Double, val r: Float, val fill: Color, val stroke: Color, val sw: Float, val sa: Float = 1f, val label: String? = null, val shadow: Boolean = false)

internal class PMap(val w: Float, val h: Float, val xmin: Double, val xmax: Double, val ymin: Double, val ymax: Double) {
    val pad = 22f
    fun sx(x: Double) = (pad + (x - xmin) / (xmax - xmin) * (w - 2 * pad)).toFloat()
    fun sy(y: Double) = (h - pad - (y - ymin) / (ymax - ymin) * (h - 2 * pad)).toFloat()
}

/** the axis arrow marker (viewBox 8, refX 6, 7 × 7, scaled by the stroke width) */
private fun Clay.arrow(x: Float, y: Float, ang: Float, sw: Float, col: Color) {
    val k = sw * 7f / 8f
    rot(ang, x, y) { d.translate(x, y) { scale(k, k, Offset.Zero) { drawPath(svgPath("M-6 -4L2 0L-6 4z"), col) } } }
}

internal fun Clay.plot(
    o: PMap, c: L3Colors, fns: List<PFn>, labels: Boolean = true, curve: Color = c.curve,
    lines: List<PLine> = emptyList(), lineCol: Color = c.acc, lineW: Float = 1.8f, lineDash: FloatArray? = null,
    asymX: List<Double> = emptyList(), pts: List<PPt> = emptyList(), ptOver: (Clay.(PPt, Float, Float) -> Unit)? = null,
) {
    val W = o.w; val H = o.h; val pad = o.pad
    var x = ceil(o.xmin); while (x <= o.xmax) { d.drawLine(c.grid, Offset(o.sx(x), pad - 6), Offset(o.sx(x), H - pad + 6), 1f); x += 1.0 }
    var y = ceil(o.ymin); while (y <= o.ymax) { d.drawLine(c.grid, Offset(pad - 6, o.sy(y)), Offset(W - pad + 6, o.sy(y)), 1f); y += 1.0 }
    if (o.ymin <= 0 && o.ymax >= 0) { val y0 = o.sy(0.0); d.drawLine(c.axis, Offset(pad - 8, y0), Offset(W - pad + 10, y0), 1.4f); arrow(W - pad + 10, y0, 0f, 1.4f, c.axis) }
    if (o.xmin <= 0 && o.xmax >= 0) { val x0 = o.sx(0.0); d.drawLine(c.axis, Offset(x0, H - pad + 8), Offset(x0, pad - 10), 1.4f); arrow(x0, pad - 10, -90f, 1.4f, c.axis) }
    if (labels) {
        val stepX = if (o.xmax - o.xmin > 12) 2 else 1; val stepY = if (o.ymax - o.ymin > 12) 2 else 1
        var t = ceil(o.xmin / stepX) * stepX
        while (t <= o.xmax) { if (t != 0.0) Tx(o.sx(t), o.sy(0.0) + 14, if (t < 0) "−${jn(-t)}" else jn(t), c.ink3, 10.5f, w = 500, lat = true); t += stepX }
        t = ceil(o.ymin / stepY) * stepY
        while (t <= o.ymax) { if (t != 0.0) Tx(o.sx(0.0) - 6, o.sy(t) + 4, if (t < 0) "−${jn(-t)}" else jn(t), c.ink3, 10.5f, w = 500, anchor = 1, lat = true); t += stepY }
        Tx(W - pad + 8, o.sy(0.0) - 6, "x", c.ink2, 12f, ital = true, w = 600, anchor = -1)
        Tx(o.sx(0.0) + 6, pad - 8, "y", c.ink2, 12f, ital = true, w = 600, anchor = -1)
    }
    asymX.forEach { a -> d.drawLine(c.bad, Offset(o.sx(a), pad - 6), Offset(o.sx(a), H - pad + 6), 1.3f, alpha = .8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))) }
    fns.forEach { fn ->
        val p = Path(); var pen = false; val N = 220
        val a = fn.a ?: o.xmin; val b = fn.b ?: o.xmax
        for (i in 0..N) {
            val xx = a + (b - a) * i / N; val yy = fn.f(xx)
            if (!yy.isFinite() || yy > o.ymax + 6 || yy < o.ymin - 6) { pen = false; continue }
            val px = (kotlin.math.round(o.sx(xx) * 10f) / 10f); val py = (kotlin.math.round(o.sy(yy) * 10f) / 10f)
            if (pen) p.lineTo(px, py) else p.moveTo(px, py); pen = true
        }
        d.drawPath(p, curve, style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    lines.forEach { l -> d.drawLine(lineCol, Offset(o.sx(l.x1), o.sy(l.y1)), Offset(o.sx(l.x2), o.sy(l.y2)), lineW, pathEffect = lineDash?.let { PathEffect.dashPathEffect(it) }) }
    pts.forEach { pt ->
        val px = o.sx(pt.x); val py = o.sy(pt.y)
        if (pt.shadow) { C(px, py + 2, pt.r + 2.5f, Color.Black, .1f); C(px, py + 2, pt.r + 1f, Color.Black, .1f) }
        C(px, py, pt.r, pt.fill)
        CS(px, py, pt.r, pt.stroke, pt.sw, pt.sa)
        ptOver?.invoke(this, pt, px, py)
        if (pt.label != null) Tx(px + 8, py - 8, pt.label, c.ink, 11f, w = 600, anchor = -1, lat = true, halo = c.surface, haloW = 3f)
    }
}

/* ═══════════ G5 · construction figures (viewBox 320 × 190 / 170) ═══════════ */

internal fun geoH(k: Int) = if (k == 1) 170f else 190f

internal fun Clay.geo(k: Int, c: L3Colors, gc: GC, ok: Boolean?, arcP: Float, blink: Float, lab: List<String>? = null) {
    val ink = c.mathInk
    val fillC = gc.gc.a(.16f)
    val aCol = if (c.dark) gc.gc else gc.gcd
    fun s(p: String, col: Color = ink) = Ln(p, col, 2.4f)
    fun f(p: String) = Pa(p, fillC)
    fun a(p: String) = d.drawPath(svgPath(p), aCol, style = Stroke(1.8f))
    fun q(p: String) {
        val path = svgPath(p)
        if (ok == true) {
            val pm = PathMeasure().apply { setPath(path, false) }
            val seg = Path(); pm.getSegment(0f, min(pm.length, 240f * arcP), seg, true)
            d.drawPath(seg, c.ok, style = Stroke(3f))
        } else d.drawPath(path, c.acc, alpha = if (ok == false) blink else 1f, style = Stroke(2.2f))
    }
    fun t(x: Float, y: Float, s: String, col: Color = ink) = Tx(x, y, s, col, 15f, w = 600, anchor = -1, lat = true)
    fun qt(x: Float, y: Float) = Tx(x, y, "?", if (ok == true) c.ok else c.acc, 15f, w = 700, anchor = -1, lat = true)
    when (k) {
        0 -> {
            f("M40 165 L280 165 L175 35 Z"); s("M40 165 L280 165 L175 35 Z")
            a("M78 165 A38 38 0 0 0 69 141"); a("M246 165 A34 34 0 0 1 259 139"); q("M160 52 A22 22 0 0 0 190 52")
            t(88f, 156f, lab?.get(0) ?: "50°"); t(206f, 156f, lab?.get(1) ?: "60°"); qt(166f, 82f)
        }
        1 -> {
            s("M24 140 H296"); s("M160 140 L96 46")
            a("M200 140 A40 40 0 0 0 137 106"); q("M128 140 A32 32 0 0 1 142 114")
            t(196f, 112f, lab?.get(0) ?: "125°"); qt(104f, 128f); C(160f, 140f, 3.5f, ink)
        }
        2 -> {
            f("M60 165 L260 165 L160 30 Z"); s("M60 165 L260 165 L160 30 Z")
            Ln("M106 91 l14 6 M200 97 l14 -6", ink, 2f)
            a("M146 50 A24 24 0 0 0 174 50"); q("M96 165 A36 36 0 0 0 82 136")
            t(150f, 80f, lab?.get(0) ?: "40°"); qt(100f, 155f)
        }
        3 -> {
            val cx = 160f; val cy = 96f; val rr = 72f
            fun P(deg: Float) = Offset(cx + rr * cos(deg * PI.toFloat() / 180f), cy - rr * sin(deg * PI.toFloat() / 180f))
            val A = P(220f); val B = P(320f); val Q = P(90f)
            CS(cx, cy, rr, ink, 2.4f)
            Ln("M${A.x} ${A.y} L$cx $cy L${B.x} ${B.y}", c.pri, 2.4f)
            Ln("M${A.x} ${A.y} L${Q.x} ${Q.y} L${B.x} ${B.y}", ink, 2.4f)
            C(cx, cy, 3.5f, ink)
            t(cx - 18, cy + 30, lab?.get(0) ?: "100°", c.pri); qt(Q.x - 5, Q.y + 34); t(cx + 6, cy - 6, "O")
        }
        else -> {
            val hex = (0..5).joinToString(" ") { kk -> val an = kk * 60 * PI / 180; "${if (kk == 0) "M" else "L"}${n((160 + 78 * cos(an)).toFloat())} ${n((96 + 78 * sin(an)).toFloat())}" } + " Z"
            f(hex); s(hex); q("M224 96 A16 16 0 0 0 230 82"); qt(206f, 90f)
        }
    }
}

/* ═══════════ G3 · the sea lane with the clay boat ═══════════ */

@Composable
internal fun Lane(dxSign: Int?, moved: Boolean, key: Any?) {
    val c = L3.c; val gc = Tint.c
    val sh = RoundedCornerShape(16.dp)
    val still = Mo.still
    val flow = if (still) null else rememberInfiniteTransition(label = "sea")
    val f1 by (flow?.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "f1") ?: remember { androidx.compose.runtime.mutableFloatStateOf(0f) })
    val f2 by (flow?.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "f2") ?: remember { androidx.compose.runtime.mutableFloatStateOf(0f) })
    val br by (flow?.animateFloat(0f, 1f, infiniteRepeatable(tween(1300, easing = Mo.std), RepeatMode.Reverse), label = "br") ?: remember { androidx.compose.runtime.mutableFloatStateOf(0f) })
    val mv = remember(key) { Animatable(0f) }
    LaunchedEffect(moved) { if (moved) { if (still) mv.snapTo(1f) else mv.animateTo(1f, tween(Mo.xl, easing = Mo.dec)) } }
    val tm = rememberTextMeasurer()
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(104.dp).clip(sh)
            .background(Brush.verticalGradient(listOf(mix(gc.gcl, .34f, c.surface), mix(gc.gc, .34f, c.surface))))
            .insetCss(sh, 0f, -12f, 20f, gc.gcd, -14f),
    ) {
        val wpx = constraints.maxWidth.toFloat()
        Canvas(Modifier.matchParentSize()) {
            val k = density
            fun waves(top: Float, tw: Float, th: Float, off: Float, alpha: Float) {
                val col = c.surface.a(.62f)
                clipRect(0f, top, size.width, size.height) {
                    var y = top
                    while (y < size.height) {
                        var x = (off % tw) - tw
                        while (x < size.width) {
                            clipRect(x, y, x + tw, y + th) {
                                drawCircle(col, 8.25f * k, Offset(x + tw / 2, y + th), alpha = alpha, style = Stroke(2f * k))
                            }
                            x += tw
                        }
                        y += th
                    }
                }
            }
            waves(size.height * .44f, 22f * k, 11f * k, 66f * k * f1, .8f)
            waves(size.height * .72f, 30f * k, 14f * k, 60f * k * (1f - f2), .6f)
        }
        // the boat: 66 wide at bottom 10, centred; steers toward the picked gate
        val e = mv.value
        val f = androidx.compose.ui.platform.LocalDensity.current.density
        val dxPx = if (dxSign == null) 0f else dxSign * (wpx + 8f * f) / 4f
        Canvas(
            Modifier.align(Alignment.BottomCenter).offset(y = (-10).dp).size(66.dp, (66f * 56f / 64f).dp)
                .graphicsLayer {
                    translationX = dxPx * .8f * e + 0f
                    translationY = -30f * f * e - 1.5f * f * br
                    rotationZ = (if (dxSign == null || dxSign == 0) 0f else if (dxSign > 0) 8f else -8f) * e
                    scaleX = 1f + .012f * br; scaleY = 1f - .01f * br
                },
        ) {
            val k = size.width / 64f
            scale(k, k, Offset.Zero) { Clay(this, tm, null, null).boat() }
        }
    }
}

/** a soft drop shadow for SVG points (drop-shadow(0 2 4 / .25)) — kept for symmetry with the prototype */
internal fun DrawScope.softDot(x: Float, y: Float, r: Float) {
    drawCircle(Color.Black.copy(alpha = .08f), r + 3f, Offset(x, y + 2f)); drawCircle(Color.Black.copy(alpha = .1f), r + 1.5f, Offset(x, y + 2f))
}

internal fun maxOf3(a: Float, b: Float, c: Float) = max(a, max(b, c))
