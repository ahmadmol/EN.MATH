package com.ahmadmol.enmath.l3.sec.entry

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.SegBar
import com.ahmadmol.enmath.l3.ui.Stat
import com.ahmadmol.enmath.l3.ui.Stat3
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.core.Backup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.roundToInt

/* ═══════════ placement (optional) ═══════════ */

private class PQ(val q: Pair<String, String>, val m: String, val o: List<String>)

private val PLQ = mapOf(
    "g9" to listOf(
        PQ("اختزل الكسر" to "Reduce the fraction", "\\frac{12}{18}", listOf("\\frac{2}{3}", "\\frac{6}{9}", "\\frac{3}{2}")),
        PQ("احسب" to "Compute", "\\sqrt{9+16}", listOf("5", "7", "25")),
        PQ("انشر" to "Expand", "(x-2)^{2}", listOf("x^{2}-4x+4", "x^{2}-4", "x^{2}+4")),
        PQ("حلول المعادلة" to "Solutions of", "x^{2}-7x+12=0", listOf("3,\\ 4", "-3,\\ -4", "7,\\ 12")),
    ),
    "bac" to listOf(
        PQ("احسب النهاية" to "Compute the limit", "\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}", listOf("4", "0", "\\infty")),
        PQ("إذا كان f(x) = x³ + 2x فإن" to "If f(x) = x³ + 2x then", "f'(2)=\\,?", listOf("14", "12", "10")),
        PQ("احسب التكامل" to "Compute the integral", "\\int_{0}^{2}3x^{2}\\,dx", listOf("8", "12", "6")),
        PQ("طويلة العدد العقدي" to "Modulus of", "3+4i", listOf("5", "7", "25")),
    ),
)

@Composable
internal fun Placement(ctx: Ctx) {
    val qs = PLQ.getValue(if (EM.isBac) "bac" else "g9")
    when {
        ctx.state == "success" -> PlacementResult()
        E.plI < 0 || E.plI >= qs.size -> PlacementIntro()
        else -> key(E.plI) { PlacementQ(qs) }
    }
}

private class PRow(val l: Int, val a: Pair<String, String>, val b: Pair<String, String>, val here: Boolean = false)

@Composable
private fun PlacementResult() {
    val c = L3.c
    val bac = EM.isBac
    val rows = if (bac) listOf(
        PRow(4, "النهايات عند اللانهاية" to "Limits at infinity", "متقنة · تجاوزتها" to "Mastered · skipped"),
        PRow(3, "العدد المشتق" to "The derivative", "ثابتة" to "Proficient"),
        PRow(2, "إزالة عدم التعيين 0/0" to "Removing 0/0", "تبدأ من هنا" to "You start here", true),
        PRow(0, "المقارب المائل" to "Oblique asymptote", "لاحقًا" to "Later"),
    ) else listOf(
        PRow(4, "طبيعة الأعداد" to "Kinds of numbers", "متقنة · تجاوزتها" to "Mastered · skipped"),
        PRow(3, "القواسم المشتركة" to "Common divisors", "ثابتة" to "Proficient"),
        PRow(1, "كسور مختزلة" to "Reduced fractions", "تبدأ من هنا" to "You start here", true),
        PRow(0, "الجذر التربيعي" to "Square root", "لاحقًا" to "Later"),
    )
    Page("", foot = { Btn(t("متابعة", "Continue"), block = true, size = "lg") { EM.go("ready") } }) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Scene(c.ok, bac, mine(), "correct", h = 200.dp, cw = .78f, fx = listOf(Fx("top:12px;left:4px") { Ill("skillmap", 56.dp) }))
        }
        Head(
            t("النتيجة", "Result"),
            if (bac) t("تبدأ من: إزالة عدم التعيين", "You start at: removing 0/0") else t("تبدأ من: كسور مختزلة", "You start at: reduced fractions"),
            t("فتحنا لك ما تعرفه، وما زال بإمكانك العودة لأي محطة سابقة.", "We opened what you already know; you can still revisit any earlier station."),
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEachIndexed { i, r ->
                val sh = RoundedCornerShape(16.dp)
                Row(
                    Modifier.fillMaxWidth().stg(i).elev(1, sh, c).hl(sh, c).clip(sh).background(if (r.here) c.priSoft else c.surface)
                        .border(if (r.here) 2.dp else 1.dp, if (r.here) c.pri else c.line, sh).padding(if (r.here) 18.dp else 17.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Mg(r.l, 32.dp)
                    Column(Modifier.weight(1f)) {
                        Tx(EM.T(r.a), style = ts(15f, 600, strut(15f)), color = c.ink)
                        Tx(EM.T(r.b), style = L3.t.micro, color = c.ink2)
                    }
                    if (r.here) Tag(t("هنا", "Here"), "pri", "pin")
                }
            }
        }
        Tx(
            t("نتيجة تقريبية من 4 أسئلة، وتتحسن مع كل محطة تحلّها.", "An estimate from 4 questions; it improves with every station you solve."),
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp), style = L3.t.micro, color = c.ink3,
        )
    }
}

@Composable
private fun MetaChip(icon: String, s: String) {
    val c = L3.c
    Row(
        Modifier.clip(CircleShape).background(c.surface2).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 18.dp, color = c.ink2)
        Tx(s, style = ts(13f, 500), color = c.ink2)
    }
}

@Composable
private fun PlacementIntro() {
    val c = L3.c
    val bac = EM.isBac
    Page("", foot = {
        Btn(t("ابدأ الأسئلة", "Start the questions"), block = true, size = "lg") { E.plI = 0; E.plA.clear(); EM.refresh() }
        Btn(t("تخطَّ وابدأ من أول الوحدة", "Skip, start at the unit beginning"), kind = "txt", block = true) { E.plI = -1; E.plA.clear(); EM.go("ready") }
    }) {
        StepsBar(flowN(), flowN())
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Scene(c.hint, bac, mine(), "think", h = 220.dp, fx = listOf(
                Fx("top:6px;left:0") { Ill("target", 62.dp) },
                Fx("bottom:18px;left:-6px") { Ill("puzzle", 46.dp) },
            ))
        }
        Head(t("اختياري", "Optional"), t("هل نبدأ من حيث تقف؟", "Start where you are?"), t("4 أسئلة قصيرة تحدد أين تبدأ، فلا تعيد ما تعرفه. بلا علامات ولا وقت.", "4 short questions find where to start, so you skip what you know. No marks, no timer."))
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetaChip("clock", t("دقيقتان تقريبًا", "About 2 minutes"))
            MetaChip("help", t("«لا أعرف» مسموحة", "\"I don't know\" is fine"))
        }
    }
}

/** .q-area .opt (the premium skin of exercises.js): a clay answer with a 2 px ledge */
@Composable
internal fun QOpt(on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = L3.c
    val sh = RoundedCornerShape(18.dp)
    val ink = Color(16, 20, 30)
    var m = modifier.fillMaxWidth().press(scale = .975f, onClick = onClick)
    m = if (c.dark) m.dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = .35f)))
    else if (on) m.dropShadow(sh, Shadow(radius = 20.dp, spread = (-16).dp, offset = DpOffset(0.dp, 12.dp), color = mix(c.pri, .9f)))
        .dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = mix(c.pri, .5f)))
    else m.dropShadow(sh, Shadow(radius = 18.dp, spread = (-16).dp, offset = DpOffset(0.dp, 10.dp), color = ink.copy(alpha = .4f)))
        .dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = mix(c.line2, .85f)))
    if (!on) m = m.hl(sh, c)
    Box(
        m.heightIn(min = 58.dp).clip(sh).background(if (on) c.priSoft else c.surface).border(if (on) 2.5.dp else 1.5.dp, if (on) c.pri else c.line2, sh)
            .padding(horizontal = 17.5.dp, vertical = 13.5.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun PlacementQ(qs: List<PQ>) {
    val c = L3.c
    val i = E.plI
    val q = qs[i]
    val ins = LocalInsets.current
    var pressed by remember { mutableIntStateOf(-2) }
    val scope = rememberCoroutineScope()
    fun skip() { E.plI = -1; E.plA.clear(); EM.go("ready") }
    fun ans(v: Int) {
        pressed = v
        val nx = {
            E.plA.add(v); E.plI = E.plI + 1
            if (E.plI >= qs.size) { E.plI = -1; EM.st.state = "success" }
            EM.refresh()
        }
        if (EM.st.static) nx() else scope.launch { delay(200); nx() }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(top = ins.top, start = 8.dp, end = 8.dp).heightIn(min = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            IBtn("close", label = t("إنهاء", "Stop")) { skip() }
            SegBar(qs.indices.map { k -> if (k < i) "done" else if (k == i) "now" else "" }, Modifier.weight(1f))
            Tx("${i + 1}/${qs.size}", style = ts(13f, 500, 1.3f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.ink3)
        }
        ScrBody(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
                Box(Modifier.heightIn(min = (24.8f * EM.st.fs).dp).stg(0), contentAlignment = Alignment.CenterStart) {
                    Box(Modifier.clip(CircleShape).background(c.surface2).padding(top = 4.dp, bottom = 4.dp, start = 7.dp, end = 10.dp)) {
                        Tx(t("تحديد المستوى · بلا علامات", "Placement · no marks"), style = ts(12f, 600, 1.3f), color = c.ink2)
                    }
                }
                Tx(EM.T(q.q), Modifier.padding(top = 8.dp).stg(1), style = ts(18f, 500, 1.6f), color = c.ink)
                Box(
                    Modifier.padding(top = 16.dp, bottom = 16.dp).stg(2).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface)
                        .border(1.dp, c.line, RoundedCornerShape(16.dp)).padding(horizontal = 13.dp, vertical = 21.dp),
                ) { MB(q.m, Modifier.padding(vertical = 8.dp)) }
                Column(Modifier.stg(3), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.o.forEachIndexed { k, o -> QOpt(pressed == k, onClick = { ans(k) }) { M(o, size = L3.t.sz(20.8f)) } }
                }
            }
        }
        Foot { Btn(t("لا أعرف", "I don't know"), kind = "out", block = true) { ans(-1) } }
    }
}

/* ═══════════ ready ═══════════ */

@Composable
internal fun SumList(rows: List<Triple<String, String, String>>, modifier: Modifier = Modifier) {
    val c = L3.c
    val sh = RoundedCornerShape(16.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(1.dp)) {
        rows.forEachIndexed { k, (i, a, b) ->
            Row(
                Modifier.fillMaxWidth().stg(k).then(
                    if (k > 0) Modifier.drawLine(c.line, rtl) else Modifier,
                ).heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ic(i, size = 20.dp, color = c.pri)
                Tx(a, Modifier.weight(1f), style = ts(14f, 600, 1.4f), color = c.ink)
                // .li .end is a flex row: each number span and text run is an item, 8 apart
                val parts = remember(b) { Regex("`[^`]*`|[^`]+").findAll(b).map { it.value.trim() }.filter { it.isNotEmpty() }.toList() }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    parts.forEach { Tx(it, style = ts(13f), color = c.ink) }
                }
            }
        }
    }
}

/** .li + .li::before: a hairline from 16 px after the inline start to the end */
private fun Modifier.drawLine(col: Color, rtl: Boolean): Modifier = this.drawBehind {
    val inset = 16.dp.toPx()
    if (rtl) drawLine(col, Offset(0f, 0f), Offset(size.width - inset, 0f), 1.dp.toPx())
    else drawLine(col, Offset(inset, 0f), Offset(size.width, 0f), 1.dp.toPx())
}

@Composable
internal fun Ready() {
    val c = L3.c
    val bac = EM.isBac
    val d = draft()
    LaunchedEffect(Unit) { if (!bac) { delay(300); EM.confetti() } }
    val rows = listOfNotNull(
        Triple("book", t("الصف", "Year"), if (bac) t("البكالوريا · العلمي", "Baccalaureate · science") else t("التاسع", "Grade 9")),
        if (bac) Triple("calendar", t("الامتحان", "Exam"), if (E.exUnknown) t("تقديري: منتصف أيار", "Estimate: mid-May") else "${examLabel()} · `${daysTo(E.exM, E.exD)}` ${t("يومًا", "days")}") else null,
        Triple("target", t("الهدف اليومي", "Daily goal"), "`${E.goal[EM.st.stage]}` ${t("دقيقة", "min")}"),
        Triple("bell", t("التذكير", "Reminder"), if (E.remind) "`${EM.st.reminder}`" else t("متوقف", "Off")),
        Triple("pin", t("البداية", "Start"), if (bac) t("إزالة عدم التعيين 0/0", "Removing 0/0") else t("كسور مختزلة", "Reduced fractions")),
    )
    val fx = if (bac) listOf(Fx("top:10px;left:2px") { Ill("plan", 58.dp) })
    else listOf(Fx("top:4px;left:0") { Ill("rocket", 62.dp) }, Fx("top:22px;right:6px") { Ill("star", 38.dp) }, Fx("bottom:20px;left:-8px") { Ill("medal", 46.dp) })
    Page(noTop = true, foot = { Btn(t("إلى الرئيسية", "Go to Home"), block = true, size = "lg", iconEnd = "chevF") { finishEntry("up", name = d.name) } }) {
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Scene(c.pri, bac, d.char, if (bac) "success" else "celebrate", h = 236.dp, fx = fx)
            Tx(t("جاهز يا ${d.name}", "All set, ${d.name}"), Modifier.padding(top = 12.dp), style = ts(24f, 600, 1.25f, L3.f.display), color = c.ink, align = TextAlign.Center)
            Tx(
                if (bac) t("خطتك حتى الامتحان جاهزة. نبدأ اليوم بمحطة قصيرة.", "Your plan to the exam is ready. We start today with a short station.")
                else t("مسارك جاهز. أول محطة تستغرق 10 دقائق تقريبًا.", "Your path is ready. The first station takes about 10 minutes."),
                Modifier.widthIn(max = ch(30f, 14f)), style = ts(14f), color = c.ink2, align = TextAlign.Center,
            )
        }
        SumList(rows)
        Tx(
            t("تغيّر كل هذا لاحقًا من «أنا» ← الإعدادات.", "Change any of this later in Me → Settings."),
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 12.dp), style = L3.t.micro, color = c.ink3, align = TextAlign.Center,
        )
    }
}

/* ═══════════ legacy import ═══════════ */

/** .art-hero: a soft pri glow behind a big illustration */
@Composable
internal fun ArtHero(tone: Color = L3.c.pri, content: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val l = size.width * .08f; val tp = size.height * .12f
            val w = size.width * .84f; val h = size.height * .84f
            val g = mix(tone, .18f)
            ellipseRadial(l + w / 2, tp + h / 2, w / 2, h / 2, 0f to g, 1f to g.copy(alpha = 0f), area = Size(size.width, size.height))
        }
        content()
    }
}

@Composable
internal fun LegacyImport(p: P, ctx: Ctx) {
    val c = L3.c
    if (ctx.state == "error") {
        Page(t("استيراد نسخة", "Import a backup")) {
            EmptyState(
                t("هذا الملف لا يمكن استيراده", "This file can't be imported"),
                t("الملف تالف أو ليس نسخة احتياطية من EN.MATH. لم يتغير شيء في بياناتك الحالية.", "The file is damaged or isn't an EN.MATH backup. Nothing in your current data changed."),
                art = { ArtHero { Ill("empty-box", 132.dp) } },
                btn = t("اختر ملفًا آخر", "Choose another file"), btnIcon = "folder",
                onBtn = { EM.st.state = "default"; EM.go("legacy-import", replace = true, anim = "none") },
                btn2 = t("عودة", "Go back"), onBtn2 = { EM.back() },
            )
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Banner("info") { Tx(if (EM.progress != null) t("اسم ملف النسخة يبدأ بـ ⁦enmath-backup⁩ وينتهي بـ ⁦.json⁩.", "A backup file starts with enmath-backup and ends in .json.") else t("ملفات النسخ تنتهي بـ ⁦.enm⁩ وتُحفظ عادة في مجلد التنزيلات.", "Backup files end in .enm and usually sit in Downloads."), style = L3.t.labelS) }
            }
        }
        return
    }
    if (p["step"] == null) {
        val scope = rememberCoroutineScope()
        Page(t("استيراد نسخة", "Import a backup")) {
            Head(null, t("انقل تقدّمك من نسخة سابقة", "Bring your progress from an older version"), t("اختر ملف النسخة الاحتياطية من جهازك. نعرض محتواه قبل أي تغيير.", "Pick the backup file on your phone. We show what is inside before changing anything."))
            val sh = RoundedCornerShape(24.dp)
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().press(scale = .985f) {
                    val dev = EM.device
                    if (dev != null && EM.progress != null) {
                        dev.openFile { text ->
                            if (text != null) scope.launch {
                                val b = withContext(Dispatchers.Default) { Backup.read(text, EM.today()) }
                                E.backup = b
                                if (b == null) EM.st.state = "error" else EM.go("legacy-import", p("step" to 2), replace = true, anim = "fwd")
                            }
                        }
                        return@press
                    }
                    EM.toast(t("يفتح منتقي الملفات في النظام…", "Opening the system file picker…"), icon = "folder", ms = 1200)
                    scope.launch { delay(if (EM.st.static) 0L else 700L); EM.go("legacy-import", p("step" to 2), replace = true, anim = "fwd") }
                }.clip(sh).background(c.surface).dashed(2.dp, c.line2, 24.dp, 6.dp, 6.dp).padding(2.dp).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Ill("backpack", 104.dp, Modifier.padding(bottom = 4.dp))
                Tx(t("اختر ملف النسخة", "Choose the backup file"), style = ts(16f, 700), color = c.ink, align = TextAlign.Center)
                Tx(if (EM.progress != null) t("يفتح منتقي الملفات في النظام · ⁦.json⁩", "Opens the system file picker · .json") else t("يفتح منتقي الملفات في النظام · ⁦.enm⁩", "Opens the system file picker · .enm"), style = L3.t.micro, color = c.ink3, align = TextAlign.Center)
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Banner("shield") { Tx(t("الاستيراد يقرأ الملف فقط ولا يرسله إلى أي مكان.", "Import only reads the file; it never sends it anywhere."), style = L3.t.labelS) }
            }
        }
        return
    }
    val b = E.backup
    // what the student will see after a restore, counted from the file's own log
    val nums = remember(b) { b?.let(::backupNumbers) }
    Page(t("معاينة النسخة", "Backup preview"), foot = { Btn(t("استورد", "Import"), block = true, size = "lg", icon = "download") { EM.go("migrating") } }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            com.ahmadmol.enmath.l3.ui.Card(pad = PaddingValues(17.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp, 52.dp).clip(androidx.compose.foundation.shape.AbsoluteRoundedCornerShape(topLeft = 8.dp, topRight = 14.dp, bottomRight = 8.dp, bottomLeft = 8.dp))
                            .background(c.priCont),
                        contentAlignment = Alignment.Center,
                    ) { Tx(if (b != null) "JSON" else "ENM", style = ts(10f, 700, 1.55f, L3.f.latin).copy(letterSpacing = androidx.compose.ui.unit.TextUnit(.04f, androidx.compose.ui.unit.TextUnitType.Em)), color = c.onPriCont) }
                    Column(Modifier.weight(1f)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Tx((b?.let { Backup.fileName(it.day) } ?: "enmath-backup-2026-11-30.enm").replace("-", "-\u200B"), Modifier.fillMaxWidth(), style = ts(15f, 600, 1.3f), color = c.ink, align = TextAlign.Start)
                        }
                        Box(Modifier.heightIn(min = (24.8f * EM.st.fs).dp), contentAlignment = Alignment.CenterStart) {
                            Tx(b?.let { com.ahmadmol.enmath.l3.core.dateName(it.day) }?.let { t("أُنشئت في ${it.first}", "Made on ${it.second}") } ?: t("2.4 ميغابايت · الإصدار 0.7 · 30 تشرين الثاني", "2.4 MB · version 0.7 · 30 November"), style = L3.t.micro, color = c.ink2)
                        }
                    }
                    Ic("check", size = 20.dp, color = c.ok)
                }
            }
            Column {
                OverlineIn(t("ما في داخلها", "What's inside"))
                val kv = listOf(
                    (b?.saved?.name ?: EM.name()) to (if (b?.saved?.stage?.let { it == "bac" } ?: EM.isBac) t("البكالوريا", "Baccalaureate") else t("التاسع", "Grade 9")),
                    "${nums?.first ?: 214}" to t("إجابة", "answers"), "${nums?.second ?: 38}" to t("خطأ في الدفتر", "notebook mistakes"), "${nums?.third ?: 6}" to t("مهارات متقنة", "mastered skills"),
                )
                Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    kv.chunked(2).forEach { row ->
                        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (b, s) ->
                                Column(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(12.dp)).background(c.surface2).padding(12.dp)) {
                                    Tx(b, style = ts(20f, 600, 1.1f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.ink)
                                    Tx(s, style = ts(13f, 400, strut(13f)), color = c.ink2)
                                }
                            }
                        }
                    }
                }
            }
            Column {
                OverlineIn(t("كيف نضيفها؟", "How to add it?"))
                Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("merge", t("ادمجها مع بياناتي", "Merge with my data"), if (b != null) t("نضيف ما في النسخة إلى تقدّمك هنا، وتبقى إعداداتك. موصى به.", "What is in the copy is added to your progress here; your settings stay. Recommended.") else t("نحتفظ بالأحدث لكل مهارة. موصى به.", "We keep the newest for each skill. Recommended.")),
                        Triple("replace", t("استبدل بياناتي بها", "Replace my data"), if (b != null) t("تُحذف بياناتك الحالية وتحل النسخة محلها. صدّر نسخة منها أولًا إن أردت.", "Your current data is deleted and the copy takes its place. Export it first if you want to keep it.") else t("تُحفظ نسخة من بياناتك الحالية أولًا.", "A copy of your current data is saved first.")),
                    ).forEach { (k, a, b) -> EnOpt(E.legacy == k, a, b) { E.legacy = k } }
                }
            }
        }
    }
}

/** answers, open mistakes and mastered skills of a backup */
private fun backupNumbers(b: Backup): Triple<Int, Int, Int> {
    val day = EM.today()
    val by = listOf("g9", "bac").associateWith { s -> com.ahmadmol.enmath.l3.core.Progress(b.log.filter { it.stage == s }, day) }
    val pr = by.getValue(b.saved.stage)
    return Triple(pr.answered, pr.open.size, com.ahmadmol.enmath.l3.core.liveData(com.ahmadmol.enmath.l3.core.D.root, by).getValue("students")[b.saved.stage]["skills"]["mastered"].int)
}

/* ═══════════ migrating ═══════════ */

private val MIG = listOf(
    "قراءة الملف" to "Reading the file", "التحقق من سلامته" to "Checking integrity", "نقل التقدّم والمهارات" to "Moving progress & skills",
    "نقل الأخطاء والمراجعات" to "Moving mistakes & reviews", "اللمسات الأخيرة" to "Finishing up",
)

@Composable
private fun MigBody(v: Float, err: Boolean) {
    val c = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(148.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                val g = mix(if (err) c.bad else c.pri, .16f)
                val r0 = (size.width - 28.dp.toPx()) / 2
                drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(0f to g, 1f to g.copy(alpha = 0f), center = center, radius = r0), r0, center)
                if (!err) {
                    val w = 6.dp.toPx(); val r = 68.dp.toPx() * size.width / 148.dp.toPx()
                    val tl = Offset(center.x - r, center.y - r)
                    drawCircle(c.surface3, r, center, style = Stroke(w))
                    val sweep = 360f * (v / 100f)
                    drawArc(c.pri, -90f, if (rtl) -sweep else sweep, false, tl, Size(2 * r, 2 * r), style = Stroke(w, cap = StrokeCap.Round))
                }
            }
            Ill(if (err) "shield" else "update", 96.dp)
            if (err) Box(
                Modifier.align(Alignment.BottomEnd).padding(bottom = 14.dp, end = 14.dp).size(36.dp)
                    .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg)).clip(CircleShape).background(c.bad),
                contentAlignment = Alignment.Center,
            ) { Ic("alert", size = 20.dp, color = c.surface) }
        }
        if (!err) Tx("${v.roundToInt()}%", Modifier.lineBox(36f), style = ts(36f, 600, 1f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.ink)
        Tx(if (err) t("توقّف النقل", "The move stopped") else t("ننقل بياناتك", "Moving your data"), style = ts(24f, 600, 1.3f, L3.f.display), color = c.ink, align = TextAlign.Center)
        Tx(
            if (err) t("توقف عند الخطوة 3. بياناتك القديمة سليمة ولم يتغير شيء.", "It stopped at step 3. Your old data is intact and nothing changed.")
            else t("لا تغلق التطبيق. لا يُحذف شيء قبل اكتمال النقل.", "Keep the app open. Nothing is deleted until the move completes."),
            Modifier.widthIn(max = ch(30f, 14f)), style = ts(14f), color = c.ink2, align = TextAlign.Center,
        )
        if (!err) Box(Modifier.fillMaxWidth().padding(top = 8.dp)) { Bar(v / 100f) }
    }
    val at = if (err) 2 else minOf(4, floor(v / 20f).toInt())
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        MIG.forEachIndexed { i, s ->
            val cls = when { i < at -> "done"; i == at -> if (err) "bad" else "now"; else -> "todo" }
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                val (bg, fg) = when (cls) { "done" -> c.ok to c.surface; "now" -> c.pri to c.onPri; "bad" -> c.bad to c.surface; else -> c.surface2 to c.ink3 }
                Box(Modifier.size(28.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                    when (cls) {
                        "done" -> Ic("check", size = 16.dp, color = fg)
                        "now" -> CssSpinner(16.dp, 2.dp, mix(c.onPri, .35f), c.onPri)
                        "bad" -> Ic("close", size = 16.dp, color = fg)
                        else -> Tx("${i + 1}", style = ts(12f, 700, 1.55f, L3.f.latin), color = fg)
                    }
                }
                Tx(EM.T(s), style = ts(14f), color = if (cls == "todo") c.ink3 else c.ink)
            }
        }
    }
}

@Composable
internal fun Migrating(ctx: Ctx) {
    val c = L3.c
    val bac = EM.isBac
    when (ctx.state) {
        "success" -> Page(noTop = true, foot = { Btn(t("إلى الرئيسية", "Go to Home"), block = true, size = "lg") { finishEntry("down", name = EM.st.name) } }) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Scene(
                    c.ok, bac, mine(), if (bac) "success" else "celebrate", h = 224.dp, modifier = Modifier.stg(0),
                    fx = if (bac) listOf(Fx("top:10px;left:2px") { Ill("shield", 52.dp) })
                    else listOf(Fx("top:0;left:0") { Ill("confetti", 62.dp) }, Fx("top:18px;right:4px") { Ill("star", 40.dp) }),
                )
                Tx(t("انتقل كل شيء", "Everything moved"), Modifier.stg(1), style = ts(24f, 600, 1.3f, L3.f.display), color = c.ink, align = TextAlign.Center)
                Tx(
                    t("تقدّمك وأخطاؤك ومراجعاتك هنا الآن، كما تركتها.", "Your progress, mistakes and reviews are here now, as you left them."),
                    Modifier.widthIn(max = ch(30f, 14f)).stg(2), style = ts(14f), color = c.ink2, align = TextAlign.Center,
                )
                Box(Modifier.fillMaxWidth().stg(3)) {
                    val pr = EM.progress
                    Stat3(listOf(Stat("${pr?.answered ?: 214}", t("إجابة", "answers"), "check", "cok"), Stat("${pr?.open?.size ?: 38}", t("خطأ", "mistakes"), "wrench", "cacc"), Stat("${if (pr == null) 6 else EM.me()["skills"]["mastered"].int}", t("متقنة", "mastered"), "star", "cgold")))
                }
            }
        }
        "error" -> Page(noTop = true, foot = {
            Btn(t("أعد المحاولة", "Try again"), block = true, size = "lg", icon = "refresh") { EM.st.state = "default"; EM.refresh() }
            if (EM.progress == null) Btn(t("احفظ تقريرًا في ملف", "Save a report to a file"), kind = "txt", block = true) { EM.toast(t("حُفظ التقرير في التنزيلات", "Report saved to Downloads"), icon = "download") }
        }) { MigBody(46f, true) }
        else -> {
            var v by remember { mutableFloatStateOf(if (EM.st.static) 58f else 4f) }
            LaunchedEffect(Unit) {
                if (EM.st.static) return@LaunchedEffect
                val b = E.backup
                if (b != null) try { EM.importBackup(b, merge = E.legacy == "merge"); E.backup = null } catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel } catch (e: Exception) {
                    println("L3 import failed: ${e.message}")
                    if (EM.cur().id == "migrating") EM.st.state = "error"
                    return@LaunchedEffect
                }
                while (v < 100f) { delay(70); v = minOf(100f, v + 1.6f) }
                delay(350)
                if (EM.cur().id == "migrating") { EM.st.state = "success"; EM.refresh() }
            }
            Page(noTop = true) { MigBody(v, false) }
        }
    }
}

