package com.ahmadmol.enmath.core.math.parse

import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** `ln(x)^2` reads `(ln x)²` but may be meant as `ln(x²)`: flagged like `1/2x` (review round 2, mn-25). */
class LogPowerWarningTest {
    private fun warnings(s: String) = (MathParser().parse(s) as ParseResult.Ok).warnings.map { it.first }

    @Test fun powerOfABracketedLogarithmIsFlagged() {
        for (s in listOf("ln(x)^2", "ln(x)²", "ln(x)^2 - ln(x) - 2 = 0", "log(x)^3")) {
            assertEquals(s, listOf(ParseWarning.LOG_POWER), warnings(s))
        }
        for (lang in Lang.entries) assertTrue(MathText.has(ParseWarning.LOG_POWER.key, lang))
    }

    @Test fun unambiguousWritingsAreNotFlagged() {
        for (s in listOf("(ln(x))^2", "(ln x)^2", "ln(x^2)", "ln²(x)", "sin(x)^2", "e^(2x)", "ln(x) + 2")) {
            assertEquals(s, emptyList<ParseWarning>(), warnings(s))
        }
    }

    @Test fun aFlaggedAnswerIsSentBackForClarification() {
        assertEquals(GradeVerdict.CLARIFY, Grader.check(AnswerSpec.Expression("(ln(x))^2"), "ln(x)^2").verdict)
    }
}
