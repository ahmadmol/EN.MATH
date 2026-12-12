package com.ahmadmol.enmath.core.math.calculator

import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.parse.ParseErrorCode
import com.ahmadmol.enmath.core.model.StudyStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorTest {
    private val deg = CalculatorSettings()
    private val rad = CalculatorSettings(angleUnit = AngleUnit.RAD)

    private fun value(text: String, s: CalculatorSettings = deg) = Calculator.evaluate(text, s) as CalcResult.Value
    private fun error(text: String, s: CalculatorSettings = deg) = Calculator.evaluate(text, s) as CalcResult.Error

    @Test fun stageDefaults() {
        assertEquals(AngleUnit.DEG, CalculatorSettings.forStage(StudyStage.G9).angleUnit)
        assertEquals(AngleUnit.RAD, CalculatorSettings.forStage(StudyStage.BAC).angleUnit)
    }

    @Test fun exactAndDecimalToggle() {
        val v = value("√8")
        assertEquals("2√2", v.display(DisplayMode.EXACT))
        assertEquals("2.8284271247", v.display(DisplayMode.DECIMAL))
        assertEquals(DisplayMode.DECIMAL, v.toggled(DisplayMode.EXACT))
        assertEquals(DisplayMode.EXACT, v.toggled(DisplayMode.DECIMAL))
        assertFalse(v.isApproximate(DisplayMode.EXACT))
        assertTrue(v.isApproximate(DisplayMode.DECIMAL))
        val n = value("2 + 3")
        assertNull(n.toggled(DisplayMode.EXACT))
        assertFalse(n.isApproximate(DisplayMode.DECIMAL))
    }

    @Test fun noBinaryFloatArtefacts() {
        assertEquals("0.3", value("0.1 + 0.2").display(DisplayMode.DECIMAL))
        assertEquals("0.3", value("0.1 + 0.2").display(DisplayMode.EXACT))
        assertEquals("1.21", value("1.1 × 1.1").decimalText)
        assertEquals("0", value("0.1 + 0.2 − 0.3").decimalText)
        assertEquals(0, value("0.1 × 3").decimal.compareTo(java.math.BigDecimal("0.3")))
    }

    @Test fun decimalInputKeepsDecimalExactText() {
        assertEquals("4.6", value("1.2 + 3.45 − 0.05").exactText)
        assertEquals("5/6", value("1/3 + 0.5").exactText)
        assertEquals("23/5", value("23/5").exactText)
    }

    @Test fun degreesAndRadians() {
        assertEquals("1/2", value("sin 30°").display(DisplayMode.EXACT))
        assertEquals("1/2", value("sin(30)").display(DisplayMode.EXACT))
        assertEquals("1/2", value("sin(π/6)", rad).display(DisplayMode.EXACT))
        assertEquals("1/2", value("sin(30°)", rad).display(DisplayMode.EXACT))
        assertEquals("30°", value("asin(1/2)").display(DisplayMode.EXACT))
        assertEquals("π/6", value("asin(1/2)", rad).display(DisplayMode.EXACT))
        assertEquals("17.4576031237°", value("asin(0.3)").display(DisplayMode.EXACT))
        assertTrue(value("asin(0.3)").isApproximate(DisplayMode.EXACT))
    }

    @Test fun fixedDecimals() {
        val s = CalculatorSettings(decimals = 3, fixed = true)
        assertEquals("2.500", value("5/2", s).decimalText)
        assertEquals("0.000", value("0", s).decimalText)
        assertEquals("1.000 × 10²⁰", value("10^20", s).decimalText)
    }

    @Test fun errorsArePositionedAndLocalized() {
        val e = error("2 + 1/(3 − 3)")
        assertEquals(CalcErrorCode.DIVISION_BY_ZERO, e.code)
        assertEquals(6, e.start)
        assertTrue(e.text(Lang.AR).contains("القسمة على صفر"))
        assertTrue(e.text(Lang.AR).contains("7"))
        assertTrue(e.text(Lang.EN).contains("Division by zero"))
        val t = error("tan 90°")
        assertEquals(CalcErrorCode.TAN_UNDEFINED, t.code)
        assertTrue(t.text(Lang.EN), t.text(Lang.EN).contains("90°"))
        val s = error("2*(3+")
        assertEquals(CalcErrorCode.SYNTAX, s.code)
        assertEquals(ParseErrorCode.MISSING_OPERAND, s.parseCode)
        assertTrue(s.text(Lang.AR).contains("الموضع"))
        val x = error("2x + 1")
        assertEquals(CalcErrorCode.UNKNOWN_VARIABLE, x.code)
        assertTrue(x.text(Lang.EN).contains("\"x\""))
    }

    @Test fun everyErrorCodeHasBothTranslations() {
        for (c in CalcErrorCode.entries) {
            assertTrue(c.key, MathText.has(c.key, Lang.AR))
            assertTrue(c.key, MathText.has(c.key, Lang.EN))
        }
    }

    @Test fun parserWarningsArePassedOn() {
        val v = value("1/2π")
        assertEquals(1, v.warnings.size)
    }

    @Test fun ansMemoryAndHistory() {
        var st = CalculatorState()
        st = st.submit("1/3", deg)
        st = st.submit("Ans + 1/6", deg)
        assertEquals("1/2", st.ans!!.exactText)
        st = st.submit("2Ans", deg)
        assertEquals("1", st.ans!!.exactText)
        st = st.memoryPlus("√2", deg)
        st = st.memoryPlus("√2", deg)
        assertEquals("2√2", st.memory!!.exactText)
        st = st.memoryMinus("", deg) // subtracts Ans = √2
        assertEquals("√2", st.memory!!.exactText)
        assertEquals("√2", (st.memoryRecall(deg) as CalcResult.Value).exactText)
        st = st.submit("M²", deg)
        assertEquals("2", st.ans!!.exactText)
        st = st.submit("1/0", deg)
        assertEquals("2", st.ans!!.exactText)
        assertTrue(st.last!!.result is CalcResult.Error)
        st = st.memoryClear()
        assertFalse(st.memoryInUse)
        assertEquals("0", (st.memoryRecall(deg) as CalcResult.Value).exactText)
        assertEquals(8, st.history.size)
        repeat(150) { st = st.submit("$it", deg) }
        assertEquals(CalculatorState.HISTORY_LIMIT, st.history.size)
        assertEquals("149", st.history.last().input)
        assertEquals(CalcErrorCode.UNKNOWN_VARIABLE, error("ω + 1").code)
    }
}
