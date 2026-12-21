package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.calculator.AngleUnit
import com.ahmadmol.enmath.core.math.calculator.CalcResult
import com.ahmadmol.enmath.core.math.calculator.Calculator
import com.ahmadmol.enmath.core.math.calculator.CalculatorSettings
import com.ahmadmol.enmath.core.math.calculator.DisplayMode
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.graph.FunctionStudy
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.steps.Outcome

/** All families, in a fixed order (the order fixes the random streams). */
internal object OracleFamilies {
    val all: List<Family> = SolveFamilies.all + AlgebraFamilies.all + CalculusFamilies.all + OtherFamilies.all
}

/** Calculator, function study and grading. */
internal object OtherFamilies {
    val all: List<Family> = listOf(
        Family("calculator", 600) { g -> calculator(g) },
        Family("graph.study", 100) { g -> study(g) },
        Family("grade.expression", 200) { g -> gradeExpression(g) },
        Family("grade.set", 100) { g -> gradeSet(g) },
        Family("grade.number", 100) { g -> gradeNumber(g) }
    )

    // ---------------------------------------------------------------- calculator

    private fun calculator(g: Gen): Case {
        val deg = g.chance(0.5)
        val input = calcTree(g, g.int(1, 3), deg)
        val settings = CalculatorSettings(
            angleUnit = if (deg) AngleUnit.DEG else AngleUnit.RAD,
            display = g.pick(DisplayMode.EXACT, DisplayMode.DECIMAL),
            decimals = g.int(0, 12)
        )
        val args = mapOf("angle" to settings.angleUnit.name, "display" to settings.display.name, "decimals" to settings.decimals)
        return Case("calculator", "calc", input, args) {
            when (val r = Calculator.evaluate(input.app, settings)) {
                is CalcResult.Error -> Out.solved("calculator", mapOf("error" to r.code.name))
                is CalcResult.Value -> Out.solved(
                    "calculator",
                    mapOf("exact" to r.exact?.let(EngineCalls::py), "decimal" to r.decimalText, "shown" to r.display(settings.display))
                )
            }
        }
    }

    private fun calcAtom(d: Dual) = d.app.all { it.isLetterOrDigit() || it == '.' || it == '!' || it == 'π' } ||
        (d.app.startsWith("(") && d.app.endsWith(")") && d.app.count { it == '(' } == 1) ||
        (d.app.startsWith("√") && !d.app.contains(' '))

    private fun calcTree(g: Gen, depth: Int, deg: Boolean): Dual {
        if (depth == 0 || g.chance(0.2)) return calcLeaf(g, deg)
        val a = calcTree(g, depth - 1, deg)
        val b = calcTree(g, depth - 1, deg)
        fun w(d: Dual) = if (calcAtom(d)) d else d.paren()
        return when (g.int(0, 6)) {
            0, 1 -> Dual("${a.app} + ${w(b).app}", "${a.py} + ${w(b).py}")
            2 -> Dual("${a.app} - ${w(b).app}", "${a.py} - ${w(b).py}")
            3 -> Dual("${w(a).app} × ${w(b).app}", "${w(a).py}*${w(b).py}")
            4 -> Dual("${w(a).app} ÷ ${w(b).app}", "${w(a).py}/${w(b).py}")
            5 -> {
                val e = g.pick("2", "3", "(-1)", "(1/2)", "2")
                Dual("${w(a).app}^$e", "${w(a).py}**$e")
            }
            else -> Dual("√(${a.app})", "sqrt(${a.py})")
        }
    }

    private fun calcLeaf(g: Gen, deg: Boolean): Dual = when (g.int(0, 9)) {
        0, 1 -> Dual.num(g.int(0, 20))
        2 -> g.int(-9, -1).let { Dual("($it)", "($it)") }
        3 -> {
            val r = Rational.of(g.nz(-9, 9).toLong(), g.int(2, 9).toLong())
            Dual("($r)", r.py())
        }
        4 -> {
            val r = Rational.of(g.int(1, 999).toLong(), g.pick(10L, 100L, 1000L))
            Dual(r.toBigDecimal().stripTrailingZeros().toPlainString(), r.py())
        }
        5 -> g.int(2, 50).let { Dual("√$it", "sqrt($it)") }
        6 -> g.pick(Dual("π", "pi"), Dual("e", "E"))
        7 -> {
            val fn = g.pick("sin", "cos", "tan")
            if (deg) {
                val a = g.pick(0, 30, 45, 60, 90, 120, 135, 150, 180, 210, 270, 300, 330, 360, -30, -45, 20, 75, 10)
                Dual("$fn($a)", "$fn(pi*($a)/180)")
            } else {
                val (app, py) = g.pick(
                    "π/6" to "pi/6", "π/4" to "pi/4", "π/3" to "pi/3", "π/2" to "pi/2", "π" to "pi", "2π/3" to "2*pi/3",
                    "5π/6" to "5*pi/6", "-π/4" to "-pi/4", "1" to "1", "0" to "0", "2" to "2"
                )
                Dual("$fn($app)", "$fn($py)")
            }
        }
        8 -> {
            val (app, py) = g.pick(
                "ln(1)" to "log(1)", "ln(2)" to "log(2)", "ln(e)" to "log(E)", "ln(e^2)" to "log(E**2)", "log(10)" to "log(10, 10)",
                "log(100)" to "log(100, 10)", "log(1000)" to "log(1000, 10)", "log(2)" to "log(2, 10)", "log(0.1)" to "log(1/10, 10)",
                "ln(0.5)" to "log(1/2)"
            )
            Dual(app, py)
        }
        else -> g.int(0, 7).let { Dual("$it!", "factorial($it)") }
    }

    // ---------------------------------------------------------------- function study

    private fun study(g: Gen): Case {
        val f: Dual = when (g.int(0, 3)) {
            0 -> T.frac(T.poly(P.of(g.int(-5, 5), g.nz(-4, 4))), T.poly(P.of(g.int(-5, 5), g.nz(-3, 3))))
            1 -> T.frac(T.poly(P.of(g.int(-5, 5), g.int(-4, 4), g.nz(-2, 2))), T.poly(P.of(g.int(-4, 4), 1)))
            2 -> T.poly(P.of(g.int(-5, 5), g.int(-6, 6), g.int(-3, 3), g.nz(-2, 2)))
            else -> {
                val r1 = g.int(-4, 4)
                val r2 = g.int(-4, 4).let { if (it == r1) r1 + 2 else it }
                val den = if (g.chance(0.5)) P.mul(P.of(-r1, 1), P.of(-r2, 1)) else P.of(g.int(1, 4), 0, 1)
                T.frac(T.poly(P.of(g.int(-5, 5), g.int(-3, 3))), T.poly(den))
            }
        }
        return Case("graph.study", "study", f) {
            when (val r = FunctionStudy.study(f.app, "x", null)) {
                is Outcome.Unsupported -> Out.unsupported(r.reason.key, r.log)
                is Outcome.Solved -> {
                    val s = r.value
                    Out.solved(
                        r.method,
                        mapOf(
                            "status" to when {
                                !s.complete -> "incomplete"
                                s.approximate -> "approx"
                                else -> "exact"
                            },
                            "domain" to s.domain.signature(),
                            "table" to s.table.signature(),
                            "asymptotes" to s.asymptotes.joinToString("; ") { it.signature() }.ifEmpty { "-" },
                            "intercepts" to "Y:" + (s.yIntercept?.y?.signature() ?: "-") + "; X:" +
                                s.xIntercepts.joinToString("|") { it.x.signature() }.ifEmpty { "-" },
                            "inflections" to s.inflections.joinToString("|") { it.signature() }.ifEmpty { "-" }
                        )
                    )
                }
            }
        }
    }

    // ---------------------------------------------------------------- grading

    private fun grade(family: String, spec: AnswerSpec, expected: Dual, student: Dual, kind: String): Case = Case(
        family,
        "grade",
        Dual("${expected.app} ⟵ ${student.app}", "${expected.py} ⟵ ${student.py}"),
        mapOf(
            "kind" to kind,
            "expected" to expected.py,
            "student" to student.py,
            "student_app" to student.app
        )
    ) {
        val r = Grader.check(spec, student.app)
        Out.solved("grade.$kind", r.verdict.name)
    }

    private fun gradeExpression(g: Gen): Case {
        val f1 = P.lin(q(g.pick(1, 1, 2, -1, 3)), q(g.int(-6, 6)))
        val f2 = P.lin(q(g.pick(1, 1, 2, -2)), q(g.int(-6, 6)))
        val k = q(g.pick(1, 1, 2, -1))
        val expected = T.product(k, listOf(f1 to 1, f2 to 1))
        var expanded = P.scale(P.mul(f1, f2), k)
        when (g.int(0, 3)) {
            0 -> expanded = P.add(expanded, listOf(q(g.nz(-2, 2))))
            1 -> expanded = P.add(expanded, listOf(Rational.ZERO, q(g.nz(-2, 2))))
            else -> Unit
        }
        val student = if (g.chance(0.2)) {
            // terms in reverse order
            T.lc(expanded.indices.map { i -> expanded[i] to (if (i == 0) null else Dual.xp(i)) })
        } else {
            T.poly(expanded)
        }
        return grade("grade.expression", AnswerSpec.Expression(expected.app), expected, student, "expression")
    }

    private fun setText(values: List<Rational>): Dual =
        Dual(values.joinToString(", ", "{", "}"), "FiniteSet(" + values.joinToString(", ") { it.py() } + ")")

    private fun gradeSet(g: Gen): Case {
        val a = g.rat(-6, 6, 0.3)
        val b = a + g.rat(1, 5, 0.3)
        return if (g.chance(0.5)) {
            val expected = setText(listOf(a, b))
            val student = when (g.int(0, 5)) {
                0 -> setText(listOf(b, a))
                1 -> Dual("x = $a; x = $b", "FiniteSet(${a.py()}, ${b.py()})")
                2 -> setText(listOf(a, b + Rational.ONE))
                3 -> setText(listOf(a))
                4 -> setText(listOf(-a, -b))
                else -> expected
            }
            grade("grade.set", AnswerSpec.SolutionSet(expected.app), expected, student, "set")
        } else {
            val expected = Dual("]$a, $b]", "Interval(${a.py()}, ${b.py()}, True, False)")
            val student = when (g.int(0, 4)) {
                0 -> Dual("$a < x <= $b", expected.py)
                1 -> Dual("[$a, $b]", "Interval(${a.py()}, ${b.py()}, False, False)")
                2 -> Dual("]$a, $b[", "Interval(${a.py()}, ${b.py()}, True, True)")
                3 -> Dual("x > $a", "Interval(${a.py()}, oo, True, True)")
                else -> expected
            }
            grade("grade.set", AnswerSpec.SolutionSet(expected.app), expected, student, "set")
        }
    }

    private fun gradeNumber(g: Gen): Case {
        val d = g.pick(2L, 3L, 4L, 5L, 6L, 8L, 10L)
        val value = Rational.of(g.nz(-20, 20).toLong(), d)
        val expected = Dual(value.toString(), value.py())
        val student = when (g.int(0, 4)) {
            0 -> {
                val k = g.int(2, 4)
                Dual("${value.num * k.toBigInteger()}/${value.den * k.toBigInteger()}", value.py())
            }
            1 -> if (value.hasTerminatingDecimal()) {
                Dual(value.toBigDecimal().stripTrailingZeros().toPlainString(), value.py())
            } else {
                val approx = value.toBigDecimal().setScale(2, java.math.RoundingMode.HALF_UP)
                Dual(approx.toPlainString(), Rational.of(approx).py())
            }
            2 -> (value + Rational.of(1, d)).let { Dual(it.toString(), it.py()) }
            3 -> (-value).let { Dual(it.toString(), it.py()) }
            else -> expected
        }
        return grade("grade.number", AnswerSpec.Number(expected.app), expected, student, "number")
    }
}
