package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.ui.text.style.TextDirection
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.IcPart
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.Keypad
import com.ahmadmol.enmath.l3.math.MField
import com.ahmadmol.enmath.l3.math.evalLin
import com.ahmadmol.enmath.l3.ui.IcReg
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * EN.MATH L3 · tools (SCR-TLS-01..11): the Tools tab, calculator, the one keypad, step-by-step solver and its solution,
 * check my work, unsupported input, graph lab, BAC function study, number & fraction models (G9), history.
 * Everything runs on the device. Tools lock during quizzes, unit tests and mock exams.
 */

/** registers the screens of js/screens/tools.js, in the prototype's order */
fun registerTools() {
    IcReg.add("zoomin", listOf(IcPart("M10.5 4a6.5 6.5 0 1 1 0 13 6.5 6.5 0 0 1 0-13zM15.3 15.3 20 20M10.5 7.8v5.4M7.8 10.5h5.4")))
    IcReg.add("zoomout", listOf(IcPart("M10.5 4a6.5 6.5 0 1 1 0 13 6.5 6.5 0 0 1 0-13zM15.3 15.3 20 20M7.8 10.5h5.4")))
    IcReg.add(
        "fracbar",
        listOf(
            IcPart("M5 12h14"),
            IcPart("M10.3 6.5A1.7 1.7 0 1 0 13.7 6.5A1.7 1.7 0 1 0 10.3 6.5Z", fill = true),
            IcPart("M10.3 17.5A1.7 1.7 0 1 0 13.7 17.5A1.7 1.7 0 1 0 10.3 17.5Z", fill = true),
        ),
    )
    regHub()
    regCalc()
    regKeypad()
    regSolver()
    regSolution()
    regCheck()
    regUnsupported()
    regGraphLab()
    regFnStudy()
    regModels()
    regHistory()
}

internal typealias Ar = Pair<String, String>
internal fun A(ar: String, en: String): Ar = ar to en
internal fun t(ar: String, en: String) = EM.t(ar, en)
internal fun T(o: Ar?) = EM.T(o)

/* ═══════════ number helpers (exact forms), as the prototype computes them ═══════════ */

/** JS Math.round */
internal fun jsRound(v: Double): Double = floor(v + .5)

/** +v.toFixed(k) */
internal fun rnd(v: Double, k: Int): Double {
    if (!v.isFinite()) return v
    val f = 10.0.pow(k)
    val s = if (v < 0) -1.0 else 1.0
    return s * floor(abs(v) * f + .5) / f
}

/** +v.toPrecision(p) */
internal fun roundSig(v: Double, p: Int): Double {
    if (!v.isFinite() || v == 0.0) return v
    val e = floor(log10(abs(v))).toInt()
    val k = p - 1 - e
    return if (k >= 0) { val f = 10.0.pow(k); jsRound(v * f) / f } else { val f = 10.0.pow(-k); jsRound(v / f) * f }
}

/** String(v): JS number → string for the values the prototype prints */
internal fun jsStr(v: Double): String {
    if (v.isNaN()) return "NaN"
    if (v.isInfinite()) return if (v > 0) "Infinity" else "-Infinity"
    if (v == 0.0) return "0"
    if (v == floor(v) && abs(v) < 1e18) return v.toLong().toString()
    val s = v.toString()
    val ei = s.indexOfFirst { it == 'E' || it == 'e' }
    if (ei < 0) return s.removeSuffix(".0")
    val mant = s.substring(0, ei)
    val exp = s.substring(ei + 1).toInt()
    val neg = mant.startsWith("-")
    val m = mant.removePrefix("-")
    val dot = m.indexOf('.')
    val digits = (if (dot < 0) m else m.removeRange(dot, dot + 1)).trimEnd('0').ifEmpty { "0" }
    val intLen = (if (dot < 0) m.length else dot) + exp
    val out = when {
        intLen <= 0 -> "0." + "0".repeat(-intLen) + digits
        intLen >= digits.length -> digits + "0".repeat(intLen - digits.length)
        else -> digits.substring(0, intLen) + "." + digits.substring(intLen)
    }
    return (if (neg) "-" else "") + out
}

/** v.toPrecision(p) in exponential form (JS prints it so for very large or small values) */
private fun expStr(v: Double, p: Int): String {
    val a = abs(v)
    var e = floor(log10(a)).toInt()
    var mm = jsRound(a / 10.0.pow(e) * 10.0.pow(p - 1)).toLong()
    if (mm >= 10.0.pow(p).toLong()) { mm /= 10; e++ }
    val ds = mm.toString()
    val body = if (p > 1) ds.substring(0, 1) + "." + ds.substring(1) else ds
    return (if (v < 0) "-" else "") + body + "e" + (if (e >= 0) "+" else "-") + abs(e)
}

internal fun gcd(a: Long, b: Long): Long = if (b != 0L) gcd(b, a % b) else abs(a)

internal fun toFrac(v: Double, maxD: Int = 1000): Pair<Long, Long>? {
    if (!v.isFinite()) return null
    for (d in 1..maxD) {
        val n = jsRound(v * d)
        if (abs(n / d - v) < 1e-9 * max(1.0, abs(v))) {
            val nl = n.toLong()
            val g = gcd(nl, d.toLong()).let { if (it == 0L) 1L else it }
            return (nl / g) to (d / g)
        }
    }
    return null
}

/** the calculator's decimal form, with a true minus */
internal fun dec(v: Double): String {
    if (!v.isFinite()) return "—"
    if (abs(v) < 1e-12) return "0"
    val a = abs(v)
    val s = if (a >= 1e12 || a < 1e-6) expStr(v, 6) else jsStr(roundSig(v, 10))
    return s.replaceFirst("-", "−")
}

/** rational → TeX (falls back to a short decimal) */
internal fun fr(v: Double): String {
    val f = toFrac(v) ?: return jsStr(rnd(v, 3))
    val (n, d) = f
    return if (d == 1L) n.toString() else "${if (n < 0) "-" else ""}\\frac{${abs(n)}}{$d}"
}

internal fun par(v: Double) = if (v < 0) "\\left(${fr(v)}\\right)" else fr(v)
private fun sqFree(n: Int): Boolean { var k = 2; while (k * k <= n) { if (n % (k * k) == 0) return false; k++ }; return true }
internal fun simpRad(n0: Long): Pair<Long, Long> {
    var n = n0; var k = 1L; var i = 2L
    while (i * i <= n) { while (n % (i * i) == 0L) { n /= i * i; k *= i }; i++ }
    return k to n
}

/** the calculator's exact form: integer, fraction, k√n, multiple of π */
internal fun exactTex(v: Double): String? {
    if (!v.isFinite()) return null
    if (abs(v - jsRound(v)) < 1e-10) return jsRound(v).toLong().toString()
    if (toFrac(v, 1000) != null) return fr(v)
    for (n in 2..300) {
        if (!sqFree(n)) continue
        val q = toFrac(v / sqrt(n.toDouble()), 60) ?: continue
        val (p, d) = q
        val s = if (p < 0) "-" else ""
        val ap = abs(p)
        val top = "${if (ap == 1L) "" else ap}\\sqrt{$n}"
        return if (d == 1L) s + top else "$s\\frac{$top}{$d}"
    }
    val pq = toFrac(v / PI, 24)
    if (pq != null) {
        val (p, d) = pq
        val s = if (p < 0) "-" else ""
        val ap = abs(p)
        val top = "${if (ap == 1L) "" else ap}\\pi"
        return if (d == 1L) s + top else "$s\\frac{$top}{$d}"
    }
    return null
}

internal fun term(k: Double, v: String, first: Boolean): String {
    if (abs(k) < 1e-12) return ""
    val s = if (k < 0) "-" else if (first) "" else "+"
    val ak = abs(k)
    return s + (if (v.isNotEmpty() && abs(ak - 1) < 1e-12) "" else fr(ak)) + v
}

internal fun polyL(a: Double, b: Double, c: Double): String {
    var s = term(a, "x^{2}", true)
    s += term(b, "x", s.isEmpty())
    s += term(c, "", s.isEmpty())
    return s.ifEmpty { "0" }
}

internal fun polyTex(a: Double, b: Double, c: Double) = "${polyL(a, b, c)}=0"

/* ═══════════ the solver's reading of an equation (prototype-sized engine) ═══════════ */

internal class Ana(val k: String, val a: Double = 0.0, val b: Double = 0.0, val c: Double = 0.0)

private val UNSUP_CH = Regex("[^0-9x+\\-*/^().]")

internal fun analyse(lin: String): Ana {
    if (lin.isEmpty()) return Ana("empty")
    val parts = lin.split('=')
    if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) return Ana("noeq")
    if (UNSUP_CH.containsMatchIn(lin.replace(Regex("sqrt|pi"), "").replaceFirst("=", ""))) return Ana("unsup")
    fun g(x: Double) = evalLin(parts[0], x) - evalLin(parts[1], x)
    val c = g(0.0); val p1 = g(1.0); val m1 = g(-1.0)
    if (!(c.isFinite() && p1.isFinite() && m1.isFinite())) return Ana("unsup")
    val a = (p1 + m1) / 2 - c
    val b = (p1 - m1) / 2
    val fit = listOf(2.0, 3.0, -2.5, 0.7).all { x -> val v = g(x); v.isFinite() && abs(v - (a * x * x + b * x + c)) < 1e-7 * max(1.0, abs(v)) }
    if (!fit) return Ana("unsup")
    fun r(v: Double) = if (abs(v) < 1e-10) 0.0 else rnd(v, 10)
    if (r(a) == 0.0 && r(b) == 0.0) return Ana("novar")
    return Ana(if (r(a) != 0.0) "quad" else "lin", r(a), r(b), r(c))
}

internal fun rootsOf(r: Ana?): List<Double>? {
    if (r == null || (r.k != "quad" && r.k != "lin")) return null
    if (r.k == "lin") return listOf(-r.c / r.b)
    val d = r.b * r.b - 4 * r.a * r.c
    if (d < -1e-12) return emptyList()
    if (abs(d) < 1e-12) return listOf(-r.b / (2 * r.a))
    val s = sqrt(d)
    return listOf((-r.b - s) / (2 * r.a), (-r.b + s) / (2 * r.a)).sorted()
}

internal fun sameSet(u: List<Double>?, v: List<Double>?) = u != null && v != null && u.size == v.size && u.indices.all { abs(u[it] - v[it]) < 1e-9 }
internal fun setTex(rs: List<Double>) = if (rs.isNotEmpty()) "S=\\{${rs.joinToString(",\\ ") { fr(it) }}\\}" else "S=\\emptyset"

internal val KIND_TXT = mapOf(
    "quad" to A("معادلة من الدرجة الثانية", "Quadratic equation"),
    "lin" to A("معادلة من الدرجة الأولى", "Linear equation"),
    "noeq" to A("أكمل المعادلة: ينقصها الطرف الآخر بعد =", "Finish the equation: it needs \"=\" and a right side"),
    "unsup" to A("خارج ما يحلّه المحلّل الآن", "Outside what the solver handles now"),
    "novar" to A("لا يوجد مجهول x", "There is no unknown x"),
    "empty" to A("اكتب معادلة", "Type an equation"),
)

/* ═══════════ fixtures (EM.data.tools) ═══════════ */

internal class Hist(val id: String, val kind: String, val day: Int, val time: String, val tex: String, val resTex: String?, val resTxt: Ar?, val go: String, val p: P = emptyMap())

internal object ToolsData {
    val cleared = mutableStateMapOf("g9" to false, "bac" to false)
    val history = mapOf(
        "g9" to listOf(
            Hist("h1", "calc", 0, "16:40", "\\frac{2}{3}+\\frac{1}{4}", "\\frac{11}{12}", null, "calc", p("expr" to listOf("2", "/", "3", "+", "1", "/", "4"))),
            Hist("h2", "solve", 0, "16:12", "x^{2}-7x+12=0", "x=3,\\ x=4", null, "solution", p("a" to 1, "b" to -7, "c" to 12)),
            Hist("h3", "check", 1, "19:05", "3(x-2)=2x+5", null, A("خطأ في السطر 2", "Error on line 2"), "check-work"),
            Hist("h4", "graph", 1, "18:30", "y=2x-1", null, A("مستقيم يمر بالنقطة (0, −1)", "A line through (0, −1)"), "graph-lab"),
            Hist("h5", "calc", 3, "17:20", "\\sqrt{8}", "2\\sqrt{2}", null, "calc", p("expr" to listOf("sqrt(", "8"))),
        ),
        "bac" to listOf(
            Hist("b1", "study", 0, "21:10", "f(x)=x-1+\\frac{4}{x+1}", null, A("دراسة كاملة · 6 خطوات", "Full study · 6 steps"), "fn-study"),
            Hist("b2", "solve", 0, "20:45", "2x^{2}-5x+3=0", "S=\\{1,\\ \\frac{3}{2}\\}", null, "solution", p("a" to 2, "b" to -5, "c" to 3)),
            Hist("b3", "calc", 1, "22:02", "\\ln e^{2}", "2", null, "calc", p("expr" to listOf("ln(", "e", "^2", ")"))),
            Hist("b4", "graph", 1, "21:30", "g(x)=e^{x}", null, A("مع f على المحاور نفسها", "With f on the same axes"), "graph-lab"),
            Hist("b5", "calc", 4, "18:15", "\\sqrt{12}", "2\\sqrt{3}", null, "calc", p("expr" to listOf("sqrt(", "1", "2"))),
        ),
    )
}

internal val H_IC = mapOf("calc" to ("calc" to ""), "solve" to ("steps" to "acc"), "check" to ("clipcheck" to "hint"), "graph" to ("graph" to "ok"), "study" to ("fx" to "gold"))
internal fun dayTxt(d: Int) = if (d == 0) t("اليوم", "Today") else if (d == 1) t("أمس", "Yesterday") else t("هذا الأسبوع", "This week")

/* ═══════════ motion (the CSS keyframes of the screen file) ═══════════ */

/**
 * a CSS entrance played once when the node appears (or when [key] changes):
 * fade-up (10 px rise), pop (scale .6 → 1), tl-pop (scale .4 → 1). Still in renders and with reduced motion.
 */
@Composable
internal fun Modifier.enter(kind: String = "fade-up", dur: Int = 240, delay: Int = 0, easing: Easing = Mo.dec, key: Any? = Unit): Modifier {
    val still = Mo.still
    val a = remember(key) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(key, still) {
        if (still) a.snapTo(1f)
        else if (a.value < 1f) {
            if (delay > 0) delay(delay.toLong())
            a.animateTo(1f, tween(dur, easing = easing))
        }
    }
    return graphicsLayer {
        val v = a.value
        when (kind) {
            "fade-up" -> { alpha = v.coerceIn(0f, 1f); translationY = 10f * density * (1f - v) }
            "pop" -> { val s = .6f + .4f * v; scaleX = s; scaleY = s; alpha = v.coerceIn(0f, 1f) }
            "tl-pop" -> { val s = .4f + .6f * v; scaleX = s; scaleY = s; alpha = v.coerceIn(0f, 1f) }
            "fade" -> alpha = v.coerceIn(0f, 1f)
        }
    }
}

/** @keyframes shake: plays each time [trigger] changes (and on first show when [onShow]) */
@Composable
internal fun Modifier.shake(trigger: Any?, dur: Int = 320, delay: Int = 0, onShow: Boolean = false): Modifier {
    val a = remember { Animatable(1f) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(trigger) {
        val play = !Mo.still && (!first[0] || onShow)
        first[0] = false
        if (play) {
            if (delay > 0) delay(delay.toLong())
            a.snapTo(0f); a.animateTo(1f, tween(dur, easing = LinearEasing))
        }
    }
    return graphicsLayer { translationX = shakeAt(a.value) * density }
}

private val SHAKE = floatArrayOf(0f, -6f, 6f, -4f, 3f, 0f)
private fun shakeAt(t: Float): Float {
    val p = t.coerceIn(0f, 1f) * 5f
    val i = p.toInt().coerceAtMost(4)
    return SHAKE[i] + (SHAKE[i + 1] - SHAKE[i]) * (p - i)
}

/* ═══════════ painting helpers ═══════════ */

/** CSS linear-gradient(<deg>, stops…) over a box (angles are physical, as in CSS) */
internal fun cssLinear(deg: Float, size: Size, vararg stops: Pair<Float, Color>): Brush {
    val r = deg * PI.toFloat() / 180f
    val dx = sin(r); val dy = -cos(r)
    val len = abs(size.width * dx) + abs(size.height * dy)
    val c = Offset(size.width / 2, size.height / 2)
    val h = Offset(dx * len / 2, dy * len / 2)
    return Brush.linearGradient(*stops, start = c - h, end = c + h)
}

internal fun Modifier.grad(deg: Float, vararg stops: Pair<Float, Color>): Modifier = drawBehind { drawRect(cssLinear(deg, size, *stops)) }

/** a 1px dashed border (CSS border-style: dashed) */
internal fun Modifier.dashBorder(color: Color, width: Dp = 1.dp, radius: Dp = 0.dp, dash: Float = 4f, gap: Float = 3f): Modifier = drawBehind {
    val w = width.toPx()
    drawRoundRect(
        color, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(radius.toPx()),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash * density, gap * density))),
    )
}

/** a dashed hairline along the top (or bottom) edge */
internal fun Modifier.dashLine(color: Color, top: Boolean = true, dash: Float = 4f, gap: Float = 3f): Modifier = drawBehind {
    val y = if (top) .5f * density else size.height - .5f * density
    drawLine(color, Offset(0f, y), Offset(size.width, y), density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash * density, gap * density)))
}

/** negative (or extra) vertical margins: CSS margin-block */
internal fun Modifier.vMargin(top: Dp = 0.dp, bottom: Dp = 0.dp): Modifier = layout { m, cs ->
    val p = m.measure(cs)
    val tp = top.roundToPx(); val bt = bottom.roundToPx()
    layout(p.width, (p.height + tp + bt).coerceAtLeast(0)) { p.place(0, tp) }
}

/** a 3D illustration (EMA.ill); every art the tools use exists, so the icon fallback of ART is never drawn */
@Composable
internal fun Art(name: String, size: Int, modifier: Modifier = Modifier) = Ill(name, size.dp, modifier)

/** .art-hero: the illustration on a soft radial glow */
@Composable
internal fun ArtHero(name: String, size: Int) {
    val c = L3.c
    Box(
        Modifier.drawBehind {
            val l = size.toFloat() * density * .08f; val tp = size.toFloat() * density * .12f; val b = size.toFloat() * density * .04f
            val w = this.size.width - 2 * l; val h = this.size.height - tp - b
            withTransform({ translate(l, tp); scale(1f, h / w, Offset.Zero) }) {
                drawCircle(Brush.radialGradient(listOf(mix(c.pri, .18f), Color.Transparent), center = Offset(w / 2, w / 2), radius = w / 2), w / 2, Offset(w / 2, w / 2))
            }
        },
        contentAlignment = Alignment.Center,
    ) { Art(name, size) }
}

/**
 * text sized with a bare `font-size` in the screen CSS: it keeps the body's line-height (1.55) and weight (400),
 * unlike the .t-* classes (1.3)
 */
@Composable
internal fun cssT(px: Float, w: Int = 400, lh: Float = 1.55f) = TextStyle(fontFamily = L3.f.body, fontSize = L3.t.sz(px), fontWeight = FontWeight(w), lineHeight = lh.em)

/**
 * .overline as the prototype lays it out: micro 600 on the body line-height (1.55). [strut] = an inline span in a
 * block (its line box is the 16-px body strut, 24.8 high).
 */
@Composable
internal fun OverlineT(txt: String, modifier: Modifier = Modifier, strut: Boolean = false, color: Color = L3.c.ink3) {
    val st = L3.t.overline.copy(lineHeight = 1.55.em)
    val tx = if (EM.st.lang == "en") txt.uppercase() else txt
    if (!strut) Tx(tx, modifier, style = st, color = color)
    else Box(modifier.heightIn(min = 24.8.dp), contentAlignment = Alignment.BottomStart) { Tx(tx, Modifier.padding(bottom = 2.dp), style = st, color = color) }
}

/**
 * text-wrap: balance (headings) or pretty (no single-word last line), which Compose does not do: the width is
 * narrowed until the lines even out, keeping the line count.
 */
@Composable
internal fun Wrapped(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = Color.Unspecified, balance: Boolean = true, maxWidth: Dp = Dp.Unspecified) {
    val tm = androidx.compose.ui.text.rememberTextMeasurer()
    val dens = androidx.compose.ui.platform.LocalDensity.current
    val dir = LocalLayoutDirection.current
    val ink = if (color != Color.Unspecified) color else L3.c.ink
    androidx.compose.foundation.layout.BoxWithConstraints(modifier, contentAlignment = Alignment.TopCenter) {
        val full = with(dens) { (if (maxWidth != Dp.Unspecified) minOf(maxWidth, this@BoxWithConstraints.maxWidth) else this@BoxWithConstraints.maxWidth).roundToPx() }
        val st = style.copy(color = ink, textAlign = TextAlign.Center)
        val w = remember(text, st, full, balance) {
            fun lay(px: Int) = tm.measure(text, st, constraints = androidx.compose.ui.unit.Constraints(maxWidth = px), layoutDirection = dir)
            val base = lay(full)
            val n = base.lineCount
            if (n < 2) full
            else if (balance) {
                var lo = full / n; var hi = full
                while (hi - lo > 2) { val mid = (lo + hi) / 2; if (lay(mid).lineCount > n) lo = mid else hi = mid }
                hi
            } else {
                fun lastWords(r: androidx.compose.ui.text.TextLayoutResult) = text.substring(r.getLineStart(r.lineCount - 1)).trim().split(Regex("\\s+")).size
                var px = full; var r = base
                var guard = 0
                while (lastWords(r) < 2 && guard < 40) { px -= with(dens) { 4.dp.roundToPx() }; r = lay(px); guard++; if (r.lineCount > n) { px = full; break } }
                px
            }
        }
        androidx.compose.foundation.text.BasicText(text, Modifier.width(with(dens) { w.toDp() }), style = st)
    }
}

/** text in a fixed style (no inherited markup surprises) */
@Composable
internal fun Txt(text: String, style: TextStyle, color: Color = Color.Unspecified, modifier: Modifier = Modifier, align: TextAlign? = null, maxLines: Int = Int.MAX_VALUE) =
    Tx(text, modifier, style = style, color = color, align = align, maxLines = maxLines)

/** CSS font shorthand for the maths font (f-math) */
@Composable
internal fun mathStyle(px: Float, w: Int = 400, line: Float = 1.3f) = TextStyle(fontFamily = L3.f.math, fontSize = L3.t.sz(px), fontWeight = FontWeight(w), lineHeight = line.em)

/* ═══════════ shared blocks ═══════════ */

/** .tl-prob.card: the problem card (overline row + display maths); [art] sits at the end side (.tl-hasart) */
@Composable
internal fun ProbCard(label: String, tex: String, modifier: Modifier = Modifier, tag: (@Composable () -> Unit)? = null, art: (@Composable () -> Unit)? = null, extra: @Composable ColumnScope.() -> Unit = {}) {
    val c = L3.c
    val sh = r(16.dp)
    Box(
        modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
            .grad(135f, 0f to c.priSoft, .72f to c.surface).border(1.dp, mix(c.pri, .18f, c.line), sh),
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = if (art != null) 92.dp else 16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OverlineT(label)
                tag?.invoke()
            }
            MB(tex, Modifier.padding(vertical = 8.dp))
            extra()
        }
        if (art != null) Box(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) { art() }
    }
}

/** maths aligned to the start of its line (.mb with justify-content:flex-start; pushed right in RTL) */
@Composable
internal fun MStart(tex: String, px: Float, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) { M(tex, size = L3.t.sz(px), color = color) }
}

/** .tl-slate: the lines of one transformation on one slate, dashed rules between them */
@Composable
internal fun Slate(texs: List<String>, px: Float = 19.52f, modifier: Modifier = Modifier) {
    val c = L3.c
    Column(modifier.padding(vertical = 8.dp).fillMaxWidth().clip(r(12.dp)).background(c.surface2).padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        texs.forEachIndexed { i, x ->
            MStart(x, px, (if (i > 0) Modifier.dashLine(mix(c.ink3, .28f)) else Modifier).padding(vertical = 3.dp))
        }
    }
}

/** .steps-tl: the timeline rail (padding-inline-start 36, a 2.5 px gradient rail at 13) */
@Composable
internal fun Timeline(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier.fillMaxWidth().drawBehind {
            val w = 2.5f * density
            val x = if (rtl) size.width - 13f * density - w else 13f * density
            val top = 14f * density; val bot = size.height - 14f * density
            if (bot > top) drawRoundRect(Brush.verticalGradient(listOf(c.pri, mix(c.pri, .2f, c.line)), startY = top, endY = bot), Offset(x, top), Size(w, bot - top), CornerRadius(w / 2))
        }.padding(start = 36.dp),
    ) { Column(Modifier.fillMaxWidth(), content = content) }
}

/** .step .n: the step number on the rail */
@Composable
internal fun StepN(done: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = L3.c
    var m = modifier.size(28.dp)
    if (done) m = m.dropShadow(CircleShape, Shadow(radius = 10.dp, spread = (-4).dp, offset = DpOffset(0.dp, 4.dp), color = mix(c.pri, .8f)))
    m = m.dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg))
    Box(
        m.clip(CircleShape).background(if (done) c.pri else c.surface).border(2.dp, if (done) c.pri else c.line2, CircleShape),
        contentAlignment = Alignment.Center,
    ) { CompositionLocalProvider(com.ahmadmol.enmath.l3.ui.LocalInk provides if (done) c.onPri else c.ink3) { content() } }
}

@Composable
internal fun StepNum(n: String, done: Boolean, modifier: Modifier = Modifier) = StepN(done, modifier) {
    Txt(n, L3.t.num(12f, 700, 1f), color = if (done) L3.c.onPri else L3.c.ink3)
}

/** places [n] on the rail, 36 to the start of a step block, [top] from its top */
@Composable
internal fun RailStep(top: Dp, n: @Composable (Modifier) -> Unit, modifier: Modifier = Modifier, block: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth()) {
        block()
        n(Modifier.align(Alignment.TopStart).offset(x = (-35).dp, y = top + 1.dp))
    }
}

/** .tl-whyb: «لماذا؟» with a turning chevron */
@Composable
internal fun WhyBtn(open: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = L3.c
    val rot by animateFloatAsState(if (open) 180f else 0f, tween(Mo.sm, easing = Mo.std), label = "why")
    Row(
        modifier.heightIn(min = 40.dp).press(onClick = onClick).clip(com.ahmadmol.enmath.l3.ui.Pill).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt(t("لماذا؟", "Why?"), L3.t.labelS.copy(fontWeight = FontWeight.W600), color = c.pri)
        Ic("chevD", Modifier.graphicsLayer { rotationZ = rot }, size = 16.dp, color = c.pri)
    }
}

/** .tl-why: the reason, on a soft slate */
@Composable
internal fun WhyBox(text: String, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(modifier.fillMaxWidth().enter("fade-up", Mo.md).clip(r(12.dp)).background(c.surface2).padding(12.dp)) {
        Tx(text, style = L3.t.bodyS.copy(lineHeight = 1.65.em), color = c.ink2)
    }
}

/* ═══════════ the keypad dock (solver, check my work, keypad) ═══════════ */

/** .tl-dock: quick keys bar + the one keypad, on a raised tray */
@Composable
internal fun Dock(mf: MField, hint: String, tabs: List<String>, action: String?, keys: List<String> = listOf("=", "x²", "(", ")"), onEnter: () -> Unit) {
    val c = L3.c
    Column(
        Modifier.fillMaxWidth()
            .dropShadow(RectangleShape, Shadow(radius = 30.dp, spread = (-22).dp, offset = DpOffset(0.dp, (-14).dp), color = Color.Black.copy(alpha = .3f)))
            .grad(180f, 0f to c.surface2, 1f to mix(c.surface3, .45f, c.surface2))
            .drawBehind { drawLine(c.line, Offset(0f, .5f * density), Offset(size.width, .5f * density), density) },
    ) {
        val outer = LocalLayoutDirection.current
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                keys.forEach { k ->
                    val sh = r(10.dp)
                    Box(
                        Modifier.press(scale = 1f, dy = 1.dp) {
                            if (k == "x²") { mf.press("x"); mf.press("pow"); mf.press("2"); mf.press("right") } else mf.press(k)
                        }.widthIn(min = 48.dp).heightIn(min = 40.dp).hl(sh, c).clip(sh).background(c.surface)
                            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = mix(c.ink, .08f)))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) { Txt(k, mathStyle(18.4f, line = 1f).copy(textDirection = TextDirection.Ltr), color = c.ink) }  // Ltr: a lone bracket is not mirrored
                }
                // the hint keeps the page's direction (span { direction: rtl }) and sits at the right end
                CompositionLocalProvider(LocalLayoutDirection provides outer) {
                    Txt(hint, cssT(12f), color = c.ink3, modifier = Modifier.weight(1f), align = if (outer == LayoutDirection.Rtl) TextAlign.Start else TextAlign.End)
                }
            }
        }
        // .tl-dock .kp: transparent, no top rule, the softer 13-px keys and the glossy enter key (= the player's skin)
        Keypad(mf, Modifier.fillMaxWidth(), tabs = tabs, action = action, onEnter = onEnter, style = "pl")
    }
}

/** the bottom inset of the drawn device chrome, for trays that reach the bottom edge */
@Composable
internal fun bottomInset(): Dp = LocalInsets.current.bottom
