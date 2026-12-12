package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.equivalence.Method
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.ParseError
import com.ahmadmol.enmath.core.math.parse.ParseWarning

/**
 * Outcome of grading one answer (ARCHITECTURE_PLAN §7.1 `Verdict`). There is no "needs teacher review": an answer
 * the engine cannot decide is [UNDECIDED], which content QA must make impossible before publishing (see
 * [Grader.validate]).
 */
enum class GradeVerdict {
    CORRECT,

    /** Mathematically right, but the form the question asks for is not met ([GradeResult.unmetForm]). */
    CORRECT_BUT_FORM,

    /** Part of the answer is right (some solutions, one coordinate, endpoints with the wrong brackets…). */
    PARTIAL,
    INCORRECT,

    /** The text does not parse; [GradeResult.parseError] has the position and the message. */
    UNREADABLE,

    /**
     * The answer is genuinely ambiguous, and only then (rule CLARIFY-ONLY-AMBIGUOUS): the parser reported an
     * ambiguity warning (`1/2x`, `√2x`, `e^2x`), or the notation has two readings that the grader cannot choose between
     * (a decimal comma that may separate two numbers, conditions listed with commas whose intersection and union both
     * mean something, values separated by spaces, English interval brackets, a capital letter for the unknown). The
     * student is asked to rewrite; nothing is graded and no mark is lost (CLARIFY-FREE in
     * [com.ahmadmol.enmath.core.math.grade.exam.ExamGrader]). [GradeResult.interpreted] keeps the literal verdict.
     */
    CLARIFY,

    /** The engine could not decide (no sample point in the domain, or numeric agreement under [NumericPolicy.REQUIRE_PROOF]). */
    UNDECIDED
    ;

    val accepted: Boolean get() = this == CORRECT || this == CORRECT_BUT_FORM
}

/** Per-item outcome inside a composite answer (a list of values, cells of a table, lines of a solution, moves…). */
data class ItemResult(val index: Int, val verdict: GradeVerdict, val feedback: Message, val misconception: MisconceptionId? = null)

/**
 * Result of [Grader.check] and of the interaction checkers.
 * - [feedback]: what to tell the student (Arabic or English through [Message.text]).
 * - [score]: 1 for correct, 0 for wrong, a fraction for [GradeVerdict.PARTIAL]; [GradeVerdict.CORRECT_BUT_FORM] scores 1
 *   here (the mark scheme decides the form penalty).
 * - [unmetForm]: for [GradeVerdict.CORRECT_BUT_FORM], the listed form that is not met. [FormPolicy.Solved] on an
 *   INCORRECT or PARTIAL result marks an unsolved relation, or an unsolved component, that earned nothing
 *   (rule UNSOLVED-ZERO).
 * - [method] and [proven]: how equivalence was established (G-ARCH control 2). NUMERIC means sampled agreement only.
 * - [interpretation]: the student's answer read back in canonical form ("this is what your answer means", §6.4).
 * - [interpreted]: for [GradeVerdict.CLARIFY], the verdict the literal reading would have received (analytics only).
 */
data class GradeResult(
    val verdict: GradeVerdict,
    val feedback: Message,
    val score: Double = defaultScore(verdict),
    val unmetForm: FormPolicy? = null,
    val misconception: MisconceptionId? = null,
    val method: Method? = null,
    val proven: Boolean = false,
    val parseError: ParseError? = null,
    val warnings: List<ParseWarning> = emptyList(),
    val interpretation: String? = null,
    val interpreted: GradeVerdict? = null,
    val items: List<ItemResult> = emptyList()
) {
    companion object {
        fun defaultScore(v: GradeVerdict): Double = when (v) {
            GradeVerdict.CORRECT, GradeVerdict.CORRECT_BUT_FORM -> 1.0
            else -> 0.0
        }
    }
}
