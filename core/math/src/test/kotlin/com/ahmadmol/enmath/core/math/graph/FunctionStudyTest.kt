package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.steps.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FunctionStudyTest {
    private fun study(text: String, on: Pair<String, String>? = null) = (FunctionStudy.study(text, interval = on) as Outcome.Solved).value

    @Test fun graphKeysExistInBothLanguages() {
        val en = MathText.keys(Lang.EN).filter { it.startsWith("graph.") }.toSet()
        val ar = MathText.keys(Lang.AR).filter { it.startsWith("graph.") }.toSet()
        assertTrue(en.isNotEmpty())
        assertEquals(en, ar)
    }

    @Test fun explanationIsFullyResolved() {
        for (f in listOf("(x^2 - 1)/(x - 2)", "x e^(-x)", "ln(x)/x", "sqrt(4 - x^2)", "x^3 - 3x + 1")) {
            val lines = study(f).explanation()
            assertTrue(lines.any { it.key == "graph.domain" })
            for (m in lines) {
                for (lang in Lang.entries) {
                    assertTrue("${m.key} missing in $lang", MathText.has(m.key, lang))
                    assertFalse("${m.key}: unresolved placeholder", m.text(lang).contains("{"))
                }
            }
        }
        val ar = study("(x^2 - 1)/(x - 2)").explanation().map { it.text(Lang.AR) }
        assertTrue(ar.any { it.contains("مقارب شاقولي") && it.contains("x = 2") })
        assertTrue(ar.any { it.contains("مقارب مائل") })
    }

    /** LXD review M6: f′ as the book writes it, and where its sign comes from. */
    @Test fun derivativeIsShownInBookFormWithItsSign() {
        fun lines(f: String) = study(f).explanation().map { it.text(Lang.EN) }
        val cubic = lines("x^3 - 3*x + 2")
        assertTrue(cubic.toString(), cubic.contains("The derivative: f′(x) = 3(x + 1)(x − 1)"))
        assertTrue(cubic.toString(), cubic.contains("The sign of f′(x) is the sign of (x + 1)(x − 1), because 3 > 0 on D."))
        val rational = lines("(x^2 - 1)/(x - 2)")
        assertTrue(rational.toString(), rational.contains("The derivative: f′(x) = (x² − 4x + 1)/(x − 2)²"))
        assertTrue(rational.toString(), rational.any { it.startsWith("The sign of f′(x) is the sign of x² − 4x + 1") })
    }

    @Test fun approximateValuesAreLabelled() {
        val s = study("x^3 - 3x + 1")
        assertTrue(s.approximate)
        assertTrue(s.explanation().any { it.key == "graph.approximate" })
        assertFalse(study("x^3 - 3x").approximate)
    }

    @Test fun unsupportedCarriesKeyAndArguments() {
        val r = FunctionStudy.study("x + a + b") as Outcome.Unsupported
        assertEquals("graph.unsupported.parameters", r.reason.key)
        assertEquals("a, b", r.reason.args["names"])
        assertEquals("graph.unsupported.periodic_needs_interval", (FunctionStudy.study("tan(x)") as Outcome.Unsupported).reason.key)
    }

    @Test fun sampleUsesTheStudyBreaks() {
        val vp = Viewport(-10.0, 10.0, -10.0, 10.0)
        assertEquals(2, GraphSampler.sample(study("(x^2 - 1)/(x - 2)"), vp).segments.size)
        val tan = study("tan(x)", "−3π" to "3π")
        val plot = GraphSampler.sample(tan, vp)
        // Poles at ±π/2, ±3π/2, ±5π/2 inside [−10, 10]: seven branches.
        assertEquals(7, plot.segments.size)
        assertTrue(plot.pointCount <= SamplingOptions().maxPoints)
    }

    @Test fun pointCapIsRespected() {
        val plot = GraphSampler.sample(study("sin(x)", "0" to "2π"), Viewport(-10.0, 10.0, -2.0, 2.0), SamplingOptions(maxPoints = 50))
        // Refinement stops at the cap; the 271 points of the initial grid are always kept.
        assertTrue(plot.capped)
        assertTrue(plot.pointCount <= 50 + 271)
    }
}
