package com.ahmadmol.enmath.l3.ex

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.abs

/** SVG text at (x, y) on the baseline; [anchor] 0 = start, .5 = middle */
private fun DrawScope.svgText(tm: TextMeasurer, s: String, x: Float, y: Float, k: Float, size: Float, color: Color, fam: FontFamily, anchor: Float = 0f) {
    val st = TextStyle(fontFamily = fam, fontStyle = FontStyle.Italic, fontWeight = FontWeight.W600, fontSize = (size * k).toSp(), color = color)
    val l = tm.measure(s, st)
    drawText(l, topLeft = Offset(x * k - l.size.width * anchor, y * k - l.firstBaseline))
}

/* ═══ 12 · balance: every move IS the operation, applied to both pans ═══ */
internal class BalUi(a: Int, b: Int, c: Int) {
    var a by mutableIntStateOf(a); var b by mutableIntStateOf(b); var c by mutableIntStateOf(c)
    var moves by mutableIntStateOf(0)
    val log = mutableStateListOf<String>()
    var tilt by mutableStateOf(0f)
}

internal object QBalance : QType {
    private val BRASS = listOf(0f to Color(0xFFFFEBB0), .42f to Color(0xFFE4BA55), 1f to Color(0xFFAE8227))
    private val PAPER = listOf(0f to Color(0xFFFFFFFF), .42f to Color(0xFFF3F5F8), 1f to Color(0xFFD3DAE3))

    fun eqTex(a: Int, b: Int): String = "${if (a == 1) "" else a.toString()}x${if (b != 0) (if (b > 0) "+$b" else "-${-b}") else ""}"

    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("balance") { BalUi(q["a"].int, q["b"].int, q["c"].int) }
        val tm = rememberTextMeasurer()
        val math = L3.f.math
        val tilt by animateFloatAsState(u.tilt, tween(Mo.xl, easing = Mo.spring), label = "beam")
        LaunchedEffect(u.moves) { if (u.tilt != 0f) { if (!Mo.still) delay(380); u.tilt = 0f } }
        val lhs = eqTex(u.a, u.b).replaceFirst('-', '−')
        val rhs = u.c.toString().replaceFirst('-', '−')
        Canvas(Modifier.fillMaxWidth().aspectRatio(320f / 170f)) {
            val k = size.width / 320f
            fun brass(x: Float, y: Float, w: Float, h: Float, rx: Float) = drawRoundRect(
                Brush.verticalGradient(*BRASS.toTypedArray(), startY = y * k, endY = (y + h) * k), Offset(x * k, y * k), Size(w * k, h * k), CornerRadius(rx * k),
            )
            fun pan(x: Float, y: Float) {
                if (c.dark) drawRoundRect(c.surface2, Offset(x * k, y * k), Size(104 * k, 8 * k), CornerRadius(4 * k))
                else drawRoundRect(Brush.verticalGradient(*PAPER.toTypedArray(), startY = y * k, endY = (y + 8) * k), Offset(x * k, y * k), Size(104 * k, 8 * k), CornerRadius(4 * k))
                drawRoundRect(c.line2, Offset(x * k, y * k), Size(104 * k, 8 * k), CornerRadius(4 * k), style = Stroke(1.5f * k))
            }
            // ellipse shadow 160,163 78×7
            translate((160 - 78) * k, (163 - 7) * k) {
                drawOval(Brush.radialGradient(0f to Color.Black.copy(alpha = .3f), .55f to Color.Black.copy(alpha = .12f), 1f to Color.Transparent, center = Offset(78 * k, 7 * k), radius = 78 * k), size = Size(156 * k, 14 * k))
            }
            brass(156f, 64f, 8f, 92f, 3f)
            brass(110f, 152f, 100f, 10f, 5f)
            rotate(tilt, pivot = Offset(160 * k, 64 * k)) {
                brass(30f, 60f, 260f, 8f, 4f)
                val p = Path().apply { moveTo(40 * k, 68 * k); lineTo(20 * k, 110 * k); lineTo(120 * k, 110 * k); lineTo(100 * k, 68 * k) }
                drawPath(p, c.line2, style = Stroke(1.5f * k))
                pan(18f, 108f); pan(198f, 108f)
                svgText(tm, lhs, 70f, 100f, k, 22f, c.mathInk, math, .5f)
                svgText(tm, rhs, 250f, 100f, k, 22f, c.mathInk, math, .5f)
            }
        }
        // .ops: a 2-column grid of keycap tokens (the grid follows the page; each token is LTR maths)
        val ops = q["ops"].list
        run {
            Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in 0 until (ops.size + 1) / 2) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (j in 0..1) {
                        val i = row * 2 + j
                        if (i < ops.size) Tok(Modifier.weight(1f), enabled = !s.locked, onClick = { move(q, s, u, ops[i]) }) { M(ops[i]["m"].str, size = rem(1.1f * 1.12f)) }
                        else Box(Modifier.weight(1f))
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            u.log.forEach { m ->
                Box(Modifier.fadeUp(Mo.md).clip(r(10.dp)).background(c.surface2).padding(horizontal = 10.dp, vertical = 4.dp)) { M(m, size = rem(1.1f), color = c.ink2) }
            }
        }
    }

    private fun move(q: J, s: QSt, u: BalUi, o: J) {
        if (s.locked) return
        val v = o["v"].int
        when (o["k"].str) {
            "sub" -> { u.b -= v; u.c -= v }
            "add" -> { u.b += v; u.c += v }
            "div" -> {
                val ok = !((u.b != 0 && u.b % v != 0) || u.c % v != 0 || u.a % v != 0)
                if (!ok) { EM.toast(EM.t("القسمة الآن تعطي كسورًا. اطرح أولًا لتعزل الحد الذي فيه x.", "Dividing now gives fractions. Subtract first to isolate the x term."), "info"); return }
                u.a /= v; u.b /= v; u.c /= v
            }
        }
        u.moves++
        u.log.add("${eqTex(u.a, u.b)}=${u.c}")
        u.tilt = if (u.moves % 2 == 1) -3f else 3f
        s.value = mapOf("a" to u.a, "b" to u.b, "c" to u.c, "moves" to u.moves); s.ready = true
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? Map<String, Int> ?: return QRes("invalid")
        val n = v["moves"] ?: 0
        return if (v["a"] == 1 && v["b"] == 0 && v["c"] == q["answer"].int)
            QRes("ok", if (n > 2) EM.t("عزلتَ x في $n حركات. يمكن بحركتين: اطرح ثم اقسم.", "You isolated x in $n moves. Two are enough: subtract, then divide.") else null)
        else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("balance") { BalUi(q["a"].int, q["b"].int, q["c"].int) }
        val ops = q["ops"].list
        val sub = ops.firstOrNull { it["k"].str == "sub" && it["v"].int == q["b"].int } ?: return false
        move(q, s, u, sub)
        if (correct) ops.firstOrNull { it["k"].str == "div" }?.let { move(q, s, u, it) }
        u.tilt = 0f
        return true
    }
}

/* ═══ 15 · step builder: pick each next line; the engine accepts any equivalent line closer to the goal ═══ */
internal class StepsUi { var k by mutableIntStateOf(0); var errs by mutableIntStateOf(0); val bad = mutableStateListOf<Int>() }

internal object QSteps : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("steps") { StepsUi() }
        val stages = q["stages"].list
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Line(0, q["start"].str, null, first = true)
            for (i in 0 until u.k) {
                val cc = stages[i]["c"].list.first { it["ok"].bool }
                Line(i + 1, cc["m"].str, cc["rule"].takeUnless { it.isNull }?.let { EM.T(it) }, first = false)
            }
        }
        Overline(EM.t("اختر السطر التالي", "Pick the next line"), Modifier.padding(top = 16.dp, bottom = 8.dp))
        val st = stages.getOrNull(u.k)
        if (st != null) key(u.k) {
            OptsCol {
                st["c"].list.forEachIndexed { i, cand ->
                    Opt(st = if (i in u.bad) "bad" else "", center = true, enabled = !s.locked, onClick = {
                        if (s.locked) return@Opt
                        if (!cand["ok"].bool) {
                            if (i !in u.bad) u.bad.add(i)
                            u.errs++
                            EM.toast(EM.T(cand["why"]).ifEmpty { EM.t("هذا السطر لا يكافئ السابق.", "This line is not equivalent to the last one.") }, "alert")
                            s.value = mapOf("errs" to u.errs)
                            return@Opt
                        }
                        u.k++; u.bad.clear()
                        s.value = mapOf("errs" to u.errs)
                        if (u.k >= stages.size) s.ready = true
                    }) { M(cand["m"].str, size = rem(1.3f)) }
                }
            }
        }
    }

    @Composable
    private fun Line(n: Int, tex: String, rule: String?, first: Boolean) {
        val c = L3.c
        val sh = r(if (isBac) 12.dp else 14.dp)
        var m = Modifier.fillMaxWidth().fadeUp(Mo.md)
        if (!first) m = m.elev(1, sh, c).hl(sh, c)
        m = m.clip(sh).background(if (first) c.surface2 else c.surface).border(1.dp, c.line, sh).heightIn(min = if (isBac) 46.dp else 52.dp).padding(horizontal = 12.dp, vertical = 8.dp)
        Row(m, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(24.dp).clip(r(8.dp)).background(c.priSoft), contentAlignment = Alignment.Center) {
                Tx("$n", style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = 12.sp), color = c.pri)
            }
            M(tex, size = rem(1.2f))
            if (rule != null) { Box(Modifier.weight(1f)); Tag(rule, "hint") }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val e = (s.value as? Map<String, Int>)?.get("errs") ?: 0
        return QRes("ok", if (e > 0) EM.t("وصلتَ إلى الحل بعد $e سطر غير مكافئ. السطر الخاطئ عاد إلى دفترك.", "You reached the answer after $e non-equivalent line(s). They went to your notebook.") else null)
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("steps") { StepsUi() }
        u.k = q["stages"].size
        if (!correct) u.errs = 1
        s.value = mapOf("errs" to u.errs); s.ready = true; return true
    }
}

/* ═══ 13 · geometry construct (perpendicular bisector with compass + straightedge) ═══ */
internal class ConUi { val seq = mutableStateListOf<String>() }

internal object QConstruct : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun Draw(modifier: Modifier = Modifier, block: DrawScope.(p: Float) -> Unit) {
        val a = remember { Animatable(if (Mo.still) 1f else 0f) }
        LaunchedEffect(Unit) { a.animateTo(1f, tween(if (Mo.still) 0 else 700, easing = Mo.std)) }
        Canvas(modifier) { block(a.value) }
    }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("construct") { ConUi() }
        val tm = rememberTextMeasurer()
        val math = L3.f.math
        GraphWrap {
            Box(Modifier.fillMaxWidth().aspectRatio(320f / 200f)) {
                Canvas(Modifier.matchParentSize()) {
                    val k = size.width / 320f
                    drawLine(c.mathInk, Offset(90 * k, 120 * k), Offset(230 * k, 120 * k), 2.5f * k)
                    drawCircle(c.mathInk, 4 * k, Offset(90 * k, 120 * k)); drawCircle(c.mathInk, 4 * k, Offset(230 * k, 120 * k))
                    svgText(tm, "A", 80f, 145f, k, 16f, c.mathInk, math)
                    svgText(tm, "B", 228f, 145f, k, 16f, c.mathInk, math)
                }
                val drawn = u.seq.filter { it != "L!" }
                drawn.forEachIndexed { i, t ->
                    key(i) {
                        Draw(Modifier.matchParentSize()) { p ->
                            val k = size.width / 320f
                            when (t) {
                                // M160 26 A100 100 0 0 1 160 214 · and its mirror
                                "A" -> drawArc(c.pri, -70f, 140f * p, false, Offset((125.88f - 100) * k, 20 * k), Size(200 * k, 200 * k), style = Stroke(1.8f * k))
                                "B" -> drawArc(c.pri, -110f, -140f * p, false, Offset((194.12f - 100) * k, 20 * k), Size(200 * k, 200 * k), style = Stroke(1.8f * k))
                                "L" -> {
                                    drawLine(c.acc, Offset(160 * k, 12 * k), Offset(160 * k, (12 + 184 * p) * k), 2.2f * k)
                                }
                            }
                        }
                        if (t == "L") Canvas(Modifier.matchParentSize()) {
                            val k = size.width / 320f
                            drawCircle(c.acc, 4 * k, Offset(160 * k, 120 * k))
                            svgText(tm, "M", 166f, 112f, k, 16f, c.acc, math)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple("A", "compass", EM.t("فرجار من A", "Compass at A")),
                Triple("B", "compass", EM.t("فرجار من B", "Compass at B")),
                Triple("L", "ruler", EM.t("مستقيم", "Straight line")),
            ).forEach { (t, icon, label) ->
                Tok(
                    Modifier.weight(1f).fillMaxHeight(), minH = 80.dp, radius = 16.dp, column = true, gap = 4.dp,
                    textStyle = L3.t.labelS.copy(fontWeight = FontWeight.W600, textAlign = TextAlign.Center), enabled = !s.locked,
                    onClick = { tool(s, u, t) },
                ) {
                    Ic(icon, size = 20.dp, color = c.pri)
                    Tx(label, align = TextAlign.Center)
                }
            }
        }
        val n = u.seq.count { it != "L!" }
        if (u.seq.isNotEmpty()) Tx(
            EM.t("عدد الحركات: $n", "Moves: $n"), Modifier.fillMaxWidth().padding(top = 8.dp), style = L3.t.micro, color = c.ink3, align = TextAlign.Center,
        )
    }

    private fun tool(s: QSt, u: ConUi, t: String) {
        if (s.locked) return
        if (t == "L" && !("A" in u.seq && "B" in u.seq)) {
            EM.toast(EM.t("تحتاج نقطتي تقاطع أولًا: ارسم قوسين متساويين من A ومن B.", "You need two crossing points first: draw equal arcs from A and B."), "info")
            u.seq.add("L!"); s.value = u.seq.toList(); return
        }
        u.seq.add(t); s.value = u.seq.toList()
        if (t == "L") s.ready = true
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<String> ?: emptyList()
        return QRes("ok", if ("L!" in v) EM.t("المستقيم يحتاج نقطتين تحددانه. هذا ما يعطيه القوسان.", "A line needs two points to fix it; the two arcs give them.") else null)
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("construct") { ConUi() }
        if (!correct) tool(s, u, "L")
        tool(s, u, "A"); tool(s, u, "B"); tool(s, u, "L")
        return true
    }
}

/* ═══ 17 · table fill (sign table): tap a "?" to cycle + / − ═══ */
internal class TableUi { val v = mutableStateMapOf<String, String>() }

internal object QTable : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val u = s.ui("table") { TableUi() }
        val t = q["table"]
        val n = t["xs"].size
        val blanks = t["rows"].list.sumOf { r -> r["cells"].list.count { it.str == "?" } }
        val res = s.res
        @Suppress("UNCHECKED_CAST") val v = (s.value as? Map<String, String>) ?: u.v
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            SignTableQ(t, n) { ri, j ->
                val key = "$ri:$j"
                val cur = v[key]
                val ans = q["answer"][key].str
                val wrong = res != null && cur != ans
                val shown = if (wrong && s.final) ans else cur
                SignIn(shown, wrong, enabled = !s.locked) {
                    if (!s.locked) { u.v[key] = if (u.v[key] == "+") "-" else "+"; s.value = u.v.toMap(); s.ready = u.v.size == blanks }
                }
            }
        }
    }

    /** EMM.signTable with live "?" cells (the cell content comes from [blank]) */
    @Composable
    private fun SignTableQ(t: J, n: Int, blank: @Composable (ri: Int, j: Int) -> Unit) {
        val c = L3.c
        val cols = 2 * n - 1
        val sh = r(16.dp)
        val fs = rem(.95f)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line2, sh)) {
                @Composable
                fun RowBox(head: Boolean, topLine: Boolean, label: @Composable () -> Unit, cell: @Composable (j: Int) -> Unit) {
                    var m = Modifier.fillMaxWidth().heightIn(min = 44.dp).height(IntrinsicSize.Min)
                    if (head) m = m.background(c.surface2)
                    if (topLine) m = m.drawBehind { drawLine(c.line, Offset(0f, .5.dp.toPx()), Offset(size.width, .5.dp.toPx()), 1.dp.toPx()) }
                    Row(m, verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.width(64.dp).fillMaxHeight().drawBehind { drawLine(c.line2, Offset(size.width - .5.dp.toPx(), 0f), Offset(size.width - .5.dp.toPx(), size.height), 1.dp.toPx()) }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) { label() }
                        for (j in 0 until cols) Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) { cell(j) }
                    }
                }
                RowBox(true, false, { M(t["xLabel"].strOrNull ?: "x", size = fs * .95f * 1.12f) }) { j ->
                    if (j % 2 == 0) M(t["xs"][j / 2].str, size = fs * .92f * 1.12f)
                }
                t["rows"].list.forEachIndexed { ri, r ->
                    RowBox(false, true, { M(r["label"].str, size = fs * .95f * 1.12f) }) { j ->
                        when (val cc = r["cells"][j].str) {
                            "?" -> blank(ri, j)
                            "||" -> Canvas(Modifier.width(5.5.dp).fillMaxHeight()) {
                                val w = 1.5.dp.toPx()
                                drawRect(c.ink2, Offset(0f, 0f), Size(w, size.height))
                                drawRect(c.ink2, Offset(4.dp.toPx(), 0f), Size(w, size.height))
                            }
                            "" -> {}
                            else -> Tx(
                                if (cc == "-") "−" else cc,
                                style = TextStyle(fontFamily = L3.f.latin, fontWeight = if (cc == "0") FontWeight.W500 else FontWeight.W600, fontSize = rem(1.05f)),
                                color = when (cc) { "+" -> c.ok; "-" -> c.bad; else -> c.ink },
                            )
                        }
                    }
                }
            }
        }
    }

    /** .tt-in: a "?" well that flips to + / − */
    @Composable
    private fun SignIn(v: String?, wrong: Boolean, enabled: Boolean, onClick: () -> Unit) {
        val c = L3.c
        val sh = r(12.dp)
        val (fg, bg, under) = when (v) {
            "+" -> Triple(c.ok, c.okCont, mix(c.ok, .4f))
            "-" -> Triple(c.bad, c.badCont, mix(c.bad, .4f))
            else -> Triple(c.pri, c.priSoft, mix(c.pri, .35f))
        }
        val flip = remember { Animatable(0f) }
        LaunchedEffect(v) { if (v != null && !Mo.still) { flip.snapTo(70f); flip.animateTo(0f, tween(Mo.md, easing = Mo.spring2)) } }
        var m = Modifier.shake(if (wrong) true else null).graphicsLayer { rotationX = flip.value }
            .press(enabled = enabled, scale = 1f, dy = 2.dp, label = "choose sign", onClick = onClick)
            .dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = under))
            .size(40.dp).clip(sh).background(bg)
        m = if (v == null) m.dashed(1.5.dp, c.pri, 12.dp) else m.border(1.5.dp, fg, sh)
        Box(m, contentAlignment = Alignment.Center) {
            Tx(when (v) { "+" -> "+"; "-" -> "−"; else -> "?" }, style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = rem(1.05f)), color = fg)
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? Map<String, String> ?: emptyMap()
        return if (q["answer"].entries.all { (k, x) -> v[k] == x.str }) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("table") { TableUi() }
        q["answer"].entries.forEachIndexed { i, (k, x) -> u.v[k] = if (correct || i > 0) x.str else if (x.str == "+") "-" else "+" }
        s.value = u.v.toMap(); s.ready = true; return true
    }
}

