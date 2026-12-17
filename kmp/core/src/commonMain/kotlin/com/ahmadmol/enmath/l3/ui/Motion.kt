package com.ahmadmol.enmath.l3.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** whether a newly shown screen cascades its first blocks in (forward, tab and up transitions) */
val LocalCascade = compositionLocalOf { false }

private class CascAlign(val a: Alignment.Horizontal) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = this@CascAlign
}

private object CascScope : ColumnScope {
    override fun Modifier.weight(weight: Float, fill: Boolean): Modifier = this
    override fun Modifier.align(alignment: Alignment.Horizontal): Modifier = this.then(CascAlign(alignment))
    override fun Modifier.alignBy(alignmentLine: VerticalAlignmentLineAlias): Modifier = this
    override fun Modifier.alignBy(alignmentLineBlock: (Measured) -> Int): Modifier = this
}

private typealias VerticalAlignmentLineAlias = androidx.compose.ui.layout.VerticalAlignmentLine

private val CASC_EASE = CubicBezierEasing(.2f, .8f, .2f, 1f)

/**
 * A scroll-body column whose first seven blocks settle in one after another (L3.3 motion: 36 ms apart, 420 ms, 14 dp rise).
 * Behaves like Column (with .align); weight is ignored (the body scrolls).
 */
@Composable
fun CascCol(modifier: Modifier = Modifier, spacing: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    val play = LocalCascade.current
    val prog = remember { Animatable(if (play) 0f else 1f) }
    LaunchedEffect(Unit) { if (play) prog.animateTo(1f, tween(60 + 6 * 36 + 420, easing = LinearEasing)) }
    Layout({ CascScope.content() }, modifier) { ms, cs ->
        val loose = cs.copy(minWidth = 0, minHeight = 0)
        val ps = ms.map { it.measure(loose) }
        val w = if (cs.hasBoundedWidth) cs.maxWidth else (ps.maxOfOrNull { it.width } ?: 0)
        val gap = spacing.roundToPx()
        val h = ps.sumOf { it.height } + gap * (ps.size - 1).coerceAtLeast(0)
        val rise = 14.dp.toPx()
        layout(w, h.coerceAtLeast(cs.minHeight)) {
            var y = 0
            ps.forEachIndexed { i, p ->
                val a = (ms[i].parentData as? CascAlign)?.a ?: Alignment.Start
                val x = a.align(p.width, w, layoutDirection)
                if (i < 7 && play) p.placeWithLayer(x, y) {
                    val tms = prog.value * (60 + 6 * 36 + 420) - (60 + i * 36)
                    val e = CASC_EASE.transform((tms / 420f).coerceIn(0f, 1f))
                    alpha = e; translationY = rise * (1f - e)
                } else p.place(x, y)
                y += p.height + gap
            }
        }
    }
}
