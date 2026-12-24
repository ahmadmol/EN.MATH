package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.render.Latex
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statements
import com.ahmadmol.enmath.core.math.grade.interact.FindError
import com.ahmadmol.enmath.core.model.StudyStage
import kotlin.math.abs
import kotlin.math.floor

/**
 * The solver's steps from the maths engine (`:engine`), with the methods of the student's stage: Grade 9 factors
 * and uses the zero-product property, the Baccalaureate uses the discriminant. Every step was verified by the
 * engine. Null when the engine does not solve [lin] for this stage, or when its answer is not a finite set of real
 * roots that the answer card and its graph can show: the caller then keeps the site's own solution.
 */
internal fun engineSolution(lin: String, bac: Boolean, linear: Boolean): Sol? {
    val o = MathEngine.solve(lin, stage = if (bac) StudyStage.BAC else StudyStage.G9) as? Outcome.Solved ?: return null
    val ans = o.value.answer as? Statement.Solutions ?: return null
    val values = when (val s = ans.set) {
        is RealSet.Finite -> s.values
        RealSet.Empty -> emptyList()
        else -> return null
    }
    val roots = values.map { Evaluator.evalOrNull(it)?.toDouble() ?: return null }
    if (linear && roots.isEmpty()) return null
    val steps = o.steps.mapIndexed { i, s ->
        val tex = stTex(s.after) ?: return null
        SStep(ruleTitle(s.ruleId, i), listOf(tex), A(s.explanation.text(Lang.AR), s.explanation.text(Lang.EN)))
    }
    val answer = if (values.isEmpty()) "S=\\emptyset" else "S=\\left\\{" + values.joinToString(",\\ ") { Latex.of(it) } + "\\right\\}"
    return Sol(steps, roots, if (linear) "lin" else "quad", answer)
}

/** `a x² + b x + c = 0` in the engine's linear syntax, for a solution opened from coefficients alone. */
internal fun linOf(a: Double, b: Double, c: Double): String {
    fun n(v: Double) = if (v == floor(v) && abs(v) < 1e12) v.toLong().toString() else v.toString()
    val parts = ArrayList<String>()
    fun term(k: Double, body: String) {
        if (k == 0.0) return
        val mag = if (body.isNotEmpty() && abs(k) == 1.0) "" else n(abs(k))
        parts += (if (k < 0) "-" else if (parts.isNotEmpty()) "+" else "") + mag + body
    }
    term(a, "x^2"); term(b, "x"); term(c, "")
    return (if (parts.isEmpty()) "0" else parts.joinToString("")) + "=0"
}

private fun relTex(op: RelOp) = when (op) {
    RelOp.EQ -> "="
    RelOp.NE -> "\\neq"
    RelOp.LT -> "<"
    RelOp.LE -> "\\leq"
    RelOp.GT -> ">"
    RelOp.GE -> "\\geq"
    RelOp.IN -> "\\in"
}

private fun relation(r: Statement.Relation) =
    if (r.asWritten) "${written(r.lhs)} ${relTex(r.op)} ${written(r.rhs)}" else "${Latex.of(r.lhs)} ${relTex(r.op)} ${Latex.of(r.rhs)}"

/** a sum with its terms in the order the step wrote them: `π/6 + 2kπ`, `1 − 2i` */
private fun written(e: Expr): String = (e as? Expr.Add)?.terms?.map { Latex.of(it) }?.reduce { a, b -> if (b.startsWith("-")) "$a - ${b.drop(1).trim()}" else "$a + $b" } ?: Latex.of(e)

private fun bound(b: Bound): String = when (b) {
    is Bound.Finite -> Latex.of(b.value)
    Bound.NegInf -> "-\\infty"
    Bound.PosInf -> "+\\infty"
}

private fun interval(i: Interval): String =
    "\\left${if ((i.low as? Bound.Finite)?.closed == true) "[" else "]"}${bound(i.low)},${bound(i.high)}\\right${if ((i.high as? Bound.Finite)?.closed == true) "]" else "["}"

/** `S`, or what the set stands for inside a solution: the domain, or a branch with no root */
private fun solutionsTex(s: Statement.Solutions): String? {
    val name = when (s.role) { SetRole.SOLUTIONS -> "S"; SetRole.DOMAIN -> "D"; else -> null }
    val set = when (val x = s.set) {
        is RealSet.Finite -> if (x.values.isEmpty()) "\\emptyset" else "\\left\\{" + x.values.joinToString(",\\ ") { Latex.of(it) } + "\\right\\}"
        RealSet.Empty -> if (name == null) return "\\text{${t("لا حل حقيقيًا", "no real root")}}" else "\\emptyset"
        RealSet.All -> "\\mathbb{R}"
        is RealSet.Union -> if (x.points.isNotEmpty()) return null else x.intervals.joinToString("\\cup ", transform = ::interval)
    }
    return if (name == null) "${s.variable}\\in $set" else "$name=$set"
}

/** One step's result in the TeX the app typesets; null for statements the step card does not show (tables, points). */
internal fun stTex(s: Statement): String? = when (s) {
    is Statement.Expression -> Latex.of(s.expr)
    is Statement.Relation -> relation(s)
    is Statement.AnyOf -> s.relations.joinToString(" \\quad\\text{${t("أو", "or")}}\\quad ") { relation(it) }
    is Statement.AllOf -> s.relations.joinToString(",\\quad ") { relation(it) }
    is Statement.Solutions -> solutionsTex(s)
    else -> null
}

/** The rule tag on each step card. The engine names rules by id; the tag says it in a few words. */
private fun ruleTitle(id: String, i: Int): Ar = RULES[id] ?: RULES[id.substringAfter('.')] ?: A("الخطوة ${i + 1}", "Step ${i + 1}")

internal val RULES = mapOf(
    "linear.expand" to A("نشر الأقواس", "Expand"),
    "linear.collect" to A("نقل الحدود", "Move the terms"),
    "linear.reduce" to A("الاختصار", "Simplify"),
    "linear.lcd" to A("توحيد المقامات", "Clear the denominators"),
    "linear.divide" to A("القسمة على المعامل", "Divide by the coefficient"),
    "quadratic.delta" to A("المميّز Δ", "Discriminant Δ"),
    "quadratic.two_roots" to A("الجذران", "The two roots"),
    "quadratic.one_root" to A("جذر مضاعف", "A double root"),
    "quadratic.no_root" to A("لا جذور حقيقية", "No real roots"),
    "poly.zero_product" to A("خاصية الجداء الصفري", "Zero-product property"),
    "poly.solve_each" to A("حل كل معادلة", "Solve each equation"),
    "poly.power_zero" to A("انعدام القوة", "A power equal to zero"),
    "solution" to A("مجموعة الحلول", "The solution set"),
    "factor_trinomial" to A("تحليل ثلاثي الحدود", "Factor the trinomial"),
    "factor_trinomial_general" to A("تحليل ثلاثي الحدود", "Factor the trinomial"),
    "factor_square" to A("متطابقة شهيرة", "A notable identity"),
    "factor_common" to A("عامل مشترك", "A common factor"),
    "factor_difference" to A("فرق مربعين", "Difference of two squares"),
)

/* ── «Check my work» on the engine ── */

/**
 * Whether the line [next] follows from [prev] for the engine: the same solution set (or the same relation up to a
 * non-zero factor). Null when the engine cannot read one of them as an equation or inequality, so the line is not
 * checked ("I cannot check this line yet").
 */
internal fun followsLine(prev: String, next: String): Boolean? {
    if (!isRelation(prev) || !isRelation(next)) return null
    return try {
        FindError.locate(listOf(prev, next)) == null
    } catch (_: RuntimeException) {
        null
    }
}

private fun isRelation(lin: String) = try {
    Statements.relation(MathEngine.parseNode(lin)) != null
} catch (_: RuntimeException) {
    false
}

/** The solution set of the equation [lin] in TeX, stage-free; null when the engine does not solve it. */
internal fun solutionSetTex(lin: String): String? =
    ((MathEngine.solve(lin) as? Outcome.Solved)?.value?.answer as? Statement.Solutions)?.let { stTex(it) }

/**
 * the line gives x: "x=11" or "11=x". The site only asked for a coefficient of 1 after collecting,
 * so it announced the answer on 3x-6=2x+5 already.
 */
internal fun isolatesX(lin: String): Boolean {
    val p = lin.split('=')
    if (p.size != 2 || p.any { it.isEmpty() }) return false
    return (p[0] == "x" && 'x' !in p[1]) || (p[1] == "x" && 'x' !in p[0])
}
