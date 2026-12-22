package com.ahmadmol.enmath.l3.sec.plan

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Progress
import com.ahmadmol.enmath.l3.core.dateName
import com.ahmadmol.enmath.l3.core.rangeName
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import com.ahmadmol.enmath.l3.ui.toneColors
import kotlin.math.max
import kotlin.math.min

/* EN.MATH L3 · Plan & focus (js/screens/plan.js): weekly plan (G9) / backward plan to the exam (BAC), goal editing,
   and the focus session (setup → running → break → done). Focus never punishes stopping early. */

/** registers the screens of js/screens/plan.js, in its order */
fun registerPlan() {
    initPlanState()
    EM.reg(ScreenDef("plan", "plan", "الخطة", "Plan", tab = "me", states = listOf("default", "loading", "empty"), ownLoading = true) { _, c -> PlanScreen(c.state) })
    EM.reg(ScreenDef("goal-edit", "plan", "تعديل الهدف", "Edit goal", tab = "me") { _, _ -> GoalEdit() })
    EM.reg(ScreenDef("focus", "plan", "جلسة تركيز", "Focus session", tab = "me") { _, _ -> FocusSetup() })
    EM.reg(ScreenDef("focus-run", "plan", "جلسة تركيز جارية", "Focus running", states = listOf("running", "paused"), modal = true, dark = { true }, cls = "pg-imm") { p, c -> FocusRun(p, c) })
    EM.reg(ScreenDef("focus-break", "plan", "استراحة قصيرة", "Short break", modal = true, cls = "pg-calm") { p, _ -> FocusBreak(p) })
    EM.reg(ScreenDef("focus-done", "plan", "انتهت الجلسة", "Session done", modal = true, cls = "pg-calm") { p, _ -> FocusDone(p) })
}

/* ═══════════ plan fixtures ═══════════ */

internal class Task(val icon: String, val title: Pair<String, String>, val min: Int, val ok: Boolean, val open: (() -> Unit)? = null)
internal class Day(val done: Boolean = false, val today: Boolean = false, val rest: Boolean = false, val items: List<Task> = emptyList(), val missed: Boolean = false)

private fun tk(icon: String, ar: String, en: String, min: Int, ok: Int) = Task(icon, ar to en, min, ok == 1)

private val WEEK_G9 = listOf(
    Day(done = true, items = listOf(tk("book", "الأعداد العادية والعشرية", "Rationals & decimals", 12, 1), tk("refresh", "مراجعة 6 بطاقات", "Review 6 cards", 6, 1))),
    Day(done = true, items = listOf(tk("book", "القاسم المشترك الأكبر", "Greatest common divisor", 15, 1), tk("clipcheck", "اختبار قصير", "Quiz", 10, 1))),
    Day(done = true, items = listOf(tk("refresh", "مراجعة: القواسم", "Review: divisors", 12, 1))),
    Day(today = true, items = listOf(tk("book", "كسور مختزلة", "Reduced fractions", 8, 1), tk("wrench", "إصلاح خطأين", "Fix two mistakes", 5, 1), tk("game", "سباق خط الأعداد", "Number-line race", 5, 0))),
    Day(items = listOf(tk("book", "كسور مختزلة: تدريب", "Reduced fractions: practice", 10, 0), tk("refresh", "مراجعة مستحقة", "Due review", 5, 0))),
    Day(items = listOf(tk("book", "مقارنة الكسور", "Comparing fractions", 10, 0), tk("clipcheck", "اختبار قصير", "Quiz", 8, 0))),
    Day(rest = true),
)
private val WEEK_BAC = listOf(
    Day(done = true, items = listOf(tk("book", "نهاية تابع عند عدد حقيقي", "Limit at a real number", 35, 1), tk("refresh", "مراجعة 14 بطاقة", "Review 14 cards", 17, 1))),
    Day(done = true, items = listOf(tk("wrench", "إصلاح: إشارة المشتق", "Fix: sign of the derivative", 15, 1), tk("refresh", "مراجعة 18 بطاقة", "Review 18 cards", 25, 1))),
    Day(done = true, items = listOf(tk("timer", "امتحان تجريبي 2 · الجزء الأول", "Mock exam 2 · part 1", 65, 1))),
    Day(today = true, items = listOf(tk("book", "إزالة عدم التعيين 0/0", "Removing 0/0", 20, 1), tk("refresh", "مراجعة 12 بطاقة", "Review 12 cards", 18, 1), tk("book", "مبرهنات المقارنة", "Comparison theorems", 10, 0))),
    Day(rest = true),
    Day(items = listOf(tk("book", "قواعد الاشتقاق", "Derivative rules", 30, 0), tk("wrench", "محطة إصلاح", "Fix station", 15, 0))),
    Day(rest = true),
)
/** the reference week runs Sat 5 – Fri 11 December; today is Tue 8 */
private val DATES = listOf(5, 6, 7, 8, 9, 10, 11)
private val TONE = mapOf("book" to "", "refresh" to "hint", "wrench" to "acc", "game" to "gem", "clipcheck" to "ok", "timer" to "gold", "notebook" to "mute")

/* ═══════════ session state kept on EM.st (planGoal, planDay, focus) ═══════════ */

internal class GoalV(val min: Int, val days: List<Int>, val remind: Boolean)

internal class FocusCfg {
    var min by mutableIntStateOf(25)
    var topic by mutableIntStateOf(0)
    var quiet by mutableStateOf(true)
    var chime by mutableStateOf(true)
}

private fun initPlanState() {
    val x = EM.st.extra
    if (x["planGoal"] == null) x["planGoal"] = mutableStateMapOf("g9" to GoalV(15, listOf(1, 1, 1, 1, 1, 1, 0), true), "bac" to GoalV(45, listOf(1, 1, 1, 1, 0, 1, 0), true))
    if (x["planDay"] == null) x["planDay"] = mutableStateMapOf<String, Int>()
    if (x["focus"] == null) x["focus"] = FocusCfg()
}

@Suppress("UNCHECKED_CAST")
internal val planGoal: SnapshotStateMap<String, GoalV> get() = EM.st.extra["planGoal"] as SnapshotStateMap<String, GoalV>
@Suppress("UNCHECKED_CAST")
private val planDay: SnapshotStateMap<String, Int> get() = EM.st.extra["planDay"] as SnapshotStateMap<String, Int>
internal val focusCfg: FocusCfg get() = EM.st.extra["focus"] as FocusCfg

internal fun goal(): GoalV =
    if (EM.progress != null) GoalV(EM.st.goal[EM.st.stage] ?: 15, EM.studyDays.map { if (it) 1 else 0 }, EM.reminding) else planGoal.getValue(EM.st.stage)
internal fun weekMin(): Int = D["week"]["minutes"][EM.st.stage].list.sumOf { it.int }
private fun week(): List<Day> = EM.week()?.map { d ->
    Day(d.done, d.today, d.rest, d.items.map { x -> Task(x.icon, x.title, x.min, x.ok, if (x.go.isEmpty()) null else ({ EM.go(x.go, x.p) })) }, d.missed)
} ?: if (EM.isBac) WEEK_BAC else WEEK_G9
/** the date of a day of the shown week, and the week's range */
private fun dateOf(i: Int): Int = EM.progress?.let { Progress.civil(it.weekStart + i).third } ?: DATES[i]
private fun dateText(i: Int): String = EM.progress?.let { EM.T(dateName(it.weekStart + i)) } ?: "${DATES[i]} ${dec()}"
private fun weekText(): String = EM.progress?.let { EM.T(rangeName(it.weekStart, it.weekStart + 6)) } ?: "5 – 11 ${dec()}"
private fun selDay(): Int = planDay[EM.st.stage] ?: D["week"]["today"].int
private fun dec() = EM.t("كانون الأول", "Dec")

/* ═══════════ plan ═══════════ */

@Composable
private fun PlanScreen(state: String) {
    val title = if (EM.isBac) EM.t("خطة الاستعداد", "Exam plan") else EM.t("خطة الأسبوع", "This week")
    when (state) {
        "loading" -> Page(title) { Skel("cards") }
        "empty" -> Page(title) {
            EmptyState(
                EM.t("لنضع خطة تناسبك", "Let's make a plan that fits you"),
                EM.t("اختر كم دقيقة في اليوم وأي أيام تدرس فيها. الخطة تتكيف وحدها إن فاتك يوم.", "Choose your daily minutes and study days. The plan adapts on its own if you miss a day."),
                art = { ArtHero { Ill("plan", 132.dp) } },
                btn = EM.t("ضع خطتي", "Set my plan"), btnIcon = "edit", onBtn = { EM.go("goal-edit") },
            )
        }
        else -> if (EM.isBac) PlanBac(title) else PlanG9(title)
    }
}

@Composable
private fun PlanG9(title: String) {
    Page(
        title, large = true, sub = EM.t("خطة مقترحة من مسارك، تتغير كلما تقدمت.", "Suggested from your path; it changes as you progress."),
        acts = { IBtn("edit", label = EM.t("عدّل الهدف", "Edit goal")) { EM.go("goal-edit") } },
    ) {
        Hero()
        Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { Btn(EM.t("جلسة تركيز", "Focus session"), kind = "ton", icon = "focus", block = true) { EM.go("focus") } }
            Box(Modifier.weight(1f)) { Btn(EM.t("عدّل الهدف", "Edit goal"), kind = "out", icon = "sliders", block = true) { EM.go("goal-edit") } }
        }
        WeekBlock(EM.t("أيام الأسبوع", "The week"))
        Banner(
            "info", EM.t("إن فاتك يوم، تنتقل مهامه إلى الأيام التالية دون أن يتضاعف الحمل. درع السلسلة يحمي يومًا واحدًا.", "If you miss a day, its tasks move to the next days without piling up. A streak shield protects one day."),
            Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), cls = "hint",
        )
    }
}

/** .pg-hero: this week's goal, with the companion */
@Composable
private fun Hero() {
    val c = L3.c
    val g = goal(); val wk = weekMin(); val nd = g.days.count { it != 0 }; val target = g.min * nd; val left = max(0, target - wk)
    val sh = r(24.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val hidden = EM.st.presence[EM.st.stage] == "hidden"
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
            .drawBehind {
                drawRect(cssLinear(150f, size, 0f to c.priSoft, .7f to c.surface))
                val rr = 90.dp.toPx()
                val cx = if (rtl) -40.dp.toPx() + rr else size.width + 40.dp.toPx() - rr
                glow(Offset(cx, size.height + 70.dp.toPx() - rr), rr, 0f to mix(c.pri, .22f), 1f to Color.Transparent)
            }
            .border(1.dp, c.line, sh)
            .padding(start = 21.dp, end = 21.dp, top = 21.dp, bottom = 1.dp),  // padding + the 1 px border (CSS border-box)
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f).padding(bottom = 20.dp)) {
                OverlineIn(EM.t("هدف الأسبوع", "Weekly goal"))
                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tx("$wk", Modifier.alignByBaseline().lineBox(38.4f), style = ts(38.4f, 600, 1f, L3.f.display, tnum = true), color = c.ink)
                    Tx("/ $target", Modifier.alignByBaseline(), style = ts(15f, 600, 1.3f, L3.f.latin, dir = TextDirection.Ltr), color = c.ink3)
                }
                Tx(nums(EM.t("$wk من $target دقيقة هذا الأسبوع", "$wk of $target minutes this week")), Modifier.padding(top = 4.dp), style = L3.t.label)
                Tx(EM.t("${g.min} دقيقة يوميًا · $nd أيام دراسة", "${g.min} min a day · $nd study days"), Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink2)
                HeroBar(if (target == 0) 1f else min(1f, wk.toFloat() / target))
                Tx(
                    if (left > 0) EM.t("بقيت $left دقيقة لتبلغ هدف الأسبوع", "$left minutes to reach this week's goal") else EM.t("بلغت هدف الأسبوع", "You reached this week's goal"),
                    Modifier.padding(top = 8.dp), style = L3.t.micro.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.W600), color = c.pri,
                )
            }
            if (!hidden) Box(Modifier.overflow(end = 6.dp)) { Cmp(if (wk >= target) "celebrate" else "study", 96.dp, crop = "half") }
        }
    }
}

/** the hero's 10 px bar with its gradient fill (pg-fill: grows in after 150 ms) */
@Composable
private fun HeroBar(pct: Float) {
    val c = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val a = remember { Animatable(if (Mo.still) pct else 0f) }
    LaunchedEffect(pct) { if (!Mo.still) { kotlinx.coroutines.delay(150); a.animateTo(pct, tween(Mo.d(1000, 0), easing = Mo.dec)) } else a.snapTo(pct) }
    Canvas(Modifier.padding(top = 12.dp).fillMaxWidth().height(10.dp)) {
        val rad = CornerRadius(size.height / 2)
        drawRoundRect(mix(c.pri, .12f, c.surface3), cornerRadius = rad)
        val w = size.width * a.value
        if (w > 0f) {
            val x0 = if (rtl) size.width - w else 0f
            val g = Brush.horizontalGradient(if (rtl) listOf(mix(c.pri, .6f, c.gold), c.pri) else listOf(c.pri, mix(c.pri, .6f, c.gold)), startX = x0, endX = x0 + w)
            drawRoundRect(g, Offset(x0, 0f), Size(w, size.height), rad)
        }
    }
}

/** the week header, strip and the selected day */
@Composable
private fun WeekBlock(head: String, link: (@Composable () -> Unit)? = null) {
    val c = L3.c
    var sel by remember { mutableIntStateOf(selDay()) }
    var swapped by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Tx(head, Modifier.alignByBaseline().weight(1f), style = ts(17f, 600, 1.3f, L3.f.display))
        if (link != null) Box(Modifier.alignByBaseline()) { link() }
        else Tx(nums(weekText()), Modifier.alignByBaseline(), style = ts(12f, 600, 1.3f, dir = TextDirection.Ltr), color = c.ink3, maxLines = 1, softWrap = false)
    }
    Strip(week(), sel) { i -> planDay[EM.st.stage] = i; sel = i; swapped = true }
    key(sel) {
        val k = remember { Animatable(if (swapped && !Mo.still) 0f else 1f) }
        LaunchedEffect(Unit) { k.animateTo(1f, tween(Mo.lg, easing = Mo.dec)) }
        Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).graphicsLayer {
            alpha = k.value; translationY = 8.dp.toPx() * (1f - k.value); val s = .99f + .01f * k.value; scaleX = s; scaleY = s
        }) { DayCard(sel) }
    }
}

/** .pg-strip: one cell per day with a ring for the planned minutes done */
@Composable
private fun Strip(W: List<Day>, sel: Int, onPick: (Int) -> Unit) {
    val c = L3.c
    val mins = D["week"]["minutes"][EM.st.stage].list.map { it.int }
    val days = D["week"]["days"].list
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        W.forEachIndexed { i, d ->
            val plan = d.items.sumOf { it.min }; val done = mins.getOrElse(i) { 0 }
            val f = if (d.rest || plan == 0) 0f else min(1f, done.toFloat() / plan)
            val on = i == sel
            val sh = r(16.dp)
            val lift by animateDpAsState(if (on) (-2).dp else 0.dp, tween(Mo.md, easing = Mo.spring2), label = "sd")
            val (trkFill, trkStroke) = when {
                d.rest -> Color.Transparent to c.line2
                d.today -> c.surface to c.surface3
                d.done -> c.pri to c.pri
                else -> c.surface2 to c.surface3
            }
            val ink = when { d.rest -> c.ok; d.today -> c.ink; d.done -> c.onPri; else -> c.ink2 }
            Column(
                Modifier.weight(1f).press(scale = .95f) { onPick(i) }.offset(y = lift)
                    .then(if (on) Modifier.elev(1, sh, c).hl(sh, c) else Modifier).clip(sh)
                    .background(if (on) c.surface else Color.Transparent)
                    .border(1.5.dp, if (!on) Color.Transparent else if (d.today) mix(c.pri, .55f, c.line) else c.line, sh)
                    .padding(vertical = 9.5.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Tx(EM.T(days[i]), Modifier.lineBox(12f), style = ts(12f, 600, 1f), color = if (d.today) c.pri else c.ink3, maxLines = 1, softWrap = false)
                Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val k = size.width / 38f
                        val sw = 3.5f * k; val rr = 17f * k
                        if (trkFill != Color.Transparent) drawCircle(trkFill, rr, center)
                        drawCircle(trkStroke, rr, center, style = Stroke(sw, pathEffect = if (d.rest) PathEffect.dashPathEffect(floatArrayOf(3f * k, 4f * k)) else null))
                        if (f > 0f && !d.done) {
                            val tl = Offset(center.x - rr, center.y - rr)
                            drawArc(c.pri, -90f, if (rtl) -360f * f else 360f * f, false, tl, Size(2 * rr, 2 * rr), style = Stroke(sw, cap = StrokeCap.Round))
                        }
                    }
                    when {
                        d.rest -> Ic("leaf", size = 16.dp, color = ink)
                        d.done -> Ic("check", size = 16.dp, color = ink)
                        else -> Tx("${dateOf(i)}", style = ts(13f, 700, 1f, L3.f.latin, tnum = true), color = ink)
                    }
                }
                Tx(if (d.rest) "·" else "$done′", Modifier.lineBox(12f), style = ts(12f, 600, 1f, L3.f.latin), color = c.ink3, maxLines = 1)
            }
        }
    }
}

/** the selected day: its tasks, with progress for today */
@Composable
private fun DayCard(i: Int) {
    val c = L3.c
    val d = week()[i]; val days = D["week"]["days"].list
    val plan = d.items.sumOf { it.min }; val doneMin = D["week"]["minutes"][EM.st.stage][i].int
    val nDone = d.items.count { it.ok }
    val whenS = "${EM.T(days[i])} ${dateText(i)}"
    if (d.rest || d.missed) {
        Row(
            Modifier.fillMaxWidth().dashed(1.dp, c.line, 16.dp).padding(17.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            if (EM.st.presence[EM.st.stage] != "hidden") Box(Modifier.size(76.dp).clip(CircleShape).background(c.okCont), contentAlignment = Alignment.BottomCenter) { Cmp("rest", 72.dp, crop = "bust") }
            else Fbt("leaf", 64.dp)
            Column(Modifier.weight(1f)) {
                OverlineIn(whenS)
                Tx(if (d.missed) EM.t("لا نشاط", "No activity") else EM.t("يوم راحة", "Rest day"), Modifier.padding(top = 2.dp), style = L3.t.h3)
                Tx(if (d.missed) EM.t("لا شيء مسجّل في هذا اليوم. المسار يبقى حيث توقفت.", "Nothing recorded on this day. The path stays where you left it.") else EM.t("لا مهام اليوم. الراحة جزء من الخطة.", "Nothing planned. Rest is part of the plan."), Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink2)
            }
        }
        return
    }
    val sh = r(16.dp)
    val title = if (d.today) EM.t("اليوم", "Today") else if (d.done) EM.t("مكتمل", "Done") else EM.t("مخطط", "Planned")
    Column(
        Modifier.fillMaxWidth().elev(if (d.today) 2 else 1, sh, c).hl(sh, c).clip(sh).background(c.surface)
            .border(1.dp, if (d.today) mix(c.pri, .45f, c.line) else c.line, sh).padding(17.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                OverlineIn(whenS)
                Tx(title, Modifier.padding(top = 2.dp), style = ts(17f, 600, 1.3f, L3.f.display))
            }
            val mn = EM.t("دقيقة", "min")
            when {
                d.today -> Tag("`$doneMin/$plan` $mn", "pri")
                d.done -> Tag("`$doneMin` $mn", "ok", icon = "check")
                else -> Tag("`$plan` $mn", "")
            }
        }
        if (d.today) Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { Bar(if (plan == 0) 0f else min(1f, doneMin.toFloat() / plan)) }
            // .pg-dc-p: `font: 600 12px f-latin` → line-height normal; the Arabic fallback face makes the line 18
            Tx(nums(EM.t("$nDone من ${d.items.size} مهام", "$nDone of ${d.items.size} tasks")), style = ts(12f, 600, 1.5f), color = c.ink2)
        }
        Column(Modifier.padding(top = 12.dp)) {
            d.items.forEachIndexed { j, x ->
                Row(
                    Modifier.fillMaxWidth()
                        .drawBehind { if (j > 0) drawLine(c.line, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                        .heightIn(min = 52.dp).padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    val (bg, fg) = toneColors(TONE[x.icon] ?: "", c)
                    Box(Modifier.size(36.dp).clip(r(11.dp)).background(bg), contentAlignment = Alignment.Center) { Ic(x.icon, size = 18.dp, color = fg) }
                    Tx(EM.T(x.title), Modifier.weight(1f), style = ts(14f, 400, 1.4f), color = if (x.ok) c.ink2 else c.ink)
                    Tx("${x.min}′", style = ts(12f, 600, 1.3f, L3.f.latin, dir = TextDirection.Ltr), color = c.ink3, maxLines = 1, softWrap = false)
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).background(if (x.ok) c.ok else Color.Transparent).border(2.dp, if (x.ok) c.ok else c.line2, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { if (x.ok) Ic("check", size = 16.dp, color = Color.White) }
                }
            }
        }
        val next = d.items.firstOrNull { !it.ok }?.open
        if (d.today && (EM.progress == null || next != null)) Box(Modifier.padding(top = 12.dp)) {
            Btn(EM.t("تابع خطة اليوم", "Continue today's plan"), block = true, icon = "play") { if (next != null) next() else EM.go("lesson", mapOf("sid" to if (EM.isBac) "b5" else "g7")) }
        }
    }
}

/* ═══════════ plan (BAC): backward plan to the exam ═══════════ */

@Composable
private fun PlanBac(title: String) {
    val c = L3.c
    val me = EM.me()
    val rh = me["rhythm"].list
    Page(title, large = true, sub = EM.t("${rh[0].int} من ${rh[1].int} أيام هذا الأسبوع · ${weekMin()} دقيقة", "${rh[0].int} of ${rh[1].int} days this week · ${weekMin()} min")) {
        Countdown()
        Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { Btn(EM.t("عدّل الخطة", "Edit plan"), kind = "out", icon = "sliders", block = true) { EM.go("goal-edit") } }
            Box(Modifier.weight(1f)) { Btn(EM.t("تاريخ الامتحان", "Exam date"), kind = "out", icon = "calendar", block = true) { EM.go("edit-exam-date") } }
        }
        Sec(EM.t("الأولوية حسب وزن الامتحان", "Priority by exam weight"), link = EM.t("الخريطة", "Map")) { EM.go("skillmap") }
        Priorities()
        WeekBlock(EM.t("جلسات هذا الأسبوع", "This week's sessions")) {
            Box(Modifier.press { EM.go("focus") }) { Tx(EM.t("تركيز", "Focus"), style = L3.t.base, color = c.ink) }
        }
        Banner(
            "info", EM.t("الخطة محسوبة للخلف من تاريخ الامتحان. إن فاتتك جلسة، يُعاد توزيعها على الأسبوع دون عقوبة.", "The plan is worked backwards from the exam date. A missed session is redistributed across the week, with no penalty."),
            Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), cls = "hint",
        )
    }
}

private val PHASES = listOf(Triple("إكمال المنهج" to "Cover the syllabus", 82, "حتى 28 شباط" to "to 28 Feb"), Triple("التثبيت والمراجعة" to "Consolidate", 56, "آذار ونيسان" to "Mar – Apr"), Triple("امتحانات تجريبية" to "Mock exams", 25, "حتى الامتحان" to "to the exam"))

/** the three phases counted back from the exam: mock exams in the last 25 days, consolidation in the 56 before, the syllabus until then */
private fun phases(): List<Triple<Pair<String, String>, Int, Pair<String, String>>> {
    val pr = EM.progress ?: return PHASES
    val left = EM.me()["examDays"].int
    val exam = pr.today + left
    fun until(d: Long) = dateName(d).let { "حتى ${it.first}" to "to ${it.second}" }
    return listOf(Triple(PHASES[0].first, left - 81, until(exam - 81)), Triple(PHASES[1].first, minOf(56, left - 25), until(exam - 25)), Triple(PHASES[2].first, minOf(25, left), PHASES[2].third))
        .filter { it.second > 0 }.ifEmpty { listOf(Triple(PHASES[2].first, 1, PHASES[2].third)) }
}

/** .pg-cd: the exam countdown, readiness and the three phases */
@Composable
private fun Countdown() {
    val c = L3.c
    val me = EM.me()
    val sh = r(24.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val g1 = if (c.dark) mix(c.pri, .42f, Color(0xFF0D1130)) else c.pri
    val g2 = if (c.dark) mix(c.pri, .14f, Color(0xFF060818)) else mix(c.pri, .52f, Color(0xFF070A1F))
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth()
            .dropShadow(sh, Shadow(radius = 36.dp, spread = (-18).dp, offset = DpOffset(0.dp, 18.dp), color = mix(c.pri, .8f, Color.Black)))
            .clip(sh)
            .drawBehind {
                drawRect(cssLinear(155f, size, 0f to g1, 1f to g2))
                val rr = 130.dp.toPx()
                val cx = if (rtl) -90.dp.toPx() + rr else size.width + 90.dp.toPx() - rr
                glow(Offset(cx, -110.dp.toPx() + rr), rr, 0f to White.copy(alpha = .16f), 1f to Color.Transparent)
            }
            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = White.copy(alpha = .18f)))
            .then(if (c.dark) Modifier.border(1.dp, mix(c.pri, .25f), sh) else Modifier)
            .padding(20.dp),
    ) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    // the overline and the <small> are inline runs of .tx: each sits on a 24.8 line (the block's strut)
                    OverlineIn(EM.t("على امتحان البكالوريا", "Until the Baccalaureate"), color = White.copy(alpha = .78f))
                    Tx(me["examDays"].str, Modifier.padding(top = 4.dp).lineBox(52f), style = ts(52f, 600, 1f, L3.f.display, tnum = true, ls = -.01f), color = White)
                    Tx("${EM.t("يومًا", "days")} · ${EM.T(me["examDate"])}", style = ts(13f, 400).copy(lineHeight = strut(13f)), color = White.copy(alpha = .82f))
                }
                Box(Modifier.overflow(top = 8.dp, bottom = 12.dp, end = 6.dp)) { Ill("hourglass", 88.dp) }
            }
            val ready = me["readiness"].int
            Row(
                Modifier.padding(top = 16.dp).fillMaxWidth().press(scale = .985f) { EM.go("mastery") }.clip(r(16.dp))
                    .background(White.copy(alpha = .1f)).border(1.dp, White.copy(alpha = .14f), r(16.dp)).padding(13.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ring(ready / 100f, 52.dp, 5.dp, track = White.copy(alpha = .2f), value = White) {
                    Tx("$ready%", style = ts(13f, 700, 1.1f, L3.f.latin, tnum = true), color = White)
                }
                Column(Modifier.weight(1f)) {
                    Tx(EM.t("الجاهزية التقديرية", "Estimated readiness"), style = ts(13f, 600, 1.55f), color = White)
                    Row(
                        Modifier.padding(top = 4.dp).height(24.dp).clip(r(8.dp)).background(White.copy(alpha = .16f)).padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Ic("trendup", size = 14.dp, color = White, sw = 2.2f)
                        Tx("${EM.sgn(me["readinessDelta"].int, "%")} ${EM.t("هذا الأسبوع", "this week")}", style = L3.t.micro.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.W600), color = White, maxLines = 1, softWrap = false)
                    }
                }
                Ic("chevF", size = 20.dp, color = White)
            }
            PhaseBars()
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                phases().forEachIndexed { i, x ->
                    Column(Modifier.weight(1f).graphicsLayer { alpha = if (i == 0) 1f else .72f }) {
                        Tx(EM.T(x.first), style = ts(12f, 600, 1.35f), color = White)
                        Tx(EM.T(x.third), style = ts(12f, 500, 1.35f), color = White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhaseBars() {
    val a = remember { Animatable(if (Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { if (!Mo.still) { kotlinx.coroutines.delay(200); a.animateTo(1f, tween(1100, easing = Mo.dec)) } }
    Row(Modifier.padding(top = 16.dp).fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        phases().forEachIndexed { i, x ->
            Box(Modifier.weight(x.second.toFloat()).fillMaxHeight().clip(r(5.dp)).background(White.copy(alpha = .22f))) {
                if (i == 0) Box(Modifier.fillMaxHeight().fillMaxWidth(a.value).clip(r(5.dp)).background(White))
            }
        }
    }
}

private class Pri(val t: Pair<String, String>, val w: Int, val p: Int, val d: Pair<String, String>)
private val PRI = listOf(
    Pri("الاشتقاق" to "Derivatives", 18, 31, "يفتح اللوغاريتم والتكامل" to "Unlocks logarithm and integration"),
    Pri("التابع اللوغاريتمي النيبري" to "Natural logarithm", 14, 10, "بعد الاشتقاق" to "After derivatives"),
    Pri("التكامل والتوابع الأصلية" to "Integration", 14, 0, "بعد الاشتقاق" to "After derivatives"),
    Pri("الأعداد العقدية" to "Complex numbers", 10, 20, "مستقل · مناسب لأيام التعب" to "Independent · good for tired days"),
)

/** the units with the most weight still open, from the student's own mastery; null = the demo list */
private fun livePri(): List<Pri>? = if (EM.progress == null) null else D["curriculum"]["bac"].list.flatMap { it["units"].list }
    .sortedByDescending { it["w"].dbl * (1 - it["p"].dbl) }.take(4).map { u ->
        val p = (u["p"].dbl * 100).toInt()
        Pri(u.ae, u["w"].int, p, "بقي ${100 - p}% من مهاراتها" to "${100 - p}% of its skills left")
    }

/** priorities by exam weight (BAC) */
@Composable
private fun Priorities() {
    val c = L3.c
    Column(Modifier.padding(horizontal = 20.dp)) {
        // .card padding 0 inside its 1 px border; .pg-pri + .pg-pri { border-top: 1px } adds a pixel to each next row
        Card(pad = androidx.compose.foundation.layout.PaddingValues(1.dp)) {
            (livePri() ?: PRI).forEachIndexed { i, x ->
                Row(
                    Modifier.fillMaxWidth().drawBehind { if (i > 0) drawLine(c.line, Offset(0f, .5.dp.toPx()), Offset(size.width, .5.dp.toPx()), 1.dp.toPx()) }
                        .padding(start = 16.dp, end = 16.dp, top = if (i > 0) 13.dp else 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    val ksh = r(10.dp)
                    Box(
                        Modifier.size(32.dp)
                            .then(if (i == 0) Modifier.dropShadow(ksh, Shadow(radius = 12.dp, spread = (-6).dp, offset = DpOffset(0.dp, 6.dp), color = c.pri)) else Modifier)
                            .clip(ksh)
                            .then(if (i == 0) Modifier.drawBehind { drawRect(cssLinear(160f, size, 0f to mix(c.pri, .8f, Color.White), 1f to c.pri)) } else Modifier.background(c.surface2)),
                        contentAlignment = Alignment.Center,
                    ) { Tx("${i + 1}", style = ts(13f, 700, 1.2f, L3.f.latin), color = if (i == 0) c.onPri else c.ink2) }
                    Column(Modifier.weight(1f)) {
                        // <b class="t-label"> is inline in .grow: its line is the block's 24.8 strut, not 15 × 1.3
                        Tx(EM.T(x.t), style = L3.t.label.copy(lineHeight = strut(15f)))
                        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) { Bar(x.p / 100f, thin = true) }
                            // .w: `font: 600 12px f-latin` (line-height normal: 15)
                            Tx("${x.p}%", style = ts(12f, 600, 1.25f, L3.f.latin), color = c.ink3, maxLines = 1, softWrap = false)
                        }
                        Tx(EM.T(x.d), Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink2)
                    }
                    // .wt: `font: 700 12px f-latin` (line-height normal with the Arabic fallback: 18) + 3 px padding = 24
                    Box(Modifier.clip(Pill).background(c.priSoft).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Tx("${EM.t("وزن", "wt")} `${x.w}`", style = ts(12f, 700, 1.5f), color = c.pri, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        Tx(EM.t("الأوزان تقديرية حتى يُعتمد توزيع العلامات (D-011).", "Weights are estimates until the mark split is confirmed (D-011)."), Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink3)
    }
}
