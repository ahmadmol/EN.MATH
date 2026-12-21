package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.render.LinearText
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Data-driven golden cases of the algebra steps: `src/desktopTest/resources/golden/algebra/<area>.tsv`.
 * Columns: op, input, args (`x=2; y=−1` for evaluate), result (or `UNSUPPORTED <key>`), excluded values, the rule
 * ids of the steps. `tools/oracle/algebra_check.py` reads the shown input, result and excluded values with SymPy.
 * Run with the environment variable `GOLDEN_UPDATE=1` to rewrite the expected columns (then review the diff and
 * run the oracle); a step review is written to `build/golden-review/`.
 */
class AlgebraGoldenTest {
    private val update = System.getenv("GOLDEN_UPDATE") == "1"
    private val dir = File("src/desktopTest/resources/golden/algebra")

    @Test fun arithmetic() = check("arithmetic.tsv")

    @Test fun fractions() = check("fractions.tsv")

    @Test fun powers() = check("powers.tsv")

    @Test fun radicals() = check("radicals.tsv")

    @Test fun rationalize() = check("rationalize.tsv")

    @Test fun expand() = check("expand.tsv")

    @Test fun factor() = check("factor.tsv")

    @Test fun rational() = check("rational.tsv")

    @Test fun evaluate() = check("evaluate.tsv")

    private fun values(args: String): Map<String, String> = args.split(';').map { it.trim() }.filter { it.isNotEmpty() }.associate {
        val (k, v) = it.split('=', limit = 2)
        k.trim() to v.trim()
    }

    private fun solve(op: String, input: String, args: String): Outcome<Expr> = when (op) {
        "simplify" -> AlgebraSteps.simplify(input)
        "expand" -> AlgebraSteps.expand(input)
        "factor" -> AlgebraSteps.factor(input)
        "rationalize" -> AlgebraSteps.rationalize(input)
        "evaluate" -> AlgebraSteps.evaluate(input, values(args))
        else -> error("unknown op $op")
    }

    private fun describe(o: Outcome<Expr>): List<String> = when (o) {
        is Outcome.Unsupported -> listOf("UNSUPPORTED " + o.reason.key, "", "")
        is Outcome.Solved -> listOf(
            LinearText.of(o.value),
            AlgebraSteps.excludedValues(o).joinToString(", ") { LinearText.of(it) },
            o.steps.joinToString(",") { it.ruleId }
        )
    }

    /** Problems with the step list itself: broken chain, a step that shows no change, a missing translation. */
    private fun stepProblems(o: Outcome<Expr>): List<String> {
        if (o is Outcome.Unsupported) {
            return listOfNotNull(
                if (MathText.has(o.reason.key, Lang.AR) &&
                    MathText.has(o.reason.key, Lang.EN)
                ) {
                    null
                } else {
                    "no text for ${o.reason.key}"
                }
            )
        }
        o as Outcome.Solved
        val out = ArrayList<String>()
        var last: Expr? = null
        for (s in o.steps) {
            for (lang in Lang.entries) {
                if (!MathText.has(s.explanation.key, lang)) out += "no $lang text for ${s.explanation.key}"
                if (s.explanation.text(lang).contains('{')) out += "unfilled placeholder in ${s.explanation.key}"
            }
            val b = (s.before as? Statement.Expression)?.expr ?: continue
            val a = (s.after as? Statement.Expression)?.expr ?: continue
            if (last != null && last != b) out += "steps are not connected before ${s.ruleId}"
            if (LinearText.of(a) == LinearText.of(b)) out += "step ${s.ruleId} shows no change"
            last = a
        }
        if (last != null && last != o.value) out += "the value is not the last step"
        return out
    }

    private fun review(input: String, args: String, o: Outcome<Expr>): String = buildString {
        append("## ").append(input).append(if (args.isEmpty()) "" else "   [$args]").append('\n')
        when (o) {
            is Outcome.Unsupported -> append("   UNSUPPORTED ").append(o.reason.text(Lang.EN)).append(" | ").append(o.log).append('\n')
            is Outcome.Solved -> {
                for (s in o.steps) {
                    append("   ").append(stmt(s.before)).append("  →  ").append(stmt(s.after)).append('\n')
                    append(
                        "      ["
                    ).append(
                        s.ruleId
                    ).append("] ").append(s.explanation.text(Lang.AR)).append(" | ").append(s.explanation.text(Lang.EN)).append('\n')
                }
                append("   = ").append(LinearText.of(o.value)).append('\n')
            }
        }
    }

    private fun stmt(s: Statement): String = when (s) {
        is Statement.Expression -> LinearText.of(s.expr)
        else -> s.text()
    }

    private fun check(name: String) {
        val file = File(dir, name)
        val out = ArrayList<String>()
        val failures = ArrayList<String>()
        val notes = StringBuilder()
        var cases = 0
        for (line in file.readLines(Charsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                out += line
                continue
            }
            val cols = line.split('\t')
            val (op, input) = cols
            val args = cols.getOrElse(2) { "" }
            val o = solve(op, input, args)
            cases++
            val actual = describe(o)
            stepProblems(o).forEach { failures += "$name: $input: $it" }
            if (update) {
                out += (listOf(op, input, args) + actual).joinToString("\t")
                notes.append(review(input, args, o))
            } else {
                val expected = (cols.drop(3) + List(3) { "" }).take(3)
                for (i in 0..2) {
                    if (expected[i] !=
                        actual[i]
                    ) {
                        failures += "$name: $input: column ${i + 4} expected «${expected[i]}» but was «${actual[i]}»"
                    }
                }
            }
        }
        if (update) {
            file.writeText(out.joinToString("\n") + "\n", Charsets.UTF_8)
            File("build/golden-review").mkdirs()
            File("build/golden-review/$name.md").writeText(notes.toString(), Charsets.UTF_8)
        }
        assertTrue("$name has no cases", cases > 0)
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
