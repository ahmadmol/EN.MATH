package com.ahmadmol.enmath.features.solver

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.calculus.Side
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
 * `d/dx(…)` is differentiated, `lim x→a …` is computed with the book's limit rules and `∫ … dx` (or `∫_a^b … dx`)
 * is integrated. Every step comes from the engine and was verified there. Only the curated matrix and probability
 * examples still come from [DemoSolverEngine], marked as a demo.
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
        val limit = SolverInput.limit(text)
        val integral = if (limit == null) SolverInput.integral(text) else null
        val derivative = if (limit == null && integral == null) SolverInput.derivative(text) else null
        val outcome: Pair<Outcome<*>, String> = when {
            limit != null -> limitOf(limit) to "limits"
            integral != null -> integralOf(integral) to "integrals"
            derivative != null -> MathEngine.derivative(derivative.first, derivative.second) to "derivatives"
            RELATION.containsMatchIn(text) -> MathEngine.solve(text, stage = stage) to "equations"
            else -> MathEngine.simplifySteps(text) to "equations"
        }
        return when (val result = outcome.first) {
            is Outcome.Solved<*> -> Solution(
                expression = expression,
                answer = answerText(result.value, indefinite = integral?.bounds == null && integral != null),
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

    private fun limitOf(l: SolverInput.Limit): Outcome<LimitValue> {
        val point = when (l.point) {
            "+∞", "∞" -> LimitPoint.PlusInfinity
            "-∞" -> LimitPoint.MinusInfinity
            else -> try {
                LimitPoint.At(MathEngine.simplify(l.point))
            } catch (_: Exception) {
                return Outcome.Unsupported(Message("unsupported.out_of_scope", mapOf("what" to l.point)))
            }
        }
        return MathEngine.limit(l.body, l.variable, point, l.side)
    }

    private fun integralOf(i: SolverInput.Integral): Outcome<Expr> =
        i.bounds?.let { (a, b) -> MathEngine.integral(i.body, i.variable, a, b) } ?: MathEngine.antiderivative(i.body, i.variable)

    private fun step(index: Int, s: Step) = SolutionStep(
        title = Copy("Step ${index + 1}", "الخطوة ${index + 1}"),
        expression = s.after.text(),
        explanation = copy(s.explanation),
    )

    private fun answerText(value: Any?, indefinite: Boolean): String? = when (value) {
        is com.ahmadmol.enmath.core.math.solve.Solution -> value.answer.text()
        is Expr -> ExprPrinter.unicode(value) + if (indefinite) " + C" else ""
        is LimitValue -> when (value) {
            is LimitValue.Finite -> ExprPrinter.unicode(value.value)
            LimitValue.PlusInfinity -> "+∞"
            LimitValue.MinusInfinity -> "−∞"
            LimitValue.DoesNotExist -> "∄"
        }
        else -> null
    }

    private fun copy(m: Message) = Copy(m.text(Lang.EN), m.text(Lang.AR))

    private companion object {
        val RELATION = Regex("[=<>≤≥≠]")
        val DEMO_ONLY = setOf("matrices", "probability")
    }
}

/** Reads the calculus forms the solver keypad writes: `lim x→a f`, `∫ f dx`, `∫_a^b f dx`, `d/dx(f)`. */
object SolverInput {
    data class Limit(val variable: String, val point: String, val side: Side, val body: String)
    data class Integral(val body: String, val variable: String, val bounds: Pair<String, String>?)

    private const val POINT = "[+\\-−]?\\s*(?:∞|oo|inf(?:inity)?|[0-9]+(?:[.,][0-9]+)?(?:/[0-9]+)?|π|pi|e)"
    private val LIMIT = Regex(
        "^lim\\s*_?\\{?\\s*([a-z])\\s*(?:→|->)\\s*($POINT)(\\^[+\\-]|[⁺⁻]|[+\\-](?=\\s))?\\s*\\}?\\s*(.+)$",
        RegexOption.IGNORE_CASE,
    )
    private const val BOUND = "\\{[^{}]+\\}|\\([^()]+\\)|[+\\-−]?(?:[0-9]+(?:[.,][0-9]+)?|π|pi|e|∞)"
    private val INTEGRAL = Regex("^∫\\s*(?:_\\s*($BOUND)\\s*\\^\\s*($BOUND))?\\s*(.+?)\\s*d([a-z])$")
    private val DERIVATIVE = Regex("^d/d([a-z])\\s*\\((.+)\\)$")

    fun limit(text: String): Limit? {
        val m = LIMIT.matchEntire(text.trim()) ?: return null
        val raw = m.groupValues[2].replace(" ", "").replace('−', '-')
        val point = when (raw.trimStart('+', '-').lowercase()) {
            "∞", "oo", "inf", "infinity" -> if (raw.startsWith("-")) "-∞" else "+∞"
            else -> raw.replace(',', '.')
        }
        val side = when (m.groupValues[3].trimStart('^')) {
            "+", "⁺" -> Side.RIGHT
            "-", "⁻" -> Side.LEFT
            else -> Side.BOTH
        }
        val body = m.groupValues[4].trim().takeIf { it.isNotEmpty() } ?: return null
        return Limit(m.groupValues[1], point, side, body)
    }

    fun integral(text: String): Integral? {
        val m = INTEGRAL.matchEntire(text.trim()) ?: return null
        fun bound(s: String) = s.trim().removeSurrounding("{", "}")
        val bounds = if (m.groupValues[1].isNotEmpty()) bound(m.groupValues[1]) to bound(m.groupValues[2]) else null
        val body = m.groupValues[3].trim().takeIf { it.isNotEmpty() } ?: return null
        return Integral(body, m.groupValues[4], bounds)
    }

    /** `d/dx(f)` → (f, x). */
    fun derivative(text: String): Pair<String, String>? = DERIVATIVE.matchEntire(text.trim())?.let { it.groupValues[2] to it.groupValues[1] }
}
