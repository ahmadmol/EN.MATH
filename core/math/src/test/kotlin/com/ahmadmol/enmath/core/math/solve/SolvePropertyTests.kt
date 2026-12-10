package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import java.math.BigDecimal
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Seeded property tests of the equation solvers: 1,000 random problems per property, one class per property. */
abstract class SolvePropertyBase {
    protected val n = 1_000

    protected fun nz(r: Random, lo: Int, hi: Int): Int {
        while (true) r.nextInt(lo, hi + 1).let { if (it != 0) return it }
    }

    protected fun term(c: Int, body: String): String = when {
        c == 0 -> ""
        body.isEmpty() -> if (c > 0) " + $c" else " - ${-c}"
        c == 1 -> " + $body"
        c == -1 -> " - $body"
        else -> if (c > 0) " + $c$body" else " - ${-c}$body"
    }

    protected fun solved(text: String, method: Method? = null): Solution = when (val o = Solver.solution(text, null, method)) {
        is Outcome.Solved -> o.value
        is Outcome.Unsupported -> {
            fail("$text [$method] unsupported: ${o.reason} ${o.log}")
            throw IllegalStateException()
        }
    }

    protected fun values(s: Solution): List<Expr> = when (val set = (s.answer as Statement.Solutions).set) {
        RealSet.Empty -> emptyList()
        is RealSet.Finite -> set.values
        else -> {
            fail("finite set expected, got ${set.text()}")
            emptyList()
        }
    }

    /** True when [e] is exactly zero after simplification and expansion. */
    protected fun exactZero(e: Expr): Boolean {
        val s = Simplifier.simplify(e)
        return s == Expr.ZERO || Algebra.expand(s) == Expr.ZERO
    }
}

class LinearEquationPropertyTest : SolvePropertyBase() {
    @Test fun linearEquationsGiveTheExactRoot() {
        val r = Random(101)
        repeat(n) {
            val a = nz(r, -12, 12)
            var c = r.nextInt(-12, 13)
            if (c == a) c += 1
            val b = r.nextInt(-30, 31)
            val d = r.nextInt(-30, 31)
            val text = "${a}x${term(b, "")} = $c*x${term(d, "")}"
            val v = values(solved(text))
            assertEquals(text, listOf(Expr.Num(Rational.of((d - b).toLong(), (a - c).toLong()))), v)
        }
    }
}

class QuadraticPropertyTest : SolvePropertyBase() {
    @Test fun quadraticRootsSatisfyTheEquationWithEveryMethod() {
        val r = Random(202)
        repeat(n) { i ->
            val a = nz(r, -6, 6)
            val b = r.nextInt(-12, 13)
            val c = r.nextInt(-12, 13)
            val text = "${a}x^2${term(b, "x")}${term(c, "")} = 0"
            val method = listOf(null, Method.DISCRIMINANT, Method.CANONICAL_FORM)[i % 3]
            val roots = values(solved(text, method))
            val delta = b * b - 4 * a * c
            assertEquals(
                text,
                if (delta > 0) {
                    2
                } else if (delta == 0) {
                    1
                } else {
                    0
                },
                roots.size
            )
            val p = MathEngine.expression("${a}x^2 + ($b)x + ($c)")
            for (x0 in roots) assertTrue("$text: $x0", exactZero(p.substitute("x", x0)))
        }
    }
}

class FactoringPropertyTest : SolvePropertyBase() {
    @Test fun factoringFindsRationalRoots() {
        val r = Random(303)
        repeat(n) {
            val p1 = r.nextInt(-9, 10)
            val q1 = nz(r, 1, 4)
            val p2 = r.nextInt(-9, 10)
            val k = nz(r, -3, 3)
            // k(q1·x − p1)(x − p2) = 0
            val a = k * q1
            val b = -k * (q1 * p2 + p1)
            val c = k * p1 * p2
            val text = "${a}x^2${term(b, "x")}${term(c, "")} = 0"
            val roots = values(solved(text, Method.FACTORING))
            val expected = listOf(Rational.of(p1.toLong(), q1.toLong()), Rational.of(p2.toLong())).distinct().sorted().map { Expr.Num(it) }
            assertEquals(text, expected, roots)
        }
    }
}

class SystemPropertyTest : SolvePropertyBase() {
    @Test fun systemsFindTheIntegerSolution() {
        val r = Random(404)
        repeat(n) { i ->
            val x0 = r.nextInt(-9, 10)
            val y0 = r.nextInt(-9, 10)
            var a: Int
            var b: Int
            var c: Int
            var d: Int
            do {
                a = nz(r, -7, 7)
                b = nz(r, -7, 7)
                c = nz(r, -7, 7)
                d = nz(r, -7, 7)
            } while (a * d - b * c == 0)
            val text = "${a}x${term(b, "y")} = ${a * x0 + b * y0}; ${c}x${term(d, "y")} = ${c * x0 + d * y0}"
            val method = if (i % 2 == 0) Method.SUBSTITUTION else Method.ELIMINATION
            val pts = solved(text, method).answer as Statement.Points
            assertEquals(text, listOf(mapOf("x" to Expr.num(x0), "y" to Expr.num(y0))), pts.points)
        }
    }
}

class BiquadraticPropertyTest : SolvePropertyBase() {
    @Test fun biquadraticRootsSatisfyTheEquation() {
        val r = Random(505)
        repeat(n) {
            val a = nz(r, -3, 3)
            val b = r.nextInt(-15, 16)
            val c = r.nextInt(-15, 16)
            if (b == 0 && c == 0) return@repeat
            val text = "${a}x^4${term(b, "x^2")}${term(c, "")} = 0"
            val roots = values(solved(text))
            val p = MathEngine.expression("${a}x^4 + ($b)x^2 + ($c)")
            for (x0 in roots) {
                val v = Evaluator.eval(p.substitute("x", x0))
                assertTrue("$text at $x0: $v", v.abs() < BigDecimal("1e-25"))
            }
        }
    }
}
