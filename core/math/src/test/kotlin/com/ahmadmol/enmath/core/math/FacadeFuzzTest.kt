package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.calculator.AngleUnit
import com.ahmadmol.enmath.core.math.calculator.CalculatorSettings
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.Side
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.solve.Method
import com.ahmadmol.enmath.core.model.StudyStage
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MJ-03 (review round 2): the facade never throws (R-PRD-03, AC-E03-04). At least 1,000 random inputs go to every
 * facade function: half are random expressions, equations and systems built from the curriculum's pieces
 * (sin(1/x), ln, roots, absolute values, powers, quotients), half are random strings of keypad characters. Functions
 * that return an [com.ahmadmol.enmath.core.math.steps.Outcome], a result or a nullable value must return; the four
 * documented as throwing on input that is not an expression (`parseNode`, `expression`, `simplify`, `equivalent`)
 * may throw only [IllegalArgumentException] or [ArithmeticException]. `grade` gets random student text against
 * valid expected answers (an invalid expected answer is authored content, refused with an exception on purpose).
 */
class FacadeFuzzTest {
    private val atoms = listOf(
        "x", "2", "3", "1/2", "-1", "0", "pi", "e",
        "x^2", "1/x", "sqrt(x)", "|x|", "ln(x)", "e^x", "sin(1/x)", "x^3"
    )
    private val fns = listOf("sin", "cos", "tan", "ln", "sqrt", "exp", "abs", "cbrt")
    private val ops = listOf(" + ", " - ", "*", "/", "^")
    private val rels = listOf(" = ", " < ", " <= ", " > ", " >= ")
    private val chars = "x y 0123456789 +-*/^()[]{}|=<>≤≥,;.√∛π∞ eln sin cos tan ٠١٢٣ ×÷−".toList()

    private fun expr(r: Random, depth: Int): String = when {
        depth <= 0 || r.nextInt(4) == 0 -> atoms[r.nextInt(atoms.size)]
        r.nextInt(3) == 0 -> fns[r.nextInt(fns.size)] + "(" + expr(r, depth - 1) + ")"
        else -> "(" + expr(r, depth - 1) + ops[r.nextInt(ops.size)] + expr(r, depth - 1) + ")"
    }

    private fun noise(r: Random): String = (1..r.nextInt(1, 14)).map { chars[r.nextInt(chars.size)] }.joinToString("")

    private fun input(r: Random, i: Int): String = when (i % 4) {
        0 -> expr(r, 3)
        1 -> expr(r, 2) + rels[r.nextInt(rels.size)] + expr(r, 1)
        2 -> if (r.nextBoolean()) "x + y = " + expr(r, 1) + "; x - " + r.nextInt(5) + "y = 1" else noise(r)
        else -> noise(r)
    }

    private fun point(r: Random): LimitPoint = when (r.nextInt(5)) {
        0 -> LimitPoint.PlusInfinity
        1 -> LimitPoint.MinusInfinity
        else -> LimitPoint.At(Expr.num(r.nextInt(-2, 3)))
    }

    @Test fun noFacadeFunctionThrows() {
        val r = Random(3003)
        val n = 1000
        val failures = ArrayList<String>()
        val documented = listOf(IllegalArgumentException::class, ArithmeticException::class)
        fun call(name: String, text: String, mayThrow: Boolean = false, block: () -> Any?) {
            try {
                block()
            } catch (e: Throwable) {
                if (!(mayThrow && documented.any { it.isInstance(e) })) failures += "$name(\"$text\"): ${e::class.simpleName}: ${e.message}"
            }
        }
        for (i in 0 until n) {
            val t = input(r, i)
            val u = input(r, i + 1)
            call("parse", t) { MathEngine.parse(t) }
            call("parseNode", t, mayThrow = true) { MathEngine.parseNode(t) }
            call("expression", t, mayThrow = true) { MathEngine.expression(t) }
            call("simplify", t, mayThrow = true) { MathEngine.simplify(t) }
            call("equivalent", "$t | $u", mayThrow = true) { MathEngine.equivalent(t, u) }
            call("simplifySteps", t) { MathEngine.simplifySteps(t) }
            call("expand", t) { MathEngine.expand(t) }
            call("factor", t) { MathEngine.factor(t) }
            call("rationalize", t) { MathEngine.rationalize(t) }
            call("evaluate", t) { MathEngine.evaluate(t, mapOf("x" to listOf("2", "-1", "1/2", "0")[i % 4])) }
            val stage = listOf(null, StudyStage.G9, StudyStage.BAC)[i % 3]
            val method = listOf(null, null, Method.FACTORING, Method.DISCRIMINANT, Method.SUBSTITUTION)[i % 5]
            call("solve[$stage,$method]", t) { MathEngine.solve(t, null, method, stage) }
            call("derivative", t) { MathEngine.derivative(t) }
            val p = point(r)
            val side = Side.entries[i % 3]
            call("limit[$p,$side]", t) { MathEngine.limit(t, "x", p, side) }
            call("antiderivative", t) { MathEngine.antiderivative(t) }
            call("integral", t) { MathEngine.integral(t, "x", listOf("0", "-1", "1", "pi")[i % 4], listOf("1", "2", "e", "3")[i % 4]) }
            call("calculate", t) {
                MathEngine.calculate(t, CalculatorSettings(angleUnit = AngleUnit.entries[i % 2], stage = stage ?: StudyStage.BAC))
            }
            if (i % 2 == 0) call("study", t) { MathEngine.study(t) }
            // The expected answer is authored content (an invalid one is a content bug); the student's text is random.
            call("grade", t) {
                val spec = when (i % 5) {
                    0 -> AnswerSpec.Expression("x^2 - 1")
                    1 -> AnswerSpec.Number("1/2")
                    2 -> AnswerSpec.SolutionSet("{-1, 2}")
                    3 -> AnswerSpec.EquivalentRelation("x + 1 = 3")
                    else -> AnswerSpec.Point("(1, 2)")
                }
                MathEngine.grade(spec, t)
            }
            call("layout", t) { MathEngine.layout(t) }
            call("speak", t) { MathEngine.speak(t, Lang.entries[i % 2]) }
        }
        // study is slow (sampling): it gets every other input above, and 500 more here, so 1,000 in all.
        for (i in 0 until n / 2) {
            val t = input(r, i)
            call("study", t) { MathEngine.study(t) }
        }
        call("supportedScope", "") { MathEngine.supportedScope() }
        assertTrue("${failures.size} facade calls threw:\n" + failures.take(40).joinToString("\n"), failures.isEmpty())
    }

    /** MJ-03: the three inputs of the review, at 0 from both sides and from each side. */
    @Test fun oscillatingLimitsNeverThrow() {
        for (f in listOf("sin(1/x)", "x sin(1/x)", "x^2 sin(1/x)", "cos(1/x)", "sin(1/x)/x", "e^x sin(1/x)")) {
            for (side in Side.entries) {
                MathEngine.limit(f, "x", LimitPoint.At(Expr.ZERO), side)
            }
        }
    }
}
