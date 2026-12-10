package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.grade.exam.ExamGrader
import com.ahmadmol.enmath.core.math.grade.exam.MarkScheme
import com.ahmadmol.enmath.core.math.grade.exam.Part
import com.ahmadmol.enmath.core.math.grade.exam.PartReason
import com.ahmadmol.enmath.core.math.grade.exam.PartSpec
import com.ahmadmol.enmath.core.math.grade.exam.Submission
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property tests on sets, misconception detection, rounding and follow-through, 1,000 iterations each. */
class GradeDetectionPropertyTest {
    private val n = 1_000

    private fun Random.nz(range: IntRange): Int {
        while (true) nextInt(range.first, range.last + 1).let { if (it != 0) return it }
    }

    /** `+ 3`, `- 3`, `` for 0. */
    private fun signed(k: Int, first: Boolean = false): String = when {
        k == 0 -> ""
        k < 0 -> "-${-k}"
        first -> "$k"
        else -> "+$k"
    }

    private fun lin(r: Int) = if (r == 0) "x" else "(x${signed(-r)})"

    private fun expanded(k: Int, r1: Int, r2: Int): Triple<Int, Int, Int> = Triple(k, -k * (r1 + r2), k * r1 * r2)

    private fun poly(a: Int, b: Int, c: Int) = "${a}x^2${if (b == 0) "" else signed(b) + "x"}${signed(c)}"

    @Test fun solutionSetsInAnyNotationAndShiftedEndpoints() {
        val rnd = Random(404)
        repeat(n) {
            val a = rnd.nextInt(-20, 20)
            val b = a + rnd.nextInt(1, 10)
            val lc = rnd.nextBoolean()
            val hc = rnd.nextBoolean()
            val interval = "${if (lc) "[" else "]"}$a, $b${if (hc) "]" else "["}"
            val ineq = "$a${if (lc) "≤" else "<"}x${if (hc) "≤" else "<"}$b"
            val spec = AnswerSpec.SolutionSet(interval)
            assertEquals("$interval vs $ineq", GradeVerdict.CORRECT, Grader.check(spec, ineq).verdict)
            val shifted = "${if (lc) "[" else "]"}${a - 1}, $b${if (hc) "]" else "["}"
            assertNotEquals(GradeVerdict.CORRECT, Grader.check(spec, shifted).verdict)
            val brackets = "${if (lc) "]" else "["}$a, $b${if (hc) "]" else "["}"
            assertEquals(GradeVerdict.PARTIAL, Grader.check(spec, brackets).verdict)
            val ray = AnswerSpec.SolutionSet("]$a, +∞[", forms = listOf(FormPolicy.IntervalNotation))
            assertEquals(GradeVerdict.CORRECT_BUT_FORM, Grader.check(ray, "x>$a").verdict)
        }
    }

    @Test fun forgettingToFlipAnInequalityIsRecognised() {
        val rnd = Random(505)
        repeat(n) {
            val k = rnd.nextInt(1, 10)
            val c = rnd.nz(-30..30)
            val g = java.math.BigInteger.valueOf(c.toLong()).gcd(java.math.BigInteger.valueOf(k.toLong())).toInt()
            val bound = if (k / g == 1) "${-c / g}" else "${-c / g}/${k / g}"
            val spec = AnswerSpec.SolutionSet("]-∞, $bound[", problem = "-${k}x>$c")
            assertEquals(GradeVerdict.CORRECT, Grader.check(spec, "x<$bound").verdict)
            val flipped = Grader.check(spec, "x>$bound")
            assertEquals(GradeVerdict.INCORRECT, flipped.verdict)
            assertEquals("-${k}x>$c", MisconceptionId.INEQUALITY_FLIP, flipped.misconception)
        }
    }

    @Test fun squareOfASumWithoutTheMiddleTermIsRecognised() {
        val rnd = Random(606)
        repeat(n) {
            val a = rnd.nz(-6..6)
            val b = rnd.nz(-9..9)
            val problem = "(${a}x${signed(b)})^2"
            val spec = AnswerSpec.Expression(poly(a * a, 2 * a * b, b * b), problem = problem)
            assertEquals(GradeVerdict.CORRECT, Grader.check(spec, poly(a * a, 2 * a * b, b * b)).verdict)
            val r = Grader.check(spec, "${a * a}x^2+${b * b}")
            assertEquals(problem, MisconceptionId.SQUARE_OF_SUM, r.misconception)
        }
    }

    @Test fun roundingToDecimalPlaces() {
        val rnd = Random(707)
        repeat(n) {
            val p = rnd.nextInt(1, 1000)
            val q = rnd.nextInt(2, 97)
            val places = rnd.nextInt(1, 4)
            val exact = BigDecimal(p).divide(BigDecimal(q), 50, RoundingMode.HALF_EVEN)
            val rounded = exact.setScale(places, RoundingMode.HALF_UP)
            val spec = AnswerSpec.Number("$p/$q", Tolerance.DecimalPlaces(places))
            val ok = Grader.check(spec, rounded.toPlainString())
            assertTrue("$p/$q ≈ $rounded", ok.verdict.accepted)
            val off = rounded.add(BigDecimal.ONE.movePointLeft(places).multiply(BigDecimal(if (rnd.nextBoolean()) 2 else -2)))
            assertEquals("$p/$q vs $off", GradeVerdict.INCORRECT, Grader.check(spec, off.toPlainString()).verdict)
        }
    }

    @Test fun followThroughCarriesAnEarlierErrorForward() {
        val rnd = Random(808)
        repeat(n) {
            val k = rnd.nextInt(2, 9)
            val m = rnd.nextInt(2, 9)
            val c = rnd.nz(-9..9)
            val scheme = MarkScheme(
                listOf(
                    Part("a", 1.0, PartSpec.fixed(AnswerSpec.Number("$k*$m"))),
                    Part(
                        "b",
                        2.0,
                        PartSpec { d ->
                            AnswerSpec.Number(PartSpec.fill("{a}${signed(c)}", d))
                        },
                        listOf("a"),
                        followThrough = true
                    )
                )
            )
            // An offset of −1 would make "wrong a + c + 1" the right b.
            val wrongA = k * m + rnd.nz(-5..5).let { if (it == -1) -2 else it }
            val carried = ExamGrader.grade(scheme, mapOf("a" to Submission("$wrongA"), "b" to Submission("${wrongA + c}")))
            assertEquals(0.0, carried.part("a").earned, 0.0)
            assertEquals(PartReason.FOLLOW_THROUGH, carried.part("b").reason)
            assertEquals(2.0, carried.part("b").earned, 0.0)
            val broken = ExamGrader.grade(scheme, mapOf("a" to Submission("$wrongA"), "b" to Submission("${wrongA + c + 1}")))
            assertEquals(0.0, broken.earned, 0.0)
            val right = ExamGrader.grade(scheme, mapOf("a" to Submission("${k * m}"), "b" to Submission("${k * m + c}")))
            assertEquals(3.0, right.earned, 0.0)
        }
    }
}
