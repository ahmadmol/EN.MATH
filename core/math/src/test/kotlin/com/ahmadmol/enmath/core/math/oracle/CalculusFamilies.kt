package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.calculus.Antiderivative
import com.ahmadmol.enmath.core.math.calculus.DerivativeSteps
import com.ahmadmol.enmath.core.math.calculus.Integral
import com.ahmadmol.enmath.core.math.calculus.Limit
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.Side
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.oracle.Dual.Companion.X
import com.ahmadmol.enmath.core.math.sequence.Sequences

/** Random functions for derivatives, antiderivatives, definite integrals, limits and sums of sequences. */
internal object CalculusFamilies {
    val all: List<Family> = listOf(
        Family("calculus.derivative", 650) { g ->
            val f = derivativeInput(g)
            Case("calculus.derivative", "derivative", f) { EngineCalls.expr(DerivativeSteps.of(EngineCalls.e(f.app))) }
        },
        Family("calculus.antiderivative", 400) { g ->
            val f = antiderivativeInput(g)
            Case("calculus.antiderivative", "antiderivative", f) { EngineCalls.expr(Antiderivative.of(EngineCalls.e(f.app))) }
        },
        Family("calculus.integral", 350) { g -> integral(g) },
        Family("calculus.limit", 450) { g -> limit(g) },
        Family("sequence.sum", 250) { g -> sequenceSum(g) }
    )

    private fun lin(a: Int, b: Int) = T.poly(P.of(b, a))
    private fun poly(g: Gen, deg: Int, fractions: Double = 0.2): List<Rational> =
        P.trim(List(deg) { g.rat(-6, 6, fractions) } + g.nzRat(-5, 5, fractions))
    private fun fn(name: String, inner: Dual) = Dual("$name(${inner.app})", "$name(${inner.py})")
    private fun exp(inner: Dual) = Dual("e^(${inner.app})", "exp(${inner.py})")
    private fun ln(inner: Dual) = Dual("ln(${inner.app})", "log(${inner.py})")
    private fun sqrt(inner: Dual) = Dual("√(${inner.app})", "sqrt(${inner.py})")
    private fun pow(base: Dual, n: Int) = Dual("${base.app}^${if (n < 0) "($n)" else "$n"}", "${base.py}**($n)")
    private fun times(a: Dual, b: Dual) = Dual("${a.app}*${b.app}", "${a.py}*${b.py}")
    private fun scaled(k: Int, d: Dual) = if (k == 1) d else T.lc(q(k) to d)

    // ---------------------------------------------------------------- derivatives

    private fun derivativeInput(g: Gen): Dual = when (g.int(0, 12)) {
        0, 1 -> T.poly(poly(g, g.int(1, 5)))
        2 -> scaled(g.pick(1, 1, 2, -3), pow(lin(g.nz(-4, 4), g.int(-5, 5)).paren(), g.pick(-3, -2, -1, 2, 3, 4, 5, 6)))
        3 -> sqrt(if (g.chance(0.5)) lin(g.nz(-4, 4), g.int(-5, 5)) else T.poly(P.of(g.int(1, 9), 0, 1)))
        4 -> times(lin(g.nz(-4, 4), g.int(-5, 5)).paren(), exp(lin(g.nz(-3, 3), g.int(-2, 2))))
        5 -> exp(T.poly(P.of(g.int(-3, 3), g.int(-4, 4), g.nz(-2, 2))))
        6 -> if (g.chance(0.5)) ln(lin(g.nz(-4, 4), g.int(-5, 5))) else ln(T.poly(P.of(g.int(1, 9), 0, 1)))
        7 -> T.frac(lin(g.nz(-4, 4), g.int(-5, 5)), lin(g.nz(-3, 3), g.int(-5, 5)))
        8 -> if (g.chance(0.5)) {
            T.frac(T.poly(P.of(g.int(-5, 5), g.int(-4, 4), g.nz(-3, 3))), lin(1, g.int(-5, 5)))
        } else {
            T.frac(Dual.num(g.nz(-5, 5)), T.poly(P.of(g.int(1, 6), 0, 1)))
        }
        9 -> scaled(g.pick(1, 2, -1), fn(g.pick("sin", "cos", "tan"), lin(g.nz(-3, 3), g.int(-2, 2))))
        10 -> when (g.int(0, 2)) {
            0 -> times(Dual.xp(g.int(1, 2)), fn(g.pick("sin", "cos"), X))
            1 -> pow(fn(g.pick("sin", "cos"), X), 2)
            else -> times(fn("sin", X), fn("cos", X))
        }
        11 -> when (g.int(0, 3)) {
            0 -> times(Dual.xp(g.int(1, 3)), ln(X))
            1 -> T.frac(ln(X), Dual.xp(g.int(1, 2)))
            2 -> pow(ln(X), 2)
            else -> g.pick(2, 3, 10).let { b -> Dual("$b^x", "$b**x") }
        }
        else -> {
            val a = T.poly(poly(g, g.int(1, 3)))
            val b = derivativeInput(g)
            Dual("${a.app} + ${b.app}", "${a.py} + ${b.py}")
        }
    }

    // ---------------------------------------------------------------- antiderivatives

    /** Integrands of the pattern table, continuous on the reals unless [pole] is allowed. */
    private fun antiderivativeInput(g: Gen, pole: Boolean = true): Dual = when (g.int(0, if (pole) 12 else 8)) {
        0, 1 -> T.poly(poly(g, g.int(0, 4)))
        2 -> scaled(g.pick(1, 2, -3), pow(lin(g.nz(-4, 4), g.int(-5, 5)).paren(), g.pick(2, 3, 4, 5)))
        3 -> scaled(g.pick(1, 1, 3, -2), exp(lin(g.nz(-3, 3), g.int(-3, 3))))
        4 -> scaled(g.pick(1, 2, -1), fn(g.pick("sin", "cos"), lin(g.nz(-3, 3), g.int(-2, 2))))
        5 -> {
            val c = g.nz(1, 6)
            val n = g.pick(2, 3, 4, -2, -3)
            val k = g.pick(1, 2, 3, -1)
            Dual("${k * 2}x(x^2 + $c)^${if (n < 0) "($n)" else "$n"}", "${k * 2}*x*(x**2 + $c)**($n)")
        }
        6 -> {
            val k = g.pick(1, 3, 2)
            times(Dual("${k}x", "$k*x"), exp(T.poly(P.of(0, 0, g.pick(1, -1)))))
        }
        7 -> {
            val c = g.nz(1, 6)
            Dual("x/√(x^2 + $c)", "x/sqrt(x**2 + $c)")
        }
        8 -> {
            val a = g.nz(1, 3)
            val c = g.int(1, 9)
            T.frac(T.poly(P.of(0, 2 * a)), T.poly(P.of(c, 0, a)))
        }
        9 -> scaled(g.pick(1, 2, -4), T.frac(Dual.num(1), lin(g.nz(-4, 4), g.int(-5, 5))))
        10 -> scaled(g.pick(1, 2, 3), pow(lin(g.nz(-3, 3), g.int(-5, 5)).paren(), g.pick(-2, -3)))
        11 -> g.pick(
            Dual("√x", "sqrt(x)"),
            Dual("1/√x", "1/sqrt(x)"),
            Dual("1/x^2", "1/x**2"),
            Dual("1/cos(x)^2", "1/cos(x)**2"),
            Dual("1 + tan(x)^2", "1 + tan(x)**2")
        )
        else -> g.pick(
            Dual("x*e^x", "x*exp(x)"),
            Dual("ln(x)", "log(x)"),
            Dual("1/(x^2 - 1)", "1/(x**2 - 1)"),
            Dual("x*sin(x)", "x*sin(x)"),
            Dual("e^(x^2)", "exp(x**2)"),
            Dual("tan(x)", "tan(x)")
        )
    }

    // ---------------------------------------------------------------- definite integrals

    private fun integral(g: Gen): Case {
        val form = g.int(0, 6)
        val (f, bounds) = when (form) {
            0, 1, 2 -> {
                val a = g.int(-3, 3)
                val b = if (g.chance(0.85)) a + g.int(1, 4) else a - g.int(0, 2)
                antiderivativeInput(g, pole = false) to (Dual.num(a) to Dual.num(b))
            }
            3 -> {
                // 1/(ax + b): sometimes the interval contains the pole (no improper integrals: Unsupported)
                val a = g.nz(-3, 3)
                val b = g.int(-5, 5)
                val lo = g.int(-4, 3)
                T.frac(Dual.num(g.nz(-4, 4)), lin(a, b)) to (Dual.num(lo) to Dual.num(lo + g.int(1, 3)))
            }
            4 -> g.pick(Dual("1/x", "1/x"), Dual("2/x", "2/x"), Dual("1/(x + 1)", "1/(x + 1)")).let {
                it to
                    g.pick(
                        Dual.num(1) to Dual("e", "E"),
                        Dual.num(1) to Dual("e^2", "E**2"),
                        Dual.num(2) to Dual.num(4),
                        Dual.num(1) to Dual.num(3)
                    )
            }
            5 -> scaled(g.pick(1, 2), fn(g.pick("sin", "cos"), g.pick(X, Dual("2x", "2*x")))) to
                g.pick(
                    Dual.num(0) to Dual("pi", "pi"),
                    Dual.num(0) to Dual("pi/2", "pi/2"),
                    Dual("pi/6", "pi/6") to Dual("pi/3", "pi/3"),
                    Dual("-pi/4", "-pi/4") to Dual("pi/4", "pi/4")
                )
            else -> exp(lin(g.nz(-2, 2), 0)) to
                g.pick(Dual.num(0) to Dual.num(1), Dual.num(0) to Dual("ln(2)", "log(2)"), Dual.num(-1) to Dual.num(1))
        }
        val (a, b) = bounds
        return Case("calculus.integral", "integral", f, mapOf("a" to a.py, "b" to b.py, "a_app" to a.app, "b_app" to b.app)) {
            EngineCalls.expr(Integral.definite(EngineCalls.e(f.app), "x", EngineCalls.e(a.app), EngineCalls.e(b.app)))
        }
    }

    // ---------------------------------------------------------------- limits

    private fun limit(g: Gen): Case {
        var side = Side.BOTH
        val (f, point) = when (g.int(0, 9)) {
            0, 1 -> {
                val p = poly(g, g.int(0, 3), 0.0)
                val qq = poly(g, g.int(0, 3), 0.0).let { if (it.size == 1) P.of(g.int(-3, 3), 1) else it }
                T.frac(T.poly(p), T.poly(qq)) to g.pick("oo", "-oo")
            }
            2, 3 -> {
                val r = g.int(-4, 4)
                val m = g.pick(1, 1, 2)
                val num = P.mul(P.pow(P.of(-r, 1), g.pick(1, 1, 2)), poly(g, g.int(0, 1), 0.0))
                val den = P.mul(P.pow(P.of(-r, 1), m), poly(g, g.int(0, 1), 0.0))
                side = g.pick(Side.BOTH, Side.BOTH, Side.LEFT, Side.RIGHT)
                T.frac(T.poly(num), T.poly(den)) to "$r"
            }
            4 -> {
                val r = g.int(-4, 4)
                var num = poly(g, g.int(0, 2), 0.0)
                if (P.eval(num, q(r)).isZero) num = P.add(num, P.of(1))
                side = g.pick(Side.BOTH, Side.LEFT, Side.RIGHT)
                T.frac(T.poly(num), T.poly(P.pow(P.of(-r, 1), g.pick(1, 2)))) to "$r"
            }
            5 -> T.frac(T.poly(poly(g, g.int(0, 2), 0.0)), T.poly(poly(g, g.int(1, 2), 0.0))) to "${g.int(-3, 3)}"
            6 -> T.poly(poly(g, g.int(1, 4), 0.0)) to g.pick("oo", "-oo")
            7 -> {
                val a = g.int(-6, 6)
                val b = g.int(0, 9)
                when (g.int(0, 2)) {
                    0 -> Dual("${sqrt(T.poly(P.of(b, a, 1))).app} - x", "${sqrt(T.poly(P.of(b, a, 1))).py} - x") to "oo"
                    1 -> {
                        val s = g.int(1, 4)
                        Dual("(√(x + ${s * s}) - $s)/x", "(sqrt(x + ${s * s}) - $s)/x") to "0"
                    }
                    else -> {
                        val k = g.nz(1, 3)
                        val root = sqrt(T.poly(P.of(b, 0, 1)))
                        Dual("${root.app}/(${lin(k, a).app})", "${root.py}/(${lin(k, a).py})") to g.pick("oo", "-oo")
                    }
                }
            }
            8 -> {
                val a = g.nz(-4, 4)
                g.pick(
                    Dual("sin(${a}x)/x", "sin($a*x)/x"),
                    Dual("(e^(${a}x) - 1)/x", "(exp($a*x) - 1)/x"),
                    Dual("ln(1 + ${a}x)/x".replace("+ -", "- "), "log(1 + ($a)*x)/x"),
                    Dual("(1 - cos(${a}x))/x^2", "(1 - cos($a*x))/x**2"),
                    Dual("tan(${a}x)/x", "tan($a*x)/x")
                ) to "0"
            }
            else -> {
                val n = g.int(1, 3)
                when (g.int(0, 4)) {
                    0 -> Dual("x^$n*e^(-x)", "x**$n*exp(-x)") to "oo"
                    1 -> Dual("e^x/x^$n", "exp(x)/x**$n") to "oo"
                    2 -> Dual("ln(x)/x^$n", "log(x)/x**$n") to "oo"
                    3 -> {
                        side = Side.RIGHT
                        Dual("x^$n*ln(x)", "x**$n*log(x)") to "0"
                    }
                    else -> Dual("x^$n*e^x", "x**$n*exp(x)") to "-oo"
                }
            }
        }
        val pointPy = point
        return Case("calculus.limit", "limit", f, mapOf("point" to pointPy, "side" to side.name)) {
            val p = when (point) {
                "oo" -> LimitPoint.PlusInfinity
                "-oo" -> LimitPoint.MinusInfinity
                else -> LimitPoint.At(EngineCalls.e(point))
            }
            EngineCalls.limit(Limit.of(EngineCalls.e(f.app), "x", p, side))
        }
    }

    // ---------------------------------------------------------------- sums of sequences

    private fun sequenceSum(g: Gen): Case {
        val n = Dual("n", "n")
        val u: Dual = when (g.int(0, 9)) {
            in 0..3 -> T.poly(P.of(g.int(-9, 9), g.nz(-5, 5)), "n")
            in 4..7 -> {
                val c = g.nz(-5, 5)
                val qv = g.pick(q(2), q(3), q(-2), q(1, 2), q(1, 3), q(-1, 2), q(2, 3), q(5))
                val base = if (qv.isInteger && qv.signum > 0) Dual("$qv", "$qv") else Dual("($qv)", "(${qv.py()})")
                val shift = g.pick(0, 0, 1, -1)
                val e = if (shift == 0) "n" else "(n ${if (shift > 0) "+" else "-"} ${kotlin.math.abs(shift)})"
                val pw = Dual("${base.app}^$e", "${base.py}**$e")
                if (c == 1) pw else Dual("$c*${pw.app}", "$c*${pw.py}")
            }
            8 -> T.poly(P.of(g.int(-3, 3), g.int(-3, 3), g.nz(-2, 2)), "n")
            else -> Dual("1/(n + 1)", "1/(n + 1)")
        }
        val from = g.pick(0, 0, 1, 1, 2)
        val to = when (g.int(0, 4)) {
            0, 1 -> Dual.num(from + g.int(3, 30))
            2 -> n
            3 -> Dual("n - 1", "n - 1")
            else -> Dual("n + 1", "n + 1")
        }
        return Case("sequence.sum", "seqsum", u, mapOf("from" to from, "to" to to.py)) {
            EngineCalls.expr(Sequences.sum(EngineCalls.e(u.app), from, EngineCalls.e(to.app)))
        }
    }
}
