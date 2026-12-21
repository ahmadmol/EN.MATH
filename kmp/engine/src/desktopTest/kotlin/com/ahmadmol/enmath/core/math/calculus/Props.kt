package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigDecimal
import java.math.MathContext
import kotlin.random.Random

/** Helpers of the seeded property tests (1,000 iterations each). */
object Props {
    const val ITERATIONS = 1000
    private val MC = MathContext(40)

    fun e(text: String): Expr = MathEngine.expression(text)

    /** A non-zero integer in [-m, m]. */
    fun nz(r: Random, m: Int = 5): Int {
        while (true) {
            val k = r.nextInt(-m, m + 1)
            if (k != 0) return k
        }
    }

    fun coef(r: Random, m: Int = 5): Int = r.nextInt(-m, m + 1)

    private val POINTS: List<BigDecimal> =
        (0 until 20).map { BigDecimal("-24.6").add(BigDecimal(it).multiply(BigDecimal("2.47"))) } +
            (0 until 12).map { BigDecimal("-0.93").add(BigDecimal(it).multiply(BigDecimal("0.17"))) }

    /** f and g agree at the points of [-24.6, 22.4] and of [-0.93, 0.94] where both are defined (at least 3). */
    fun sameFunction(f: Expr, g: Expr, v: String = "x"): Boolean {
        var agree = 0
        for (x in POINTS) {
            val a = Evaluator.evalOrNull(f, mapOf(v to x), MC) ?: continue
            val b = Evaluator.evalOrNull(g, mapOf(v to x), MC) ?: continue
            if (a.subtract(b, MC).abs() > BigDecimal("1e-25").multiply(BigDecimal.ONE.max(a.abs()))) return false
            agree++
        }
        return agree >= 3
    }

    fun value(e: Expr, env: Map<String, Int> = emptyMap()): BigDecimal = Evaluator.eval(e, env.mapValues { BigDecimal(it.value) }, MC)

    fun close(a: BigDecimal, b: Rational): Boolean {
        val exact = BigDecimal(b.num).divide(BigDecimal(b.den), MC)
        return a.subtract(exact, MC).abs() <= BigDecimal("1e-25").multiply(BigDecimal.ONE.max(exact.abs()))
    }

    fun show(e: Expr) = ExprPrinter.ascii(e)
}
