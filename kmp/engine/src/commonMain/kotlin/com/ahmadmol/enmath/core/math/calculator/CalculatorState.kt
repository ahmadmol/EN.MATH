package com.ahmadmol.enmath.core.math.calculator

/** One line of the calculator history. */
data class HistoryEntry(val input: String, val settings: CalculatorSettings, val result: CalcResult)

/**
 * Immutable calculator session for the screen's state holder: last answer (`Ans`), memory (`M`, with M+, M−, MR,
 * MC) and history (newest last, at most [HISTORY_LIMIT] entries). Every operation returns a new state.
 */
data class CalculatorState(
    val ans: CalcResult.Value? = null,
    val memory: CalcResult.Value? = null,
    val history: List<HistoryEntry> = emptyList()
) {
    val memoryInUse: Boolean get() = memory != null && memory.decimal.signum() != 0

    val last: HistoryEntry? get() = history.lastOrNull()

    private fun memoryView() = CalculatorMemory(ans, memory)

    /** Evaluates [input] with `Ans` and `M` available; a value becomes the new `Ans`. Errors are kept in the history. */
    fun submit(input: String, settings: CalculatorSettings): CalculatorState {
        val result = Calculator.evaluate(input, settings, memoryView())
        return copy(ans = (result as? CalcResult.Value) ?: ans, history = append(HistoryEntry(input, settings, result)))
    }

    /** M+: evaluates [input] (blank = `Ans`) and adds it to the memory. */
    fun memoryPlus(input: String, settings: CalculatorSettings): CalculatorState = memoryUpdate(input, settings, subtract = false)

    /** M−: evaluates [input] (blank = `Ans`) and subtracts it from the memory. */
    fun memoryMinus(input: String, settings: CalculatorSettings): CalculatorState = memoryUpdate(input, settings, subtract = true)

    /** MR: the memory as a value (0 when empty). */
    fun memoryRecall(settings: CalculatorSettings): CalcResult = Calculator.evaluate("M", settings, memoryView())

    /** MC. */
    fun memoryClear(): CalculatorState = copy(memory = null)

    fun clearHistory(): CalculatorState = copy(history = emptyList())

    private fun memoryUpdate(input: String, settings: CalculatorSettings, subtract: Boolean): CalculatorState {
        val text = input.ifBlank { "Ans" }
        val result = Calculator.evaluate(text, settings, memoryView())
        if (result !is CalcResult.Value) return copy(history = append(HistoryEntry(text, settings, result)))
        val updated = Calculator.combine(memory, result, subtract, settings)
        val entry = HistoryEntry(text, settings, result)
        return when (updated) {
            is CalcResult.Value -> copy(ans = result, memory = updated, history = append(entry))
            is CalcResult.Error -> copy(ans = result, history = append(entry.copy(result = updated)))
        }
    }

    private fun append(e: HistoryEntry): List<HistoryEntry> = (history + e).takeLast(HISTORY_LIMIT)

    companion object {
        const val HISTORY_LIMIT = 100
    }
}
