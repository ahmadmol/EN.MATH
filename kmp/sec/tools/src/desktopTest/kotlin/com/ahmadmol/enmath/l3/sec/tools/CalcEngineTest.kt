package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.core.math.calculator.CalcErrorCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The calculator's values, exact forms and errors come from the engine. */
class CalcEngineTest {
    private fun out(vararg t: String, deg: Boolean = true) = calcOut(t.toList(), deg, bac = false)

    @Test fun exactForms() {
        assertEquals("\\frac{3}{8}", out("3", "/", "8").exact)
        assertEquals("2\\sqrt{2}", out("sqrt(", "8").exact)
        assertEquals("\\frac{11}{12}", out("2", "/", "3", "+", "1", "/", "4").exact)
        assertEquals("\\frac{1}{2}", out("sin(", "3", "0").exact, "sin 30° in degrees")
        assertEquals(0.375, out("3", "/", "8").v)
    }

    @Test fun aDecimalThatIsExactShowsOnce() {
        assertNull(out("0", ".", "1", "+", "0", ".", "2").exact)
        assertEquals(0.3, out("0", ".", "1", "+", "0", ".", "2").v, 1e-15)
        assertNull(out("3", "^2").exact)
    }

    @Test fun percentAndOpenBrackets() {
        assertEquals(0.5, out("5", "0", "%").v)
        assertEquals(10.0, out("5", "0", "%", "*", "2", "0").v, 1e-12)
        assertEquals(10.0, out("2", "*", "(", "3", "+", "2").v, 1e-12, "an open bracket closes itself")
    }

    @Test fun errorsSayWhy() {
        assertTrue(out("1", "/", "0").v.isInfinite())
        val neg = out("sqrt(", "-", "4")
        assertEquals(CalcErrorCode.SQRT_OF_NEGATIVE, neg.code)
        assertTrue(neg.v.isNaN())
        assertTrue(neg.err!!.first.isNotBlank() && "الموضع" !in neg.err!!.first && "position" !in neg.err!!.second.lowercase(), neg.err.toString())
        assertEquals(CalcErrorCode.TAN_UNDEFINED, out("tan(", "9", "0").code)
        assertEquals(CalcErrorCode.SYNTAX, out("2", "*").code)
    }

    @Test fun radians() {
        assertEquals(0.0, out("sin(", "pi", deg = false).v, 1e-12)
    }
}
