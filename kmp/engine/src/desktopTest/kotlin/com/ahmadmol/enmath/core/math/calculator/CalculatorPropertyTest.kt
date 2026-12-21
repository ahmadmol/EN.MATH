package com.ahmadmol.enmath.core.math.calculator

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seeded property tests, 1,000 iterations each. */
class CalculatorPropertyTest {
    private val deg = CalculatorSettings()
    private val rad = CalculatorSettings(angleUnit = AngleUnit.RAD)

    /** Random expression text with its value computed independently in Double. */
    private class Gen(val r: Random) {
        fun atom(): Pair<String, Double> = when (r.nextInt(6)) {
            0 -> r.nextInt(1, 20).let { "$it" to it.toDouble() }
            1 -> (r.nextInt(1, 12) to r.nextInt(1, 12)).let { (a, b) -> "($a/$b)" to a.toDouble() / b }
            2 -> r.nextInt(2, 50).let { "√$it" to kotlin.math.sqrt(it.toDouble()) }
            3 -> (r.nextInt(-12, 13) * 30).let { "sin($it)" to kotlin.math.sin(Math.toRadians(it.toDouble())) }
            4 -> (r.nextInt(-8, 9) * 45).let { "cos($it)" to kotlin.math.cos(Math.toRadians(it.toDouble())) }
            else -> "π" to Math.PI
        }

        fun expr(depth: Int): Pair<String, Double> {
            if (depth == 0) return atom()
            val (a, x) = expr(depth - 1)
            val (b, y) = expr(r.nextInt(depth))
            return when (r.nextInt(5)) {
                0 -> "($a + $b)" to x + y
                1 -> "($a − $b)" to x - y
                2 -> "$a × $b" to x * y
                3 -> if (abs(y) > 1e-6) "$a ÷ ($b)" to x / y else "($a + $b)" to x + y
                else -> "($a)^2" to x * x
            }
        }
    }

    @Test fun exactFormsAgreeWithIndependentValues() {
        val r = Random(20261210)
        var exact = 0
        repeat(1000) {
            val (text, expected) = Gen(r).expr(r.nextInt(1, 4))
            val v = Calculator.evaluate(text, deg)
            assertTrue("$text → $v", v is CalcResult.Value)
            v as CalcResult.Value
            assertEquals(text, expected, v.decimal.toDouble(), 1e-9 * maxOf(1.0, abs(expected)))
            v.exact?.let { e ->
                exact++
                val diff = Evaluator.eval(e, mc = MathContext(50)).subtract(v.decimal).abs()
                assertTrue(
                    "$text: exact ${v.exactText} vs ${v.decimal}",
                    diff <= BigDecimal("1e-30").multiply(v.decimal.abs().max(BigDecimal.ONE))
                )
            }
        }
        assertTrue("too few exact forms: $exact", exact > 500)
    }

    @Test fun decimalSumsAndProductsAreExact() {
        val r = Random(7)
        repeat(1000) {
            val a = BigDecimal.valueOf(r.nextLong(-100_000, 100_000), r.nextInt(0, 4))
            val b = BigDecimal.valueOf(r.nextLong(-100_000, 100_000), r.nextInt(0, 4))
            fun lit(x: BigDecimal) = if (x.signum() < 0) "(−${x.abs().toPlainString()})" else x.toPlainString()
            for ((op, want) in listOf("+" to a.add(b), "×" to a.multiply(b))) {
                val v = Calculator.evaluate("${lit(a)} $op ${lit(b)}", deg) as CalcResult.Value
                val text = want.stripTrailingZeros().let { if (it.scale() < 0) it.setScale(0) else it }.toPlainString().replace("-", "−")
                if (want.signum() == 0) assertEquals("0", v.decimalText) else assertEquals("$a $op $b", text, v.decimalText)
                assertEquals(0, v.decimal.compareTo(want))
            }
        }
    }

    @Test fun degreesMatchRadians() {
        val r = Random(11)
        repeat(1000) {
            val k = r.nextInt(-720, 721)
            val fn = listOf("sin", "cos", "tan").random(r)
            val d = Calculator.evaluate("$fn($k)", deg)
            val rr = Calculator.evaluate("$fn($k π/180)", rad)
            if (d is CalcResult.Error) {
                assertEquals("$fn($k)", CalcErrorCode.TAN_UNDEFINED, d.code)
                assertTrue((rr as CalcResult.Error).code == CalcErrorCode.TAN_UNDEFINED)
            } else {
                d as CalcResult.Value
                rr as CalcResult.Value
                assertEquals("$fn($k)", 0, d.decimal.compareTo(rr.decimal))
                assertEquals("$fn($k)", d.exactText, rr.exactText)
            }
        }
    }

    @Test fun inverseTrigUndoesTrigInDegrees() {
        val r = Random(13)
        repeat(1000) {
            val k = r.nextInt(-90, 91)
            val v = Calculator.evaluate("asin(sin($k))", deg) as CalcResult.Value
            assertEquals("asin(sin($k))", k.toDouble(), v.decimal.toDouble(), 1e-20)
            assertTrue(v.degrees)
            if (k % 30 == 0 || k % 45 == 0) assertEquals("$k°", v.display(DisplayMode.EXACT).replace("−", "-"))
        }
    }

    @Test fun ansAndMemoryKeepExactValues() {
        val r = Random(17)
        var st = CalculatorState()
        var memory = Rational.ZERO
        repeat(1000) {
            val a = Rational.of(r.nextLong(-50, 50), r.nextLong(1, 20))
            val text = if (a.signum < 0) "(−${(-a)})" else "($a)"
            when (r.nextInt(3)) {
                0 -> {
                    st = st.memoryPlus(text, deg)
                    memory += a
                }
                1 -> {
                    st = st.memoryMinus(text, deg)
                    memory -= a
                }
                else -> {
                    st = st.submit("$text + Ans − Ans", deg)
                }
            }
            assertEquals(a, (st.ans!!.exact as com.ahmadmol.enmath.core.math.expr.Expr.Num).value)
            val m = (st.memoryRecall(deg) as CalcResult.Value).exact as com.ahmadmol.enmath.core.math.expr.Expr.Num
            assertEquals(memory, m.value)
        }
    }
}
