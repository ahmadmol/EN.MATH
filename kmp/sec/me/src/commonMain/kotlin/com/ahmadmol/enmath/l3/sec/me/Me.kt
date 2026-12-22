package com.ahmadmol.enmath.l3.sec.me

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.Chars
import com.ahmadmol.enmath.l3.ui.Chip
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.Counter
import com.ahmadmol.enmath.l3.ui.Field
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.fadeEdges
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiCounter
import com.ahmadmol.enmath.l3.ui.LocalLiBare
import com.ahmadmol.enmath.l3.ui.LocalLiFirst
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Mark
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.SegC
import com.ahmadmol.enmath.l3.ui.SegItem
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Switch
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* EN.MATH L3 · Me hub (SCR-ME-*), my character (room + picker), settings, privacy and help (js/screens/me.js).
   One Me tab: segments التقدّم · الخطة · الإنجازات, then the general list. Everything stays on the device. */

/** registers the screens of js/screens/me.js, in its order */
fun registerMe() {
    val x = EM.st.extra
    if (x["meSeg"] == null) x["meSeg"] = "progress"
    if (x["chMood"] == null) x["chMood"] = "welcome"
    EM.reg(ScreenDef("me", "me", "أنا", "Me", tab = "me", nav = true, states = listOf("default", "loading"), ownLoading = true) { _, c -> MeHub(c) })
    EM.reg(ScreenDef("profile", "me", "شخصيتي", "My character", tab = "me") { _, _ -> Profile() })
    EM.reg(ScreenDef("companion", "me", "اختيار الشخصية", "Choose a character", tab = "me") { _, _ -> Companion() })
    EM.reg(ScreenDef("settings", "me", "الإعدادات", "Settings", tab = "me") { _, _ -> Settings() })
    EM.reg(ScreenDef("privacy", "me", "الخصوصية والبيانات", "Privacy and data", tab = "me", states = listOf("default", "success")) { _, c -> Privacy(c) })
    EM.reg(ScreenDef("switch-profile", "me", "تبديل الملف", "Switch profile", overlay = true, base = "me") { _, _ -> SwitchProfile() })
    EM.reg(ScreenDef("help", "me", "المساعدة", "Help", tab = "me") { _, _ -> Help() })
    EM.reg(ScreenDef("about", "me", "حول التطبيق", "About", tab = "me") { _, _ -> About() })
    EM.reg(ScreenDef("birth", "me", "عيد الميلاد", "Birthday", overlay = true, base = "settings") { _, _ -> BirthSheet() })
    EM.reg(ScreenDef("birthday", "me", "تهنئة عيد الميلاد", "Birthday greeting", overlay = true, base = "home") { _, _ -> Birthday() })
    EM.reg(ScreenDef("edit-exam-date", "me", "موعد الامتحان", "Exam date", overlay = true, base = "me", stages = listOf("bac"), alt = "goal-edit") { p, _ -> ExamDate(p) })
}

/* ═══════════ shared ═══════════ */

private val MOOD_LIST = listOf(
    "welcome" to ("الترحيب" to "Welcome"), "study" to ("الدراسة" to "Studying"), "think" to ("التفكير" to "Thinking"), "focus" to ("التركيز" to "Focus"),
    "cheer" to ("التشجيع" to "Encouraging"), "correct" to ("إجابة صحيحة" to "Correct answer"), "wrong" to ("إجابة خاطئة" to "Wrong answer"),
    "retry" to ("المحاولة مجددًا" to "Try again"), "success" to ("النجاح" to "Success"), "celebrate" to ("الاحتفال" to "Celebration"),
    "achieve" to ("تحقيق إنجاز" to "Achievement"), "rest" to ("الاستراحة" to "Break"),
)
private fun moodLabel(id: String) = EM.T(MOOD_LIST.firstOrNull { it.first == id }?.second ?: MOOD_LIST[0].second)

private fun ch(): Chars.C = Chars.all[EM.st.avatar[EM.st.stage]] ?: Chars.all.values.first { it.stage == EM.st.stage }
private fun chName(c: Chars.C) = EM.t(c.ar, c.en)
private fun chDesc(c: Chars.C) = EM.t(c.dAr, c.dEn)
private var meSeg: String
    get() = EM.st.extra["meSeg"] as? String ?: "progress"
    set(v) { EM.st.extra["meSeg"] = v }
private var chMood: String
    get() = EM.st.extra["chMood"] as? String ?: "welcome"
    set(v) { EM.st.extra["chMood"] = v }
private var remindOn: Boolean
    get() = EM.reminding
    set(v) { EM.st.remind = v }

/**
 * .list: like the kit's LiList, but the 1px border takes room as in CSS (the rows start 1dp inside it), so a list is
 * 2dp taller and its rows sit 1dp further in, exactly as on the site.
 */
@Composable
private fun MeList(content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    val sh = r(16.dp)
    CompositionLocalProvider(LocalLiBare provides false, LocalLiFirst provides remember { LiCounter() }) {
        Column(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(1.dp),
            content = content,
        )
    }
}

/** CSS: a text inline in a block of the body font gets the block's strut, 16px × 1.55 = 24.8 (not its own line-height) */
private const val STRUT = 24.8f

/** .sheet h2 */
@Composable
private fun SheetH2(text: String, modifier: Modifier = Modifier) = Tx(text, modifier, style = ts(20f, 600, 1.35f, L3.f.display))

/** fade-up (d-md, e-dec) */
@Composable
private fun Modifier.fadeUp(): Modifier {
    val a = remember { Animatable(if (Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(Mo.md, easing = Mo.dec)) }
    return graphicsLayer { alpha = a.value; translationY = 10.dp.toPx() * (1f - a.value) }
}

/** a `<ul>` with disc markers (padding-inline-start 1.2em, body-s, line-height 1.9) */
@Composable
private fun Bullets(items: List<String>) {
    val c = L3.c
    val st = ts(14f, 400, 1.9f)
    Column(Modifier.padding(vertical = 14.dp)) {
        items.forEach { s ->
            Box(Modifier.fillMaxWidth().padding(start = 16.8.dp)) {
                Box(Modifier.offset(x = (-9.5).dp, y = 11.dp).size(5.dp).clip(CircleShape).background(c.ink2))
                Tx(s, style = st, color = c.ink2)
            }
        }
    }
}

/* ═══════════ Me hub (SCR-ME-01) ═══════════ */

@Composable
private fun MeHub(cx: Ctx) {
    if (cx.state == "loading") { Page(noTop = true) { Skel("home") }; return }
    val bac = EM.isBac
    val seg = meSeg
    Page(noTop = true) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Tx(EM.t("أنا", "Me"), style = L3.t.h1)
            IBtn("gear", label = EM.t("الإعدادات", "Settings")) { EM.go("settings") }
        }
        MeHead()
        SegC(
            listOf(SegItem("progress", EM.t("التقدّم", "Progress")), SegItem("plan", EM.t("الخطة", "Plan")), SegItem("ach", EM.t("الإنجازات", "Achievements"))),
            seg, Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
        ) { meSeg = it }
        // a tab swaps its content at once (no fade)
        key(seg) {
            Column {
                when (seg) {
                    "plan" -> SegPlan(bac)
                    "ach" -> SegAch(bac)
                    else -> SegProgress(bac)
                }
            }
        }
        Sec(EM.t("عام", "General"))
        MeList {
            Li(EM.t("شخصيتي", "My character"), sub = chName(ch()), icon = "palette") { EM.go("profile") }
            Li(EM.t("الإعدادات", "Settings"), icon = "gear") { EM.go("settings") }
            Li(EM.t("الخصوصية والبيانات", "Privacy and data"), sub = EM.t("كل شيء على جهازك", "Everything stays on your device"), icon = "shield") { EM.go("privacy") }
            Li(EM.t("تبديل الملف", "Switch profile"), icon = "users") { EM.go("switch-profile") }
            Li(EM.t("المساعدة", "Help"), icon = "help") { EM.go("help") }
            Li(EM.t("حول EN.MATH", "About EN.MATH"), icon = "info") { EM.go("about") }
        }
    }
}

/** .me-head: the room with the companion, name, level, XP and counters */
@Composable
private fun MeHead() {
    val c = L3.c
    val s = EM.me(); val bac = EM.isBac
    val xpTo = s["xpTo"].takeUnless { it.isNull }?.int ?: if (bac) 4500 else 1500
    val sh = r(24.dp)
    Row(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
            .drawBehind { drawRect(cssLinear(160f, size, 0f to c.priSoft, .62f to c.surface)) }
            .border(1.dp, c.line, sh).padding(start = 21.dp, end = 21.dp, top = 17.dp, bottom = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            Modifier.size(118.dp, 124.dp).press(label = EM.t("شخصيتي", "My character")) { EM.go("profile") }
                .drawBehind { val rr = 75.dp.toPx(); glow(Offset(size.width / 2, size.height + 30.dp.toPx() - rr), rr, 0f to mix(c.pri, .26f), 1f to Color.Transparent) },
            contentAlignment = Alignment.BottomCenter,
        ) { Cmp("welcome", 112.dp, crop = "half", force = true) }
        Column(Modifier.weight(1f).padding(bottom = 16.dp)) {
            Tx(EM.name(), style = ts(24f, 600, 1.2f, L3.f.display))
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag("${EM.t("المستوى", "Level")} `${s["level"].int}`", "pri")
                Tx("${s["xp"].int} / $xpTo XP", Modifier.weight(1f, fill = false), style = ts(13f, 400, 1.55f, L3.f.latin, tnum = true), color = c.ink2)
            }
            Bar(s["xp"].int.toFloat() / xpTo, Modifier.padding(top = 8.dp), thin = true)
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val rh = s["rhythm"].list
                if (bac) Counter("rhythm", "${rh[0].int}/${rh[1].int}", label = EM.t("الإيقاع", "Rhythm")) { EM.go("streak") }
                else Counter("streak", s["streak"].str, label = EM.t("السلسلة", "Streak")) { EM.go("streak") }
                Counter("gem", "${EM.st.gems[EM.st.stage] ?: 0}", label = EM.t("الجواهر", "Gems")) { EM.go("gems") }
            }
        }
    }
}

@Composable
private fun SegProgress(bac: Boolean) {
    val c = L3.c
    val s = EM.me()
    val live = EM.progress
    val lv = if (live != null) D["skills"][EM.st.stage].list.flatMap { u -> u["s"].list.map { it.int } } else if (bac) listOf(4, 3, 3, 1, 1, 2, 2, 0, 0, 0, 0, 3, 2, 2, 1, 0, 0, 0, 0, 0, 0, 0) else listOf(4, 3, 3, 2, 1, 1) + List(16) { 0 }
    val mins = D["week"]["minutes"][EM.st.stage].list.sumOf { it.int }
    Row(Modifier.padding(horizontal = 20.dp).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("$mins" to EM.t("دقيقة هذا الأسبوع", "min this week"), "${live?.accuracy ?: if (bac) 71 else 82}%" to EM.t("دقة الإجابات", "accuracy"), "${live?.firstTry ?: if (bac) 58 else 64}%" to EM.t("من أول مرة", "first try"))
            .forEach { (v, l) ->
                // padding 12 + the 1px border; b: `font: 600 1.25rem Inter` resets line-height to normal (24.5);
                // small sits inline in the card, so its line is the card's strut (24.8), not 12 × 1.55
                Card(Modifier.weight(1f).fillMaxHeight(), pad = PaddingValues(13.dp)) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Tx(v, style = L3.t.num(20f, 600, 24.5f / 20f))
                        Tx(l, style = ts(12f, 400, STRUT / 12f), color = c.ink2, align = TextAlign.Center)
                    }
                }
            }
    }
    Card(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).fillMaxWidth(), pad = PaddingValues(17.dp), onClick = { EM.go("skillmap") }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Tx(EM.t("خريطة المهارات", "Skill map"), style = L3.t.label)
            Ic("chevF", size = 20.dp, color = c.ink3)
        }
        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lv.chunked(11).forEach { rowL ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // a short last row keeps the tile size
                    (rowL + List(if (live != null) 11 - rowL.size else 0) { -1 }).forEach { l ->
                        val bg = when (l) { -1 -> Color.Transparent; 1 -> mix(c.pri, .22f, c.surface3); 2 -> mix(c.pri, .45f, c.surface3); 3 -> c.pri; 4 -> c.gold; else -> c.surface3 }
                        Box(Modifier.weight(1f).aspectRatio(1f).clip(r(4.dp)).background(bg))
                    }
                }
            }
        }
        Tx(
            if (live != null) lv.count { it >= 3 }.let { n -> EM.t("الثابتة والمتقنة: $n من ${lv.size}.", "Proficient or mastered: $n of ${lv.size}.") }
            else if (bac) EM.t("المشتقات تحتاج دعمًا: وزنها في الامتحان كبير.", "Derivatives need support: they weigh a lot in the exam.")
            else EM.t("مهارة متقنة واحدة و2 ثابتتان. التالية: الكسور المختزلة.", "1 mastered and 2 proficient. Next: reduced fractions."),
            Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink2,
        )
    }
    Sec(EM.t("التفاصيل", "Details"))
    MeList {
        Li(EM.t("الإحصاءات", "Statistics"), sub = EM.t("الوقت، الدقة، ومعايرة الثقة", "Time, accuracy and confidence"), icon = "chart") { EM.go("stats") }
        Li(EM.t("الإتقان حسب الكتاب", "Mastery by book"), sub = if (bac) EM.t("مرتّب حسب وزن الامتحان", "Ordered by exam weight") else EM.t("الجبر والهندسة", "Algebra and geometry"), icon = "mosaic") { EM.go("mastery") }
        val rh = s["rhythm"].list
        Li(
            if (bac) EM.t("إيقاع الدراسة", "Study rhythm") else EM.t("السلسلة", "Streak"),
            sub = if (bac) EM.t("${rh[0].int} من ${rh[1].int} أيام هذا الأسبوع", "${rh[0].int} of ${rh[1].int} days this week")
            else if (EM.progress != null) EM.t("${com.ahmadmol.enmath.l3.core.count(s["streak"].int, "يوم واحد", "يومان", "أيام", "يومًا")} · ${com.ahmadmol.enmath.l3.core.count(s["shields"].int, "درع واحد", "درعان", "دروع", "درعًا")}", "${s["streak"].int} days · ${s["shields"].int} shields")
            else EM.t("${s["streak"].int} أيام · ${s["shields"].int} درع", "${s["streak"].int} days · ${s["shields"].int} shields"),
            icon = if (bac) "calendar" else "flame", tile = if (bac) "" else "acc",
        ) { EM.go("streak") }
        if (bac) Li(EM.t("سجل الامتحانات التجريبية", "Mock exam history"), sub = (EM.progress?.let { pr -> pr.exams.lastOrNull()?.score?.let { EM.t("آخر نتيجة $it/200 (تقديرية)", "Last $it/200 (estimate)") } ?: EM.t("لا امتحانات بعد", "No exams yet") } ?: EM.t("آخر نتيجة 141/200 (تقديرية)", "Last 141/200 (estimate)")), icon = "history") { EM.go("exam-history") }
        Li(EM.t("تقرير لولي الأمر", "Guardian report"), sub = EM.t("ملخص هادئ للأسبوع، يُشارك من جهازك", "A calm weekly summary, shared from your device"), icon = "file") { EM.go("report") }
    }
}

@Composable
private fun SegPlan(bac: Boolean) {
    val c = L3.c
    val s = EM.me()
    Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), pad = PaddingValues(17.dp), onClick = { EM.go("plan") }) {
        // span.overline is inline in the button: its line is the strut (24.8)
        val ov = EM.t("خطة اليوم", "Today's plan")
        Tx(if (EM.st.lang == "en") ov.uppercase() else ov, style = L3.t.overline.copy(lineHeight = (STRUT / 12f).em), color = c.ink3)
        val live = EM.progress
        val goal = EM.st.goal[EM.st.stage] ?: 15
        val next = EM.week()?.firstOrNull { it.today }?.items?.firstOrNull { !it.ok }
        val did = live?.let { it.week[com.ahmadmol.enmath.l3.core.Progress.weekday(it.today)] } ?: 0
        Tx(
            if (live != null) next?.let { EM.T(it.title) } ?: EM.t("أنهيت مهام اليوم", "Today is done")
            else if (bac) EM.t("45 دقيقة: النهايات ثم مراجعة المشتقات", "45 min: limits, then derivatives review") else EM.t("3 محطات: الكسور المختزلة", "3 stations: reduced fractions"),
            Modifier.padding(top = 4.dp), style = L3.t.h2,
        )
        Bar(if (live != null) (did.toFloat() / goal).coerceAtMost(1f) else if (bac) .4f else 2f / 3f, Modifier.padding(top = 12.dp))
        Tx(if (live != null) EM.t("$did من $goal دقيقة", "$did of $goal min") else if (bac) EM.t("18 من 45 دقيقة", "18 of 45 min") else EM.t("2 من 3 محطات", "2 of 3 stations"), Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink2)
    }
    Sec(EM.t("أدوات الخطة", "Plan tools"))
    MeList {
        Li(EM.t("جلسة تركيز", "Focus session"), sub = EM.t("25 دقيقة بلا مقاطعة", "25 minutes, no interruptions"), icon = "focus", tile = "hint") { EM.go("focus") }
        Li(EM.t("الهدف اليومي", "Daily goal"), sub = if (EM.progress != null) EM.studyDays.count { it }.let { n -> EM.t("${EM.st.goal[EM.st.stage] ?: 15} دقيقة · أيام الدراسة $n", "${EM.st.goal[EM.st.stage] ?: 15} min · $n study days") } else if (bac) EM.t("45 دقيقة · 5 أيام في الأسبوع", "45 min · 5 days a week") else EM.t("15 دقيقة يوميًا", "15 minutes a day"), icon = "target") { EM.go("goal-edit") }
        if (bac) Li(EM.t("موعد الامتحان", "Exam date"), sub = "${EM.T(s["examDate"])} · `${s["examDays"].int}` ${EM.t("يومًا", "days")}", icon = "calendar", tile = "acc") { EM.open("edit-exam-date") }
        Li(EM.t("التذكير اليومي", "Daily reminder"), sub = if (EM.reminding) "${EM.t("الساعة", "At")} `${EM.st.reminder}`" else EM.t("متوقف", "Off"), icon = "bell") { EM.go("settings") }
    }
}

@Composable
private fun SegAch(bac: Boolean) {
    val c = L3.c
    val ach = EM.achievements().take(6)
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ach.chunked(3).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { a ->
                    // padding 12 + the 1px border; small: 12 / 1.35, weight 400
                    Card(Modifier.weight(1f).fillMaxHeight(), pad = PaddingValues(13.dp), onClick = { EM.go("achievements") }) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ITile(a["icon"].str, tone = if (a["done"].bool) "gold" else "mute")
                            Tx(EM.T(a), style = L3.t.labelS, align = TextAlign.Center)
                            val p = a["p"].list
                            Tx(if (a["done"].bool) EM.T(a["date"]) else "`${p[0].int}`/`${p[1].int}`", style = ts(12f, 400, 1.35f), color = c.ink2, align = TextAlign.Center)
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    Sec(EM.t("الجواهر والمتجر", "Gems and shop"))
    MeList {
        Li(
            EM.t("محفظة الجواهر", "Gem wallet"), sub = EM.t("للتجميل فقط، لا تُشترى بالمال", "Cosmetic only, never bought with money"), icon = "gem", tile = "gem",
            // <b class="num cgem"> inside .li .end: the end's 13px, bold
            end = { Tx("${EM.st.gems[EM.st.stage] ?: 0}", style = L3.t.num(13f, 700, 1.55f), color = c.gem) },
        ) { EM.go("gems") }
        Li(EM.t("المتجر", "Shop"), sub = EM.t("مرافق، ألوان، إكسسوارات، وثيمات للمسار", "Companions, colours, accessories and path themes"), icon = "bag", tile = "acc") { EM.go("shop") }
        Li(EM.t("كل الإنجازات", "All achievements"), icon = "trophy", tile = "gold") { EM.go("achievements") }
    }
}

/* ═══════════ my character (SCR-ME-02) ═══════════ */

@Composable
private fun Profile() {
    val c = L3.c
    val C = ch()
    val mood = chMood
    val pres = mapOf("full" to EM.t("حاضرة دائمًا", "Always present"), "quiet" to EM.t("هادئة أثناء الأسئلة", "Quiet during questions"), "hidden" to EM.t("مخفية أثناء الدراسة", "Hidden while studying"))
    Page(
        EM.t("شخصيتي", "My character"),
        acts = { IBtn("edit", label = EM.t("تغيير", "Change")) { EM.go("companion") } },
        foot = { Btn(EM.t("اختر شخصية أخرى", "Pick another character"), block = true, size = "lg", icon = "users") { EM.go("companion") } },
    ) {
        val sh = r(24.dp)
        Box(
            Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp).fillMaxWidth().height(270.dp).clip(sh)
                .drawBehind {
                    drawRect(c.surface2)
                    ellipseGrad(size.width / 2, size.height, size.width * 1.2f, size.height * .8f, 0f to mix(c.pri, .22f, c.surface), .6f to c.surface2)
                    drawOval(mix(c.pri, .16f, c.surface), Offset(-size.width * .1f, size.height + 40.dp.toPx() - 90.dp.toPx()), Size(size.width * 1.2f, 90.dp.toPx()))
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(Modifier.clickable(remember { MutableInteractionSource() }, null) {
                val i = (MOOD_LIST.indexOfFirst { it.first == chMood } + 1) % MOOD_LIST.size
                chMood = MOOD_LIST[i].first
            }) { Cmp(mood, 240.dp, crop = "half", force = true) }
            Tag(moodLabel(mood), "pri", modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
        }
        Column(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Tx(chName(C), style = L3.t.h1, align = TextAlign.Center)
            Tx(chDesc(C), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
            Tx(EM.t("اضغط الشخصية أو اختر حالة لترى تعابيرها", "Tap the character or pick a state to see it"), style = L3.t.micro, color = c.ink3, align = TextAlign.Center)
        }
        Row(
            Modifier.fillMaxWidth().let { val hs = rememberScrollState(); it.fadeEdges(hs).horizontalScroll(hs) }.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { MOOD_LIST.forEach { (id, l) -> Chip(EM.T(l), on = id == mood) { chMood = id } } }
        Sec(EM.t("أثناء الدراسة", "While studying"))
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), kind = "flat") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ITile("eye", size = "sm", iconSize = 20.dp)
                Column(Modifier.weight(1f)) {
                    // b.t-label is inline in .grow: its line is the strut (24.8)
                    Tx(pres[EM.st.presence[EM.st.stage]] ?: "", style = L3.t.label.copy(lineHeight = (STRUT / 15f).em))
                    Tx(EM.t("غيّرها من صفحة الاختيار", "Change it on the picker page"), style = L3.t.micro, color = c.ink2)
                }
            }
        }
    }
}

/* ═══════════ pick a character (SCR-ME-03) ═══════════ */

@Composable
private fun Companion() {
    val c = L3.c
    val st = EM.st.stage
    val pres = EM.st.presence[st] ?: "full"
    val cur = EM.st.avatar[st] ?: ""
    val list = Chars.all.filter { it.value.stage == st }.keys.toList()
    Page(EM.t("اختر شخصيتك", "Choose your character"), foot = { Btn(EM.t("تم", "Done"), block = true, size = "lg") { EM.back() } }) {
        Tx(
            if (EM.isBac) EM.t("ترافقك في الخطة والامتحانات بهدوء، وتظهر في اللحظات المهمة.", "It joins your plan and exams calmly and shows up at the moments that matter.")
            else EM.t("ترافقك في المسار، تشجّعك عند الصواب وتساعدك عند الخطأ.", "It walks the path with you, cheers right answers and helps after mistakes."),
            Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp), style = ts(14f, 400, 1.7f), color = c.ink2,
        )
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            list.chunked(2).forEach { row ->
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { k -> ChCard(k, k == cur) }
                    if (row.size < 2) Spacer(Modifier.weight(1f))
                }
            }
        }
        Sec(EM.t("حالاتها", "Its states"))
        Row(
            Modifier.fillMaxWidth().let { val hs = rememberScrollState(); it.fadeEdges(hs).horizontalScroll(hs) }.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("correct", "think", "retry", "celebrate", "rest").forEach { m ->
                Column(Modifier.width(84.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Char(cur, m, 76.dp, anim = false)
                    Tx(moodLabel(m), style = L3.t.micro, color = c.ink2, align = TextAlign.Center)
                }
            }
        }
        Sec(EM.t("الحضور أثناء الدراسة", "Presence while studying"))
        Column(Modifier.padding(horizontal = 20.dp)) {
            SegC(listOf(SegItem("full", EM.t("حاضرة", "Present")), SegItem("quiet", EM.t("هادئة", "Quiet")), SegItem("hidden", EM.t("مخفية", "Hidden"))), pres) { EM.st.presence[st] = it }
            Tx(
                when (pres) {
                    "quiet" -> EM.t("تظهر في لحظات قليلة فقط، وتهدأ أثناء الأسئلة. مناسب للبكالوريا.", "Shows only at a few moments and stays calm during questions. Suits the Baccalaureate.")
                    "hidden" -> EM.t("لا تظهر أثناء الدراسة. تجدها في صفحة «شخصيتي» فقط.", "Never shows while studying. You find it only on \"My character\".")
                    else -> EM.t("تظهر في المسار وتتفاعل مع إجاباتك.", "Shows on the path and reacts to your answers.")
                },
                Modifier.padding(top = 8.dp), style = L3.t.micro.copy(lineHeight = 1.6.em), color = c.ink2,
            )
        }
    }
}

/** .ch-card: one character to pick */
@Composable
private fun RowScope.ChCard(k: String, on: Boolean) {
    val c = L3.c
    val C = Chars.all.getValue(k)
    val sh = r(24.dp)
    val lift by animateDpAsState(if (on) (-2).dp else 0.dp, tween(Mo.md, easing = Mo.spring2), label = "chl")
    Box(
        Modifier.weight(1f).fillMaxHeight().offset(y = lift)
            .press(scale = .97f, label = chName(C)) {
                EM.st.avatar[EM.st.stage] = k
                EM.toast(EM.t("اخترت ${C.ar}", "You picked ${C.en}"), icon = "check")
            }
            .then(
                if (on) Modifier.dropShadow(sh, Shadow(radius = 0.dp, spread = 3.dp, color = mix(c.pri, .22f))).elev(2, sh, c)
                else Modifier.elev(1, sh, c),
            )
            .hl(sh, c).clip(sh).background(c.surface)
            .drawBehind {
                // ::before, inset auto -20% -42% -20% / height 70% of the padding box (inside the 1.5px border)
                val b = 1.5.dp.toPx(); val w = size.width - 2 * b; val h = size.height - 2 * b
                drawOval(mix(c.pri, .12f), Offset(b - w * .2f, b + h * .72f), Size(w * 1.4f, h * .7f))
            }
            .border(1.5.dp, if (on) c.pri else c.line, sh),
    ) {
        // padding 12 8 inside the 1.5px border; small: 12 / 1.4, weight 400
        Column(Modifier.fillMaxWidth().padding(start = 9.5.dp, end = 9.5.dp, top = 13.5.dp, bottom = 13.5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Char(k, if (on) "welcome" else "idle", 140.dp)
            Tx(chName(C), style = ts(17f, 600, 1.3f, L3.f.display))
            Tx(chDesc(C), style = ts(12f, 400, 1.4f), color = c.ink2, align = TextAlign.Center)
        }
        if (on) {
            val a = remember { Animatable(if (Mo.still) 1f else .6f) }
            LaunchedEffect(Unit) { a.animateTo(1f, tween(Mo.md, easing = Mo.spring2)) }
            Box(
                // .ok: top / inline-end 10 from the padding box, i.e. 11.5 from the outer edge
                Modifier.align(Alignment.TopEnd).padding(top = 11.5.dp, end = 11.5.dp).size(26.dp)
                    .graphicsLayer { scaleX = a.value; scaleY = a.value; alpha = ((a.value - .6f) / .4f).coerceIn(0f, 1f) }
                    .clip(CircleShape).background(c.pri),
                contentAlignment = Alignment.Center,
            ) { Ic("check", size = 16.dp, color = c.onPri) }
        }
    }
}

/* ═══════════ settings (SCR-SET-01) ═══════════ */

/** .set-sec: `font: 600 13px Plex Arabic` resets line-height to normal (19.5) */
@Composable
private fun SetSec(text: String) =
    Tx(text, Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp), style = ts(13f, 600, 19.5f / 13f, L3.f.body), color = L3.c.ink2)

/** .set-row: icon tile, title + sub, and a control; `.set-row + .set-row` adds a 1px top border that takes room */
@Composable
private fun SetRow(icon: String, title: String, sub: String?, first: Boolean = false, subLh: Float = 1.45f, end: @Composable RowScope.() -> Unit) {
    val c = L3.c
    Row(
        Modifier.fillMaxWidth().drawBehind { if (!first) drawRect(c.line, Offset.Zero, Size(size.width, 1.dp.toPx())) }
            .heightIn(min = 64.dp).padding(top = if (first) 0.dp else 1.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        ITile(icon, tone = "mute", size = "sm", iconSize = 20.dp)
        Column(Modifier.weight(1f)) {
            Tx(title, style = ts(14f, 600, 1.55f))
            if (sub != null) Tx(sub, Modifier.padding(top = 2.dp), style = ts(13f, 400, subLh), color = c.ink2)
        }
        end()
    }
}

/** .set-row .segc: a segmented control at its content width (flex: none; each button keeps its content width) */
@Composable
private fun SegInline(items: List<Pair<String, String>>, active: String, onPick: (String) -> Unit) {
    val c = L3.c
    Row(Modifier.clip(Pill).background(c.surface2).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (k, l) ->
            val on = k == active
            Box(
                Modifier.heightIn(min = 40.dp).then(if (on) Modifier.elev(1, Pill, c) else Modifier).clip(Pill)
                    .background(if (on) (if (c.dark) c.surface3 else c.surface) else Color.Transparent)
                    .clickable(remember { MutableInteractionSource() }, null) { onPick(k) }.padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Tx(l, style = ts(13f, 600, 1.3f), color = if (on) c.ink else c.ink2, maxLines = 1, softWrap = false) }
        }
    }
}

@Composable
private fun Settings() {
    val c = L3.c
    val s = EM.st
    Page(EM.t("الإعدادات", "Settings"), large = true) {
        SetSec(EM.t("العرض", "Display"))
        MeList {
            SetRow("globe", EM.t("اللغة", "Language"), EM.t("تتغيّر الواجهة فورًا", "The interface switches at once"), first = true) {
                SegInline(listOf("ar" to "العربية", "en" to "English"), s.lang) { v -> EM.set { lang = v } }
            }
            SetRow(if (s.theme == "dark") "moon" else "sun", EM.t("المظهر", "Appearance"), null) {
                SegInline(listOf("light" to EM.t("فاتح", "Light"), "dark" to EM.t("داكن", "Dark")), s.theme) { v -> EM.set { theme = v } }
            }
            SetRow("textsize", EM.t("حجم النص", "Text size"), EM.t("يكبر النص والرياضيات معًا", "Text and maths scale together")) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IBtn("minus", cls = "ton", label = EM.t("أصغر", "Smaller")) { setFs(-1) }
                    // .set-row .stepper .v: `font: 600 15px Inter`, line-height normal (18)
                    Tx("${(s.fs * 100).roundToInt()}%", Modifier.widthIn(min = 48.dp), style = L3.t.num(15f, 600, 18f / 15f), align = TextAlign.Center)
                    IBtn("plus", cls = "ton", label = EM.t("أكبر", "Larger")) { setFs(1) }
                }
            }
            SetRow("motion", EM.t("تقليل الحركة", "Reduce motion"), EM.t("انتقالات أقصر بلا ارتداد", "Shorter transitions, no bounce")) {
                Switch(s.motion == "reduced", label = EM.t("تقليل الحركة", "Reduce motion")) { EM.set { motion = if (motion == "reduced") "full" else "reduced" } }
            }
        }
        Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp).fillMaxWidth().clip(r(16.dp)).background(c.surface2).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Tx(
                "${EM.t("مثال:", "Example:")} \$\\frac{12}{18}=\\frac{2}{3}\$ ${EM.t("— هكذا يظهر النص والرياضيات بالحجم المختار.", "— this is how text and maths look at this size.")}",
                style = ts(14f, 400, 1.6f),
            )
        }
        SetSec(EM.t("الدراسة", "Study"))
        MeList {
            SetRow(
                "palette", EM.t("حضور المرافق", "Companion presence"),
                mapOf("full" to EM.t("حاضر", "Present"), "quiet" to EM.t("هادئ", "Quiet"), "hidden" to EM.t("مخفي", "Hidden"))[s.presence[s.stage]], first = true,
            ) { Btn(EM.t("تغيير", "Change"), kind = "txt", size = "sm") { EM.go("companion") } }
            // the Inter time in the Plex line makes that line 19.3 tall
            SetRow("bell", EM.t("التذكير اليومي", "Daily reminder"), "${EM.t("الساعة", "At")} `${s.reminder}`", subLh = 19.3f / 13f) {
                Switch(remindOn, label = EM.t("التذكير", "Reminder")) { val on = !remindOn; remindOn = on; if (on && EM.device?.canNotify != true) EM.go("sys-notify") }
            }
            SetRow("sigma", EM.t("الأرقام والرموز", "Numerals and symbols"), EM.t("أرقام 0–9 ورموز لاتينية داخل الرياضيات كما في كتب الوزارة", "Digits 0–9 and Latin symbols in maths, as in the ministry books")) {
                IBtn("info", label = "info") {
                    EM.dialog(
                        EM.t("الأرقام في EN.MATH", "Numerals in EN.MATH"),
                        EM.t("نكتب الأرقام 0–9 والرموز x وy وf كما في كتب الرياضيات السورية، والتعابير الرياضية تُقرأ من اليسار إلى اليمين داخل النص العربي.", "Digits 0–9 and symbols x, y, f follow the Syrian maths books; expressions read left to right inside Arabic text."),
                        icon = "sigma", extra = { MB("f(x)=3x^{2}+2\\quad f'(2)=14", Modifier.padding(top = 12.dp), size = L3.t.sz(20f)) },
                    )
                }
            }
        }
        SetSec(EM.t("الصوت واللمس", "Sound and touch"))
        MeList {
            SetRow("sound", EM.t("الأصوات", "Sounds"), EM.t("أصوات خفيفة عند الإجابة", "Soft sounds on answers"), first = true) {
                Switch(s.sound, label = EM.t("الأصوات", "Sounds")) { EM.set { sound = !sound } }
            }
            SetRow("vibrate", EM.t("الاهتزاز", "Haptics"), EM.t("اهتزاز قصير عند لوحة المفاتيح والإجابة الصحيحة", "A short tick on keys and correct answers")) {
                Switch(s.haptics, label = EM.t("الاهتزاز", "Haptics")) { EM.set { haptics = !haptics } }
            }
        }
        SetSec(EM.t("الحساب والبيانات", "Profile and data"))
        MeList {
            Li(EM.t("المرحلة الدراسية", "School stage"), sub = if (EM.isBac) EM.t("البكالوريا", "Baccalaureate") else EM.t("التاسع", "Grade 9"), icon = "swap") {
                EM.dialog(
                    EM.t("تغيير المرحلة؟", "Change stage?"), EM.t("لكل مرحلة ملف مستقل بتقدّمه. يمكنك التبديل بين الملفين متى شئت.", "Each stage has its own profile and progress. You can switch any time."), icon = "swap",
                    actions = listOf(
                        DlgAction(EM.t("إلغاء", "Cancel")),
                        DlgAction(if (EM.isBac) EM.t("إلى التاسع", "To Grade 9") else EM.t("إلى البكالوريا", "To Baccalaureate"), "pri", act = {
                            EM.set { stage = if (stage == "bac") "g9" else "bac" }; EM.reset("home")
                        }),
                    ),
                )
            }
            if (EM.progress != null) Li(EM.t("عيد الميلاد", "Birthday"), sub = birthLabel(), icon = "calendar") { EM.go("birth") }
            Li(EM.t("الخصوصية والبيانات", "Privacy and data"), icon = "shield") { EM.go("privacy") }
            Li(EM.t("حول التطبيق", "About"), icon = "info") { EM.go("about") }
        }
        Tx("EN.MATH · ${EM.t("الإصدار", "Version")} `0.9.0`", Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), style = L3.t.micro, color = c.ink3)
    }
}

private fun setFs(d: Int) {
    val v = ((EM.st.fs + d * .15f) * 100).roundToInt() / 100f
    EM.set { fs = max(1f, min(1.6f, v)) }
}

/* ═══════════ privacy & data (SCR-SET-02) ═══════════ */

@Composable
private fun Privacy(cx: Ctx) {
    val c = L3.c
    Page(EM.t("الخصوصية والبيانات", "Privacy and data")) {
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), kind = "tint") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Cmp("idle", 64.dp, force = true)
                Column(Modifier.weight(1f)) {
                    // b.t-label is inline in .grow: its line is the strut (24.8)
                    Tx(EM.t("كل شيء على هذا الجهاز", "Everything stays on this device"), style = L3.t.label.copy(lineHeight = (STRUT / 15f).em))
                    Tx(
                        EM.t("لا حسابات، لا مزامنة، لا إعلانات، ولا تتبّع. لا يغادر شيء جهازك إلا إذا صدّرته بنفسك.", "No accounts, no sync, no ads and no tracking. Nothing leaves your device unless you export it yourself."),
                        Modifier.padding(top = 4.dp), style = L3.t.micro.copy(lineHeight = 1.6.em), color = c.ink2,
                    )
                }
            }
        }
        if (cx.state == "success") Banner("check", if (EM.progress != null) EM.t("حُفظت النسخة في المكان الذي اخترته.", "Backup saved where you chose.") else EM.t("حُفظت النسخة في «التنزيلات/EN.MATH».", "Backup saved to \"Downloads/EN.MATH\"."), Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), cls = "ok")
        Sec(EM.t("النسخ الاحتياطي", "Backup"))
        MeList {
            Li(EM.t("تصدير نسخة احتياطية", "Export a backup"), sub = EM.t("ملف واحد فيه تقدّمك وأخطاؤك وإعداداتك", "One file with your progress, mistakes and settings"), icon = "download") { exportSheet() }
            Li(EM.t("استيراد نسخة", "Import a backup"), sub = EM.t("من ملف على جهازك أو من إصدار أقدم", "From a file on your device or an older version"), icon = "upload") { EM.go("legacy-import") }
        }
        Sec(EM.t("ما الذي يُحفظ؟", "What is stored?"))
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), pad = PaddingValues(17.dp)) {
            Bullets(
                listOf(
                    EM.t("تقدّمك في المحطات والمهارات", "Your progress in stations and skills"), EM.t("دفتر الأخطاء وجدول المراجعة", "The mistakes notebook and review schedule"),
                    EM.t("الجواهر والمتجر والمرافق", "Gems, shop and companion"), EM.t("إعداداتك", "Your settings"),
                ) + (if (EM.birth != null) listOf(EM.t("يوم ميلادك وشهره", "The day and month of your birthday")) else emptyList()),
            )
        }
        Sec(EM.t("منطقة الخطر", "Danger zone"))
        MeList {
            Li("{cbad|${EM.t("حذف كل البيانات", "Delete all data")}}", sub = EM.t("لا يمكن التراجع، صدّر نسخة أولًا", "Cannot be undone; export first"), icon = "trash", tile = "bad") { deleteAll() }
        }
    }
}

private fun exportSheet() = EM.sheet {
    val c = L3.c
    // a student's file is made when the sheet opens; the demo shows the site's sample
    val file = remember { if (EM.progress == null) null else com.ahmadmol.enmath.l3.core.Backup.fileName(EM.today()) to EM.backup().text() }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ITile("download", size = "lg", iconSize = 28.dp)
        SheetH2(EM.t("تصدير نسخة احتياطية", "Export a backup"))
        Tx(EM.t("سيُفتح منتقي الملفات في النظام لتختار مكان الحفظ.", "The system file picker opens so you choose where to save."), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
    }
    Card(Modifier.padding(top = 16.dp).fillMaxWidth(), kind = "flat") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ITile("file", size = "sm", iconSize = 20.dp)
            Column(Modifier.weight(1f)) {
                Tx(file?.first ?: "enmath-backup-2026-12-13.json", style = L3.t.labelS.copy(fontFamily = L3.f.latin, fontFeatureSettings = "tnum"))
                Tx(file?.second?.let { "${max(1, it.encodeToByteArray().size / 1024)} KB" } ?: "148 KB", style = L3.t.micro.copy(fontFamily = L3.f.latin, fontFeatureSettings = "tnum"), color = c.ink2)
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Btn(EM.t("اختر المكان واحفظ", "Choose a place and save"), block = true, size = "lg") {
            EM.closeTop()
            val dev = EM.device
            if (file == null || dev == null) EM.st.state = "success" else dev.saveFile(file.first, file.second) { ok ->
                if (ok == true && EM.cur().id == "privacy") EM.st.state = "success"
                else if (ok == false) EM.toast(EM.t("تعذّر حفظ النسخة. جرّب مكانًا آخر.", "The backup could not be saved. Try another place."), icon = "alert")
            }
        }
        Btn(EM.t("إلغاء", "Cancel"), kind = "txt", block = true) { EM.closeTop() }
    }
}

private fun deleteAll() {
    var typed = ""
    EM.dialog(
    EM.t("حذف كل البيانات؟", "Delete all data?"),
    EM.t("سيُحذف تقدّمك وأخطاؤك وجواهرك من هذا الجهاز نهائيًا. لا يمكن استعادتها إلا من نسخة احتياطية.", "Your progress, mistakes and gems will be removed from this device for good. Only a backup can bring them back."),
    icon = "trash", tone = "bad",
    actions = listOf(
        DlgAction(EM.t("إلغاء", "Cancel")),
        DlgAction(EM.t("متابعة", "Continue"), "danger", act = {
            EM.dialog(
                EM.t("تأكيد أخير", "Final confirmation"), EM.t("اكتب «حذف» للتأكيد.", "Type \"delete\" to confirm."), icon = "alert", tone = "bad", modal = true,
                extra = {
                    var v by remember { mutableStateOf("") }
                    Field(v, { v = it; typed = it.trim() }, Modifier.padding(top = 12.dp).fillMaxWidth())
                },
                actions = listOf(
                    DlgAction(EM.t("إلغاء", "Cancel")),
                    DlgAction(EM.t("احذف نهائيًا", "Delete for good"), "danger", act = {
                        when {
                            EM.progress == null -> EM.toast(EM.t("في النموذج: لم يُحذف شيء.", "Prototype: nothing was deleted."), icon = "info")
                            typed == "حذف" || typed.lowercase() == "delete" -> { EM.wipe(); EM.reset("onboarding"); EM.toast(EM.t("حُذفت كل البيانات", "All data deleted"), icon = "check") }
                            else -> EM.toast(EM.t("لم يُحذف شيء: اكتب «حذف» أولًا.", "Nothing was deleted: type \"delete\" first."), icon = "info")
                        }
                    }),
                ),
            )
        }),
    ),
)
}

/* ═══════════ profiles on this device (SCR-ME-04) ═══════════ */

@Composable
private fun SwitchProfile() {
    val c = L3.c
    SheetH2(EM.t("من يدرس الآن؟", "Who is studying now?"))
    Tx(EM.t("ملفات محفوظة على هذا الجهاز فقط.", "Profiles saved on this device only."), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("g9" to D["students"]["g9"]["level"].int.let { EM.t("التاسع · المستوى $it", "Grade 9 · level $it") }, "bac" to D["students"]["bac"]["level"].int.let { EM.t("البكالوريا · المستوى $it", "Baccalaureate · level $it") }).forEach { (st, sub) ->
            val on = EM.st.stage == st
            Opt(on, onClick = {
                EM.closeTop(); EM.set { stage = st }; EM.reset("home")
            }) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).clip(r(18.dp)).background(c.surface2), contentAlignment = Alignment.Center) {
                        Char(EM.st.avatar[st] ?: "", "idle", 56.dp, crop = "bust", anim = false)
                    }
                    Column {
                        Tx(EM.st.name?.takeIf { EM.progress != null && it.isNotBlank() } ?: EM.T(D["students"][st]["name"]), style = ts(16f, 600, 1.55f))
                        Tx(sub, style = ts(13f, 500, STRUT / 13f), color = c.ink2)
                    }
                }
                if (on) Ic("check", size = 20.dp, color = c.pri)
            }
        }
        Opt(false, onClick = { EM.go("profile-new") }) {
            ITile("userplus", tone = "mute", size = "sm", iconSize = 20.dp)
            Tx(EM.t("ملف جديد", "New profile"), Modifier.weight(1f), style = ts(16f, 600, 1.55f))
        }
    }
}

/** .opt: a selectable row */
@Composable
private fun Opt(on: Boolean, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val c = L3.c
    val sh = r(16.dp)
    Row(
        Modifier.fillMaxWidth().press(scale = .985f, onClick = onClick).heightIn(min = 60.dp).clip(sh)
            .background(if (on) c.priSoft else c.surface).border(if (on) 2.5.dp else 1.5.dp, if (on) c.pri else c.line2, sh)
            .padding(horizontal = 17.5.dp, vertical = 13.5.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically, content = content,
    )
}

/* ═══════════ help (SCR-ME-05) ═══════════ */

@Composable
private fun Help() {
    val c = L3.c
    val q = listOf(
        EM.t("متى تظهر التلميحات؟", "When do hints appear?") to EM.t("بعد محاولتك الأولى. أربع درجات: إشارة، استراتيجية، خطوة محلولة، ثم الحل الكامل. التلميحات لا تكلّف جواهر أبدًا.", "After your first try. Four rungs: nudge, strategy, worked step, full solution. Hints never cost gems."),
        EM.t("ماذا يحدث عندما أخطئ؟", "What happens when I get it wrong?") to EM.t("نشرح ما تعنيه إجابتك ونعطيك محاولة ثانية. الخطأ يذهب إلى دفترك ويعود بصيغة جديدة في جولة الإصلاح. لا قلوب ولا عقوبات.", "We explain what your answer means and give you a second try. The mistake goes to your notebook and returns as a new variant in the fix round. No hearts, no penalties."),
        EM.t("ما فائدة الجواهر؟", "What are gems for?") to EM.t("للتجميل فقط: ألوان وإكسسوارات وثيمات. تُكسب بالدراسة، ولا تُشترى بالمال، ولا تفتح أي درس.", "Cosmetics only: colours, accessories and themes. Earned by studying, never bought with money, and they never unlock a lesson."),
        EM.t("هل يعمل التطبيق دون إنترنت؟", "Does it work offline?") to EM.t("نعم، بالكامل. المحتوى والحل والمراجعة كلها على جهازك.", "Yes, fully. Content, solving and review all run on your device."),
        EM.t("كيف تُحسب الجاهزية؟", "How is readiness computed?") to EM.t("متوسط إتقانك للوحدات موزونًا بوزن كل وحدة في الامتحان. إنها تقدير يساعدك على الترتيب، لا علامة رسمية.", "Your mastery averaged by each unit's exam weight. It is an estimate to guide you, not an official mark."),
    )
    val open = remember { mutableStateListOf(true, false, false, false, false) }
    Page(EM.t("المساعدة", "Help"), large = true) {
        MeList {
            q.forEachIndexed { i, (qq, a) ->
                // .faq details: a 1px bottom border that takes room (not on the last one)
                val last = i == q.size - 1
                Column(
                    Modifier.fillMaxWidth().drawBehind { if (!last) drawRect(c.line, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx())) }
                        .padding(bottom = if (last) 0.dp else 1.dp),
                ) {
                    val rot by animateFloatAsState(if (open[i]) 180f else 0f, tween(Mo.md, easing = Mo.std), label = "faq")
                    Row(
                        Modifier.fillMaxWidth().clickable(remember { MutableInteractionSource() }, null) { open[i] = !open[i] }
                            .heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Tx(qq, Modifier.weight(1f), style = ts(14f, 600, 1.55f))
                        Ic("chevD", Modifier.rotate(rot), size = 20.dp, color = c.ink3)
                    }
                    if (open[i]) Tx(a, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp).fadeUp(), style = ts(14f, 400, 1.7f), color = c.ink2)
                }
            }
        }
        Sec(EM.t("المزيد", "More"))
        MeList {
            Li(EM.t("أعد عرض المقدمة", "Replay the introduction"), icon = "play") { EM.go("onboarding") }
            Li(EM.t("كيف أستخدم لوحة الرياضيات؟", "How do I use the maths keypad?"), icon = "keypad") { EM.go("keypad") }
            Li(EM.t("كيف تعمل المراجعة؟", "How does review work?"), icon = "refresh") { EM.go("review-method") }
        }
    }
}

/* ═══════════ about (SCR-ME-06) ═══════════ */

@Composable
private fun About() {
    val c = L3.c
    Page(EM.t("حول EN.MATH", "About EN.MATH")) {
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Mark(72.dp, fill = c.pri, dot = c.bg)
            Tx("EN.MATH", style = ts(24f, 600, 1.3f, L3.f.latin, ls = .02f), align = TextAlign.Center)
            Tx(EM.t("رياضيات التاسع والبكالوريا، تتعلّمها بالفعل.", "Grade 9 and Baccalaureate maths, learned by doing."), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
            Tag("`0.9.0 · 2026-12`")
        }
        Sec(EM.t("مبادئنا", "Our principles"))
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), pad = PaddingValues(17.dp)) {
            Bullets(listOf(EM.t("يعمل دون إنترنت بالكامل", "Works fully offline"), EM.t("لا إعلانات، لا تتبّع، لا مدفوعات", "No ads, no tracking, no payments"), EM.t("الأخطاء جزء من التعلّم، لا عقوبات", "Mistakes are part of learning, no penalties")))
        }
        val lic = ts(13f, 400, 1.6f)
        Sec(EM.t("مصادر المحتوى", "Content sources"))
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), pad = PaddingValues(17.dp)) {
            Tx(
                EM.t(
                    "مبني على منهاج الرياضيات السوري: {ink b|التاسع} (2025–2026) و{ink b|البكالوريا العلمية} (2023–2024). الأسئلة مكتوبة للتطبيق ومراجَعة مقابل الكتب.",
                    "Built on the Syrian maths curriculum: {ink b|Grade 9} (2025–26) and {ink b|Scientific Baccalaureate} (2023–24). Questions are written for the app and checked against the books.",
                ),
                style = lic, color = c.ink2,
            )
        }
        Sec(EM.t("التراخيص", "Licences"))
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), pad = PaddingValues(17.dp)) {
            listOf("Readex Pro", "IBM Plex Sans Arabic", "Inter", "STIX Two Math").forEachIndexed { i, f ->
                Tx("{ink b|$f} · SIL Open Font License 1.1", if (i > 0) Modifier.padding(top = 8.dp) else Modifier, style = lic, color = c.ink2)
            }
            Tx(EM.t("الأيقونات والمرافقون والرسوم مصممة خصيصًا لـ EN.MATH.", "Icons, companions and illustrations are drawn for EN.MATH."), Modifier.padding(top = 8.dp), style = lic, color = c.ink2)
        }
    }
}

/* ═══════════ exam date (SCR-ME-07, BAC) ═══════════ */

private val MONTHS = listOf(
    "كانون الثاني" to "Jan", "شباط" to "Feb", "آذار" to "Mar", "نيسان" to "Apr", "أيار" to "May", "حزيران" to "Jun",
    "تموز" to "Jul", "آب" to "Aug", "أيلول" to "Sep", "تشرين الأول" to "Oct", "تشرين الثاني" to "Nov", "كانون الأول" to "Dec",
)

/** days since 1970-01-01 of a civil date (H. Hinnant), month 1..12 */
private fun civil(y0: Int, m: Int, d: Int): Long {
    val y = if (m <= 2) y0 - 1 else y0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097L + doe - 719468
}

@Composable
private fun ExamDate(p: P) {
    val c = L3.c
    @Suppress("UNCHECKED_CAST") val pd = p["d"] as? Map<String, Any?> ?: emptyMap()
    // the student's own date: day and month are kept, the year is the next one it falls in
    val pr = EM.progress
    var day by remember { mutableIntStateOf(if (pr != null) EM.st.examD else pd.int("day", 20)) }
    var m by remember { mutableIntStateOf(if (pr != null) EM.st.examM else pd.int("m", 4)) }
    var y by remember { mutableIntStateOf(if (pr != null) com.ahmadmol.enmath.l3.core.Progress.civil(com.ahmadmol.enmath.l3.core.nextDate(pr.today, m + 1, day)).first else pd.int("y", 2027)) }
    // new Date(y, m, day) − new Date(2026, 11, 8): JS rolls an overflowing day into the next month
    val days = if (pr != null) com.ahmadmol.enmath.l3.core.nextDate(pr.today, m + 1, day) - pr.today else civil(y, m + 1, 1) + day - 1 - civil(2026, 12, 8)
    fun keep(mm: Int, d: Int, unknown: Boolean) { if (pr != null) { EM.st.examM = mm; EM.st.examD = d; EM.st.examUnknown = unknown } }
    val len = if (pr == null) 31 else listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)[m]
    LaunchedEffect(len) { if (day > len) day = len }
    SheetH2(EM.t("موعد امتحان البكالوريا", "Baccalaureate exam date"))
    Tx(EM.t("تُبنى خطتك العكسية من هذا الموعد.", "Your backward plan is built from this date."), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
    Row(Modifier.padding(top = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateCol(1f, "$day", true, EM.t("اليوم", "Day"), { day = ((day - 1 + 1 + 31) % 31) + 1 }, { day = ((day - 1 - 1 + 31) % 31) + 1 })
        DateCol(1.4f, EM.T(MONTHS[m]), false, EM.t("الشهر", "Month"), { m = (m + 1 + 12) % 12 }, { m = (m - 1 + 12) % 12 })
        if (pr == null) DateCol(1f, "$y", true, EM.t("السنة", "Year"), { y = max(2026, min(2028, y + 1)) }, { y = max(2026, min(2028, y - 1)) })
    }
    Column(
        Modifier.padding(top = 16.dp).fillMaxWidth().clip(r(16.dp)).background(c.priSoft).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Tx("$days", style = L3.t.num(32f, 600, 1.21f), color = c.pri)
        Tx(EM.t("يومًا حتى الامتحان", "days until the exam"), style = ts(13f, 500, 24.8f / 13f), color = c.ink2)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Btn(EM.t("احفظ الموعد", "Save date"), block = true, size = "lg") { keep(m, minOf(day, len), false); EM.closeTop(); EM.toast(EM.t("حُدّث الموعد وأُعيد بناء الخطة.", "Date updated and the plan rebuilt."), icon = "check") }
        Btn(EM.t("لا أعرف بعد", "I don't know yet"), kind = "txt", block = true) { keep(4, 17, true); EM.closeTop(); EM.toast(EM.t("سنفترض منتصف أيار حتى تحدده.", "We will assume mid-May until you set it."), icon = "info") }
    }
}

/** the day and the month of a birthday: optional, kept on the device only; the year is not asked for */
@Composable
private fun BirthSheet() {
    val b = EM.birth
    var m by remember { mutableIntStateOf((b?.first ?: 1) - 1) }
    var day by remember { mutableIntStateOf(b?.second ?: 1) }
    val len = com.ahmadmol.enmath.l3.core.daysIn(m + 1)
    SheetH2(EM.t("متى عيد ميلادك؟", "When is your birthday?"))
    Tx(EM.t("اختياري. نحفظ اليوم والشهر على جهازك فقط لنهنئك، ولا نسأل عن السنة.", "Optional. The day and month stay on your device, only to greet you. We don't ask for the year."), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = L3.c.ink2)
    Row(Modifier.padding(top = 16.dp, bottom = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateCol(1f, "$day", true, EM.t("اليوم", "Day"), { day = day % len + 1 }, { day = (day - 2 + len) % len + 1 })
        DateCol(1.4f, EM.T(MONTHS[m]), false, EM.t("الشهر", "Month"), { m = (m + 1) % 12; day = minOf(day, com.ahmadmol.enmath.l3.core.daysIn(m + 1)) }, { m = (m + 11) % 12; day = minOf(day, com.ahmadmol.enmath.l3.core.daysIn(m + 1)) })
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Btn(EM.t("احفظ", "Save"), block = true, size = "lg") { EM.birth = (m + 1) to day; EM.closeTop() }
        if (b != null) Btn(EM.t("احذف التاريخ", "Remove the date"), kind = "txt", block = true) { EM.birth = null; EM.closeTop() }
        else Btn(EM.t("لا أريد", "No thanks"), kind = "txt", block = true) { EM.closeTop() }
    }
}

/** the greeting, once a year over Home */
@Composable
private fun Birthday() {
    LaunchedEffect(Unit) { EM.confetti() }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Cmp("celebrate", 168.dp, force = true)
        SheetH2(EM.t("عيد ميلاد سعيد يا ${EM.name()}!", "Happy birthday, ${EM.name()}!"))
        Tx(EM.t("نتمنى لك سنة جميلة. اليوم يومك، والمسار ينتظرك متى شئت.", "Have a lovely year. Today is yours; the path will wait."), style = L3.t.bodyS, color = L3.c.ink2, align = TextAlign.Center)
    }
    Btn(EM.t("شكرًا", "Thank you"), Modifier.padding(top = 20.dp), block = true, size = "lg") { EM.closeTop() }
}

/** "22 كانون الأول", or that none was given */
private fun birthLabel(): String = EM.birth?.let { (m, d) -> "$d ${EM.T(MONTHS[m - 1])}" } ?: EM.t("اختياري", "Optional")

@Composable
private fun RowScope.DateCol(w: Float, v: String, num: Boolean, lbl: String, up: () -> Unit, down: () -> Unit) {
    val c = L3.c
    Column(
        Modifier.weight(w).clip(r(16.dp)).background(c.surface2).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        IBtn("chevU", label = "+", onClick = up)
        Box(Modifier.heightIn(min = 36.dp), contentAlignment = Alignment.Center) {
            Tx(v, style = if (num) L3.t.num(20f, 600, 1.3f) else ts(20f, 600, 1.3f), maxLines = 1, softWrap = false)
        }
        IBtn("chevD", label = "−", onClick = down)
        Tx(lbl, style = ts(12f, 400, 1.55f), color = c.ink2)
    }
}
