package com.ahmadmol.enmath.features.student

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.core.data.AvatarPose
import com.ahmadmol.enmath.core.data.G9AnswerPolicy
import com.ahmadmol.enmath.core.data.MathInput
import com.ahmadmol.enmath.core.design.LocalReducedMotion
import com.ahmadmol.enmath.core.design.StudentAvatar
import com.ahmadmol.enmath.core.design.tr

data class AlgebraRaceStage(
    val id: Int,
    val equation: String,
    val questionPrompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint: String,
    val explanation: String
)

val defaultAlgebraRaceStages = listOf(
    AlgebraRaceStage(
        id = 1,
        equation = "x + 3 = 8",
        questionPrompt = "اختر البوابة التي تعبر بالمعادلة إلى الحل الصحيح:",
        options = listOf("x = 3", "x = 5", "x = 8", "x = 11"),
        correctIndex = 1,
        hint = "اطرح 3 من طرفي المعادلة: 8 - 3",
        explanation = "x + 3 = 8  ⇒  x = 8 - 3  ⇒  x = 5"
    ),
    AlgebraRaceStage(
        id = 2,
        equation = "2x = 14",
        questionPrompt = "أي مسار يقود إلى القيمة الصحيحة للمجهول؟",
        options = listOf("x = 12", "x = 28", "x = 7", "x = 16"),
        correctIndex = 2,
        hint = "اقسم كلا طرفي المعادلة على 2: 14 ÷ 2",
        explanation = "2x = 14  ⇒  x = 14 / 2  ⇒  x = 7"
    ),
    AlgebraRaceStage(
        id = 3,
        equation = "x - 5 = 9",
        questionPrompt = "اختر بوابة الانطلاق الصحيحة:",
        options = listOf("x = 14", "x = 4", "x = -4", "x = 45"),
        correctIndex = 0,
        hint = "أضف 5 إلى كلا الطرفين: 9 + 5",
        explanation = "x - 5 = 9  ⇒  x = 9 + 5  ⇒  x = 14"
    ),
    AlgebraRaceStage(
        id = 4,
        equation = "3x + 1 = 16",
        questionPrompt = "أي بوابة تحقق التوازن الدقيق للمعادلة؟",
        options = listOf("x = 6", "x = 3", "x = 5", "x = 15"),
        correctIndex = 2,
        hint = "اطرح 1 أولاً: 3x = 15 ثم اقسم على 3",
        explanation = "3x + 1 = 16  ⇒  3x = 15  ⇒  x = 5"
    )
)

/** Integer check for the prototype equations. The option index is not the grader. */
fun algebraOptionValue(option: String): Int? {
    val match = Regex("^x=(-?\\d+)$").matchEntire(MathInput.normalize(option)) ?: return null
    return match.groupValues[1].toIntOrNull()
}

fun algebraEquationHolds(equation: String, value: Int): Boolean {
    val parts = MathInput.normalize(equation).split("=")
    if (parts.size != 2) return false
    val right = parts[1].toIntOrNull() ?: return false
    val left = algebraLeft(parts[0], value) ?: return false
    return left == right
}

fun algebraChoiceAccepted(stage: AlgebraRaceStage, option: String): Boolean {
    val value = algebraOptionValue(option) ?: return false
    return algebraEquationHolds(stage.equation, value)
}

private fun algebraLeft(expression: String, value: Int): Int? {
    Regex("^(-?\\d+)x\\+(-?\\d+)$").matchEntire(expression)?.let {
        return it.groupValues[1].toInt() * value + it.groupValues[2].toInt()
    }
    Regex("^(-?\\d+)x-(\\d+)$").matchEntire(expression)?.let {
        return it.groupValues[1].toInt() * value - it.groupValues[2].toInt()
    }
    Regex("^(-?\\d+)x$").matchEntire(expression)?.let { return it.groupValues[1].toInt() * value }
    Regex("^x\\+(-?\\d+)$").matchEntire(expression)?.let { return value + it.groupValues[1].toInt() }
    Regex("^x-(\\d+)$").matchEntire(expression)?.let { return value - it.groupValues[1].toInt() }
    return if (expression == "x") value else null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlgebraRaceGame(
    onBack: () -> Unit
) {
    val stages = defaultAlgebraRaceStages
    val total = stages.size
    val reduce = LocalReducedMotion.current

    var currentStageIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<Int?>(null) }
    var isAnswerChecked by rememberSaveable { mutableStateOf(false) }
    var hintVisible by rememberSaveable { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }

    val currentStage = stages[currentStageIndex]
    val isCorrect = selectedOption?.let { algebraChoiceAccepted(currentStage, currentStage.options[it]) } == true

    val progressFraction = (currentStageIndex.toFloat()) / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = if (reduce) progressFraction else progressFraction,
        animationSpec = tween(durationMillis = if (reduce) 0 else 600),
        label = "raceProgress"
    )

    val companionPose = when {
        completed -> AvatarPose.CELEBRATING
        isAnswerChecked && isCorrect -> AvatarPose.CORRECT
        isAnswerChecked && !isCorrect -> AvatarPose.ENCOURAGING
        hintVisible -> AvatarPose.THINKING
        else -> AvatarPose.IDLE
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("screen-algebra-race"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tr("Algebra Race", "سباق الجبر"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("algebra-race-back")) {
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
                    "Optional practice. Only a correct gate moves the car. It is not saved as curriculum progress or gems.",
                    "تدريب اختياري. البوابة الصحيحة فقط تحرّك السيارة. لا يُحتسب في المنهج ولا يمنح جواهر."
                ),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AlgebraRaceTrack(if (completed) 1f else animatedProgress)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudentAvatar(pose = companionPose, size = 48.dp, motionEnabled = !reduce)
                Text(
                    text = tr("Stage ${currentStageIndex + 1} of $total", "المرحلة ${currentStageIndex + 1} من $total"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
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
                        Text(
                            text = tr("Race Complete! Champion Runner", "وصلت إلى خط النهاية! بطل الجبر"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = tr(
                                "You successfully solved all equation checkpoints and reached the finish line!",
                                "اجتزت جميع بوابات المعادلات الرياضية وحققت التوازن المطلوب بنجاح كامل!"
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

            // Current Equation Card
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
                        text = currentStage.questionPrompt,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = currentStage.equation,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                textDirection = TextDirection.Ltr
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // 4 Gate Buttons
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentStage.options.forEachIndexed { index, option ->
                            val isSelected = selectedOption == index
                            val optionAccepted = algebraChoiceAccepted(currentStage, option)
                            val gateColor = when {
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
                                    .testTag("algebra-gate-$index"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = gateColor),
                                border = BorderStroke(
                                    if (isSelected || (isAnswerChecked && optionAccepted)) 2.dp else 1.dp,
                                    if (isAnswerChecked && optionAccepted) MaterialTheme.colorScheme.primary
                                    else if (isAnswerChecked && isSelected) MaterialTheme.colorScheme.error
                                    else if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tr("Gate", "بوابة")} ${index + 1}",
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
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("algebra-check-btn"),
                                enabled = selectedOption != null
                            ) {
                                Text(tr("Advance Car", "انطلاق"))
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
                                    Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.primary)
                                    Text(currentStage.hint, style = MaterialTheme.typography.bodyMedium)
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
                                    text = if (isCorrect) tr("Correct path! Car accelerated ahead.", "مسار صحيح! تقدمت السيارة إلى الأمام.")
                                    else tr("Obstacle encountered! Here is how to cross safely:", "محاولة غير موفقة! إليك الخطوات الصحيحة للعبور:"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = currentStage.explanation,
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
                                if (currentStageIndex < total - 1) {
                                    currentStageIndex++
                                    selectedOption = null
                                    isAnswerChecked = false
                                    hintVisible = false
                                } else {
                                    completed = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("algebra-next-btn")
                        ) {
                            Text(
                                if (!isCorrect) tr("Try again after the correction", "حاول مجددًا بعد قراءة التصحيح")
                                else if (currentStageIndex < total - 1) tr("Next Stage", "المرحلة التالية")
                                else tr("Reach Finish Line", "الوصول إلى خط النهاية")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun AlgebraRaceTrack(progress: Float) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val p = com.ahmadmol.enmath.core.design.L3.c
    // Level 03 scene: soft sky, two rolling hills, a clay road with gold lane marks, flag gates and a chequered finish.
    Canvas(Modifier.fillMaxWidth().height(168.dp).clip(RoundedCornerShape(20.dp)).testTag("algebra-race-scene")) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(lerp(p.surface, p.hint, if (p.dark) .30f else .22f), lerp(p.surface, p.pri, if (p.dark) .18f else .10f))))
        drawCircle(lerp(p.gold, p.surface, .35f), h * .12f, Offset(if (rtl) w * .16f else w * .84f, h * .2f))
        val far = Path().apply { moveTo(0f, h * .5f); quadraticTo(w * .3f, h * .22f, w * .62f, h * .46f); quadraticTo(w * .82f, h * .34f, w, h * .44f); lineTo(w, h); lineTo(0f, h); close() }
        drawPath(far, lerp(p.surface, p.pri, if (p.dark) .30f else .26f))
        val near = Path().apply { moveTo(0f, h * .6f); quadraticTo(w * .45f, h * .44f, w, h * .58f); lineTo(w, h); lineTo(0f, h); close() }
        drawPath(near, lerp(p.surface, p.pri, if (p.dark) .45f else .42f))
        val roadTop = h * .62f
        val roadHeight = h * .28f
        drawRect(Color.Black.copy(alpha = .10f), Offset(0f, roadTop + roadHeight), Size(w, 6f))
        drawRect(if (p.dark) Color(0xFF2B3346) else Color(0xFF3A4458), Offset(0f, roadTop), Size(w, roadHeight))
        drawRect(Color.White.copy(alpha = .10f), Offset(0f, roadTop), Size(w, 3f))
        var dash = 14f
        while (dash < w) {
            drawRoundRect(p.gold, Offset(dash, roadTop + roadHeight / 2f - 2f), Size(22f, 4f), CornerRadius(2f, 2f))
            dash += 42f
        }
        val finishX = if (rtl) 14f else w - 30f
        val cell = roadHeight / 6f
        repeat(6) { r -> repeat(2) { c ->
            drawRect(if ((r + c) % 2 == 0) Color.White else Color(0xFF1B2130), Offset(finishX + c * 8f, roadTop + r * cell), Size(8f, cell))
        } }
        val t = progress.coerceIn(0f, 1f)
        repeat(4) { index ->
            val gateT = (index + 1) / 4f
            val gateX = if (rtl) w * (0.74f - 0.58f * gateT) else w * (0.1f + 0.58f * gateT)
            val passed = t + 0.02f >= gateT
            val pole = if (passed) p.ok else p.line2
            drawLine(pole, Offset(gateX, roadTop + roadHeight), Offset(gateX, roadTop - 30f), 4f)
            val flag = Path().apply { moveTo(gateX, roadTop - 30f); lineTo(gateX + (if (rtl) -20f else 20f), roadTop - 23f); lineTo(gateX, roadTop - 16f); close() }
            drawPath(flag, if (passed) p.ok else p.surface3)
        }
        val carX = if (rtl) w * (0.74f - 0.58f * t) else w * (0.1f + 0.58f * t)
        drawRaceCar(carX - 39f, roadTop + roadHeight * .12f, p.pri, p.pri2, lerp(Color.White, p.priCont, .3f))
    }
}

private fun lerp(a: Color, b: Color, t: Float) = com.ahmadmol.enmath.core.design.lerpColor(a, b, t)

private fun DrawScope.drawRaceCar(x: Float, y: Float, body: Color, shade: Color, glass: Color) {
    drawOval(Color.Black.copy(alpha = .22f), Offset(x + 4f, y + 30f), Size(74f, 10f))
    drawRoundRect(Brush.verticalGradient(listOf(body, shade), y, y + 28f), Offset(x, y + 4f), Size(78f, 26f), CornerRadius(13f, 13f))
    drawRoundRect(Brush.verticalGradient(listOf(body, shade), y - 12f, y + 6f), Offset(x + 18f, y - 10f), Size(40f, 18f), CornerRadius(9f, 9f))
    drawRoundRect(glass, Offset(x + 24f, y - 6f), Size(28f, 10f), CornerRadius(5f, 5f))
    drawRoundRect(Color.White.copy(alpha = .35f), Offset(x + 8f, y + 8f), Size(60f, 4f), CornerRadius(2f, 2f))
    listOf(x + 18f, x + 60f).forEach { cx ->
        drawCircle(Color(0xFF151A24), 8f, Offset(cx, y + 30f))
        drawCircle(Color(0xFFB8C0CE), 3.5f, Offset(cx, y + 30f))
    }
}
