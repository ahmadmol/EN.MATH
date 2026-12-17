package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.octPath
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import com.ahmadmol.enmath.l3.core.mix
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt

/* ═══════════ small helpers ═══════════ */

internal val INK = Color(16, 20, 30)
internal fun TextStyle.lh(v: Float) = copy(lineHeight = v.em)
internal fun TextStyle.w(v: Int) = copy(fontWeight = FontWeight(v))
/** an isolated LTR run (span dir="ltr") inside running text */
internal fun ltr(s: String) = "⁦$s⁩"
/** inline maths in Tx markup */
internal fun mm(tex: String) = "\$" + tex + "\$"
/** the prototype's tiny html in strings (<b>) → Tx markup */
internal fun html(s: String) = s.replace(Regex("<b>(.*?)</b>")) { "{b|" + it.groupValues[1] + "}" }
internal val static get() = EM.st.static
internal fun full() = EM.st.presence[EM.st.stage] == "full"
internal val rtl @Composable get() = LocalLayoutDirection.current == LayoutDirection.Rtl

/** --e1 of the premium layer + --hl, as on .card */
internal fun Modifier.e1hl(shape: Shape, c: L3Colors): Modifier =
    (if (c.dark) this else this
        .dropShadow(shape, Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = INK.copy(alpha = .05f)))
        .dropShadow(shape, Shadow(radius = 10.dp, spread = (-4).dp, offset = DpOffset(0.dp, 3.dp), color = INK.copy(alpha = .08f))))
        .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = if (c.dark) .05f else .7f)))

/** --hl only */
internal fun Modifier.hlOnly(shape: Shape, c: L3Colors): Modifier =
    innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = if (c.dark) .05f else .7f)))

/** inset 0 0 0 w color */
internal fun Modifier.ring(shape: Shape, w: Dp, color: Color): Modifier = border(w, color, shape)

/** a 0-blur offset copy under the shape (box-shadow: 0 dy 0 color) */
internal fun Modifier.ledge(shape: Shape, dy: Dp, color: Color): Modifier =
    dropShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, dy), color = color))

/** radial-gradient(rx ry at cx cy, stops…) as an ellipse: rx, ry, cx, cy as fractions of the box */
internal fun DrawScope.ellipseGrad(cx: Float, cy: Float, rx: Float, ry: Float, vararg stops: Pair<Float, Color>, box: Size = size) {
    val ex = box.width * rx; val ey = box.height * ry
    if (ex <= 0f || ey <= 0f) return
    val o = Offset(box.width * cx, box.height * cy)
    scale(1f, ey / ex, pivot = o) {
        drawRect(Brush.radialGradient(colorStops = stops, center = o, radius = ex), topLeft = Offset(0f, o.y - (o.y) * ex / ey), size = Size(box.width, box.height * ex / ey))
    }
}

/* ═══════════ motion (CSS keyframes; static renders take the end state) ═══════════ */

/** 0 → 1 once, after [delayMs], over [dur]; the end value at once in static renders */
@Composable
internal fun anim(dur: Int, delayMs: Int = 0, easing: Easing = LinearEasing, key: Any? = Unit): Animatable<Float, AnimationVector1D> {
    val still = static || dur <= 0
    val a = remember(key) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(key) { if (!still && a.value < 1f) { if (delayMs > 0) delay(delayMs.toLong()); a.animateTo(1f, tween(dur, easing = easing)) } }
    return a
}

/** @keyframes fade-up: opacity 0, 10 px lower → in place */
@Composable
internal fun Modifier.fadeUp(delayMs: Int = 0, dur: Int = Mo.lg, dy: Dp = 10.dp, key: Any? = Unit): Modifier {
    val a = anim(dur, delayMs, Mo.dec, key)
    return graphicsLayer { val e = a.value; alpha = e.coerceIn(0f, 1f); translationY = (1f - e) * dy.toPx() }
}

/** @keyframes pop: scale .6 + fade → 1 */
@Composable
internal fun Modifier.pop(delayMs: Int = 0, dur: Int = Mo.lg, easing: Easing = Mo.spring, from: Float = .6f, key: Any? = Unit): Modifier {
    val a = anim(dur, delayMs, easing, key)
    return graphicsLayer { val e = a.value; val s = from + (1f - from) * e; scaleX = s; scaleY = s; alpha = e.coerceIn(0f, 1f) }
}

/** @keyframes shake (6 px) */
@Composable
internal fun Modifier.shake(delayMs: Int = 0, dur: Int = 420, key: Any? = Unit): Modifier {
    val a = anim(if (Mo.still) 0 else dur, delayMs, Mo.std, key)
    return graphicsLayer {
        val v = a.value
        fun seg(a0: Float, a1: Float, v0: Float, v1: Float) = v0 + (v1 - v0) * ((v - a0) / (a1 - a0))
        val x = when { v < .2f -> seg(0f, .2f, 0f, -6f); v < .4f -> seg(.2f, .4f, -6f, 6f); v < .6f -> seg(.4f, .6f, 6f, -4f); v < .8f -> seg(.6f, .8f, -4f, 3f); else -> seg(.8f, 1f, 3f, 0f) }
        translationX = x * density
    }
}

/** a long formula shrinks to fit its line (never below [min]) instead of overflowing (fitMath) */
internal fun Modifier.fitW(min: Float = .78f, start: Boolean = false): Modifier = layout { m, c ->
    val p = m.measure(Constraints(maxHeight = c.maxHeight))
    if (!c.hasBoundedWidth || p.width <= c.maxWidth) layout(p.width, p.height) { p.placeRelative(0, 0) }
    else {
        // still too wide at [min]: the LTR .mb overflows as a centred flex line (both sides) or, at flex-start, to the right
        val s = max(min, c.maxWidth.toFloat() / p.width)
        val w = (p.width * s).roundToInt(); val lw = w.coerceAtMost(c.maxWidth)
        layout(lw, (p.height * s).roundToInt()) {
            p.placeWithLayer(if (start) 0 else (lw - w) / 2, 0) { scaleX = s; scaleY = s; transformOrigin = TransformOrigin(0f, 0f) }
        }
    }
}

/** .mb: display maths on its own line ([align] start = .ex-steps, centre otherwise) */
@Composable
internal fun MBox(tex: String, size: TextUnit, modifier: Modifier = Modifier, start: Boolean = false, pad: Dp = 8.dp, color: Color = Color.Unspecified) {
    Box(modifier.fillMaxWidth().padding(vertical = pad), contentAlignment = if (start) Alignment.CenterStart else Alignment.Center) {
        M(tex, Modifier.fitW(start = start), size = size, color = color)
    }
}

/* ═══════════ step heads ═══════════ */

/** .kind-pill (cls: "", twin, try) */
@Composable
internal fun KindPill(icon: String, txt: String, cls: String = "", modifier: Modifier = Modifier) {
    val c = L3.c
    val (bg, fg, ic) = when (cls) {
        "twin" -> Triple(c.accCont, c.onAccCont, c.acc)
        "try" -> Triple(c.goldCont, c.ink, c.gold)
        else -> Triple(c.surface2, c.ink2, c.pri)
    }
    Row(
        modifier.clip(Pill).background(bg).padding(start = 7.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 16.dp, color = ic)
        Tx(txt, style = L3.t.micro.w(600).lh(1.3f), color = fg, maxLines = 1)
    }
}

/** .pl-sh-art: the soft tile behind a step's art */
@Composable
internal fun ArtTile(size: Dp, radius: Dp, content: @Composable BoxScope.() -> Unit) {
    val c = L3.c
    val sh = r(radius)
    Box(
        Modifier.size(size).e1hl(sh, c).clip(sh)
            .drawBehind { softFill(c, 18.dp.toPx()) }
            .border(1.dp, mix(c.pri, .12f), sh),
        contentAlignment = Alignment.Center, content = content,
    )
}

/** radial-gradient(circle at 40% 30%, surface, pri-soft) */
internal fun DrawScope.softFill(c: L3Colors, @Suppress("UNUSED_PARAMETER") rad: Float = 0f) {
    val o = Offset(size.width * .4f, size.height * .3f)
    val far = kotlin.math.hypot(size.width - o.x, size.height - o.y)
    drawRect(Brush.radialGradient(listOf(c.surface, c.priSoft), center = o, radius = far))
}

/** .pl-sh: art tile + kind pill (+ h2 title) */
@Composable
internal fun StepHead(art: String?, artSize: Dp, pill: @Composable () -> Unit, title: String? = null) {
    val bac = EM.isBac
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (art != null) ArtTile(if (bac) 48.dp else 56.dp, if (bac) 15.dp else 18.dp) { Ill(art, artSize) }
        Column(Modifier.weight(1f)) {
            pill()
            if (title != null) Tx(title, Modifier.padding(top = 6.dp), style = L3.t.h2)
        }
    }
}

/** .q-text (the question sentence) */
@Composable
internal fun qText(size: Float = 18f): TextStyle = TextStyle(fontFamily = L3.t.bodyFam, fontWeight = FontWeight.W500, fontSize = L3.t.sz(size)).lh(1.6f)

/* ═══════════ the question card, maths panel ═══════════ */

/**
 * .q-math: the maths panel. [inCard] = inside .pl-qcard (dashed top edge, bleeds to the card's sides).
 * The panel's background is the radial wash of .scr.player .q-math.
 */
@Composable
internal fun QMath(tex: String, modifier: Modifier = Modifier, inCard: Boolean = false, kp: Boolean = false) {
    val c = L3.c
    val sh = r(20.dp)
    val wash = mix(c.surface2, .55f, c.surface)
    var m = modifier.fillMaxWidth().e1hl(sh, c).clip(sh)
        .drawBehind { ellipseGrad(.5f, 0f, 1.2f, 1.4f, 0f to c.surface, 1f to wash) }
    m = if (inCard) m.drawBehind {
        val w = 1.dp.toPx(); val rr = 20.dp.toPx(); val y = w / 2
        val p = Path().apply {
            moveTo(y, rr); arcTo(Rect(y, y, y + 2 * rr, y + 2 * rr), 180f, 90f, false)
            lineTo(size.width - rr, y); arcTo(Rect(size.width - y - 2 * rr, y, size.width - y, y + 2 * rr), 270f, 90f, false)
        }
        drawPath(p, c.line2, style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))))
    } else m.border(1.dp, c.line, sh)
    val pad = if (inCard) (if (kp) Triple(12.dp, 12.dp, 4.dp) else Triple(12.dp, 16.dp, 8.dp)) else Triple(12.dp, 20.dp, 20.dp)
    Box(m.padding(start = pad.first, end = pad.first, top = pad.second, bottom = pad.third)) { MBox(tex, L3.t.math) }
}

/* ═══════════ answer options of the player's own steps (try, worked example) ═══════════ */

/**
 * .q-area .opt: [mark] "" · on (aria-pressed) · ok · bad. [grid] = in a 2/3-column grid (smaller corner mark).
 * Right / wrong options without a letter key carry a small check / cross badge at the end.
 */
@Composable
internal fun POpt(mark: String, modifier: Modifier = Modifier, grid: Boolean = false, enabled: Boolean = true, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val c = L3.c
    val bac = EM.isBac
    val sh = r(if (bac) 14.dp else 18.dp)
    val (bd, bg, ledge) = when (mark) {
        "on" -> Triple(c.pri, c.priSoft, mix(c.pri, .5f))
        "ok" -> Triple(c.ok, c.okCont, mix(c.ok, .55f))
        "bad" -> Triple(c.bad, c.badCont, mix(c.bad, .55f))
        else -> Triple(c.line2, c.surface, if (c.dark) Color.Black.copy(alpha = .35f) else mix(c.line2, .85f))
    }
    val settle = if (mark == "ok" || mark == "bad") Modifier.settle(key = mark) else Modifier
    var m = modifier.then(settle).press(enabled = enabled, scale = .975f, onClick = onClick)
    if (mark == "on") m = m.dropShadow(sh, Shadow(radius = 20.dp, spread = (-16).dp, offset = DpOffset(0.dp, 12.dp), color = mix(c.pri, .9f)))
    if (mark == "" && !c.dark) m = m.dropShadow(sh, Shadow(radius = 18.dp, spread = (-16).dp, offset = DpOffset(0.dp, 10.dp), color = INK.copy(alpha = .4f)))
    m = m.ledge(sh, 2.dp, ledge)
    m = m.clip(sh).background(bg)
    if (mark == "") m = m.hlOnly(sh, c)
    m = m.border(if (mark == "") 1.5.dp else 2.5.dp, bd, sh)
    Box(m.heightIn(min = if (bac) 52.dp else 58.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 17.5.dp, vertical = if (bac) 9.5.dp else 13.5.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically, content = content,
        )
        if (mark == "ok" || mark == "bad") {
            val s = if (grid) 16.dp else 20.dp
            OkBadge(mark == "ok", s, if (grid) Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp) else Modifier.align(Alignment.CenterEnd).padding(end = 10.dp), bg)
        }
    }
}

/** @keyframes qt-settle: .97 → 1.015 → 1 */
@Composable
internal fun Modifier.settle(key: Any? = Unit): Modifier {
    val a = anim(Mo.lg, 0, Mo.spring2, key)
    return graphicsLayer { val s = .97f + .03f * a.value; scaleX = s; scaleY = s }
}

/** the small check / cross disc of a marked option (mask-cut check over the option's colour) */
@Composable
internal fun OkBadge(ok: Boolean, size: Dp, modifier: Modifier, under: Color) {
    val c = L3.c
    Canvas(modifier.size(size).pop(0, Mo.md, Mo.spring2, from = .3f)) {
        val k = this.size.width / 20f
        drawCircle(if (ok) c.ok else c.bad)
        val st = Stroke(2.3f * k, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
        val p = Path()
        if (ok) { p.moveTo(5.8f * k, 10.4f * k); p.relativeLineTo(2.8f * k, 2.8f * k); p.relativeLineTo(5.6f * k, -5.8f * k) }
        else { p.moveTo(6.8f * k, 6.8f * k); p.relativeLineTo(6.4f * k, 6.4f * k); p.moveTo(13.2f * k, 6.8f * k); p.relativeLineTo(-6.4f * k, 6.4f * k) }
        drawPath(p, under, style = st)
    }
}

/** .q-area .tok (the concept's operation keys) */
@Composable
internal fun Tok(modifier: Modifier = Modifier, disabled: Boolean = false, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val c = L3.c
    val sh = r(14.dp)
    Row(
        modifier.graphicsLayer { alpha = if (disabled) .35f else 1f }
            .press(enabled = !disabled, scale = 1f, dy = 3.dp, onClick = onClick)
            .ledge(sh, 3.dp, c.line2).clip(sh).background(c.surface).hlOnly(sh, c).border(1.5.dp, c.line2, sh)
            .heightIn(min = 50.dp).widthIn(min = 64.dp).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

/* ═══════════ figures ═══════════ */

/** .fb2: a fraction bar of [n] parts, the first [on] shaded */
@Composable
internal fun FBar(n: Int, on: Int, h: Dp, modifier: Modifier = Modifier) {
    val c = L3.c
    val sh = r(10.dp)
    val edge = mix(c.ink3, .7f)
    val sep = mix(c.ink3, .55f)
    val top = mix(c.pri, .72f, Color.White)
    Box(modifier.height(h).ledge(sh, 2.dp, c.line).clip(sh).background(c.surface).border(1.5.dp, edge, sh)) {
        Canvas(Modifier.fillMaxSize().padding(1.5.dp)) {
            val w = size.width / n
            for (k in 0 until n) {
                if (k < on) drawRect(Brush.verticalGradient(listOf(top, c.pri)), Offset(k * w, 0f), Size(w, size.height))
                if (k < n - 1) drawLine(sep, Offset((k + 1) * w, 0f), Offset((k + 1) * w, size.height), 1.dp.toPx())
            }
        }
    }
}

/** .two-bars: 6/8 and 3/4 side by side (always left to right) */
@Composable
internal fun TwoBars(modifier: Modifier = Modifier) {
    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for ((tex, n, on) in listOf(Triple("\\frac{6}{8}", 8, 6), Triple("\\frac{3}{4}", 4, 3))) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) { M(tex, size = L3.t.sz(16f * 1.12f)) }
                    FBar(n, on, 30.dp, Modifier.weight(1f))
                }
            }
        }
    }
}

/** .vals: the table of values near 2 */
@Composable
internal fun Vals(modifier: Modifier = Modifier) {
    val c = L3.c
    val sh = r(12.dp)
    val rows = listOf(listOf("x", "1.99", "2.01", "2.1"), listOf("f(x)", "3.99", "4.01", "4.1"))
    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier.fillMaxWidth().clip(sh).background(c.surface).border(1.dp, c.line, sh)) {
            rows.forEachIndexed { ri, row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    row.forEachIndexed { ci, v ->
                        val h = ci == 0
                        Box(
                            Modifier.weight(1f).fillMaxHeight().background(if (h) c.surface2 else Color.Transparent)
                                .drawBehind {
                                    val w = 1.dp.toPx()
                                    if (ci < 3) drawLine(c.line, Offset(size.width - w / 2, 0f), Offset(size.width - w / 2, size.height), w)
                                    if (ri == 0) drawLine(c.line, Offset(0f, size.height - w / 2), Offset(size.width, size.height - w / 2), w)
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val st = if (h) TextStyle(fontFamily = L3.f.math, fontStyle = FontStyle.Italic, fontWeight = FontWeight.W500, fontSize = L3.t.sz(14.4f))
                            else L3.t.num(14.4f, 500, 1.55f)
                            Tx(v, style = st.lh(1.55f), color = c.ink, align = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

/** .pl-key: the rule in words, then the same rule in symbols */
@Composable
internal fun PlKey(rule: String, formula: String, modifier: Modifier = Modifier) {
    val c = L3.c
    val sh = r(20.dp)
    Column(modifier.fillMaxWidth().clip(sh).background(c.priSoft).border(1.dp, mix(c.pri, .16f), sh)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Ic("spark", Modifier.padding(top = 2.dp), size = 20.dp, color = c.pri)
            Tx(html(rule), Modifier.weight(1f), style = L3.t.bodyS.lh(1.7f), color = c.ink)
        }
        Box(
            Modifier.fillMaxWidth().background(c.surface)
                .drawBehind {
                    val g = 18.dp.toPx(); val w = 1.dp.toPx()
                    val x0 = (size.width - g) / 2 % g; val y0 = (size.height - g) / 2 % g
                    var x = x0; while (x < size.width) { drawRect(c.grid, Offset(x, 0f), Size(w, size.height)); x += g }
                    var y = y0; while (y < size.height) { drawRect(c.grid, Offset(0f, y), Size(size.width, w)); y += g }
                    drawLine(mix(c.pri, .16f), Offset(0f, w / 2), Offset(size.width, w / 2), w)
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) { MBox(formula, L3.t.math) }
    }
}

/* ═══════════ the hint button, badge ═══════════ */

/** .btn-hint (56, or 44 in the keypad bar) */
@Composable
internal fun HintBtn(size: Dp, enabled: Boolean, badge: Int?, inBar: Boolean = false, onClick: () -> Unit) {
    val c = L3.c
    val bg = if (enabled) c.hintCont else if (inBar) c.surface3 else c.surface2
    val fg = if (enabled) c.onHintCont else c.ink3
    Box(Modifier.size(size).press(enabled = enabled, scale = .94f, dy = 1.dp, label = EM.t("تلميح · يُفتح بعد أول محاولة", "Hint · unlocks after your first try"), onClick = onClick)) {
        var m = Modifier.fillMaxSize()
        if (enabled) m = m.dropShadow(CircleShape, Shadow(radius = 16.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = mix(c.hint, .7f)))
        m = m.clip(CircleShape).background(bg)
        if (enabled) m = m.innerShadow(CircleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = mix(c.hint, .26f)))
        Box(m, contentAlignment = Alignment.Center) { Ic("bulb", size = 24.dp, color = fg) }
        if (badge != null) HBadge(badge.toString(), Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp))
    }
}

/** .btn-hint .badge: hint-coloured count ringed by the page */
@Composable
internal fun HBadge(txt: String, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(
        modifier.heightIn(min = 18.dp).widthIn(min = 18.dp)
            .dropShadow(r(9.dp), Shadow(radius = 0.dp, spread = 2.dp, color = c.bg))
            .clip(r(9.dp)).background(c.hint).padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(txt, style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = 11.sp, lineHeight = 18.sp), color = c.surface) }
}

/* ═══════════ segmented progress ═══════════ */

/** one segment of .player-top .seg / .pl-res-seg: todo · done · fix · now */
@Composable
internal fun SegI(kind: String, modifier: Modifier, ringNow: Boolean = false, shimmer: Boolean = false) {
    val c = L3.c
    val sh = r(6.dp)
    val inf = rememberInfiniteTransition(label = "shim")
    val sx = if (shimmer && kind == "now" && !Mo.still) inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = Mo.soft)), label = "sx") else null
    var m = modifier.height(10.dp)
    if (ringNow && kind == "now") m = m.dropShadow(sh, Shadow(radius = 0.dp, spread = 2.dp, color = mix(c.pri, .4f)))
    m = m.clip(sh)
    m = when (kind) {
        "done" -> m.background(Brush.verticalGradient(listOf(mix(c.pri, .7f, Color.White), c.pri)))
            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .14f)))
        "fix" -> m.background(Brush.verticalGradient(listOf(mix(c.acc, .7f, Color.White), c.acc)))
            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .14f)))
        "now" -> m.background(mix(c.pri, .34f, c.surface3))
        else -> m.background(c.surface3).innerShadow(sh, Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = Color.Black.copy(alpha = if (ringNow) .08f else .09f)))
    }
    if (sx != null) m = m.drawBehind {
        // pl-shim: the sheen crosses during the first 55 % of each 2.6 s, then rests outside
        val p = (sx.value / .55f).coerceAtMost(1f)
        val x = -size.width + 2 * size.width * p
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .6f), Color.Transparent), startX = x, endX = x + size.width))
    }
    Box(m)
}

/* ═══════════ the station tile (small, for the resume sheet) ═══════════ */

/** ui.tile('CURRENT', kind, {size}) with the glyph at 18 (.pl-res-art .tile .ico), no halo */
@Composable
internal fun MiniTile(kind: String, size: Dp, modifier: Modifier = Modifier) {
    val c = L3.c
    val path = remember { octPath() }
    val glyph = com.ahmadmol.enmath.l3.ui.KIND_IC[kind] ?: "book"
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val k = this.size.width / 100f
            scale(k, k, Offset.Zero) {
                translate(0f, 6f) { drawPath(path, mix(c.pri, .62f, Color.Black)) }
                drawPath(path, c.pri)
                drawPath(path, Brush.verticalGradient(0f to Color.White.copy(alpha = .34f), .55f to Color.White.copy(alpha = 0f), 1f to Color.Black.copy(alpha = .08f), startY = 0f, endY = 100f))
                rotate(-24f, Offset(34f, 26f)) { drawOval(Color.White.copy(alpha = .32f), Offset(20f, 19f), Size(28f, 14f)) }
            }
        }
        Box(Modifier.offset(y = (-3).dp)) { Ic(glyph, size = 18.dp, color = c.onPri) }
    }
}

/* ═══════════ slider (.range) ═══════════ */

/** input.range: 6 px track filled to the value, 24 px ringed thumb; left to right */
@Composable
internal fun Range(v: Float, min: Float, max: Float, modifier: Modifier = Modifier, onChange: (Float) -> Unit) {
    val c = L3.c
    val frac = ((v - min) / (max - min)).coerceIn(0f, 1f)
    fun pick(x: Float, w: Float, rad: Float) { val f = ((x - rad) / (w - 2 * rad)).coerceIn(0f, 1f); onChange(min + (max - min) * f) }
    Canvas(
        modifier.fillMaxWidth().height(32.dp)
            .pointerInput(min, max) { detectTapGestures { pick(it.x, size.width.toFloat(), 12.dp.toPx()) } }
            .pointerInput(min, max) { detectDragGestures { ch, _ -> pick(ch.position.x, size.width.toFloat(), 12.dp.toPx()) } },
    ) {
        val th = 6.dp.toPx(); val y = size.height / 2
        val tr = CornerRadius(3.dp.toPx())
        drawRoundRect(c.surface3, Offset(0f, y - th / 2), Size(size.width, th), tr)
        drawRoundRect(c.pri, Offset(0f, y - th / 2), Size(size.width * frac, th), tr)
        val rad = 12.dp.toPx()
        val cx = (rad + (size.width - 2 * rad) * frac)
        drawCircle(INK.copy(alpha = .06f), rad + 1.dp.toPx(), Offset(cx, y + 1.dp.toPx()))
        drawCircle(c.surface, rad, Offset(cx, y))
        drawCircle(c.pri, rad - 1.5.dp.toPx(), Offset(cx, y), style = Stroke(3.dp.toPx()))
    }
}

/* ═══════════ the art behind heroes (.art-hero::before) ═══════════ */

/** a soft pri glow in the box inset 12 % 8 % 4 % */
internal fun Modifier.heroGlow(c: L3Colors): Modifier = drawBehind {
    val l = size.width * .08f; val t = size.height * .12f; val b = size.height * .04f
    val box = Size(size.width - 2 * l, size.height - t - b)
    translate(l, t) { ellipseGrad(.5f, .5f, .5f, .5f, 0f to mix(c.pri, .18f), 1f to Color.Transparent, box = box) }
}
