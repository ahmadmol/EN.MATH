package com.ahmadmol.enmath.l3.sec.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix

/** draws SVG <text>: [x] per [anchor] (start / middle / end), [y] is the baseline; sizes in SVG user units × [k] */
private fun DrawScope.svgText(
    tm: TextMeasurer, s: String, x: Float, y: Float, k: Float, size: Float, fam: FontFamily, w: Int, color: Color,
    anchor: String = "middle", alpha: Float = 1f,
) {
    if (alpha <= 0f) return
    val st = TextStyle(fontFamily = fam, fontWeight = FontWeight(w), fontSize = (size * k).toSp(), fontFeatureSettings = "tnum")
    val r = tm.measure(s, st)
    val tx = x * k - when (anchor) { "start" -> 0f; "end" -> r.size.width.toFloat(); else -> r.size.width / 2f }
    drawText(r, color.copy(alpha = color.alpha * alpha), Offset(tx, y * k - r.firstBaseline))
}

/**
 * barChart(vals, labels, {today, goal, goalLbl}) of progress.js: a 320 × [h] SVG, bars 10 apart; time runs with the reading
 * direction (Saturday at the right in Arabic). Bars grow (0.75 s, 55 ms apart), future days fade in, values follow.
 */
@Composable
internal fun BarChart(vals: List<Int>, labels: List<String>, today: Int?, goal: Int?, goalLbl: String, key: Any?, h: Float = 160f) {
    val c = L3.c
    val tm = rememberTextMeasurer()
    val rtl = rtl()
    val body = L3.t.bodyFam
    val latin = L3.f.latin
    val clock = rememberClock(1100, key)
    Canvas(Modifier.fillMaxWidth().aspectRatio(320f / h)) {
        val k = size.width / 320f
        val W = 320f; val H = h; val top = 18f; val bot = 24f; val n = vals.size; val gap = 10f
        val mx = (maxOf(goal ?: 0, vals.maxOrNull() ?: 0) * 1.15f).let { if (it == 0f) 1f else it }
        val bw = (W - gap * (n + 1)) / n
        fun y(v: Float) = H - bot - (v / mx) * (H - top - bot)
        val ms = clock.value
        val gb0 = mix(c.pri, .7f, Color.White); val ga0 = mix(c.acc, .65f, Color.White)
        vals.forEachIndexed { i, v ->
            val kk = if (rtl) n - 1 - i else i
            val x = gap + kk * (bw + gap)
            val fut = today != null && i > today
            val isToday = i == today
            val hv = if (fut) maxOf(14f, (goal ?: 0) / mx * (H - top - bot)) else maxOf(if (v > 0) 3f else 0f, H - bot - y(v.toFloat()))
            val yy = if (fut) H - bot - hv else y(v.toFloat())
            if (fut) {
                val a = ease(ms, 300, 400, Mo.std)
                if (a > 0f) drawRoundRect(
                    c.line2, Offset(x * k, yy * k), Size(bw * k, hv * k), CornerRadius(4 * k), alpha = a,
                    style = Stroke(1f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * k, 3 * k))),
                )
            } else if (hv > 0f) {
                val g = ease(ms, i * 55, 750, Mo.dec)
                val hh = hv * g
                if (hh > 0f) {
                    val t0 = (yy + hv - hh) * k
                    val brush = Brush.verticalGradient(listOf(if (isToday) ga0 else gb0, if (isToday) c.acc else c.pri), startY = t0, endY = t0 + hh * k)
                    drawRoundRect(brush, Offset(x * k, t0), Size(bw * k, hh * k), CornerRadius(4 * k, minOf(4f, hh / 2) * k))
                }
            }
            if (!fut && v > 0) svgText(tm, "$v", x + bw / 2, yy - 5, k, 11f, latin, 600, c.ink2, alpha = ease(ms, 550, 400, Mo.std))
            svgText(tm, labels[i], x + bw / 2, H - 6, k, 10.5f, body, if (isToday) 700 else 500, if (isToday) c.ink else c.ink3)
        }
        if (goal != null && goal > 0) {
            val gy = y(goal.toFloat())
            drawLine(c.ink3, Offset(0f, gy * k), Offset(W * k, gy * k), 1.2f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * k, 4 * k)))
            svgText(tm, goalLbl, if (rtl) 2f else W - 2f, gy - 4, k, 10f, body, 600, c.ink3, anchor = if (rtl) "start" else "end")
        }
    }
}

/**
 * lineChart(vals, labels, {min, max}) of progress.js: 320 × 130, grid at 25/50/75, a soft area, the line draws itself
 * (1.2 s), dots pop in one after another, the last value is labelled.
 */
@Composable
internal fun LineChart(vals: List<Int>, labels: List<String>, min: Float, max: Float, key: Any?) {
    val c = L3.c
    val tm = rememberTextMeasurer()
    val rtl = rtl()
    val body = L3.t.bodyFam
    val latin = L3.f.latin
    val clock = rememberClock(1300, key)
    Canvas(Modifier.fillMaxWidth().aspectRatio(320f / 130f)) {
        val k = size.width / 320f
        val W = 320f; val H = 130f; val top = 16f; val bot = 22f; val side = 14f
        val n = vals.size
        fun x(i: Int): Float { val kk = if (rtl) n - 1 - i else i; return side + (kk.toFloat() / (n - 1)) * (W - 2 * side) }
        fun y(v: Float) = H - bot - ((v - min) / (max - min)) * (H - top - bot)
        val ms = clock.value
        for (g in listOf(25f, 50f, 75f)) {
            drawLine(c.line, Offset(side * k, y(g) * k), Offset((W - side) * k, y(g) * k), 1f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2 * k, 4 * k)))
        }
        // area
        val aA = ease(ms, 700, 600, Mo.std)
        if (aA > 0f) {
            val p = Path()
            vals.forEachIndexed { i, v -> if (i == 0) p.moveTo(x(i) * k, y(v.toFloat()) * k) else p.lineTo(x(i) * k, y(v.toFloat()) * k) }
            p.lineTo(x(n - 1) * k, (H - bot) * k); p.lineTo(x(0) * k, (H - bot) * k); p.close()
            val topY = vals.minOf { y(it.toFloat()) } * k
            drawPath(p, Brush.verticalGradient(listOf(c.pri.copy(alpha = .28f), c.pri.copy(alpha = 0f)), startY = topY, endY = (H - bot) * k), alpha = aA)
        }
        // line (stroke-dashoffset 1 → 0)
        val line = Path()
        vals.forEachIndexed { i, v -> if (i == 0) line.moveTo(x(i) * k, y(v.toFloat()) * k) else line.lineTo(x(i) * k, y(v.toFloat()) * k) }
        val d = ease(ms, 100, 1200, Mo.std)
        if (d > 0f) {
            val st = Stroke(2.5f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (d >= 1f) drawPath(line, c.pri, style = st)
            else {
                val pm = PathMeasure(); pm.setPath(line, false)
                val seg = Path(); pm.getSegment(0f, pm.length * d, seg, true)
                drawPath(seg, c.pri, style = st)
            }
        }
        // dots + labels
        vals.forEachIndexed { i, v ->
            val e = ease(ms, 250 + i * 120, 400, Mo.spring2)
            if (e > 0f) {
                val r = (if (i == n - 1) 5f else 3.5f) * k * (.6f + .4f * e)
                val a = e.coerceIn(0f, 1f)
                val ctr = Offset(x(i) * k, y(v.toFloat()) * k)
                drawCircle(c.surface, r, ctr, alpha = a)
                drawCircle(c.pri, r, ctr, alpha = a, style = Stroke(2.5f * k * (.6f + .4f * e)))
            }
            svgText(tm, labels[i], x(i), H - 5, k, 10.5f, body, 500, c.ink3)
        }
        val li = n - 1
        svgText(tm, "${vals[li]}%", x(li), y(vals[li].toFloat()) - 10, k, 11f, latin, 600, c.ink2, alpha = ease(ms, 550, 400, Mo.std))
    }
}
