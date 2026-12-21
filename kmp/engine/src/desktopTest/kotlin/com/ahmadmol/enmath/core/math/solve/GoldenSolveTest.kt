package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Transform
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Golden cases of the solvers: `src/desktopTest/resources/golden/solve/<family>.tsv`, columns `input`, `method` (`-` for the
 * default) and the expected answer as printed by [answerText]. Expected answers are cross-checked independently with
 * SymPy by `tools/oracle/solve_check.py`. To review new cases, create `build/golden.regen`: the actual answers are
 * written to `build/golden-actual/` instead of failing.
 */
class GoldenSolveTest {
    data class Case(val file: String, val line: Int, val input: String, val method: String, val expected: String)

    private fun cases(): List<Case> {
        val dir = File(javaClass.getResource("/golden/solve")!!.toURI())
        return dir.listFiles { f -> f.name.endsWith(".tsv") }!!.sortedBy { it.name }.flatMap { f ->
            f.readLines(Charsets.UTF_8).mapIndexedNotNull { i, line ->
                if (line.isBlank() || line.startsWith("#")) return@mapIndexedNotNull null
                val p = line.split("\t")
                Case(f.name, i + 1, p[0], p[1], p.getOrElse(2) { "?" })
            }
        }
    }

    @Test fun goldenCases() {
        val all = cases()
        val regen = File("build/golden.regen").exists()
        val failures = ArrayList<String>()
        val actual = LinkedHashMap<String, MutableList<String>>()
        for (c in all) {
            val outcome = Solver.solution(c.input, null, Method.of(c.method.takeIf { it != "-" }))
            val got = answerText(outcome)
            actual.getOrPut(c.file) { ArrayList() } += "${c.input}\t${c.method}\t$got"
            if (got != c.expected) {
                failures += "${c.file}:${c.line} ${c.input} [${c.method}]: expected ${c.expected}, got $got" +
                    ((outcome as? Outcome.Unsupported)?.log?.let { " ($it)" } ?: "")
            }
            if (outcome is Outcome.Solved) checkSteps(c, outcome, failures)
        }
        if (regen) {
            val out = File("build/golden-actual").also { it.mkdirs() }
            actual.forEach { (f, rows) ->
                File(out, f).writeText("# input\tmethod\texpected\n" + rows.joinToString("\n") + "\n", Charsets.UTF_8)
            }
            return
        }
        assertTrue("${failures.size} of ${all.size} golden cases differ:\n" + failures.joinToString("\n"), failures.isEmpty())
        assertTrue("about 500 golden cases expected, found ${all.size}", all.size >= 500)
    }

    private fun checkSteps(c: Case, o: Outcome.Solved<Solution>, failures: MutableList<String>) {
        if (o.steps.isEmpty() || o.steps.last().transform != Transform.Conclude) failures += "${c.input}: the last step must conclude"
        for (s in o.steps) {
            for (lang in Lang.entries) {
                if (!MathText.has(s.explanation.key, lang)) failures += "${c.input}: missing ${lang.code} text for ${s.explanation.key}"
                val text = s.explanation.text(lang)
                if (Regex("[{][a-z0-9_]+[}]").containsMatchIn(text)) {
                    failures +=
                        "${c.input}: unfilled placeholder in ${s.explanation.key}: $text"
                }
            }
        }
    }

    companion object {
        fun answerText(o: Outcome<Solution>): String = when (o) {
            is Outcome.Unsupported -> "UNSUPPORTED " + o.reason.key
            is Outcome.Solved -> when (val a = o.value.answer) {
                is Statement.Solutions -> a.set.text()
                is Statement.Points -> when {
                    a.infinite -> "∞"
                    a.points.isEmpty() -> "∅"
                    else -> a.tuples()
                }
                else -> a.text()
            }
        }
    }

    /** Review round 3, m1: no Arabic letter (such as the joiner «و») in an English step or explanation of the goldens. */
    @Test fun englishStepsOfTheGoldensHaveNoArabic() {
        val arabic = Regex("[\u0600-\u06FF]")
        val leaks = ArrayList<String>()
        for (c in cases()) {
            val o = Solver.solution(c.input, null, Method.of(c.method.takeIf { it != "-" })) as? Outcome.Solved ?: continue
            for (s in o.steps) {
                for (text in listOf(s.explanation.text(Lang.EN), s.before.text(Lang.EN), s.after.text(Lang.EN))) {
                    if (arabic.containsMatchIn(text)) leaks += "${c.file}:${c.line} ${c.input} [${s.ruleId}]: $text"
                }
            }
        }
        assertTrue("${leaks.size} English texts contain Arabic:\n" + leaks.joinToString("\n"), leaks.isEmpty())
    }

    @Test fun everyBundleKeyHasBothLanguages() {
        val ar = MathText.keys(Lang.AR).filter { it.startsWith("solve.") }.toSet()
        val en = MathText.keys(Lang.EN).filter { it.startsWith("solve.") }.toSet()
        assertEquals("keys only in one language: " + ((ar - en) + (en - ar)), ar, en)
    }
}
