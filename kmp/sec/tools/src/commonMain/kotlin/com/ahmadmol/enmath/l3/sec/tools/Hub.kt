package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.BigTitle
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.ChipItem
import com.ahmadmol.enmath.l3.ui.Chips
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r

/* ═══════════ 1 · the Tools tab (SCR-TLS-01) ═══════════ */

internal fun regHub() = EM.reg(
    ScreenDef("tools", "tools", "الأدوات", "Tools", tab = "tools", nav = true, states = listOf("default", "disabled")) { _, c ->
        ToolsTab(c.state == "disabled")
    },
)

@Composable
private fun ToolsTab(locked: Boolean) {
    val bac = EM.isBac
    val stage = EM.st.stage
    Column(Modifier.fillMaxSize()) {
        ScrBody(Modifier.weight(1f), top = true) {
            BigTitle(t("الأدوات", "Tools"), t("تعمل كلها على جهازك، دون إنترنت.", "All of them run on your device, offline."))
            if (locked) LockBar(bac)
            Hero(locked, bac)
            Sec(t("كل الأدوات", "All tools"))
            Bento(locked, bac)
            Row(Modifier.padding(horizontal = 20.dp).padding(top = 12.dp).fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Util("keypad", "symbols", t("لوحة المفاتيح الرياضية", "The math keypad"), t("لوحة واحدة في كل التطبيق", "One keypad across the app"), locked)
                Util("tool-history", "chart", t("السجل", "History"), t("حساباتك ومعادلاتك الأخيرة", "Your recent calculations and equations"), false)
            }
            val hist = if (ToolsData.cleared[stage] == true) emptyList() else ToolsData.history.getValue(stage).take(2)
            if (hist.isNotEmpty()) {
                Sec(t("آخر ما استخدمته", "Recently used"), link = t("الكل", "All")) { EM.go("tool-history") }
                LiList { hist.forEach { HistLi(it) } }
            }
            Safe()
        }
    }
}

/** .tl-lockbar: tools are locked while a test runs */
@Composable
private fun LockBar(bac: Boolean) {
    val c = L3.c
    Row(
        Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp).fillMaxWidth().enter("fade-up", Mo.md).clip(r(16.dp)).background(c.accCont).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Ic("lock", size = 24.dp, color = c.onAccCont)
        Column(Modifier.weight(1f)) {
            Txt(if (bac) t("امتحان تجريبي جارٍ", "A mock exam is running") else t("اختبار الوحدة جارٍ", "A unit test is running"), L3.t.base.copy(fontWeight = FontWeight.W600), color = c.onAccCont)
            Txt(
                t("الأدوات مقفلة حتى تسلّم، لتعكس النتيجة ما تعرفه أنت. تُفتح وحدها بعد التسليم.", "Tools stay locked until you submit, so the result shows what you know. They unlock on their own afterwards."),
                L3.t.labelS.copy(lineHeight = 1.5.em), color = c.onAccCont, modifier = Modifier.padding(top = 2.dp),
            )
            Box(Modifier.padding(top = 12.dp)) {
                Btn(if (bac) t("عودة إلى الامتحان", "Back to the exam") else t("عودة إلى الاختبار", "Back to the test"), kind = "ink", size = "sm", icon = "arrow") { EM.go(if (EM.isBac) "exam" else "quiz") }
            }
        }
    }
}

/** .tl-hero: the signature tool of the stage */
@Composable
private fun Hero(locked: Boolean, bac: Boolean) {
    val c = L3.c
    val go = if (bac) "fn-study" else "solver"
    val icon = if (bac) "fx" else "steps"
    val art = if (bac) "derivative" else "lightbulb"
    val ov = if (bac) t("دراسة تابع", "Function study") else t("حل خطوة بخطوة", "Step-by-step solver")
    val h = if (bac) t("ادرس أي تابع بالترتيب الذي يطلبه الامتحان", "Study a function in the order the exam expects") else t("اكتب معادلتك وافهم سبب كل خطوة", "Type your equation and see why each step works")
    val tex = if (bac) "f(x)=x-1+\\frac{4}{x+1}" else DEFAULT_TEX.getValue("g9")
    val cta = if (bac) t("ابدأ الدراسة", "Start the study") else t("افتح المحلّل", "Open the solver")
    val sh = r(24.dp)
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth()
            .press(enabled = !locked, scale = .985f) { EM.go(go) }
            .alpha(if (locked) .5f else 1f)
            .dropShadow(sh, Shadow(radius = 34.dp, spread = (-18).dp, offset = DpOffset(0.dp, 18.dp), color = mix(c.pri, .85f)))
            .clip(sh)
            .grad(150f, 0f to c.pri, 1f to c.pri2)
            .drawBehind {
                // radial-gradient(120% 90% at 0% 0%, on-pri 16%, transparent 55%)
                val rx = size.width * 1.2f; val ry = size.height * .9f
                withTransform({ scale(1f, ry / rx, Offset.Zero) }) {
                    drawCircle(Brush.radialGradient(0f to mix(c.onPri, .16f), .55f to Color.Transparent, center = Offset.Zero, radius = rx), rx, Offset.Zero)
                }
            }
            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = .2f))),
    ) {
        Art(art, 108, Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 2.dp))
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(Modifier.padding(end = 100.dp).alpha(.78f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Ic(icon, size = 16.dp, color = c.onPri)
                Txt(ov, L3.t.overline.copy(lineHeight = 1.55.em), color = c.onPri)
            }
            Txt(h, L3.t.h2.copy(fontFamily = L3.f.display, fontWeight = FontWeight.W600, lineHeight = 1.35.em), color = c.onPri, modifier = Modifier.padding(top = 6.dp, end = 100.dp))
            Box(
                Modifier.padding(top = 16.dp).fillMaxWidth().clip(r(12.dp)).background(mix(c.onPri, .13f)).border(1.dp, mix(c.onPri, .18f), r(12.dp)).padding(13.dp),
                contentAlignment = Alignment.Center,
            ) { M(tex, size = L3.t.sz(22.4f), color = c.onPri) }
            Row(
                Modifier.padding(top = 16.dp)
                    .dropShadow(Pill, Shadow(radius = 16.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = Color.Black.copy(alpha = .45f)))
                    .heightIn(min = 44.dp).clip(Pill).background(c.onPri).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                if (locked) Ic("lock", size = 18.dp, color = c.pri)
                Txt(cta, L3.t.labelS.copy(fontWeight = FontWeight.W600), color = c.pri)
                if (!locked) Ic("chevF", size = 18.dp, color = c.pri)
            }
        }
    }
}

private class ToolCardDef(val go: String, val art: String, val tile: String, val title: String, val sub: String, val pv: @Composable () -> Unit, val wide: Boolean = false)

/** a bento of tools: wide · two · wide, each with its own 3D object */
@Composable
private fun Bento(locked: Boolean, bac: Boolean) {
    val calcSub = t("ناتج دقيق أو عشري", "Exact or decimal result")
    val cards = if (bac) listOf(
        ToolCardDef("solver", "magnifier", "acc", t("حل خطوة بخطوة", "Step-by-step solver"), t("مع سبب كل خطوة", "With the reason for each step"), { PvM("2x^{2}-5x+3=0") }, true),
        ToolCardDef("calc", "calculator", "", t("الآلة الحاسبة", "Calculator"), calcSub, { PvM("\\sqrt{8}=2\\sqrt{2}") }),
        ToolCardDef("check-work", "notebook", "hint", t("تحقّق من حلّي", "Check my work"), t("أجد السطر الذي تغيّر فيه الحل", "I find the line where it went wrong"), { PvM("3x-2x=5-6") }),
        ToolCardDef("graph-lab", "function", "ok", t("مختبر الرسم", "Graph lab"), t("مقاربات ومماسات", "Asymptotes and tangents"), { Spark("M2 4 C18 22 30 22 38 14 S60 2 78 6") }, true),
    ) else listOf(
        ToolCardDef("calc", "calculator", "", t("الآلة الحاسبة", "Calculator"), calcSub, { PvM("\\frac{3}{8}=0.375") }, true),
        ToolCardDef("check-work", "notebook", "hint", t("تحقّق من حلّي", "Check my work"), t("أجد السطر الذي تغيّر فيه الحل", "I find the line where it went wrong"), { PvM("3x-2x=5-6") }),
        ToolCardDef("graph-lab", "function", "ok", t("مختبر الرسم", "Graph lab"), t("حتى 3 توابع معًا", "Up to 3 functions at once"), { Spark("M2 20 L78 4") }),
        ToolCardDef("models", "fractions", "gold", t("الكسور ومستقيم الأعداد", "Fractions & number line"), t("شاهد الكسر قبل أن تحسبه", "See a fraction before you compute it"), { PvM("\\frac{3}{4}=\\frac{6}{8}") }, true),
    )
    val large = EM.st.fs >= 1.3f
    Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (large) cards.forEachIndexed { i, d -> ToolCard(d, locked, i, Modifier.fillMaxWidth(), stretch = false) }
        else {
            ToolCard(cards[0], locked, 0, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCard(cards[1], locked, 1, Modifier.weight(1f).fillMaxHeight())
                ToolCard(cards[2], locked, 2, Modifier.weight(1f).fillMaxHeight())
            }
            ToolCard(cards[3], locked, 3, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PvM(tex: String) = M(tex, size = L3.t.sz(16f), color = L3.c.ink2)

/** the little sparkline preview (80 × 24, --curve) */
@Composable
private fun Spark(d: String) {
    val c = L3.c
    val path = androidx.compose.runtime.remember(d) { PathParser().parsePathString(d).toPath() }
    Canvas(Modifier.size(80.dp, 24.dp)) {
        withTransform({ scale(size.width / 80f, size.height / 24f, Offset.Zero) }) {
            drawPath(path, c.curve, style = Stroke(2.2f, cap = StrokeCap.Round))
        }
    }
}

/** .tl-tool: one tool of the bento */
@Composable
private fun ToolCard(d: ToolCardDef, locked: Boolean, idx: Int, modifier: Modifier, stretch: Boolean = true) {
    val c = L3.c
    val sh = r(24.dp)
    val tc = when (d.tile) { "acc" -> c.acc; "hint" -> c.hint; "ok" -> c.ok; "gold" -> c.gold; else -> c.pri }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier.enter("fade-up", Mo.lg, delay = idx * 40, key = "tl$idx")
            // locked cards stay opaque: the stagger animation (fill both) overrides .tl-tool[disabled] { opacity: .5 } in the site
            .press(enabled = !locked, scale = .97f) { EM.go(d.go) }
            .elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface)
            .drawBehind {
                // ::before: a soft tinted light at the top start corner
                val rr = 75f * density
                val cx = if (rtl) size.width + 40f * density - rr else -40f * density + rr
                val cy = -56f * density + rr
                drawCircle(Brush.radialGradient(listOf(mix(tc, .2f), Color.Transparent), center = Offset(cx, cy), radius = rr), rr, Offset(cx, cy))
            }
            .border(1.dp, c.line, sh),
    ) {
        if (d.wide) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardTexts(d)
                    Pv(d, tc, Modifier)
                }
                Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) { Art(d.art, 92) }
            }
        } else {
            Column(Modifier.fillMaxWidth().then(if (stretch) Modifier.fillMaxHeight() else Modifier).padding(start = 17.dp, end = 17.dp, top = 13.dp, bottom = 17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(76.dp).offset(x = (-6).dp), contentAlignment = Alignment.Center) { Art(d.art, 76) }
                Column(Modifier.fillMaxWidth().then(if (stretch) Modifier.weight(1f) else Modifier), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardTexts(d)
                    if (stretch) Spacer(Modifier.weight(1f))
                    Pv(d, tc, Modifier.fillMaxWidth())
                }
            }
        }
        if (locked) Ic("lock", Modifier.align(Alignment.TopEnd).padding(top = 13.dp, end = 13.dp), size = 18.dp, color = c.ink3)
    }
}

@Composable
private fun CardTexts(d: ToolCardDef) {
    Column {
        Txt(d.title, L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.35.em))
        Txt(d.sub, L3.t.micro.copy(lineHeight = 1.45.em), color = L3.c.ink2, modifier = Modifier.padding(top = 2.dp))
    }
}

/** .tl-pv: the live preview pill */
@Composable
private fun Pv(d: ToolCardDef, tc: Color, modifier: Modifier) {
    val c = L3.c
    Box(modifier.clip(Pill).background(mix(tc, .09f, c.surface2)).padding(horizontal = 10.dp, vertical = 4.dp), contentAlignment = Alignment.Center) { d.pv() }
}

/** .tl-ut: a utility tile */
@Composable
private fun RowScope.Util(go: String, art: String, title: String, sub: String, locked: Boolean) {
    val c = L3.c
    val sh = r(16.dp)
    Row(
        Modifier.weight(1f).fillMaxHeight().press(enabled = !locked, scale = .97f) { EM.go(go) }.alpha(if (locked) .5f else 1f)
            .elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
            .heightIn(min = 64.dp).padding(horizontal = 13.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Art(art, 44) }
        Column(Modifier.weight(1f)) {
            Txt(title, L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.3.em))
            Txt(sub, L3.t.micro.copy(lineHeight = 1.35.em), color = c.ink2, modifier = Modifier.padding(top = 1.dp))
        }
    }
}

/** .tl-safe */
@Composable
private fun Safe() {
    val c = L3.c
    Row(
        Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp).fillMaxWidth().clip(r(16.dp)).background(c.surface2).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Art("shield", 52)
        Column(Modifier.weight(1f)) {
            Txt(t("أثناء الاختبارات تُقفل الأدوات", "Tools lock during tests"), L3.t.bodyS.copy(fontWeight = FontWeight.W600))
            Txt(t("في الاختبارات القصيرة واختبارات الوحدة والامتحانات التجريبية، لتبقى النتيجة صادقة.", "In quizzes, unit tests and mock exams, so results stay honest."), L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.5.em), color = c.ink2, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** one history row (histLi) */
@Composable
internal fun HistLi(h: Hist) {
    val (icon, tile) = H_IC.getValue(h.kind)
    val sub = if (h.resTex != null) "${t("الناتج", "Result")} \$${h.resTex}\$" else T(h.resTxt)
    Li("\$${h.tex}\$", sub = sub, icon = icon, tile = tile, sm = true, end = { Tx("`${h.time}`") }, onClick = { EM.go(h.go, h.p) })
}

/* ═══════════ 11 · history (SCR-TLS-10) ═══════════ */

private var histFilter by mutableStateOf("all")

internal fun regHistory() = EM.reg(
    ScreenDef("tool-history", "tools", "سجل الأدوات", "Tools history", tab = "tools", states = listOf("default", "empty")) { _, c ->
        History(c.state == "empty" || ToolsData.cleared[EM.st.stage] == true)
    },
)

@Composable
private fun History(empty: Boolean) {
    val c = L3.c
    val stage = EM.st.stage
    if (empty) {
        Page(t("السجل", "History")) {
            EmptyState(
                t("لا شيء في السجل بعد", "Nothing in the history yet"),
                t("حساباتك ومعادلاتك ورسومك تظهر هنا، وتبقى على جهازك فقط.", "Your calculations, equations and graphs appear here, and stay on your device only."),
                art = { ArtHero("empty-box", 140) },
                btn = t("افتح الآلة الحاسبة", "Open the calculator"), btnIcon = "calc", onBtn = { EM.go("calc") },
                btn2 = t("حل معادلة", "Solve an equation"), onBtn2 = { EM.go("solver") },
            )
        }
        return
    }
    val f = mapOf("all" to null, "calc" to listOf("calc"), "solve" to listOf("solve", "check", "study"), "graph" to listOf("graph"))
    val items = ToolsData.history.getValue(stage).filter { h -> f[histFilter]?.contains(h.kind) ?: true }
    val days = items.map { it.day }.distinct()
    Page(
        t("السجل", "History"),
        acts = { IBtn("trash", label = t("امسح السجل", "Clear history")) { clearDialog() } },
    ) {
        Chips(
            listOf(
                ChipItem("all", t("الكل", "All")), ChipItem("calc", t("حسابات", "Calculations"), "calc"),
                ChipItem("solve", t("معادلات", "Equations"), "steps"), ChipItem("graph", t("رسوم", "Graphs"), "graph"),
            ),
            histFilter,
        ) { histFilter = it }
        if (days.isNotEmpty()) days.forEach { d ->
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Txt(dayTxt(d), L3.t.labelS.copy(fontWeight = FontWeight.W600), color = c.ink3)
                Box(Modifier.weight(1f).height(1.dp).background(c.line))
            }
            LiList { items.filter { it.day == d }.forEach { HistLi(it) } }
        } else Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)) { Banner("info", t("لا عناصر من هذا النوع.", "No items of this kind.")) }
        Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Ic("shield", size = 16.dp, color = c.ink3)
            Txt(t("السجل محفوظ على جهازك فقط.", "The history stays on your device only."), L3.t.micro, color = c.ink3)
        }
    }
}

private fun clearDialog() = EM.dialog(
    t("امسح السجل؟", "Clear the history?"),
    t("يُحذف السجل من هذا الجهاز ولا يمكن التراجع. تقدّمك في الدروس لا يتأثر.", "The history is deleted from this device and cannot be undone. Your lesson progress is not affected."),
    icon = "trash", tone = "bad",
    actions = listOf(
        DlgAction(t("إلغاء", "Cancel")),
        DlgAction(t("امسح", "Clear"), "danger", act = {
            ToolsData.cleared[EM.st.stage] = true
            EM.refresh()
            EM.toast(t("مُسح السجل", "History cleared"), icon = "check")
        }),
    ),
)
