package com.ahmadmol.enmath.core.math.steps

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.sets.RealSet

/** What a step transforms. */
sealed interface Statement {
    fun text(): String

    data class Expression(val expr: Expr) : Statement {
        override fun text() = ExprPrinter.unicode(expr)
    }

    data class Relation(val lhs: Expr, val op: RelOp, val rhs: Expr) : Statement {
        val difference: Expr get() = com.ahmadmol.enmath.core.math.expr.Simplifier.sub(lhs, rhs)
        override fun text() = ExprPrinter.unicode(lhs) + " " + op.symbol + " " + ExprPrinter.unicode(rhs)
    }

    /** `A or B or …` (after the zero-product rule). */
    data class AnyOf(val relations: List<Relation>) : Statement {
        override fun text() = relations.joinToString(" أو ") { it.text() }
    }

    /** All at once: a system of equations, or conditions of a domain. */
    data class AllOf(val relations: List<Relation>) : Statement {
        override fun text() = relations.joinToString(" ، ") { it.text() }
    }

    /** Solution set in one variable. */
    data class Solutions(val variable: String, val set: RealSet) : Statement {
        override fun text() = "S = " + set.text()
    }

    /** Solutions of a system: each map is one solution (`x = 1, y = 2`); empty list = no solution. */
    data class Points(val variables: List<String>, val points: List<Map<String, Expr>>, val infinite: Boolean = false) : Statement {
        override fun text() = if (infinite) {
            "∞"
        } else {
            points.joinToString(" ، ") { p -> variables.joinToString(", ", "(", ")") { ExprPrinter.unicode(p.getValue(it)) } }
        }
    }
}

/**
 * How a step changes its statement, so that [com.ahmadmol.enmath.core.math.verify.StepVerifier] can check it
 * without trusting the solver. A step with no transform must be a [Rewrite] (each side equivalent).
 */
sealed interface Transform {
    /** Same statement written differently: every side is equivalent. */
    data object Rewrite : Transform

    /** Add [term] to both sides. */
    data class AddBoth(val term: Expr) : Transform

    /** Multiply both sides by a non-zero constant (flips an inequality when negative). */
    data class MultiplyBoth(val factor: Expr) : Transform

    /** Apply an injective function (ln, exp, a power with odd exponent, …) to both sides, on the stated domain. */
    data class ApplyBoth(val function: String) : Transform

    /** `A·B = 0` → `A = 0 or B = 0`. */
    data object ZeroProduct : Transform

    /** Introduce `name = definition` (t = x², t = e^x); the step's after-statement is in the new variable. */
    data class Substitute(val name: String, val definition: Expr) : Transform

    /** Final answer of the problem; verified by substitution or by sampling (inequalities). */
    data object Conclude : Transform

    /** Rule-specific step that the verifier checks by recomputation (derivative rules, limits, primitives). */
    data class Recompute(val operation: String) : Transform
}

/**
 * One step: `(ruleId, before, after, explanationKey)` from the E03 script. [explanation] is a key with arguments,
 * rendered in Arabic or English from `messages_*.properties`.
 */
data class Step(
    val ruleId: String,
    val before: Statement,
    val after: Statement,
    val explanation: Message,
    val transform: Transform = Transform.Rewrite
)

/** Result of a solver or calculus operation. A solver never returns a step that failed verification. */
sealed interface Outcome<out T> {
    data class Solved<T>(val value: T, val steps: List<Step>, val method: String) : Outcome<T>

    /** Out of the declared scope or failed verification. [reason] is shown; [log] is internal only. */
    data class Unsupported(val reason: Message, val log: String = "") : Outcome<Nothing>
}
