package com.ahmadmol.enmath.l3.sec.review

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.Sp
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.LocalLiBare
import com.ahmadmol.enmath.l3.ui.LocalLiFirst
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/* Small layout and paint helpers of the curriculum screens (shared with learn: the same EM.css idioms). */

internal fun A(ar: String, en: String) = ar to en

/** the line box of a block of body text (16 / 1.55): inline spans inside a block sit in it */
@Composable internal fun strutDp(): Dp = with(LocalDensity.current) { L3.t.sz(24.8f).toDp() }

/** CSS negative vertical margin: the box keeps its size but takes [d] less room above and below */
internal fun Modifier.vMargin(d: Dp) = layout { m, c ->
    val pl = m.measure(c)
    val px = d.roundToPx()
    layout(pl.width, (pl.height + 2 * px).coerceAtLeast(0)) { pl.place(0, px) }
}

/** filter: grayscale(g) + opacity(a) */
internal fun Modifier.dimmed(gray: Float, alpha: Float) = drawWithContent {
    val paint = Paint().apply {
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1f - gray) })
        this.alpha = alpha
    }
    drawIntoCanvas { cv -> cv.saveLayer(Rect(Offset.Zero, size), paint); drawContent(); cv.restore() }
}

/** an elliptical radial gradient (CSS radial-gradient with two radii) */
internal fun DrawScope.ellipse(center: Offset, rx: Float, ry: Float, vararg stops: Pair<Float, Color>) {
    if (rx <= 0f || ry <= 0f) return
    val s = ry / rx
    scale(1f, s, center) {
        drawRect(Brush.radialGradient(*stops, center = center, radius = rx), Offset(0f, center.y - center.y / s), Size(size.width, size.height / s))
    }
}

/** CSS linear-gradient(<deg>, …) over a w × h box */
internal fun angleBrush(deg: Float, w: Float, h: Float, vararg stops: Pair<Float, Color>): Brush {
    val a = deg * PI.toFloat() / 180f
    val dx = sin(a); val dy = -cos(a)
    val len = abs(w * dx) + abs(h * dy)
    val c = Offset(w / 2, h / 2)
    val v = Offset(dx * len / 2, dy * len / 2)
    return Brush.linearGradient(*stops, start = c - v, end = c + v)
}

/** a raised surface: surface + 1px line + --hl + --e1 (the .card look); the border adds to the box (CSS border-box), so the content sits 1 inside it */
@Composable
internal fun Modifier.clay(radius: Dp = 16.dp, bg: Color? = null, border: Color? = null, level: Int = 1): Modifier {
    val c = L3.c
    val sh = r(radius)
    return this.elev(level, sh, c).hl(sh, c).clip(sh).background(bg ?: c.surface).border(1.dp, border ?: c.line, sh).padding(1.dp)
}

/** .list: the kit's LiList draws its 1px border inside; here the rows sit 1 inside it, as in CSS */
@Composable
internal fun BList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    com.ahmadmol.enmath.l3.ui.LiList(modifier) { Column(Modifier.fillMaxWidth().padding(1.dp), content = content) }

/** an .overline that is a block or a flex item: it keeps the body line height (1.55) */
@Composable
internal fun OverlineB(txt: String, color: Color = L3.c.ink3) =
    Tx(if (EM.st.lang == "en") txt.uppercase() else txt, style = L3.t.overline.copy(lineHeight = 1.55.em), color = color)

/** a dashed rounded outline (border-style: dashed) */
internal fun Modifier.dashed(color: Color, radius: Dp, w: Dp = 1.dp) = drawWithContent {
    drawContent()
    val sw = w.toPx()
    drawRoundRect(
        color, Offset(sw / 2, sw / 2), Size(size.width - sw, size.height - sw), CornerRadius(radius.toPx()),
        style = Stroke(sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * sw, 3 * sw))),
    )
}

/** .stagger > *: fade-up, 40 ms apart (max 200 ms) */
@Composable
internal fun Modifier.fadeUp(i: Int = 0, rise: Dp = 10.dp, dur: Int = 320, delayMs: Int = 0): Modifier {
    val still = Mo.still
    val a = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { if (!still) { delay(min(i, 5) * 40L + delayMs); a.animateTo(1f, tween(dur, easing = Mo.dec)) } }
    return graphicsLayer { alpha = a.value; translationY = (1f - a.value) * rise.toPx() }
}

/** a pop-in keyframe (scale + rise + fade) */
@Composable
internal fun Modifier.popIn(delayMs: Int = 0, dur: Int = 600, from: Float = .7f, rise: Dp = 8.dp, easing: Easing = Mo.spring2): Modifier {
    val still = Mo.still
    val a = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { if (!still) { delay(delayMs.toLong()); a.animateTo(1f, tween(dur, easing = easing)) } }
    return graphicsLayer {
        val v = a.value
        val s = from + (1f - from) * v
        scaleX = s; scaleY = s; translationY = (1f - v) * rise.toPx(); alpha = v.coerceIn(0f, 1f)
    }
}

/** .art-hero: the art sits on a soft pri glow */
@Composable
internal fun ArtHero(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val col = mix(L3.c.pri, .18f)
    Box(
        modifier.drawBehind {
            val l = size.width * .08f; val t = size.height * .12f; val w = size.width * .84f; val h = size.height * .84f
            ellipse(Offset(l + w / 2, t + h / 2), w / 2, h / 2, 0f to col, 1f to Color.Transparent)
        },
        contentAlignment = Alignment.Center, content = content,
    )
}

/** .lr-la: the 48 list-lead art box (dim: greyed; xb: the file-extension badge) */
@Composable
internal fun La(art: String, dim: Boolean = false, xb: String? = null) {
    val c = L3.c
    Box(Modifier.size(48.dp).background(c.surface2, r(14.dp)), contentAlignment = Alignment.Center) {
        Ill(art, 42.dp, if (dim) Modifier.dimmed(.65f, .6f) else Modifier)
        if (xb != null) {
            val sh = r(6.dp)
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 5.dp)
                    .graphicsLayer { alpha = if (dim) .7f else 1f }
                    .elev(1, sh, c).dropShadow(sh, Shadow(radius = 0.dp, spread = 1.dp, color = c.line))
                    .background(c.surface, sh).padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                BasicText(xb, style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = L3.t.sz(9f), lineHeight = 1.4.em, letterSpacing = .04.em, color = c.ink2))
            }
        }
    }
}

/** the hourglass / done badge on a unit art (24 circle with a 3px surface ring) */
@Composable
internal fun ArtBadge(icon: String, bg: Color, fg: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, ring: Dp = 3.dp, iconSize: Dp = 16.dp) {
    Box(modifier.size(size + ring * 2).clip(CircleShape).background(L3.c.surface), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) { Ic(icon, size = iconSize, color = fg) }
    }
}

/** .lr-state .bdg: a 36 circle on the corner of a state art */
@Composable
internal fun StateBadge(icon: String, bad: Boolean = false, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(
        modifier.size(36.dp).elev(2, CircleShape, c).clip(CircleShape).background(if (bad) c.bad else c.surface),
        contentAlignment = Alignment.Center,
    ) { Ic(icon, size = 20.dp, color = if (bad) c.surface else c.ink2) }
}

/** an inline overline in a block: it sits in the body line box */
@Composable
internal fun OverlineLn(txt: String, color: Color = L3.c.ink3) {
    Box(Modifier.heightIn(min = strutDp()), contentAlignment = Alignment.CenterStart) { Overline(txt, color = color) }
}

/**
 * ui.li with free content: the same row as Kit's Li (divider, paddings, end + chevron), but [text] is any column,
 * so a title can carry a highlight or a second line.
 */
@Composable
internal fun LRow(
    onClick: (() -> Unit)? = null,
    lead: (@Composable () -> Unit)? = null,
    end: (@Composable RowScope.() -> Unit)? = null,
    chev: Boolean = true,
    text: @Composable ColumnScope.() -> Unit,
) {
    val c = L3.c
    val counter = LocalLiFirst.current
    val isFirst = counter == null || remember { counter.n++ } == 0
    val bare = LocalLiBare.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(remember { MutableInteractionSource() }, null) { EM.buzz(6); onClick() } else Modifier)
            .drawBehind {
                if (!isFirst) {
                    val inset = 16.dp.toPx()
                    if (rtl) drawLine(c.line, Offset(0f, 0f), Offset(size.width - inset, 0f), 1.dp.toPx())
                    else drawLine(c.line, Offset(inset, 0f), Offset(size.width, 0f), 1.dp.toPx())
                }
            }
            .heightIn(min = 64.dp)
            .padding(horizontal = if (bare) Sp.gutter else 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        lead?.invoke()
        Column(Modifier.weight(1f), content = text)
        Ink(c.ink3, L3.t.labelS.copy(fontWeight = FontWeight.W400)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                end?.invoke(this)
                if (chev) Ic("chevF", size = 20.dp, color = c.ink3)
            }
        }
    }
}

/** .li .tx b */
@Composable internal fun LiT(txt: String) = Tx(txt, style = L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em), color = L3.c.ink)

/** .li .tx b with a <mark> highlight */
@Composable
internal fun LiTA(txt: AnnotatedString) = BasicText(txt, style = L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em, color = L3.c.ink))

/** .li .tx small */
@Composable
internal fun LiS(txt: String, modifier: Modifier = Modifier) =
    Tx(txt, modifier.padding(top = 2.dp), style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.45.em), color = L3.c.ink2)

/** text with `12` numbers (Inter) and no bidi isolation (inline spans keep the browser's own bidi order) */
@Composable
internal fun Plain(txt: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val ann = buildAnnotatedString {
        var i = 0
        while (i < txt.length) {
            val e = if (txt[i] == '`') txt.indexOf('`', i + 1) else -1
            if (e > i) { withStyle(SpanStyle(fontFamily = L3.f.latin, fontFeatureSettings = "tnum")) { append(txt.substring(i + 1, e)) }; i = e + 1 }
            else { append(txt[i]); i++ }
        }
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BasicText(ann, modifier, style.copy(color = color, textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr))
}

/** a CSS-like outline ring drawn outside a shape (box-shadow: 0 0 0 Npx) */
internal fun Modifier.ringOut(shape: androidx.compose.ui.graphics.Shape, color: Color, w: Dp) =
    dropShadow(shape, Shadow(radius = 0.dp, spread = w, offset = DpOffset(0.dp, 0.dp), color = color))

/* ── review-only helpers ── */

/**
 * a row of cells that share the width and stretch to the tallest one (CSS grid with align-items: stretch).
 * [widths]: a fixed width, or null for an equal share of what is left. Cells are measured twice, so keep them stateless.
 */
@Composable
internal fun StretchRow(widths: List<Dp?>, modifier: Modifier = Modifier, gap: Dp = 8.dp, cell: @Composable (Int) -> Unit) {
    androidx.compose.ui.layout.SubcomposeLayout(modifier.fillMaxWidth()) { c ->
        val g = gap.roundToPx()
        val n = widths.size
        val fixed = widths.sumOf { it?.roundToPx() ?: 0 }
        val flex = widths.count { it == null }
        val rest = (c.maxWidth - fixed - g * (n - 1)).coerceAtLeast(0)
        val ws = widths.map { it?.roundToPx() ?: (if (flex > 0) rest / flex else 0) }
        val h = (0 until n).maxOf { i ->
            subcompose("m$i") { Box(propagateMinConstraints = true) { cell(i) } }.first()
                .measure(androidx.compose.ui.unit.Constraints.fixedWidth(ws[i])).height
        }
        val ps = (0 until n).map { i ->
            subcompose("p$i") { Box(propagateMinConstraints = true) { cell(i) } }.first()
                .measure(androidx.compose.ui.unit.Constraints.fixed(ws[i], h))
        }
        layout(c.maxWidth, h) { var x = 0; ps.forEachIndexed { i, p -> p.placeRelative(x, 0); x += ws[i] + g } }
    }
}

/** easeOutCubic (the count-up curve: 1 − (1 − k)³) */
internal val OutCubic = Easing { 1f - (1f - it) * (1f - it) * (1f - it) }

/** cnt(): a number that counts up from 0 (900 ms after 180 ms); still / reduced motion shows it at once */
@Composable
internal fun CountUp(to: Int, style: TextStyle, color: Color, modifier: Modifier = Modifier, prefix: String = "", suffix: String = "", id: String? = null) {
    // with an [id], a number seen before at the same value is shown at once
    val fresh = remember { id == null || EM.countFresh(id, to) }
    val still = Mo.still || to == 0 || !fresh
    val a = remember { Animatable(if (still) to.toFloat() else 0f) }
    LaunchedEffect(Unit) { if (!still) { delay(180); a.animateTo(to.toFloat(), tween(900, easing = OutCubic)) } }
    BasicText("$prefix${kotlin.math.round(a.value).toInt()}$suffix", modifier, style.copy(color = color))
}

/** a .bar that grows from the start side (rv-grow 1 s std, .25 s late) */
@Composable
internal fun GBar(pct: Float, fill: Color, h: Dp = 8.dp, modifier: Modifier = Modifier, grow: Boolean = true) {
    val c = L3.c
    val still = Mo.still || !grow
    val a = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { if (!still) { delay(250); a.animateTo(1f, tween(1000, easing = Mo.std)) } }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    androidx.compose.foundation.Canvas(modifier.fillMaxWidth().height(h)) {
        val rr = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(c.surface3, cornerRadius = rr)
        val full = size.width * pct.coerceIn(0f, 1f)
        val w = full * a.value
        if (w > 0f) drawRoundRect(fill, Offset(if (rtl) size.width - w else 0f, 0f), Size(w, size.height), rr)
    }
}

/** @keyframes shake (0.32 s): −6, 6, −4, 3 px; replays when [key] changes (null: still) */
@Composable
internal fun Modifier.shake(key: Any?): Modifier {
    val a = remember { Animatable(1f) }
    LaunchedEffect(key) { if (key != null && !Mo.still) { a.snapTo(0f); a.animateTo(1f, tween(320, easing = androidx.compose.animation.core.LinearEasing)) } }
    return graphicsLayer {
        val v = a.value
        val pts = floatArrayOf(0f, -6f, 6f, -4f, 3f, 0f)
        val f = v * 5f
        val i = f.toInt().coerceIn(0, 4)
        val x = pts[i] + (pts[i + 1] - pts[i]) * (f - i)
        translationX = x * density
    }
}

/** .q-math: the maths panel (margin 16 0, padding 20 12, surface, 1px line) holding a .mb */
@Composable
internal fun QMathBox(tex: String, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(modifier.padding(vertical = 16.dp).fillMaxWidth().clip(r(16.dp)).background(c.surface).border(1.dp, c.line, r(16.dp)).padding(horizontal = 13.dp, vertical = 21.dp)) {
        com.ahmadmol.enmath.l3.ui.MB(tex, Modifier.padding(vertical = 8.dp))
    }
}

/** .rv-sec h3: a 40 art (margin-block −6) and the title (600 h3/1.4 body) */
@Composable
internal fun RvH3(art: String, txt: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Ill(art, 40.dp, Modifier.vMargin((-6).dp))
        Tx(txt, style = L3.t.h3.copy(lineHeight = 1.4.em))
    }
}

/** .kind-pill: the small question-kind pill (surface-2, pri icon) */
@Composable
internal fun KindPill(icon: String, txt: String, modifier: Modifier = Modifier, bg: Color = L3.c.surface2, fg: Color = L3.c.ink2, ic: Color = L3.c.pri) {
    Row(
        modifier.clip(com.ahmadmol.enmath.l3.ui.Pill).background(bg).padding(start = 7.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 16.dp, color = ic)
        Tx(txt, style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.3.em), color = fg, maxLines = 1)
    }
}
