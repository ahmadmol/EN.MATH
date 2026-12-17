package com.ahmadmol.enmath.l3.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.IcData
import com.ahmadmol.enmath.l3.core.IcPart

/** Extra icons registered by screen files (EMI.add). */
object IcReg {
    private val extra = HashMap<String, List<IcPart>>()
    private val cache = HashMap<String, ImageVector>()
    fun add(name: String, parts: List<IcPart>) { extra[name] = parts; cache.remove(name) }
    fun has(name: String) = name in extra || name in IcData.all
    fun vector(name: String, sw: Float? = null): ImageVector {
        val key = if (sw == null) name else "$name@$sw"
        return cache.getOrPut(key) {
            val parts = extra[name] ?: IcData.all[name] ?: IcData.all.getValue("info")
            val b = ImageVector.Builder(name = key, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            parts.forEach { pt ->
                val nodes = addPathNodes(pt.d)
                if (pt.fill) b.addPath(nodes, fill = SolidColor(Color.Black), fillAlpha = pt.op)
                else b.addPath(
                    nodes, stroke = SolidColor(Color.Black), strokeLineWidth = if (pt.sw != 1.8f) pt.sw else sw ?: 1.8f,
                    strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, strokeAlpha = pt.op,
                )
            }
            b.build()
        }
    }
}

/**
 * EMI(name, cls): the app's own icon set on the 24-grid, 1.8 stroke, round caps and joins.
 * Directional icons (arrow, chevF, chevB) mirror in RTL unless [noflip].
 */
@Composable
fun Ic(name: String, modifier: Modifier = Modifier, size: Dp = 24.dp, color: Color = LocalInk.current, noflip: Boolean = false, sw: Float? = null) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val flip = rtl && !noflip && name in IcData.FLIP
    Image(
        painter = rememberVectorPainter(IcReg.vector(name, sw)),
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = modifier.size(size).then(if (flip) Modifier.scale(-1f, 1f) else Modifier),
    )
}
