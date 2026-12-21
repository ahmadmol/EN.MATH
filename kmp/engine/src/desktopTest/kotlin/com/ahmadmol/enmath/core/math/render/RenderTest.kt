package com.ahmadmol.enmath.core.math.render

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.render.MathNode.Abs
import com.ahmadmol.enmath.core.math.render.MathNode.Fenced
import com.ahmadmol.enmath.core.math.render.MathNode.Fraction
import com.ahmadmol.enmath.core.math.render.MathNode.FunctionName
import com.ahmadmol.enmath.core.math.render.MathNode.Identifier
import com.ahmadmol.enmath.core.math.render.MathNode.Number
import com.ahmadmol.enmath.core.math.render.MathNode.Operator
import com.ahmadmol.enmath.core.math.render.MathNode.Root
import com.ahmadmol.enmath.core.math.render.MathNode.Row
import com.ahmadmol.enmath.core.math.render.MathNode.Superscript
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RenderTest {
    private fun expr(text: String) = MathLayouts.fromExpr(MathEngine.expression(text))

    private fun node(text: String) = MathLayouts.fromNode(MathEngine.parseNode(text))

    private val x = Identifier("x")

    @Test fun polynomialFromExprIsARowOfTerms() {
        val expected = Row(
            listOf(
                Superscript(x, Number("2")),
                Operator("+"),
                Number("3"),
                x,
                Operator("−"),
                Number("1")
            )
        )
        assertEquals(expected, expr("x² + 3x − 1"))
        assertEquals(expected, node("x² + 3x − 1"))
    }

    @Test fun quotientIsAFractionWithoutTheBrackets() {
        val expected = Fraction(Row(listOf(x, Operator("+"), Number("1"))), Row(listOf(x, Operator("−"), Number("1"))))
        assertEquals(expected, node("(x + 1)/(x − 1)"))
        assertEquals(expected, node("(x + 1)/(x − 1)"))
    }

    @Test fun rootsKeepTheirIndex() {
        assertEquals(Root(Row(listOf(x, Operator("+"), Number("1")))), expr("√(x + 1)"))
        assertEquals(Root(Number("8"), Number("3")), node("∛8"))
        assertEquals(Root(Number("8"), Number("3")), expr("∛8"))
    }

    @Test fun negativeExponentAndPowerOfASum() {
        // a negative power of a letter is drawn as a fraction; a number keeps its exponent (the rule a⁻ⁿ = 1/aⁿ is a step)
        assertEquals(Fraction(Number("1"), x), expr("x^(-1)"))
        assertEquals(Fraction(Number("1"), Superscript(x, Number("2"))), expr("x^(-2)"))
        assertEquals(Superscript(Number("2"), Row(listOf(Operator("−", OperatorRole.PREFIX), Number("5")))), expr("2^(-5)"))
        assertEquals(Superscript(Fenced("(", ")", Row(listOf(x, Operator("+"), Number("1")))), Number("2")), expr("(x + 1)²"))
    }

    @Test fun absoluteValueAndFunctions() {
        assertEquals(Abs(Row(listOf(x, Operator("−"), Number("3")))), node("|x − 3|"))
        val sin2 = node("sin²x") as Row
        assertEquals(Superscript(FunctionName("sin"), Number("2")), sin2.children[0])
        assertEquals(x, sin2.children[1])
    }

    @Test fun intervalsAndSetsCarryTheirRole() {
        val rel = node("x ∈ [0, +∞[") as Row
        assertEquals(Operator("∈", OperatorRole.RELATION), rel.children[1])
        val interval = rel.children[2] as Fenced
        assertEquals("[", interval.open)
        assertEquals("[", interval.close)
        assertEquals(FenceRole.INTERVAL, interval.role)
        assertEquals(FenceRole.SET, (node("{1, 2}") as Fenced).role)
        assertEquals(FenceRole.POINT, (node("(1, 2)") as Fenced).role)
    }

    @Test fun arabicIndicDigitsAreReadAsLatinDigits() {
        assertEquals(node("12 + 3x"), node("١٢ + ٣x"))
    }

    @Test fun rawStepsKeepTheirOwnForm() {
        // a step shows 2 × 3 + 4, not its value
        val raw = com.ahmadmol.enmath.core.math.expr.Expr.Add(
            listOf(
                com.ahmadmol.enmath.core.math.expr.Expr.Mul(
                    listOf(
                        com.ahmadmol.enmath.core.math.expr.Expr.TWO,
                        com.ahmadmol.enmath.core.math.expr.Expr.Num(com.ahmadmol.enmath.core.math.number.Rational.of(3))
                    )
                ),
                com.ahmadmol.enmath.core.math.expr.Expr.Num(com.ahmadmol.enmath.core.math.number.Rational.of(4))
            )
        )
        assertEquals("2 × 3 + 4", LinearText.of(raw))
        assertEquals("2 \\times 3 + 4", Latex.of(raw))
    }

    /** LXD review M3/M4: raw step trees read as a student reads them; the value and the tree are unchanged. */
    @Test fun stepTreesReadAsInTheBook() {
        val x = com.ahmadmol.enmath.core.math.expr.Expr.Var("x")
        val e = com.ahmadmol.enmath.core.math.expr.Expr.E
        fun n(k: Long) = com.ahmadmol.enmath.core.math.expr.Expr.num(k.toInt())
        fun add(vararg t: com.ahmadmol.enmath.core.math.expr.Expr) = com.ahmadmol.enmath.core.math.expr.Expr.Add(t.toList())
        fun mul(vararg t: com.ahmadmol.enmath.core.math.expr.Expr) = com.ahmadmol.enmath.core.math.expr.Expr.Mul(t.toList())
        fun pow(b: com.ahmadmol.enmath.core.math.expr.Expr, k: Long) = com.ahmadmol.enmath.core.math.expr.Expr.Pow(b, n(k))
        fun fn(f: com.ahmadmol.enmath.core.math.ast.Func, a: com.ahmadmol.enmath.core.math.expr.Expr) =
            com.ahmadmol.enmath.core.math.expr.Expr.Fn(f, listOf(a))
        val ln = com.ahmadmol.enmath.core.math.ast.Func.LN
        val sin = com.ahmadmol.enmath.core.math.ast.Func.SIN
        val half = com.ahmadmol.enmath.core.math.expr.Expr.num(-1, 2)
        val cases = listOf(
            // canonical (CAS) order → textbook order; a step's own order is kept
            add(n(2), pow(x, 3), mul(n(-3), pow(x, 2))) to "x³ − 3x² + 2",
            mul(add(n(1), x), pow(add(n(-1), x), -1)) to "(x + 1)/(x − 1)",
            add(n(-1), e) to "e − 1",
            add(n(3), mul(n(-1), x)) to "3 − x",
            add(pow(x, 2), mul(n(-2), x), mul(n(3), x), n(-6)) to "x² − 2x + 3x − 6",
            // products that would run together
            add(mul(x, x), mul(n(-1), x, n(2))) to "x × x − x × 2",
            mul(x, fn(ln, x)) to "x ln(x)",
            mul(n(3), fn(sin, mul(n(3), x)), x) to "3 sin(3x) × x",
            mul(n(0), x, add(x, n(-2))) to "0 × x(x − 2)",
            mul(n(2), x, n(4)) to "2 × x × 4",
            mul(add(n(3), mul(n(-1), x)), add(n(3), x)) to "(3 − x)(3 + x)",
            // powers
            pow(fn(ln, x), 2) to "(ln x)²",
            pow(x, -1) to "1/x",
            mul(n(-2), pow(add(n(-1), x), -2)) to "−2/(x − 1)²",
            com.ahmadmol.enmath.core.math.expr.Expr.Pow(add(n(1), mul(n(2), x)), half) to "1/√(2x + 1)",
            mul(x, com.ahmadmol.enmath.core.math.expr.Expr.Pow(e, x)) to "xe^x"
        )
        for ((tree, text) in cases) {
            assertEquals(text, LinearText.of(tree))
            assertTrue(text, Equivalence.check(tree, MathEngine.expression(text)).isEquivalent)
        }
        // the one-line printer of messages and relations follows the same reading
        assertEquals("0·x(x − 2)", ExprPrinter.unicode(mul(n(0), x, add(x, n(-2)))))
        assertEquals("x·x", ExprPrinter.unicode(mul(x, x)))
        assertEquals("(ln x)² − ln(x)", ExprPrinter.unicode(add(pow(fn(ln, x), 2), mul(n(-1), fn(ln, x)))))
        assertEquals("x ln(x)", ExprPrinter.unicode(mul(x, fn(ln, x))))
        assertEquals("5 − y", ExprPrinter.unicode(add(mul(n(-1), com.ahmadmol.enmath.core.math.expr.Expr.Var("y")), n(5))))
        assertEquals("log(x)**2", ExprPrinter.sympy(pow(fn(ln, x), 2)))
    }

    @Test fun bidiIsolatesMathInArabicProseLikeTheApp() {
        val raw = "المجال x ∈ [0, +∞[ فقط؛ والشرط x>0 ضروري"
        val display = Bidi.isolateMathInArabic(raw)
        assertTrue(display.contains("\u2066x ∈ [0, +∞[\u2069"))
        assertTrue(display.contains("\u2066x>0\u2069"))
        assertEquals(raw, Bidi.strip(display))
        val english = "Domain x ∈ R, x != 0; x^2"
        assertEquals(english, Bidi.isolateMathInArabic(english))
        assertEquals("\u2066x + 1\u2069", Bidi.isolate("x + 1"))
    }

    /** `golden/render/layouts.tsv`: input, one-line text, LaTeX. `GOLDEN_UPDATE=1` rewrites the expected columns. */
    @Test fun printersGolden() {
        val file = File("src/desktopTest/resources/golden/render/layouts.tsv")
        val update = System.getenv("GOLDEN_UPDATE") == "1"
        val out = ArrayList<String>()
        val failures = ArrayList<String>()
        for (line in file.readLines(Charsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                out += line
                continue
            }
            val cols = line.split('\t')
            val n = MathEngine.parseNode(cols[0])
            val actual = listOf(LinearText.of(n), Latex.of(n))
            out += (listOf(cols[0]) + actual).joinToString("\t")
            if (!update && cols.drop(1) != actual) failures += "${cols[0]}: expected ${cols.drop(1)} but was $actual"
            // the one-line text reads back to the same layout
            assertEquals(cols[0], MathLayouts.fromNode(n), MathLayouts.fromNode(MathEngine.parseNode(actual[0])))
        }
        if (update) file.writeText(out.joinToString("\n") + "\n", Charsets.UTF_8)
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}

class BidiUnionTest {
    /** Found by the LaTeX PoC: a union of intervals inside Arabic text must stay one left-to-right run. */
    @Test fun unionOfIntervalsIsOneIsolatedRun() {
        val out = Bidi.isolateMathInArabic("مجموعة الحلول ]−∞, 2[ ∪ ]3, +∞[ كما ترى")
        org.junit.Assert.assertEquals(1, out.count { it == Bidi.LRI })
        org.junit.Assert.assertTrue(out, out.contains("${Bidi.LRI}]−∞, 2[ ∪ ]3, +∞[${Bidi.PDI}"))
        val inter = Bidi.isolateMathInArabic("التقاطع A ∩ B فارغ")
        org.junit.Assert.assertTrue(inter, inter.contains("${Bidi.LRI}A ∩ B${Bidi.PDI}"))
    }
}
