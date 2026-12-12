package com.ahmadmol.enmath.features.solver

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.model.Copy
import com.ahmadmol.enmath.core.model.Solution
import com.ahmadmol.enmath.core.model.SolutionStep
import com.ahmadmol.enmath.core.model.StudyStage

/**
 * The solver screen on the E03 engine (`:core:math`): equations, inequalities and systems are solved with the
 * methods of the student's [stage] (Grade 9: factoring and the zero-product property), expressions are simplified,
 * `d/dx(…)` is differentiated. Every step comes from the engine and was verified there. What the engine does not
 * cover (limits, matrices, probability examples) still comes from [DemoSolverEngine], marked as a demo.
 */
class MathSolverEngine(private val stage: StudyStage?) : SolverEngine {
    private val demo = DemoSolverEngine()

    /** Why the last input was not solved, in both languages; null after a success. */
    var lastReason: Copy? = null
        private set

    override fun solve(expression: String): Solution {
        lastReason = null
        val text = expression.trim()
        if (text.isEmpty()) return Solution(expression, null, emptyList(), isDemo = false)
        val curated = demo.solve(text)
        if (curated.answer != null && curated.topicId in DEMO_ONLY) return curated
        val outcome: Pair<Outcome<*>, String> = when {
            text.startsWith("d/dx(") && text.endsWith(")") ->
                MathEngine.derivative(text.removePrefix("d/dx(").dropLast(1)) to "derivatives"
            RELATION.containsMatchIn(text) -> MathEngine.solve(text, stage = stage) to "equations"
            else -> MathEngine.simplifySteps(text) to "equations"
        }
        return when (val result = outcome.first) {
            is Outcome.Solved<*> -> Solution(
                expression = expression,
                answer = answerText(result.value),
                steps = result.steps.mapIndexed(::step),
                isDemo = false,
                topicId = outcome.second,
            )
            is Outcome.Unsupported -> {
                lastReason = copy(result.reason)
                if (curated.answer != null) curated else Solution(expression, null, emptyList(), isDemo = false)
            }
        }
    }

    private fun step(index: Int, s: Step) = SolutionStep(
        title = Copy("Step ${index + 1}", "الخطوة ${index + 1}"),
        expression = s.after.text(),
        explanation = copy(s.explanation),
    )

    private fun answerText(value: Any?): String? = when (value) {
        is com.ahmadmol.enmath.core.math.solve.Solution -> value.answer.text()
        is Expr -> ExprPrinter.unicode(value)
        else -> null
    }

    private fun copy(m: Message) = Copy(m.text(Lang.EN), m.text(Lang.AR))

    private companion object {
        val RELATION = Regex("[=<>≤≥≠]")
        val DEMO_ONLY = setOf("limits", "matrices", "probability", "integrals")
    }
}
