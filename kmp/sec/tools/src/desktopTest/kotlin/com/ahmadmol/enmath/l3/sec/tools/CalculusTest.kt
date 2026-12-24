package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.l3.math.MField
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The Baccalaureate calculus of the solver, the study of any function and typed graphs, all on the engine. */
class CalculusTest {
    private fun ask(op: String, f: String, at: String = "", side: String = "both", from: String = "", to: String = "") = CalcAsk(op, f, at, side, from, to)
    private fun sol(q: CalcAsk) = assertNotNull(calculus(q).sol, "$q: ${calculus(q).reason}").also { s ->
        assertTrue(s.steps.isNotEmpty())
        s.steps.forEach { st ->
            st.tex.forEach { x -> assertTrue(listOf("\\operatorname", "\\varnothing", "\\mathrm", "∞", "⁺").none { it in x }, x) }
            assertTrue(st.why.first.isNotBlank() && st.why.second.isNotBlank())
            assertTrue(!st.rule.first.startsWith("الخطوة"), "a rule without a name in $q: ${st.rule}")
        }
    }

    @Test fun keypadTextReachesTheEngine() {
        fun text(vararg k: String) = engineText(MField().apply { set(k.toList()) }.lin())
        assertNotNull(exprOf(text("x", "eˣ")))
        assertNotNull(exprOf(text("ln", "x")))
        assertNotNull(exprOf(text("frac", "x", "pow", "2", "right", "+", "1", "right", "x", "−", "1")))
        assertNotNull(exprOf(text("|x|")))
        assertNull(exprOf(text("x", "+")))
        assertNull(exprOf(""))
    }

    @Test fun derivatives() {
        assertEquals("f'(x)=3{x}^{2} - 3", sol(ask("der", "x^3-3x+1")).answer)
        assertEquals("مشتق الجداء", sol(ask("der", "x*e^x")).steps.first().rule.first)
        assertEquals("مشتق القسمة", sol(ask("der", "(x^2+1)/(x-1)")).steps.first().rule.first)
    }

    @Test fun integrationByPartsNamesItsParts() {
        val s = sol(ask("prim", "x*e^x"))
        assertEquals("التكامل بالتجزئة", s.steps.first().rule.first)
        assertEquals(listOf("u=x,\\quad v'={e}^{x}", "u'=1,\\quad v={e}^{x}"), s.steps.first().tex)
        for (f in listOf("ln(x)", "x^2*sin(x)", "x*ln(x)", "x*cos(2x)", "(2x+1)*e^(-x)")) sol(ask("prim", f)).steps.forEach { st -> assertTrue(st.tex.none { "?" in it }, "$f ${st.tex}") }
        assertTrue(sol(ask("int", "x*e^x", from = "0", to = "1")).answer!!.endsWith("=1"))
    }

    @Test fun limits() {
        assertTrue(sol(ask("lim", "(x^2-4)/(x-2)", "2")).answer!!.endsWith("=4"))
        assertTrue(sol(ask("lim", "(2x^2-3x)/(x^2+1)", "+inf")).answer!!.endsWith("=2"))
        assertTrue(sol(ask("lim", "1/x", "0", "right")).answer!!.endsWith("=+\\infty"))
        assertTrue("\\text" in sol(ask("lim", "1/x", "0")).answer!!, "two different sides: the limit does not exist")
        assertNotNull(calculus(ask("lim", "1/x", "")).reason)
    }

    @Test fun primitivesAndIntegrals() {
        assertEquals("F(x)={x}^{3} + {x}^{2}+c", sol(ask("prim", "3x^2+2x")).answer)
        assertTrue(sol(ask("int", "2x+1", from = "0", to = "2")).answer!!.endsWith("=6"))
        assertNotNull(calculus(ask("int", "1/x", from = "-1", to = "1")).reason, "not continuous on the interval")
        assertNotNull(calculus(ask("int", "x", from = "", to = "1")).reason)
        assertNotNull(calculus(ask("prim", "x+")).reason)
    }

    @Test fun equationsOfTheBaccalaureate() {
        assertEquals("S=\\left\\{2\\right\\}", sol(ask("log", "ln(x)+ln(x+1)=ln(6)")).answer)
        assertEquals("S=\\left]1,3\\right[", sol(ask("log", "ln(x)+ln(x-1)<ln(6)")).answer)
        assertTrue(sol(ask("log", "e^(2x)-3e^x+2=0")).steps.size >= 4)
        val s = sol(ask("trig", "2sin(x)-1=0"))
        assertEquals("x = \\frac{\\pi}{6} + 2k\\pi\nx = \\frac{5\\pi}{6} + 2k\\pi\nk\\in\\mathbb{Z}", s.answer)
        assertEquals("الحلول في الدورة الأولى", s.steps.last().rule.first)
        assertEquals("S=\\emptyset", sol(ask("trig", "sin(x)=2")).answer)
        assertTrue("1 - 2i" in sol(ask("cpx", "x^2-2x+5=0")).answer!!, sol(ask("cpx", "x^2-2x+5=0")).answer)
        for (q in listOf(ask("trig", "sin(x)=1/3"), ask("trig", "x+"), ask("log", "ln(x)"), ask("cpx", "x^3=1"))) assertNotNull(calculus(q).reason, "$q")
        assertTrue(readableAsk(ask("trig", "sin(x)=1"))); assertTrue(!readableAsk(ask("trig", "sin(x)")))
    }

    @Test fun similarEquationsStayInTheirFamily() {
        val r = Random(9)
        for (q in listOf(
            ask("log", "ln(x)+ln(x+1)=ln(6)"), ask("log", "e^(2x)-3e^(x)+2=0"), ask("log", "2ln(x)-4=0"), ask("trig", "2sin(x)-1=0"),
            ask("trig", "sin(2x)=cos(x)"), ask("trig", "2cos(x)^(2)+cos(x)-1=0"), ask("trig", "tan(x)=1"), ask("cpx", "x^2-2x+5=0"),
        )) repeat(3) {
            val (n, s) = assertNotNull(similarCalc(q, r), "$q")
            assertEquals(q.op, n.op); sol(n); assertTrue(s.steps.isNotEmpty() && n.f != q.f)
        }
    }

    @Test fun similarExercisesAreSolvedByTheEngine() {
        val r = Random(3)
        for (q in listOf(
            ask("der", "x^3-3x+1"), ask("der", "x*e^x"), ask("der", "(x^2+1)/(x-1)"), ask("der", "x*ln(x)"), ask("lim", "(x^2-4)/(x-2)", "2"),
            ask("lim", "(2x^2-3x)/(x^2+1)", "+inf"), ask("lim", "x*e^x", "-inf"), ask("prim", "3x^2+2x"), ask("int", "2x+1", from = "0", to = "2"),
        )) repeat(4) {
            val (n, s) = assertNotNull(similarCalc(q, r), "$q")
            assertEquals(q.op, n.op); assertTrue(s.steps.isNotEmpty()); assertTrue(n.f != q.f || n.at != q.at)
        }
    }

    @Test fun studyOfTheSiteExampleSaysTheSameThing() {
        val v = assertNotNull(studyOf("x-1+4/(x+1)").view)
        assertEquals(listOf("dom", "lim", "der", "tab", "asy", "graph"), v.steps.map { it.k })
        assertEquals("D_{f}=\\mathbb{R}\\setminus\\{-1\\}", v.steps[0].lines.single().first)
        assertEquals(listOf("-\\infty", "-3", "-1", "1", "+\\infty"), v.table["xs"])
        assertEquals(listOf("", "+", "0", "-", "||", "-", "0", "+", ""), ((v.table["rows"] as List<*>)[0] as Map<*, *>)["cells"])
        assertEquals(DblCell(4, "-\\infty" to false, "+\\infty" to true).let { Triple(it.cell, it.left, it.right) }, v.dbl.single().let { Triple(it.cell, it.left, it.right) })
        assertEquals(listOf(-1.0), v.vert); assertEquals(1, v.lines.size)
        assertEquals(-3.0 to 3.0, v.tangent)
        v.steps.mapNotNull { it.pred }.forEach { assertTrue(it.opts.size == 3 && it.opts.toSet().size == 3 && it.ok in it.opts.indices) }
    }

    @Test fun otherFunctionsAreStudiedToo() {
        for (f in listOf("x^3-3x+1", "x*e^(-x)", "ln(x)/x", "sqrt(x^2-1)", "(x^2+3)/(x+1)", "e^x", "ln(x)", "5", "2x+1")) {
            val o = studyOf(f); val v = assertNotNull(o.view, "$f: ${o.reason}")
            assertEquals(6, v.steps.size)
            assertTrue(v.win[0] < v.win[1] && v.win[2] < v.win[3], f)
            val n = 2 * v.cols - 1
            (v.table["rows"] as List<*>).forEach { r -> assertEquals(n, ((r as Map<*, *>)["cells"] as List<*>).size, f) }
            v.steps.flatMap { it.lines }.forEach { (x, _) -> assertTrue(listOf("\\mathrm", "∞", "\\operatorname").none { it in x }, x) }
        }
        assertNotNull(studyOf("sin(x)").reason); assertNotNull(studyOf("a*x").reason)
        repeat(6) { i -> for (f in listOf("x^3-3x+1", "x*e^(-x)", "ln(x)/x", "x-1+4/(x+1)")) assertNotNull(similarStudy(f, Random(i)), f) }
    }

    @Test fun windowsStayReadable() {
        for (r in listOf(3.0, 8.0, 9.0, 24.0, 90.0, 1000.0)) assertTrue(r / tick(r) <= 8)
        val f = assertNotNull(compiled("1/x")); assertTrue(f(0.0).isNaN()); assertNull(compiled("a*x"))
        val (lo, hi) = fitY(listOf(f), -5.0, 5.0); assertTrue(lo > -30 && hi < 30)
    }
}
