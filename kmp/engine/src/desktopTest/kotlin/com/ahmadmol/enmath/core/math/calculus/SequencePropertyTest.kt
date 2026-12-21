package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.calculus.Props.coef
import com.ahmadmol.enmath.core.math.calculus.Props.nz
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sequence.Sequences
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/** Sums of consecutive terms of random arithmetic and geometric sequences equal the term-by-term sum. */
class SequencePropertyTest {
    private val ratios =
        listOf(
            Rational.of(2),
            Rational.of(-2),
            Rational.of(3),
            Rational.of(1, 2),
            Rational.of(-1, 3),
            Rational.of(2, 3),
            Rational.of(-3, 2)
        )

    @Test fun arithmeticAndGeometricSums() {
        val r = Random(77)
        val failures = ArrayList<String>()
        repeat(Props.ITERATIONS) { i ->
            val from = r.nextInt(0, 3)
            val symbolic = i % 4 == 3
            val last = from + r.nextInt(0, 25)
            val (text, term) = if (i % 2 == 0) {
                val a = coef(r, 9)
                val d = nz(r, 7)
                "$a+$d*n" to { k: Int -> Rational.of((a + d * k).toLong()) }
            } else {
                val a = nz(r, 6)
                val q = ratios.random(r)
                "$a*(${q.num}/${q.den})^n" to { k: Int -> Rational.of(a.toLong()) * q.pow(k) }
            }
            val to: Expr = if (symbolic) Props.e("n") else Expr.num(last)
            when (val o = Sequences.sum(Props.e(text), from, to)) {
                is Outcome.Solved -> {
                    val checks = if (symbolic) (from..from + 12).toList() else listOf(last)
                    for (m in checks) {
                        var want = Rational.ZERO
                        for (k in from..m) want += term(k)
                        val got = Props.value(o.value, mapOf("n" to m))
                        if (!Props.close(got, want)) failures += "$text from $from to ${Props.show(to)} (n = $m): $got, want $want"
                    }
                }
                is Outcome.Unsupported -> failures += "$text from $from: unsupported ${o.reason.key} ${o.log.take(120)}"
            }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }
}
