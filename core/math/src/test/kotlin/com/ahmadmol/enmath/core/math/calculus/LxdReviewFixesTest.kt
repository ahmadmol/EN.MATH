package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.render.Bidi
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The calculus findings of the E03 Math LXD review (ENMATH_PROGRAM/evidence/E03/LXD_REVIEW.md), as worded steps. */
class LxdReviewFixesTest {
    private fun e(t: String) = MathEngine.expression(t)

    private fun solved(o: Outcome<*>): Outcome.Solved<*> {
        assertTrue("$o", o is Outcome.Solved<*>)
        return o as Outcome.Solved<*>
    }

    private fun ar(o: Outcome.Solved<*>) = o.steps.map { Bidi.strip(it.explanation.text(Lang.AR)) }

    private fun rows(o: Outcome.Solved<*>) = o.steps.map { s ->
        listOf(s.before, s.after).joinToString(" → ") {
            (it as? Statement.Expression)?.let { x -> ExprPrinter.unicode(x.expr) } ?: it.text()
        }
    }

    @Test fun b1OneSidedLimitsAtAPoleAndNoLimitAtThePoint() {
        val o = solved(Limit.of(e("1/(x-2)"), "x", LimitPoint.At(e("2"))))
        val text = ar(o)
        assertTrue(text.toString(), text.any { it.contains("عندما x → 2⁺ يكون x − 2 > 0") })
        assertTrue(text.toString(), text.any { it.contains("المقام يسعى إلى 0 بقيم موجبة") })
        assertTrue(text.toString(), text.any { it.contains("المقام يسعى إلى 0 بقيم سالبة") })
        assertTrue(text.last(), text.last().contains("فليس للتابع 1/(x − 2) نهاية عند 2،") && text.last().contains("مقارب شاقولي"))
        assertFalse(text.toString(), text.any { it.contains("ومستمر عند 2⁺") || it.contains("ومستمر عند 2⁻") })
        assertEquals("1/(x − 2) → غير موجودة", rows(o).last())
    }

    @Test fun b2OneIsARootAndBothAreDivisibleByXMinusOne() {
        val text = ar(solved(Limit.of(e("(x^2-1)/(x-1)"), "x", LimitPoint.At(e("1")))))
        assertTrue(text.toString(), text.any { it.contains("العدد 1 جذر للبسط وللمقام، فكلاهما يقبل القسمة على x − 1") })
    }

    @Test fun m7GrowthNamesTheFormAndCitesTheReferenceLimit() {
        val a = ar(solved(Limit.of(e("x*e^(-x)"), "x", LimitPoint.PlusInfinity)))
        assertTrue(a.toString(), a.any { it.startsWith("حالة عدم تعيين من الشكل ∞ × 0: نكتب الجداء على شكل قسمة: x/e^x") })
        assertTrue(a.toString(), a.any { it.contains("نعلم أن نهاية e^x/x عندما x → +∞ هي +∞") })
        val b = ar(solved(Limit.of(e("x*ln(x)"), "x", LimitPoint.At(e("0")), Side.RIGHT)))
        assertTrue(b.toString(), b.first().contains("فندرس النهاية عندما x → 0⁺"))
        assertTrue(b.toString(), b.last().contains("حالة عدم تعيين من الشكل 0 × ∞، وهي نهاية مرجعية"))
        assertFalse((a + b).toString(), (a + b).any { it.contains("يتغلب") })
    }

    @Test fun m8FamousLimitRewriteAndFinalProduct() {
        val o = solved(Limit.of(e("sin(3x)/x"), "x", LimitPoint.At(e("0"))))
        assertTrue(ar(o).toString(), ar(o).any { it.contains("3 × sin(3x)/(3x)") })
        assertTrue(ar(o).last(), ar(o).last().contains("هي 3 × 1 = 3"))
        val p = solved(Limit.of(e("(e^x-1)/x"), "x", LimitPoint.At(e("0"))))
        assertTrue(p.steps.none { it.ruleId == "limit.famous_rewrite" })
    }

    @Test fun m9TheHalfFactorIsShown() {
        val o = solved(Antiderivative.of(e("x(x^2+1)^3")))
        assertEquals("antiderivative.constant_factor", o.steps.first().ruleId)
        assertTrue(ar(o).toString(), ar(o)[1].contains("1/2 × (x² + 1)⁴/4 = (x² + 1)⁴/8"))
    }

    @Test fun m11NoCommonFactorStepWhenNothingIsFactored() {
        val o = solved(DerivativeSteps.of(e("sin(2x)*cos(x)")))
        assertTrue(o.steps.none { it.ruleId == "derivative.simplify" })
        // The answer is the product rule's result as written (2cos(2x)cos(x) − sin(2x)sin(x)), not a reordering of it.
        // The rule's step comes first, before the derivatives of its parts (review round 2, mn-12).
        assertEquals("derivative.product", o.steps.first().ruleId)
        assertEquals((o.steps.first().after as Statement.Expression).expr, o.value)
        val p = solved(DerivativeSteps.of(e("x*ln(x)")))
        assertFalse(ar(p).toString(), ar(p).any { it.contains("نُخرج العامل المشترك") })
    }

    @Test fun m12IntegralNotation() {
        val o = solved(Integral.definite(e("2x+1"), "x", e("0"), e("2")))
        assertTrue(ar(o).toString(), ar(o).any { it.contains("∫₀² (2x + 1) dx = [x² + x]₀² = F(2) − F(0) = 6") })
        // F(2) − F(0) with the bounds substituted, F(0) subtracted as a whole: 2² + 2 − (0² + 0).
        val fundamental = (o.steps.single { it.ruleId == "integral.fundamental" }.before as Statement.Expression).expr
        assertTrue("$fundamental", fundamental is Expr.Add && fundamental.terms.size == 3)
        val last = (fundamental as Expr.Add).terms.last()
        assertTrue(
            "$last",
            last is Expr.Mul && last.factors == listOf(Expr.MINUS_ONE, Expr.Add(listOf(Expr.Pow(Expr.ZERO, Expr.TWO), Expr.ZERO)))
        )
        val p = solved(Integral.definite(e("1/x"), "x", e("1"), e("e")))
        assertTrue(rows(p).toString(), rows(p).any { it.startsWith("ln(e) − ln(1) →") || it.startsWith("−ln(1) + ln(e) →") })
        val q = solved(Integral.definite(e("sin(x)"), "x", e("0"), e("pi")))
        assertTrue(ar(q).toString(), ar(q).any { it.contains("∫₀^π sin(x) dx") })
    }

    @Test fun m15AndM16NoRepeatedLimitsNoTautologyNoNoiseClause() {
        val o = solved(Limit.of(e("sqrt(x^2+1)-x"), "x", LimitPoint.PlusInfinity))
        assertEquals(rows(o).toString(), rows(o).size, rows(o).distinct().size)
        assertTrue(ar(o).toString(), ar(o).any { it.startsWith("نهاية تابع مركب (جذر)") })
        val d = ar(solved(DerivativeSteps.of(e("(x+1)/(x-1)"))))
        assertFalse(d.toString(), d.any { it.contains("جذر عادي") })
        val l = solved(DerivativeSteps.of(e("ln(x^2+1)")))
        assertEquals(listOf("derivative.ln"), l.steps.map { it.ruleId })
        val t = ar(solved(Antiderivative.of(e("e^x"))))
        assertFalse(t.toString(), t.any { it.contains("فللتابع e^x نأخذ") })
    }
}
