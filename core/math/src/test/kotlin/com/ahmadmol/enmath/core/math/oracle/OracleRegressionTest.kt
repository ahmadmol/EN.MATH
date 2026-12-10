package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.graph.FunctionStudy
import com.ahmadmol.enmath.core.math.solve.GoldenSolveTest
import com.ahmadmol.enmath.core.math.solve.Solver
import com.ahmadmol.enmath.core.math.steps.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Findings of the random SymPy oracle (tools/oracle/sympy_check.py, AC-E03-03), kept as regression tests. Each answer
 * was confirmed with SymPy.
 */
class OracleRegressionTest {
    private fun answer(text: String) = GoldenSolveTest.answerText(Solver.solution(text))

    /** The verifier sampled a rounded pole (1/3, −2/3, …) and read a huge value there as the truth of the problem. */
    @Test fun signTablesWithAPoleThatIsNotADecimal() {
        assertEquals("]1/3, 3/4[", answer("(x + 3)/(3x - 1) > 3"))
        assertEquals("]−2/3, 5]", answer("(-x + 5)/(3x + 2) >= 0"))
        assertEquals("]−∞, −4/3[ ∪ ]−1/3, 5[ ∪ ]6, +∞[", answer("((3x + 1)(x - 5))/((3x + 4)(x - 6)) > 0"))
    }

    /** The edge of a logarithm's domain (4/3) is rounded the same way. */
    @Test fun logarithmInequalityAtANonDecimalDomainEdge() {
        val o = Solver.solution("ln(-3x + 4) <= -1")
        assertTrue(GoldenSolveTest.answerText(o), o is Outcome.Solved)
    }

    /** A side whose own terms are tiny (e^(2x) + 3e^x at x = −1234.5, x⁴ at 10⁻⁹) was read as an exact 0. */
    @Test fun tinyValuesAreNotZeros() {
        assertEquals("∅", answer("e^(2x) + 3e^x = 0"))
        assertEquals("{ln(2)}", answer("e^(2x) - 2e^x = 0"))
        assertEquals("∅", answer("3e^(3x + 4) = 0"))
        assertEquals("{0}", answer("x^4 = 0"))
    }

    /** x in the numerator and the denominator cancels in the canonical form; the root count must not include x = 0. */
    @Test fun cancelledDenominatorRoot() {
        assertEquals("]−1/2, 0[", answer("((-2x - 1)(x)^2)/((3x)) > 0"))
    }

    /** f′ is an unsimplified 0 that still contains x: the study crashed with "No value for x". */
    @Test fun constantFunctionWithAHole() {
        val o = FunctionStudy.study("(3x - 3)/(-x + 1)")
        assertTrue(o.toString(), o is Outcome.Solved)
    }
}
