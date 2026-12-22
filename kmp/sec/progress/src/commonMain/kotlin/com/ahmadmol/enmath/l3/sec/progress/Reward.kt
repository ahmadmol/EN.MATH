package com.ahmadmol.enmath.l3.sec.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.rangeName
import com.ahmadmol.enmath.l3.core.lessonName
import com.ahmadmol.enmath.l3.core.Progress
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Mark
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Stat
import com.ahmadmol.enmath.l3.ui.Stat3
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import com.ahmadmol.enmath.l3.ui.toneColors
import kotlinx.coroutines.delay

/* ═══════════ reward / mastery / milestone (SCR-PRG-09) ═══════════ */

private class RwK(val rw: Color, val art: String, val mood: String, val over: String, val h: String, val sub: String, val gems: Int, val xp: Int)

private fun done() = EM.reset("home", emptyMap(), "down")

@Composable
internal fun RewardScreen(p: P, c: Ctx) {
    val cc = L3.c
    val kind = p.str("kind").ifEmpty { if (c.state != "default") c.state else "reward" }
    val bac = EM.isBac
    val k = when (kind) {
        "mastery" -> RwK(cc.gold, "star", "achieve", EM.t("مهارة متقنة", "Skill mastered"),
            if (bac) EM.t("أتقنت: معادلة المماس", "Mastered: tangent line") else EM.t("أتقنت: القاسم المشترك الأكبر", "Mastered: greatest common divisor"),
            EM.t("ستعود إليك في مراجعة بعد 3 أسابيع لتبقى ثابتة.", "It will come back in a review in 3 weeks so it stays."), 20, 30)
        "milestone" -> RwK(cc.acc, "gift", "success", EM.t("علامة طريق", "Milestone"),
            if (bac) EM.t("منتصف الجزء الأول", "Halfway through Part 1") else EM.t("منتصف الوحدة الأولى", "Halfway through unit 1"),
            EM.t("فتحت خلفية جديدة لغرفتك: فجر الزعفران.", "You unlocked a new room background: Saffron dawn."), 15, 25)
        else -> RwK(cc.gold, "trophy", "celebrate", EM.t("وحدة مكتملة", "Unit complete"),
            if (bac) EM.t("أنهيت «النهايات والاستمرار»", "You finished \"Limits & continuity\"") else EM.t("أنهيت «الأعداد والكسور»", "You finished \"Numbers & fractions\""),
            EM.t("كل محطاتها مكتملة. اختبار الوحدة يحوّلها إلى متقنة.", "All its stations are done. The unit test turns it to mastered."), 20, 40)
    }
    LaunchedEffect(kind) {
        // the milestone unlocks the room for free
        if (kind == "milestone") PS.own("rm-dawn")
        delay(260); EM.confetti()
    }
    Page(
        noTop = true, back = false, bodyPad = PaddingValues(top = 12.dp),
        foot = {
            if (kind == "reward") {
                Btn(EM.t("ابدأ اختبار الوحدة", "Start the unit test"), block = true, size = "lg") { EM.go("unit-test") }
                Btn(EM.t("تابع المسار", "Continue the path"), kind = "txt", block = true) { done() }
            } else Btn(EM.t("تابع", "Continue"), block = true, size = "lg") { done() }
        },
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RwStage(k, bac)
            Ovl(k.over)
            Tx(k.h, Modifier.widthIn(max = ch(24f, L3.t.h1)), style = L3.t.h1, align = TextAlign.Center)
            Tx(k.sub, Modifier.widthIn(max = ch(30f, L3.t.bodyS)), style = L3.t.bodyS, color = cc.ink2, align = TextAlign.Center)
            Stat3(listOf(
                Stat(sg(k.gems), EM.t("جوهرة", "gems"), "gem", "cgem"),
                Stat(sg(k.xp), "XP", "star", "cgold"),
                when {
                    kind == "mastery" -> Stat(EM.t("متقنة", "Mastered"), EM.t("المستوى", "level"), "crown", "cp")
                    bac -> Stat(sg(3, "%"), EM.t("جاهزية", "readiness"), "trendup", "cp")
                    else -> Stat("5/8", EM.t("محطات", "stations"), "target", "cp")
                },
            ))
        }
        PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                when (kind) {
                    "mastery" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Mg(3, 34.dp); Ic("arrow", size = 18.dp, color = cc.ink3); Mg(4, 34.dp)
                        }
                        Column(Modifier.weight(1f)) {
                            Tx("${EM.T(EM.MASTERY[3])} ← ${EM.T(EM.MASTERY[4])}", Modifier.inlineBox(), style = L3.t.label)
                            Tx(EM.t("اجتزت اختبار الوحدة بـ 85%", "You passed the unit test with 85%"), style = L3.t.micro, color = cc.ink2)
                        }
                    }
                    "milestone" -> {
                        Portrait(PS.Look(PS.look().frame, "rm-dawn", null), 56.dp, "correct", noPin = true)
                        Column(Modifier.weight(1f)) {
                            Tx(EM.t("خلفية فجر الزعفران", "Saffron dawn room"), Modifier.inlineBox(), style = L3.t.label)
                            Tx(EM.t("جرّبها الآن من المتجر، مجانًا.", "Try it now in the shop, free."), style = L3.t.micro, color = cc.ink2)
                        }
                        Btn(EM.t("جرّبها", "Try"), kind = "ton", size = "sm") { EM.go("shop", p("cat" to "room")) }
                    }
                    else -> {
                        ITile("clipcheck")
                        Column(Modifier.weight(1f)) {
                            Tx(EM.t("اختبار الوحدة جاهز", "Unit test ready"), Modifier.inlineBox(), style = L3.t.label)
                            Tx(EM.t("12 سؤالًا · 80% لتتقن الوحدة", "12 questions · 80% to master the unit"), style = L3.t.micro, color = cc.ink2)
                        }
                        Btn(EM.t("لاحقًا", "Later"), kind = "txt", size = "sm") { done() }
                    }
                }
            }
        }
    }
}

/** .pr-rw-stage: turning rays, a breathing glow, the piece unlocking, the character beside it, sparks (G9) */
@Composable
private fun RwStage(k: RwK, bac: Boolean) {
    val clk = rememberClock(1300)
    val spin = loop(30000)
    val halo = loop(3000)
    val tw = loop(1800)
    Box(Modifier.size(260.dp, 200.dp), contentAlignment = Alignment.Center) {
        Rays(Modifier.requiredSize(240.dp, 240.dp).graphicsLayer { rotationZ = (spin?.value ?: 0f) * 360f }, mix(k.rw, .30f), 9f, 22f, .20f, .75f)
        val g = mix(k.rw, .32f)
        Box(Modifier.size(190.dp).graphicsLayer {
            halo?.value?.let { h ->
                val s = kf(h, floatArrayOf(0f, .5f, 1f), floatArrayOf(.9f, 1.08f, .9f), Mo.std); scaleX = s; scaleY = s
                alpha = kf(h, floatArrayOf(0f, .5f, 1f), floatArrayOf(.6f, 1f, .6f), Mo.std)
            }
        }.drawBehind { radialBox(0f, 0f, size.width, size.height, 0f to g, 1f to g.clear) })
        Box(Modifier.graphicsLayer {
            val t = ((clk.value - 100f) / 900f).coerceIn(0f, 1f)
            val s = kf(t, floatArrayOf(0f, .6f, 1f), floatArrayOf(.3f, 1.08f, 1f), Mo.spring2)
            rotationZ = kf(t, floatArrayOf(0f, .6f, 1f), floatArrayOf(-14f, 3f, 0f), Mo.spring2)
            scaleX = s; scaleY = s; alpha = kf(t, floatArrayOf(0f, .6f, 1f), floatArrayOf(0f, 1f, 1f), Mo.spring2).coerceIn(0f, 1f)
        }) { Ill(k.art, 156.dp) }
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-8).dp, y = 6.dp).fadeUp(clk, 450, Mo.d(480, 120).coerceAtLeast(1))) {
            if (bac) Cmp(k.mood, 64.dp, "bust") else Cmp(k.mood, 92.dp, "half")
        }
        if (!bac) Sparks(Modifier.matchParentSize(), listOf(floatArrayOf(12f, 14f, 12f, 0f), floatArrayOf(84f, 10f, 10f, .5f), floatArrayOf(92f, 58f, 12f, 1f), floatArrayOf(70f, 86f, 8f, .2f)), k.rw, tw)
    }
}

/* ═══════════ guardian report (SCR-PRG-11) ═══════════ */

@Composable
internal fun ReportScreen() {
    val c = L3.c
    val me = EM.me()
    val bac = EM.isBac
    val mins = D["week"]["minutes"][EM.st.stage].list.map { it.int }
    val wk = mins.sum()
    val mx = (mins.maxOrNull() ?: 0).let { if (it == 0) 1 else it }
    val live = EM.progress
    val good = if (live != null) liveGood(live) else if (bac) listOf(EM.t("أنهى امتحانًا تجريبيًا ثانيًا وتحسّن 13 علامة (141 من 200).", "Finished a second mock exam, up 13 marks (141/200)."), EM.t("درس 4 أيام من 5 مخطط لها.", "Studied 4 of 5 planned days."))
    else listOf(EM.t("أتقن مهارة «القاسم المشترك الأكبر».", "Mastered \"greatest common divisor\"."), EM.t("درس 5 أيام متتالية، 15 دقيقة في المتوسط.", "Studied 5 days in a row, 15 minutes on average."))
    val help = if (live != null) liveHelp(live) else if (bac) listOf(EM.t("إشارة المشتق: خطآن وهو متأكد. مراجعة قصيرة معه تكفي.", "Sign of the derivative: two mistakes while sure. A short review together helps."))
    else listOf(EM.t("جمع الكسور: يجمع البسطين والمقامين. اسألوه: لماذا نوحّد المقامات؟", "Adding fractions: adds tops and bottoms. Ask: why do we use a common denominator?"))
    Page(
        EM.t("تقرير ولي الأمر", "Guardian report"),
        foot = { Btn(EM.t("شارك التقرير", "Share the report"), block = true, size = "lg", icon = "upload") { share() } },
    ) {
        Tx(EM.t("ملخص هادئ للأسبوع يمكنك إرساله لأهلك كصورة. لا يتضمن أخطاءك بالتفصيل.", "A calm summary of the week to send to your family as an image. It does not list your mistakes in detail."), Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp), style = L3.t.bodyS, color = c.ink2)
        val sh = r(24.dp)
        Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(2, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(1.dp)) {
            val hdBg = if (c.dark) cssLinear(150f, 0f to mix(c.pri, .45f, hex("#071210")), 1f to mix(c.pri, .18f, hex("#050a09")))
            else cssLinear(150f, 0f to c.pri, 1f to mix(c.pri, .7f, Color.Black))
            Row(Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 23.dp, topEnd = 23.dp)).background(hdBg).padding(horizontal = 20.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .16f)).border(1.5.dp, Color.White.copy(alpha = .3f), CircleShape),
                    contentAlignment = Alignment.BottomCenter,
                ) { Cmp("welcome", 44.dp, "bust", force = true) }
                Column(Modifier.weight(1f)) {
                    Tx("${EM.t("تقرير الأسبوع", "Weekly report")} · ${T(me["name"])}", Modifier.inlineBox(), style = L3.t.label, color = Color.White)
                    Tx("${live?.let { "${EM.T(rangeName(it.weekStart, it.weekStart + 6))} ${Progress.civil(it.weekStart + 6).first}" } ?: EM.t("5 – 11 كانون الأول 2026", "5 – 11 Dec 2026")} · ${if (bac) EM.t("البكالوريا العلمي", "Baccalaureate") else EM.t("الصف التاسع", "Grade 9")}",
                        Modifier.padding(top = 2.dp), style = L3.t.micro.copy(lineHeight = 1.55.em), color = Color.White.copy(alpha = .85f))
                }
                Mark(30.dp, fill = Color.White.copy(alpha = .9f), dot = Color.Transparent)
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "$wk" to EM.t("دقيقة", "minutes"), (live?.let { l -> "${l.sessions.count { it.sid != null && it.kind != "left" && it.day >= l.weekStart }}" } ?: if (bac) "9" else "6") to EM.t("محطات", "stations"),
                        (if (bac) "${me["readiness"].int}%" else if (live != null) "${me["weekFirm"].int}" else "1") to (if (bac) EM.t("جاهزية تقديرية", "est. readiness") else if (live != null) EM.t("مهارات ثابتة", "skills firm") else EM.t("مهارة متقنة", "skill mastered")),
                    ).forEach { (v, l) ->
                        Column(Modifier.weight(1f).fillMaxHeight().clip(r(12.dp)).background(c.surface2).padding(horizontal = 4.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Tx(v, style = L3.t.h2.copy(lineHeight = 1.15.em, fontFeatureSettings = "tnum"), align = TextAlign.Center)
                            Tx(l, style = L3.t.micro.copy(fontWeight = FontWeight.W400), color = c.ink2, align = TextAlign.Center)
                        }
                    }
                }
                Column {
                    RepH3("chart", EM.t("دقائق كل يوم", "Minutes each day"), "ex")
                    MiniChart(mins, mx)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        D["week"]["days"].list.forEach { d -> Tx(T(d), Modifier.weight(1f), style = L3.t.micro.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em, letterSpacing = 0.em), color = c.ink3, align = TextAlign.Center, maxLines = 1, softWrap = false) }
                    }
                }
                Column {
                    RepH3("check", EM.t("ما يسير جيدًا", "Going well"), "ok", mb = 0.dp)
                    Bullets(good)
                }
                if (help.isNotEmpty()) Column {
                    RepH3("bulb", EM.t("ما يمكن دعمه", "Where to help"), "hl", mb = 0.dp)
                    Bullets(help)
                }
                if (bac) Column {
                    RepH3("calendar", EM.t("الامتحان", "Exam"), "ex")
                    if (live != null) Tx(EM.t("بعد ${me["examDays"].int} يومًا: ${EM.T(me["examDate"])}.", "In ${me["examDays"].int} days: ${EM.T(me["examDate"])}."), style = L3.t.bodyS)
                    else Tx(EM.t("بعد ${me["examDays"].int} يومًا. الخطة في المرحلة الأولى: إكمال المنهج.", "In ${me["examDays"].int} days. The plan is in phase one: covering the syllabus."), style = L3.t.bodyS)
                }
            }
            val dash = c.line2
            Row(
                Modifier.fillMaxWidth().drawBehind {
                    drawLine(dash, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
                }.padding(start = 20.dp, end = 20.dp, top = 13.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ic("shield", size = 16.dp, color = c.ink3)
                Tx(EM.t("أُنشئ على الجهاز. لا حسابات ولا رفع بيانات.", "Made on the device. No accounts, nothing uploaded."), style = L3.t.micro.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em, letterSpacing = 0.em), color = c.ink3)
            }
        }
    }
}

/** what went well this week, from the student's log */
private fun liveGood(pr: Progress): List<String> = buildList {
    val before = Progress(pr.sessions.filter { it.day < pr.weekStart }, pr.weekStart - 1)
    val firm = pr.schedule.map { it.lesson }.filter { pr.mastery(it) >= 3 && before.mastery(it) < 3 }
    firm.take(2).forEach { l -> lessonName(EM.st.stage, l).let { add(EM.t("صارت مهارة «${it["ar"].str}» ثابتة.", "\"${it["en"].str}\" is now proficient.")) } }
    if (pr.weekDays > 0) {
        val avg = pr.week.sum() / pr.weekDays
        add(EM.t("أيام الدراسة هذا الأسبوع: ${pr.weekDays}، ونحو $avg دقيقة في اليوم.", "Study days this week: ${pr.weekDays}, about $avg minutes a day."))
    }
    if (pr.fixedWeek > 0) add(EM.t("أخطاء أُصلحت هذا الأسبوع: ${pr.fixedWeek}.", "Mistakes fixed this week: ${pr.fixedWeek}."))
    if (isEmpty()) add(EM.t("لا نشاط مسجّل هذا الأسبوع بعد.", "No activity recorded this week yet."))
}

/** where to help: the lessons with the most open mistakes. It names the lesson, not the mistakes */
private fun liveHelp(pr: Progress): List<String> = pr.open.filter { it.lesson != null }.groupBy { it.lesson }.entries.sortedByDescending { it.value.size }.take(2).map { (l, m) ->
    lessonName(EM.st.stage, l).let { EM.t("«${it["ar"].str}»: أسئلة تنتظر الإصلاح (${m.size}). مراجعة قصيرة معًا تكفي.", "\"${it["en"].str}\": questions still to fix (${m.size}). A short review together is enough.") }
}

/** .pr-rep h3: a small toned icon chip and the heading */
@Composable
private fun RepH3(icon: String, s: String, tone: String, mb: androidx.compose.ui.unit.Dp = 6.dp) {
    val c = L3.c
    val (bg, fg) = when (tone) { "hl" -> c.hintCont to c.hint; "ex" -> c.priSoft to c.pri; else -> c.okCont to c.ok }
    Row(Modifier.padding(bottom = mb), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        // .ico 18 × 18 with padding 3 (border-box): a 12 px glyph on the chip
        Box(Modifier.size(18.dp).clip(r(6.dp)).background(bg), contentAlignment = Alignment.Center) { Ic(icon, size = 12.dp, color = fg) }
        Tx(s, style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = c.ink2)
    }
}

/**
 * a <ul> as the browser draws it: padding-inline-start 40, margins 1em of the ul's own font (16 px, so 16 above, where the
 * h3's 6 collapses into it, and 16 below); li margin-inline-start 18; discs in ink-3 on the first 22.4 line
 */
@Composable
private fun Bullets(items: List<String>) {
    val c = L3.c
    Column(Modifier.padding(top = 16.dp, bottom = 16.dp)) {
        items.forEach { s ->
            Row(Modifier.fillMaxWidth()) {
                Box(Modifier.padding(start = 41.dp, end = 3.dp).size(14.dp, 22.4.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(c.ink3))
                }
                Tx(s, Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.6.em))
            }
        }
    }
}

/** .pr-mini: seven small bars, growing one after another */
@Composable
private fun MiniChart(mins: List<Int>, mx: Int) {
    val c = L3.c
    val clk = rememberClock(1100)
    val col = mix(c.pri, .7f, c.surface)
    Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        mins.forEachIndexed { k, v ->
            val h = kotlin.math.round(v.toFloat() / mx * 100f) / 100f
            Canvas(Modifier.weight(1f).height(maxOf(3f, 64f * h).dp)) {
                val e = ease(clk.value, k * 50, 700, Mo.dec)
                val hh = size.height * e
                if (hh <= 0f) return@Canvas
                val t = size.height - hh
                val r5 = 5.dp.toPx(); val r2 = 2.dp.toPx()
                // scaleY from the bottom: the corners scale with it
                val sy = e
                val p = Path().apply {
                    addRoundRect(RoundRect(0f, t, size.width, size.height, CornerRadius(r5, r5 * sy), CornerRadius(r5, r5 * sy), CornerRadius(r2, r2 * sy), CornerRadius(r2, r2 * sy)))
                }
                drawPath(p, if (v == 0) c.surface3 else col)
            }
        }
    }
}

/** the share sheet: four targets, each closes it with a toast */
private fun share() {
    EM.sheet {
        val c = L3.c
        Column(Modifier.fillMaxWidth()) {
            Tx(EM.t("مشاركة التقرير", "Share the report"), style = L3.t.h2)
            Tx(EM.t("صورة PNG تُنشأ على جهازك وتُرسل عبر التطبيق الذي تختاره.", "A PNG made on your device and sent through the app you choose."), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("download" to EM.t("حفظ في الصور", "Save to photos"), "link" to EM.t("تطبيق مراسلة", "Messaging app"), "file" to EM.t("ملف PDF", "PDF file"), "copy" to EM.t("نسخ النص", "Copy text")).forEach { (i, s) ->
                    Column(
                        Modifier.weight(1f).heightIn(min = 72.dp).press { EM.closeTop(); EM.toast(EM.t("التقرير جاهز للمشاركة", "Report ready to share"), "check") },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                    ) {
                        val (bg, fg) = toneColors("", c)
                        Box(Modifier.size(44.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) { Ic(i, size = 24.dp, color = fg) }
                        Tx(s, style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = c.ink2, align = TextAlign.Center)
                    }
                }
            }
            Btn(EM.t("إلغاء", "Cancel"), Modifier.padding(top = 16.dp), kind = "txt", block = true) { EM.closeTop() }
        }
    }
}
