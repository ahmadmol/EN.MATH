package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.HlStyle
import com.ahmadmol.enmath.l3.math.LocalHl
import com.ahmadmol.enmath.l3.math.MField
import com.ahmadmol.enmath.l3.math.MFieldView
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.TopBar
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r

/* ═══════════ 6 · check my work (SCR-TLS-06) ═══════════ */

private class SLine(val m: String, val s: String, val fix: String? = null)
/** the broken line marks the exact term that diverged (\hl), and «fix» is that line as it should read */
private val SAMPLE_PROBLEM = "3(x-2)=2x+5"
/** `.tl-note .m .hl:has(> .mo.u:first-child) { margin-left: .26em }`: a marked signed term keeps a binary operator's gap (\\; ≈ .25em) */
private val SAMPLE = listOf(SLine("3x-6=2x+5", "ok"), SLine("3x-2x=5\\;\\hl{-6}", "bad", "3x-2x=5\\;\\hl{+6}"), SLine("x=-1", "after"))

internal fun regCheck() = EM.reg(ScreenDef("check-work", "tools", "تحقّق من حلّي", "Check my work", tab = "tools") { p, _ -> if (p["mode"] == "new") CheckNew() else CheckSample() })

@Composable
private fun CheckSample() {
    val c = L3.c
    Page(
        t("تحقّق من حلّي", "Check my work"),
        footSep = true,
        foot = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { Btn(t("تحقّق من حل آخر", "Check another solution"), icon = "plus", block = true) { EM.go("check-work", p("mode" to "new")) } }
                Btn(null, kind = "out", icon = "bookmark") { EM.toast(t("أُضيف إلى دفتر الأخطاء، وسيعود بصيغة جديدة", "Added to the notebook; it returns as a new variant"), icon = "bookmark") }
            }
        },
    ) {
        ProbCard(t("المسألة", "Problem"), SAMPLE_PROBLEM, tag = { Tag(t("3 أسطر", "3 lines"), "line") }, art = { Art("notebook", 68) })
        Sec(t("حلّك", "Your working"))
        Note {
            SAMPLE.forEachIndexed { i, l ->
                Ln(i, l.s, i > 0 && SAMPLE[i - 1].s != "bad") {
                    MxCell(l.m, Modifier.weight(1f))
                    when (l.s) { "ok" -> St("ok"); "bad" -> St("bad"); else -> Box(Modifier.size(28.dp)) }
                }
                if (l.s == "bad") Callout {
                    Tx("**${t("هنا تغيّر الحل.", "This is where it changed.")}** ${t("عند نقل \$-6\$ إلى الطرف الآخر يجب أن تصبح \$+6\$.", "Moving \$-6\$ to the other side should make it \$+6\$.")}", style = L3.t.bodyS.copy(lineHeight = 1.6.em), color = c.onBadCont)
                    if (l.fix != null) FixLine(l.fix)
                }
            }
        }
        Txt(t("السطر 3 مبني على السطر 2، لذلك لم أفحصه.", "Line 3 builds on line 2, so it was not checked."), L3.t.micro, color = c.ink3, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp))
        Sec(t("التصحيح من السطر 2", "Corrected from line 2"))
        Box(Modifier.padding(horizontal = 20.dp)) {
            Timeline {
                FixStep({ m -> StepNum("2", true, m) }, t("نقل الحدود", "Moving terms"), "pri", listOf("3x-2x=5\\;\\hl{+6}"))
                FixStep({ m -> StepNum("3", true, m) }, t("تبسيط", "Simplify"), "pri", listOf("x=\\hl{11}"))
                FixStep({ m -> StepN(true, m) { Ic("check", size = 16.dp, color = L3.c.onPri) } }, t("التحقق", "Check"), "ok", listOf("3(11-2)=27", "2\\times 11+5=27"))
            }
        }
        Box(Modifier.padding(horizontal = 20.dp)) {
            LiList(bare = true) {
                Li(t("تدرّب على نقل الحدود", "Practise moving terms"), sub = t("محطة قصيرة من 4 أسئلة", "A short 4-question station"), icon = "book", tile = "acc", sm = true, onClick = { EM.go("lesson") })
            }
        }
    }
}

/** a done step of the corrected working (tag + slate) */
@Composable
private fun FixStep(n: @Composable (Modifier) -> Unit, rule: String, cls: String, texs: List<String>) {
    val c = L3.c
    val bac = EM.isBac
    val sh = r(if (bac) 14.dp else 16.dp)
    RailStep(13.dp, n, Modifier.padding(bottom = if (bac) 8.dp else 12.dp).enter("fade-up", Mo.md)) {
        Column(
            Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
                .padding(start = 17.dp, end = 17.dp, top = if (bac) 9.dp else 13.dp, bottom = 5.dp),
        ) {
            // the tag is an inline-flex in a 1.55 line box (25.3 tall at bac): 1.3 above it
            Tag(rule, cls, modifier = Modifier.padding(top = 1.3.dp))
            CompositionLocalProvider(LocalHl provides HlStyle(c.accCont, c.onAccCont, 3.dp, 6.dp)) { Slate(texs) }
        }
    }
}

/** .tl-note: a notebook page, one solution line per row, a red margin rule near the start */
@Composable
private fun Note(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    val sh = r(24.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface)
            .drawBehind {
                val x = 44f * density; val w = 1.5f * density
                drawRect(mix(c.bad, .24f), Offset(if (rtl) size.width - x - w else x, 0f), Size(w, size.height))
            }
            .border(1.dp, c.line, sh).padding(1.dp),
    ) { CompositionLocalProvider(LocalHl provides HlStyle(c.accCont, c.onAccCont, 3.dp, 6.dp)) { content() } }
}

/** .tl-ln: one line of the notebook */
@Composable
private fun Ln(i: Int, cls: String, sep: Boolean, content: @Composable RowScope.() -> Unit) {
    val c = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var m = Modifier.fillMaxWidth()
    if (sep) m = m.dashLine(c.line)
    if (cls == "bad") m = m.shake(Unit, 420, 500, onShow = true).background(c.badCont).drawBehind {
        val w = 4f * density
        drawRect(c.bad, Offset(if (rtl) size.width - w else 0f, 0f), Size(w, size.height))
    }
    if (cls == "after") m = m.alpha(.5f)
    // .tl-ln.bad .m .hl: a bad-tinted mark, bad text, an inset 2 px bad underline
    val hs = if (cls == "bad") HlStyle(mix(c.bad, .16f), c.bad, 3.dp, 5.dp, c.bad) else LocalHl.current
    Row(m.heightIn(min = 58.dp).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Txt("${i + 1}", L3.t.num(12f, 600, 1f), color = c.ink3, modifier = Modifier.width(16.dp), align = TextAlign.Center)
        CompositionLocalProvider(LocalHl provides hs) { content() }
    }
}

@Composable
private fun MxCell(tex: String, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) { M(tex, size = L3.t.sz(19.52f)) }
}

/** .st: the line's verdict */
@Composable
private fun St(kind: String) {
    val c = L3.c
    var m = Modifier.size(28.dp)
    if (kind == "ok") m = m.dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = mix(c.ok, .12f)))
    if (kind == "bad") m = m.enter("tl-pop", 400, 400, Mo.spring2)
    val (bg, fg, icon) = when (kind) {
        "ok" -> Triple(c.okCont, c.ok, "check")
        "bad" -> Triple(c.bad, c.surface, "alert")
        else -> Triple(c.hintCont, c.hint, "info")
    }
    Box(m.clip(CircleShape).background(bg), contentAlignment = Alignment.Center) { Ic(icon, size = 16.dp, color = fg) }
}

/** .tl-callout: what changed, under the line */
@Composable
private fun Callout(hint: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    Column(
        Modifier.fillMaxWidth().background(if (hint) c.hintCont else c.badCont)
            .drawBehind { drawLine(mix(c.bad, .25f), Offset(0f, .5f * density), Offset(size.width, .5f * density), density) }
            .padding(start = 16.dp, end = 16.dp, top = 13.dp, bottom = 16.dp),
        content = content,
    )
}

/** .tl-fixline: the line as it should read */
@Composable
private fun FixLine(tex: String) {
    val c = L3.c
    Row(
        Modifier.padding(top = 12.dp).fillMaxWidth().clip(r(12.dp)).background(mix(c.surface, .7f)).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Ic("check", size = 16.dp, color = c.ok)
            Txt(t("الصواب", "Correct"), L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.6.em), color = c.ok, maxLines = 1)
        }
        CompositionLocalProvider(LocalHl provides HlStyle(c.okCont, c.onOkCont, 3.dp, 5.dp)) { M(tex, size = L3.t.sz(18.4f), color = c.mathInk) }
    }
}

private class NLine(val tex: String, val r: Ana, val lin: String)

@Composable
private fun CheckNew() {
    val c = L3.c
    val lines = remember { mutableStateListOf<NLine>() }
    val ph = t("اكتب السطر", "Type the line")
    val mf = remember { MField(ph).apply { set(listOf("3", "par", "x", "−", "2", "right", "=", "2", "x", "+", "5")) } }
    val scr = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        TopBar(t("تحقّق من حلّي", "Check my work"), scrolled = scr.value > 4)
        ScrBody(Modifier.weight(1f), scr = scr) {
            Box(Modifier.padding(horizontal = 20.dp)) {
                Intro("pencil", t("اكتب المسألة في السطر الأول، ثم سطور حلك واحدًا واحدًا. أفحص كل سطر لحظة إضافته.", "Type the problem on the first line, then your working one line at a time. Each line is checked as you add it."))
            }
            // the engine checks each line against the last line it could check: the first line that does not follow breaks the rest
            val snap = lines.toList()
            val kinds = remember(snap) {
                var prev: String? = null
                var bad = false
                snap.mapIndexed { i, l ->
                    when {
                        i == 0 -> { prev = l.lin; "problem" }
                        bad -> "after"
                        else -> when (followsLine(prev!!, l.lin)) {
                            null -> "hint"
                            true -> { prev = l.lin; "ok" }
                            false -> { bad = true; "bad" }
                        }
                    }
                }
            }
            val broken = "bad" in kinds
            val base = if (lines.isEmpty()) null else rootsOf(lines[0].r)
            val baseTex = remember(snap.firstOrNull()) { snap.firstOrNull()?.let { solutionSetTex(it.lin) } }
            Note(Modifier.padding(top = 16.dp)) {
                if (lines.isEmpty()) {
                    Ln(0, "", false) { Txt(t("المسألة تظهر هنا", "The problem appears here"), L3.t.labelS, color = c.ink3, modifier = Modifier.weight(1f), align = TextAlign.Center) }
                } else lines.forEachIndexed { i, l ->
                    val kind = kinds[i]
                    Ln(i, if (kind == "bad" || kind == "after") kind else "", i > 0 && kinds[i - 1] != "bad" && kinds[i - 1] != "hint") {
                        MxCell(l.tex, Modifier.weight(1f))
                        when (kind) {
                            "problem" -> Tag(t("المسألة", "Problem"), "line")
                            "ok", "bad", "hint" -> St(kind)
                        }
                        Box(Modifier.offset(x = (-8).dp)) { IBtn("trash", label = t("احذف السطر", "Delete line")) { lines.removeAt(i) } }
                    }
                    if (kind == "hint") Callout(hint = true) {
                        Txt(t("لا أستطيع فحص هذا السطر بعد. أكمل، وسأفحص الأسطر التالية.", "I cannot check this line yet. Carry on and I will check the next ones."), L3.t.bodyS.copy(lineHeight = 1.6.em), color = c.onHintCont)
                    }
                    if (kind == "bad") Callout {
                        Tx(
                            "**${t("هذا السطر غيّر الحل.", "This line changed the answer.")}** ${t("حل المسألة", "The problem gives")} \$${baseTex ?: setTex(base ?: emptyList())}\$ ${t("أما هذا السطر فيعطي", "but this line gives")} \$${solutionSetTex(l.lin) ?: setTex(rootsOf(l.r) ?: emptyList())}\$.",
                            style = L3.t.bodyS.copy(lineHeight = 1.6.em), color = c.onBadCont,
                        )
                    }
                }
            }
            Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)) { MFieldView(mf, Modifier.fillMaxWidth()) }
            if (lines.size > 1) {
                val last = lines.last()
                // every line follows from the problem (the engine checked them all) and the last one isolates x
                if (!broken && kinds.last() == "ok" && "hint" !in kinds && isolatesX(last.lin)) {
                    Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).enter("fade-up", Mo.md)) {
                        Banner("check", cls = "ok") { Tx("**${t("وصلتَ إلى الحل، وكل الأسطر مكافئة.", "You reached the answer, and every line holds.")}**") }
                    }
                }
            }
        }
        Dock(mf, t("«أضف» يفحص السطر", "“Add” checks it"), listOf("123", "fx", "lim"), t("أضف", "Add")) {
            if (mf.empty) return@Dock
            val r = analyse(mf.lin())
            if (r.k == "noeq" || r.k == "empty") {
                mf.mark = false
                EM.toast(t("السطر يحتاج علامة = وطرفين", "The line needs “=” and two sides"), icon = "info")
                return@Dock
            }
            lines.add(NLine(mf.tex(), r, mf.lin())); mf.clear()
        }
    }
}

/* ═══════════ 7 · unsupported input (SCR-TLS-07) ═══════════ */

internal fun regUnsupported() = EM.reg(ScreenDef("unsupported", "tools", "مسألة خارج قدرة المحلّل", "Unsupported input", tab = "tools") { p, _ -> Unsupported(p) })

@Composable
private fun Unsupported(p: P) {
    val c = L3.c
    val src = (p["src"] as? String)?.ifEmpty { null } ?: "\\sin x=\\frac{x}{2}"
    val can = if (EM.isBac) listOf(
        A("معادلات ومتراجحات من الدرجة الأولى", "First-degree equations and inequalities"), A("معادلات من الدرجة الثانية", "Quadratic equations"),
        A("نهايات التوابع الكسرية", "Limits of rational functions"), A("مشتقات كثيرات الحدود والتوابع الكسرية", "Derivatives of polynomials and rational functions"),
    ) else listOf(
        A("معادلات من الدرجة الأولى", "First-degree equations"), A("معادلات من الدرجة الثانية", "Quadratic equations"),
        A("تبسيط الكسور والجذور", "Simplifying fractions and roots"), A("المتطابقات الشهيرة", "Notable identities"),
    )
    Page(
        "",
        footSep = true,
        foot = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { Btn(t("عدّل المسألة", "Edit the problem"), icon = "edit", block = true) { EM.back() } }
                Btn(t("ارسمها", "Graph it"), kind = "ton", icon = "graph") { EM.go("graph-lab") }
            }
        },
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 12.dp, bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.padding(bottom = 8.dp)) { ArtHero("puzzle", 128) }
            // .state h2 { text-wrap: balance } · .state p { max-width: 30ch; text-wrap: pretty }
            Wrapped(t("هذه المسألة خارج ما يحلّه المحلّل الآن", "This one is outside what the solver handles now"), L3.t.h2.copy(fontFamily = L3.f.display, fontWeight = FontWeight.W600, lineHeight = 1.35.em))
            Wrapped(
                t("المحلّل يعمل على جهازك دون إنترنت، ويحل أنواعًا محددة بدقة. هذا لا يعني أن مسألتك بلا حل.", "The solver runs on your device, offline, and solves specific types exactly. It does not mean your problem has no answer."),
                L3.t.bodyS, color = c.ink2, balance = false, maxWidth = 236.dp,
            )
        }
        ProbCard(t("ما كتبتَه", "What you typed"), src) {
            Txt(t("تجمع المعادلة تابعًا مثلثيًا مع حد جبري، وحلها يحتاج طريقة تقريبية لا جبرية.", "It mixes a trigonometric function with an algebraic term; solving it needs an approximate method, not algebra."), L3.t.labelS, color = c.ink2)
        }
        Sec(t("جرّب بدلًا من ذلك", "Try this instead"))
        val sh = r(24.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().press(scale = .98f) { EM.go("graph-lab") }.elev(1, sh, c).hl(sh, c).clip(sh)
                .grad(135f, 0f to c.okCont, .82f to c.surface).border(1.dp, mix(c.ok, .28f, c.line), sh).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Art("function", 64)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Tag(t("الخطوة الأنسب", "Best next step"), "ok", "check")
                Txt(t("ارسم الطرفين في مختبر الرسم", "Graph both sides in the graph lab"), L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em))
                Txt(t("نقطة التقاطع هي الحل التقريبي", "Where they meet is the approximate solution"), L3.t.labelS.copy(lineHeight = 1.45.em), color = c.ink2)
            }
            Ic("chevF", size = 20.dp, color = c.ink3)
        }
        Box(Modifier.padding(top = 12.dp)) {
            LiList {
                Li(t("عدّل المسألة", "Edit the problem"), sub = t("ربما ينقصها قوس أو إشارة", "Maybe a bracket or a sign is missing"), icon = "edit", onClick = { EM.back() })
                Li(t("ابحث عن الدرس المناسب", "Find the matching lesson"), sub = t("في المنهج", "In the curriculum"), icon = "book", tile = "acc", onClick = { EM.go("cur") })
            }
        }
        Sec(t("ما يحلّه المحلّل الآن", "What the solver handles now"))
        LiList { can.forEach { Li(T(it), icon = "check", tile = "ok", sm = true, chev = false) } }
    }
}
