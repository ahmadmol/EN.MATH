package com.ahmadmol.enmath.l3.sec.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.KIND_IC
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Stat
import com.ahmadmol.enmath.l3.ui.Stat3
import com.ahmadmol.enmath.l3.ui.Stars
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.roundToInt

/** .art-hero::before: the soft pri glow under hero art (inset 12% 8% 4%) */
internal fun Modifier.artHero(pri: Color): Modifier = drawBehind {
    val l = size.width * .08f; val t = size.height * .12f; val rr = size.width * .92f; val b = size.height * .96f
    ellipseGlow(Offset((l + rr) / 2, (t + b) / 2), (rr - l) / 2, (b - t) / 2, 0f to mix(pri, .18f), 1f to Color.Transparent)
}

/* ════════ Station sheet (every state) ════════ */

@Composable
internal fun StationSheet(p: P, c: Ctx) {
    val cl = L3.c
    val bac = c.bac
    val id = p.str("id").ifEmpty { if (c.state == "locked") (if (bac) "b8" else "g9") else if (bac) "b5" else "g7" }
    val s = findStation(id) ?: curStation()
    val K = kindName(s.kind)
    val tg = stationTarget(s)
    val locked = s.state == "LOCKED"
    Column(Modifier.fillMaxWidth()) {
        // .st-head
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(88.dp).artHero(cl.pri), contentAlignment = Alignment.Center) {
                Ill(KIND_ILL[s.kind] ?: "book", 84.dp, if (locked) Modifier.gray(.85f, .6f) else Modifier)
                HTile(s.state, s.kind, Modifier.align(Alignment.BottomStart).offset(x = (-4).dp, y = 4.dp), size = 38.dp, glyph = 18.dp, halo = false)
            }
            Column(Modifier.weight(1f)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tag(K, "pri", KIND_IC[s.kind])
                    Tag(stateName(s.state), when (s.state) { "LOCKED" -> ""; "MASTERED" -> "gold"; "REVIEW_DUE" -> "acc"; else -> "line" })
                }
                Tx(s.title, Modifier.padding(top = 8.dp), style = L3.t.h2)
                s.stars?.let { Stars(it, 24.dp, Modifier.padding(vertical = 4.dp)) }
                Tx("${EM.t("بحث", "Lesson")}: ${EM.T(s.sec)}", style = L3.t.bodyS, color = cl.ink2)
            }
        }
        // .hm-st-pos
        val sts = s.sec["stations"].list
        val k = sts.indexOfFirst { it["id"].str == s.id }
        if (k >= 0) {
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp).clip(r(14.dp)).background(mix(zoneColor(EM.st.stage, s.si), .06f, cl.surface2)).padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    sts.forEachIndexed { j, x ->
                        val st = x["state"].str
                        PosDiamond(if (j == k) 13.dp else 10.dp, when (st) { "MASTERED" -> cl.gold; "COMPLETED" -> cl.pri; else -> null }, j == k)
                    }
                }
                Tx(
                    "${EM.t("المحطة", "Station")} ${n(k + 1)} ${EM.t("من", "of")} ${n(sts.size)} · ${EM.t("بحث", "Lesson")} ${n(s.si + 1)}",
                    style = L3.t.micro.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.W600), color = cl.ink2,
                )
            }
        }
        // bodies
        @Composable fun meta() {
            FlowRow(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val st = ts(13f, 600, 1.3f)
                if (s.min > 0) ArtPill(34.dp, cl.surface2, 8.dp, 12.dp, 5.dp, listOf(n(s.min), EM.t("دقائق", "min")), st, cl.ink) { Ic("clock", size = 18.dp, color = cl.ink2) }
                val (xp, gem) = if (EM.progress != null) com.ahmadmol.enmath.l3.core.stationReward(s.kind) else (if (s.kind == "UNIT_TEST") 40 else 10) to (if (s.kind == "PRACTICE") 5 else 10)
                if (xp != null) ArtPill(34.dp, cl.surface2, 8.dp, 12.dp, 5.dp, listOf(sgn(xp, " XP")), st, cl.ink) { Ill("star", 22.dp) }
                if (gem != null) ArtPill(34.dp, cl.surface2, 8.dp, 12.dp, 5.dp, listOf(sgn(gem)), st, cl.ink) { Ill("gem", 22.dp) }
            }
        }
        val canTest = s.kind in listOf("LEARN", "PRACTICE", "CHALLENGE", "QUIZ")
        s.again?.let { Banner("target", it, Modifier.padding(top = 16.dp), cls = "acc") }
        when (s.state) {
            "LOCKED" -> {
                Banner("lock", EM.T(s.why).ifEmpty { EM.t("تُفتح عندما تكمل المحطة التي قبلها.", "Opens when you finish the station before it.") }, Modifier.padding(top = 16.dp))
                if (canTest) Card(Modifier.fillMaxWidth().padding(top = 12.dp), pad = CardPad) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ill("rocket", 44.dp) }
                        Column(Modifier.weight(1f)) {
                            Tx(EM.t("تعرف هذا مسبقًا؟", "Already know this?"), style = L3.t.label)
                            Tx(EM.t("اختبار تخطٍّ: 10 أسئلة أصعب، تحتاج 90% لتتخطى. محاولة واحدة كل 24 ساعة.", "Test-out: 10 harder questions, 90% to skip. One attempt every 24 hours."), style = L3.t.bodyS, color = cl.ink2)
                        }
                    }
                }
            }
            "MASTERED" -> {
                HBanner({ Ill("crown", 36.dp) }, cl.goldCont, cl.ink, Modifier.padding(top = 16.dp), center = true,
                    text = EM.t("أتقنت هذه المهارة. ستظهر لك مراجعة قصيرة بعد 14 يومًا لتبقى ثابتة.", "You mastered this skill. A short review appears in 14 days to keep it."))
                meta()
            }
            "COMPLETED" -> Stat3(
                listOf(
                    Stat(s.score ?: s.j["right"].strOrNull ?: "7/8", EM.t("صحيحة", "correct"), "check", "cok"),
                    Stat(s.j["first"].strOrNull ?: "5", EM.t("من أول مرة", "first try"), "bolt", "cacc"),
                    Stat(s.j["wrong"].strOrNull ?: "1", EM.t("للمراجعة", "to review"), "refresh", "cp"),
                ),
                Modifier.padding(top = 16.dp),
            )
            "REVIEW_DUE" -> {
                Banner("refresh", EM.t("مرّت 7 أيام على آخر تدريب. مراجعة من 4 دقائق تثبّت المهارة قبل أن تنساها.", "7 days since you practised. A 4-minute review locks it in before it fades."), Modifier.padding(top = 16.dp), cls = "acc")
                meta()
            }
            else -> {
                val cnt = if (s.count != 0) s.count else 5
                val desc = when (s.kind) {
                    "QUIZ" -> EM.t("8 أسئلة بلا تلميحات. يمكنك التنقل بينها ووضع علامة «للمراجعة».", "8 questions without hints. Move between them and flag any for review.")
                    "UNIT_TEST" -> EM.t("15 سؤالًا. 80% أو أكثر تجعل الوحدة متقنة.", "15 questions. 80% or more masters the unit.").let { if (EM.progress == null) it else EM.t("12 سؤالًا. تحتاج 70% لتكمل المسار، و80% أو أكثر تجعل الوحدة متقنة.", "12 questions. 70% to go on; 80% or more masters the unit.") }
                    "GAME" -> EM.t("لعبة تُلعب بالرياضيات نفسها: كل حركة عملية.", "A game played with the maths itself: every move is an operation.")
                    "FIX" -> EM.t("$cnt أخطاء من دفترك تعود بصيغ جديدة. يُصلح الخطأ عندما تحل صيغة جديدة منه.", "$cnt mistakes from your notebook return as new variants. A mistake is fixed when you solve a new one.")
                    else -> null
                }
                if (desc != null) Tx(desc, Modifier.padding(top = 16.dp), style = L3.t.bodyS, color = cl.ink2) else LearnLoop()
                meta()
                val pr = s.progress ?: 0f
                if (pr > 0f) Column(Modifier.padding(top = 16.dp)) {
                    Bar(pr)
                    Tx("${pct((pr * 100).roundToInt())} ${EM.t("محفوظ. تكمل من حيث توقفت.", "saved. You continue where you stopped.")}", Modifier.padding(top = 4.dp), style = L3.t.micro, color = cl.ink2)
                }
            }
        }
        // actions
        Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (s.state) {
                "LOCKED" -> if (canTest) {
                    Btn(EM.t("اختبر نفسك لتتخطى", "Test out"), block = true, icon = "bolt") { EM.go("testout", p("sid" to s.id)) }
                    Btn(EM.t("حسنًا", "OK"), kind = "txt", block = true) { EM.closeTop() }
                } else Btn(EM.t("حسنًا", "OK"), kind = "ton", block = true) { EM.closeTop() }
                "MASTERED" -> Btn(EM.t("تدرّب مرة أخرى", "Practise again"), kind = "ton", block = true, icon = "refresh") { EM.go("lesson", p("sid" to s.id)) }
                "COMPLETED" -> Btn(EM.t("أعد المحطة", "Redo station"), kind = "ton", block = true, icon = "refresh") { EM.go(tg.first, tg.second) }
                "REVIEW_DUE" -> Btn(EM.t("ابدأ المراجعة", "Start review"), block = true, icon = "play") { EM.go("smart-review") }
                else -> Btn(if ((s.progress ?: 0f) > 0f) EM.t("تابع", "Continue") else EM.t("ابدأ المحطة", "Start station"), size = "lg", block = true, icon = "play") { EM.go(tg.first, tg.second) }
            }
        }
    }
}

/** .hm-st-pos .mos i: a station of the lesson (filled when done, ringed when it is this one) */
@Composable
private fun PosDiamond(size: Dp, fill: Color?, me: Boolean) {
    val c = L3.c
    Canvas(Modifier.size(size)) {
        val rr = CornerRadius(2.5.dp.toPx())
        rotate(45f) {
            if (me) {
                val o2 = 2.dp.toPx(); val o3 = 3.5.dp.toPx()
                drawRoundRect(c.pri, Offset(-o3, -o3), Size(this.size.width + 2 * o3, this.size.height + 2 * o3), CornerRadius(rr.x + o3))
                drawRoundRect(c.surface, Offset(-o2, -o2), Size(this.size.width + 2 * o2, this.size.height + 2 * o2), CornerRadius(rr.x + o2))
            }
            if (fill != null) drawRoundRect(fill, cornerRadius = rr)
            else {
                drawRoundRect(c.surface, cornerRadius = rr)
                val w = 1.5.dp.toPx()
                drawRoundRect(c.line2, Offset(w / 2, w / 2), Size(this.size.width - w, this.size.height - w), CornerRadius(rr.x - w / 2), style = Stroke(w))
            }
        }
    }
}

/** .hm-loop: the six steps of a learning station */
@Composable
private fun LearnLoop() {
    val c = L3.c
    val loop = listOf(EM.t("سياق", "Context"), EM.t("مفهوم", "Concept"), EM.t("مثال", "Example"), EM.t("تدريب", "Practice"), EM.t("إصلاح", "Fix"), EM.t("ملخص", "Summary"))
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp).drawBehind {
            val w = size.width / loop.size
            drawRect(c.line, Offset(w / 2, 7.dp.toPx()), Size(w * (loop.size - 1), 2.dp.toPx()))
        },
        verticalAlignment = Alignment.Top,
    ) {
        loop.forEachIndexed { k, x ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(Modifier.size(16.dp)) {
                    val bw = 2.dp.toPx()
                    rotate(45f) {
                        drawRoundRect(if (k < 2) c.priCont else c.surface, cornerRadius = CornerRadius(5.dp.toPx()))
                        drawRoundRect(c.pri, Offset(bw / 2, bw / 2), Size(size.width - bw, size.height - bw), CornerRadius(5.dp.toPx() - bw / 2), style = Stroke(bw))
                    }
                }
                Tx(x, style = ts(12f, 600, 1.55f), color = c.ink2, align = TextAlign.Center)
            }
        }
    }
}

/* ════════ Units / sections sheet ════════ */

@Composable
internal fun UnitsSheet() {
    val c = L3.c
    val stage = EM.st.stage
    val books = D["curriculum"][stage].list
    val curN = if (stage == "bac") 2 else 1
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Tx(EM.t("الوحدات", "Units"), style = L3.t.h2)
                Tx(EM.t("اختر وحدة ليظهر مسارها في الرئيسية.", "Pick a unit to show its path on Home."), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
            }
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) { Ill("books", 68.dp) }
        }
        books.forEachIndexed { bi, b ->
            Ovl(EM.T(b), Modifier.padding(top = 24.dp, bottom = 8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                b["units"].list.forEach { u ->
                    val n0 = u["n"].int
                    val cur = n0 == curN && bi == 0
                    val soon = u["soon"].bool
                    val up = u["p"].dbl.toFloat()
                    val sh = r(16.dp)
                    Row(
                        Modifier.fillMaxWidth().press(scale = .985f) { if (soon) EM.go("soon") else EM.closeTop() }
                            .elev(1, sh, c).then(if (cur) Modifier else Modifier.hl(sh, c)).clip(sh).background(if (cur) c.priSoft else c.surface)
                            .border(1.dp, if (cur) c.pri else c.line, sh)
                            .then(if (cur) Modifier.innerShadow(sh, Shadow(radius = 0.dp, spread = 1.dp, color = c.pri)) else Modifier)
                            .padding(start = 9.dp, end = 13.dp, top = 11.dp, bottom = 11.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(56.dp).then(if (soon) Modifier.gray(.8f, .6f) else Modifier).clip(r(16.dp))
                                .drawBehind { drawRect(farRadial(size, .4f, .3f, 0f to c.surface, 1f to if (cur) c.priCont else c.surface2)) },
                            contentAlignment = Alignment.Center,
                        ) { Ill(unitArt(stage, b["id"].str, n0), 52.dp) }
                        Column(Modifier.weight(1f)) {
                            Tx("{c3 num|$n0} · ${EM.T(u)}", style = ts(14f, 600, 1.35f))
                            Tx(
                                if (soon) EM.t("قيد الإعداد", "In preparation")
                                else "${pct((up * 100).roundToInt())} ${EM.t("مكتمل", "complete")}${if (u["w"].int != 0) " · ${EM.t("وزن تقديري", "est. weight")} ${n(u["w"].int)}" else ""}",
                                Modifier.padding(top = 2.dp), style = ts(12f, 400, 1.55f), color = c.ink2,
                            )
                            if (!soon) HBar(up, Modifier.padding(top = 6.dp), h = 5.dp)
                        }
                        if (soon) Tag(EM.t("قريبًا", "Soon"), "line") else if (cur) Tag(EM.t("الحالية", "Current"), "pri")
                    }
                }
            }
        }
    }
}

/* ════════ Info sheet (readiness, quests) ════════ */

@Composable
internal fun InfoSheet(p: P) {
    val c = L3.c
    Column(Modifier.fillMaxWidth()) {
        if (p.str("topic") == "quests" || !EM.isBac) {
            Box(Modifier.offset(x = (-6).dp).size(84.dp).artHero(c.pri), contentAlignment = Alignment.Center) { Ill("target", 80.dp) }
            Tx(EM.t("عن مهام اليوم", "About quests"), Modifier.padding(top = 12.dp), style = L3.t.h2)
            Tx(
                EM.t("ثلاث مهام قصيرة كل يوم تكافئ التعلّم الحقيقي: إكمال محطة، وإصلاح الأخطاء، والمراجعة في وقتها. لا مهام لفتح التطبيق فقط، ولا خسارة إن فاتتك.", "Three short quests a day reward real learning: finishing a station, fixing mistakes, reviewing on time. Nothing for just opening the app, and nothing lost if you miss them."),
                Modifier.padding(top = 8.dp), style = L3.t.bodyS, color = c.ink2,
            )
            Box(Modifier.padding(top = 24.dp)) { Btn(EM.t("فهمت", "Got it"), kind = "ton", block = true) { EM.closeTop() } }
        } else ReadinessInfo()
    }
}

@Composable
private fun ReadinessInfo() {
    val c = L3.c
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.offset(x = (-6).dp).size(84.dp).artHero(c.pri), contentAlignment = Alignment.Center) { Ill("chart", 80.dp) }
        Tx(EM.t("كيف تُحسب جاهزيتك؟", "How is readiness computed?"), Modifier.padding(top = 12.dp), style = L3.t.h2)
        Tx(
            EM.t("متوسط إتقانك لكل وحدة، موزونًا بوزنها التقديري في الامتحان. هي تقدير يساعدك على ترتيب دراستك، وليست وعدًا بعلامة.", "Your mastery of each unit, weighted by its estimated exam weight. It is an estimate to order your study, not a promised mark."),
            Modifier.padding(top = 8.dp), style = L3.t.bodyS, color = c.ink2,
        )
        Card(Modifier.fillMaxWidth().padding(top = 16.dp), kind = "flat") {
            MB("\\text{${EM.t("الجاهزية", "Readiness")}} = \\frac{\\sum w_{i}\\cdot m_{i}}{\\sum w_{i}}", Modifier.padding(vertical = 8.dp))
        }
        Tx(EM.t("الأوزان تُعتمد بعد مراجعة توزيع العلامات في الدورات الأخيرة (القرار D-011).", "Weights are confirmed after reviewing recent official mark splits (decision D-011)."), Modifier.padding(top = 12.dp), style = L3.t.micro, color = c.ink3)
        Box(Modifier.padding(top = 24.dp)) { Btn(EM.t("فهمت", "Got it"), kind = "ton", block = true) { EM.closeTop() } }
    }
}

/* ════════ Skill detail ════════ */

@Composable
internal fun SkillSheet(p: P) {
    val c = L3.c
    val bac = EM.isBac
    val units = D["skills"][EM.st.stage].list
    val ui = if (p.containsKey("u")) p.int("u") else if (bac) 2 else 0
    val u = units.getOrElse(ui) { units[0] }
    val k = if (p.containsKey("k")) p.int("k") else if (bac) 3 else 2
    val lv = u["s"].list
    val l = if (k in lv.indices) lv[k].int else 2
    val names = if (bac) listOf(
        EM.t("قواعد الاشتقاق", "Derivative rules"), EM.t("اشتقاق المركب", "Chain rule"), EM.t("معادلة المماس", "Tangent line"), EM.t("إشارة المشتق", "Sign of the derivative"),
        EM.t("جدول التغيرات", "Variation table"), EM.t("القيم الحدية", "Extrema"), EM.t("التقعر", "Concavity"), EM.t("مسائل أمثلة", "Optimisation"),
    ) else listOf(
        EM.t("الأعداد الطبيعية", "Natural numbers"), EM.t("القاسم المشترك الأكبر", "GCD"), EM.t("اختزال الكسر", "Reducing fractions"), EM.t("مقارنة الكسور", "Comparing fractions"),
        EM.t("جمع الكسور", "Adding fractions"), EM.t("الجذر التربيعي", "Square root"), EM.t("تبسيط الجذور", "Simplifying roots"), EM.t("الأعداد الحقيقية", "Real numbers"),
    )
    val weak = u["weak"].list.any { it.int == k }
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            SkTile(l, Modifier.size(52.dp))
            Column(Modifier.weight(1f)) {
                Ovl(EM.T(u["u"]), line = STRUT)
                Tx(u["names"][k].takeUnless { it.isNull }?.let { EM.T(it) } ?: names.getOrElse(k) { names[0] }, style = L3.t.h2)
            }
        }
        Stat3(
            listOf(
                Stat(EM.T(EM.MASTERY[l.coerceIn(0, 4)]), EM.t("المستوى", "Level"), null),
                Stat(pct(u["recent"][k].takeUnless { it.isNull }?.int ?: listOf(0, 40, 72, 88, 100)[l.coerceIn(0, 4)]), EM.t("آخر 6 محاولات", "Last 6 tries"), null),
                Stat(if (l > 0 && EM.progress == null) EM.t("بعد 3 أيام", "In 3 days") else "—", EM.t("المراجعة", "Review"), null),
            ),
            Modifier.padding(top = 16.dp),
        )
        if (weak) Banner("alert", EM.t("نقطة ضعف: 3 أخطاء في آخر أسبوع، اثنان منها كنت متأكدًا منهما.", "Weak spot: 3 mistakes this week, two of them when you were sure."), Modifier.padding(top = 12.dp), cls = "bad")
        Tx(
            EM.t("ثابتة تعني 85% فأكثر مع إجابتين صحيحتين من أول مرة في يومين مختلفين. المتقنة تحتاج اختبار وحدة أو اختبار تخطٍّ.", "Proficient means 85%+ with two first-try answers on different days. Mastered needs a unit test or test-out."),
            Modifier.padding(top = 16.dp), style = L3.t.bodyS, color = c.ink2,
        )
        Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Btn(EM.t("تدرّب الآن · 5 دقائق", "Practise now · 5 min"), block = true, icon = "play") { EM.go("lesson", p("sid" to if (bac) "b6" else "g8")) }
            Btn(EM.t("افتح مرجع البحث", "Open lesson reference"), kind = "txt", block = true) { EM.go("lesson-ref") }
        }
    }
}

