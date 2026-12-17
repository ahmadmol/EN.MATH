package com.ahmadmol.enmath.l3.ex

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.ahmadmol.enmath.l3.math.NumberLine
import com.ahmadmol.enmath.l3.math.Plot
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** a JS number as text with a true minus (String(v).replace('-', '−')) */
internal fun jsNumM(d: Double): String = jsNum(d).replaceFirst('-', '−')

private fun round6(d: Double) = (d * 1e6).roundToInt() / 1e6

/** .stepper-row: LTR, centred, the q-area gap */
@Composable
private fun StepperRow(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

/** pointer down + drag on a box: reports the position as a fraction of its width / height */
private fun Modifier.track(enabled: () -> Boolean, drag: Boolean, on: (fx: Float, fy: Float) -> Unit): Modifier = pointerInput(drag) {
    awaitEachGesture {
        val d = awaitFirstDown()
        if (!enabled()) return@awaitEachGesture
        on(d.position.x / size.width, d.position.y / size.height)
        if (!drag) return@awaitEachGesture
        while (true) {
            val e = awaitPointerEvent()
            val ch = e.changes.firstOrNull { it.id == d.id } ?: break
            if (!ch.pressed) break
            if (enabled()) on(ch.position.x / size.width, ch.position.y / size.height)
            ch.consume()
        }
    }
}

/* ═══ 8 · number line: drag the point, or step it with ± (tap alternative) ═══ */
internal class NumUi(x: Double) { var x by mutableStateOf(x) }

internal object QNumLine : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    fun fmt(x: Double, step: Double): String {
        val d = (1 / step).roundToInt()
        val nn = (x * d).roundToInt()
        val g = gcd(nn, d)
        return if (d / g == 1) (nn / g).toString().replaceFirst('-', '−') else "${if (nn < 0) "-" else ""}\\frac{${abs(nn / g)}}{${d / g}}"
    }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("numline") { NumUi(q["start"].dbl) }
        val mn = q["min"].dbl; val mx = q["max"].dbl; val step = q["step"].dbl
        val res = s.res
        var x = (s.value as? Double) ?: u.x
        var mark = when { res == null -> ""; res.v == "ok" -> "ok"; else -> "bad" }
        if (res != null && s.final && res.v != "ok") { x = q["answer"].dbl; mark = "ok" }
        fun set(v: Double) { u.x = max(mn, min(mx, round6(v))); s.value = u.x; s.ready = true }
        GraphWrap {
            val o = mapOf(
                "min" to mn, "max" to mx, "step" to (q["tick"].takeUnless { it.isNull }?.dbl ?: 1.0),
                "points" to listOf(mapOf("x" to x, "cls" to ("drag" + if (mark.isNotEmpty()) " $mark" else ""))), "alt" to "number line",
            )
            Box(Modifier.fillMaxWidth().aspectRatio(320f / 64f).track({ !s.locked }, drag = true) { fx, _ ->
                // EMM.numberLine.map: W 320, pad 18
                val px = fx * 320f
                val v = mn + (px - 18f) / (320f - 36f) * (mx - mn)
                set((v / step).roundToInt() * step)
            }) { NumberLine(o, Modifier.fillMaxSize()) }
        }
        StepperRow {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StepBtn("minus", 42.dp, "−") { if (!s.locked) set(u.x - step) }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(Modifier.heightIn(min = 36.dp), contentAlignment = Alignment.Center) {
                    // .kpi b: 600 — the maths takes the weight of its box
                    Ink(c.ink, L3.t.base.copy(fontWeight = FontWeight.W600)) { M(fmt(x, step), size = rem(1.6f * 1.12f)) }
                }
                Tx(EM.t("موقع النقطة", "Point position"), style = L3.t.labelS, color = c.ink2)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StepBtn("plus", 42.dp, "+") { if (!s.locked) set(u.x + step) }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        val v = (s.value as? Double) ?: s.ui("numline") { NumUi(q["start"].dbl) }.x
        return if (abs(v - q["answer"].dbl) < 1e-6) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("numline") { NumUi(q["start"].dbl) }
        u.x = if (correct) q["answer"].dbl else q["answer"].dbl + q["step"].dbl * 2
        s.value = u.x; s.ready = true; return true
    }
}

/* ═══ 9 · plot points: tap the grid; steppers set (x, y) ═══ */
internal class PlotUi { var p by mutableStateOf<List<Int>?>(null) }

internal object QPlot : QType {
    private const val XMIN = -5; private const val XMAX = 5; private const val YMIN = -4; private const val YMAX = 4
    private const val W = 320f; private const val H = 260f; private const val PAD = 22f

    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("plot") { PlotUi() }
        @Suppress("UNCHECKED_CAST") val p = (s.value as? List<Int>) ?: u.p
        val res = s.res
        val reveal = res != null && res.v != "ok" && s.final
        fun set(np: List<Int>) { u.p = np; s.value = np; s.ready = true }
        val pts = ArrayList<Map<String, Any?>>()
        q["given"].list.forEach { g -> pts.add(mapOf("x" to g[0].dbl, "y" to g[1].dbl, "cls" to "solid", "label" to g[2].strOrNull)) }
        if (p != null) pts.add(mapOf("x" to p[0].toDouble(), "y" to p[1].toDouble(), "cls" to "drag", "label" to "(${p[0]}, ${p[1]})"))
        if (reveal) pts.add(mapOf("x" to q["answer"][0].dbl, "y" to q["answer"][1].dbl, "cls" to "acc", "label" to (q["label"].strOrNull ?: "")))
        GraphWrap {
            val o = mapOf(
                "points" to pts, "fns" to (q["fns"].raw as? List<*> ?: emptyList<Any?>()), "alt" to "grid",
                "xmin" to XMIN, "xmax" to XMAX, "ymin" to YMIN, "ymax" to YMAX, "w" to W.toInt(), "h" to H.toInt(),
            )
            Box(Modifier.fillMaxWidth().aspectRatio(W / H).track({ !s.locked }, drag = false) { fx, fy ->
                val px = fx * W
                val x = (XMIN + (px - PAD) / (W - 2 * PAD) * (XMAX - XMIN)).roundToInt()
                val y = (YMIN + ((H - PAD - fy * H) / (H - 2 * PAD)) * (YMAX - YMIN)).roundToInt()
                set(listOf(x.coerceIn(XMIN, XMAX), y.coerceIn(YMIN, YMAX)))
            }) { Plot(o, Modifier.fillMaxSize()) }
        }
        StepperRow {
            listOf("x", "y").forEachIndexed { i, a ->
                val lo = if (i == 1) YMIN else XMIN; val hi = if (i == 1) YMAX else XMAX
                fun step(d: Int) { if (s.locked) return; val b = (u.p ?: listOf(0, 0)).toMutableList(); b[i] = (b[i] + d).coerceIn(lo, hi); set(b) }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Tx(a, style = TextStyle(fontFamily = L3.f.math, fontStyle = FontStyle.Italic, fontWeight = FontWeight.W600, fontSize = 15.sp), color = c.ink2)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        StepBtn("minus", 42.dp, "$a −") { step(-1) }
                        Tx(
                            p?.get(i)?.toString() ?: "–", Modifier.widthIn(min = 36.dp),
                            style = L3.t.num(20f, line = 1f), color = c.ink, align = TextAlign.Center,
                        )
                        StepBtn("plus", 42.dp, "$a +") { step(1) }
                    }
                }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int> ?: return QRes("invalid")
        val a = q["answer"].list.map { it.int }
        return if (v[0] == a[0] && v[1] == a[1]) QRes("ok")
        else QRes("bad", if (v[0] == a[1] && v[1] == a[0]) EM.t("بدّلتَ الإحداثيين: الفاصلة x أولًا ثم الترتيب y.", "You swapped the coordinates: x comes first, then y.") else s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val a = q["answer"].list.map { it.int }
        val u = s.ui("plot") { PlotUi() }
        u.p = if (correct) a else listOf(a[1], a[0])
        s.value = u.p; s.ready = true; return true
    }
}

/* ═══ 10 · graph manipulate: sliders (dir=ltr) with ± steppers ═══ */
internal class GraphUi(init: Map<String, Double>) { val v = mutableStateMapOf<String, Double>().apply { putAll(init) } }

internal object QGraph : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    private fun init(q: J) = q["params"].list.associate { it["k"].str to it["v"].dbl }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("graph") { GraphUi(init(q)) }
        // the player draws «تحقّق» disabled after mount (player.js drawQ: setMain(…, false)): the first change enables it
        LaunchedEffect(Unit) { if (s.value == null) s.value = u.v.toMap() }
        val res = s.res
        @Suppress("UNCHECKED_CAST") val ext = s.value as? Map<String, Double>
        val v: Map<String, Double> = if (res != null && s.final && res.v != "ok") (ext ?: u.v) + q["answer"].entries.associate { (k, x) -> k to x.dbl } else ext ?: u.v
        val f = q["f"].paramFn() ?: { _, _ -> 0.0 }
        val fx: (Double) -> Double = { x -> f(x, v) }
        GraphWrap {
            val o = mapOf(
                "xmin" to -4, "xmax" to 4, "ymin" to -4, "ymax" to 4, "w" to 320, "h" to 230, "fns" to listOf(mapOf("f" to fx)),
                "points" to q["targets"].list.map { p -> mapOf("x" to p[0].dbl, "y" to p[1].dbl, "r" to 7, "cls" to if (abs(fx(p[0].dbl) - p[1].dbl) < 1e-6) "solid" else "") },
                "alt" to "graph",
            )
            Box(Modifier.fillMaxWidth().aspectRatio(320f / 230f)) { Plot(o, Modifier.fillMaxSize()) }
        }
        fun set(k: String, x: Double) { if (s.locked) return; u.v[k] = x; s.value = u.v.toMap(); s.ready = true }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                q["params"].list.forEach { p ->
                    val k = p["k"].str; val lo = p["min"].dbl; val hi = p["max"].dbl; val st = p["step"].dbl
                    val cur = v[k] ?: p["v"].dbl
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StepBtn("minus", 48.dp, "$k −") { set(k, max(lo, min(hi, ((u.v[k]!! - st) * 100).roundToInt() / 100.0))) }
                        Tx(k, Modifier.width(22.dp), style = TextStyle(fontFamily = L3.f.math, fontStyle = FontStyle.Italic, fontWeight = FontWeight.W600, fontSize = rem(1.05f)), color = c.ink2, align = TextAlign.Center)
                        Range(cur, lo, hi, st, Modifier.weight(1f), enabled = !s.locked) { set(k, it) }
                        Tx(jsNumM(cur), Modifier.width(40.dp), style = L3.t.num(16f, line = 1.2f).copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr), color = c.ink, align = TextAlign.Center)
                        StepBtn("plus", 48.dp, "$k +") { set(k, max(lo, min(hi, ((u.v[k]!! + st) * 100).roundToInt() / 100.0))) }
                    }
                }
            }
        }
        // .mb.s: the equation
        Box(Modifier.fillMaxWidth().padding(top = 8.dp).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            M(q["eq"].eqFn()?.invoke(v) ?: "", size = rem(1.25f))
        }
    }

    /** .range: a 6px track filled to the value, a 24px ringed thumb */
    @Composable
    private fun Range(v: Double, lo: Double, hi: Double, step: Double, modifier: Modifier, enabled: Boolean, on: (Double) -> Unit) {
        val c = L3.c
        val pct = ((v - lo) / (hi - lo)).toFloat().coerceIn(0f, 1f)
        BoxWithConstraints(
            modifier.height(32.dp).track({ enabled }, drag = true) { fx, _ ->
                val raw = lo + fx.coerceIn(0f, 1f) * (hi - lo)
                on(max(lo, min(hi, ((raw - lo) / step).roundToInt() * step + lo)).let { (it * 1e6).roundToInt() / 1e6 })
            },
            contentAlignment = Alignment.CenterStart,
        ) {
            val w = maxWidth
            Canvas(Modifier.fillMaxWidth().height(6.dp)) {
                val r = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
                drawRoundRect(c.surface3, cornerRadius = r)
                drawRoundRect(c.pri, size = androidx.compose.ui.geometry.Size(size.width * pct, size.height), cornerRadius = r)
            }
            Box(
                Modifier.offset(x = (w - 24.dp) * pct).size(24.dp).elev(1, CircleShape, c).clip(CircleShape).background(c.surface).border(3.dp, c.pri, CircleShape),
            )
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = (s.value as? Map<String, Double>) ?: init(q)
        val f = q["f"].paramFn() ?: return QRes("invalid")
        return if (q["targets"].list.all { p -> abs(f(p[0].dbl, v) - p[1].dbl) < 1e-6 }) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("graph") { GraphUi(init(q)) }
        if (correct) q["answer"].entries.forEach { (k, x) -> u.v[k] = x.dbl }
        s.value = u.v.toMap(); s.ready = true; return true
    }
}

/* ═══ 11 · fraction model: shade parts; ± changes how many parts ═══ */
internal class FracUi(n: Int) { var n by mutableStateOf(n); val on = mutableStateListOf<Int>() }

internal object QFraction : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("fraction") { FracUi(q["n0"].int) }
        val res = s.res
        fun sync() { s.value = listOf(u.on.size, u.n); s.ready = u.on.isNotEmpty() }
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StepBtn("minus", 48.dp, EM.t("أجزاء أقل", "Fewer parts")) { if (!s.locked) { u.n = max(2, u.n - 1); u.on.removeAll { it >= u.n }; sync() } }
                Tx(u.n.toString(), Modifier.widthIn(min = 48.dp), style = L3.t.num(20f, line = 1f), color = c.ink, align = TextAlign.Center)
                StepBtn("plus", 48.dp, EM.t("أجزاء أكثر", "More parts")) { if (!s.locked) { u.n = min(12, u.n + 1); sync() } }
            }
            Tx(EM.t("عدد الأجزاء", "Parts"), style = L3.t.labelS, color = c.ink2)
        }
        val st = if (res == null || res.v == "form") "" else res.v
        val tone = if (st == "ok") c.ok else c.pri
        val bd by animateColorAsState(when (st) { "ok" -> c.ok; "bad" -> c.bad; else -> mix(c.ink2, .7f) }, tween(Mo.sm), label = "fbar")
        val sh = r(16.dp)
        val inner = r(14.dp)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                Modifier.fillMaxWidth().height(68.dp).shake(if (st == "bad") st else null)
                    .dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 3.dp), color = c.line2)).hl(sh, c)
                    .clip(sh).background(c.surface).border(2.dp, bd, sh).padding(2.dp).clip(inner),
            ) {
                for (i in 0 until u.n) {
                    val on = i in u.on
                    var m = Modifier.weight(1f).fillMaxHeight().press(enabled = !s.locked, scale = 1f, label = "${i + 1}") {
                        if (!s.locked) { if (on) u.on.remove(i) else u.on.add(i); sync() }
                    }
                    if (on) m = m.background(Brush.verticalGradient(listOf(mix(tone, .68f, Color.White), tone)))
                        .innerShadow(androidx.compose.ui.graphics.RectangleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-3).dp), color = Color.Black.copy(alpha = .14f)))
                    if (i < u.n - 1) m = m.drawBehind { val w = 1.5.dp.toPx(); drawLine(mix(c.ink3, .6f), Offset(size.width - w / 2, 0f), Offset(size.width - w / 2, size.height), w) }
                    Box(m)
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = 12.dp).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            M("\\frac{${u.on.size}}{${u.n}}", size = rem(1.6f))
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int> ?: return QRes("invalid")
        val a = q["answer"].list.map { it.int }
        return if (v[0] * a[1] == v[1] * a[0]) (if (v[1] == q["need"].int) QRes("ok") else QRes("form", s.why(q["whyForm"]))) else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("fraction") { FracUi(q["n0"].int) }
        val need = q["need"].int
        val a = q["answer"].list.map { it.int }
        u.n = need; u.on.clear()
        val k = if (correct) need * a[0] / a[1] else need * a[0] / a[1] - 1
        for (i in 0 until k) u.on.add(i)
        s.value = listOf(u.on.size, u.n); s.ready = true; return true
    }
}

