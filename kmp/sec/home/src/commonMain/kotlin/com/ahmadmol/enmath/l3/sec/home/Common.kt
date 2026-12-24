package com.ahmadmol.enmath.l3.sec.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.KIND_IC
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.octPath
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/* ═══════════ data (EM.data.path / curriculum) ═══════════ */

/** one station of the path, with its lesson section (s.sec) and section index (s.si) */
class Stn(val j: J, val sec: J, val si: Int) {
    val id get() = j["id"].str
    val kind get() = j["kind"].str
    val state get() = j["state"].str
    val min get() = j["min"].int
    val progress: Float? get() = if (j.has("progress")) j["progress"].dbl.toFloat() else null
    val score: String? get() = j["score"].strOrNull
    /** the student's stars (0..3), null = none to show */
    val stars: Int? get() = if (j.has("stars")) j["stars"].int else null
    /** a test handed in below its pass mark: what it needs, else null */
    val again: String? get() = if (!j.has("need")) null else EM.t(
        "تحتاج ${pct(j["need"].int)} لتفتح المحطة التالية، وأفضل نتيجة لك ${pct(j["best"].int)}. أصلح أخطاءك ثم أعد الاختبار، بلا حد للمحاولات.",
        "You need ${pct(j["need"].int)} to open the next station; your best is ${pct(j["best"].int)}. Fix your mistakes, then retake it, as often as you like.",
    )
    val gain get() = j["gain"].int
    val why get() = j["why"]
    val count get() = j["count"].int
    val game get() = j["game"].str
    val title get() = EM.T(j)
}

fun allStations(stage: String): List<Stn> =
    D["path"][stage]["sections"].list.flatMapIndexed { si, s -> s["stations"].list.map { Stn(it, s, si) } }

/** EM.findStation */
fun findStation(id: String): Stn? {
    for (st in listOf("g9", "bac")) allStations(st).firstOrNull { it.id == id }?.let { return it }
    return null
}

/** EM.stationTarget: where a station leads (screen id + params) */
fun stationTarget(s: Stn): Pair<String, P> {
    if (s.state == "LOCKED") return "station" to p("id" to s.id)
    return when (s.kind) {
        "QUIZ" -> "quiz-start" to p("sid" to s.id)
        "UNIT_TEST" -> "unit-test" to p("sid" to s.id)
        "GAME" -> "game-intro" to p("g" to s.game)
        "MILESTONE" -> "reward" to p("kind" to "milestone")
        "REVIEW" -> "smart-review" to emptyMap()
        "FIX" -> "fix-round" to p("sid" to s.id)
        else -> "lesson" to p("sid" to s.id)
    }
}

internal fun curStation(): Stn = allStations(EM.st.stage).first { it.state == "CURRENT" }
internal fun isDone(s: Stn) = s.state == "COMPLETED" || s.state == "MASTERED"
internal fun greet() = when (EM.hour()) { in 4..11 -> EM.t("صباح الخير", "Good morning"); in 12..16 -> EM.t("مساء الخير", "Good afternoon"); else -> EM.t("مساء الخير", "Good evening") }

/** the unit shown on Home, with its book and progress (from the curriculum) */
internal class PUnit(val book: J, val u: J, val name: String) {
    val n get() = u["n"].int
    val p get() = u["p"].dbl.toFloat()
    val w get() = u["w"].int
    val bookId get() = book["id"].str
}

internal fun pathUnit(stage: String): PUnit {
    val u = D["path"][stage]["unit"]
    for (b in D["curriculum"][stage].list) {
        val f = b["units"].list.firstOrNull { it["n"].int == u["n"].int }
        if (f != null) return PUnit(b, f, EM.T(u))
    }
    return PUnit(J.NULL, u, EM.T(u))
}

internal fun unitArt(stage: String, bookId: String, n: Int) = if (stage == "bac") "u-bac-$n" else "u-g9-${if (bookId == "geo") "geo" else "alg"}-$n"

internal val KIND_ILL = mapOf(
    "LEARN" to "lightbulb", "PRACTICE" to "pencil", "CHALLENGE" to "rocket", "FIX" to "magnifier", "REVIEW" to "hourglass", "QUIZ" to "quiz",
    "UNIT_TEST" to "exam", "GAME" to "gamepad", "MILESTONE" to "trophy", "MOCK_EXAM" to "exam",
)
internal val SK_ART = mapOf(
    "g9" to listOf("u-g9-alg-1", "u-g9-alg-2", "u-g9-alg-3", "u-g9-geo-1"),
    "bac" to listOf("u-bac-1", "u-bac-2", "u-bac-3", "u-bac-5", "u-bac-7", "u-bac-11"),
)

/** stations that are objects on the trail rather than tiles */
internal class Special(val art: String, val size: Int)
internal val SPECIAL = mapOf("GAME" to Special("gamepad", 64), "UNIT_TEST" to Special("exam", 68), "MILESTONE" to Special("trophy", 86))
internal val ST_CLS = mapOf("LOCKED" to "locked", "AVAILABLE" to "available", "CURRENT" to "current", "IN_PROGRESS" to "current", "COMPLETED" to "completed", "MASTERED" to "mastered", "REVIEW_DUE" to "review")

/** each lesson zone takes a soft ground from the unit art's materials (EMA.P[m][1]); BAC: calmer inks */
private val MAT = mapOf("jade" to Color(0xFF17A889), "saffron" to Color(0xFFF6AE2D), "coral" to Color(0xFFF47657), "indigo" to Color(0xFF5A69E0), "slate" to Color(0xFF8C99A8), "dusk" to Color(0xFF7F89D8), "plum" to Color(0xFF8A5DA0))
private val ZONE_MAT = mapOf("g9" to listOf("jade", "saffron", "coral", "indigo"), "bac" to listOf("indigo", "slate", "dusk", "plum"))
internal fun zoneColor(stage: String, si: Int): Color = MAT.getValue(ZONE_MAT.getValue(stage)[si % 4])

internal fun kindName(kind: String) = EM.T(D["kinds"][kind])
internal fun stateName(state: String) = EM.T(D["stateNames"][state])

/* ═══════════ text helpers ═══════════ */

/** a left-to-right island (dir="ltr" spans) */
internal fun ltr(s: String) = "⁦$s⁩"
/** EM.n: a number in Inter */
internal fun n(v: Any) = "`$v`"
/** EM.pct */
internal fun pct(v: Int) = ltr("`$v%`")
/** EM.sgn */
internal fun sgn(v: Number, unit: String = "") = ltr("`${EM.sgn(v, unit)}`")

private val LH = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** CSS `font: <w> <size>/<line> <family>` (size in px of rem, follows the text-size setting) */
@Composable
internal fun ts(size: Float, w: Int = 400, line: Float = 1.3f, fam: FontFamily? = null, tnum: Boolean = false): TextStyle =
    TextStyle(fontSize = L3.t.sz(size), fontWeight = FontWeight(w), lineHeight = line.em, fontFamily = fam ?: L3.t.bodyFam, lineHeightStyle = LH)
        .let { if (tnum) it.copy(fontFeatureSettings = "tnum") else it }

@Composable internal fun rtl() = LocalLayoutDirection.current == LayoutDirection.Rtl

/**
 * CSS `line-height` below the font's own height (`font: 600 40px/1`): Skia keeps the natural line box, so the text is
 * measured freely, the box is forced to [h] and the glyphs are centred in it (half-leading), baselines carried along.
 */
internal fun Modifier.lineBox(h: TextUnit) = layout { m, c ->
    val p = m.measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val hp = h.roundToPx().coerceAtMost(c.maxHeight)
    val dy = (hp - p.height) / 2
    val lines = buildMap<AlignmentLine, Int> {
        p[FirstBaseline].takeIf { it != AlignmentLine.Unspecified }?.let { put(FirstBaseline, it + dy) }
        p[LastBaseline].takeIf { it != AlignmentLine.Unspecified }?.let { put(LastBaseline, it + dy) }
    }
    layout(p.width, hp, lines) { p.place(0, dy) }
}

/* ═══════════ drawing helpers (CSS gradients, the hero lattice) ═══════════ */

/** CSS linear-gradient(<deg>, stops…) over a box */
internal fun cssLinear(deg: Float, size: Size, vararg stops: Pair<Float, Color>, origin: Offset = Offset.Zero): Brush {
    val a = deg * PI.toFloat() / 180f
    val d = Offset(sin(a), -cos(a))
    val len = abs(size.width * d.x) + abs(size.height * d.y)
    val c = origin + Offset(size.width / 2, size.height / 2)
    return Brush.linearGradient(*stops, start = c - d * (len / 2), end = c + d * (len / 2))
}

/** CSS radial-gradient(<rx> <ry> at <center>, stops…): an elliptic glow */
internal fun DrawScope.ellipseGlow(center: Offset, rx: Float, ry: Float, vararg stops: Pair<Float, Color>) {
    if (rx <= 0f || ry <= 0f) return
    withTransform({ scale(1f, ry / rx, center) }) {
        drawCircle(Brush.radialGradient(*stops, center = center, radius = rx), radius = rx, center = center)
    }
}

/** radial-gradient(circle at fx fy, a, b) with the default farthest-corner size */
internal fun farRadial(size: Size, fx: Float, fy: Float, vararg stops: Pair<Float, Color>): Brush {
    val c = Offset(size.width * fx, size.height * fy)
    val rad = max(max(hypot(c.x, c.y), hypot(size.width - c.x, c.y)), max(hypot(c.x, size.height - c.y), hypot(size.width - c.x, size.height - c.y)))
    return Brush.radialGradient(*stops, center = c, radius = rad.coerceAtLeast(1f))
}

/** the subtle eight-point star lattice used on hero surfaces (56 px tiles, white 1.2 strokes) */
internal fun DrawScope.starLattice(alpha: Float) {
    val k = density
    val t = 56f * k
    val col = Color.White.copy(alpha = alpha)
    val st = Stroke(1.2f * k)
    var y = 0f
    while (y < size.height) {
        var x = 0f
        while (x < size.width) {
            translate(x, y) {
                drawRoundRect(col, Offset(16 * k, 16 * k), Size(24 * k, 24 * k), CornerRadius(3 * k), style = st)
                rotate(45f, Offset(28 * k, 28 * k)) { drawRoundRect(col, Offset(16 * k, 16 * k), Size(24 * k, 24 * k), CornerRadius(3 * k), style = st) }
            }
            x += t
        }
        y += t
    }
}

/** filter: drop-shadow(0 dy blur rgba(0,0,0,alpha)) around art (illustrations, characters) */
@Composable
internal fun Shadowed(dy: Dp, blur: Dp, alpha: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.graphicsLayer {
            translationY = dy.toPx()
            colorFilter = ColorFilter.tint(Color.Black.copy(alpha = alpha), BlendMode.SrcIn)
            val rr = blur.toPx() * .8f
            if (rr > 0f) renderEffect = BlurEffect(rr, rr, TileMode.Decal)
        }, contentAlignment = Alignment.Center) { content() }
        content()
    }
}

/** filter: grayscale(g) opacity(o) */
internal fun Modifier.gray(g: Float, o: Float): Modifier = graphicsLayer {
    colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1f - g) })
    alpha = o
}

/** places the content centred above this point (absolute, bottom = -gap) */
internal fun Modifier.above(gap: Dp): Modifier = layout { m, cs ->
    val pl = m.measure(Constraints())
    layout(cs.minWidth, cs.minHeight) { pl.place((cs.minWidth - pl.width) / 2, -pl.height - gap.roundToPx()) }
}

/* ═══════════ small kit pieces this file needs at sizes the core kit does not offer ═══════════ */

/** .bar with any height; [hl] = the inset 1px highlight of the hero bar */
@Composable
internal fun HBar(pct: Float, modifier: Modifier = Modifier, h: Dp = 8.dp, track: Color? = null, fill: Color? = null, hl: Boolean = false) {
    val c = L3.c
    val v by animateFloatAsState(pct.coerceIn(0f, 1f), tween(Mo.xl, easing = Mo.std), label = "hbar")
    val rt = rtl()
    Canvas(modifier.fillMaxWidth().height(h)) {
        val rr = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(track ?: c.surface3, cornerRadius = rr)
        val w = size.width * v
        if (w > 0f) {
            val x0 = if (rt) size.width - w else 0f
            drawRoundRect(fill ?: c.pri, Offset(x0, 0f), Size(w, size.height), rr)
            if (hl) drawRect(Color.White.copy(alpha = .35f), Offset(x0 + rr.x * .6f, 0f), Size((w - rr.x * 1.2f).coerceAtLeast(0f), 1.dp.toPx()))
        }
    }
}

/** .tag with the size overrides of this file (pop: 28 tall, pill) */
@Composable
internal fun HTag(txt: String, cls: String = "", icon: String? = null, modifier: Modifier = Modifier, h: Dp = 24.dp, pill: Boolean = false, padH: Dp = 8.dp) {
    val c = L3.c
    val (bg, fg) = when (cls) {
        "pri" -> c.priCont to c.onPriCont; "ok" -> c.okCont to c.onOkCont; "bad" -> c.badCont to c.onBadCont
        "gold" -> c.goldCont to c.ink; "hint" -> c.hintCont to c.onHintCont; "acc" -> c.accCont to c.onAccCont
        "line" -> Color.Transparent to c.ink2
        else -> c.surface2 to c.ink2
    }
    val sh = if (pill) Pill else r(8.dp)
    Row(
        modifier.height(h).clip(sh).background(bg).then(if (cls == "line") Modifier.border(1.dp, c.line2, sh) else Modifier).padding(horizontal = padH),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Ic(icon, size = 14.dp, color = fg, sw = 2.2f)
        Tx(txt, style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = fg, maxLines = 1, softWrap = false)
    }
}

/**
 * .btn at any height. [hero] = the white button on the coloured heroes (.hm-desk .btn, .hm-nb .btn): on-pri fill,
 * pri ink, no sheen, inset 0 -2 black .12 and a dark drop.
 */
@Composable
internal fun PBtn(
    label: String, modifier: Modifier = Modifier, kind: String = "pri", h: Dp = 52.dp, padH: Dp = 24.dp, block: Boolean = false,
    icon: String? = null, size: Float = 15f, hero: Boolean = false, onClick: () -> Unit,
) {
    val c = L3.c
    val (bg, fg) = when {
        hero -> c.onPri to c.pri
        kind == "ton" -> c.priCont to c.onPriCont
        kind == "txt" -> Color.Transparent to c.pri
        else -> c.pri to c.onPri
    }
    var m: Modifier = Modifier
    if (hero) m = m.dropShadow(Pill, Shadow(radius = 16.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = Color.Black.copy(alpha = .5f)))
    else if (kind == "pri") m = m.dropShadow(Pill, Shadow(radius = 18.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = mix(c.pri, .75f)))
    m = m.then(if (block) Modifier.fillMaxWidth() else Modifier).heightIn(min = h).clip(Pill).background(bg)
    if (!hero && kind == "pri") m = m.background(Brush.verticalGradient(0f to Color.White.copy(alpha = .16f), .55f to Color.White.copy(alpha = 0f)))
    if (kind != "txt") m = m.innerShadow(
        Pill,
        Shadow(radius = 0.dp, offset = DpOffset(0.dp, if (kind == "ton" && !hero) (-1.5).dp else (-2).dp), color = Color.Black.copy(alpha = if (hero) .12f else if (kind == "ton") .07f else .14f)),
    )
    // the caller's modifier (weight, align) goes on the outer box, so a weighted button leaves room for its siblings
    Box(modifier.then(if (block) Modifier.fillMaxWidth() else Modifier).press(scale = .975f, dy = 1.dp, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(m.padding(horizontal = padH), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) Ic(icon, size = 20.dp, color = fg)
            Tx(label, style = ts(size, 600, 1.2f, L3.t.bodyFam), color = fg, maxLines = 1, softWrap = false)
        }
    }
}

/** .sec-h with a trailing element (title left, a count or link at the end) */
@Composable
internal fun SecH(title: String, end: (@Composable RowScope.() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom,
    ) {
        Tx(title, Modifier.weight(1f).alignByBaseline(), style = L3.t.h2)
        if (end != null) end()
    }
}

/** .banner with free lead art and colours */
@Composable
internal fun HBanner(lead: @Composable () -> Unit, bg: Color, fg: Color, modifier: Modifier = Modifier, center: Boolean = false, text: String) {
    Row(
        modifier.fillMaxWidth().clip(r(16.dp)).background(bg).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = if (center) Alignment.CenterVertically else Alignment.Top,
    ) {
        lead()
        Tx(text, Modifier.weight(1f), style = L3.t.bodyS, color = fg)
    }
}

/* ═══════════ the station tile (ui.tile), with the options of this file ═══════════ */

/**
 * ui.tile: the raised clay octagon. [size] overrides --sz (64, current 84); [glyph] the glyph size (28 / 32);
 * [pressScale] the press scale of path tiles (.93); [lift] = .pn.is-open (translateY -2, scale 1.05).
 */
@Composable
internal fun HTile(
    state: String, kind: String = "LEARN", modifier: Modifier = Modifier, size: Dp? = null, progress: Float? = null, halo: Boolean = true,
    glyph: Dp? = null, pressScale: Float = 1f, lift: Boolean = false, haloT: (() -> Float)? = null, onClick: (() -> Unit)? = null,
) {
    val c = L3.c
    val st = ST_CLS[state] ?: "available"
    val sz = size ?: if (st == "current") 84.dp else 64.dp
    val gname = when (st) { "locked" -> "lock"; "completed" -> "check"; "mastered" -> "star"; "review" -> "refresh"; else -> KIND_IC[kind] ?: "book" }
    val fg = when (st) { "locked" -> c.ink3; "current", "completed" -> c.onPri; "mastered" -> c.surface; "review" -> c.acc; else -> c.pri }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) 5.dp else 0.dp, tween(Mo.d(120, 0), easing = Mo.std), label = "sink")
    val sc by animateFloatAsState(if (pressed) pressScale else if (lift) 1.05f else 1f, tween(if (pressed) 90 else Mo.md, easing = if (pressed) Mo.std else Mo.spring2), label = "tsc")
    val ty by animateDpAsState(if (lift && !pressed) (-2).dp else 0.dp, tween(Mo.md, easing = Mo.spring2), label = "tty")
    val path = remember { octPath() }
    Box(
        modifier.size(sz).graphicsLayer { scaleX = sc; scaleY = sc; translationY = ty.toPx() }
            .then(if (onClick != null) Modifier.clickable(src, null) { EM.buzz(6); onClick() } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (st == "current" && halo && size == null) {
            Canvas(Modifier.requiredSize(sz + 32.dp).graphicsLayer {
                val hv = haloT?.invoke()  // read per frame in the draw phase only (kmp-ai-kit, ui-guidelines rule 2)
                val s = if (hv == null) 1f else .9f + .18f * hv; scaleX = s; scaleY = s; alpha = if (hv == null) 1f else .6f + .4f * hv
            }) { drawCircle(Brush.radialGradient(listOf(mix(c.pri, .22f), Color.Transparent))) }
        }
        if (st == "current" && progress != null) {
            Canvas(Modifier.requiredSize(sz + 18.dp)) {
                val k = this.size.width / 100f
                drawCircle(c.priCont, 46 * k, style = Stroke(4 * k))
                if (progress > 0f) drawArc(c.pri, -90f, 360f * progress, false, Offset(4 * k, 4 * k), Size(92 * k, 92 * k), style = Stroke(4 * k, cap = StrokeCap.Round))
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val k = this.size.width / 100f
            val base = when (st) {
                "current", "completed" -> mix(c.pri, .62f, Color.Black); "mastered" -> mix(c.gold, .60f, Color.Black)
                "available" -> mix(c.pri, .45f, c.line2); "review" -> mix(c.acc, .45f, c.line2); "locked" -> c.line; else -> c.line2
            }
            scale(k, k, Offset.Zero) {
                translate(0f, 6f) { drawPath(path, base) }
                translate(0f, sink.toPx() / k) {
                    when (st) {
                        "locked" -> { drawPath(path, c.bg); drawPath(path, c.line2, style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))) }
                        "available" -> { drawPath(path, c.surface); drawPath(path, c.pri, style = Stroke(2.5f)) }
                        "current" -> drawPath(path, c.pri)
                        "completed" -> drawPath(path, c.pri, alpha = .92f)
                        "mastered" -> drawPath(path, c.gold)
                        "review" -> { drawPath(path, c.surface); drawPath(path, c.acc, style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 4f)))) }
                        else -> { drawPath(path, c.surface); drawPath(path, c.line2, style = Stroke(2f)) }
                    }
                    drawPath(path, Brush.verticalGradient(0f to Color.White.copy(alpha = .34f), .55f to Color.White.copy(alpha = 0f), 1f to Color.Black.copy(alpha = .08f), startY = 0f, endY = 100f), alpha = if (st == "locked") .4f else 1f)
                    if (st == "current" || st == "completed" || st == "mastered") rotate(-24f, Offset(34f, 26f)) {
                        drawOval(Color.White.copy(alpha = .32f), Offset(20f, 19f), Size(28f, 14f))
                    }
                }
            }
        }
        val gs = glyph ?: if (st == "current") 32.dp else 28.dp
        Box(Modifier.offset(y = sink - 1.5.dp)) {
            if (st == "mastered") StarGlyph(if (glyph != null) glyph else 30.dp, fg)
            else Ic(gname, size = gs, color = fg)
        }
    }
}

/** the eight-point star glyph (two rotated rounded squares on a 28 box) */
@Composable
internal fun StarGlyph(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val k = this.size.width / 28f
        scale(k, k, Offset.Zero) { for (a in listOf(0f, 45f)) rotate(a, Offset(14f, 14f)) { drawRoundRect(color, Offset(7f, 7f), Size(14f, 14f), CornerRadius(2f)) } }
    }
}

/* ═══════════ the skill tile (.hm-skt): a clay octagon per mastery level ═══════════ */

@Composable
internal fun SkTile(l: Int, modifier: Modifier = Modifier, weak: Boolean = false, onClick: (() -> Unit)? = null) {
    val c = L3.c
    val path = remember { octPath() }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) .94f else 1f, tween(if (pressed) 90 else Mo.md, easing = if (pressed) Mo.std else Mo.spring2), label = "sk")
    val ty by animateDpAsState(if (pressed) 2.dp else 0.dp, tween(if (pressed) 90 else Mo.md, easing = Mo.spring2), label = "sky")
    Box(
        modifier.graphicsLayer { scaleX = sc; scaleY = sc; translationY = ty.toPx() }
            .then(if (onClick != null) Modifier.clickable(src, null) { EM.buzz(6); onClick() } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val k = size.width / 100f
            val b = when (l) { 0 -> Color.Transparent; 2 -> mix(c.pri, .55f, Color.Black); 3 -> mix(c.pri, .6f, Color.Black); 4 -> mix(c.gold, .58f, Color.Black); else -> mix(c.pri, .3f, c.line2) }
            val t = when (l) { 0 -> c.surface2; 1 -> mix(c.pri, .2f, c.surface); 2 -> mix(c.pri, .48f, c.surface); 3 -> c.pri; else -> c.gold }
            scale(k, k, Offset.Zero) {
                if (l > 0) translate(0f, 7f) { drawPath(path, b) }
                drawPath(path, t)
                if (l == 0) drawPath(path, c.line2, style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f))))
                if (l > 0) drawPath(path, Brush.verticalGradient(0f to Color.White.copy(alpha = .34f), .55f to Color.White.copy(alpha = 0f), 1f to Color.Black.copy(alpha = .08f), startY = 0f, endY = 100f))
            }
            if (weak) {
                val rt = layoutDirection == LayoutDirection.Rtl
                val d = 10.dp.toPx()
                val cx = if (rt) -3.dp.toPx() + d / 2 else size.width + 3.dp.toPx() - d / 2
                val cy = -3.dp.toPx() + d / 2
                drawCircle(c.surface, d / 2, Offset(cx, cy))
                drawCircle(c.bad, d / 2 - 2.dp.toPx(), Offset(cx, cy))
            }
        }
        if (l == 4) BoxWithSize { w -> StarGlyph(w * .46f, c.onPri, Modifier.offset(y = -(w * .04f))) }
    }
}

/** a box that hands its own width to its content (for % sizes) */
@Composable
internal fun BoxWithSize(content: @Composable BoxScope.(Dp) -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content(maxWidth) }
}

/** the round ITile fallback-free label row used in sheets: a pill with art + text (.hm-rw span, .hm-chip, .pm) */
@Composable
internal fun ArtPill(
    h: Dp, bg: Color, padStart: Dp, padEnd: Dp, gap: Dp, parts: List<String>, style: TextStyle, color: Color, modifier: Modifier = Modifier,
    lead: @Composable () -> Unit,
) {
    Row(
        modifier.height(h).clip(Pill).background(bg).padding(start = padStart, end = padEnd),
        horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically,
    ) {
        lead()
        // each text run is its own flex item in the prototype (a number span, then the word), so the gap repeats
        parts.forEach { Tx(it, style = style, color = color, maxLines = 1, softWrap = false) }
    }
}

/** a rotated rounded square (the small mosaic diamonds) */
@Composable
internal fun Diamond(size: Dp, color: Color, radius: Dp = 2.dp, modifier: Modifier = Modifier, ring: Color? = null, ringW: Dp = 1.5.dp) {
    Box(modifier.size(size).graphicsLayer { rotationZ = 45f }.clip(r(radius)).background(color).then(if (ring != null) Modifier.border(ringW, ring, r(radius)) else Modifier))
}

/** whether text is large (data-fs-large) */
internal val fsLarge get() = EM.st.fs >= 1.3f

/** .itile-like round badge used by special stations (.sb) */
@Composable
internal fun RoundBadge(icon: String, bg: Color, fg: Color, ring: Color?, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(
        modifier.size(26.dp).then(if (ring == null) Modifier.dropShadow(CircleShape, Shadow(radius = 10.dp, spread = (-4).dp, offset = DpOffset(0.dp, 3.dp), color = Color(16, 20, 30).copy(alpha = .08f))) else Modifier)
            .clip(CircleShape).background(bg).then(if (ring != null) Modifier.border(1.dp, ring, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) { Ic(icon, size = 16.dp, color = fg) }
}

/**
 * CSS border-box: a 1px border adds to the box. The kit's Card and LiList draw their border inside the padding,
 * so a bordered .card takes 17 of padding here and a .list wraps its rows in a 1 inset.
 */
internal val CardPad = androidx.compose.foundation.layout.PaddingValues(17.dp)

@Composable
internal fun BList(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) =
    com.ahmadmol.enmath.l3.ui.LiList(modifier) { Column(Modifier.fillMaxWidth().padding(1.dp), content = content) }

/** the 16 px / 1.55 line box an inline overline sits in, as a line height of 12 px text */
internal const val STRUT = 24.8f / 12f

/** .overline: a block takes the body line height (1.55); an inline overline sits in a 16 px line box ([STRUT]) */
@Composable
internal fun Ovl(txt: String, modifier: Modifier = Modifier, color: Color = L3.c.ink3, line: Float = 1.55f) =
    Tx(if (EM.st.lang == "en") txt.uppercase() else txt, modifier, style = L3.t.overline.copy(lineHeight = line.em), color = color)
