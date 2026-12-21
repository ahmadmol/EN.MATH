package com.ahmadmol.enmath.core.math.render

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.algebra.AlgebraSteps
import com.ahmadmol.enmath.core.math.calculus.GoldenCases
import com.ahmadmol.enmath.core.math.graph.FunctionStudy
import com.ahmadmol.enmath.core.math.graph.Study
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.solve.Method
import com.ahmadmol.enmath.core.math.steps.Outcome
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MJ-01 (review round 2): maths inside Arabic lines keeps its left-to-right order. Checked with the Unicode
 * Bidirectional Algorithm of `java.text.Bidi` ([BidiOracle]) on the review's examples and on every Arabic message
 * of the golden cases.
 */
class ArabicDisplayTest {
    private val l = Bidi.LRI
    private val p = Bidi.PDI

    /** The review's sentences, as the solver wrote them before the fix (no isolation). */
    private val reviewRaw = listOf(
        "والجذران −1 و 4",
        "هما −2 و −3",
        "نحسب المميز حيث a = 1 و b = −5 و c = 6: Δ = b² − 4ac = (−5)² − 4·1·6 = 1."
    )

    private val more = listOf(
        "أي x = 3 (جذر مضاعف)",
        "التابع الأسي متزايد تمامًا على ℝ: e^a = e^b ⇔ a = b.",
        "إذا كان x₁ = −2 فإن f′(x₁) = 0، و (g ∘ f)(x) = |x − 1| · 2.",
        "مجموعة الحلول ]−∞, 2[ ∪ ]3, +∞[ والمجموعة {1, 2}، والنقطة (2, −3).",
        "نرفض t = −4 لأن t = eˣ > 0، و α = −b/(2a) = 1 و β = −4.",
        "−3 هو الجذر."
    )

    @Test fun theOracleSeesTheBugsOfTheReview() {
        for (t in reviewRaw) assertTrue(t, BidiOracle.problems(t).isNotEmpty())
        // the isolation of round 1 put `(` inside the isolate: «(فعاضم رذجx = 3 (»
        assertTrue(BidiOracle.problems("أي ${l}x = 3 (${p}جذر مضاعف)").isNotEmpty())
        // a list isolated as one formula reads from left to right: «4 و −1» for a right-to-left reader
        assertTrue(BidiOracle.problems("والجذران $l−1 و 4$p").isNotEmpty())
        // a line that starts with maths is laid out left-to-right by a first-strong paragraph
        assertTrue(BidiOracle.problems("Δ = 0، فللمعادلة جذر مضاعف").isNotEmpty())
    }

    @Test fun isolationOfTheReviewExamples() {
        assertEquals("والجذران $l−1$p و $l${"4"}$p", Bidi.isolateMathInArabic("والجذران −1 و 4"))
        assertEquals("هما $l−2$p و $l−3$p", Bidi.isolateMathInArabic("هما −2 و −3"))
        assertEquals(
            "نحسب المميز حيث ${l}a = 1$p و ${l}b = −5$p و ${l}c = 6$p: ${l}Δ = b² − 4ac = (−5)² − 4·1·6 = 1$p.",
            Bidi.isolateMathInArabic(reviewRaw[2])
        )
        assertEquals("أي ${l}x = 3$p (جذر مضاعف)", Bidi.isolateMathInArabic("أي x = 3 (جذر مضاعف)"))
        assertEquals("${l}e^a = e^b ⇔ a = b$p", Bidi.isolateMathInArabic("على ℝ: e^a = e^b ⇔ a = b.").substringAfter(": ").dropLast(1))
    }

    @Test fun isolatedSentencesReadCorrectly() {
        for (t in reviewRaw + more) {
            val iso = Bidi.isolateMathInArabic(t)
            assertEquals(t, emptyList<String>(), BidiOracle.problems(iso))
            assertEquals("idempotent: $t", iso, Bidi.isolateMathInArabic(iso))
            assertEquals(t, Bidi.strip(iso))
        }
        assertEquals("x + 1 = 2", Bidi.isolateMathInArabic("x + 1 = 2"))
    }

    @Test fun solverStepsOfTheReview() {
        val outcomes = listOf(
            MathEngine.solve("x² − 3x − 4 > 0"),
            MathEngine.solve("x² − 5x + 6 = 0", method = Method.of("factoring")),
            MathEngine.solve("x² − 5x + 6 = 0"),
            MathEngine.solve("x² − 6x + 9 = 0"),
            MathEngine.derivative("x e^x"),
            MathEngine.study("x^3 − 3x")
        )
        val texts = outcomes.flatMap { arabic(it) }
        assertTrue(texts.size > 20)
        val bad = texts.flatMap { BidiOracle.problems(it) }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        // the roots −1 and 4 of x² − 3x − 4, each in its own isolate
        assertTrue(texts.any { it.contains("$l−1$p و $l${"4"}$p") })
    }

    @Test fun everyArabicMessageOfTheGoldenCasesReadsCorrectly() {
        val texts = goldenOutcomes().flatMap { arabic(it) }.distinct()
        assertTrue("${texts.size} texts", texts.size > 500)
        val bad = texts.flatMap { t -> BidiOracle.problems(t) + BidiOracle.problems(Bidi.isolateMathInArabic(t)) }.distinct()
        assertTrue("${bad.size} problems:\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    /** Arabic explanations as the engine gives them, and the step statements as `:app` shows them (isolated). */
    private fun arabic(o: Outcome<*>): List<String> = when (o) {
        is Outcome.Unsupported -> listOf(o.reason.text(Lang.AR))
        is Outcome.Solved<*> -> o.steps.flatMap { s ->
            listOf(
                s.explanation.text(Lang.AR),
                Bidi.isolateMathInArabic(s.before.text(Lang.AR)),
                Bidi.isolateMathInArabic(s.after.text(Lang.AR))
            )
        } + ((o.value as? Study)?.explanation()?.map { m: Message -> m.text(Lang.AR) } ?: emptyList())
    }

    private fun rows(dir: String): List<List<String>> = File("src/desktopTest/resources/golden/$dir").listFiles { f -> f.name.endsWith(".tsv") }!!
        .sortedBy { it.name }
        .flatMap { f -> f.readLines(Charsets.UTF_8).filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split('\t') } }

    private fun safely(call: () -> Outcome<*>): Outcome<*>? = try {
        call()
    } catch (_: Exception) {
        null
    }

    private fun goldenOutcomes(): List<Outcome<*>> {
        val out = ArrayList<Outcome<*>>()
        for (r in rows("solve")) {
            out += safely { MathEngine.solve(r[0], method = r[1].takeIf { it != "-" }?.let { Method.of(it) }) } ?: continue
        }
        for (r in rows("algebra")) {
            val values = r.getOrElse(2) { "" }.split(';').filter { it.contains('=') }.associate {
                val (k, v) = it.split('=', limit = 2)
                k.trim() to v.trim()
            }
            out += safely {
                when (r[0]) {
                    "simplify" -> AlgebraSteps.simplify(r[1])
                    "expand" -> AlgebraSteps.expand(r[1])
                    "factor" -> AlgebraSteps.factor(r[1])
                    "rationalize" -> AlgebraSteps.rationalize(r[1])
                    else -> AlgebraSteps.evaluate(r[1], values)
                }
            } ?: continue
        }
        for (f in GoldenCases.calculus) {
            val file = File("src/desktopTest/resources/golden/calculus/${f.name}")
            for (line in file.readLines(Charsets.UTF_8).filter { it.isNotBlank() && !it.startsWith("#") }) {
                out += safely { f.call(line.split('\t').take(f.inputs)) } ?: continue
            }
        }
        for (r in rows("graph").filter { it[0] != "function" }) {
            val on = r[1].takeIf { it != "-" && it.isNotEmpty() }?.split(",")?.let { it[0].trim() to it[1].trim() }
            out += safely { FunctionStudy.study(r[0], "x", on) } ?: continue
        }
        return out
    }
}
