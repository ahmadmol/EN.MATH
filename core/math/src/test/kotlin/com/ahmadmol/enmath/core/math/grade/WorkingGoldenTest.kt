package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.grade.interact.Goal
import com.ahmadmol.enmath.core.math.grade.interact.StepBuilder
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** Golden cases of step_builder: `golden/grade/working.tsv` (line-by-line solutions). */
class WorkingGoldenTest {
    private fun target(t: String): AnswerSpec {
        val kind = t.substringBefore(':')
        val body = t.substringAfter(':')
        val expected = body.substringBefore('|')
        val forms = if ('|' in body) body.substringAfter('|').split(',').map(FormPolicy::parse) else emptyList()
        return when (kind) {
            "set" -> AnswerSpec.SolutionSet(expected, forms = forms)
            "point" -> AnswerSpec.Point(expected)
            else -> AnswerSpec.Expression(expected, forms)
        }
    }

    @Test fun workingCases() {
        val file = File(javaClass.getResource("/golden/grade/working.tsv")!!.toURI())
        val failures = ArrayList<String>()
        var n = 0
        for ((i, line) in file.readLines(Charsets.UTF_8).withIndex()) {
            if (line.isBlank() || line.startsWith("#")) continue
            n++
            val (goal, start, tgt, lines) = line.split('\t')
            val (verdict, bad) = line.split('\t').drop(4)
            val r = StepBuilder(start, target(tgt), Goal.valueOf(goal)).check(lines.split("⟹").map { it.trim() })
            val firstBad = r.items.firstOrNull { it.verdict == GradeVerdict.INCORRECT }?.let { (it.index + 1).toString() } ?: "-"
            if (r.verdict.name != verdict || firstBad != bad) {
                failures += "working.tsv:${i + 1} [$start | $lines] expected $verdict/$bad got ${r.verdict}/$firstBad (${r.feedback.key})"
            }
        }
        println("working golden: $n cases, ${failures.size} failures")
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
