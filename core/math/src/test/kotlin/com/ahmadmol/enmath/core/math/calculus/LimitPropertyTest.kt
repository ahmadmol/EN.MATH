package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.calculus.Props.coef
import com.ahmadmol.enmath.core.math.calculus.Props.nz
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/** Limits of random rational functions: at ±∞ by the degrees, and the 0/0 form at a common root. */
class LimitPropertyTest {
    private fun poly(r: Random, degree: Int): UPoly = UPoly.of(List(degree) { Rational.of(coef(r).toLong()) } + Rational.of(nz(r).toLong()))

    private fun expected(p: UPoly, q: UPoly, minus: Boolean): LimitValue {
        val dp = p.degree
        val dq = q.degree
        val lead = p.leading / q.leading
        return when {
            dp < dq -> LimitValue.Finite(Expr.ZERO)
            dp == dq -> LimitValue.Finite(Expr.Num(lead))
            else -> if (lead.signum * (if (minus && (dp - dq) % 2 == 1) -1 else 1) >
                0
            ) {
                LimitValue.PlusInfinity
            } else {
                LimitValue.MinusInfinity
            }
        }
    }

    private fun same(a: LimitValue, b: LimitValue) = when {
        a is LimitValue.Finite && b is LimitValue.Finite -> Props.close(Props.value(a.value), (b.value as Expr.Num).value)
        else -> a == b
    }

    @Test fun rationalFunctions() {
        val r = Random(31)
        val failures = ArrayList<String>()
        repeat(Props.ITERATIONS) { i ->
            val f: Expr
            val point: LimitPoint
            val want: LimitValue
            if (i % 2 == 0) {
                val p = poly(r, r.nextInt(0, 4))
                var q = poly(r, r.nextInt(1, 4))
                if (q.realRootCount() > 0 && r.nextBoolean()) q = q * q + UPoly.of(1L)
                f = Expr.Mul(listOf(p.toExpr("x"), Expr.Pow(q.toExpr("x"), Expr.MINUS_ONE)))
                val minus = r.nextBoolean()
                point = if (minus) LimitPoint.MinusInfinity else LimitPoint.PlusInfinity
                want = expected(p, q, minus)
            } else {
                val root = Rational.of(coef(r, 3).toLong())
                val lin = UPoly.of(listOf(-root, Rational.ONE))
                val a = poly(r, r.nextInt(0, 3))
                var b = poly(r, r.nextInt(0, 3))
                while (b.eval(root).isZero) b = poly(r, r.nextInt(0, 3))
                f = Expr.Mul(listOf((lin * a).toExpr("x"), Expr.Pow((lin * b).toExpr("x"), Expr.MINUS_ONE)))
                point = LimitPoint.At(Expr.Num(root))
                want = LimitValue.Finite(Expr.Num(a.eval(root) / b.eval(root)))
            }
            when (val o = Limit.of(f, "x", point)) {
                is Outcome.Solved -> if (!same(o.value, want)) failures += "${Props.show(f)} at $point: ${o.value}, want $want"
                is Outcome.Unsupported -> failures += "${Props.show(f)} at $point: unsupported ${o.reason.key} ${o.log.take(160)}"
            }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }
}
