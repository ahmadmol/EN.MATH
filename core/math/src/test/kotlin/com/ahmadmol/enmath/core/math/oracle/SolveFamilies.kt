package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.oracle.Dual.Companion.X
import com.ahmadmol.enmath.core.math.solve.Method

/** Random equations, inequalities and systems for `Solver.solution` (the solver template families). */
internal object SolveFamilies {
    private val INEQ = listOf("<", "<=", ">", ">=")
    private val Y = Dual("y", "y")
    private val Z = Dual("z", "z")
    private val EX = Dual("e^x", "exp(x)")
    private val E2X = Dual("e^(2x)", "exp(2*x)")
    private val LNX = Dual("ln(x)", "log(x)")
    private val LNX2 = Dual("ln(x)^2", "log(x)**2")

    private fun case(family: String, rel: Dual, method: Method? = null) =
        Case(family, "solve", rel, mapOf("method" to method?.id)) { EngineCalls.solve(rel.app, method) }

    private fun cst(k: Int) = q(k) to null
    private fun lin(a: Int, b: Int) = T.poly(P.of(b, a))
    private fun exp(inner: Dual) = Dual("e^(${inner.app})", "exp(${inner.py})")
    private fun ln(inner: Dual) = Dual("ln(${inner.app})", "log(${inner.py})")
    private fun abs(inner: Dual) = Dual("|${inner.app}|", "Abs(${inner.py})")

    val all: List<Family> = listOf(
        Family("solve.linear", 700) { g -> case("solve.linear", linear(g, "=")) },
        Family("solve.linear_inequality", 500) { g -> case("solve.linear_inequality", linear(g, g.pick(INEQ))) },
        Family("solve.quadratic", 1100) { g -> quadratic(g) },
        Family("solve.system2", 450) { g -> system2(g) },
        Family("solve.system3", 250) { g -> system3(g) },
        Family("solve.sign_table", 550) { g -> case("solve.sign_table", signTable(g)) },
        Family("solve.rational", 300) { g -> case("solve.rational", rational(g)) },
        Family("solve.exp_log", 400) { g -> case("solve.exp_log", expLog(g)) },
        Family("solve.biquadratic", 250) { g -> biquadratic(g) },
        Family("solve.abs", 350) { g -> case("solve.abs", absValue(g)) },
        Family("solve.polynomial", 250) { g -> case("solve.polynomial", polynomial(g)) }
    )

    private fun linear(g: Gen, op: String): Dual = when (g.int(0, 6)) {
        0, 1 -> {
            val a = g.nz(-9, 9)
            var c = g.int(-9, 9)
            if (c == a) c = a - 1
            T.rel(T.lc(q(a) to X, cst(g.int(-20, 20))), op, T.lc(q(c) to X, cst(g.int(-20, 20))))
        }
        2 -> {
            val k = g.nz(-5, 5)
            var m = g.nz(-5, 5)
            val mx = g.pick(1, 2)
            if (k == m * mx) m += 1
            T.rel(
                T.lc(q(k) to lin(1, g.int(-6, 6)).paren(), cst(g.int(-9, 9))),
                op,
                T.lc(q(m) to lin(mx, g.int(-6, 6)).paren(), cst(g.int(-9, 9)))
            )
        }
        3 -> {
            val p = g.pick(2, 3, 4, 5)
            var r = g.pick(2, 3, 4, 6)
            if (r == p) r = p + 1
            T.rel(
                T.lc(q(1, p) to lin(g.nz(-4, 4), g.int(-6, 6)).paren(), q(g.pick(1, -1), r) to lin(g.nz(-4, 4), g.int(-6, 6)).paren()),
                op,
                Dual.num(g.int(-5, 5))
            )
        }
        4 -> {
            // 0·x op c after simplification: ∅ or ℝ
            val k = g.nz(-4, 4)
            val b = g.int(-6, 6)
            val shift = g.pick(0, 0, g.int(-3, 3))
            T.rel(T.lc(q(k) to lin(1, b).paren()), op, T.lc(q(k) to X, cst(k * b + shift)))
        }
        5 -> {
            val p = g.pick(2, 3, 4)
            var r = g.pick(2, 3, 5, 6)
            if (r == p) r = 7
            T.rel(T.lc(q(1, p) to X, q(-1, r) to X), op, Dual.num(g.rat(-5, 5)))
        }
        else -> {
            val a = g.nzRat(-5, 5, 0.6)
            val c0 = g.rat(-5, 5, 0.6)
            T.rel(T.lc(a to X, g.rat(-6, 6, 0.5) to null), op, T.lc(if (c0 == a) c0 + Rational.ONE to X else c0 to X, g.rat(-6, 6) to null))
        }
    }

    private fun quadratic(g: Gen): Case {
        val method = g.pick(null, null, null, Method.DISCRIMINANT, Method.FACTORING, Method.CANONICAL_FORM)
        val form = g.int(0, 7)
        if (form == 6 && (method == null || method == Method.FACTORING)) {
            val f1 = P.lin(q(g.pick(1, 1, 2, 3, -1)), q(g.int(-7, 7)))
            val f2 = P.lin(q(g.pick(1, 1, 2, -2)), q(g.int(-7, 7)))
            return case("solve.quadratic", T.rel(T.product(q(g.pick(1, 1, 2, -1)), listOf(f1 to 1, f2 to 1)), "=", Dual.num(0)), method)
        }
        if (form == 7) {
            val h = g.int(-6, 6)
            val sq = T.product(q(g.pick(1, 1, 2)), listOf(P.of(-h, 1) to 2))
            return case("solve.quadratic", T.rel(sq, "=", Dual.num(g.int(-4, 12))), method)
        }
        val std: List<Rational> = when (form) {
            0, 1 -> P.scale(P.mul(P.root(g.rat(-6, 6, 0.4)), P.root(g.rat(-6, 6, 0.4))), q(g.pick(1, 1, 1, 2, -1, 3)))
            2 -> listOf(g.rat(-12, 12, 0.1), g.rat(-12, 12, 0.1), g.nzRat(-6, 6, 0.1))
            3 -> listOf(g.nzRat(-16, 16, 0.1), Rational.ZERO, g.nzRat(-4, 4, 0.1))
            4 -> listOf(Rational.ZERO, g.nzRat(-9, 9, 0.1), g.nzRat(-4, 4, 0.1))
            else -> P.scale(P.pow(P.lin(q(g.pick(1, 1, 2, 3)), q(g.int(-7, 7))), 2), q(g.pick(1, 1, -1, 2)))
        }
        val rhs = if (g.chance(
                0.3
            )
        ) {
            listOf(g.rat(-5, 5, 0.0), g.rat(-4, 4, 0.0), if (g.chance(0.3)) g.rat(-2, 2, 0.0) else Rational.ZERO)
        } else {
            P.of(0)
        }
        return case("solve.quadratic", T.rel(T.poly(P.add(std, rhs)), "=", T.poly(rhs)), method)
    }

    private fun linearEq(cs: List<Int>, vars: List<Dual>, rhs: Int): Dual = T.rel(
        T.lc(
            cs.indices.map {
                q(cs[it]) to vars[it]
            }
        ),
        "=",
        Dual.num(rhs)
    )

    private fun system2(g: Gen): Case {
        val method = g.pick(null, Method.SUBSTITUTION, Method.ELIMINATION)
        val (x0, y0) = g.int(-6, 6) to g.int(-6, 6)
        var a = listOf(g.nz(-6, 6), g.nz(-6, 6))
        var b = listOf(g.int(-6, 6), g.nz(-6, 6))
        val singular = g.chance(0.1)
        val k = g.pick(2, 3, -1, -2)
        if (singular) {
            b = a.map { it * k }
        } else if (a[0] * b[1] - a[1] * b[0] == 0) {
            a = listOf(a[0], a[1] + 1)
            if (a[0] * b[1] - a[1] * b[0] == 0) b = listOf(b[0] + 1, b[1])
        }
        val ea = a[0] * x0 + a[1] * y0
        val eb = b[0] * x0 + b[1] * y0
        val rhsB = when {
            singular -> if (g.chance(0.5)) ea * k else ea * k + g.nz(-3, 3)
            g.chance(0.25) -> eb + g.nz(-3, 3) // a rational solution
            else -> eb
        }
        val xy = listOf(X, Y)
        val e1 = if (g.chance(0.2) && a[1] != 0) {
            // y alone on one side: a1·y = e − a0·x
            T.rel(T.lc(q(a[1]) to Y), "=", T.lc(q(-a[0]) to X, cst(ea)))
        } else {
            linearEq(a, xy, ea)
        }
        val e2 = linearEq(b, xy, rhsB)
        return Case("solve.system2", "system", Dual("${e1.app}; ${e2.app}", "${e1.py}; ${e2.py}"), mapOf("method" to method?.id)) {
            EngineCalls.solve("${e1.app}; ${e2.app}", method)
        }
    }

    private fun det3(m: List<List<Int>>): Int = m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) -
        m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0]) +
        m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0])

    private fun system3(g: Gen): Case {
        val method = g.pick(null, Method.ELIMINATION)
        val sol = List(3) { g.int(-5, 5) }
        var m: List<List<Int>>
        val singular = g.chance(0.08)
        while (true) {
            m = List(3) { List(3) { g.int(-4, 4) } }
            if (m.any { row -> row.all { it == 0 } } || (0..2).any { j -> m.all { it[j] == 0 } }) continue
            if (singular) {
                val k = g.pick(1, 2, -1)
                m = listOf(m[0], m[1], m[0].zip(m[1]) { p, r -> p + k * r })
                break
            }
            if (det3(m) != 0) break
        }
        val vars = listOf(X, Y, Z)
        val rhs = m.map { row -> row.indices.sumOf { row[it] * sol[it] } }.toMutableList()
        if (singular && g.chance(0.5)) rhs[2] += g.nz(-3, 3)
        if (!singular && g.chance(0.2)) rhs[g.int(0, 2)] += g.nz(-2, 2)
        val eqs = m.indices.map { linearEq(m[it], vars, rhs[it]) }
        val text = Dual(eqs.joinToString("; ") { it.app }, eqs.joinToString("; ") { it.py })
        return Case("solve.system3", "system", text, mapOf("method" to method?.id)) { EngineCalls.solve(text.app, method) }
    }

    private fun linFactor(g: Gen): List<Rational> = P.lin(q(g.pick(1, 1, 1, 2, 3, -1, -2)), q(g.int(-6, 6)))

    private fun quadFactor(g: Gen): List<Rational> = when (g.int(0, 3)) {
        0 -> P.of(g.int(1, 5), 0, 1)
        1 -> P.of(-g.pick(2, 3, 5, 7), 0, 1)
        2 -> P.of(g.int(-6, 6), g.int(-6, 6), 1)
        else -> P.of(g.int(1, 9), g.int(-3, 3), -1)
    }

    private fun factors(g: Gen, n: Int, quad: Boolean): List<Pair<List<Rational>, Int>> =
        List(n) { (if (quad && it == 0) quadFactor(g) else linFactor(g)) to (if (g.chance(0.15)) 2 else 1) }

    private fun signTable(g: Gen): Dual {
        val op = g.pick(INEQ)
        return when (g.int(0, 6)) {
            0, 1 -> T.rel(T.product(q(g.pick(1, 1, 1, -1, 2, -3)), factors(g, g.int(2, 3), false)), op, Dual.num(0))
            2 -> {
                val num = T.product(Rational.ONE, factors(g, g.int(1, 2), false))
                val den = T.product(Rational.ONE, factors(g, g.int(1, 2), false))
                T.rel(T.frac(num, den), op, Dual.num(0))
            }
            3 -> T.rel(
                T.poly(listOf(g.rat(-12, 12, 0.0), g.rat(-9, 9, 0.0), g.nzRat(-4, 4, 0.0))),
                op,
                Dual.num(if (g.chance(0.3)) g.int(-5, 5) else 0)
            )
            4 -> T.rel(T.product(Rational.ONE, factors(g, g.int(1, 2), true)), op, Dual.num(0))
            5 -> T.rel(T.frac(lin(g.nz(-4, 4), g.int(-6, 6)), lin(g.nz(-3, 3), g.int(-6, 6))), op, Dual.num(g.nz(-4, 4)))
            else -> T.rel(Dual.xp(2), op, Dual.num(g.int(-3, 16)))
        }
    }

    private fun rational(g: Gen): Dual = when (g.int(0, 5)) {
        0 -> T.rel(T.frac(lin(g.nz(-5, 5), g.int(-6, 6)), lin(g.nz(-4, 4), g.int(-6, 6))), "=", Dual.num(g.rat(-5, 5)))
        1 -> {
            val p = g.int(-5, 5)
            var r = g.int(-5, 5)
            if (r == p) r = p + 2
            T.rel(T.frac(Dual.num(g.nz(-6, 6)), lin(1, -p)), "=", T.frac(Dual.num(g.nz(-6, 6)), lin(1, -r)))
        }
        2 -> {
            val p = g.int(-4, 4)
            var r = g.int(-4, 4)
            if (r == p) r = p + 1
            val a = g.nz(-5, 5)
            val b = g.int(1, 5)
            val lhs = Dual("$a/(${lin(1, -p).app}) + $b/(${lin(1, -r).app})", "($a)/(${lin(1, -p).py}) + ($b)/(${lin(1, -r).py})")
            T.rel(lhs, "=", Dual.num(g.int(-3, 3)))
        }
        3 -> {
            val p = g.nz(-5, 5)
            T.rel(T.frac(T.poly(P.of(-p * p, 0, 1)), lin(1, -p)), "=", Dual.num(g.int(-8, 8)))
        }
        4 -> {
            val a = g.nz(-9, 9)
            val b = g.int(-7, 7)
            Dual("x + ($a)/x = $b", "x + ($a)/x = $b")
        }
        else -> {
            val p = g.int(-4, 4)
            val num = T.poly(P.of(g.int(-6, 6), g.int(-4, 4), g.pick(1, 2)))
            T.rel(T.frac(num, T.poly(P.mul(P.of(-p, 1), P.of(g.int(-4, 4), 1)))), "=", T.frac(Dual.num(g.nz(-4, 4)), lin(1, -p)))
        }
    }

    private fun expLog(g: Gen): Dual {
        val op = g.pick(INEQ)
        return when (g.int(0, 10)) {
            0 -> T.rel(exp(lin(g.nz(-4, 4), g.int(-6, 6))), "=", exp(lin(g.int(-4, 4), g.int(-6, 6))))
            1 -> T.rel(T.lc(q(g.pick(1, 1, 2, 3, -2)) to exp(lin(g.nz(-3, 3), g.int(-4, 4)))), "=", Dual.num(g.int(-4, 9)))
            2 -> {
                val t1 = g.rat(-3, 6, 0.2)
                val t2 = g.rat(-3, 6, 0.2)
                val k = g.pick(1, 1, 2)
                val p = P.scale(P.mul(P.lin(Rational.ONE, -t1), P.lin(Rational.ONE, -t2)), q(k))
                val c = P.scale(p, Rational.of(p.fold(1L) { acc, r -> lcm(acc, r.den.toLong()) }))
                T.rel(T.lc(c[2] to E2X, c[1] to EX, c[0] to null), "=", Dual.num(0))
            }
            3 -> T.rel(ln(lin(g.nz(-4, 4), g.int(-6, 6))), "=", ln(lin(g.nz(-4, 4), g.int(-6, 6))))
            4 -> T.rel(ln(lin(g.nz(-4, 4), g.int(-6, 6))), "=", Dual.num(g.int(-2, 3)))
            5 -> {
                val t1 = g.int(-3, 3)
                val t2 = g.int(-3, 3)
                T.rel(T.lc(Rational.ONE to LNX2, q(-(t1 + t2)) to LNX, cst(t1 * t2)), "=", Dual.num(0))
            }
            6 -> T.rel(exp(lin(g.nz(-4, 4), g.int(-6, 6))), op, exp(lin(g.int(-4, 4), g.int(-6, 6))))
            7 -> T.rel(exp(lin(g.nz(-4, 4), g.int(-6, 6))), op, Dual.num(g.int(-2, 9)))
            8 -> T.rel(ln(lin(g.nz(-4, 4), g.int(-6, 6))), op, Dual.num(g.int(-2, 3)))
            9 -> T.rel(ln(lin(g.nz(-4, 4), g.int(-6, 6))), op, ln(lin(g.nz(-4, 4), g.int(-6, 6))))
            else -> {
                val a = g.int(-4, 4)
                val b = g.int(1, 12)
                Dual("ln(x) + ln(${lin(1, a).app}) = ln($b)", "log(x) + log(${lin(1, a).py}) = log($b)")
            }
        }
    }

    private fun lcm(a: Long, b: Long): Long = a / java.math.BigInteger.valueOf(a).gcd(java.math.BigInteger.valueOf(b)).toLong() * b

    private fun biquadratic(g: Gen): Case {
        val method = g.pick(null, null, Method.SUBSTITUTION)
        val c: List<Rational> = when (g.int(0, 3)) {
            0, 1 -> {
                val t1 = g.pick(q(-4), q(-1), q(0), q(1), q(2), q(3), q(4), q(5), q(9), q(1, 4), q(9, 4))
                val t2 = g.pick(q(-2), q(1), q(2), q(4), q(6), q(16), q(1, 9), q(3))
                val p = P.mul(
                    P.root(t1).let {
                        listOf(it[0], Rational.ZERO, it[1])
                    },
                    P.root(t2).let { listOf(it[0], Rational.ZERO, it[1]) }
                )
                P.scale(p, q(g.pick(1, 1, -1, 2)))
            }
            2 -> listOf(g.rat(-12, 12, 0.0), Rational.ZERO, g.rat(-9, 9, 0.0), Rational.ZERO, g.nzRat(-3, 3, 0.0))
            else -> listOf(q(-g.int(-3, 20)), Rational.ZERO, Rational.ZERO, Rational.ZERO, Rational.ONE)
        }
        val rel = if (c.size == 5 && c[1].isZero && c[2].isZero && c[3].isZero && g.chance(0.5)) {
            T.rel(T.lc(c[4] to Dual.xp(4)), "=", Dual.num(-c[0]))
        } else {
            T.rel(T.poly(c), "=", Dual.num(0))
        }
        return case("solve.biquadratic", rel, method)
    }

    private fun absValue(g: Gen): Dual {
        val op = g.pick("=", "=", "<", "<=", ">", ">=")
        val inner = lin(g.nz(-5, 5), g.int(-8, 8))
        return when (g.int(0, 9)) {
            in 0..4 -> T.rel(abs(inner), op, Dual.num(g.int(-3, 9)))
            in 5..8 -> T.rel(T.lc(q(g.pick(1, 2, 3, -2)) to abs(inner), cst(g.int(-5, 5))), op, Dual.num(g.int(-5, 9)))
            else -> T.rel(abs(inner), op, lin(g.nz(-3, 3), g.int(-5, 5)))
        }
    }

    private fun polynomial(g: Gen): Dual = when (g.int(0, 6)) {
        0, 1 -> {
            val roots = List(3) { g.rat(-5, 5, 0.25) }
            T.rel(T.poly(P.scale(roots.map(P::root).reduce(P::mul), q(g.pick(1, 1, -1, 2)))), "=", Dual.num(0))
        }
        2 -> T.rel(T.product(q(g.pick(1, 1, 2, -1)), factors(g, 3, false)), "=", Dual.num(0))
        3 -> T.rel(T.poly(P.mul(P.root(g.rat(-4, 4, 0.2)), quadFactor(g))), "=", Dual.num(0))
        4 -> T.rel(T.poly(listOf(g.rat(-9, 9, 0.0), g.rat(-9, 9, 0.0), g.rat(-5, 5, 0.0), g.nzRat(-3, 3, 0.0))), "=", Dual.num(0))
        5 -> T.rel(
            Dual.xp(3),
            "=",
            if (g.chance(0.5)) {
                Dual.xp(1).let {
                    T.lc(q(g.pick(1, 4, 9, -1, 2)) to it)
                }
            } else {
                Dual.num(g.int(-30, 30))
            }
        )
        else -> {
            val roots = List(4) { g.rat(-4, 4, 0.0) }
            T.rel(T.poly(roots.map(P::root).reduce(P::mul)), "=", Dual.num(0))
        }
    }
}
