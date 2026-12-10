package com.ahmadmol.enmath.core.math.render

import com.ahmadmol.enmath.core.math.MathEngine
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
        assertEquals(Superscript(x, Row(listOf(Operator("−", OperatorRole.PREFIX), Number("1")))), expr("x^(-1)"))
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
        val file = File("src/test/resources/golden/render/layouts.tsv")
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
