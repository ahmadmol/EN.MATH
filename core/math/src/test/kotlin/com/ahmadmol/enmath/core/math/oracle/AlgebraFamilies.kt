package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.algebra.AlgebraSteps
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.oracle.Dual.Companion.X

/** Random expressions for `AlgebraSteps` (simplify, expand, factor, rationalize), `Simplifier`, `Algebra.expand`, `equivalent`. */
internal object AlgebraFamilies {
    private val Y = Dual("y", "y")

    val all: List<Family> = listOf(
        Family("algebra.simplify", 450) { g -> simplify(g) },
        Family("algebra.expand", 450) { g -> stepped("algebra.expand", "expand", expandInput(g)) },
        Family("algebra.factor", 450) { g -> stepped("algebra.factor", "factor", factorInput(g)) },
        Family("algebra.rationalize", 250) { g -> stepped("algebra.rationalize", "rationalize", rationalizeInput(g)) },
        Family("expr.simplify", 250) { g ->
            val d = tree(g, 3)
            Case("expr.simplify", "same", d) {
                Out.solved("Simplifier.simplify", EngineCalls.py(Simplifier.simplify(EngineCalls.e(d.app))))
            }
        },
        Family("expr.expand", 150) { g ->
            val d = expandInput(g, twoVars = true)
            Case("expr.expand", "expand", d) { Out.solved("Algebra.expand", EngineCalls.py(Algebra.expand(EngineCalls.e(d.app)))) }
        },
        Family("expr.equivalent", 300) { g -> equivalent(g) }
    )

    private fun stepped(family: String, op: String, d: Dual): Case = Case(family, op, d) {
        EngineCalls.expr(
            when (op) {
                "expand" -> AlgebraSteps.expand(d.app)
                "factor" -> AlgebraSteps.factor(d.app)
                else -> AlgebraSteps.rationalize(d.app)
            }
        )
    }

    private fun sqrt(n: Int) = Dual("√$n", "sqrt($n)")
    private fun lin(a: Int, b: Int) = T.poly(P.of(b, a))

    private fun simplify(g: Gen): Case {
        var rational = true
        val d: Dual = when (g.int(0, 7)) {
            0, 1 -> {
                val a = g.int(-5, 5)
                val num = P.scale(P.mul(P.of(-a, 1), P.of(-g.int(-5, 5), g.pick(1, 1, 2))), q(g.pick(1, 1, 2, -1, 3)))
                val den = P.scale(P.mul(P.of(-a, 1), P.of(-g.int(-5, 5), 1)), q(g.pick(1, 1, 2, 3)))
                T.frac(T.poly(num), T.poly(den))
            }
            2 -> {
                val b = g.int(-6, 6)
                T.frac(T.poly(P.scale(P.of(b, 1), q(g.nz(-4, 6)))), T.poly(P.scale(P.of(b, 1), q(g.nz(-4, 6)))))
            }
            3 -> T.frac(T.lc(q(g.nz(-12, 12)) to Dual.xp(g.int(1, 4))), T.lc(q(g.nz(1, 9)) to Dual.xp(g.int(1, 3))))
            4 -> {
                val p = g.int(-4, 4)
                var r = g.int(-4, 4)
                if (r == p) r = p + 1
                val a = g.nz(-5, 5)
                val b = g.nz(-5, 5)
                Dual("$a/(${lin(1, -p).app}) + ($b)/(${lin(1, -r).app})", "($a)/(${lin(1, -p).py}) + ($b)/(${lin(1, -r).py})")
            }
            5 -> {
                rational = false
                if (g.chance(0.6)) {
                    T.lc(List(g.int(2, 4)) { g.nzRat(-6, 6, 0.8) to null })
                } else {
                    val a = g.nzRat(-5, 5, 0.9)
                    val b = g.nzRat(-5, 5, 0.9)
                    val op = g.pick("*", "/")
                    Dual("($a)$op($b)", "${a.py()}$op${b.py()}")
                }
            }
            6 -> {
                rational = false
                val base = g.pick(2, 3, 5, 6, 7)
                T.lc(List(g.int(2, 3)) { q(g.nz(-4, 4)) to sqrt(base * g.pick(1, 4, 9, 16, 25)) })
            }
            else -> {
                rational = false
                val a = g.int(-5, 5)
                T.lc(
                    q(g.nz(-4, 4)) to Dual("x(${lin(1, a).app})", "x*(${lin(1, a).py})"),
                    q(g.int(-3, 3)) to Dual.xp(2),
                    q(g.int(-9, 9)) to null
                )
            }
        }
        return Case("algebra.simplify", "same", d, mapOf("rational" to rational)) {
            val o = AlgebraSteps.simplify(d.app)
            EngineCalls.expr(o) { mapOf("excluded" to AlgebraSteps.excludedValues(o).map(EngineCalls::py)) }
        }
    }

    private fun expandInput(g: Gen, twoVars: Boolean = false): Dual {
        val a = g.nz(-4, 4)
        val b = g.int(-6, 6)
        val c = g.nz(-3, 3)
        val d = g.int(-6, 6)
        return when (g.int(0, if (twoVars) 8 else 6)) {
            0 -> T.product(q(g.pick(1, 1, 2, -1, 3)), listOf(P.of(b, a) to 1, P.of(d, c) to 1))
            1 -> T.product(Rational.ONE, listOf(P.of(b, a) to g.pick(2, 2, 3)))
            2 -> T.product(Rational.ONE, listOf(P.of(b, a) to 1, P.of(-b, a) to 1))
            3 -> T.lc(q(g.nz(-5, 5)) to lin(1, b).paren(), q(g.nz(-5, 5)) to lin(1, -d).paren(), q(g.int(-5, 5)) to null)
            4 -> T.product(Rational.ONE, listOf(P.of(b, 1) to 1, P.of(g.int(-3, 3), g.int(-3, 3), 1) to 1))
            5 -> {
                val n = g.pick(2, 3, 5)
                val k = g.nz(-4, 4)
                if (g.chance(0.5)) {
                    val sign = if (k < 0) "-" else "+"
                    val coef = if (kotlin.math.abs(k) == 1) "" else "${kotlin.math.abs(k)}"
                    Dual("(x $sign $coef√$n)^2", "(x + ($k)*sqrt($n))**2")
                } else {
                    val p = g.nz(1, 5)
                    val r = g.nz(1, 5)
                    Dual("($p + √$n)($r - √$n)", "($p + sqrt($n))*($r - sqrt($n))")
                }
            }
            6 -> T.product(q(g.pick(1, 2, -1)), listOf(P.of(b, a) to 1, P.of(d, c) to 1, P.of(g.int(-3, 3), 1) to 1))
            7 -> {
                val e1 = T.lc(q(a) to X, q(g.nz(-3, 3)) to Y).paren()
                val e2 = T.lc(q(c) to X, q(g.nz(-3, 3)) to Y).paren()
                val pw = g.pick(1, 1, 2)
                if (pw == 1) Dual(e1.app + e2.app, e1.py + "*" + e2.py) else Dual("${e1.app}${e2.app}^2", "${e1.py}*${e2.py}**2")
            }
            else -> {
                val e1 = T.lc(Rational.ONE to X, q(g.nz(-3, 3)) to Y, q(g.int(-3, 3)) to null).paren()
                val pw = g.pick(2, 3)
                Dual("${e1.app}^$pw", "${e1.py}**$pw")
            }
        }
    }

    private fun factorInput(g: Gen): Dual = when (g.int(0, 9)) {
        0 -> T.poly(P.scale(P.mul(P.pow(P.of(0, 1), g.int(1, 2)), P.of(g.nz(-6, 6), g.nz(-5, 5))), q(g.nz(-6, 6))))
        1 -> {
            val a = g.pick(1, 1, 2, 3, 4, 5)
            val b = g.nz(1, 9)
            if (g.chance(0.7)) T.poly(P.of(-b * b, 0, a * a)) else T.poly(P.of(b * b, 0, -a * a))
        }
        2 -> T.poly(P.scale(P.pow(P.of(g.nz(-7, 7), g.pick(1, 1, 2, 3)), 2), q(g.pick(1, 1, 2, -1))))
        3, 4 -> T.poly(P.scale(P.mul(P.root(g.rat(-6, 6, 0.3)), P.root(g.rat(-6, 6, 0.3))), q(g.pick(1, 1, 1, 2, -1, 3))))
        5 -> T.poly(P.of(-g.pick(2, 3, 5, 6, 7, 10, 11), 0, 1))
        6 -> {
            val b = g.int(-4, 4)
            T.poly(P.of(b * b / 4 + g.int(1, 6), b, 1))
        }
        7 -> {
            var p: List<Rational>
            do {
                p = P.of(g.int(-9, 9), g.int(-9, 9), 1)
                val disc = p[1] * p[1] - Rational.of(4) * p[0]
            } while (disc.signum <= 0 || isSquare(disc))
            T.poly(p)
        }
        8 -> {
            val a = g.int(-5, 5)
            val b = g.int(-5, 5)
            T.poly(P.mul(P.of(0, 1), P.mul(P.of(-a, 1), P.of(-b, 1))))
        }
        else -> if (g.chance(0.5)) {
            val a = g.nz(-5, 5)
            val b = g.nz(-5, 5)
            val k = g.pick(1, 2, 3)
            T.lc(q(k) to Dual("x*y", "x*y"), q(k * b) to X, q(k * a) to Y, q(k * a * b) to null)
        } else {
            val k = g.pick(2, 3, 4, 6)
            T.lc(q(k * g.nz(-4, 4)) to Dual("x^2*y", "x**2*y"), q(k * g.nz(-4, 4)) to Dual("x*y^2", "x*y**2"))
        }
    }

    private fun isSquare(r: Rational): Boolean {
        fun sq(n: java.math.BigInteger) = n.signum() >= 0 && n.sqrt().let { it * it == n }
        return sq(r.num) && sq(r.den)
    }

    private fun rationalizeInput(g: Gen): Dual {
        val n = g.pick(2, 3, 5, 6, 7, 8, 10, 12)
        val k = g.nz(-9, 9)
        return when (g.int(0, 4)) {
            0 -> Dual("$k/√$n", "($k)/sqrt($n)")
            1 -> {
                val a = g.nz(2, 5)
                Dual("$k/($a√$n)", "($k)/($a*sqrt($n))")
            }
            2 -> {
                var a = g.nz(-5, 5)
                if (a * a == n) a += 1
                val s = g.pick("+", "-")
                Dual("$k/($a $s √$n)", "($k)/($a $s sqrt($n))")
            }
            3 -> {
                var m = g.pick(2, 3, 5, 7, 11)
                if (m == n) m = 13
                val s = g.pick("+", "-")
                Dual("$k/(√$m $s √$n)", "($k)/(sqrt($m) $s sqrt($n))")
            }
            else -> {
                val a = g.nz(1, 5)
                var b = g.nz(1, 5)
                if (b * b == n) b += 1
                Dual("($a + √$n)/($b - √$n)", "($a + sqrt($n))/($b - sqrt($n))")
            }
        }
    }

    /** Random expression tree with brackets around every compound operand. */
    private fun tree(g: Gen, depth: Int): Dual {
        if (depth == 0 || g.chance(0.25)) return leaf(g)
        val a = tree(g, depth - 1)
        val b = tree(g, depth - 1)
        fun w(d: Dual) = if (atom(d)) d else d.paren()
        return when (g.int(0, 7)) {
            0, 1 -> Dual("${a.app} + ${w(b).app}", "${a.py} + ${w(b).py}")
            2 -> Dual("${a.app} - ${w(b).app}", "${a.py} - ${w(b).py}")
            3, 4 -> Dual("${w(a).app}*${w(b).app}", "${w(a).py}*${w(b).py}")
            5 -> {
                val den = leaf(g, nonZero = true)
                Dual("${w(a).app}/${w(den).app}", "${w(a).py}/${w(den).py}")
            }
            6 -> {
                val k = g.pick(2, 2, 3, -1)
                Dual("${w(a).app}^${if (k < 0) "($k)" else "$k"}", "${w(a).py}**($k)")
            }
            else -> if (g.chance(0.5)) {
                Dual("e^(${a.app})*e^(${b.app})", "exp(${a.py})*exp(${b.py})")
            } else {
                val k = g.nz(-3, 4)
                Dual("ln(e^(${a.app})) + $k", "log(exp(${a.py})) + $k")
            }
        }
    }

    private fun atom(d: Dual) = d.app.all { it.isLetterOrDigit() || it == '√' || it == '^' } || d.app.startsWith("(") && d.app.endsWith(")")

    private fun leaf(g: Gen, nonZero: Boolean = false): Dual = when (g.int(0, 7)) {
        0, 1 -> X
        2 -> Dual.xp(g.int(2, 3))
        3 -> Dual.num(if (nonZero) g.nz(1, 9) else g.int(1, 9))
        4 -> g.nzRat(1, 5, 1.0).let { Dual("($it)", it.py()) }
        5 -> g.pick(2, 3, 5, 8, 12, 18).let { Dual("√$it", "sqrt($it)") }
        6 -> Dual("e", "E")
        else -> if (nonZero) Dual("x^2", "x**2") else Dual("pi", "pi")
    }

    private fun equivalent(g: Gen): Case {
        val perturb = g.chance(0.5)
        val (a, b) = when (g.int(0, 5)) {
            0, 1 -> {
                val f1 = P.lin(q(g.pick(1, 1, 2, -1, 3)), q(g.int(-6, 6)))
                val f2 = P.lin(q(g.pick(1, 1, 2, -2)), q(g.int(-6, 6)))
                val k = q(g.pick(1, 1, 2, -1))
                var expanded = P.scale(P.mul(f1, f2), k)
                if (perturb) expanded = P.add(expanded, listOf(q(g.nz(-2, 2))))
                T.product(k, listOf(f1 to 1, f2 to 1)) to T.poly(expanded)
            }
            2 -> {
                val p = g.int(-4, 4)
                var r = g.int(-4, 4)
                if (r == p) r = p + 1
                val a0 = g.nz(-5, 5)
                val b0 = g.nz(-5, 5)
                // a/(x − p) + b/(x − r) = (a(x − r) + b(x − p)) / ((x − p)(x − r))
                var num = P.add(P.scale(P.of(-r, 1), q(a0)), P.scale(P.of(-p, 1), q(b0)))
                if (perturb) num = P.add(num, listOf(q(g.nz(-2, 2))))
                val den = P.mul(P.of(-p, 1), P.of(-r, 1))
                Dual("$a0/(${lin(1, -p).app}) + ($b0)/(${lin(1, -r).app})", "($a0)/(${lin(1, -p).py}) + ($b0)/(${lin(1, -r).py})") to
                    T.frac(T.poly(num), T.poly(den))
            }
            3 -> {
                val h = g.nz(-6, 6)
                val sq = T.product(Rational.ONE, listOf(P.of(h, 1) to 2))
                val wrong = if (perturb) P.of(h * h, 0, 1) else P.of(h * h, 2 * h, 1)
                sq to T.poly(wrong)
            }
            else -> {
                val k = g.nz(-3, 3)
                val c = g.nz(1, 4)
                when (g.int(0, 4)) {
                    0 -> Dual("e^(${k}x)*e^($c)", "exp($k*x)*exp($c)") to
                        if (perturb) Dual("e^(${k}x) + e^($c)", "exp($k*x) + exp($c)") else Dual("e^(${k}x + $c)", "exp($k*x + $c)")
                    1 -> Dual("√(x^2)", "sqrt(x**2)") to if (perturb) Dual("x", "x") else Dual("|x|", "Abs(x)")
                    2 -> Dual("sin(x)^2 + cos(x)^2", "sin(x)**2 + cos(x)**2") to if (perturb) Dual("2", "2") else Dual("1", "1")
                    3 -> Dual("sin(2x)", "sin(2*x)") to
                        if (perturb) Dual("2sin(x)", "2*sin(x)") else Dual("2sin(x)cos(x)", "2*sin(x)*cos(x)")
                    else -> Dual("ln(e^(${k}x))", "log(exp($k*x))") to
                        if (perturb) Dual("${k + 1}x", "${k + 1}*x") else Dual("${k}x", "$k*x")
                }
            }
        }
        return Case("expr.equivalent", "equivalent", Dual("${a.app} ≡ ${b.app}", "${a.py} ≡ ${b.py}"), mapOf("a" to a.py, "b" to b.py)) {
            val r = MathEngine.equivalent(a.app, b.app)
            Out.solved(r.method.name, r.verdict.name)
        }
    }
}
