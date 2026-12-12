package com.ahmadmol.enmath.features.tools

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.math.calculator.AngleUnit
import com.ahmadmol.enmath.core.math.calculator.DisplayMode
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage

/** «الحاسبة»: the scientific calculator of `:core:math`, exact by default. */
@Composable
fun CalculatorScreen(vm: CalculatorViewModel, stage: StudyStage?) {
    LaunchedEffect(stage) { vm.useStage(stage) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val lang = if (LocalLanguage.current == Language.Arabic) Lang.AR else Lang.EN
    ScreenPage(Modifier.testTag("screen-calculator")) {
        AppCard {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = ui.input,
                    onValueChange = vm::edit,
                    placeholder = { Text(tr("e.g. 1/3 + 1/6", "مثال: 1/3 + 1/6")) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.fillMaxWidth().testTag("calc-input"),
                )
            }
            Spacer(Modifier.height(Space.sm))
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { liveRegion = LiveRegionMode.Polite }.testTag("calc-result")) {
                val text = ui.resultText
                val error = ui.errorText(lang)
                when {
                    text != null -> MathText("= $text", MaterialTheme.typography.headlineSmall)
                    error != null -> Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
                    else -> Text(tr("The result appears here.", "تظهر النتيجة هنا."), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            ui.value?.warnings?.forEach { Text(it.text(lang), style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.sm), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = ui.angle == AngleUnit.DEG,
                    onClick = vm::toggleAngle,
                    label = { Text(if (ui.angle == AngleUnit.DEG) tr("Degrees", "درجات") else tr("Radians", "راديان")) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("calc-angle"),
                )
                FilterChip(
                    selected = ui.display == DisplayMode.DECIMAL,
                    onClick = vm::toggleDisplay,
                    enabled = ui.canToggle || ui.display == DisplayMode.DECIMAL,
                    label = { Text(if (ui.display == DisplayMode.EXACT) tr("Exact ⇄ decimal", "دقيق ⇄ عشري") else tr("Decimal ⇄ exact", "عشري ⇄ دقيق")) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("calc-toggle"),
                )
            }
        }
        CalculatorKeypad(vm::key)
        PrimaryButton("=", { vm.evaluate() }, Modifier.fillMaxWidth().testTag("calc-equals"), enabled = ui.input.isNotBlank())
        val lines = ui.historyLines(lang)
        if (lines.isNotEmpty()) {
            SectionTitle(tr("History", "السجل"), tr("Clear", "مسح"), vm::clearHistory)
            lines.forEachIndexed { i, line ->
                AppCard(Modifier.testTag("calc-history-$i"), onClick = { vm.recall(line.input) }) {
                    MathText(line.input, MaterialTheme.typography.bodyLarge)
                    if (line.error) Text(line.output, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    else MathText("= " + line.output, MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun CalculatorKeypad(onKey: (String) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CalculatorViewModel.KEYS.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { key ->
                        val spoken = when (key) {
                            CalculatorViewModel.BACKSPACE -> tr("Delete", "حذف")
                            CalculatorViewModel.CLEAR -> tr("Clear all", "مسح الكل")
                            else -> key
                        }
                        Surface(
                            onClick = { onKey(key) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (key.first().isDigit() || key == ".") MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("calc-key-$key")
                                .semantics { contentDescription = spoken },
                        ) {
                            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    key,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (key.length > 3) 13.sp else 17.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
