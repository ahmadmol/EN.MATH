package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.height
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import kotlin.math.abs
import kotlin.math.pow

/* ═══════════ G4 · function chase (custom mechanic) ═══════════ */

private class R4(val f: (Double) -> Double, val tex: String, val k: Int, val sol: List<Double>, val why: Pair<String, String>) {
    val hole get() = "x+1" in tex
}

private val R4S = listOf(
    R4({ it * it - 2 * it }, "x^{2}-2x", 3, listOf(3.0, -1.0), "x² − 2x − 3 = 0 أي (x − 3)(x + 1) = 0: الحلان 3 و−1." to "x² − 2x − 3 = 0, i.e. (x − 3)(x + 1) = 0: solutions 3 and −1."),
    R4({ 2 * it - 1 }, "2x-1", 3, listOf(2.0), "2x − 1 = 3 ومنه x = 2." to "2x − 1 = 3 gives x = 2."),
    R4({ it.pow(3) - 3 * it }, "x^{3}-3x", 2, listOf(2.0, -1.0), "x³ − 3x − 2 = (x − 2)(x + 1)²: الحلان 2 و−1 (مضاعف)." to "x³ − 3x − 2 = (x − 2)(x + 1)²: solutions 2 and −1 (double)."),
    R4({ it - 1 + 4 / (it + 1) }, "x-1+\\frac{4}{x+1}", 2, listOf(1.0), "y = 2 هي القيمة الصغرى المحلية f(1) = 2، فالمماس أفقي هناك." to "y = 2 is the local minimum f(1) = 2: the tangent is horizontal there."),
    R4({ 4 - it * it }, "4-x^{2}", 0, listOf(2.0, -2.0), "4 − x² = 0 ومنه x = 2 أو x = −2." to "4 − x² = 0 gives x = 2 or x = −2."),
)

/** fmt: 0, or two decimals at most, with a real minus */
private fun fmt(v: Double): String = if (abs(v) < 1e-9) "0" else jn(kotlin.math.round(v * 100) / 100).replace("-", "−")

@Composable
internal fun PlayG4() {
    val g = "g4"
    var i by remember { mutableIntStateOf(0) }
    var x by remember { mutableDoubleStateOf(0.0) }
    var miss by remember { mutableIntStateOf(0) }
    var pts by remember { mutableIntStateOf(0) }
    var okN by remember { mutableIntStateOf(0) }
    var pop by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf("") }   // "" playing · "ok" caught · "reveal" shown
    val res = remember { mutableStateListOf<Boolean?>().apply { repeat(R4S.size) { add(null) } } }
    val r = R4S[i]
    val last = i >= R4S.size - 1
    val catch: () -> Unit = {
        if (state == "") {
            val y = r.f(x); val ok = abs(y - r.k) < 1e-9
            if (ok || miss >= 1) {
                res[i] = ok
                if (ok) { okN++; pts += if (miss > 0) 5 else 10; pop++ }
                state = if (ok) "ok" else "reveal"
            } else {
                miss++
                val yy = if (y.isFinite()) fmt(y) else "—"
                EM.toast(EM.t("⁦f(${fmt(x)}) = $yy⁩، والمطلوب ${r.k}. ${if (y > r.k) "انزل" else "اصعد"} على المنحنى.", "f(${fmt(x)}) = $yy, target ${r.k}. Move ${if (y > r.k) "down" else "up"} the curve."), icon = "info")
            }
        }
    }
    val move: (Double) -> Unit = { d ->
        if (state == "") {
            var nx = (x + d).coerceIn(-4.0, 4.0)
            if (abs(nx + 1) < 1e-9 && r.hole) nx += d
            x = nx
        }
    }
    Shell(
        g, R4S.size, i, res, pts, pop, scrollKey = i,
        fb = if (state == "") null else ({
            val ok = state == "ok"
            Feedback(g, ok, if (ok) EM.t("التقطتها", "Caught it") else EM.t("الحل هنا", "Here is the answer"), if (miss > 0) 5 else 10, EM.T(r.why), last, i) {
                if (last) finish(g, okN, R4S.size, pts) else { i++; x = 0.0; miss = 0; state = "" }
            }
        }),
    ) {
        key(i) {
            Tx("${EM.t("التقط النقطة حيث", "Catch the point where")} ${m("f(x)=${r.k}")}", Modifier.fillMaxWidth().padding(vertical = 12.dp), style = L3.t.h2.copy(lineHeight = 1.4.em), align = TextAlign.Center)
            MB("f(x)=${r.tex}", Modifier.padding(vertical = 8.dp), size = L3.t.sz(20f))
            Box(Modifier.padding(bottom = 16.dp).kf("fade-up", Mo.md, Mo.dec, i)) { ChaseGraph(r, x, state) }
            Controls(x, move)
            Box(Modifier.padding(top = 16.dp)) { GmPri(EM.t("التقط", "Catch"), "target", onClick = catch) }
        }
    }
}

@Composable
private fun ChaseGraph(r: R4, x: Double, state: String) {
    val c = L3.c; val gc = Tint.c
    val still = Mo.still
    // the target pings while you hunt; when caught it settles (gm-ping / gm-caught)
    val ping: State<Float> = if (still || state != "") remember { mutableFloatStateOf(-1f) }
    else rememberInfiniteTransition(label = "ping").animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "ping")
    val caught = kfProgress(state, 600, run = state == "ok")
    Wrap(
        border = mix(gc.gc, .26f, c.line),
        bg = {
            val k = density; val cx = size.width / 2; val cy = size.height * .46f
            val far = maxOf3(kotlin.math.hypot(cx, cy), kotlin.math.hypot(size.width - cx, cy), kotlin.math.hypot(cx, size.height - cy))
            var rr = 26.5f * k
            while (rr < far + 27 * k) { drawCircle(gc.gc.a(.07f), rr, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1f * k)); rr += 27 * k }
        },
    ) {
        VCanvas(320f, 250f, clip = true) { cc ->
            val o = PMap(320f, 250f, -4.0, 4.0, -4.0, 6.0)
            val y = r.f(x)
            val py = if (y.isFinite()) y.coerceIn(-4.0, 6.0) else 0.0
            val label = "(${fmt(x)}, ${if (y.isFinite()) fmt(y) else "—"})"
            val pts = mutableListOf<PPt>()
            if (state == "ok") {
                val e = Mo.spring2.transform(caught())
                pts += PPt(x, py, 8f, cc.ok, cc.ok, 18f + (2.4f - 18f) * e, .4f + .6f * e, label)
            } else {
                val pv = ping.value
                val (sw, sa) = if (pv < 0f) 3f to .5f else { val e = E_EASEOUT.transform(pv); (3f + 15f * e) to (.6f * (1f - e)) }
                pts += PPt(x, py, 9f, gc.gc, gc.gc, sw, sa, label, shadow = true)
            }
            if (state == "reveal") r.sol.forEach { s -> pts += PPt(s, r.k.toDouble(), 6f, gc.gc2, gc.gc2, 2.4f) }
            val fns = if (r.hole) listOf(PFn(r.f, a = -0.85), PFn(r.f, b = -1.15)) else listOf(PFn(r.f))
            plot(
                o, cc, fns, labels = true, lines = listOf(PLine(-4.0, r.k.toDouble(), 4.0, r.k.toDouble())), lineCol = gc.gc2, lineW = 2f, lineDash = floatArrayOf(6f, 5f),
                asymX = if (r.hole) listOf(-1.0) else emptyList(), pts = pts,
            )
        }
    }
}

@Composable
private fun Controls(x: Double, move: (Double) -> Unit) {
    val c = L3.c; val gc = Tint.c
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        // margin-top s3 collapses into the graph's margin-bottom s4
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Ctl("minus", "x −") { move(-0.5) }
            val sh = RoundedCornerShape(16.dp)
            Column(
                Modifier.widthIn(min = 110.dp).elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, mix(gc.gc, .26f, c.line), sh).padding(horizontal = 13.dp, vertical = 7.dp),  // padding 6 12 + the 1 px border
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // b: `font: 600 1.4rem f-math`, line-height normal (28)
                Tx("x = ${fmt(x)}", Modifier.height((28f * EM.st.fs).dp).wrapContentHeight(Alignment.CenterVertically, unbounded = true), style = L3.t.num(22.4f, 600, 1.25f).copy(fontFamily = L3.f.math, fontStyle = FontStyle.Italic))
                CompositionLocalProvider(LocalLayoutDirection provides if (EM.st.lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    // <small> is inline in .xv: its line is the block's strut (16 × 1.55 = 24.8)
                    Tx(EM.t("خطوة 0.5", "step 0.5"), style = L3.t.micro.copy(fontWeight = FontWeight.W400, lineHeight = (24.8f / 12f).em), color = c.ink3)
                }
            }
            Ctl("plus", "x +") { move(0.5) }
        }
    }
}

/** the chase keys: 56 round, the game's soft tint */
@Composable
private fun Ctl(icon: String, label: String, onClick: () -> Unit) {
    val c = L3.c; val gc = Tint.c
    Box(
        Modifier.size(56.dp).press(scale = .92f, label = label, onClick = onClick).clip(CircleShape).background(mix(gc.gc, .14f, c.surface))
            .insetCss(CircleShape, 0f, -2f, 0f, gc.gc.a(.24f)),
        contentAlignment = Alignment.Center,
    ) { Ic(icon, size = 24.dp, color = if (c.dark) gc.gcl else gc.gcd) }
}

