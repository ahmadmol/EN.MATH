package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ex.QT
import com.ahmadmol.enmath.l3.math.Keypad
import com.ahmadmol.enmath.l3.math.Plot
import com.ahmadmol.enmath.l3.ui.BackGuard
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max

/* ═══════════ the player screen (playerRender + playerMount) ═══════════ */

/** an inline-flex pill on a text line sits on the line's baseline: the line box grows by about 4 px */
private val INLINE_PILL = 4.dp

private val HINT_LBL = listOf("إشارة" to "Nudge", "استراتيجية" to "Strategy", "خطوة محلولة" to "Worked step", "الحل الكامل" to "Full solution")

@Composable
internal fun PlayerView(ply: Ply, onExit: () -> Unit) {
    val c = L3.c
    val step = ply.cur ?: return
    val isQ = step.type == null
    val item = if (isQ) ply.itemOf(step) else null
    val kpType = isQ && ply.keypad
    val fb = ply.fb
    val kp = kpType && fb == null
    val dens = LocalDensity.current
    val scr = rememberScrollState()
    var footH by remember { mutableIntStateOf(0) }
    var fbH by remember { mutableIntStateOf(0) }
    // while the sheet is up, the anchored answer area rises above it (and the character's head): liftFor
    val pres = EM.st.presence[ply.stage]
    val peek = fb != null && (pres == "full" || (pres == "quiet" && fb.kind == "bad" && fb.final))
    val extra = if (!peek) 12 else if (pres == "full") 94 else 66
    val padTarget: Dp = if (fb != null) with(dens) { max(0, fbH - footH).toDp() } + extra.dp else if (kpType) 12.dp else 20.dp
    val padB by animateDpAsState(padTarget, tween(Mo.lg, easing = Mo.dec), label = "plpad")

    // a new step starts at the top; a keypad question keeps its field in view above the keys
    LaunchedEffect(ply.view) { if (kpType) { withFrameNanos { }; scr.scrollTo(scr.maxValue) } else if (!ply.redraw) scr.scrollTo(0) }
    LaunchedEffect(fb?.key) {
        if (fb == null) return@LaunchedEffect
        if (!static) delay(120)
        snapshotFlow { scr.maxValue }.collect { if (static) scr.scrollTo(it) else scr.animateScrollTo(it) }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PlayerTop(ply, onExit)
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val minH = (maxHeight - padB).coerceAtLeast(0.dp)
                Column(Modifier.fillMaxSize().verticalScroll(scr)) {
                    Box(Modifier.fillMaxWidth().heightIn(min = minH), propagateMinConstraints = true) {
                        key(ply.view) {
                            Ink(c.ink, L3.t.base) {
                                when (step.type) {
                                    "try" -> TryView(ply, step)
                                    "concept" -> step.idea?.let { IdeaView(it) } ?: ConceptView(ply)
                                    "example" -> ExampleView(ply, scr, step.ex)
                                    else -> if (item != null) QView(ply, step, item, kpType)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(padB))
                }
            }
            if (kp) KpBox(ply, item!!) else PFoot(ply, step, Modifier.onSizeChanged { footH = it.height })
        }
        if (fb != null) key(fb.key) { FbSheet(ply, fb, item) { fbH = it } }
        Flash(ply)
    }
}

/* ── top bar: close · segmented progress · combo ── */

@Composable
private fun PlayerTop(ply: Ply, onExit: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = LocalInsets.current.top, start = 8.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        IBtn("close", label = EM.t("خروج", "Exit")) { onExit() }
        BackGuard { onExit() }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            ply.steps.indices.forEach { k ->
                val kind = if (k < ply.vi) (if (ply.segs.getOrNull(k) == "fix") "fix" else "done") else if (k == ply.vi) "now" else ""
                SegI(kind, Modifier.weight(1f), shimmer = true)
            }
        }
        Combo(if (!EM.isBac && ply.combo >= 2) ply.combo else null)
    }
}

/** the player top of the loading state: five empty segments, no combo */
@Composable
internal fun PlayerTopEmpty() {
    Row(
        Modifier.fillMaxWidth().padding(top = LocalInsets.current.top, start = 8.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        IBtn("close", label = EM.t("إغلاق", "Close")) { EM.back() }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) { repeat(5) { SegI("", Modifier.weight(1f)) } }
    }
}

@Composable
private fun Combo(n: Int?) {
    val c = L3.c
    if (n == null) { Spacer(Modifier.width(40.dp)); return }
    Row(
        Modifier.widthIn(min = 40.dp).pop(0, Mo.md, Mo.spring2, key = n).height(30.dp).clip(Pill).background(c.accCont).padding(start = 2.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ill("flame", 24.dp)
        Tx("$n", style = L3.t.num(13f, 700, 1f), color = c.onAccCont)
    }
}

/* ── foot: hint + main button ── */

private class Main(val label: String, val on: Boolean, val act: () -> Unit)

private fun mainOf(ply: Ply, step: Step): Main = when (step.type) {
    "try" -> if (ply.tryPick == null) Main(EM.t("اختر إجابة", "Pick an answer"), false) {} else Main(EM.t("تابع", "Continue"), true) { ply.advance() }
    "concept" -> Main(EM.t("فهمت، تابع", "Got it, continue"), true) { ply.advance() }
    "example" -> {
        val n = example(ply.stage).steps.size
        if (ply.shown < n) Main(EM.t("الخطوة التالية", "Next step"), true) { ply.shown++ }
        else if (!ply.exDone) Main(EM.t("اختر الناتج", "Pick the result"), false) {}
        else Main(EM.t("تابع إلى التدريب", "On to practice"), true) { ply.advance() }
    }
    else -> {
        val ready = ply.qs?.ready == true
        // a grey "Check" read as a broken button: until there is an answer, the button says what is missing
        val label = when {
            ready || ply.locked -> EM.t("تحقّق", "Check")
            ply.keypad -> EM.t("اكتب إجابتك", "Type your answer")
            else -> EM.t("اختر إجابتك", "Pick your answer")
        }
        Main(label, ready && !ply.locked) { ply.doCheck() }
    }
}

private fun hintBadge(ply: Ply): Int? = if (ply.hints in 1..3) 4 - ply.hints else null

private fun onHint(ply: Ply) = ply.hint { reveal ->
    artDialog(
        EM.t("أظهر الحل الكامل؟", "Show the full solution?"),
        EM.t("بعده لن تُحتسب هذه الإجابة، وسيأتيك سؤال توأم في جولة الإصلاح. التلميحات لا تكلّف جواهر أبدًا.", "After it this answer will not count, and a twin comes in the fix round. Hints never cost gems."),
        art = { Ill("lightbulb", 84.dp) },
        actions = listOf(
            com.ahmadmol.enmath.l3.core.DlgAction(EM.t("سأحاول أولًا", "I will try first")),
            com.ahmadmol.enmath.l3.core.DlgAction(EM.t("أظهر الحل", "Show solution"), "ton", act = reveal),
        ),
    )
}

@Composable
private fun PFoot(ply: Ply, step: Step, modifier: Modifier) {
    val c = L3.c
    val main = mainOf(ply, step)
    Column(
        modifier.fillMaxWidth().background(c.bg)
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = LocalInsets.current.bottom + 12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (step.type == null) HintBtn(56.dp, ply.hintOn, hintBadge(ply)) { onHint(ply) }
            Box(Modifier.weight(1f)) { Btn(main.label, kind = "pri", size = "lg", block = true, disabled = !main.on) { main.act() } }
        }
    }
}

/* ── the keypad box (.pl-kp): hint bar + the one maths keypad ── */

@Composable
private fun KpBox(ply: Ply, item: J) {
    val c = L3.c
    val sh = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val a = anim(Mo.lg, 0, Mo.dec, key = ply.view)
    val s = ply.qs ?: return
    val mf = s.field
    Column(
        Modifier.fillMaxWidth()
            .graphicsLayer { translationY = (1f - a.value) * 24.dp.toPx(); alpha = .4f + .6f * a.value }
            .dropShadow(sh, Shadow(radius = 30.dp, spread = (-20).dp, offset = DpOffset(0.dp, (-14).dp), color = INK.copy(alpha = .4f)))
            .clip(sh).background(c.surface2)
            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = c.line)),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            HintBtn(44.dp, ply.hintOn, hintBadge(ply), inBar = true) { onHint(ply) }
            Tx(EM.t("التلميح يُفتح بعد أول محاولة", "Hints unlock after your first try"), Modifier.weight(1f), style = L3.t.micro, color = c.ink3)
        }
        key(s.gen) { Keypad(mf, Modifier.fillMaxWidth(), tabs = QT.tabs(item), onEnter = { ply.doCheck() }, style = "pl") }
    }
}

/* ═══════════ try first (no marks) ═══════════ */

@Composable
private fun TryPill() = KindPill("spark", EM.t("جرّب أولًا · بلا علامات", "Try first · no marks"), "try")

@Composable
private fun ConceptHead(title: String) = StepHead("lightbulb", 46.dp, { KindPill("book", EM.t("الفكرة", "The idea")) }, title)

@Composable
private fun TryView(ply: Ply, st: Step) {
    val c = L3.c
    val bac = EM.isBac
    var n = 0
    fun d() = 40 * (n++).coerceAtMost(5)
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
        if (full()) {
            PlAsk(EM.T(st.text), { TryPill() }, Modifier.padding(top = 12.dp).fadeUp(d()))
        } else {
            Box(Modifier.fadeUp(d())) { StepHead("puzzle", 44.dp, { TryPill() }) }
            Tx(EM.T(st.text), Modifier.padding(top = 12.dp).fadeUp(d()), style = qText())
        }
        if (st.math != null) QMath(st.math, Modifier.padding(top = 16.dp).fadeUp(d()))
        val pick = ply.tryPick
        Column(Modifier.padding(top = 16.dp).fadeUp(d()), verticalArrangement = Arrangement.spacedBy(if (bac) 8.dp else 10.dp)) {
            st.opts.forEachIndexed { k, x ->
                val mark = if (pick == null) "" else if (x.ok) "ok" else if (k == pick) "on" else ""
                POpt(mark, Modifier.fillMaxWidth(), enabled = pick == null, onClick = { if (ply.tryPick == null) ply.tryPick = k }) {
                    if (x.m != null) M(x.m, size = L3.t.sz(16f * 1.3f))
                    else Tx(EM.T(x.t), style = L3.t.base.w(700), align = TextAlign.Center)
                }
            }
        }
        if (pick != null) Fact(st, Modifier.padding(top = 16.dp).fadeUp(0, Mo.lg))
        else Box(Modifier.fadeUp(d()))
    }
}

/** .pl-ask: the companion asks (G9, full presence) */
@Composable
private fun PlAsk(text: String, pill: @Composable () -> Unit, modifier: Modifier) {
    val c = L3.c
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.size(64.dp).e1hl(CircleShape, c).clip(CircleShape).drawBehind { softFill(c) }
                .border(1.5.dp, mix(c.pri, .25f), CircleShape),
        ) {
            Box(Modifier.padding(top = 4.dp)) { Char(EM.st.avatar[EM.st.stage] ?: "g9f", "think", 64.dp, "bust") }
        }
        AskBubble(Modifier.weight(1f)) {
            Box(Modifier.padding(bottom = INLINE_PILL)) { pill() }
            Tx(text, Modifier.padding(top = 8.dp), style = qText(16.8f))
        }
    }
}

/** .cmp-bubble with the premium hl + e1 */
@Composable
private fun AskBubble(modifier: Modifier, content: @Composable () -> Unit) {
    val c = L3.c
    val sh = r(18.dp)
    Box(modifier) {
        androidx.compose.foundation.Canvas(Modifier.size(12.dp).offset(x = (-7).dp, y = 18.dp).align(Alignment.TopStart)) {
            rotate(45f) {
                drawRect(c.surface)
                drawRect(c.line, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            }
        }
        Column(Modifier.fillMaxWidth().e1hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 17.dp, vertical = 13.dp)) {
            Ink(c.ink, L3.t.bodyS.lh(1.5f)) { content() }
        }
    }
}

/** .pl-fact: what the try was about, with its figure */
@Composable
private fun Fact(st: Step, modifier: Modifier) {
    val c = L3.c
    val sh = r(20.dp)
    Column(
        modifier.fillMaxWidth().e1hl(sh, c).clip(sh)
            .background(Brush.verticalGradient(0f to mix(c.goldCont, .6f, c.surface), .7f to c.surface))
            .border(1.dp, mix(c.gold, .22f, c.line), sh).padding(17.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).offset(y = (-4).dp), contentAlignment = Alignment.Center) { Ill("lightbulb", 44.dp) }
            Tx(html(EM.T(st.fact)), Modifier.weight(1f), style = L3.t.bodyS.lh(1.75f))
        }
        if (st.fig == "bars") TwoBars(Modifier.padding(top = 12.dp)) else if (st.fig == "vals") Vals(Modifier.padding(top = 12.dp))
    }
}

/** a lesson's idea: what to notice line by line, then the rule */
@Composable
private fun IdeaView(x: Idea) {
    val c = L3.c
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp).fadeUp(0, Mo.lg)) {
        ConceptHead(EM.T(x.title))
        val sh = r(22.dp)
        Column(
            Modifier.padding(top = 16.dp).fillMaxWidth().e1hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            x.lines.forEach { MBox(it, L3.t.math) }
            Tx(EM.T(x.note), Modifier.fillMaxWidth().padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
        }
        PlKey(EM.T(x.rule), x.formula, Modifier.padding(top = 16.dp))
    }
}

/* ═══════════ the interactive concept ═══════════ */

@Composable
private fun ConceptView(ply: Ply) {
    val c = L3.c
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp).fadeUp(0, Mo.lg)) {
        if (ply.stage == "g9") {
            val num = ply.num; val den = ply.den
            ConceptHead(EM.t("نقسم البسط والمقام على العدد نفسه", "Divide top and bottom by the same number"))
            val sh = r(22.dp)
            Column(Modifier.padding(top = 16.dp).fillMaxWidth().e1hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(start = 17.dp, end = 17.dp, top = 21.dp, bottom = 17.dp)) {
                MBox("\\frac{$num}{$den}", L3.t.mathL)
                FBar(den, num, 40.dp, Modifier.fillMaxWidth())
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    listOf(2, 3, 6).forEach { d ->
                        val dis = num % d != 0 || den % d != 0
                        Tok(disabled = dis, onClick = { ply.num = num / d; ply.den = den / d }) { M("\\div $d") }
                    }
                    Tok(onClick = { ply.num = 12; ply.den = 18 }) { Ic("refresh", size = 18.dp) }
                }
                Tx(
                    if (num == 2) EM.t("لا قاسم مشترك بين 2 و3 غير 1: الكسر مختزل.", "2 and 3 share no factor but 1: the fraction is reduced.")
                    else EM.t("اضغط عملية: تُطبَّق على البسط والمقام معًا.", "Tap an operation: it applies to top and bottom together."),
                    Modifier.fillMaxWidth().padding(top = 12.dp), style = L3.t.micro, color = c.ink3, align = TextAlign.Center,
                )
            }
            PlKey(
                EM.t("الشريط لا يتغير، فقط عدد الأجزاء. القسمة على <b>القاسم المشترك الأكبر</b> تعطي الكسر المختزل في خطوة واحدة.", "The bar never changes, only the number of parts. Dividing by the <b>greatest common divisor</b> reduces in one step."),
                "\\frac{a}{b}=\\frac{a\\div d}{b\\div d}", Modifier.padding(top = 16.dp),
            )
        } else {
            val x = ply.bx
            val fx = (x * x - 4) / (x - 2)
            ConceptHead(EM.t("حلّل، اختصر، ثم عوّض", "Factor, cancel, then substitute"))
            val sh = r(20.dp)
            Box(Modifier.padding(top = 16.dp).fillMaxWidth().e1hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(11.dp), contentAlignment = Alignment.Center) {
                Plot(
                    mapOf(
                        "xmin" to -1, "xmax" to 4, "ymin" to -1, "ymax" to 6, "w" to 320, "h" to 220,
                        "fns" to listOf(mapOf("f" to { z: Double -> z + 2 })),
                        "points" to listOf(mapOf("x" to 2, "y" to 4, "open" to true, "label" to "(2, 4)"), mapOf("x" to x.toDouble(), "y" to fx.toDouble(), "cls" to "acc", "r" to 5)),
                        "lines" to listOf(mapOf("x1" to x.toDouble(), "y1" to 0, "x2" to x.toDouble(), "y2" to fx.toDouble())),
                        "alt" to "graph of (x²−4)/(x−2), a line with a hole at (2, 4)",
                    ),
                    Modifier.fillMaxWidth(),
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.padding(top = 12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tx("x", Modifier.width(22.dp), style = TextStyle(fontFamily = L3.f.math, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontWeight = FontWeight.W600, fontSize = L3.t.sz(16.8f)), color = c.ink2, align = TextAlign.Center)
                    Range(x, 1f, 3f, Modifier.weight(1f)) { v ->
                        var nx = (kotlin.math.round(v * 100f) / 100f)
                        if (abs(nx - 2f) < .005f) nx = 2.001f
                        ply.bx = nx
                    }
                    Tx(fmt2(x), Modifier.width(40.dp), style = L3.t.num(16f, 600), align = TextAlign.Center)
                }
            }
            MBox("f(${fmt2(x)})=${if (x == 2f) "\\text{?}" else fmt2(fx)}", L3.t.sz(20f))
            PlKey(
                EM.t("المنحنى مستقيم فيه ثقب عند x = 2. التابع غير معرّف هناك، لكن نهايته موجودة وتساوي 4.", "The curve is a line with a hole at x = 2. The function is undefined there, yet its limit exists: 4."),
                "\\frac{x^{2}-4}{x-2}=\\frac{(x-2)(x+2)}{x-2}=x+2", Modifier.padding(top = 12.dp),
            )
        }
    }
}

/** Number.toFixed(2) */
internal fun fmt2(v: Float): String {
    val r = kotlin.math.round(v * 100.0) / 100.0
    val neg = r < 0
    val a = abs(r)
    val i = a.toLong()
    val f = kotlin.math.round((a - i) * 100).toLong()
    return (if (neg) "-" else "") + i + "." + f.toString().padStart(2, '0')
}

/* ═══════════ faded worked example: the last step is yours ═══════════ */

internal class ExLine(val what: AE, val lines: List<String>, val why: AE)
internal class Ex(val q: String, val steps: List<ExLine>, val opts: List<TryOpt>)

internal fun example(stage: String): Ex = if (stage == "g9") Ex(
    "\\frac{30}{45}",
    listOf(
        ExLine("حلّل العددين" to "Factor both numbers", listOf("30=2\\times\\hl{3\\times 5}", "45=3\\times\\hl{3\\times 5}"), "نبحث عن العوامل التي تظهر في العددين معًا." to "Look for the factors that appear in both numbers."),
        ExLine("القاسم المشترك الأكبر" to "Greatest common divisor", listOf("3\\times 5=\\hl{15}"), "جداء العوامل المشتركة هو القاسم المشترك الأكبر." to "The product of the shared factors is the GCD."),
        ExLine("اقسم البسط والمقام على 15" to "Divide top and bottom by 15", listOf("\\frac{30\\hl{\\div 15}}{45\\hl{\\div 15}}=\\,?"), "القسمة على العدد نفسه لا تغيّر قيمة الكسر." to "Dividing both by the same number keeps the value."),
    ),
    listOf(TryOpt("\\frac{2}{3}", ok = true), TryOpt("\\frac{6}{9}"), TryOpt("\\frac{3}{2}")),
) else Ex(
    "\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}",
    listOf(
        ExLine("التعويض يعطي" to "Substitution gives", listOf("\\hl{\\frac{0}{0}}\\ \\text{(${EM.t("عدم تعيين", "indeterminate")})}"), "البسط والمقام ينعدمان معًا عند ${mm("x=3")}." to "Top and bottom both vanish at ${mm("x=3")}."),
        ExLine("حلّل البسط" to "Factor the numerator", listOf("\\frac{\\hl{(x-3)(x+3)}}{x-3}"), "فرق مربعين: ${mm("a^{2}-b^{2}=(a-b)(a+b)")}." to "A difference of squares: ${mm("a^{2}-b^{2}=(a-b)(a+b)")}."),
        ExLine("اختصر ثم عوّض" to "Cancel, then substitute", listOf("\\lim_{x\\to 3}(\\hl{x+3})=\\,?"), "نختصر ${mm("(x-3)")} لأن ${mm("x\\neq 3")} قرب 3، ثم نعوّض." to "Cancel ${mm("(x-3)")}, since ${mm("x\\neq 3")} near 3, then substitute."),
    ),
    listOf(TryOpt("6", ok = true), TryOpt("0"), TryOpt("9")),
)

/** \hl{…} marks what changed; on older lines the mark is dropped (the prototype turns it into a faint underline) */
private fun unHl(tex: String): String {
    val sb = StringBuilder(); var i = 0
    while (i < tex.length) {
        if (tex.startsWith("\\hl{", i)) { i += 3; continue }
        sb.append(tex[i]); i++
    }
    return sb.toString()
}

@Composable
private fun ExampleView(ply: Ply, scr: ScrollState, own: Ex?) {
    val c = L3.c
    val bac = EM.isBac
    val e = own ?: remember(ply.stage, EM.st.lang) { example(ply.stage) }
    val shown = ply.shown
    val last = shown >= e.steps.size
    val req = remember { BringIntoViewRequester() }
    LaunchedEffect(shown, ply.exDone) { if (shown > 1 || ply.exDone) { delay(30); req.bringIntoView() } }
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp).fadeUp(0, Mo.lg)) {
        StepHead("pencil", 44.dp, { KindPill("steps", EM.t("مثال محلول · أكمل الخطوة الأخيرة", "Worked example · finish the last step")) })
        QMath(e.q, Modifier.padding(top = 16.dp))
        // .steps-tl.ex-steps: the timeline (its rail fades from pri to line)
        Box(Modifier.padding(top = 16.dp).fillMaxWidth()) {
            Box(
                Modifier.matchParentSize().padding(top = 14.dp, bottom = 14.dp).padding(start = 13.dp)
                    .drawBehind {
                        val w = 2.dp.toPx()
                        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                        drawRect(Brush.verticalGradient(listOf(mix(c.pri, .6f), c.line)), Offset(x, 0f), androidx.compose.ui.geometry.Size(w, size.height))
                    },
            )
            Column(Modifier.fillMaxWidth().padding(start = 36.dp)) {
                e.steps.take(shown).forEachIndexed { k, s ->
                    val old = k < shown - 1
                    val ask = last && k == shown - 1
                    ExStep(k, s, old, ask, if (!old) Modifier.bringIntoViewRequester(req) else Modifier)
                }
                if (!last) ExGhost(shown)
            }
        }
        if (last) {
            Row(Modifier.padding(top = 8.dp).fillMaxWidth().then(if (!ply.exDone) Modifier.bringIntoViewRequester(req) else Modifier), horizontalArrangement = Arrangement.spacedBy(if (bac) 8.dp else 10.dp)) {
                e.opts.forEachIndexed { k, x ->
                    POpt(ply.exMarks[k] ?: "", Modifier.weight(1f), grid = true, enabled = !ply.exDone, onClick = {
                        if (ply.exDone) Unit
                        else if (x.ok) { ply.exMarks[k] = "ok"; ply.exDone = true }
                        else { ply.exMarks[k] = "bad"; EM.toast(if (own == null) EM.t("راجع السطر الأخير: ما ناتج القسمة؟", "Check the last line: what does it give?") else EM.t("راجع السطر الأخير وجرّب مرة أخرى.", "Check the last line and try again."), icon = "bulb") }
                    }) { M(x.m!!, size = L3.t.sz(16f * 1.3f)) }
                }
            }
            if (ply.exDone) Banner("check", Modifier.padding(top = 12.dp).fadeUp(0, Mo.lg).bringIntoViewRequester(req), cls = "ok") {
                Tx(EM.t("صحيح. لاحظ: كل سطر مكافئ للذي قبله.", "Right. Notice: every line is equivalent to the one before."))
            }
        }
    }
}

@Composable
private fun ExStep(k: Int, s: ExLine, old: Boolean, ask: Boolean, modifier: Modifier) {
    val c = L3.c
    val bac = EM.isBac
    val sh = r(if (bac) 14.dp else 16.dp)
    val anim = if (old) Modifier else Modifier.fadeUp(0, Mo.md)
    Box(modifier.then(anim).padding(bottom = if (bac) 8.dp else 10.dp).fillMaxWidth()) {
        var m = Modifier.fillMaxWidth().e1hl(sh, c).clip(sh).background(if (ask) c.priSoft else c.surface)
        m = m.border(if (ask) 2.dp else 1.dp, if (ask) c.pri else c.line, sh)
        Column(m.padding(start = 15.dp, end = 15.dp, top = 11.dp, bottom = 7.dp)) {
            Tx(EM.T(s.what), style = L3.t.labelS.w(600).lh(1.55f), color = c.ink2)
            s.lines.forEach { tex -> MBox(if (old) unHl(tex) else tex, L3.t.sz(20.48f), start = true, pad = 3.dp) }
            Row(Modifier.padding(top = 2.dp, bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(Modifier.padding(top = 7.dp).size(6.dp).clip(CircleShape).background(c.acc))
                Tx(EM.T(s.why), style = L3.t.labelS.w(400).lh(1.55f), color = if (old) c.ink3 else c.ink2)
            }
        }
        StepN(k + 1, done = true, Modifier.align(Alignment.TopStart).offset(x = (-36).dp, y = 12.dp))
    }
}

@Composable
private fun ExGhost(k: Int) {
    val c = L3.c
    val bac = EM.isBac
    val sh = r(if (bac) 14.dp else 16.dp)
    Box(Modifier.padding(bottom = if (bac) 8.dp else 10.dp).fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = 42.dp).clip(sh).drawBehind {
                val w = 1.5.dp.toPx()
                drawRoundRect(
                    c.line2, Offset(w / 2, w / 2), androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
                    androidx.compose.ui.geometry.CornerRadius(sh.topStart.toPx(size, this) - w / 2),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(w, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4.5.dp.toPx(), 3.dp.toPx()))),
                )
            }.padding(horizontal = 15.5.dp, vertical = 11.5.dp),
            contentAlignment = Alignment.CenterStart,
        ) { Tx(EM.t("الخطوة التالية", "Next step"), style = L3.t.labelS.w(600), color = c.ink3) }
        StepN(k + 1, done = false, Modifier.align(Alignment.TopStart).offset(x = (-36).dp, y = 7.dp), ghost = true)
    }
}

/** .step .n: the numbered dot on the rail */
@Composable
private fun StepN(n: Int, done: Boolean, modifier: Modifier, ghost: Boolean = false) {
    val c = L3.c
    val bg = if (ghost) c.bg else if (done) c.pri else c.surface
    val bd = if (ghost) c.line2 else c.pri
    val fg = if (ghost) c.ink3 else if (done) c.onPri else c.pri
    Box(
        modifier.size(28.dp).dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg)).clip(CircleShape).background(bg).border(2.dp, bd, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Tx("$n", style = L3.t.num(12f, 700, 1f), color = fg) }
}

/* ═══════════ a question ═══════════ */

@Composable
private fun QView(ply: Ply, st: Step, item: J, kp: Boolean) {
    val c = L3.c
    val appRtl = rtl
    val s = ply.qs ?: return
    if (kp) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { QBody(ply, st, item, kp, appRtl, s) } else QBody(ply, st, item, kp, appRtl, s)
}

@Composable
private fun QBody(ply: Ply, st: Step, item: J, kp: Boolean, appRtl: Boolean, s: com.ahmadmol.enmath.l3.ex.QSt) {
    val c = L3.c
    run {
        Column(
            Modifier.fillMaxWidth()
                .then(if (kp) Modifier.background(c.surface2).drawBehind { drawLine(c.line, Offset(0f, .5.dp.toPx()), Offset(size.width, .5.dp.toPx()), 1.dp.toPx()) } else Modifier)
                .padding(start = 20.dp, end = 20.dp, top = if (kp) 13.dp else 16.dp),
            // the answers follow the question (a short question left a wide empty band above answers pinned low);
            // with the maths keyboard the field still sits low, next to the keys
            verticalArrangement = if (kp) Arrangement.SpaceBetween else Arrangement.Top,
        ) {
            QCard(st, item, kp, appRtl, Modifier.fadeUp(0, Mo.lg))
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().padding(top = if (kp) 12.dp else 20.dp).fadeUp(70, Mo.lg)) {
                    // .pl-q.kp .mfield { min-height: 60px }
                    androidx.compose.runtime.CompositionLocalProvider(com.ahmadmol.enmath.l3.ex.LocalQFieldMin provides (if (kp) 60.dp else null)) {
                        QT[item["type"].str]?.Render(item, s)
                    }
                }
                if (ply.hints > 0) HintCard(ply, item)
                ply.inl?.let { w -> Banner("info", Modifier.padding(top = 12.dp), cls = "hint") { Tx(html(w)) } }
            }
        }
    }
}

/** .pl-qcard: kind pill, the sentence, the maths panel; a pri (twin: acc) stripe on the reading-start edge */
@Composable
private fun QCard(st: Step, item: J, kp: Boolean, appRtl: Boolean, modifier: Modifier) {
    val c = L3.c
    val bac = EM.isBac
    val sh = r(if (bac) 18.dp else 22.dp)
    val tone = if (st.twin) c.acc else c.pri
    Box(
        modifier.fillMaxWidth()
            .dropShadow(sh, Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = INK.copy(alpha = .05f)))
            .dropShadow(sh, Shadow(radius = 30.dp, spread = (-20).dp, offset = DpOffset(0.dp, 14.dp), color = INK.copy(alpha = .3f)))
            .clip(sh).background(c.surface).hlOnly(sh, c).border(1.dp, c.line, sh),
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 17.dp, end = 17.dp, top = if (bac) 13.dp else 17.dp, bottom = if (bac) 9.dp else 13.dp)) {
            KindPill(if (st.twin) "wrench" else "edit", if (st.twin) EM.t("سؤال توأم · جولة الإصلاح", "Twin question · fix round") else EM.T(item["kind"]), if (st.twin) "twin" else "", Modifier.padding(bottom = INLINE_PILL))
            Tx(html(EM.T(item["text"])), Modifier.padding(top = 8.dp), style = qText(if (bac) 16.96f else 18f))
            val math = item["math"]
            if (!math.isNull && math.str.isNotEmpty()) {
                QMath(
                    math.str,
                    Modifier.padding(top = if (bac) 8.dp else 12.dp).layout { m, cs ->
                        val ext = 16.dp.roundToPx()
                        val w = cs.maxWidth + 2 * ext
                        val p = m.measure(cs.copy(minWidth = w, maxWidth = w))
                        layout(cs.maxWidth, p.height) { p.place(-ext, 0) }
                    },
                    inCard = true, kp = kp,
                )
            }
        }
        Box(Modifier.matchParentSize()) {
            Box(
                Modifier.align(if (appRtl) AbsoluteAlignment.CenterRight else AbsoluteAlignment.CenterLeft).width(4.dp).fillMaxHeight()
                    .graphicsLayer { alpha = .75f }.background(Brush.verticalGradient(listOf(tone, mix(tone, .2f)))),
            )
        }
    }
}

/** .hint-card.pl-hint: the hints revealed so far (nudge, strategy, worked step, full solution) */
@Composable
private fun HintCard(ply: Ply, item: J) {
    val c = L3.c
    val sh = r(18.dp)
    val req = remember { BringIntoViewRequester() }
    LaunchedEffect(ply.revealed) { if (ply.revealed > 0) { delay(30); req.bringIntoView() } }
    val hs = item["hints"].list
    Column(
        Modifier.padding(top = 16.dp).bringIntoViewRequester(req).fillMaxWidth().fadeUp(0, Mo.md, key = ply.hints)
            .clip(sh).background(c.hintCont).border(1.dp, mix(c.hint, .2f), sh).padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Ink(c.onHintCont, L3.t.bodyS.lh(1.6f)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Ill("lightbulb", 30.dp)
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(hs.size.coerceAtLeast(4)) { k -> Box(Modifier.weight(1f).height(4.dp).clip(r(2.dp)).background(if (k < ply.hints) c.hint else mix(c.hint, .25f))) }
                }
            }
            hs.take(ply.hints).forEachIndexed { k, h ->
                Tx("{b|${EM.T(HINT_LBL[k.coerceAtMost(3)])}:} " + html(EM.T(h)), if (k > 0) Modifier.padding(top = 8.dp) else Modifier)
            }
            if (ply.hints >= 4) Tx(EM.t("هذه الإجابة لن تُحتسب، وسيأتيك سؤال توأم.", "This answer will not count; a twin question will follow."), Modifier.padding(top = 8.dp), style = L3.t.micro)
        }
    }
}

/* ═══════════ the feedback sheet: the character peeks from behind it ═══════════ */

@Composable
private fun FbSheet(ply: Ply, fb: Fb, item: J?, onH: (Int) -> Unit) {
    val c = L3.c
    val bac = EM.isBac
    val pres = EM.st.presence[ply.stage]
    val kind = fb.kind
    val mood = if (kind == "ok") "correct" else if (kind == "form") "think" else if (fb.final) "wrong" else "retry"
    val peek = pres == "full" || (pres == "quiet" && kind == "bad" && fb.final)
    val quiet = pres != "full"
    val (bg, fg, mk) = when (kind) {
        "ok" -> Triple(c.okCont, c.onOkCont, c.ok)
        "form" -> Triple(c.hintCont, c.onHintCont, c.hint)
        else -> Triple(c.badCont, c.onBadCont, c.bad)
    }
    val title = when {
        kind == "ok" -> if (fb.first && !bac) EM.t("ممتاز، من أول مرة", "Great, first try") else EM.t("صحيح", "Correct")
        kind == "form" -> EM.t("القيمة صحيحة، بصيغة أخرى", "Right value, another form")
        fb.final -> EM.t("لنرَ الحل معًا", "Let's see it together")
        else -> EM.t("ليس بعد", "Not yet")
    }
    val okWhy = item?.let { html(EM.T(it["okWhy"])) }.orEmpty()
    val sh = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val rise = anim(Mo.lg, 0, Mo.dec)
    val showXp = kind == "ok" && fb.first
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { onH(it.height) }
                .graphicsLayer { translationY = (1f - rise.value) * size.height },
        ) {
            if (peek) {
                val sz = if (quiet) 96.dp else 128.dp
                val up = anim(Mo.xl, 60, Mo.spring2)
                Box(
                    Modifier.align(Alignment.TopEnd).padding(end = 10.dp).offset(y = if (quiet) (-80).dp else (-108).dp).size(sz)
                        .graphicsLayer { translationY = (1f - up.value) * 46.dp.toPx() },
                ) { Char(EM.st.avatar[ply.stage] ?: "g9f", mood, sz, "half") }
            }
            Column(
                Modifier.fillMaxWidth()
                    .dropShadow(sh, Shadow(radius = 40.dp, spread = (-16).dp, offset = DpOffset(0.dp, (-18).dp), color = if (c.dark) Color.Black.copy(alpha = .6f) else INK.copy(alpha = .3f)))
                    .clip(sh).background(bg)
                    .drawBehind { ellipseGrad(.5f, 0f, .9f, .6f, 0f to Color.White.copy(alpha = if (c.dark) .05f else .35f), .7f to Color.Transparent) }
                    .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = if (c.dark) .06f else .5f)))
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = LocalInsets.current.bottom + 16.dp),
            ) {
                Ink(fg, L3.t.base) {
                    Row(
                        Modifier.fillMaxWidth().then(if (peek) Modifier.padding(end = if (quiet) 86.dp else 118.dp).heightIn(min = 40.dp) else Modifier),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FbMark(kind, mk, fb.key)
                        Tx(title, style = TextStyle(fontFamily = L3.f.display, fontWeight = FontWeight.W600, fontSize = L3.t.h2.fontSize).lh(1.3f))
                        if (showXp && !peek) { Spacer(Modifier.weight(1f)); Xp(false) }
                    }
                    val why = fb.why
                    if (kind == "ok") {
                        if (why.isNotEmpty()) Tx(why, Modifier.padding(top = 12.dp), style = L3.t.bodyS.lh(1.6f))
                        if (okWhy.isNotEmpty()) {
                            if (!ply.whyOpen) WhyTog(fg) { ply.whyOpen = true }
                            else Tx(okWhy, Modifier.padding(top = 12.dp).fadeUp(0, Mo.md), style = L3.t.bodyS.lh(1.6f))
                        }
                    } else {
                        if (why.isNotEmpty()) Tx(why, Modifier.padding(top = 12.dp), style = L3.t.bodyS.lh(1.6f))
                        if (fb.final && okWhy.isNotEmpty()) PlRight(okWhy)
                        if (fb.final) Tx(EM.t("سيعود هذا السؤال بصيغة جديدة في جولة الإصلاح.", "This question returns as a new variant in the fix round."), Modifier.padding(top = 8.dp).graphicsLayer { alpha = .85f }, style = L3.t.micro)
                    }
                    Row(Modifier.padding(top = 16.dp).fillMaxWidth()) {
                        if (kind == "ok" || fb.final) FbBtn(EM.t("تابع", "Continue"), if (kind == "ok") c.ok else c.bad, c.surface, true, fb.auto) { ply.fbNext() }
                        else if (kind == "form") FbBtn(EM.t("حاول مجددًا", "Try again"), c.hint, c.surface, false, fb.auto) { ply.fbRetry() }
                        else FbBtn(EM.t("حاول مجددًا", "Try again"), c.bad, c.surface, true, fb.auto) { ply.fbRetry() }
                    }
                }
            }
            // .has-cmp .xp: top −12 from the sheet, at the gutter (its translateY(−100 %) is overridden by the pop animation's transform)
            if (showXp && peek) Box(Modifier.align(Alignment.TopStart).padding(start = 20.dp).offset(y = (-12).dp)) { Xp(true) }
        }
    }
}

/** .fb-h .mark: pops in; a right answer sends a ring outward, a wrong one shakes */
@Composable
private fun FbMark(kind: String, mk: Color, key: Int) {
    val c = L3.c
    val burst = anim(if (kind == "ok") 700 else 0, 200, Mo.dec, key)
    Box(contentAlignment = Alignment.Center) {
        if (kind == "ok" && !static && burst.value < 1f) {
            Box(
                Modifier.size(50.dp).graphicsLayer { val s = .7f + 1.05f * burst.value; scaleX = s; scaleY = s; alpha = .9f * (1f - burst.value) }
                    .border(2.5.dp, c.ok, CircleShape),
            )
        }
        Box(
            Modifier.size(40.dp).pop(80, Mo.lg, Mo.spring, key = key).then(if (kind == "bad") Modifier.shake(380, 420, key) else Modifier)
                .clip(CircleShape).background(mk),
            contentAlignment = Alignment.Center,
        ) { Ic(if (kind == "ok") "check" else if (kind == "form") "info" else "close", size = 20.dp, color = c.surface) }
    }
}

/** .pl-fb .xp: +5 XP */
@Composable
private fun Xp(lifted: Boolean) {
    val c = L3.c
    var m = Modifier.pop(300, Mo.lg, Mo.spring2)
    if (lifted) m = m.dropShadow(Pill, Shadow(radius = 24.dp, spread = (-6).dp, offset = DpOffset(0.dp, 8.dp), color = INK.copy(alpha = .16f)))
        .dropShadow(Pill, Shadow(radius = 6.dp, offset = DpOffset(0.dp, 2.dp), color = INK.copy(alpha = .06f)))
    Row(
        m.clip(Pill).background(if (lifted) c.surface else mix(c.ok, .16f)).absolutePadding(left = 0.dp).padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ill("star", 22.dp)
        Tx(ltr("+5 XP"), style = L3.t.num(13f, 700, 1.3f), color = if (lifted) c.ink else androidx.compose.ui.graphics.Color.Unspecified)
    }
}

/** .why-tog: «لماذا؟» opens the explanation */
@Composable
private fun WhyTog(fg: Color, onClick: () -> Unit) {
    Row(
        Modifier.padding(top = 12.dp).press(onClick = onClick).heightIn(min = 40.dp).clip(Pill).background(mix(fg, .09f)).absolutePadding(left = 14.dp, right = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Tx(EM.t("لماذا؟", "Why?"), style = L3.t.labelS.w(600), color = fg)
        Ic("chevD", Modifier.graphicsLayer { alpha = .8f }, size = 16.dp, color = fg)
    }
}

/** .pl-right: the right answer, set apart from the explanation */
@Composable
private fun PlRight(okWhy: String) {
    val c = L3.c
    Row(
        Modifier.padding(top = 12.dp).fillMaxWidth().clip(r(14.dp)).background(mix(c.surface, if (c.dark) .45f else .62f)).padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Ic("check", Modifier.padding(top = 3.dp), size = 18.dp, color = c.ok)
        Tx("{b|${EM.t("الصواب", "Right")}:} $okWhy", Modifier.weight(1f), style = L3.t.bodyS.lh(1.6f), color = c.ink)
    }
}

/* ═══════════ the companion's peek on a hint (flashCmp) ═══════════ */

@Composable
private fun Flash(ply: Ply) {
    val n = ply.flash
    if (n == 0 || static) return
    key(n) { FlashPeek(ply, n) }
}

@Composable
private fun FlashPeek(ply: Ply, n: Int) {
    run {
        val a = anim(2400, 0, Mo.std, n)
        if (a.value < 1f) Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(end = 20.dp, top = LocalInsets.current.top + 60.dp).width(64.dp)
                    .graphicsLayer {
                        val v = a.value
                        // pl-peek: 0 → 14 % in, hold to 82 %, then out
                        val (al, ty, s) = when {
                            v < .14f -> { val k = v / .14f; Triple(k, 10f * (1 - k), .8f + .2f * k) }
                            v < .82f -> Triple(1f, 0f, 1f)
                            else -> { val k = (v - .82f) / .18f; Triple(1f - k, -6f * k, 1f - .04f * k) }
                        }
                        alpha = al; translationY = ty * density; scaleX = s; scaleY = s
                    },
            ) { Char(EM.st.avatar[ply.stage] ?: "g9f", "think", 64.dp, "bust") }
        }
    }
}

/** the sheet's .btn lg (btn-ok · btn-bad clay, btn-ton flat); [ring] = the focus the prototype gives it (outline 2.5 pri, offset 2, radius 12) */
@Composable
private fun FbBtn(label: String, bg: Color, fg: Color, clay: Boolean, ring: Boolean, onClick: () -> Unit) {
    val c = L3.c
    val sh = if (ring) r(12.dp) else Pill
    var m = Modifier.fillMaxWidth()
    if (ring) m = m.drawBehind {
        val w = 2.5.dp.toPx(); val o = 2.dp.toPx() + w / 2
        drawRoundRect(c.pri, Offset(-o, -o), androidx.compose.ui.geometry.Size(size.width + 2 * o, size.height + 2 * o), androidx.compose.ui.geometry.CornerRadius(12.dp.toPx() + o), style = androidx.compose.ui.graphics.drawscope.Stroke(w))
    }
    if (clay) m = m.dropShadow(sh, Shadow(radius = 18.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = mix(bg, .75f)))
    m = m.heightIn(min = 56.dp).clip(sh).background(bg)
    m = if (clay) m.background(Brush.verticalGradient(0f to Color.White.copy(alpha = .16f), .55f to Color.White.copy(alpha = 0f)))
        .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .14f)))
    else m.innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1.5).dp), color = Color.Black.copy(alpha = .07f)))
    Box(Modifier.fillMaxWidth().press(scale = .975f, dy = 1.dp, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(m.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Tx(label, style = L3.t.label.copy(fontSize = L3.t.sz(16f), lineHeight = 1.2.em), color = fg, maxLines = 1, softWrap = false)
        }
    }
}
