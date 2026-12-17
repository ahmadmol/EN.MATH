package com.ahmadmol.enmath.l3.sec.me

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.L3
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

/** wraps the digits of a mixed Arabic/Latin string so they take the Latin face (CSS f-latin with an Arabic fallback) */
internal fun nums(s: String): String = Regex("""[0-9][0-9.,:/%′+−]*""").replace(s) { "`${it.value}`" }
