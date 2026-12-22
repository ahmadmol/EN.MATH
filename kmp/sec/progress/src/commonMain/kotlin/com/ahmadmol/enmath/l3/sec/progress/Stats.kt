package com.ahmadmol.enmath.l3.sec.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.SegC
import com.ahmadmol.enmath.l3.ui.SegItem
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.roundToInt

private fun A(ar: String, en: String) = ar to en

/* ═══════════ stats (SCR-PRG-01) ═══════════ */

@Composable
internal fun StatsScreen(@Suppress("UNUSED_PARAMETER") p: P, c: Ctx) {
    val title = EM.t("إحصاءاتك", "Your statistics")
    if (c.state == "loading") { Page(title) { Skel("cards") }; return }
    if (c.state == "empty" || EM.progress?.sessions?.isEmpty() == true) {
        Page(title) {
            EmptyState(
                EM.t("لا أرقام بعد", "No numbers yet"),
                EM.t("بعد أول محطة تظهر هنا دقائقك ودقتك، وكيف تتطابق ثقتك مع إجاباتك.", "After your first station you will see your minutes, accuracy, and how your confidence matches your answers."),
                art = { ArtHero { Ill("chart", 128.dp) } },
                btn = EM.t("ابدأ محطة", "Start a station"), onBtn = { EM.go("lesson") },
            )
        }
        return
    }
    val bac = EM.isBac
    val wk = D["week"]
    val mins = wk["minutes"][EM.st.stage].list.map { it.int }
    val tot = mins.sum()
    val range = PS.statsRange
    val month = range == "month"
    val live = EM.progress
    val vals = if (month) live?.weeks(4) ?: (if (bac) listOf(210, 245, 260, tot) else listOf(62, 80, 74, tot)) else mins
    val days = wk["days"].list
    val labels = if (month) listOf(EM.t("أ1", "W1"), EM.t("أ2", "W2"), EM.t("أ3", "W3"), EM.t("الآن", "Now")) else days.map { T(it) }
    val cal = if (bac) listOf(Triple(A("متأكد", "Sure"), 58, 89), Triple(A("ربما", "Maybe"), 30, 63), Triple(A("أخمّن", "Guess"), 12, 35))
    else listOf(Triple(A("متأكد", "Sure"), 52, 91), Triple(A("ربما", "Maybe"), 33, 68), Triple(A("أخمّن", "Guess"), 15, 41))
    val goalMin = PS.goalMin()
    val today = wk["today"].int
    val past = mins.take(today + 1)
    val bi = past.indexOf(past.max())
    val met = past.count { it >= goalMin }
    val mi = vals.indexOf(vals.max())
    val ins = if (month) listOf(
        "trendup" to EM.t("أقوى أسبوع: ${labels[mi]} · ${vals[mi]} دقيقة", "Strongest week: ${labels[mi]} · ${vals[mi]} min"),
        "up" to EM.t("أكثر من الشهر الماضي بـ 12%", "12% more than last month"),
    ).take(if (live != null) 1 else 2) else listOf(
        "star" to EM.t("أفضل يوم: ${T(days[bi])} · ${past[bi]} دقيقة", "Best day: ${T(days[bi])} · ${past[bi]} min"),
        "target" to EM.t("بلغت الهدف في $met من ${past.size} أيام", "Goal met on $met of ${past.size} days"),
    )
    val cc = L3.c
    // the cards rise in once, on entry; week ↔ month changes the numbers only
    val stag = rememberClock(600)
    Page(title, large = true, sub = EM.t("أرقامك على جهازك فقط.", "Your numbers stay on your device.")) {
        SegC(listOf(SegItem("week", EM.t("هذا الأسبوع", "This week")), SegItem("month", EM.t("هذا الشهر", "This month"))), range, Modifier.padding(horizontal = 20.dp)) { PS.statsRange = it }
        // KPIs
        Row(Modifier.padding(top = 16.dp).padding(horizontal = 20.dp).fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val m = Modifier.weight(1f).fillMaxHeight()
            Kpi(m.fadeUp(stag, 0), "clock", cc.priSoft, cc.pri, if (month) vals.sum() else tot, false, EM.t("دقيقة دراسة", "study minutes"), true, if (live != null) null else if (month) "12%" else "18%", range)
            Kpi(m.fadeUp(stag, 40), "target", cc.accCont, cc.acc, live?.accuracy ?: if (bac) 78 else 82, true, EM.t("دقة الإجابات", "accuracy"), true, if (live != null) null else "4%", range)
            Kpi(m.fadeUp(stag, 80), "bolt", cc.hintCont, cc.hint, live?.firstTry ?: if (bac) 59 else 64, true, EM.t("من أول محاولة", "first try"), false, if (live != null) null else "2%", range)
        }
        Sec(if (month) EM.t("الدقائق أسبوعًا بأسبوع", "Minutes week by week") else EM.t("الدقائق يومًا بيوم", "Minutes day by day"))
        PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
            FlowRow(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ins.forEach { (i, s) ->
                    // .pr-ins span: micro 600 on the inherited line-height 1.55 (18.6), padding 5 10 → 28.6 high
                    Row(Modifier.clip(RoundedCornerShape(50)).background(cc.surface2).padding(horizontal = 10.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ic(i, size = 14.dp, color = cc.pri)
                        Tx(s, style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em, letterSpacing = 0.em), color = cc.ink2)
                    }
                }
            }
            BarChart(vals, labels, if (month) null else today, if (month) null else goalMin, EM.t("الهدف", "goal"), key = range)
        }
        // the app does not ask how sure the student is yet, and the weekly accuracy needs weeks of answers: sample data only
        if (live == null) {
            Sec(EM.t("هل ثقتك في محلها؟", "Is your confidence right?"))
            PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                val clk = rememberClock(1200, range)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    cal.forEachIndexed { i, (nm, share, ok) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // .nm: label-s 600 and its small (micro), both on the inherited line-height 1.55
                            Column(Modifier.width(92.dp)) {
                                Tx(EM.T(nm), style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = cc.ink)
                                Tx("$share% ${EM.t("من إجاباتك", "of answers")}", style = L3.t.micro.copy(lineHeight = 1.55.em, letterSpacing = 0.em), color = cc.ink3)
                            }
                            CalBar(Modifier.weight(1f), ok / 100f, listOf(cc.pri, cc.acc, cc.hint)[i], listOf(85, 60, 33)[i] / 100f, clk, i * 120)
                            // .v: font shorthand → Inter's normal line-height
                            Tx("$ok%", Modifier.width(40.dp), style = L3.t.num(13f, 600, 1.21f), color = cc.ink, align = TextAlign.End)
                        }
                    }
                }
                Legend(listOf(Triple(cc.pri, 12.dp, EM.t("نسبة الصواب", "correct")), Triple(cc.ink, 3.dp, EM.t("المتوقع لهذه الثقة", "expected for this confidence"))), Modifier.padding(top = 12.dp))
                Row(
                    Modifier.padding(top = 12.dp).fillMaxWidth().clip(r(16.dp)).background(cc.hintCont).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top,
                ) {
                    Ill("lightbulb", 40.dp)
                    Tx(
                        if (bac) EM.t("ثقتك متوازنة تقريبًا. لكن 2 من أخطاء هذا الأسبوع كانت وأنت «متأكد»، في إشارة المشتق. جولة الإصلاح تبدأ بهما.", "Your confidence is nearly calibrated. Yet 2 of this week's mistakes came when you were \"sure\", on the sign of the derivative. The fix round starts with them.")
                        else EM.t("عندما تقول «متأكد» تصيب 91%. خطآن فقط كانا وأنت متأكد، وهما أول ما تصلحه جولة الإصلاح.", "When you say \"sure\" you are right 91% of the time. Only two mistakes came while sure, and the fix round starts with them."),
                        Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.55.em), color = cc.onHintCont,
                    )
                }
            }
            Sec(EM.t("الدقة عبر الأسابيع", "Accuracy over the weeks"))
            PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                LineChart(
                    if (bac) listOf(61, 66, 70, 69, 74, 78) else listOf(70, 72, 76, 74, 79, 82),
                    listOf(EM.t("أ1", "W1"), EM.t("أ2", "W2"), EM.t("أ3", "W3"), EM.t("أ4", "W4"), EM.t("أ5", "W5"), EM.t("الآن", "Now")), 40f, 100f, range,
                )
            }
        }
        PList(Modifier.padding(top = 24.dp)) {
            Li(EM.t("تغطية المنهج", "Syllabus coverage"), sub = if (bac) EM.t("حسب وزن كل وحدة", "By unit weight") else EM.t("حسب الكتاب والوحدة", "By book and unit"), icon = "chart") { EM.go("mastery") }
            Li(EM.t("خريطة المهارات", "Skill map"), icon = "mosaic") { EM.go("skillmap") }
            Li(EM.t("تقرير لولي الأمر", "Guardian report"), sub = EM.t("ملخص الأسبوع للمشاركة", "A shareable week summary"), icon = "users") { EM.go("report") }
        }
    }
}

/** one .pr-kpis tile: icon chip, the number (counting up), its label, the delta */
@Composable
private fun Kpi(m: Modifier, icon: String, icBg: Color, icFg: Color, v: Int, pct: Boolean, label: String, up: Boolean, delta: String?, key: Any?) {
    val c = L3.c
    val sh = r(16.dp)
    // border 1 + padding 12 (border-box)
    Column(m.elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(13.dp)) {
        Box(Modifier.padding(bottom = 8.dp).size(30.dp).clip(r(9.dp)).background(icBg), contentAlignment = Alignment.Center) { Ic(icon, size = 18.dp, color = icFg) }
        val n = countUp(v, key)
        val big = L3.t.h1.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum", color = c.ink)
        // b: 600 h1/1.1 in Readex → a 26.4 line, below the font's own height
        BasicText(buildAnnotatedString {
            append("$n")
            if (pct) withStyle(SpanStyle(fontSize = big.fontSize * .55f)) { append("%") }
        }, Modifier.lineBox(L3.t.sz(24f) * 1.1f), style = big)
        Tx(label, Modifier.padding(top = 2.dp), style = L3.t.micro.copy(lineHeight = 1.3.em, letterSpacing = 0.em), color = c.ink2)
        if (delta == null) return@Column
        // span.delta is inline-flex (16 high, margin-top 4, baseline at its bottom) on a line of the tile's strut (16 px / 1.55)
        val (sH, sB) = strutDp()
        val above = maxOf(sB, 20.dp)
        Row(Modifier.padding(top = above - 16.dp, bottom = sH - sB), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            val col = if (up) c.ok else c.bad
            Ic(if (up) "up" else "down", size = 16.dp, color = col)
            Tx(delta, style = L3.t.num(12f, 600, 1.3f), color = col)
        }
    }
}

/** .pr-cal-bar: 12 high, the share of right answers (grows), a 2 px mark where this confidence should land */
@Composable
private fun CalBar(modifier: Modifier, pct: Float, col: Color, mark: Float, clock: State<Float>, delay: Int) {
    val c = L3.c
    BoxWithConstraints(modifier.height(12.dp)) {
        PBar(pct, Modifier.fillMaxSize(), h = 12.dp, fill = col, track = c.surface2, clock = clock, delay = delay, dur = 900)
        Box(Modifier.align(Alignment.CenterStart).offset(x = maxWidth * mark).requiredHeight(20.dp).width(2.dp).clip(r(1.dp)).background(c.ink))
    }
}

/** .legend: swatches (12 high, [w] wide) and labels */
@Composable
internal fun Legend(items: List<Triple<Color, androidx.compose.ui.unit.Dp, String>>, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (col, w, s) ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(w, 12.dp).clip(r(3.dp)).background(col))
                Tx(s, style = L3.t.micro.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em), color = L3.c.ink2)
            }
        }
    }
}

/* ═══════════ mastery / coverage (SCR-PRG-04) ═══════════ */

private val BOOK_ART = mapOf("alg" to "algebra", "geo" to "geometry")

/** the ring's centre: a 20 px number with an 11 px % */
@Composable
private fun RingPct(v: Int) {
    val st = L3.t.h1.copy(fontFamily = L3.f.display, fontWeight = FontWeight.W700, fontSize = px(20f), lineHeight = 1.1.em, color = L3.c.ink)
    BasicText(buildAnnotatedString { append("$v"); withStyle(SpanStyle(fontSize = px(11f))) { append("%") } }, style = st)
}

@Composable
internal fun MasteryScreen() {
    val c = L3.c
    val bac = EM.isBac
    val books = D["curriculum"][EM.st.stage].list
    if (bac) {
        val units = books.flatMap { it["units"].list }
        val totalW = units.sumOf { it["w"].dbl }
        val ready = units.sumOf { it["w"].dbl * it["p"].dbl } / totalW
        val sorted = units.sortedByDescending { it["w"].dbl }
        val clk = rememberClock(900)
        Page(EM.t("تغطية المنهج", "Syllabus coverage"), large = true, sub = EM.t("أين أنت من كل وحدة، ومن الامتحان كله.", "Where you stand in each unit, and in the whole exam.")) {
            PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Ring(ready.toFloat(), 88.dp, 8.dp) { RingPct((ready * 100).roundToInt()) }
                    Column(Modifier.weight(1f)) {
                        // <b class="t-label"> inline in the div: its line holds the 16 px / 1.55 strut
                        Tx(EM.t("تغطية موزونة بعلامات الامتحان", "Coverage weighted by exam marks"), Modifier.inlineBox(), style = L3.t.label)
                        Tx(EM.t("وحدة وزنها 18 تؤثر أكثر من وحدة وزنها 4. هذه هي الجاهزية نفسها التي تراها في الرئيسية.", "A unit weighing 18 counts more than one weighing 4. This is the same readiness you see on Home."), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
                    }
                }
            }
            Sec(EM.t("الوحدات حسب الوزن", "Units by weight"))
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                PCard(Modifier.fillMaxWidth(), v = 0.dp) {
                    sorted.forEachIndexed { j, u ->
                        val p = u["p"].dbl.toFloat(); val w = u["w"].int
                        UnitRow(j) {
                            UThumb("u-bac-${u["n"].int}", u)
                            Column(Modifier.weight(1f)) {
                                Tx(T(u), Modifier.inlineBox(), style = L3.t.labelS.copy(fontWeight = FontWeight.W600))
                                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PBar(p, Modifier.weight(1f), fill = if (p < .35f && w >= 14) c.acc else c.pri, clock = clk, dur = 900)
                                    Tx("${(p * 100).roundToInt()}%", style = L3.t.num(12f, 500, 1.3f), color = c.ink2)
                                }
                            }
                            val add = kotlin.math.round(w * (1 - p.toDouble()) / totalW * 1000) / 10.0
                            // .w: font shorthand (600 micro Inter) → line-height normal: Plex's 1.5 on the Arabic line, Inter's 1.21 below
                            Column(horizontalAlignment = Alignment.End) {
                                Tx("${EM.t("وزن", "wt")} `$w`", style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.5.em, letterSpacing = 0.em), color = c.ink3, softWrap = false)
                                Tx(sg(add, "%"), style = L3.t.num(12f, 600, 1.21f), color = c.pri, softWrap = false)
                            }
                        }
                    }
                }
                Tx(EM.t("الرقم الأزرق: ما تضيفه الوحدة إلى جاهزيتك إن أتقنتها. الأوزان تقديرية (D-011).", "Blue figure: what the unit would add to your readiness if mastered. Weights are estimates (D-011)."), Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink3)
            }
        }
        return
    }
    val all = books.flatMap { it["units"].list }
    val cov = all.sumOf { it["p"].dbl } / all.size
    val clk = rememberClock(900)
    Page(EM.t("تغطية المنهج", "Syllabus coverage"), large = true, sub = EM.t("كل كتاب ووحدة، ومستوى مهاراتها.", "Each book and unit, and how settled its skills are.")) {
        PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Ring(cov.toFloat(), 88.dp, 8.dp) { RingPct((cov * 100).roundToInt()) }
                Column(Modifier.weight(1f)) {
                    Tx(EM.t("من منهج التاسع", "of the Grade 9 syllabus"), Modifier.inlineBox(), style = L3.t.label)
                    FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(4, 3, 2, 1).forEach { l ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Mg(l, 18.dp)
                                Tx(EM.T(EM.MASTERY[l]), style = L3.t.micro.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em), color = c.ink2)
                            }
                        }
                    }
                }
            }
        }
        books.forEach { b ->
            val units = b["units"].list
            val bp = units.sumOf { it["p"].dbl } / units.size
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Ill(BOOK_ART[b["id"].str] ?: "book", 40.dp)
                Tx(T(b), Modifier.weight(1f), style = L3.t.h3.copy(fontFamily = L3.f.display, lineHeight = 1.3.em))
                Tx("${(bp * 100).roundToInt()}%", style = L3.t.num(13f, 600), color = c.ink2)
            }
            PCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), v = 0.dp) {
                units.forEachIndexed { j, u ->
                    val p = u["p"].dbl.toFloat()
                    UnitRow(j) {
                        UThumb("u-g9-${b["id"].str}-${u["n"].int}", u)
                        Column(Modifier.weight(1f)) {
                            FlowRow(Modifier.inlineBox(), horizontalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                                Tx(T(u), style = L3.t.labelS.copy(fontWeight = FontWeight.W600))
                                if (u["soon"].bool) Tag(EM.t("قريبًا", "Soon"))
                            }
                            Stack(p, clk, Modifier.padding(top = 8.dp))
                            if (p > 0f) {
                                val total = u["lessons"].list.size * 3
                                val gl = listOf(4, 3, 2, 1).map { l -> l to Math_round(total * p * listOf(.2f, .3f, .25f, .25f)[4 - l]) }.filter { it.second > 0 }
                                FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    gl.forEach { (l, n) ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Mg(l, 16.dp)
                                            Tx("$n", style = L3.t.num(11f, 600).copy(fontSize = px(11f)), color = c.ink2)
                                        }
                                    }
                                }
                            }
                        }
                        Tx("${(p * 100).roundToInt()}%", style = L3.t.num(12f, 600, 1.21f), color = c.ink3, softWrap = false, align = TextAlign.End)
                    }
                }
            }
        }
    }
}

/** Math.round of the prototype (half up) */
private fun Math_round(v: Float): Int = kotlin.math.floor(v + .5f).toInt()

/** .pr-unit: a row with a hairline above all but the first (.pr-unit + .pr-unit: border-top 1px, which takes room) */
@Composable
private fun UnitRow(j: Int, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    val c = L3.c
    Row(
        Modifier.fillMaxWidth().drawBehind { if (j > 0) drawLine(c.line, Offset(0f, .5.dp.toPx()), Offset(size.width, .5.dp.toPx()), 1.dp.toPx()) }
            .padding(top = if (j > 0) 13.dp else 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically, content = content,
    )
}

/** .pr-uth: the unit's illustration (dimmed while not started) with its number */
@Composable
private fun UThumb(key: String, u: J) {
    val c = L3.c
    val dim = u["p"].dbl == 0.0
    Box(Modifier.size(46.dp)) {
        Box(Modifier.size(46.dp).clip(r(14.dp)).background(c.surface2), contentAlignment = Alignment.Center) {
            Box(if (dim) Modifier.filtered(grayscale(.85f), .55f) else Modifier) { Ill(key, 44.dp) }
        }
        Box(
            Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp).elev(1, r(10.dp), c).heightIn(min = 20.dp).widthIn(min = 20.dp)
                .clip(r(10.dp)).background(c.surface).border(1.dp, c.line, r(10.dp)).padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) { Tx("${u["n"].int}", style = L3.t.num(10f, 700, 1f).copy(fontSize = px(10f)), color = c.ink2) }
    }
}

/** .pr-stack: mastered (gold) · proficient (pri) · familiar shares of a unit, growing in */
@Composable
private fun Stack(p: Float, clock: State<Float>, modifier: Modifier) {
    val c = L3.c
    val shares = listOf(p * .35f to c.gold, p * .35f to c.pri, p * .3f to mix(c.pri, .48f, c.surface))
    val rtl = rtl()
    Spacer(modifier.fillMaxWidth().height(10.dp).clip(r(5.dp)).background(c.surface2).drawBehind {
        val e = ease(clock.value, 0, 900, Mo.dec)
        var x = 0f
        shares.forEach { (s, col) ->
            val w = size.width * s * e
            if (w > 0f) drawRect(col, Offset(if (rtl) size.width - x - w else x, 0f), androidx.compose.ui.geometry.Size(w, size.height))
            x += w
        }
    })
}
