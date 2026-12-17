package com.ahmadmol.enmath.l3.sec.plan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.TextUnit
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.hl
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** a text style in px (scaled by the app's text size), like the CSS `font:` shorthand of the screen styles */
@Composable
internal fun ts(size: Float, w: Int = 400, lh: Float = 1.3f, fam: FontFamily? = null, tnum: Boolean = false, ls: Float = 0f, dir: TextDirection? = null): TextStyle {
    val b = L3.t.base
    return b.copy(
        fontSize = L3.t.sz(size), fontWeight = FontWeight(w), lineHeight = lh.em, fontFamily = fam ?: L3.t.bodyFam,
        fontFeatureSettings = if (tnum) "tnum" else null, letterSpacing = if (ls != 0f) ls.em else b.letterSpacing,
        textDirection = dir ?: TextDirection.Unspecified,
    )
}

/**
 * CSS `line-height` below the font's own height (e.g. `font: 600 52px/1`): the line box is size × lh tall and the text is
 * centred in it (half-leading). Compose keeps the font's natural height for such lines, so this sets the box explicitly.
 */
@Composable
internal fun Modifier.lineBox(size: Float, lh: Float = 1f): Modifier {
    val h = with(LocalDensity.current) { (L3.t.sz(size) * lh).toPx() }.toInt()
    return layout { m, c ->
        val p = m.measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        layout(p.width, h) { p.placeRelative(0, (h - p.height) / 2) }
    }
}

/**
 * An inline run (`<span>`, `<small>`, `<b>` without display:block) inside a block of body text: its line box is the
 * block's strut, 16 px × line-height 1.55 = 24.8, whatever its own size. Returns that line height in em of [px].
 */
internal fun strut(px: Float): TextUnit = (16f * 1.55f / px).em

/** an `<span class="overline">` inline in a block: one 24.8 line (the block's strut), not its own 12 × 1.3 */
@Composable
internal fun OverlineIn(txt: String, modifier: Modifier = Modifier, color: Color = L3.c.ink3) =
    Tx(if (EM.st.lang == "en") txt.uppercase() else txt, modifier, style = L3.t.overline.copy(lineHeight = strut(12f)), color = color)

/** CSS linear-gradient(<angle>deg, …) over a box of [size]; angles are physical (0 = up, 90 = right) */
internal fun cssLinear(angle: Float, size: Size, vararg stops: Pair<Float, Color>): Brush {
    val a = angle * PI / 180.0
    val dx = sin(a).toFloat(); val dy = (-cos(a)).toFloat()
    val len = abs(size.width * dx) + abs(size.height * dy)
    val c = Offset(size.width / 2, size.height / 2)
    val h = Offset(dx * len / 2, dy * len / 2)
    return Brush.linearGradient(*stops, start = c - h, end = c + h)
}

/** CSS radial-gradient(<rx> <ry> at <cx> <cy>, …): an elliptical gradient filling the whole draw area */
internal fun DrawScope.ellipseGrad(cx: Float, cy: Float, rx: Float, ry: Float, vararg stops: Pair<Float, Color>) {
    val k = ry / rx
    withTransform({ scale(1f, k, Offset(cx, cy)) }) {
        val top = cy - cy / k
        val bottom = cy + (size.height - cy) / k
        drawRect(Brush.radialGradient(*stops, center = Offset(cx, cy), radius = rx), Offset(0f, top), Size(size.width, bottom - top))
    }
}

/** a radial "closest-side" glow disc */
internal fun DrawScope.glow(center: Offset, radius: Float, vararg stops: Pair<Float, Color>) {
    drawCircle(Brush.radialGradient(*stops, center = center, radius = radius), radius, center)
}

/** a CSS dashed border */
internal fun Modifier.dashed(width: Dp, color: Color, radius: Dp, dash: Float = 3f, gap: Float = 3f): Modifier = drawBehind {
    val w = width.toPx()
    drawRoundRect(
        color, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(radius.toPx() - w / 2),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash * density, gap * density))),
    )
}

/** negative margins (CSS margin: -x): the element overflows its slot by the given amounts */
internal fun Modifier.overflow(top: Dp = 0.dp, bottom: Dp = 0.dp, end: Dp = 0.dp): Modifier = layout { m, cs ->
    val p = m.measure(cs.copy(minWidth = 0, minHeight = 0))
    val t = top.roundToPx(); val b = bottom.roundToPx(); val e = end.roundToPx()
    layout((p.width - e).coerceAtLeast(0), (p.height - t - b).coerceAtLeast(0)) { p.placeRelative(0, -t) }
}

/** wraps the digits of a mixed Arabic/Latin string so they take the Latin face (CSS f-latin with an Arabic fallback) */
internal fun nums(s: String): String = Regex("""[0-9][0-9.,:/%′+−]*""").replace(s) { "`${it.value}`" }

/** .pg-fbt: the soft fallback tile when an illustration or the companion is missing */
@Composable
internal fun Fbt(icon: String, size: Dp = 72.dp, gold: Boolean = false) {
    val c = L3.c
    val sh = androidx.compose.foundation.shape.RoundedCornerShape(30)
    val tone = if (gold) c.gold else c.pri
    val cont = if (gold) c.goldCont else c.priCont
    Box(
        Modifier.size(size)
            .dropShadow(sh, Shadow(radius = 22.dp, spread = (-12).dp, offset = DpOffset(0.dp, 10.dp), color = mix(c.pri, .6f)))
            .hl(sh, c).clip(sh)
            .drawBehind { ellipseGrad(this.size.width * .3f, this.size.height * .2f, this.size.width * 1.2f, this.size.height * 1.2f, 0f to c.surface, .7f to cont) },
        contentAlignment = Alignment.Center,
    ) { Ic(icon, size = if (size >= 72.dp) 32.dp else 28.dp, color = tone) }
}

/** .art-hero: an illustration on a soft halo */
@Composable
internal fun ArtHero(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = L3.c
    Box(
        modifier.drawBehind {
            val l = size.width * .08f; val t = size.height * .12f
            val w = size.width - 2 * l; val h = size.height - t - size.height * .04f
            val r = minOf(w, h) / 2
            drawCircle(Brush.radialGradient(listOf(mix(c.pri, .18f), Color.Transparent), Offset(l + w / 2, t + h / 2), r), r, Offset(l + w / 2, t + h / 2))
        },
        contentAlignment = Alignment.Center,
    ) { content() }
}

internal val White = Color.White
