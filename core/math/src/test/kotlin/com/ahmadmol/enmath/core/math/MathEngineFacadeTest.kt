package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.solve.Family
import com.ahmadmol.enmath.core.math.steps.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEngineFacadeTest {
    @Test fun everySolverFamilyIsDeclaredInScope() {
        val scope = MathEngine.supportedScope()
        Family.entries.forEach { f -> assertNotNull(f.id, scope.item("solve.${f.id}")) }
        assertEquals(scope.items.size, scope.items.map { it.id }.distinct().size)
    }

    @Test fun facadeReachesEveryArea() {
        assertTrue(MathEngine.solve("x^2 - 5x + 6 = 0") is Outcome.Solved)
        assertTrue(MathEngine.factor("x^2 - 9") is Outcome.Solved)
        val d = MathEngine.derivative("x^3 - 3x") as Outcome.Solved
        assertEquals("3x² − 3", ExprPrinter.unicode(d.value))
        val l = MathEngine.limit("(x^2-1)/(x-1)", "x", LimitPoint.At(com.ahmadmol.enmath.core.math.expr.Expr.ONE)) as Outcome.Solved
        assertEquals(LimitValue.Finite(com.ahmadmol.enmath.core.math.expr.Expr.TWO), l.value)
        assertTrue(MathEngine.integral("2x", "x", "0", "3") is Outcome.Solved)
        assertTrue(MathEngine.study("x^3 - 3x") is Outcome.Solved)
        assertNotNull(MathEngine.layout("√12"))
        assertNotNull(MathEngine.speak("x^2", Lang.AR))
    }

    @Test fun unreadableTextIsUnsupportedWithPosition() {
        val o = MathEngine.derivative("x^2 +") as Outcome.Unsupported
        assertTrue(o.reason.text(Lang.AR).isNotBlank())
        assertTrue(o.reason.args.containsKey("pos"))
    }
}
