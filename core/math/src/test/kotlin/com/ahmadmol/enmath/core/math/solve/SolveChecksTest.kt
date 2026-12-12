package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statement.Relation
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The solver checkers accept correct steps and reject wrong ones; plus the core fixes made for the solvers. */
class SolveChecksTest {
    init {
        SolveChecks.ensure()
    }

    private fun e(t: String) = MathEngine.expression(t)
    private fun rel(l: String, op: RelOp, r: String) = Relation(e(l), op, e(r))
    private fun eq(l: String, r: String) = rel(l, RelOp.EQ, r)
    private fun step(b: Statement, a: Statement, op: String) = Step("t", b, a, Message("x"), Transform.Recompute(op))

    @Test fun discriminant() {
        val q = eq("2x^2 - 3x - 2", "0")
        assertNull(StepVerifier.verify(step(q, Relation(Expr.Var("Δ"), RelOp.EQ, Expr.num(25)), SolveChecks.DISCRIMINANT)))
        assertNotNull(StepVerifier.verify(step(q, Relation(Expr.Var("Δ"), RelOp.EQ, Expr.num(9)), SolveChecks.DISCRIMINANT)))
    }

    @Test fun multiplicationByTheCommonDenominator() {
        val b = eq("1/(x-1)", "2/(x+1)")
        assertNull(StepVerifier.verify(step(b, eq("x+1", "2(x-1)"), SolveChecks.MULTIPLY)))
        // Multiplying by (x − 1)(x + 1)(x − 5) can add the root 5: rejected.
        assertNotNull(StepVerifier.verify(step(b, eq("(x+1)(x-5)", "2(x-1)(x-5)"), SolveChecks.MULTIPLY)))
        assertNotNull(StepVerifier.verify(step(b, eq("x+1", "2(x+1)"), SolveChecks.MULTIPLY)))
    }

    @Test fun domainConditions() {
        val b = eq("x/(x^2-4)", "1")
        val good = Statement.AllOf(listOf(rel("x", RelOp.NE, "-2"), rel("x", RelOp.NE, "2")))
        assertNull(StepVerifier.verify(step(b, good, SolveChecks.DOMAIN)))
        assertNotNull(StepVerifier.verify(step(b, rel("x", RelOp.NE, "2"), SolveChecks.DOMAIN)))
        assertNull(
            StepVerifier.verify(
                step(
                    eq("ln(2x-1)", "ln(x+3)"),
                    Statement.AllOf(listOf(rel("2x-1", RelOp.GT, "0"), rel("x+3", RelOp.GT, "0"))),
                    SolveChecks.DOMAIN
                )
            )
        )
        assertNotNull(StepVerifier.verify(step(eq("ln(2x-1)", "ln(x+3)"), rel("2x-1", RelOp.GT, "0"), SolveChecks.DOMAIN)))
    }

    @Test fun absoluteValueSplits() {
        val b = rel("|2x-1|", RelOp.LT, "3")
        assertNull(
            StepVerifier.verify(step(b, Statement.AllOf(listOf(rel("2x-1", RelOp.GT, "-3"), rel("2x-1", RelOp.LT, "3"))), SolveChecks.ABS))
        )
        assertNotNull(
            StepVerifier.verify(step(b, Statement.AnyOf(listOf(rel("2x-1", RelOp.LT, "-3"), rel("2x-1", RelOp.GT, "3"))), SolveChecks.ABS))
        )
        assertNotNull(
            StepVerifier.verify(step(b, Statement.AllOf(listOf(rel("2x-1", RelOp.GT, "-3"), rel("2x-1", RelOp.LT, "2"))), SolveChecks.ABS))
        )
    }

    @Test fun sameRootsAndEachRelation() {
        assertNull(StepVerifier.verify(step(eq("(x-1)^2", "0"), eq("x", "1"), SolveChecks.SAME_ROOTS)))
        assertNotNull(StepVerifier.verify(step(eq("(x-1)^2", "0"), eq("x", "-1"), SolveChecks.SAME_ROOTS)))
        assertNull(StepVerifier.verify(step(eq("e^(2x) - 2e^x + 1", "0"), eq("e^x", "1"), SolveChecks.SAME_ROOTS)))
        val each = Statement.AllOf(listOf(rel("x+2", RelOp.GT, "-5"), rel("x+2", RelOp.LT, "5")))
        assertNull(
            StepVerifier.verify(step(each, Statement.AllOf(listOf(rel("x", RelOp.GT, "-7"), rel("x", RelOp.LT, "3"))), SolveChecks.EACH))
        )
        assertNotNull(
            StepVerifier.verify(step(each, Statement.AllOf(listOf(rel("x", RelOp.GT, "-7"), rel("x", RelOp.LT, "7"))), SolveChecks.EACH))
        )
    }

    @Test fun guardCatchesMissingRootsAndUndefinedIntervals() {
        val filter = Statement.AllOf(listOf(eq("x^2 - 4", "0"), rel("x", RelOp.NE, "2")))
        val wrong = Step("t", filter, Statement.Solutions("x", RealSet.Empty), Message("x"), Transform.Conclude)
        assertTrue(SolveChecks.guard(Outcome.Solved(0, listOf(wrong), "t")) is Outcome.Unsupported)
        val right = Step("t", filter, Statement.Solutions("x", RealSet.Finite(listOf(Expr.num(-2)))), Message("x"), Transform.Conclude)
        assertTrue(SolveChecks.guard(Outcome.Solved(0, listOf(right), "t")) is Outcome.Solved)
        // ln(x) < 1 answered by ]−∞, e[ includes x ≤ 0 where ln is undefined.
        val ln = rel("ln(x)", RelOp.LT, "1")
        val tooBig = RealSet.Union(listOf(Interval(Bound.NegInf, Bound.Finite(Expr.E, false))))
        val bad = Step("t", ln, Statement.Solutions("x", tooBig), Message("x"), Transform.Conclude)
        assertTrue(SolveChecks.guard(Outcome.Solved(0, listOf(bad), "t")) is Outcome.Unsupported)
    }

    @Test fun coreFixes() {
        // Interval ends read at another precision (23/12 is not a terminating decimal).
        val iv = Interval(Bound.NegInf, Bound.Finite(e("23/12"), false))
        val x = BigDecimal("23").divide(BigDecimal("12"), java.math.MathContext(60))
        assertFalse(RealSet.Union(listOf(iv)).contains(x))
        // Both sides tiny at a far probe: e^(2x − 1) = e^(x + 3) is false at x = −1234.5.
        val concl =
            Step(
                "t",
                eq("e^(2x-1)", "e^(x+3)"),
                Statement.Solutions("x", RealSet.Finite(listOf(Expr.num(4)))),
                Message("x"),
                Transform.Conclude
            )
        assertNull(StepVerifier.verify(concl))
        // Constant sums print the number first, as textbooks write roots.
        assertEquals("3 − √5", ExprPrinter.unicode(MathEngine.simplify("3 - √5")))
        assertEquals("x² − 3x + 2", ExprPrinter.unicode(MathEngine.simplify("2 - 3x + x^2")))
    }

    @Test fun explanationsRenderInBothLanguages() {
        val o = Solver.solution("2x^2 - 3x - 2 = 0") as Outcome.Solved
        val delta = o.steps.first { it.ruleId == "quadratic.delta" }.explanation
        assertTrue(delta.text(Lang.AR).contains("المميز"))
        assertTrue(delta.text(Lang.EN).contains("(−3)² − 4·2·(−2) = 25"))
    }
}
