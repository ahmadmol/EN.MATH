package com.ahmadmol.enmath.l3.math

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.ui.Gap
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.L3Render
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Tx
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Visual QA of :math: two temporary gallery screens, rendered like every screen (393 × 852 dp at 2×) to
 * build/renders/mathA__g9.png and mathB__g9.png. The site reference is the same gallery drawn by the prototype.
 */
class RenderMath {
    private val formulas = listOf(
        "\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}=4",
        "f(x)=\\sqrt{x^{2}+1}-\\frac{3}{x}",
        "\\int_{0}^{1} x^{2}\\,dx=\\frac{1}{3}",
        "\\sum_{k=1}^{n} k=\\frac{n(n+1)}{2}",
        "\\left(\\frac{a}{b}\\right)^{2}\\ne\\frac{a^{2}}{b}",
        "\\begin{pmatrix}1&2\\\\3&4\\end{pmatrix}\\cdot\\vec{u}",
        "|x|=\\begin{cases}x & x\\ge 0\\\\-x & x<0\\end{cases}",
        "e^{i\\pi}+1=0,\\quad u_{n+1}=2u_{n}-3",
        "\\sqrt[3]{8}=2,\\;\\overline{z}=a-bi,\\;x\\in\\mathbb{R}",
    )
    private val hlF = "\\hl{\\frac{1}{2}}+\\box=\\text{إذا }x>0"
    private val para2 = "\$x+\\left\$ \$\\vec{AB}=\\overrightarrow{CD}\$ \$f'(x)=3x^{2}\$ \$\\mathrm{d}x\$ \$\\frac{\\frac{1}{2}}{3}\$"
    private val para = "إذن \$\\frac{1}{2}+\\frac{1}{3}=\\frac{5}{6}\$ وبالتالي \$x^{2}\\ge 0\$ لكل \$x\\in\\mathbb{R}\$ و\$\\sqrt{2}\\approx 1.41\$."

    private fun plotO(): Map<String, Any?> = mapOf(
        "xmin" to -4, "xmax" to 4, "ymin" to -3, "ymax" to 5, "w" to 320, "h" to 240,
        "fns" to listOf(
            mapOf("f" to { x: Double -> x * x / 2 - 1 }),
            mapOf("f" to { x: Double -> 2 / (x - 2) }, "cls" to "c2"),
            mapOf("f" to { x: Double -> x + 1 }, "cls" to "ghost"),
        ),
        "asym" to listOf(mapOf("x" to 2)),
        "shade" to listOf(mapOf("a" to 0, "b" to 1.5, "f" to { x: Double -> x * x / 2 - 1 })),
        "lines" to listOf(mapOf("x1" to -3, "y1" to -3, "x2" to 1, "y2" to 5, "cls" to "tan")),
        "points" to listOf(
            mapOf("x" to 0, "y" to -1, "cls" to "solid", "label" to "(0, −1)"),
            mapOf("x" to -2, "y" to 1, "cls" to "acc"),
            mapOf("x" to 3, "y" to 2, "cls" to "drag"),
            mapOf("x" to 1, "y" to -0.5),
        ),
    )

    private val fsTable = mapOf(
        "xs" to listOf("-\\infty", "-3", "-1", "1", "+\\infty"),
        "rows" to listOf(
            mapOf("label" to "f'(x)", "cells" to listOf("", "+", "0", "-", "||", "-", "0", "+", "")),
            mapOf(
                "label" to "f(x)", "kind" to "var",
                "cells" to listOf(
                    mapOf("v" to "-\\infty", "pos" to "bot"), "up", mapOf("v" to "-6", "pos" to "top"), "down", "||", "down",
                    mapOf("v" to "2", "pos" to "bot"), "up", mapOf("v" to "+\\infty", "pos" to "top"),
                ),
            ),
        ),
    )
    private val qTable = mapOf(
        "xs" to listOf("-\\infty", "2", "+\\infty"),
        "rows" to listOf(mapOf("label" to "x-2", "cells" to listOf("?", "0", "?"))),
    )
    private val nl = mapOf(
        "min" to -3, "max" to 5,
        "ranges" to listOf(mapOf("a" to 1, "b" to Double.POSITIVE_INFINITY)),
        "points" to listOf(mapOf("x" to 1, "open" to true, "label" to "1"), mapOf("x" to -2, "cls" to "ok")),
    )

    @Test
    fun render() {
        installMath()
        EM.reg(ScreenDef("mathA", "me", "math A", stages = listOf("g9")) { _, _ ->
            val c = L3.c
            Ink(c.ink, L3.t.base) {
                Column(Modifier.fillMaxSize().background(c.bg).padding(start = 16.dp, end = 16.dp, top = 36.dp)) {
                    formulas.forEach { MB(it, Modifier.padding(vertical = 8.dp)) }
                }
            }
        })
        EM.reg(ScreenDef("mathC", "me", "math C", stages = listOf("g9")) { _, _ ->
            val c = L3.c
            Ink(c.ink, L3.t.base) {
                Column(Modifier.fillMaxSize().background(c.bg).padding(start = 16.dp, end = 16.dp, top = 36.dp)) {
                    Tx(para, style = L3.t.body)
                    Gap(8.dp)
                    Plot(plotO())
                    Gap(8.dp)
                    Tx(para2, style = L3.t.body)
                    MB(hlF, Modifier.padding(vertical = 8.dp))
                }
            }
        })
        EM.reg(ScreenDef("mathB", "me", "math B", stages = listOf("g9")) { _, _ ->
            val c = L3.c
            val f = remember { MField().also { it.set(listOf("3", "frac", "8")) } }
            Ink(c.ink, L3.t.base) {
                Column(Modifier.fillMaxSize().background(c.bg)) {
                    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 36.dp)) {
                        SignTable(fsTable)
                        Gap(10.dp)
                        SignTable(qTable, values = mapOf("0:2" to "+"))
                        Gap(10.dp)
                        NumberLine(nl)
                        Gap(10.dp)
                        MFieldView(f)
                    }
                    Box(Modifier.weight(1f))
                    Keypad(f, tabs = listOf("123", "fx", "lim"))
                }
            }
        })
        L3Render.render("mathA", "g9")
        L3Render.render("mathB", "g9")
        L3Render.render("mathC", "g9")
    }

    @Test
    fun fieldAndEval() {
        val f = MField()
        f.set(listOf("3", "frac", "8"))
        assertEquals("\\frac{3}{8}", f.tex())
        assertEquals("(3)/(8)", f.lin())
        assertTrue(equiv(f.lin(), "3/8"))
        assertFalse(equiv("375/100", "3/8"))
        f.set(listOf("2", "x", "pow", "2", "right", "+", "1"))
        assertEquals("2x^{2}+1", f.tex())
        assertEquals("2x^(2)+1", f.lin())
        assertEquals(19.0, evalLin(f.lin(), 3.0))
        f.set(listOf("sqrt", "x", "right", "\u00f7", "par", "1", "\u2212", "x"))
        assertEquals("\\sqrt{x}\\div \\left(1-x\\right)", f.tex())
        assertTrue(evalLin("e", 1.0).isNaN())
        assertTrue(evalLin("-2^2", 1.0).isNaN())
        assertEquals(0.25, evalLin("2^-2"))
        assertTrue(evalLin("2pi").isNaN()) // "2Math.PI" is a SyntaxError in JS too
        assertTrue(evalLin("1)+(2").let { it == 3.0 })
        assertTrue(equiv("(x+1)^2", "x^2+2x+1"))
        assertTrue(evalLin("x,2", 5.0) == 2.0)
        f.set(listOf("1", "frac", "del", "del"))
        assertEquals("\\frac{\\box}{\\box}", f.tex())
    }
}
