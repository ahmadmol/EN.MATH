package com.ahmadmol.enmath.l3.sec.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.innerShadow
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.Sp
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.BackBtn
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Chip
import com.ahmadmol.enmath.l3.ui.ChipItem
import com.ahmadmol.enmath.l3.ui.Chips
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.Gap
import com.ahmadmol.enmath.l3.ui.Hr
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.fadeEdges
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.SegC
import com.ahmadmol.enmath.l3.ui.SegItem
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.octPath
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.min

/*
 * EN.MATH L3 · Curriculum (SCR-CUR-01..07), ported from js/screens/learn.js: one root for both books (G9) or both exam
 * parts (BAC), unit detail, lesson reference card, coming-soon sheet, search, saved, and offline content files.
 * Books say «التابع», never «الدالة».
 */

/* ═══════════ data helpers ═══════════ */

private fun books(): List<J> = D["curriculum"][EM.st.stage].list
private fun units(b: J): List<J> = b["units"].list
private fun lessons(u: J): List<J> = u["lessons"].list
private fun lv(l: J): Int = l[2].int
private fun jsRound(x: Double): Int = floor(x + .5).toInt()
private fun uArtName(b: J, u: J): String {
    val id = b["id"].str
    return if (id == "alg" || id == "geo") "u-g9-$id-${u["n"].int}" else "u-bac-${u["n"].int}"
}
private fun mastered(u: J) = lessons(u).count { lv(it) >= 4 }
private fun totalW(): Int = D["curriculum"]["bac"].list.sumOf { b -> units(b).sumOf { it["w"].int } }
private fun share(w: Int): Int = jsRound(w * 100.0 / totalW())
private fun isCurrent(bi: Int, k: Int) = bi == 0 && k == (if (EM.isBac) 1 else 0)
private fun priority(u: J) = !u["soon"].bool && u["p"].dbl < .35 && u["w"].int >= 12
private fun preNote(u: J): String {
    if (!u.has("pre")) return ""
    val pre = u["pre"].int
    val pu = units(D["curriculum"]["bac"][0]).firstOrNull { it["n"].int == pre }
    return if (pu != null && pu["p"].dbl < .3) EM.t("يُنصح بعد الوحدة $pre", "Best after unit $pre") else ""
}

private fun findUnit(p: P): Quad {
    val bs = books()
    val bi = if (p["b"] != null) p.int("b") else 0
    val b = bs.getOrNull(bi) ?: bs[0]
    val k = if (p["u"] != null) p.int("u") else if (EM.isBac) 1 else 0
    val us = units(b)
    val u = us.getOrNull(k)
    return Quad(b, bi, u ?: us[0], if (u != null) k else 0)
}

/** EM.findStation (home.js): a station of the reference path */
private fun findStation(id: String): J? {
    for (st in listOf("g9", "bac")) for (s in D["path"][st]["sections"].list) for (x in s["stations"].list) if (x["id"].str == id) return x
    return null
}

/** EM.stationTarget (home.js): where a station leads */
private fun stationTarget(s: J): Pair<String, P> {
    if (s["state"].str == "LOCKED") return "station" to p("id" to s["id"].str)
    return when (s["kind"].str) {
        "QUIZ" -> "quiz-start" to p("sid" to s["id"].str)
        "UNIT_TEST" -> "unit-test" to p("sid" to s["id"].str)
        "GAME" -> "game-intro" to p("g" to s["game"].str)
        "MILESTONE" -> "reward" to p("kind" to "milestone")
        "REVIEW" -> "smart-review" to emptyMap()
        "FIX" -> "fix-round" to p("sid" to s["id"].str)
        else -> "lesson" to p("sid" to s["id"].str)
    }
}

private fun extra(k: String, d: String): String = EM.st.extra[k] as? String ?: d

/* ═══════════ shared pieces ═══════════ */

/** .lr-seg: one segment per lesson, coloured by mastery 0–4 */
@Composable
private fun Segs(u: J, modifier: Modifier = Modifier) {
    val c = L3.c
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        lessons(u).forEach { l ->
            val col = when (lv(l)) { 1 -> mix(c.pri, .35f, c.surface3); 2 -> mix(c.pri, .65f, c.surface3); 3 -> c.pri; 4 -> c.gold; else -> c.surface3 }
            Box(Modifier.weight(1f).height(6.dp).clip(r(3.dp)).background(col))
        }
    }
}

/** .lr-w: the unit's exam weight (a short acc bar, «وزن», the %) */
@Composable
private fun Weight(u: J) {
    val c = L3.c
    val sh = share(u["w"].int)
    val st = L3.t.micro.copy(fontWeight = FontWeight.W600, letterSpacing = 0.em)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(30.dp, 6.dp).clip(r(3.dp)).background(c.surface3).drawBehind {
            drawRoundRect(c.acc, Offset.Zero, Size(size.width * min(100, sh * 6) / 100f, size.height), androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
        })
        Tx(EM.t("وزن", "weight"), style = st, color = c.ink2)
        Tx("`$sh%`", style = st, color = c.ink2)
    }
}

/** .lr-pc: the big % and its bar */
@Composable
private fun Pc(v: Double) {
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Plain("${jsRound(v * 100)}%", L3.t.num(20f, 700, 1f), L3.c.pri, Modifier.lineBox(L3.t.sz(20f)))
        Bar(v.toFloat(), Modifier.weight(1f))
    }
}

/** .lr-sum: the book / coverage summary card (art on the start side, a soft pri glow behind it) */
@Composable
private fun SumCard(art: String, artSize: Dp, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    val glow = mix(c.pri, .14f)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clay(16.dp).drawBehind {
            val w = size.width * .62f
            val cx0 = -size.width * .18f + w / 2
            ellipse(Offset(if (rtl) size.width - cx0 else cx0, size.height / 2), w / 2, size.height * .9f, 0f to glow, 1f to Color.Transparent)
        }.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ill(art, artSize, Modifier.vMargin((-6).dp))
        Column(Modifier.weight(1f), content = content)
    }
}

@Composable
private fun SumTitle(txt: String) = Tx(txt, style = L3.t.h3.copy(fontFamily = L3.f.display, lineHeight = 1.3.em))

@Composable
private fun SumSub(txt: String) = Tx(txt, Modifier.padding(top = 2.dp), style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.45.em), color = L3.c.ink2)

/** .lr-quick: two art buttons */
@Composable
private fun Quick(items: List<Triple<String, String, String>>) {
    Row(
        Modifier.padding(horizontal = Sp.gutter).padding(top = 12.dp).fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { (art, label, go) ->
            Row(
                Modifier.weight(1f).fillMaxHeight().press(scale = .97f) { EM.go(go) }.heightIn(min = 60.dp).clay(16.dp)
                    .absolutePadding(left = 8.dp, right = 12.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ill(art, 40.dp)
                Tx(label, style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.3.em))
            }
        }
    }
}

/** the games' own door (EX-7, specs/games.md); the demo keeps the site's two shortcuts */
@Composable
private fun GamesLink() { if (EM.progress != null) Quick(listOf(Triple("gamepad", EM.t("الألعاب: تدرّب بيديك", "Games: practise with your hands"), "games"))) }

/** the unit art box of a unit card (72, current 88) with its done / hourglass badge */
@Composable
private fun UnitArt(b: J, u: J, cur: Boolean, soon: Boolean) {
    val c = L3.c
    val sz = if (cur) 88.dp else 72.dp
    Box(Modifier.size(sz)) {
        val top = mix(c.pri, if (cur) .24f else .12f, c.surface)
        val bot = if (cur) mix(c.pri, .10f, c.surface) else c.surface2
        Box(Modifier.matchParentSize().clip(r(20.dp)).drawBehind {
            if (soon) drawRect(c.surface2)
            else drawRect(Brush.radialGradient(listOf(top, bot), center = Offset(size.width * .3f, size.height * .2f), radius = size.width))
        })
        Ill(uArtName(b, u), if (cur) 82.dp else 66.dp, Modifier.align(Alignment.Center).then(if (soon) Modifier.dimmed(.7f, .55f) else Modifier))
        val badge = Modifier.align(Alignment.BottomEnd).offset(x = 7.dp, y = 7.dp)
        if (soon) ArtBadge("hourglass", c.surface3, c.ink2, badge)
        else if (u["p"].dbl >= .99) ArtBadge("check", c.gold, c.surface, badge)
    }
}

/** .lr-unit: a unit card (current: larger art, tinted; soon: dashed, greyed) */
@Composable
private fun UnitCard(u: J, bi: Int, k: Int, modifier: Modifier = Modifier) {
    val c = L3.c
    val bac = EM.isBac
    val cur = isCurrent(bi, k)
    val b = books()[bi]
    val soon = u["soon"].bool
    val L = lessons(u)
    val nDone = L.count { lv(it) >= 3 }
    val sh = r(16.dp)
    var m = modifier.fillMaxWidth().press(scale = .985f) {
        if (soon) EM.go("soon", p("n" to u["n"].int)) else EM.go("unit", p("b" to bi, "u" to k))
    }
    m = when {
        soon -> m.clip(sh).dashed(c.line, 16.dp)
        cur -> m.dropShadow(sh, Shadow(radius = 0.dp, spread = 1.dp, color = mix(c.pri, .35f))).elev(2, sh, c).clip(sh)
            .drawBehind { drawRect(angleBrush(160f, size.width, size.height, 0f to mix(c.pri, .09f, c.surface), .7f to c.surface)) }
            .border(1.dp, mix(c.pri, .55f, c.line), sh)
        else -> m.clay(16.dp)
    }
    m = if (cur) m.absolutePadding(left = 17.dp, right = 13.dp, top = 17.dp, bottom = 17.dp) else m.padding(if (soon) 13.dp else 12.dp)
    val tags = mutableListOf<Triple<String, String, String>>()
    if (!soon) {
        if (cur) tags += Triple(EM.t("الحالية", "Current"), "pri", "pin")
        if (bac && priority(u)) tags += Triple(EM.t("أولوية: وزن عالٍ", "Priority: high weight"), "acc", "target")
        val pn = if (bac) preNote(u) else ""
        if (pn.isNotEmpty()) tags += Triple(pn, "line", "info")
    } else tags += Triple(EM.t("في تحديث قادم", "In a coming update"), "line", "hourglass")
    Row(m, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        UnitArt(b, u, cur, soon)
        Column(Modifier.weight(1f)) {
            // .ov and .meta small set only the font size: they keep the body line height (1.55)
            val ov = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Tx(EM.t("الوحدة", "Unit"), style = ov, color = c.ink3)
                Tx("`${u["n"].int}`", style = ov, color = c.ink3)
                if (bac) { Tx("·", style = ov, color = c.ink3); Weight(u) }
            }
            Tx(
                EM.T(u), Modifier.padding(top = 2.dp),
                style = if (cur) L3.t.h3.copy(fontFamily = L3.f.display, lineHeight = 1.35.em) else L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em),
            )
            if (!soon) Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Segs(u, Modifier.weight(1f))
                Tx("`$nDone/${L.size}` ${EM.t("دروس", "lessons")}", style = L3.t.micro.copy(lineHeight = 1.55.em), color = c.ink2, maxLines = 1, softWrap = false)
            }
            if (tags.isNotEmpty()) FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tags.forEach { (t, cls, ic) -> Tag(t, cls, ic) }
            }
        }
        Ic("chevF", size = 20.dp, color = c.ink3)
    }
}

@Composable
private fun UnitList(list: List<Triple<J, Int, Int>>) {
    Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        list.forEachIndexed { i, (u, bi, k) -> UnitCard(u, bi, k, Modifier.fadeUp(i)) }
    }
}

@Composable
private fun Note(txt: String, top: Dp = 16.dp) =
    Tx(txt, Modifier.padding(horizontal = Sp.gutter).padding(top = top), style = L3.t.micro, color = L3.c.ink3)

private fun saveToast(unit: Boolean) = EM.toast(
    if (unit) EM.t("حُفظت الوحدة في المحفوظات", "Unit saved") else EM.t("حُفظ الدرس في المحفوظات", "Lesson saved"),
    icon = "bookmark", actionLabel = EM.t("عرض", "View"),
) { EM.go("saved") }

/* ═══════════ SCR-CUR-01 · Curriculum root (tab) ═══════════ */

@Composable
private fun CurScreen(state: String) {
    val bac = EM.isBac
    val acts: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        IBtn("search", label = EM.t("بحث", "Search")) { EM.go("search") }
        IBtn("bookmark", label = EM.t("المحفوظات", "Saved")) { EM.go("saved") }
    }
    val sub = if (bac) EM.t("منهج البكالوريا العلمي 2023–2024", "Scientific BAC curriculum 2023–24") else EM.t("منهج التاسع 2025–2026", "Grade 9 curriculum 2025–26")
    Page(EM.t("المنهج", "Curriculum"), back = false, large = true, sub = sub, acts = acts) {
        when (state) {
            "loading" -> Skel("cards")
            "error" -> EmptyState(
                EM.t("تعذّر فتح المنهج", "The curriculum couldn't open"), EM.t("ملف المحتوى لم يُقرأ. تقدّمك محفوظ ولم يتأثر.", "The content file wasn't read. Your progress is safe."),
                art = { ArtHero { Ill("books", 120.dp) } },
                btn = EM.t("أعد المحاولة", "Try again"), btnIcon = "refresh", onBtn = { EM.retry() },
                btn2 = EM.t("عودة", "Go back"), onBtn2 = { EM.back() },
            )
            "empty" -> EmptyState(
                EM.t("لا محتوى مثبتًا بعد", "No content installed yet"), EM.t("ثبّت ملف المنهج من جهازك لتظهر الوحدات هنا.", "Install the curriculum file from your phone to see units here."),
                art = { ArtHero { Ill("empty-box", 132.dp) } },
                btn = EM.t("ملفات المحتوى", "Content files"), btnIcon = "folder", onBtn = { EM.go("files") },
            )
            else -> if (bac) CurBac() else CurG9()
        }
    }
}

@Composable
private fun ColumnScope.CurG9() {
    val c = L3.c
    val bs = books()
    val key = extra("curBook", "alg")
    val bi = bs.indexOfFirst { it["id"].str == key }.let { if (it < 0) 0 else it }
    val b = bs[bi]
    val us = units(b)
    val all = us.flatMap { lessons(it) }
    val avg = us.sumOf { it["p"].dbl } / us.size
    val cnt = listOf(4, 3, 2, 1).map { l -> all.count { lv(it) == l } }
    SegC(bs.map { SegItem(it["id"].str, EM.T(it)) }, b["id"].str, Modifier.padding(horizontal = Sp.gutter).padding(bottom = 16.dp)) { EM.st.extra["curBook"] = it }
    SumCard(if (b["id"].str == "geo") "geometry" else "algebra", 92.dp) {
        SumTitle(EM.T(b))
        SumSub("`${us.size}` ${EM.t("وحدات", "units")} · `${all.size}` ${EM.t("درسًا", "lessons")}")
        Pc(avg)
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            cnt.forEachIndexed { i, n ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Mg(4 - i, 16.dp)
                    Plain("$n", L3.t.num(12f, 600), c.ink2)
                }
            }
        }
    }
    Quick(listOf(Triple("skillmap", EM.t("خريطة المهارات", "Skill map"), "skillmap"), Triple("book", EM.t("آخر درس فتحته", "Last lesson opened"), "lesson-ref")))
    GamesLink()
    Sec(EM.t("الوحدات", "Units"))
    UnitList(us.mapIndexed { k, u -> Triple(u, bi, k) })
}

@Composable
private fun ColumnScope.CurBac() {
    val bs = books()
    val f = extra("curFilter", "all")
    val allU = bs.flatMapIndexed { bi, b -> units(b).mapIndexed { k, u -> Triple(u, bi, k) } }
    var sel = allU.filter { (u, bi) -> f == "all" || (f == "p1" && bi == 0) || (f == "p2" && bi == 1) || (f == "weak" && priority(u)) }
    if (f == "weight") sel = sel.sortedByDescending { it.first["w"].int }
    val cov = allU.sumOf { it.first["p"].dbl * it.first["w"].int } / totalW()
    val groups: List<Pair<J?, List<Triple<J, Int, Int>>>> =
        if (f == "weight" || f == "weak") listOf(null to sel)
        else bs.mapIndexed { bi, b -> b to sel.filter { it.second == bi } }.filter { it.second.isNotEmpty() }
    SumCard("chart", 88.dp) {
        SumTitle(EM.t("تغطية المنهج", "Curriculum coverage"))
        SumSub(EM.t("مرجّحة بوزن كل وحدة في الامتحان · تقديرية", "Weighted by each unit’s exam weight · estimate"))
        Pc(cov)
        Box(Modifier.heightIn(min = 40.dp).press { EM.open("readiness-info") }, contentAlignment = Alignment.CenterStart) {
            Tx(EM.t("كيف تُحسب؟", "How is it computed?"), style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = L3.c.pri)
        }
    }
    Quick(listOf(Triple("exam", EM.t("أسئلة الدورات", "Past papers"), "exams"), Triple("function", EM.t("دراسة تابع", "Function study"), "fn-study")))
    GamesLink()
    Chips(
        listOf(
            ChipItem("all", EM.t("الكل", "All")), ChipItem("p1", EM.t("الجزء الأول", "Part 1")), ChipItem("p2", EM.t("الجزء الثاني", "Part 2")),
            ChipItem("weak", EM.t("الأولويات", "Priorities"), "target", allU.count { priority(it.first) }), ChipItem("weight", EM.t("الأعلى وزنًا", "Highest weight")),
        ),
        f, Modifier.padding(top = 16.dp),
    ) { EM.st.extra["curFilter"] = it }
    groups.forEach { (b, list) ->
        Sec(if (b != null) EM.T(b) else if (f == "weak") EM.t("وحدات ضعيفة ووزنها عالٍ", "Weak, high-weight units") else EM.t("حسب الوزن في الامتحان", "By exam weight"))
        UnitList(list)
    }
    Note(EM.t("الأوزان تقديرية من توزيع علامات دورات 2019–2024، وليست رسمية.", "Weights are estimates from the 2019–2024 sessions, not official."))
}

/* ═══════════ SCR-CUR-02 · Unit detail ═══════════ */

@Composable
private fun UnitScreen(pp: P) {
    val c = L3.c
    val (b, bi, u, k) = findUnit(pp)
    val bac = EM.isBac
    val cur = isCurrent(bi, k)
    val L = lessons(u)
    val mins = L.size * (if (bac) 45 else 30)
    // the student's own place on the path (EM.progress), or the site's sample one
    val live = EM.progress != null
    val secs = D["path"][EM.st.stage]["sections"].list
    val hereSec = if (live) secs.indexOfFirst { s -> s["stations"].list.any { it["state"].str == "CURRENT" } } else 2
    val st = if (live) secs.getOrNull(hereSec)?.get("stations")?.list?.firstOrNull { it["state"].str == "CURRENT" } else findStation(if (bac) "b5" else "g7")
    val next: Pair<String, P> = if (cur && st != null) stationTarget(st) else "lesson" to emptyMap()
    val nextName = if (cur && st != null) EM.T(st) else (L.firstOrNull { lv(it) < 3 } ?: L[0]).let { EM.t(it[0].str, it[1].str) }
    val title = "${EM.t("الوحدة", "Unit")} ${u["n"].int}"
    if (u["soon"].bool) {
        Page(title) {
            EmptyState(
                EM.T(u), EM.t("هذه الوحدة تصل في تحديث محتوى قادم.", "This unit arrives in a coming content update."),
                art = { SoonArt(b, u, 132.dp, Modifier) },
                btn = EM.t("ملفات المحتوى", "Content files"), btnKind = "ton", onBtn = { EM.go("files") },
            )
        }
        return
    }
    Page(title, acts = { IBtn("bookmark", label = EM.t("احفظ", "Save")) { saveToast(true) } }) {
        val sh = r(24.dp)
        Box(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clay(24.dp)) {
            Column(Modifier.fillMaxWidth()) {
                /* .lr-band: the unit art on a tinted band with a soft ring behind it */
                val b1 = mix(c.pri, .24f, c.surface); val b2 = mix(c.pri, .08f, c.surface)
                val ring = mix(c.pri, .18f); val ring2 = mix(c.pri, .05f)
                Box(
                    Modifier.fillMaxWidth().height(176.dp).clip(RoundedCornerShape(topStart = 23.dp, topEnd = 23.dp)).drawBehind {
                        drawRect(b2)
                        ellipse(Offset(size.width * .5f, size.height * .3f), size.width * .7f, size.height * .9f, 0f to b1, .8f to b2)
                        val cc = Offset(size.width / 2, size.height / 2 - 250.dp.toPx() * .46f + 125.dp.toPx())
                        val rr = 125.dp.toPx()
                        drawCircle(ring2, rr + 12.dp.toPx(), cc, style = Stroke(24.dp.toPx()))
                        drawCircle(ring, rr - .75.dp.toPx(), cc, style = Stroke(1.5.dp.toPx()))
                    },
                    contentAlignment = Alignment.Center,
                ) { Ill(uArtName(b, u), 150.dp, Modifier.popIn()) }
                Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp)) {
                    OverlineLn(EM.T(b))
                    Tx(EM.T(u), Modifier.padding(top = 2.dp, end = 72.dp), style = L3.t.h2.copy(lineHeight = 1.3.em))
                    Row(Modifier.padding(top = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("`${L.size}`" to EM.t("دروس", "lessons"), "`${mastered(u)}`" to EM.t("متقنة", "mastered"), "≈`${jsRound(mins / 60.0)}`" to EM.t("ساعات", "hours")).forEach { (v, l) ->
                            Column(Modifier.weight(1f).clip(r(12.dp)).background(c.surface2).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Plain("\u2066" + v.replace("`", "") + "\u2069", L3.t.num(18.4f, 600, 1.2f), c.ink)
                                Box(Modifier.heightIn(min = strutDp()), contentAlignment = Alignment.Center) { Tx(l, style = L3.t.micro, color = c.ink2) }
                            }
                        }
                    }
                    if (bac) Banner("target", Modifier.padding(top = 12.dp)) {
                        Tx(
                            "${EM.t("وزن الوحدة في الامتحان", "Exam weight of this unit")} {b num|${share(u["w"].int)}%} ${EM.t("تقريبًا", "approx.")}" +
                                (if (priority(u)) " · **${EM.t("من أولوياتك", "one of your priorities")}**" else ""),
                            style = L3.t.labelS,
                        )
                    }
                    Btn("${EM.t("تابع:", "Continue:")} $nextName", Modifier.padding(top = 16.dp), block = true, icon = "play") { EM.go(next.first, next.second) }
                }
            }
            /* .lr-ringb */
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 139.dp, end = 16.dp).elev(2, CircleShape, c).clip(CircleShape).background(c.surface).padding(5.dp),
            ) {
                Ring(u["p"].dbl.toFloat(), 64.dp, 6.dp) { Plain("${jsRound(u["p"].dbl * 100)}%", L3.t.num(15f, 600, 1.1f), c.ink) }
            }
        }
        Sec(EM.t("الدروس", "Lessons"))
        BList {
            L.forEachIndexed { i, l ->
                LRow(onClick = { EM.go("lesson-ref", p("b" to bi, "u" to k, "l" to i)) }, lead = { Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) { Mg(lv(l), 30.dp) } }) {
                    LiT(EM.t(l[0].str, l[1].str))
                    LiS(EM.T(EM.MASTERY[lv(l)]) + if (cur && i == hereSec) " ·" else "")
                    if (cur && i == hereSec) Tx(EM.t("أنت هنا", "You are here"), style = L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em), color = c.pri)
                }
            }
        }
        Sec(EM.t("اختبارات الوحدة", "Unit tests"))
        BList {
            Li(EM.t("اختبار الوحدة", "Unit test"), sub = EM.t("12–20 سؤالًا · 80% للإتقان", "12–20 questions · 80% to master"), lead = { La("exam") }) { EM.go("unit-test", p("b" to bi, "u" to k)) }
            Li(EM.t("أثبت أنك تعرفها", "Test out"), sub = EM.t("8–12 سؤالًا صعبًا · 90% · مرة كل 24 ساعة", "8–12 hard questions · 90% · once every 24 h"), lead = { La("target") }) { EM.go("testout", p("b" to bi, "u" to k)) }
            if (bac) Li(EM.t("أسئلة الدورات من هذه الوحدة", "Past-paper questions from this unit"), sub = EM.t("مع سلّم التصحيح", "With the mark scheme"), lead = { La("quiz") }) { EM.go("exams") }
        }
        Note(EM.t("الاختبارات تقيس، لا تعاقب: الخطأ يعود إليك في جولة إصلاح.", "Tests measure, they never punish: mistakes return in a fix round."))
        DraftSection(b["id"].str, u["n"].int)
    }
}

private data class Quad(val b: J, val bi: Int, val u: J, val k: Int)

/** a coming unit's art: greyed, with the hourglass badge */
@Composable
private fun SoonArt(b: J, u: J, size: Dp, modifier: Modifier) {
    ArtHero(modifier) {
        Ill(uArtName(b, u), size, Modifier.dimmed(.7f, .6f))
        StateBadge("hourglass", modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 6.dp, end = 6.dp))
    }
}

/* ═══════════ SCR-CUR-03 · Lesson reference card ═══════════ */

private class Mis(val bad: String, val good: String? = null, val goodT: Pair<String, String>? = null, val why: Pair<String, String>)
private class Ref(
    val title: Pair<String, String>, val unit: Pair<String, String>, val art: String, val rule: Pair<String, String>, val f: String,
    val q: String, val steps: List<Pair<Pair<String, String>, String>>, val ex2: Triple<String, String, Pair<String, String>>?,
    val mis: List<Mis>, val tip: Pair<String, String>, val rel: List<Pair<String, String>>,
)

private val REF = mapOf(
    "g9" to Ref(
        A("كسور مختزلة", "Reduced fractions"), A("الوحدة 1 · الأعداد والكسور", "Unit 1 · Numbers & fractions"), "fractions",
        A("لاختزال كسر نقسم بسطه ومقامه على **قاسمهما المشترك الأكبر**. الكسر المختزل لا قاسم مشترك بين حدّيه إلا 1.", "To reduce a fraction, divide top and bottom by their **greatest common divisor**. A reduced fraction has no common factor but 1."),
        "\\frac{a}{b}=\\frac{a\\div d}{b\\div d},\\quad d=\\gcd(a,b)",
        "\\frac{12}{18}",
        listOf(A("قواسم 12", "Divisors of 12") to "1,\\ 2,\\ 3,\\ 4,\\ 6,\\ 12", A("قواسم 18", "Divisors of 18") to "1,\\ 2,\\ 3,\\ 6,\\ 9,\\ 18", A("القاسم المشترك الأكبر 6", "The GCD is 6") to "\\frac{12\\div 6}{18\\div 6}=\\frac{2}{3}"),
        null,
        listOf(
            Mis("\\frac{12}{18}=\\frac{6}{9}", "\\frac{2}{3}", why = A("القيمة صحيحة لكنه ليس مختزلًا: 6 و9 يقبلان القسمة على 3.", "Right value, not reduced: 6 and 9 both divide by 3.")),
            Mis("\\frac{12-6}{18-6}=\\frac{6}{12}", "\\frac{2}{3}", why = A("الاختزال قسمة لا طرح. الطرح يغيّر قيمة الكسر.", "Reducing is dividing, not subtracting. Subtracting changes the value.")),
            Mis("\\frac{12}{18}=\\frac{3}{2}", "\\frac{2}{3}", why = A("الكسر انقلب: 12/18 أصغر من 1.", "The fraction flipped: 12/18 is less than 1.")),
        ),
        A("اختبر سريعًا: إذا كان البسط والمقام زوجيين، فالكسر غير مختزل.", "Quick test: if top and bottom are both even, it is not reduced."),
        listOf(A("القاسم المشترك الأكبر", "Greatest common divisor"), A("جمع الكسور", "Adding fractions"), A("الأعداد العادية", "Rational numbers")),
    ),
    "bac" to Ref(
        A("إزالة عدم التعيين 0/0", "Removing 0/0"), A("الوحدة 2 · التوابع: النهايات والاستمرار", "Unit 2 · Functions: limits & continuity"), "limit",
        A("إذا أعطى التعويض المباشر {b num|0/0} فهي حالة عدم تعيين. نحلّل البسط والمقام، نختصر العامل المشترك \$(x-a)\$، ثم نعوّض.", "If direct substitution gives {b num|0/0}, it is indeterminate. Factor top and bottom, cancel the common factor \$(x-a)\$, then substitute."),
        "\\lim_{x\\to a}\\frac{(x-a)\\,g(x)}{(x-a)\\,h(x)}=\\frac{g(a)}{h(a)}",
        "\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}",
        listOf(A("التعويض يعطي حالة عدم تعيين", "Substitution gives an indeterminate form") to "\\frac{0}{0}", A("نحلّل البسط", "Factor the numerator") to "\\frac{(x-3)(x+3)}{x-3}=x+3,\\ x\\ne 3", A("نعوّض", "Substitute") to "\\lim_{x\\to 3}(x+3)=6"),
        Triple("\\lim_{x\\to 3}\\frac{\\sqrt{x+1}-2}{x-3}", "\\frac{1}{4}", A("مع الجذر: نضرب بالمرافق √(x+1) + 2.", "With a root: multiply by the conjugate √(x+1) + 2.")),
        listOf(
            Mis("\\frac{0}{0}=0", goodT = A("عدم تعيين", "indeterminate"), why = A("0/0 ليست عددًا. هي إشارة إلى أن العمل لم ينتهِ.", "0/0 is not a number; it says the work is not done.")),
            Mis("\\frac{x^{2}-9}{x-3}=\\frac{x^{2}}{x}-3", "x+3", why = A("نختصر العوامل لا الحدود.", "Cancel factors, not terms.")),
            Mis("\\frac{(x-3)(x+3)}{x-3}=x-3", "x+3", why = A("العامل الذي يُختصر هو (x − 3)، فيبقى (x + 3).", "(x − 3) cancels, so (x + 3) remains.")),
        ),
        A("في الامتحان: اكتب «حالة عدم تعيين» صراحة قبل التحليل، فالمصحح يبحث عنها.", "In the exam, write “indeterminate form” before factoring; markers look for it."),
        listOf(A("النهاية عند عدد حقيقي", "Limit at a real number"), A("الاستمرار", "Continuity"), A("المقارب المائل", "Oblique asymptote")),
    ),
)

/** maths struck through like <s> (a 2px bad line through each text row) */
@Composable
private fun StruckM(tex: String, fs: androidx.compose.ui.unit.TextUnit, line: Color, w: Dp = 2.dp) {
    val ys = if ("\\frac" in tex) listOf(.27f, .73f) else listOf(.54f)
    Box(Modifier.drawWithContent {
        drawContent()
        ys.forEach { y -> drawLine(line, Offset(0f, size.height * y), Offset(size.width, size.height * y), w.toPx()) }
    }) { M(tex, size = fs) }
}

@Composable
private fun LessonRefScreen() {
    val c = L3.c
    val R = REF.getValue(EM.st.stage)
    Page(
        EM.T(R.title), acts = { IBtn("bookmark", label = EM.t("احفظ", "Save")) { saveToast(false) } }, footSep = true,
        foot = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ToolBtn { EM.go(if (EM.isBac) "solver" else "calc") }
                Box(Modifier.weight(1f)) { Btn(EM.t("تدرّب على هذا الدرس", "Practise this lesson"), block = true, size = "lg", icon = "play") { EM.go("lesson") } }
            }
        },
    ) {
        Row(Modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).fadeUp(0)) {
                OverlineLn(EM.T(R.unit))
                Tx(EM.T(R.title), style = L3.t.h1)
            }
            Ill(R.art, 88.dp, Modifier.fadeUp(1))
        }
        RuleCard(R)
        Sec(EM.t("مثال محلول", "Worked example"))
        Box(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clay(16.dp).padding(16.dp)) {
            Column(Modifier.fillMaxWidth()) {
                MB(R.q, Modifier.padding(vertical = 8.dp))
                StepsTl(R.steps.map { EM.T(it.first) to it.second })
                R.ex2?.let { (q, a, how) ->
                    Hr(Modifier.padding(vertical = 12.dp))
                    Column {
                        OverlineLn(EM.t("حالة ثانية", "Second case"))
                        Tx(EM.T(how), Modifier.padding(top = 4.dp), style = L3.t.labelS, color = c.ink2)
                    }
                    MB("$q=$a", Modifier.padding(top = 8.dp).padding(vertical = 8.dp), size = L3.t.sz(20f))
                }
            }
        }
        Sec(EM.t("أخطاء شائعة", "Common mistakes"))
        Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            R.mis.forEach { x ->
                Row(Modifier.fillMaxWidth().clay(16.dp).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    ITile("close", tone = "bad", size = "sm", iconSize = 18.dp)
                    Column(Modifier.weight(1f)) {
                        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.align(Alignment.CenterVertically)) { StruckM(x.bad, L3.t.sz(17.6f), c.bad) }
                            // a forward arrow (wrong → right), never a chevron: "‹" reads as "less than" next to maths
                            val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
                            Ic("arrow", Modifier.align(Alignment.CenterVertically).then(if (ltr) Modifier.scale(-1f, 1f) else Modifier), size = 18.dp, color = c.ink3, noflip = true)
                            Box(Modifier.align(Alignment.CenterVertically)) {
                                if (x.goodT != null) Tx(EM.T(x.goodT), style = L3.t.base.copy(fontWeight = FontWeight.W600), color = c.ok)
                                else M(x.good!!, size = L3.t.sz(17.6f), color = c.ok)
                            }
                        }
                        Tx(EM.T(x.why), Modifier.padding(top = 4.dp), style = L3.t.labelS, color = c.ink2)
                    }
                }
            }
        }
        Row(
            Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 16.dp).fillMaxWidth().clip(r(16.dp)).background(c.hintCont)
                .absolutePadding(left = 12.dp, right = 16.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("lightbulb", 56.dp)
            Tx("**${EM.t("نصيحة", "Tip")}:** ${EM.T(R.tip)}", Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.6.em), color = c.onHintCont)
        }
        Sec(EM.t("مهارات مرتبطة", "Related skills"))
        Row(
            Modifier.fillMaxWidth().let { val hs = rememberScrollState(); it.fadeEdges(hs).horizontalScroll(hs) }.padding(horizontal = Sp.gutter, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { R.rel.forEach { Chip(EM.T(it), icon = "mosaic") { EM.go("skillmap") } } }
    }
}

/** the ton icon button of the lesson foot (.lr-tool: padding 0 16 → a 52 circle) */
@Composable
private fun ToolBtn(onClick: () -> Unit) {
    val c = L3.c
    Box(
        Modifier.press(scale = .975f, dy = 1.dp, label = EM.t("أداة", "Tool"), onClick = onClick).size(52.dp).clip(Pill).background(c.priCont)
            .innerShadow(Pill, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1.5).dp), color = Color.Black.copy(alpha = .07f))),
        contentAlignment = Alignment.Center,
    ) { Ic("calc", size = 20.dp, color = c.onPriCont) }
}

/** .lr-rule: the rule on a pri gradient, with a faint octagon in the corner */
@Composable
private fun RuleCard(R: Ref) {
    val c = L3.c
    val sh = r(24.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val oct = remember { octPath() }
    val octCol = mix(c.onPri, .08f)
    Column(
        Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().fadeUp(1)
            .dropShadow(sh, Shadow(radius = 30.dp, spread = (-18).dp, offset = DpOffset(0.dp, 14.dp), color = mix(c.pri, .8f)))
            .clip(sh)
            .drawBehind {
                drawRect(angleBrush(150f, size.width, size.height, 0f to c.pri, 1f to c.pri2))
                val s = 180.dp.toPx()
                val x = if (rtl) -50.dp.toPx() else size.width + 50.dp.toPx() - s
                translate(x, -60.dp.toPx()) {
                    val k = s / 100f
                    scale(k, k, Offset.Zero) { drawPath(OCT_SHARP, octCol) }
                }
            }
            .padding(20.dp),
    ) {
        OverlineLn(EM.t("القاعدة", "The rule"), color = mix(c.onPri, .75f))
        Tx(EM.T(R.rule), Modifier.padding(top = 8.dp), style = L3.t.body.copy(lineHeight = 1.7.em), color = c.onPri)
        Box(Modifier.padding(top = 12.dp).fillMaxWidth().clip(r(12.dp)).background(mix(c.onPri, .10f)).padding(12.dp)) {
            MB(R.f, size = L3.t.sz(22f), color = c.onPri)
        }
    }
}

/** clip-path: polygon(29% 0, 71% 0, 100% 29%, 100% 71%, 71% 100%, 29% 100%, 0 71%, 0 29%) on a 100 box */
private val OCT_SHARP: Path by lazy { Path().apply {
    moveTo(29f, 0f); lineTo(71f, 0f); lineTo(100f, 29f); lineTo(100f, 71f); lineTo(71f, 100f); lineTo(29f, 100f); lineTo(0f, 71f); lineTo(0f, 29f); close()
} }

/** .steps-tl.lr-ex: numbered done steps on a vertical line; each line's maths sits at the start */
@Composable
private fun StepsTl(steps: List<Pair<String, String>>) {
    val c = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(Modifier.fillMaxWidth().drawBehind {
        val x = if (rtl) size.width - 14.dp.toPx() else 14.dp.toPx()
        drawLine(c.line, Offset(x, 14.dp.toPx()), Offset(x, size.height - 14.dp.toPx()), 2.dp.toPx())
    }) {
        Column(Modifier.fillMaxWidth()) {
            steps.forEachIndexed { i, (label, tex) ->
                Box(Modifier.fillMaxWidth().fadeUp(i)) {
                    Column(Modifier.fillMaxWidth().padding(start = 36.dp, top = 8.dp, bottom = 16.dp)) {
                        Box(Modifier.heightIn(min = strutDp()), contentAlignment = Alignment.CenterStart) { Tx(label, style = L3.t.bodyS, color = c.ink2) }
                        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.CenterStart) {
                            M(tex, size = L3.t.sz(21.6f))
                        }
                    }
                    Box(
                        Modifier.padding(top = 8.dp).size(28.dp).clip(CircleShape).background(c.pri).border(2.dp, c.pri, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Plain("${i + 1}", L3.t.num(12f, 700, 1f), c.onPri) }
                }
            }
        }
    }
}

/* ═══════════ SCR-CUR-04 · Coming soon (sheet) ═══════════ */

@Composable
private fun SoonSheet(pp: P) {
    val c = L3.c
    var u: J? = null; var b: J? = null
    if (pp["n"] != null) books().forEach { bk -> units(bk).forEach { x -> if (u == null && x["n"].int == pp.int("n")) { u = x; b = bk } } }
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ArtHero(Modifier.size(150.dp, 136.dp)) {
            val uu = u; val bb = b
            if (uu != null && bb != null) {
                Ill(uArtName(bb, uu), 128.dp, Modifier.dimmed(.7f, .6f))
                StateBadge("hourglass", modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 4.dp, end = 8.dp))
            } else Ill("hourglass", 120.dp)
        }
        Tx(u?.let { EM.T(it) } ?: EM.t("هذه الوحدة قادمة", "This unit is coming"), style = L3.t.h2, align = TextAlign.Center)
        // max-width: 32ch of the paragraph's own font
        val tm = androidx.compose.ui.text.rememberTextMeasurer()
        val chW = with(androidx.compose.ui.platform.LocalDensity.current) { tm.measure("0".repeat(32), L3.t.bodyS).size.width.toDp() }
        Tx(
            EM.t("تصل في تحديث محتوى قادم، مجانًا وعبر ملف تثبّته دون إنترنت. لا شيء هنا يُفتح بالجواهر.", "It arrives in a coming content update, free, via a file you install offline. Nothing here unlocks with gems."),
            Modifier.widthIn(max = chW), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
        )
    }
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Btn(EM.t("حسنًا", "OK"), block = true) { EM.closeTop() }
        Btn(EM.t("ملفات المحتوى", "Content files"), kind = "txt", block = true) { EM.go("files") }
    }
}

/* ═══════════ SCR-CUR-05 · Search ═══════════ */

private class Tool(val id: String, val a: String, val ar: String, val en: String, val k: String, val bac: Boolean = false)
private val TOOLS = listOf(
    Tool("calc", "calculator", "الحاسبة", "Calculator", "حاسبة حساب كسر calculator fraction"),
    Tool("solver", "algebra", "الحلّال خطوة بخطوة", "Step-by-step solver", "حل معادلة حلال solve equation"),
    Tool("graph-lab", "function", "مختبر الرسم", "Graph lab", "رسم منحنى تابع graph curve function"),
    Tool("fn-study", "derivative", "دراسة تابع", "Function study", "دراسة تابع تغيرات نهاية مشتق function study limit derivative", bac = true),
)

private val DIAC = Regex("[ًٌٍَُِّْ]")
private fun norm(s: String) = s.lowercase().replace(DIAC, "").replace(Regex("[أإآ]"), "ا").replace("ة", "ه").replace("ى", "ي")

private fun hlMark(txt: String, q: String, mark: Color): AnnotatedString {
    if (q.isEmpty()) return AnnotatedString(txt)
    val i = norm(txt).indexOf(norm(q))
    if (i < 0 || i > txt.length) return AnnotatedString(txt)
    val e = min(txt.length, i + q.length)
    return buildAnnotatedString {
        append(txt.substring(0, i))
        withStyle(SpanStyle(background = mark)) { append(txt.substring(i, e)) }
        append(txt.substring(e))
    }
}

private class Hit(val kind: Int, val title: String, val sub: String?, val lead: @Composable () -> Unit, val go: String, val p: P)

private fun searchResults(q: String): List<Hit>? {
    val nq = norm(q.trim())
    if (nq.isEmpty()) return null
    val out = mutableListOf<Hit>()
    val lessonsH = mutableListOf<Hit>()
    books().forEachIndexed { bi, b ->
        units(b).forEachIndexed { k, u ->
            if (norm(u["ar"].str + " " + u["en"].str).contains(nq)) {
                val soon = u["soon"].bool
                out += Hit(0, EM.T(u), EM.T(b), { La(uArtName(b, u), dim = soon) }, if (soon) "soon" else "unit", if (soon) p("n" to u["n"].int) else p("b" to bi, "u" to k))
            }
            lessons(u).forEachIndexed { i, l ->
                if (norm(l[0].str + " " + l[1].str).contains(nq)) lessonsH += Hit(
                    1, if (EM.st.lang == "ar") l[0].str else l[1].str, "${EM.t("الوحدة", "Unit")} `${u["n"].int}` · ${EM.T(u)}",
                    { Box(Modifier.width(48.dp), contentAlignment = Alignment.Center) { Mg(lv(l), 26.dp) } }, "lesson-ref", p("b" to bi, "u" to k, "l" to i),
                )
            }
        }
    }
    out += lessonsH
    TOOLS.filter { (!it.bac || EM.isBac) && norm(it.ar + " " + it.en + " " + it.k).contains(nq) }.forEach { x ->
        out += Hit(2, EM.t(x.ar, x.en), null, { La(x.a) }, x.id, emptyMap())
    }
    return out
}

@Composable
private fun SearchScreen(pp: P, state: String) {
    val c = L3.c
    val init = when {
        state == "empty" -> if (EM.isBac) EM.t("مصفوفة", "matrix") else EM.t("تكامل", "integral")
        pp["q"] != null -> pp.str("q")
        else -> extra("searchQ", "")
    }
    var q by remember(state) { mutableStateOf(init) }
    val set: (String) -> Unit = { q = it; EM.st.extra["searchQ"] = it }
    val fr = remember { FocusRequester() }
    var focus by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (!EM.st.static) { delay(350); runCatching { fr.requestFocus() } } }
    Column(Modifier.fillMaxSize()) {
        Row(
            // .top: min-height 56 is border-box (76 with the inset)
            Modifier.fillMaxWidth().background(c.bg).heightIn(min = 56.dp).padding(top = LocalInsets.current.top, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BackBtn()
            BasicTextField(
                q, set, singleLine = true,
                textStyle = L3.t.bodyS.copy(color = c.ink),
                cursorBrush = SolidColor(c.pri),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.weight(1f).padding(end = 8.dp).heightIn(min = 48.dp).clip(Pill)
                    .background(if (focus) c.surface else c.surface2)
                    .then(if (focus) Modifier.border(2.dp, c.pri, Pill) else Modifier)
                    .focusRequester(fr).onFocusChanged { focus = it.isFocused },
                decorationBox = { inner ->
                    Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ic("search", size = 20.dp, color = c.ink3)
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (q.isEmpty()) Tx(EM.t("ابحث عن درس أو وحدة أو أداة", "Search lessons, units or tools"), style = L3.t.bodyS, color = c.ink3, maxLines = 1)
                            inner()
                        }
                    }
                },
            )
        }
        ScrBody(Modifier.weight(1f)) { SearchBody(q, set) }
    }
}

@Composable
private fun ColumnScope.SearchBody(q: String, set: (String) -> Unit) {
    val c = L3.c
    val r = searchResults(q)
    if (r == null) {
        Sec(EM.t("عمليات بحث سابقة", "Recent searches"))
        val recent = if (EM.isBac) (if (EM.st.lang == "ar") listOf("نهاية", "المشتق", "لوغاريتم") else listOf("limit", "derivative", "logarithm"))
        else (if (EM.st.lang == "ar") listOf("كسر", "الجذر", "متطابقات") else listOf("fraction", "root", "identities"))
        FlowRow(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recent.forEach { s -> Chip(s, icon = "history") { set(s) } }
        }
        Sec(EM.t("اقتراحات", "Suggestions"))
        val sug = if (EM.isBac) listOf(
            Triple("function", EM.t("دراسة تابع كاملة", "A full function study"), "fn-study"), Triple("exam", EM.t("دورة 2024 · الجلسة الأولى", "2024 session · first sitting"), "exams"),
            Triple("limit", EM.t("إزالة عدم التعيين", "Removing 0/0"), "lesson-ref"),
        ) else listOf(
            Triple("fractions", EM.t("كسور مختزلة", "Reduced fractions"), "lesson-ref"), Triple("calculator", EM.t("الحاسبة", "Calculator"), "calc"),
            Triple("skillmap", EM.t("خريطة المهارات", "Skill map"), "skillmap"),
        )
        BList { sug.forEach { (a, l, g) -> Li(l, lead = { La(a) }) { EM.go(g) } } }
        Row(
            Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 12.dp).fillMaxWidth().clay(16.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("magnifier", 44.dp)
            Tx(EM.t("ابحث باسم الدرس كما في الكتاب، أو باسم أداة.", "Search by the lesson name as in the book, or by a tool name."), Modifier.weight(1f), style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.5.em), color = c.ink2)
        }
        return
    }
    if (r.isEmpty()) {
        val nq = norm(q)
        val why = if (nq.contains(norm("مصفوف")) || nq.contains("matri")) EM.t("المصفوفات ليست في منهج البكالوريا السوري.", "Matrices are not in the Syrian BAC curriculum.")
        else if ((nq.contains(norm("تكامل")) || nq.contains("integ")) && !EM.isBac) EM.t("التكامل من منهج البكالوريا، لا التاسع.", "Integration is BAC material, not Grade 9.")
        else EM.t("جرّب كلمة أقصر، أو ابحث باسم الدرس كما في الكتاب.", "Try a shorter word, or the lesson name as in the book.")
        EmptyState(
            EM.t("لا نتائج لـ «$q»", "No results for “$q”"), why, art = { ArtHero { Ill("empty-search", 136.dp) } },
            btn = EM.t("امسح البحث", "Clear search"), btnKind = "ton", onBtn = { set("") },
        )
        return
    }
    val mark = c.accCont
    listOf(0 to EM.t("الوحدات", "Units"), 1 to EM.t("الدروس", "Lessons"), 2 to EM.t("الأدوات", "Tools")).forEach { (kind, title) ->
        val hs = r.filter { it.kind == kind }
        if (hs.isNotEmpty()) {
            Sec(title)
            BList {
                hs.forEach { h ->
                    LRow(onClick = { EM.go(h.go, h.p) }, lead = h.lead) {
                        LiTA(hlMark(h.title, q, mark))
                        if (h.sub != null) LiS(h.sub)
                    }
                }
            }
        }
    }
}

/* ═══════════ SCR-CUR-06 · Saved ═══════════ */

private val KIND_ART = mapOf("lesson" to "book", "example" to "notebook", "mistake" to "pencil", "exam" to "exam")
private class Saved(val k: String, val title: Pair<String, String>, val sub: Pair<String, String>? = null, val m: String? = null, val go: String)
private val SAVED = mapOf(
    "g9" to listOf(
        Saved("lesson", A("كسور مختزلة", "Reduced fractions"), A("بطاقة درس · الوحدة 1", "Lesson card · Unit 1"), go = "lesson-ref"),
        Saved("example", A("مثال: اختزال 30/45", "Example: reducing 30/45"), m = "\\frac{30}{45}=\\frac{2}{3}", go = "lesson-ref"),
        Saved("mistake", A("جمع الكسور", "Adding fractions"), m = "\\frac{2}{3}+\\frac{1}{4}=\\frac{11}{12}", go = "mistakes"),
        Saved("lesson", A("الجذر التربيعي لعدد موجب", "Square root of a positive number"), A("بطاقة درس · الوحدة 1", "Lesson card · Unit 1"), go = "lesson-ref"),
    ),
    "bac" to listOf(
        Saved("lesson", A("إزالة عدم التعيين 0/0", "Removing 0/0"), A("بطاقة درس · الوحدة 2", "Lesson card · Unit 2"), go = "lesson-ref"),
        Saved("example", A("مثال: الضرب بالمرافق", "Example: the conjugate"), m = "\\lim_{x\\to 3}\\frac{\\sqrt{x+1}-2}{x-3}=\\frac{1}{4}", go = "lesson-ref"),
        Saved("mistake", A("عدم التعيين 0/0", "Indeterminate 0/0"), m = "\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}=4", go = "mistakes"),
        Saved("exam", A("دورة 2023 · المسألة الثانية", "2023 session · problem 2"), A("دراسة تابع كسري · 60 علامة", "Rational function study · 60 marks"), go = "exams"),
    ),
)
/** the items removed from saved this session (x.gone in the JS), per stage:index */
private val gone = mutableStateMapOf<String, Boolean>()

@Composable
private fun SavedScreen(state: String) {
    val c = L3.c
    val stage = EM.st.stage
    val src = SAVED.getValue(stage)
    val items = if (state == "empty") emptyList() else src.filterIndexed { i, _ -> gone["$stage:$i"] != true }
    val f = extra("savedF", "all")
    Page(EM.t("المحفوظات", "Saved")) {
        if (items.isEmpty()) {
            EmptyState(
                EM.t("لا شيء محفوظ بعد", "Nothing saved yet"), EM.t("اضغط رمز الحفظ في أي درس أو مثال أو خطأ لتجده هنا.", "Tap the save icon on any lesson, example or mistake to find it here."),
                art = { ArtHero { Ill("empty-notebook", 136.dp) } }, btn = EM.t("تصفّح المنهج", "Browse the curriculum"), btnKind = "ton", onBtn = { EM.tab("learn") },
            )
            return@Page
        }
        val kinds = listOf("all" to EM.t("الكل", "All"), "lesson" to EM.t("دروس", "Lessons"), "example" to EM.t("أمثلة", "Examples"), "mistake" to EM.t("أخطاء", "Mistakes")) +
            (if (EM.isBac) listOf("exam" to EM.t("دورات", "Papers")) else emptyList())
        val list = items.filter { f == "all" || it.k == f }
        Chips(kinds.map { (k, l) -> ChipItem(k, l, count = if (k == "all") items.size else items.count { it.k == k }) }, f) { EM.st.extra["savedF"] = it }
        BList(Modifier.padding(top = 2.dp)) {
            if (list.isEmpty()) LRow(chev = false) { LiS(EM.t("لا عناصر من هذا النوع.", "No items of this kind.")) }
            list.forEachIndexed { n, x ->
                val idx = src.indexOf(x)
                Box(Modifier.fadeUp(n)) {
                    LRow(chev = false, end = {
                        IBtn("bookmark", label = EM.t("أزل من المحفوظات", "Remove from saved")) {
                            gone["$stage:$idx"] = true
                            EM.toast(EM.t("أُزيل من المحفوظات", "Removed from saved"), icon = "bookmark", actionLabel = EM.t("تراجع", "Undo")) { gone.remove("$stage:$idx") }
                        }
                    }) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).press(scale = 1f) { EM.go(x.go) },
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            La(KIND_ART.getValue(x.k))
                            Column(Modifier.weight(1f)) {
                                LiT(EM.T(x.title))
                                if (x.m != null) Box(Modifier.padding(top = 2.dp)) { M(x.m, size = L3.t.sz(17.6f)) } else LiS(EM.T(x.sub))
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ═══════════ SCR-CUR-07 · Offline content files ═══════════ */

private class Pack(val ext: String, val a: String, val n: Pair<String, String>, val v: String, val mb: Int)
private fun packs() = if (EM.isBac) listOf(
    Pack("BAC", "books", A("منهج البكالوريا العلمي 2023–2024", "Scientific BAC curriculum 2023–24"), "1.3", 24),
    Pack("EXM", "exam", A("أسئلة الدورات 2019–2024", "Past papers 2019–2024"), "1.1", 42),
    Pack("FIG", "geoset", A("الرسوم والأشكال", "Figures & graphs"), "1.0", 6),
) else listOf(
    Pack("G9", "books", A("منهج التاسع 2025–2026", "Grade 9 curriculum 2025–26"), "1.3", 18),
    Pack("GAM", "gamepad", A("ألعاب التاسع", "Grade 9 games"), "1.0", 9),
    Pack("FIG", "geoset", A("الرسوم والأشكال", "Figures & graphs"), "1.0", 6),
)

private fun pick() = EM.toast(EM.t("يفتح منتقي الملفات في النظام…", "Opening the system file picker…"), icon = "folder")

@Composable
private fun FilesIntro() {
    Row(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Ill("backpack", 76.dp)
        Tx(
            EM.t("المحتوى يصل في ملفات تثبّتها من جهازك، من صديق أو من المدرسة، دون أي تنزيل من الإنترنت.", "Content comes as files you install from your phone, from a friend or school, with no download from the internet."),
            Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.6.em), color = L3.c.ink2,
        )
    }
}

@Composable
private fun FilesScreen(state: String) {
    val c = L3.c
    val title = EM.t("ملفات المحتوى", "Content files")
    val pickBtn: @Composable ColumnScope.() -> Unit = { Btn(EM.t("ثبّت ملف محتوى", "Install a content file"), block = true, size = "lg", icon = "folder") { pick() } }
    when (state) {
        "empty" -> Page(title, foot = pickBtn) {
            FilesIntro()
            EmptyState(
                EM.t("لا توجد ملفات محتوى", "No content files"), EM.t("اختر ملفًا ينتهي بـ ⁦.enpack⁩ لتثبيته.", "Choose a file ending in .enpack to install it."),
                art = { ArtHero { Ill("empty-box", 128.dp) } },
            )
        }
        "error" -> Page(title) {
            EmptyState(
                EM.t("تعذّر تثبيت الملف", "The file couldn't be installed"), EM.t("توقيع الملف غير صالح أو أنه ناقص. المحتوى المثبّت سابقًا لم يتأثر.", "The file's signature is invalid or it is incomplete. Installed content is unaffected."),
                art = { ArtHero { Ill("shield", 128.dp); StateBadge("close", bad = true, modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 6.dp, end = 6.dp)) } },
                btn = EM.t("اختر ملفًا آخر", "Choose another file"), btnIcon = "folder", onBtn = { pick() },
                btn2 = EM.t("عودة", "Back"), onBtn2 = { EM.retry() },
            )
        }
        "offline" -> Page(title, foot = {
            Btn(EM.t("حدّد مكان الملفات", "Locate the files"), block = true, size = "lg", icon = "folder") { pick() }
            Btn(EM.t("تجاهل الآن", "Ignore for now"), kind = "txt", block = true) { EM.back() }
        }) {
            EmptyState(
                EM.t("لم نجد ملفات المحتوى", "Content files not found"), EM.t("ربما نُقلت أو أُزيلت بطاقة الذاكرة. الدروس المثبّتة داخل التطبيق ما زالت تعمل.", "They may have moved, or the memory card was removed. Lessons installed inside the app still work."),
                art = { ArtHero { Ill("empty-search", 120.dp) } },
            )
            Sec(EM.t("ملفات مفقودة", "Missing files"))
            BList {
                packs().drop(1).forEach { x ->
                    Li(EM.T(x.n), sub = EM.t("غير موجود في مكانه", "Not in its place"), lead = { La(x.a, dim = true, xb = x.ext) }, chev = false, end = { Ic("alert", size = 20.dp, color = c.bad) })
                }
            }
        }
        else -> {
            val ps = packs()
            val used = ps.sumOf { it.mb }
            val cols = listOf(c.pri, c.acc, c.hint)
            Page(title, acts = { IBtn("refresh", label = EM.t("افحص الملفات", "Check files")) { EM.toast(EM.t("فُحصت 3 ملفات: كلها سليمة", "Checked 3 files: all OK"), icon = "shieldcheck") } }, foot = pickBtn) {
                FilesIntro()
                // .card.lr-store mt4: the screen CSS `.lr-store { margin: 0 gutter }` comes later and drops the mt4
                Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clay(16.dp).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Tx(EM.t("المساحة على الجهاز", "Space on device"), style = L3.t.label)
                        Plain("`$used` MB / `3.2` GB ${EM.t("متاحة", "free")}", L3.t.labelS, c.ink2)
                    }
                    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(10.dp).clip(r(5.dp)).background(c.surface3), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            ps.forEachIndexed { i, x -> Box(Modifier.weight(x.mb.toFloat() / used).fillMaxHeight().background(cols[i])) }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ps.forEachIndexed { i, x ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(r(2.dp)).background(cols[i]))
                                Tx(x.ext, style = L3.t.micro, color = c.ink2)
                                Plain(x.mb.toString(), L3.t.micro.copy(fontFamily = L3.f.latin, fontFeatureSettings = "tnum"), c.ink2)
                                Tx("MB", style = L3.t.micro, color = c.ink2)
                            }
                        }
                    }
                }
                Sec(EM.t("مثبّت على الجهاز", "Installed on this device"))
                BList {
                    ps.forEach { x ->
                        Li(
                            EM.T(x.n), sub = "${EM.t("الإصدار", "Version")} `${x.v}` · `${x.mb}` MB", lead = { La(x.a, xb = x.ext) }, chev = false,
                            end = { Tag(EM.t("سليم", "OK"), "ok", "check") },
                        )
                    }
                }
                Banner("info", EM.t("تحديث جديد؟ ثبّت الملف الأحدث فوق القديم، ويبقى تقدّمك كما هو.", "A new update? Install the newer file over the old one; your progress stays."), Modifier.padding(horizontal = Sp.gutter).padding(top = 16.dp))
            }
        }
    }
}

/* ═══════════ registration ═══════════ */

/** registers the screens of js/screens/learn.js */
fun registerLearn() {
    EM.reg(ScreenDef("cur", "learn", "المنهج", "Curriculum", tab = "learn", nav = true, states = listOf("default", "loading", "empty", "error"), ownLoading = true, ownError = true) { _, c -> CurScreen(c.state) })
    EM.reg(ScreenDef("unit", "learn", "تفاصيل الوحدة", "Unit detail", tab = "learn") { p, _ -> UnitScreen(p) })
    EM.reg(ScreenDef("draft-lesson", "learn", "أسئلة مسودة", "Draft questions", tab = "learn") { p, _ -> DraftLessonScreen(p) })
    EM.reg(ScreenDef("lesson-ref", "learn", "بطاقة الدرس", "Lesson reference", tab = "learn") { _, _ -> LessonRefScreen() })
    EM.reg(ScreenDef("soon", "learn", "وحدة قادمة", "Coming soon", overlay = true, base = "cur") { p, _ -> SoonSheet(p) })
    EM.reg(ScreenDef("search", "learn", "البحث", "Search", tab = "learn", states = listOf("default", "empty")) { p, c -> SearchScreen(p, c.state) })
    EM.reg(ScreenDef("saved", "learn", "المحفوظات", "Saved", tab = "learn", states = listOf("default", "empty")) { _, c -> SavedScreen(c.state) })
    EM.reg(ScreenDef("files", "learn", "ملفات المحتوى", "Content files", tab = "learn", states = listOf("default", "empty", "error", "offline"), ownError = true) { _, c -> FilesScreen(c.state) })
}
