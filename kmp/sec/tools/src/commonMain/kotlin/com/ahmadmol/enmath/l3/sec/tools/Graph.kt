package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.Plot
import com.ahmadmol.enmath.l3.ui.Chip
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/* ═══════════ 8 · graph lab (SCR-TLS-08) ═══════════ */

private fun coefX(m: Double) = if (abs(m) < 1e-12) "" else "${if (m < 0) "-" else ""}${if (abs(m) == 1.0) "" else fr(abs(m))}x"

private class Prm(val k: String, val min: Double, val max: Double, val step: Double)
private class FnDef(val tex: (Map<String, Double>) -> String, val f: (Double, Map<String, Double>) -> Double, val params: List<Prm> = emptyList())

private val FN = mapOf(
    "g9" to linkedMapOf(
        "main" to FnDef(
            { P ->
                val m = P.getValue("m"); val p = P.getValue("p"); val x = coefX(m)
                val k = if (abs(p) < 1e-12) (if (x.isNotEmpty()) "" else "0") else "${if (p < 0) "-" else if (x.isNotEmpty()) "+" else ""}${fr(abs(p))}"
                "y=$x$k"
            },
            { x, P -> P.getValue("m") * x + P.getValue("p") },
            listOf(Prm("m", -3.0, 3.0, .5), Prm("p", -4.0, 4.0, .5)),
        ),
        "half" to FnDef({ "y=-\\frac{1}{2}x+3" }, { x, _ -> -x / 2 + 3 }),
        "sq" to FnDef({ "y=x^{2}" }, { x, _ -> x * x }),
    ),
    "bac" to linkedMapOf(
        "main" to FnDef({ P -> "f(x)=x-1+\\frac{${jsStr(P.getValue("a"))}}{x+1}" }, { x, P -> x - 1 + P.getValue("a") / (x + 1) }, listOf(Prm("a", -4.0, 8.0, 1.0))),
        "exp" to FnDef({ "g(x)=e^{x}" }, { x, _ -> exp(x) }),
        "ln" to FnDef({ "h(x)=\\ln x" }, { x, _ -> if (x > 0) ln(x) else Double.NaN }),
    ),
)
private val GRAPH_EX = listOf(
    "x^{2}-2x-3" to listOf("x", "pow", "2", "right", "−", "2", "x", "−", "3"),
    "\\sqrt{x+4}" to listOf("sqrt", "x", "+", "4", "right"),
    "|x|" to listOf("|x|"),
    "2\\sin x" to listOf("2", "sin", "par", "x", "right"),
)
private val ZOOM = listOf(3, 5, 8, 12)

/** [text]: a function the student typed (engine text), with its own curve [f] and [tex]; null for the site's presets */
private class GFn(val k: String, on: Boolean, val text: String? = null) {
    var on by mutableStateOf(on)
    val f: ((Double) -> Double)? = text?.let(::compiled)
    val tex: String = text?.let { "y=${exprOf(it)?.let(::texOf) ?: it}" } ?: ""
}
private class GLS(bac: Boolean) {
    var z by mutableStateOf(if (bac) 2 else 1)
    var tx by mutableStateOf(if (bac) 0.0 else 2.0)
    var tan by mutableStateOf(bac)
    var asym by mutableStateOf(bac)
    val P = mutableStateMapOf<String, Double>().apply { if (bac) put("a", 4.0) else { put("m", 2.0); put("p", -1.0) } }
    val fns = mutableStateListOf<GFn>().apply { add(GFn("main", true)); if (!bac) add(GFn("half", true)) }

    /** puts the typed function [text] on the graph, in front of the site's; the oldest one leaves when there are three */
    fun draw(text: String) {
        fns.removeAll { it.text == text }
        while (fns.size >= 3) fns.removeAt(fns.lastIndex)
        fns.add(0, GFn("u:$text", true, text))
        asym = false
    }
}
private val GL = mutableStateMapOf<String, GLS>()
private fun glState(): GLS { val s = EM.st.stage; return GL.getOrPut(s) { GLS(s == "bac") } }

private class Win(val xmin: Double, val xmax: Double, val ymin: Double, val ymax: Double)

internal fun regGraphLab() = EM.reg(ScreenDef("graph-lab", "tools", "مختبر الرسم", "Graph lab", tab = "tools") { p, _ -> GraphLab(p) })

@Composable
private fun GraphLab(p: P) {
    val c = L3.c
    val st = EM.st.stage
    val bac = st == "bac"
    val S = glState()
    if (p["ask"] == true) {
        AskFunction(t("أضف تابعًا", "Add a function"), t("ارسم", "Draw"), GRAPH_EX, run = { tx -> if (compiled(tx) != null) null else A("اكتب تابعًا للمتحول x وحده.", "Type a function of x alone.") }) { tx -> S.draw(tx); EM.back() }
        return
    }
    // the function a study was opened on, once per visit
    (p["f"] as? String)?.let { tx -> LaunchedEffect(p) { S.draw(tx) } }
    val D = FN.getValue(st)
    val colors = listOf(c.curve, c.curve2, c.acc)
    val h = ZOOM[S.z].toDouble(); val yh = jsRound(h * .8); val off = if (bac) 1.0 else 0.0
    val o = Win(-h, h, -yh - off, yh - off)
    if (S.tx < o.xmin || S.tx > o.xmax) S.tx = max(o.xmin, min(o.xmax, S.tx))
    val P: Map<String, Double> = S.P.toMap()
    fun fOf(f: GFn): (Double) -> Double { f.f?.let { return it }; val d = D.getValue(f.k); return { x -> d.f(x, P) } }
    val vis = S.fns.filter { it.on }
    val fns = vis.map { f -> mapOf("f" to fOf(f), "color" to colors[S.fns.indexOf(f)]) }
    val asym = ArrayList<Map<String, Any?>>(); val extra = ArrayList<Map<String, Any?>>()
    val mainOn = S.fns.isNotEmpty() && S.fns[0].on && S.fns[0].k == "main"
    if (bac && S.asym && mainOn && P["a"] != 0.0) { asym.add(mapOf("x" to -1.0)); extra.add(mapOf("f" to { x: Double -> x - 1 }, "color" to c.bad, "dash" to true)) }
    val lead = vis.firstOrNull()
    val lines = ArrayList<Map<String, Any?>>(); val points = ArrayList<Map<String, Any?>>()
    var y = Double.NaN; var slope = Double.NaN
    if (lead != null) {
        val f = fOf(lead); y = f(S.tx); val e = 1e-4; slope = (f(S.tx + e) - f(S.tx - e)) / (2 * e)
        if (y.isFinite() && y >= o.ymin - .5 && y <= o.ymax + .5) {
            lines.add(mapOf("x1" to S.tx, "y1" to 0.0, "x2" to S.tx, "y2" to y, "cls" to "tl-guide", "color" to c.ink3, "dash" to listOf(3f, 4f), "width" to 1.2f))
            if (S.tan && slope.isFinite()) {
                var x1 = o.xmin; var x2 = o.xmax
                if (abs(slope) > 1e-9) {
                    val xa = S.tx + (o.ymin - y) / slope; val xb = S.tx + (o.ymax - y) / slope
                    x1 = max(o.xmin, min(xa, xb)); x2 = min(o.xmax, max(xa, xb))
                }
                lines.add(mapOf("x1" to x1, "y1" to y + slope * (x1 - S.tx), "x2" to x2, "y2" to y + slope * (x2 - S.tx), "cls" to "tan"))
            }
            points.add(mapOf("x" to S.tx, "y" to y, "r" to 6, "cls" to "drag"))
        }
    }
    val stp = if (ZOOM[S.z] > 8) 4 else if (ZOOM[S.z] > 5) 2 else 1
    val opts = mapOf(
        "fns" to extra + fns, "asym" to asym, "lines" to lines, "points" to points, "stepX" to stp, "stepY" to stp,
        "alt" to t("رسم التوابع", "graph of the functions"),
        "xmin" to o.xmin, "xmax" to o.xmax, "ymin" to o.ymin, "ymax" to o.ymax, "w" to 320, "h" to 260,
    )
    Page(
        t("مختبر الرسم", "Graph lab"),
        acts = {
            IBtn("restore", label = t("إعادة الضبط", "Reset")) {
                GL.remove(EM.st.stage); EM.refresh()
                EM.toast(t("عاد الرسم إلى وضعه الأول", "The graph is back to its start"), icon = "restore")
            }
        },
    ) {
        // the plot, with the zoom pair on the physical top right
        val sh = r(24.dp)
        val win by rememberUpdatedState(o)
        Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(8.dp)) {
            BoxWithConstraints(
                Modifier.fillMaxWidth().pointerInput(Unit) {
                    fun move(px: Float) {
                        val w = win
                        val x = w.xmin + ((px * 320f / size.width - 22f) / (320f - 44f)) * (w.xmax - w.xmin)
                        S.tx = jsRound(max(w.xmin, min(w.xmax, x)) * 10) / 10
                    }
                    awaitEachGesture {
                        val d = awaitFirstDown(); move(d.position.x)
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull() ?: break
                            if (!ch.pressed) break
                            move(ch.position.x); ch.consume()
                        }
                    }
                },
            ) { Plot(opts, Modifier.fillMaxWidth()) }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(Modifier.align(AbsoluteAlignment.TopRight).padding(top = 2.dp, end = 2.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ZoomBtn("zoomin", t("تكبير", "Zoom in"), S.z > 0) { S.z = max(0, S.z - 1) }
                    ZoomBtn("zoomout", t("تصغير", "Zoom out"), S.z < ZOOM.size - 1) { S.z = min(ZOOM.size - 1, S.z + 1) }
                }
            }
        }
        SlRow("x", S.tx, o.xmin, o.xmax, .1, dec(rnd(S.tx, 1)), Modifier.padding(top = 8.dp)) { S.tx = it }
        // the reading of the traced point
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lead != null) {
                val fname = if (bac && lead.text == null) (if (lead.k == "main") "f" else if (lead.k == "exp") "g" else "h") else "y"
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadCell("x", dec(rnd(S.tx, 2)))
                    ReadCell(if (fname == "y") "y" else "$fname(x)", if (y.isFinite()) dec(rnd(y, 3)) else t("غير معرّف", "undefined"))
                    ReadCell(t("الميل", "Slope"), if (slope.isFinite()) dec(rnd(slope, 3)) else "—")
                }
                val tanTex = if (slope.isFinite() && y.isFinite()) {
                    val m = rnd(slope, 2); val k = rnd(y - slope * S.tx, 2); val cx = coefX(m)
                    "y=$cx${if (abs(k) < 1e-9) (if (cx.isNotEmpty()) "" else "0") else "${if (k < 0) "-" else if (cx.isNotEmpty()) "+" else ""}${fr(abs(k))}"}"
                } else ""
                if (S.tan && tanTex.isNotEmpty()) Row(
                    Modifier.fillMaxWidth().clip(r(12.dp)).background(c.accCont).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Txt(t("المماس", "Tangent"), L3.t.micro, color = c.onAccCont)
                    M(tanTex, size = L3.t.sz(16.8f), color = c.onAccCont)
                }
            } else {
                val sh2 = r(12.dp)
                Row(
                    Modifier.fillMaxWidth().hl(sh2, c).clip(sh2).background(c.surface).border(1.dp, c.line, sh2).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Art("function", 40)
                    Txt(t("أظهر تابعًا لتتبعه", "Show a function to trace it"), L3.t.micro, color = c.ink3)
                }
            }
        }
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(t("المماس", "Tangent"), on = S.tan, icon = "graph", modifier = Modifier.heightIn(min = 40.dp)) { S.tan = !S.tan }
            if (bac) Chip(t("المقاربات", "Asymptotes"), on = S.asym, icon = "split", modifier = Modifier.heightIn(min = 40.dp)) { S.asym = !S.asym }
        }
        Sec(t("التوابع", "Functions"))
        LiList {
            S.fns.forEachIndexed { i, f ->
                Row(
                    Modifier.fillMaxWidth().then(if (i > 0) Modifier.drawBehind { drawLine(c.line, Offset(0f, .5f * density), Offset(size.width, .5f * density), density) } else Modifier)
                        .heightIn(min = 56.dp).padding(start = 16.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.alpha(if (f.on) 1f else .35f).size(14.dp)
                            .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.5.dp, color = c.line))
                            .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 3.dp, color = c.surface))
                            .clip(CircleShape).background(colors[i]),
                    )
                    Box(Modifier.weight(1f).alpha(if (f.on) 1f else .35f), contentAlignment = Alignment.CenterStart) { M(if (f.text != null) f.tex else D.getValue(f.k).tex(P), size = L3.t.sz(17.28f)) }
                    IBtn(if (f.on) "eye" else "eyeoff", label = if (f.on) t("إخفاء", "Hide") else t("إظهار", "Show")) { f.on = !f.on }
                    if (f.k != "main" || S.fns.size > 1 && S.fns.any { it.text != null }) IBtn("close", label = t("إزالة", "Remove")) { S.fns.removeAt(i) }
                }
            }
            val presets = D.keys.filter { k -> k != "main" && S.fns.none { it.k == k } }
            val full = S.fns.size >= 3
            val live = EM.progress != null
            val off2 = full || (presets.isEmpty() && !live)
            Row(
                Modifier.fillMaxWidth().press(enabled = !off2) { if (live) EM.go("graph-lab", p("ask" to true)) else presets.firstOrNull()?.let { if (S.fns.size < 3) S.fns.add(GFn(it, true)) } }
                    .drawBehind { drawLine(c.line, Offset(0f, .5f * density), Offset(size.width, .5f * density), density) }.heightIn(min = 52.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
            ) {
                val col = if (off2) c.ink3 else c.pri
                Ic("plus", size = 20.dp, color = col)
                Txt(if (full) t("وصلتَ إلى 3 توابع", "Three functions at most") else t("أضف تابعًا", "Add a function"), L3.t.labelS.copy(fontWeight = FontWeight.W600), color = col)
            }
        }
        if (S.fns.any { it.k == "main" }) Sec(t("المعاملات", "Parameters"))
        if (S.fns.any { it.k == "main" }) D.getValue("main").params.forEach { pr ->
            SlRow(pr.k, S.P.getValue(pr.k), pr.min, pr.max, pr.step, dec(S.P.getValue(pr.k))) { S.P[pr.k] = it }
        }
        Txt(t("المس الرسم لتحريك نقطة التتبع.", "Touch the graph to move the trace point."), L3.t.micro, color = c.ink3, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp))
    }
}

@Composable
private fun ZoomBtn(icon: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    val c = L3.c
    Box(
        Modifier.alpha(if (enabled) 1f else .38f).size(40.dp).elev(1, CircleShape, c).clip(CircleShape).background(mix(c.surface, .82f)).border(1.dp, c.line, CircleShape),
        contentAlignment = Alignment.Center,
    ) { IBtn(icon, size = 40.dp, iconSize = 24.dp, label = label) { if (enabled) onClick() } }
}

@Composable
private fun RowScope.ReadCell(k: String, v: String) {
    val c = L3.c
    val sh = r(12.dp)
    Column(Modifier.weight(1f).fillMaxHeight().hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 12.dp, vertical = 8.dp)) {
        Txt(k, L3.t.micro, color = c.ink3)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Tx(v, Modifier.fillMaxWidth(), style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = L3.t.sz(15.68f), fontFeatureSettings = "tnum", textAlign = TextAlign.Left), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** .tl-sl: a labelled range, value at the end (always left to right) */
@Composable
private fun SlRow(label: String, v: Double, min: Double, max: Double, step: Double, txt: String, modifier: Modifier = Modifier, onChange: (Double) -> Unit) {
    val c = L3.c
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Txt(label, TextStyle(fontFamily = L3.f.math, fontStyle = FontStyle.Italic, fontWeight = FontWeight.W600, fontSize = L3.t.sz(17.28f)), color = c.ink2, modifier = Modifier.width(26.dp), align = TextAlign.Center)
            Range(v, min, max, step, Modifier.weight(1f), onChange)
            Txt(txt, TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = L3.t.sz(15.2f), fontFeatureSettings = "tnum"), modifier = Modifier.width(44.dp), align = TextAlign.Center, maxLines = 1)
        }
    }
}

/** .range: 6 px track filled to the value, a 24 px ring thumb */
@Composable
internal fun Range(v: Double, min: Double, max: Double, step: Double, modifier: Modifier = Modifier, onChange: (Double) -> Unit) {
    val c = L3.c
    val cb by rememberUpdatedState(onChange)
    val lim by rememberUpdatedState(Triple(min, max, step))
    val frac = if (max > min) ((v - min) / (max - min)).toFloat().coerceIn(0f, 1f) else 0f
    Box(
        modifier.height(32.dp).pointerInput(Unit) {
            fun set(px: Float) {
                val (lo, hi, st) = lim
                val thumb = 24f * density
                val f = ((px - thumb / 2) / (size.width - thumb)).coerceIn(0f, 1f)
                val raw = lo + f * (hi - lo)
                val q = lo + jsRound((raw - lo) / st) * st
                cb(rnd(q.coerceIn(lo, hi), 6))
            }
            awaitEachGesture {
                val d = awaitFirstDown(); set(d.position.x)
                while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull() ?: break
                    if (!ch.pressed) break
                    set(ch.position.x); ch.consume()
                }
            }
        }.drawBehind {
            val th = 6f * density; val r0 = 3f * density
            val y = (size.height - th) / 2
            val thumb = 24f * density
            val cx = thumb / 2 + frac * (size.width - thumb)
            drawRoundRect(c.surface3, Offset(0f, y), Size(size.width, th), CornerRadius(r0))
            drawRoundRect(c.pri, Offset(0f, y), Size(cx, th), CornerRadius(r0))
        },
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(32.dp)) {
            val x = (maxWidth - 24.dp) * frac
            Box(
                Modifier.align(Alignment.CenterStart).offset(x = x).size(24.dp).elev(1, CircleShape, c).clip(CircleShape).background(c.surface).border(3.dp, c.pri, CircleShape),
            )
        }
    }
}
