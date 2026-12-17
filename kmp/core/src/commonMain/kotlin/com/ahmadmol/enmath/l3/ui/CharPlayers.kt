package com.ahmadmol.enmath.l3.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.res.Res
import com.ahmadmol.enmath.l3.res.allDrawableResources
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.random.Random

/*
 * The Character Animation Controller of the site (js/art-char.js EMA.char, L3.7 → L3.13-RC3), ported.
 * A figure plays, in order: the character's filmed clip of the state's motion, else the motion plan (Yazan's filmed
 * body motion on the character's approved poses), else the approved still with the L3.6 pose hit (PhotoChar).
 * One figure, one body: a clip OR a still, never both; a new body replaces the old one only once its first frame is
 * decoded, in one step (no crossfade). A new state builds a new figure (key), so motions and effects never stack.
 * Data: CharMotionData.kt, generated from the approved handoff JSON.
 */

internal enum class ClipEnd { BACK, HOLD, LOOP }
/** [startStill]: the approved still closest to the clip's first frame, shown until that frame is decoded. */
internal class ClipSpec(val file: String, val ms: Int, val peakMs: Int, val end: ClipEnd, val tallTop: Float, val effects: Boolean, val startStill: String)
internal class PlanSpec(val keys: List<Pair<String, String>>, val damp: Float, val full: Boolean, val track: String?)
internal class TrackSpec(val n: Int, val marks: Map<String, Int>, val x: FloatArray, val y: FloatArray, val r: FloatArray)

/** What the effects and the trophy of a figure follow: [go] = the motion started, [out] = it went back to idle. */
internal class FigState(val fxDelayMs: Int) {
    var go by mutableStateOf(false)
    var out by mutableStateOf(false)
}

internal sealed class Way {
    class Clip(val motion: String, val spec: ClipSpec) : Way()
    class Track(val motion: String, val plan: PlanSpec) : Way()
    data object Pose : Way()
}

/* clipOf: a state with variants plays them in turn, one counter per character and state */
private val turns = HashMap<String, Int>()
private fun motionFor(kind: String, mood: String): String? {
    val l = CharMotionData.stateToMotion[kind]?.get(mood) ?: return null
    if (l.size == 1) return l[0]
    val key = kind + mood
    val t = ((turns[key] ?: -1) + 1) % l.size
    turns[key] = t
    return l[t]
}

/** EMA.char's decision. [motion] = animated and Reduced Motion off. */
internal fun decide(kind: String, mood: String, motion: Boolean, bust: Boolean, size: Dp): Way {
    val mv = motionFor(kind, mood)
    if (mv == null || !motion || bust || size < 72.dp) return Way.Pose
    CharMotionData.clips[kind]?.get(mv)?.let { return if (clipsSupported) Way.Clip(mv, it) else Way.Pose }
    val p = CharMotionData.plans[mv] ?: return Way.Pose
    if (CharMotionData.tracks[p.track ?: mv] == null || CharMotionData.roles[kind] == null) return Way.Pose
    return Way.Track(mv, p)
}

/** --fxd of a figure: the clip's peak, or the frame of the plan's first pose that is not the rest pose. */
internal fun fxDelay(way: Way): Int = when (way) {
    is Way.Clip -> way.spec.peakMs
    is Way.Track -> {
        val t = CharMotionData.tracks.getValue(way.plan.track ?: way.motion)
        way.plan.keys.firstOrNull { it.second != "rest" }?.let { (k, _) -> (keyAt(t, way.motion, k).coerceAtLeast(0) * 1000f / 24f).toInt() } ?: 0
    }
    Way.Pose -> 400
}

private fun keyAt(t: TrackSpec, motion: String, k: String): Int = k.toIntOrNull()
    ?: if (k == "cpeak") ((CharMotionData.clips["g9m"]?.get(motion)?.peakMs ?: 0) * 24f / 1000f).roundToInt() else (t.marks[k] ?: -1)

private val BREATHE_EASE = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/* ── a filmed clip ── */

/** Where a clip figure is in its life: what it shows and what it does when it plays again. */
private enum class Phase { MAIN, HELD, IDLE_LOOP, IDLE_STILL, LOOP }

/**
 * Memory pass (owner, L3.13): a decoder is held only while its clip plays on screen. Off screen or in the background,
 * and whenever the body rests (a held last frame, the pause between Yazan's / Karim's idle replays), the frame on
 * screen is kept as a plain image and the decoder is released; it is decoded again only when it has to play. A gesture
 * cut by the background plays again from its start (the platform decoder cannot seek), with the still that matches
 * its first frame until it is ready. The body is never blank and never two bodies: every swap is one step.
 */
@Composable
internal fun ClipBody(kind: String, mood: String, spec: ClipSpec, size: Dp, live: Boolean, small: Boolean, fig: FigState) {
    var media by remember { mutableStateOf<ClipMedia?>(null) }
    var kept by remember { mutableStateOf<ImageBitmap?>(null) }   // the body while no decoder is held
    var keptTall by remember { mutableFloatStateOf(0f) }
    var tall by remember { mutableFloatStateOf(spec.tallTop) }
    var phase by remember { mutableStateOf(Phase.MAIN) }
    var fail by remember { mutableStateOf(false) }
    val owned = remember { ArrayList<ClipMedia>() }
    val idle = CharMotionData.clips[kind]?.get("idle")
    fun drop(m: ClipMedia) { m.release(); owned.remove(m); ClipDiagnostics.closed(m) }
    DisposableEffect(Unit) { onDispose { owned.toList().forEach { drop(it) }; kept = null } }
    fun show(m: ClipMedia) {   // one step: the new body is already decoded
        val old = media; media = m; kept = null
        if (old != null && old !== m) drop(old)
    }
    fun keep(m: ClipMedia) {   // one step: the frame on screen stays, the decoder goes
        kept = m.snapshot(); keptTall = tall; media = null; drop(m)
    }
    suspend fun idleLoop(waitFirst: Boolean) {   // Yazan, Karim: the idle clip, again after 4–8 s
        var wait = waitFirst
        while (true) {
            if (wait) delay(4000L + Random.nextLong(4000L))
            wait = true
            val im = ClipStore.open(idle!!.file, false) ?: return
            owned += im; tall = 0f; show(im); im.setLive(true); im.play()
            im.awaitEnd()
            keep(im)
        }
    }
    LaunchedEffect(live) {
        if (!live) {   // off screen or in the background: no decoder (timers and replays stop with this coroutine)
            media?.let { m -> if (phase == Phase.MAIN) { media = null; drop(m) } else keep(m) }
            return@LaunchedEffect
        }
        when (phase) {
            Phase.MAIN -> {
                val timeout = launch { delay(2500); fig.go = true }   // a slow decode: the effects do not wait longer
                val m = ClipStore.open(spec.file, spec.end == ClipEnd.LOOP)
                timeout.cancel()
                if (m == null) { fail = true; fig.go = true; return@LaunchedEffect }
                owned += m; tall = spec.tallTop; show(m); fail = false
                m.setLive(true); m.play(); fig.go = true
                if (spec.end == ClipEnd.LOOP) { phase = Phase.LOOP; return@LaunchedEffect }
                m.awaitEnd()
                if (spec.end == ClipEnd.HOLD) { keep(m); phase = Phase.HELD; return@LaunchedEffect }
                fig.out = true   // the state's effects fade; the body cuts to idle once idle has its first frame
                if (idle == null) { phase = Phase.IDLE_STILL; kept = null; media = null; drop(m); return@LaunchedEffect }   // Leen, Salma
                phase = Phase.IDLE_LOOP
                idleLoop(waitFirst = false)
            }
            Phase.IDLE_LOOP -> idleLoop(waitFirst = false)   // back on screen: the idle replay plays at once
            Phase.LOOP -> {   // back on screen: the loop plays again
                val m = ClipStore.open(spec.file, true) ?: return@LaunchedEffect
                owned += m; tall = spec.tallTop; show(m); m.setLive(true); m.play()
            }
            Phase.HELD, Phase.IDLE_STILL -> {}
        }
    }
    val m = media
    m?.Drive()
    val breathe = phase == Phase.HELD || phase == Phase.IDLE_STILL
    val br = if (breathe && live) rememberInfiniteTransition(label = "clip-breathe").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2300, easing = BREATHE_EASE), RepeatMode.Reverse), label = "clip-breathe-k",
    ) else null
    val k = kept
    val t = if (m != null) tall else if (k != null) keptTall else 0f
    Box(
        Modifier.fillMaxSize().then(if (t > 0f) Modifier else Modifier.clipToBounds()).graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            translationY = -0.008f * this.size.height * (br?.value ?: 0f)
        },
    ) {
        when {
            phase == Phase.IDLE_STILL -> StillImage(kind, "idle", small)
            m != null -> Canvas(Modifier.fillMaxSize()) {
                m.tick.value
                val w = this.size.width
                m.draw(this, 0f, -t * w, w, w * (1f + t))
            }
            k != null -> Canvas(Modifier.fillMaxSize()) {
                val w = this.size.width
                drawImage(k, IntOffset.Zero, IntSize(k.width, k.height), IntOffset(0, (-t * w).toInt()), IntSize(w.toInt(), (w * (1f + t)).toInt()))
            }
            fail -> StillImage(kind, mood, small)
            else -> StillImage(kind, spec.startStill, small)   // never a blank figure: the still until the first frame is ready
        }
    }
}

@Composable
private fun StillImage(kind: String, mood: String, small: Boolean) {
    val name = (if (small) "chs_" else "char_") + kind + "_" + mood
    Image(painterResource(Res.allDrawableResources.getValue(name)), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
}

/* ── a motion plan on the approved poses ── */

@Composable
internal fun TrackBody(kind: String, motion0: String, plan0: PlanSpec, size: Dp, live: Boolean, small: Boolean, fig: FigState) {
    val role = CharMotionData.roles.getValue(kind)
    val layers = remember { (listOf("rest") + plan0.keys.map { it.second }.filter { it != "rest" }).distinct() }
    var motion by remember { mutableStateOf(motion0) }
    var progress by remember { mutableFloatStateOf(0f) }
    val liveNow by rememberUpdatedState(live)
    LaunchedEffect(Unit) {
        var cur = motion0
        while (true) {
            val p = CharMotionData.plans.getValue(cur); val t = CharMotionData.tracks.getValue(p.track ?: cur)
            val dur = t.n * 1000f / 24f; val loop = cur in CharMotionData.trackLoop
            motion = cur; progress = 0f; fig.go = true
            var elapsed = 0f; var last = -1L
            while (true) {
                if (!liveNow) { snapshotFlow { liveNow }.first { it }; last = -1L }   // off screen: paused
                withFrameNanos { now -> if (last >= 0) elapsed += (now - last) / 1e6f; last = now }
                progress = if (loop) (elapsed % dur) / dur else (elapsed / dur).coerceAtMost(1f)
                if (!loop && elapsed >= dur) break
            }
            val lastKey = p.keys.lastOrNull()
            if (cur == "idle" || p.track == "idle" || lastKey?.second == "rest") {   // back in idle: Yazan's idle again later
                if (cur != "idle" && p.track != "idle") fig.out = true
                delay(4000L + Random.nextLong(4000L))
                cur = "idle"
            } else break   // ends on its last pose
        }
    }
    val p = CharMotionData.plans.getValue(motion); val t = CharMotionData.tracks.getValue(p.track ?: motion)
    val shown = poseAt(t, motion, p, progress)
    val d = p.damp
    val fullH = CharMotionData.fullHeightPx[kind] ?: 720
    fun res(r: String) = if (plan0.full) "full_${kind}_${role.getValue(r)}" else (if (small) "chs_" else "char_") + kind + "_" + role.getValue(r)
    val mv = Modifier.graphicsLayer {   // .ch3-mv: translate (% of the figure box) and lean about 50 % 92 %
        val pos = progress * (t.n - 1); val i = floor(pos).toInt().coerceIn(0, t.n - 1); val j = (i + 1).coerceAtMost(t.n - 1); val f = pos - i
        fun at(a: FloatArray) = a[i] + (a[j] - a[i]) * f
        transformOrigin = TransformOrigin(0.5f, 0.92f)
        val box = this.size.width   // the .ch3-mv box is the figure's square
        translationX = at(t.x) * d / 100f * box; translationY = at(t.y) * d / 100f * box; rotationZ = at(t.r) * d
    }
    if (!plan0.full) Box(Modifier.fillMaxSize().then(mv)) {
        layers.forEach { r ->   // every pose composed (decoded ahead), exactly one visible
            Image(painterResource(Res.allDrawableResources.getValue(res(r))), null, Modifier.fillMaxSize().graphicsLayer { alpha = if (r == shown) 1f else 0f }, contentScale = ContentScale.Fit)
        }
    } else Box(Modifier.fillMaxSize().wrapContentSize(AbsoluteAlignment.TopLeft, unbounded = true)) {
        // .ch3-win: 40 % wider on each side, 45 % taller above, cut at the figure's foot line with a soft edge
        Box(
            Modifier.absoluteOffset(-size * 0.4f, -size * 0.45f).requiredSize(size * 1.8f, size * 1.45f)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.clipToBounds()
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(0.975f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
                },
        ) {
            Box(Modifier.absoluteOffset(size * 0.4f, size * 0.45f).requiredSize(size, size).then(mv)) {
                layers.forEach { r ->
                    Image(
                        painterResource(Res.allDrawableResources.getValue(res(r))), null,
                        Modifier.wrapContentSize(AbsoluteAlignment.TopLeft, unbounded = true).requiredSize(size, size * (fullH / 720f))   // its top on the figure's top
                            .graphicsLayer { alpha = if (r == shown) 1f else 0f },
                        contentScale = ContentScale.FillBounds,
                    )
                }
            }
        }
    }
}

/** The pose shown at [progress]: the keys in time order, each replacing the one before in the same frame. */
private fun poseAt(t: TrackSpec, motion: String, p: PlanSpec, progress: Float): String {
    val seq = (listOf(0 to "rest") + p.keys.map { (k, r) -> keyAt(t, motion, k) to r }.filter { it.first >= 0 }).sortedBy { it.first }
    var cur = seq[0].second
    if (seq.size > 1 && seq[1].first == 0) cur = seq[1].second
    for ((k, r) in seq) if (k > 0 && progress >= (k.toFloat() / t.n).coerceIn(0f, 1f)) cur = r
    return cur
}

