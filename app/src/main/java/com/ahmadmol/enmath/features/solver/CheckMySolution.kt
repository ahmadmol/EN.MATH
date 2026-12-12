package com.ahmadmol.enmath.features.solver

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmadmol.enmath.core.design.*
import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.interact.Goal
import com.ahmadmol.enmath.core.math.grade.interact.StepBuilder
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.model.Copy
import com.ahmadmol.enmath.core.model.StudyStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** ✓ valid step, ~ valid but no progress, ✗ does not follow, ? needs a clearer writing, – not checked (after a ✗). */
enum class LineVerdict(val mark: String) { VALID("✓"), NO_PROGRESS("~"), WRONG("✗"), CLARIFY("?"), NOT_CHECKED("–") }

data class LineCheck(val line: String, val verdict: LineVerdict, val message: Copy?)

/** [correct] is true when every line is valid and the last one is the answer; null when the problem was not read. */
data class WorkCheck(val lines: List<LineCheck>, val correct: Boolean?, val verdict: GradeVerdict?, val overall: Copy, val answer: String?)

/**
 * «تحقق من حلّي»: the student's own working, line by line, checked by the engine's [StepBuilder]. The answer the last
 * line must reach comes from the engine's solver, with the methods of the student's [StudyStage] when it can.
 */
object WorkChecker {
    private val RELATION = Regex("[=<>≤≥≠]")

    fun check(problem: String, lines: List<String>, stage: StudyStage?): WorkCheck {
        val written = lines.map(String::trim).filter(String::isNotEmpty)
        val start = problem.trim()
        if (start.isEmpty()) return failed(written, Copy("Write the problem first.", "اكتب المسألة أولًا."))
        if (written.isEmpty()) return failed(written, copy(Message("grade.steps.empty")))
        val solving = RELATION.containsMatchIn(start)
        val (target, answer) = (if (solving) solveTarget(start, stage) else simplifyTarget(start))
            ?: return failed(written, Copy(
                "The engine cannot solve this problem, so it cannot check your working.",
                "لا يستطيع المحرك حل هذه المسألة، لذلك لا يمكنه التحقق من حلّك."
            ))
        val result = try {
            StepBuilder(start, target, if (solving) Goal.SOLVE else Goal.SIMPLIFY).check(written)
        } catch (_: Exception) {
            return failed(written, Copy("The problem could not be read.", "تعذّرت قراءة المسألة."))
        }
        val byIndex = result.items.associateBy { it.index }
        val checked = written.mapIndexed { i, text ->
            val item = byIndex[i] ?: return@mapIndexed LineCheck(text, LineVerdict.NOT_CHECKED, null)
            val verdict = when (item.verdict) {
                GradeVerdict.CORRECT, GradeVerdict.CORRECT_BUT_FORM -> LineVerdict.VALID
                GradeVerdict.PARTIAL -> LineVerdict.NO_PROGRESS
                GradeVerdict.CLARIFY -> LineVerdict.CLARIFY
                else -> LineVerdict.WRONG
            }
            LineCheck(text, verdict, copy(item.feedback))
        }
        val correct = result.verdict == GradeVerdict.CORRECT || result.verdict == GradeVerdict.CORRECT_BUT_FORM
        return WorkCheck(checked, correct, result.verdict, copy(result.feedback), answer)
    }

    private fun solveTarget(problem: String, stage: StudyStage?): Pair<AnswerSpec, String>? {
        val solved = (MathEngine.solve(problem, stage = stage) as? Outcome.Solved)
            ?: (MathEngine.solve(problem) as? Outcome.Solved)
            ?: return null
        val answer = solved.value.answer as? Statement.Solutions ?: return null
        return AnswerSpec.SolutionSet(answer.set.text(), answer.variable, problem = problem) to answer.text()
    }

    private fun simplifyTarget(problem: String): Pair<AnswerSpec, String>? {
        val e: Expr = (MathEngine.simplifySteps(problem) as? Outcome.Solved)?.value ?: return null
        val text = ExprPrinter.unicode(e)
        return AnswerSpec.Expression(text, problem = problem) to text
    }

    private fun failed(lines: List<String>, why: Copy) =
        WorkCheck(lines.map { LineCheck(it, LineVerdict.NOT_CHECKED, null) }, null, null, why, null)

    private fun copy(m: Message) = Copy(m.text(Lang.EN), m.text(Lang.AR))
}

class CheckWorkViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val problem: StateFlow<String> = saved.getStateFlow("check.problem", "")
    val lines: StateFlow<List<String>> = saved.getStateFlow("check.lines", arrayListOf("", ""))
    private val _result = MutableStateFlow<WorkCheck?>(null)
    val result: StateFlow<WorkCheck?> = _result.asStateFlow()

    fun problem(value: String) {
        saved["check.problem"] = value.take(200)
        _result.value = null
    }

    fun line(index: Int, value: String) {
        val l = ArrayList(lines.value)
        if (index !in l.indices) return
        l[index] = value.take(200)
        saved["check.lines"] = l
        _result.value = null
    }

    fun addLine() {
        if (lines.value.size >= MAX_LINES) return
        saved["check.lines"] = ArrayList(lines.value + "")
    }

    fun removeLine(index: Int) {
        if (lines.value.size <= 1 || index !in lines.value.indices) return
        saved["check.lines"] = ArrayList(lines.value.filterIndexed { i, _ -> i != index })
        _result.value = null
    }

    fun check(stage: StudyStage?): WorkCheck = WorkChecker.check(problem.value, lines.value, stage).also { _result.value = it }

    fun clear() {
        saved["check.problem"] = ""
        saved["check.lines"] = arrayListOf("", "")
        _result.value = null
    }

    companion object {
        const val MAX_LINES = 12
    }
}

@Composable
fun CheckMySolutionScreen(vm: CheckWorkViewModel, stage: StudyStage?) {
    val problem by vm.problem.collectAsStateWithLifecycle()
    val lines by vm.lines.collectAsStateWithLifecycle()
    val result by vm.result.collectAsStateWithLifecycle()
    ScreenPage(Modifier.testTag("screen-check-solution")) {
        EducationalInfoBanner(
            tr(
                "Write the equation, then your solution one line at a time. The engine checks that each line follows from the one before.",
                "اكتب المعادلة، ثم حلّك سطرًا سطرًا. يتحقق المحرك من أن كل سطر ينتج عن السطر الذي قبله."
            )
        )
        AppCard {
            Text(tr("Problem", "المسألة"), style = MaterialTheme.typography.titleSmall)
            MathField(problem, vm::problem, tr("e.g. 2x + 3 = 7", "مثال: 2x + 3 = 7"), "check-problem")
        }
        AppCard {
            Text(tr("My working", "خطوات حلّي"), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Space.sm))
            lines.forEachIndexed { i, text ->
                val check = result?.lines?.let { checked ->
                    val written = lines.withIndex().filter { it.value.isNotBlank() }.map { it.index }
                    written.indexOf(i).takeIf { it >= 0 }?.let(checked::getOrNull)
                }
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                    Text(
                        check?.verdict?.mark ?: "${i + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = when (check?.verdict) {
                            LineVerdict.VALID -> MaterialTheme.colorScheme.primary
                            LineVerdict.WRONG -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.widthIn(min = 24.dp).testTag("check-mark-$i")
                    )
                    Box(Modifier.weight(1f)) { MathField(text, { vm.line(i, it) }, tr("Line ${i + 1}", "السطر ${i + 1}"), "check-line-$i") }
                    if (lines.size > 1) TextButton({ vm.removeLine(i) }) { Text(tr("Remove", "حذف")) }
                }
                check?.message?.let {
                    if (check.verdict != LineVerdict.VALID) Text(it.text(), style = MaterialTheme.typography.bodySmall,
                        color = if (check.verdict == LineVerdict.WRONG) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(Space.sm))
            }
            if (lines.size < CheckWorkViewModel.MAX_LINES) {
                TextButton(vm::addLine, Modifier.testTag("check-add-line")) { Text(tr("Add a line", "أضف سطرًا")) }
            }
        }
        PrimaryButton(tr("Check my solution", "تحقق من حلّي"), { vm.check(stage) }, Modifier.fillMaxWidth().testTag("check-run"),
            enabled = problem.isNotBlank() && lines.any { it.isNotBlank() })
        result?.let { r ->
            AppCard(Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("check-verdict")) {
                Text(
                    when (r.correct) {
                        true -> tr("✓ Correct solution", "✓ حلّ صحيح")
                        false -> if (r.verdict == GradeVerdict.PARTIAL) tr("Correct so far, not finished", "صحيح حتى الآن، لكنه غير مكتمل")
                        else tr("✗ There is a mistake", "✗ يوجد خطأ")
                        null -> tr("Not checked", "لم يُتحقَّق")
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(r.overall.text(), style = MaterialTheme.typography.bodyMedium)
            }
        }
        SecondaryButton(tr("Start over", "ابدأ من جديد"), vm::clear)
    }
}

@Composable
private fun MathField(value: String, onChange: (String) -> Unit, hint: String, tag: String) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(hint) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            modifier = Modifier.fillMaxWidth().testTag(tag),
        )
    }
}
