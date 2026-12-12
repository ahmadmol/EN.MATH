package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.render.Bidi
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** How the solutions read (E03 Math LXD review): one `S` row, textbook wording, English without Arabic. */
class SolvePresentationTest {
    init {
        SolveChecks.ensure()
    }

    private fun steps(t: String, method: String? = null): List<Step> {
        val o = MathEngine.solve(t, method = Method.of(method))
        assertTrue("$t: $o", o is Outcome.Solved)
        return (o as Outcome.Solved).steps
    }

    private fun isAnswer(s: Statement) = (s is Statement.Solutions && s.role == SetRole.SOLUTIONS) || s is Statement.Points

    private val arabic = Regex("[؀-ۿ]")

    private val problems = listOf(
        "3x - 7 = 2x + 5", "4x - 2 = 4x + 1", "4x - 2 = 4x - 2", "x/3 - 1 <= (x + 2)/2", "x^2 - 6x + 9 = 0",
        "x^3 - 4x = 0", "1/x + 1/(x - 2) = 0", "x/(x - 2) - 2/(x + 2) = 8/(x^2 - 4)", "(2x - 1)/(x + 3) >= 0",
        "x^2 - 3x - 4 > 0", "ln(x - 1) < 0", "e^x > 2", "e^(2x) + e^x - 6 = 0", "ln(x^2 - 1) = ln(x + 1)",
        "x^4 - x^2 - 12 = 0", "|x + 1| < 4", "3x + 2y = 7; 5x - 3y = -1", "x + y + z = 6; x - y + z = 2; 2x + y - z = 1"
    )

    @Test fun exactlyOneSolutionSetRowAtTheEnd() {
        for (p in problems) {
            val s = steps(p)
            assertEquals(p, 1, s.count { isAnswer(it.after) })
            assertTrue(p, isAnswer(s.last().after))
            assertFalse(p, s.any { it.before.text() == it.after.text() })
        }
    }

    @Test fun englishColumnHasNoArabic() {
        for (p in problems) {
            for (s in steps(p)) {
                val en = s.explanation.text(Lang.EN) + s.before.text(Lang.EN) + s.after.text(Lang.EN)
                assertFalse("$p: $en", arabic.containsMatchIn(en))
            }
        }
    }

    @Test fun textbookWording() {
        assertTrue(steps("x^2 - 6x + 9 = 0", "discriminant").any { "جذر مضاعف" in it.explanation.text(Lang.AR) })
        assertTrue(steps("4x - 2 = 4x + 1").last().explanation.text(Lang.AR).contains("مستحيلة الحل"))
        assertTrue(Bidi.strip(steps("4x - 2 = 4x - 2").last().explanation.text(Lang.AR)).contains("محققة أيًّا كان x"))
        val log = steps("ln(x - 1) < 0")
        assertTrue(log.any { it.after.text().startsWith("D = ") })
        assertTrue(log.any { "متزايد تمامًا" in it.explanation.text(Lang.AR) })
    }

    @Test fun linearShowsTheTransposition() {
        val s = steps("3x - 7 = 2x + 5")
        assertEquals("3x − 7 = 2x + 5", s.first().before.text())
        assertEquals("3x − 2x = 5 + 7", s.first().after.text())
    }

    @Test fun inequalityShowsRootsAndSignTable() {
        val s = steps("(2x - 1)/(x + 3) >= 0")
        assertTrue(s.any { it.ruleId == "inequality.root" })
        assertTrue(s.any { it.ruleId == "inequality.forbidden" })
        assertTrue(s.any { it.after is Statement.Table })
    }

    @Test fun systemsUseEliminationWithoutUnitCoefficientAndOneRowOperationPerStep() {
        assertTrue(steps("3x + 2y = 7; 5x - 3y = -1").any { it.ruleId == "system.multiply" })
        assertTrue(steps("x + y = 5; 2x - y = 1").any { it.ruleId == "system.isolate" })
        val three = steps("x + y + z = 6; x - y + z = 2; 2x + y - z = 1")
        assertTrue(three.any { it.ruleId == "system.subtract" })
        assertTrue(three.any { it.ruleId == "system.back_substitute_eq" })
    }

    @Test fun signTableCheckerRejectsAWrongSign() {
        val s = steps("(x - 1)(x + 2) <= 0").first { it.after is Statement.Table }
        val table = s.after as Statement.Table
        val last = table.rows.last()
        val wrong = table.copy(
            rows =
            table.rows.dropLast(1) + last.copy(
                cells = last.cells.map {
                    if (it == "+") {
                        "−"
                    } else if (it == "−") {
                        "+"
                    } else {
                        it
                    }
                }
            )
        )
        assertNotNull(StepVerifier.verify(Step(s.ruleId, s.before, wrong, Message(s.explanation.key), s.transform)))
    }
}
