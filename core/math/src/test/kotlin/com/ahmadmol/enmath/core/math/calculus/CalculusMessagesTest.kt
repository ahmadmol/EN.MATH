package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every message produced on the golden inputs (step explanations and unsupported reasons) exists in Arabic and in
 * English, with no placeholder left unfilled, and every `calc.` key of the bundle has its translation.
 */
class CalculusMessagesTest {
    @Test fun everyMessageIsTranslated() {
        val problems = sortedSetOf<String>()
        val seen = sortedMapOf<String, Set<String>>()
        for (f in GoldenCases.calculus) {
            for (c in Golden.cases("calculus", f.name)) {
                val messages = when (val o = f.call(c.columns.take(f.inputs))) {
                    is Outcome.Solved -> o.steps.map { it.explanation }
                    is Outcome.Unsupported -> listOf(o.reason)
                }
                for (m in messages) {
                    seen[m.key] = m.args.keys
                    for (lang in Lang.entries) {
                        if (!MathText.has(m.key, lang)) {
                            problems += "${m.key} missing in ${lang.code} (args ${m.args.keys})"
                        } else if (Regex("\\{\\w+}").containsMatchIn(m.text(lang))) {
                            problems +=
                                "${m.key} (${lang.code}) leaves a placeholder: ${m.text(lang)}"
                        }
                    }
                }
            }
        }
        for (k in MathText.keys(Lang.EN).filter { it.startsWith("calc.") }) if (!MathText.has(k, Lang.AR)) problems += "$k missing in ar"
        for (k in MathText.keys(Lang.AR).filter { it.startsWith("calc.") }) if (!MathText.has(k, Lang.EN)) problems += "$k missing in en"
        File("build/calc-messages.txt").writeText(seen.entries.joinToString("\n") { "${it.key} ${it.value}" })
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
