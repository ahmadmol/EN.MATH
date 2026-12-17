package com.ahmadmol.enmath.l3.sec.assess

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.cls
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* The assess.js style layer (EM.css blocks) as Compose pieces. px = dp. */

internal val G = 20.dp

/** n ch of the body font at [px] (max-width: 32ch) */
@Composable
internal fun ch(n: Int, px: Float = 14f): Dp = (n * .6f * px * EM.st.fs).dp

/** margin-inline-end (negative values overlap the next sibling) */
internal fun Modifier.marginEnd(d: Dp): Modifier = layout { m, c ->
    val p = m.measure(c)
    layout((p.width + d.roundToPx()).coerceAtLeast(0), p.height) { p.placeRelative(0, 0) }
}

/** ::before { inset: top side bottom; border-radius: 50%; background: radial-gradient(closest-side, color, transparent) } */
internal fun Modifier.radGlow(top: Float, side: Float, bottom: Float, color: Color): Modifier = drawBehind {
    val l = size.width * side; val rr = size.width * (1f - side)
    val t = size.height * top; val b = size.height * (1f - bottom)
    val w = rr - l; val h = b - t
    if (w <= 0f || h <= 0f) return@drawBehind
    val ctr = Offset((l + rr) / 2f, (t + b) / 2f)
    scale(1f, h / w, ctr) { drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), ctr, w / 2f), w / 2f, ctr) }
}

/* ── motion (off when static or reduced) ── */

/** as-rise: fade in, 12 dp up */
@Composable
internal fun Modifier.rise(delayMs: Int, dur: Int = 320): Modifier {
    if (Mo.still) return this
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(delayMs.toLong()); a.animateTo(1f, tween(dur, easing = Mo.dec)) }
    return graphicsLayer { alpha = a.value; translationY = 12.dp.toPx() * (1f - a.value) }
}

/** as-pop: scale .5 → 1 with the spring2 overshoot */
@Composable
internal fun Modifier.pop(delayMs: Int, dur: Int = 600, from: Float = .5f, ease: Easing = Mo.spring2): Modifier {
    if (Mo.still) return this
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(delayMs.toLong()); a.animateTo(1f, tween(dur, easing = LinearEasing)) }
    return graphicsLayer {
        val e = ease.transform(a.value)
        val s = from + (1f - from) * e
        scaleX = s; scaleY = s; alpha = e.coerceIn(0f, 1f)
    }
}

/** countUp: result counters count up once (900 ms, ease-out cubic, 180 ms late) */
@Composable
internal fun countUp(to: Int): Int {
    if (Mo.still || to == 0) return to
    val a = remember(to) { Animatable(0f) }
    LaunchedEffect(to) { delay(180); a.animateTo(1f, tween(900, easing = LinearEasing)) }
    val k = a.value
    return kotlin.math.round(to * (1f - (1f - k) * (1f - k) * (1f - k))).toInt()
}

/* ── art ── */

/** an illustration with the CSS drop-shadow under it (silhouette, offset, blurred) */
@Composable
internal fun ShadowIll(name: String, size: Dp, dy: Dp = 14.dp, blur: Dp = 16.dp, alpha: Float = .14f, modifier: Modifier = Modifier) {
    Box(modifier) {
        Ill(
            name, size,
            Modifier.graphicsLayer {
                translationY = dy.toPx(); this.alpha = alpha
                val br = blur.toPx() / 2f
                if (br > 0f) renderEffect = BlurEffect(br, br)
                compositingStrategy = CompositingStrategy.Offscreen
            }.drawWithContent { drawContent(); drawRect(Color.Black, blendMode = BlendMode.SrcIn) },
        )
        Ill(name, size)
    }
}

/** .as-hart: the art stage of an intro (radial glow behind, bottom aligned) */
@Composable
internal fun Hart(content: @Composable RowScope.() -> Unit) {
    val c = L3.c
    Row(
        Modifier.heightIn(min = 112.dp).radGlow(.10f, .08f, -.04f, mix(c.pri, .20f)).padding(top = 8.dp),
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center, content = content,
    )
}

/** .as-hart > .art: pops in, with its shadow */
@Composable
internal fun HartArt(name: String, size: Dp) = ShadowIll(name, size, modifier = Modifier.pop(0, 600))

/** .as-hero / .as-rhero column */
@Composable
internal fun HeroCol(top: Dp = 12.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = G, end = G, top = top, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), content = content,
    )
}

/** .as-hero h1 / .as-rhero h1: centred, text-wrap: balance (the narrowest width that keeps the line count) */
@Composable
internal fun H1(text: String, modifier: Modifier = Modifier) {
    val style = L3.t.h1
    val tm = rememberTextMeasurer()
    val dir = LocalLayoutDirection.current
    val dens = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        val max = constraints.maxWidth
        val w = remember(text, style, max, dir) {
            fun lines(px: Int) = tm.measure(text, style, layoutDirection = dir, constraints = androidx.compose.ui.unit.Constraints(maxWidth = px)).lineCount
            val n = if (max == androidx.compose.ui.unit.Constraints.Infinity) 1 else lines(max)
            if (n <= 1) max else {
                var lo = max / n; var hi = max
                while (lo < hi) { val mid = (lo + hi) / 2; if (lines(mid) <= n) hi = mid else lo = mid + 1 }
                minOf(max, hi + 2) // a hair of slack: Tx lays the same text out
            }
        }
        Tx(text, if (w == max) Modifier else Modifier.width(with(dens) { w.toDp() }), style = style, align = TextAlign.Center)
    }
}

/** .as-meta .tag: 30 high pill on the surface */
@Composable
internal fun MetaTag(txt: String, icon: String) {
    val c = L3.c
    Row(
        Modifier.height(30.dp).hl(Pill, c).clip(Pill).background(c.surface).border(1.dp, c.line, Pill).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 14.dp, color = c.ink2, sw = 2.2f)
        Tx(txt, style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = c.ink2, maxLines = 1, softWrap = false)
    }
}

@Composable
internal fun MetaRow(metas: List<Pair<String, String>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        metas.forEach { (icon, txt) -> MetaTag(txt, icon) }
    }
}

/* ── intro pieces ── */

internal class RuleI(val icon: String, val b: String, val s: String? = null, val tile: String = "")

/** .as-rules: a raised card of rules with hairlines */
@Composable
internal fun Rules(items: List<RuleI>) {
    val c = L3.c
    val sh = r(24.dp)
    Column(
        Modifier.padding(horizontal = G).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.forEachIndexed { i, it ->
            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                ITile(it.icon, tone = it.tile, size = "sm")
                Column(Modifier.weight(1f)) {
                    Tx(it.b, style = L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em))
                    if (it.s != null) Tx(it.s, Modifier.padding(top = 2.dp), style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.5.em), color = c.ink2)
                }
            }
        }
    }
}

/** «What it covers»: up to six skills with a mastery glyph */
@Composable
internal fun Covers(keys: List<String>) {
    val c = L3.c
    val sh = r(24.dp)
    Sec(tr("ما يغطيه", "What it covers"))
    Column(
        Modifier.padding(horizontal = G).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        keys.map { tr(skillOf(it)) }.distinct().take(6).forEachIndexed { i, s ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Mg(listOf(3, 2, 3, 1, 2, 2)[i % 6], 26.dp)
                Tx(s, Modifier.weight(1f), style = L3.t.bodyS)
            }
        }
    }
}

/* ── result pieces ── */

/** the hero ring of the result screens (.as-rvis .ring): tinted track, glowing value, fills once */
@Composable
internal fun HeroRing(pct: Float, size: Dp, sw: Dp, cls: String = "", inner: @Composable BoxScope.() -> Unit) {
    val c = L3.c
    val vcol = when (cls) { "ok" -> c.ok; "acc" -> c.acc; else -> c.pri }
    val trk = mix(c.pri, .12f, c.surface3)
    val target = pct.coerceIn(0f, 1f)
    val a = remember { Animatable(if (Mo.reward == 0) target else 0f) }
    LaunchedEffect(target) { a.animateTo(target, tween(Mo.reward, easing = Mo.std)) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = sw.toPx(); val d = this.size.width - w
            drawArc(trk, 0f, 360f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
        }
        // drop-shadow(0 0 5px value 45%)
        val pad = 12.dp
        Canvas(Modifier.requiredSize(size + pad * 2).graphicsLayer { renderEffect = BlurEffect(4.dp.toPx(), 4.dp.toPx()) }) {
            val w = sw.toPx(); val p = pad.toPx(); val d = this.size.width - 2 * p - w
            val sweep = 360f * a.value
            if (sweep > 0f) drawArc(mix(vcol, .45f), -90f, if (rtl) -sweep else sweep, false, Offset(p + w / 2, p + w / 2), Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
        }
        Canvas(Modifier.fillMaxSize()) {
            val w = sw.toPx(); val d = this.size.width - w
            val sweep = 360f * a.value
            if (sweep > 0f) drawArc(vcol, -90f, if (rtl) -sweep else sweep, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
        }
        Box(contentAlignment = Alignment.Center, content = inner)
    }
}

/** ui.bar inside .as-anim: grows from the start edge once (1 s, 250 ms late); [from] = gradient start colour */
@Composable
internal fun GBar(pct: Float, modifier: Modifier = Modifier, cls: String = "", h: Dp = 8.dp, grow: Boolean = true, from: Color? = null) {
    val c = L3.c
    val f = when (cls) { "ok" -> c.ok; "gold" -> c.gold; "acc" -> c.acc; "bad" -> c.bad; else -> c.pri }
    val a = remember { Animatable(if (!grow || Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { if (a.value < 1f) { delay(250); a.animateTo(1f, tween(1000, easing = Mo.std)) } }
    val v by animateFloatAsState(pct.coerceIn(0f, 1f), tween(Mo.xl, easing = Mo.std), label = "gbar")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.fillMaxWidth().height(h)) {
        val rr = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(c.surface3, cornerRadius = rr)
        val w = size.width * v * a.value
        if (w > 0f) {
            val x0 = if (rtl) size.width - w else 0f
            if (from != null) {
                val br = if (rtl) Brush.horizontalGradient(listOf(f, from), startX = x0, endX = x0 + w) else Brush.horizontalGradient(listOf(from, f), startX = x0, endX = x0 + w)
                drawRoundRect(br, Offset(x0, 0f), Size(w, size.height), rr)
            } else drawRoundRect(f, Offset(x0, 0f), Size(w, size.height), rr)
        }
    }
}

internal class StatI(val v: String, val l: String, val icon: String, val cls: String)

/** .as-stats.stat3: three raised tiles that rise in one after another */
@Composable
internal fun StatTiles(items: List<StatI>) {
    val c = L3.c
    val sh = r(16.dp)
    @Composable
    fun one(s: StatI, i: Int, m: Modifier) {
        Column(
            m.rise(250 + 80 * i).elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 9.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Ic(s.icon, size = 20.dp, color = c.cls(s.cls) ?: c.pri)
            Tx(s.v, Modifier.lineBox(22f), style = L3.t.h2.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum"), align = TextAlign.Center)
            Tx(s.l, style = L3.t.micro.copy(lineHeight = 1.55.em, letterSpacing = 0.em), color = c.ink2, align = TextAlign.Center)
        }
    }
    if (EM.st.fs >= 1.3f) Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) { items.forEachIndexed { i, s -> one(s, i, Modifier.fillMaxWidth()) } }
    else Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, s -> one(s, i, Modifier.weight(1f).fillMaxHeight()) }
    }
}

/** .as-est: «Estimate» pill (on the pri hero card: on-pri tint) */
@Composable
internal fun Estimate(onPri: Boolean = false) {
    val c = L3.c
    val fg = if (onPri) c.onPri else c.ink2
    Row(
        Modifier.clip(Pill).background(if (onPri) mix(c.onPri, .16f) else c.surface2).padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic("info", size = 16.dp, color = fg)
        Tx(tr("تقديرية", "Estimate"), style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = fg, maxLines = 1, softWrap = false)
    }
}

/** trendSVG: the estimated mark over time (viewBox 320 × h, max 200), line draws in, dots pop */
@Composable
internal fun Trend(pts: List<HPt>, hh: Float = 120f) {
    val c = L3.c; val f = L3.f
    val tm = rememberTextMeasurer()
    val dir = LayoutDirection.Ltr // the svg is dir=ltr: its labels («5 كانون الأول») lay out left to right
    val still = Mo.still
    val line = remember { Animatable(if (still) 1f else 0f) }
    val area = remember { Animatable(if (still) 1f else 0f) }
    val clock = remember { Animatable(if (still) 100_000f else 0f) }
    LaunchedEffect(Unit) {
        if (still) return@LaunchedEffect
        launch { line.animateTo(1f, tween(900, easing = Mo.std)) }
        launch { delay(350); area.animateTo(1f, tween(900, easing = Mo.std)) }
        val end = pts.size * 110f + 900f
        launch { clock.animateTo(end, tween(end.toInt(), easing = LinearEasing)) }
    }
    Canvas(Modifier.fillMaxWidth().aspectRatio(320f / hh)) {
        val k = size.width / 320f
        val pad = 22f; val mx = 200f; val n = pts.size
        fun sx(i: Int) = (pad + (i.toFloat() / maxOf(1, n - 1)) * (320f - 2 * pad)) * k
        fun sy(v: Float) = (hh - pad - (v / mx) * (hh - 2 * pad - 6f)) * k
        val dash = PathEffect.dashPathEffect(floatArrayOf(2f * k, 4f * k))
        for (g in listOf(0f, 100f, 200f)) drawLine(c.line, Offset(pad * k, sy(g)), Offset((320f - pad) * k, sy(g)), strokeWidth = k, pathEffect = dash)
        if (n == 0) return@Canvas
        val lp = Path().apply { pts.forEachIndexed { i, p -> if (i == 0) moveTo(sx(i), sy(p.v.toFloat())) else lineTo(sx(i), sy(p.v.toFloat())) } }
        val ap = Path().apply {
            pts.forEachIndexed { i, p -> if (i == 0) moveTo(sx(i), sy(p.v.toFloat())) else lineTo(sx(i), sy(p.v.toFloat())) }
            lineTo(sx(n - 1), sy(0f)); lineTo(sx(0), sy(0f)); close()
        }
        drawPath(ap, mix(c.pri, .12f), alpha = area.value)
        val seg = if (line.value >= 1f) lp else Path().also { d -> val pm = PathMeasure(); pm.setPath(lp, false); pm.getSegment(0f, pm.length * line.value, d, true) }
        drawPath(seg, c.pri, style = Stroke(2.5f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val vSt = TextStyle(fontFamily = f.latin, fontWeight = FontWeight.W600, fontSize = (11f * k).toSp(), color = c.ink2)
        val lSt = TextStyle(
            fontFamily = f.body, fontWeight = FontWeight.W500, fontSize = (10.5f * k).toSp(), color = c.ink3,
            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
        )
        pts.forEachIndexed { i, p ->
            val last = i == n - 1
            val e = ((clock.value - (i * 110f + 450f)) / 400f).coerceIn(0f, 1f)
            val s = .5f + .5f * Mo.spring2.transform(e)
            val al = e.coerceIn(0f, 1f)
            val ctr = Offset(sx(i), sy(p.v.toFloat()))
            val rad = (if (last) 6f else 4.5f) * k
            if (al > 0f) scale(s, s, ctr) {
                drawCircle(if (last) c.pri else c.surface, rad, ctr, alpha = al)
                drawCircle(if (last) c.surface else c.pri, rad, ctr, alpha = al, style = Stroke((if (last) 3f else 2.5f) * k))
            }
            val vr = tm.measure(p.v.toString(), vSt)
            drawText(vr, topLeft = Offset(ctr.x - vr.size.width / 2f, ctr.y - 10f * k - vr.firstBaseline))
            val lr = tm.measure(p.l, lSt, layoutDirection = dir)
            drawText(lr, topLeft = Offset(sx(i) - lr.size.width / 2f, (hh - 4f) * k - lr.firstBaseline))
        }
    }
}

/** a figure read left to right inside RTL text (`<b class="num">141<span>/200</span></b>`) */
@Composable
internal fun Ltr(content: @Composable () -> Unit) = androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)

/** a CSS grid of equal columns */
@Composable
internal fun Grid(n: Int, cols: Int, gap: Dp, modifier: Modifier = Modifier, cell: @Composable (Int) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        for (row in 0 until (n + cols - 1) / cols) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            for (col in 0 until cols) {
                val k = row * cols + col
                Box(Modifier.weight(1f)) { if (k < n) cell(k) }
            }
        }
    }
}

/** .qpal button: answered (pri-cont), flagged (accent dot), current; [strip] = the exam's 40-high strip */
@Composable
internal fun PalBtn(num: Int, ans: Boolean, flag: Boolean, cur: Boolean, strip: Boolean, onClick: () -> Unit) {
    val c = L3.c
    val sh = r(if (strip) 10.dp else 12.dp)
    val bg = when { strip && cur -> c.pri; ans -> c.priCont; else -> c.surface }
    val fg = when { strip && cur -> c.onPri; ans -> c.onPriCont; else -> c.ink }
    val bd = when { cur -> c.pri; ans -> Color.Transparent; else -> c.line2 }
    Box(Modifier.fillMaxWidth().press(scale = .95f, onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().then(if (strip) Modifier.height(40.dp) else Modifier.aspectRatio(1f).heightIn(min = 44.dp))
                .clip(sh).background(bg).border(if (cur && !strip) 2.5.dp else 1.5.dp, bd, sh),
            contentAlignment = Alignment.Center,
        ) { Tx("$num", style = L3.t.num(13f, 600, 1f).copy(fontFeatureSettings = ""), color = fg) }
        if (flag) Box(
            Modifier.align(AbsoluteAlignment.TopRight).absoluteOffset(3.dp, (-3).dp).size(10.dp).clip(CircleShape).background(c.acc).border(2.dp, c.surface, CircleShape),
        )
    }
}

/** .as-lead: a fixed art slot for list rows */
@Composable
internal fun Lead(name: String, size: Dp = 44.dp) = Box(Modifier.size(size), contentAlignment = Alignment.Center) { Ill(name, size) }

/** a row that keeps CSS physical/logical widths: tx 42 % | bar | 50 */
@Composable
internal fun Fill(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) = Box(modifier.fillMaxWidth(), content = content)

/**
 * .overline: 12 px in the body's 1.55 (a flex item: 18.6 tall). [inline] = a span straight in a block (.next, .card, .grow):
 * it sits on the block's 16 px / 1.55 strut, a 24.8 line.
 */
@Composable
internal fun Ov(txt: String, modifier: Modifier = Modifier, color: Color = L3.c.ink3, inline: Boolean = false) =
    Tx(if (EM.st.lang == "en") txt.uppercase() else txt, modifier, style = L3.t.overline.copy(lineHeight = if (inline) (24.8f / 12f).em else 1.55.em), color = color)

/**
 * A CSS line-height below the font's own height (line-height: 1 / 1.1): desktop Compose keeps the font's height, so the
 * box is forced to [px] (scaled with the font size) and the text centred in it. Alignment lines pass through.
 */
internal fun Modifier.lineBox(px: Float): Modifier = layout { m, c ->
    val p = m.measure(c.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
    val hh = (px * EM.st.fs).dp.roundToPx()
    layout(p.width, hh) { p.placeRelative(0, (hh - p.height) / 2) }
}

@Composable
internal fun MaxW(n: Int, px: Float = 14f): Modifier = Modifier.widthIn(max = ch(n, px))
