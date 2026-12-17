package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.octPath
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow

private fun t(ar: String, en: String) = EM.t(ar, en)
private fun A(ar: String, en: String) = ar to en
private fun T(p: Pair<String, String>) = EM.T(p)
/** M(tex) inside Tx markup */
internal fun m(tex: String) = "\$" + tex + "\$"
private const val L = "ABCD"
private val R16 = RoundedCornerShape(16.dp)

/** the maths inside an option (.gm-opt .m: 1.35rem) */
@Composable
private fun OptM(tex: String) = M(tex, size = L3.t.sz(21.6f))

/* ═══════════ G1 · number line ═══════════ */

private class G1(val tex: String, val v: Double, val wrong: List<Double>, val why: Pair<String, String>)

internal fun g1Rounds(): List<Rd> = listOf(
    G1("\\frac{3}{4}", 0.75, listOf(1.5, -0.75, 0.25), A("3/4 بين 0 و1، أقرب إلى 1.", "3/4 sits between 0 and 1, nearer 1.")),
    G1("-\\frac{3}{2}", -1.5, listOf(1.5, -0.5, -1.25), A("−3/2 = −1.5، في منتصف المسافة بين −1 و−2.", "−3/2 = −1.5, halfway between −1 and −2.")),
    G1("\\sqrt{2}", 1.41, listOf(0.71, 1.9, -1.41), A("√2 ≈ 1.41 لأن 1.4² = 1.96.", "√2 ≈ 1.41 because 1.4² = 1.96.")),
    G1("-0.5", -0.5, listOf(0.5, -1.5, -1.0), A("−0.5 على يسار الصفر بنصف وحدة.", "−0.5 is half a unit left of zero.")),
    G1("\\frac{5}{4}", 1.25, listOf(0.8, 1.75, -1.25), A("5/4 = 1 + 1/4.", "5/4 = 1 + 1/4.")),
    G1("\\pi-3", 0.14, listOf(1.14, -0.14, 0.86), A("π ≈ 3.14، فـ π − 3 ≈ 0.14: قريب جدًا من الصفر.", "π ≈ 3.14, so π − 3 ≈ 0.14: very close to zero.")),
).map { r ->
    val xs = (listOf(r.v) + r.wrong).sorted()
    Rd(
        prompt = "${t("أين يقع", "Where is")} ${m(r.tex)}${t("؟", "?")}", cls = "four", noShuffle = true, why = T(r.why),
        opts = xs.mapIndexed { i, x -> Opt(x == r.v, L[i].toString()) { s -> G1Key(L[i].toString(), s) } },
        vis = { rs -> G1Vis(xs, r.v, rs) },
    )
}

@Composable
private fun G1Key(l: String, s: OS) {
    val c = L3.c; val gc = Tint.c
    val bg = when { s.ok -> c.ok; s.bad -> c.bad; else -> mix(gc.gc, .14f, c.surface) }
    val fg = if (s.ok || s.bad) Color.White else if (c.dark) gc.gcl else gc.gcx
    Box(Modifier.size(38.dp).clip(CircleShape).background(bg).insetCss(CircleShape, 0f, -2f, 0f, gc.gc.a(.28f)), contentAlignment = Alignment.Center) {
        Tx(l, style = L3.t.num(19.2f, 700, 1f), color = fg)
    }
}

@Composable
private fun G1Vis(xs: List<Double>, v: Double, rs: RS) {
    val c = L3.c; val gc = Tint.c
    val mark = rs.pick?.let { p -> xs.mapIndexed { j, x -> if (x == v) "ok" else if (j == p) "bad" else "" } }
    Wrap(
        Modifier.shadowCss(R16, 0f, 12f, 24f, -18f, gc.gcd), border = mix(gc.gc, .30f, c.line),
        pad = PaddingValues(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 20.dp), lift = true,
        bg = {
            drawRect(Brush.verticalGradient(listOf(c.surface, mix(gc.gc, .08f, c.surface))))
            // the ruler under the track (::after): a 2px rail with 7px ticks every 12px
            val k = density; val col = gc.gc.a(.42f)
            val x0 = 16 * k; val x1 = size.width - 16 * k; val y0 = size.height - 9 * k - 7 * k
            clipRect(x0, y0, x1, y0 + 7 * k) {
                drawRect(col, Offset(x0, y0), Size(x1 - x0, 2 * k))
                var x = x0; while (x < x1) { drawRect(col, Offset(x, y0), Size(2 * k, 7 * k)); x += 12 * k }
            }
        },
    ) { NumLine(xs, L.map { it.toString() }, mark, rs.pick) }
}

/* ═══════════ G2 · balance ═══════════ */

private class G2(val tex: String, val l: String, val r: String, val fl: (Double) -> Double, val fr: (Double) -> Double, val ans: Int, val wrong: List<Int>, val why: Pair<String, String>)

internal fun g2Rounds(): List<Rd> = listOf(
    G2("2x+3=11", "2x + 3", "11", { 2 * it + 3 }, { 11.0 }, 4, listOf(3, 5, 7), A("2x = 8 ومنه x = 4.", "2x = 8, so x = 4.")),
    G2("3x-2=10", "3x − 2", "10", { 3 * it - 2 }, { 10.0 }, 4, listOf(3, 6, 2), A("3x = 12 ومنه x = 4.", "3x = 12, so x = 4.")),
    G2("5x+1=16", "5x + 1", "16", { 5 * it + 1 }, { 16.0 }, 3, listOf(2, 4, 5), A("5x = 15 ومنه x = 3.", "5x = 15, so x = 3.")),
    G2("\\frac{x}{2}+3=7", "x ÷ 2 + 3", "7", { it / 2 + 3 }, { 7.0 }, 8, listOf(2, 4, 10), A("x/2 = 4 ومنه x = 8.", "x/2 = 4, so x = 8.")),
    G2("4x-7=x+5", "4x − 7", "x + 5", { 4 * it - 7 }, { it + 5 }, 4, listOf(2, 3, 6), A("3x = 12 ومنه x = 4. حدود x تجتمع في طرف واحد.", "3x = 12, so x = 4. Gather the x terms on one side.")),
    G2("2(x+1)=14", "2(x + 1)", "14", { 2 * (it + 1) }, { 14.0 }, 6, listOf(7, 5, 12), A("x + 1 = 7 ومنه x = 6.", "x + 1 = 7, so x = 6.")),
).map { r ->
    Rd(
        prompt = "${t("أي قيمة لـ", "Which value of")} ${m("x")} ${t("توازن الميزان؟", "balances the scale?")}", why = T(r.why),
        opts = (listOf(r.ans) + r.wrong).map { v -> Opt(v == r.ans, v) { OptM("x=$v") } },
        vis = { rs -> G2Vis(r, rs) },
    )
}

@Composable
private fun G2Vis(r: G2, rs: RS) {
    val c = L3.c; val gc = Tint.c
    val v = (rs.opt?.v as? Int)?.toDouble()
    val a = v?.let(r.fl); val b = v?.let(r.fr)
    val tilt = if (v == null || rs.ok == true) 0f else ((b!! - a!!) * 2.4).toFloat().coerceIn(-14f, 14f)
    val beam = remember { Animatable(0f) }
    LaunchedEffect(tilt) { if (Mo.still) beam.snapTo(tilt) else beam.animateTo(tilt, tween(Mo.xl, easing = Mo.spring)) }
    val ink = BalInk(c.ink3, c.mathInk, c.ink2, c.okCont, c.ok)
    Wrap(
        border = mix(gc.gc, .26f, c.line), pad = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 0.dp),
        bg = {
            val k = density; val dot = gc.gc.a(.16f)
            var y = 0f; while (y < size.height) { var x = 0f; while (x < size.width) { drawCircle(dot, 1.65f * k, Offset(x + 7 * k, y + 7 * k)); x += 14 * k }; y += 14 * k }
            drawRect(Brush.verticalGradient(listOf(mix(gc.gcd, .20f, c.surface2), mix(gc.gcd, .34f, c.surface2)), startY = size.height - 11 * k, endY = size.height), Offset(0f, size.height - 11 * k), Size(size.width, 11 * k))
        },
    ) {
        VCanvas(320f, 176f) { balance(r.l, r.r, beam.value, a?.let(::jn), b?.let(::jn), rs.ok == true, ink) }
    }
    MB(r.tex, Modifier.padding(vertical = 8.dp), size = L3.t.sz(20f))
}

/* ═══════════ G3 · fraction ship ═══════════ */

internal fun g3Rounds(): List<Rd> = listOf(
    Triple(2 to 3, 3 to 5, 0), Triple(5 to 8, 3 to 4, 1), Triple(4 to 6, 2 to 3, 2), Triple(7 to 10, 2 to 3, 0), Triple(3 to 7, 4 to 9, 1), Triple(5 to 12, 1 to 2, 1),
).map { (a, b, ans) ->
    val big = if (ans == 1) b else a
    val why = "${m("${a.first}\\times ${b.second}=${a.first * b.second}")} ${t("و", "and")} ${m("${b.first}\\times ${a.second}=${b.first * a.second}")}" +
        if (ans == 2) t("، فهما متساويان.", ", so they are equal.") else t("، فالأكبر ", ", so the larger is ") + m("\\frac{${big.first}}{${big.second}}") + "."
    Rd(
        prompt = t("قُد السفينة نحو الكسر الأكبر", "Steer toward the larger fraction"), cls = "gm-gates", noShuffle = true, why = why,
        opts = listOf(
            Opt(ans == 0) { Gate(a.first, a.second) },
            Opt(ans == 1) { Gate(b.first, b.second) },
            Opt(ans == 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Ic("swap", size = 20.dp); Tx(t("متساويان", "Equal"), style = L3.t.base.copy(fontWeight = FontWeight.W600))
                }
            },
        ),
        vis = { rs ->
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val sign = when (rs.pick) { null -> null; 2 -> 0; 0 -> if (rtl) 1 else -1; else -> if (rtl) -1 else 1 }
            Lane(sign, rs.pick != null, rs.i)
        },
    )
}

@Composable
private fun Gate(a: Int, b: Int) {
    val c = L3.c; val gc = Tint.c
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val sh = RoundedCornerShape(4.dp)
        Box(
            Modifier.fillMaxWidth(.72f).height(8.dp).clip(sh).drawBehind {
                val k = density; var x = 0f
                while (x < size.width) { drawRect(gc.gc2, Offset(x, 0f), Size(9 * k, size.height)); drawRect(c.surface2, Offset(x + 9 * k, 0f), Size(5 * k, size.height)); x += 14 * k }
            }.insetCss(sh, 0f, -2f, 0f, Color.Black.a(.12f)),
        )
        OptM("\\frac{$a}{$b}")
    }
}

/* ═══════════ G5 · angle puzzles ═══════════ */

internal fun g5Rounds(): List<Rd> = listOf(
    listOf(t("ما الزاوية المجهولة في المثلث؟", "What is the missing angle?"), 70, listOf(80, 60, 110), A("مجموع زوايا المثلث 180°: 180 − 50 − 60 = 70°.", "Angles in a triangle sum to 180°: 180 − 50 − 60 = 70°.")),
    listOf(t("ما الزاوية المجاورة على المستقيم؟", "What is the adjacent angle on the line?"), 55, listOf(65, 45, 125), A("زاويتان على مستقيم واحد مجموعهما 180°: 180 − 125 = 55°.", "Angles on a straight line sum to 180°: 180 − 125 = 55°.")),
    listOf(t("المثلث متساوي الساقين. ما زاوية القاعدة؟", "Isosceles triangle. What is a base angle?"), 70, listOf(40, 140, 50), A("زاويتا القاعدة متساويتان: (180 − 40) ÷ 2 = 70°.", "Base angles are equal: (180 − 40) ÷ 2 = 70°.")),
    listOf(t("ما الزاوية المحيطية؟", "What is the inscribed angle?"), 50, listOf(100, 200, 80), A("المحيطية نصف المركزية التي تحصر القوس نفسه: 100 ÷ 2 = 50°.", "An inscribed angle is half the central angle on the same arc: 100 ÷ 2 = 50°.")),
    listOf(t("ما قياس زاوية السداسي المنتظم؟", "What is the interior angle of a regular hexagon?"), 120, listOf(108, 135, 60), A("مجموع زوايا السداسي (6 − 2) × 180 = 720°، وكل زاوية 720 ÷ 6 = 120°.", "A hexagon's angles sum to (6 − 2) × 180 = 720°; each is 720 ÷ 6 = 120°.")),
).mapIndexed { k, row ->
    val q = row[0] as String; val ans = row[1] as Int
    @Suppress("UNCHECKED_CAST") val wrong = row[2] as List<Int>
    @Suppress("UNCHECKED_CAST") val why = row[3] as Pair<String, String>
    Rd(prompt = q, why = T(why), opts = (listOf(ans) + wrong).map { v -> Opt(v == ans, v) { s -> Deg(v, s) } }, vis = { rs -> G5Vis(k, rs) })
}

@Composable
private fun Deg(v: Int, s: OS) {
    val c = L3.c; val gc = Tint.c
    val col = when { s.ok -> c.ok; s.bad -> c.bad; else -> mix(gc.gc, .70f, c.ink3) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.padding(top = 4.dp).size(16.dp, 8.dp)) {
            val k = density
            drawArc(col, 180f, 180f, false, Offset(1 * k, 1 * k), Size(14 * k, 14 * k), style = Stroke(2 * k))
        }
        Tx("⁦$v°⁩", style = L3.t.num(20f, 600, 1.3f))
    }
}

@Composable
private fun G5Vis(k: Int, rs: RS) {
    val c = L3.c; val gc = Tint.c
    val arc = kfProgress(rs.pick, 700, run = rs.ok == true)
    val bl = kfProgress(rs.pick, 1000, run = rs.ok == false)
    Wrap(
        border = mix(gc.gc, .34f, c.line),
        bg = {
            drawRect(if (c.dark) mix(gc.gc, .06f, c.surface) else mix(gc.gcl, .12f, c.surface))
            gridLines(14.dp.toPx(), 1.dp.toPx(), gc.gcd.a(.09f))
        },
    ) {
        VCanvas(320f, geoH(k)) { cc ->
            val p = bl(); val ph = (p * 2f) % 1f
            val blink = if (p >= 1f) 1f else if (ph < .5f) 1f - .7f * E_EASE.transform(ph / .5f) else .3f + .7f * E_EASE.transform((ph - .5f) / .5f)
            geo(k, cc, gc, rs.ok, Mo.dec.transform(arc()), blink)
        }
    }
}

/* ═══════════ G6 · mental maths ═══════════ */

internal fun g6Rounds(): List<Rd> = listOf(
    listOf("\\frac{2}{3}+\\frac{1}{3}", "1", listOf("\\frac{3}{6}", "\\frac{2}{9}", "3"), A("المقام واحد: 2/3 + 1/3 = 3/3 = 1.", "Same denominator: 3/3 = 1.")),
    listOf("0.5\\times 0.4", "0.2", listOf("2", "0.02", "0.9"), A("نصف 0.4 هو 0.2.", "Half of 0.4 is 0.2.")),
    listOf("\\sqrt{81}", "9", listOf("8", "40.5", "18"), A("9 × 9 = 81.", "9 × 9 = 81.")),
    listOf("2^{5}", "32", listOf("10", "25", "16"), A("2 × 2 × 2 × 2 × 2 = 32.", "2 × 2 × 2 × 2 × 2 = 32.")),
    listOf("15\\%\\ \\text{${t("من", "of")}}\\ 60", "9", listOf("6", "15", "12"), A("10% من 60 = 6، و5% = 3، فالمجموع 9.", "10% of 60 is 6 and 5% is 3: 9.")),
    listOf("(-4)^{2}", "16", listOf("-16", "-8", "8"), A("سالب × سالب = موجب: (−4)(−4) = 16.", "Negative × negative is positive: 16.")),
    listOf("\\frac{1}{2}\\div\\frac{1}{4}", "2", listOf("\\frac{1}{8}", "\\frac{1}{2}", "4"), A("القسمة على 1/4 ضرب في 4: 1/2 × 4 = 2.", "Dividing by 1/4 is multiplying by 4: 2.")),
    listOf("\\frac{3}{4}-\\frac{1}{2}", "\\frac{1}{4}", listOf("\\frac{2}{2}", "\\frac{1}{2}", "1"), A("3/4 − 2/4 = 1/4.", "3/4 − 2/4 = 1/4.")),
).map { row ->
    val q = row[0] as String; val ans = row[1] as String
    @Suppress("UNCHECKED_CAST") val wrong = row[2] as List<String>
    @Suppress("UNCHECKED_CAST") val why = row[3] as Pair<String, String>
    Rd(prompt = t("احسب ذهنيًا", "Work it out in your head"), why = T(why), opts = (listOf(ans) + wrong).map { v -> Opt(v == ans, v) { OptM(v) } }, vis = { rs -> G6Vis(q, rs) })
}

@Composable
private fun G6Vis(q: String, rs: RS) {
    val c = L3.c; val gc = Tint.c
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // the gold lane: 6 s, linear, frozen by the answer (static renders show its end state, as the site does)
    val bar = remember { Animatable(1f) }
    LaunchedEffect(Unit) { if (EM.st.static) bar.snapTo(0f) else bar.animateTo(0f, tween(6000, easing = LinearEasing)) }
    LaunchedEffect(rs.pick) { if (rs.pick != null) bar.stop() }
    Column(
        Modifier.fillMaxWidth().elev(1, R16, c).hl(R16, c).clip(R16).background(c.surface)
            .drawBehind {
                val w = size.width * .36f; val x0 = if (rtl) 0f else size.width - w
                clipRect(x0, 0f, x0 + w, size.height) { translate(x0, 0f) { stripes(w, size.height, -62f, 14 * density, listOf(12 * density to 14 * density), gc.gc.a(.10f)) } }
                drawRect(Brush.horizontalGradient(listOf(gc.gc, gc.gc2)), size = Size(size.width, 4 * density))
            }
            .border(1.dp, mix(gc.gc, .26f, c.line), R16).padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        MB(q, Modifier.padding(vertical = 8.dp), size = L3.t.mathL)
        val sh = RoundedCornerShape(5.dp)
        Box(
            Modifier.padding(top = 12.dp).fillMaxWidth().height(10.dp).clip(sh).drawBehind {
                val k = density; var x = 0f
                while (x < size.width) { drawRect(c.surface2, Offset(x, 0f), Size(14 * k, size.height)); drawRect(c.surface3, Offset(x + 14 * k, 0f), Size(2 * k, size.height)); x += 16 * k }
            }.insetCss(sh, 0f, 1f, 2f, Color.Black.a(.08f)),
        ) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width * bar.value
                if (w > .5f) {
                    val x0 = if (rtl) size.width - w else 0f
                    val light = mix(c.gold, .70f, Color.White)
                    drawRoundRect(c.gold.a(.25f), Offset(x0 - 2 * density, -2 * density), Size(w + 4 * density, size.height + 4 * density), CornerRadius(7 * density))
                    drawRoundRect(
                        Brush.horizontalGradient(if (rtl) listOf(c.gold, light) else listOf(light, c.gold), startX = x0, endX = x0 + w),
                        Offset(x0, 0f), Size(w, size.height), CornerRadius(5 * density),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            val st = L3.t.micro.copy(fontWeight = FontWeight.W600)
            Tx(t("مكافأة السرعة", "Speed bonus"), style = st, color = c.ink3)
            Tx("+5", style = L3.t.num(12f, 600, 1.3f), color = c.ink3)
        }
    }
}

/* ═══════════ G10 · number chain ═══════════ */

internal fun g10Rounds(): List<Rd> = listOf(
    listOf(listOf("2", "6", "18", "54"), "162", listOf("108", "72", "160"), A("كل حلقة × 3: 54 × 3 = 162.", "Each link × 3: 54 × 3 = 162.")),
    listOf(listOf("1", "4", "9", "16"), "25", listOf("20", "23", "32"), A("مربعات: 1²، 2²، 3²، 4²، ثم 5² = 25.", "Squares: 1², 2², 3², 4², then 5² = 25.")),
    listOf(listOf("3", "7", "11", "15"), "19", listOf("18", "21", "30"), A("نضيف 4 كل مرة: 15 + 4 = 19.", "Add 4 each time: 15 + 4 = 19.")),
    listOf(listOf("1", "1", "2", "3", "5"), "8", listOf("7", "6", "10"), A("كل حلقة مجموع الحلقتين قبلها: 3 + 5 = 8.", "Each link is the sum of the two before: 3 + 5 = 8.")),
    listOf(listOf("2", "-4", "8", "-16"), "32", listOf("-32", "24", "-24"), A("نضرب في −2: (−16) × (−2) = 32.", "Multiply by −2: (−16) × (−2) = 32.")),
    listOf(listOf("\\frac{1}{2}", "\\frac{1}{4}", "\\frac{1}{8}"), "\\frac{1}{16}", listOf("\\frac{1}{10}", "\\frac{1}{12}", "\\frac{2}{16}"), A("كل حلقة نصف التي قبلها.", "Each link is half the one before.")),
).map { row ->
    @Suppress("UNCHECKED_CAST") val seq = row[0] as List<String>
    val ans = row[1] as String
    @Suppress("UNCHECKED_CAST") val wrong = row[2] as List<String>
    @Suppress("UNCHECKED_CAST") val why = row[3] as Pair<String, String>
    Rd(prompt = t("ما الحلقة التالية؟", "What is the next link?"), why = T(why), opts = (listOf(ans) + wrong).map { v -> Opt(v == ans, v) { OptM(v) } }, vis = { rs -> Chain(seq, ans, rs) })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chain(seq: List<String>, ans: String, rs: RS) {
    val c = L3.c; val gc = Tint.c
    val ring = mix(gc.gc, .55f, c.line)
    val sh = RoundedCornerShape(23.dp)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val all = seq + "?"
            all.forEachIndexed { k, s ->
                val q = k == all.size - 1
                val done = q && rs.pick != null
                val edge = when { done -> c.ok; q -> c.acc; else -> ring }
                var mod = Modifier.kf("fade-up", Mo.md, Mo.dec, rs.i, delayMs = 60 * k)
                if (done) mod = mod.kf("gm-link", 550, Mo.spring2, rs.pick)
                if (!q) mod = mod.shadowCss(sh, 0f, 6f, 12f, -8f, gc.gcd)
                mod = mod.clip(sh).background(when { done -> c.okCont; q -> c.accCont; else -> c.surface })
                if (!q) mod = mod.insetCss(sh, 0f, -3f, 0f, gc.gc.a(.14f))
                mod = mod.drawBehind {
                    val w = 3 * density
                    val rr = RoundRect(w / 2, w / 2, size.width - w / 2, size.height - w / 2, CornerRadius(size.height / 2 - w / 2))
                    drawPath(Path().apply { addRoundRect(rr) }, edge, style = Stroke(w, pathEffect = if (q && !done) PathEffect.dashPathEffect(floatArrayOf(9 * density, 5 * density)) else null))
                }
                Box(
                    Modifier.drawWithContent {
                        drawContent()
                        if (k > 0) {
                            val bw = 2.5f * density; val cw = 14 * density; val ch = 8 * density
                            val x = -7 * density; val y = size.height / 2 - ch / 2
                            drawRoundRect(if (q) edge else ring, Offset(x + bw / 2, y + bw / 2), Size(cw - bw, ch - bw), CornerRadius(5 * density - bw / 2), style = Stroke(bw))
                        }
                    },
                ) {
                    Box(mod.widthIn(min = 42.dp).height(46.dp).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                        if (q && !done) Tx("?", style = L3.t.num(20f, 700, 1f), color = c.onAccCont)
                        else M(if (q) ans else s, size = L3.t.sz(20f))
                    }
                }
            }
        }
    }
}

/* ═══════════ G7 · derivative maze ═══════════ */

internal fun g7Rounds(): List<Rd> = listOf(
    listOf("x^{3}", "3x^{2}", listOf("x^{2}", "3x^{3}"), A("(xⁿ)′ = n·xⁿ⁻¹.", "(xⁿ)′ = n·xⁿ⁻¹.")),
    listOf("5x^{2}-3x", "10x-3", listOf("10x", "5x-3"), A("نشتق حدًّا حدًّا: 10x − 3.", "Term by term: 10x − 3.")),
    listOf("\\sqrt{x}", "\\frac{1}{2\\sqrt{x}}", listOf("\\frac{1}{\\sqrt{x}}", "2\\sqrt{x}"), A("(√x)′ = 1/(2√x).", "(√x)′ = 1/(2√x).")),
    listOf("\\ln x", "\\frac{1}{x}", listOf("\\ln x", "e^{x}"), A("(ln x)′ = 1/x على ]0, +∞[.", "(ln x)′ = 1/x on ]0, +∞[.")),
    listOf("e^{2x}", "2e^{2x}", listOf("e^{2x}", "2xe^{2x-1}"), A("(eᵘ)′ = u′eᵘ، و u = 2x.", "(eᵘ)′ = u′eᵘ with u = 2x.")),
    listOf("\\frac{1}{x}", "-\\frac{1}{x^{2}}", listOf("\\frac{1}{x^{2}}", "\\ln x"), A("(1/x)′ = −1/x².", "(1/x)′ = −1/x².")),
).map { row ->
    val f = row[0] as String; val ans = row[1] as String
    @Suppress("UNCHECKED_CAST") val wrong = row[2] as List<String>
    @Suppress("UNCHECKED_CAST") val why = row[3] as Pair<String, String>
    Rd(
        prompt = t("افتح باب المشتق الصحيح", "Open the door with the right derivative"), cls = "one gm-doors", why = T(why),
        opts = (listOf(ans) + wrong).map { v ->
            Opt(v == ans, v) { s ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Door(s)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { OptM("f'(x)=$v") }
                }
            }
        },
        vis = { rs -> Rooms(6, rs.i, rs.res); MazeF(f) },
    )
}

@Composable
private fun Rooms(n: Int, i: Int, res: List<Boolean?>) {
    val c = L3.c; val gc = Tint.c
    val oct = remember { octPath() }
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        for (k in 0 until n) {
            if (k > 0) Box(Modifier.size(12.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(c.line2))
            val (f, s) = when {
                k < i && res.getOrNull(k) == true -> c.okCont to c.ok
                k < i -> c.accCont to c.acc
                k == i -> gc.gc to gc.gc
                else -> c.surface2 to c.line2
            }
            Canvas(Modifier.size(32.dp)) {
                val kk = size.width / 100f
                scale(kk, kk, Offset.Zero) { drawPath(oct, f); drawPath(oct, s, style = Stroke(6f)) }
            }
        }
    }
}

@Composable
private fun MazeF(f: String) {
    val c = L3.c; val gc = Tint.c
    // .gm-vis > .mb: padding s3 (replacing .mb's s2 0) inside a 1 px border; the .m (26 px, line-height 1) is at least 26 tall
    Box(
        Modifier.fillMaxWidth().elev(1, R16, c).hl(R16, c).clip(R16).background(c.surface).border(1.dp, mix(gc.gc, .26f, c.line), R16).padding(13.dp)
            .heightIn(min = with(androidx.compose.ui.platform.LocalDensity.current) { L3.t.math.toDp() }),
        contentAlignment = Alignment.Center,
    ) {
        MB("f(x)=$f")
    }
}

@Composable
private fun Door(s: OS) {
    val c = L3.c; val gc = Tint.c
    val sh = RoundedCornerShape(20.dp, 20.dp, 5.dp, 5.dp)
    val swing = kfProgress(s.ok, 600, run = s.ok)
    val rattle = kfProgress(s.bad, 600, run = s.bad)
    val icA by animateFloatAsState(if (s.ok) 0f else 1f, tween(Mo.sm), label = "lock")
    val rp = rattle(); val rr = if (rp >= 1f) Pose() else pose("gm-rattle", (rp * 2f) % 1f, LinearEasing)
    Box(
        Modifier.size(40.dp, 50.dp).pose({ rr }).clip(sh).drawBehind {
            drawRect(Brush.radialGradient(listOf(mix(c.gold, .30f, Color.White), c.gold), center = Offset(size.width / 2, size.height * .76f), radius = 42.9f * density))
        }.insetCss(sh, 0f, 0f, 0f, gc.gcx.a(.75f), spread = 3f),
        contentAlignment = Alignment.Center,
    ) {
        val panel = RoundedCornerShape(17.dp, 17.dp, 3.dp, 3.dp)
        Box(
            Modifier.fillMaxSize().padding(3.dp).graphicsLayer {
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, .5f)
                rotationY = -72f * Mo.dec.transform(swing()) * (if (s.ok) 1f else 0f)
                cameraDistance = 3.2f * density
            }.clip(panel).bgLinear(170f, 0f to gc.gc, 1f to gc.gcd).insetCss(panel, 0f, -3f, 0f, Color.Black.a(.18f)).insetCss(panel, 0f, 1f, 0f, Color.White.a(.25f)),
        )
        Ic("lock", Modifier.graphicsLayer { alpha = icA }, size = 18.dp, color = Color.White)
    }
}

/* ═══════════ G9 · graph match ═══════════ */

internal fun g9Rounds(): List<Rd> = listOf(
    Triple("x^{2}-1", listOf<(Double) -> Double>({ it * it - 1 }, { (it - 1).pow(2) }, { -it * it + 1 }), A("قطع مكافئ مفتوح للأعلى، رأسه (0, −1).", "An upward parabola with vertex (0, −1).")),
    Triple("\\frac{1}{x}", listOf<(Double) -> Double>({ 1 / it }, { -1 / it }, { 1 / (it * it) }), A("موجب لـ x > 0 وسالب لـ x < 0، ومقارباه المحوران.", "Positive for x > 0, negative for x < 0; the axes are its asymptotes.")),
    Triple("e^{x}", listOf<(Double) -> Double>({ exp(it) }, { ln(it) }, { exp(-it) }), A("متزايد تمامًا، يمر بـ (0, 1)، ونهايته 0 عند −∞.", "Strictly increasing, through (0, 1), tending to 0 at −∞.")),
    Triple("\\ln x", listOf<(Double) -> Double>({ ln(it) }, { exp(it) }, { -ln(it) }), A("معرّف على ]0, +∞[، متزايد، ويمر بـ (1, 0).", "Defined on ]0, +∞[, increasing, through (1, 0).")),
    Triple("x^{3}-3x", listOf<(Double) -> Double>({ it.pow(3) - 3 * it }, { -it.pow(3) + 3 * it }, { it.pow(3) }), A("عظمى محلية عند −1 وصغرى عند 1، ونهايته +∞ عند +∞.", "Local max at −1, local min at 1, tending to +∞ at +∞.")),
).map { (f, fs, why) ->
    Rd(
        prompt = "${t("أي منحنى يمثّل", "Which curve shows")} ${m("f(x)=$f")}${t("؟", "?")}", cls = "one gm-plots", why = T(why),
        opts = fs.mapIndexed { k, fn -> Opt(k == 0) { MiniPlot(fn) } },
    )
}

@Composable
private fun MiniPlot(fn: (Double) -> Double) {
    val gc = Tint.c
    VCanvas(300f, 130f, clip = true) { c ->
        plot(PMap(300f, 130f, -5.0, 5.0, -2.17, 2.17), c, listOf(PFn(fn)), labels = false, curve = if (c.dark) gc.gc else gc.gcd)
    }
}
