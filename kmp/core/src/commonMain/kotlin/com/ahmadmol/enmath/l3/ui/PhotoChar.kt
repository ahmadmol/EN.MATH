package com.ahmadmol.enmath.l3.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.res.Res
import com.ahmadmol.enmath.l3.res.allDrawableResources
import kotlin.math.max

/*
 * The four characters (Leen, Yazan, Karim, Salma): the approved poses cut out for the Level 03 site
 * (UI_UX_DESIGNER/level_03_professional_redesign, js/art-char.js "photo" characters), ported 1:1.
 * A state = real poses + whole-figure motion (translate / small rotate / uniform scale, never limbs)
 * + light vector effects + a soft glow + the trophy for Achieve. A state change is a new figure that replaces the old
 * one in the same frame (the 320 ms fade-in only when the figure first appears). L3.13: the filmed clips and motion plans are played first (CharPlayers.kt).
 * L3.6 pose hits: on full figures of 72 dp and more, a state plays its lead pose, dips (anticipation), swaps to its
 * own pose at the lowest point (the new pose drawn on top), overshoots and settles, then its loop starts; the
 * effects burst at the swap. Idle adds a slow weight shift. BAC (Karim, Salma) is calm: BAC glow colours, fainter
 * and slower, fewer effects, no hop loops.
 * Memory: a 360 px bitmap is used whenever it covers the drawn size; nothing is preloaded.
 * Motion stops off screen (and with the app in the background); Reduced Motion shows the state's pose, still.
 */

internal fun isPhoto(kind: String) = kind == "g9f" || kind == "g9m" || kind == "bacm" || kind == "bacf"
private fun isCalm(kind: String) = kind == "bacm" || kind == "bacf"

/** The pose a state starts from (site LEAD / LEAD_SKIP); null = the state's pose is shown directly. */
private fun leadOf(kind: String, mood: String, motion: Boolean, bust: Boolean, size: Dp): String? =
    if (!motion || bust || size < 72.dp || (kind == "g9m" && mood == "focus")) null else LEAD[mood]

private val LEAD = mapOf(
    "welcome" to "idle", "think" to "idle", "study" to "idle", "focus" to "study", "cheer" to "idle", "correct" to "idle",
    "retry" to "idle", "achieve" to "idle", "success" to "cheer", "celebrate" to "cheer",
)

@Composable
internal fun PhotoChar(
    kind: String,
    mood: String,
    size: Dp,
    modifier: Modifier,
    bust: Boolean,
    animate: Boolean,
    contentDescription: String?,
) {
    val reduce = Mo.still
    var onScreen by remember { mutableStateOf(true) }
    val front by appVisible()
    val motion = animate && !reduce
    val live = motion && onScreen && front
    val px = with(LocalDensity.current) { size.toPx() }
    val small = px * (if (bust) BUST_ZOOM else 1f) <= 380f
    val calm = isCalm(kind)
    val seq = leadOf(kind, mood, motion, bust, size) != null
    Box(
        modifier.size(size)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .onGloballyPositioned { val b = it.boundsInWindow(); onScreen = b.width > 0f && b.height > 0f },
        contentAlignment = Alignment.Center,
    ) {
        val glow = (if (calm) GLOW_CALM else GLOW)[mood]
        if (glow != null && !bust && size >= 72.dp) Glow(glow, live, calm)
        // L3.12: a new state is a new figure (the old one goes at once, the new one fades in over .32 s, .ch3-in
        // ch3p-in): never two bodies on screen. It plays its clip, else its motion plan, else the still + pose hit.
        // Phone QA (owner, L3.13): the character never disappears. The .32 s fade (ch3p-in) is kept for the figure's
        // first appearance only; a state change swaps the body in the same frame, at full opacity.
        val firstShow = remember { booleanArrayOf(true) }
        key(mood) {
            val way = remember(motion) { decide(kind, mood, motion, bust, size) }
            val fig = remember(way) { FigState(fxDelay(way)) }
            val fade = remember { motion && firstShow[0] }
            SideEffect { firstShow[0] = false }
            val enter = remember { Animatable(if (fade) 0f else 1f) }
            LaunchedEffect(Unit) { if (fade) enter.animateTo(1f, tween(320, easing = EASE_OUT_CSS)) }
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = enter.value; compositingStrategy = CompositingStrategy.ModulateAlpha }) {
                when (way) {
                    is Way.Clip -> ClipBody(kind, mood, way.spec, size, live, small, fig)
                    is Way.Track -> TrackBody(kind, way.motion, way.plan, size, live, small, fig)
                    Way.Pose -> Box(Modifier.fillMaxSize().clipToBounds()) {   // .ch3-in: clipped to its square
                        Figure(kind, mood, leadOf(kind, mood, motion, bust, size), size, bust, live, small, calm)
                    }
                }
            }
            // a clip or a plan: the effects and the trophy wait for the motion's landing (--fxd) and fade back at idle
            val gated = way !is Way.Pose
            if (mood == "achieve" && !bust && size >= 72.dp) Prop(size, live, if (gated) fig.fxDelayMs else if (seq) 600 else 250, show = !gated || fig.go)
            val fx = (if (calm) FX_CALM[mood] else null) ?: FX[mood]
            val noFx = way is Way.Clip && !way.spec.effects
            if (fx != null && !noFx && !(bust && size < 56.dp)) {
                Effects(fx, bust, live, if (gated) fig.go else seq && live, L3.c.ink3, if (gated) fig.fxDelayMs else 400, gated, fig.out)
            }
        }
    }
}

/* ── the figure and its motion ── */

private const val BUST_ZOOM = 2.1f

@Composable
private fun Figure(kind: String, mood: String, lead: String?, size: Dp, bust: Boolean, live: Boolean, small: Boolean, calm: Boolean) {
    val plan = planFor(mood, lead != null, calm)
    val total = plan.oneShot?.durationMs ?: 0
    val once = remember(mood) { Animatable(if (live && plan.oneShot != null) 0f else 1f) }
    LaunchedEffect(mood, live) {
        if (live && plan.oneShot != null) once.animateTo(1f, tween(plan.oneShot.durationMs, easing = LinearEasing)) else once.snapTo(1f)
    }
    val loop = if (live && once.value >= 1f) rememberInfiniteTransition(label = "g9-loop").animateFloat(
        0f, 1f, infiniteRepeatable(tween(plan.loop.durationMs, easing = LinearEasing), RepeatMode.Restart), label = "g9-phase",
    ) else null
    // .ch3-mv: the pose hit (both poses) or the idle weight shift
    val shiftKeys = if (mood == "idle" && !bust) (if (calm) SHIFT_CALM else SHIFT) else null
    val shift = if (live && shiftKeys != null) rememberInfiniteTransition(label = "g9-shift").animateFloat(
        0f, 1f, infiniteRepeatable(tween(shiftKeys.durationMs, easing = LinearEasing), RepeatMode.Restart), label = "g9-shift-k",
    ) else null
    val hit = if (calm) HIT_CALM else HIT
    val tOut = if (calm) 400f else 360f; val tIn = if (calm) 380f else 340f
    fun ms() = once.value * total
    fun painterName(m: String) = (if (small) "chs_" else "char_") + kind + "_" + m
    Box(
        Modifier.fillMaxSize().graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            val h = this.size.height
            val t = when {
                lead != null && once.value < 1f && ms() < hit.durationMs -> hit.at(ms() / hit.durationMs)
                shift != null && shiftKeys != null -> shiftKeys.at(shift.value)
                else -> Pose.Rest
            }
            translationX = t.tx * h; translationY = t.ty * h; rotationZ = t.rot; scaleX = t.scale; scaleY = t.scale
        },
    ) {
        if (lead != null && once.value < 1f) Image(
            painter = painterResource(Res.allDrawableResources.getValue(painterName(lead))),
            contentDescription = null, contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - EASE_IN.transform(((ms() - tOut) / 120f).coerceIn(0f, 1f)) },
        )
        Image(
            painter = painterResource(Res.allDrawableResources.getValue(painterName(mood))),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = (if (bust) Modifier.requiredSize(size * BUST_ZOOM).graphicsLayer { translationY = (size * (BUST_ZOOM / 2f - 0.5f - 0.04f)).toPx() }
            else Modifier.fillMaxSize())
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    val h = this.size.height
                    val t = if (once.value < 1f) plan.oneShot!!.at(once.value) else (loop?.value?.let { plan.loop.at(it) } ?: Pose.Rest)
                    translationX = t.tx * h; translationY = t.ty * h; rotationZ = t.rot
                    scaleX = t.scale; scaleY = t.scale
                    alpha = t.alpha * if (lead != null && once.value < 1f) EASE_OUT.transform(((ms() - tIn) / 100f).coerceIn(0f, 1f)) else 1f
                },
        )
    }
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

private val EASE_IN = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val EASE_OUT_CSS = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val EASE_OUT = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private fun hello(ms: Int) = Keys(ms, EASE, 0f to P, 0.3f to Pose(rot = -1.8f), 0.65f to Pose(rot = 1.2f), 1f to P)
private fun nod(ms: Int) = Keys(ms, EASE, 0f to P, 0.45f to Pose(ty = 0.009f, rot = 0.4f), 1f to P)
private fun tilt(ms: Int) = Keys(ms, EASE, 0f to P, 0.5f to Pose(ty = -0.005f, rot = -1.8f), 1f to P)
private fun sway(ms: Int) = Keys(ms, EASE, 0f to P, 0.5f to Pose(ty = -0.005f, rot = 0.9f), 1f to P)
private val HOP_EASE = CubicBezierEasing(0.3f, 0.7f, 0.4f, 1f)
/* ch3p-hit / ch3p-hitc: dip, swap at the lowest point, overshoot, settle */
private val HIT = Keys(950, EASE, 0f to P, 0.38f to Pose(ty = 0.015f, scale = 0.986f), 0.62f to Pose(ty = -0.014f, scale = 1.012f), 0.82f to Pose(ty = 0.003f, scale = 0.998f), 1f to P)
private val HIT_CALM = Keys(1050, EASE, 0f to P, 0.38f to Pose(ty = 0.01f, scale = 0.992f), 0.64f to Pose(ty = -0.008f, scale = 1.006f), 1f to P)
/* ch3p-shift: idle weight shift on the figure, under the breathing */
private val SHIFT = Keys(7300, EASE, 0f to P, 0.3f to Pose(tx = -0.003f, rot = -0.45f), 0.7f to Pose(tx = 0.003f, rot = 0.4f), 1f to P)
private val SHIFT_CALM = Keys(9100, EASE, 0f to P, 0.3f to Pose(tx = -0.003f, rot = -0.45f), 0.7f to Pose(tx = 0.003f, rot = 0.4f), 1f to P)

/** The image's own motion: after the hit when sequenced, the calm variant for BAC, else [PLANS]. */
private fun planFor(mood: String, seq: Boolean, calm: Boolean): Plan {
    val b = if (calm) 5600 else 4600
    if (seq) {
        val hold = Keys(if (calm) 1050 else 950, LinearEasing, 0f to P, 1f to P)
        return when (mood) {
            "welcome" -> Plan(seq(hold, hello(if (calm) 2600 else 2200)), breathe(b))
            "study" -> Plan(hold.timeline(), nod(if (calm) 4400 else 3600))
            "focus" -> Plan(hold.timeline(), breathe(if (calm) 7000 else 6500))
            "think" -> Plan(hold.timeline(), tilt(if (calm) 6000 else 5000))
            "cheer" -> if (calm) Plan(hold.timeline(), breathe(b)) else Plan(seq(hold, hop(1600, EASE), hop(1600, EASE)), breathe(b))
            "celebrate" -> Plan(hold.timeline(), if (calm) breathe(b) else hop(1300, HOP_EASE))
            else -> Plan(hold.timeline(), breathe(b)) // correct, success, achieve, retry
        }
    }
    if (calm) when (mood) {
        "idle" -> return Plan(null, breathe(5600))
        "cheer", "celebrate" -> return Plan(POP.timeline(), breathe(5600))
        "welcome" -> return Plan(seq(RISE, hello(2600)), breathe(5600))
        "study" -> return Plan(null, nod(4400))
        "think" -> return Plan(null, tilt(6000))
        "focus" -> return Plan(null, breathe(7000))
        "rest" -> return Plan(null, sway(8000))
    }
    return PLANS[mood] ?: PLANS.getValue("idle")
}

private val PLANS: Map<String, Plan> = mapOf(
    "idle" to Plan(null, breathe(4600)),
    "welcome" to Plan(seq(RISE, HELLO), breathe(4600)),
    "study" to Plan(null, Keys(3600, EASE, 0f to P, 0.45f to Pose(ty = 0.009f, rot = 0.4f), 1f to P)),
    "focus" to Plan(null, breathe(6500)),
    "think" to Plan(null, Keys(5000, EASE, 0f to P, 0.5f to Pose(ty = -0.005f, rot = -1.8f), 1f to P)),
    "cheer" to Plan(seq(POP, hop(1600, EASE), hop(1600, EASE)), breathe(4600)),
    "correct" to Plan(POP.timeline(), breathe(4600)),
    "success" to Plan(POP.timeline(), breathe(4600)),
    "wrong" to Plan(SHAKE.timeline(), breathe(5500)),
    "retry" to Plan(NUDGE.timeline(), breathe(4600)),
    "celebrate" to Plan(null, hop(1300, CubicBezierEasing(0.3f, 0.7f, 0.4f, 1f))),
    "achieve" to Plan(RISE_SLOW.timeline(), breathe(4600)),
    "rest" to Plan(null, Keys(7000, EASE, 0f to P, 0.5f to Pose(ty = -0.005f, rot = 0.9f), 1f to P)),
)

/* ── glow, prop and light effects (site palette) ── */

private val GOLD = Color(0xFFE4BA55); private val JADE = Color(0xFF6FDCC0); private val CORAL = Color(0xFFF47657)
private val SAFFRON = Color(0xFFF6AE2D); private val INDIGO = Color(0xFFA9B4FF); private val INDIGO_DEEP = Color(0xFF3640A6)
private val SKY = Color(0xFFB5E2FF); private val SKY_DEEP = Color(0xFF5BB4F0); private val PAPER = Color(0xFFF3F5F8)
private val BRASS_LIGHT = Color(0xFFFFEBB0)

private val GLOW = mapOf(
    "welcome" to JADE, "cheer" to SAFFRON, "correct" to JADE, "success" to GOLD, "celebrate" to GOLD,
    "achieve" to GOLD, "focus" to SKY, "study" to SKY, "retry" to SAFFRON, "rest" to INDIGO,
)

/* BAC: indigo and brass, the site's GLOW_CALM */
private val GLOW_CALM = mapOf(
    "welcome" to INDIGO, "cheer" to GOLD, "correct" to INDIGO, "success" to GOLD, "celebrate" to GOLD,
    "achieve" to GOLD, "focus" to INDIGO, "study" to INDIGO, "retry" to BRASS_LIGHT, "rest" to INDIGO,
)

private enum class Fx { Spark, Spark1, Spark2, Question, Drop, Confetti, ConfettiCalm, Hello, Zz, Calm }

/* BAC is calmer: the site's CALM map (one spark, soft sparkles for confetti) */
private val FX_CALM = mapOf("cheer" to Fx.Spark1, "correct" to Fx.Spark1, "success" to Fx.Spark1, "achieve" to Fx.Spark1, "celebrate" to Fx.ConfettiCalm)

private val FX = mapOf(
    "think" to Fx.Question, "cheer" to Fx.Spark2, "correct" to Fx.Spark, "wrong" to Fx.Drop, "retry" to Fx.Spark1,
    "success" to Fx.Spark, "celebrate" to Fx.Confetti, "achieve" to Fx.Spark, "welcome" to Fx.Hello,
    "rest" to Fx.Zz, "focus" to Fx.Calm,
)

@Composable
private fun Glow(color: Color, live: Boolean, calm: Boolean) {
    val k = if (live) rememberInfiniteTransition(label = "g9-glow").animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (calm) 2300 else 1700, easing = EASE), RepeatMode.Reverse), label = "g9-glow-k",
    ).value else if (calm) 0.375f else 0.5f
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        val rect = Size(w * 0.88f, h * 0.80f)
        val s = if (calm) 0.97f + 0.04f * k else 0.96f + 0.06f * k
        val c = Offset(w * 0.5f, h * 0.04f + rect.height / 2f)
        scale(s * rect.width / rect.height, s, pivot = c) {
            drawCircle(
                Brush.radialGradient(listOf(color.copy(alpha = 0.46f), Color.Transparent), center = c, radius = rect.height / 2f),
                radius = rect.height / 2f, center = c, alpha = if (calm) 0.26f + 0.16f * k else 0.38f + 0.24f * k,
            )
        }
    }
}

@Composable
private fun Prop(size: Dp, live: Boolean, delayMs: Int, show: Boolean = true) {
    val inAnim = remember { Animatable(if (live || !show) 0f else 1f) }
    LaunchedEffect(live, show) {
        if (!show) inAnim.snapTo(0f) else if (live) inAnim.animateTo(1f, tween(500, delayMs, CubicBezierEasing(0.3f, 1.4f, 0.5f, 1f))) else inAnim.snapTo(1f)
    }
    Box(Modifier.fillMaxSize(), contentAlignment = AbsoluteAlignment.BottomRight) { // site: right 1%, bottom 3%, in LTR and RTL
        Ill(
            "trophy", size * 0.34f,
            modifier = Modifier.graphicsLayer {
                val e = inAnim.value
                translationX = -size.toPx() * 0.01f; translationY = -size.toPx() * 0.03f + (1f - e) * this.size.height * 0.18f
                val sc = 0.7f + 0.3f * e; scaleX = sc; scaleY = sc; alpha = e.coerceIn(0f, 1f)
            },
        )
    }
}

@Composable
private fun Effects(fx: Fx, bust: Boolean, live: Boolean, burst: Boolean, ink3: Color, delayMs: Int = 400, gated: Boolean = false, out: Boolean = false) {
    // seq: the effects burst at the pose swap (ch3p-fxin .5 s after .4 s, about 50 % 40 %); a clip or a plan: hidden
    // until it plays, then the burst at its landing (--fxd), and they fade out in .4 s when it returns to idle
    val appear = remember { Animatable(if (burst || gated) 0f else 1f) }
    LaunchedEffect(burst) {
        if (burst) appear.animateTo(1f, tween(500, delayMs, CubicBezierEasing(0.3f, 1.4f, 0.5f, 1f))) else if (!gated) appear.snapTo(1f)
    }
    val gone by animateFloatAsState(if (out) 0f else 1f, tween(400), label = "fx-out")
    val clock: State<Float>? = if (live) rememberInfiniteTransition(label = "g9-fx").animateFloat(
        0f, 10_800f, infiniteRepeatable(tween(10_800, easing = LinearEasing), RepeatMode.Restart), label = "g9-fx-ms",
    ) else null
    val measurer = rememberTextMeasurer()
    Canvas(Modifier.fillMaxSize().graphicsLayer {
        val e = appear.value
        if (e < 1f) { transformOrigin = TransformOrigin(0.5f, 0.4f); scaleX = 0.6f + 0.4f * e; scaleY = scaleX }
        alpha = e.coerceIn(0f, 1f) * gone
    }) {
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
            Fx.ConfettiCalm -> { twinkle(34f, 34f, 5f, GOLD); twinkle(166f, 30f, 5f, INDIGO); twinkle(150f, 66f, 5f, GOLD); twinkle(48f, 70f, 5f, Color.White) }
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
