package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class StepVerifierTest {
    private fun e(t: String) = MathEngine.simplify(t)
    private fun rel(l: String, op: RelOp, r: String) = Statement.Relation(e(l), op, e(r))
    private fun step(b: Statement, a: Statement, t: Transform) = Step("test", b, a, Message("x"), t)

    @Test fun acceptsCorrectLinearStepsAndRejectsWrongOnes() {
        assertNull(StepVerifier.verify(step(rel("2x+3", RelOp.EQ, "7"), rel("2x", RelOp.EQ, "4"), Transform.AddBoth(e("-3")))))
        assertNotNull(StepVerifier.verify(step(rel("2x+3", RelOp.EQ, "7"), rel("2x", RelOp.EQ, "10"), Transform.AddBoth(e("-3")))))
        assertNull(StepVerifier.verify(step(rel("-2x", RelOp.LT, "4"), rel("x", RelOp.GT, "-2"), Transform.MultiplyBoth(e("-1/2")))))
        // Forgetting to flip the inequality is caught.
        assertNotNull(StepVerifier.verify(step(rel("-2x", RelOp.LT, "4"), rel("x", RelOp.LT, "-2"), Transform.MultiplyBoth(e("-1/2")))))
    }

    @Test fun checksZeroProductAndFinalAnswers() {
        val eq = rel("x^2-5x+6", RelOp.EQ, "0")
        val alt = Statement.AnyOf(listOf(rel("x-2", RelOp.EQ, "0"), rel("x-3", RelOp.EQ, "0")))
        assertNull(StepVerifier.verify(step(eq, alt, Transform.ZeroProduct)))
        assertNull(StepVerifier.verify(step(eq, Statement.Solutions("x", RealSet.Finite(listOf(e("2"), e("3")))), Transform.Conclude)))
        // A missing root is caught by the Sturm count.
        assertNotNull(StepVerifier.verify(step(eq, Statement.Solutions("x", RealSet.Finite(listOf(e("2")))), Transform.Conclude)))
        // Irrational roots of x² − 2 = 0.
        assertNull(
            StepVerifier.verify(
                step(rel("x^2", RelOp.EQ, "2"), Statement.Solutions("x", RealSet.Finite(listOf(e("-√2"), e("√2")))), Transform.Conclude)
            )
        )
    }

    @Test fun checksInequalitySolutionSetsBySampling() {
        val ineq = rel("x^2-1", RelOp.LT, "0")
        val good = RealSet.Union(listOf(Interval(Bound.Finite(e("-1"), false), Bound.Finite(e("1"), false))))
        val bad = RealSet.Union(listOf(Interval(Bound.Finite(e("-1"), true), Bound.Finite(e("1"), false))))
        assertNull(StepVerifier.verify(step(ineq, Statement.Solutions("x", good), Transform.Conclude)))
        assertNotNull(StepVerifier.verify(step(ineq, Statement.Solutions("x", bad), Transform.Conclude)))
    }

    @Test fun checksDerivativesNumerically() {
        assertNull(StepVerifier.compareDerivative(e("x^3 - 3x"), e("3x^2 - 3")))
        assertNull(StepVerifier.compareDerivative(e("ln(x)"), e("1/x")))
        assertNotNull(StepVerifier.compareDerivative(e("x^3"), e("3x")))
        assertNull(StepVerifier.compareDerivative(Expr.Pow(Expr.E, e("2x")), e("2e^(2x)")))
    }
}

class DerivativeTest {
    private fun d(t: String) = com.ahmadmol.enmath.core.math.expr.ExprPrinter.unicode(
        com.ahmadmol.enmath.core.math.calculus.Derivative.of(MathEngine.expression(t), "x")
    )

    @Test fun textbookDerivatives() {
        org.junit.Assert.assertEquals("3x² − 3", d("x^3 - 3x"))
        org.junit.Assert.assertEquals("2e^(2x)", d("e^(2x)"))
        org.junit.Assert.assertEquals("1/x", d("ln x"))
        org.junit.Assert.assertEquals("cos(x)", d("sin x"))
        org.junit.Assert.assertEquals("(tan x)² + 1", d("tan x"))
        listOf("x^3 - 3x", "e^(2x)", "ln(x^2+1)", "sin(x)cos(x)", "(x+1)/(x-1)", "√(x^2+1)", "x e^x", "tan x").forEach { f ->
            val fe = MathEngine.expression(f)
            assertNull(f, StepVerifier.compareDerivative(fe, com.ahmadmol.enmath.core.math.calculus.Derivative.of(fe, "x")))
        }
    }
}

class StatementsTest {
    private fun set(t: String) = com.ahmadmol.enmath.core.math.steps.Statements.realSet(MathEngine.parseNode(t))!!.text()

    @Test fun readsAnswerSets() {
        org.junit.Assert.assertEquals("]1, 3]", set("]1, 3]"))
        org.junit.Assert.assertEquals("]−∞, 2[ ∪ [5, +∞[", set("]-∞, 2[ ∪ [5, +∞["))
        org.junit.Assert.assertEquals("{−1, 2}", set("{2, -1}"))
        org.junit.Assert.assertEquals("]2, +∞[", set("x > 2"))
        org.junit.Assert.assertEquals("[1, 3[", set("1 ≤ x < 3"))
        org.junit.Assert.assertEquals("{√2/2}", set("x = 1/√2"))
        org.junit.Assert.assertEquals("ℝ", set("ℝ"))
    }
}
