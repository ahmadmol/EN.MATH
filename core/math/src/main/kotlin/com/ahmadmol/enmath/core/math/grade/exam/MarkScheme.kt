package com.ahmadmol.enmath.core.math.grade.exam

import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.GradeResult
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.i18n.Message
import kotlin.math.floor
import kotlin.math.min

/**
 * The answer spec of a part, built from the answers of the parts it depends on: the reference answers for normal
 * grading, or the student's own earlier answers for follow-through (error carried forward).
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

/**
 * One part of a composite (Bac) question.
 * @param dependsOn earlier parts whose results this part uses.
 * @param followThrough when an earlier part is wrong, this part is also graded against the student's own earlier
 *   answers and earns its marks if computed correctly from them (Bac practice «تُتابع»).
 * @param steps partial credit per step, looked for in the student's working lines (and the final answer).
 * @param formCredit fraction of [marks] for a right value in the wrong form.
 */
data class Part(
    val id: String,
    val marks: Double,
    val spec: PartSpec,
    val dependsOn: List<String> = emptyList(),
    val followThrough: Boolean = false,
    val steps: List<StepMark> = emptyList(),
    val formCredit: Double = 0.5
)

/** A mark scheme: parts in exam order; marks are rounded down to [granularity] (0.25 by default). */
class MarkScheme(val parts: List<Part>, val granularity: Double = 0.25) {
    init {
        val seen = HashSet<String>()
        for (p in parts) {
            require(p.id !in seen) { "Duplicate part ${p.id}" }
            for (d in p.dependsOn) require(d in seen) { "Part ${p.id} depends on $d, which must come earlier" }
            require(p.marks >= 0 && p.formCredit in 0.0..1.0) { "Bad marks in ${p.id}" }
            seen += p.id
        }
        require(granularity > 0)
    }

    val total: Double get() = parts.sumOf { it.marks }

    /** Reference answer text of every part (each built from the references of its dependencies). */
    val references: Map<String, String> by lazy {
        val out = LinkedHashMap<String, String>()
        for (p in parts) out[p.id] = p.spec.build(p.dependsOn.associateWith { out.getValue(it) }).expectedText
        out
    }
}

/** What the student handed in for one part: the final answer and, optionally, the lines of working. */
data class Submission(val answer: String, val working: List<String> = emptyList())

enum class PartReason { FULL, FORM, PARTIAL, FOLLOW_THROUGH, STEPS, INCORRECT, DEPENDENCY, BLANK, UNREADABLE, CLARIFY, UNDECIDED }

/** Per-part line of the result screen. */
data class PartReport(
    val partId: String,
    val marks: Double,
    val earned: Double,
    val reason: PartReason,
    val feedback: Message,
    val result: GradeResult?,
    val stepsAwarded: List<String> = emptyList()
)

data class ExamReport(val parts: List<PartReport>) {
    val earned: Double get() = parts.sumOf { it.earned }
    val total: Double get() = parts.sumOf { it.marks }

    fun part(id: String): PartReport = parts.first { it.partId == id }
}

/** Grades a whole composite question or exam against its [MarkScheme] (AssessmentEngine, ARCHITECTURE_PLAN §7.3). */
object ExamGrader {
    fun grade(scheme: MarkScheme, submissions: Map<String, Submission>): ExamReport {
        val refs = scheme.references
        val accepted = HashMap<String, Boolean>()
        val reports = ArrayList<PartReport>()
        for (part in scheme.parts) {
            val report = gradePart(scheme, part, submissions, refs, accepted)
            accepted[part.id] = report.result?.verdict?.accepted == true && report.reason != PartReason.FOLLOW_THROUGH
            reports += report
        }
        return ExamReport(reports)
    }

    private fun round(x: Double, g: Double): Double = floor(x / g + 1e-9) * g

    private fun gradePart(
        scheme: MarkScheme,
        part: Part,
        submissions: Map<String, Submission>,
        refs: Map<String, String>,
        accepted: Map<String, Boolean>
    ): PartReport {
        val sub = submissions[part.id]
        val refDeps = part.dependsOn.associateWith { refs.getValue(it) }
        val wrongDeps = part.dependsOn.filter { accepted[it] != true }
        // The student's own chain: their earlier answer where it was wrong, the reference where it was right.
        val ownDeps = part.dependsOn.associateWith { d ->
            if (accepted[d] ==
                true
            ) {
                refs.getValue(d)
            } else {
                submissions[d]?.answer?.takeIf { it.isNotBlank() }
            }
        }
        val canFollow = part.followThrough && wrongDeps.isNotEmpty() && ownDeps.values.all { it != null }
        fun report(earned: Double, reason: PartReason, feedback: Message, result: GradeResult?, steps: List<String> = emptyList()) =
            PartReport(part.id, part.marks, min(part.marks, round(earned, scheme.granularity)), reason, feedback, result, steps)

        if (sub == null || sub.answer.isBlank() && sub.working.all { it.isBlank() }) {
            return report(0.0, PartReason.BLANK, Message("grade.exam.blank"), null)
        }
        val result = if (sub.answer.isBlank()) null else Grader.check(part.spec.build(refDeps), sub.answer)
        when (result?.verdict) {
            GradeVerdict.CORRECT -> return report(part.marks, PartReason.FULL, Message("grade.exam.full"), result)
            GradeVerdict.CORRECT_BUT_FORM -> return report(part.marks * part.formCredit, PartReason.FORM, result.feedback, result)
            else -> Unit
        }
        if (canFollow) {
            @Suppress("UNCHECKED_CAST")
            val own = Grader.check(part.spec.build(ownDeps as Map<String, String>), sub.answer)
            val earned = when (own.verdict) {
                GradeVerdict.CORRECT -> part.marks
                GradeVerdict.CORRECT_BUT_FORM -> part.marks * part.formCredit
                else -> null
            }
            if (earned != null) return report(earned, PartReason.FOLLOW_THROUGH, Message("grade.exam.follow_through"), own)
        }
        // Partial credit: the answer's own partial score, or the scheme's step marks found in the working.
        val partial = if (result?.verdict == GradeVerdict.PARTIAL) part.marks * result.score else 0.0
        val lines = (sub.working + sub.answer).filter { it.isNotBlank() }
        val awarded = part.steps.filter { step ->
            lines.any { Grader.check(step.spec.build(refDeps), it).verdict.accepted } ||
                canFollow &&
                lines.any {
                    @Suppress("UNCHECKED_CAST")
                    Grader.check(step.spec.build(ownDeps as Map<String, String>), it).verdict.accepted
                }
        }
        val stepMarks = awarded.sumOf { it.marks }
        if (stepMarks > 0 && stepMarks >= partial) {
            return report(
                stepMarks,
                PartReason.STEPS,
                Message("grade.exam.steps", mapOf("steps" to awarded.joinToString(", ") { it.id })),
                result,
                awarded.map { it.id }
            )
        }
        if (partial > 0) return report(partial, PartReason.PARTIAL, result!!.feedback, result)
        return when (result?.verdict) {
            GradeVerdict.UNREADABLE -> report(0.0, PartReason.UNREADABLE, result.feedback, result)
            GradeVerdict.CLARIFY -> report(0.0, PartReason.CLARIFY, result.feedback, result)
            GradeVerdict.UNDECIDED -> report(0.0, PartReason.UNDECIDED, result.feedback, result)
            else -> if (wrongDeps.isNotEmpty() && !part.followThrough) {
                report(0.0, PartReason.DEPENDENCY, Message("grade.exam.dependency", mapOf("parts" to wrongDeps.joinToString(", "))), result)
            } else {
                report(0.0, PartReason.INCORRECT, result?.feedback ?: Message("grade.exam.incorrect"), result)
            }
        }
    }
}
