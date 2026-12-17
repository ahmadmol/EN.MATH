package com.ahmadmol.enmath.l3.math

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.isSpecified
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.ui.LocalTs
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * CSS `.x .m { color: inherit }` (feedback «why», hint cards, the answer box): inline maths in this subtree takes the
 * colour of the text around it instead of --math-ink.
 */
val LocalMathInherit = compositionLocalOf { false }

/**
 * A screen's own `… .m .hl` rule (e.g. `.tl-ln.bad .m .hl`): fill, text colour, the box-shadow spread, the radius and
 * an inset bottom border of 2 px ([under]). null keeps app.css `.m .hl` (acc-cont, spread 2, radius 4).
 */
data class HlStyle(val bg: Color, val fg: Color = Color.Unspecified, val spread: Dp = 2.dp, val radius: Dp = 4.dp, val under: Color = Color.Unspecified)

val LocalHl = compositionLocalOf<HlStyle?> { null }

/** one TexCtx per theme / density / fonts: it caches the measured glyph runs */
@Composable
internal fun rememberTexCtx(): TexCtx {
    val tm = rememberTextMeasurer(cacheSize = 64)
    val d = LocalDensity.current
    val f = L3.f
    val c = L3.c
    return remember(tm, d, f, c) { TexCtx(tm, d, f, c) }
}

/** the laid-out `.m` of [tex] at [fontPx] (the .m's own font size) */
@Composable
internal fun rememberLay(tex: String, fontPx: Float, color: Color, weight: FontWeight? = null): Lay {
    val ctx = rememberTexCtx()
    val hl = LocalHl.current
    return remember(ctx, tex, fontPx, color, weight, hl) { ctx.layout(tex, fontPx, color, weight, hl) }
}

/** the caret blinks (1 s, steps(1)); it holds still in renders and restarts visible after every change */
@Composable
internal fun caretBlink(on: Boolean, key: Any?): State<Boolean> {
    val s = remember { mutableStateOf(true) }
    if (on && !EM.st.static) LaunchedEffect(key) {
        s.value = true
        while (true) { delay(500); s.value = !s.value }
    }
    return s
}

/** draws a laid-out formula; its size is the `.m` border box and its baseline is exported for alignBy(FirstBaseline) */
@Composable
internal fun TexBox(lay: Lay, modifier: Modifier = Modifier, dy: Float = 0f, speak: String? = null) {
    val k = remember { DrawK() }
    val blink = caretBlink(lay.caret, lay)
    Layout(
        modifier
            .then(if (speak != null) Modifier.semantics { contentDescription = speak } else Modifier)
            .drawBehind { k.caretOn = blink.value; lay.draw(this, 0f, dy, lay.w, lay.h, k) },
    ) { _, c ->
        val w = ceil(lay.w).toInt().coerceIn(c.minWidth, if (c.hasBoundedWidth) c.maxWidth else Int.MAX_VALUE)
        val h = ceil(lay.h).toInt().coerceIn(c.minHeight, if (c.hasBoundedHeight) c.maxHeight else Int.MAX_VALUE)
        val b = (lay.base + dy).roundToInt()
        layout(w, h, mapOf(FirstBaseline to b, LastBaseline to b)) {}
    }
}

/** the hook behind ui.M / ui.MB: [size] is the `.m` font size (unspecified: 1.12em of the inherited text) */
@Composable
internal fun TexM(tex: String, modifier: Modifier, size: TextUnit, color: Color, weight: FontWeight? = LocalTs.current.fontWeight) {
    val d = LocalDensity.current
    val px = with(d) {
        if (size.isSpecified) size.toPx()
        else {
            val ts = LocalTs.current.fontSize
            (if (ts.isSpecified) ts.toPx() else L3.t.sz(16f).toPx()) * 1.12f
        }
    }
    val col = if (color.isSpecified) color else L3.c.mathInk
    // `.m` inherits font-weight: bold in bold contexts (tokens, balance ops, number-line values)
    val lay = rememberLay(tex, px, col, weight)
    TexBox(lay, modifier, speak = remember(tex) { texSpeak(tex) })
}

/**
 * `$tex$` inside ui.Tx: a placeholder exactly as wide as the formula, placed so that the formula's baseline is the
 * text's baseline (vertical-align: baseline). A formula that hangs below the font's descent (a fraction, whose
 * baseline is its numerator's) reserves that depth too, so the line grows the way the CSS line box does.
 */
@Composable
internal fun texInline(tex: String, style: TextStyle, color: Color): Pair<Placeholder, @Composable () -> Unit> {
    val d = LocalDensity.current
    val ctx = rememberTexCtx()
    val fsPx = with(d) { (if (style.fontSize.isSpecified) style.fontSize else L3.t.sz(16f)).toPx() }
    val c = L3.c
    val col = when {
        LocalMathInherit.current && color.isSpecified -> color
        !color.isSpecified || color == c.ink || color == c.ink2 || color == c.ink3 || color == c.mathInk -> c.mathInk
        else -> color
    }
    val hl = LocalHl.current
    val lay = remember(ctx, tex, fsPx, col, style.fontWeight, hl) { ctx.layout(tex, fsPx * 1.12f, col, style.fontWeight, hl) }
    // the font's own ascent / descent (no line height): Skia and Android align TextTop placeholders on it
    val font = remember(ctx, style.fontFamily, style.fontWeight, fsPx) {
        ctx.tm.measure(
            AnnotatedString("x"), style.copy(lineHeight = TextUnit.Unspecified, lineHeightStyle = null),
            maxLines = 1, constraints = Constraints(), layoutDirection = LayoutDirection.Ltr, density = d,
        )
    }
    val asc = ctx.glyphBase(font, style.fontFamily, fsPx)
    val desc = font.size.height - asc
    val hang = lay.h - lay.base
    val ph: Placeholder
    val dy: Float
    if (hang <= desc + .5f) {
        ph = Placeholder((lay.w / fsPx).em, (max(lay.base, 0.01f) / fsPx).em, PlaceholderVerticalAlign.AboveBaseline)
        dy = 0f
    } else if (lay.base <= asc + .5f) {
        ph = Placeholder((lay.w / fsPx).em, ((asc + hang) / fsPx).em, PlaceholderVerticalAlign.TextTop)
        dy = asc - lay.base
    } else {
        // taller than the font both ways (an inline fraction): centred on the text, so the line grows both ways
        val mid = (asc - desc) / 2f
        val half = max(lay.base - mid, hang + mid)
        ph = Placeholder((lay.w / fsPx).em, (2 * half / fsPx).em, PlaceholderVerticalAlign.TextCenter)
        dy = half + mid - lay.base
    }
    val speak = texSpeak(tex)
    return ph to @Composable { TexBox(lay, Modifier.fillMaxSize(), dy = dy, speak = speak) }
}
