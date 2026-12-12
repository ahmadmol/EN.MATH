package com.ahmadmol.enmath.features.student

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.data.LearningState
import com.ahmadmol.enmath.core.data.MathGame
import com.ahmadmol.enmath.core.data.ModernStudentRepository
import com.ahmadmol.enmath.core.design.tr

/** Fraction ship: 10 generated rounds (reduce, build an equal fraction, compare two fractions). */
@Composable
fun FractionShipGame(state: LearningState, repository: ModernStudentRepository?, onBack: () -> Unit) {
    MathGameScreen(state, repository, MathGame.FRACTION_SHIP, tr("Fraction Ship", "سفينة الكسور"),
        tr("Answer each fraction round to sail over the next bridge.", "أجب عن كل جولة كسور لتعبر السفينة الجسر التالي."), onBack) { progress, gates ->
        FractionShipScene(progress, gates)
    }
}

@Composable private fun FractionShipScene(progress: Float, gates: Int) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val water = Color(0xFF0E4C6E)
    val hull = Color(0xFFD97706)
    Canvas(Modifier.fillMaxWidth().height(156.dp).testTag("fraction-ship-scene")) {
        val w = size.width
        val h = size.height
        drawRect(water.copy(alpha = .85f))
        val wave = Path().apply {
            moveTo(0f, h * .62f)
            quadraticTo(w * .25f, h * .5f, w * .5f, h * .62f)
            quadraticTo(w * .75f, h * .74f, w, h * .58f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(wave, Color(0xFF1677A8))
        val t = progress.coerceIn(0f, 1f)
        val shipX = if (rtl) w * (0.78f - 0.62f * t) else w * (0.1f + 0.62f * t)
        drawShip(shipX, h * .48f, hull)
        repeat(gates) { index ->
            val bridgeT = (index + 1) / gates.toFloat()
            val x = if (rtl) w * (0.78f - 0.62f * bridgeT) else w * (0.1f + 0.62f * bridgeT)
            val open = t + 0.02f >= bridgeT
            drawLine(if (open) Color(0xFF8D6A32) else Color(0xFFB9C4D4), Offset(x - 18f, h * .7f), Offset(x + 18f, h * .7f), 6f)
            drawLine(if (open) Color(0xFF8D6A32) else Color(0xFFB9C4D4), Offset(x - 16f, h * .7f), Offset(x, h * .52f), 3f)
            drawLine(if (open) Color(0xFF8D6A32) else Color(0xFFB9C4D4), Offset(x + 16f, h * .7f), Offset(x, h * .52f), 3f)
        }
    }
}

private fun DrawScope.drawShip(x: Float, y: Float, hull: Color) {
    val body = Path().apply {
        moveTo(x, y)
        lineTo(x + 54f, y)
        lineTo(x + 44f, y + 18f)
        lineTo(x + 10f, y + 18f)
        close()
    }
    drawPath(body, hull)
    drawLine(Color.White, Offset(x + 28f, y), Offset(x + 28f, y - 28f), 3f)
    val sail = Path().apply {
        moveTo(x + 30f, y - 26f)
        lineTo(x + 48f, y - 4f)
        lineTo(x + 30f, y - 4f)
        close()
    }
    drawPath(sail, Color(0xFFF4F7FB))
}
