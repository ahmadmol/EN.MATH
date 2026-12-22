package com.ahmadmol.enmath.l3.sec.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.Sp
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ex.Drafts
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.r

/*
 * The Grade 9 draft question bank (ex/Drafts), for testers and teachers. Test builds only (EM.drafts):
 * the questions are not reviewed by a teacher and their rights are not settled, so students never see them.
 */

private fun kindName(k: String) = when (k) {
    "single_choice" -> EM.t("اختيار من متعدد", "Multiple choice")
    "true_false" -> EM.t("صح أم خطأ", "True or false")
    "short_input" -> EM.t("إدخال", "Input")
    "fill_blank" -> EM.t("أكمل الفراغ", "Fill the blank")
    "error_correction" -> EM.t("صحّح الخطأ", "Correct the mistake")
    else -> EM.t("مسألة", "Problem")
}

/** the unit screen's draft section: one row per draft lesson of the unit */
@Composable
internal fun DraftSection(book: String, unit: Int) {
    if (!EM.drafts || EM.isBac) return
    val dl = Drafts.lessons(book, unit)
    if (dl.isEmpty()) return
    Sec(EM.t("أسئلة مسودة · للمراجعة", "Draft questions · for review"))
    BList {
        dl.forEach { l ->
            val qs = Drafts.questions(l["id"].str)
            Li(
                l["name"].str,
                sub = EM.t("${qs.size} أسئلة · ${qs.count { it.has("item") }} تُصحَّح آليًا", "${qs.size} questions · ${qs.count { it.has("item") }} auto-graded"),
                lead = { La("quiz") },
            ) { EM.go("draft-lesson", p("id" to l["id"].str)) }
        }
    }
}

@Composable
private fun Tag(text: String, bg: Color, fg: Color) =
    Tx(text, Modifier.clip(r(8.dp)).background(bg).padding(horizontal = 8.dp, vertical = 2.dp), style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = fg)

@Composable
private fun QCard(q: J) {
    val c = L3.c
    Column(Modifier.fillMaxWidth().clay(16.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Tag("${q["n"].str} · ${kindName(q["inter"].str)}", c.surface2, c.ink2)
            when {
                q.has("item") -> Tag(EM.t("يُصحَّح آليًا", "Auto-graded"), c.okCont, c.onOkCont)
                q["grade"].str == "malformed" -> Tag(EM.t("خيارات معطوبة", "Broken options"), c.badCont, c.onBadCont)
                else -> Tag(EM.t("يحتاج معلّمًا", "Needs a teacher"), c.hintCont, c.onHintCont)
            }
            if (q["diagram"].bool) Tag(EM.t("ينقصه رسم", "Needs a figure"), c.hintCont, c.onHintCont)
        }
        Tx(q["prompt"].str, style = L3.t.base)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Ic("check", Modifier.padding(top = 2.dp), size = 18.dp, color = c.ok)
            Tx(q["answer"].str, Modifier.weight(1f), style = L3.t.base.copy(fontWeight = FontWeight.W600))
        }
        Tx(q["expl"].str, style = L3.t.bodyS, color = c.ink2)
    }
}

@Composable
internal fun DraftLessonScreen(pp: P) {
    val id = pp["id"]?.toString() ?: Drafts.root["lessons"][0]["id"].str
    val l = Drafts.lesson(id)
    val qs = Drafts.questions(id)
    val keys = Drafts.playable(id)
    Page(
        l["name"].str, footSep = true,
        foot = if (keys.isEmpty()) null else ({
            Btn(EM.t("تدرّب على ما يُصحَّح آليًا (${keys.size})", "Practise the auto-graded ones (${keys.size})"), block = true, size = "lg", icon = "play") {
                EM.go("draft-practice", p("id" to id))
            }
        }),
    ) {
        Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Banner("info", cls = "hint") {
                Tx(EM.t(
                    "**مسودة.** لم يراجعها معلّم بعد، وحقوقها غير محسومة. تظهر في نسخ التجربة فقط، لا للطلاب.",
                    "**Draft.** Not reviewed by a teacher yet, rights not settled. Test builds only, never for students.",
                ))
            }
            Tx(l["goal"].str, style = L3.t.bodyS, color = L3.c.ink2)
            qs.forEach { QCard(it) }
        }
    }
}
