package com.ahmadmol.enmath.core.math.grade

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

/** Seeded property tests on expressions, 1,000 iterations per property. */
class GradePropertyTest {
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

    @Test fun equivalentRewritesOfACorrectAnswerAreAccepted() {
        val rnd = Random(101)
        repeat(n) {
            val k = rnd.nz(-5..5)
            val r1 = rnd.nz(-9..9)
            val r2 = rnd.nz(-9..9)
            val (a, b, c) = expanded(k, r1, r2)
            val expected = poly(a, b, c)
            val factored = "$k${lin(r1)}${lin(r2)}"
            val shuffled = "${signed(c, true).ifEmpty { "0" }}${if (b == 0) "" else signed(b) + "x"}${signed(a)}x^2"
            val swapped = "${lin(r2)}*${lin(r1)}*($k)"
            val spec = AnswerSpec.Expression(expected)
            for (s in listOf(factored, shuffled, swapped)) {
                assertEquals("$expected vs $s", GradeVerdict.CORRECT, Grader.check(spec, s).verdict)
            }
            val asFactored = AnswerSpec.Expression(expected, listOf(FormPolicy.Factored))
            assertEquals("$factored", GradeVerdict.CORRECT, Grader.check(asFactored, factored).verdict)
            val r = Grader.check(asFactored, shuffled)
            assertEquals("$shuffled", GradeVerdict.CORRECT_BUT_FORM, r.verdict)
            assertEquals(FormPolicy.Factored, r.unmetForm)
        }
    }

    @Test fun perturbedAnswersAreRejected() {
        val rnd = Random(202)
        repeat(n) {
            val k = rnd.nz(-5..5)
            val (a, b, c) = expanded(k, rnd.nextInt(-9, 10), rnd.nextInt(-9, 10))
            val d = rnd.nz(-3..3)
            val wrong = when (rnd.nextInt(3)) {
                0 -> poly(a + d, b, c)
                1 -> poly(a, b + d, c)
                else -> poly(a, b, c + d)
            }
            val r = Grader.check(AnswerSpec.Expression(poly(a, b, c)), wrong)
            assertEquals("${poly(a, b, c)} vs $wrong", GradeVerdict.INCORRECT, r.verdict)
        }
    }

    @Test fun fractionsReducedEquivalentAndWrong() {
        val rnd = Random(303)
        repeat(n) {
            val q = rnd.nextInt(2, 40)
            var p = rnd.nz(-60..60)
            while (java.math.BigInteger.valueOf(p.toLong()).gcd(java.math.BigInteger.valueOf(q.toLong())).toInt() != 1) p++
            if (p == 0) p = 1
            val g = java.math.BigInteger.valueOf(p.toLong()).gcd(java.math.BigInteger.valueOf(q.toLong())).toInt()
            val (pp, qq) = p / g to q / g
            val text = if (qq == 1) "$pp" else "$pp/$qq"
            val spec = AnswerSpec.Number(text, forms = listOf(FormPolicy.ReducedFraction))
            assertEquals(text, GradeVerdict.CORRECT, Grader.check(spec, text).verdict)
            val k = rnd.nextInt(2, 9)
            val scaled = Grader.check(spec, "${pp * k}/${qq * k}")
            assertEquals("${pp * k}/${qq * k}", GradeVerdict.CORRECT_BUT_FORM, scaled.verdict)
            assertEquals(FormPolicy.ReducedFraction, scaled.unmetForm)
            assertEquals(GradeVerdict.INCORRECT, Grader.check(spec, "${pp + 1}/$qq").verdict)
        }
    }
}
