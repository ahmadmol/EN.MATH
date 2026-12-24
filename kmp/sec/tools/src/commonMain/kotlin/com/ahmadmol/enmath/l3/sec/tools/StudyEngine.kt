package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.graph.Asymptote
import com.ahmadmol.enmath.core.math.graph.DerivativeMark
import com.ahmadmol.enmath.core.math.graph.ExtremumKind
import com.ahmadmol.enmath.core.math.graph.Side
import com.ahmadmol.enmath.core.math.graph.Study
import com.ahmadmol.enmath.core.math.graph.TableColumn
import com.ahmadmol.enmath.core.math.graph.Variation
import com.ahmadmol.enmath.core.math.graph.XValue
import com.ahmadmol.enmath.core.math.graph.YValue
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.render.Latex
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random

/*
 * The function study of any function the engine studies, in the six steps of the site's fixed example (Study.kt).
 * Every value here comes from MathEngine.study, which leaves out what it could not verify. specs/engine-tools.md.
 */

internal class Pred(val q: Ar, val opts: List<String>, val ok: Int)
internal class FStep(val k: String, val n: Ar, val title: Ar, val task: Ar, val pred: Pred?, val lines: List<Pair<String, Ar?>>, val why: Ar, val table: Boolean = false, val graph: Boolean = false)

/** the limits on the two sides of a double bar in the variation row: (TeX, at the top) or null for a side with no curve */
internal class DblCell(val cell: Int, val left: Pair<String, Boolean>?, val right: Pair<String, Boolean>?)

/** what the study screen draws: [text] is the function in engine text, [graph] a Plot map without colours */
internal class StudyView(
    val text: String, val tex: String, val steps: List<FStep>, val table: Map<String, Any?>, val dbl: List<DblCell>, val cols: Int,
    val f: (Double) -> Double, val lines: List<(Double) -> Double>, val vert: List<Double>, val horiz: List<Double>,
    val tangent: Pair<Double, Double>?, val points: List<Triple<Double, Double, String>>, val win: List<Double>,
)

internal class StudyOut(val view: StudyView?, val reason: Ar?)

internal fun studyOf(text: String): StudyOut {
    val o = try { MathEngine.study(text) } catch (_: RuntimeException) { return StudyOut(null, A("لم أتمكن من دراسة هذا التابع.", "I could not study this function.")) }
    return when (o) {
        is Outcome.Solved -> StudyOut(view(text, o.value), null)
        is Outcome.Unsupported -> StudyOut(null, A(o.reason.text(Lang.AR), o.reason.text(Lang.EN)))
    }
}

private fun approx(v: Double) = "\\approx ${jsStr(rnd(v, 2))}"
private fun x(v: XValue): String = when (v) { XValue.MinusInfinity -> "-\\infty"; XValue.PlusInfinity -> "+\\infty"; is XValue.At -> v.exact?.let(::texOf) ?: approx(v.approx) }
private fun y(v: YValue): String = when (v) {
    YValue.PlusInfinity -> "+\\infty"; YValue.MinusInfinity -> "-\\infty"
    is YValue.Exact -> texOf(v.value); is YValue.Approx -> approx(v.value); YValue.Undetermined -> "?"
}
private fun num(v: YValue?): Double? = when (v) { is YValue.Exact -> Evaluator.evalOrNull(v.value)?.toDouble(); is YValue.Approx -> v.value; else -> null }
private fun eq(a: String, b: String) = if (b.startsWith("\\approx")) "$a$b" else "$a=$b"
private fun say(m: Message): Ar = A(m.text(Lang.AR), m.text(Lang.EN))

/** a set of reals the way the book writes it: `ℝ`, `ℝ ∖ {−1}`, `]0, +∞[` */
internal fun setTexOf(s: RealSet): String = when (s) {
    RealSet.All -> "\\mathbb{R}"
    RealSet.Empty -> "\\emptyset"
    is RealSet.Finite -> "\\{${s.values.joinToString(",\\ ") { texOf(it) }}\\}"
    is RealSet.Union -> {
        val holes = holes(s)
        if (holes != null) "\\mathbb{R}\\setminus\\{${holes.joinToString(",\\ ") { texOf(it) }}\\}"
        else (s.intervals.map(::interval) + s.points.map { "\\{${texOf(it)}\\}" }).joinToString("\\cup ")
    }
}

/** the excluded values when the set is ℝ minus a few points; null otherwise */
private fun holes(s: RealSet): List<Expr>? {
    val u = s as? RealSet.Union ?: return null
    if (u.points.isNotEmpty() || u.intervals.first().low != Bound.NegInf || u.intervals.last().high != Bound.PosInf) return null
    return u.intervals.zipWithNext { a, b ->
        val h = a.high as? Bound.Finite; val l = b.low as? Bound.Finite
        if (h == null || l == null || h.value != l.value || h.closed || l.closed) return null
        h.value
    }.ifEmpty { null }
}

private fun interval(i: Interval): String {
    val l = when (val b = i.low) { is Bound.Finite -> (if (b.closed) "[" else "]") + texOf(b.value); else -> "]-\\infty" }
    val h = when (val b = i.high) { is Bound.Finite -> texOf(b.value) + if (b.closed) "]" else "["; else -> "+\\infty[" }
    return "$l,\\ $h"
}

private fun view(text: String, s: Study): StudyView {
    val cols = s.table.columns
    val said = s.explanation()
    fun first(key: String) = said.firstOrNull { it.key == key }?.let(::say)
    val f = numeric(s.function)
    // the engine prints f′ factored, ready for its sign; read that line back for its layout
    val derTex = said.firstOrNull { it.key == "graph.derivative" }?.args?.get("expr")?.let { e -> try { calcTex(Latex.of(MathEngine.parseNode(e))) } catch (_: RuntimeException) { null } } ?: texOf(s.derivative)

    val ends = ArrayList<Pair<String, YValue>>()
    for (c in cols) when (val at = c.x) {
        is XValue.At -> { c.leftLimit?.let { ends += "${x(at)}^{-}" to it }; c.rightLimit?.let { ends += "${x(at)}^{+}" to it } }
        else -> c.value?.let { ends += x(at) to it }
    }
    val steps = listOf(
        domain(s), limits(ends),
        FStep(
            "der", A("المشتق", "Derivative"), A("حساب المشتق", "The derivative"),
            A("نشتق التابع، ثم نكتب \$f'(x)\$ جداءً أو كسرًا واحدًا لنقرأ إشارته بسهولة.", "Differentiate, then write \$f'(x)\$ as one product or quotient to read its sign."), null,
            derivativeLines(text, derTex),
            first("graph.derivative.sign") ?: A("إشارة \$f'(x)\$ تخبرنا أين يتزايد التابع وأين يتناقص.", "The sign of \$f'(x)\$ tells where the function increases and where it decreases."),
        ),
        FStep(
            "tab", A("الجدول", "Table"), A("إشارة المشتق وجدول التغيرات", "Sign of f′ and variations"),
            cols.filter { it.derivative == DerivativeMark.ZERO }.let { z ->
                if (z.isEmpty()) A("لا ينعدم \$f'\$ على مجموعة التعريف.", "\$f'\$ has no zero on the domain.")
                else z.joinToString("،\\ ") { x(it.x) }.let { l -> A("ينعدم \$f'\$ عند \$x=${l.replace("،", ",")}\$.", "\$f'\$ is zero at \$x=${l.replace("،", ",")}\$.") }
            }, null,
            s.extrema.map { e -> eq("f(${x(e.point.x)})", y(e.point.y)) to if (e.kind == ExtremumKind.MAXIMUM) A("قيمة كبرى محلية", "Local maximum") else A("قيمة صغرى محلية", "Local minimum") },
            A("حيث \$f'>0\$ يتزايد التابع، وحيث \$f'<0\$ يتناقص. وعندما تتغير إشارة \$f'\$ عند نقطة من مجموعة التعريف نحصل على قيمة حدية.", "Where \$f'>0\$ the function increases; where \$f'<0\$ it decreases. When \$f'\$ changes sign at a point of the domain we get an extremum."),
            table = true,
        ),
        asymptotes(s, said),
        graphStep(s, f),
    )
    val tan = tangentAt(s)
    return StudyView(
        text, "f(x)=${texOf(s.function)}", steps, table(s), doubles(cols), cols.size, f,
        s.asymptotes.filterIsInstance<Asymptote.Oblique>().distinctBy { it.slope to it.intercept }.map { a ->
            val m = Evaluator.eval(a.slope).toDouble(); val k = Evaluator.eval(a.intercept).toDouble(); { v: Double -> m * v + k }
        },
        s.asymptotes.filterIsInstance<Asymptote.Vertical>().map { Evaluator.eval(it.x).toDouble() },
        s.asymptotes.filterIsInstance<Asymptote.Horizontal>().map { Evaluator.eval(it.y).toDouble() }.distinct(),
        tan, points(s), window(s, f),
    )
}

private fun domain(s: Study): FStep {
    val set = s.domain.set
    val holes = holes(set)
    val pred = holes?.firstOrNull()?.let { h ->
        val v = Evaluator.eval(h).toDouble()
        val decoys = listOf(-v, v + 1, v - 1, 0.0).filter { d -> d.isFinite() && holes.none { abs(Evaluator.eval(it).toDouble() - d) < 1e-9 } }.distinct().take(2).map { fr(it) }
        shuffled(texOf(h), decoys, s.function.hashCode()).let { (o, k) -> Pred(A("أي قيمة تُستبعد من مجموعة التعريف؟", "Which value is excluded from the domain?"), o, k) }
    }
    return FStep(
        "dom", A("التعريف", "Domain"), A("مجموعة التعريف", "The domain"),
        A("نبحث عن قيم \$x\$ التي تجعل كل جزء من \$f(x)\$ معرّفًا.", "Look for the values of \$x\$ that make every part of \$f(x)\$ defined."), pred,
        listOf("D_{f}=${setTexOf(set)}" to A("النتيجة", "Result")),
        if (set == RealSet.All) A("لا مقام ينعدم هنا، ولا جذر لعدد سالب، ولا لوغاريتم لعدد غير موجب، فالتابع معرّف عند كل عدد حقيقي.", "No denominator vanishes here, and there is no root of a negative number and no logarithm of a non-positive one: \$f\$ is defined for every real number.")
        else A("المقام لا يكون صفرًا، وما تحت الجذر التربيعي لا يكون سالبًا، وما داخل اللوغاريتم موجب تمامًا. نستبعد كل ما يخالف ذلك.", "A denominator is never zero, what is under a square root is never negative, and the inside of a logarithm is positive. Everything else is excluded."),
    )
}

private fun limits(ends: List<Pair<String, YValue>>): FStep {
    val known = ends.filter { it.second != YValue.Undetermined }
    val pred = known.lastOrNull()?.let { (at, v) ->
        val decoys = (listOf("+\\infty", "-\\infty", "0", "1") - y(v)).take(2)
        shuffled(y(v), decoys, at.hashCode() + known.size).let { (o, k) -> Pred(A("إلى أين يذهب \$f(x)\$ عندما \$x\\to $at\$؟", "Where does \$f(x)\$ go as \$x\\to $at\$?"), o, k) }
    }
    val lines = known.map { (at, v) -> "\\lim_{x\\to $at}f(x)=${y(v)}" to null as Ar? }
    return FStep(
        "lim", A("النهايات", "Limits"), A("النهايات عند أطراف مجموعة التعريف", "Limits at the ends of the domain"),
        if (ends.isEmpty()) A("مجموعة التعريف مغلقة من طرفيها، فلا نهاية نحسبها هنا.", "The domain is closed at both ends: no limit to find here.")
        else A("نحسب النهاية عند كل طرف مفتوح من مجموعة التعريف.", "Find the limit at every open end of the domain."),
        pred, lines,
        if (known.size < ends.size) A("إحدى النهايات لم يستطع المحرك التحقق منها، فلا تُعرض. احسبها بالمحلّل: «نهاية».", "The engine could not verify one of the limits, so it is not shown. Try it in the solver: “Limit”.")
        else A("نهاية لا نهائية عند عدد تعني مقاربًا شاقوليًا، ونهاية منتهية عند \$\\pm\\infty\$ تعني مقاربًا أفقيًا.", "An infinite limit at a number gives a vertical asymptote; a finite limit at \$\\pm\\infty\$ gives a horizontal one."),
    )
}

private fun derivativeLines(text: String, final: String): List<Pair<String, Ar?>> {
    val out = ArrayList<Pair<String, Ar?>>()
    (MathEngine.derivative(text) as? Outcome.Solved)?.steps.orEmpty()
        .filterNot { it.ruleId.startsWith("derivative.simplify") }
        .forEach { st ->
            val b = (st.before as? com.ahmadmol.enmath.core.math.steps.Statement.Expression)?.expr ?: return@forEach
            val a = (st.after as? com.ahmadmol.enmath.core.math.steps.Statement.Expression)?.expr ?: return@forEach
            out += "\\left(${texOf(b)}\\right)'=${texOf(a)}" to calcRule(st.ruleId, 0)
        }
    val last = "f'(x)=$final"
    out += last to if (out.isEmpty()) null else A("بعد التبسيط", "Simplified")
    return out
}

private fun side(s: Side) = if (s == Side.PLUS_INFINITY) "+\\infty" else "-\\infty"

private fun lineTex(m: Expr, k: Expr): String {
    val a = Evaluator.eval(m).toDouble(); val b = Evaluator.eval(k).toDouble()
    val mx = when { a == 1.0 -> "x"; a == -1.0 -> "-x"; else -> "${texOf(m)}x" }
    return if (b == 0.0) mx else "$mx${if (texOf(k).startsWith("-")) "" else "+"}${texOf(k)}"
}

private fun asymptotes(s: Study, said: List<Message>): FStep {
    val lines = ArrayList<Pair<String, Ar?>>()
    s.asymptotes.forEach { a ->
        lines += when (a) {
            is Asymptote.Vertical -> "x=${texOf(a.x)}" to A("مقارب شاقولي", "Vertical asymptote")
            is Asymptote.Horizontal -> "y=${texOf(a.y)}\\quad (${side(a.side)})" to A("مقارب أفقي", "Horizontal asymptote")
            is Asymptote.Oblique -> "y=${lineTex(a.slope, a.intercept)}\\quad (${side(a.side)})" to A("مقارب مائل", "Oblique asymptote")
        }
    }
    val pos = said.filter { it.key.startsWith("graph.position") }.map(::say)
    return FStep(
        "asy", A("المقاربات", "Asymptotes"), A("المقاربات", "Asymptotes"),
        if (lines.isEmpty()) A("لا يقترب الخط البياني من أي مستقيم.", "The curve gets close to no line.") else A("نقرؤها من النهايات التي حسبناها.", "Read them from the limits you found."), null, lines,
        if (pos.isEmpty()) A("المقارب مستقيم يقترب منه الخط البياني بلا حدود. النهايات وحدها تكشفه.", "An asymptote is a line the curve gets as close to as we like. Only the limits reveal it.")
        else A(pos.joinToString(" ") { it.first }, pos.joinToString(" ") { it.second }),
    )
}

private fun derAt(s: Study, v: Expr): Pair<Double, Expr>? = try {
    val m = com.ahmadmol.enmath.core.math.expr.Simplifier.simplify(s.derivative.substitute("x", v))
    Evaluator.evalOrNull(m)?.toDouble()?.takeIf { it.isFinite() }?.let { it to m }
} catch (_: RuntimeException) { null }

/** the tangent at x = 0 as (slope, intercept), when the curve has one there */
private fun tangentAt(s: Study): Pair<Double, Double>? {
    val y0 = s.yIntercept ?: return null
    val b = num(y0.y) ?: return null
    if (s.function.variables().isEmpty()) return null
    return derAt(s, Expr.ZERO)?.let { it.first to b }
}

private fun graphStep(s: Study, f: (Double) -> Double): FStep {
    val lines = ArrayList<Pair<String, Ar?>>()
    s.yIntercept?.let { lines += "(0,\\ ${y(it.y)})" to A("مع محور التراتيب", "On the y-axis") }
    s.xIntercepts.take(4).forEach { lines += "(${x(it.x)},\\ 0)" to A("مع محور الفواصل", "On the x-axis") }
    s.inflections.take(3).forEach { lines += "(${x(it.x)},\\ ${y(it.y)})" to A("نقطة انعطاف", "Inflection point") }
    val y0 = s.yIntercept?.y as? YValue.Exact
    val m = if (y0 != null && tangentAt(s) != null) derAt(s, Expr.ZERO)?.second else null
    if (y0 != null && m != null) {
        val zero = Evaluator.eval(m).signum() == 0
        lines += "y=${if (zero) texOf(y0.value) else lineTex(m, y0.value)}" to A("المماس عند \$x=0\$", "Tangent at \$x=0\$")
    }
    return FStep(
        "graph", A("الرسم", "Graph"), A("رسم الخط البياني", "Sketch the curve"),
        A("نرسم المقاربات أولًا، ثم النقاط المعروفة، ثم نصل بينها بحسب جدول التغيرات.", "Draw the asymptotes first, then the known points, then join them the way the table says."), null, lines,
        if (s.approximate) A("بعض القيم هنا تقريبية لأن المعادلة لا تُحل بصورة دقيقة، وهي مكتوبة بالرمز \$\\approx\$.", "Some values here are approximate because the equation has no exact solution; they are written with \$\\approx\$.")
        else A("النقاط الحدية والتقاطعات تثبّت الرسم، والمقاربات تقول إلى أين يذهب عند الأطراف.", "The turning points and intercepts pin the sketch down; the asymptotes say where it goes at the ends."),
        graph = true,
    )
}

/** the right answer among its decoys, at a place that does not change between two openings */
private fun shuffled(ok: String, decoys: List<String>, seed: Int): Pair<List<String>, Int> {
    val o = (listOf(ok) + decoys).distinct().shuffled(Random(seed))
    return o to o.indexOf(ok)
}

/* ── the variation table ── */

private fun table(s: Study): Map<String, Any?> {
    val cols = s.table.columns; val iv = s.table.intervals
    val der = ArrayList<Any>(); val fn = ArrayList<Any>()
    cols.forEachIndexed { i, c ->
        val l = iv.getOrNull(i - 1); val r = iv.getOrNull(i)
        val out = c.x is XValue.At && c.value == null
        der += when { out || c.derivative == DerivativeMark.UNDEFINED -> "||"; c.derivative == DerivativeMark.ZERO -> "0"; else -> "" }
        fn += if (out) "||" else c.value?.let { mapOf("v" to y(it), "pos" to place(l?.variation, r?.variation)) } ?: ""
        if (r != null) {
            der += when (r.variation) { Variation.INCREASING -> "+"; Variation.DECREASING -> "-"; Variation.CONSTANT -> "0"; Variation.OUTSIDE_DOMAIN -> "" }
            fn += when (r.variation) { Variation.INCREASING -> "up"; Variation.DECREASING -> "down"; else -> "" }
        }
    }
    return mapOf(
        "xs" to cols.map { x(it.x) }, "alt" to "variation table of f",
        "rows" to listOf(mapOf("label" to "f'(x)", "cells" to der), mapOf("label" to "f(x)", "kind" to "var", "cells" to fn)),
    )
}

private fun place(l: Variation?, r: Variation?): String = when {
    l == Variation.INCREASING || (l != Variation.DECREASING && r == Variation.DECREASING) -> "top"
    l == Variation.DECREASING || r == Variation.INCREASING -> "bot"
    else -> "mid"
}

private fun doubles(cols: List<TableColumn>): List<DblCell> = cols.mapIndexedNotNull { i, c ->
    if (c.x !is XValue.At || c.value != null) null
    else DblCell(2 * i, c.leftLimit?.let { y(it) to (it == YValue.PlusInfinity) }, c.rightLimit?.let { y(it) to (it == YValue.PlusInfinity) })
}

/* ── the graph ── */

private fun points(s: Study): List<Triple<Double, Double, String>> {
    val ext = s.extrema.mapNotNull { e -> num(e.point.y)?.let { Triple(e.point.x.approx, it, "solid") } }
    val y0 = s.yIntercept?.let { p -> num(p.y)?.let { Triple(0.0, it, "acc") } }
    val x0 = s.xIntercepts.map { Triple(it.x.approx, 0.0, "solid") }
    return (ext + listOfNotNull(y0) + x0).distinctBy { rnd(it.first, 6) to rnd(it.second, 6) }.take(8)
}

/** xmin, xmax, ymin, ymax: every point of interest with room around it */
private fun window(s: Study, f: (Double) -> Double): List<Double> {
    val xs = s.table.columns.mapNotNull { (it.x as? XValue.At)?.approx } + s.xIntercepts.map { it.x.approx } + 0.0
    val near = xs.filter { abs(it) <= 30 }
    val w = maxOf(4.0, (near.max() - near.min()) * .6)
    val xmin = floor(near.min() - w); val xmax = ceil(near.max() + w)
    val (lo, hi) = fitY(listOf(f), xmin, xmax, s.extrema.mapNotNull { num(it.point.y) } + s.asymptotes.filterIsInstance<Asymptote.Horizontal>().map { Evaluator.eval(it.y).toDouble() })
    return listOf(xmin, xmax, lo, hi)
}

/** functions of the same family as [text], for «a similar one»: only one the engine studies comes back */
internal fun similarStudy(text: String, r: Random = Random.Default): StudyView? {
    fun nz(n: Int): Int { while (true) { val v = r.nextInt(-n, n + 1); if (v != 0) return v } }
    fun s(v: Int) = if (v < 0) "$v" else "+$v"
    repeat(10) {
        val a = r.nextInt(1, 5); val b = nz(4)
        val t = when {
            "ln" in text -> if (r.nextBoolean()) "x*ln(x)${s(b)}x" else "ln(x)/x${s(b)}"
            "e^" in text -> "(x${s(b)})*e^(${if (r.nextBoolean()) "" else "-"}x)"
            "/" in text -> if (r.nextBoolean()) "x${s(b)}+${a * a}/(x${s(-b)})" else "(${a}x${s(b)})/(x${s(nz(3))})"
            else -> "x^3${s(3 * b)}x^2${s(nz(5))}"
        }
        if (t != text) studyOf(t).view?.let { return it }
    }
    return null
}
