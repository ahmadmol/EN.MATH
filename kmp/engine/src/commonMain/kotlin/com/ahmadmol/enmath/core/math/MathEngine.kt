package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.algebra.AlgebraSteps
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.calculator.CalcResult
import com.ahmadmol.enmath.core.math.calculator.Calculator
import com.ahmadmol.enmath.core.math.calculator.CalculatorSettings
import com.ahmadmol.enmath.core.math.calculus.Antiderivative
import com.ahmadmol.enmath.core.math.calculus.DerivativeSteps
import com.ahmadmol.enmath.core.math.calculus.Integral
import com.ahmadmol.enmath.core.math.calculus.Limit
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.calculus.Side
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.equivalence.EquivalenceResult
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.GradeResult
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.graph.FunctionStudy
import com.ahmadmol.enmath.core.math.graph.Study
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseOptions
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.render.MathLayouts
import com.ahmadmol.enmath.core.math.render.MathNode
import com.ahmadmol.enmath.core.math.solve.Method
import com.ahmadmol.enmath.core.math.solve.Solution
import com.ahmadmol.enmath.core.math.solve.ComplexQuadratic
import com.ahmadmol.enmath.core.math.solve.Solver
import com.ahmadmol.enmath.core.math.solve.Trig
import com.ahmadmol.enmath.core.math.solve.TrigSolution
import com.ahmadmol.enmath.core.math.speak.MathSpeech
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.model.StudyStage

/**
 * Entry point of `:core:math` (E03). Pure Kotlin, no Android, no external libraries (AC-E03-05).
 * Feature code calls this facade; the packages behind it stay replaceable. Every stepped result is an [Outcome]
 * that already passed the independent step verifier (R-PRD-03); text that does not parse comes back as
 * [Outcome.Unsupported] carrying the parser's message and position, never as an exception.
 */
object MathEngine {
    private val parser = MathParser(ParseOptions())

    fun parse(text: String): ParseResult = parser.parse(text)

    fun parseNode(text: String): Node = parser.parseOrThrow(text)

    /** Raw expression that keeps the input's domain; throws on a parse error or a non-expression. */
    fun expression(text: String): Expr = ExprBuilder.build(parser.parseOrThrow(text))

    fun simplify(text: String): Expr = Simplifier.simplify(expression(text))

    fun equivalent(a: String, b: String, domain: Map<String, VarRange> = emptyMap()): EquivalenceResult =
        Equivalence.check(expression(a), expression(b), domain)

    fun supportedScope(): SupportedScope = SupportedScope.CURRENT

    // Algebra (Grade 9), step by step.
    fun simplifySteps(text: String): Outcome<Expr> = safely(text) { AlgebraSteps.simplify(text) }

    fun expand(text: String): Outcome<Expr> = safely(text) { AlgebraSteps.expand(text) }

    fun factor(text: String): Outcome<Expr> = safely(text) { AlgebraSteps.factor(text) }

    fun rationalize(text: String): Outcome<Expr> = safely(text) { AlgebraSteps.rationalize(text) }

    fun evaluate(text: String, values: Map<String, String>): Outcome<Expr> = safely(text) { AlgebraSteps.evaluate(text, values) }

    /**
     * Equations, inequalities, systems. With a [stage] the solver uses the methods of that stage's books: for
     * [StudyStage.G9] factoring and the zero-product property (خاصية الجداء الصفري), never the discriminant, and the
     * families not shown in the Grade 9 book (sign tables, rational, absolute value, biquadratic, 3×3 systems,
     * exponentials) are [Outcome.Unsupported] with `solve.unsupported.stage_g9`. Without a stage the solver keeps
     * its stage-free choice (the Baccalaureate one: factoring when obvious, the discriminant otherwise).
     */
    fun solve(text: String, variable: String? = null, method: Method? = null, stage: StudyStage? = null): Outcome<Solution> =
        safely(text) { Solver.solution(text, variable, method, stage = stage) }

    /** A trigonometric equation: the general solution (k ∈ ℤ) and the solutions on [0, 2π[. */
    fun trig(text: String): Outcome<TrigSolution> = safely(text) { Trig.solve(text) }

    /** A second-degree equation with real coefficients in the complex numbers (the letter i is the imaginary unit). */
    fun complexRoots(text: String): Outcome<List<Expr>> = safely(text) { ComplexQuadratic.solve(text) }

    // Calculus (Baccalaureate).
    fun derivative(text: String, variable: String = "x"): Outcome<Expr> = read(text) { DerivativeSteps.of(it, variable) }

    fun limit(text: String, variable: String, point: LimitPoint, side: Side = Side.BOTH): Outcome<LimitValue> =
        read(text) { Limit.of(it, variable, point, side) }

    fun antiderivative(text: String, variable: String = "x"): Outcome<Expr> = read(text) { Antiderivative.of(it, variable) }

    fun integral(text: String, variable: String, from: String, to: String): Outcome<Expr> =
        read(text) { f -> read(from) { a -> read(to) { b -> Integral.definite(f, variable, a, b) } } }

    // Calculator, graph, grading, display.
    fun calculate(text: String, settings: CalculatorSettings = CalculatorSettings()): CalcResult = Calculator.evaluate(text, settings)

    fun study(text: String, variable: String = "x", interval: Pair<String, String>? = null): Outcome<Study> =
        safely(text) { FunctionStudy.study(text, variable, interval) }

    fun grade(spec: AnswerSpec, studentText: String, stage: com.ahmadmol.enmath.core.model.StudyStage? = null): GradeResult =
        Grader.check(spec, studentText, stage)

    fun layout(text: String): MathNode? = (parse(text) as? ParseResult.Ok)?.let { MathLayouts.fromNode(it.node) }

    fun speak(text: String, lang: Lang): String? = MathSpeech.speak(text, lang)

    private fun <T> read(text: String, then: (Expr) -> Outcome<T>): Outcome<T> = when (val r = parser.parse(text)) {
        is ParseResult.Failed -> Outcome.Unsupported(Message(r.error.code.key, r.error.args + ("pos" to (r.error.start + 1).toString())))
        is ParseResult.Ok -> try {
            safely(text) { then(ExprBuilder.build(r.node)) }
        } catch (_: NotAnExpressionException) {
            Outcome.Unsupported(Message("unsupported.out_of_scope", mapOf("what" to text)))
        }
    }

    /**
     * Last line of defence (R-PRD-03, AC-E03-04): a facade function that returns an [Outcome] never throws. An
     * exception that escapes the builders is a bug; it comes back as [Outcome.Unsupported] with the exception in
     * the log, so that the app shows "not supported" instead of crashing.
     */
    private fun <T> safely(text: String, block: () -> Outcome<T>): Outcome<T> = try {
        block()
    } catch (e: NotAnExpressionException) {
        Outcome.Unsupported(Message("unsupported.out_of_scope", mapOf("what" to text)), "not an expression: ${e.message}")
    } catch (e: RuntimeException) {
        Outcome.Unsupported(Message("unsupported.out_of_scope", mapOf("what" to text)), "${e::class.simpleName}: ${e.message}")
    } catch (e: StackOverflowError) {
        Outcome.Unsupported(Message("unsupported.out_of_scope", mapOf("what" to text)), "stack overflow")
    }
}
