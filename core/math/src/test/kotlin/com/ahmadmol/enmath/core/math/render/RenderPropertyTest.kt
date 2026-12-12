package com.ahmadmol.enmath.core.math.render

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.speak.MathSpeech
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property tests of the printers and speech, 1,000 cases each. */
class RenderPropertyTest {
    private val n = 1000

    private fun atom(r: Random): String = when (r.nextInt(6)) {
        0 -> r.nextInt(1, 20).toString()
        1 -> "x"
        2 -> "${r.nextInt(2, 9)}x"
        3 -> "x²"
        4 -> "√${r.nextInt(2, 30)}"
        else -> "y"
    }

    private fun expr(r: Random, depth: Int): String {
        if (depth == 0) return atom(r)
        val a = expr(r, depth - 1)
        val b = expr(r, depth - 1)
        return when (r.nextInt(7)) {
            0 -> "$a + $b"
            1 -> "$a − $b"
            2 -> "($a)($b)"
            3 -> "($a)/($b)"
            4 -> "($a)²"
            5 -> "√($a)"
            else -> "−($a)"
        }
    }

    @Test fun oneLineTextOfAnExpressionReadsBackEqual() {
        val r = Random(31)
        repeat(n) {
            val text = expr(r, r.nextInt(1, 4))
            val e = MathEngine.expression(text)
            val shown = LinearText.of(e)
            val back = MathEngine.expression(shown)
            assertTrue("$text → $shown", Equivalence.check(e, back).isEquivalent)
        }
    }

    @Test fun oneLineTextOfTheParsedInputKeepsTheSameLayout() {
        val r = Random(32)
        repeat(n) {
            val text = expr(r, r.nextInt(1, 4))
            val layout = MathLayouts.fromNode(MathEngine.parseNode(text))
            assertEquals(text, layout, MathLayouts.fromNode(MathEngine.parseNode(LinearText.of(layout))))
        }
    }

    @Test fun speechIsCompleteInBothLanguages() {
        val r = Random(33)
        repeat(n) {
            val text = expr(r, r.nextInt(1, 4))
            for (lang in Lang.entries) {
                val s = MathSpeech.speak(text, lang) ?: error("$text unreadable")
                assertFalse("$text: $s", s.isBlank() || s.contains('{') || s.contains('√') || s.contains('²'))
            }
            assertTrue(text, MathSpeech.speak(text, Lang.AR)!!.any { it in '\u0600'..'\u06FF' })
        }
    }

    @Test fun latexHasBalancedBraces() {
        val r = Random(34)
        repeat(n) {
            val text = expr(r, r.nextInt(1, 4))
            val latex = Latex.of(MathEngine.parseNode(text))
            var depth = 0
            for (c in latex) {
                if (c == '{') depth++
                if (c == '}') depth--
                assertTrue("$text: $latex", depth >= 0)
            }
            assertEquals("$text: $latex", 0, depth)
        }
    }
}
