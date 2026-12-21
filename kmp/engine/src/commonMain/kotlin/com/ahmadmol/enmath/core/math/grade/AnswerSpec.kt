package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.calculus.Antiderivative as Primitive
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.math.BigDecimal

/**
 * When sampled numeric agreement (Equivalence method NUMERIC) counts as correct. G-ARCH control 2: sampling is not a
 * proof, so the policy is explicit and the result always reports [GradeResult.method] and [GradeResult.proven].
 */
enum class NumericPolicy {
    /**
     * Default. Accept agreement on 20 points of the declared domain, evaluated at 40 digits, with no counterexample
     * (confirmed at 70 digits). Used where the canonical form cannot decide (trigonometric identities, logarithms,
     * absolute values, radicals of variables). For polynomials and rational functions the symbolic check is
     * complete, so NUMERIC only appears for transcendental answers.
     */
    ACCEPT_SAMPLED,

    /** Only a symbolic proof is accepted; sampled agreement gives [GradeVerdict.UNDECIDED] (content must change). */
    REQUIRE_PROOF
}

/** How close a numeric answer must be. */
sealed interface Tolerance {
    /** Exact value (any exact form; decimals only when they are exactly equal). */
    data object Exact : Tolerance

    /** |student − expected| ≤ [epsilon]. */
    data class Absolute(val epsilon: BigDecimal) : Tolerance

    /**
     * "Round to [places] decimal places": a decimal with m places is right when it is the correct rounding of the exact
     * value to m places; m must equal [places] (an exact value or another precision is [GradeVerdict.CORRECT_BUT_FORM]).
     */
    data class DecimalPlaces(val places: Int) : Tolerance
}

/**
 * What a question expects (EDUCATIONAL_STRATEGY §6.2 `answer`). Expected texts are trusted content written in the
 * engine's syntax; [Grader.validate] checks them before publishing. [problem] (optional) is the question's expression
 * or equation, used to recognise common errors by applying wrong rules to it.
 */
sealed interface AnswerSpec {
    /** Text of the reference answer (used by mark-scheme templates and by "show the answer"). */
    val expectedText: String

    /** An expression, equivalent on [domain], in the requested [forms]. */
    data class Expression(
        val expected: String,
        val forms: List<FormPolicy> = emptyList(),
        val domain: Map<String, VarRange> = emptyMap(),
        val problem: String? = null,
        val numeric: NumericPolicy = NumericPolicy.ACCEPT_SAMPLED
    ) : AnswerSpec {
        override val expectedText get() = expected
    }

    /** A number (no variables): exact, within a stated tolerance, or rounded to a number of decimal places. */
    data class Number(
        val expected: String,
        val tolerance: Tolerance = Tolerance.Exact,
        val forms: List<FormPolicy> = emptyList(),
        val problem: String? = null
    ) : AnswerSpec {
        override val expectedText get() = expected
    }

    /**
     * A solution set in one variable: `{−1, 2}`, `]1, 3]`, `]−∞, 2[ ∪ ]3, +∞[`, `ℝ`, `∅`, or the same written as
     * `x > 2`, `x = 1; x = 2`, `x = ±2`. [problem] is the equation or inequality being solved.
     */
    data class SolutionSet(
        val expected: String,
        val variable: String = "x",
        val forms: List<FormPolicy> = emptyList(),
        val problem: String? = null
    ) : AnswerSpec {
        override val expectedText get() = expected
    }

    /** The student writes an equation or inequality whose solution set must be [solutionSet] (reading a number line…). */
    data class RelationWithSolutions(val solutionSet: String, val variable: String = "x") : AnswerSpec {
        override val expectedText get() = solutionSet
    }

    /**
     * Any equation (or inequality, or linear system) equivalent to [expected]: a non-zero constant multiple of
     * L − R (the relation flips for a negative constant), the same linear system, or, in one variable, the same
     * solution set when [expected] is a polynomial relation.
     */
    data class EquivalentRelation(val expected: String, val domain: Map<String, VarRange> = emptyMap()) : AnswerSpec {
        override val expectedText get() = expected
    }

    /**
     * "Find an antiderivative of [function]" (Bac). The student's answer is accepted when its exact derivative equals
     * [function] on [domain]: `F`, `F + c`, `F + C`, `F + 5` are all right (rule ANTIDERIVATIVE). With
     * [constantRequired] (the question asks for all antiderivatives, «التوابع الأصلية»), an answer without an
     * arbitrary constant (c, C, k or K) is [GradeVerdict.CORRECT_BUT_FORM] with [FormPolicy.ArbitraryConstant].
     * [expected] is one antiderivative to show; when null the engine's own one is shown.
     */
    data class Antiderivative(
        val function: String,
        val variable: String = "x",
        val constantRequired: Boolean = false,
        val expected: String? = null,
        val forms: List<FormPolicy> = emptyList(),
        val domain: Map<String, VarRange> = emptyMap(),
        val numeric: NumericPolicy = NumericPolicy.ACCEPT_SAMPLED
    ) : AnswerSpec {
        override val expectedText: String by lazy {
            val f = expected ?: runCatching {
                val e = com.ahmadmol.enmath.core.math.MathEngine.expression(function)
                (Primitive.of(e, variable) as? Outcome.Solved)?.value?.let { ExprPrinter.unicode(it) }
            }.getOrNull() ?: "?"
            if (constantRequired) "$f + c" else f
        }

        companion object {
            /** Names of an arbitrary constant: the books write c; C, k and K are common too. */
            val CONSTANTS = setOf("c", "C", "k", "K")
        }
    }

    /** A point or pair `(1, 2)`; the student may also write `x = 1, y = 2`. */
    data class Point(
        val expected: String,
        val tolerance: Tolerance = Tolerance.Exact,
        val variables: List<String> = listOf("x", "y", "z"),
        val forms: List<FormPolicy> = emptyList()
    ) : AnswerSpec {
        override val expectedText get() = expected
    }

    /** A list ([ordered]) or set of values: `2, 3` or `{2, 3}`. Partial credit for some right values. */
    data class Values(
        val expected: List<String>,
        val ordered: Boolean = false,
        val tolerance: Tolerance = Tolerance.Exact,
        val forms: List<FormPolicy> = emptyList()
    ) : AnswerSpec {
        override val expectedText get() = expected.joinToString(", ")
    }

    /**
     * Choice id(s). The student's text is the chosen ids separated by commas or spaces. [distractors] maps a wrong
     * option to the misconception it was written for (§6.1: distractors come from common errors).
     */
    data class Choice(
        val correct: Set<String>,
        val multiple: Boolean = correct.size > 1,
        val distractors: Map<String, MisconceptionId> = emptyMap()
    ) : AnswerSpec {
        override val expectedText get() = correct.sorted().joinToString(", ")
    }
}
