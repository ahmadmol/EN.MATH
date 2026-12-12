package com.ahmadmol.enmath.features.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.core.design.AppCard
import com.ahmadmol.enmath.core.design.LocalLanguage
import com.ahmadmol.enmath.core.design.MathText
import com.ahmadmol.enmath.core.design.Space
import com.ahmadmol.enmath.core.design.tr
import com.ahmadmol.enmath.core.math.graph.DerivativeMark
import com.ahmadmol.enmath.core.math.graph.Study
import com.ahmadmol.enmath.core.math.graph.TableColumn
import com.ahmadmol.enmath.core.math.graph.Variation
import com.ahmadmol.enmath.core.math.graph.XValue
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.model.Language
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The variation table (جدول التغيرات) as three text rows: x, the sign of f′, and f with its arrows. */
fun variationRows(study: Study): List<Pair<String, String>> {
    val t = study.table
    val v = study.variable
    fun fCell(c: TableColumn): String = c.value?.text() ?: listOfNotNull(c.leftLimit?.text(), c.rightLimit?.text()).joinToString(" ‖ ").ifEmpty { "‖" }
    val xs = t.columns.joinToString("   ") { it.x.text() }
    val signs = buildList {
        t.columns.forEachIndexed { i, c ->
            add(
                when {
                    c.value == null && c.x is XValue.At -> "‖"
                    c.derivative == DerivativeMark.ZERO -> "0"
                    c.derivative == DerivativeMark.UNDEFINED -> "‖"
                    else -> "·"
                }
            )
            t.intervals.getOrNull(i)?.let { add(if (it.variation == Variation.OUTSIDE_DOMAIN) "‖" else when { it.derivativeSign > 0 -> "+"; it.derivativeSign < 0 -> "−"; else -> "0" }) }
        }
    }.joinToString("  ")
    val values = buildList {
        t.columns.forEachIndexed { i, c ->
            add(fCell(c))
            t.intervals.getOrNull(i)?.let {
                add(
                    when (it.variation) {
                        Variation.INCREASING -> "↗"
                        Variation.DECREASING -> "↘"
                        Variation.CONSTANT -> "→"
                        Variation.OUTSIDE_DOMAIN -> "‖"
                    }
                )
            }
        }
    }.joinToString("  ")
    return listOf(v to xs, "f′($v)" to signs, "f($v)" to values)
}

/** «دراسة الدالة»: the engine's study of [expression], written out as the book does. */
@Composable
fun FunctionStudyPanel(expression: String, engine: MathGraphEngine) {
    val lang = if (LocalLanguage.current == Language.Arabic) Lang.AR else Lang.EN
    val outcome by produceState<Outcome<Study>?>(null, expression) {
        value = withContext(Dispatchers.Default) { engine.study(expression) }
    }
    AppCard(Modifier.testTag("graph-study")) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
            Text(tr("Function study", "دراسة الدالة"), style = MaterialTheme.typography.titleMedium)
            MathText("f(x) = " + graphText(expression), MaterialTheme.typography.titleMedium)
            when (val o = outcome) {
                null -> Text(tr("Studying…", "جارٍ دراسة الدالة…"), style = MaterialTheme.typography.bodyMedium)
                is Outcome.Unsupported -> Text(o.reason.text(lang), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("graph-study-unsupported"))
                is Outcome.Solved -> {
                    val s = o.value
                    if (s.approximate) Text(tr("Some values are approximate.", "بعض القيم تقريبية."), style = MaterialTheme.typography.bodySmall)
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(Space.sm), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(tr("Variation table", "جدول التغيرات"), style = MaterialTheme.typography.labelLarge)
                            variationRows(s).forEach { (head, row) -> MathText("$head :  $row", MaterialTheme.typography.bodyLarge) }
                        }
                    }
                    s.explanation().forEach { Text("• " + it.text(lang), style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}

private fun graphText(expression: String) = com.ahmadmol.enmath.core.data.MathInput.graphExpression(expression)
