package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.render.LinearText
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Seeded property tests of the algebra steps (expand, fractions, step chains), 1,000 cases each. */
class AlgebraPropertyTest {
    private fun nz(r: Random, range: Int) = PropertyText.nz(r, range)

    private fun linear(a: Int, b: Int) = PropertyText.linear(a, b)

    private fun solved(text: String, o: Outcome<Expr>) = PropertyText.solved(text, o)

    private fun shown(o: Outcome.Solved<Expr>) = PropertyText.shown(o)

    private val n = 1000

    private fun hasBracketProduct(e: Expr): Boolean = when (e) {
        is Expr.Mul -> e.factors.any { it is Expr.Add } || e.factors.any(::hasBracketProduct)
        is Expr.Add -> e.terms.any(::hasBracketProduct)
        is Expr.Pow -> e.base is Expr.Add || hasBracketProduct(e.base)
        else -> false
    }

    @Test fun expandingAProductOfBinomialsGivesAnEqualSumWithoutBrackets() {
        val r = Random(9_301)
        repeat(n) {
            val text = when (r.nextInt(3)) {
                0 -> "(${linear(nz(r, 6), r.nextInt(-9, 10))})(${linear(nz(r, 6), r.nextInt(-9, 10))})"
                1 -> "(${linear(nz(r, 5), nz(r, 9))})²"
                else -> "${nz(r, 9)}(${linear(nz(r, 6), r.nextInt(-9, 10))}) + (${linear(nz(r, 3), nz(r, 5))})²"
            }
            val o = solved(text, AlgebraSteps.expand(text))
            assertTrue(text, Equivalence.check(MathEngine.expression(text), o.value).isEquivalent)
            assertTrue("$text → ${shown(o)}", !hasBracketProduct(o.value))
        }
    }

    @Test fun fractionArithmeticGivesTheReducedExactValue() {
        val r = Random(2_026)
        val ops = listOf("+", "−", "×", "÷")
        repeat(n) {
            val p = Rational.of(nz(r, 12).toLong(), r.nextInt(1, 13).toLong())
            val q = Rational.of(nz(r, 12).toLong(), r.nextInt(1, 13).toLong())
            val op = ops[r.nextInt(4)]
            val text = "(${p.num}/${p.den}) $op (${q.num}/${q.den})"
            val exact = when (op) {
                "+" -> p + q
                "−" -> p - q
                "×" -> p * q
                else -> p / q
            }
            val o = solved(text, AlgebraSteps.simplify(text))
            assertEquals(text, LinearText.of(Lit.of(exact)), shown(o))
        }
    }
}

/** Shared text builders of the algebra property tests. */
internal object PropertyText {
    fun nz(r: Random, range: Int) = (r.nextInt(1, range + 1)) * (if (r.nextBoolean()) 1 else -1)

    /** `ax + b` with a ≠ 0, written as a student would. */
    fun linear(a: Int, b: Int): String {
        val ax = when (a) {
            1 -> "x"
            -1 -> "−x"
            else -> if (a < 0) "−${-a}x" else "${a}x"
        }
        return when {
            b == 0 -> ax
            b > 0 -> "$ax + $b"
            else -> "$ax − ${-b}"
        }
    }

    /** `ax² + bx + c` as a student writes it (zero terms left out); a ≠ 0. */
    fun quadratic(a: Int, b: Int, c: Int): String {
        val sb = StringBuilder(
            when (a) {
                1 -> "x²"
                -1 -> "−x²"
                else -> if (a < 0) "−${-a}x²" else "${a}x²"
            }
        )
        if (b != 0) sb.append(if (b > 0) " + " else " − ").append(if (b == 1 || b == -1) "" else "${kotlin.math.abs(b)}").append("x")
        if (c != 0) sb.append(if (c > 0) " + " else " − ").append(kotlin.math.abs(c))
        return sb.toString()
    }

    fun solved(text: String, o: Outcome<Expr>): Outcome.Solved<Expr> {
        if (o !is Outcome.Solved) fail("$text: ${(o as Outcome.Unsupported).reason.key} ${o.log}")
        return o as Outcome.Solved<Expr>
    }

    fun shown(o: Outcome.Solved<Expr>) = LinearText.of(o.value)
}
