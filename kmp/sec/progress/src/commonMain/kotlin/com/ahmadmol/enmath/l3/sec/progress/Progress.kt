package com.ahmadmol.enmath.l3.sec.progress

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.Tx
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Registers the screens of js/screens/progress.js, in the file's order: weekly stats, syllabus coverage, achievements
 * (and the detail sheet), streak / rhythm, the gem wallet, the cosmetic shop, rewards, game energy and the guardian report.
 */
fun registerProgress() {
    EM.reg(ScreenDef("stats", "progress", "الإحصاءات", "Statistics", tab = "me", states = listOf("default", "loading", "empty"), ownLoading = true) { p, c -> StatsScreen(p, c) })
    EM.reg(ScreenDef("mastery", "progress", "تغطية المنهج", "Syllabus coverage", tab = "me") { _, _ -> MasteryScreen() })
    EM.reg(ScreenDef("achievements", "progress", "الإنجازات", "Achievements", tab = "me", states = listOf("default", "empty")) { _, c -> AchievementsScreen(c) })
    EM.reg(ScreenDef("achievement", "progress", "تفاصيل إنجاز", "Achievement detail", overlay = true, base = "achievements") { p, _ -> AchievementSheet(p) })
    EM.reg(ScreenDef("streak", "progress", "السلسلة والإيقاع", "Streak & rhythm", tab = "me") { _, _ -> StreakScreen() })
    EM.reg(ScreenDef("gems", "progress", "الجواهر", "Gems", tab = "me") { _, _ -> GemsScreen() })
    EM.reg(ScreenDef("shop", "progress", "المتجر", "Shop", tab = "me") { p, _ -> ShopScreen(p) })
    EM.reg(ScreenDef("reward", "progress", "مكافأة", "Reward", modal = true, states = listOf("default", "mastery", "milestone")) { p, c -> RewardScreen(p, c) })
    EM.reg(ScreenDef("energy", "progress", "الطاقة", "Energy", overlay = true, base = "games") { _, _ -> EnergySheet() })
    EM.reg(ScreenDef("report", "progress", "تقرير ولي الأمر", "Guardian report", tab = "me") { _, _ -> ReportScreen() })
}

/* ═══════════ session state the prototype keeps on EM.st / EM.data (shared through EM.st.extra) ═══════════ */

internal object PS {
    private val stage get() = EM.st.stage

    /** EM.st.statsRange: week | month */
    var statsRange: String
        get() = EM.st.extra["statsRange"] as? String ?: "week"
        set(v) { EM.st.extra["statsRange"] = v }

    /** EM.st.planGoal[stage].min (set by the plan screens), else 15 / 45 */
    fun goalMin(): Int {
        val g = (EM.st.extra["planGoal"] as? Map<*, *>)?.get(stage)
        val m = when (g) { is Map<*, *> -> g["min"]; else -> null }
        return (m as? Number)?.toInt() ?: if (EM.isBac) 45 else 15
    }

    /** EM.me().shields: the prototype mutates the student record when a shield is bought */
    fun shields(): Int = ((EM.st.extra["shields"] as? Map<*, *>)?.get(stage) as? Number)?.toInt() ?: EM.me()["shields"].int
    fun setShields(v: Int) {
        val m = (EM.st.extra["shields"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value } ?: emptyMap()
        EM.st.extra["shields"] = m + (stage to v)
    }

    /** EM.st.energy (game energy, 0..5) */
    fun energy(): Int = (EM.st.extra["energy"] as? Number)?.toInt() ?: 4

    /** EM.st.look[stage]: the character's frame, room and badge */
    class Look(val frame: String, val room: String, val badge: String?)
    fun look(): Look {
        @Suppress("UNCHECKED_CAST")
        val m = (EM.st.extra["look"] as? Map<String, Map<String, String?>>)?.get(stage)
        if (m != null) return Look(m["frame"] ?: "fr-none", m["room"] ?: "rm-plain", m["badge"])
        return Look("fr-none", "rm-plain", if (stage == "bac") null else "pin")
    }
    fun setLook(l: Look) {
        @Suppress("UNCHECKED_CAST")
        val all = (EM.st.extra["look"] as? Map<String, Map<String, String?>>) ?: emptyMap()
        EM.st.extra["look"] = all + (stage to mapOf("frame" to l.frame, "room" to l.room, "badge" to l.badge))
    }

    /** EM.st.pathTheme[stage] */
    fun pathTheme(): String = ((EM.st.extra["pathTheme"] as? Map<*, *>)?.get(stage) as? String) ?: "th-paper"
    fun setPathTheme(id: String) {
        val m = (EM.st.extra["pathTheme"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value } ?: emptyMap()
        EM.st.extra["pathTheme"] = m + (stage to id)
    }

    fun owned(): List<String> = EM.st.owned[stage] ?: emptyList()
    fun own(id: String) { if (id !in owned()) EM.st.owned[stage] = owned() + id }
    var gems: Int
        get() = EM.st.gems[stage] ?: 0
        set(v) { EM.st.gems[stage] = v }
}

/* ═══════════ motion helpers: one clock per block, the CSS keyframes as functions of it ═══════════ */

internal val EASE_IN_OUT = CubicBezierEasing(.42f, 0f, .58f, 1f)

/** a linear clock 0 → [total] ms that restarts with [key]; already at the end when motion is still (static renders, reduced) */
@Composable
internal fun rememberClock(total: Int, key: Any? = Unit): State<Float> {
    val still = Mo.still
    val a = remember(key) { Animatable(if (still) total.toFloat() else 0f) }
    LaunchedEffect(key) { if (!still && a.value < total) a.animateTo(total.toFloat(), tween(total, easing = LinearEasing)) }
    return a.asState()
}

/** progress of one CSS animation (delay, duration, easing) at clock time [ms] */
internal fun ease(ms: Float, delay: Int, dur: Int, e: Easing = Mo.dec): Float = e.transform(((ms - delay) / dur.toFloat()).coerceIn(0f, 1f))

/** .stagger > *: fade-up 320 ms, 40 ms apart, capped at 200 */
internal fun staggerDelay(i: Int) = minOf(i, 5) * 40

internal fun Modifier.fadeUp(clock: State<Float>, delay: Int, dur: Int = 320, dy: Dp = 10.dp): Modifier = graphicsLayer {
    val e = ease(clock.value, delay, dur, Mo.dec); alpha = e; translationY = dy.toPx() * (1f - e)
}

/** @keyframes pop: scale .6 → 1, opacity 0 → 1 */
internal fun Modifier.popIn(clock: State<Float>, delay: Int, dur: Int, e: Easing = Mo.spring2): Modifier = graphicsLayer {
    val v = ease(clock.value, delay, dur, e); val s = .6f + .4f * v; scaleX = s; scaleY = s; alpha = v.coerceIn(0f, 1f)
}

/** an endless 0 → 1 loop, or null when motion is still */
@Composable
internal fun loop(ms: Int, reverse: Boolean = false, easing: Easing = LinearEasing): State<Float>? {
    if (Mo.still) return null
    val inf = rememberInfiniteTransition(label = "loop")
    return inf.animateFloat(0f, 1f, infiniteRepeatable(tween(ms, easing = easing), if (reverse) RepeatMode.Reverse else RepeatMode.Restart), label = "lv")
}

/** a keyframe track: [at] stops (0..1), [v] values, the same easing on every segment (CSS animation-timing-function) */
internal fun kf(t: Float, at: FloatArray, v: FloatArray, e: Easing = LinearEasing): Float {
    if (t <= at[0]) return v[0]
    for (i in 1 until at.size) if (t <= at[i]) {
        val k = e.transform((t - at[i - 1]) / (at[i] - at[i - 1]))
        return v[i - 1] + (v[i] - v[i - 1]) * k
    }
    return v.last()
}

/** count numbers up from 0 on mount (750 ms, ease-out cubic); the final value when motion is still */
@Composable
internal fun countUp(to: Int, key: Any? = Unit, id: String? = null): Int {
    // with an [id], a number seen before at the same value is shown at once
    val fresh = remember(key, to) { id == null || EM.countFresh(id, to) }
    if (Mo.still || to <= 0 || !fresh) return to
    val a = remember(key, to) { Animatable(0f) }
    LaunchedEffect(key, to) { a.animateTo(1f, tween(750, easing = LinearEasing)) }
    val k = a.value
    val e = 1f - (1f - k) * (1f - k) * (1f - k)
    return (to * e).roundToInt()
}

/* ═══════════ drawing helpers ═══════════ */

/** CSS linear-gradient(<deg>, stops…) on the element's own box (physical, not mirrored in RTL) */
internal class CssLinear(private val deg: Float, private val stops: List<Pair<Float, Color>>) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val a = deg * PI / 180.0
        val dx = sin(a).toFloat(); val dy = (-cos(a)).toFloat()
        val len = abs(size.width * dx) + abs(size.height * dy)
        val c = Offset(size.width / 2, size.height / 2)
        val d = Offset(dx, dy) * (len / 2)
        return LinearGradientShader(c - d, c + d, stops.map { it.second }, stops.map { it.first })
    }
    override fun equals(other: Any?) = other is CssLinear && other.deg == deg && other.stops == stops
    override fun hashCode() = deg.hashCode() * 31 + stops.hashCode()
}

internal fun cssLinear(deg: Float, vararg stops: Pair<Float, Color>) = CssLinear(deg, stops.toList())

/** the colour itself at alpha 0: gradients to "transparent" fade the hue, as CSS does (premultiplied) */
internal val Color.clear get() = copy(alpha = 0f)

/** radial-gradient(closest-side, …) in a box: an ellipse inscribed in [l, t, w, h] */
internal fun DrawScope.radialBox(l: Float, t: Float, w: Float, h: Float, vararg stops: Pair<Float, Color>) {
    if (w <= 0f || h <= 0f) return
    val r = w / 2
    withTransform({ translate(l + w / 2, t + h / 2); scale(1f, h / w, Offset.Zero) }) {
        drawCircle(Brush.radialGradient(*stops, center = Offset.Zero, radius = r), r, Offset.Zero)
    }
}

/** CSS filters on a subtree (grayscale, contrast, opacity) through one offscreen layer */
internal fun Modifier.filtered(cm: ColorMatrix?, alpha: Float = 1f): Modifier = drawWithContent {
    val paint = Paint().apply { if (cm != null) colorFilter = ColorFilter.colorMatrix(cm); this.alpha = alpha }
    val b = Rect(-size.width, -size.height, size.width * 2, size.height * 2)
    drawIntoCanvas { it.saveLayer(b, paint) }
    drawContent()
    drawIntoCanvas { it.restore() }
}

/** filter: grayscale(g) — the same matrix as saturate(1 − g) */
internal fun grayscale(g: Float) = ColorMatrix().apply { setToSaturation(1f - g) }

/** filter: grayscale(1) contrast(c) */
internal fun grayContrast(c: Float): ColorMatrix {
    val o = (.5f - .5f * c) * 255f
    val r = .2126f * c; val g = .7152f * c; val b = .0722f * c
    return ColorMatrix(floatArrayOf(r, g, b, 0f, o, r, g, b, 0f, o, r, g, b, 0f, o, 0f, 0f, 0f, 1f, 0f))
}

/** a length in CSS px for text that does not follow the app's text size (SVG text, fixed px fonts) */
@Composable
internal fun px(v: Float): TextUnit = with(LocalDensity.current) { v.dp.toSp() }

@Composable
internal fun rtl() = LocalLayoutDirection.current == LayoutDirection.Rtl

/** max-width: n ch of a style (the width of "0") */
@Composable
internal fun ch(n: Float, style: TextStyle): Dp {
    val tm = rememberTextMeasurer()
    val d = LocalDensity.current
    val w = remember(style) { tm.measure("0", style).size.width }
    return with(d) { (w * n).toDp() }
}

/**
 * A progress track (.bar and friends): [h] high, pill ends, filled from the inline start. With a [clock] the fill grows from 0
 * (@keyframes pr-wid) after [delay] over [dur].
 */
@Composable
internal fun PBar(
    pct: Float, modifier: Modifier = Modifier, h: Dp = 8.dp, fill: Color = L3.c.pri, brush: ((Float, Float) -> Brush)? = null,
    track: Color = L3.c.surface3, clock: State<Float>? = null, delay: Int = 0, dur: Int = 900,
) {
    val r = rtl()
    Box(modifier.fillMaxWidth().height(h).drawBehind {
        val cr = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(track, cornerRadius = cr)
        val e = clock?.let { ease(it.value, delay, dur, Mo.dec) } ?: 1f
        val w = size.width * pct.coerceIn(0f, 1f) * e
        if (w > 0f) {
            val x = if (r) size.width - w else 0f
            if (brush != null) drawRoundRect(brush(x, x + w), Offset(x, 0f), Size(w, size.height), cr)
            else drawRoundRect(fill, Offset(x, 0f), Size(w, size.height), cr)
        }
    })
}

/** .art-hero: an illustration on a soft radial glow (inset 12% 8% 4%) */
@Composable
internal fun ArtHero(modifier: Modifier = Modifier, glow: Color = mix(L3.c.pri, .18f), content: @Composable BoxScope.() -> Unit) {
    Box(modifier.drawBehind {
        val w = size.width; val h = size.height
        radialBox(w * .08f, h * .12f, w * .84f, h * .84f, 0f to glow, 1f to glow.clear)
    }, contentAlignment = Alignment.Center, content = content)
}

/** the four-point sparkle of the prototype (clip-path polygon) */
internal fun DrawScope.sparkle(cx: Float, cy: Float, s: Float, color: Color, alpha: Float = 1f) {
    val pts = floatArrayOf(.5f, 0f, .62f, .38f, 1f, .5f, .62f, .62f, .5f, 1f, .38f, .62f, 0f, .5f, .38f, .38f)
    val p = androidx.compose.ui.graphics.Path()
    for (i in 0 until 8) {
        val x = cx - s / 2 + pts[i * 2] * s; val y = cy - s / 2 + pts[i * 2 + 1] * s
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color, alpha = alpha)
}

internal fun hex(s: String): Color {
    val v = s.removePrefix("#").toLong(16)
    return Color(0xFF000000 or v)
}

/** bilingual text of a {ar, en} node */
internal fun T(j: J) = EM.T(j)

internal val LH = 1.3f.em

/** EM.sgn: the signed number in its own left-to-right run (the prototype's <span class="num" dir="ltr">) */
internal fun sg(v: Number, unit: String = "") = "⁦${EM.sgn(v, unit)}⁩"

/* ═══════════ CSS box model helpers ═══════════ */

/**
 * The strut of a block's line box: the body font at 16 px (× the text size) with the body's line-height 1.55, as
 * (height, baseline from the top). Plex Arabic: ascent 1.085, descent .415; Inter: .969 / .241.
 */
@Composable
internal fun strutDp(): Pair<Dp, Dp> {
    val px = with(LocalDensity.current) { L3.t.sz(16f).toDp() }
    val (asc, desc) = if (EM.st.lang == "en") .96875f to .24121f else 1.085f to .415f
    val h = px * 1.55f
    return h to ((h - px * (asc + desc)) / 2 + px * asc)
}

/**
 * An inline element (`<b class="t-label">`, `<span class="overline">`) alone on a line of a block: the line box also holds
 * the block's strut (16 px / 1.55), so it is at least that tall, and the text sits on the strut's baseline.
 */
@Composable
internal fun Modifier.inlineBox(): Modifier {
    val (h, b) = strutDp()
    return layout { m, c ->
        val p = m.measure(c.copy(minHeight = 0))
        val hp = h.toPx(); val bp = b.toPx()
        val fb = p[FirstBaseline].takeIf { it != AlignmentLine.Unspecified }?.toFloat() ?: (p.height / 2f)
        val above = maxOf(bp, fb); val below = maxOf(hp - bp, p.height - fb)
        val dy = (above - fb).roundToInt()
        val lines = buildMap<AlignmentLine, Int> {
            p[FirstBaseline].takeIf { it != AlignmentLine.Unspecified }?.let { put(FirstBaseline, it + dy) }
            p[LastBaseline].takeIf { it != AlignmentLine.Unspecified }?.let { put(LastBaseline, it + dy) }
        }
        layout(p.width, (above + below).roundToInt(), lines) { p.placeRelative(0, dy) }
    }
}

/**
 * CSS `line-height` below the font's own height (`font: 600 3rem/1`): Skia keeps the natural line box, so the text is
 * measured freely, the box is forced to [h] and the glyphs are centred in it (half-leading), baselines carried along.
 */
internal fun Modifier.lineBox(h: TextUnit): Modifier = layout { m, c ->
    val p = m.measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val hp = h.roundToPx().coerceAtMost(c.maxHeight)
    val dy = (hp - p.height) / 2
    val lines = buildMap<AlignmentLine, Int> {
        p[FirstBaseline].takeIf { it != AlignmentLine.Unspecified }?.let { put(FirstBaseline, it + dy) }
        p[LastBaseline].takeIf { it != AlignmentLine.Unspecified }?.let { put(LastBaseline, it + dy) }
    }
    layout(p.width, hp, lines) { p.placeRelative(0, dy) }
}

/** .card in CSS border-box: the 1 px border takes room inside the box (the core Card draws it over its padding) */
@Composable
internal fun PCard(modifier: Modifier = Modifier, h: Dp = 16.dp, v: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) =
    Card(modifier, pad = PaddingValues(horizontal = h + 1.dp, vertical = v + 1.dp), content = content)

/** .list: its 1 px border takes room around the rows, as in CSS */
@Composable
internal fun PList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    LiList(modifier) { Column(Modifier.fillMaxWidth().padding(1.dp), content = content) }

/** span.overline as a block (a flex item): micro 600, the inherited line-height 1.55 */
@Composable
internal fun Ovl(s: String, modifier: Modifier = Modifier) =
    Tx(if (EM.st.lang == "en") s.uppercase() else s, modifier, style = L3.t.overline.copy(lineHeight = 1.55.em), color = L3.c.ink3)
