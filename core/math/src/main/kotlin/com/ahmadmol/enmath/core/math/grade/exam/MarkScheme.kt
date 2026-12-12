package com.ahmadmol.enmath.core.math.grade.exam

import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.math.grade.GradeResult
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.grade.Reading
import com.ahmadmol.enmath.core.math.grade.StudentInput
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.model.StudyStage
import kotlin.math.floor
import kotlin.math.min

/**
 * The answer spec of a part, built from the answers of the parts it depends on: the reference answers for normal
 * grading, or the student's own earlier answers for follow-through (error carried forward).
 *
 * [build] must return a usable spec for any readable value the student may have found earlier. When it throws (the
 * student's value makes the part meaningless, such as a negative number under a root), follow-through does not apply
 * to that part and it is graded against the reference only.
 */
fun interface PartSpec {
    fun build(dependencies: Map<String, String>): AnswerSpec

    companion object {
        fun fixed(spec: AnswerSpec) = PartSpec { spec }

        /** Replaces each `{id}` of a dependency in [template] with that answer in brackets: `2*{a} + 1` → `2*(5) + 1`. */
        fun fill(template: String, dependencies: Map<String, String>): String =
            dependencies.entries.fold(template) { t, (k, v) -> t.replace("{$k}", "($v)") }
    }
}

/** Marks for an intermediate result that the scheme rewards even when the final answer is wrong (`Δ = 25`: 0.5). */
data class StepMark(val id: String, val marks: Double, val spec: PartSpec)

/** Why a scheme withholds follow-through from a part (GRADING_POLICY.md, rule FT-EXCEPTION). */
enum class Forfeit {
    /** The scheme does not allow follow-through for this part at all ([Part.followThrough] is false). */
    NOT_ALLOWED,

    /** With the student's earlier value the part became trivial (nothing left of the work the marks reward). */
    TRIVIAL,

    /** The earlier error made the part easier than intended (a perfect-square Δ where the real one is not…). */
    SIMPLIFIED
}

/**
 * A scheme's declaration of when follow-through does not apply to a part. [forfeit] receives the values the part
 * would be followed through from (the student's own answer for each wrong dependency, the reference for the right
 * ones) and returns why follow-through is withheld, or null when it applies.
 */
fun interface FollowThroughGuard {
    fun forfeit(own: Map<String, String>): Forfeit?
}

/**
 * One part of a composite (Bac) question.
 * @param dependsOn earlier parts whose results this part uses.
 * @param followThrough rule FT-CARRY (Bac practice «تُتابع»), on by default: when an earlier part is wrong, this part
 *   is also graded against the student's own earlier answers and earns its marks if computed correctly from them.
 *   False declares that follow-through never applies to this part ([Forfeit.NOT_ALLOWED]).
 * @param steps partial credit per step, looked for in the student's working lines (and the final answer); kept even
 *   when the final answer is wrong, unsolved or unreadable (rule UNSOLVED-ZERO).
 * @param formCredit fraction of [marks] for a right value in a form other than the one the spec lists (rule
 *   FORM-CREDIT); null uses the scheme's [MarkScheme.formCredit].
 * @param guard declares, from the student's values, when follow-through is withheld ([Forfeit.TRIVIAL],
 *   [Forfeit.SIMPLIFIED]).
 */
data class Part(
    val id: String,
    val marks: Double,
    val spec: PartSpec,
    val dependsOn: List<String> = emptyList(),
    val followThrough: Boolean = true,
    val steps: List<StepMark> = emptyList(),
    val formCredit: Double? = null,
    val guard: FollowThroughGuard? = null
)

/**
 * A mark scheme: parts in exam order; marks are rounded down to [granularity] (0.25 by default).
 * @param formCredit fraction of a part's marks for a mathematically right answer that misses a form the spec lists
 *   as an explicit criterion (rule FORM-CREDIT, default 0.5). Answers to specs without listed forms are never
 *   penalised for their form.
 */
class MarkScheme(val parts: List<Part>, val granularity: Double = 0.25, val formCredit: Double = 0.5) {
    init {
        val seen = HashSet<String>()
        for (p in parts) {
            require(p.id !in seen) { "Duplicate part ${p.id}" }
            for (d in p.dependsOn) require(d in seen) { "Part ${p.id} depends on $d, which must come earlier" }
            require(p.marks >= 0 && (p.formCredit ?: 0.0) in 0.0..1.0) { "Bad marks in ${p.id}" }
            seen += p.id
        }
        require(granularity > 0)
        require(formCredit in 0.0..1.0) { "Form credit must be a fraction" }
    }

    val total: Double get() = parts.sumOf { it.marks }

    /** The form-credit fraction of [part]: its own, or the scheme's. */
    fun formCreditOf(part: Part): Double = part.formCredit ?: formCredit

    /** Reference answer text of every part (each built from the references of its dependencies). */
    val references: Map<String, String> by lazy {
        val out = LinkedHashMap<String, String>()
        for (p in parts) out[p.id] = p.spec.build(p.dependsOn.associateWith { out.getValue(it) }).expectedText
        out
    }
}

/** What the student handed in for one part: the final answer and, optionally, the lines of working. */
data class Submission(val answer: String, val working: List<String> = emptyList())

/**
 * Why a part earned what it did. [CLARIFY] and [PENDING] are not final: the student must be asked to clarify and the
 * question graded again ([ExamReport.isFinal]); they never cost marks.
 */
enum class PartReason {
    FULL,
    FORM,
    PARTIAL,
    FOLLOW_THROUGH,
    STEPS,
    INCORRECT,

    /** An earlier part is wrong and the scheme withholds follow-through here ([Forfeit]). */
    DEPENDENCY,
    BLANK,
    UNREADABLE,

    /** The answer (or a working line that could earn a step mark) is ambiguous: brackets are asked for. */
    CLARIFY,

    /** Not right against the reference, and it depends on an ambiguous part: graded once that part is clarified. */
    PENDING,
    UNDECIDED
}

/**
 * Per-part line of the result screen.
 * @param followedThrough the marks were judged against the student's own earlier answers (rule FT-CARRY).
 */
data class PartReport(
    val partId: String,
    val marks: Double,
    val earned: Double,
    val reason: PartReason,
    val feedback: Message,
    val result: GradeResult?,
    val stepsAwarded: List<String> = emptyList(),
    val followedThrough: Boolean = false
) {
    /** True while the part waits for the student to clarify an ambiguous input ([PartReason.CLARIFY], [PartReason.PENDING]). */
    val pending: Boolean get() = reason == PartReason.CLARIFY || reason == PartReason.PENDING
}

data class ExamReport(val parts: List<PartReport>) {
    /** Marks earned so far; a pending part counts nothing yet, but is not lost either ([lost]). */
    val earned: Double get() = parts.sumOf { it.earned }
    val total: Double get() = parts.sumOf { it.marks }

    /** Marks lost on final (non-pending) parts. A request for clarification never costs marks (rule CLARIFY-FREE). */
    val lost: Double get() = parts.filter { !it.pending }.sumOf { it.marks - it.earned }

    /** Parts waiting for a clarification: the app asks the student, then grades the question again. */
    val pending: List<String> get() = parts.filter { it.pending }.map { it.partId }

    /** True when no part waits for a clarification, so [earned] is the mark of the question. */
    val isFinal: Boolean get() = pending.isEmpty()

    fun part(id: String): PartReport = parts.first { it.partId == id }
}

/**
 * Grades a whole composite question or exam against its [MarkScheme] (AssessmentEngine, ARCHITECTURE_PLAN §7.3).
 * The rules, in the order they are applied to each part (ENMATH_PROGRAM/GRADING_POLICY.md):
 *
 * 1. **BLANK**: no answer and no working: 0.
 * 2. **FULL**: the answer is right against the reference: full marks, whatever happened earlier.
 * 3. **CLARIFY-FREE**: the answer is ambiguous (a parser ambiguity warning): [PartReason.CLARIFY], pending, no marks
 *    counted or lost until the student clarifies. A part that is not right and depends on a pending part is
 *    [PartReason.PENDING] (transitively).
 * 4. **FT-CARRY**: when a dependency is wrong (not accepted against its reference), the part is graded against the
 *    student's own earlier values; right → [PartReason.FOLLOW_THROUGH], full marks. The original error is penalised
 *    once, in its own part; a followed-through part feeds later parts with the student's value (chains). An earlier
 *    part that is blank, unreadable or ambiguous gives no value to follow through from.
 * 5. **FT-EXCEPTION**: follow-through is withheld when the part declares it ([Part.followThrough] false, or its
 *    [Part.guard] returns a [Forfeit]); a part with nothing else to earn is then [PartReason.DEPENDENCY].
 * 6. **Partial credit**, the best of: form credit (FORM-CREDIT, [MarkScheme.formCreditOf] × marks, only for a form
 *    the spec lists), the answer's own partial score, and the step marks found in the working (UNSOLVED-ZERO keeps
 *    them when the final answer is wrong, unsolved or unreadable). Under follow-through each is also judged against
 *    the student's own values.
 * 7. Otherwise 0: [PartReason.UNREADABLE], [PartReason.UNDECIDED], [PartReason.DEPENDENCY] or [PartReason.INCORRECT].
 */
object ExamGrader {
    /** [stage]: the student's study stage, passed to [Grader.check] for stage-appropriate hints (rule STAGE-HINTS). */
    fun grade(scheme: MarkScheme, submissions: Map<String, Submission>, stage: StudyStage? = null): ExamReport {
        val refs = scheme.references
        val state = State(stage)
        val reports = ArrayList<PartReport>()
        for (part in scheme.parts) {
            val (report, acceptedRef) = gradePart(scheme, part, submissions, refs, state)
            state.accepted[part.id] = acceptedRef
            if (report.pending) state.pending += part.id
            reports += report
        }
        return ExamReport(reports)
    }

    private class State(val stage: StudyStage?) {
        /** Parts whose answer is right against their reference (FULL or FORM against the reference). */
        val accepted = HashMap<String, Boolean>()
        val pending = HashSet<String>()
    }

    private fun round(x: Double, g: Double): Double = floor(x / g + 1e-9) * g

    /** True when [text] reads without error and without an ambiguity warning: a value one can follow through from. */
    private fun usable(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        val r = StudentInput.read(text)
        return r is Reading.Ok && r.warnings.isEmpty()
    }

    private fun ambiguous(text: String): Boolean = (StudentInput.read(text) as? Reading.Ok)?.warnings?.isNotEmpty() == true

    /** Grading that must not crash on a spec built from a student's value: a failure means "no follow-through". */
    private fun safeCheck(spec: () -> AnswerSpec, text: String, stage: StudyStage? = null): GradeResult? = try {
        Grader.check(spec(), text, stage)
    } catch (_: RuntimeException) {
        null
    }

    private fun gradePart(
        scheme: MarkScheme,
        part: Part,
        submissions: Map<String, Submission>,
        refs: Map<String, String>,
        state: State
    ): Pair<PartReport, Boolean> {
        val sub = submissions[part.id]
        val refDeps = part.dependsOn.associateWith { refs.getValue(it) }
        val wrongDeps = part.dependsOn.filter { state.accepted[it] != true }
        val pendingDeps = part.dependsOn.filter { it in state.pending }

        fun report(
            earned: Double,
            reason: PartReason,
            feedback: Message,
            result: GradeResult?,
            steps: List<String> = emptyList(),
            own: Boolean = false
        ) = PartReport(part.id, part.marks, min(part.marks, round(earned, scheme.granularity)), reason, feedback, result, steps, own)

        if (sub == null || sub.answer.isBlank() && sub.working.all { it.isBlank() }) {
            return report(0.0, PartReason.BLANK, Message("grade.exam.blank"), null) to false
        }
        val result = if (sub.answer.isBlank()) null else Grader.check(part.spec.build(refDeps), sub.answer, state.stage)
        val acceptedRef = result?.verdict?.accepted == true
        if (result?.verdict == GradeVerdict.CORRECT) return report(part.marks, PartReason.FULL, Message("grade.exam.full"), result) to true
        // CLARIFY-FREE: an ambiguous answer is never marked; dependants that are not right wait for it.
        if (result?.verdict == GradeVerdict.CLARIFY) return report(0.0, PartReason.CLARIFY, result.feedback, result) to false
        if (pendingDeps.isNotEmpty() && !acceptedRef) {
            return report(
                0.0,
                PartReason.PENDING,
                Message("grade.exam.pending", mapOf("parts" to pendingDeps.joinToString(", "))),
                result
            ) to
                false
        }

        // FT-CARRY: the student's own chain — their earlier answer where it was wrong, the reference where it was right.
        val ownRaw = part.dependsOn.associateWith { d -> if (state.accepted[d] == true) refs.getValue(d) else submissions[d]?.answer }
        val ownUsable = wrongDeps.isNotEmpty() && wrongDeps.all { usable(ownRaw[it]) }
        val ownDeps: Map<String, String> = if (ownUsable) ownRaw.mapValues { it.value!! } else emptyMap()
        val forfeit: Forfeit? = when {
            wrongDeps.isEmpty() -> null
            !part.followThrough -> Forfeit.NOT_ALLOWED
            ownUsable -> part.guard?.let { g -> runCatching { g.forfeit(ownDeps) }.getOrNull() }
            else -> null
        }
        val canFollow = ownUsable && forfeit == null
        val own = if (canFollow && result != null) safeCheck({ part.spec.build(ownDeps) }, sub.answer, state.stage) else null
        if (own?.verdict == GradeVerdict.CORRECT) {
            return report(part.marks, PartReason.FOLLOW_THROUGH, Message("grade.exam.follow_through"), own, own = true) to false
        }

        // UNSOLVED-ZERO: step marks in the working are kept whatever the final answer is. FORM-NOT-RESTATEMENT (approved
        // by the owner on 2026-12-12): a line that copies the question back is not a step, even when it is equivalent to
        // one (`2x + 3 = 7` for the step `2x = 4`); the copied answer earns 0 and the correct steps keep their marks.
        fun restates(line: String): Boolean = if (line == sub.answer) {
            result?.unmetForm == FormPolicy.NotRestatement
        } else {
            safeCheck({ part.spec.build(refDeps) }, line, state.stage)?.unmetForm == FormPolicy.NotRestatement
        }
        val lines = (sub.working + sub.answer).filter { it.isNotBlank() && (part.steps.isEmpty() || !restates(it)) }
        val awarded = part.steps.filter { step ->
            lines.any { Grader.check(step.spec.build(refDeps), it).verdict.accepted } ||
                canFollow &&
                lines.any { line -> safeCheck({ step.spec.build(ownDeps) }, line)?.verdict?.accepted == true }
        }
        // CLARIFY-FREE for working: an ambiguous line could hold a step mark the student has not been given.
        if (awarded.size < part.steps.size && sub.working.any { it.isNotBlank() && ambiguous(it) }) {
            val line = sub.working.first { it.isNotBlank() && ambiguous(it) }
            val warning = (StudentInput.read(line) as Reading.Ok).warnings.first()
            return report(0.0, PartReason.CLARIFY, Message(warning.key), result, awarded.map { it.id }) to acceptedRef
        }
        val stepMarks = awarded.sumOf { it.marks }
        val stepIds = awarded.map { it.id }

        // Partial credit: the best of form credit, the answer's partial score and the step marks.
        val fc = scheme.formCreditOf(part)
        val formRef = if (result?.verdict == GradeVerdict.CORRECT_BUT_FORM) part.marks * fc else 0.0
        val formOwn = if (own?.verdict == GradeVerdict.CORRECT_BUT_FORM) part.marks * fc else 0.0
        val partialRef = if (result?.verdict == GradeVerdict.PARTIAL) part.marks * result.score else 0.0
        val partialOwn = if (own?.verdict == GradeVerdict.PARTIAL) part.marks * own.score else 0.0
        val form = maxOf(formRef, formOwn)
        val partial = maxOf(partialRef, partialOwn)
        val best = maxOf(form, stepMarks, partial)
        if (best > 0) {
            return when (best) {
                form -> {
                    val r = if (formRef >= formOwn) result!! else own!!
                    report(form, PartReason.FORM, r.feedback, r, stepIds, own = formRef < formOwn)
                }
                stepMarks -> report(
                    stepMarks,
                    PartReason.STEPS,
                    Message("grade.exam.steps", mapOf("steps" to stepIds.joinToString(", "))),
                    result,
                    stepIds
                )
                else -> {
                    val r = if (partialRef >= partialOwn) result!! else own!!
                    report(partial, PartReason.PARTIAL, r.feedback, r, stepIds, own = partialRef < partialOwn)
                }
            } to acceptedRef
        }
        val zero = when {
            result?.verdict == GradeVerdict.UNREADABLE -> report(0.0, PartReason.UNREADABLE, result.feedback, result)
            result?.verdict == GradeVerdict.UNDECIDED -> report(0.0, PartReason.UNDECIDED, result.feedback, result)
            forfeit != null -> report(0.0, PartReason.DEPENDENCY, dependencyMessage(forfeit, wrongDeps), result)
            else -> report(0.0, PartReason.INCORRECT, result?.feedback ?: Message("grade.exam.incorrect"), result)
        }
        return zero to acceptedRef
    }

    private fun dependencyMessage(f: Forfeit, parts: List<String>): Message {
        val key = when (f) {
            Forfeit.NOT_ALLOWED -> "grade.exam.dependency"
            Forfeit.TRIVIAL -> "grade.exam.dependency_trivial"
            Forfeit.SIMPLIFIED -> "grade.exam.dependency_simplified"
        }
        return Message(key, mapOf("parts" to parts.joinToString(", ")))
    }
}
