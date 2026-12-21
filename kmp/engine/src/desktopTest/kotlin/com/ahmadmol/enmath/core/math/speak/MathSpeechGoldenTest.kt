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

    /** MJ-12: each pair is shown differently, so it must sound different, in both languages. */
    @Test fun lookAlikesSoundDifferent() {
        val pairs = listOf(
            "|x − 1|" to "|x| − 1", "e^(x + 1)" to "e^x + 1", "ln(x + 1)" to "ln x + 1", "√(x + 1)" to "√x + 1",
            "1/(2x)" to "1/2 x", "sin(x + 1)" to "sin x + 1", "f(x + 1)" to "f(x) + 1", "(x + 1)/(x − 1) + 2" to "(x + 1)/(x − 1 + 2)",
            "uₙ₊₁" to "uₙ + 1", "|x − 1| + 2" to "|x − 1 + 2|", "e^(2x) − 1" to "e^(2x − 1)"
        )
        for (lang in Lang.entries) {
            for ((a, b) in pairs) {
                val sa = MathSpeech.speak(a, lang)
                val sb = MathSpeech.speak(b, lang)
                assertTrue("$a / $b", sa != null && sb != null && sa != sb)
            }
        }
    }

    /** mn-20: the notation of the explanations is read, not left null or spelt letter by letter. */
    @Test fun explanationNotationIsSpoken() {
        for (t in listOf(
            "f′(x) = 2x",
            "f″(x)",
            "x₁ + x₂",
            "uₙ₊₁",
            "lim_(x→0) sin x / x",
            "lim x→+∞ e^(−x)",
            "∫₀² (2x + 1) dx",
            "∫_(−1)^1 x dx"
        )) {
            for (lang in Lang.entries) {
                val s = MathSpeech.speak(t, lang)
                assertTrue("$t: $s", s != null && !s.contains("l i m") && !s.contains('∫') && !s.contains('′'))
            }
        }
        assertEquals(
            "النهاية عندما يسعى x إلى صفر من اليسار لـ الكسر واحد على x، انتهت النهاية",
            MathSpeech.speak("lim_(x→0⁻) 1/x", Lang.AR)
        )
    }

    /** mn-20: «على اثنين»، «يساوي صفرًا»، «يساوي واحدًا وعشرين»، «من اثنين وثلاثة». */
    @Test fun arabicNumbersAreDeclined() {
        assertEquals("اثنين", NumberWords.of("2", Lang.AR, NumberCase.GENITIVE))
        assertEquals("صفرًا", NumberWords.of("0", Lang.AR, NumberCase.ACCUSATIVE))
        assertEquals("واحدًا وعشرين", NumberWords.of("21", Lang.AR, NumberCase.ACCUSATIVE))
        assertEquals("ألفًا وخمسمئة", NumberWords.of("1500", Lang.AR, NumberCase.ACCUSATIVE))
        assertEquals("مئة ألف", NumberWords.of("100000", Lang.AR, NumberCase.ACCUSATIVE))
        assertEquals("اثني عشر", NumberWords.of("12", Lang.AR, NumberCase.GENITIVE))
        assertEquals("مئة وواحدًا", NumberWords.of("101", Lang.AR, NumberCase.ACCUSATIVE))
        assertEquals("اثنين فاصلة خمسة", NumberWords.of("2.5", Lang.AR, NumberCase.ACCUSATIVE))
        assertEquals("two", NumberWords.of("2", Lang.EN, NumberCase.GENITIVE))
        assertEquals("الكسر واحد على اثنين", MathSpeech.speak("1/2", Lang.AR))
        assertEquals("x يساوي صفرًا", MathSpeech.speak("x = 0", Lang.AR))
        assertEquals("المجموعة المؤلفة من اثنين وثلاثة", MathSpeech.speak("{2, 3}", Lang.AR))
    }

    /** `golden/speak/speech.tsv`: input, Arabic, English. `GOLDEN_UPDATE=1` rewrites the expected columns. */
    @Test fun speechGolden() {
        val file = File("src/desktopTest/resources/golden/speak/speech.tsv")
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
