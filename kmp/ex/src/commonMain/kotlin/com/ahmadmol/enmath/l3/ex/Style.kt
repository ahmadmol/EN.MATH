package com.ahmadmol.enmath.l3.ex

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.LocalTs
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r

/*
 * The styles of js/exercises.js (EM.css, incl. the premium «q-area» skin and its BAC density) and the app.css parts the
 * question types use: .opt + .k (choice options), .tok / .toks, .slot, .graph-wrap, the ibtn steppers, feedback marks.
 */

internal const val LETTERS = "ABCDEFGH"
internal val isBac: Boolean get() = EM.st.stage == "bac"
/** [data-fs-large]: two-column option grids become one column */
internal val fsLarge: Boolean get() = EM.st.fs >= 1.3f
private val INK = Color(16, 20, 30)

/** rem → sp, following the app's text size */
@Composable internal fun rem(v: Float): TextUnit = L3.t.sz(16f * v)

@Suppress("UNCHECKED_CAST")
internal fun <T> QSt.ui(key: String, make: () -> T): T = scratch.getOrPut(key) { make() } as T

internal fun QSt.why(o: J): String? = if (o.isNull) null else EM.T(o).ifEmpty { null }

/** tx(o): o.m → maths, else the text (o.t || o) */
@Composable
internal fun TxO(o: J, math: TextUnit, modifier: Modifier = Modifier, style: TextStyle = LocalTs.current, color: Color = Color.Unspecified) {
    if (o.has("m")) M(o["m"].str, modifier, size = math, color = color)
    else Tx(EM.T(if (o.has("t")) o["t"] else o), modifier, style = style, color = color)
}

/** the right / wrong badge of an option without a letter key (.opt.ok::after) */
internal enum class Mark { Mid, Lines, Top }

private class OptLook(val bd: Color, val bg: Color, val ring: Boolean, val under: Color?, val glow: Color?, val hl: Boolean)

private fun optLook(st: String, on: Boolean, c: L3Colors): OptLook = when {
    st == "ok" -> OptLook(c.ok, c.okCont, true, mix(c.ok, .55f), null, false)
    st == "bad" -> OptLook(c.bad, c.badCont, true, mix(c.bad, .55f), null, false)
    st == "form" -> OptLook(c.hint, c.hintCont, true, mix(c.hint, .55f), null, false)
    st == "dim" -> OptLook(c.line2, c.surface, false, null, null, false)
    on -> OptLook(c.pri, c.priSoft, true, mix(c.pri, .5f), mix(c.pri, .9f), false)
    c.dark -> OptLook(c.line2, c.surface, false, Color.Black.copy(alpha = .35f), null, true)
    else -> OptLook(c.line2, c.surface, false, mix(c.line2, .85f), INK.copy(alpha = .4f), true)
}

/**
 * .q-area .opt: a soft clay answer card. [st] = "" | ok | bad | form | dim; [on] = aria-pressed.
 * Without a letter key, a right / wrong option carries a check / cross badge ([mark]).
 */
@Composable
internal fun Opt(
    modifier: Modifier = Modifier,
    st: String = "",
    on: Boolean = false,
    minH: Dp = if (isBac) 52.dp else 58.dp,
    radius: Dp = if (isBac) 14.dp else 18.dp,
    padH: Dp = 16.dp,
    padV: Dp = if (isBac) 8.dp else 12.dp,
    gap: Dp = 12.dp,
    center: Boolean = false,
    mark: Mark? = Mark.Mid,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val c = L3.c
    val sh = r(radius)
    val lk = optLook(st, on, c)
    var m = modifier.settle(st).press(enabled = enabled, scale = .975f, onClick = onClick)
    if (st == "dim") m = m.graphicsLayer { alpha = .5f }
    if (lk.under != null) m = m.dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = lk.under))
    if (lk.glow != null) m = m.dropShadow(sh, Shadow(radius = if (on) 20.dp else 18.dp, spread = (-16).dp, offset = DpOffset(0.dp, if (on) 12.dp else 10.dp), color = lk.glow))
    if (lk.hl) m = m.hl(sh, c)
    m = m.clip(sh).background(lk.bg).border(if (lk.ring) 2.5.dp else 1.5.dp, lk.bd, sh)
    Box(m.heightIn(min = minH)) {
        Ink(c.ink, L3.t.base) {
            Row(
                // CSS borders take space: the content sits inside the 1.5px border
                Modifier.fillMaxWidth().heightIn(min = minH).padding(horizontal = padH + 1.5.dp, vertical = padV + 1.5.dp),
                horizontalArrangement = if (center) Arrangement.spacedBy(gap, Alignment.CenterHorizontally) else Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
        if (mark != null && (st == "ok" || st == "bad")) {
            val (al, sz, pad) = when (mark) {
                Mark.Mid -> Triple(Alignment.CenterEnd, 20.dp, Modifier.padding(end = 10.dp))
                Mark.Lines -> Triple(Alignment.CenterEnd, 20.dp, Modifier.padding(end = 12.dp))
                Mark.Top -> Triple(Alignment.TopEnd, 16.dp, Modifier.padding(top = 8.dp, end = 8.dp))
            }
            MarkBadge(st == "ok", sz, lk.bg, Modifier.align(al).then(pad))
        }
    }
}

/** .opt .k: the letter key */
@Composable
internal fun KeyCap(i: Int, st: String, on: Boolean) {
    val c = L3.c
    val s = if (isBac) 26.dp else 30.dp
    val sh = r(if (isBac) 8.dp else 10.dp)
    val (bg, fg) = when (st) {
        "ok" -> c.ok to c.surface; "bad" -> c.bad to c.surface; "form" -> c.hint to c.surface
        else -> if (on) c.pri to c.onPri else c.surface2 to c.ink2
    }
    val sc by animateFloatAsState(if (on) 1.08f else 1f, tween(Mo.md, easing = Mo.spring2), label = "k")
    Box(
        Modifier.graphicsLayer { scaleX = sc; scaleY = sc }.size(s).clip(sh).background(bg)
            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1.5).dp), color = Color.Black.copy(alpha = .08f))),
        contentAlignment = Alignment.Center,
    ) { Tx(LETTERS[i].toString(), style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = 12.sp), color = fg) }
}

/** the check / cross badge (a filled disc with the mark cut out) */
@Composable
internal fun MarkBadge(ok: Boolean, size: Dp, hole: Color, modifier: Modifier = Modifier) {
    val c = L3.c
    val col = if (ok) c.ok else c.bad
    val a = remember { Animatable(if (Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(Mo.md, easing = Mo.spring2)) }
    Canvas(modifier.size(size).graphicsLayer { val s = .3f + .7f * a.value; scaleX = s; scaleY = s; alpha = a.value.coerceIn(0f, 1f) }) {
        val k = this.size.width / 20f
        drawCircle(col, 10f * k)
        val p = Path().apply {
            if (ok) { moveTo(5.8f * k, 10.4f * k); lineTo(8.6f * k, 13.2f * k); lineTo(14.2f * k, 7.4f * k) }
            else { moveTo(6.8f * k, 6.8f * k); lineTo(13.2f * k, 13.2f * k); moveTo(13.2f * k, 6.8f * k); lineTo(6.8f * k, 13.2f * k) }
        }
        drawPath(p, hole, style = Stroke(2.3f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** .q-area .tok: a keycap token. [st] = "" | sel | ok | bad | used */
@Composable
internal fun Tok(
    modifier: Modifier = Modifier,
    st: String = "",
    minH: Dp = 50.dp,
    padH: Dp = 16.dp,
    radius: Dp = 14.dp,
    under: Dp = 3.dp,
    hl: Boolean = true,
    enabled: Boolean = true,
    column: Boolean = false,
    gap: Dp = 8.dp,
    textStyle: TextStyle? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val c = L3.c
    val sh = r(radius)
    val (bd, bg) = when (st) { "sel" -> c.pri to c.priSoft; "ok" -> c.ok to c.okCont; "bad" -> c.bad to c.badCont; else -> c.line2 to c.surface }
    val uc = when (st) { "sel" -> mix(c.pri, .55f); "ok" -> mix(c.ok, .5f); "bad" -> mix(c.bad, .5f); "used" -> null; else -> c.line2 }
    val lift by animateDpAsState(if (st == "sel") (-2).dp else 0.dp, tween(Mo.md, easing = Mo.spring2), label = "tokY")
    val used = st == "used"
    val ua by animateFloatAsState(if (used) 1f else 0f, tween(Mo.sm), label = "used")
    var m = modifier.graphicsLayer {
        translationY = lift.toPx()
        alpha = 1f - .72f * ua; val s = 1f - .08f * ua; scaleX = s; scaleY = s
    }.press(enabled = enabled && !used, scale = 1f, dy = under, onClick = onClick)
    if (uc != null) m = m.dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, under), color = uc))
    if (hl && st == "") m = m.hl(sh, c)
    m = m.clip(sh).background(bg).border(1.5.dp, bd, sh).heightIn(min = minH).padding(horizontal = padH + 1.5.dp)
    Ink(c.ink, textStyle ?: L3.t.base.copy(fontWeight = FontWeight.W600)) {
        if (column) Column(m, verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) { content() }
        else Row(m, horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

/** .q-area .stepper .ibtn.filled: a raised round ± button */
@Composable
internal fun StepBtn(icon: String, size: Dp = 48.dp, label: String? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = L3.c
    Box(
        modifier.size(size).press(scale = 1f, dy = 2.dp, label = label, onClick = onClick)
            .dropShadow(CircleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = c.line2))
            .hl(CircleShape, c).clip(CircleShape).background(c.surface).border(1.dp, c.line2, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Ic(icon, size = 24.dp, color = c.ink) }
}

/** .q-area .graph-wrap: graphs, number line, construction on a soft card */
@Composable
internal fun GraphWrap(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val c = L3.c
    val sh = r(20.dp)
    Box(modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(10.dp), content = content)
}

/** the .reasons block: an overline, then its options (fades up when it appears) */
@Composable
internal fun Reasons(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp).fadeUp()) {
        Overline(title, Modifier.padding(bottom = 8.dp))
        content()
    }
}

/** .opts: a column of options (gap 10, BAC 8) */
@Composable
internal fun OptsCol(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (isBac) 8.dp else 10.dp), content = content)

/** .opts.g2: a two-column grid of options (one column at large text) */
@Composable
internal fun OptsGrid(n: Int, modifier: Modifier = Modifier, cols: Int = 2, gap: Dp = if (isBac) 8.dp else 10.dp, cell: @Composable (i: Int, m: Modifier) -> Unit) {
    if (cols <= 1) { OptsCol(modifier) { for (i in 0 until n) cell(i, Modifier.fillMaxWidth()) }; return }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        for (row in 0 until (n + cols - 1) / cols) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (k in 0 until cols) {
                    val i = row * cols + k
                    if (i < n) cell(i, Modifier.weight(1f).fillMaxHeight()) else Box(Modifier.weight(1f))
                }
            }
        }
    }
}

/* ── motion ── */

/** qt-settle: an option that just got its result settles in (scale .97 → 1.015 → 1; BAC calmer) */
@Composable
internal fun Modifier.settle(st: String): Modifier {
    val hit = st == "ok" || st == "bad" || st == "form"
    val a = remember { Animatable(1f) }
    LaunchedEffect(hit) {
        if (hit && !Mo.still) {
            val d = if (isBac) Mo.md else Mo.lg
            a.snapTo(.97f)
            a.animateTo(1f, keyframes { durationMillis = d; (if (isBac) 1f else 1.015f) at (d * 6 / 10) })
        }
    }
    return graphicsLayer { scaleX = a.value; scaleY = a.value }
}

/** @keyframes shake (.32s): answer-wrong, a wrong sign, the fraction bar */
@Composable
internal fun Modifier.shake(trigger: Any?): Modifier {
    val x = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger != null && trigger != false && !Mo.still) {
            x.snapTo(0f)
            x.animateTo(0f, keyframes { durationMillis = 320; -6f at 64; 6f at 128; -4f at 192; 3f at 256 })
        }
    }
    return graphicsLayer { translationX = x.value.dp.toPx() }
}

/** @keyframes pulse (d-xl, spring): answer-correct */
@Composable
internal fun Modifier.pulse(trigger: Any?): Modifier {
    val s = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger != null && trigger != false && !Mo.still) {
            s.snapTo(1f)
            s.animateTo(1f, keyframes { durationMillis = Mo.xl; 1.045f at (Mo.xl * 4 / 10) })
        }
    }
    return graphicsLayer { scaleX = s.value; scaleY = s.value }
}

/** @keyframes fade-up on first appearance */
@Composable
internal fun Modifier.fadeUp(dur: Int = Mo.lg): Modifier {
    val a = remember { Animatable(if (Mo.still) 1f else 0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(dur, easing = Mo.dec)) }
    return graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 10.dp.toPx() }
}

/** a dashed rounded border (CSS border-style: dashed) */
internal fun Modifier.dashed(width: Dp, color: Color, radius: Dp, dash: Dp = 4.dp, gapLen: Dp = 3.dp): Modifier = drawBehind {
    val w = width.toPx()
    drawRoundRect(
        color, topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w), cornerRadius = CornerRadius(radius.toPx() - w / 2),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gapLen.toPx()))),
    )
}

/** a solid ring drawn inside the shape (box-shadow: inset 0 0 0 Npx) */
internal fun Modifier.ring(shape: Shape, width: Dp, color: Color): Modifier =
    if (width <= 0.dp) this else border(width, color, shape)
