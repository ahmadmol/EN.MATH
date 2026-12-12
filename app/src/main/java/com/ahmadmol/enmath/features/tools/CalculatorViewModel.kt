package com.ahmadmol.enmath.features.tools

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.ahmadmol.enmath.core.math.calculator.AngleUnit
import com.ahmadmol.enmath.core.math.calculator.CalcResult
import com.ahmadmol.enmath.core.math.calculator.CalculatorSettings
import com.ahmadmol.enmath.core.math.calculator.CalculatorState
import com.ahmadmol.enmath.core.math.calculator.DisplayMode
import com.ahmadmol.enmath.core.math.calculator.HistoryEntry
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.model.StudyStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One line of the visible history: what was typed and what came out (already formatted). */
data class CalcLine(val input: String, val output: String, val error: Boolean)

data class CalculatorUi(
    val input: String = "",
    val angle: AngleUnit = AngleUnit.DEG,
    val display: DisplayMode = DisplayMode.EXACT,
    val result: CalcResult? = null,
    /** Newest first. */
    val history: List<HistoryEntry> = emptyList(),
) {
    val value: CalcResult.Value? get() = result as? CalcResult.Value
    val error: CalcResult.Error? get() = result as? CalcResult.Error

    /** The answer as shown: exact (fraction, radical, π) or decimal, with `≈` when the decimal is rounded. */
    val resultText: String? get() = value?.let { (if (it.isApproximate(display)) "≈ " else "") + it.display(display) }

    /** The S⇔D key is offered only when the two forms differ. */
    val canToggle: Boolean get() = value?.toggled(display) != null

    fun errorText(lang: Lang): String? = error?.text(lang)

    /** History lines formatted in the current display mode. */
    fun historyLines(lang: Lang): List<CalcLine> = history.map { e ->
        when (val r = e.result) {
            is CalcResult.Value -> CalcLine(e.input, r.display(display), false)
            is CalcResult.Error -> CalcLine(e.input, r.text(lang), true)
        }
    }
}

/**
 * The scientific calculator screen on `:core:math` ([CalculatorState]): exact results (fractions, roots, π) with a
 * switch to the decimal, the angle unit (degrees for Grade 9, radians for the Baccalaureate unless the student
 * switches), localized errors with their position, and `Ans`. The typed input survives process death; the history
 * (most recent first, at most [HISTORY]) lives with the screen.
 */
class CalculatorViewModel(private val saved: SavedStateHandle) : ViewModel() {
    private var session = CalculatorState()
    private var stage: StudyStage = StudyStage.G9
    private val _ui = MutableStateFlow(
        CalculatorUi(
            input = saved.get<String>(INPUT).orEmpty(),
            angle = saved.get<String>(ANGLE)?.let(AngleUnit::valueOf) ?: AngleUnit.DEG,
            display = saved.get<String>(DISPLAY)?.let(DisplayMode::valueOf) ?: DisplayMode.EXACT,
        )
    )
    val ui: StateFlow<CalculatorUi> = _ui.asStateFlow()

    /** The student's stage picks the default angle unit until the student chooses one. */
    fun useStage(value: StudyStage?) {
        stage = value ?: StudyStage.G9
        if (saved.get<String>(ANGLE) == null) {
            _ui.value = _ui.value.copy(angle = CalculatorSettings.forStage(stage).angleUnit)
        }
    }

    fun edit(value: String) {
        val text = value.take(MAX_INPUT)
        saved[INPUT] = text
        _ui.value = _ui.value.copy(input = text)
    }

    /** A keypad key: insert its text, or ⌫ / AC. */
    fun key(key: String) = when (key) {
        BACKSPACE -> edit(_ui.value.input.dropLast(1))
        CLEAR -> {
            edit("")
            _ui.value = _ui.value.copy(result = null)
        }
        else -> edit(_ui.value.input + (KEY_TEXT[key] ?: key))
    }

    fun evaluate(): CalcResult? {
        val input = _ui.value.input.trim()
        if (input.isEmpty()) return null
        session = session.submit(input, settings())
        val result = session.last?.result
        _ui.value = _ui.value.copy(result = result, history = session.history.asReversed().take(HISTORY))
        return result
    }

    fun toggleDisplay() {
        val next = if (_ui.value.display == DisplayMode.EXACT) DisplayMode.DECIMAL else DisplayMode.EXACT
        saved[DISPLAY] = next.name
        _ui.value = _ui.value.copy(display = next)
    }

    fun toggleAngle() {
        val next = if (_ui.value.angle == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
        saved[ANGLE] = next.name
        _ui.value = _ui.value.copy(angle = next)
    }

    /** Put an earlier input back in the field. */
    fun recall(input: String) = edit(input)

    fun clearHistory() {
        session = session.clearHistory()
        _ui.value = _ui.value.copy(history = emptyList())
    }

    private fun settings() = CalculatorSettings(angleUnit = _ui.value.angle, stage = stage, display = _ui.value.display)

    companion object {
        const val BACKSPACE = "⌫"
        const val CLEAR = "AC"
        const val HISTORY = 20
        private const val MAX_INPUT = 200
        private const val INPUT = "calc.input"
        private const val ANGLE = "calc.angle"
        private const val DISPLAY = "calc.display"

        /** Keys whose label differs from the text they insert. Every key inserts something the calculator reads. */
        val KEY_TEXT = mapOf(
            "sin" to "sin(", "cos" to "cos(", "tan" to "tan(",
            "sin⁻¹" to "asin(", "cos⁻¹" to "acos(", "tan⁻¹" to "atan(",
            "ln" to "ln(", "log" to "log(", "√" to "√(", "∛" to "∛(", "|x|" to "abs(",
            "x²" to "^2", "xʸ" to "^", "eˣ" to "e^(", "nCr" to "C(", "n!" to "!",
        )

        /** The on-screen keypad, rows of keys; only inputs the engine's calculator supports. */
        val KEYS: List<List<String>> = listOf(
            listOf("sin", "cos", "tan", "π", "e"),
            listOf("sin⁻¹", "cos⁻¹", "tan⁻¹", "ln", "log"),
            listOf("√", "∛", "x²", "xʸ", "|x|"),
            listOf("(", ")", "n!", "nCr", ","),
            listOf("7", "8", "9", "÷", BACKSPACE),
            listOf("4", "5", "6", "×", CLEAR),
            listOf("1", "2", "3", "−", "eˣ"),
            listOf("0", ".", "°", "+", "Ans"),
        )
    }
}
