package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.MField
import com.ahmadmol.enmath.l3.math.MFieldView
import com.ahmadmol.enmath.l3.math.Plot
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Chip
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Spinner
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.TopBar
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

/* ═══════════ 3 · the one keypad (showcase, SCR-TLS-03) ═══════════ */

private class KpMode(val tabs: List<String>, val action: Ar, val title: Ar, val sub: Ar, val icon: String)
private val KP_MODES = linkedMapOf(
    "player" to KpMode(listOf("123"), A("تحقّق", "Check"), A("داخل الدرس", "In a lesson"), A("123 وزر «تحقّق»", "123 and “Check”"), "book"),
    "exam" to KpMode(listOf("123", "fx", "lim"), A("احفظ", "Save"), A("في الامتحان", "In an exam"), A("123 · f(x) · lim ∫", "123 · f(x) · lim ∫"), "timer"),
    "solver" to KpMode(listOf("123", "fx", "lim"), A("حل", "Solve"), A("في المحلّل", "In the solver"), A("كل الألواح وزر «حل»", "All tabs and “Solve”"), "steps"),
)
private var kpMode by mutableStateOf("player")

internal fun regKeypad() = EM.reg(ScreenDef("keypad", "tools", "لوحة المفاتيح الرياضية", "Math keypad", tab = "tools") { _, _ -> KeypadShow() })

@Composable
private fun KeypadShow() {
    val c = L3.c
    val m = KP_MODES.getValue(kpMode)
    val mf = remember(kpMode) { MField().apply { set(listOf("x", "pow", "2", "right", "+", "frac", "1", "right", "2")) } }
    Column(Modifier.fillMaxSize()) {
        val scr = rememberScrollState()
        TopBar(t("لوحة المفاتيح الرياضية", "The math keypad"), scrolled = scr.value > 4)
        ScrBody(Modifier.weight(1f), scr = scr) {
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Intro("symbols", t("لوحة واحدة في كل التطبيق: الأزرار في أماكنها نفسها دائمًا، ويتغير اللوح وزر الإجراء بحسب المكان.", "One keypad across the app: keys never move; only the tabs and the action key change with the place."))
                MFieldView(mf, Modifier.padding(top = 16.dp).fillMaxWidth())
                Txt(t("جرّب الكسر والقوة والجذر. السهمان ينقلانك بين الخانات.", "Try fraction, power and root. The arrows move between slots."), L3.t.micro, color = c.ink3, modifier = Modifier.padding(top = 8.dp).fillMaxWidth(), align = TextAlign.Center)
            }
            Sec(t("أين تظهر؟", "Where does it appear?"))
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KP_MODES.forEach { (k, d) ->
                    Opt(pressed = k == kpMode, onClick = { kpMode = k }) {
                        ITile(d.icon, size = "sm", iconSize = 20.dp)
                        Column(Modifier.weight(1f)) {
                            Txt(T(d.title), cssT(16f, 600))
                            // small.t-label-s dir=auto inside the span: the 24.8 body strut, LTR runs isolated
                            Box(Modifier.heightIn(min = 24.8.dp), contentAlignment = Alignment.CenterStart) { Txt(isoAuto(T(d.sub)), L3.t.labelS, color = c.ink2) }
                        }
                    }
                }
            }
        }
        Dock(mf, t("مفاتيح سريعة", "Quick keys"), m.tabs, T(m.action)) {
            val a = T(m.action)
            EM.toast(t("زر «$a» يرسل الإجابة في هذا المكان", "“$a” submits the answer here"), icon = "check")
        }
    }
}

/** .tl-intro: an illustration beside a short paragraph */
@Composable
internal fun Intro(art: String, text: String, size: Int = 56) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Art(art, size)
        Txt(text, L3.t.bodyS, color = L3.c.ink2, modifier = Modifier.weight(1f))
    }
}

/** .opt: a choice row (pressed / ok / bad / dim) */
@Composable
internal fun Opt(
    modifier: Modifier = Modifier, pressed: Boolean = false, state: String = "", enabled: Boolean = true, center: Boolean = false, minH: Dp = 60.dp,
    onClick: () -> Unit, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    val c = L3.c
    val sh = r(16.dp)
    val (bd, bg) = when {
        state == "ok" -> c.ok to c.okCont
        state == "bad" -> c.bad to c.badCont
        pressed -> c.pri to c.priSoft
        else -> c.line2 to c.surface
    }
    val inset = state == "ok" || state == "bad" || pressed
    Row(
        modifier.press(enabled = enabled, scale = .975f, onClick = onClick).alpha(if (state == "dim") .55f else 1f)
            .heightIn(min = minH).clip(sh).background(bg).border(if (inset) 2.5.dp else 1.5.dp, bd, sh)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = if (center) Arrangement.Center else Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically, content = content,
    )
}

/* ═══════════ 4 · solver (SCR-TLS-04) ═══════════ */

private val EXAMPLES = mapOf(
    "g9" to listOf(
        "x^{2}-7x+12=0" to listOf("x", "pow", "2", "right", "−", "7", "x", "+", "1", "2", "=", "0"),
        "3(x-2)=2x+5" to listOf("3", "par", "x", "−", "2", "right", "=", "2", "x", "+", "5"),
        "\\frac{x}{2}+1=4" to listOf("frac", "x", "right", "2", "right", "+", "1", "=", "4"),
    ),
    "bac" to listOf(
        "x^{2}-2x-3=0" to listOf("x", "pow", "2", "right", "−", "2", "x", "−", "3", "=", "0"),
        "4x^{2}+4x+1=0" to listOf("4", "x", "pow", "2", "right", "+", "4", "x", "+", "1", "=", "0"),
        "x^{2}+x+1=0" to listOf("x", "pow", "2", "right", "+", "x", "+", "1", "=", "0"),
    ),
)
/** The equation the solver opens with. Grade 9: one its book solves (factoring, owner's choice 2026-12-21); the engine declines 2x² − 5x + 3 = 0 for Grade 9. */
private val DEFAULT_EQ = mapOf(
    "g9" to listOf("x", "pow", "2", "right", "−", "7", "x", "+", "1", "2", "=", "0"),
    "bac" to listOf("2", "x", "pow", "2", "right", "−", "5", "x", "+", "3", "=", "0"),
)
internal val DEFAULT_TEX = mapOf("g9" to "x^{2}-7x+12=0", "bac" to "2x^{2}-5x+3=0")
/** The default equation's coefficients (a, b, c) for a solution opened without any. */
private val DEFAULT_ABC = mapOf("g9" to Triple(1.0, -7.0, 12.0), "bac" to Triple(2.0, -5.0, 3.0))
private val UNSUP_EQ = listOf("sin", "x", "=", "frac", "x", "right", "2")

internal fun regSolver() = EM.reg(
    ScreenDef("solver", "tools", "المحلّل: حل خطوة بخطوة", "Solver: step by step", tab = "tools", states = listOf("default", "loading", "unsupported"), ownLoading = true) { p, c ->
        Solver(p, c.state)
    },
)

@Composable
private fun Solver(p: P, state: String) {
    val op = p["op"] as? String
    if (op != null && op in CALC_OPS.map { it.first } && op != "eq") { CalcSolver(op); return }
    val c = L3.c
    val scr = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        TopBar(t("حل خطوة بخطوة", "Step-by-step solver"), scrolled = scr.value > 4, acts = { IBtn("history", label = t("السجل", "History")) { EM.go("tool-history") } })
        if (state == "loading") {
            ScrBody(Modifier.weight(1f), scr = scr) {
                Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                    OverlineT(t("المعادلة", "Equation"), Modifier.padding(bottom = 8.dp))
                    StaticField(DEFAULT_TEX.getValue(EM.st.stage))
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Spinner(36.dp)
                    Txt(t("أحلّ المعادلة على جهازك…", "Solving on your device…"), L3.t.label.copy(fontWeight = FontWeight.W700), align = TextAlign.Center)
                    Txt(t("أقرأ المعاملات، ثم أختار الطريقة الأنسب.", "Reading the coefficients, then choosing the best method."), L3.t.labelS, color = c.ink2, align = TextAlign.Center)
                }
                Box(Modifier.padding(horizontal = 20.dp)) { Skel("cards") }
            }
            return@Column
        }
        val keys = (p["keys"] as? List<*>)?.map { it.toString() }
        val mf = remember(p, state) { MField().apply { set(if (state == "unsupported") UNSUP_EQ else keys ?: DEFAULT_EQ.getValue(EM.st.stage)) } }
        var busy by remember(mf) { mutableStateOf(false) }
        /** the lin the inline «unsupported» banner was raised for (it clears as soon as the field changes) */
        var inl by remember(mf) { mutableStateOf<String?>(if (state == "unsupported") mf.lin() else null) }
        var forced by remember(mf) { mutableStateOf<Ana?>(null) }
        if (state == "unsupported") remember(mf) { mf.mark = false; 0 }
        val lin = mf.lin()
        if (inl != null && inl != lin) inl = null
        if (forced != null && lin != forcedLin.value) forced = null
        val r = forced ?: analyse(lin)
        ScrBody(Modifier.weight(1f), scr = scr) {
            // the Baccalaureate's other operations: only for a real student, the site has the equation solver alone
            if (EM.isBac && (EM.progress != null || op == "eq")) OpChips("eq", Modifier.padding(bottom = 12.dp))
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    OverlineT(t("المعادلة", "Equation"))
                    Art(if (EM.isBac) "magnifier" else "lightbulb", 48, Modifier.vMargin(top = (-10).dp, bottom = (-4).dp))
                }
                MFieldView(mf, Modifier.fillMaxWidth())
                Row(Modifier.padding(top = 12.dp).heightIn(min = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (busy) {
                        Spinner(16.dp, 2.dp)
                        Txt(t("أحلّ…", "Solving…"), cssT(13f), color = c.ink2)
                    } else {
                        // after «حل» on an incomplete equation the field turns red: say why in the same red, not in grey
                        val failed = forced != null
                        val dot = when { failed -> c.bad; r.k == "quad" || r.k == "lin" -> c.ok; r.k == "empty" -> c.line2; else -> c.hint }
                        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
                        Txt(T(KIND_TXT[r.k]), if (failed) cssT(13f).copy(fontWeight = FontWeight.W600) else cssT(13f), color = if (failed) c.bad else c.ink2)
                    }
                }
                if (inl != null) {
                    Box(Modifier.padding(top = 16.dp).enter("fade-up", Mo.md)) {
                        Banner("compass", cls = "hint") {
                            Tx("**${t("هذه المعادلة خارج ما يحلّه المحلّل الآن", "This equation is outside what the solver handles now")}**")
                            Txt(t("يمكنك رسم طرفيها وقراءة نقطة التقاطع، أو تعديلها.", "You can graph both sides and read where they meet, or edit it."), L3.t.labelS)
                            val src = mf.tex()
                            Box(Modifier.padding(top = 8.dp)) {
                                Btn(t("لماذا؟ وما البدائل", "Why, and what else"), kind = "txt", size = "sm", iconEnd = "chevF") { EM.go("unsupported", p("src" to src)) }
                            }
                        }
                    }
                }
                Column(Modifier.padding(top = 20.dp)) {
                    OverlineT(t("أمثلة", "Examples"), strut = true)
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        EXAMPLES.getValue(EM.st.stage).forEach { (tx, ks) -> ExChip(tx) { mf.set(ks) } }
                    }
                }
            }
        }
        Dock(mf, t("ثم «حل»", "then “Solve”"), listOf("123", "fx", "lim"), t("حل", "Solve")) {
            if (busy) return@Dock
            val a = analyse(mf.lin())
            when (a.k) {
                "empty", "noeq", "novar" -> { mf.mark = false; forced = a; forcedLin.value = mf.lin(); EM.buzz(12) }
                "unsup" -> { mf.mark = false; inl = mf.lin() }
                else -> {
                    busy = true
                    pendingSolve.value = p("a" to a.a, "b" to a.b, "c" to a.c, "src" to mf.tex(), "lin" to mf.lin())
                }
            }
        }
        val go = pendingSolve.value
        if (busy && go != null) LaunchedEffect(go) {
            // the engine solves off the main thread while the «Solving…» line shows
            val linear = abs(num(go, "a", 0.0)) < 1e-12
            val sol = withContext(Dispatchers.Default) { engineSolution(go["lin"] as String, EM.isBac, linear) }
            delay(if (EM.st.static) 0 else 650)
            pendingSolve.value = null
            EM.go("solution", go + ("sol" to sol))
        }
    }
}

private val forcedLin = mutableStateOf("")
private val pendingSolve = mutableStateOf<P?>(null)

/** .tl-ex .chip: min-height 40, the maths at .98rem */
@Composable
internal fun ExChip(tex: String, onClick: () -> Unit) {
    val c = L3.c
    Box(
        Modifier.press(onClick = onClick).heightIn(min = 40.dp).clip(com.ahmadmol.enmath.l3.ui.Pill).border(1.dp, c.line2, com.ahmadmol.enmath.l3.ui.Pill).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { M(tex, size = L3.t.sz(15.68f)) }
}

/** dir="auto": a run whose first strong letter is Latin keeps its left-to-right order inside the RTL line */
internal fun isoAuto(s: String): String {
    val first = s.firstOrNull { it.isLetter() } ?: return s
    return if (first.code < 0x0590) "\u2066$s\u2069" else s
}

/** a field that shows maths only (the loading state) */
@Composable
private fun StaticField(tex: String) {
    val c = L3.c
    val sh = r(16.dp)
    Box(
        Modifier.fillMaxWidth().dropShadow(sh, Shadow(radius = 0.dp, spread = 5.dp, color = c.priSoft)).heightIn(min = 64.dp).clip(sh).background(c.surface).border(2.dp, c.pri, sh).padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { M(tex, size = L3.t.sz(24f)) }
}

/* ═══════════ 5 · solution (SCR-TLS-05) ═══════════ */

internal class SStep(val rule: Ar, val tex: List<String>, val why: Ar, val note: Ar? = null)
/** [answer]: the exact solution set in TeX when the engine solved it; otherwise the card prints [roots]. */
internal class Sol(val steps: List<SStep>, val roots: List<Double>, val kind: String, val answer: String? = null)

private fun nz(v: Double) = v != 0.0 && !v.isNaN()

internal fun buildSolution(a: Double, b: Double, c: Double, src: String?): Sol {
    val S = ArrayList<SStep>()
    val eq = polyTex(a, b, c)
    fun norm(s: String?) = (s ?: "").replace(Regex("\\s|\\\\left|\\\\right"), "")
    if (!src.isNullOrEmpty() && norm(src) != norm(eq)) S.add(
        SStep(A("ترتيب المعادلة", "Rearrange"), listOf(src, "\\Leftrightarrow\\ ${polyL(a, b, c)}=\\hl{0}"), A("ننشر الأقواس ونجمع كل الحدود في طرف واحد، فيبقى صفر في الطرف الآخر. الآن نعرف نوع المعادلة.", "Expand brackets and gather every term on one side, leaving zero on the other. Now the type is clear.")),
    )
    fun subLine(x: Double): List<String> {
        val parts = ArrayList<Triple<Double, String, Double>>()
        if (nz(a)) parts.add(Triple(a, "${par(x)}^{2}", a * x * x))
        if (nz(b)) parts.add(Triple(b, par(x), b * x))
        if (nz(c)) parts.add(Triple(c, "", c))
        val first = parts.mapIndexed { i, (k, body, _) ->
            (if (k < 0) "-" else if (i > 0) "+" else "") + (if (body.isNotEmpty()) (if (abs(k) == 1.0) "" else "${fr(abs(k))}\\times ") + body else fr(abs(k)))
        }.joinToString("")
        val second = parts.mapIndexed { i, (_, _, v) -> (if (v < 0) "-" else if (i > 0) "+" else "") + fr(abs(v)) }.joinToString("")
        return listOf(first, "=$second=\\hl{0}")
    }
    if (abs(a) < 1e-12) {
        val x = -c / b
        S.add(SStep(A("نقل الحد الثابت", "Move the constant"), listOf("${term(b, "x", true)}=\\hl{${fr(-c)}}"), A("ننقل العدد إلى الطرف الآخر بالإشارة المعاكسة، فيبقى الحد الذي فيه x وحده.", "Move the number across with the opposite sign, leaving the x term alone.")))
        if (abs(b - 1) > 1e-12) S.add(SStep(A("القسمة على معامل x", "Divide by the coefficient of x"), listOf("x=\\frac{${fr(-c)}}{${fr(b)}}=\\hl{${fr(x)}}"), A("نقسم الطرفين على العدد نفسه، فتبقى المساواة صحيحة.", "Dividing both sides by the same number keeps the equality true.")))
        S.add(SStep(A("التحقق", "Check"), subLine(x), A("نعوّض الحل في المعادلة الأصلية. إن أعطى صفرًا فالحل صحيح.", "Substitute the answer back. If it gives zero, the answer is right.")))
        return Sol(S, listOf(x), "lin")
    }
    val D = b * b - 4 * a * c
    S.add(SStep(A("الصورة العامة", "Standard form"), listOf("ax^{2}+bx+c=0", "a=\\hl{${fr(a)}},\\quad b=\\hl{${fr(b)}},\\quad c=\\hl{${fr(c)}}"), A("نقارن المعادلة بالصورة \$ax^{2}+bx+c=0\$ ونقرأ كل معامل مع إشارته. الخطأ في الإشارة هنا يغيّر كل ما بعده.", "Compare with \$ax^{2}+bx+c=0\$ and read each coefficient with its sign. A sign slip here changes everything after.")))
    S.add(
        SStep(
            A("المميّز", "Discriminant"),
            listOf("\\Delta=b^{2}-4ac", "\\Delta=${par(b)}^{2}-4\\times ${par(a)}\\times ${par(c)}", "\\Delta=${fr(b * b)}${if (4 * a * c < 0) "+" else "-"}${fr(abs(4 * a * c))}=\\hl{${fr(D)}}"),
            A("إشارة المميّز تخبرنا بعدد الحلول قبل أي حساب آخر.", "The sign of Δ tells how many solutions there are before anything else."),
        ),
    )
    val cnt = if (D > 1e-12) A("حلّان مختلفان", "two distinct solutions") else if (abs(D) < 1e-12) A("حل مضاعف واحد", "one double solution") else A("لا حلول حقيقية", "no real solutions")
    S.add(
        SStep(
            A("عدد الحلول", "Number of solutions"),
            listOf(if (D > 1e-12) "\\Delta=${fr(D)}\\hl{>0}" else if (abs(D) < 1e-12) "\\Delta=\\hl{0}" else "\\Delta=${fr(D)}\\hl{<0}"),
            A("إذا كان \$\\Delta>0\$ فهناك حلّان، وإذا كان \$\\Delta=0\$ فحل مضاعف، وإذا كان \$\\Delta<0\$ فلا حلول في \$\\mathbb{R}\$.", "\$\\Delta>0\$: two solutions. \$\\Delta=0\$: a double solution. \$\\Delta<0\$: none in \$\\mathbb{R}\$."),
            cnt,
        ),
    )
    var roots = emptyList<Double>()
    if (D > 1e-12) {
        val sq = sqrt(D)
        val sqR = toFrac(sq, 200)
        if (sqR != null) {
            val x1 = (-b - sq) / (2 * a); val x2 = (-b + sq) / (2 * a)
            roots = listOf(x1, x2).sorted()
            S.add(
                SStep(
                    A("قانون الحلين", "Quadratic formula"),
                    listOf("x=\\frac{-b\\pm\\sqrt{\\Delta}}{2a}", "x_{1}=\\frac{${fr(-b)}-${fr(sq)}}{${fr(2 * a)}}=\\hl{${fr(x1)}}", "x_{2}=\\frac{${fr(-b)}+${fr(sq)}}{${fr(2 * a)}}=\\hl{${fr(x2)}}"),
                    A("نطرح الجذر التربيعي للمميّز ثم نجمعه، ونقسم في الحالتين على \$2a\$.", "Subtract and then add \$\\sqrt{\\Delta}\$, dividing by \$2a\$ each time."),
                ),
            )
        } else {
            val isInt = D == floor(D)
            val (k, m) = if (isInt) simpRad(jsRound(D).toLong()).let { it.first.toDouble() to it.second.toDouble() } else 1.0 to D
            val rad = "${if (k == 1.0) "" else jsStr(k)}\\sqrt{${fr(m)}}"
            roots = listOf((-b - sq) / (2 * a), (-b + sq) / (2 * a)).sorted()
            S.add(
                SStep(
                    A("قانون الحلين", "Quadratic formula"),
                    listOf("x=\\frac{-b\\pm\\sqrt{\\Delta}}{2a}", "x=\\frac{${fr(-b)}\\pm \\hl{$rad}}{${fr(2 * a)}}", "x_{1}\\approx ${jsStr(rnd(roots[0], 3))},\\quad x_{2}\\approx ${jsStr(rnd(roots[1], 3))}"),
                    A("المميّز ليس مربعًا تامًا، فنترك الجذر في الحل الدقيق ونكتب القيم التقريبية للتحقق.", "Δ is not a perfect square, so we keep the root in the exact answer and give approximations to check."),
                ),
            )
        }
    } else if (abs(D) < 1e-12) {
        val x0 = -b / (2 * a)
        roots = listOf(x0)
        S.add(SStep(A("الحل المضاعف", "Double solution"), listOf("x_{0}=\\frac{-b}{2a}", "x_{0}=\\frac{${fr(-b)}}{${fr(2 * a)}}=\\hl{${fr(x0)}}"), A("عندما ينعدم المميّز يلتقي الحلّان في قيمة واحدة: رأس القطع المكافئ يمس محور الفواصل.", "When the discriminant is zero both solutions meet: the parabola touches the x-axis at its vertex.")))
    } else {
        S.add(SStep(A("النتيجة", "Result"), listOf("S=\\hl{\\emptyset}"), A("لا يوجد عدد حقيقي مربعه سالب، والقطع المكافئ لا يقطع محور x.", "No real number has a negative square; the parabola never meets the x-axis.")))
    }
    if (roots.isNotEmpty()) S.add(
        SStep(
            A("التحقق", "Check"), subLine(roots[0]),
            A("نعوّض في المعادلة الأصلية. هذه الخطوة تكشف أي خطأ حسابي قبل أن يكلّفك علامة.", "Substitute into the original equation. This catches any slip before it costs a mark."),
            if (roots.size > 1) A("وبالطريقة نفسها للحل الآخر.", "The same works for the other solution.") else null,
        ),
    )
    return Sol(S, roots, "quad")
}

private fun similar(): P {
    val rnd = if (EM.st.static) Random(7) else Random.Default
    val a = listOf(1, 1, 2, 3)[rnd.nextInt(4)]
    var r1: Int; var q: Int
    do { r1 = rnd.nextInt(9) - 4; q = rnd.nextInt(11) - 5 } while (r1 == 0 || q == 0 || r1 * a == q)
    return p("a" to a, "b" to -(a * r1 + q), "c" to r1 * q)
}

private fun num(p: P, k: String, d: Double) = (p[k] as? Number)?.toDouble() ?: d

internal fun regSolution() = EM.reg(ScreenDef("solution", "tools", "الحل خطوة بخطوة", "Step-by-step solution", tab = "tools") { p, _ -> Solution(p) })

private fun saveSol() = EM.toast(t("حُفظ الحل في دفتري", "Saved to my notebook"), icon = "bookmark")

@Composable
private fun Solution(p: P) {
    val c = L3.c
    val bac = EM.isBac
    val d = DEFAULT_ABC.getValue(EM.st.stage)
    val a = num(p, "a", d.first); val b = num(p, "b", d.second); val cc = num(p, "c", d.third)
    val calc = p["calc"] as? CalcAsk
    val src = if (calc != null) problemTex(calc) else p["src"] as? String
    val sol = remember(p) {
        (p["sol"] as? Sol) ?: engineSolution((p["lin"] as? String) ?: linOf(a, b, cc), bac, abs(a) < 1e-12) ?: buildSolution(a, b, cc, src)
    }
    var shown by remember(p) { mutableIntStateOf(1) }
    var before by remember(p) { mutableIntStateOf(0) }
    var fresh by remember(p) { mutableIntStateOf(0) }
    val open = remember(p) { mutableStateListOf<Int>() }
    var drawing by remember(p) { mutableStateOf(false) }
    if (drawing && calc != null) LaunchedEffect(calc) {
        val next = withContext(Dispatchers.Default) { similarCalc(calc) }
        drawing = false
        if (next != null) EM.go("solution", p("calc" to next.first, "sol" to next.second), replace = true, anim = "fwd") else EM.toast(t("لم أجد مسألة مشابهة الآن", "No similar one right now"), icon = "refresh")
    }
    val all = shown >= sol.steps.size
    val scr = rememberScrollState()
    val lastReq = remember { BringIntoViewRequester() }
    Column(Modifier.fillMaxSize()) {
        TopBar(t("الحل", "Solution"), scrolled = scr.value > 4, acts = { IBtn("bookmark", label = t("احفظ في دفتري", "Save to my notebook")) { saveSol() } })
        ScrBody(Modifier.weight(1f), scr = scr) {
            ProbCard(t("المسألة", "Problem"), src ?: polyTex(a, b, cc), tag = { Tag(T(if (calc != null) CALC_OPS.first { it.first == calc.op }.second else KIND_TXT[if (abs(a) < 1e-12) "lin" else "quad"]), "pri") })
            Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
                Timeline {
                    sol.steps.take(shown).forEachIndexed { i, s ->
                        val cur = i >= before && i == shown - 1
                        val isLast = !all && i == shown - 1
                        SolStep(
                            s, i, cur, open.contains(i), old = i < before,
                            modifier = if (isLast) Modifier.bringIntoViewRequester(lastReq) else Modifier,
                        ) { if (open.contains(i)) open.remove(i) else open.add(i) }
                    }
                    if (!all) LockedStep(shown)
                }
            }
            if (all && calc != null) Box(Modifier.bringIntoViewRequester(lastReq)) { CalcFinal(sol, calc) { AnswerCard(it, fit = true) } }
            else if (all) Final(sol, a, b, cc, Modifier.bringIntoViewRequester(lastReq))
        }
        Foot(sep = true) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (all) {
                    Box(Modifier.weight(1f)) { Btn(t("مسألة مشابهة", "A similar one"), kind = "ton", icon = "refresh", block = true, disabled = drawing) { if (calc != null) drawing = true else EM.go("solution", similar(), replace = true, anim = "fwd") } }
                    Btn(t("احفظ", "Save"), kind = "out", icon = "bookmark") { saveSol() }
                } else {
                    Box(Modifier.weight(1f)) { Btn(t("الخطوة التالية", "Next step"), size = "lg", icon = "chevD", block = true) { before = shown; shown = min(sol.steps.size, shown + 1); fresh++ } }
                    Btn(t("اعرض الكل", "Show all"), kind = "txt") { before = shown; shown = sol.steps.size; fresh++ }
                }
            }
        }
    }
    if (fresh > 0) LaunchedEffect(fresh) { delay(30); lastReq.bringIntoView() }
}

@Composable
private fun SolStep(s: SStep, i: Int, cur: Boolean, isOpen: Boolean, old: Boolean, modifier: Modifier = Modifier, onWhy: () -> Unit) {
    val c = L3.c
    val bac = EM.isBac
    val sh = r(if (bac) 14.dp else 16.dp)
    RailStep(13.dp, { m -> StepNum("${i + 1}", true, m) }, modifier.padding(bottom = if (bac) 8.dp else 12.dp).then(if (old) Modifier else Modifier.enter("fade-up", Mo.md, key = i))) {
        Column(
            Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, if (cur) mix(c.pri, .34f, c.line) else c.line, sh)
                .padding(start = 16.dp, end = 16.dp, top = if (bac) 8.dp else 12.dp, bottom = 4.dp),
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Tag(T(s.rule), "pri")
                WhyBtn(isOpen, Modifier.vMargin((-6).dp, (-6).dp).offset(x = 8.dp), onWhy)
            }
            Slate(s.tex)
            if (s.note != null) Txt(T(s.note), L3.t.labelS, color = c.ink2, modifier = Modifier.padding(bottom = 4.dp))
            if (isOpen) WhyBox(T(s.why), Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun LockedStep(i: Int) {
    val c = L3.c
    RailStep(11.5.dp, { m -> StepN(false, m.dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg))) { Txt("${i + 1}", L3.t.num(12f, 700, 1f), color = c.ink3) } }, Modifier.padding(bottom = if (EM.isBac) 8.dp else 12.dp)) {
        Box(Modifier.fillMaxWidth().alpha(.75f).dashBorder(c.line2, 1.5.dp, 16.dp, 5f, 4f).padding(horizontal = 17.5.dp, vertical = 13.5.dp)) {
            Txt(t("الخطوة التالية", "Next step"), cssT(13f), color = c.ink3)
        }
    }
}

/** draws a formula at its own width, smaller only when the card is narrower than it */
private fun Modifier.fitWidth() = layout { m, cs ->
    val p = m.measure(androidx.compose.ui.unit.Constraints())
    val k = min(1f, cs.maxWidth.toFloat() / p.width.coerceAtLeast(1))
    val w = (p.width * k).toInt(); val h = (p.height * k).toInt()
    layout(w, h) { p.placeWithLayer(0, 0) { scaleX = k; scaleY = k; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f) } }
}

/** the green answer card; [fit]: the engine's answers, one per line, may be longer than the site's */
@Composable
private fun AnswerCard(tex: String, fit: Boolean = false) {
    val c = L3.c
    val sh = r(24.dp)
    Row(
        Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp).fillMaxWidth().enter("pop", Mo.lg, easing = Mo.spring)
            .dropShadow(sh, Shadow(radius = 30.dp, spread = (-20).dp, offset = DpOffset(0.dp, 16.dp), color = mix(c.ok, .8f)))
            .clip(sh).grad(135f, 0f to c.okCont, 1f to mix(c.okCont, .55f, c.surface)).border(1.dp, mix(c.ok, .28f), sh).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.enter("tl-pop", 550, 150, Mo.spring2).dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 6.dp, color = mix(c.ok, .18f))).size(44.dp).clip(CircleShape).background(c.ok),
            contentAlignment = Alignment.Center,
        ) { Ic("check", size = 24.dp, color = c.surface) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Txt(t("الحل", "Answer"), cssT(12f), color = c.onOkCont.copy(alpha = .85f))
            if (fit) tex.split("\n").let { ls -> ls.forEach { M(it, Modifier.fitWidth(), size = L3.t.sz(if (ls.size > 1) 20f else 24.8f), color = c.onOkCont) } }
            else M(tex, size = L3.t.sz(24.8f), color = c.onOkCont)
        }
        Art("target", 56, Modifier.vMargin((-8).dp, (-8).dp))
    }
}

/** the answer card and the graph that shows it */
@Composable
private fun Final(sol: Sol, a: Double, b: Double, c0: Double, modifier: Modifier) {
    val c = L3.c
    val sh = r(24.dp)
    Column(modifier.fillMaxWidth()) {
        AnswerCard(sol.answer ?: setTex(sol.roots))
        val f = { x: Double -> a * x * x + b * x + c0 }
        val o: Map<String, Any?> = if (sol.kind == "quad") {
            val xv = -b / (2 * a); val yv = f(xv)
            val xmin = floor(xv - 3.2); val xmax = ceil(xv + 3.2)
            val (ymin, ymax) = if (a > 0) floor(min(yv, 0.0) - 1).let { it to it + 8 } else ceil(max(yv, 0.0) + 1).let { it - 8 to it }
            mapOf(
                "xmin" to xmin, "xmax" to xmax, "ymin" to ymin, "ymax" to ymax, "w" to 320, "h" to 220, "fns" to listOf(mapOf("f" to f)),
                "points" to sol.roots.mapIndexed { i, rt ->
                    val two = sol.roots.size > 1 && i == 0
                    // a whole-number root is already printed by the axis tick under it: a second label would sit on top of it
                    val whole = abs(rt - kotlin.math.round(rt)) < 1e-9
                    mapOf("x" to rt, "y" to 0.0, "cls" to "solid", "label" to if (whole) "" else dec(rnd(rt, 3)), "dx" to if (two) -14 else 6, "dy" to if (two) 16 else -10)
                },
                "draw" to !EM.st.static, "alt" to "parabola",
            )
        } else {
            val x0 = sol.roots[0]
            mapOf(
                "xmin" to floor(x0 - 5), "xmax" to ceil(x0 + 5), "ymin" to -4.0, "ymax" to 4.0, "w" to 320, "h" to 200, "fns" to listOf(mapOf("f" to f)),
                "points" to listOf(mapOf("x" to x0, "y" to 0.0, "cls" to "solid", "label" to "x = ${dec(rnd(x0, 3))}")),
                "draw" to !EM.st.static, "alt" to "line",
            )
        }
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth().enter("fade-up", Mo.lg).elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(8.dp)) {
            Plot(o, Modifier.fillMaxWidth())
            Txt(
                if (sol.roots.isNotEmpty()) t("الحلول هي نقاط تقاطع المنحنى مع محور الفواصل.", "The solutions are where the curve meets the x-axis.") else t("المنحنى لا يقطع محور الفواصل: لا حلول حقيقية.", "The curve never meets the x-axis: no real solutions."),
                cssT(13f), color = c.ink2, modifier = Modifier.padding(top = 8.dp).fillMaxWidth(), align = TextAlign.Center,
            )
        }
    }
}
