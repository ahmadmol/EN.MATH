package com.ahmadmol.enmath.core.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.R
import kotlin.math.max

/*
 * Grade 9 characters (Leen, Yazan): the approved poses cut out for the Level 03 site
 * (UI_UX_DESIGNER/level_03_professional_redesign, js/art-char.js "photo" characters), ported 1:1.
 * A state = one real pose + whole-figure motion (translate / small rotate / uniform scale, never limbs)
 * + light vector effects + a soft glow + the trophy for Achieve. A state change cross-fades in 320 ms.
 * Memory: a 360 px bitmap is used whenever it covers the drawn size; nothing is preloaded.
 * Motion stops off screen (and with the app in the background); Reduced Motion shows the still pose.
 * BAC characters do not come here.
 */

internal fun isG9(kind: L3Kind) = kind == L3Kind.G9F || kind == L3Kind.G9M

@Composable
internal fun L3G9Character(
    kind: L3Kind,
    mood: L3Mood,
    size: Dp,
    modifier: Modifier,
    bust: Boolean,
    animate: Boolean,
    contentDescription: String?,
) {
    val reduce = LocalReducedMotion.current
    var onScreen by remember { mutableStateOf(true) }
    val motion = animate && !reduce
    val live = motion && onScreen
    val px = with(LocalDensity.current) { size.toPx() }
    val small = px * (if (bust) BUST_ZOOM else 1f) <= 380f
    val pal = LocalL3.current
    Box(
        modifier.size(size)
            .then(if (bust) Modifier.clip(CircleShape).background(pal.priSoft) else Modifier)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .onGloballyPositioned { val b = it.boundsInWindow(); onScreen = b.width > 0f && b.height > 0f },
        contentAlignment = Alignment.Center,
    ) {
        val glow = GLOW[mood]
        if (glow != null && !bust && size >= 72.dp) Glow(glow, live)
        Crossfade(targetState = mood, animationSpec = if (motion) tween(320) else snap(), label = "g9-state") { m ->
            Figure(kind, m, size, bust, live, small)
        }
        if (mood == L3Mood.Achieve && !bust && size >= 72.dp) Prop(size, live)
        val fx = FX[mood]
        if (fx != null && !(bust && size < 56.dp)) Effects(fx, bust, live, pal.ink3)
    }
}

/* ── the figure and its motion ── */

private const val BUST_ZOOM = 2.1f

@Composable
private fun Figure(kind: L3Kind, mood: L3Mood, size: Dp, bust: Boolean, live: Boolean, small: Boolean) {
    val plan = PLANS[mood] ?: PLANS.getValue(L3Mood.Idle)
    val once = remember(mood) { Animatable(if (live && plan.oneShot != null) 0f else 1f) }
    LaunchedEffect(mood, live) {
        if (live && plan.oneShot != null) once.animateTo(1f, tween(plan.oneShot.durationMs, easing = LinearEasing)) else once.snapTo(1f)
    }
    val loop = if (live && once.value >= 1f) rememberInfiniteTransition(label = "g9-loop").animateFloat(
        0f, 1f, infiniteRepeatable(tween(plan.loop.durationMs, easing = LinearEasing), RepeatMode.Restart), label = "g9-phase",
    ) else null
    Image(
        painter = painterResource(g9Drawable(kind, mood, small)),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = (if (bust) Modifier.requiredSize(size * BUST_ZOOM).graphicsLayer { translationY = (size * (BUST_ZOOM / 2f - 0.5f - 0.04f)).toPx() }
        else Modifier.fillMaxSize())
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                val h = this.size.height
                val t = if (once.value < 1f) plan.oneShot!!.at(once.value) else (loop?.value?.let { plan.loop.at(it) } ?: Pose.Rest)
                translationX = t.tx * h; translationY = t.ty * h; rotationZ = t.rot
                scaleX = t.scale; scaleY = t.scale; alpha = t.alpha
            },
    )
}

/** One moment of whole-figure motion: offsets in fractions of the figure's height, degrees, uniform scale. */
private data class Pose(val tx: Float = 0f, val ty: Float = 0f, val rot: Float = 0f, val scale: Float = 1f, val alpha: Float = 1f) {
    companion object { val Rest = Pose() }
}

/** CSS-style keyframes: each segment eased with [ease]. */
private class Keys(val durationMs: Int, val ease: Easing, vararg val frames: Pair<Float, Pose>) {
    fun at(p: Float): Pose {
        val f = frames
        if (p <= f.first().first) return f.first().second
        for (i in 1 until f.size) {
            val (b, pb) = f[i]
            if (p <= b) {
                val (a, pa) = f[i - 1]
                val k = ease.transform(((p - a) / max(b - a, 1e-4f)).coerceIn(0f, 1f))
                fun l(x: Float, y: Float) = x + (y - x) * k
                return Pose(l(pa.tx, pb.tx), l(pa.ty, pb.ty), l(pa.rot, pb.rot), l(pa.scale, pb.scale), l(pa.alpha, pb.alpha))
            }
        }
        return f.last().second
    }
}

/** A one-shot entrance ([oneShot], may be null) followed by an endless [loop]. */
private class Plan(val oneShot: Timeline?, val loop: Keys)
private class Timeline(val durationMs: Int, private val f: (Float) -> Pose) { fun at(p: Float) = f(p) }
private fun Keys.timeline() = Timeline(durationMs) { at(it) }
private fun seq(vararg parts: Keys): Timeline {
    val total = parts.sumOf { it.durationMs }
    return Timeline(total) { p ->
        var start = 0f
        var out = parts.last().at(1f)
        for (k in parts) {
            val len = k.durationMs.toFloat() / total
            if (p <= start + len) { out = k.at(((p - start) / len).coerceIn(0f, 1f)); break }
            start += len
        }
        out
    }
}

private val EASE = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val P = Pose.Rest
private fun breathe(ms: Int) = Keys(ms, EASE, 0f to P, 0.5f to Pose(ty = -0.008f), 1f to P)
private val RISE = Keys(700, CubicBezierEasing(0.3f, 1.25f, 0.5f, 1f), 0f to Pose(ty = 0.08f, alpha = 0f), 1f to P)
private val RISE_SLOW = Keys(800, CubicBezierEasing(0.3f, 1.2f, 0.5f, 1f), 0f to Pose(ty = 0.08f, alpha = 0f), 1f to P)
private val HELLO = Keys(2200, EASE, 0f to P, 0.3f to Pose(rot = -1.8f), 0.65f to Pose(rot = 1.2f), 1f to P)
private val POP = Keys(600, CubicBezierEasing(0.34f, 1.5f, 0.5f, 1f), 0f to Pose(ty = 0.04f, scale = 0.9f, alpha = 0.4f), 0.6f to Pose(ty = -0.01f, scale = 1.03f), 1f to P)
private fun hop(ms: Int, ease: Easing) = Keys(ms, ease, 0f to P, 0.35f to Pose(ty = -0.055f), 0.6f to P, 0.75f to Pose(ty = -0.012f), 1f to P)
private val SHAKE = Keys(600, EASE, 0f to P, 0.2f to Pose(tx = -0.025f, rot = -1.5f), 0.45f to Pose(tx = 0.02f, rot = 1f), 0.7f to Pose(tx = -0.01f), 1f to P)
private val NUDGE = Keys(700, CubicBezierEasing(0.3f, 1.3f, 0.5f, 1f), 0f to Pose(ty = 0.03f, scale = 0.97f), 0.6f to Pose(ty = -0.015f, scale = 1.02f), 1f to P)

private val PLANS: Map<L3Mood, Plan> = mapOf(
    L3Mood.Idle to Plan(null, breathe(4600)),
    L3Mood.Welcome to Plan(seq(RISE, HELLO), breathe(4600)),
    L3Mood.Study to Plan(null, Keys(3600, EASE, 0f to P, 0.45f to Pose(ty = 0.009f, rot = 0.4f), 1f to P)),
    L3Mood.Focus to Plan(null, breathe(6500)),
    L3Mood.Think to Plan(null, Keys(5000, EASE, 0f to P, 0.5f to Pose(ty = -0.005f, rot = -1.8f), 1f to P)),
    L3Mood.Cheer to Plan(seq(POP, hop(1600, EASE), hop(1600, EASE)), breathe(4600)),
    L3Mood.Correct to Plan(POP.timeline(), breathe(4600)),
    L3Mood.Success to Plan(POP.timeline(), breathe(4600)),
    L3Mood.Wrong to Plan(SHAKE.timeline(), breathe(5500)),
    L3Mood.Retry to Plan(NUDGE.timeline(), breathe(4600)),
    L3Mood.Celebrate to Plan(null, hop(1300, CubicBezierEasing(0.3f, 0.7f, 0.4f, 1f))),
    L3Mood.Achieve to Plan(RISE_SLOW.timeline(), breathe(4600)),
    L3Mood.Rest to Plan(null, Keys(7000, EASE, 0f to P, 0.5f to Pose(ty = -0.005f, rot = 0.9f), 1f to P)),
)

@DrawableRes
private fun g9Drawable(kind: L3Kind, mood: L3Mood, small: Boolean): Int =
    if (!small) L3Characters.drawable(kind, mood) else when (kind) {
        L3Kind.G9F -> when (mood) {
            L3Mood.Idle -> R.drawable.l3_char_g9f_idle_s; L3Mood.Welcome -> R.drawable.l3_char_g9f_welcome_s; L3Mood.Study -> R.drawable.l3_char_g9f_study_s
            L3Mood.Think -> R.drawable.l3_char_g9f_think_s; L3Mood.Focus -> R.drawable.l3_char_g9f_focus_s; L3Mood.Cheer -> R.drawable.l3_char_g9f_cheer_s
            L3Mood.Correct -> R.drawable.l3_char_g9f_correct_s; L3Mood.Wrong -> R.drawable.l3_char_g9f_wrong_s; L3Mood.Retry -> R.drawable.l3_char_g9f_retry_s
            L3Mood.Success -> R.drawable.l3_char_g9f_success_s; L3Mood.Celebrate -> R.drawable.l3_char_g9f_celebrate_s; L3Mood.Achieve -> R.drawable.l3_char_g9f_achieve_s
            L3Mood.Rest -> R.drawable.l3_char_g9f_rest_s
        }
        else -> when (mood) {
            L3Mood.Idle -> R.drawable.l3_char_g9m_idle_s; L3Mood.Welcome -> R.drawable.l3_char_g9m_welcome_s; L3Mood.Study -> R.drawable.l3_char_g9m_study_s
            L3Mood.Think -> R.drawable.l3_char_g9m_think_s; L3Mood.Focus -> R.drawable.l3_char_g9m_focus_s; L3Mood.Cheer -> R.drawable.l3_char_g9m_cheer_s
            L3Mood.Correct -> R.drawable.l3_char_g9m_correct_s; L3Mood.Wrong -> R.drawable.l3_char_g9m_wrong_s; L3Mood.Retry -> R.drawable.l3_char_g9m_retry_s
            L3Mood.Success -> R.drawable.l3_char_g9m_success_s; L3Mood.Celebrate -> R.drawable.l3_char_g9m_celebrate_s; L3Mood.Achieve -> R.drawable.l3_char_g9m_achieve_s
            L3Mood.Rest -> R.drawable.l3_char_g9m_rest_s
        }
    }

/* ── glow, prop and light effects (site palette) ── */

private val GOLD = Color(0xFFE4BA55); private val JADE = Color(0xFF6FDCC0); private val CORAL = Color(0xFFF47657)
private val SAFFRON = Color(0xFFF6AE2D); private val INDIGO = Color(0xFFA9B4FF); private val INDIGO_DEEP = Color(0xFF3640A6)
private val SKY = Color(0xFFB5E2FF); private val SKY_DEEP = Color(0xFF5BB4F0); private val PAPER = Color(0xFFF3F5F8)

private val GLOW = mapOf(
    L3Mood.Welcome to JADE, L3Mood.Cheer to SAFFRON, L3Mood.Correct to JADE, L3Mood.Success to GOLD, L3Mood.Celebrate to GOLD,
    L3Mood.Achieve to GOLD, L3Mood.Focus to SKY, L3Mood.Study to SKY, L3Mood.Retry to SAFFRON, L3Mood.Rest to INDIGO,
)

private enum class Fx { Spark, Spark1, Spark2, Question, Drop, Confetti, Hello, Zz, Calm }

private val FX = mapOf(
    L3Mood.Think to Fx.Question, L3Mood.Cheer to Fx.Spark2, L3Mood.Correct to Fx.Spark, L3Mood.Wrong to Fx.Drop, L3Mood.Retry to Fx.Spark1,
    L3Mood.Success to Fx.Spark, L3Mood.Celebrate to Fx.Confetti, L3Mood.Achieve to Fx.Spark, L3Mood.Welcome to Fx.Hello,
    L3Mood.Rest to Fx.Zz, L3Mood.Focus to Fx.Calm,
)

@Composable
private fun Glow(color: Color, live: Boolean) {
    val k = if (live) rememberInfiniteTransition(label = "g9-glow").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1700, easing = EASE), RepeatMode.Reverse), label = "g9-glow-k",
    ).value else 0.5f
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        val rect = Size(w * 0.88f, h * 0.80f)
        val s = 0.96f + 0.06f * k
        val c = Offset(w * 0.5f, h * 0.04f + rect.height / 2f)
        scale(s * rect.width / rect.height, s, pivot = c) {
            drawCircle(
                Brush.radialGradient(listOf(color.copy(alpha = 0.46f), Color.Transparent), center = c, radius = rect.height / 2f),
                radius = rect.height / 2f, center = c, alpha = 0.38f + 0.24f * k,
            )
        }
    }
}

@Composable
private fun Prop(size: Dp, live: Boolean) {
    val inAnim = remember { Animatable(if (live) 0f else 1f) }
    LaunchedEffect(live) { if (live) inAnim.animateTo(1f, tween(500, 250, CubicBezierEasing(0.3f, 1.4f, 0.5f, 1f))) else inAnim.snapTo(1f) }
    Box(Modifier.fillMaxSize(), contentAlignment = AbsoluteAlignment.BottomRight) { // site: right 1%, bottom 3%, in LTR and RTL
        Image(
            painter = painterResource(R.drawable.l3_g9_prop_trophy), contentDescription = null,
            modifier = Modifier.size(size * 0.34f).graphicsLayer {
                val e = inAnim.value
                translationX = -size.toPx() * 0.01f; translationY = -size.toPx() * 0.03f + (1f - e) * this.size.height * 0.18f
                val sc = 0.7f + 0.3f * e; scaleX = sc; scaleY = sc; alpha = e.coerceIn(0f, 1f)
            },
        )
    }
}

@Composable
private fun Effects(fx: Fx, bust: Boolean, live: Boolean, ink3: Color) {
    val clock: State<Float>? = if (live) rememberInfiniteTransition(label = "g9-fx").animateFloat(
        0f, 10_800f, infiniteRepeatable(tween(10_800, easing = LinearEasing), RepeatMode.Restart), label = "g9-fx-ms",
    ) else null
    val measurer = rememberTextMeasurer()
    Canvas(Modifier.fillMaxSize()) {
        val ms = clock?.value
        // the site's viewBox: 0 0 200 200, or 36 20 128 128 for a bust
        val vx = if (bust) 36f else 0f; val vy = if (bust) 20f else 0f; val vw = if (bust) 128f else 200f
        val u = size.width / vw
        fun X(x: Float) = (x - vx) * u
        fun Y(y: Float) = (y - vy) * u
        var n = 0
        fun twinkle(x: Float, y: Float, s: Float, c: Color) {
            n++
            val delay = when { n % 3 == 0 -> 1000f; n % 2 == 0 -> 500f; else -> 0f }
            val k = if (ms == null) 0f else wave(((ms - delay) % 1800f + 1800f) % 1800f / 1800f)
            val sc = 1f - 0.45f * k
            sparkle(X(x), Y(y), s * u * sc, c.copy(alpha = c.alpha * (1f - 0.45f * k)))
        }
        when (fx) {
            Fx.Spark -> { twinkle(166f, 66f, 7f, GOLD); twinkle(38f, 58f, 5f, JADE); twinkle(152f, 40f, 4f, CORAL) }
            Fx.Spark1 -> twinkle(166f, 62f, 6f, GOLD)
            Fx.Spark2 -> { twinkle(170f, 80f, 6f, SAFFRON); twinkle(30f, 80f, 6f, JADE); twinkle(100f, 18f, 5f, CORAL) }
            Fx.Hello -> { twinkle(152f, 30f, 6f, GOLD); twinkle(166f, 50f, 3.6f, JADE); twinkle(40f, 44f, 4f, CORAL) }
            Fx.Calm -> { twinkle(162f, 40f, 4f, SKY); twinkle(38f, 56f, 3f, SKY) }
            Fx.Question -> {
                val k = if (ms == null) 0f else wave((ms % 1800f) / 1800f)
                drawCircle(ink3.copy(alpha = 0.25f * (1f - 0.45f * k)), 2.6f * u, Offset(X(150f), Y(62f)))
                drawCircle(ink3.copy(alpha = 0.25f * (1f - 0.45f * k)), 3.8f * u, Offset(X(158f), Y(50f)))
                drawCircle(PAPER, 13f * u, Offset(X(171f), Y(32f)))
                val t = measurer.measure("?", TextStyle(color = INDIGO_DEEP, fontSize = (17f * u / density).sp, fontWeight = FontWeight.Bold))
                drawText(t, topLeft = Offset(X(171f) - t.size.width / 2f, Y(32f) - t.size.height / 2f))
            }
            Fx.Drop -> {
                val p = Path().apply {
                    moveTo(X(54f), Y(52f)); cubicTo(X(58.5f), Y(58.5f), X(61f), Y(63f), X(61f), Y(66.5f))
                    cubicTo(X(61f), Y(70.4f), X(57.9f), Y(73.4f), X(54f), Y(73.4f)); cubicTo(X(50.1f), Y(73.4f), X(47f), Y(70.4f), X(47f), Y(66.5f))
                    cubicTo(X(47f), Y(63f), X(49.5f), Y(58.5f), X(54f), Y(52f)); close()
                }
                drawPath(p, Brush.verticalGradient(listOf(SKY, SKY_DEEP), startY = Y(52f), endY = Y(73.4f)))
                drawOval(Color.White.copy(alpha = 0.7f), Offset(X(50f), Y(62.4f)), Size(3.2f * u, 5.2f * u)) // cx 51.6 cy 65 rx 1.6 ry 2.6
            }
            Fx.Confetti -> CONFETTI.forEachIndexed { i, (x, y, c, d) ->
                // a-fall 2.6 s: -14 → +26 user units, spinning 260° about its own centre, fading in then out
                val p = if (ms == null) 0.45f else (((ms / 1000f - d) % 2.6f + 2.6f) % 2.6f) / 2.6f
                val a = if (ms == null) 1f else if (p < 0.15f) p / 0.15f else 1f - (p - 0.15f) / 0.85f
                translate(0f, (-14f + 40f * p) * u) {
                    if (i % 3 != 0) rotate(i * 37f, Offset(X(x), Y(y))) {
                        rotate(260f * p, Offset(X(x + 3f), Y(y + 4.5f))) {
                            drawRoundRect(c.copy(alpha = a), Offset(X(x), Y(y)), Size(6f * u, 9f * u), androidx.compose.ui.geometry.CornerRadius(1.5f * u))
                        }
                    } else drawCircle(c.copy(alpha = a), 3.4f * u, Offset(X(x), Y(y)))
                }
            }
            Fx.Zz -> listOf(Triple(146f, 44f, 9f) to 0f, Triple(158f, 30f, 11f) to 0.9f, Triple(171f, 15f, 13f) to 1.8f).forEach { (pos, d) ->
                val (x, y, sz) = pos
                val p = if (ms == null) 0.3f else (((ms / 1000f - d) % 2.7f + 2.7f) % 2.7f) / 2.7f
                val a = if (ms == null) 0.85f else if (p < 0.3f) 0.85f * p / 0.3f else 0.85f * (1f - (p - 0.3f) / 0.7f)
                val t = measurer.measure("z", TextStyle(color = INDIGO.copy(alpha = a), fontSize = (sz * u / density).sp, fontWeight = FontWeight.Bold))
                val ox = 0.3f * t.size.width * p; val oy = t.size.height * (0.3f - 0.9f * p)
                drawText(t, topLeft = Offset(X(x) + ox, Y(y) - t.size.height + oy))
            }
        }
    }
}

/** 0 → 1 → 0 with ease-in-out, like the site's twinkle keyframes */
private fun wave(p: Float) = EASE.transform(if (p < 0.5f) p * 2f else 2f - p * 2f)

private fun DrawScope.sparkle(x: Float, y: Float, s: Float, c: Color) {
    val q = 0.16f * s
    val p = Path().apply {
        moveTo(x, y - s); quadraticTo(x + q, y - q, x + s, y); quadraticTo(x + q, y + q, x, y + s)
        quadraticTo(x - q, y + q, x - s, y); quadraticTo(x - q, y - q, x, y - s); close()
    }
    drawPath(p, c)
}

private data class Bit(val x: Float, val y: Float, val c: Color, val d: Float)
private val CONFETTI = listOf(
    Bit(30f, 30f, SAFFRON, 0f), Bit(58f, 14f, CORAL, 0.4f), Bit(146f, 16f, JADE, 0.9f), Bit(172f, 40f, INDIGO, 0.2f), Bit(44f, 60f, INDIGO, 1.3f),
    Bit(160f, 70f, SAFFRON, 1.7f), Bit(100f, 8f, CORAL, 2.1f), Bit(128f, 30f, GOLD, 1.1f), Bit(18f, 92f, JADE, 0.6f), Bit(182f, 98f, CORAL, 1.5f),
)
