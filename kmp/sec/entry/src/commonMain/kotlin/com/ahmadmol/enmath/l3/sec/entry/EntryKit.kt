package com.ahmadmol.enmath.l3.sec.entry

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Th
import com.ahmadmol.enmath.l3.core.L3Themes
import com.ahmadmol.enmath.l3.core.LocalL3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.res.Res
import com.ahmadmol.enmath.l3.res.allDrawableResources
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.Chars
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.LocalInk
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.press
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/* ═══════════ the cast (EMA.CHARS) ═══════════ */

internal fun cast(st: String): List<String> = Chars.all.filter { it.value.stage == st }.keys.toList().ifEmpty { if (st == "bac") listOf("bacm", "bacf") else listOf("g9f", "g9m") }
internal fun defChar(st: String) = if (st == "bac") "bacm" else "g9f"
internal fun mine(): String = EM.st.avatar[EM.st.stage] ?: defChar(EM.st.stage)

/* ═══════════ type helpers ═══════════ */

/** a text style in px (rem × the app's text size), weight, line height and family (default: the body family) */
@Composable
internal fun ts(px: Float, w: Int = 400, lh: Float = 1.55f, fam: FontFamily? = null): TextStyle =
    L3.t.base.copy(fontSize = L3.t.sz(px), fontWeight = FontWeight(w), lineHeight = lh.em, fontFamily = fam ?: L3.t.bodyFam)

/** the line box of an inline run inside a 16 px block (the parent's strut: 16 × 1.55), as a line-height multiple of [px] */
internal fun strut(px: Float): Float = 24.8f / px

/** CSS `ch` of a font size (the advance of "0"): the max-width of the prototype's paragraphs */
internal fun ch(n: Float, px: Float): Dp = (n * .6f * px * EM.st.fs).dp

/** the tokens of one stage, for a block that carries its own data-stage (stage cards, profile tiles) */
@Composable
internal fun StageTheme(stage: String, content: @Composable () -> Unit) {
    val cur = LocalL3.current
    val colors = L3Themes.of(stage, EM.st.theme == "dark")
    CompositionLocalProvider(LocalL3 provides L3Th(colors, cur.t, cur.f)) { Ink(colors.ink) { content() } }
}

/* ═══════════ geometry helpers ═══════════ */

/** CSS linear-gradient(<deg>, …): physical, never mirrored */
internal fun cssLinear(deg: Float, size: Size, vararg stops: Pair<Float, Color>): Brush {
    val a = deg * (kotlin.math.PI.toFloat() / 180f)
    val dx = sin(a); val dy = -cos(a)
    val len = abs(size.width * sin(a)) + abs(size.height * cos(a))
    val c = Offset(size.width / 2, size.height / 2)
    return Brush.linearGradient(*stops, start = c - Offset(dx, dy) * (len / 2), end = c + Offset(dx, dy) * (len / 2))
}

/** CSS radial-gradient(rx ry at cx cy, stops…): an elliptical gradient over the whole draw area */
internal fun DrawScope.ellipseRadial(cx: Float, cy: Float, rx: Float, ry: Float, vararg stops: Pair<Float, Color>, area: Size = size) {
    if (rx <= 0f || ry <= 0f) return
    val k = ry / rx
    clipRect(0f, 0f, area.width, area.height) {
        withTransform({ scale(1f, k, Offset(cx, cy)) }) {
            val top = cy - cy / k; val h = area.height / k
            drawRect(Brush.radialGradient(*stops, center = Offset(cx, cy), radius = rx), Offset(0f, top), Size(area.width, h))
        }
    }
}

/** a dashed rounded border (CSS border-style: dashed) */
internal fun Modifier.dashed(width: Dp, color: Color, radius: Dp, dash: Dp, gap: Dp): Modifier = drawWithContent {
    drawContent()
    val w = width.toPx()
    drawRoundRect(
        color, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(radius.toPx() - w / 2),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx()))),
    )
}

/** negative inline margins (margin: 0 -m): the box lays out m narrower on each side and overflows */
internal fun Modifier.negMargin(start: Dp = 0.dp, end: Dp = 0.dp): Modifier = layout { m, c ->
    val p = m.measure(c)
    val s = start.roundToPx(); val e = end.roundToPx()
    layout((p.width - s - e).coerceAtLeast(0), p.height) { p.placeRelative(-s, 0) }
}

/**
 * Absolute children in physical CSS coordinates (`top:4px;left:-6px`, `bottom:20%;right:9%`, `inset-inline-start:12px`):
 * the n-th child takes the n-th position; the layer fills its parent and never clips.
 */
@Composable
internal fun AbsLayer(pos: List<String>, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val parsed = remember(pos) { pos.map { s -> s.split(';').mapNotNull { kv -> kv.split(':').takeIf { it.size == 2 }?.let { it[0].trim() to it[1].trim() } }.toMap() } }
    Layout(content, modifier) { ms, cs ->
        val w = if (cs.hasBoundedWidth) cs.maxWidth else 0
        val h = if (cs.hasBoundedHeight) cs.maxHeight else 0
        val ps = ms.map { it.measure(Constraints()) }
        val rtl = layoutDirection == LayoutDirection.Rtl
        layout(w, h) {
            ps.forEachIndexed { i, p ->
                val m = parsed.getOrElse(i) { emptyMap() }
                fun v(k: String, tot: Int): Int? = m[k]?.let { s -> if (s.endsWith("%")) (s.dropLast(1).toFloat() / 100f * tot).roundToInt() else s.removeSuffix("px").toFloat().dp.roundToPx() }
                val left = v("left", w) ?: (if (rtl) v("inset-inline-end", w) else v("inset-inline-start", w))
                val right = v("right", w) ?: (if (rtl) v("inset-inline-start", w) else v("inset-inline-end", w))
                val x = left ?: right?.let { w - p.width - it } ?: ((w - p.width) / 2)
                val y = v("top", h) ?: v("bottom", h)?.let { h - p.height - it } ?: 0
                p.place(x, y)
            }
        }
    }
}

/* ═══════════ motion ═══════════ */

internal val EASE_IO = CubicBezierEasing(.42f, 0f, .58f, 1f)

/** a keyframe entrance (en-popin, en-up, fade-up, sy-pop…): from opacity 0, scale [s0], translateY [dy] (or [dyFrac] of the height) to none */
@Composable
internal fun Modifier.enter(delay: Int = 0, dur: Int = 550, easing: Easing = Mo.dec, s0: Float = 1f, dy: Dp = 0.dp, dyFrac: Float = 0f, fade: Boolean = true): Modifier {
    if (Mo.still) return this
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(delay.toLong()); a.animateTo(1f, tween(dur, easing = easing)) }
    return this.graphicsLayer {
        val v = a.value
        if (fade) alpha = v.coerceIn(0f, 1f)
        if (s0 != 1f) { val s = s0 + (1f - s0) * v; scaleX = s; scaleY = s }
        translationY = (1f - v) * (dy.toPx() + dyFrac * size.height)
    }
}

/** .stagger > *: fade-up var(--d-lg), 40 ms apart (capped at the 6th child) */
@Composable
internal fun Modifier.stg(i: Int): Modifier = enter(delay = minOf(i, 5) * 40, dur = 320, easing = Mo.dec, dy = 10.dp)

/** en-float: a slow bob (−5 px at the middle), phase-shifted like the CSS negative delays */
@Composable
internal fun Modifier.floaty(periodMs: Int, phaseMs: Int, amp: Dp = 5.dp): Modifier {
    if (Mo.still) return this
    val inf = rememberInfiniteTransition(label = "fl")
    val t = inf.animateFloat(0f, 1f, infiniteRepeatable(tween(periodMs, easing = LinearEasing)), label = "flt")
    val ph = phaseMs.toFloat() / periodMs
    return this.graphicsLayer {
        val v = ((t.value + ph) % 1f + 1f) % 1f
        val e = if (v < .5f) EASE_IO.transform(v * 2f) else 1f - EASE_IO.transform((v - .5f) * 2f)
        translationY = -amp.toPx() * e
    }
}

/** en-pop: a quick settle (.9 → 1.04 → 1) whenever [key] changes to true */
@Composable
internal fun Modifier.popOn(on: Boolean, dur: Int = 550): Modifier {
    val a = remember { Animatable(1f) }
    LaunchedEffect(on) { if (on && !Mo.still) { a.snapTo(0f); a.animateTo(1f, tween(dur, easing = LinearEasing)) } }
    return this.graphicsLayer {
        val v = a.value
        val s = if (v < .55f) .9f + (1.04f - .9f) * Mo.spring2.transform(v / .55f).coerceAtMost(1.2f) else 1.04f + (1f - 1.04f) * Mo.spring2.transform((v - .55f) / .45f)
        scaleX = s; scaleY = s
    }
}

/* ═══════════ the brand mark & the identity pattern ═══════════ */

/** ui.brand: two rounded squares make the eight-point star, the dot is the student; [anim] assembles it (en-sq, en-rot, pop) */
@Composable
internal fun Brand(size: Dp, modifier: Modifier = Modifier, anim: Boolean = false, fill: Color = LocalInk.current, dot: Color = L3.c.bg, shadow: Boolean = false) {
    val play = anim && !Mo.still
    val a = remember { Animatable(if (play) 0f else 1f) }
    val b = remember { Animatable(if (play) 0f else 1f) }
    val d = remember { Animatable(if (play) 0f else 1f) }
    if (play) {
        LaunchedEffect(Unit) { a.animateTo(1f, tween(700, easing = Mo.spring)) }
        LaunchedEffect(Unit) { delay(120); b.animateTo(1f, tween(950, easing = Mo.spring)) }
        LaunchedEffect(Unit) { delay(600); d.animateTo(1f, tween(500, easing = Mo.spring)) }
    }
    fun DrawScope.mark(fa: Color, fb: Color, fd: Color?, blur: Boolean) {
        val k = this.size.width / 100f
        val c = Offset(50 * k, 50 * k)
        val r = CornerRadius(10 * k)
        val av = a.value; val bv = b.value; val dv = d.value
        val sa = .3f + .7f * av
        scale(sa, sa, c) { drawRoundRect(fa.copy(alpha = fa.alpha * av.coerceIn(0f, 1f)), Offset(18 * k, 18 * k), Size(64 * k, 64 * k), r) }
        val sb = .6f + .4f * bv
        rotate(45f * bv, c) { scale(sb, sb, c) { drawRoundRect(fb.copy(alpha = fb.alpha * bv.coerceIn(0f, 1f)), Offset(18 * k, 18 * k), Size(64 * k, 64 * k), r) } }
        if (fd != null) { val sd = .6f + .4f * dv; scale(sd, sd, c) { drawCircle(fd.copy(alpha = fd.alpha * dv.coerceIn(0f, 1f)), 12 * k, c) } }
    }
    Box(modifier.size(size)) {
        if (shadow) {
            // filter: drop-shadow(0 10px 18px rgb(0 0 0 / .18))
            val sh = Color.Black.copy(alpha = .18f)
            Canvas(Modifier.size(size).graphicsLayer { translationY = 10.dp.toPx(); renderEffect = BlurEffect(9.dp.toPx() * 1.6f, 9.dp.toPx() * 1.6f, TileMode.Decal) }) { mark(sh, sh, null, true) }
        }
        Canvas(Modifier.size(size)) { mark(fill, fill, dot, false) }
    }
}

private val PAT_PATH: Path by lazy {
    Path().apply {
        fun rr(rot: Float) {
            // a 26×26 rounded square (rx 3) at 19,19, optionally rotated 45° about 32,32
            val c = Offset(32f, 32f)
            fun p(x: Float, y: Float): Offset { if (rot == 0f) return Offset(x, y); val a = rot * kotlin.math.PI.toFloat() / 180f; val dx = x - c.x; val dy = y - c.y; return Offset(c.x + dx * cos(a) - dy * sin(a), c.y + dx * sin(a) + dy * cos(a)) }
            val l = 19f; val t = 19f; val r = 45f; val b = 45f; val k = 3f
            val seq = listOf(p(l + k, t), p(r - k, t), p(r, t), p(r, t + k), p(r, b - k), p(r, b), p(r - k, b), p(l + k, b), p(l, b), p(l, b - k), p(l, t + k), p(l, t))
            moveTo(seq[0].x, seq[0].y)
            lineTo(seq[1].x, seq[1].y); quadraticTo(seq[2].x, seq[2].y, seq[3].x, seq[3].y)
            lineTo(seq[4].x, seq[4].y); quadraticTo(seq[5].x, seq[5].y, seq[6].x, seq[6].y)
            lineTo(seq[7].x, seq[7].y); quadraticTo(seq[8].x, seq[8].y, seq[9].x, seq[9].y)
            lineTo(seq[10].x, seq[10].y); quadraticTo(seq[11].x, seq[11].y, seq[0].x, seq[0].y)
            close()
        }
        rr(0f); rr(45f)
    }
}

/** the identity pattern (PAT): the eight-point outline tiled at [cell] px, from an origin, at an opacity */
internal fun DrawScope.pattern(stroke: Color, cell: Float, alpha: Float, origin: Offset = Offset.Zero, area: Size = size) {
    val k = cell / 64f
    var y = origin.y
    while (y < area.height) {
        var x = origin.x
        while (x < area.width) {
            if (x + cell > 0 && y + cell > 0) translate(x, y) { scale(k, k, Offset.Zero) { drawPath(PAT_PATH, stroke, alpha, style = Stroke(1.1f)) } }
            x += cell
        }
        y += cell
    }
}

/* ═══════════ illustrations with their CSS drop-shadow ═══════════ */

/** EMA.ill with `filter: drop-shadow(0 dy blur rgb(0 0 0 / a))` */
@Composable
internal fun IllS(name: String, size: Dp, dy: Dp = 10.dp, blur: Dp = 14.dp, a: Float = .16f, modifier: Modifier = Modifier) {
    val res = Res.allDrawableResources["ill_" + name.replace('-', '_').lowercase()] ?: Res.allDrawableResources["ill_sparkle"] ?: return
    val p = painterResource(res)
    Box(modifier.size(size)) {
        androidx.compose.foundation.Image(
            p, null, Modifier.size(size).graphicsLayer { translationY = dy.toPx(); renderEffect = BlurEffect(blur.toPx() * .8f, blur.toPx() * .8f, TileMode.Decal) },
            contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(Color.Black.copy(alpha = a)),
        )
        androidx.compose.foundation.Image(p, null, Modifier.size(size), contentScale = ContentScale.Fit)
    }
}

/* ═══════════ the scene: an arch window, a character in it, pieces floating around ═══════════ */

internal class Fx(val pos: String, val fl: Boolean = false, val d: Int? = null, val content: @Composable () -> Unit)

/**
 * scene(o): .en-scene (max 320 wide, [h] tall) → .en-arch (inset 0 14%, a tall arch: the 999px radii collapse to a half
 * circle on top and ~3.5 px at the bottom) with the tone glow, the ring and the floor; the character [cw] of the arch
 * width rises in; the [fx] pop in around it (physical positions), some float.
 */
@Composable
internal fun Scene(tone: Color, calm: Boolean, char: String?, mood: String, h: Dp = 268.dp, cw: Float = .84f, fx: List<Fx> = emptyList(), modifier: Modifier = Modifier, charEnter: Boolean = true) {
    val c = L3.c
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        val w = minOf(maxWidth, 320.dp)
        Box(Modifier.width(w).height(h)) {
            val archW = w * .72f
            val f = archW.value / 1998f
            val shape = RoundedCornerShape(topStart = archW / 2, topEnd = archW / 2, bottomStart = (30 * f).dp, bottomEnd = (30 * f).dp)
            val a28 = mix(tone, .28f, c.surface); val a11 = mix(tone, .11f, c.surface)
            Box(
                Modifier.align(Alignment.TopCenter).width(archW).fillMaxHeight()
                    // box-shadow: 0 14px 30px -18px tone 70%, drawn as a true Gaussian (a strong tint shows the clipped edge of dropShadow)
                    .drawBehind {
                        val sp = 18.dp.toPx(); val dy = 14.dp.toPx()
                        cssShadow(sp, sp + dy, size.width - sp, size.height - sp + dy, size.width / 2 - sp, (30 * f).dp.toPx(), 15.dp.toPx(), mix(tone, .7f))
                    }
                    .hl(shape, c).clip(shape)
                    .drawBehind {
                        val W = size.width; val H = size.height
                        drawRect(a11)
                        ellipseRadial(W / 2, H * .14f, W, H * .72f, 0f to a28, .78f to a11, 1f to a11)
                        // ::before: the ring (1.5 border + a 22 px halo outside it)
                        val d = W * 1.32f
                        val ctr = Offset(W / 2, H * .2f + d / 2)
                        drawCircle(mix(tone, .05f), d / 2 + 11.dp.toPx(), ctr, style = Stroke(22.dp.toPx()))
                        drawCircle(mix(tone, .2f), d / 2 - .75.dp.toPx(), ctr, style = Stroke(1.5.dp.toPx()))
                        // ::after: the floor glow
                        drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to mix(tone, .16f), startY = H * .74f, endY = H), Offset(0f, H * .74f), Size(W, H * .26f))
                    },
            ) {
                if (char != null) {
                    val who = archW * cw
                    // [charEnter] false: the student is already there (a pager page swiped in must never show an empty arch)
                    Box(Modifier.align(Alignment.BottomCenter).width(who).then(if (charEnter) Modifier.enter(delay = 60, dur = 700, easing = Mo.dec, dyFrac = .16f) else Modifier)) {
                        Char(char, mood, who)
                    }
                }
            }
            AbsLayer(fx.map { it.pos }, Modifier.matchParentSize()) {
                fx.forEachIndexed { i, o ->
                    Box(Modifier.enter(delay = o.d ?: (260 + i * 110), dur = if (calm) 800 else 550, easing = if (calm) Mo.dec else Mo.spring2, s0 = .55f, dy = 10.dp)) {
                        Box(if (o.fl) Modifier.floaty(if (calm) 7000 else 5000, i * 1700) else Modifier) { o.content() }
                    }
                }
            }
        }
    }
}

/** the standard normal CDF (Abramowitz–Stegun 7.1.26 erf) */
private fun phi(x: Float): Float {
    val z = abs(x) / 1.4142135f
    val t = 1f / (1f + .3275911f * z)
    val e = 1f - (((((1.061405429f * t - 1.453152027f) * t) + 1.421413741f) * t - .284496736f) * t + .254829592f) * t * exp(-z * z)
    return if (x >= 0f) .5f * (1f + e) else .5f * (1f - e)
}

/**
 * A CSS outer box-shadow of a rounded rect (already moved by its offset and spread) with Gaussian [sigma] (= blur / 2),
 * drawn unclipped as stacked rounded rects whose summed coverage follows 1 − Φ(d/σ) outside the edge.
 */
internal fun DrawScope.cssShadow(l: Float, t: Float, r: Float, b: Float, rTop: Float, rBot: Float, sigma: Float, color: Color, steps: Int = 28) {
    if (r <= l || b <= t) return
    val ext = 3f * sigma
    var prev = 0f
    for (j in 0..steps) {
        val e = ext - j * (2f * ext / steps)
        val target = color.alpha * (1f - phi(e / sigma))
        val a = if (prev >= 1f) 0f else (1f - (1f - target) / (1f - prev)).coerceIn(0f, 1f)
        prev = target
        if (a <= .001f) continue
        val rt = (rTop + e).coerceAtLeast(0f); val rb = (rBot + e).coerceAtLeast(0f)
        val path = Path().apply {
            addRoundRect(RoundRect(l - e, t - e, r + e, b + e, CornerRadius(rt), CornerRadius(rt), CornerRadius(rb), CornerRadius(rb)))
        }
        drawPath(path, color.copy(alpha = a))
    }
}

/* ═══════════ headers, steps, options ═══════════ */

/** .en-head: overline, h1, p, and an optional illustration at the end side */
@Composable
internal fun Head(over: String?, title: String, sub: String?, art: (@Composable () -> Unit)? = null) {
    val c = L3.c
    @Composable fun texts(m: Modifier) {
        Column(m) {
            var i = 0
            if (!over.isNullOrEmpty()) Tx(if (EM.st.lang == "en") over.uppercase() else over, Modifier.padding(bottom = 8.dp).stg(i++), style = L3.t.overline.copy(lineHeight = 1.55.em), color = c.ink3)
            Tx(title, Modifier.stg(i++), style = ts(24f, 600, 1.25f, L3.f.display), color = c.ink)
            if (sub != null) Tx(sub, Modifier.padding(top = 8.dp).stg(i), style = ts(14f, 400, 1.6f), color = c.ink2)
        }
    }
    if (art == null) texts(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp))
    else Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        texts(Modifier.weight(1f))
        Box(Modifier.negMargin(end = 6.dp)) { art() }
    }
}

/** .en-steps: the first-run progress (k of n) */
@Composable
internal fun StepsBar(k: Int, n: Int) {
    val c = L3.c
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(n) { i -> Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (i < k) c.pri else c.surface3)) }
    }
}

/** .radio inside an option: aria-pressed fills it with a 5 px inset ring of [tone] */
@Composable
internal fun ORadio(on: Boolean, tone: Color = L3.c.pri, modifier: Modifier = Modifier) {
    val c = L3.c
    val col by animateColorAsState(if (on) tone else c.line2, tween(Mo.sm), label = "rd")
    Canvas(modifier.size(22.dp)) {
        val r = size.width / 2
        if (on) drawCircle(col, r - 3.5.dp.toPx(), style = Stroke(7.dp.toPx()))
        else drawCircle(col, r - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
    }
}

/** .en-opt: a radio option card (value tile / icon tile, two lines, radio) */
@Composable
internal fun EnOpt(on: Boolean, title: String, sub: String, modifier: Modifier = Modifier, lead: (@Composable (Boolean) -> Unit)? = null, onClick: () -> Unit) {
    val c = L3.c
    val sh = RoundedCornerShape(16.dp)
    val bd by animateColorAsState(if (on) c.pri else c.line2, tween(Mo.sm), label = "ob")
    val bg by animateColorAsState(if (on) c.priSoft else c.surface, tween(Mo.sm), label = "og")
    val bw by animateDpAsState(if (on) 2.5.dp else 1.5.dp, tween(Mo.sm), label = "ow")
    Row(
        modifier.fillMaxWidth().press(scale = .98f, onClick = onClick).heightIn(min = 68.dp).clip(sh).background(bg).border(bw, bd, sh)
            .padding(horizontal = 17.5.dp, vertical = 13.5.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        lead?.invoke(on)
        Column(Modifier.weight(1f)) {
            Tx(title, style = ts(14f, 600), color = c.ink)
            Tx(sub, style = ts(13f, 400, strut(13f)), color = c.ink2)
        }
        ORadio(on)
    }
}

/**
 * A one-line text whose CSS line-height is below the font's own height (e.g. `font: 600 2rem/1`): Compose keeps the
 * font's height, CSS the line-height. The box takes [lh]·[px] and the glyphs stay centred, as with half-leading.
 */
internal fun Modifier.lineBox(px: Float, lh: Float = 1f): Modifier =
    this.height((px * lh * EM.st.fs).dp).wrapContentHeight(Alignment.CenterVertically, unbounded = true)

/** .en-opt .v: the big number tile */
@Composable
internal fun OVal(v: String, unit: String, on: Boolean) {
    val c = L3.c
    val bg by animateColorAsState(if (on) c.pri else c.surface2, tween(Mo.sm), label = "vb")
    val fg by animateColorAsState(if (on) c.onPri else c.ink, tween(Mo.sm), label = "vf")
    Column(Modifier.size(56.dp, 52.dp).clip(RoundedCornerShape(14.dp)).background(bg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Tx(v, Modifier.lineBox(20f), style = ts(20f, 600, 1f, L3.f.latin), color = fg)
        Tx(unit, style = ts(12f, 400), color = if (on) c.onPri.copy(alpha = .8f) else c.ink3)
    }
}

/** .spinner: a ring with its top quarter coloured, turning (static: still) */
@Composable
internal fun CssSpinner(size: Dp, sw: Dp, track: Color, top: Color) {
    val inf = rememberInfiniteTransition(label = "sp")
    val rot = inf.animateFloat(0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "spr")
    Canvas(Modifier.size(size).graphicsLayer { rotationZ = if (Mo.still) 0f else rot.value }) {
        val w = sw.toPx(); val d = this.size.width - w
        drawArc(track, 0f, 360f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
        drawArc(top, -135f, 90f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
    }
}

/** the clay chip of the scenes (.en-chip) */
@Composable
internal fun EnChip(ok: Boolean = false, content: @Composable () -> Unit) {
    val c = L3.c
    Row(
        Modifier.elev(2, CircleShape, c).hl(CircleShape, c).clip(CircleShape).background(if (ok) c.okCont else c.surface).padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) { Ink(if (ok) c.onOkCont else c.ink, ts(12f, 600, 1.3f)) { content() } }
}

/** the floating maths card of the scenes (.en-card) */
@Composable
internal fun EnCard(rot: Float = 0f, content: @Composable () -> Unit) {
    val c = L3.c
    val sh = RoundedCornerShape(16.dp)
    Column(
        Modifier.graphicsLayer { rotationZ = rot }.elev(2, sh, c).hl(sh, c).clip(sh).background(c.surface).padding(horizontal = 11.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally,
    ) { Ink(c.ink, ts(13f)) { content() } }
}

/** a pressable tick (✓ in a pri circle) that scales in when [on] */
@Composable
internal fun Tick(on: Boolean, size: Dp, icon: Dp, modifier: Modifier = Modifier, glow: Boolean = false) {
    val c = L3.c
    val a by animateFloatAsState(if (on) 1f else 0f, tween(Mo.sm), label = "ta")
    val s by animateFloatAsState(if (on) 1f else .5f, tween(Mo.md, easing = Mo.spring2), label = "ts")
    Box(
        modifier.size(size).graphicsLayer { alpha = a; scaleX = s; scaleY = s }
            .then(if (glow) Modifier.dropShadow(CircleShape, Shadow(radius = 10.dp, spread = (-3).dp, offset = DpOffset(0.dp, 4.dp), color = mix(c.pri, .7f))) else Modifier)
            .clip(CircleShape).background(c.pri),
        contentAlignment = Alignment.Center,
    ) { Ic("check", size = icon, color = c.onPri) }
}

/* ═══════════ dates (2027 exam calendar) ═══════════ */

/** days since 1970-01-01 of a civil date (month 1–12) */
internal fun epochDay(y0: Int, m: Int, d: Int): Long {
    val y = if (m <= 2) y0 - 1 else y0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097L + doe - 719468
}

/** getUTCDay of a date (month0 0–11): 0 = Sunday */
internal fun utcDay(y: Int, m0: Int, d: Int): Int = (((epochDay(y, m0 + 1, d) + 4) % 7 + 7) % 7).toInt()
internal fun daysIn(y: Int, m0: Int): Int = (epochDay(if (m0 == 11) y + 1 else y, if (m0 == 11) 1 else m0 + 2, 1) - epochDay(y, m0 + 1, 1)).toInt()

internal fun Modifier.ifThen(b: Boolean, f: Modifier.() -> Modifier): Modifier = if (b) f() else this

