package com.ahmadmol.enmath.l3.sec.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.Progress
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r

/* ═══════════ achievements (SCR-PRG-05) ═══════════ */

/** each achievement gets a 3D piece: trophies, medals, badges, the crown */
private val ACH_ART = mapOf("wrench" to "badge", "star" to "star", "flame" to "flame", "focus" to "hourglass", "crown" to "crown", "refresh" to "medal", "clipcheck" to "exam", "bolt" to "target")
internal fun achArt(a: J) = ACH_ART[a["icon"].str] ?: "trophy"
private fun achList() = EM.achievements()

@Composable
internal fun AchievementsScreen(c: Ctx) {
    val cc = L3.c
    if (c.state == "empty") {
        Page(EM.t("الإنجازات", "Achievements")) {
            EmptyState(
                EM.t("أول إنجاز قريب", "Your first badge is close"),
                EM.t("الإنجازات تُكسب بالتعلم نفسه: إصلاح خطأ، مراجعة في وقتها، إتقان مهارة.", "Badges come from learning itself: fixing a mistake, reviewing on time, mastering a skill."),
                art = { ArtHero { Ill("trophy", 128.dp) } },
            )
        }
        return
    }
    val list = achList()
    val done = list.filter { it["done"].bool }
    val clk = rememberClock(1200)
    Page(EM.t("الإنجازات", "Achievements"), large = true) {
        val sh = r(24.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, cc).hl(sh, cc).clip(sh)
                .background(cssLinear(150f, 0f to cc.goldCont, .78f to cc.surface)).border(1.dp, cc.line, sh).padding(horizontal = 21.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtHero(glow = mix(cc.gold, .32f)) { Ill("trophy", 88.dp) }
            Column(Modifier.weight(1f)) {
                val h2 = L3.t.h2.copy(color = cc.ink)
                BasicText(buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = L3.f.latin, fontFeatureSettings = "tnum")) { append("${done.size}") }
                    append(" ")
                    withStyle(SpanStyle(fontSize = L3.t.labelS.fontSize, fontWeight = FontWeight.W500, color = cc.ink3)) { append("/ ${list.size}") }
                }, Modifier.inlineBox(), style = h2)
                Tx(EM.t("إنجازات مكتملة · بلا ترتيب ولا منافسة", "badges earned · no ranks, no competition"), style = L3.t.micro, color = cc.ink2)
                PBar(done.size.toFloat() / list.size, Modifier.padding(top = 8.dp), fill = cc.gold, clock = clk, delay = 200, dur = 1000)
            }
        }
        if (done.isNotEmpty()) Sec(EM.t("مكتملة", "Earned"))
        TroGrid(done)
        Sec(EM.t("في الطريق", "In progress"))
        TroGrid(list.filter { !it["done"].bool })
    }
}

/** .pr-ach: two columns of trophy cards, equal heights per row, staggered in */
@Composable
private fun TroGrid(items: List<J>) {
    val stag = rememberClock(600)
    Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEachIndexed { ri, row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEachIndexed { ci, a -> TroCard(a, Modifier.weight(1f).fillMaxHeight().fadeUp(stag, staggerDelay(ri * 2 + ci))) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TroCard(a: J, modifier: Modifier) {
    val c = L3.c
    val done = a["done"].bool
    val sh = r(24.dp)
    Box(
        modifier.press(scale = .97f) { EM.open("achievement", p("id" to a["id"].str)) }.elev(1, sh, c).hl(sh, c).clip(sh)
            .background(if (done) cssLinear(180f, 0f to mix(c.goldCont, .7f, c.surface), .62f to c.surface) else androidx.compose.ui.graphics.SolidColor(c.surface))
            .border(1.dp, c.line, sh),
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 13.dp, end = 13.dp, top = 17.dp, bottom = 13.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Ped(a, done)
            Tx(T(a), style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.3.em), align = TextAlign.Center)
            if (done) Tx(T(a["date"]), style = L3.t.micro.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em), color = c.ink2, align = TextAlign.Center)
            else {
                val pr = a["p"].list
                PBar(pr[0].int.toFloat() / pr[1].int, Modifier.padding(top = 2.dp), h = 6.dp, fill = c.gold)
                Tx("${pr[0].int}/${pr[1].int}", style = L3.t.num(12f, 400, 1.55f), color = c.ink2)
            }
        }
        if (!done) LockDot(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 8.dp), 26.dp, 14.dp, c.ink3, 1)
    }
}

/** the small round lock badge (.lk) */
@Composable
internal fun LockDot(modifier: Modifier, size: Dp, icon: Dp, color: Color, elev: Int) {
    val c = L3.c
    Box(modifier.size(size).elev(elev, CircleShape, c).clip(CircleShape).background(c.surface).border(1.dp, c.line, CircleShape), contentAlignment = Alignment.Center) {
        Ic("lock", size = icon, color = color)
    }
}

/** .ped: the pedestal — a glow, a clay disc, the 3D piece (bobbing when earned, grey when not) */
@Composable
private fun Ped(a: J, done: Boolean) {
    val c = L3.c
    val bob = if (done) loop(4200, false, LinearEasingCompat) else null
    Box(Modifier.size(96.dp, 92.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val k = 1.dp.toPx()
            if (done) radialBox(6 * k, 4 * k, size.width - 12 * k, size.height - 14 * k, 0f to mix(c.gold, .30f), 1f to mix(c.gold, .30f).clear)
            val ew = 70 * k; val eh = 12 * k
            val l = (size.width - ew) / 2; val t = size.height - 4 * k - eh
            drawOval(if (done) mix(c.gold, .26f, c.surface2) else c.surface2, Offset(l, t), Size(ew, eh))
            if (done) {
                val o = Path().apply { addOval(androidx.compose.ui.geometry.Rect(l, t, l + ew, t + eh)) }
                val up = Path().apply { addOval(androidx.compose.ui.geometry.Rect(l, t - 2 * k, l + ew, t + eh - 2 * k)) }
                val band = Path().apply { op(o, up, PathOperation.Difference) }
                drawPath(band, mix(c.gold, .30f))
            }
        }
        Box(
            Modifier.graphicsLayer { translationY = bob?.let { -3.dp.toPx() * kf(it.value, floatArrayOf(0f, .5f, 1f), floatArrayOf(0f, 1f, 0f), EASE_IN_OUT) } ?: 0f }
                .then(if (done) Modifier else Modifier.filtered(grayContrast(.85f), .45f)),
        ) { Ill(achArt(a), 76.dp) }
    }
}

private val LinearEasingCompat = androidx.compose.animation.core.LinearEasing

/* ═══════════ achievement detail (sheet, SCR-PRG-05b) ═══════════ */

@Composable
internal fun AchievementSheet(p: P) {
    val c = L3.c
    val all = if (EM.progress == null) D["achievements"].list else EM.achievements()
    val a = all.firstOrNull { it["id"].str == p.str("id") } ?: all[0]
    val done = a["done"].bool
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AovStage(a, done)
        Ovl(if (done) EM.t("مكتمل", "Earned") else EM.t("في الطريق", "In progress"), Modifier.padding(top = 8.dp))
        Tx(T(a), style = L3.t.h1, align = TextAlign.Center)
        Tx(T(a["d"]), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
    }
    if (done) {
        Banner("check", Modifier.padding(top = 16.dp), cls = "ok") { Tx("${EM.t("كُسب في", "Earned on")} ${T(a["date"])}" + if (EM.progress != null) "" else " · ${sg(15)} ${EM.t("جوهرة", "gems")}") }
    } else {
        val pr = a["p"].list; val n0 = pr[0].int; val n1 = pr[1].int
        Column(Modifier.padding(top = 16.dp).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Tx(EM.t("التقدّم", "Progress"), style = L3.t.micro, color = c.ink2)
                Tx("$n0/$n1", style = L3.t.num(12f, 500), color = c.ink2)
            }
            PBar(n0.toFloat() / n1, fill = c.gold)
        }
        Tx(EM.t("بقي ${n1 - n0}. يأتي وحده مع الدراسة المعتادة.", "${n1 - n0} to go. It comes on its own with regular study."), Modifier.padding(top = 12.dp), style = L3.t.bodyS, color = c.ink2)
    }
    Btn(EM.t("حسنًا", "OK"), Modifier.padding(top = 24.dp), kind = "ton", block = true) { EM.closeTop() }
}

/** .pr-aov: turning rays, a glow, the piece unlocking (spring), twinkling sparks; locked: grey piece and a lock */
@Composable
private fun AovStage(a: J, done: Boolean) {
    val c = L3.c
    val clk = rememberClock(900)
    val spin = if (done) loop(26000) else null
    val tw = if (done) loop(1800) else null
    Box(Modifier.size(220.dp, 190.dp), contentAlignment = Alignment.Center) {
        if (done) {
            Rays(Modifier.requiredSize(240.dp, 210.dp).graphicsLayer { rotationZ = (spin?.value ?: 0f) * 360f }, mix(c.gold, .34f), 10f, 24f, .25f, .78f)
            Box(Modifier.size(150.dp).drawBehind { radialBox(0f, 0f, size.width, size.height, 0f to c.goldCont, 1f to c.goldCont.clear) })
        }
        Box(
            Modifier.graphicsLayer {
                val ms = clk.value
                if (done) {
                    val t = (ms / 800f).coerceIn(0f, 1f)
                    val s = kf(t, floatArrayOf(0f, .6f, 1f), floatArrayOf(.3f, 1.08f, 1f), Mo.spring2)
                    rotationZ = kf(t, floatArrayOf(0f, .6f, 1f), floatArrayOf(-14f, 3f, 0f), Mo.spring2)
                    scaleX = s; scaleY = s; alpha = kf(t, floatArrayOf(0f, .6f, 1f), floatArrayOf(0f, 1f, 1f), Mo.spring2).coerceIn(0f, 1f)
                } else {
                    val e = ease(ms, 0, 480, Mo.std); val s = .6f + .4f * e; scaleX = s; scaleY = s; alpha = e
                }
            }.then(if (done) Modifier else Modifier.filtered(grayContrast(.85f))), // opacity .5 loses to pop's filled 100% keyframe
        ) { Ill(achArt(a), 132.dp) }
        if (done) Sparks(Modifier.matchParentSize(), listOf(floatArrayOf(16f, 22f, 12f, 0f), floatArrayOf(80f, 16f, 9f, .6f), floatArrayOf(86f, 66f, 11f, 1.1f), floatArrayOf(10f, 70f, 8f, .3f)), c.gold, tw)
        else LockDot(Modifier.align(Alignment.BottomEnd).padding(bottom = 18.dp, end = 44.dp), 34.dp, 18.dp, c.ink2, 2)
    }
}

/**
 * repeating-conic-gradient rays ([on]° of colour every [period]°) under a radial mask (opaque to [m0], clear at [m1] of
 * the closest side), as .rays draws them.
 */
@Composable
internal fun Rays(modifier: Modifier, col: Color, on: Float, period: Float, m0: Float, m1: Float) {
    Canvas(modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val cx = size.width / 2; val cy = size.height / 2
        val R = size.width + size.height
        var a = 0f
        while (a < 360f) {
            // conic 0° is up, clockwise; drawArc 0° is right, clockwise
            drawArc(col, a - 90f, on, true, Offset(cx - R, cy - R), Size(2 * R, 2 * R))
            a += period
        }
        radialBox(0f, 0f, size.width, size.height, 0f to Color.Black, m0 to Color.Black, m1 to Color.Black.copy(alpha = 0f), 1f to Color.Black.copy(alpha = 0f), blend = BlendMode.DstIn)
    }
}

/** radialBox with a blend mode (for masks) */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.radialBox(l: Float, t: Float, w: Float, h: Float, vararg stops: Pair<Float, Color>, blend: BlendMode) {
    val rr = w / 2
    withTransformCompat(l + w / 2, t + h / 2, h / w) {
        drawCircle(Brush.radialGradient(*stops, center = Offset.Zero, radius = rr), rr * 3f, Offset.Zero, blendMode = blend)
    }
}

private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.withTransformCompat(tx: Float, ty: Float, sy: Float, block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
    withTransform({ translate(tx, ty); scale(1f, sy, Offset.Zero) }, block)
}

/** .sp sparks: [x%, y%, size, delay s] in a box, twinkling (scale 1 → .55, opacity 1 → .55) */
@Composable
internal fun Sparks(modifier: Modifier, pts: List<FloatArray>, col: Color, tw: State<Float>?) {
    Canvas(modifier) {
        pts.forEach { (x, y, s, d) ->
            val ph = tw?.let { ((it.value * 1800f - d * 1000f) / 1800f).let { v -> v - kotlin.math.floor(v) } }
            val k = ph?.let { kf(it, floatArrayOf(0f, .5f, 1f), floatArrayOf(1f, .55f, 1f), EASE_IN_OUT) } ?: 1f
            val px = s.dp.toPx() * k
            sparkle(size.width * x / 100f + s.dp.toPx() / 2, size.height * y / 100f + s.dp.toPx() / 2, px, col, k)
        }
    }
}

/* ═══════════ streak (G9) / rhythm (BAC) (SCR-PRG-06) ═══════════ */

@Composable
internal fun StreakScreen() {
    val c = L3.c
    val me = EM.me()
    val bac = EM.isBac
    if (bac) {
        val rh = me["rhythm"].list
        Page(EM.t("الإيقاع الأسبوعي", "Weekly rhythm")) {
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Ring(rh[0].int.toFloat() / rh[1].int, 124.dp, 10.dp) {
                    val st = L3.t.h1.copy(fontFamily = L3.f.display, fontWeight = FontWeight.W700, fontSize = px(30f), lineHeight = 1.1.em, color = c.ink)
                    BasicText(buildAnnotatedString { append("${rh[0].int}"); withStyle(SpanStyle(fontSize = px(16f), color = c.ink3)) { append("/${rh[1].int}") } }, style = st)
                }
                Tx(EM.t("إيقاعك هذا الأسبوع", "Your rhythm this week"), Modifier.padding(top = 8.dp), style = L3.t.h1, align = TextAlign.Center)
                Tx(EM.t("لا سلاسل تنكسر هنا. نعدّ الأيام التي درست فيها من أصل الأيام التي خططت لها.", "No streaks to break here. We count the days you studied out of the days you planned."), Modifier.widthIn(max = ch(30f, L3.t.bodyS)), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
            }
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MonthCard(true)
                if (EM.progress == null) PCard(Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ill("calendar", 48.dp)
                        Column(Modifier.weight(1f)) {
                            Tx(EM.t("متوسط آخر 4 أسابيع: 4.5 من 5", "Last 4 weeks: 4.5 of 5 on average"), Modifier.inlineBox(), style = L3.t.label)
                            Tx(EM.t("إيقاع ثابت يكفي لإكمال المنهج قبل آذار.", "A steady rhythm that finishes the syllabus before March."), style = L3.t.micro, color = c.ink2)
                        }
                    }
                }
                Btn(EM.t("عدّل أيام الدراسة", "Edit study days"), kind = "out", block = true, icon = "sliders") { EM.go("goal-edit") }
            }
        }
        return
    }
    val streak = me["streak"].int
    val shields = PS.shields()
    val days = D["week"]["days"].list
    val live = EM.progress
    val today = D["week"]["today"].int
    val clk = rememberClock(600)
    Page(EM.t("السلسلة", "Streak")) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Flame(streak)
            Tx(EM.t("أيام متتالية", "days in a row"), style = L3.t.h1, align = TextAlign.Center)
            Tx(EM.t("محطة واحدة أو مراجعة واحدة في اليوم تكفي لتستمر السلسلة.", "One station or one review a day keeps the streak going."), Modifier.widthIn(max = ch(30f, L3.t.bodyS)), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
        }
        Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    days.forEachIndexed { i, d ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            val on = live?.let { it.weekStart + i in it.studyDays } ?: (i <= 3)
                            Box(
                                Modifier.size(32.dp)
                                    .then(if (i == today) Modifier.drawBehind { drawCircle(c.ink, size.width / 2 + 4.dp.toPx()); drawCircle(c.surface, size.width / 2 + 2.dp.toPx()) } else Modifier)
                                    .then(if (on) Modifier.popIn(clk, i * 60, Mo.d(240, 0).coerceAtLeast(1)) else Modifier)
                                    .clip(CircleShape)
                                    .background(if (on) cssLinear(160f, 0f to mix(c.acc, .78f, Color.White), 1f to c.acc) else androidx.compose.ui.graphics.SolidColor(c.surface2)),
                                contentAlignment = Alignment.Center,
                            ) { if (on) Ic("check", size = 16.dp, color = c.onAcc) }
                            Tx(T(d), style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = c.ink3, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
            PCard(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    // three 38 px shields overlapping by 10 (margin-inline-start: -10px)
                    Box(Modifier.size(94.dp, 44.dp)) {
                        (0..2).forEach { k -> Box(Modifier.align(Alignment.CenterStart).offset(x = (28 * k).dp)) { Shield(k < shields) } }
                    }
                    Column(Modifier.weight(1f)) {
                        Tx(if (shields == 0) EM.t("لا دروع بعد", "No shields yet") else if (EM.progress == null) EM.t("$shields درعان", "$shields shields") else EM.t(com.ahmadmol.enmath.l3.core.count(shields, "درع واحد", "درعان", "دروع", "درعًا"), if (shields == 1) "1 shield" else "$shields shields"), Modifier.inlineBox(), style = L3.t.label)
                        Tx(EM.t("يحمي الدرع تلقائيًا يومًا فاتك. الحد 3.", "A shield protects a missed day automatically. Up to 3."), style = L3.t.micro, color = c.ink2)
                    }
                    Btn(EM.t("المتجر", "Shop"), kind = "ton", size = "sm") { EM.go("shop", p("cat" to "util")) }
                }
            }
            MonthCard(false)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard("${live?.longest ?: 12}", EM.t("أطول سلسلة", "Longest streak"), Modifier.weight(1f).fillMaxHeight())
                KpiCard("${live?.studyDays?.size ?: 23}", EM.t("يوم دراسة هذا الفصل", "study days this term"), Modifier.weight(1f).fillMaxHeight())
            }
            Tx(EM.t("إن انقطعت السلسلة لا تخسر شيئًا من تقدّمك: المهارات والجواهر تبقى.", "If the streak breaks you lose nothing of your progress: skills and gems stay."), style = L3.t.micro, color = c.ink3)
        }
    }
}

@Composable
private fun KpiCard(v: String, l: String, modifier: Modifier) {
    PCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Tx(v, Modifier.lineBox(L3.t.sz(24f) * 1.1f), style = L3.t.h1.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum"))
            Tx(l, style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em), color = L3.c.ink2)
        }
    }
}

/** .pr-shield: 38 × 44, the shield art; an unused slot is grey with a dashed outline */
@Composable
private fun Shield(on: Boolean) {
    val c = L3.c
    val sh = r(12.dp)
    Box(
        Modifier.size(38.dp, 44.dp)
            .drawBehind {
                val e = 2.dp.toPx()
                drawRoundRect(c.surface, Offset(-e, -e), Size(size.width + 2 * e, size.height + 2 * e), CornerRadius(14.dp.toPx()))
            }
            .clip(sh).background(if (on) c.priSoft else c.surface2)
            .then(if (on) Modifier else Modifier.drawBehind {
                val w = 1.5.dp.toPx()
                drawRoundRect(c.line2, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(12.dp.toPx() - w / 2), style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.5f * w / 1.5f, 3f * w / 1.5f))))
            }),
        contentAlignment = Alignment.Center,
    ) {
        Box(if (on) Modifier else Modifier.filtered(grayscale(1f), .35f)) { Ill("shield", 34.dp) }
    }
}

/** .pr-flame: the 3D flame flickering on its glow, the streak counting up inside it */
@Composable
private fun Flame(n: Int) {
    val c = L3.c
    val halo = loop(2800)
    val flick = loop(2600)
    val v = countUp(n)
    Box(Modifier.size(170.dp, 150.dp), contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.matchParentSize().graphicsLayer {
            val h = halo?.value
            if (h != null) {
                val s = kf(h, floatArrayOf(0f, .5f, 1f), floatArrayOf(.9f, 1.08f, .9f), Mo.std); scaleX = s; scaleY = s
                alpha = kf(h, floatArrayOf(0f, .5f, 1f), floatArrayOf(.6f, 1f, .6f), Mo.std)
            }
        }) {
            val k = 1.dp.toPx()
            radialBox(0f, 6 * k, size.width, size.height + 4 * k, 0f to mix(c.acc, .30f), 1f to mix(c.acc, .30f).clear)
        }
        Box(Modifier.graphicsLayer {
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 1f)
            flick?.value?.let { t ->
                scaleX = kf(t, floatArrayOf(0f, .3f, .6f, 1f), floatArrayOf(1f, 1.02f, .985f, 1f), EASE_IN_OUT)
                scaleY = kf(t, floatArrayOf(0f, .3f, .6f, 1f), floatArrayOf(1f, .98f, 1.03f, 1f), EASE_IN_OUT)
            }
        }) { Ill("flame", 128.dp) }
        val d = LocalDensity.current
        val st = L3.t.display.copy(
            fontWeight = FontWeight.W700, fontSize = L3.t.sz(38.4f), lineHeight = 1.em, fontFeatureSettings = "tnum", color = Color.White,
            shadow = Shadow(Color(120, 40, 0).copy(alpha = .45f), with(d) { Offset(0f, 2.dp.toPx()) }, with(d) { 6.dp.toPx() }),
        )
        // font: 700 2.4rem/1 → a 38.4 line box sitting 10 above the bottom
        BasicText("$v", Modifier.padding(bottom = 10.dp).lineBox(L3.t.sz(38.4f)), style = st)
    }
}

/** the month's calendar (the site's December without a log): blank days, then the month; study days, shielded days, today ringed */
@Composable
private fun MonthCard(bac: Boolean) {
    val c = L3.c
    val live = EM.progress
    val (year, month, dom) = live?.let { Progress.civil(it.today) } ?: Triple(2026, 12, 8)
    val days = D["week"]["days"].list
    PCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Tx(EM.T(com.ahmadmol.enmath.l3.core.MONTHS[month - 1]), style = L3.t.label)
            Legend(
                if (bac) listOf(Triple(c.pri, 12.dp, EM.t("يوم دراسة", "study day")))
                else listOfNotNull(Triple(c.acc, 12.dp, EM.t("يوم دراسة", "study day")), if (live != null && live.shielded.isEmpty()) null else Triple(c.priCont, 12.dp, EM.t("حماه درع", "shielded"))),
            )
        }
        val cells = if (live != null) {
            val first = live.today - dom + 1
            val len = (28..31).last { Progress.civil(first + it - 1).let { d -> d.first == year && d.second == month } }
            List(Progress.weekday(first)) { "x" to 0 } + (1..len).map { d -> (if (first + d - 1 in live.studyDays) (if (d == dom) "today" else "on") else if (d == dom) "now" else if (first + d - 1 in live.shielded) "sh" else "") to d }
        } else List(3) { "x" to 0 } + (1..31).map { d ->
            var cls = ""
            if (d < 8) cls = if (bac) (if (d in listOf(1, 2, 3, 5, 7)) "on" else "") else (if (d == 3) "sh" else if (d >= 4 || d == 1 || d == 2) "on" else "")
            if (d == 8) cls = "today"
            cls to d
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                days.forEach { d -> Tx(T(d), Modifier.weight(1f), style = L3.t.micro.copy(fontWeight = FontWeight.W600, letterSpacing = (-.02).em, lineHeight = 1.55.em), color = c.ink3, align = TextAlign.Center, maxLines = 1, softWrap = false) }
            }
            cells.chunked(7).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (cls, d) -> DayCell(cls, d, bac, Modifier.weight(1f)) }
                    repeat(7 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun DayCell(cls: String, d: Int, bac: Boolean, modifier: Modifier) {
    val c = L3.c
    if (cls == "x") { Spacer(modifier.aspectRatio(1f)); return }
    val on = cls == "on" || cls == "today"
    val base = if (bac) c.pri else c.acc
    val sh = r(9.dp)
    Box(
        modifier.aspectRatio(1f)
            .then(if (cls == "today" || cls == "now") Modifier.drawBehind {
                val k = 1.dp.toPx()
                drawRoundRect(c.ink, Offset(-4 * k, -4 * k), Size(size.width + 8 * k, size.height + 8 * k), CornerRadius(13 * k))
                drawRoundRect(c.surface, Offset(-2 * k, -2 * k), Size(size.width + 4 * k, size.height + 4 * k), CornerRadius(11 * k))
            } else Modifier)
            .clip(sh)
            .background(when {
                on -> cssLinear(160f, 0f to mix(base, .78f, Color.White), 1f to base)
                cls == "sh" -> androidx.compose.ui.graphics.SolidColor(c.priCont)
                else -> androidx.compose.ui.graphics.SolidColor(c.surface2)
            })
            .then(if (on) Modifier.drawBehind {
                val k = 2.dp.toPx()
                clipPath(Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(9.dp.toPx()))) }) {
                    drawRect(Color.Black.copy(alpha = .12f), Offset(0f, size.height - k), Size(size.width, k))
                }
            } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Tx("$d", style = L3.t.num(11f, 600, 1f).copy(fontSize = px(11f)), color = when { on -> if (bac) c.onPri else c.onAcc; cls == "sh" -> c.onPriCont; else -> c.ink3 })
    }
}

/* ═══════════ energy (sheet, SCR-PRG-10) ═══════════ */

@Composable
internal fun EnergySheet() {
    val c = L3.c
    val e = com.ahmadmol.enmath.l3.core.Energy.now()
    val clk = rememberClock(700)
    val charge = loop(2400, reverse = true, easing = EASE_IN_OUT)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.padding(bottom = 8.dp).popIn(clk, 0, Mo.d(480, 120).coerceAtLeast(1)).size(76.dp)
                .elevGlow(c.acc)
                .drawBehind {
                    val k = 1.dp.toPx()
                    drawCircle(mix(c.acc, .14f), size.width / 2 + 8 * k)
                }
                .clip(CircleShape)
                .drawBehind {
                    val w = size.width
                    val ctr = Offset(w * .35f, w * .28f)
                    val far = kotlin.math.hypot(w - ctr.x, w - ctr.y)
                    drawRect(Brush.radialGradient(0f to mix(c.acc, .55f, Color.White), .62f to c.acc, 1f to mix(c.acc, .7f, Color.Black), center = ctr, radius = far))
                },
            contentAlignment = Alignment.Center,
        ) { Ic("bolt", size = 32.dp, color = Color.White) }
        Ovl(EM.t("طاقة الألعاب", "Game energy"))
        Tx("`$e` ${EM.t("من 5", "of 5")}", style = L3.t.h1, align = TextAlign.Center)
    }
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        (0..4).forEach { k ->
            val on = k < e; val fill = k == e
            val sh = r(13.dp)
            Box(
                Modifier.size(42.dp, 60.dp).then(if (on) Modifier.popIn(clk, k * 50, Mo.d(240, 0).coerceAtLeast(1)) else Modifier).clip(sh)
                    .background(if (on) Brush.verticalGradient(listOf(mix(c.acc, .72f, Color.White), c.acc)) else androidx.compose.ui.graphics.SolidColor(c.surface2))
                    .drawBehind {
                        val px1 = 1.dp.toPx()
                        if (on) {
                            drawRect(Color.Black.copy(alpha = .14f), Offset(0f, size.height - 3 * px1), Size(size.width, 3 * px1))
                            drawRect(Color.White.copy(alpha = .35f), Offset(0f, 0f), Size(size.width, px1))
                        } else {
                            if (fill) {
                                val f = charge?.let { .34f + .12f * it.value } ?: .4f
                                drawRect(mix(c.acc, .30f, c.surface), Offset(0f, size.height * (1 - f)), Size(size.width, size.height * f))
                            }
                            val w = 1.5.dp.toPx()
                            drawRoundRect(
                                if (fill) mix(c.acc, .40f, c.line2) else c.line2, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(13.dp.toPx() - w / 2),
                                style = Stroke(w, pathEffect = if (fill) null else PathEffect.dashPathEffect(floatArrayOf(4.5f * px1, 3f * px1))),
                            )
                        }
                    },
                contentAlignment = Alignment.Center,
            ) { Ic("bolt", size = 20.dp, color = if (on) Color.White else if (fill) c.acc else c.ink3) }
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        Ic("hourglass", size = 16.dp, color = c.ink2)
        Tx(if (e < 5) com.ahmadmol.enmath.l3.core.Energy.next().let { EM.t("الطاقة التالية بعد $it دقيقة", "Next energy in $it minutes") } else EM.t("الطاقة ممتلئة", "Energy is full"), style = L3.t.labelS, color = c.ink2)
    }
    // .list.bare { margin: 0 } outranks .mt4: no gap above the rows
    LiList(bare = true) {
        Li(EM.t("التعلّم والمراجعة لا تحتاج طاقة", "Learning and review never need energy"), sub = EM.t("المحطات والاختبارات والأدوات مفتوحة دائمًا", "Stations, tests and tools are always open"), icon = "book", tile = "ok", sm = true, chev = false)
        Li(EM.t("طاقة كل 30 دقيقة", "One energy every 30 minutes"), icon = "clock", tile = "acc", sm = true, chev = false)
        Li(EM.t("مراجعة في وقتها تملأ طاقة", "An on-time review refills one"), icon = "refresh", tile = "acc", sm = true, chev = false)
    }
    Btn(EM.t("حسنًا", "OK"), Modifier.padding(top = 16.dp), kind = "ton", block = true) { EM.closeTop() }
}

/** box-shadow: 0 14px 26px -12px <colour> */
private fun Modifier.elevGlow(col: Color): Modifier =
    dropShadow(CircleShape, androidx.compose.ui.graphics.shadow.Shadow(radius = 26.dp, spread = (-12).dp, offset = androidx.compose.ui.unit.DpOffset(0.dp, 14.dp), color = col))
