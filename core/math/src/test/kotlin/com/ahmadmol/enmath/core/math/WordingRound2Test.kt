package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.render.Bidi
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.solve.Solution
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Wording fixes of review round 2: mn-06, mn-18, mn-19, mn-21. */
class WordingRound2Test {
    private fun last(problem: String, lang: Lang): String {
        val o = MathEngine.solve(problem) as Outcome.Solved<Solution>
        return Bidi.strip(o.steps.last { it.explanation.key != "solve.check" }.explanation.text(lang))
    }

    /** mn-06: no «و 0 ≤ 0» sentence, and an always-true inequality ends with its conclusion. */
    @Test fun noSolutionAndAlwaysTrueSentences() {
        val exp = last("e^x < 0", Lang.AR)
        assertFalse(exp, exp.contains("0 ≤ 0"))
        assertTrue(exp, exp.contains("فلا يوجد عدد x يحقق"))
        val abs = last("|2x + 1| > −1", Lang.AR)
        assertTrue(abs, abs.contains("كل عدد حقيقي x يحقق |2x + 1| > −1"))
        assertTrue(last("|2x + 1| > −1", Lang.EN).contains("every real number x satisfies"))
        assertTrue(last("|x − 3| < −2", Lang.AR).contains("فلا يوجد عدد x يحقق"))
        assertTrue(last("|x − 3| ≥ 0", Lang.AR).contains("كل عدد حقيقي x يحقق"))
        assertTrue(last("e^x > −1", Lang.AR).contains("كل عدد حقيقي x يحقق"))
        val answer = (MathEngine.solve("|2x + 1| > −1") as Outcome.Solved<Solution>).value.answer
        assertEquals(RealSet.All, (answer as Statement.Solutions).set)
    }

    /** mn-21: «1 decimal place», «2 decimal places». */
    @Test fun decimalPlacesPlural() {
        assertTrue(FormPolicy.Decimal(1).message().text(Lang.EN).endsWith("1 decimal place."))
        assertTrue(FormPolicy.Decimal(2).message().text(Lang.EN).endsWith("2 decimal places."))
        assertFalse(FormPolicy.Decimal(3).message().text(Lang.EN).contains("(s)"))
    }

    /** mn-19: parse messages isolate the position and the quoted symbol. */
    @Test fun parseMessagesAreIsolated() {
        val failed = MathEngine.parse("x + @") as ParseResult.Failed
        val ar = failed.error.message(Lang.AR)
        assertTrue(ar, ar.contains("«${Bidi.LRI}@${Bidi.PDI}»") && ar.contains("${Bidi.LRI}5${Bidi.PDI}"))
        for (k in listOf("parse.warn.implicit_after_division", "parse.warn.root_before_product", "parse.warn.exponent_before_product")) {
            val t = MathText.format(k, Lang.AR)
            assertTrue(k, t.contains(Bidi.LRI) && !t.contains('‎'))
        }
    }

    /** mn-18: one word for each term across the bundles. */
    @Test fun terminologyIsConsistent() {
        for (k in MathText.keys(Lang.AR)) {
            val t = MathText.format(k, Lang.AR)
            assertFalse("$k: المتغير", t.contains("المتغير") || t.contains("للمتغير"))
            assertFalse("$k: النيبيري", t.contains("النيبيري"))
            assertFalse("$k: لا نهائي", t.contains("لا نهائي"))
            assertFalse("$k: المضبوطة", t.contains("المضبوطة"))
        }
    }
}
