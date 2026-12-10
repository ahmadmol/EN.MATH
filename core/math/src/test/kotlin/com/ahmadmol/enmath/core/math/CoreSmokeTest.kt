package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.equivalence.Method
import com.ahmadmol.enmath.core.math.equivalence.Verdict
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.parse.ParseErrorCode
import com.ahmadmol.enmath.core.math.parse.ParseResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreSmokeTest {
    private fun s(text: String) = ExprPrinter.unicode(MathEngine.simplify(text))

    @Test fun simplifiesTextbookForms() {
        assertEquals("2√3", s("√12"))
        assertEquals("√2/2", s("1/√2"))
        assertEquals("2√3", s("√2·√6"))
        assertEquals("5x + 2", s("2(x+1) + 3x"))
        assertEquals("1/2", s("sin(π/6)"))
        assertEquals("√3/2", s("cos 30°"))
        assertEquals("−2", s("∛(-8)"))
        assertEquals("|x|", s("√(x²)"))
        assertEquals("5/6", s("1/2 + 1/3"))
        assertEquals("x² + 2x + 1", ExprPrinter.unicode(Algebra.expand(MathEngine.expression("(x+1)^2"))))
    }

    @Test fun readsArabicDigitsAndSeparators() {
        assertEquals("7/2", s("٣٫٥"))
        assertEquals("12", s("٣ × ٤"))
    }

    @Test fun reportsErrorsWithPositionInBothLanguages() {
        val r = MathEngine.parse("2*(x+1") as ParseResult.Failed
        assertEquals(ParseErrorCode.MISSING_CLOSE, r.error.code)
        assertEquals(2, r.error.start)
        assertTrue(r.error.message(Lang.AR).contains("لم يُغلق"))
        assertTrue(r.error.message(Lang.EN).contains("not closed"))
    }

    @Test fun equivalenceIsSymbolicWhenItCanBeAndNumericOtherwise() {
        val poly = MathEngine.equivalent("(x+1)^2", "x^2+2x+1")
        assertEquals(Method.SYMBOLIC, poly.method)
        val trig = MathEngine.equivalent("sin(x)^2 + cos(x)^2", "1")
        assertEquals(Verdict.EQUIVALENT, trig.verdict)
        val wrong = MathEngine.equivalent("(x+1)^2", "x^2+1")
        assertEquals(Verdict.NOT_EQUIVALENT, wrong.verdict)
        assertEquals(Method.COUNTEREXAMPLE, wrong.method)
        val rational = MathEngine.equivalent("(x^2-1)/(x-1)", "x+1")
        assertEquals(Verdict.EQUIVALENT, rational.verdict)
    }
}

class PrinterRawTreeTest {
    @Test fun rawProductDenominatorKeepsParentheses() {
        val raw = MathEngine.expression("(2x+1)/(x(x+1))")
        val text = com.ahmadmol.enmath.core.math.expr.ExprPrinter.sympy(raw)
        org.junit.Assert.assertTrue(text, text.endsWith("/(x*(x + 1))"))
        val uni = com.ahmadmol.enmath.core.math.expr.ExprPrinter.unicode(raw)
        org.junit.Assert.assertFalse(uni, uni.endsWith("/x(x + 1)"))
    }
}
