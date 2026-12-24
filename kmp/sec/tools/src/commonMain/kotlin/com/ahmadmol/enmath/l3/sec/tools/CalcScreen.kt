package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.MField
import com.ahmadmol.enmath.l3.math.MFieldView
import com.ahmadmol.enmath.l3.math.Plot
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Chip
import com.ahmadmol.enmath.l3.ui.fadeEdges
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Spinner
import com.ahmadmol.enmath.l3.ui.TopBar
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.floor

/* The screens of the engine tools (specs/engine-tools.md): the solver's calculus, and «type a function». */

/** «what do you want?»: the operations of the Baccalaureate solver; hidden in the site's own (demo) renders */
@Composable
internal fun OpChips(on: String, modifier: Modifier = Modifier) {
    // the row is longer than the screen: it opens on the chosen kind
    val s = rememberScrollState()
    val seen = remember { BringIntoViewRequester() }
    Row(modifier.fillMaxWidth().fadeEdges(s).horizontalScroll(s).padding(horizontal = 20.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CALC_OPS.forEach { (k, n) ->
            Chip(T(n), k == on, modifier = if (k == on) Modifier.bringIntoViewRequester(seen) else Modifier) { if (k != on) EM.go("solver", if (k == "eq") emptyMap() else p("op" to k), replace = true, anim = "none") }
        }
    }
    LaunchedEffect(on) { snapshotFlow { s.maxValue }.first { it in 1 until Int.MAX_VALUE }; seen.bringIntoView() }
}

private class CalcEx(val tex: String, val f: List<String>, val at: String = "", val from: List<String> = emptyList(), val to: List<String> = emptyList())

private val E_X = listOf("e", "pow", "x", "right")
private val CALC_EX = mapOf(
    "der" to listOf(
        CalcEx("x^{3}-3x+1", listOf("x", "pow", "3", "right", "−", "3", "x", "+", "1")),
        CalcEx("xe^{x}", listOf("x") + E_X),
        CalcEx("\\frac{x^{2}+1}{x-1}", listOf("frac", "x", "pow", "2", "right", "+", "1", "right", "x", "−", "1", "right")),
    ),
    "lim" to listOf(
        CalcEx("\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}", listOf("frac", "x", "pow", "2", "right", "−", "4", "right", "x", "−", "2", "right"), "2"),
        CalcEx("\\lim_{x\\to +\\infty}\\frac{2x^{2}-3x}{x^{2}+1}", listOf("frac", "2", "x", "pow", "2", "right", "−", "3", "x", "right", "x", "pow", "2", "right", "+", "1", "right"), "+inf"),
        CalcEx("\\lim_{x\\to -\\infty}xe^{x}", listOf("x") + E_X, "-inf"),
    ),
    "prim" to listOf(
        CalcEx("3x^{2}+2x", listOf("3", "x", "pow", "2", "right", "+", "2", "x")),
        CalcEx("xe^{x}", listOf("x") + E_X),
        CalcEx("\\ln x", listOf("ln", "par", "x", "right")),
    ),
    "int" to listOf(
        CalcEx("\\int_{0}^{2}(2x+1)\\,dx", listOf("2", "x", "+", "1"), from = listOf("0"), to = listOf("2")),
        CalcEx("\\int_{0}^{1}xe^{x}\\,dx", listOf("x") + E_X, from = listOf("0"), to = listOf("1")),
        CalcEx("\\int_{1}^{e}\\ln x\\,dx", listOf("ln", "par", "x", "right"), from = listOf("1"), to = listOf("e")),
    ),
    "log" to listOf(
        CalcEx("\\ln x+\\ln(x+1)=\\ln 6", listOf("ln", "par", "x", "right", "+", "ln", "par", "x", "+", "1", "right", "=", "ln", "par", "6", "right")),
        CalcEx("e^{2x}-3e^{x}+2=0", listOf("e", "pow", "2", "x", "right", "−", "3") + E_X + listOf("+", "2", "=", "0")),
        CalcEx("2\\ln x-4=0", listOf("2", "ln", "par", "x", "right", "−", "4", "=", "0")),
    ),
    "trig" to listOf(
        CalcEx("2\\sin x-1=0", listOf("2", "sin", "par", "x", "right", "−", "1", "=", "0")),
        CalcEx("\\sin 2x=\\cos x", listOf("sin", "par", "2", "x", "right", "=", "cos", "par", "x", "right")),
        CalcEx("2\\cos^{2}x+\\cos x-1=0", listOf("2", "cos", "par", "x", "right", "pow", "2", "right", "+", "cos", "par", "x", "right", "−", "1", "=", "0")),
        CalcEx("\\tan x=1", listOf("tan", "par", "x", "right", "=", "1")),
    ),
    "cpx" to listOf(
        CalcEx("x^{2}-2x+5=0", listOf("x", "pow", "2", "right", "−", "2", "x", "+", "5", "=", "0")),
        CalcEx("x^{2}+x+1=0", listOf("x", "pow", "2", "right", "+", "x", "+", "1", "=", "0")),
        CalcEx("x^{2}+4=0", listOf("x", "pow", "2", "right", "+", "4", "=", "0")),
    ),
)

/** the solver for a derivative, a limit, a primitive, an integral, or an equation of the Baccalaureate ([EQ_OPS]) */
@Composable
internal fun CalcSolver(op: String) {
    val c = L3.c
    val scr = rememberScrollState()
    val ex = CALC_EX.getValue(op)
    val eq = op in EQ_OPS
    val f = remember(op) { MField(if (eq) t("اكتب المعادلة", "Type the equation") else t("اكتب التابع", "Type the function")).apply { set(ex[0].f) } }
    val at = remember(op) { MField(t("العدد", "Number")).apply { if (op == "lim") set(ex[0].at.map { "$it" }) } }
    val lo = remember(op) { MField(t("من", "From")).apply { set(ex[0].from) } }
    val hi = remember(op) { MField(t("إلى", "To")).apply { set(ex[0].to) } }
    var place by remember(op) { mutableStateOf("num") }
    var side by remember(op) { mutableStateOf("both") }
    var act by remember(op) { mutableStateOf(f) }
    var asked by remember(op) { mutableStateOf<CalcAsk?>(null) }
    var bad by remember(op) { mutableStateOf<Pair<CalcAsk, Ar>?>(null) }
    val q = CalcAsk(op, engineText(f.lin()), if (op != "lim") "" else if (place == "num") engineText(at.lin()) else place, if (op == "lim" && place == "num") side else "both", engineText(lo.lin()), engineText(hi.lin()))
    val readable = !f.empty && readableAsk(q)
    if (bad != null && bad?.first != q) bad = null
    Column(Modifier.fillMaxSize()) {
        TopBar(t("حل خطوة بخطوة", "Step-by-step solver"), scrolled = scr.value > 4, acts = { IBtn("history", label = t("السجل", "History")) { EM.go("tool-history") } })
        ScrBody(Modifier.weight(1f), scr = scr) {
            OpChips(op, Modifier.padding(bottom = 12.dp))
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                OverlineT(if (eq) t("المعادلة", "Equation") else t("التابع f(x)", "The function f(x)"), Modifier.padding(bottom = 8.dp))
                Slot(f, act === f) { act = f }
                if (op == "lim") {
                    OverlineT(t("عندما يقترب x من", "As x tends to"), Modifier.padding(top = 16.dp, bottom = 8.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(t("عدد", "A number"), place == "num", modifier = Modifier.heightIn(min = 48.dp)) { place = "num"; act = at }
                        Chip("\u2066+∞\u2069", place == "+inf", modifier = Modifier.heightIn(min = 48.dp)) { place = "+inf"; act = f }
                        Chip("\u2066−∞\u2069", place == "-inf", modifier = Modifier.heightIn(min = 48.dp)) { place = "-inf"; act = f }
                    }
                    if (place == "num") Row(Modifier.padding(top = 12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Slot(at, act === at, Modifier.weight(1f)) { act = at }
                        Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for ((k, n) in listOf("both" to t("من الجهتين", "Both sides"), "right" to t("من اليمين", "Right"), "left" to t("من اليسار", "Left"))) Chip(n, side == k, modifier = Modifier.heightIn(min = 48.dp)) { side = k }
                            }
                        }
                    }
                }
                if (op == "int") {
                    OverlineT(t("حدّا التكامل", "The bounds"), Modifier.padding(top = 16.dp, bottom = 8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Slot(lo, act === lo, Modifier.weight(1f)) { act = lo }
                        Slot(hi, act === hi, Modifier.weight(1f)) { act = hi }
                    }
                }
                Row(Modifier.padding(top = 12.dp).heightIn(min = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (asked != null) { Spinner(16.dp, 2.dp); Txt(t("أحلّ…", "Solving…"), cssT(13f), color = c.ink2) }
                    else {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(if (readable) c.ok else if (f.empty) c.line2 else c.hint))
                        if (readable) M(problemTex(q), size = L3.t.sz(17f), color = c.ink2) else Txt(
                            when {
                                eq -> if (f.empty) t("اكتب معادلة بالمجهول x", "Type an equation in x") else t("أكمل كتابة المعادلة", "Finish typing the equation")
                                f.empty -> t("اكتب تابعًا للمتحول x", "Type a function of x")
                                else -> t("أكمل كتابة التابع", "Finish typing the function")
                            },
                            cssT(13f), color = c.ink2,
                        )
                    }
                }
                bad?.let { (_, why) -> Reason(why) }
                Examples { ex.forEach { e -> ExChip(e.tex) { f.set(e.f); act = f; if (op == "lim") { if (e.at.endsWith("inf")) place = e.at else { place = "num"; at.set(e.at.map { "$it" }) }; side = "both" }; if (op == "int") { lo.set(e.from); hi.set(e.to) } } } }
            }
        }
        Dock(act, t("ثم «حل»", "then “Solve”"), listOf("123", "fx"), t("حل", "Solve"), keys = when (op) { "trig" -> listOf("=", "sin", "cos", "π"); "log" -> listOf("=", "eˣ", "ln", "x²"); "cpx" -> listOf("=", "x²", "x", "+"); else -> listOf("eˣ", "x²", "ln", "√") }) {
            if (asked == null) { if (readable) asked = q else { f.mark = false; EM.buzz(12) } }
        }
    }
    asked?.let { a ->
        LaunchedEffect(a) {
            val o = withContext(Dispatchers.Default) { calculus(a) }
            asked = null
            if (o.sol != null) EM.go("solution", p("calc" to a, "sol" to o.sol)) else { bad = a to (o.reason ?: A("", "")); EM.buzz(12) }
        }
    }
}

/** one of several maths fields over a single keypad: the active one is the real field, the others wait for a tap */
@Composable
private fun Slot(f: MField, on: Boolean, modifier: Modifier = Modifier, onPick: () -> Unit) {
    val c = L3.c
    if (on) { MFieldView(f, modifier.fillMaxWidth()); return }
    val sh = r(16.dp)
    Box(modifier.fillMaxWidth().press(onClick = onPick).heightIn(min = 64.dp).clip(sh).background(c.surface).border(1.5.dp, c.line2, sh).padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        if (f.empty) Txt(f.placeholder ?: "", L3.t.bodyS, color = c.ink3) else M(f.tex(), size = L3.t.sz(24f))
    }
}

/** the engine's own words for why it stopped */
@Composable
private fun Reason(why: Ar) = Box(Modifier.padding(top = 16.dp).enter("fade-up", Mo.md)) {
    Banner("compass", cls = "hint") {
        Tx("**${t("لم أحلّ هذه المسألة", "I did not solve this one")}**")
        Tx(T(why), style = L3.t.labelS)
    }
}

@Composable
private fun Examples(content: @Composable () -> Unit) = Column(Modifier.padding(top = 20.dp)) {
    OverlineT(t("أمثلة", "Examples"), strut = true)
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

/** «type a function»: the field, the reason when it fails, examples and the keypad. [run] answers off the main thread. */
@Composable
internal fun AskFunction(title: String, action: String, examples: List<Pair<String, List<String>>>, start: String? = null, run: (String) -> Ar?, done: (String) -> Unit) {
    val c = L3.c
    val scr = rememberScrollState()
    val f = remember { MField(t("اكتب التابع", "Type the function")).apply { if (start != null) load(start) } }
    val text = engineText(f.lin())
    val readable = !f.empty && exprOf(text) != null
    var asked by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf<Pair<String, Ar>?>(null) }
    if (bad != null && bad?.first != text) bad = null
    Column(Modifier.fillMaxSize()) {
        TopBar(title, scrolled = scr.value > 4)
        ScrBody(Modifier.weight(1f), scr = scr) {
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                OverlineT(t("التابع f(x)", "The function f(x)"), Modifier.padding(bottom = 8.dp))
                MFieldView(f, Modifier.fillMaxWidth())
                Row(Modifier.padding(top = 12.dp).heightIn(min = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (asked != null) { Spinner(16.dp, 2.dp); Txt(t("أدرس التابع…", "Studying…"), cssT(13f), color = c.ink2) }
                    else {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(if (readable) c.ok else if (f.empty) c.line2 else c.hint))
                        Txt(if (readable) t("قرأتُ التابع", "I can read it") else if (f.empty) t("اكتب تابعًا للمتحول x", "Type a function of x") else t("أكمل كتابة التابع", "Finish typing the function"), cssT(13f), color = c.ink2)
                    }
                }
                bad?.let { (_, why) -> Reason(why) }
                Examples { examples.forEach { (tx, ks) -> ExChip(tx) { f.set(ks) } } }
            }
        }
        Dock(f, "", listOf("123", "fx"), action, keys = listOf("eˣ", "x²", "ln", "√")) {
            if (asked == null) { if (readable) asked = text else { f.mark = false; EM.buzz(12) } }
        }
    }
    asked?.let { a ->
        LaunchedEffect(a) {
            val why = withContext(Dispatchers.Default) { run(a) }
            asked = null
            if (why == null) done(a) else { bad = a to why; EM.buzz(12) }
        }
    }
}

/* ── the answer card of a calculus solution, with the graph that shows what it means ── */

@Composable
internal fun CalcFinal(sol: Sol, q: CalcAsk, card: @Composable (String) -> Unit) {
    val c = L3.c
    val sh = r(24.dp)
    Column(Modifier.fillMaxWidth()) {
        card(sol.answer.orEmpty())
        val (o, note) = remember(q, c) { calcPlot(q, c.bad, c.acc, c.curve2) } ?: return@Column
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth().enter("fade-up", Mo.lg).elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(8.dp)) {
            Plot(o, Modifier.fillMaxWidth())
            Tx(T(note), Modifier.padding(top = 8.dp).fillMaxWidth(), style = cssT(13f).copy(textAlign = TextAlign.Center), color = c.ink2)
        }
    }
}

/** the two sides of an equation as curves: where they meet is the solution. Complex roots have no such picture: the curve misses the axis. */
private fun equationPlot(q: CalcAsk, second: Color): Pair<Map<String, Any?>, Ar>? {
    val (l, r) = sidesOf(q.f)?.let { (a, b) -> numeric(a) to numeric(b) } ?: return null
    val (a, b) = if (q.op == "trig") 0.0 to 7.0 else -5.0 to 5.0
    val (lo, hi) = fitY(listOf(l, r), a, b)
    return window(a, b, lo, hi, 220) + mapOf("fns" to listOf(mapOf("f" to clipY(r, lo, hi), "color" to second), mapOf("f" to clipY(l, lo, hi))), "alt" to "both sides of the equation") to when (q.op) {
        "trig" -> A("طرفا المعادلة على الدورة الأولى \$[0,\\ 2\\pi[\$: كل نقطة تقاطع حل، ثم تتكرر الحلول مع كل دورة.", "Both sides over the first turn \$[0,\\ 2\\pi[\$: each meeting point is a solution, and they come back every turn.")
        "cpx" -> A("إذا لم يلتقِ المنحنيان فلا جذور حقيقية، والجذران عقديان.", "If the curves never meet there is no real root: the roots are complex.")
        else -> A("طرفا المعادلة: حيث يلتقي المنحنيان يقع الحل.", "Both sides of the equation: the solution is where the curves meet.")
    }
}

private fun calcPlot(q: CalcAsk, bad: Color, acc: Color, second: Color): Pair<Map<String, Any?>, Ar>? {
    if (q.op in EQ_OPS) return equationPlot(q, second)
    val f = compiled(q.f) ?: return null
    fun value(s: String) = exprOf(s)?.let { com.ahmadmol.enmath.core.math.expr.Evaluator.evalOrNull(it)?.toDouble() }
    return when (q.op) {
        "der", "prim" -> {
            val g = (if (q.op == "der") com.ahmadmol.enmath.core.math.MathEngine.derivative(q.f) else com.ahmadmol.enmath.core.math.MathEngine.antiderivative(q.f))
                .let { (it as? com.ahmadmol.enmath.core.math.steps.Outcome.Solved)?.value }?.let(::numeric) ?: return null
            val (lo, hi) = fitY(listOf(f, g), -5.0, 5.0)
            window(-5.0, 5.0, lo, hi, 220) + mapOf("fns" to listOf(mapOf("f" to clipY(g, lo, hi), "color" to second), mapOf("f" to clipY(f, lo, hi))), "alt" to "f and its derivative or primitive") to
                if (q.op == "der") A("التابع \$f\$ بالخط الأساسي و\$f'\$ بالخط الثاني: حيث \$f'\$ فوق المحور يصعد \$f\$.", "\$f\$ in the main colour, \$f'\$ in the second: where \$f'\$ is above the axis, \$f\$ goes up.")
                else A("التابع \$f\$ بالخط الأساسي وأحد توابعه الأصلية \$F\$ بالخط الثاني (\$c=0\$): ميل \$F\$ عند كل نقطة هو قيمة \$f\$.", "\$f\$ in the main colour and one primitive \$F\$ in the second (\$c=0\$): the slope of \$F\$ at each point is the value of \$f\$.")
        }
        "lim" -> {
            val x0 = value(q.at)
            val (a, b) = when { q.at == "+inf" -> -2.0 to 18.0; q.at == "-inf" -> -18.0 to 2.0; x0 != null -> floor(x0 - 5) to ceil(x0 + 5); else -> return null }
            val (lo, hi) = fitY(listOf(f), a, b)
            window(a, b, lo, hi, 220) + mapOf("fns" to listOf(mapOf("f" to clipY(f, lo, hi))), "asym" to if (x0 != null) listOf(mapOf("x" to x0)) else emptyList(), "alt" to "f near the point") to
                if (x0 != null) A("تابع المنحنى وهو يقترب من الخط المتقطع من كل جهة.", "Follow the curve as it nears the dashed line from each side.") else A("تابع المنحنى نحو طرف المحور: هذا ما تقوله النهاية.", "Follow the curve towards the end of the axis: that is what the limit says.")
        }
        else -> {
            val a = value(q.from) ?: return null; val b = value(q.to) ?: return null
            val l = floor(minOf(a, b) - 2); val h = ceil(maxOf(a, b) + 2)
            val (lo, hi) = fitY(listOf(f), l, h, listOf(f(a), f(b)).filter { it.isFinite() })
            window(l, h, lo, hi, 220) + mapOf("fns" to listOf(mapOf("f" to clipY(f, lo, hi))), "shade" to listOf(mapOf("a" to minOf(a, b), "b" to maxOf(a, b), "f" to f)), "alt" to "the area under f") to
                A("التكامل هو مساحة الجزء المظلل: ما فوق المحور يُحسب موجبًا وما تحته سالبًا.", "The integral is the shaded area: above the axis counts as positive, below as negative.")
        }
    }
}
