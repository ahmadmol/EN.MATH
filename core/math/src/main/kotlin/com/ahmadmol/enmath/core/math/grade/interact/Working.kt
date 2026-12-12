package com.ahmadmol.enmath.core.math.grade.interact

import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.GradeResult
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.grade.ItemResult
import com.ahmadmol.enmath.core.math.grade.Reading
import com.ahmadmol.enmath.core.math.grade.StudentInput
import com.ahmadmol.enmath.core.math.i18n.Message

/**
 * `step_builder` (§6.1 #15): the student builds the solution line by line. Each line must follow from the previous
 * one on the domain (same expression, same relation up to a non-zero factor, or the same solution set) and make
 * progress toward the goal; the last line is graded against [target].
 *
 * Verdict: CORRECT when every line is valid and the last meets [target]; INCORRECT at the first line that does not
 * follow (its index is in [GradeResult.items]); PARTIAL (0.5) when all lines are valid but the solution is not finished.
 * Lines that are valid but make no progress are reported as PARTIAL items without failing the solution.
 */
class StepBuilder(
    val start: String,
    val target: AnswerSpec,
    val goal: Goal = Goal.SOLVE,
    val variable: String = "x",
    val domain: Map<String, VarRange> = emptyMap()
) {
    fun check(lines: List<String>): GradeResult {
        val written = lines.filter { it.isNotBlank() }
        if (written.isEmpty()) return GradeResult(GradeVerdict.INCORRECT, Message("grade.steps.empty"))
        var prev = Lines.read(StudentInput.trusted(start), goal, variable) ?: throw IllegalArgumentException("Bad start: $start")
        val seen = hashSetOf(Lines.key(start))
        val items = ArrayList<ItemResult>()
        for ((i, text) in written.withIndex()) {
            val n = (i + 1).toString()
            val readings = StudentInput.readAll(text)
            readings.filterIsInstance<Reading.Bad>().firstOrNull()?.let { bad ->
                return bad.result.copy(items = items + ItemResult(i, GradeVerdict.UNREADABLE, bad.result.feedback))
            }
            val oks = readings.map { it as Reading.Ok }
            val warnings = oks.flatMap { it.warnings }.distinct()
            if (warnings.isNotEmpty()) {
                val m = Message(warnings.first().key)
                return GradeResult(GradeVerdict.CLARIFY, m, warnings = warnings, items = items + ItemResult(i, GradeVerdict.CLARIFY, m))
            }
            val line = Lines.read(oks, goal, variable)
            if (line == null || !Lines.follows(prev, line, variable, domain)) {
                val m = Message("grade.steps.invalid", mapOf("line" to n))
                return GradeResult(GradeVerdict.INCORRECT, m, items = items + ItemResult(i, GradeVerdict.INCORRECT, m))
            }
            val progress = Lines.key(text) !in seen && Lines.measure(line, goal, variable) <= Lines.measure(prev, goal, variable)
            items += if (progress) {
                ItemResult(i, GradeVerdict.CORRECT, Message("grade.steps.valid"))
            } else {
                ItemResult(i, GradeVerdict.PARTIAL, Message("grade.steps.no_progress", mapOf("line" to n)))
            }
            seen += Lines.key(text)
            prev = line
        }
        val final = Grader.check(target, written.last())
        return when {
            final.verdict == GradeVerdict.CORRECT -> GradeResult(GradeVerdict.CORRECT, Message("grade.correct"), items = items)
            final.verdict == GradeVerdict.CORRECT_BUT_FORM -> final.copy(items = items)
            else -> GradeResult(GradeVerdict.PARTIAL, Message("grade.steps.unfinished"), score = 0.5, items = items)
        }
    }
}

/**
 * `find_error` (§6.1 #14): the student picks the wrong line of a worked solution, then corrects it. The correction is
 * graded by [correction] when given, otherwise it must follow from the line before the wrong one.
 */
class FindError(
    val lines: List<String>,
    val wrongIndex: Int,
    val correction: AnswerSpec? = null,
    val goal: Goal = Goal.SOLVE,
    val variable: String = "x",
    val domain: Map<String, VarRange> = emptyMap()
) {
    init {
        require(wrongIndex in 1 until lines.size) { "The wrong line must have a line before it" }
    }

    fun check(selected: Int, correctionText: String?): GradeResult {
        if (selected != wrongIndex) return GradeResult(GradeVerdict.INCORRECT, Message("grade.find_error.wrong_line"))
        if (correctionText.isNullOrBlank()) {
            return GradeResult(GradeVerdict.PARTIAL, Message("grade.find_error.need_correction"), score = 0.5)
        }
        val ok = if (correction != null) {
            val r = Grader.check(correction, correctionText)
            if (r.verdict == GradeVerdict.UNREADABLE || r.verdict == GradeVerdict.CLARIFY) return r
            r.verdict.accepted
        } else {
            val read = when (val r = StudentInput.read(correctionText)) {
                is Reading.Bad -> return r.result
                is Reading.Ok -> r
            }
            val prev = Lines.read(StudentInput.trusted(lines[wrongIndex - 1]), goal, variable)
            val line = Lines.read(read.node, goal, variable)
            prev != null && line != null && Lines.follows(prev, line, variable, domain)
        }
        return if (ok) {
            GradeResult(GradeVerdict.CORRECT, Message("grade.correct"))
        } else {
            GradeResult(GradeVerdict.PARTIAL, Message("grade.find_error.correction"), score = 0.5)
        }
    }

    companion object {
        /** Index of the first line that does not follow from the one before (content QA for find_error items). */
        fun locate(lines: List<String>, goal: Goal = Goal.SOLVE, variable: String = "x", domain: Map<String, VarRange> = emptyMap()): Int? {
            val read = lines.map { Lines.read(StudentInput.trusted(it), goal, variable) }
            for (i in 1 until read.size) {
                val a = read[i - 1] ?: return i - 1
                val b = read[i] ?: return i
                if (!Lines.follows(a, b, variable, domain)) return i
            }
            return null
        }
    }
}

/** `order_steps` (§6.1 #5): one or several accepted orders of step ids. */
class OrderSteps(val accepted: List<List<String>>) {
    init {
        require(accepted.isNotEmpty() && accepted.all { it.toSet() == accepted[0].toSet() }) { "Accepted orders must use the same steps" }
    }

    private fun lcs(a: List<String>, b: List<String>): Int {
        val dp = Array(a.size + 1) { IntArray(b.size + 1) }
        for (i in a.indices.reversed()) {
            for (j in b.indices.reversed()) {
                dp[i][j] = if (a[i] == b[j]) 1 + dp[i + 1][j + 1] else maxOf(dp[i + 1][j], dp[i][j + 1])
            }
        }
        return dp[0][0]
    }

    /**
     * CORRECT for an accepted order. Otherwise the score is the longest run of steps in a right relative order over
     * the number of steps; one step out of place is PARTIAL, more is INCORRECT. Items mark the positions that differ
     * from the closest accepted order.
     */
    fun check(order: List<String>): GradeResult {
        if (order in accepted) return GradeResult(GradeVerdict.CORRECT, Message("grade.correct"))
        val n = accepted[0].size
        val best = accepted.maxBy { lcs(order, it) }
        val common = lcs(order, best)
        val items = order.mapIndexed { i, id ->
            val good = best.getOrNull(i) == id
            ItemResult(
                i,
                if (good) GradeVerdict.CORRECT else GradeVerdict.INCORRECT,
                Message(if (good) "grade.correct" else "grade.order.misplaced")
            )
        }
        val first = items.firstOrNull { it.verdict != GradeVerdict.CORRECT }?.index ?: 0
        val score = common.toDouble() / n
        val verdict = if (order.size == n &&
            order.toSet() == best.toSet() &&
            common == n - 1
        ) {
            GradeVerdict.PARTIAL
        } else {
            GradeVerdict.INCORRECT
        }
        return GradeResult(verdict, Message("grade.order.check", mapOf("position" to (first + 1).toString())), score = score, items = items)
    }
}
