package com.ahmadmol.enmath.l3.sec.plan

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Switch
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r

/** the goal being edited: kept until it is saved (the prototype's module-level `draft`) */
internal class Draft(val stage: String, time: String, min: Int, days: List<Int>, remind: Boolean) {
    var time by mutableStateOf(time)
    var min by mutableIntStateOf(min)
    val days = mutableStateListOf<Int>().also { it.addAll(days) }
    var remind by mutableStateOf(remind)
}

private var draft: Draft? = null

/** SCR-PLN-03: minutes a day, study days, reminder (and the exam date for BAC) */
@Composable
internal fun GoalEdit() {
    val c = L3.c
    val stage = EM.st.stage
    val d = remember(stage) {
        draft?.takeIf { it.stage == stage } ?: goal().let { g -> Draft(stage, EM.st.reminder.ifEmpty { "17:30" }, g.min, g.days, g.remind) }.also { draft = it }
    }
    // the goal chosen in onboarding may be another number: it is offered too
    val opts = (if (EM.isBac) listOf(30, 45, 60, 90) else listOf(10, 15, 20, 30)).let { l -> if (EM.progress == null || goal().min in l) l else (l + goal().min).sorted() }
    val days = d.days.count { it != 0 }
    Page(EM.t("هدف الدراسة", "Study goal"), foot = { Btn(EM.t("احفظ", "Save"), block = true, size = "lg") { save(d) } }) {
        val sh = r(24.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
                .drawBehind { drawRect(cssLinear(150f, size, 0f to c.priSoft, .75f to c.surface)) }
                .border(1.dp, c.line, sh).padding(horizontal = 21.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtHero { Ill("target", 84.dp) }
            Column(Modifier.weight(1f)) {
                OverlineIn(EM.t("هدفك", "Your goal"))
                Tx("`${d.min}` ${EM.t("د", "min")} × `$days` ${EM.t("أيام", "days")}", style = ts(24f, 600, 1.2f, L3.f.display))
                Tx(EM.t("نحو ${days * d.min} دقيقة في الأسبوع", "About ${days * d.min} minutes a week"), style = L3.t.micro, color = c.ink2)
            }
        }
        Sec(EM.t("دقائق في اليوم", "Minutes a day"))
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                opts.forEach { m ->
                    val on = d.min == m
                    val bs = r(16.dp)
                    Column(
                        Modifier.weight(1f).press(scale = .95f) { d.min = m }.heightIn(min = 76.dp).clip(bs)
                            .background(if (on) c.priSoft else c.surface).border(if (on) 2.5.dp else 1.5.dp, if (on) c.pri else c.line2, bs)
                            .padding(horizontal = 5.5.dp, vertical = 7.5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    ) {
                        Tx("$m", Modifier.lineBox(21.6f), style = ts(21.6f, 600, 1f, L3.f.display, tnum = true))
                        Tx(EM.t("دقيقة", "min"), style = L3.t.micro, color = c.ink2)
                        Box(Modifier.fillMaxWidth(.7f).height(4.dp).clip(r(2.dp)).background(c.surface3)) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(m.toFloat() / opts.last()).clip(r(2.dp)).background(c.pri))
                        }
                    }
                }
            }
            Tx(
                if (EM.isBac) EM.t("45 دقيقة يوميًا تكفي لإكمال المنهج قبل آذار حسب خطتك الحالية.", "45 minutes a day finishes the syllabus before March on your current plan.")
                else EM.t("15 دقيقة تكفي لمحطة ومراجعة قصيرة.", "15 minutes fits a station and a short review."),
                Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink2,
            )
        }
        Sec(EM.t("أيام الدراسة", "Study days"))
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                D["week"]["days"].list.forEachIndexed { i, day ->
                    val on = d.days[i] != 0
                    val bs = r(14.dp)
                    Column(
                        Modifier.weight(1f).press(scale = .94f) {
                            d.days[i] = if (d.days[i] != 0) 0 else 1
                            if (d.days.none { it != 0 }) d.days[i] = 1
                        }.heightIn(min = 52.dp).clip(bs)
                            .background(if (on) c.pri else Color.Transparent)
                            .then(if (on) Modifier.innerShadow(bs, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .14f))) else Modifier)
                            .border(1.5.dp, if (on) c.pri else c.line2, bs).padding(vertical = 5.5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    ) {
                        val ink = if (on) c.onPri else c.ink2
                        Ic("check", Modifier.graphicsLayer { alpha = if (on) 1f else 0f }, size = 14.dp, color = ink)
                        Tx(EM.T(day), style = ts(12f, 600, 1.3f), color = ink, maxLines = 1, softWrap = false)
                    }
                }
            }
            Tx(EM.t("$days أيام · نحو ${days * d.min} دقيقة في الأسبوع", "$days days · about ${days * d.min} minutes a week"), Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink2)
        }
        Sec(EM.t("التذكير", "Reminder"))
        LiList {
            Li(
                EM.t("ذكّرني بالدراسة", "Remind me to study"), sub = EM.t("إشعار واحد في أيام الدراسة فقط", "One notification, study days only"), icon = "bell", chev = false,
                end = { Switch(d.remind, label = EM.t("التذكير", "Reminder")) { d.remind = !d.remind } },
            )
        }
        if (d.remind) Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)) {
            Card(Modifier.fillMaxWidth(), pad = PaddingValues(vertical = 12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    IBtn("minus", cls = "filled", label = EM.t("أبكر", "Earlier")) { d.time = shift(d.time, -30) }
                    Tx(d.time, Modifier.widthIn(min = 120.dp).lineBox(36f), style = ts(36f, 600, 1f, L3.f.display, tnum = true, dir = TextDirection.Ltr), align = TextAlign.Center)
                    IBtn("plus", cls = "filled", label = EM.t("أبعد", "Later")) { d.time = shift(d.time, 30) }
                }
            }
        }
        if (EM.isBac) {
            Sec(EM.t("الامتحان", "Exam"))
            LiList { Li(EM.t("تاريخ الامتحان", "Exam date"), sub = EM.T(EM.me()["examDate"]), icon = "calendar") { EM.go("edit-exam-date") } }
        }
        Tx(EM.t("يمكنك تغيير هذا متى شئت. لا يُرسل شيء خارج جهازك.", "Change this any time. Nothing leaves your device."), Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), style = L3.t.micro, color = c.ink3)
    }
}

private fun shift(time: String, d: Int): String {
    val (h, m) = time.split(':').map { it.toIntOrNull() ?: 0 }
    // a student's reminder stays within the day: no notification at night
    val v = if (EM.progress != null) (h * 60 + m + d).coerceIn(com.ahmadmol.enmath.l3.core.REMIND_FROM, com.ahmadmol.enmath.l3.core.REMIND_TO) else ((h * 60 + m + d) % 1440 + 1440) % 1440
    return "${(v / 60).toString().padStart(2, '0')}:${(v % 60).toString().padStart(2, '0')}"
}

private fun save(d: Draft) {
    val turnedOn = EM.progress != null && d.remind && !EM.reminding
    planGoal[EM.st.stage] = GoalV(d.min, d.days.toList(), d.remind)
    if (EM.progress != null) { EM.st.goal[EM.st.stage] = d.min; EM.studyDays = d.days.map { it != 0 }; EM.st.remind = d.remind }
    EM.st.reminder = d.time
    draft = null
    EM.back()
    EM.toast(EM.t("حُفظ الهدف. ستتكيف الخطة من الغد.", "Goal saved. The plan adapts from tomorrow."), icon = "check")
    if (turnedOn && EM.device?.canNotify == false) EM.go("sys-notify")
}
