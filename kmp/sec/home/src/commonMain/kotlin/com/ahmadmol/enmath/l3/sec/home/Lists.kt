package com.ahmadmol.enmath.l3.sec.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.r

/* ════════ Path as list (also the journey at large text) ════════ */

@Composable
internal fun PathList(stage: String) {
    val c = L3.c
    D["path"][stage]["sections"].list.forEachIndexed { si, sec ->
        val sts = sec["stations"].list.map { Stn(it, sec, si) }
        val done = sts.count { isDone(it) }
        SecH(EM.T(sec)) { Tx(ltr("${n(done)}/${n(sts.size)}"), Modifier.alignByBaseline(), style = L3.t.micro, color = c.ink3) }
        BList {
            sts.forEach { s ->
                val cur = s.state == "CURRENT"
                Li(
                    s.title,
                    sub = "${kindName(s.kind)} · ${stateName(s.state)}${if (s.score != null) " · ${n(s.score!!)}" else ""}",
                    lead = { HTile(s.state, s.kind, size = if (cur) 48.dp else 44.dp, halo = false) },
                    onClick = {
                        if (cur) { val tg = stationTarget(s); EM.go(tg.first, tg.second) } else EM.open("station", p("id" to s.id))
                    },
                )
            }
        }
    }
}

@Composable
internal fun PathListScreen() {
    val c = L3.c
    val stage = EM.st.stage
    val u = pathUnit(stage)
    Page(EM.t("المسار كقائمة", "Path as a list")) {
        Box(Modifier.padding(horizontal = 20.dp)) {
            Card(Modifier.fillMaxWidth(), pad = CardPad) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) { Ill(unitArt(stage, u.bookId, u.n), 60.dp) }
                    Column(Modifier.weight(1f)) {
                        Ovl("${EM.t("الوحدة", "Unit")} ${n(u.n)}", line = STRUT)
                        Tx(u.name, style = L3.t.label)
                        Tx(
                            EM.t("المحطات نفسها بالترتيب نفسه، في قائمة أسهل للقراءة بالخط الكبير وقارئ الشاشة.", "The same stations in the same order, as a list that reads better at large text and with a screen reader."),
                            Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2,
                        )
                    }
                }
            }
        }
        PathList(stage)
    }
}

/* ════════ Daily tasks / quests ════════ */

private val QUEST_ILL = mapOf("check" to "target", "wrench" to "magnifier", "refresh" to "hourglass", "focus" to "timer")

@Composable
internal fun TasksScreen(cx: Ctx) {
    val c = L3.c
    val bac = cx.bac
    class Q(val title: String, val done: Int, val of: Int, val icon: String, val idle: Boolean)
    val qs = D["quests"][cx.stage].list.map { Q(EM.T(it), if (cx.state == "success") it["of"].int else it["done"].int, it["of"].int, it["icon"].str, it["idle"].bool) }
    val all = qs.all { it.done >= it.of }
    val nd = qs.count { it.done >= it.of }
    Page(
        EM.t("مهام اليوم", "Today's quests"),
        acts = { IBtn("info", label = EM.t("عن المهام", "About quests")) { EM.open("readiness-info", p("topic" to "quests")) } },
    ) {
        if (all) {
            // .celebrate
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.artHero(c.pri), contentAlignment = Alignment.Center) {
                    Cmp("celebrate", 112.dp, "half", force = true)
                    Box(Modifier.align(Alignment.BottomEnd).offset(x = 36.dp, y = (-4).dp)) { Ill("gems", 64.dp) }
                }
                Tx(EM.t("أنجزت مهام اليوم", "Today's quests done"), style = L3.t.h1, align = TextAlign.Center)
                val got = EM.progress?.let { pr -> pr.sessions.lastOrNull { it.kind == "quests" && it.day == pr.today }?.gems ?: 0 } ?: 15
                Tx(if (got > 0) EM.t("+$got جوهرة. عُد غدًا لمهام جديدة.", "+$got gems. New quests tomorrow.") else EM.t("بلغت الحد اليومي للجواهر. عُد غدًا لمهام جديدة.", "You reached today's gem cap. New quests tomorrow."), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
            }
        } else {
            Box(Modifier.padding(horizontal = 20.dp)) {
                Card(Modifier.fillMaxWidth(), kind = "tint") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ring(nd / 3f, 56.dp, 6.dp, "acc") { Tx(ltr("$nd/3"), style = L3.t.num(16f, 700, 1.2f)) }
                        Column(Modifier.weight(1f)) {
                            Tx(EM.t("أكمل المهام الثلاث", "Finish all three"), style = L3.t.label)
                            Tx(EM.t("مكافأة اليوم +15 جوهرة. الحد اليومي 40 جوهرة.", "Today's reward +15 gems. Daily cap 40."), style = L3.t.bodyS, color = c.ink2)
                        }
                        Box(Modifier.size(64.dp).padding(vertical = 0.dp), contentAlignment = Alignment.Center) { Ill("gift", 64.dp) }
                    }
                }
            }
        }
        Sec(EM.t("اليوم", "Today"))
        BList {
            qs.forEach { q ->
                val ok = q.done >= q.of
                Li(
                    q.title,
                    sub = if (q.idle) (if (q.icon == "wrench") EM.t("لا أخطاء تنتظر الإصلاح", "No mistakes to fix") else EM.t("لا شيء مستحق اليوم", "Nothing due today")) else ltr("`${q.done}/${q.of}`"),
                    lead = { Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ill(QUEST_ILL[q.icon] ?: "target", 40.dp) } },
                    end = {
                        if (ok) Ic("check", size = 24.dp, color = c.ok)
                        else Btn(EM.t("ابدأ", "Go"), kind = "ton", size = "sm") {
                            EM.go(when (q.icon) { "wrench" -> "mistakes"; "refresh" -> "smart-review"; "focus" -> "focus"; else -> "lesson" }, p("sid" to if (EM.progress != null) null else if (bac) "b5" else "g7"))
                        }
                    },
                    chev = false,
                )
            }
        }
        Sec(EM.t("مهمة الأسبوع", "Weekly quest"))
        // skills that became proficient this week
        val firm = EM.me()["weekFirm"].takeUnless { it.isNull }?.int?.coerceAtMost(2) ?: 1
        Box(Modifier.padding(horizontal = 20.dp)) {
            Card(Modifier.fillMaxWidth(), pad = CardPad) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ill("trophy", 46.dp) }
                    Column(Modifier.weight(1f)) {
                        Tx(if (bac) EM.t("أنهِ امتحانًا تجريبيًا", "Finish a mock exam") else EM.t("أتقن مهارتين جديدتين", "Master two new skills"), style = L3.t.label)
                        Bar(if (bac) 0f else firm / 2f, Modifier.padding(top = 8.dp), cls = "gold")
                    }
                    Tx(ltr(if (bac) "0/1" else "$firm/2"), style = L3.t.num(13f, 500, 1.3f))
                }
            }
        }
    }
}

/* ════════ Skill mosaic (HOME-06): clay octagon nodes, one terrace per unit ════════ */

/** the legend swatch of a mastery level (SW) */
@Composable
private fun Swatch(l: Int) {
    val c = L3.c
    val sh = r(4.dp)
    val m = Modifier.size(13.dp)
    if (l == 0) Box(m.clip(sh).background(c.surface2).drawBehind {
        val w = 1.5.dp.toPx()
        drawRoundRect(c.line2, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(4.dp.toPx() - w / 2), style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * w, 2 * w))))
    })
    else Box(m.clip(sh).background(levelColor(l)).innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .12f))))
}

@Composable
private fun levelColor(l: Int): Color {
    val c = L3.c
    return when (l) { 0 -> c.surface2; 1 -> mix(c.pri, .2f, c.surface); 2 -> mix(c.pri, .48f, c.surface); 3 -> c.pri; else -> c.gold }
}

/** EM.mosaicHTML: one card per unit, eight octagons a row, then the legend */
@Composable
fun Mosaic(stage: String) {
    val c = L3.c
    val units = D["skills"][stage].list
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        units.forEachIndexed { ui, u ->
            val lv = u["s"].list.map { it.int }
            val weak = u["weak"].list.map { it.int }
            val strong = lv.count { it >= 3 }
            val sh = r(16.dp)
            Column(Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(13.dp)) {
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SK_ART[stage]?.getOrNull(ui)?.let { a ->
                        Box(Modifier.size(40.dp).clip(r(12.dp)).background(c.surface2), contentAlignment = Alignment.Center) { Ill(a, 34.dp) }
                    }
                    Column(Modifier.weight(1f)) {
                        Tx(EM.T(u["u"]), style = ts(13f, 600, 1.3f))
                        if (u["w"].int != 0) Tx("${EM.t("وزن", "weight")} ${n(u["w"].int)}", style = ts(12f, 500, 1.55f), color = c.ink3)
                    }
                    Box(Modifier.clip(com.ahmadmol.enmath.l3.ui.Pill).background(c.surface2).padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Tx(ltr("$strong/${lv.size}"), style = ts(12f, 600, 1.3f, L3.f.latin), color = c.ink2)
                    }
                }
                lv.chunked(8).forEachIndexed { row, chunk ->
                    Row(Modifier.fillMaxWidth().padding(top = if (row > 0) 6.dp else 0.dp, bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        chunk.forEachIndexed { j, l ->
                            val k = row * 8 + j
                            SkTile(l, Modifier.weight(1f).aspectRatio(1f), weak = k in weak) { EM.open("skill", p("u" to ui, "k" to k)) }
                        }
                        repeat(8 - chunk.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        // .legend
        FlowRow(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (0..4).forEach { l ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Swatch(l)
                    Tx(EM.T(EM.MASTERY[l]), style = ts(12f, 400, 1.55f), color = c.ink2)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(13.dp).clip(CircleShape).background(c.bad))
                Tx(EM.t("ضعف", "Weak"), style = ts(12f, 400, 1.55f), color = c.ink2)
            }
        }
    }
}

@Composable
internal fun SkillMapScreen(cx: Ctx) {
    val c = L3.c
    if (cx.state == "empty") {
        Page(EM.t("خريطة المهارات", "Skill map")) {
            EmptyState(
                EM.t("خريطتك تبدأ مع أول محطة", "Your map starts with your first station"),
                EM.t("كل مهارة بلاطة. البلاطة تمتلئ كلما ثبتت المهارة، وتصبح ذهبية عند الإتقان.", "Every skill is a tile. It fills as the skill settles and turns gold when mastered."),
                mood = "wave", art = { Box(Modifier.artHero(c.pri), contentAlignment = Alignment.Center) { Ill("skillmap", 120.dp) } },
                btn = EM.t("ابدأ أول محطة", "Start your first station"), onBtn = { EM.go("lesson") },
            )
        }
        return
    }
    val bac = cx.bac
    Page(
        EM.t("خريطة المهارات", "Skill map"), large = true,
        sub = if (bac) EM.t("كل بلاطة مهارة. الوزن تقديري حتى يُعتمد توزيع العلامات (D-011).", "Every tile is a skill. Weights are estimates until the mark split is confirmed (D-011).")
        else EM.t("كل بلاطة مهارة من منهجك، تمتلئ كلما ثبتت.", "Every tile is a skill from your syllabus; it fills as it settles."),
    ) {
        if (bac) Box(Modifier.padding(horizontal = 20.dp)) { PrioCard() }
        else {
            val sk = EM.me()["skills"]
            val lv = listOf("mastered" to 4, "proficient" to 3, "familiar" to 2, "started" to 1, "none" to 0)
            val tot = lv.sumOf { sk[it.first].int }.coerceAtLeast(1)
            Box(Modifier.padding(horizontal = 20.dp)) {
                Card(Modifier.fillMaxWidth(), pad = CardPad) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ill("skillmap", 64.dp)
                        Column(Modifier.weight(1f)) {
                            Tx("${n(tot)} ${EM.t("مهارة في هذه الوحدات", "skills in these units")}", style = L3.t.h2)
                            Row(
                                Modifier.fillMaxWidth().padding(top = 8.dp).height(10.dp).clip(r(5.dp)).background(c.surface3)
                                    .innerShadow(r(5.dp), Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = Color.Black.copy(alpha = .08f))),
                            ) {
                                lv.filter { sk[it.first].int > 0 }.forEach { (k, l) ->
                                    Box(Modifier.weight(sk[k].int.toFloat()).height(10.dp).background(levelColor(l)))
                                }
                            }
                        }
                    }
                    val cols = if (fsLarge) 2 else 4
                    listOf("mastered", "proficient", "familiar", "started").chunked(cols).forEachIndexed { ri, ch ->
                        Row(Modifier.fillMaxWidth().padding(top = if (ri == 0) 16.dp else 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ch.forEach { k ->
                                val i = listOf("mastered", "proficient", "familiar", "started").indexOf(k)
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    SkTile(4 - i, Modifier.width(30.dp).aspectRatio(1f))
                                    Tx(n(sk[k].int), Modifier.lineBox(L3.t.sz(22f)), style = ts(20f, 600, 1.1f, L3.f.display, tnum = true), align = TextAlign.Center)
                                    Tx(EM.T(EM.MASTERY[4 - i]), style = ts(12f, 500, 1.55f), color = c.ink2, align = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }
        Mosaic(EM.st.stage)
    }
}
