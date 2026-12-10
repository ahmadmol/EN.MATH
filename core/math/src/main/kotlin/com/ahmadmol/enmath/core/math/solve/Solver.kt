package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Statements
import com.ahmadmol.enmath.core.model.StudyStage

/** The template families of the solver (E03 script step 5). */
enum class Family(val id: String) {
    LINEAR_EQUATION("linear"),
    LINEAR_INEQUALITY("linear_inequality"),
    QUADRATIC("quadratic"),
    POLYNOMIAL("polynomial"),
    BIQUADRATIC("biquadratic"),
    RATIONAL_EQUATION("rational"),
    SIGN_TABLE_INEQUALITY("sign_table"),
    SYSTEM("system"),
    EXP_LOG("exp_log"),
    ABSOLUTE_VALUE("abs")
}

/**
 * Template solvers for equations, inequalities and systems (ARCHITECTURE_PLAN §6.1 `solve`). Every result is
 * passed through [com.ahmadmol.enmath.core.math.verify.StepVerifier.guard] (plus the solver checks): a step or an
 * answer that cannot be verified is never returned; out-of-scope input returns [Outcome.Unsupported] with a
 * `solve.unsupported.*` reason.
 */
object Solver {
    /** Solves [text] (an equation, an inequality or a system) and returns the answer as a statement. */
    fun solve(text: String, variable: String? = null, method: Method? = null): Outcome<Statement> =
        when (val o = solution(text, variable, method)) {
            is Outcome.Solved -> Outcome.Solved(o.value.answer, o.steps, o.method)
            is Outcome.Unsupported -> o
        }

    /**
     * Like [solve], with the sign table and the domain when there is one. [stage] selects the methods of that
     * stage's books (see [G9_FAMILIES]); null keeps the stage-free choice.
     */
    fun solution(
        text: String,
        variable: String? = null,
        method: Method? = null,
        family: Family? = null,
        stage: StudyStage? = null
    ): Outcome<Solution> {
        val node = when (val r = MathEngine.parse(text)) {
            is ParseResult.Ok -> r.node
            is ParseResult.Failed -> return Outcome.Unsupported(
                Message(
                    r.error.code.key,
                    r.error.args + ("pos" to (r.error.start + 1).toString())
                )
            )
        }
        val statement = try {
            Statements.relation(node)
        } catch (_: NotAnExpressionException) {
            null
        } ?: return Outcome.Unsupported(Message("solve.unsupported.not_a_problem"))
        return solve(statement, variable, method, family, stage)
    }

    /** Solves a parsed statement: a relation, or a system ([Statement.AllOf]). */
    fun solve(
        statement: Statement,
        variable: String? = null,
        method: Method? = null,
        family: Family? = null,
        stage: StudyStage? = null
    ): Outcome<Solution> {
        SolveChecks.ensure()
        return try {
            val w = Work(stage)
            val (answer, fam) = run(statement, variable, method, family, w)
            val methodId = fam.id + (method?.let { "." + it.id } ?: "")
            // The answer on the original problem is verified too (hidden: the last row already shows S).
            w.check(flatten(statement), answer.answer)
            when (val g = SolveChecks.guard(Outcome.Solved(answer, w.steps + w.hidden, methodId))) {
                is Outcome.Solved -> Outcome.Solved(answer, w.steps, methodId)
                is Outcome.Unsupported -> g
            }
        } catch (e: SolveException) {
            Outcome.Unsupported(Message(e.key, e.args), e.log)
        } catch (e: ArithmeticException) {
            Outcome.Unsupported(Message("solve.unsupported.form"), "arithmetic: ${e.message}")
        } catch (e: IllegalArgumentException) {
            Outcome.Unsupported(Message("solve.unsupported.form"), "argument: ${e.message}")
        }
    }

    /** Which template family the problem belongs to, or null when no template applies. */
    fun family(text: String, variable: String? = null): Family? = try {
        val st = Statements.relation(MathEngine.parseNode(text))
        st?.let { classify(it, variable) }
    } catch (_: RuntimeException) {
        null
    }

    // Typed entry points: they refuse problems of another family.
    fun linearEquation(text: String, variable: String? = null) = solution(text, variable, null, Family.LINEAR_EQUATION)
    fun linearInequality(text: String, variable: String? = null) = solution(text, variable, null, Family.LINEAR_INEQUALITY)
    fun quadratic(text: String, method: Method? = null, variable: String? = null) = solution(text, variable, method, Family.QUADRATIC)
    fun system(text: String, method: Method? = null) = solution(text, null, method, Family.SYSTEM)
    fun inequality(text: String, variable: String? = null) = solution(text, variable, null, Family.SIGN_TABLE_INEQUALITY)

    /**
     * Families of the Grade 9 algebra book (2025-2026, unit 3 «معادلات ومتراجحات» and unit 4 «جمل المعادلات»): first
     * degree equations and inequalities, equations solved by factoring and خاصية الجداء الصفري (with x² = a), and
     * systems of two linear equations in two unknowns. The book shows no discriminant, sign table, forbidden values,
     * absolute value, biquadratic equation, 3×3 system or exponential; for a G9 student those families are
     * [Outcome.Unsupported] until a teacher confirms otherwise (review_needed.tsv, category curriculum).
     */
    val G9_FAMILIES = setOf(Family.LINEAR_EQUATION, Family.LINEAR_INEQUALITY, Family.QUADRATIC, Family.POLYNOMIAL, Family.SYSTEM)

    private fun variableOf(rel: Relation, variable: String?): String {
        val vars = (rel.lhs.variables() + rel.rhs.variables())
        if (variable != null) {
            if (vars.any { it != variable }) unsupported("parameters")
            if (variable !in vars) unsupported("no_unknown")
            return variable
        }
        return vars.singleOrNull() ?: if (vars.isEmpty()) unsupported("no_unknown") else unsupported("variables")
    }

    internal fun classify(st: Statement, variable: String?): Family {
        if (st is Statement.AllOf) {
            if (st.relations.all { it.op == RelOp.EQ }) return Family.SYSTEM
            unsupported("form")
        }
        val rel = st as? Relation ?: unsupported("not_a_problem")
        if (rel.op == RelOp.IN) unsupported("not_a_problem")
        val v = variableOf(rel, variable)
        return when {
            AbsValue.applies(rel, v) -> Family.ABSOLUTE_VALUE
            ExpLog.applies(rel, v) -> Family.EXP_LOG
            RationalEquation.isRational(rel, v) -> if (rel.op == RelOp.EQ) Family.RATIONAL_EQUATION else Family.SIGN_TABLE_INEQUALITY
            Algebra.isPolynomialIn(rel.lhs, v) && Algebra.isPolynomialIn(rel.rhs, v) -> {
                val p = X.poly(rel, v)
                when {
                    p == null -> if (Linear.isLinear(rel, v)) {
                        if (rel.op == RelOp.EQ) Family.LINEAR_EQUATION else Family.LINEAR_INEQUALITY
                    } else {
                        unsupported("form")
                    }
                    rel.op != RelOp.EQ -> if (p.degree <= 1) Family.LINEAR_INEQUALITY else Family.SIGN_TABLE_INEQUALITY
                    p.degree <= 1 -> Family.LINEAR_EQUATION
                    p.degree == 2 -> Family.QUADRATIC
                    // x⁴ − 5x² = 0 has a common factor x²: factoring, not t = x².
                    p.degree == 4 && p[1].isZero && p[3].isZero && !p[0].isZero && !X.isProduct(rel.lhs, v) -> Family.BIQUADRATIC
                    else -> Family.POLYNOMIAL
                }
            }
            else -> unsupported("form")
        }
    }

    private fun flatten(st0: Statement): Statement = when (st0) {
        is Relation -> X.flat(st0)
        is Statement.AllOf -> Statement.AllOf(st0.relations.map(X::flat))
        else -> st0
    }

    private fun run(st0: Statement, variable: String?, method: Method?, expected: Family?, w: Work): Pair<Solution, Family> {
        val st = flatten(st0)
        val fam = classify(st, variable)
        if (expected != null && expected != fam) unsupported("family", "family" to fam.id)
        if (w.stage == StudyStage.G9) {
            if (fam !in G9_FAMILIES) unsupported("stage_g9")
            if (fam == Family.SYSTEM &&
                (st as Statement.AllOf).relations.flatMap { it.lhs.variables() + it.rhs.variables() }.toSet().size > 2
            ) {
                unsupported("stage_g9")
            }
        }
        if (fam == Family.SYSTEM) {
            if (variable != null) unsupported("parameters")
            return Solution(Systems.solve(st as Statement.AllOf, method, w)) to fam
        }
        val rel = st as Relation
        val v = variableOf(rel, variable)
        val noMethod = { if (method != null) unsupported("method", "method" to method.id) }
        val solution = when (fam) {
            Family.LINEAR_EQUATION, Family.LINEAR_INEQUALITY -> {
                noMethod()
                Solution(Statement.Solutions(v, Linear.solve(rel, v, w)))
            }
            Family.QUADRATIC, Family.POLYNOMIAL, Family.BIQUADRATIC -> Solution(Statement.Solutions(v, Polynomial.solve(rel, v, method, w)))
            Family.RATIONAL_EQUATION -> {
                val (set, domain) = RationalEquation.solve(rel, v, method, w)
                Solution(Statement.Solutions(v, set), domain = domain)
            }
            Family.SIGN_TABLE_INEQUALITY -> {
                noMethod()
                val (set, table) = Inequalities.solve(rel, v, w)
                Solution(Statement.Solutions(v, set), signTable = table, domain = Sets.allBut(table.forbidden))
            }
            Family.EXP_LOG -> {
                noMethod()
                val (set, domain) = ExpLog.solve(rel, v, w)
                Solution(Statement.Solutions(v, set), domain = domain)
            }
            Family.ABSOLUTE_VALUE -> {
                noMethod()
                Solution(Statement.Solutions(v, AbsValue.solve(rel, v, w)))
            }
            Family.SYSTEM -> unsupported("form")
        }
        return solution to fam
    }
}
