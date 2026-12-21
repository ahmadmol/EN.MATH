package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.math.MField
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The solver's steps come from the engine, with the stage's method, and every line typesets. */
class EngineSolveTest {
    private fun lin(vararg keys: String) = MField().apply { set(keys.toList()) }.lin()

    private fun Sol.check() = steps.forEach { s -> s.tex.forEach { x -> assertTrue(listOf("\\operatorname", "\\varnothing", "\\mathrm").none { it in x }, x) }; assertTrue(s.why.first.isNotBlank() && s.why.second.isNotBlank()) }

    @Test fun grade9FactorsTheTrinomial() {
        val sol = assertNotNull(engineSolution(lin("x", "pow", "2", "right", "−", "7", "x", "+", "1", "2", "=", "0"), bac = false, linear = false))
        assertEquals(listOf(3.0, 4.0), sol.roots)
        assertEquals("تحليل ثلاثي الحدود", sol.steps.first().rule.first)
        assertTrue(sol.steps.none { "Δ" in it.rule.first }, "Grade 9 never uses the discriminant")
        assertEquals("S=\\left\\{3,\\ 4\\right\\}", sol.answer)
        sol.check()
    }

    @Test fun baccalaureateUsesTheDiscriminant() {
        val sol = assertNotNull(engineSolution(lin("2", "x", "pow", "2", "right", "−", "5", "x", "+", "3", "=", "0"), bac = true, linear = false))
        assertEquals("المميّز Δ", sol.steps.first().rule.first)
        assertEquals(listOf(1.0, 1.5), sol.roots)
        assertEquals("S=\\left\\{1,\\ \\frac{3}{2}\\right\\}", sol.answer)
        sol.check()
    }

    @Test fun linearWithBracketsAndFractions() {
        val a = assertNotNull(engineSolution(lin("3", "par", "x", "−", "2", "right", "=", "2", "x", "+", "5"), bac = false, linear = true))
        assertEquals(listOf(11.0), a.roots)
        assertEquals("نشر الأقواس", a.steps.first().rule.first)
        val b = assertNotNull(engineSolution(lin("frac", "x", "right", "2", "right", "+", "1", "=", "4"), bac = false, linear = true))
        assertEquals(listOf(6.0), b.roots)
        a.check(); b.check()
    }

    @Test fun outsideTheGrade9BookFallsBackToTheSiteSolution() {
        // 2x² − 5x + 3 = 0 needs a method that is not in the Grade 9 book: the engine declines it for Grade 9
        assertNull(engineSolution("2x^(2)-5x+3=0", bac = false, linear = false))
        assertNull(engineSolution(lin("sin", "x", "=", "frac", "x", "right", "2"), bac = true, linear = false))
    }

    @Test fun coefficientsBecomeEngineText() {
        assertEquals("2x^2-5x+3=0", linOf(2.0, -5.0, 3.0))
        assertEquals("x^2-4=0", linOf(1.0, 0.0, -4.0))
        assertEquals("-x^2+x=0", linOf(-1.0, 1.0, 0.0))
        assertEquals("3x-6=0", linOf(0.0, 3.0, -6.0))
        assertNotNull(engineSolution(linOf(1.0, 0.0, -4.0), bac = true, linear = false))
    }

    @Test fun englishTextFollowsTheLanguage() {
        val was = EM.st.lang
        try {
            EM.st.lang = "en"
            val sol = assertNotNull(engineSolution("x^2-7x+12=0", bac = false, linear = false))
            assertTrue(sol.steps.any { "\\text{or}" in it.tex.first() })
        } finally { EM.st.lang = was }
    }
}

/** The Grade 9 default equation is one the engine solves with the Grade 9 method. */
class DefaultEquationTest {
    @Test fun grade9DefaultIsSolvedByTheEngine() {
        val sol = assertNotNull(engineSolution(linOf(1.0, -7.0, 12.0), bac = false, linear = false))
        assertEquals(listOf(3.0, 4.0), sol.roots)
        assertNotNull(engineSolution(linOf(2.0, -5.0, 3.0), bac = true, linear = false))
    }
}
