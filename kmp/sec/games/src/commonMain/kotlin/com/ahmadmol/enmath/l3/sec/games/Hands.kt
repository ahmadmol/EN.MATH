package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.press
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/*
 * The hands-on games (specs/games.md): the student moves the thing itself (a car, an operation, a plank, an arm, digits, links, a ball,
 * a formula) and no option can be tapped to win. A miss gives a hint and costs points, never the game; after two misses the answer
 * can be shown. The site's own rounds stay in the demo ([Play]).
 */

private fun t(ar: String, en: String) = EM.t(ar, en)
private val R16 = RoundedCornerShape(16.dp)

/** one round as it is played: [pts] is set when it is over (0 = the answer was shown) */
internal class Turn {
    var miss by mutableIntStateOf(0); private set
    var note by mutableStateOf<String?>(null)
    var pts by mutableStateOf<Int?>(null); private set
    val open get() = pts == null
    fun missed(why: String) { if (open) { miss++; note = why; EM.buzz(12) } }
    /** a won round always gives something: 3 points less per miss, never under 2, and [extra] on top */
    fun win(full: Int = 10, extra: Int = 0) { if (open) { note = null; pts = maxOf(2, full - 3 * miss) + extra } }
    fun show() { if (open) { note = null; pts = 0 } }
}

/** [at] and [onBoard] are for the renders and the drag test */
@Composable
internal fun PlayHands(g: String, seed: Long = seed(), at: Int = 0, onBoard: (Board, Hand, Turn) -> Unit = { _, _, _ -> }) {
    val rounds = remember(g) { handRounds(g, Random(seed)) }
    var i by remember { mutableIntStateOf(at) }
    var total by remember { mutableIntStateOf(0) }
    var okN by remember { mutableIntStateOf(0) }
    var pop by remember { mutableIntStateOf(0) }
    val res = remember { mutableStateListOf<Boolean?>().apply { repeat(rounds.size) { add(null) } } }
    val turn = remember(i) { Turn() }; val board = remember(i) { Board() }
    val got = turn.pts
    LaunchedEffect(got) { if (got != null && res[i] == null) { res[i] = got > 0; total += got; if (got > 0) { okN++; pop++ } } }
    val h = rounds[i]; val last = i == rounds.size - 1
    LaunchedEffect(i) { onBoard(board, h, turn) }
    Shell(
        g, rounds.size, i, res, total, pop, scrollKey = i,
        fb = if (got == null) null else ({
            Feedback(g, got > 0, if (got == 0) t("هذا هو الحل", "Here is the answer") else if (turn.miss == 0) t("أحسنت", "Well done") else t("وصلت إلى الحل", "You got there"), got, h.why, last, i) {
                if (last) finish(g, okN, rounds.size, total) else i++
            }
        }),
    ) {
        key(i) {
            Tx(h.prompt, Modifier.fillMaxWidth().padding(vertical = 12.dp), style = L3.t.h2.copy(lineHeight = 1.4.em), align = TextAlign.Center)
            when (h) {
                is RaceR -> Race(h, turn, board, i, rounds.size, total)
                is BalanceR -> Balance(h, turn, board)
                is BridgeR -> Bridge(h, turn, board)
                is AngleR -> Angle(h, turn, board)
                is SprintR -> Sprint(h, turn, board)
                is ChainR -> ChainV(h, turn, board)
                is MazeR -> MazeV(h, turn, board)
                is GraphR -> Graphs(h, turn, board)
            }
            turn.note?.let { Hint(it) }
            if (turn.open && turn.miss >= 2) Box(Modifier.padding(top = 8.dp)) { Btn(t("أظهر الحل", "Show the answer"), kind = "txt", block = true) { turn.show() } }
        }
    }
}

/* ── small pieces ── */

@Composable
private fun Hint(s: String) {
    val c = L3.c; val sh = RoundedCornerShape(14.dp)
    Row(Modifier.padding(top = 12.dp).fillMaxWidth().clip(sh).background(c.accCont).padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Ic("bulb", size = 20.dp, color = c.onAccCont)
        Tx(s, Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.55.em), color = c.onAccCont)
    }
}

/** a clay piece to drag */
@Composable
private fun Piece(held: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = L3.c; val gc = Tint.c; val sh = RoundedCornerShape(14.dp)
    Box(
        modifier.widthIn(min = 56.dp).heightIn(min = 52.dp).shadowCss(sh, 0f, if (held) 12f else 3f, if (held) 20f else 0f, if (held) -6f else 0f, if (held) gc.gcd.copy(alpha = .5f) else mix(gc.gc, .5f, c.line2))
            .clip(sh).background(c.surface).border(1.5.dp, if (held) gc.gc else mix(gc.gc, .4f, c.line2), sh).padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tray(content: @Composable () -> Unit) {
    val c = L3.c; val sh = RoundedCornerShape(18.dp)
    // no clip: a piece leaves the tray while it is dragged
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
            Modifier.padding(top = 16.dp).fillMaxWidth().background(c.surface2, sh).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

/** a piece already placed keeps its room in the tray */
private fun Modifier.used(on: Boolean) = graphicsLayer { alpha = if (on) .25f else 1f }

/** an empty place: dashed, lit while a piece is over it */
@Composable
private fun Modifier.slot(lit: Boolean): Modifier {
    val c = L3.c; val gc = Tint.c; val line = if (lit) gc.gc else c.ink3; val bg = if (lit) mix(gc.gc, .16f, c.surface) else c.surface2
    return drawBehind {
        val r = CornerRadius(12.dp.toPx())
        drawRoundRect(bg, cornerRadius = r)
        drawRoundRect(line, cornerRadius = r, style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
    }
}

@Composable private fun Mt(tex: String, sp: Float = 21.6f) = M(tex, size = L3.t.sz(sp))

/* ── G1 · number-line race ── */

@Composable
private fun Race(h: RaceR, turn: Turn, b: Board, i: Int, n: Int, total: Int) {
    val c = L3.c; val gc = Tint.c
    // it waits at the start of the line: from the middle, 1/2 would be won without driving
    var x by remember { mutableDoubleStateOf(h.lo.toDouble()) }
    var moved by remember { mutableStateOf(false) }
    val done = !turn.open
    // the race: every point moves the student on; the other car keeps a steady pace
    val goal = (total / (n * 10f)).coerceIn(0f, 1f); val pace = (i + if (done) 1 else 0) * .72f / n
    val mine = remember { Animatable(goal) }; val other = remember { Animatable(pace) }
    LaunchedEffect(goal) { if (Mo.still) mine.snapTo(goal) else mine.animateTo(goal, tween(Mo.d(900, 200), easing = Mo.dec)) }
    MB(h.tex, Modifier.padding(bottom = 10.dp))
    LaunchedEffect(pace) { if (Mo.still) other.snapTo(pace) else other.animateTo(pace, tween(Mo.d(900, 200), easing = Mo.dec)) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Wrap(border = mix(gc.gc, .30f, c.line)) {
            VCanvas(320f, 74f) {
                R(4f, 6f, 312f, 62f, 12f, mix(gc.gcx, .22f, c.surface2)); Ln("M14 37H290", c.surface, 2f, dash = floatArrayOf(10f, 8f))
                for (k in 0..5) { R(296f, 9f + k * 9.4f, 5f, 4.7f, 0f, c.mathInk); R(301f, 13.7f + k * 9.4f, 5f, 4.7f, 0f, c.mathInk) }
                mv(10f + 248f * other.value, 9f) { car("slate") }; mv(10f + 248f * mine.value, 41f) { car("coral") }
            }
        }
        // the line to park on: 320 wide, the numbers from 24 to 296
        val lab = t("السيارة على المستقيم", "The car on the line")
        Box(Modifier.padding(top = 14.dp).semantics { contentDescription = lab }.zone(b, "box").follow({ turn.open }) { p, s -> x = h.lo + ((p.x / s.width * 320.0 - 24) / 272).coerceIn(0.0, 1.0) * (h.hi - h.lo); moved = true; turn.note = null }) {
            Wrap(border = mix(gc.gc, .45f, c.line)) {
                VCanvas(320f, 116f) {
                    fun sx(v: Double) = (24 + (v - h.lo) / (h.hi - h.lo) * 272).toFloat()
                    d.drawLine(c.axis, Offset(8f, 78f), Offset(312f, 78f), 1.8f)
                    Pa("M314 78l-7 -4v8z", c.axis); Pa("M6 78l7 -4v8z", c.axis)
                    for (k in h.lo..h.hi) sx(k.toDouble()).let { px -> d.drawLine(c.axis, Offset(px, 71f), Offset(px, 85f), 1.6f); Tx(px, 103f, if (k < 0) "−${-k}" else "$k", c.ink2, 13f, w = 600, lat = true) }
                    if (done) { val f = sx(h.v); Ln("M${n(f)} 78V20", c.ok, 2f); Pa("M${n(f)} 20l16 5.5-16 5.5z", c.ok); C(f, 78f, 4.5f, c.ok) }
                    val cx = sx(x); C(cx, 78f, 4f, if (done) gc.gc2 else gc.gcd); Ln("M${n(cx)} 74V62", if (done) gc.gc2 else gc.gcd, 1.6f)
                    mv(cx - 24f, 38f) { car("coral") }
                }
            }
        }
    }
    if (turn.open) Box(Modifier.padding(top = 16.dp).zone(b, "go")) {
        GmPri(t("انطلق", "Go"), "flag") {
            val p = h.points(x)
            if (!moved) turn.note = t("اسحب السيارة أولًا إلى موضع العدد.", "First drag the car to the number.") else if (p > 0) turn.win(p) else turn.missed(if (x < h.v) t("العدد أكبر من موضع السيارة: تحرّك إلى اليمين.", "The number is larger: move right.") else t("العدد أصغر من موضع السيارة: تحرّك إلى اليسار.", "The number is smaller: move left."))
        }
    }
}

/** a clay car, 48 × 24 */
private fun Clay.car(m: String) {
    sh(24f, 23f, 20f, 2.4f); Pa("M12 11C14 3 18 2 23 2h5c5 0 8 4 10 9z", fl(m, 'v')); Pa("M15.5 10.5C17 6 19 5 22.5 5v5.5zM25 5h2.6c3 0 5 2.4 6.4 5.5h-9z", pc("sky", 0))
    R(3f, 10f, 42f, 10f, 4.5f, fl(m, 'v')); hiC(8f, 11.2f, 16f, 1.8f, .5f)
    for (x in listOf(13f, 35f)) { C(x, 20f, 4.6f, INK); C(x, 20f, 1.9f, pc("slate", 0)) }
}

/* ── G2 · equation balance ── */

@Composable
private fun Balance(h: BalanceR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    val s = remember { mutableStateListOf(h.l, h.r) }
    var half by remember { mutableStateOf<Pair<Int, Op>?>(null) }   // the pan already changed, and the operation the other one waits for
    val back = remember { mutableStateListOf<Pair<Pan, Pan>>() }
    var moves by remember { mutableIntStateOf(0) }
    val done = !turn.open
    LaunchedEffect(done) { if (done && !solved(s[0], s[1])) { half = null; s[0] = Pan(Rat(1), Rat(0)); s[1] = Pan(Rat(0), Rat(h.x.toLong())) } }
    val beam = remember { Animatable(0f) }
    val diff = s[1].at(h.x.toDouble()) - s[0].at(h.x.toDouble())
    val tilt = if (half == null) 0f else (diff * 2.2).toFloat().coerceIn(-12f, 12f).let { if (abs(it) < 4f) (if (it < 0) -4f else 4f) else it }
    LaunchedEffect(tilt) { if (Mo.still) beam.snapTo(tilt) else beam.animateTo(tilt, tween(Mo.xl, easing = Mo.spring)) }
    val ink = BalInk(c.ink3, c.mathInk, c.ink2, c.okCont, c.ok)
    // the tray keeps the same pieces until both pans have changed
    val ops = if (half == null) opsFor(s[0], s[1]) else back.last().let { opsFor(it.first, it.second) }
    fun put(k: Int, op: Op) {
        val w = half
        when {
            !turn.open -> {}
            w == null -> { back += s[0] to s[1]; s[k] = op.on(s[k]); half = k to op; turn.note = t("مال الميزان. ضع العملية نفسها على الكفة الأخرى.", "The beam tipped. Put the same operation on the other pan.") }
            w.first == k -> turn.note = t("هذه الكفة أخذت العملية. ضعها على الأخرى.", "This pan has it already. Put it on the other one.")
            w.second != op -> turn.missed("${t("لا يتوازن الميزان إلا بالعملية نفسها:", "Only the same operation balances it:")} ${m(w.second.tex)}")
            else -> {
                s[k] = op.on(s[k]); half = null; moves++; turn.note = null
                if (solved(s[0], s[1])) turn.win(if (moves <= h.par) 10 else if (moves <= h.par + 1) 8 else 6)
            }
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Wrap(border = mix(gc.gc, .26f, c.line), pad = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 0.dp)) {
            Box {
                VCanvas(320f, 176f) { balance("${s[0]}", "${s[1]}", beam.value, null, null, done, ink, fit = true) }
                Row(Modifier.matchParentSize()) {
                    for (k in 0..1) Box(Modifier.weight(1f).fillMaxHeight().zone(b, k).background(if (b.over == k) gc.gc.copy(alpha = .12f) else Color.Transparent, R16))
                }
            }
        }
    }
    if (done) return
    Tray {
        for (op in ops) key(op) {
            Token(b, op.tex, listOf(0 to t("ضعها على الكفة اليسرى", "Put it on the left pan"), 1 to t("ضعها على الكفة اليمنى", "Put it on the right pan")), onDrop = { put(it as Int, op); false }) { held -> Piece(held) { Mt(op.tex) } }
        }
    }
    if (back.isNotEmpty()) Box(Modifier.padding(top = 8.dp)) {
        Btn(t("تراجع خطوة", "Undo a step"), kind = "txt", block = true) {
            val p = back.removeAt(back.size - 1); if (half == null) moves--
            half = null; s[0] = p.first; s[1] = p.second; turn.note = null
        }
    }
}

/* ── G3 · fraction ship ── */

@Composable
private fun Bridge(h: BridgeR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    val laid = remember { mutableStateListOf<Int?>(null, null, null) }
    val done = !turn.open
    val sail = remember { Animatable(0f) }
    MB("\\frac{${h.a}}{${h.b}}", Modifier.padding(bottom = 10.dp))
    LaunchedEffect(done) {
        if (!done) return@LaunchedEffect
        h.planks.indices.filter { h.fits(h.planks[it]) && it !in laid }.forEach { p -> val k = laid.indexOf(null); if (k >= 0) laid[k] = p }
        if (Mo.still) sail.snapTo(1f) else sail.animateTo(1f, tween(Mo.d(1600, 300), easing = Mo.std))
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Wrap(border = mix(gc.gc, .30f, c.line), pad = PaddingValues(0.dp)) {
            Box {
                VCanvas(320f, 172f, clip = true) {
                    d.drawRect(mix(gc.gcl, .30f, c.surface), size = Size(320f, 172f)); d.drawRect(mix(gc.gc, .42f, c.surface), Offset(0f, 128f), Size(320f, 44f))
                    for (y in listOf(140f, 156f)) for (k in 0..10) Ln("M${n(k * 32f - if (y > 150f) 16f else 0f)} ${n(y)}q8 -6 16 0", c.surface, 2f, .7f)
                    // the two quays, the piles, and the ship on its slipway, waiting on the left
                    R(-8f, 98f, 56f, 80f, 6f, fl("camel", 'v')); R(272f, 98f, 60f, 80f, 6f, fl("camel", 'v'))
                    for (x in listOf(48f, 120.2f, 194.8f, 267f)) R(x, 104f, 5f, 60f, 2f, fl("slate", 'h'))
                    val p = sail.value; mv(-6f + 262f * p, 46f - 4f * sin(p * PI.toFloat())) { boat() }
                }
                Row(Modifier.matchParentSize()) {
                    Box(Modifier.weight(48f))
                    for (k in 0..2) Column(Modifier.weight(224f / 3).fillMaxHeight().zone(b, k)) {
                        val p = laid[k]; val sh = RoundedCornerShape(6.dp)
                        Box(Modifier.weight(98f))
                        Box(Modifier.weight(46f).fillMaxWidth().padding(horizontal = 2.dp).then(if (p == null) Modifier.slot(b.over == k) else Modifier.clip(sh).background(mix(gc.gc2, .55f, WH)).border(1.5.dp, gc.gc2d, sh)), contentAlignment = Alignment.Center) {
                            if (p != null) h.planks[p].let { (x, y) -> M("\\frac{$x}{$y}", size = L3.t.sz(15f), color = INK) }
                        }
                        Box(Modifier.weight(28f))
                    }
                    Box(Modifier.weight(48f))
                }
            }
        }
    }
    if (done) return
    Tray {
        h.planks.forEachIndexed { i, p ->
            val used = i in laid
            Token(b, "${p.first}/${p.second}", (0..2).filter { laid[it] == null }.map { it to t("ضعه في الفراغ ${it + 1}", "Put it in gap ${it + 1}") }, Modifier.used(used), enabled = !used, onDrop = { z ->
                val k = z as Int
                when {
                    laid[k] != null -> false
                    h.fits(p) -> { laid[k] = i; turn.note = null; EM.buzz(8); if (laid.none { it == null }) turn.win(); true }
                    else -> { turn.missed("${t("اللوح لا يحمل السفينة:", "This plank does not hold:")} ${m("${p.first}\\times ${h.b}=${p.first * h.b}")}${t("، بينما ", ", but ")}${m("${p.second}\\times ${h.a}=${p.second * h.a}")}."); false }
                }
            }) { held -> Piece(held, Modifier.widthIn(min = 84.dp)) { Mt("\\frac{${p.first}}{${p.second}}", 19f) } }
        }
    }
}

/* ── G5 · angle puzzles ── */

@Composable
private fun Angle(h: AngleR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    var deg by remember { mutableIntStateOf(20) }
    val done = !turn.open
    val arc = kfProgress(done, 700, run = done)
    LaunchedEffect(done) { if (done) deg = h.ans }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Wrap(border = mix(gc.gc, .34f, c.line), bg = { drawRect(if (c.dark) mix(gc.gc, .06f, c.surface) else mix(gc.gcl, .12f, c.surface)); gridLines(14.dp.toPx(), 1.dp.toPx(), gc.gcd.copy(alpha = .09f)) }) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { VCanvas(320f, geoH(h.k), Modifier.fillMaxWidth(.86f)) { cc -> geo(h.k, cc, gc, if (done) true else null, Mo.dec.transform(arc()), 1f, h.labels.ifEmpty { null }) } }
        }
    }
    // the figure keeps its shape while its numbers change
    if (h.labels.isNotEmpty()) Tx(t("الشكل للتوضيح، وليس مرسومًا بالقياس.", "The figure is a sketch, not to scale."), Modifier.fillMaxWidth().padding(top = 4.dp), style = L3.t.micro, color = c.ink3, align = TextAlign.Center)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val lab = t("الضلع المتحرك", "The moving arm") + " $deg°"
        Box(Modifier.padding(top = 10.dp).semantics { contentDescription = lab }.zone(b, "box").follow({ turn.open }) { p, s ->
            val k = 320f / s.width; val dx = p.x * k - 160f; val dy = 150f - p.y * k
            if (hypot(dx, dy) > 18f) { val a = (atan2(dy.coerceAtLeast(0f), dx) * 180 / PI / 5).roundToInt() * 5; deg = a.coerceIn(5, 175); turn.note = null }
        }) {
            Wrap(border = mix(gc.gc, .45f, c.line)) {
                VCanvas(320f, 158f) {
                    fun at(a: Int, r: Float) = Offset(160f + r * cos(a * PI / 180).toFloat(), 142f - r * sin(a * PI / 180).toFloat())
                    for (a in 0..180 step 5) { val big = a % 30 == 0; d.drawLine(if (big) c.axis else c.line2, at(a, 112f), at(a, if (big) 122f else 118f), 1.4f); if (big) at(a, 132f).let { Tx(it.x, it.y + 4f, "$a", c.ink3, 10f, w = 500, lat = true) } }
                    val col = if (done) c.ok else gc.gcd
                    d.drawArc(col.copy(alpha = .18f), 0f, -deg.toFloat(), true, Offset(114f, 96f), Size(92f, 92f)); d.drawArc(col, 0f, -deg.toFloat(), false, Offset(114f, 96f), Size(92f, 92f), style = Stroke(2.4f))
                    d.drawLine(c.mathInk, Offset(160f, 142f), Offset(268f, 142f), 3f, StrokeCap.Round); d.drawLine(col, Offset(160f, 142f), at(deg, 100f), 3.4f, StrokeCap.Round)
                    at(deg, 98f).let { ball(it.x, it.y, 10f, if (done) "jade" else "saffron") }; C(160f, 142f, 4f, c.mathInk)
                    Tx(160f + 66f * cos(deg * PI / 360).toFloat(), 147f - 62f * sin(deg * PI / 360).toFloat(), "$deg°", c.ink, 15f, w = 700, lat = true, halo = c.surface, haloW = 4f)
                }
            }
        }
    }
    if (turn.open) Box(Modifier.padding(top = 12.dp).zone(b, "go")) { GmPri(t("ثبّت الضلع", "Fix the arm"), "check") { if (deg == h.ans) turn.win() else turn.missed(h.hint) } }
}

/* ── G6 · mental maths ── */

private const val FAST_MS = 15_000
/** no timer: kept with the student's small choices */
internal var timerOff: Boolean
    get() = EM.st.prefs["noTimer"] == "1"
    set(v) { if (v) EM.st.prefs["noTimer"] = "1" else EM.st.prefs.remove("noTimer") }

@Composable
private fun Sprint(h: SprintR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    val put = remember { mutableStateListOf<Int?>().apply { repeat(h.answer.length) { add(null) } } }
    val done = !turn.open
    val bar = remember { Animatable(1f) }
    val free = timerOff
    LaunchedEffect(free, done) {
        if (free || done) return@LaunchedEffect
        if (EM.st.static) bar.snapTo(.7f) else { bar.snapTo(1f); bar.animateTo(0f, tween(FAST_MS, easing = LinearEasing)) }
    }
    // a digit used twice in the result has one tile per use
    LaunchedEffect(done) { if (done) put.indices.forEach { k -> if (put[k] == null) put[k] = h.tiles.indices.first { h.tiles[it] == "${h.answer[k]}" && it !in put } } }
    Wrap(border = mix(gc.gc, .26f, c.line), pad = PaddingValues(16.dp)) {
        MB(h.tex, Modifier.padding(vertical = 6.dp), size = L3.t.mathL)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
                put.forEachIndexed { k, i ->
                    Box(Modifier.size(56.dp, 60.dp).zone(b, k).then(if (i == null) Modifier.slot(b.over == k) else Modifier.clip(RoundedCornerShape(12.dp)).background(if (done) c.okCont else mix(gc.gc, .14f, c.surface))), contentAlignment = Alignment.Center) {
                        if (i != null) Tx(h.tiles[i], style = L3.t.num(26f, 700, 1.2f), color = if (done) c.onOkCont else c.ink)
                    }
                }
            }
        }
        if (!free) {
            Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(8.dp).clip(Pill).background(c.surface3)) { Box(Modifier.fillMaxWidth(bar.value.coerceIn(0f, 1f)).height(8.dp).clip(Pill).background(c.gold)) }
            Tx(t("مكافأة السرعة", "Speed bonus") + " ${sgnLtr(5)}", Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink3)
        }
    }
    if (done) return
    Tray {
        h.tiles.forEachIndexed { i, s ->
            val used = i in put
            Token(b, s, put.indices.filter { put[it] == null }.map { it to t("ضعه في الخانة ${it + 1}", "Put it in box ${it + 1}") }, Modifier.used(used), enabled = !used, id = "$s#$i", onDrop = { z ->
                val k = z as Int
                when {
                    put[k] != null -> false
                    "${h.answer[k]}" == s -> {
                        put[k] = i; turn.note = null; EM.buzz(8)
                        if (put.none { it == null }) turn.win(extra = if (if (free) turn.miss == 0 else bar.value > 0f) 5 else 0)
                        true
                    }
                    else -> { turn.missed(t("ليس هذا الرمز في هذه الخانة. أعد الحساب.", "That does not go in this box. Work it out again.")); false }
                }
            }) { held -> Piece(held) { Tx(s, style = L3.t.num(24f, 700, 1.2f)) } }
        }
    }
    val sh = RoundedCornerShape(14.dp)
    Row(Modifier.padding(top = 12.dp).fillMaxWidth().press(label = t("المؤقت", "Timer")) { timerOff = !timerOff }.clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 14.dp, vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Ic("timer", size = 20.dp, color = c.ink2)
        Tx(if (free) t("بلا مؤقت", "No timer") else t("المؤقت يعمل", "Timer on"), Modifier.weight(1f), style = L3.t.labelS)
        Tx(if (free) t("شغّله", "Turn on") else t("أوقفه", "Turn off"), style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = if (c.dark) gc.gcl else gc.gcd)
    }
}

/* ── G10 · number chain ── */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChainV(h: ChainR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    val hung = remember { mutableStateListOf<Int?>(null, null) }
    val done = !turn.open; val sh = RoundedCornerShape(23.dp); val ring = mix(gc.gc, .55f, c.line)
    LaunchedEffect(done) { if (done) hung.indices.forEach { k -> if (hung[k] == null) hung[k] = h.tray.indexOf(h.seq[h.hidden[k]]) } }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            h.seq.forEachIndexed { k, s ->
                val gap = h.hidden.indexOf(k); val open = gap >= 0 && hung[gap] == null
                Box(Modifier.drawBehind { if (k > 0) drawRoundRect(ring, Offset(-14 * density, size.height / 2 - 4 * density), Size(14 * density, 8 * density), CornerRadius(4 * density), style = Stroke(2.5f * density)) }) {
                    val base = Modifier.widthIn(min = 54.dp).height(54.dp)
                    if (open) Box(base.zone(b, gap).slot(b.over == gap), contentAlignment = Alignment.Center) { Tx("?", style = L3.t.num(20f, 700, 1f), color = c.ink3) }
                    else Box(base.clip(sh).background(if (gap >= 0) c.okCont else c.surface).border(3.dp, if (gap >= 0) c.ok else ring, sh).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) { Mt(s, if ("frac" in s) 16f else 19f) }
                }
            }
        }
    }
    if (done) return
    Tray {
        h.tray.forEachIndexed { i, s ->
            val used = i in hung
            Token(b, s, hung.indices.filter { hung[it] == null }.map { it to t("علّقها في الفراغ ${it + 1}", "Hang it in gap ${it + 1}") }, Modifier.used(used), enabled = !used, onDrop = { z ->
                val k = z as Int
                when {
                    hung[k] != null -> false
                    h.seq[h.hidden[k]] == s -> { hung[k] = i; turn.note = null; EM.buzz(8); if (hung.none { it == null }) turn.win(); true }
                    else -> { turn.missed(t("هذه الحلقة لا تتبع القاعدة. قارن كل حلقة بالتي قبلها.", "This link breaks the rule. Compare each link with the one before it.")); false }
                }
            }) { held -> Piece(held) { Mt(s, 20f) } }
        }
    }
}

/* ── G7 · derivative maze ── */

@Composable
private fun MazeV(h: MazeR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    val z = h.maze; val w = z.cols; var at by remember { mutableIntStateOf(z.start) }
    val trail = remember { mutableStateListOf(z.start) }
    val bad = remember { mutableStateListOf<Int>() }
    val done = !turn.open
    LaunchedEffect(done) { if (done) { val p = z.path(z.start, 2 * h.right); trail.clear(); trail.addAll(p); at = p.last() } }
    fun open(door: Int) {
        if (!turn.open) return
        if (door == h.right) turn.win() else { if (door !in bad) bad += door; turn.missed(h.why); at = z.start; trail.clear(); trail += at }
    }
    fun step(to: Int) {
        z.move(at, to).ifEmpty { return }.forEach { n -> val k = trail.indexOf(n); if (k >= 0) while (trail.size > k + 1) trail.removeAt(trail.size - 1) else trail += n }
        at = to
    }
    MB("f(x)=${h.tex}", Modifier.padding(bottom = 8.dp), size = L3.t.math)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        // three doors, each above two columns; it opens into the left one of the two
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            h.doors.forEachIndexed { k, dr ->
                val sh = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 4.dp); val ok = done && k == h.right
                Box(
                    Modifier.weight(1f).height(64.dp).clip(sh).background(if (ok) c.okCont else if (k in bad) c.badCont else mix(gc.gc, .12f, c.surface)).border(2.dp, if (ok) c.ok else if (k in bad) c.bad else mix(gc.gc, .5f, c.line), sh),
                    contentAlignment = Alignment.Center,
                ) { Mt(dr, 18f) }
            }
        }
        val lab = t("المتاهة", "The maze")
        // a finger that is lifted and put down again elsewhere does not carry the ball: it must start from the ball's neighbourhood
        Box(Modifier.padding(horizontal = 10.dp).semantics { contentDescription = lab }.zone(b, "box").follow({ turn.open }) { p, s ->
            val cw = s.width / w; val x = floor(p.x / cw).toInt().coerceIn(0, w - 1); val y = floor((p.y - cw * .45f) / cw).toInt()
            if (y >= 0) { if (y < z.rows) step(y * w + x) } else if (at < w && at == x && x % 2 == 0) open(x / 2)
        }) {
            VCanvas(60f * w, 60f * z.rows + 31f) {
                val ink = if (c.dark) gc.gcl else gc.gcx; val y0 = 27f
                d.drawRoundRect(mix(gc.gc, .08f, c.surface), Offset(2f, y0), Size(60f * w - 4f, 60f * z.rows), CornerRadius(10f))
                fun mid(a: Int) = Offset(a % w * 60f + 30f, y0 + a / w * 60f + 30f)
                for (k in 0..2) d.drawRect(if (done && k == h.right) c.okCont else mix(gc.gc, .20f, c.surface), Offset(k * 120f + 8f, 0f), Size(44f, y0 + 8f))
                for (i in 1 until trail.size) d.drawLine(if (done) c.ok else gc.gc2, mid(trail[i - 1]), mid(trail[i]), 12f, StrokeCap.Round, alpha = .45f)
                if (done) d.drawLine(c.ok, mid(at), Offset(mid(at).x, 12f), 12f, StrokeCap.Round, alpha = .45f)
                fun wall(a: Offset, e: Offset) = d.drawLine(ink, a, e, 6f, StrokeCap.Round)
                for (y in 0 until z.rows) for (x in 0 until w) {
                    val a = y * w + x; val l = x * 60f; val top = y0 + y * 60f
                    if (x < w - 1 && !z.joined(a, a + 1)) wall(Offset(l + 60f, top), Offset(l + 60f, top + 60f))
                    if (y < z.rows - 1 && !z.joined(a, a + w)) wall(Offset(l, top + 60f), Offset(l + 60f, top + 60f))
                }
                val r = 60f * w - 3f; val bt = y0 + 60f * z.rows
                wall(Offset(3f, y0), Offset(3f, bt)); wall(Offset(r, y0), Offset(r, bt)); wall(Offset(3f, bt), Offset(r, bt))
                for (x in 1 until w step 2) wall(Offset(x * 60f, y0), Offset((x + 1) * 60f - if (x == w - 1) 3f else 0f, y0))
                mid(at).let { ball(it.x, if (done) 18f else it.y, 17f, "saffron") }
            }
        }
    }
}

/* ── G9 · graph match ── */

@Composable
private fun Graphs(h: GraphR, turn: Turn, b: Board) {
    val c = L3.c; val gc = Tint.c
    val set = remember { mutableStateListOf<Boolean>().apply { repeat(h.curves.size) { add(false) } } }
    val done = !turn.open
    LaunchedEffect(done) { if (done) set.indices.forEach { set[it] = true } }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            h.curves.forEachIndexed { k, cv ->
                val lit = b.over == k && !set[k]
                Box(Modifier.zone(b, k).fillMaxWidth().clip(R16).background(if (lit) mix(gc.gc, .14f, c.surface) else c.surface).border(if (lit || set[k]) 2.dp else 1.dp, if (set[k]) c.ok else if (lit) gc.gc else c.line2, R16).padding(6.dp)) {
                    VCanvas(300f, 104f, clip = true) { cc -> plot(PMap(300f, 104f, -5.0, 5.0, -2.6, 2.6), cc, listOf(PFn(cv.f)), labels = false, curve = if (cc.dark) gc.gc else gc.gcd) }
                    if (set[k]) Box(Modifier.align(Alignment.TopStart).padding(6.dp).clip(RoundedCornerShape(10.dp)).background(c.okCont).padding(horizontal = 10.dp, vertical = 5.dp)) { M(cv.tex, size = L3.t.sz(17f), color = c.onOkCont) }
                }
            }
        }
    }
    if (done) return
    Tray {
        for (i in h.order) {
            val cv = h.curves[i]; val used = set[i]
            Token(b, cv.tex, set.indices.filter { !set[it] }.map { it to t("ضعها على المنحنى ${it + 1}", "Put it on curve ${it + 1}") }, Modifier.used(used), enabled = !used, onDrop = { z ->
                val k = z as Int
                when {
                    set[k] -> false
                    k == i -> { set[k] = true; turn.note = null; EM.buzz(8); if (set.all { it }) turn.win(); true }
                    else -> { turn.missed("${t("المنحنى الذي يمثّل", "The curve of")} ${m(cv.tex)}: ${cv.tip}"); false }
                }
            }) { held -> Piece(held) { Mt(cv.tex, 19f) } }
        }
    }
}
