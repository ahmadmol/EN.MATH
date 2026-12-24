package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.IcData
import com.ahmadmol.enmath.l3.core.IcPart
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.IcReg
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.LocalTs
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

/** registers the screens of js/screens/games.js */
fun registerGames() {
    IcReg.add("gm-ship", listOf(IcPart("M3 15.5h18l-2.6 4.5H5.6z M12 15.5V3.5 M12 4.5l6.5 9H12")))
    IcReg.add("gm-maze", listOf(IcPart("M6.5 3.5h11a3 3 0 0 1 3 3v11a3 3 0 0 1-3 3h-11a3 3 0 0 1-3-3v-11a3 3 0 0 1 3-3z"), IcPart("M8.5 3.5v8h4 M15.5 20.5v-8h-3 M3.5 16h5 M20.5 8h-5")))
    IcReg.add("gm-chain", listOf(IcPart("M9.5 14.5l5-5 M8 11.5l-2 2a3 3 0 0 0 4.2 4.3l2-2 M16 12.5l2-2A3 3 0 0 0 13.8 6.2l-2 2")))
    // the score glyph: the app's star, filled (.gm-sg .ico { fill: currentColor; stroke: none })
    IcReg.add("gm-starf", IcData.all.getValue("star").map { IcPart(it.d, fill = true) })

    EM.reg(ScreenDef("games", "games", "الألعاب", "Games", tab = "home") { _, _ -> Hub() })
    EM.reg(ScreenDef("game-intro", "games", "تعريف اللعبة", "Game intro", tab = "home", modal = true, cls = "gm-play", states = listOf("default", "locked")) { p, c -> Intro(p, c.state) })
    for (g in listOf("g1", "g2", "g3", "g5", "g6", "g10", "g7", "g9")) {
        val G = GAMES.getValue(g)
        EM.reg(ScreenDef("game-$g", "games", "${g.uppercase()} · ${G.ar}", "${g.uppercase()} · ${G.en}", stages = listOf(G.stage), modal = true, cls = "gm-play", alt = "games") { _, _ -> if (EM.progress != null) PlayHands(g) else Play(g) })
    }
    EM.reg(ScreenDef("game-g4", "games", "G4 · ${GAMES.getValue("g4").ar}", "G4 · ${GAMES.getValue("g4").en}", stages = listOf("bac"), modal = true, cls = "gm-play", alt = "games") { _, _ -> PlayG4() })
    EM.reg(ScreenDef("game-result", "games", "نتيجة اللعبة", "Game result", modal = true, cls = "gm-play") { p, _ -> Result(p) })
}

/* ═══════════ small CSS helpers ═══════════ */

internal fun Modifier.shadowCss(shape: Shape, x: Float, y: Float, blur: Float, spread: Float, color: Color): Modifier =
    dropShadow(shape, Shadow(radius = blur.dp, spread = spread.dp, offset = DpOffset(x.dp, y.dp), color = color))
internal fun Modifier.insetCss(shape: Shape, x: Float, y: Float, blur: Float, color: Color, spread: Float = 0f): Modifier =
    innerShadow(shape, Shadow(radius = blur.dp, spread = spread.dp, offset = DpOffset(x.dp, y.dp), color = color))

/**
 * ui.btn as games.js restyles it (.gm-fr .btn, .gm-play .btn-pri, and their [data-stage=bac] forms): the same pill,
 * label and icon as ui.Btn, with the game's own drop shadow ([drop] null = none), gloss and inset edge.
 */
@Composable
internal fun ClayBtn(
    label: String, icon: String, size: String, block: Boolean, bg: Color, fg: Color,
    drop: Shadow?, gloss: Boolean, insetA: Float, onClick: () -> Unit,
) {
    val t = L3.t
    val h = if (size == "lg") 56.dp else 40.dp
    val style = (if (size == "lg") t.label.copy(fontSize = t.sz(16f)) else t.labelS.copy(fontWeight = FontWeight.W600)).copy(lineHeight = 1.2.em)
    var m: Modifier = Modifier
    if (drop != null) m = m.dropShadow(Pill, drop)
    m = m.then(if (block) Modifier.fillMaxWidth() else Modifier).heightIn(min = h).clip(Pill).background(bg)
    if (gloss) m = m.background(Brush.verticalGradient(0f to Color.White.a(.16f), .55f to Color.White.a(0f)))
    if (insetA > 0f) m = m.insetCss(Pill, 0f, -2f, 0f, Color.Black.a(insetA))
    Box(Modifier.then(if (block) Modifier.fillMaxWidth() else Modifier).press(scale = .975f, dy = 1.dp, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(m.padding(horizontal = if (size == "sm") 16.dp else 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Ic(icon, size = 20.dp, color = fg)
            Tx(label, style = style, color = fg, maxLines = 1, softWrap = false)
        }
    }
}

/** the primary button of a game screen (.gm-play .btn-pri): the game's deep tint and its glow (G9), the app's primary flat (BAC) */
@Composable
internal fun GmPri(label: String, icon: String, onClick: () -> Unit) {
    val gc = Tint.c
    if (EM.isBac) ClayBtn(label, icon, "lg", true, L3.c.pri, L3.c.onPri, null, gloss = true, insetA = .14f, onClick = onClick)
    else ClayBtn(label, icon, "lg", true, gc.gcd, Color.White, Shadow(radius = 18.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = gc.gcd),
        gloss = true, insetA = .16f, onClick = onClick)
}

/** progress (0 → 1, linear) of a one-shot animation restarted by [key]; 1 at once when motion is still or [run] is false */
@Composable
internal fun kfProgress(key: Any?, ms: Int, delayMs: Int = 0, run: Boolean = true): () -> Float {
    val still = Mo.still || !run || ms <= 0
    val a = remember(key, still) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(key, still) {
        if (!still) { if (delayMs > 0) delay(delayMs.toLong()); a.animateTo(1f, tween(ms, easing = LinearEasing)) }
    }
    return { a.value }
}

/** a CSS keyframe animation (games.js / app.css vocabulary) on this element; [name] null = none */
@Composable
internal fun Modifier.kf(name: String?, ms: Int, ease: Easing, key: Any?, delayMs: Int = 0, ox: Float = .5f, oy: Float = .5f): Modifier {
    val pr = kfProgress(key, ms, delayMs, run = name != null)
    return if (name == null) this else pose({ pose(name, pr(), ease) }, ox, oy)
}

/** a number as JS prints it (no trailing .0) */
internal fun jn(v: Double): String = if (v == kotlin.math.floor(v) && kotlin.math.abs(v) < 1e15) v.toLong().toString() else v.toString()

/** EM.sgn: a signed number as an LTR island */
internal fun sgnLtr(v: Int): String = "⁦${EM.sgn(v)}⁩"

/* ═══════════ round engine ═══════════ */

/** the state an option is drawn in: "" (open), "ok", "bad", "dim" */
internal class OS(val st: String) { val ok get() = st == "ok"; val bad get() = st == "bad" }

internal class Opt(val ok: Boolean, val v: Any? = null, val body: @Composable (OS) -> Unit)

/** what a round's stage art reads: the pick (null until one is made) */
internal class RS(val pick: Int?, val ok: Boolean?, val opt: Opt?, val i: Int, val res: List<Boolean?>)

internal class Rd(
    val prompt: String,
    val opts: List<Opt>,
    val why: String,
    val cls: String = "",
    val noShuffle: Boolean = false,
    val vis: (@Composable (RS) -> Unit)? = null,
) {
    fun with(o: List<Opt>) = Rd(prompt, o, why, cls, noShuffle, vis)
}

internal fun roundsFor(g: String, r: Rng): List<Rd> = when (g) {
    "g1" -> g1Rounds(); "g2" -> g2Rounds(); "g3" -> g3Rounds(); "g5" -> g5Rounds(); "g6" -> g6Rounds()
    "g10" -> g10Rounds(); "g7" -> g7Rounds(); else -> g9Rounds()
}.let { rs -> rs.map { if (it.noShuffle) it else it.with(shuffle(it.opts, r)) } }

/** the seed: 7 in static renders, otherwise a fresh one per game (Date.now() % 100000 + 1) */
internal fun seed(): Long = if (EM.st.static) 7L else kotlin.random.Random.nextLong(1L, 100001L)

/** finish(): spend one energy, then the result screen replaces the game */
internal fun finish(g: String, ok: Int, total: Int, pts: Int) {
    com.ahmadmol.enmath.l3.core.Energy.spend()
    val prev = best(g)
    val s = EM.finish("game", gems = 5, game = g, score = pts)
    EM.go("game-result", p("g" to g, "ok" to ok, "total" to total, "pts" to pts, "prev" to prev, "gems" to (s?.gems ?: 5)), replace = true, anim = "up")
}

internal fun exitAct() = EM.dialog(
    icon = "game", title = EM.t("تخرج من اللعبة؟", "Leave the game?"),
    body = EM.t("لن تخسر شيئًا، والطاقة لا تُصرف إلا عند إنهاء الجولة.", "You lose nothing; energy is only spent when a round is finished."),
    actions = listOf(DlgAction(EM.t("اخرج", "Leave"), act = { EM.back() }), DlgAction(EM.t("تابع اللعب", "Keep playing"), "pri")),
)

/** the shared game shell: tinted screen, motif behind the HUD, HUD, the game's id pill, the stage, the feedback sheet */
@Composable
internal fun Shell(g: String, n: Int, i: Int, res: List<Boolean?>, pts: Int, pop: Int, fb: (@Composable BoxScope.() -> Unit)?, scrollKey: Any?, stage: @Composable () -> Unit) {
    val gc = remember(g) { GC(g) }
    val c = L3.c
    CompositionLocalProvider(LocalGc provides gc) {
        Box(Modifier.fillMaxSize().gmPlayBg(gc, c)) {
            GmBgm(g)
            Column(Modifier.fillMaxSize()) {
                // .player-top: min-height 56 is border-box (it includes the top inset), so the HUD is 28 + 48 = 76 like the TopBar
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(top = LocalInsets.current.top, start = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IBtn("close", label = EM.t("خروج", "Exit")) { exitAct() }
                    Dots(g, n, i, res, Modifier.weight(1f))
                    Score(g, pts, pop)
                }
                val scr = rememberScrollState()
                LaunchedEffect(scrollKey) { scr.scrollTo(0) }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scr).padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 150.dp)) {
                    GmId(g)
                    stage()
                }
            }
            if (fb != null) fb()
        }
    }
}

/** .gm-id: the game's emblem, name and signature, centred above the stage */
@Composable
internal fun GmId(g: String) {
    val c = L3.c; val gc = Tint.c
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // padding-block 3, padding-inline 3 14, plus the 1 px border (34 tall, as the site)
        Row(
            Modifier.clip(Pill).background(mix(gc.gc, .12f, c.surface)).border(1.dp, mix(gc.gc, .24f, c.line), Pill)
                .padding(top = 4.dp, bottom = 4.dp, start = 4.dp, end = 15.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Emb(g, 26.dp, 14.dp)
            Tx(GAMES.getValue(g).title, style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = c.ink2, maxLines = 1)
            Sig(g, sigInk(g), 30.dp, 6.dp)
        }
    }
}

/* ── HUD: progress dots in the game's own shape ── */

@Composable
private fun Dots(g: String, n: Int, i: Int, res: List<Boolean?>, modifier: Modifier) {
    val gap = when (g) { "g1", "g6" -> 3.dp; "g5" -> 8.dp; "g10" -> (-3).dp; else -> 6.dp }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        for (k in 0 until n) Dot(g, if (k < i) (if (res.getOrNull(k) == true) "ok" else "bad") else if (k == i) "now" else "")
    }
}

@Composable
private fun Dot(g: String, s: String) {
    val c = L3.c; val gc = Tint.c
    val now = s == "now"
    val col = when (s) { "ok" -> c.ok; "bad" -> c.acc; "now" -> gc.gc; else -> c.surface3 }
    val a by animateColorAsState(col, tween(Mo.md), label = "dot")
    val (w0, h) = when (g) { "g1" -> 16.dp to 6.dp; "g2" -> 11.dp to 10.dp; "g3" -> 11.dp to 12.dp; "g5" -> 9.dp to 9.dp; "g6" -> 13.dp to 6.dp; "g10" -> 16.dp to 11.dp; else -> 10.dp to 10.dp }
    val w by animateDpAsState(if (now && g == "g1") 26.dp else if (now && g == "g6") 20.dp else w0, tween(Mo.md, easing = Mo.spring), label = "dotW")
    val sc by animateFloatAsState(if (!now) 1f else when (g) { "g1", "g6" -> 1f; "g2" -> 1.25f; "g5" -> 1.35f; "g10" -> 1.2f; else -> 1.3f }, tween(Mo.md, easing = Mo.spring), label = "dotS")
    val ring = now && g !in setOf("g3", "g7", "g10")
    val ringC = gc.gc.a(.25f)
    val outline = g == "g10" || g == "g4"
    Canvas(Modifier.size(w, h).graphicsLayer { scaleX = sc; scaleY = sc; rotationZ = if (g == "g5") 45f else 0f }) {
        val W = size.width; val H = size.height; val d = density
        fun rr(x: Float, y: Float, ww: Float, hh: Float, r: Float) = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(x, y, x + ww, y + hh, CornerRadius(r))) }
        val shape: Path = when (g) {
            "g3" -> Path().apply { moveTo(W / 2, 0f); lineTo(W, H); lineTo(0f, H); close() }
            "g7" -> Path().apply { moveTo(.3f * W, 0f); lineTo(.7f * W, 0f); lineTo(W, .3f * H); lineTo(W, .7f * H); lineTo(.7f * W, H); lineTo(.3f * W, H); lineTo(0f, .7f * H); lineTo(0f, .3f * H); close() }
            "g2" -> Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, W, H, CornerRadius(4 * d), CornerRadius(4 * d), CornerRadius(2 * d), CornerRadius(2 * d))) }
            "g5", "g6" -> rr(0f, 0f, W, H, 2 * d)
            "g9" -> rr(0f, 0f, W, H, 3 * d)
            "g10" -> rr(0f, 0f, W, H, 6 * d)
            "g1" -> rr(0f, 0f, W, H, 3 * d)
            else -> Path().apply { addOval(androidx.compose.ui.geometry.Rect(0f, 0f, W, H)) }
        }
        val skew = g == "g6"
        fun draw(block: () -> Unit) {
            if (!skew) block() else withSkew(H) { block() }
        }
        draw {
            if (ring) {
                val e = 3 * d
                val rp = when (g) {
                    "g4", "" -> Path().apply { addOval(androidx.compose.ui.geometry.Rect(-e, -e, W + e, H + e)) }
                    "g2" -> Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(-e, -e, W + e, H + e, CornerRadius(7 * d), CornerRadius(7 * d), CornerRadius(5 * d), CornerRadius(5 * d))) }
                    "g5", "g6" -> rr(-e, -e, W + 2 * e, H + 2 * e, 5 * d)
                    "g9", "g1" -> rr(-e, -e, W + 2 * e, H + 2 * e, 6 * d)
                    else -> Path().apply { addOval(androidx.compose.ui.geometry.Rect(-e, -e, W + e, H + e)) }
                }
                drawPath(rp, ringC)
            }
            if (outline) {
                val bw = (if (g == "g10") 2.5f else 2f) * d
                val inner = if (g == "g10") rr(bw, bw, W - 2 * bw, H - 2 * bw, 6 * d - bw) else Path().apply { addOval(androidx.compose.ui.geometry.Rect(bw, bw, W - bw, H - bw)) }
                drawPath(Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, shape, inner), a)
                if (g == "g4" && s != "") drawCircle(a, 2.25f * d, Offset(W / 2, H / 2))
            } else drawPath(shape, a)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.withSkew(h: Float, block: () -> Unit) {
    // skewX(-24deg) about the box centre
    val k = kotlin.math.tan(24f * kotlin.math.PI.toFloat() / 180f)
    val m = androidx.compose.ui.graphics.Matrix(floatArrayOf(1f, 0f, 0f, 0f, k, 1f, 0f, 0f, 0f, 0f, 1f, 0f, -k * h / 2, 0f, 0f, 1f))
    drawContext.transform.transform(m)
    block()
    m.invert()
    drawContext.transform.transform(m)
}

/* ── HUD: the score chip ── */

@Composable
private fun Score(g: String, pts: Int, pop: Int) {
    val c = L3.c; val gc = Tint.c; val bac = EM.isBac
    val sh: Shape = when (g) {
        "g2", "g5" -> RoundedCornerShape(11.dp)
        "g6" -> AbsoluteRoundedCornerShape(topLeft = 8.dp, topRight = 18.dp, bottomRight = 8.dp, bottomLeft = 18.dp)
        "g7" -> RoundedCornerShape(12.dp)
        else -> Pill
    }
    val glyph: Shape = if (g in setOf("g2", "g5", "g7")) RoundedCornerShape(8.dp) else CircleShape
    val anim = when (g) { "g1" -> "gm-hop"; "g2" -> "gm-thud"; "g3" -> "gm-bob"; "g5" -> "gm-snap"; "g6" -> "gm-dash"; "g10" -> "gm-link"; else -> "gm-pts" }
    var m = Modifier.kf(if (pop > 0) anim else null, Mo.lg, Mo.spring2, pop)
    m = if (bac) m.elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, mix(gc.gc, .32f, c.line), sh)
    // the blurred shadow of a mixed-radius outline (G6) renders as a square box on desktop: blur the even pill under it
    else m.shadowCss(if (g == "g6") RoundedCornerShape(13.dp) else sh, 0f, 6f, 14f, -8f, gc.gcd).clip(sh).bgLinear(160f, 0f to gc.gc, 1f to gc.gcd)
        .insetCss(sh, 0f, 1f, 0f, Color.White.a(.3f)).insetCss(sh, 0f, -2f, 0f, Color.Black.a(.14f))
    Row(
        m.widthIn(min = 64.dp).height(36.dp).padding(start = 5.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
    ) {
        Box(Modifier.size(26.dp).clip(glyph).background(if (bac) mix(gc.gc, .16f, c.surface) else Color.White.a(.22f)), contentAlignment = Alignment.Center) {
            Ic("gm-starf", size = 15.dp, color = if (bac) (if (c.dark) gc.gcl else gc.gcd) else Color.White)
        }
        Tx("$pts", Modifier.widthIn(min = 17.dp), style = L3.t.num(13f, 700, 1.2f), color = if (bac) c.ink else Color.White, align = TextAlign.Center)
    }
}

/* ── options ── */

@Composable
internal fun OptBox(g: String, cls: String, k: Int, st: OS, pickKey: Any?, modifier: Modifier = Modifier, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = L3.c; val gc = Tint.c
    val gates = "gm-gates" in cls; val doors = "gm-doors" in cls; val plots = "gm-plots" in cls
    val sh: Shape = when {
        g == "g1" -> RoundedCornerShape(18.dp)
        g == "g2" -> AbsoluteRoundedCornerShape(12.dp, 12.dp, 16.dp, 16.dp)
        g == "g6" -> AbsoluteRoundedCornerShape(topLeft = 18.dp, topRight = 7.dp, bottomRight = 18.dp, bottomLeft = 7.dp)
        g == "g10" -> Pill
        else -> RoundedCornerShape(16.dp)
    }
    val minH = when { gates && k == 2 -> 52.dp; gates -> 96.dp; doors -> 72.dp; plots -> 0.dp; g == "g1" -> 66.dp; else -> 64.dp }
    val edge = when { st.ok -> c.ok; st.bad -> c.bad; else -> c.line2 }
    val keepBg = g == "g2" || plots
    val bg = if (keepBg) null else when { st.ok -> c.okCont; st.bad -> c.badCont; else -> c.surface }
    val (anim, ms, ease) = optAnim(g, st)
    var m = modifier.kf(anim, ms, ease, pickKey).graphicsLayer { alpha = if (st.st == "dim") .45f else 1f }
    m = m.then(if (st.st == "") Modifier.pressOpt(onClick) else Modifier)
        .shadowCss(sh, 0f, 3f, 0f, 0f, edge).clip(sh)
    m = if (bg != null) m.background(bg) else if (g == "g2") m.background(Brush.verticalGradient(listOf(c.surface, mix(gc.gc, .07f, c.surface))))
    else m.background(c.surface).drawBehind { gridLines(12.dp.toPx(), 1.dp.toPx(), gc.gc.a(.07f)) }
    m = m.border(1.5.dp, edge, sh)
    Box(m.heightIn(min = minH), contentAlignment = Alignment.Center) {
        // ::before { inset-block: 14px; inset-inline-start: 9px } is placed in the padding box, inside the 1.5 px border
        if (g == "g6") Canvas(Modifier.align(Alignment.CenterStart).padding(start = 10.5.dp, top = 15.5.dp, bottom = 15.5.dp).width(11.dp).fillMaxHeight()) {
            val w = size.width; val h = size.height
            clipPath(Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, w, h, CornerRadius(2 * density))) }) {
                stripes(w, h, -62f, 5f * density, listOf(3f * density to 5f * density), gc.gc.a(.38f))
            }
        }
        val pad = when { plots -> 6.dp; doors -> 12.dp; else -> 8.dp }
        // the padding sits inside the 1.5 px border (a Compose border takes no room)
        Box(Modifier.padding(1.5.dp).padding(horizontal = pad, vertical = if (plots) 6.dp else 8.dp).then(if (doors) Modifier.fillMaxWidth() else Modifier), contentAlignment = Alignment.Center) {
            // .gm-opt { font-weight: 600 }: the option's maths (.m) inherits it
            CompositionLocalProvider(LocalTs provides LocalTs.current.copy(fontWeight = FontWeight.W600)) { content() }
        }
        if (plots && st.ok) Box(Modifier.align(Alignment.TopEnd).padding(top = 9.5.dp, end = 9.5.dp).size(24.dp).shadowCss(CircleShape, 0f, 4f, 8f, -4f, c.ok).clip(CircleShape).background(c.ok), contentAlignment = Alignment.Center) {
            Ic("check", size = 15.dp, color = Color.White, sw = 2.6f)
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.gridLines(step: Float, w: Float, c: Color) {
    var x = 0f; while (x < size.width) { drawRect(c, Offset(x, 0f), Size(w, size.height)); x += step }
    var y = 0f; while (y < size.height) { drawRect(c, Offset(0f, y), Size(size.width, w)); y += step }
}

private fun optAnim(g: String, st: OS): Triple<String?, Int, Easing> = when {
    st.ok -> when (g) {
        "g1" -> Triple("gm-hop", 500, Mo.spring2); "g2" -> Triple("gm-thud", 500, Mo.spring2); "g3" -> Triple("gm-bob", 700, E_EASE)
        "g5" -> Triple("gm-snap", 500, Mo.spring2); "g6" -> Triple("gm-dash", 450, Mo.dec); "g10" -> Triple("gm-link", 550, Mo.spring2)
        "g9" -> Triple("gm-lift", 550, Mo.spring2); else -> Triple("pop", Mo.md, Mo.spring)
    }
    st.bad -> when (g) {
        "g1" -> Triple("gm-slide", 400, E_EASE); "g2" -> Triple("gm-tip", 500, E_EASE); "g3" -> Triple("gm-rock", 500, E_EASE)
        "g6" -> Triple("gm-stut", 360, LinearEasing); "g10" -> Triple("gm-jig", 450, E_EASE); else -> Triple("shake", 320, E_EASE)
    }
    else -> Triple(null, 0, LinearEasing)
}

@Composable
private fun Modifier.pressOpt(onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val down by src.collectIsPressedAsState()
    val y by animateDpAsState(if (down) 2.dp else 0.dp, tween(Mo.sm), label = "optY")
    return this.graphicsLayer { translationY = y.toPx() }.clickable(src, null) { EM.buzz(6); onClick() }
}

/** the options grid (.gm-opts .one / .four / gates / doors / plots) */
@Composable
internal fun Opts(g: String, rd: Rd, pick: Int?, onPick: (Int) -> Unit, extra: (@Composable (Int, OS) -> Unit)? = null) {
    val cols = when { "one" in rd.cls -> 1; "four" in rd.cls -> 4; "three" in rd.cls -> 3; else -> 2 }
    val gates = "gm-gates" in rd.cls
    val rowGap = if (g == "g2") 16.dp else 8.dp
    fun st(k: Int): OS = OS(if (pick == null) "" else if (rd.opts[k].ok) "ok" else if (k == pick) "bad" else "dim")
    Column(Modifier.fillMaxWidth().padding(top = if (g == "g2") 8.dp else 0.dp), verticalArrangement = Arrangement.spacedBy(rowGap)) {
        val idx = rd.opts.indices.toList()
        val rows: List<List<Int>> = if (gates) listOf(listOf(0, 1), listOf(2)) else idx.chunked(cols)
        for (row in rows) Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (k in row) {
                val s = st(k)
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    OptBox(g, rd.cls, k, s, pick, Modifier.fillMaxWidth().fillMaxHeight(), onClick = { onPick(k) }) { rd.opts[k].body(s) }
                    if (g == "g2") Handle(s, Modifier.align(Alignment.TopCenter))
                    extra?.invoke(k, s)
                }
            }
            if (!gates) repeat(cols - row.size) { Box(Modifier.weight(1f)) }
        }
    }
}

/** G2: the weight's handle above each option */
@Composable
private fun Handle(s: OS, modifier: Modifier) {
    val c = L3.c
    val col = when { s.ok -> c.ok; s.bad -> c.bad; else -> c.line2 }
    Canvas(modifier.size(26.dp, 12.dp).graphicsLayer { translationY = -7.5.dp.toPx() }) {  // top: -9px from the padding box (inside the 1.5 border)
        val w = 3.dp.toPx(); val r = 12.dp.toPx()
        val p = Path().apply {
            moveTo(w / 2, size.height); lineTo(w / 2, r - w / 2)
            arcTo(androidx.compose.ui.geometry.Rect(w / 2, w / 2, size.width - w / 2, 2 * r - w / 2), 180f, 180f, false)
            lineTo(size.width - w / 2, size.height)
        }
        drawPath(p, col, style = androidx.compose.ui.graphics.drawscope.Stroke(w))
    }
}

/* ── the feedback sheet ── */

@Composable
internal fun BoxScope.Feedback(g: String, ok: Boolean, title: String, gain: Int, why: String, last: Boolean, key: Any?, onNext: () -> Unit) {
    val c = L3.c; val gc = Tint.c; val bac = EM.isBac
    val rise = kfProgress(key, Mo.lg)
    val sh = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .graphicsLayer { translationY = size.height * (1f - Mo.dec.transform(rise())) }
            .elev(3, sh, c).clip(sh).background(if (ok) c.okCont else c.accCont)
            .drawBehind { drawRect(gc.gc, size = Size(size.width, 3.dp.toPx())) }
            .padding(start = 20.dp, end = 20.dp, top = 16.dp + 3.dp, bottom = LocalInsets.current.bottom + 16.dp),
    ) {
        val ink = if (ok) c.onOkCont else c.onAccCont
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (bac) Emb(g, 34.dp, 17.dp)
            else if (EM.st.presence[EM.st.stage] != "hidden") Box(
                Modifier.size(46.dp).kf("pop", Mo.md, Mo.spring2, key).clip(CircleShape).background(Color.White.a(if (c.dark) .08f else .55f)),
                contentAlignment = Alignment.BottomCenter,
            ) { Cmp(if (ok) "correct" else "cheer", 46.dp, crop = "bust") }
            Tx(title, Modifier.weight(1f), style = L3.t.h2.copy(lineHeight = 1.3.em), color = ink)
            if (ok) Row(
                Modifier.clip(Pill).then(if (bac) Modifier.background(mix(gc.gc, .18f, c.surface)) else Modifier.bgLinear(160f, 0f to gc.gc, 1f to gc.gcd).insetCss(Pill, 0f, -2f, 0f, Color.Black.a(.14f)))
                    .padding(start = 8.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val fg = if (bac) ink else Color.White
                Ic("gm-starf", size = 15.dp, color = fg)
                Tx(sgnLtr(gain), style = L3.t.num(13f, 700, 1.3f), color = fg)
            }
        }
        if (why.isNotEmpty()) Tx(why, Modifier.padding(top = 8.dp), style = L3.t.bodyS.copy(lineHeight = 1.6.em), color = ink)
        Btn(if (last) EM.t("النتيجة", "See result") else EM.t("التالي", "Next"), Modifier.padding(top = 12.dp), kind = if (ok) "ok" else "ink", size = "lg", block = true, onClick = onNext)
    }
}

/* ═══════════ the multiple-choice games ═══════════ */

@Composable
internal fun Play(g: String) {
    val rounds = remember(g) { roundsFor(g, Rng(seed())) }
    var i by remember { mutableIntStateOf(0) }
    var pts by remember { mutableIntStateOf(0) }
    var okN by remember { mutableIntStateOf(0) }
    val res = remember { mutableStateListOf<Boolean?>().apply { repeat(rounds.size) { add(null) } } }
    var pick by remember { mutableStateOf<Int?>(null) }
    var gain by remember { mutableIntStateOf(0) }
    var fast by remember { mutableStateOf(false) }
    var pop by remember { mutableIntStateOf(0) }
    var t0 by remember { mutableStateOf(TimeSource.Monotonic.markNow()) }
    val r = rounds[i]
    LaunchedEffect(i) { t0 = TimeSource.Monotonic.markNow() }
    val choose: (Int) -> Unit = { k ->
        if (pick == null) {
            val ok = r.opts[k].ok
            var gn = 0; var f = false
            if (ok) { gn = 10; if (g == "g6" && t0.elapsedNow().inWholeMilliseconds < 6000) { gn += 5; f = true }; pts += gn; okN++; pop++ }
            res[i] = ok; gain = gn; fast = f; pick = k
        }
    }
    val pk = pick
    val ok = pk != null && r.opts[pk].ok
    val last = i >= rounds.size - 1
    Shell(
        g, rounds.size, i, res, pts, pop, scrollKey = i,
        fb = if (pk == null) null else ({
            Feedback(
                g, ok, if (ok) (if (fast) EM.t("صحيح، وسريع", "Right, and quick") else EM.t("صحيح", "Right")) else EM.t("ليست هذه", "Not this one"),
                gain, r.why, last, i,
            ) { if (last) finish(g, okN, rounds.size, pts) else { pick = null; i++ } }
        }),
    ) {
        key(i) {
            val rs = RS(pk, if (pk == null) null else ok, pk?.let { r.opts[it] }, i, res)
            Tx(r.prompt, Modifier.fillMaxWidth().padding(vertical = 12.dp), style = L3.t.h2.copy(lineHeight = 1.4.em), align = TextAlign.Center)
            if (r.vis != null) Box(Modifier.fillMaxWidth().padding(bottom = 16.dp).kf("fade-up", Mo.md, Mo.dec, i)) { Column { r.vis.invoke(rs) } }
            Opts(g, r, pk, choose)
        }
    }
}

