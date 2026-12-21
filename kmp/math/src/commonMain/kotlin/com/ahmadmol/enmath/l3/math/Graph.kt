package com.ahmadmol.enmath.l3.math

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.ui.LocalTs
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

/* ═══════════ option maps (the JS objects) ═══════════ */

/** a value of an option map; J wrappers (data.json) are unwrapped */
internal fun Any?.unJ(): Any? = if (this is com.ahmadmol.enmath.l3.core.J) this.raw else this
internal fun Map<String, Any?>.g(k: String): Any? = this[k].unJ()
internal fun Map<String, Any?>.d(k: String): Double? = when (val v = g(k)) { is Number -> v.toDouble(); is String -> v.toDoubleOrNull(); else -> null }
internal fun Map<String, Any?>.dd(k: String, def: Double): Double = d(k) ?: def
internal fun Map<String, Any?>.s(k: String): String? = g(k)?.let { if (it is String) it else if (it is Double && it == floor(it) && !it.isInfinite()) it.toLong().toString() else it.toString() }
internal fun Map<String, Any?>.b(k: String): Boolean? = when (val v = g(k)) { null -> null; is Boolean -> v; is Number -> v.toDouble() != 0.0; is String -> v.isNotEmpty(); else -> true }
internal fun Map<String, Any?>.list(k: String): List<Any?> = (g(k) as? List<*>)?.map { it.unJ() } ?: emptyList()

@Suppress("UNCHECKED_CAST")
internal fun Map<String, Any?>.maps(k: String): List<Map<String, Any?>> = list(k).mapNotNull { it as? Map<String, Any?> }

@Suppress("UNCHECKED_CAST")
internal fun Any?.fn(): ((Double) -> Double)? {
    val f = this as? Function1<Any?, Any?> ?: return null
    return { x -> when (val r = f(x)) { is Number -> r.toDouble(); is Boolean -> if (r) 1.0 else 0.0; else -> Double.NaN } }
}

/** a CSS colour as the screens wrote it: `var(--bad)`, `#E07F0B`, or a Compose Color */
internal fun L3Colors.css(v0: Any?): Color? = when (val v = v0.unJ()) {
    is Color -> v
    is String -> {
        val s = v.trim()
        when {
            s.startsWith("var(--") -> when (s.removePrefix("var(--").removeSuffix(")").trim()) {
                "bg" -> bg; "surface" -> surface; "surface-2" -> surface2; "surface-3" -> surface3; "line" -> line; "line-2" -> line2
                "ink" -> ink; "ink-2" -> ink2; "ink-3" -> ink3; "pri" -> pri; "pri-2" -> pri2; "pri-cont" -> priCont; "pri-soft" -> priSoft
                "acc" -> acc; "acc-cont" -> accCont; "gold" -> gold; "gem" -> gem; "ok" -> ok; "ok-cont" -> okCont; "bad" -> bad; "bad-cont" -> badCont
                "hint" -> hint; "math-ink" -> mathInk; "grid" -> grid; "axis" -> axis; "curve" -> curve; "curve-2" -> curve2
                else -> null
            }
            s.startsWith("#") && (s.length == 7 || s.length == 4) -> {
                val hex = if (s.length == 4) s.drop(1).map { "$it$it" }.joinToString("") else s.drop(1)
                hex.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
            }
            else -> null
        }
    }
    else -> null
}

/** JS String(number) for tick labels */
internal fun jsNum(d: Double): String =
    if (d == floor(d) && abs(d) < 1e15) d.toLong().toString() else d.toString().let { if (it.contains("E")) it.replace("E", "e").replace("e", "e+").replace("e+-", "e-") else it }

/**
 * A style override for one class of graph element, the way a screen's CSS targets them (`.gm-vis .nline .nl-pt.gm-c`,
 * `[data-gm=g4] .graph .g-pt.drag`). Keys of the skin map: the element class (`g-curve`, `g-line`, `g-pt`, `g-pl`,
 * `g-t`, `g-grid`, `g-axis`, `g-asym`, `g-shade`, `nl-axis`, `nl-tick`, `nl-range`, `nl-pt`) optionally followed by
 * `.class` (`g-pt.drag`, `nl-pt.gm-c`, `g-line.tan`). Null fields keep the site's value.
 */
class GStyle(
    val fill: Color? = null,
    val stroke: Color? = null,
    val width: Float? = null,
    /** dash pattern in user units; an empty array = solid */
    val dash: FloatArray? = null,
    val opacity: Float? = null,
    val r: Float? = null,
    val shadow: Boolean? = null,
    val fontSize: Float? = null,
    val fontWeight: Int? = null,
)

internal class GS(
    var fill: Color? = null, var stroke: Color? = null, var width: Float = 1f, var dash: FloatArray? = null, var opacity: Float = 1f,
    var r: Float? = null, var shadow: Boolean = false, var fontSize: Float = 10.5f, var fontWeight: Int = 500,
) {
    fun apply(o: GStyle?) {
        if (o == null) return
        o.fill?.let { fill = it }; o.stroke?.let { stroke = it }; o.width?.let { width = it }; o.dash?.let { dash = it.takeIf { d -> d.isNotEmpty() } }
        o.opacity?.let { opacity = it }; o.r?.let { r = it }; o.shadow?.let { shadow = it }; o.fontSize?.let { fontSize = it }; o.fontWeight?.let { fontWeight = it }
    }
}

private fun classes(v: String?): List<String> = v?.split(' ')?.filter { it.isNotBlank() } ?: emptyList()

/** svg <text>: x is the anchor, y the baseline */
private fun DrawScope.svgText(t: Pair<TextLayoutResult, Float>, x: Float, y: Float, anchor: Int, color: Color, halo: Color? = null, haloW: Float = 0f) {
    val r = t.first
    val w = r.multiParagraph.intrinsics.maxIntrinsicWidth
    val left = when (anchor) { 1 -> x - w / 2f; 2 -> x - w; else -> x }
    val top = y - t.second
    if (halo != null && haloW > 0f) drawText(r, halo, Offset(left, top), drawStyle = Stroke(haloW, miter = 4f, join = StrokeJoin.Miter))
    // Fill explicitly: on Android a TextLayoutResult keeps the draw style of the call before, so without it the text
    // came out in the halo's thick stroke (point labels as solid blobs)
    drawText(r, color, Offset(left, top), drawStyle = Fill)
}

/**
 * svg text: the run and its drawn baseline from the run's top (Compose reports STIX's first baseline half a line gap
 * too low: [lg] is the family's line gap in em).
 */
private fun TextMeasurer.svg(s: String, fam: FontFamily, px: Float, w: Int, italic: Boolean = false, density: androidx.compose.ui.unit.Density, lg: Float = 0f): Pair<TextLayoutResult, Float> {
    val r = measure(
        AnnotatedString(s),
        TextStyle(fontFamily = fam, fontSize = with(density) { px.toSp() }, fontWeight = FontWeight(w), fontStyle = if (italic) FontStyle.Italic else null),
        softWrap = false, maxLines = 1, constraints = Constraints(), layoutDirection = LayoutDirection.Ltr, density = density,
    )
    return r to (r.firstBaseline - lg * px / 2f)
}

/** a marker-end arrow (viewBox 0 0 8 8, refX 6 refY 4, markerWidth 7 × stroke-width 1.4) at [end] pointing along (ux, uy) */
private fun DrawScope.arrow(end: Offset, ux: Float, uy: Float, s: Float, color: Color) {
    val k = 7f / 8f * 1.4f * s
    fun pt(mx: Float, my: Float) = Offset(end.x + ((mx - 6f) * ux - (my - 4f) * uy) * k, end.y + ((mx - 6f) * uy + (my - 4f) * ux) * k)
    val p = Path().apply { val a = pt(0f, 0f); moveTo(a.x, a.y); val b = pt(8f, 4f); lineTo(b.x, b.y); val c = pt(0f, 8f); lineTo(c.x, c.y); close() }
    drawPath(p, color)
}

private fun DrawScope.dropShadowCircle(c: Offset, r: Float, s: Float) {
    // filter: drop-shadow(0 2px 4px rgb(0 0 0 / .25))
    val cc = c + Offset(0f, 2f * s)
    drawCircle(Brush.radialGradient(0f to Color.Black.copy(alpha = .25f), (r / (r + 4f * s)) to Color.Black.copy(alpha = .18f), 1f to Color.Transparent, center = cc, radius = r + 4f * s), r + 4f * s, cc)
}

/* ═══════════ EMM.plot ═══════════ */

/** EMM.plot.map(o): user units ↔ the viewBox (x in px of a W-wide svg) */
class PlotMap(val sx: (Double) -> Double, val sy: (Double) -> Double, val ix: (Double) -> Double, val iy: (Double) -> Double)

fun plotMap(o: Map<String, Any?>): PlotMap {
    val W = o.dd("w", 320.0); val H = o.dd("h", 220.0); val pad = 22.0
    val xmin = o.dd("xmin", -5.0); val xmax = o.dd("xmax", 5.0); val ymin = o.dd("ymin", -4.0); val ymax = o.dd("ymax", 4.0)
    return PlotMap(
        { x -> pad + (x - xmin) / (xmax - xmin) * (W - 2 * pad) },
        { y -> H - pad - (y - ymin) / (ymax - ymin) * (H - 2 * pad) },
        { px -> xmin + (px - pad) / (W - 2 * pad) * (xmax - xmin) },
        { py -> ymin + (H - pad - py) / (H - 2 * pad) * (ymax - ymin) },
    )
}

@Composable
internal fun PlotImpl(
    o: Map<String, Any?>, modifier: Modifier, skin: Map<String, GStyle>,
    onTap: ((Double, Double) -> Unit)?, onDrag: ((Double, Double) -> Unit)?,
) {
    val c = L3.c; val f = L3.f
    val tm = rememberTextMeasurer(cacheSize = 48)
    val W = o.dd("w", 320.0).toFloat(); val H = o.dd("h", 220.0).toFloat()
    val drawAnim = o.b("draw") == true
    val prog = remember { Animatable(if (drawAnim && !Mo.still) 0f else 1f) }
    if (drawAnim && !Mo.still) LaunchedEffect(Unit) { prog.animateTo(1f, tween(1100, easing = Mo.std)) }
    val tap = rememberUpdatedState(onTap); val drag = rememberUpdatedState(onDrag)
    var m = modifier.fillMaxWidth().aspectRatio(W / H)
    o.s("alt")?.let { alt -> m = m.semantics { contentDescription = alt } }
    if (onTap != null) m = m.pointerInput(W) { detectTapGestures { p -> val s = size.width / W; tap.value?.invoke((p.x / s).toDouble(), (p.y / s).toDouble()) } }
    if (onDrag != null) m = m.pointerInput(W) {
        val s0 = { size.width / W }
        detectDragGestures(onDragStart = { p -> drag.value?.invoke((p.x / s0()).toDouble(), (p.y / s0()).toDouble()) }) { ch, _ ->
            ch.consume(); drag.value?.invoke((ch.position.x / s0()).toDouble(), (ch.position.y / s0()).toDouble())
        }
    }
    Canvas(m) {
        val s = size.width / W
        drawPlot(o, s, c, f.latin, f.math, tm, skin, prog.value)
    }
}

private fun DrawScope.drawPlot(
    o: Map<String, Any?>, s: Float, c: L3Colors, latin: FontFamily, math: FontFamily, tm: TextMeasurer, skin: Map<String, GStyle>, prog: Float,
) {
    val W = o.dd("w", 320.0); val H = o.dd("h", 220.0); val pad = 22.0
    val xmin = o.dd("xmin", -5.0); val xmax = o.dd("xmax", 5.0); val ymin = o.dd("ymin", -4.0); val ymax = o.dd("ymax", 4.0)
    fun sx(x: Double) = (pad + (x - xmin) / (xmax - xmin) * (W - 2 * pad)).toFloat() * s
    fun sy(y: Double) = (H - pad - (y - ymin) / (ymax - ymin) * (H - 2 * pad)).toFloat() * s
    fun u(v: Double) = v.toFloat() * s
    fun st(base: GS, el: String, cls: List<String>, builtin: (GS, String) -> Unit): GS {
        base.apply(skin[el]); cls.forEach { builtin(base, it); base.apply(skin["$el.$it"]) }; return base
    }
    fun line(a: Offset, b: Offset, g: GS) {
        val col = (g.stroke ?: return).let { it.copy(alpha = it.alpha * g.opacity) }
        drawLine(col, a, b, g.width * s, pathEffect = g.dash?.let { PathEffect.dashPathEffect(FloatArray(it.size) { i -> it[i] * s }) })
    }

    // grid
    if (o.b("grid") != false) {
        val g = st(GS(stroke = c.grid, width = 1f), "g-grid", emptyList()) { _, _ -> }
        var x = ceil(xmin)
        while (x <= xmax) { line(Offset(sx(x), u(pad - 6)), Offset(sx(x), u(H - pad + 6)), g); x += 1.0 }
        var y = ceil(ymin)
        while (y <= ymax) { line(Offset(u(pad - 6), sy(y)), Offset(u(W - pad + 6), sy(y)), g); y += 1.0 }
    }
    // axes with their arrows
    val ax = st(GS(stroke = c.axis, width = 1.4f), "g-axis", emptyList()) { _, _ -> }
    val arrowFill = skin["g-arrow"]?.fill ?: c.axis
    if (ymin <= 0 && ymax >= 0) {
        val e = Offset(u(W - pad + 10), sy(0.0)); line(Offset(u(pad - 8), sy(0.0)), e, ax); arrow(e, 1f, 0f, s * ax.width / 1.4f, arrowFill)
    }
    if (xmin <= 0 && xmax >= 0) {
        val e = Offset(sx(0.0), u(pad - 10)); line(Offset(sx(0.0), u(H - pad + 8)), e, ax); arrow(e, 0f, -1f, s * ax.width / 1.4f, arrowFill)
    }
    // tick labels and axis names
    if (o.b("labels") != false) {
        val gt = st(GS(fill = c.ink3, fontSize = 10.5f, fontWeight = 500), "g-t", emptyList()) { _, _ -> }
        val stepX = o.d("stepX")?.takeIf { it != 0.0 } ?: if (xmax - xmin > 12) 2.0 else 1.0
        val stepY = o.d("stepY")?.takeIf { it != 0.0 } ?: if (ymax - ymin > 12) 2.0 else 1.0
        var x = ceil(xmin / stepX) * stepX
        while (x <= xmax) {
            if (x != 0.0) svgText(tm.svg(if (x < 0) "−" + jsNum(-x) else jsNum(x), latin, gt.fontSize * s, gt.fontWeight, density = this), sx(x), sy(0.0) + u(14.0), 1, gt.fill!!)
            x += stepX
        }
        var y = ceil(ymin / stepY) * stepY
        while (y <= ymax) {
            if (y != 0.0) svgText(tm.svg(if (y < 0) "−" + jsNum(-y) else jsNum(y), latin, gt.fontSize * s, gt.fontWeight, density = this), sx(0.0) - u(6.0), sy(y) + u(4.0), 2, gt.fill!!)
            y += stepY
        }
        val ga = st(GS(fill = c.ink2, fontSize = 12f, fontWeight = 600), "g-ax", emptyList()) { _, _ -> }
        svgText(tm.svg("x", math, ga.fontSize * s, ga.fontWeight, italic = true, density = this, lg = STIX_LG), u(W - pad + 8), sy(0.0) - u(6.0), 0, ga.fill!!)
        svgText(tm.svg("y", math, ga.fontSize * s, ga.fontWeight, italic = true, density = this, lg = STIX_LG), sx(0.0) + u(6.0), u(pad - 8), 0, ga.fill!!)
    }
    // shading under a curve
    o.maps("shade").forEach { sh ->
        val a = sh.dd("a", 0.0); val b = sh.dd("b", 0.0); val fn = sh.g("f").fn() ?: return@forEach
        val g = st(GS(fill = c.pri, opacity = .14f), "g-shade", classes(sh.s("cls"))) { _, _ -> }
        val p = Path().apply {
            moveTo(sx(a), sy(0.0))
            for (i in 0..60) { val x = a + (b - a) * i / 60; lineTo(fix1(sx(x) / s) * s, fix1(sy(fn(x)) / s) * s) }
            lineTo(sx(b), sy(0.0)); close()
        }
        drawPath(p, g.fill!!, alpha = g.opacity)
    }
    // asymptotes
    o.maps("asym").forEach { a ->
        val g = st(GS(stroke = c.bad, width = 1.3f, dash = floatArrayOf(5f, 4f), opacity = .8f), "g-asym", classes(a.s("cls"))) { _, _ -> }
        a.d("x")?.let { x -> line(Offset(sx(x), u(pad - 6)), Offset(sx(x), u(H - pad + 6)), g) }
        a.d("y")?.let { y -> line(Offset(u(pad - 6), sy(y)), Offset(u(W - pad + 6), sy(y)), g) }
    }
    // curves
    val draw = o.b("draw") == true
    o.maps("fns").forEach { fnO ->
        val fn = fnO.g("f").fn() ?: return@forEach
        val g = st(GS(stroke = c.curve, width = 2.6f), "g-curve", classes(fnO.s("cls"))) { g, k ->
            when (k) { "c2" -> g.stroke = c.curve2; "ghost" -> { g.stroke = c.ink3; g.width = 1.8f; g.dash = floatArrayOf(4f, 5f); g.opacity = .7f } }
        }
        c.css(fnO.g("color"))?.let { g.stroke = it }
        if (draw) g.dash = null // .graph.draw .g-curve: stroke-dasharray 1 (pathLength 1) wins over the class dash …
        if (fnO.b("dash") == true) g.dash = if (draw) null else floatArrayOf(5f, 5f) // … and an inline 5 5 on pathLength 1 draws solid
        val a = fnO.d("a") ?: xmin; val b = fnO.d("b") ?: xmax
        val p = Path(); var pen = false; val n = 220
        for (i in 0..n) {
            val x = a + (b - a) * i / n; val y = fn(x)
            if (!y.isFinite() || y > ymax + 6 || y < ymin - 6) { pen = false; continue }
            val px = fix1(sx(x) / s) * s; val py = fix1(sy(y) / s) * s
            if (pen) p.lineTo(px, py) else p.moveTo(px, py)
            pen = true
        }
        val col = g.stroke!!.let { it.copy(alpha = it.alpha * g.opacity) }
        val stroke = Stroke(g.width * s, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = g.dash?.let { d -> PathEffect.dashPathEffect(FloatArray(d.size) { i -> d[i] * s }) })
        if (draw && prog < 1f) {
            val pm = PathMeasure().apply { setPath(p, false) }
            val seg = Path(); pm.getSegment(0f, pm.length * prog, seg, true)
            drawPath(seg, col, style = stroke)
        } else drawPath(p, col, style = stroke)
    }
    // straight lines
    o.maps("lines").forEach { l ->
        val g = st(GS(stroke = c.acc, width = 1.8f), "g-line", classes(l.s("cls"))) { g, k ->
            when (k) { "tan" -> { g.stroke = c.acc; g.dash = null }; "tl-guide" -> { g.stroke = c.ink3; g.dash = floatArrayOf(3f, 4f); g.width = 1.2f } }
        }
        line(Offset(sx(l.dd("x1", 0.0)), sy(l.dd("y1", 0.0))), Offset(sx(l.dd("x2", 0.0)), sy(l.dd("y2", 0.0))), g)
    }
    // points and their labels
    o.maps("points").forEach { pt ->
        val cls = classes(pt.s("cls")) + (if (pt.b("open") == true) listOf("open") else emptyList())
        val g = st(GS(fill = c.surface, stroke = c.curve, width = 2.4f, r = pt.d("r")?.toFloat()?.takeIf { it != 0f } ?: 4.5f), "g-pt", cls) { g, k ->
            when (k) {
                "solid" -> g.fill = c.curve
                "acc" -> { g.stroke = c.acc; g.fill = c.acc }
                "drag" -> { g.fill = c.pri; g.stroke = c.surface; g.width = 3f; g.r = 9f; g.shadow = true }
            }
        }
        val ctr = Offset(sx(pt.dd("x", 0.0)), sy(pt.dd("y", 0.0))); val r = g.r!! * s
        if (g.shadow) dropShadowCircle(ctr, r + g.width * s / 2, s)
        g.fill?.let { drawCircle(it, r, ctr, alpha = g.opacity, style = Fill) }
        g.stroke?.let { drawCircle(it, r, ctr, alpha = g.opacity, style = Stroke(g.width * s)) }
        pt.s("label")?.takeIf { it.isNotEmpty() }?.let { lab ->
            val gl = st(GS(fill = c.ink, stroke = c.surface, width = 3f, fontSize = 11f, fontWeight = 600), "g-pl", emptyList()) { _, _ -> }
            svgText(tm.svg(lab, latin, gl.fontSize * s, gl.fontWeight, density = this), ctr.x + u(pt.d("dx") ?: 8.0), ctr.y + u(pt.d("dy") ?: -8.0), 0, gl.fill!!, gl.stroke, gl.width * s)
        }
    }
}

/** toFixed(1) */
private fun fix1(v: Float): Float = (v * 10.0).roundToLong() / 10f

/* ═══════════ EMM.numberLine ═══════════ */

/** EMM.numberLine.map(o) */
class NumberLineMap(val sx: (Double) -> Double, val ix: (Double) -> Double)

fun numberLineMap(o: Map<String, Any?>): NumberLineMap {
    val W = o.dd("w", 320.0); val pad = 18.0; val min = o.dd("min", -5.0); val max = o.dd("max", 5.0)
    return NumberLineMap({ x -> pad + (x - min) / (max - min) * (W - 2 * pad) }, { px -> min + (px - pad) / (W - 2 * pad) * (max - min) })
}

@Composable
internal fun NumberLineImpl(
    o: Map<String, Any?>, modifier: Modifier, skin: Map<String, GStyle>,
    onTap: ((Double, Double) -> Unit)?, onDrag: ((Double, Double) -> Unit)?,
) {
    val c = L3.c; val f = L3.f
    val tm = rememberTextMeasurer(cacheSize = 32)
    val W = o.dd("w", 320.0).toFloat(); val H = 64f
    // svg text with no class of its own inherits the page font (body: 16px Plex Arabic, black fill)
    val inh = LocalTs.current
    val inhFam = inh.fontFamily ?: f.body
    val inhSize = if (inh.fontSize.isSpecified) inh.fontSize else 16.sp
    val tap = rememberUpdatedState(onTap); val drag = rememberUpdatedState(onDrag)
    var m = modifier.fillMaxWidth().aspectRatio(W / H)
    o.s("alt")?.let { alt -> m = m.semantics { contentDescription = alt } }
    if (onTap != null) m = m.pointerInput(W) { detectTapGestures { p -> val s = size.width / W; tap.value?.invoke((p.x / s).toDouble(), (p.y / s).toDouble()) } }
    if (onDrag != null) m = m.pointerInput(W) {
        val s0 = { size.width / W }
        detectDragGestures(onDragStart = { p -> drag.value?.invoke((p.x / s0()).toDouble(), (p.y / s0()).toDouble()) }) { ch, _ ->
            ch.consume(); drag.value?.invoke((ch.position.x / s0()).toDouble(), (ch.position.y / s0()).toDouble())
        }
    }
    Canvas(m) {
        val s = size.width / W
        val pad = 18.0; val min = o.dd("min", -5.0); val max = o.dd("max", 5.0)
        fun sx(x: Double) = (pad + (x - min) / (max - min) * (W - 2 * pad)).toFloat() * s
        fun u(v: Double) = v.toFloat() * s
        fun st(base: GS, el: String, cls: List<String>, builtin: (GS, String) -> Unit): GS {
            base.apply(skin[el]); cls.forEach { builtin(base, it); base.apply(skin["$el.$it"]) }; return base
        }
        val y0 = u(34.0)
        val axis = st(GS(stroke = c.axis, width = 1.6f), "nl-axis", emptyList()) { _, _ -> }
        drawLine(axis.stroke!!, Offset(u(pad - 10), y0), Offset(u(W - pad + 10), y0), axis.width * s)
        val arrowFill = skin["g-arrow"]?.fill ?: c.axis
        drawPath(svgPath("M${W - pad + 12} 34 l-7 -4 v8 z", 0f, 0f, s, s), arrowFill)
        drawPath(svgPath("M${pad - 12} 34 l7 -4 v8 z", 0f, 0f, s, s), arrowFill)
        o.maps("ranges").forEach { r ->
            val g = st(GS(stroke = c.pri, width = 6f, opacity = .85f), "nl-range", classes(r.s("cls"))) { _, _ -> }
            val a = r.dd("a", 0.0); val b = r.dd("b", 0.0)
            val xa = if (a == Double.NEGATIVE_INFINITY) u(pad - 8) else sx(a)
            val xb = if (b == Double.POSITIVE_INFINITY) u(W - pad + 8) else sx(b)
            drawLine(g.stroke!!, Offset(xa, y0), Offset(xb, y0), g.width * s, cap = StrokeCap.Round, alpha = g.opacity)
        }
        val tick = st(GS(stroke = c.axis, width = 1.4f), "nl-tick", emptyList()) { _, _ -> }
        val gt = st(GS(fill = c.ink3, fontSize = 10.5f, fontWeight = 500), "g-t", emptyList()) { _, _ -> }
        val step = o.d("step")?.takeIf { it > 0 } ?: 1.0
        var x = min
        while (x <= max) {
            drawLine(tick.stroke!!, Offset(sx(x), u(29.0)), Offset(sx(x), u(39.0)), tick.width * s)
            if (o.b("hideLabels") != true) svgText(tm.svg(if (x < 0) "−" + jsNum(-x) else jsNum(x), f.latin, gt.fontSize * s, gt.fontWeight, density = this), sx(x), u(56.0), 1, gt.fill!!)
            x += step
        }
        o.maps("points").forEach { p ->
            val cls = (if (p.b("open") == true) listOf("open") else emptyList()) + classes(p.s("cls"))
            val g = st(GS(fill = c.pri, stroke = c.surface, width = 2.5f, r = 6f), "nl-pt", cls) { g, k ->
                when (k) {
                    "open" -> { g.fill = c.surface; g.stroke = c.pri; g.width = 2.5f }
                    "drag" -> { g.r = 10f; g.shadow = true }
                    "ok" -> g.fill = c.ok
                    "bad" -> g.fill = c.bad
                }
            }
            val ctr = Offset(sx(p.dd("x", 0.0)), y0); val r = g.r!! * s
            if (g.shadow) dropShadowCircle(ctr, r + g.width * s / 2, s)
            g.fill?.let { drawCircle(it, r, ctr, alpha = g.opacity) }
            g.stroke?.let { drawCircle(it, r, ctr, alpha = g.opacity, style = Stroke(g.width * s)) }
            p.s("label")?.takeIf { it.isNotEmpty() }?.let { lab ->
                val gl = GS(fill = Color.Black, fontSize = inhSize.value, fontWeight = 400).also { it.apply(skin["g-pl"]) }
                val fam = if (skin["g-pl"]?.fontSize != null) f.latin else inhFam
                svgText(tm.svg(lab, fam, if (skin["g-pl"]?.fontSize != null) gl.fontSize * s else inhSize.value * s, gl.fontWeight, density = this, lg = if (fam == f.math) STIX_LG else 0f), ctr.x, u(18.0), 1, gl.fill!!)
            }
        }
    }
}

