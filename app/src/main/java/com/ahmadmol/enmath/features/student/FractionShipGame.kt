package com.ahmadmol.enmath.features.student

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.data.AvatarPose
import com.ahmadmol.enmath.core.data.G9AnswerPolicy
import com.ahmadmol.enmath.core.design.LocalReducedMotion
import com.ahmadmol.enmath.core.design.StudentAvatar
import com.ahmadmol.enmath.core.design.tr

data class FractionShipBridge(
    val id: Int,
    val sourceFraction: String,
    val numerator: Int,
    val denominator: Int,
    val options: List<String>,
    val correctIndex: Int,
    val hint: String,
    val explanation: String
)

val defaultFractionShipBridges = listOf(
    FractionShipBridge(
        id = 1,
        sourceFraction = "2 / 4",
        numerator = 2,
        denominator = 4,
        options = listOf("1 / 2", "1 / 4", "3 / 4", "2 / 3"),
        correctIndex = 0,
        hint = "اقسم كلاً من البسط والمقام على 2",
        explanation = "2 / 4 = (2 ÷ 2) / (4 ÷ 2) = 1 / 2"
    ),
    FractionShipBridge(
        id = 2,
        sourceFraction = "6 / 9",
        numerator = 6,
        denominator = 9,
        options = listOf("3 / 9", "2 / 3", "1 / 3", "4 / 6"),
        correctIndex = 1,
        hint = "القاسم المشترك الأكبر للعددين 6 و 9 هو 3",
        explanation = "6 / 9 = (6 ÷ 3) / (9 ÷ 3) = 2 / 3"
    ),
    FractionShipBridge(
        id = 3,
        sourceFraction = "15 / 20",
        numerator = 15,
        denominator = 20,
        options = listOf("5 / 10", "1 / 4", "3 / 4", "3 / 5"),
        correctIndex = 2,
        hint = "اقسم البسط والمقام على 5",
        explanation = "15 / 20 = (15 ÷ 5) / (20 ÷ 5) = 3 / 4"
    ),
    FractionShipBridge(
        id = 4,
        sourceFraction = "8 / 12",
        numerator = 8,
        denominator = 12,
        options = listOf("4 / 12", "2 / 3", "3 / 4", "1 / 2"),
        correctIndex = 1,
        hint = "اقسم كلا العددين على 4",
        explanation = "8 / 12 = (8 ÷ 4) / (12 ÷ 4) = 2 / 3"
    )
)

/** Accepts only a positive reduced fraction equal to num/den. 2/4 is not accepted for 1/2. */
fun isEquivalentReducedFraction(input: String, num: Int, den: Int): Boolean =
    G9AnswerPolicy.simplifiesTo(input, num, den)

fun fractionShipOptionAccepted(bridge: FractionShipBridge, option: String): Boolean =
    isEquivalentReducedFraction(option, bridge.numerator, bridge.denominator)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FractionShipGame(
    onBack: () -> Unit
) {
    val bridges = defaultFractionShipBridges
    val total = bridges.size
    val reduce = LocalReducedMotion.current

    var currentBridgeIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<Int?>(null) }
    var isAnswerChecked by rememberSaveable { mutableStateOf(false) }
    var hintVisible by rememberSaveable { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }

    val currentBridge = bridges[currentBridgeIndex]
    val isCorrect = selectedOption?.let { fractionShipOptionAccepted(currentBridge, currentBridge.options[it]) } == true

    val progressFraction = currentBridgeIndex.toFloat() / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = if (reduce) 0 else 600),
        label = "shipProgress"
    )

    val companionPose = when {
        completed -> AvatarPose.CELEBRATING
        isAnswerChecked && isCorrect -> AvatarPose.CORRECT
        isAnswerChecked && !isCorrect -> AvatarPose.ENCOURAGING
        hintVisible -> AvatarPose.THINKING
        else -> AvatarPose.IDLE
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("screen-fraction-ship"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tr("Fraction Ship", "سفينة الكسور"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("fraction-ship-back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Back", "رجوع"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                tr(
                    "Optional practice. Only a reduced equivalent opens the bridge. It is not saved as curriculum progress or gems.",
                    "تدريب اختياري. الجسر يُفتح بكسر مختزل مكافئ فقط. لا يُحتسب في المنهج ولا يمنح جواهر."
                ),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FractionShipScene(if (completed) 1f else animatedProgress)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudentAvatar(pose = companionPose, size = 48.dp, motionEnabled = !reduce)
                Text(
                    text = tr("Bridge ${currentBridgeIndex + 1} of $total", "الجسر ${currentBridgeIndex + 1} من $total"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (completed) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Anchor,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(60.dp)
                        )
                        Text(
                            text = tr("Safe Harbor Reached!", "وصلت السفينة إلى الميناء الآمن!"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = tr(
                                "All island bridges were crossed by finding the matching equivalent fractions!",
                                "تم عبور جميع جسور الجزر بنجاح عبر إيجاد الكسور المتكافئة المختزلة بدقة رياضية!"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                        ) {
                            Text(tr("Back to Tools", "العودة إلى الأدوات"))
                        }
                    }
                }
                return@Column
            }

            // Island Bridge Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tr("Select the equivalent reduced fraction to cross the bridge:", "اختر الكسر المكافئ والمختزل لفتح الجسر والعبور:"),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = currentBridge.sourceFraction,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                textDirection = TextDirection.Ltr
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Bridge Options
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentBridge.options.forEachIndexed { index, option ->
                            val isSelected = selectedOption == index
                            val optionAccepted = fractionShipOptionAccepted(currentBridge, option)
                            val bridgeBg = when {
                                isAnswerChecked && optionAccepted -> MaterialTheme.colorScheme.primaryContainer
                                isAnswerChecked && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!isAnswerChecked) {
                                        selectedOption = index
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("fraction-bridge-$index"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = bridgeBg),
                                border = BorderStroke(
                                    if (isSelected || (isAnswerChecked && optionAccepted)) 2.dp else 1.dp,
                                    if (isAnswerChecked && optionAccepted) MaterialTheme.colorScheme.primary
                                    else if (isAnswerChecked && isSelected) MaterialTheme.colorScheme.error
                                    else if (isSelected) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tr("Bridge", "جسر")} ${index + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            textDirection = TextDirection.Ltr
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (!isAnswerChecked) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { hintVisible = true },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                enabled = !hintVisible
                            ) {
                                Icon(Icons.Rounded.Lightbulb, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Hint", "تلميح"))
                            }

                            Button(
                                onClick = {
                                    if (selectedOption != null) {
                                        isAnswerChecked = true
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("fraction-sail-btn"),
                                enabled = selectedOption != null
                            ) {
                                Text(tr("Sail Across", "إبحار"))
                            }
                        }

                        if (hintVisible) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.secondary)
                                    Text(currentBridge.hint, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    } else {
                        // Feedback and Explanation
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isCorrect) tr("Bridge opened! Ship sailed safely to next island.", "فُتح الجسر! أبحرت السفينة بأمان إلى الجزيرة التالية.")
                                    else tr("Bridge blocked! Here is the mathematical reduction:", "الجسر مغلق! إليك طريقة الاختزال الرياضي الصحيحة:"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = currentBridge.explanation,
                                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (!G9AnswerPolicy.prototypeRoundMayAdvance(isCorrect)) {
                                    selectedOption = null
                                    isAnswerChecked = false
                                    return@Button
                                }
                                if (currentBridgeIndex < total - 1) {
                                    currentBridgeIndex++
                                    selectedOption = null
                                    isAnswerChecked = false
                                    hintVisible = false
                                } else {
                                    completed = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("fraction-next-btn")
                        ) {
                            Text(
                                if (!isCorrect) tr("Try again after the correction", "حاول مجددًا بعد قراءة التصحيح")
                                else if (currentBridgeIndex < total - 1) tr("Next Island", "الجزيرة التالية")
                                else tr("Reach Port", "الرسو في الميناء")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun FractionShipScene(progress: Float) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val p = com.ahmadmol.enmath.core.design.L3.c
    // Level 03 scene: warm sky, layered sea, stone arch bridges that lift as each fraction is matched, a clay boat.
    Canvas(Modifier.fillMaxWidth().height(168.dp).clip(RoundedCornerShape(20.dp)).testTag("fraction-ship-scene")) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(lerpC(p.surface, p.acc, if (p.dark) .22f else .18f), lerpC(p.surface, p.hint, if (p.dark) .22f else .14f))))
        drawCircle(lerpC(p.acc, p.surface, .25f), h * .11f, Offset(if (rtl) w * .18f else w * .82f, h * .2f))
        val seaTop = h * .55f
        val sea = Color(0xFF3A8FD4)
        drawRect(Brush.verticalGradient(listOf(lerpC(sea, p.surface, .2f), lerpC(sea, Color.Black, if (p.dark) .4f else .2f)), seaTop, h), Offset(0f, seaTop), Size(w, h - seaTop))
        repeat(3) { row ->
            val y = seaTop + 14f + row * 18f
            val wave = Path().apply {
                moveTo(0f, y)
                var x = 0f
                while (x < w) { quadraticTo(x + 18f, y - 6f, x + 36f, y); x += 36f }
            }
            drawPath(wave, Color.White.copy(alpha = .22f - row * .05f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.5f))
        }
        val t = progress.coerceIn(0f, 1f)
        repeat(4) { index ->
            val bridgeT = (index + 1) / 4f
            val x = if (rtl) w * (0.78f - 0.62f * bridgeT) else w * (0.1f + 0.62f * bridgeT)
            val open = t + 0.02f >= bridgeT
            val stone = if (open) p.ok else lerpC(p.surface3, p.ink3, .25f)
            val lift = if (open) 18f else 0f
            drawRoundRect(stone, Offset(x - 26f, seaTop - 4f), Size(8f, 26f), CornerRadius(3f, 3f))
            drawRoundRect(stone, Offset(x + 18f, seaTop - 4f), Size(8f, 26f), CornerRadius(3f, 3f))
            drawRoundRect(stone, Offset(x - 28f, seaTop - 12f - lift), Size(56f, 8f), CornerRadius(4f, 4f))
            if (open) drawCircle(Color.White, 5f, Offset(x, seaTop - 26f - lift))
        }
        val shipX = if (rtl) w * (0.78f - 0.62f * t) else w * (0.1f + 0.62f * t)
        drawShip(shipX - 27f, seaTop + 4f, p.acc, lerpC(p.acc, Color.Black, .25f), p.surface)
    }
}

private fun lerpC(a: Color, b: Color, t: Float) = com.ahmadmol.enmath.core.design.lerpColor(a, b, t)

private fun DrawScope.drawShip(x: Float, y: Float, hull: Color, shade: Color, sailColor: Color) {
    drawOval(Color.Black.copy(alpha = .18f), Offset(x + 4f, y + 18f), Size(50f, 8f))
    val body = Path().apply {
        moveTo(x, y); lineTo(x + 58f, y); lineTo(x + 46f, y + 20f); lineTo(x + 12f, y + 20f); close()
    }
    drawPath(body, Brush.verticalGradient(listOf(hull, shade), y, y + 20f))
    drawRect(Color.White.copy(alpha = .4f), Offset(x + 6f, y + 3f), Size(46f, 3f))
    drawLine(Color(0xFF6B4A2B), Offset(x + 29f, y), Offset(x + 29f, y - 34f), 3.5f)
    val sail = Path().apply { moveTo(x + 31f, y - 32f); lineTo(x + 52f, y - 6f); lineTo(x + 31f, y - 6f); close() }
    drawPath(sail, sailColor)
    val jib = Path().apply { moveTo(x + 27f, y - 26f); lineTo(x + 27f, y - 6f); lineTo(x + 12f, y - 6f); close() }
    drawPath(jib, sailColor.copy(alpha = .85f))
}
