package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.ast.AbsNode
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.CallNode
import com.ahmadmol.enmath.core.math.ast.DegreeNode
import com.ahmadmol.enmath.core.math.ast.FactorialNode
import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.FunctionRefNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.render.isDenominator
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier

/**
 * Step-by-step Grade 9 algebra (E03 step 9 of the algebra area): arithmetic with the order of operations,
 * fractions, powers, radicals, expansion with the remarkable identities, factoring, rational expressions with
 * their excluded values, rationalising denominators and evaluation by substitution.
 *
 * Every result is an [Outcome] passed through [StepVerifier.guard]: each step is an `Expression → Expression`
 * rewrite checked for equivalence, the substitution step is checked by structure, and the excluded values are a
 * verified conclusion of «denominator = 0». Input outside this scope returns [Outcome.Unsupported] with an
 * `algebra.unsupported.*` message. Steps are shown with [com.ahmadmol.enmath.core.math.render.LinearText] or the
 * [com.ahmadmol.enmath.core.math.render.MathLayouts] tree, which keep each step's own form (`2 × 3 + 4`).
 */
object AlgebraSteps {
    /** [Transform.Recompute] operation of the substitution step. */
    const val SUBSTITUTE = "algebra.substitute"

    init {
        StepVerifier.registerChecker(SUBSTITUTE) { s -> substitutionCheck(s) }
    }

    // ------------------------------------------------------------------ text entry points

    /** Computes or simplifies: numbers, fractions, powers, radicals, polynomials, rational expressions. */
    fun simplify(text: String): Outcome<Expr> = read(text) { simplify(it) }

    /** Expands products and powers of sums and collects like terms. */
    fun expand(text: String): Outcome<Expr> = read(text) { expand(it) }

    /** Factors a polynomial completely by the Grade 9 methods. */
    fun factor(text: String): Outcome<Expr> = read(text) { factor(it) }

    /** Makes a numeric denominator free of radicals (إنطاق المقام), then simplifies. */
    fun rationalize(text: String): Outcome<Expr> = read(text) { rationalize(it) }

    /** Substitutes the given values (`"x" to "-2"`) and computes. */
    fun evaluate(text: String, values: Map<String, String>): Outcome<Expr> = read(text) { e ->
        val parsed = values.mapValues { (_, v) ->
            when (val r = parser.parse(v)) {
                is ParseResult.Failed -> return@read unsupported("algebra.unsupported.parse")
                is ParseResult.Ok -> {
                    if (hasDecimal(r.node)) return@read unsupported("algebra.unsupported.decimal")
                    try {
                        ExprBuilder.build(r.node)
                    } catch (_: NotAnExpressionException) {
                        return@read unsupported("algebra.unsupported.not_expression")
                    }
                }
            }
        }
        evaluate(e, parsed)
    }

    /** The excluded values stated by a rational-expression outcome (empty when there are none). */
    fun excludedValues(outcome: Outcome<Expr>): List<Expr> {
        val solved = outcome as? Outcome.Solved ?: return emptyList()
        val step = solved.steps.firstOrNull { it.ruleId == "algebra.rational.excluded" } ?: return emptyList()
        return when (val set = (step.after as Statement.Solutions).set) {
            is RealSet.Finite -> set.values
            else -> emptyList()
        }
    }

    // ------------------------------------------------------------------ expression entry points

    fun simplify(e: Expr): Outcome<Expr> = stepped("algebra.simplify", e) { log ->
        val start = log.current
        val vars = start.variables()
        when {
            vars.isEmpty() || !hasVariableDenominator(start) -> engine(log, Engine())
            vars.size > 1 -> {
                if (hasPolynomialDenominator(start)) throw OutOfScopeException("algebra.unsupported.several_variables")
                engine(log, Engine())
            }
            hasPolynomialDenominator(start) || containsSum(start) -> RationalSteps.simplify(start, vars.first(), log)
            else -> {
                RationalSteps.excludedValues(start, vars.first(), log)
                engine(log, Engine())
            }
        }
    }

    fun expand(e: Expr): Outcome<Expr> = stepped("algebra.expand", e) { log ->
        if (hasVariableDenominator(log.current)) throw OutOfScopeException("algebra.unsupported.not_polynomial")
        engine(log, Engine(expandFractions = true))
    }

    fun factor(e: Expr): Outcome<Expr> = stepped("algebra.factor", e) { log ->
        val start = log.current
        if (start.variables().isEmpty()) throw OutOfScopeException("algebra.unsupported.no_variables")
        if (hasVariableDenominator(start) || !isPolynomial(start)) throw OutOfScopeException("algebra.unsupported.not_polynomial")
        val result = Factoring.factor(start, log) { it }
        if (result == null && start is Expr.Add) throw OutOfScopeException("algebra.factor.irreducible")
    }

    fun rationalize(e: Expr): Outcome<Expr> = stepped("algebra.rationalize", e) { log ->
        if (!radicalDenominator(log.current)) throw OutOfScopeException("algebra.unsupported.no_radical_denominator")
        engine(log, Engine())
        if (radicalDenominator(log.current)) throw OutOfScopeException("algebra.unsupported.rationalize")
    }

    fun evaluate(e: Expr, values: Map<String, Expr>): Outcome<Expr> = stepped("algebra.evaluate", e) { log ->
        val missing = log.current.variables() - values.keys
        if (missing.isNotEmpty()) throw OutOfScopeException("algebra.unsupported.missing_value")
        if (values.values.any { it.variables().isNotEmpty() }) throw OutOfScopeException("algebra.unsupported.not_numeric_value")
        val before = log.current
        val used = values.filterKeys { it in before.variables() }.mapValues { Paths.flatten(it.value) }
        val after = before.substitute(used)
        val shown = used.entries.sortedBy { it.key }.joinToString(", ") { (k, v) -> "$k = " + text(v) }
        log.transform(
            after,
            Step(
                SUBSTITUTE,
                Statement.Expression(before),
                Statement.Expression(after),
                Message(
                    "algebra.evaluate.substitute",
                    mapOf(
                        "values" to shown
                    )
                ),
                Transform.Recompute(SUBSTITUTE)
            )
        )
        engine(log, Engine())
    }

    // ------------------------------------------------------------------ plumbing

    private val parser = MathParser()

    private fun unsupported(key: String, log: String = ""): Outcome<Expr> = Outcome.Unsupported(Message(key), log)

    private fun hasDecimal(n: Node): Boolean = if (n is NumberNode) n.isDecimal else childNodes(n).any(::hasDecimal)

    private fun childNodes(n: Node): List<Node> = when (n) {
        is NegNode -> listOf(n.operand)
        is PlusNode -> listOf(n.operand)
        is BinaryNode -> listOf(n.left, n.right)
        is CallNode -> n.args + listOfNotNull(n.power)
        is FunctionRefNode -> listOf(n.arg)
        is RootNode -> listOf(n.radicand)
        is AbsNode -> listOf(n.inner)
        is GroupNode -> listOf(n.inner)
        is FactorialNode -> listOf(n.operand)
        is DegreeNode -> listOf(n.operand)
        is RelationNode -> n.operands
        is IntervalNode -> listOf(n.low, n.high)
        is SetNode -> n.elements
        is SetOpNode -> listOf(n.left, n.right)
        is TupleNode -> n.items
        is SystemNode -> n.items
        else -> emptyList()
    }

    private inline fun read(text: String, body: (Expr) -> Outcome<Expr>): Outcome<Expr> {
        val node = when (val r = parser.parse(text)) {
            is ParseResult.Failed -> return unsupported("algebra.unsupported.parse", r.error.code.name)
            is ParseResult.Ok -> r.node
        }
        if (hasDecimal(node)) return unsupported("algebra.unsupported.decimal")
        val e = try {
            ExprBuilder.build(node)
        } catch (_: NotAnExpressionException) {
            return unsupported("algebra.unsupported.not_expression")
        }
        return body(e)
    }

    private inline fun stepped(method: String, input: Expr, body: (StepLog) -> Unit): Outcome<Expr> = try {
        if (hasFunction(input)) throw OutOfScopeException("algebra.unsupported.functions")
        val log = StepLog(Paths.flatten(input))
        body(log)
        val value = log.shown
        val outcome = StepVerifier.guard(Outcome.Solved(value, log.steps.toList(), method))
        if (outcome is Outcome.Solved && !Equivalence.check(log.reference, value).isEquivalent) {
            Outcome.Unsupported(Message("unsupported.verification_failed"), "result is not equivalent to the input")
        } else {
            outcome
        }
    } catch (e: UndefinedException) {
        unsupported("algebra.unsupported.undefined", e.message ?: "")
    } catch (e: TooLongException) {
        unsupported("algebra.unsupported.too_long")
    } catch (e: OutOfScopeException) {
        unsupported(e.key)
    } catch (e: ArithmeticException) {
        unsupported("algebra.unsupported.undefined", e.message ?: "")
    }

    private fun engine(log: StepLog, engine: Engine) {
        engine.run(log.current).forEach { log.rewrite(it.after, it.ruleId, it.message) }
    }

    private fun hasFunction(e: Expr): Boolean = when (e) {
        is Expr.Fn -> e.fn != Func.ABS || e.args.any(::hasFunction)
        is Expr.Add -> e.terms.any(::hasFunction)
        is Expr.Mul -> e.factors.any(::hasFunction)
        is Expr.Pow -> hasFunction(e.base) || hasFunction(e.exp) || e.base == Expr.E && e.exp.variables().isNotEmpty()
        else -> false
    }

    private fun isPolynomial(e: Expr): Boolean = when (e) {
        is Expr.Num, is Expr.Var, is Expr.Const -> true
        is Expr.Add -> e.terms.all(::isPolynomial)
        is Expr.Mul -> e.factors.all(::isPolynomial)
        is Expr.Pow -> {
            val k = (e.exp as? Expr.Num)?.value
            k != null && (e.base.variables().isEmpty() || k.isInteger && k.signum > 0) && isPolynomial(e.base)
        }
        is Expr.Fn -> false
    }

    private fun radicalDenominator(e: Expr): Boolean = when (e) {
        is Expr.Mul -> e.factors.any { isDenominator(it) && (it as Expr.Pow).base.variables().isEmpty() && hasRoot(it.base) } ||
            e.factors.any(::radicalDenominator)
        is Expr.Add -> e.terms.any(::radicalDenominator)
        is Expr.Pow -> {
            val k = (e.exp as? Expr.Num)?.value
            k != null && k.signum < 0 && hasRoot(e.base) || radicalDenominator(e.base)
        }
        else -> false
    }

    private fun hasRoot(e: Expr): Boolean = when (e) {
        is Expr.Pow -> (e.exp as? Expr.Num)?.value?.let { !it.isInteger } == true || hasRoot(e.base)
        is Expr.Add -> e.terms.any(::hasRoot)
        is Expr.Mul -> e.factors.any(::hasRoot)
        else -> false
    }

    /** The after-statement is the before-statement with each variable replaced by one constant everywhere. */
    private fun substitutionCheck(s: Step): String? {
        val b = (s.before as? Statement.Expression)?.expr ?: return "substitution needs expressions"
        val a = (s.after as? Statement.Expression)?.expr ?: return "substitution needs expressions"
        if (a.variables().isNotEmpty()) return "a variable is left"
        val map = HashMap<String, Expr>()
        fun match(x: Expr, y: Expr): Boolean = when (x) {
            is Expr.Var -> map[x.name]?.let { it == y } ?: run {
                map[x.name] = y
                true
            }
            is Expr.Num, is Expr.Const -> x == y
            is Expr.Add -> y is Expr.Add && y.terms.size == x.terms.size && x.terms.indices.all { match(x.terms[it], y.terms[it]) }
            is Expr.Mul ->
                y is Expr.Mul &&
                    y.factors.size == x.factors.size &&
                    x.factors.indices.all { match(x.factors[it], y.factors[it]) }
            is Expr.Pow -> y is Expr.Pow && match(x.base, y.base) && match(x.exp, y.exp)
            is Expr.Fn -> y is Expr.Fn && y.fn == x.fn && y.args.size == x.args.size && x.args.indices.all { match(x.args[it], y.args[it]) }
        }
        return if (match(b, a)) null else "not a substitution of the variables"
    }
}

/**
 * Collects the steps of one solution. A rewrite whose text is the same as the step before (a silent change of
 * structure) is not shown; the next shown step starts from the last shown form, so the list stays connected.
 */
internal class StepLog(start: Expr) {
    var shown: Expr = start
        private set
    var current: Expr = start
        private set

    /** The expression the result must be equal to: the start, or the result of the last non-rewrite step. */
    var reference: Expr = start
        private set
    val steps = ArrayList<Step>()

    fun rewrite(after: Expr, ruleId: String, message: Message) {
        current = after
        if (text(after) == text(shown)) return
        steps += Step(ruleId, Statement.Expression(shown), Statement.Expression(after), message, Transform.Rewrite)
        shown = after
    }

    /** A step with its own transform that changes the expression (substitution). */
    fun transform(after: Expr, step: Step) {
        steps += step
        shown = after
        current = after
        reference = after
    }

    /** A step about the expression that does not change it (excluded values). */
    fun side(step: Step) {
        steps += step
    }
}
