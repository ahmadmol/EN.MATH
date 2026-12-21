package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** The three core changes made for the calculus area (E03). */
class CalculusCoreFixesTest {
    private fun e(t: String) = MathEngine.expression(t)
    private fun step(before: String, after: String, op: String) =
        Step("test", Statement.Expression(e(before)), Statement.Expression(e(after)), Message("x"), Transform.Recompute(op))

    @Test fun recomputeFindsTheCheckerByThePrefixBeforeTheParameters() {
        StepVerifier.registerChecker("test_prefix") { s ->
            if (s.transform.let { it as Transform.Recompute }.operation.endsWith(";ok")) null else "refused"
        }
        assertNull(StepVerifier.verify(step("x", "x", "test_prefix;ok")))
        assertNotNull(StepVerifier.verify(step("x", "x", "test_prefix;no")))
        assertNotNull(StepVerifier.verify(step("x", "x", "no_such_checker;ok")))
    }

    @Test fun derivativeCheckWorksOnShortIntervalsAndFarHalfLines() {
        // √(1 − x²) is defined on [−1, 1] only; √(−x − 5) on x ≤ −5: the first 14 points were not enough.
        assertNull(StepVerifier.compareDerivative(e("sqrt(1-x^2)"), e("-x/sqrt(1-x^2)")))
        assertNull(StepVerifier.compareDerivative(e("sqrt(-x-5)"), e("-1/(2*sqrt(-x-5))")))
        assertNotNull(StepVerifier.compareDerivative(e("sqrt(-x-5)"), e("1/(2*sqrt(-x-5))")))
    }

    @Test fun aDenominatorThatIsAProductGetsBrackets() {
        val raw = Expr.Mul(
            listOf(Expr.Var("x"), Expr.Pow(Expr.Mul(listOf(Expr.Var("x"), Expr.Add(listOf(Expr.Var("x"), Expr.ONE)))), Expr.MINUS_ONE))
        )
        assertEquals("x/(x(x + 1))", ExprPrinter.unicode(raw))
        assertEquals(raw.let { ExprPrinter.ascii(it) }, ExprPrinter.ascii(e(ExprPrinter.ascii(raw))))
    }
}
