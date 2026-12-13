package com.ahmadmol.enmath.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.design.tokens.DamascenePalette
import com.ahmadmol.enmath.core.design.tokens.LocalDamascene

/**
 * Direction B shapes. Restraint (RECOMMENDATION.md): the chamfer goes on stations, primary buttons and stamps only;
 * cards and inputs keep ordinary radii so shadows and focus rings work.
 */
object DamasceneShapes {
    val button = CutCornerShape(12.dp)
    val station = CutCornerShape(30)
    val card = RoundedCornerShape(18.dp)
    val primaryHeight = 56.dp
}

/** The six station states of the design system. Each differs in shape or stroke, never only in colour. */
enum class StationState { LOCKED, AVAILABLE, CURRENT, COMPLETED, MASTERED, REVIEW_DUE }

/**
 * A chamfered (octagon) station. LOCKED is a dashed outline with a lock, AVAILABLE a solid outline, CURRENT filled
 * inside a gold frame, COMPLETED tinted with a check, MASTERED gold with a star, REVIEW_DUE wears a dashed amber ring.
 * [modifier] lands on the tappable octagon, which is never smaller than 52dp.
 */
@Composable
fun DamasceneStation(
    state: StationState,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalDamascene.current
    val outer = stationSlot(state)
    val inner = outer - 12.dp
    val fill = when (state) {
        StationState.CURRENT -> p.pri
        StationState.COMPLETED -> p.hl2
        StationState.MASTERED -> p.gold
        else -> p.paper
    }
    val tint = when (state) {
        StationState.LOCKED -> p.ink2
        StationState.CURRENT -> p.onPri
        StationState.COMPLETED -> p.pri2
        StationState.MASTERED -> p.onGold
        StationState.REVIEW_DUE -> p.review
        StationState.AVAILABLE -> p.pri
    }
    val border = when (state) {
        StationState.LOCKED -> null
        StationState.AVAILABLE, StationState.COMPLETED -> BorderStroke(2.dp, p.pri)
        StationState.CURRENT -> null
        StationState.MASTERED -> BorderStroke(2.dp, p.gold2)
        StationState.REVIEW_DUE -> BorderStroke(2.dp, p.review)
    }
    val glyph = when (state) {
        StationState.LOCKED -> Icons.Rounded.Lock
        StationState.COMPLETED -> Icons.Rounded.Check
        StationState.MASTERED -> Icons.Rounded.Star
        StationState.REVIEW_DUE -> Icons.Rounded.History
        else -> icon
    }
    Box(Modifier.size(outer), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) { stationDecoration(state, p, inner.toPx()) }
        Surface(
            onClick = onClick,
            modifier = modifier.size(inner),
            shape = DamasceneShapes.station,
            color = fill,
            contentColor = tint,
            border = border,
        ) {
            Box(contentAlignment = Alignment.Center) { Icon(glyph, null, Modifier.size(24.dp), tint = tint) }
        }
    }
}

fun stationSlot(state: StationState): Dp = if (state == StationState.CURRENT) 80.dp else 68.dp

private fun DrawScope.stationDecoration(state: StationState, p: DamascenePalette, inner: Float) {
    val c = Offset(size.width / 2f, size.height / 2f)
    when (state) {
        StationState.LOCKED -> {
            val path = octagon(c, inner - 2.dp.toPx())
            drawPath(path, p.ink2, style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
        }
        StationState.CURRENT -> drawPath(octagon(c, size.minDimension - 3.dp.toPx()), p.gold, style = Stroke(3.dp.toPx()))
        StationState.REVIEW_DUE -> drawCircle(p.review, radius = size.minDimension / 2f - 1.5.dp.toPx(), center = c,
            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))))
        StationState.MASTERED -> drawPath(octagon(c, size.minDimension - 3.dp.toPx()), p.gold2, style = Stroke(1.5.dp.toPx()))
        else -> Unit
    }
}

/** A regular-cut octagon matching [DamasceneShapes.station] (30% corner cut), centred on [c] with side [s]. */
private fun octagon(c: Offset, s: Float): Path {
    val h = s / 2f
    val cut = s * .30f
    val l = c.x - h; val t = c.y - h; val r = c.x + h; val b = c.y + h
    return Path().apply {
        moveTo(l + cut, t); lineTo(r - cut, t); lineTo(r, t + cut); lineTo(r, b - cut)
        lineTo(r - cut, b); lineTo(l + cut, b); lineTo(l, b - cut); lineTo(l, t + cut); close()
    }
}

/**
 * One row on the central axis. The station sits on the axis; the label alternates sides (even rows at the start)
 * with a fixed gap, and the free side may hold a companion. At large text, or when a side would be narrower than
 * 96dp, the row becomes a list item (station at the start, label filling the rest) so labels never collide.
 */
@Composable
fun StationAxisRow(
    index: Int,
    modifier: Modifier = Modifier,
    companion: (@Composable (Dp) -> Unit)? = null,
    station: @Composable () -> Unit,
    label: @Composable () -> Unit,
) {
    val p = LocalDamascene.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gap = 12.dp
        val slot = 80.dp
        val side = (maxWidth - slot) / 2 - gap
        val list = fontScale > 1.3f || side < 96.dp
        val axis = Modifier.drawBehind {
            val x = if (!list) size.width / 2f else if (rtl) size.width - slot.toPx() / 2f else slot.toPx() / 2f
            val extend = 10.dp.toPx()
            drawLine(p.line, Offset(x, -extend), Offset(x, size.height + extend), 8.dp.toPx())
            drawLine(p.gold.copy(alpha = .55f), Offset(x, -extend), Offset(x, size.height + extend), 1.2.dp.toPx())
        }
        if (list) {
            Row(axis.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap)) {
                Box(Modifier.width(slot), contentAlignment = Alignment.Center) { station() }
                Box(Modifier.weight(1f)) { label() }
            }
        } else {
            val labelAtStart = index % 2 == 0
            Row(axis.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(side), contentAlignment = Alignment.CenterEnd) {
                    if (labelAtStart) label() else companion?.invoke(side)
                }
                Spacer(Modifier.width(gap))
                Box(Modifier.width(slot), contentAlignment = Alignment.Center) { station() }
                Spacer(Modifier.width(gap))
                Box(Modifier.width(side), contentAlignment = Alignment.CenterStart) {
                    if (!labelAtStart) label() else companion?.invoke(side)
                }
            }
        }
    }
}

/** The faint 8-point-star lattice. Only behind headers and empty areas: never behind body text, maths or keypads. */
fun Modifier.starLattice(color: Color): Modifier = drawBehind {
    val unit = 1.dp.toPx()
    val tile = 56f * unit
    val a = listOf(28f to 6f, 34f to 22f, 50f to 28f, 34f to 34f, 28f to 50f, 22f to 34f, 6f to 28f, 22f to 22f)
    val b = listOf(12.4f to 12.4f, 28f to 20f, 43.6f to 12.4f, 36f to 28f, 43.6f to 43.6f, 28f to 36f, 12.4f to 43.6f, 20f to 28f)
    fun shape(points: List<Pair<Float, Float>>) = Path().apply {
        points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * unit, y * unit) else lineTo(x * unit, y * unit) }
        close()
    }
    val star = shape(a)
    val square = shape(b)
    val stroke = Stroke(unit)
    clipRect {
        var y = 0f
        while (y < size.height) {
            var x = 0f
            while (x < size.width) {
                translate(x, y) { drawPath(star, color, style = stroke); drawPath(square, color, style = stroke) }
                x += tile
            }
            y += tile
        }
    }
}

/** The primary action in B's language: solid, chamfered, at least 56dp high, with a small gold star mark. */
@Composable
fun DamasceneActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalDamascene.current
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = DamasceneShapes.primaryHeight),
        shape = DamasceneShapes.button,
        colors = ButtonDefaults.buttonColors(containerColor = p.pri, contentColor = p.onPri),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Text("✦", color = p.gold2, style = MaterialTheme.typography.labelSmall, modifier = Modifier.clearAndSetSemantics { })
    }
}

/**
 * C's floating "next step" card in B's language (D-023): solid paper, gold frame, ordinary card radius, never glass.
 * It shows one next step; [onOpen] is the screen's existing continue action.
 */
@Composable
fun DamasceneNextCard(
    caption: String,
    title: String,
    action: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalDamascene.current
    val compact = LocalDensity.current.fontScale > 1.3f
    Surface(
        modifier = modifier.fillMaxWidth().semantics { paneTitle = caption }.testTag("home-next-card"),
        shape = DamasceneShapes.card,
        color = p.paper,
        contentColor = p.ink,
        border = BorderStroke(1.5.dp, p.gold),
        shadowElevation = 10.dp,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = "$caption: $title" }) {
                if (!compact) Text(caption, style = MaterialTheme.typography.labelMedium, color = p.ink2)
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = if (compact) 1 else 2, overflow = TextOverflow.Ellipsis)
            }
            DamasceneActionButton(action, onOpen, Modifier.testTag("home-next-action"))
        }
    }
}
