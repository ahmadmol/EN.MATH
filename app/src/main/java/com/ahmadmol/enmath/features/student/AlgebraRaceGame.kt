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

/** Algebra race: 10 generated linear equations (x + b = c, then ax + b = c, then a(x + b) = c). */
@Composable
fun AlgebraRaceGame(state: LearningState, repository: ModernStudentRepository?, onBack: () -> Unit) {
    MathGameScreen(state, repository, MathGame.ALGEBRA_RACE, tr("Algebra Race", "سباق الجبر"),
        tr("Solve each equation to move the car through the next gate.", "حلّ كل معادلة لتعبر السيارة البوابة التالية."), onBack) { progress, gates ->
        AlgebraRaceTrack(progress, gates)
    }
}

@Composable private fun AlgebraRaceTrack(progress: Float, gates: Int) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scheme = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxWidth().height(156.dp).testTag("algebra-race-scene")) {
        val w = size.width
        val h = size.height
        val roadTop = h * 0.42f
        val roadHeight = h * 0.4f
        drawRoundRect(scheme.primaryContainer.copy(alpha = .35f), cornerRadius = CornerRadius(28f, 28f))
        drawRect(Color(0xFF243044), Offset(0f, roadTop), Size(w, roadHeight))
        var dash = 16f
        while (dash < w) {
            drawRoundRect(scheme.primary.copy(alpha = .85f), Offset(dash, roadTop + roadHeight / 2f), Size(22f, 4f), CornerRadius(2f, 2f))
            dash += 40f
        }
        val finishX = if (rtl) 16f else w - 28f
        drawRect(Color.White, Offset(finishX, roadTop + 8f), Size(6f, roadHeight - 16f))
        drawRect(scheme.primary, Offset(finishX + 6f, roadTop + 8f), Size(6f, roadHeight - 16f))
        val t = progress.coerceIn(0f, 1f)
        val carX = if (rtl) w * (0.72f - 0.58f * t) else w * (0.08f + 0.58f * t)
        drawRaceCar(carX, roadTop + roadHeight * 0.18f, scheme.primary, scheme.onPrimary)
        repeat(gates) { index ->
            val gateT = (index + 1) / gates.toFloat()
            val gateX = if (rtl) w * (0.72f - 0.58f * gateT) else w * (0.08f + 0.58f * gateT)
            val passed = t + 0.02f >= gateT
            drawLine(if (passed) scheme.primary else scheme.outline, Offset(gateX, roadTop + 4f), Offset(gateX, roadTop + roadHeight - 4f), 3f)
            drawCircle(if (passed) scheme.primary else scheme.outline, 5f, Offset(gateX, roadTop + 4f))
        }
    }
}

private fun DrawScope.drawRaceCar(x: Float, y: Float, body: Color, glass: Color) {
    drawRoundRect(body, Offset(x, y), Size(78f, 28f), CornerRadius(12f, 12f))
    drawRoundRect(glass, Offset(x + 22f, y - 12f), Size(32f, 16f), CornerRadius(8f, 8f))
    drawCircle(Color(0xFF10141C), 7f, Offset(x + 16f, y + 28f))
    drawCircle(Color(0xFF10141C), 7f, Offset(x + 60f, y + 28f))
}
