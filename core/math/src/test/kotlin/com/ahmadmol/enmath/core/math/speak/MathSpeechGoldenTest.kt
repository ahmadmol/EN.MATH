package com.ahmadmol.enmath.core.math.speak

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.i18n.Lang
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MathSpeechGoldenTest {
    @Test fun examplesFromTheBrief() {
        assertEquals("x تربيع زائد ثلاثة x ناقص واحد", MathSpeech.speak("x² + 3x − 1", Lang.AR))
        assertEquals("x squared plus three x minus one", MathSpeech.speak("x² + 3x − 1", Lang.EN))
    }

    @Test fun exprAndTextAgreeOnCanonicalInput() {
        val e = MathEngine.expression("x² + 3x − 1")
        assertEquals(MathSpeech.speak("x² + 3x − 1", Lang.AR), MathSpeech.speak(e, Lang.AR))
    }

    @Test fun unreadableTextGivesNull() {
        assertNull(MathSpeech.speak("x + + )", Lang.EN))
    }

    @Test fun numberWords() {
        assertEquals("ألفان وستة وعشرون", NumberWords.of("2026", Lang.AR))
        assertEquals("two thousand twenty-six", NumberWords.of("2026", Lang.EN))
        assertEquals("ثلاثة فاصلة خمسة", NumberWords.of("3.5", Lang.AR))
        assertEquals("three point five", NumberWords.of("3.5", Lang.EN))
    }

    /** `golden/speak/speech.tsv`: input, Arabic, English. `GOLDEN_UPDATE=1` rewrites the expected columns. */
    @Test fun speechGolden() {
        val file = File("src/test/resources/golden/speak/speech.tsv")
        val update = System.getenv("GOLDEN_UPDATE") == "1"
        val out = ArrayList<String>()
        val failures = ArrayList<String>()
        for (line in file.readLines(Charsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                out += line
                continue
            }
            val cols = line.split('\t')
            val ar = MathSpeech.speak(cols[0], Lang.AR) ?: "<unreadable>"
            val en = MathSpeech.speak(cols[0], Lang.EN) ?: "<unreadable>"
            out += listOf(cols[0], ar, en).joinToString("\t")
            assertFalse("${cols[0]}: placeholder left", ar.contains('{') || en.contains('{'))
            assertTrue("${cols[0]}: Arabic speech must use Arabic words", ar.any { it in '\u0600'..'\u06FF' })
            if (!update && cols.drop(1) != listOf(ar, en)) failures += "${cols[0]}: expected ${cols.drop(1)} but was ${listOf(ar, en)}"
        }
        if (update) file.writeText(out.joinToString("\n") + "\n", Charsets.UTF_8)
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
