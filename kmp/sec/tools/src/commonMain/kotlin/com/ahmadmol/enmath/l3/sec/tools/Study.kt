package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.Plot
import com.ahmadmol.enmath.l3.math.SignTable
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Overline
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
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/* ═══════════ 9 · BAC function study, guided (SCR-TLS-09) ═══════════ */


private fun fsF(x: Double) = x - 1 + 4 / (x + 1)

private val FS = listOf(
    FStep(
        "dom", A("التعريف", "Domain"), A("مجموعة التعريف", "The domain"), A("التابع كسري: نبحث أين ينعدم المقام.", "It is a rational function: find where the denominator is zero."),
        Pred(A("أي قيمة تُستبعد من مجموعة التعريف؟", "Which value is excluded from the domain?"), listOf("-1", "1", "0"), 0),
        listOf("x+1=0\\ \\Rightarrow\\ x=-1" to null, "D_{f}=\\mathbb{R}\\setminus\\{-1\\}" to A("النتيجة", "Result")),
        A("القسمة على صفر غير معرّفة، فنستبعد فقط القيمة التي تعدم المقام. كل عدد حقيقي آخر مقبول.", "Division by zero is undefined, so we exclude only the value that zeroes the denominator. Every other real number is fine."),
    ),
    FStep(
        "lim", A("النهايات", "Limits"), A("النهايات عند أطراف المجال", "Limits at the ends"),
        A("أطراف المجال: \$-\\infty\$ و\$+\\infty\$، والعدد \$-1\$ من اليسار ومن اليمين.", "The ends: \$-\\infty\$ and \$+\\infty\$, and \$-1\$ from the left and from the right."),
        Pred(A("عندما يقترب \$x\$ من \$-1\$ من اليمين، إلى أين يذهب \$f(x)\$؟", "As \$x\$ approaches \$-1\$ from the right, where does \$f(x)\$ go?"), listOf("+\\infty", "-\\infty", "0"), 0),
        listOf(
            "\\lim_{x\\to+\\infty}f(x)=+\\infty" to null, "\\lim_{x\\to-\\infty}f(x)=-\\infty" to null,
            "\\lim_{x\\to -1^{+}}f(x)=+\\infty" to A("المقام صغير موجب", "A tiny positive denominator"), "\\lim_{x\\to -1^{-}}f(x)=-\\infty" to A("المقام صغير سالب", "A tiny negative denominator"),
        ),
        A("عندما يقترب \$x\$ من \$-1\$ يقترب المقام \$x+1\$ من الصفر، فيكبر الكسر \$\\frac{4}{x+1}\$ بلا حدود، وإشارة المقام تحدد الاتجاه.", "As \$x\$ nears \$-1\$ the denominator \$x+1\$ nears zero, so \$\\frac{4}{x+1}\$ grows without bound; the sign of the denominator sets the direction."),
    ),
    FStep(
        "der", A("المشتق", "Derivative"), A("حساب المشتق", "The derivative"),
        A("نشتق حدًّا حدًّا، ثم نكتب \$f'(x)\$ جداءً لنقرأ إشارته بسهولة.", "Differentiate term by term, then write \$f'(x)\$ as a product to read its sign."), null,
        listOf(
            "f'(x)=1-\\frac{4}{(x+1)^{2}}" to A("مشتق المجموع", "Sum rule"), "f'(x)=\\frac{(x+1)^{2}-4}{(x+1)^{2}}" to A("توحيد المقامات", "Common denominator"),
            "f'(x)=\\frac{(x-1)(x+3)}{(x+1)^{2}}" to A("فرق مربعين", "Difference of squares"),
        ),
        A("المقام \$(x+1)^{2}\$ موجب دائمًا على مجموعة التعريف، فإشارة \$f'\$ هي إشارة البسط \$(x-1)(x+3)\$ فقط.", "The denominator \$(x+1)^{2}\$ is always positive on the domain, so the sign of \$f'\$ is the sign of \$(x-1)(x+3)\$ alone."),
    ),
    FStep(
        "tab", A("الجدول", "Table"), A("إشارة المشتق وجدول التغيرات", "Sign of f′ and variations"),
        A("\$f'\$ ينعدم عند \$-3\$ و\$1\$، وغير معرّف عند \$-1\$.", "\$f'\$ is zero at \$-3\$ and \$1\$, and undefined at \$-1\$."), null,
        listOf("f(-3)=-6" to A("قيمة كبرى محلية", "Local maximum"), "f(1)=2" to A("قيمة صغرى محلية", "Local minimum")),
        A("حيث \$f'>0\$ يتزايد التابع، وحيث \$f'<0\$ يتناقص. تغيّر الإشارة عند \$-3\$ من + إلى − يعطي قيمة كبرى، وعند \$1\$ من − إلى + قيمة صغرى.", "Where \$f'>0\$ the function increases; where \$f'<0\$ it decreases. The switch from + to − at \$-3\$ gives a maximum, and from − to + at \$1\$ a minimum."),
        table = true,
    ),
    FStep(
        "asy", A("المقاربات", "Asymptotes"), A("المقاربات", "Asymptotes"),
        A("مقارب شاقولي عند القيمة المستبعدة، ونختبر المستقيم \$y=x-1\$.", "A vertical asymptote at the excluded value; we test the line \$y=x-1\$."), null,
        listOf(
            "x=-1" to A("مقارب شاقولي", "Vertical asymptote"),
            "\\lim_{x\\to\\pm\\infty}\\left(f(x)-(x-1)\\right)=\\lim_{x\\to\\pm\\infty}\\frac{4}{x+1}=0" to null,
            "y=x-1" to A("مقارب مائل", "Oblique asymptote"),
        ),
        A("الفرق \$f(x)-(x-1)=\\frac{4}{x+1}\$ يقترب من الصفر عند \$\\pm\\infty\$. وهو موجب عندما \$x>-1\$، فالمنحنى فوق المقارب هناك، وتحته عندما \$x<-1\$.", "The gap \$f(x)-(x-1)=\\frac{4}{x+1}\$ tends to zero at \$\\pm\\infty\$. It is positive for \$x>-1\$, so the curve lies above the asymptote there, and below it for \$x<-1\$."),
    ),
    FStep(
        "graph", A("الرسم", "Graph"), A("رسم المنحنى", "Sketch the curve"),
        A("نرسم المقاربين أولًا، ثم النقطتين الحديتين، ثم المماس عند \$x=0\$.", "Draw the asymptotes first, then the two turning points, then the tangent at \$x=0\$."), null,
        listOf("y=f'(0)(x-0)+f(0)=-3x+3" to A("معادلة المماس", "Equation of the tangent")),
        A("\$f'(0)=1-4=-3\$ و\$f(0)=3\$، فالمماس يمر بالنقطة \$(0,\\,3)\$ بميل \$-3\$.", "\$f'(0)=1-4=-3\$ and \$f(0)=3\$, so the tangent passes through \$(0,\\,3)\$ with slope \$-3\$."),
        graph = true,
    ),
)

private val FS_TABLE: Map<String, Any?> = mapOf(
    "xs" to listOf("-\\infty", "-3", "-1", "1", "+\\infty"),
    "rows" to listOf(
        mapOf("label" to "f'(x)", "cells" to listOf("", "+", "0", "-", "||", "-", "0", "+", "")),
        mapOf(
            "label" to "f(x)", "kind" to "var",
            "cells" to listOf(mapOf("v" to "-\\infty", "pos" to "bot"), "up", mapOf("v" to "-6", "pos" to "top"), "down", "||", "down", mapOf("v" to "2", "pos" to "bot"), "up", mapOf("v" to "+\\infty", "pos" to "top")),
        ),
    ),
    // the double bar of the var row carries a limit on each side (−∞ low left, +∞ high right): the prototype patches tl-dbl into the table
    "dbl" to listOf(mapOf("row" to 1, "cell" to 4, "l" to "-\\infty", "r" to "+\\infty")),
    "alt" to "variation table of f",
)

@Composable
private fun fsGraph(): Map<String, Any?> {
    val c = L3.c
    return mapOf(
        "xmin" to -7.0, "xmax" to 5.0, "ymin" to -10.0, "ymax" to 8.0, "w" to 320, "h" to 300,
        "fns" to listOf(mapOf("f" to { x: Double -> x - 1 }, "color" to c.bad, "dash" to true), mapOf("f" to { x: Double -> fsF(x) })),
        "asym" to listOf(mapOf("x" to -1.0)),
        "lines" to listOf(mapOf("x1" to -5.0 / 3, "y1" to 8.0, "x2" to 13.0 / 3, "y2" to -10.0, "cls" to "tan")),
        "points" to listOf(
            mapOf("x" to 1.0, "y" to 2.0, "cls" to "solid", "label" to "(1, 2)", "dx" to -12, "dy" to -12),
            mapOf("x" to -3.0, "y" to -6.0, "cls" to "solid", "label" to "(−3, −6)", "dx" to -54, "dy" to -10),
            mapOf("x" to 0.0, "y" to 3.0, "cls" to "acc", "label" to "(0, 3)", "dx" to -42, "dy" to -6),
        ),
        "stepY" to 2, "draw" to !EM.st.static, "alt" to "graph of f with its asymptotes and tangent",
    )
}

/** the sides of the fixed example's double bar: −∞ low on the left, +∞ high on the right */
private val FS_DBL = DblCell(4, "-\\infty" to false, "+\\infty" to true)
/** the study the engine just finished, handed from the background to the navigation */
private val found = mutableStateOf<StudyView?>(null)

private val STUDY_EX = listOf(
    "x^{3}-3x+1" to listOf("x", "pow", "3", "right", "−", "3", "x", "+", "1"),
    "xe^{-x}" to listOf("x", "e", "pow", "−", "x", "right"),
    "\\frac{\\ln x}{x}" to listOf("frac", "ln", "par", "x", "right", "right", "x", "right"),
    "\\frac{x^{2}+3}{x+1}" to listOf("frac", "x", "pow", "2", "right", "+", "3", "right", "x", "+", "1", "right"),
)

/** the engine's variation table: it scrolls sideways when it has more columns than the phone can hold */
@Composable
private fun OwnTable(v: StudyView) {
    val min = 64 + 32 * (2 * v.cols - 1)
    BoxWithConstraints(Modifier.padding(top = 16.dp).fillMaxWidth()) {
        val table: @Composable (Modifier) -> Unit = { m -> SignTable(v.table, m, extra = { row, col -> if (row == 1) v.dbl.firstOrNull { it.cell == col }?.let { Dbl(this, it) } }) }
        if (maxWidth >= min.dp) table(Modifier.fillMaxWidth())
        else CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) { table(Modifier.width(min.dp)) } }
    }
}

@Composable
private fun ownGraph(v: StudyView): Map<String, Any?> {
    val c = L3.c
    val (x0, x1, lo, hi) = v.win
    return window(x0, x1, lo, hi, 300) + mapOf(
        "fns" to v.lines.map { mapOf("f" to clipY(it, lo, hi), "color" to c.bad, "dash" to true) } + mapOf("f" to clipY(v.f, lo, hi)),
        "asym" to v.vert.map { mapOf("x" to it) } + v.horiz.map { mapOf("y" to it) },
        "lines" to listOfNotNull(v.tangent?.let { (m, k) -> tangentLine(m, k, x0, x1, lo, hi) }),
        "points" to v.points.map { (x, y, cls) -> mapOf("x" to x, "y" to y, "cls" to cls) },
        "draw" to !EM.st.static, "alt" to "graph of f with its asymptotes and tangent",
    )
}

/** the part of y = m x + k inside the window */
private fun tangentLine(m: Double, k: Double, x0: Double, x1: Double, lo: Double, hi: Double): Map<String, Any?> {
    var a = x0; var b = x1
    if (abs(m) > 1e-9) { val p = (lo - k) / m; val q = (hi - k) / m; a = max(x0, min(p, q)); b = min(x1, max(p, q)) }
    return mapOf("x1" to a, "y1" to m * a + k, "x2" to b, "y2" to m * b + k, "cls" to "tan")
}

internal fun regFnStudy() = EM.reg(
    ScreenDef("fn-study", "tools", "دراسة تابع", "Function study", stages = listOf("bac"), alt = "graph-lab", tab = "tools") { p, _ -> FnStudy(p) },
)

/** how far the student got in one study: the step, the last one reached, the predictions */
internal class StudyAt(first: Int) {
    var k by mutableIntStateOf(first)
    var seen by mutableIntStateOf(first)
    val ans = mutableStateMapOf<Int, Int>()
}

@Composable
private fun FnStudy(p: P) {
    val c = L3.c
    // a real student may study any function (specs/engine-tools.md); the site's example stays the opening one
    val own = p["view"] as? StudyView
    if (p["ask"] == true) {
        AskFunction(t("ادرس تابعًا", "Study a function"), t("ادرس", "Study"), STUDY_EX, run = { tx -> val o = studyOf(tx); found.value = o.view; o.reason }) {
            found.value?.let { v -> EM.go("fn-study", p("view" to v), replace = true) }
        }
        return
    }
    val FS = own?.steps ?: FS
    var again by remember(p) { mutableStateOf(false) }
    if (again && own != null) LaunchedEffect(own) {
        val v = withContext(Dispatchers.Default) { similarStudy(own.text) }
        again = false
        if (v != null) EM.go("fn-study", p("view" to v), replace = true) else EM.toast(t("لم أجد تابعًا مشابهًا الآن", "No similar function right now"), icon = "refresh")
    }
    // the entry holds the place reached, so coming back from the graph lab does not start over
    val at = remember(p) { EM.cur().kept.getOrPut("study") { StudyAt(min(FS.size - 1, (p["step"] as? Number)?.toInt() ?: 0)) } as StudyAt }
    var k by at::k
    var seen by at::seen
    val ans = at.ans
    var whyOpen by remember(p, k) { mutableStateOf(false) }
    seen = max(seen, k)
    val s = FS[k]
    val predDone = s.pred == null || ans[k] != null
    val last = k == FS.size - 1
    val scr = rememberScrollState()
    LaunchedEffect(k) { scr.scrollTo(0) }
    Column(Modifier.fillMaxSize()) {
        TopBar(t("دراسة تابع", "Function study"), scrolled = scr.value > 4, acts = { IBtn("graph", label = t("افتح في مختبر الرسم", "Open in the graph lab")) { EM.go("graph-lab", if (own != null) p("f" to own.text) else emptyMap()) } })
        ScrBody(Modifier.weight(1f), scr = scr) {
            // the function stays pinned above the steps
            val sh = r(24.dp)
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(sh).grad(135f, 0f to c.priSoft, .75f to c.surface).border(1.dp, mix(c.pri, .18f, c.line), sh)
                    .absolutePadding(left = 16.dp, right = 12.dp, top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                MB(own?.tex ?: "f(x)=x-1+\\frac{4}{x+1}", Modifier.weight(1f).padding(vertical = 8.dp), size = L3.t.sz(21.6f))
                if (EM.progress != null || own != null) IBtn("edit", label = t("اكتب تابعًا آخر", "Type another function")) { EM.go("fn-study", p("ask" to true)) }
                else Art("derivative", 56, Modifier.vMargin((-6).dp, (-6).dp))
            }
            // the six steps, in the exam's order
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FS.forEachIndexed { i, x -> NavBtn(i, x, i == k, i <= seen) { k = i } }
            }
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp).enter("fade-up", Mo.md, key = k)) {
                OverlineT(t("الخطوة ${k + 1} من ${FS.size}", "Step ${k + 1} of ${FS.size}"), strut = true)
                Txt(T(s.title), L3.t.h2, modifier = Modifier.padding(top = 4.dp))
                Tx(T(s.task), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
                if (s.pred != null) Column(Modifier.padding(top = 16.dp)) {
                    OverlineT("${t("توقّع أولًا", "Predict first")} · ${T(s.pred.q)}", Modifier.padding(bottom = 8.dp))
                    val a = ans[k]
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        s.pred.opts.forEachIndexed { i, o ->
                            val stt = if (a == null) "" else if (i == s.pred.ok) "ok" else if (i == a) "bad" else "dim"
                            Opt(Modifier.weight(1f), state = stt, enabled = a == null, center = true, minH = 56.dp, onClick = { ans[k] = i }) {
                                M(o, size = L3.t.sz(20.8f))
                            }
                        }
                    }
                    when {
                        a == null -> Box(Modifier.padding(top = 8.dp)) { Btn(t("اكشف دون توقّع", "Reveal without predicting"), kind = "txt", size = "sm") { ans[k] = -1 } }
                        a == s.pred.ok -> Txt(t("توقّع صحيح.", "Correct prediction."), L3.t.labelS, color = c.ok, modifier = Modifier.padding(top = 8.dp))
                        a >= 0 -> Txt(t("لا بأس، انظر لماذا:", "No problem, here is why:"), L3.t.labelS, color = c.ink2, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                if (predDone) {
                    Column(Modifier.padding(top = 16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        s.lines.forEach { (x, rr) -> FsLine(x, rr) }
                    }
                    if (s.table && own != null) OwnTable(own)
                    else if (s.table) Box(Modifier.padding(top = 16.dp).fillMaxWidth()) { SignTable(FS_TABLE, Modifier.fillMaxWidth(), extra = { row, col -> if (row == 1 && col == 4) Dbl(this, FS_DBL) }) }
                    if (s.graph) {
                        val gsh = r(16.dp)
                        Column(Modifier.padding(top = 16.dp).fillMaxWidth().clip(gsh).background(c.surface).border(1.dp, c.line, gsh).padding(8.dp)) {
                            Plot(if (own != null) ownGraph(own) else fsGraph(), Modifier.fillMaxWidth())
                            Legend(own == null || own.lines.isNotEmpty() || own.vert.isNotEmpty() || own.horiz.isNotEmpty(), own == null || own.tangent != null)
                        }
                    }
                    WhyBtn(whyOpen, Modifier.padding(top = 8.dp)) { whyOpen = !whyOpen }
                    if (whyOpen) WhyBox(T(s.why))
                    if (last) {
                        Row(
                            Modifier.padding(top = 20.dp).fillMaxWidth().enter("fade-up", Mo.lg).clip(r(24.dp)).grad(135f, 0f to c.okCont, 1f to mix(c.okCont, .5f, c.surface))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Art("trophy", 68)
                            Column(Modifier.weight(1f)) {
                                Txt(t("اكتملت الدراسة", "The study is complete"), L3.t.base.copy(fontWeight = FontWeight.W600), color = c.onOkCont)
                                Txt(t("هذا الترتيب نفسه يكسبك علامات كل جزء في ورقة الامتحان.", "This same order earns the marks of each part in the exam."), L3.t.labelS.copy(lineHeight = 1.5.em), color = c.onOkCont, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        }
        Foot(sep = true) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Btn(null, kind = "out", size = "lg", icon = "chevB", disabled = k == 0) { if (k > 0) k-- }
                Box(Modifier.weight(1f)) {
                    if (last) Btn(t("تدرّب على مسألة مشابهة", "Practise a similar one"), size = "lg", block = true, disabled = again) { if (own != null) again = true else EM.go("lesson") }
                    else Btn("${t("التالي", "Next")}: ${T(FS[k + 1].n)}", size = "lg", block = true, iconEnd = "chevF", disabled = !predDone) { if (predDone && k < FS.size - 1) k++ }
                }
            }
        }
    }
}

@Composable
private fun RowScope.NavBtn(i: Int, x: FStep, on: Boolean, reached: Boolean, onClick: () -> Unit) {
    val c = L3.c
    val sh = r(14.dp)
    val done = !on && reached
    val (bg, fg, bd) = when {
        on -> Triple(c.pri, c.onPri, c.pri)
        done -> Triple(c.priCont, c.onPriCont, Color.Transparent)
        else -> Triple(c.surface, c.ink3, c.line2)
    }
    var m = Modifier.weight(1f).press(enabled = reached, onClick = onClick).alpha(if (reached) 1f else .55f)
    if (on) m = m.graphicsLayer { translationY = -1f * density }.dropShadow(sh, Shadow(radius = 18.dp, spread = (-12).dp, offset = DpOffset(0.dp, 10.dp), color = mix(c.pri, .9f)))
    Column(
        m.heightIn(min = 54.dp).clip(sh).background(bg).border(1.5.dp, bd, sh).padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        if (done) Ic("check", size = 14.dp, color = fg)
        else Txt("${i + 1}", TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = 12.sp, lineHeight = 1.2.em), color = fg)
        Txt(T(x.n), TextStyle(fontFamily = L3.f.body, fontWeight = FontWeight.W600, fontSize = 10.5.sp, lineHeight = 1.2.em), color = fg, maxLines = 1)
    }
}

@Composable
private fun FsLine(tex: String, rule: Ar?) {
    val c = L3.c
    val sh = r(16.dp)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        Modifier.fillMaxWidth().enter("fade-up", Mo.md).elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
            .drawBehind { val w = 3f * density; drawRect(c.pri, Offset(if (rtl) size.width - w else 0f, 0f), androidx.compose.ui.geometry.Size(w, size.height)) }
            .padding(start = 19.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
    ) {
        MStart(tex, 20f, Modifier.padding(vertical = 8.dp))
        if (rule != null) Box(Modifier.padding(top = 8.dp)) { Tag(T(rule), "pri") }
    }
}

@Composable
private fun Legend(asym: Boolean, tangent: Boolean) {
    val c = L3.c
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(Modifier.padding(top = 12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)) {
        @Composable fun item(dash: Boolean, col: Color, label: @Composable () -> Unit) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(Modifier.size(18.dp, 3.dp)) {
                    if (!dash) drawRoundRect(col, cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * density))
                    else { var x = 0f; while (x < size.width) { drawRect(col, Offset(x, 0f), androidx.compose.ui.geometry.Size(min(4f * density, size.width - x), size.height)); x += 7f * density } }
                }
                label()
            }
        }
        item(false, c.curve) { M("f", size = L3.t.sz(12f * 1.12f), color = c.ink2) }
        if (asym) item(true, c.bad) { Txt(t("المقاربات", "Asymptotes"), L3.t.micro, color = c.ink2) }
        if (tangent) item(false, c.acc) { Txt(t("المماس", "Tangent"), L3.t.micro, color = c.ink2) }
    }
}

/* ═══════════ 10 · number & fraction models, G9 (SCR-TLS-11) ═══════════ */

private object MD { var n by mutableIntStateOf(3); var d by mutableIntStateOf(4) }

internal fun regModels() = EM.reg(
    ScreenDef("models", "tools", "الكسور ومستقيم الأعداد", "Fractions & number line", stages = listOf("g9"), alt = "tools", tab = "tools") { _, _ -> Models() },
)

@Composable
private fun Models() {
    val c = L3.c
    val n = MD.n; val d = MD.d
    val v = n.toDouble() / d
    val g = gcd(n.toLong(), d.toLong()).toInt().let { if (it == 0) 1 else it }
    Page(t("الكسور ومستقيم الأعداد", "Fractions & number line")) {
        Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
            Intro("fractions", t("غيّر البسط والمقام، وشاهد الكسر على الشريط وعلى مستقيم الأعداد معًا.", "Change the top and bottom and watch the fraction on the bar and the number line together."), 64)
            val sh = r(16.dp)
            Row(
                Modifier.padding(top = 16.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
            ) {
                Stepper(t("البسط", "Numerator"), t("زِد البسط", "Numerator up"), t("أنقص البسط", "Numerator down"), n > 0) { MD.n = (MD.n + it).coerceIn(0, 24) }
                Box(Modifier.widthIn(min = 72.dp), contentAlignment = Alignment.Center) { M("\\frac{$n}{$d}", size = L3.t.sz(41.6f)) }
                Stepper(t("المقام", "Denominator"), t("زِد المقام", "Denominator up"), t("أنقص المقام", "Denominator down"), d > 1) { MD.d = (MD.d + it).coerceIn(1, 12) }
            }
        }
        Box(Modifier.padding(horizontal = 20.dp)) { Sec(t("على الشريط", "On the bar")) }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val bars = max(1, ceil(n.toDouble() / d).toInt())
                for (b in 0 until bars) Bar(d) { i -> b * d + i < n }
            }
        }
        Box(Modifier.padding(horizontal = 20.dp)) { Sec(t("على مستقيم الأعداد", "On the number line")) }
        val gsh = r(16.dp)
        Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(gsh).background(c.surface).border(1.dp, c.line, gsh).padding(8.dp)) { NumLine(n, d) }
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Fact(t("عشري", "Decimal")) { Txt(dec(v), factStyle()) }
                Fact(t("مختزل", "Reduced")) { M(if (g == 1) "\\frac{$n}{$d}" else if (d / g == 1) "${n / g}" else "\\frac{${n / g}}{${d / g}}", size = L3.t.sz(16f * 1.12f)) }
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Fact(t("كسور مكافئة", "Equivalent")) { M("\\frac{${2 * n}}{${2 * d}}=\\frac{${3 * n}}{${3 * d}}", size = L3.t.sz(16f * 1.12f)) }
                Fact(t("نسبة مئوية", "Percent")) { Txt("${dec(rnd(v * 100, 2))}%", factStyle()) }
            }
        }
    }
}

@Composable
private fun factStyle() = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = L3.t.sz(16f), textAlign = TextAlign.Left)

@Composable
private fun RowScope.Fact(k: String, v: @Composable () -> Unit) {
    val c = L3.c
    Column(Modifier.weight(1f).fillMaxHeight().clip(r(12.dp)).background(c.surface2).padding(12.dp)) {
        Txt(k, L3.t.micro, color = c.ink3)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(Modifier.padding(top = 2.dp).fillMaxWidth(), contentAlignment = Alignment.CenterStart) { v() }
        }
    }
}

@Composable
private fun Stepper(label: String, up: String, down: String, canDown: Boolean, onStep: (Int) -> Unit) {
    val c = L3.c
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Txt(label, L3.t.micro, color = c.ink3)
        IBtn("plus", cls = "filled", label = up) { onStep(1) }
        Box(Modifier.alpha(if (canDown) 1f else .38f)) { IBtn("minus", cls = "filled", label = down) { if (canDown) onStep(-1) } }
    }
}

/** .tl-bar: one whole, cut into d parts, the first n shaded */
@Composable
private fun Bar(d: Int, on: (Int) -> Boolean) {
    val c = L3.c
    val sh = r(12.dp)
    Row(Modifier.fillMaxWidth().height(40.dp).clip(sh).background(c.surface).border(1.5.dp, c.line2, sh)) {
        for (i in 0 until d) {
            val isOn = on(i)
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    .then(if (isOn) Modifier.background(Brush.verticalGradient(listOf(mix(c.pri, .78f, Color.White), c.pri))) else Modifier)
                    .drawBehind {
                        if (i < d - 1) {
                            val w = 1.5f * density
                            drawRect(if (isOn) mix(c.pri, .6f, Color.Black) else c.line2, Offset(size.width - w, 0f), androidx.compose.ui.geometry.Size(w, size.height))
                        }
                    },
            )
        }
    }
}

/** .tl-nl: the number line 0 … ⌈v⌉ with a tick per part and the point at n/d */
@Composable
private fun NumLine(n: Int, d: Int) {
    val c = L3.c
    val tm = rememberTextMeasurer()
    val lab = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W500, fontSize = 11.sp, color = c.ink2)
    val v = n.toDouble() / d
    val mx = max(1, ceil(v).toInt())
    Canvas(Modifier.fillMaxWidth().aspectRatio(320f / 68f)) {
        val k = size.width / 320f
        fun sx(x: Double) = ((20 + x / mx * 280) * k).toFloat()
        drawLine(c.ink2, Offset(12 * k, 34 * k), Offset(308 * k, 34 * k), 1.6f * k)
        for (i in 0..mx * d) {
            val big = i % d == 0
            val x = sx(i.toDouble() / d)
            drawLine(if (big) c.ink2 else c.ink3, Offset(x, (if (big) 26 else 29) * k), Offset(x, (if (big) 42 else 39) * k), (if (big) 1.8f else 1.2f) * k)
            if (big) {
                val r = tm.measure(jsStr(i.toDouble() / d), lab)
                drawText(r, topLeft = Offset(x - r.size.width / 2f, 60 * k - r.size.height * .78f))
            }
        }
        val px = sx(v)
        // filter: drop-shadow(0 3px 6px pri 60%): a soft glow under the point, 3 px lower
        val gc = Offset(px, 37 * k); val gr = 17.5f * k
        drawCircle(
            androidx.compose.ui.graphics.Brush.radialGradient(
                0f to c.pri.copy(alpha = .6f), .42f to c.pri.copy(alpha = .5f), .7f to c.pri.copy(alpha = .16f), 1f to c.pri.copy(alpha = 0f),
                center = gc, radius = gr,
            ),
            gr, gc,
        )
        drawCircle(c.pri, 8f * k, Offset(px, 34 * k))
        drawCircle(c.surface, 8f * k, Offset(px, 34 * k), style = Stroke(3f * k))
    }
}

/**
 * .tl-dbl: the limits on each side of the var row's double bar. `.l` ends 4 px before the middle, 6 px off the bottom;
 * `.r` starts 4 px after it, 6 px from the top; both on the surface, padding 0 2, radius 4, over the neighbours.
 */
@Composable
private fun Dbl(scope: androidx.compose.foundation.layout.BoxScope, d: DblCell) = with(scope) {
    val c = L3.c
    val lbl: @Composable (Pair<String, Boolean>?) -> Unit = { l ->
        if (l == null) Box(Modifier) else Box(Modifier.background(c.surface, RoundedCornerShape(4.dp)).padding(horizontal = 2.dp)) { M(l.first, size = L3.t.sz(15.2f * 1.12f)) }
    }
    androidx.compose.ui.layout.Layout(content = { lbl(d.left); lbl(d.right) }, modifier = Modifier.matchParentSize()) { ms, cs ->
        val ps = ms.map { it.measure(androidx.compose.ui.unit.Constraints()) }
        val g = 4.dp.roundToPx(); val e = 6.dp.roundToPx()
        // a cell measured for its intrinsic size has no bounded height: Int.MAX here crashed the app on the phone ("Size(88 x 2147483647)")
        val w = if (cs.hasBoundedWidth) cs.maxWidth else 2 * (g + maxOf(ps[0].width, ps[1].width))
        val h = if (cs.hasBoundedHeight) cs.maxHeight else 2 * e + ps[0].height + ps[1].height
        layout(w, h) {
            val cx = w / 2
            ps[0].place(cx - g - ps[0].width, if (d.left?.second == true) e else h - e - ps[0].height)
            ps[1].place(cx + g, if (d.right?.second == true) e else h - e - ps[1].height)
        }
    }
}
