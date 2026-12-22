package com.ahmadmol.enmath.l3.sec.plan

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Th
import com.ahmadmol.enmath.l3.core.LocalL3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Radio
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Stat
import com.ahmadmol.enmath.l3.ui.Stat3
import com.ahmadmol.enmath.l3.ui.Switch
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/* ═══════════ shared ═══════════ */

private class Topic(val icon: String, val title: Pair<String, String>, val sub: Pair<String, String>)

private fun topics(): List<Topic> = EM.progress?.let { pr ->
    val cur = D["path"][EM.st.stage]["sections"].list.flatMap { it["stations"].list }.firstOrNull { it["state"].str == "CURRENT" }
    listOfNotNull(
        cur?.let { Topic("book", it.ae, "المحطة الحالية" to "Current station") },
        pr.due.size.takeIf { it > 0 }?.let { Topic("refresh", com.ahmadmol.enmath.l3.core.reviewTitle(it), "مستحقة اليوم" to "Due today") },
        pr.open.size.takeIf { it > 0 }?.let { Topic("wrench", com.ahmadmol.enmath.l3.core.fixTitle(it), "من دفتر الأخطاء" to "From the notebook") },
        if (EM.isBac) Topic("timer", "تمرين امتحان" to "Exam exercise", "دون أدوات" to "No tools") else null,
        Topic("notebook", "دراسة حرة" to "Free study", "من كتابك أو دفترك" to "From your book or notes"),
    )
} ?: if (EM.isBac) listOf(
    Topic("book", "إزالة عدم التعيين 0/0" to "Removing 0/0", "المحطة الحالية" to "Current station"),
    Topic("refresh", "مراجعة 12 بطاقة" to "Review 12 cards", "مستحقة اليوم" to "Due today"),
    Topic("timer", "تمرين امتحان" to "Exam exercise", "دون أدوات" to "No tools"),
    Topic("notebook", "دراسة حرة" to "Free study", "من كتابك أو دفترك" to "From your book or notes"),
) else listOf(
    Topic("book", "كسور مختزلة" to "Reduced fractions", "المحطة الحالية" to "Current station"),
    Topic("refresh", "مراجعة مستحقة" to "Due review", "5 بطاقات" to "5 cards"),
    Topic("wrench", "إصلاح أخطائي" to "Fix my mistakes", "خطآن" to "Two mistakes"),
    Topic("notebook", "دراسة حرة" to "Free study", "من كتابك أو دفترك" to "From your book or notes"),
)

private fun topic(): Topic = topics().getOrElse(focusCfg.topic) { topics()[0] }

private fun fmt(s: Int) = "${(s / 60).toString().padStart(2, '0')}:${(s % 60).toString().padStart(2, '0')}"

private val EASE_IN_OUT = CubicBezierEasing(.42f, 0f, .58f, 1f)

/** a CSS keyframe track: [pts] are (offset 0..1, value); [ease] applies per segment, as animation-timing-function does */
private fun kf(t: Float, vararg pts: Pair<Float, Float>, ease: Easing = EASE_IN_OUT): Float {
    for (i in 0 until pts.size - 1) {
        val (a, va) = pts[i]; val (b, vb) = pts[i + 1]
        if (t <= b) { val u = if (b > a) ((t - a) / (b - a)).coerceIn(0f, 1f) else 1f; return va + (vb - va) * ease.transform(u) }
    }
    return pts.last().second
}

/** elapsed animation time (ms) that only advances while [running]: CSS animation-play-state */
@Composable
private fun rememberClock(running: Boolean): State<Long> {
    val t = remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (true) withFrameMillis { now -> t.longValue += now - last; last = now }
    }
    return t
}

/** .player-top: the bare top row of immersive screens */
@Composable
private fun PlayerTop(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = LocalInsets.current.top, start = 8.dp, end = 8.dp).heightIn(min = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = content,
    )
}

/** .scr-foot on a transparent background */
@Composable
private fun ClearFoot(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = LocalInsets.current.bottom + 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), content = content,
    )
}

/** .scr.pg-calm: the soft radial wash of the break and done screens */
private fun Modifier.calm(c: com.ahmadmol.enmath.l3.core.L3Colors) = drawBehind {
    drawRect(c.bg)
    ellipseGrad(size.width * .5f, size.height * .32f, size.width * 1.3f, size.height * .6f, 0f to c.priSoft, .72f to c.bg)
}

/** pop: scale .6 → 1 and fade in (d-xl, spring2) after [delayMs] */
@Composable
private fun Modifier.pop(delayMs: Int = 0): Modifier {
    val a = remember { Animatable(if (Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { if (!Mo.still) { delay(delayMs.toLong()); a.animateTo(1f, tween(Mo.xl, easing = Mo.spring2)) } }
    return graphicsLayer { val s = .6f + .4f * a.value; scaleX = s; scaleY = s; alpha = a.value.coerceIn(0f, 1f) }
}

/* ═══════════ focus: setup (SCR-FOC-01) ═══════════ */

@Composable
internal fun FocusSetup() {
    val c = L3.c
    val F = focusCfg
    Page(
        EM.t("جلسة تركيز", "Focus session"),
        foot = { Btn(EM.t("ابدأ ${F.min} دقيقة", "Start ${F.min} minutes"), block = true, size = "lg", icon = "play") { EM.go("focus-run", mapOf("min" to F.min)) } },
    ) {
        val sh = r(24.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
                .drawBehind { drawRect(cssLinear(150f, size, 0f to c.priSoft, .8f to c.surface)) }
                .border(1.dp, c.line, sh).padding(horizontal = 21.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtHero { Ill("hourglass", 84.dp) }
            Tx(
                EM.t("مؤقت هادئ بلا نقاط ولا سباق. تستطيع الإيقاف في أي لحظة، وتُحسب الدقائق التي درستها.", "A calm timer with no points and no race. Stop any time; the minutes you studied still count."),
                Modifier.weight(1f), style = L3.t.bodyS, color = c.ink2,
            )
        }
        Sec(EM.t("المدة", "Length"))
        Row(Modifier.padding(horizontal = 20.dp).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15 to ("قصيرة" to "Short"), 25 to ("معتادة" to "Classic"), 45 to ("عميقة" to "Deep")).forEach { (m, l) ->
                val on = F.min == m
                val bs = r(16.dp)
                Column(
                    Modifier.weight(1f).press(scale = .96f) { F.min = m }.elev(1, bs, c).hl(bs, c).clip(bs)
                        .background(if (on) c.priSoft else c.surface).border(if (on) 2.5.dp else 1.5.dp, if (on) c.pri else c.line2, bs)
                        .padding(horizontal = 9.5.dp, vertical = 13.5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Ring(m / 60f, 56.dp, 5.dp) { Tx("$m", style = ts(18.4f, 600, 1f, L3.f.display, tnum = true)) }
                    Tx("${EM.t("دقيقة", "min")} · ${EM.T(l)}", style = ts(12f, 500, 1.3f), color = c.ink2, align = TextAlign.Center)
                }
            }
        }
        Tx(EM.t("ثم استراحة ${if (F.min >= 45) 10 else 5} دقائق", "Then a ${if (F.min >= 45) 10 else 5}-minute break"), Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp), style = L3.t.micro, color = c.ink3)
        Sec(EM.t("ماذا ستدرس؟", "What will you study?"))
        LiList {
            topics().forEachIndexed { i, x ->
                Li(EM.T(x.title), sub = EM.T(x.sub), icon = x.icon, tile = if (i == F.topic) "" else "mute", chev = false, end = { Radio(i == F.topic) }) { F.topic = i }
            }
        }
        Sec(EM.t("أثناء الجلسة", "During the session"))
        LiList {
            Li(
                EM.t("إخفاء إشعارات التطبيق", "Hold app notifications"), sub = EM.t("تعود بعد الجلسة", "They come back after"), icon = "bell", chev = false,
                end = { Switch(F.quiet, label = EM.t("إخفاء الإشعارات", "Hold notifications")) { F.quiet = !F.quiet } },
            )
            Li(EM.t("نغمة خفيفة عند الانتهاء", "Soft chime at the end"), icon = "sound", chev = false, end = { Switch(F.chime, label = EM.t("النغمة", "Chime")) { F.chime = !F.chime } })
        }
    }
}

/* ═══════════ focus: running (SCR-FOC-02) ═══════════ */

private const val R = 108f
/** the eight-point star is "constructed" one stroke at a time as the session advances (8 strokes + circle) */
private val STAR_LINES: List<Pair<Offset, Offset>> = run {
    fun sq(rot: Float): List<Pair<Offset, Offset>> {
        val a = rot * PI / 180
        val pts = listOf(-70f to -70f, 70f to -70f, 70f to 70f, -70f to 70f).map { (x, y) -> Offset((124 + x * cos(a) - y * sin(a)).toFloat(), (124 + x * sin(a) + y * cos(a)).toFloat()) }
        return pts.mapIndexed { i, p -> p to pts[(i + 1) % 4] }
    }
    val a = sq(0f); val b = sq(45f)
    listOf(a[0], b[0], a[1], b[1], a[2], b[2], a[3], b[3])
}

@Composable
internal fun FocusRun(p: P, cx: Ctx) {
    val base = LocalL3.current
    val bac = cx.bac
    val imm = if (bac) Color(0xFF070A15) else Color(0xFF08110E)
    val imm2 = if (bac) Color(0xFF1C2357) else Color(0xFF123A31)
    val acc = if (bac) Color(0xFFA5AFFF) else Color(0xFF52D1B3)
    val ink = Color(0xFFEEF3F1)
    val cc = base.c.copy(ink = ink, ink2 = ink.copy(alpha = .72f), ink3 = ink.copy(alpha = .5f))
    val F = focusCfg
    val total = (p.int("min").takeIf { it > 0 } ?: F.min.takeIf { it > 0 } ?: 25) * 60
    var left by remember { mutableIntStateOf(if (p.containsKey("left")) p.int("left") else (total * .74).roundToInt()) }
    val paused = cx.state == "paused"
    LaunchedEffect(paused) {
        if (EM.st.static) return@LaunchedEffect
        while (!paused) {
            delay(1000)
            left = max(0, left - 1)
            if (left == 0) { EM.finish("focus", minutes = total / 60); EM.go("focus-break", mapOf("min" to total / 60), replace = true, anim = "tab"); break }
        }
    }
    val clock = rememberClock(!paused && !Mo.still)
    val tp = topic()
    fun stop() {
        val done = max(1, ((total - left) / 60.0).roundToInt())
        EM.dialog(
            EM.t("تنهي الجلسة الآن؟", "End the session now?"), EM.t("ستُحسب $done دقيقة درستها. لا شيء يضيع.", "The $done minutes you studied will count. Nothing is lost."), icon = "focus",
            actions = listOf(DlgAction(EM.t("تابع الجلسة", "Keep going")), DlgAction(EM.t("أنهِ", "End"), "pri", act = { EM.finish("focus", minutes = done); EM.go("focus-done", mapOf("done" to done), replace = true, anim = "tab") })),
        )
    }
    CompositionLocalProvider(LocalL3 provides L3Th(cc, base.t, base.f)) {
        val c = L3.c
        BoxWithConstraints(Modifier.fillMaxSize().drawBehind {
            drawRect(imm)
            ellipseGrad(size.width * .5f, size.height * .38f, size.width * 1.2f, size.height * .7f, 0f to imm2, .7f to imm)
        }) {
            Motes(clock, acc, maxHeight)
            Ink(c.ink, L3.t.base) {
                Column(Modifier.fillMaxSize()) {
                    PlayerTop {
                        IBtn("close", label = EM.t("إنهاء الجلسة", "End session")) { stop() }
                        Spacer(Modifier.weight(1f))
                        if (F.quiet) Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Ic("bell", size = 16.dp, color = c.ink3)
                            Tx(EM.t("الإشعارات مؤجلة", "Notifications held"), style = L3.t.micro, color = c.ink3)
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                    ) {
                        Row(
                            Modifier.clip(Pill).background(Color.White.copy(alpha = .08f)).border(1.dp, Color.White.copy(alpha = .1f), Pill).padding(horizontal = 13.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Ic(tp.icon, size = 16.dp, color = c.ink)
                            Tx(EM.T(tp.title), style = ts(13f, 600, 1.55f))
                        }
                        Dial(left, total, paused, acc, clock)
                        Row(Modifier.widthIn(max = 330.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (EM.st.presence[EM.st.stage] != "hidden") Box(
                                Modifier.size(58.dp).clip(CircleShape).background(Color.White.copy(alpha = .07f)).border(1.dp, Color.White.copy(alpha = .1f), CircleShape),
                                contentAlignment = Alignment.BottomCenter,
                            ) { Cmp(if (paused) "rest" else "focus", 58.dp, crop = "bust") }
                            Tx(
                                if (paused) EM.t("خذ نفَسًا. الجلسة تنتظرك.", "Take a breath. The session will wait.")
                                else EM.t("النجمة تكتمل كلما تقدّمت. اترك الهاتف جانبًا ودوّن في دفترك.", "The star completes as you go. Put the phone aside and work in your notebook."),
                                Modifier.weight(1f, fill = false), style = L3.t.bodyS, color = c.ink2,
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = LocalInsets.current.bottom + 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CtlSide("stop", EM.t("إنهاء", "End")) { stop() }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val lbl = if (paused) EM.t("استئناف", "Resume") else EM.t("إيقاف مؤقت", "Pause")
                            Box(
                                Modifier.press(scale = .93f, label = lbl) { EM.st.state = if (paused) "running" else "paused" }.size(76.dp)
                                    .dropShadow(CircleShape, Shadow(radius = 28.dp, spread = (-10).dp, offset = DpOffset(0.dp, 14.dp), color = mix(acc, .7f)))
                                    .drawBehind { drawCircle(mix(acc, .14f), size.minDimension / 2 + 8.dp.toPx()) }
                                    .clip(CircleShape)
                                    .drawBehind {
                                        val o = Offset(size.width * .35f, size.height * .3f)
                                        val far = kotlin.math.sqrt((size.width - o.x) * (size.width - o.x) + (size.height - o.y) * (size.height - o.y))
                                        drawRect(Brush.radialGradient(0f to mix(acc, .7f, Color.White), .65f to acc, center = o, radius = far))
                                    },
                                contentAlignment = Alignment.Center,
                            ) { Ic(if (paused) "play" else "pause", size = 32.dp, color = Color(0xFF08110E)) }
                            Tx(lbl, Modifier.padding(top = 6.dp), style = L3.t.micro, color = c.ink2)
                        }
                        CtlSide("leaf", EM.t("استراحة", "Break")) {
                            val m = ((total - left) / 60.0).roundToInt()
                            if (m > 0) EM.finish("focus", minutes = m)
                            EM.go("focus-break", mapOf("min" to total / 60, "done" to m), replace = true, anim = "tab")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CtlSide(icon: String, label: String, onClick: () -> Unit) {
    val c = L3.c
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.press(scale = .92f, label = label, onClick = onClick).size(56.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = .08f)).border(1.dp, Color.White.copy(alpha = .1f), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Ic(icon, size = 24.dp, color = c.ink) }
        Tx(label, Modifier.padding(top = 6.dp), style = L3.t.micro, color = c.ink2)
    }
}

/** .focus-dial: track, progress arc with a glow, the constructed star, the knob, the aura and the time */
@Composable
private fun Dial(left: Int, total: Int, paused: Boolean, acc: Color, clock: State<Long>) {
    val c = L3.c
    val f = 1f - left.toFloat() / total
    val on = kotlin.math.floor(f * 9 + 1e-6).toInt()
    val pulse by rememberClock(paused && !Mo.still)
    Box(Modifier.size(248.dp), contentAlignment = Alignment.Center) {
        // the breathing aura (pg-aura: 8 s; paused → held, .35)
        Box(Modifier.fillMaxSize().padding(10.dp).graphicsLayer {
            val still = Mo.still
            val t = (clock.value % 8000L) / 8000f
            val s = if (still) 1f else kf(t, 0f to .9f, .45f to 1.06f, .55f to 1.06f, 1f to .9f)
            val o = if (still) 1f else kf(t, 0f to .55f, .45f to 1f, .55f to 1f, 1f to .55f)
            scaleX = s; scaleY = s; alpha = if (paused) .35f else o
        }.drawBehind {
            val rr = size.minDimension / 2
            glow(center, rr, 0f to mix(acc, .26f), .62f to mix(acc, .08f), 1f to Color.Transparent)
        })
        Canvas(Modifier.fillMaxSize()) {
            val k = size.width / 248f
            scale(k, k, Offset.Zero) {
                val ctr = Offset(124f, 124f)
                drawCircle(Color.White.copy(alpha = .1f), R, ctr, style = Stroke(6f))
                STAR_LINES.forEachIndexed { i, (a, b) -> if (i < on) drawLine(acc.copy(alpha = .32f), a, b, 1.4f) }
                if (on >= 9) drawCircle(acc.copy(alpha = .32f), 99f, ctr, style = Stroke(1.4f))
                val tl = Offset(124f - R, 124f - R); val sz = Size(2 * R, 2 * R)
                if (f > 0f) {
                    for (g in 3 downTo 1) drawArc(mix(acc, .6f).copy(alpha = .6f * .16f), -90f, 360f * f, false, tl, sz, style = Stroke(6f + 3f * g, cap = StrokeCap.Round))
                    drawArc(acc, -90f, 360f * f, false, tl, sz, style = Stroke(6f, cap = StrokeCap.Round))
                }
                val ang = -PI / 2 + f * 2 * PI
                val kn = Offset((124 + R * cos(ang)).toFloat(), (124 + R * sin(ang)).toFloat())
                drawCircle(Brush.radialGradient(listOf(acc.copy(alpha = .55f), Color.Transparent), kn, 14f), 14f, kn)
                drawCircle(acc, 7f, kn)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Tx(fmt(left), Modifier.graphicsLayer {
                if (paused) {
                    val s = if (Mo.still) 1f else kf((pulse % 1600L) / 1600f, 0f to 1f, .4f to 1.045f, 1f to 1f, ease = Mo.std)
                    scaleX = s; scaleY = s; alpha = .7f
                }
            }.lineBox(52f), style = ts(52f, 500, 1f, L3.f.display, tnum = true, dir = TextDirection.Ltr), color = c.ink)
            Tx(if (paused) EM.t("متوقفة مؤقتًا", "Paused") else EM.t("متبقٍ", "remaining"), Modifier.padding(top = 8.dp), style = ts(13f, 400, 1.55f), color = c.ink2)
        }
    }
}

/** .pg-motes: six specks drifting up (16 s, staggered); still under reduced motion and in renders */
@Composable
private fun Motes(clock: State<Long>, acc: Color, h: Dp) {
    if (Mo.still) return
    val spec = listOf(Triple(.12f, 0f, 4f), Triple(.28f, 5f, 3f), Triple(.46f, 9f, 4f), Triple(.63f, 2.5f, 3f), Triple(.78f, 7f, 4f), Triple(.90f, 12f, 3f))
    Canvas(Modifier.fillMaxSize()) {
        val t = clock.value
        spec.forEach { (x, d, s) ->
            val ti = t - (d * 1000).toLong()
            if (ti < 0) return@forEach
            val u = (ti % 16000L) / 16000f
            val o = kf(u, 0f to 0f, .12f to .45f, .8f to .2f, 1f to 0f, ease = LinearEasing)
            val rr = s.dp.toPx() / 2
            val y = size.height + 10.dp.toPx() - rr - u * 1.1f * h.toPx()
            drawCircle(acc.copy(alpha = o), rr, Offset(size.width * x + rr, y))
        }
    }
}

/* ═══════════ focus: break (SCR-FOC-03) ═══════════ */

@Composable
internal fun FocusBreak(p: P) {
    val c = L3.c
    val min = p.int("min").takeIf { it > 0 } ?: 25
    val brk = if (min >= 45) 10 else 5
    var s by remember { mutableIntStateOf(brk * 60) }
    LaunchedEffect(Unit) { if (!EM.st.static) while (true) { delay(1000); s = max(0, s - 1) } }
    val clock = rememberClock(!Mo.still)
    fun end() { EM.go("focus-done", mapOf("done" to (p.int("done").takeIf { it > 0 } ?: min)), replace = true, anim = "tab") }
    /** pg-breathe (8 s, e-std), [delayMs] late */
    fun br(delayMs: Float): Float {
        if (Mo.still) return 1f
        val t = clock.value.toFloat()
        if (t < delayMs) return 1f
        return kf(((t - delayMs) % 8000f) / 8000f, 0f to .82f, .45f to 1f, .55f to 1f, 1f to .82f, ease = Mo.std)
    }
    Box(Modifier.fillMaxSize().calm(c)) {
        Column(Modifier.fillMaxSize()) {
            PlayerTop { IBtn("close", label = EM.t("إنهاء", "End")) { end() } }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    OverlineIn(EM.t("استراحة قصيرة", "Short break"))
                    Tx(EM.t("أحسنت. أرِح عينيك", "Well done. Rest your eyes"), Modifier.padding(top = 4.dp), style = L3.t.h1, align = TextAlign.Center)
                }
                Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.fillMaxSize().graphicsLayer { val k = br(0f); scaleX = k; scaleY = k }.drawBehind { glow(center, size.minDimension / 2, 0f to c.priCont, 1f to c.priSoft) })
                    Box(Modifier.fillMaxSize().padding(26.dp).graphicsLayer { val k = br(400f); scaleX = k; scaleY = k }.drawBehind { glow(center, size.minDimension / 2, 0f to c.surface, 1f to c.priCont) })
                    if (EM.st.presence[EM.st.stage] != "hidden") Box(Modifier.size(150.dp).clip(CircleShape), contentAlignment = Alignment.BottomCenter) { Cmp("rest", 132.dp, crop = "half") }
                    else Ill("hourglass", 96.dp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tx(fmt(s), Modifier.lineBox(36f), style = ts(36f, 500, 1f, L3.f.display, tnum = true, dir = TextDirection.Ltr))
                    Box(Modifier.height(20.dp).widthIn(min = 140.dp), contentAlignment = Alignment.Center) {
                        // pg-cue: "in" and "out" cross-fade on the 8 s breath; only "in" stays under reduced motion
                        fun u() = (clock.value % 8000L) / 8000f
                        val cue = ts(13f, 600, 1.55f)
                        Tx(EM.t("شهيق", "Breathe in"), Modifier.graphicsLayer { alpha = if (Mo.still) 1f else kf(u(), 0f to 1f, .4f to 1f, .5f to 0f, .92f to 0f, 1f to 1f, ease = Mo.std) }, style = cue, color = c.pri, maxLines = 1)
                        if (!Mo.still) Tx(EM.t("زفير", "Breathe out"), Modifier.graphicsLayer { alpha = kf(u(), 0f to 0f, .42f to 0f, .52f to 1f, .9f to 1f, 1f to 0f, ease = Mo.std) }, style = cue, color = c.pri, maxLines = 1)
                    }
                }
                Tx(
                    EM.t("تنفّس مع الدائرة: شهيق حين تكبر، زفير حين تصغر. انظر إلى شيء بعيد 20 ثانية.", "Breathe with the circle: in as it grows, out as it shrinks. Look at something far away for 20 seconds."),
                    Modifier.widthIn(max = 269.dp).padding(horizontal = 20.dp), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
                )
            }
            ClearFoot {
                Btn(EM.t("جلسة أخرى", "Another session"), block = true, size = "lg", icon = "play") { EM.go("focus-run", mapOf("min" to min, "left" to min * 60)) }
                Btn(EM.t("أنهيت لليوم", "I'm done for today"), kind = "txt", block = true) { end() }
            }
        }
    }
}

/* ═══════════ focus: done (SCR-FOC-04) ═══════════ */

@Composable
internal fun FocusDone(p: P) {
    val c = L3.c
    val done = p.int("done").takeIf { it > 0 } ?: 25
    val me = EM.me(); val bac = EM.isBac
    val rh = me["rhythm"].list
    val tp = topic()
    LaunchedEffect(Unit) { delay(200); EM.confetti() }
    val haloClock by rememberClock(!Mo.still)
    Box(Modifier.fillMaxSize().calm(c)) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = LocalInsets.current.top + 8.dp, bottom = 32.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val withChar = !bac && EM.st.presence[EM.st.stage] != "hidden"
                    Box(Modifier.size(200.dp, 170.dp), contentAlignment = if (withChar) Alignment.BottomCenter else Alignment.Center) {
                        // ::before halo (3.2 s)
                        Box(Modifier.matchParentSizeHalo().graphicsLayer {
                            if (!Mo.still) {
                                val t = (haloClock % 3200L) / 3200f
                                val s = kf(t, 0f to .9f, .5f to 1.08f, 1f to .9f, ease = Mo.std); scaleX = s; scaleY = s
                                alpha = kf(t, 0f to .6f, .5f to 1f, 1f to .6f, ease = Mo.std)
                            }
                        }.drawBehind { glow(center, size.minDimension / 2, 0f to mix(c.pri, .24f), 1f to Color.Transparent) })
                        if (withChar) {
                            Box(Modifier.pop()) { Cmp("success", 128.dp, crop = "half") }
                            Box(Modifier.align(Alignment.TopEnd).padding(end = 6.dp).pop(250)) { Ill("hourglass", 64.dp) }
                        } else Box(Modifier.pop()) { Ill("medal", 132.dp) }
                    }
                    Tx(EM.t("$done دقيقة تركيز", "$done focused minutes"), style = L3.t.h1, align = TextAlign.Center)
                    Tx(EM.T(tp.title), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
                    Stat3(
                        listOf(
                            Stat("$done", EM.t("دقيقة", "minutes"), "clock", "cp"),
                            Stat("${weekMin() + done}", EM.t("هذا الأسبوع", "this week"), "chart", "cacc"),
                            Stat(if (bac) "${rh[0].int}/${rh[1].int}" else me["streak"].str, if (bac) EM.t("أيام", "days") else EM.t("السلسلة", "streak"), if (bac) "calendar" else "flame", "cgold"),
                        ),
                    )
                }
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(Modifier.fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (bac) ITile("calendar") else ITile("flame", tone = "acc")
                            Column(Modifier.weight(1f)) {
                                Tx(
                                    if (bac) "${EM.t("الإيقاع الأسبوعي", "Weekly rhythm")} `${rh[0].int}/${rh[1].int}`"
                                    else EM.t("السلسلة محفوظة · ${me["streak"].int} أيام", "Streak kept · ${me["streak"].int} days"),
                                    style = L3.t.label,
                                )
                                Tx(
                                    if (bac) EM.t("يوم دراسة محسوب. هذا كل ما يهم.", "A study day counted. That is all that matters.") else EM.t("الدقائق أُضيفت إلى هدف اليوم.", "Minutes added to today's goal."),
                                    style = L3.t.micro, color = c.ink2,
                                )
                            }
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            ITile("edit", tone = "hint")
                            Column(Modifier.weight(1f)) {
                                Tx(EM.t("ماذا أنجزت؟", "What did you get done?"), style = L3.t.label)
                                Tx(EM.t("سطر واحد يساعدك غدًا", "One line helps you tomorrow"), style = L3.t.micro, color = c.ink2)
                            }
                            Btn(EM.t("دوّن", "Note"), kind = "ton", size = "sm") { EM.toast(EM.t("حُفظت الملاحظة في دفتر الجلسات", "Note saved to your session log"), icon = "check") }
                        }
                    }
                }
            }
            ClearFoot {
                Btn(EM.t("عودة إلى الرئيسية", "Back to home"), block = true, size = "lg") { EM.reset("home", anim = "down") }
                Btn(EM.t("جلسة أخرى", "Another session"), kind = "txt", block = true) { EM.go("focus") }
            }
        }
    }
}

/** the halo of .pg-done::before: inset 0 10px -6px */
private fun Modifier.matchParentSizeHalo(): Modifier = this.then(Modifier.fillMaxSize()).padding(horizontal = 10.dp).offset(y = 3.dp)

