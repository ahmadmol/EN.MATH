package com.ahmadmol.enmath.features.solver

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class SolverViewModel(private val saved: SavedStateHandle) : ViewModel() {
    private var engine = MathSolverEngine(null)

    /** The student's stage picks the methods (Grade 9: factoring, never the discriminant). */
    fun useStage(stage: com.ahmadmol.enmath.core.model.StudyStage?) {
        if (stage != engineStage) { engine = MathSolverEngine(stage); engineStage = stage }
    }
    private var engineStage: com.ahmadmol.enmath.core.model.StudyStage? = null
    val unsupportedReason get() = engine.lastReason
    val graphInput get() = saved.get<String>("graphInput").orEmpty()
    fun graph(expression: String) { saved["graphInput"] = expression.take(100) }
    val expression = saved.getStateFlow("expression", "")
    val selectedCategory = saved.getStateFlow("category", "all")
    val recent = saved.getStateFlow("recent", arrayListOf<String>())
    val submitted = saved.getStateFlow("submitted", "")
    val solution
        get() = engine.solve(submitted.value)

    private val undoStack = ArrayDeque<String>()

    fun edit(value: String) {
        if (value != expression.value) {
            undoStack.addLast(expression.value)
            if (undoStack.size > 50) undoStack.removeFirst()
        }
        saved["expression"] = value.take(500)
    }

    fun undo() {
        if (undoStack.isNotEmpty()) saved["expression"] = undoStack.removeLast()
    }

    fun key(value: String) =
        edit(
            when (value) {
                "⌫" -> expression.value.dropLast(1)
                "Clear" -> ""
                "sin",
                "cos",
                "tan",
                "log",
                "ln",
                "√" -> expression.value + "$value("
                "a/b" -> expression.value + "/"
                "xʸ" -> expression.value + "^"
                else -> expression.value + value
            }
        )

    fun category(value: String) {
        saved["category"] = value
    }

    fun solve(): Boolean {
        val input = expression.value.trim()
        if (input.isBlank()) return false
        saved["submitted"] = input
        saved["recent"] = ArrayList((listOf(input) + recent.value).distinct().take(5))
        return true
    }

    fun reset() {
        saved["graphInput"] = ""
        undoStack.clear()
        saved["expression"] = ""
        saved["submitted"] = ""
        saved["category"] = "all"
        saved["recent"] = arrayListOf<String>()
    }
}
