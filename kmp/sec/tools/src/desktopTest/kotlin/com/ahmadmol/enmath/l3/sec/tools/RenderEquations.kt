package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import java.io.File
import kotlin.test.Test

/** The Baccalaureate's equations in the solver, screen and full solution, in `build/renders/equations`. */
class RenderEquations {
    @Test fun render() {
        installMath(); registerTools()
        val dir = File(L3Render.out, "equations").apply { mkdirs() }
        for (op in EQ_OPS) L3Render.render("solver", "bac", p = p("op" to op), file = File(dir, "ask-$op.png"))
        L3Render.render("solver", "bac", theme = "dark", lang = "en", p = p("op" to "trig"), file = File(dir, "ask-trig-dark-en.png"))
        val qs = listOf("log" to "ln(x)+ln(x+1)=ln(6)", "trig" to "2sin(x)-1=0", "trig" to "2cos(x)^2+cos(x)-1=0", "cpx" to "x^2-2x+5=0", "prim" to "x*e^x")
        for ((i, x) in qs.withIndex()) {
            val q = CalcAsk(x.first, x.second)
            val s = calculus(q).sol!!
            // one step at a time as the student sees it, then the end of the solution
            L3Render.render("solution", "bac", p = p("calc" to q, "sol" to s), file = File(dir, "sol-$i-first.png"))
            L3Render.render("solution", "bac", p = p("calc" to q, "sol" to s), file = File(dir, "sol-$i-all.png"), taps = listOf(120 to 1610))
        }
    }
}
