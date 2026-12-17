package com.ahmadmol.enmath.l3.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl

/** a formula at the `.m` size of a cell whose own font is [cellPx] sp (`.m` = 1.12em) */
@Composable
private fun CellM(tex: String, cellPx: Float) {
    val fs = L3.t.sz(cellPx)
    TexM(tex, Modifier.wrapContentSize(unbounded = true), (fs.value * 1.12f).sp, L3.c.mathInk)
}

/** the `.dbl` double bar: two 1.5-px ink-2 bars in a centred 5.5-px strip, full height */
private fun Modifier.dbl(col: Color) = drawBehind {
    val x0 = (size.width - 5.5.dp.toPx()) / 2f
    drawRect(col, Offset(x0, 0f), Size(1.5.dp.toPx(), size.height))
    drawRect(col, Offset(x0 + 4.dp.toPx(), 0f), Size(1.5.dp.toPx(), size.height))
}

@Composable
internal fun SignTableImpl(
    o: Map<String, Any?>,
    modifier: Modifier,
    values: Map<String, String>,
    wrong: Set<String>,
    shake: Int,
    disabled: Boolean,
    onPick: ((String) -> Unit)?,
    qArea: Boolean,
    extra: (@Composable BoxScope.(row: Int, col: Int) -> Unit)?,
) {
    val c = L3.c
    val xs = o.list("xs").map { if (it is Double && it == kotlin.math.floor(it)) it.toLong().toString() else it.toString() }
    val rows = o.maps("rows")
    val n = xs.size
    val cols = maxOf(1, 2 * n - 1)
    val shape = RoundedCornerShape(if (qArea) 16.dp else 12.dp)
    val base = 15.2f // .tt: .95rem
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier
                .fillMaxWidth()
                .then(if (qArea) Modifier.elev(1, shape, c) else Modifier)
                .clip(shape)
                .background(c.surface)
                .then(if (qArea) Modifier.hl(shape, c) else Modifier)
                .drawBehind {
                    val w = 1.dp.toPx(); val r = (if (qArea) 16.dp else 12.dp).toPx()
                    drawRoundRect(c.line2, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(r - w / 2), style = Stroke(w))
                }
                .padding(1.dp)
                .semantics { contentDescription = o.s("alt") ?: "sign table" },
        ) {
            // head row
            TRow(first = true, minH = 44, bg = c.surface2) {
                TLabel { CellM(o.s("xLabel") ?: "x", base * .95f) }
                for (j in 0 until cols) Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    if (j % 2 == 0) CellM(xs[j / 2], base * .92f)
                    extra?.invoke(this, -1, j)
                }
            }
            rows.forEachIndexed { ri, r ->
                val isVar = r.s("kind") == "var"
                val cells = r.list("cells")
                TRow(first = false, minH = if (isVar) 92 else 44, bg = null) {
                    TLabel { CellM(r.s("label") ?: "", base * .95f) }
                    for (j in 0 until cols) {
                        val cell = cells.getOrNull(j)
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            if (isVar) VarCell(j, cell, base) else SignCell(ri, j, cell?.toString() ?: "", values, wrong, shake, disabled, onPick, qArea)
                            extra?.invoke(this, ri, j)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TRow(first: Boolean, minH: Int, bg: Color?, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    val c = L3.c
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (bg != null) Modifier.background(bg) else Modifier)
            .drawBehind { if (!first) drawRect(c.line, Offset.Zero, Size(size.width, 1.dp.toPx())) }
            .heightIn(min = minH.dp)
            .height(IntrinsicSize.Min)
            .padding(top = if (first) 0.dp else 1.dp),
        content = content,
    )
}

/** `.tt-l`: 64 px, centred, a line-2 rule at its end, padding 0 4px */
@Composable
private fun TLabel(content: @Composable () -> Unit) {
    val c = L3.c
    Box(
        Modifier.width(64.dp).fillMaxHeight()
            .drawBehind { val w = 1.dp.toPx(); drawRect(c.line2, Offset(size.width - w, 0f), Size(w, size.height)) }
            .padding(start = 4.dp, end = 5.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun BoxScope.VarCell(j: Int, cell: Any?, base: Float) {
    val c = L3.c
    if (j % 2 == 1) {
        // .tt-arr: an svg 100% wide (padding 0 4px), 70% tall, centred; the line (4,34)→(36,6) up or (4,6)→(36,34) down
        val up = cell == "up"
        val padded = cell == "up" || cell == "down"
        Canvas(Modifier.fillMaxSize()) {
            val px = if (padded) 4.dp.toPx() else 0f
            val w = size.width - 2 * px
            val h = size.height * .7f
            val y0 = (size.height - h) / 2f
            fun P(x: Float, y: Float) = Offset(px + x / 40f * w, y0 + y / 40f * h)
            drawLine(c.ink2, P(4f, if (up) 34f else 6f), P(36f, if (up) 6f else 34f), 1.6.dp.toPx())
        }
        return
    }
    when {
        cell == null || cell == "" -> {}
        cell == "||" -> Box(Modifier.fillMaxSize().dbl(c.ink2))
        cell is Map<*, *> -> {
            @Suppress("UNCHECKED_CAST")
            val m = cell as Map<String, Any?>
            val pos = m.s("pos") ?: "mid"
            val al = when (pos) { "top" -> Alignment.TopCenter; "bot" -> Alignment.BottomCenter; else -> Alignment.Center }
            // the site's `.tt-v.top` also matches the app bar rule `.top { background: var(--bg) }`: those cells are bg-tinted
            Box(
                Modifier.fillMaxSize().then(if (pos == "top") Modifier.background(c.bg) else Modifier).padding(vertical = 6.dp),
                contentAlignment = al,
            ) { CellM(m.s("v") ?: "", base * .88f) }
        }
    }
}

@Composable
private fun BoxScope.SignCell(
    ri: Int, j: Int, s: String, values: Map<String, String>, wrong: Set<String>, shake: Int, disabled: Boolean,
    onPick: ((String) -> Unit)?, qArea: Boolean,
) {
    val c = L3.c
    if (s == "||") { Box(Modifier.fillMaxSize().dbl(c.ink2)); return }
    val style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight(600), fontSize = L3.t.sz(16.8f))
    if (s != "?") {
        val (col, w) = when (s) { "+" -> c.ok to 600; "-" -> c.bad to 600; "0" -> c.ink to 500; else -> c.ink to 600 }
        BasicText(if (s == "-") "−" else s, Modifier.align(Alignment.Center), style = style.copy(color = col, fontWeight = FontWeight(w)))
        return
    }
    // .tt-in: the 40 × 40 sign button; set-pos / set-neg once chosen, .wrong shakes
    val k = "$ri:$j"
    val v = values[k]
    val sh = RoundedCornerShape(if (qArea) 12.dp else 10.dp)
    val (fg, bg) = when (v) { "+" -> c.ok to c.okCont; "-" -> c.bad to c.badCont; else -> c.pri to c.priSoft }
    val src = remember { MutableInteractionSource() }
    val down by src.collectIsPressedAsState()
    val sk = rememberShake(if (k in wrong) shake else 0, 300)
    val lip = when (v) { "+" -> mix(c.ok, .4f); "-" -> mix(c.bad, .4f); else -> mix(c.pri, .35f) }
    Box(
        Modifier.align(Alignment.Center).size(40.dp)
            .graphicsLayer { translationX = sk.value * density; if (qArea && down && !disabled) translationY = 2.dp.toPx() }
            .then(if (qArea && !(down && !disabled)) Modifier.dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = lip)) else Modifier)
            .background(bg, sh)
            .drawBehind {
                val w = 1.5.dp.toPx(); val r = (if (qArea) 12.dp else 10.dp).toPx()
                drawRoundRect(
                    fg, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), CornerRadius(r - w / 2),
                    style = Stroke(w, pathEffect = if (v == null) PathEffect.dashPathEffect(floatArrayOf(2 * w, w)) else null),
                )
            }
            .clickable(interactionSource = src, indication = null, enabled = !disabled && onPick != null, onClickLabel = "choose sign") { onPick?.invoke(k) },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(when (v) { "+" -> "+"; "-" -> "−"; else -> "?" }, style = style.copy(color = fg, fontWeight = FontWeight(700)))
    }
}
