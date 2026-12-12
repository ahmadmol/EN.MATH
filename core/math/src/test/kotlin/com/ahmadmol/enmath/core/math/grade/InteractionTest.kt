package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.grade.interact.Balance
import com.ahmadmol.enmath.core.math.grade.interact.BalanceMove
import com.ahmadmol.enmath.core.math.grade.interact.BalanceOp
import com.ahmadmol.enmath.core.math.grade.interact.Categorize
import com.ahmadmol.enmath.core.math.grade.interact.Cells
import com.ahmadmol.enmath.core.math.grade.interact.DrawnInterval
import com.ahmadmol.enmath.core.math.grade.interact.FindError
import com.ahmadmol.enmath.core.math.grade.interact.FractionModel
import com.ahmadmol.enmath.core.math.grade.interact.GraphManipulate
import com.ahmadmol.enmath.core.math.grade.interact.MatchPairs
import com.ahmadmol.enmath.core.math.grade.interact.NumberLinePoint
import com.ahmadmol.enmath.core.math.grade.interact.NumberLineSet
import com.ahmadmol.enmath.core.math.grade.interact.OrderSteps
import com.ahmadmol.enmath.core.math.grade.interact.PlotPoints
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InteractionTest {
    private val correct = GradeVerdict.CORRECT
    private val form = GradeVerdict.CORRECT_BUT_FORM
    private val partial = GradeVerdict.PARTIAL
    private val wrong = GradeVerdict.INCORRECT
    private val unreadable = GradeVerdict.UNREADABLE

    @Test fun orderSteps() {
        val o = OrderSteps(listOf(listOf("a", "b", "c", "d"), listOf("a", "c", "b", "d")))
        assertEquals(correct, o.check(listOf("a", "b", "c", "d")).verdict)
        assertEquals(correct, o.check(listOf("a", "c", "b", "d")).verdict)
        val one = o.check(listOf("b", "a", "c", "d"))
        assertEquals(partial, one.verdict)
        assertEquals(0.75, one.score, 1e-9)
        assertEquals(wrong, o.check(listOf("d", "c", "b", "a")).verdict)
    }

    @Test fun findError() {
        val lines = listOf("2x + 3 = 7", "2x = 10", "x = 5")
        assertEquals(1, FindError.locate(lines))
        assertNull(FindError.locate(listOf("2x + 3 = 7", "2x = 4", "x = 2")))
        val f = FindError(lines, 1)
        assertEquals(correct, f.check(1, "2x = 4").verdict)
        assertEquals(correct, f.check(1, "4 = 2x").verdict)
        assertEquals(wrong, f.check(2, "x = 2").verdict)
        assertEquals(partial, f.check(1, "2x = 3").verdict)
        assertEquals(partial, f.check(1, null).verdict)
        assertEquals(unreadable, f.check(1, "2x = ").verdict)
        val withSpec = FindError(lines, 1, AnswerSpec.EquivalentRelation("2x = 4"))
        assertEquals(correct, withSpec.check(1, "x = 2").verdict)
    }

    @Test fun cellsAndTables() {
        val cells = Cells(listOf(AnswerSpec.Number("2"), AnswerSpec.Number("4"), AnswerSpec.Expression("x+1")))
        assertEquals(correct, cells.check(listOf("2", "4", "1+x")).verdict)
        val mixed = cells.check(listOf("2", "5", "x+1"))
        assertEquals(partial, mixed.verdict)
        assertEquals(2.0 / 3, mixed.score, 1e-9)
        assertEquals(wrong, mixed.items[1].verdict)
        assertEquals(unreadable, cells.check(listOf("2", "4/(", "x")).verdict)
        assertEquals(wrong, cells.check(listOf("", "", "")).verdict)
        val table = Cells.table("x^2-1", listOf("0", "1", "2", "-3", "1/2"))
        assertEquals(correct, table.check(listOf("-1", "0", "3", "8", "-3/4")).verdict)
        assertEquals(partial, table.check(listOf("-1", "0", "3", "-8", "-0.75")).verdict)
        val reduced = Cells.table("x/2", listOf("3"), forms = listOf(FormPolicy.ReducedFraction))
        assertEquals(form, reduced.check(listOf("6/4")).verdict)
    }

    @Test fun numberLine() {
        val p = NumberLinePoint("3/4", 0.05)
        assertEquals(correct, p.check(0.76).verdict)
        assertEquals(wrong, p.check(0.5).verdict)
        assertEquals(MisconceptionId.SIGN, p.check(-0.75).misconception)
        val s = NumberLineSet("]-∞, 2]", 0.1)
        assertEquals(correct, s.check(listOf(DrawnInterval(null, false, 2.03, true))).verdict)
        assertEquals(partial, s.check(listOf(DrawnInterval(null, false, 2.0, false))).verdict)
        assertEquals(wrong, s.check(listOf(DrawnInterval(2.0, true, null, false))).verdict)
        val pts = NumberLineSet("{-1, 3}", 0.1)
        assertEquals(correct, pts.check(emptyList(), listOf(3.02, -0.97)).verdict)
        assertEquals(wrong, pts.check(emptyList(), listOf(3.0)).verdict)
    }

    @Test fun plotPointsAndGraphs() {
        val p = PlotPoints(listOf("(1, 2)", "(-3, 0)"), 0.2)
        assertEquals(correct, p.check(listOf(-3.0 to 0.1, 1.1 to 1.9)).verdict)
        val swapped = p.check(listOf(2.0 to 1.0, -3.0 to 0.0))
        assertEquals(partial, swapped.verdict)
        assertEquals(MisconceptionId.COORDINATE_SWAP, swapped.misconception)
        assertEquals(wrong, p.check(listOf(5.0 to 5.0)).verdict)
        val g = GraphManipulate(mapOf("m" to "2", "p" to "-1/2"), 0.05)
        assertEquals(correct, g.check(mapOf("m" to 2.01, "p" to -0.5)).verdict)
        assertEquals(partial, g.check(mapOf("m" to 2.0, "p" to 0.5)).verdict)
        assertEquals(wrong, g.check(emptyMap()).verdict)
    }

    @Test fun fractionModel() {
        val f = FractionModel("3/4")
        assertEquals(correct, f.check(3, 4).verdict)
        assertEquals(correct, f.check(6, 8).verdict)
        assertEquals(form, FractionModel("3/4", requireReduced = true).check(6, 8).verdict)
        val complement = f.check(1, 4)
        assertEquals(wrong, complement.verdict)
        assertEquals("grade.fraction.complement", complement.feedback.key)
        assertEquals(wrong, f.check(2, 4).verdict)
    }

    @Test fun balance() {
        val b = Balance("2x + 3 = 7")
        val ok = b.check(listOf(BalanceMove(BalanceOp.SUBTRACT, "3", "2x = 4"), BalanceMove(BalanceOp.DIVIDE, "2", "x = 2")))
        assertEquals(correct, ok.verdict)
        assertEquals(2, ok.items.size)
        assertEquals(wrong, b.check(listOf(BalanceMove(BalanceOp.SUBTRACT, "3", "2x = 10"))).verdict)
        // Subtracting on one side only.
        assertEquals(wrong, b.check(listOf(BalanceMove(BalanceOp.SUBTRACT, "3", "2x = 7"))).verdict)
        assertEquals("grade.balance.zero", b.check(listOf(BalanceMove(BalanceOp.DIVIDE, "0", "x = 0"))).feedback.key)
        assertEquals("grade.balance.variable_factor", b.check(listOf(BalanceMove(BalanceOp.DIVIDE, "x", "2 + 3/x = 7/x"))).feedback.key)
        assertEquals(partial, b.check(listOf(BalanceMove(BalanceOp.SUBTRACT, "3", "2x = 4"))).verdict)
        val neg = Balance("-3x + 1 = 7")
        val moves = listOf(BalanceMove(BalanceOp.ADD, "-1", "-3x = 6"), BalanceMove(BalanceOp.MULTIPLY, "-1/3", "x = -2"))
        assertEquals(correct, neg.check(moves).verdict)
    }

    @Test fun matchingAndCategories() {
        val m = MatchPairs(mapOf("(a+b)²" to "a²+2ab+b²", "(a−b)²" to "a²−2ab+b²", "(a+b)(a−b)" to "a²−b²"))
        assertEquals(correct, m.check(mapOf("(a+b)²" to "a²+2ab+b²", "(a−b)²" to "a²−2ab+b²", "(a+b)(a−b)" to "a²−b²")).verdict)
        val mixed = m.check(mapOf("(a+b)²" to "a²+2ab+b²", "(a−b)²" to "a²−b²", "(a+b)(a−b)" to "a²−2ab+b²"))
        assertEquals(partial, mixed.verdict)
        assertEquals(1.0 / 3, mixed.score, 1e-9)
        val c = Categorize(mapOf("√4" to "rational", "√2" to "irrational", "1/3" to "rational", "π" to "irrational"))
        assertEquals(correct, c.check(mapOf("√4" to "rational", "√2" to "irrational", "1/3" to "rational", "π" to "irrational")).verdict)
        assertEquals(wrong, c.check(mapOf("√4" to "irrational", "√2" to "rational", "1/3" to "irrational", "π" to "rational")).verdict)
    }
}
