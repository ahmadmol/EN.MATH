package com.ahmadmol.enmath.l3.sec.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Stars
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.KIND_IC
import com.ahmadmol.enmath.l3.ui.PlatformBack
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.gestures.scrollBy
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/* ═══════════ the journey: one soft ground per lesson, a winding trail (done filled, the rest dashed) ═══════════ */

/** session memory of the path (module-level in the prototype: leftAt, landed, landNext) */
internal object PathMem {
    var leftAt: TimeSource.Monotonic.ValueTimeMark? = null
    var landed = false
    var landNext = false
    /** QA only: a station whose popover opens once the path is laid out (renders cannot tap) */
    var openOnLayout: String? = null
}

internal class NodeInfo(
    val s: Stn, val xp: Float, val cur: Boolean, val half: Float, val h: Dp, val sp: Special?, val leftHalf: Boolean, val deco: String?, val zc: Color,
)

internal class Pop(val s: Stn, val x: Float, val y: Float, val cur: Boolean, val half: Float, val zc: Color, val key: Int)

/** what the path knows about its own layout (the DOM measurements of mountPath / drawPath) and its live state */
internal class PathCtl(val stage: String) {
    var root: LayoutCoordinates? = null
    var body: LayoutCoordinates? = null
    val zones = HashMap<Int, LayoutCoordinates>()
    val rows = HashMap<String, LayoutCoordinates>()
    var nodes: List<NodeInfo> = emptyList()
    var density = 1f
    var ver by mutableIntStateOf(0)
    var pop by mutableStateOf<Pop?>(null)
    var closing by mutableStateOf<Pop?>(null)
    var jump by mutableStateOf(false)
    var jumpUp by mutableStateOf(false)
    var go by mutableStateOf(false)
    var anim = false
    var scr: ScrollState? = null
    private var seq = 0

    val curNode get() = nodes.firstOrNull { it.cur }

    /** the trail point of a station, in path coordinates (nodeAt) */
    fun point(n: NodeInfo): Offset? {
        val rc = rows[n.s.id] ?: return null
        val rt = root ?: return null
        if (!rc.isAttached || !rt.isAttached) return null
        val o = rt.localPositionOf(rc, Offset.Zero)
        return Offset(o.x + rc.size.width * n.xp / 100f, o.y + rc.size.height / 2f + (if (n.cur) 10f * density else 0f))
    }

    fun closePop() {
        val pp = pop ?: return
        pop = null
        closing = if (Mo.still) null else pp
    }

    fun tap(n: NodeInfo) {
        val same = pop?.s?.id == n.s.id
        closePop()
        if (!same) {
            val pt = point(n) ?: return
            pop = Pop(n.s, pt.x, pt.y, n.cur, n.half * density, n.zc, ++seq)
            EM.buzz(6)
        }
    }

    /** scrolls so that the current station sits in the middle of the body */
    suspend fun center(smooth: Boolean) {
        val s = scr ?: return
        val b = body ?: return
        val rc = curNode?.let { rows[it.s.id] } ?: return
        if (!b.isAttached || !rc.isAttached) return
        val top = b.localPositionOf(rc, Offset.Zero).y
        val target = max(0f, s.value + top - (b.size.height - rc.size.height) / 2f).roundToInt()
        if (smooth && !Mo.still) s.animateScrollTo(target, tween(420, easing = Mo.std)) else s.scrollTo(target)
    }

    /** the scroll listener of mountPath: "go to your station" and the first sight of the current station */
    fun onScroll() {
        val b = body ?: return
        val rc = curNode?.let { rows[it.s.id] } ?: return
        val rt = root ?: return
        if (!b.isAttached || !rc.isAttached || !rt.isAttached) return
        val top = b.localPositionOf(rc, Offset.Zero).y
        val bot = top + rc.size.height
        val bh = b.size.height.toFloat()
        val m = 12f * density
        val above = bot < m
        val below = top > bh - m
        val pt = b.localPositionOf(rt, Offset.Zero).y
        jump = (above || below) && pt < bh * .5f
        jumpUp = above
        val vis = (min(bot, bh) - max(top, 0f)) / rc.size.height.coerceAtLeast(1)
        if (vis >= .5f) go = true
    }
}

private val E_SOFT = Mo.soft
private val E_STD = Mo.std
private val E_DEC = Mo.dec
private val E_INOUT = CubicBezierEasing(.42f, 0f, .58f, 1f)

/** the path (or, at large text, the same stations as a list) */
@Composable
internal fun Journey(stage: String, ctl: PathCtl) {
    if (fsLarge) { PathList(stage); return }
    val c = L3.c
    val bac = stage == "bac"
    val dens = LocalDensity.current.density
    ctl.density = dens
    val sign = if (EM.st.lang == "ar") -1f else 1f
    val secs = D["path"][stage]["sections"].list
    // the layout of every station (pathHTML)
    val zonesNodes = remember(stage, EM.st.lang) {
        var i = 0
        val deco = listOf("books", "calculator", "geoset", "notebook")
        secs.mapIndexed { si, sec ->
            val sts = sec["stations"].list.map { Stn(it, sec, si) }
            val decoAt = if (bac) -1 else sts.withIndex().indexOfFirst { (k, s) -> k >= 1 && s.state != "CURRENT" && SPECIAL[s.kind] == null }
            sts.mapIndexed { k, s ->
                val o = sin(i * .95 + .4) * .6
                val x = ((50 + sign * o * 30) * 100).roundToInt() / 100f
                val cur = s.state == "CURRENT"
                val sp = SPECIAL[s.kind]
                val half = if (cur) 42f else if (sp != null) (sp.size / 2f).roundToInt().toFloat() else 32f
                val h = if (cur) 160.dp else if (s.kind == "MILESTONE") 136.dp else if (sp != null) 112.dp else 104.dp
                i++
                NodeInfo(s, x, cur, half, h, sp, x < 50f, if (k == decoAt) deco[si % deco.size] else null, zoneColor(stage, si))
            }
        }
    }
    ctl.nodes = zonesNodes.flatten()
    // mountPath: the trail fill and the station pop play once the current station is on screen
    val calm = Mo.still
    remember {
        val fresh = PathMem.leftAt?.let { it.elapsedNow() > 1500.milliseconds } ?: true
        ctl.anim = fresh && !calm
        if (!ctl.anim) ctl.go = true
        0
    }
    DisposableEffect(Unit) { onDispose { PathMem.leftAt = TimeSource.Monotonic.markNow() } }
    LaunchedEffect(Unit) {
        if (!EM.st.static && (!PathMem.landed || PathMem.landNext)) {
            PathMem.landed = true; PathMem.landNext = false
            delay(if (calm) 0 else 480)
            ctl.center(true)
        }
    }
    LaunchedEffect(Unit) {
        snapshotFlow { (ctl.scr?.value ?: 0) to ctl.ver }.collect {
            ctl.onScroll()
            PathMem.openOnLayout?.let { id -> ctl.nodes.firstOrNull { it.s.id == id }?.takeIf { ctl.point(it) != null }?.let { PathMem.openOnLayout = null; ctl.tap(it) } }
        }
    }
    // the clock of the arrival: comet 150 → 1300, pop 1150 → 1830 (bac 1100 → 1660), burst 1200 → 1960, bob from 1900
    val clock = remember { Animatable(if (ctl.anim) 0f else 4000f) }
    LaunchedEffect(ctl.go) { if (ctl.anim && ctl.go) clock.animateTo(2000f, tween(2000, easing = LinearEasing)) }
    PlatformBack(enabled = ctl.pop != null) { ctl.closePop() }

    Box(
        Modifier.fillMaxWidth()
            .onPlaced { ctl.root = it }
            .onSizeChanged { ctl.ver++ }
            .drawBehind {
                @Suppress("UNUSED_VARIABLE") val v = ctl.ver
                val rt = ctl.root ?: return@drawBehind
                if (!rt.isAttached) return@drawBehind
                // the grounds of the lessons
                zonesNodes.forEachIndexed { si, zn ->
                    val zc = ctl.zones[si] ?: return@forEachIndexed
                    if (!zc.isAttached) return@forEachIndexed
                    val o = rt.localPositionOf(zc, Offset.Zero)
                    val open = zn.any { it.s.state != "LOCKED" }
                    drawZone(o, Size(zc.size.width.toFloat(), zc.size.height.toFloat()), zoneColor(stage, si), open, bac, c.bg, c.line, layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl)
                }
                // the trail
                val pts = ctl.nodes.mapNotNull { ctl.point(it) }
                if (pts.size == ctl.nodes.size && pts.size >= 2) drawTrail(pts, ctl.nodes.indexOfFirst { it.cur }, bac, c, cometT(clock.value))
            },
    ) {
        Column(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(4.dp))
            zonesNodes.forEachIndexed { si, zn -> Zone(stage, si, secs[si], zn, ctl, clock) }
            Spacer(Modifier.height(40.dp))
        }
        ctl.closing?.let { pp -> key(pp.key) { PopLayer(ctl, pp, out = true) } }
        ctl.pop?.let { pp -> key(pp.key) { PopLayer(ctl, pp, out = false) } }
    }
}

/** the comet: the head position and alpha along the walked trail (null = not drawn) */
private fun cometT(t: Float): Pair<Float, Float>? {
    val k = (t - 150f) / 1150f
    if (k <= 0f || k >= 1f) return null
    return if (k < .88f) E_SOFT.transform(k / .88f) to 1f else 1f to 1f - E_SOFT.transform((k - .88f) / .12f)
}

private fun DrawScope.drawZone(o: Offset, sz: Size, zc: Color, open: Boolean, bac: Boolean, bg: Color, line: Color, rtl: Boolean) {
    val rr = 28f * density
    val path = Path().apply { addRoundRect(RoundRect(o.x, o.y, o.x + sz.width, o.y + sz.height, CornerRadius(rr))) }
    if (bac) {
        drawPath(path, mix(zc, .05f, bg))
    } else if (open) {
        drawPath(path, Brush.verticalGradient(0f to mix(zc, .09f, bg), .58f to mix(zc, .03f, bg), 1f to mix(zc, .06f, bg), startY = o.y, endY = o.y + sz.height))
    } else {
        drawPath(path, Brush.verticalGradient(0f to mix(zc, .06f, bg), 1f to mix(zc, .02f, bg), startY = o.y, endY = o.y + sz.height))
    }
    if (!bac) clipPath(path) {
        val a = if (open) 1f else .45f
        val col = mix(zc, .14f)
        ellipseGlow(Offset(o.x + sz.width * (if (rtl) .12f else .88f), o.y), sz.width * .8f, sz.height * .42f, 0f to col.copy(alpha = col.alpha * a), .72f to Color.Transparent)
    }
    val ring = if (bac) mix(zc, .12f, line) else mix(zc, if (open) .14f else .09f)
    val w = 1f * density
    drawRoundRect(ring, Offset(o.x + w / 2, o.y + w / 2), Size(sz.width - w, sz.height - w), CornerRadius(rr - w / 2), style = Stroke(w))
}

/** drawPath: a soft road under everything, the walked part filled, the rest dashed */
private fun DrawScope.drawTrail(pts: List<Offset>, curIdx: Int, bac: Boolean, c: com.ahmadmol.enmath.l3.core.L3Colors, comet: Pair<Float, Float>?) {
    val end = if (curIdx < 0) pts.size - 1 else curIdx
    fun run(from: Int, to: Int): Path {
        val p = Path(); p.moveTo(pts[from].x, pts[from].y)
        for (k in from + 1..to) { val a = pts[k - 1]; val b = pts[k]; val dy = (b.y - a.y) / 2; p.cubicTo(a.x, a.y + dy, b.x, b.y - dy, b.x, b.y) }
        return p
    }
    val d = density
    drawPath(run(0, pts.size - 1), mix(c.pri, .09f), style = Stroke((if (bac) 12f else 18f) * d, cap = StrokeCap.Round))
    if (end < pts.size - 1) drawPath(run(end, pts.size - 1), mix(c.ink3, .46f), style = Stroke(3.5f * d, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f * d, 10f * d))))
    if (end > 0) {
        val done = run(0, end)
        drawPath(done, c.pri, alpha = .92f, style = Stroke((if (bac) 4f else 6f) * d, cap = StrokeCap.Round))
        if (!bac) translate(-1f * d, -1.5f * d) { drawPath(done, Color.White.copy(alpha = if (c.dark) .18f else .38f), style = Stroke(1.6f * d, cap = StrokeCap.Round)) }
        if (comet != null) {
            val (head, a) = comet
            val pm = PathMeasure(); pm.setPath(done, false)
            val len = pm.length
            val seg = Path()
            if (pm.getSegment(max(0f, head - .16f) * len, min(1f, head) * len, seg, true)) {
                val w = (if (bac) 3f else 4f) * d
                drawPath(seg, c.pri.copy(alpha = .35f * a), style = Stroke(w + 6f * d, cap = StrokeCap.Round))
                drawPath(seg, c.pri.copy(alpha = .25f * a), style = Stroke(w + 3f * d, cap = StrokeCap.Round))
                drawPath(seg, Color.White.copy(alpha = .95f * a), style = Stroke(w, cap = StrokeCap.Round))
            }
        }
    }
}

/* ── a lesson zone: its header and its stations ── */

@Composable
private fun Zone(stage: String, si: Int, sec: com.ahmadmol.enmath.l3.core.J, zn: List<NodeInfo>, ctl: PathCtl, clock: Animatable<Float, *>) {
    val c = L3.c
    val bac = stage == "bac"
    val zc = zoneColor(stage, si)
    val done = zn.count { isDone(it.s) }
    val all = zn.size
    val allDone = done == all
    val mins = zn.sumOf { it.s.min }
    Column(
        Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp).fillMaxWidth()
            .onPlaced { if (ctl.zones[si] !== it) { ctl.zones[si] = it; ctl.ver++ } }
            .padding(bottom = 8.dp),
    ) {
        // .hm-zh
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                val sh = r(16.dp)
                Column(
                    Modifier.align(Alignment.CenterStart).graphicsLayer { alpha = if (allDone) .8f else 1f }
                        .elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, mix(zc, .18f, c.line), sh).padding(horizontal = 15.dp, vertical = 7.dp),
                ) {
                    Ovl("${EM.t("بحث", "Lesson")} ${n(si + 1)}${if (bac && mins > 0) " · ${n(mins)} ${EM.t("د", "min")}" else ""}", line = 1.25f)
                    Tx(EM.T(sec), style = ts(13f, 600, 1.3f))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    zn.forEach { nd -> Diamond(8.dp, when (nd.s.state) { "MASTERED" -> c.gold; "COMPLETED" -> c.pri; else -> mix(c.ink3, .22f) }) }
                }
                Tx(ltr("$done/$all"), style = ts(12f, 600, 1f, L3.f.latin), color = c.ink2)
            }
            Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                Ill(if (allDone) "badge" else "gift", 34.dp, if (allDone) Modifier else Modifier.gray(.35f, .75f))
            }
        }
        zn.forEach { nd -> StationRow(stage, nd, ctl, clock) }
    }
}

@Composable
private fun StationRow(stage: String, nd: NodeInfo, ctl: PathCtl, clock: Animatable<Float, *>) {
    val c = L3.c
    val s = nd.s
    val bac = stage == "bac"
    val K = kindName(s.kind)
    val cy0 = nd.h / 2
    val cy = cy0 + if (nd.cur) 10.dp else 0.dp
    val open = ctl.pop?.s?.id == s.id
    BoxWithConstraints(Modifier.fillMaxWidth().height(nd.h).onPlaced { if (ctl.rows[s.id] !== it) { ctl.rows[s.id] = it; ctl.ver++ } }, contentAlignment = AbsoluteAlignment.TopLeft) {
        val W = maxWidth
        val x = W * (nd.xp / 100f)
        val half = nd.half.dp
        // label (.pn-l): physical sides, as the prototype positions them
        val lx: Dp; val lw: Dp
        if (nd.leftHalf) { lx = x + half + 14.dp; lw = W - 12.dp - lx } else { lx = 12.dp; lw = x - half - 14.dp - 12.dp }
        Box(
            Modifier.absoluteOffset(x = lx).width(lw.coerceAtLeast(0.dp)).fillMaxHeight()
                .clickable(remember { MutableInteractionSource() }, null) { ctl.tap(nd) },
            contentAlignment = Alignment.CenterStart,
        ) {
            Column(Modifier.fillMaxWidth().offset(y = if (nd.cur) 10.dp else 0.dp)) {
                val al = if (nd.leftHalf) TextAlign.Left else TextAlign.Right
                val locked = s.state == "LOCKED"
                Tx(s.title, Modifier.fillMaxWidth(), style = ts(if (nd.cur) 16f else 14f, if (locked) 500 else 600, 1.35f), color = if (locked) c.ink2 else c.ink, align = al)
                val sub = when {
                    nd.cur -> "{cp bb|${EM.t("أنت هنا", "You are here")}} · $K${if (s.min > 0) " · ${n(s.min)} ${EM.t("د", "min")}" else ""}${if (bac && s.gain != 0) " · ${sgn(s.gain, "%")} ${EM.t("جاهزية", "readiness")}" else ""}"
                    locked -> K
                    s.score != null -> "$K · ${n(s.score!!)}"
                    s.state == "REVIEW_DUE" -> EM.t("حان وقت المراجعة", "Review due")
                    else -> "$K${if (s.min > 0) " · ${n(s.min)} ${EM.t("د", "min")}" else ""}"
                }
                Tx(sub, Modifier.fillMaxWidth().padding(top = 2.dp), style = ts(12f, 500, 1.55f), color = c.ink3, align = al)
                s.stars?.let { Stars(it, 16.dp, Modifier.align(if (nd.leftHalf) AbsoluteAlignment.Left else AbsoluteAlignment.Right).padding(top = 3.dp)) }
            }
        }
        // the companion beside the current station (.pn-cmp)
        if (nd.cur && EM.st.presence[stage] == "full") {
            val cw: Dp; val cx: Dp
            if (nd.leftHalf) { cw = minOf(78.dp, x - half - 10.dp); cx = x - half - 6.dp - cw } else { cw = minOf(78.dp, W - x - half - 10.dp); cx = x + half + 6.dp }
            if (cw > 0.dp) Shadowed(8.dp, 8.dp, .14f, Modifier.absoluteOffset(cx, cy - cw * .6f).size(cw)) {
                Char(EM.st.avatar[stage] ?: "g9f", "wave", cw, "half")
            }
        }
        // a desk object beside a station (.pn-deco)
        if (nd.deco != null) {
            val dx = if (nd.leftHalf) x - half - 12.dp - 50.dp else x + half + 12.dp
            Box(Modifier.absoluteOffset(dx, cy0 - 25.dp).size(50.dp).graphicsLayer { alpha = .9f }, contentAlignment = Alignment.Center) {
                Shadowed(6.dp, 6.dp, .12f) { Ill(nd.deco, 46.dp) }
            }
        }
        // the station (.pn-t > .hm-bob)
        val sz = if (nd.sp != null) nd.sp.size.dp else if (nd.cur) 84.dp else 64.dp
        Box(Modifier.absoluteOffset(x - sz / 2, cy - sz / 2).size(sz)) {
            Bob(nd, ctl, clock, bac) {
                if (nd.cur) Bubble(if ((s.progress ?: 0f) > 0f) EM.t("تابع", "Continue") else EM.t("ابدأ", "Start"), Modifier.align(Alignment.TopCenter).above(18.dp))
                if (nd.sp != null) SpecialNode(s, nd.sp, open) { ctl.tap(nd) }
                else HTile(s.state, s.kind, progress = s.progress, pressScale = .93f, lift = open, haloT = haloValue()) { ctl.tap(nd) }
            }
        }
    }
}

/** the halo breathing of the current tile (2.8 s), null when still */
@Composable
private fun haloValue(): (() -> Float)? {
    if (Mo.still) return null
    val inf = rememberInfiniteTransition(label = "halo")
    val v = inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = E_SOFT), RepeatMode.Reverse), label = "hv")
    return remember(v) { { v.value } }  // a lambda: the tile reads it in graphicsLayer, so the halo never recomposes the path
}

/** .hm-bob: the current station's bob, its arrival pop and burst */
@Composable
private fun BoxScope.Bob(nd: NodeInfo, ctl: PathCtl, clock: Animatable<Float, *>, bac: Boolean, content: @Composable BoxScope.() -> Unit) {
    if (!nd.cur || Mo.still) { Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center, content = content); return }
    val c = L3.c
    val anim = ctl.anim
    val bobOn by remember { derivedStateOf { !bac && (!anim || clock.value >= 1900f) } }
    val bob = if (bobOn) bobValue() else null  // read in graphicsLayer below, not here: no recomposition per frame
    Box(
        Modifier.matchParentSize().graphicsLayer {
            // the pop (g9 680 ms at 1150, bac 560 ms at 1100), keyframes 1 → 1.16 → .97 → 1
            val ps = if (!anim) 1f else {
                val t0 = if (bac) 1100f else 1150f
                val dur = if (bac) 560f else 680f
                val k = ((clock.value - t0) / dur).coerceIn(0f, 1f)
                when {
                    k <= 0f || k >= 1f -> 1f
                    k < .35f -> 1f + .16f * E_STD.transform(k / .35f)
                    k < .68f -> 1.16f - .19f * E_STD.transform((k - .35f) / .33f)
                    else -> .97f + .03f * E_STD.transform((k - .68f) / .32f)
                }
            }
            translationY = (bob?.value ?: 0f) * density; scaleX = ps; scaleY = ps
        },
        contentAlignment = Alignment.Center,
    ) {
        // the burst ring (inset −16, 3 px, 760 ms at 1200)
        if (anim) Canvas(Modifier.requiredSize(nd.half.dp * 2 + 32.dp)) {
            val k = (clock.value - 1200f) / 760f
            if (k > 0f && k < 1f) {
                val e = E_DEC.transform(k)
                val w = 3.dp.toPx()
                val sc = .75f + .8f * e
                drawCircle(c.pri.copy(alpha = .75f * (1f - e)), (size.width / 2 - w / 2) * sc, style = Stroke(w * sc))
            }
        }
        content()
    }
}

@Composable
private fun bobValue(): State<Float> {
    val inf = rememberInfiniteTransition(label = "bob")
    return inf.animateFloat(0f, -5f, infiniteRepeatable(tween(1300, easing = E_INOUT), RepeatMode.Reverse), label = "bobv")
}

/** .hm-bub: "Continue" / "Start" above the current station */
@Composable
private fun Bubble(text: String, modifier: Modifier = Modifier) {
    val c = L3.c
    val sh = r(14.dp)
    Box(
        modifier.dropShadow(sh, Shadow(radius = 18.dp, spread = (-10).dp, offset = DpOffset(0.dp, 10.dp), color = Color(16, 20, 30).copy(alpha = .4f)))
            .background(c.surface, sh)
            .drawWithContent {
                drawContent()
                // the tail: a rotated square with its outline on the two lower edges
                val cx = size.width / 2; val cyy = size.height - 1f * density
                val hd = 5.5f * 1.4142f * density
                fun diamond(dy: Float) = Path().apply {
                    moveTo(cx, cyy - hd + dy); lineTo(cx + hd, cyy + dy); lineTo(cx + 1.5f * density, cyy + hd - 1.5f * density + dy)
                    quadraticTo(cx, cyy + hd + dy, cx - 1.5f * density, cyy + hd - 1.5f * density + dy); lineTo(cx - hd, cyy + dy); close()
                }
                drawPath(diamond(2.12f * density), mix(c.pri, .32f))
                drawPath(diamond(0f), c.surface)
            }
            .innerShadow(sh, Shadow(radius = 0.dp, spread = 1.5.dp, color = mix(c.pri, .32f)))
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) { Tx(text, style = ts(13f, 700, 1.15f), color = c.pri, maxLines = 1, softWrap = false) }
}

/** .hm-sp: games, unit tests and the unit trophy are objects on the trail */
@Composable
private fun SpecialNode(s: Stn, sp: Special, open: Boolean, onClick: () -> Unit) {
    val c = L3.c
    val st = ST_CLS[s.state] ?: "available"
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) .93f else if (open) 1.05f else 1f, tween(if (pressed) 90 else Mo.md, easing = if (pressed) Mo.std else Mo.spring2), label = "spsc")
    val ty by animateFloatAsState(if (pressed) 3f else if (open) -2f else 0f, tween(if (pressed) 90 else Mo.md, easing = Mo.spring2), label = "spty")
    val sz = sp.size.dp
    val ms = s.kind == "MILESTONE"
    Box(
        Modifier.size(sz).graphicsLayer { scaleX = sc; scaleY = sc; translationY = ty * density }
            .clickable(src, null) { EM.buzz(6); onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.requiredSize(sz + 20.dp)) {
            if (st == "available" || st == "current") drawCircle(Brush.radialGradient(listOf(mix(c.pri, .16f), Color.Transparent)))
            // .pl: the soft ground shadow under the object
            val o = 10.dp.toPx()
            val w = sz.toPx() * (if (ms) 1.12f else .92f)
            val h = (if (ms) 24.dp else 20.dp).toPx()
            val cx = size.width / 2
            val bottom = o + sz.toPx() + 7.dp.toPx()
            ellipseGlow(Offset(cx, bottom - h / 2), w / 2, h / 2, 0f to (if (ms) mix(c.gold, .46f) else mix(c.pri, .3f)), 1f to Color.Transparent)
        }
        if (st == "locked") Ill(sp.art, sz, Modifier.gray(.8f, .6f))
        else Shadowed(8.dp, 8.dp, .16f) { Ill(sp.art, sz) }
        val badge = mapOf("locked" to "lock", "completed" to "check", "mastered" to "star", "review" to "refresh")[st]
        if (badge != null) {
            val (bg, fg) = when (st) { "completed" -> c.pri to c.onPri; "mastered" -> c.gold to c.surface; "review" -> c.acc to c.onAcc; else -> c.surface to c.ink2 }
            RoundBadge(badge, bg, fg, if (st == "locked") c.line2 else null, Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 2.dp))
        }
    }
}

/* ── the popover anchored to a station ── */

private class PopGeo { var ax = 0f; var dn = false; var top = 0; var h = 0 }

@Composable
private fun BoxScope.PopLayer(ctl: PathCtl, pp: Pop, out: Boolean) {
    val geo = remember { PopGeo() }
    val inA = remember { Animatable(if (Mo.still) 1f else 0f) }
    val outA = remember { Animatable(0f) }
    LaunchedEffect(out) {
        if (!out) inA.animateTo(1f, tween(Mo.d(360, 0), easing = Mo.spring2))
        else { outA.animateTo(1f, tween(Mo.d(140, 0), easing = Mo.acc)); if (ctl.closing?.key == pp.key) ctl.closing = null }
    }
    // keep the whole card on screen
    LaunchedEffect(Unit) {
        if (out) return@LaunchedEffect
        delay(16)
        val b = ctl.body ?: return@LaunchedEffect
        val rt = ctl.root ?: return@LaunchedEffect
        if (!b.isAttached || !rt.isAttached) return@LaunchedEffect
        val top = b.localPositionOf(rt, Offset.Zero).y + geo.top
        val bot = top + geo.h
        val bh = b.size.height
        val m = 16f * ctl.density
        var dy = 0f
        if (bot > bh - m) dy = bot - bh + m
        if (top - dy < m) dy = top - m
        if (kotlin.math.abs(dy) > 1f) ctl.scr?.let { if (Mo.still) it.scrollBy(dy) else it.animateScrollBy(dy, tween(320, easing = Mo.std)) }
    }
    Layout(content = { PopCard(pp, geo, ctl) }, modifier = Modifier.matchParentSize()) { ms, cs ->
        val W = cs.maxWidth; val H = cs.maxHeight
        val pw = min(320.dp.roundToPx(), W - 24.dp.roundToPx())
        val pl = ms[0].measure(Constraints.fixedWidth(pw))
        val h = pl.height
        val reach = pp.half + (if (pp.cur) 12.dp.toPx() else 6.dp.toPx())
        val g = 14.dp.toPx()
        val left = max(12.dp.toPx(), min(W - 12.dp.toPx() - pw, pp.x - pw / 2f))
        val below = pp.y + reach + g + h <= H + 24.dp.toPx() || pp.y - reach - g - h < 0
        val top = if (below) pp.y + reach + g else pp.y - reach - g - h
        geo.ax = max(22.dp.toPx(), min(pw - 22.dp.toPx(), pp.x - left)); geo.dn = !below; geo.top = top.roundToInt(); geo.h = h
        layout(W, H) {
            pl.placeWithLayer(left.roundToInt(), top.roundToInt()) {
                transformOrigin = TransformOrigin(geo.ax / pw, if (geo.dn) (h + 10.dp.toPx()) / h else -10.dp.toPx() / h)
                if (out) { val e = outA.value; alpha = 1f - e; scaleX = 1f - .06f * e; scaleY = scaleX }
                else { val e = inA.value; alpha = e.coerceIn(0f, 1f); scaleX = .88f + .12f * e; scaleY = scaleX; translationY = (if (geo.dn) 6f else -6f) * density * (1f - e) }
            }
        }
    }
}

@Composable
private fun PopCard(pp: Pop, geo: PopGeo, ctl: PathCtl) {
    val c = L3.c
    val s = pp.s
    val st = s.state
    val locked = st == "LOCKED"
    val sp = SPECIAL[s.kind]
    val tg = stationTarget(s)
    val sh = r(22.dp)
    val lineC = if (c.dark) c.line2 else c.line
    var m = Modifier as Modifier
    m = if (c.dark) m.dropShadow(sh, Shadow(radius = 48.dp, spread = (-12).dp, offset = DpOffset(0.dp, 24.dp), color = Color.Black.copy(alpha = .75f)))
    else m.dropShadow(sh, Shadow(radius = 44.dp, spread = (-16).dp, offset = DpOffset(0.dp, 24.dp), color = Color(16, 20, 30).copy(alpha = .38f)))
        .dropShadow(sh, Shadow(radius = 8.dp, offset = DpOffset(0.dp, 3.dp), color = Color(16, 20, 30).copy(alpha = .07f)))
    Column(
        m.background(c.surface, sh).hl(sh, c)
            .drawWithContent {
                drawContent()
                // the arrow toward the station
                val d = density
                val cx = geo.ax - .5f * d
                val hd = 7.5f * 1.4142f * d
                val dn = geo.dn
                val cyy = if (dn) size.height + .5f * d else -.5f * d
                fun arrow(dy: Float) = Path().apply {
                    if (!dn) { moveTo(cx - hd, cyy + dy); lineTo(cx - 2f * d, cyy - hd + 2f * d + dy); quadraticTo(cx, cyy - hd + dy, cx + 2f * d, cyy - hd + 2f * d + dy); lineTo(cx + hd, cyy + dy); lineTo(cx, cyy + hd + dy); close() }
                    else { moveTo(cx - hd, cyy + dy); lineTo(cx - 2f * d, cyy + hd - 2f * d + dy); quadraticTo(cx, cyy + hd + dy, cx + 2f * d, cyy + hd - 2f * d + dy); lineTo(cx + hd, cyy + dy); lineTo(cx, cyy - hd + dy); close() }
                }
                drawPath(arrow(if (dn) 1.41f * d else -1.41f * d), lineC)
                drawPath(arrow(0f), c.surface)
            }
            .border(1.dp, lineC, sh)
            .pointerInput(Unit) { awaitEachGesture { val dn = awaitFirstDown(); dn.consume(); waitForUpOrCancellation()?.consume() } }
            .padding(15.dp),
    ) {
        // .hd
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val ash = r(17.dp)
            Box(
                Modifier.size(54.dp).clip(ash).drawBehind { drawRect(farRadial(size, .4f, .3f, 0f to c.surface, 1f to mix(pp.zc, .24f, c.surface))) }
                    .border(1.dp, mix(pp.zc, .18f), ash),
                contentAlignment = Alignment.Center,
            ) { Ill(sp?.art ?: KIND_ILL[s.kind] ?: "book", 46.dp, if (locked) Modifier.gray(.8f, .65f) else Modifier) }
            Column(Modifier.weight(1f)) {
                Tx("${kindName(s.kind)} · ${EM.t("بحث", "Lesson")} ${n(s.si + 1)}", style = ts(12f, 600, 1.3f), color = c.ink3)
                Tx(s.title, Modifier.padding(top = 1.dp), style = ts(17f, 600, 1.3f, L3.f.display))
            }
        }
        // .mt
        FlowRow(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val tagCls = when (st) { "LOCKED" -> ""; "MASTERED" -> "gold"; "REVIEW_DUE" -> "acc"; "CURRENT" -> "pri"; "COMPLETED" -> "ok"; else -> "line" }
            val tagIc = mapOf("LOCKED" to "lock", "MASTERED" to "star", "COMPLETED" to "check", "REVIEW_DUE" to "refresh")[st]
            HTag("${stateName(st)}${if (s.score != null) " · ${n(s.score!!)}" else ""}", tagCls, tagIc, h = 28.dp, pill = true, padH = 10.dp)
            val pm = ts(12f, 600, 1f)
            s.stars?.let { Box(Modifier.heightIn(min = 28.dp), contentAlignment = Alignment.Center) { Stars(it, 20.dp) } }
            if (s.min > 0) ArtPill(28.dp, c.surface2, 6.dp, 10.dp, 4.dp, listOf(n(s.min), EM.t("د", "min")), pm, c.ink) { Ic("clock", size = 16.dp, color = c.ink2) }
            if (s.kind == "MILESTONE") ArtPill(28.dp, c.surface2, 6.dp, 10.dp, 4.dp, listOf(EM.t("مكافأة الوحدة", "Unit reward")), pm, c.ink) { Ill("gift", 18.dp) }
            else {
                val (xp, gem) = if (EM.progress != null) com.ahmadmol.enmath.l3.core.stationReward(s.kind) else (if (s.kind == "UNIT_TEST") 40 else 10) to (if (s.kind == "PRACTICE") 5 else 10)
                if (xp != null) ArtPill(28.dp, c.surface2, 6.dp, 10.dp, 4.dp, listOf(sgn(xp, " XP")), pm, c.ink) { Ill("star", 18.dp) }
                if (gem != null) ArtPill(28.dp, c.surface2, 6.dp, 10.dp, 4.dp, listOf(sgn(gem)), pm, c.ink) { Ill("gem", 18.dp) }
            }
        }
        // the note
        @Composable fun why(icon: String, text: String, bg: Color, fg: Color, ic: Color = fg) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp).clip(r(14.dp)).background(bg).padding(horizontal = 12.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Ic(icon, Modifier.padding(top = 2.dp), size = 16.dp, color = ic)
                Tx(text, Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.5.em), color = fg)
            }
        }
        when {
            locked -> why("lock", EM.T(s.why).ifEmpty {
                if (s.kind == "MILESTONE") EM.t("تُفتح بعد اختبار الوحدة، وفيها كأس الوحدة.", "Opens after the unit test, with the unit trophy.")
                else EM.t("تُفتح عندما تكمل المحطة التي قبلها.", "Opens when you finish the station before it.")
            }, c.surface2, c.ink2)
            s.again != null -> why("target", s.again!!, c.accCont, c.onAccCont)
            st == "REVIEW_DUE" -> why("refresh", EM.t("مرّت 7 أيام على آخر تدريب. مراجعة قصيرة تثبّت المهارة قبل أن تنساها.", "7 days since you practised. A short review locks it in before it fades."), c.accCont, c.onAccCont)
            st == "MASTERED" -> why("star", EM.t("أتقنت هذه المهارة. تظهر مراجعة قصيرة بعد 14 يومًا.", "Mastered. A short review appears in 14 days."), c.goldCont, c.ink)
            (s.progress ?: 0f) > 0f -> Column(Modifier.padding(top = 12.dp)) {
                HBar(s.progress!!, h = 4.dp)
                Tx("${pct((s.progress!! * 100).roundToInt())} ${EM.t("محفوظ. تكمل من حيث توقفت.", "saved. You continue where you stopped.")}", Modifier.padding(top = 5.dp), style = L3.t.micro, color = c.ink2)
            }
        }
        // .acts
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val canTest = s.kind in listOf("LEARN", "PRACTICE", "CHALLENGE", "QUIZ")
            val bm = Modifier.weight(1f)
            fun go(id: String, pa: Map<String, Any?>) { ctl.closePop(); EM.go(id, pa) }
            when {
                locked && canTest -> PBtn(EM.t("اختبر نفسك لتتخطى", "Test out"), bm, kind = "ton", h = 48.dp, padH = 16.dp, block = true, icon = "bolt") { go("testout", p("sid" to s.id)) }
                locked -> PBtn(EM.t("حسنًا", "OK"), bm, kind = "ton", h = 48.dp, padH = 16.dp, block = true) { ctl.closePop() }
                st == "MASTERED" -> PBtn(EM.t("تدرّب مرة أخرى", "Practise again"), bm, h = 48.dp, padH = 16.dp, block = true, icon = "refresh") { go("lesson", p("sid" to s.id)) }
                st == "COMPLETED" -> PBtn(EM.t("أعد المحطة", "Redo station"), bm, h = 48.dp, padH = 16.dp, block = true, icon = "refresh") { go(tg.first, tg.second) }
                st == "REVIEW_DUE" -> PBtn(EM.t("ابدأ المراجعة", "Start review"), bm, h = 48.dp, padH = 16.dp, block = true, icon = "play") { go("smart-review", emptyMap()) }
                else -> PBtn(verb(s), bm, h = 48.dp, padH = 16.dp, block = true, icon = "play") { go(tg.first, tg.second) }
            }
            Row(
                Modifier.heightIn(min = 44.dp).clip(r(12.dp)).clickable { ctl.closePop(); EM.open("station", p("id" to s.id)) }.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(EM.t("التفاصيل", "Details"), style = ts(13f, 600, 1f), color = c.pri, maxLines = 1, softWrap = false)
                Ic("chevF", size = 18.dp, color = c.pri)
            }
        }
    }
}

private fun verb(s: Stn): String =
    if (s.state == "CURRENT" || s.state == "IN_PROGRESS") (if ((s.progress ?: 0f) > 0f) EM.t("تابع", "Continue") else EM.t("ابدأ", "Start"))
    else when (s.kind) {
        "PRACTICE" -> EM.t("تدرّب", "Practise"); "GAME" -> EM.t("العب", "Play"); "FIX" -> EM.t("ابدأ الإصلاح", "Start fixing")
        "QUIZ" -> EM.t("ابدأ الاختبار", "Start the quiz"); "UNIT_TEST" -> EM.t("ابدأ الاختبار", "Start the test"); "MILESTONE" -> EM.t("افتح المكافأة", "Open the reward")
        "REVIEW" -> EM.t("ابدأ المراجعة", "Start review"); else -> EM.t("ابدأ", "Start")
    }

/** closes the popover on a tap that nothing else took (the root click handler of mountPath) */
internal fun Modifier.closesPop(ctl: PathCtl): Modifier = pointerInput(ctl) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        // a tap that a station, a button or the card took is not ours; a scroll cancels
        val up = waitForUpOrCancellation(PointerEventPass.Final)
        if (up != null && !up.isConsumed && ctl.pop != null) ctl.closePop()
    }
}

/** floating "go to your station" (shown while the current station is out of view, hidden while a popover is open) */
@Composable
internal fun BoxScope.JumpBtn(ctl: PathCtl) {
    val c = L3.c
    val scope = rememberCoroutineScope()
    val show = ctl.jump && ctl.pop == null
    AnimatedVisibility(
        show, Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        enter = fadeIn(tween(Mo.lg, easing = Mo.dec)) + scaleIn(tween(Mo.lg, easing = Mo.spring2), initialScale = .9f) + slideInVertically(tween(Mo.lg, easing = Mo.spring2)) { (12 * ctl.density).roundToInt() },
        exit = fadeOut(tween(0)),
    ) {
      // the path fades out under the pill (no pointer input here: scrolling and taps pass through to the path)
      Box(
          Modifier.fillMaxWidth().height(92.dp).background(Brush.verticalGradient(0f to c.bg.copy(alpha = 0f), .55f to c.bg.copy(alpha = .9f), 1f to c.bg)),
          contentAlignment = Alignment.BottomCenter,
      ) {
        Row(
            Modifier.padding(bottom = 17.dp).height(44.dp)
                .dropShadow(RoundedCornerShape(22.dp), Shadow(radius = 24.dp, spread = (-10).dp, offset = DpOffset(0.dp, 12.dp), color = Color(16, 20, 30).copy(alpha = .5f)))
                .clip(RoundedCornerShape(22.dp)).background(c.ink)
                .clickable { scope.launch { ctl.center(true) } }
                .padding(start = 12.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ic(if (ctl.jumpUp) "up" else "down", size = 18.dp, color = c.inkInv)
            Tx(EM.t("اذهب إلى محطتك", "Go to your station"), style = ts(13f, 600, 1.3f, L3.t.bodyFam), color = c.inkInv, maxLines = 1, softWrap = false)
        }
      }
    }
}

