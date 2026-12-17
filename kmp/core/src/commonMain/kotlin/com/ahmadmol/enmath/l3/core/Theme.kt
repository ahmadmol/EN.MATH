package com.ahmadmol.enmath.l3.core

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.res.Res
import com.ahmadmol.enmath.l3.res.ibm_plex_arabic
import com.ahmadmol.enmath.l3.res.ibm_plex_arabic_bold
import com.ahmadmol.enmath.l3.res.ibm_plex_arabic_medium
import com.ahmadmol.enmath.l3.res.ibm_plex_arabic_semibold
import com.ahmadmol.enmath.l3.res.inter
import com.ahmadmol.enmath.l3.res.readex_pro
import com.ahmadmol.enmath.l3.res.stix_two_math
import org.jetbrains.compose.resources.Font

/** The four type families of tokens.css. */
@Immutable
class L3Fonts(val display: FontFamily, val body: FontFamily, val latin: FontFamily, val math: FontFamily)

@OptIn(ExperimentalTextApi::class)
@Composable
fun rememberL3Fonts(): L3Fonts {
    fun vw(w: Int) = FontVariation.Settings(FontVariation.weight(w))
    val readex = FontFamily(
        Font(Res.font.readex_pro, FontWeight.W400, variationSettings = vw(400)),
        Font(Res.font.readex_pro, FontWeight.W500, variationSettings = vw(500)),
        Font(Res.font.readex_pro, FontWeight.W600, variationSettings = vw(600)),
        Font(Res.font.readex_pro, FontWeight.W700, variationSettings = vw(700)),
    )
    val plex = FontFamily(
        Font(Res.font.ibm_plex_arabic, FontWeight.W400),
        Font(Res.font.ibm_plex_arabic_medium, FontWeight.W500),
        Font(Res.font.ibm_plex_arabic_semibold, FontWeight.W600),
        Font(Res.font.ibm_plex_arabic_bold, FontWeight.W700),
    )
    val inter = FontFamily(
        Font(Res.font.inter, FontWeight.W400, variationSettings = vw(400)),
        Font(Res.font.inter, FontWeight.W500, variationSettings = vw(500)),
        Font(Res.font.inter, FontWeight.W600, variationSettings = vw(600)),
        Font(Res.font.inter, FontWeight.W700, variationSettings = vw(700)),
    )
    val stix = FontFamily(Font(Res.font.stix_two_math, FontWeight.W400))
    return L3Fonts(readex, plex, inter, stix)
}

/** Spacing (4-pt grid), shape and touch tokens; px in CSS = dp here. */
object Sp {
    val s0 = 2.dp; val s1 = 4.dp; val s2 = 8.dp; val s3 = 12.dp; val s4 = 16.dp; val s5 = 20.dp; val s6 = 24.dp; val s7 = 32.dp; val s8 = 40.dp; val s9 = 56.dp
    val gutter = 20.dp
    val rXs = 8.dp; val rSm = 12.dp; val rMd = 16.dp; val rLg = 24.dp; val rXl = 32.dp
    val hit = 48.dp; val hitPri = 56.dp
}

/** Motion tokens. */
object Mo {
    val std = CubicBezierEasing(.2f, 0f, 0f, 1f)
    val dec = CubicBezierEasing(.05f, .7f, .1f, 1f)
    val acc = CubicBezierEasing(.3f, 0f, .8f, .15f)
    val spring = CubicBezierEasing(.34f, 1.56f, .64f, 1f)
    val spring2 = CubicBezierEasing(.34f, 1.42f, .52f, 1f)
    val soft = CubicBezierEasing(.4f, 0f, .2f, 1f)
    private val reduced get() = EM.st.motion == "reduced"
    private val off get() = EM.st.static
    fun d(full: Int, red: Int): Int = if (off) 0 else if (reduced) red else full
    val xs get() = d(90, 0); val sm get() = d(160, 0); val md get() = d(240, 120); val lg get() = d(320, 120); val xl get() = d(480, 120); val reward get() = d(900, 0)
    /** true when decorative, looping motion must stay still */
    val still get() = off || reduced
}

/** The type roles of app.css (.t-hero … .t-micro), sized in rem × the app's text size setting. */
@Immutable
class L3Type(val f: L3Fonts, val fs: Float, val latinBody: Boolean) {
    private val lh = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    private fun st(size: Float, line: Float, w: Int, fam: FontFamily) =
        TextStyle(fontSize = (size * fs).sp, lineHeight = line.em, fontWeight = FontWeight(w), fontFamily = fam, lineHeightStyle = lh)
    val bodyFam = if (latinBody) f.latin else f.body
    val hero = st(40f, 1.1f, 600, f.display)
    val display = st(32f, 1.2f, 600, f.display)
    val h1 = st(24f, 1.3f, 600, f.display)
    val h2 = st(20f, 1.35f, 600, f.display)
    val h3 = st(17f, 1.4f, 600, bodyFam)
    val body = st(16f, 1.65f, 400, bodyFam)
    val bodyS = st(14f, 1.55f, 400, bodyFam)
    val label = st(15f, 1.3f, 600, bodyFam)
    val labelS = st(13f, 1.3f, 500, bodyFam)
    val micro = st(12f, 1.3f, 500, bodyFam).copy(letterSpacing = .01.em)
    /** default text of <body>: 16 / 1.55 */
    val base = st(16f, 1.55f, 400, bodyFam)
    val overline = st(12f, 1.3f, 600, bodyFam).copy(letterSpacing = if (latinBody) .08.em else .04.em)
    /** .num: Inter, tabular figures */
    fun num(size: Float, w: Int = 600, line: Float = 1.3f) = st(size, line, w, f.latin).copy(fontFeatureSettings = "tnum")
    fun sz(v: Float): TextUnit = (v * fs).sp
    val math = (26f * fs).sp
    val mathL = (34f * fs).sp
}

@Immutable
class L3Th(val c: L3Colors, val t: L3Type, val f: L3Fonts)

val LocalL3 = staticCompositionLocalOf<L3Th> { error("L3 theme not provided") }

/** Theme access, like the CSS custom properties: `L3.c.pri`, `L3.t.h2`. */
object L3 {
    val c: L3Colors @Composable @ReadOnlyComposable get() = LocalL3.current.c
    val t: L3Type @Composable @ReadOnlyComposable get() = LocalL3.current.t
    val f: L3Fonts @Composable @ReadOnlyComposable get() = LocalL3.current.f
}

@Composable
fun L3Theme(content: @Composable () -> Unit) {
    val fonts = rememberL3Fonts()
    val st = EM.st
    val colors = L3Themes.of(st.stage, st.theme == "dark")
    val type = L3Type(fonts, st.fs, st.lang == "en")
    CompositionLocalProvider(LocalL3 provides L3Th(colors, type, fonts), content = content)
}

/** color-mix(in srgb, a p%, b) */
fun mix(a: Color, p: Float, b: Color = Color.Transparent): Color {
    val q = 1f - p
    val al = a.alpha * p + b.alpha * q
    if (al == 0f) return Color.Transparent
    return Color(
        red = (a.red * a.alpha * p + b.red * b.alpha * q) / al,
        green = (a.green * a.alpha * p + b.green * b.alpha * q) / al,
        blue = (a.blue * a.alpha * p + b.blue * b.alpha * q) / al,
        alpha = al,
    )
}

val Dp.half get() = this / 2
