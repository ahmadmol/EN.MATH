package com.ahmadmol.enmath.l3.sec.assess

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ex.Keep
import com.ahmadmol.enmath.l3.ex.QSt
import com.ahmadmol.enmath.l3.ex.QT
import com.ahmadmol.enmath.l3.math.Keypad
import com.ahmadmol.enmath.l3.ui.BackGuard
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.Gap
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay

/* ═══════════ the test runner (quiz · unit test · test-out · exam) ═══════════
   No feedback until the end, no hints, tools locked. Exam: countdown, 10-minute warning, time-up auto-submit,
   question strip, multi-part questions, one keypad shown on demand. */

/** the answer type that needs the maths keypad (QT.input.keypad) */
internal fun isKp(item: J) = QT[item["type"].str]?.keypad == true

internal class Cfg(
    val mode: String,
    val qs: List<RQ>,
    val title: String = "",
    val secs: Int = 0,
    val total: Int = 0,
    val state: String = "default",
    val start: Int = 0,
    val pre: Set<Int> = emptySet(),
    /** where the open test is kept until it is handed in ([Open]); null = not kept (the demo) */
    val keep: String? = null,
    val onSubmit: (List<List<String>>) -> Unit,
)

/**
 * A test that was left, or closed with the app: one text in `EM.st.prefs`, saved with the profile (specs/progress-persistence.md).
 * Lines: the questions' signature · the question it was on · the seconds left · the flags · then one line per answer.
 */
internal object Open {
    fun key(kind: String, id: Any?) = if (EM.progress == null) null else "run:${EM.st.stage}:$kind:${id ?: ""}"
    /** the test kept under [key] when it still has the same questions: the question it was on (from 1) and the seconds left */
    fun at(key: String?): Pair<Int, Int>? = key?.let { EM.st.prefs[it] }?.lines()?.let { l -> (l.getOrNull(1)?.toIntOrNull() ?: return null) + 1 to (l.getOrNull(2)?.toIntOrNull() ?: 0) }
    fun drop(key: String?) { if (key != null) { EM.st.prefs.remove(key); drawn.remove(key) } }
    /** the questions of the test kept under [key] */
    fun keys(key: String): List<String>? = EM.st.prefs[key]?.lines()?.firstOrNull()?.split('|')?.takeIf { l -> l.isNotEmpty() && l.none { '/' in it } }
    /** the questions drawn for a test that is about to start: its first page and the test show the same ones */
    val drawn = HashMap<String, List<String>>()
}

internal class Run(val cfg: Cfg) {
    val exam = cfg.mode == "exam"
    val n = cfg.qs.size
    var i by mutableIntStateOf(0)
    val flags = mutableStateListOf<Int>()
    val sts: List<List<QSt>> = cfg.qs.map { q -> q.parts.map { p -> QSt(p.item) } }
    val touched: List<List<MutableState<Boolean>>> = cfg.qs.map { q -> q.parts.map { mutableStateOf(false) } }
    var locked by mutableStateOf(false)
    var timerOn = true
    private var left = cfg.secs
    var shown by mutableIntStateOf(cfg.secs)
    var warn by mutableStateOf(exam && cfg.secs <= 600)
    private var warned = false
    /** the part whose keypad is open (the foot hides meanwhile) */
    var kp by mutableStateOf<Pair<Int, Int>?>(null)

    /** the student is back in a test that was left */
    var restored = false
        private set
    /** changes when the app must not reuse old answers: the questions are others */
    private val sign = cfg.qs.joinToString("|") { q -> q.key ?: "${q.n}/${q.parts.size}" }

    init { cfg.keep?.let { EM.st.prefs[it] }?.let(::unpack) }

    /** the open test as text ([Open]); the clock is kept in steps of 15 seconds unless [exact] */
    fun pack(exact: Boolean = false): String = buildList {
        add(sign); add("$i"); add("${if (exact) shown else (shown + 14) / 15 * 15}"); add(flags.joinToString(","))
        sts.forEachIndexed { qi, q -> q.forEachIndexed { j, s -> if (touched[qi][j].value) Keep.of(part(qi, j).item, s)?.let { add("$qi.$j $it") } } }
    }.joinToString("\n")

    private fun unpack(text: String) {
        val l = text.lines()
        if (l.size < 4 || l[0] != sign) { Open.drop(cfg.keep); return }
        restored = true
        i = (l[1].toIntOrNull() ?: 0).coerceIn(0, n - 1)
        if (exam) { left = (l[2].toIntOrNull() ?: left).coerceIn(1, cfg.secs); shown = left; warned = left <= 600; warn = warned }
        flags.addAll(l[3].split(',').mapNotNull { it.toIntOrNull() }.filter { it in 0 until n })
        l.drop(4).forEach { a ->
            val (qi, j) = a.substringBefore(' ').split('.').mapNotNull { it.toIntOrNull() }.takeIf { it.size == 2 } ?: return@forEach
            val s = sts.getOrNull(qi)?.getOrNull(j) ?: return@forEach
            Keep.put(part(qi, j).item, s, a.substringAfter(' ')); touched[qi][j].value = true
        }
    }

    fun keep(exact: Boolean = false) { if (cfg.keep != null && !locked) EM.st.prefs[cfg.keep] = pack(exact) }

    fun part(qi: Int, j: Int) = cfg.qs[qi].parts[j]
    fun hasKp(qi: Int, j: Int) = isKp(part(qi, j).item)
    fun touch(qi: Int, j: Int) { touched[qi][j].value = true }
    private fun done(qi: Int, j: Int) = sts[qi][j].ready && touched[qi][j].value
    fun answered(k: Int) = k in cfg.pre || (sts[k].isNotEmpty() && sts[k].indices.all { done(k, it) })
    fun count() = (0 until n).count { answered(it) }

    fun go(k: Int) {
        if (k >= n) { if (exam) confirmSubmit() else EM.open("quiz-review"); return }
        i = maxOf(0, k); kp = null
        if (!exam && hasKp(i, 0)) kp = i to 0
    }

    fun flag() {
        if (i in flags) flags.remove(i) else {
            flags.add(i)
            EM.toast(tr("علّمته لتعود إليه قبل التسليم", "Flagged to revisit before submitting"), icon = "flag", ms = 1800)
        }
    }

    fun exit() = EM.dialog(
        icon = if (exam) "pause" else "bookmark",
        title = if (exam) tr("توقف مؤقتًا وتخرج؟", "Pause and leave?") else tr("تخرج من الاختبار؟", "Leave the test?"),
        body = if (exam) tr("يتوقف المؤقت وتُحفظ إجاباتك، وتكمل من السؤال نفسه. لك إيقاف مؤقت واحد في كل امتحان.", "The timer stops and your answers are saved; you continue from the same question. One pause per exam.")
        else tr("تُحفظ إجاباتك على الجهاز ويمكنك المتابعة لاحقًا من السؤال نفسه.", "Your answers stay on this device; continue later from the same question."),
        actions = listOf(DlgAction(tr("اخرج", "Leave"), act = { keep(exact = true); EM.back() }), DlgAction(tr("تابع", "Keep going"), "pri")),
    )

    private fun confirmSubmit() {
        val d = count()
        EM.dialog(
            icon = "paper", title = tr("سلّم الامتحان؟", "Submit the exam?"),
            body = tr("أجبت عن $d من $n أسئلة، و${flags.size} معلّمة للمراجعة. بعد التسليم ترى تقريرًا بعلامة تقديرية.", "You answered $d of $n, with ${flags.size} flagged. After submitting you get a report with an estimated mark."),
            actions = listOf(DlgAction(tr("عودة إلى الأسئلة", "Back to questions")), DlgAction(tr("سلّم", "Submit"), "pri", act = { submit() })),
        )
    }

    fun submit() {
        locked = true; timerOn = false; kp = null; Open.drop(cfg.keep)
        sts.forEach { q -> q.forEach { it.frozen = true } }
        // not answered (the review sheet says so too) → none, else H.check; what it cannot read is a wrong answer
        val res = cfg.qs.mapIndexed { qi, q ->
            q.parts.mapIndexed { j, p ->
                val st = sts[qi][j]
                val h = QT[p.item["type"].str]
                if (h == null || st.value == null || (qi !in cfg.pre && !done(qi, j))) "none" else try { h.check(p.item, st).v.let { v -> if (v == "invalid") "bad" else v } } catch (e: Throwable) { "bad" }
            }
        }
        cfg.onSubmit(res)
    }

    /** one second of the exam clock: shows the time left, warns at 10 minutes, submits at zero */
    fun tick() {
        val s = maxOf(0, left)
        shown = s
        warn = s <= 600
        if (warn && !warned && s > 0) {
            warned = true
            if (cfg.state != "expired") EM.toast(tr("بقيت 10 دقائق. راجع الأسئلة المعلّمة.", "10 minutes left. Check your flagged questions."), icon = "timer", ms = 3600)
        }
        if (s <= 0 && !locked) {
            locked = true; timerOn = false
            EM.dialog(
                modal = true, icon = "hourglass", tone = "acc", title = tr("انتهى الوقت", "Time is up"),
                body = tr("سُلّمت إجاباتك تلقائيًا كما هي. التقرير يعطيك علامة تقديرية وأين خسرت العلامات.", "Your answers were submitted as they are. The report gives an estimated mark and where marks were lost."),
                actions = listOf(DlgAction(tr("افتح التقرير", "Open the report"), "pri", act = { locked = false; submit() })),
            )
        }
        left--
    }
}

/**
 * setInterval(body, 1000): live, by delay; in QA renders (static) by the frame clock, so the virtual time of the
 * render drives it exactly as the prototype's virtual-time capture does.
 */
internal suspend fun everySecond(on: () -> Boolean, body: () -> Unit) {
    if (!EM.st.static) { while (on()) { delay(1000); if (on()) body() }; return }
    var t0 = -1L; var n = 0L
    while (on()) {
        val t = withFrameMillis { it }
        if (t0 < 0) t0 = t
        while (on() && (t - t0) / 1000 > n) { n++; body() }
    }
}

internal fun hms(s: Int): String {
    val h = s / 3600; val m = (s % 3600) / 60; val x = s % 60
    return "$h:${m.toString().padStart(2, '0')}:${x.toString().padStart(2, '0')}"
}

@Composable
internal fun Runner(make: () -> Cfg) {
    val run = remember { Run(make()).also { it.go(if (it.restored) it.i else it.cfg.start) } }
    // every answer, flag and move is kept at once, the exam's clock every 15 seconds: closing the app loses nothing
    if (run.cfg.keep != null) LaunchedEffect(run) {
        if (run.restored && !run.exam) EM.toast(tr("عدتَ إلى اختبارك من حيث توقفت", "Back where you left the test"), icon = "restore")
        snapshotFlow { run.pack() }.collect { run.keep() }
    }
    DisposableEffect(run) { RUN = run; onDispose { if (RUN === run) RUN = null } }
    if (run.exam) LaunchedEffect(run) { run.tick(); everySecond({ run.timerOn }) { run.tick() } }
    val c = L3.c
    Column(Modifier.fillMaxSize()) {
        RunTop(run)
        if (run.exam) {
            TimeBar(run)
            Box(Modifier.padding(start = G, end = G, top = 8.dp, bottom = 4.dp)) {
                Grid(run.n, 6, 8.dp) { k -> PalBtn(run.cfg.qs[k].n, run.answered(k), k in run.flags, k == run.i, strip = true) { run.go(k) } }
            }
            when (if (run.restored) "restored" else run.cfg.state) {
                "restored" -> Banner("restore", tr("عدتَ إلى امتحانك. حفظنا إجاباتك والوقت المتبقي كما تركته.", "Welcome back. Your answers and remaining time were kept as you left them."), Modifier.padding(start = G, end = G, top = 8.dp), cls = "hint")
                "warn" -> Banner("timer", tr("بقيت أقل من 10 دقائق. راجع ما علّمته ثم سلّم.", "Under 10 minutes left. Check what you flagged, then submit."), Modifier.padding(start = G, end = G, top = 8.dp), cls = "acc")
            }
        }
        val scr = rememberScrollState()
        LaunchedEffect(run.i) { scr.scrollTo(0) }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scr).padding(bottom = 32.dp)) {
            Ink(c.ink, L3.t.base) { Panes(run) }
        }
        val kp = run.kp
        if (kp == null) RunFoot(run) else KpBox(run, kp)
    }
}

/* ── top bar ── */

@Composable
private fun RunTop(run: Run) {
    val c = L3.c
    Row(
        Modifier.fillMaxWidth().background(c.bg).padding(top = LocalInsets.current.top, start = 8.dp, end = 16.dp).heightIn(min = 28.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IBtn("close", label = tr("خروج", "Exit")) { run.exit() }
        BackGuard { run.exit() }
        if (run.exam) {
            Column(Modifier.weight(1f)) {
                Tx(run.cfg.title, style = L3.t.labelS, maxLines = 1)
                Tx("${tr("السؤال", "Question")} ${nT(run.i + 1)} ${tr("من", "of")} ${nT(run.n)} · ${nT(run.count())} ${tr("مُجاب", "answered")}", style = L3.t.micro, color = c.ink3, maxLines = 1)
            }
            Timer(run)
        } else {
            Column(Modifier.weight(1f).padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Tx("${tr("السؤال", "Question")} ${nT(run.i + 1)} ${tr("من", "of")} ${nT(run.n)}", style = L3.t.labelS.copy(fontWeight = FontWeight.W700), maxLines = 1, softWrap = false)
                GBar((run.i + 1f) / run.n, h = 6.dp, grow = false, from = mix(c.pri, .75f, c.surface))
            }
        }
        val on = run.i in run.flags
        Box(
            Modifier.size(48.dp).press(scale = .92f, label = tr("علّم للمراجعة", "Flag for review")) { run.flag() }.clip(CircleShape).background(if (on) c.accCont else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) { Ic("flag", size = 24.dp, color = if (on) c.onAccCont else c.ink) }
        if (!run.exam) IBtn("grid", label = tr("كل الأسئلة", "All questions")) { EM.open("quiz-review") }
    }
}

/** .as-rt .timer: LTR pill, turns accent and beats twice under 10 minutes */
@Composable
private fun Timer(run: Run) {
    val c = L3.c
    val warn = run.warn
    val beat = remember { Animatable(0f) }
    LaunchedEffect(warn) { if (warn && !Mo.still) { beat.snapTo(0f); beat.animateTo(2f, tween(3200, easing = LinearEasing)) } }
    val fg = if (warn) c.onAccCont else c.ink
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            Modifier.graphicsLayer {
                val ph = beat.value % 1f
                val k = Mo.soft.transform(if (ph < .5f) ph * 2f else (1f - ph) * 2f)
                val s = if (beat.value in 0.001f..1.999f) 1f + .05f * k else 1f
                scaleX = s; scaleY = s
            }.height(40.dp).elev(1, Pill, c).hl(Pill, c).clip(Pill).background(if (warn) c.accCont else c.surface)
                .border(1.dp, if (warn) Color.Transparent else c.line, Pill).padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ic("timer", size = 18.dp, color = fg)
            Tx(hms(run.shown), style = L3.t.num(16f, 600, 1f).copy(letterSpacing = .02.em), color = fg)
        }
    }
}

/** .as-tbar: 3 dp of time left */
@Composable
private fun TimeBar(run: Run) {
    val c = L3.c
    val frac = if (run.cfg.total > 0) (run.shown.toFloat() / run.cfg.total).coerceIn(0f, 1f) else 1f
    val v by animateFloatAsState(frac, tween(if (EM.st.static) 0 else 1000, easing = LinearEasing), label = "tbar")
    Box(Modifier.padding(start = G, end = G, top = 8.dp).fillMaxWidth().height(3.dp).clip(r(2.dp)).background(c.surface3)) {
        Box(Modifier.fillMaxWidth(v).fillMaxHeight().clip(r(2.dp)).background(if (run.warn) c.acc else mix(c.pri, .70f)))
    }
}

/* ── panes: every question stays composed (answers keep their state); only the current one is laid out ── */

@Composable
private fun Panes(run: Run) {
    Layout(content = { run.cfg.qs.forEachIndexed { qi, q -> Pane(run, qi, q) } }) { ms, cs ->
        val p = ms[run.i.coerceIn(0, ms.size - 1)].measure(cs.copy(minHeight = 0))
        layout(p.width, p.height) { p.placeRelative(0, 0) }
    }
}

@Composable
private fun Pane(run: Run, qi: Int, q: RQ) {
    val c = L3.c
    val shown = run.i == qi
    val a = remember { Animatable(1f) }
    LaunchedEffect(shown) { if (shown && !Mo.still) { a.snapTo(0f); a.animateTo(1f, tween(Mo.md, easing = Mo.dec)) } }
    Column(
        Modifier.fillMaxWidth().graphicsLayer { alpha = a.value; translationY = 10.dp.toPx() * (1f - a.value) }
            .padding(start = G, end = G, top = 16.dp, bottom = 24.dp),
    ) {
        if (!run.exam) {
            val it = q.parts[0].item
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                KindPill("edit", EM.T(it["kind"]))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Ic("lock", size = 16.dp, color = c.ink3)
                    Tx(tr("بلا تلميحات", "No hints"), style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = c.ink3, maxLines = 1)
                }
            }
            Tx(EM.T(it["text"]), Modifier.padding(top = 8.dp), style = qText())
            val m = it["math"].str
            if (m.isNotEmpty()) QMath(m) else Gap(16.dp)
            Answer(run, qi, 0)
        } else {
            // an inline-flex alone in a block: its line box is 27.8 (the pill on the 16 px / 1.55 baseline, 3.8 under it)
            Box(Modifier.padding(bottom = 3.8.dp)) { KindPill("paper", "${tr("السؤال", "Question")} ${nT(q.n)} · ${tr(q.topic)} · ${nT(q.marks)} ${tr("علامة", "marks")}") }
            Tx(tr(q.text), Modifier.padding(top = 8.dp), style = qText())
            if (q.math != null) QMath(q.math)
            q.parts.forEachIndexed { j, pt -> ExamPart(run, qi, j, pt) }
        }
    }
}

@Composable
private fun qText() = L3.t.body.copy(fontSize = L3.t.sz(18f), lineHeight = 1.6.em, fontWeight = FontWeight.W500)

/** .kind-pill */
@Composable
private fun KindPill(icon: String, text: String) {
    val c = L3.c
    Row(
        Modifier.clip(Pill).background(c.surface2).padding(start = 7.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 16.dp, color = c.pri)
        Tx(text, style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.3.em), color = c.ink2, maxLines = 1)
    }
}

/** .scr.player .q-math: the raised maths card (radial light from the top) */
@Composable
private fun QMath(tex: String) {
    val c = L3.c
    val sh = r(20.dp)
    Box(
        Modifier.padding(vertical = 16.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).qMathBg(c).border(1.dp, c.line, sh)
            .padding(horizontal = 12.dp, vertical = 20.dp),
    ) { MB(tex, Modifier.padding(vertical = 8.dp)) }
}

/** radial-gradient(120% 140% at 50% 0%, surface, surface-2 55% / surface) */
private fun Modifier.qMathBg(c: L3Colors): Modifier = drawBehind {
    val end = mix(c.surface2, .55f, c.surface)
    drawRect(end)
    val ctr = Offset(size.width / 2f, 0f)
    val rx = size.width * 1.2f; val ry = size.height * 1.4f
    scale(1f, ry / rx, ctr) { drawCircle(Brush.radialGradient(listOf(c.surface, end), ctr, rx), rx, ctr) }
}

/** one exam part: letter, prompt/maths, marks, then its answer area */
@Composable
private fun ExamPart(run: Run, qi: Int, j: Int, pt: RP) {
    val c = L3.c
    val view = remember { BringIntoViewRequester() }
    val open = run.kp == qi to j
    // once the keypad has taken its place
    LaunchedEffect(open) { if (open) { repeat(2) { withFrameMillis {} }; view.bringIntoView() } }
    Column(
        Modifier.fillMaxWidth().bringIntoViewRequester(view).padding(top = 20.dp)
            .drawBehind { drawLine(c.line, Offset(0f, .5.dp.toPx()), Offset(size.width, .5.dp.toPx()), 1.dp.toPx()) }.padding(top = 17.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(30.dp).clip(r(9.dp)).background(c.priSoft), contentAlignment = Alignment.Center) {
                Tx(tr(pt.k), style = L3.t.labelS.copy(fontWeight = FontWeight.W700), color = c.pri)
            }
            Column(Modifier.weight(1f)) {
                val pr = tr(pt.prompt)
                if (pr.isNotEmpty()) Tx(pr, style = L3.t.bodyS)
                val m = pt.item["math"].str
                if (m.isNotEmpty()) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.CenterStart) { M(m, size = L3.t.sz(20f)) }
                }
            }
            Tag(nT(pt.marks))
        }
        Answer(run, qi, j)
    }
}

/** the answer area: the question type draws itself; a press marks it touched and opens the keypad */
@Composable
private fun Answer(run: Run, qi: Int, j: Int) {
    val p = run.part(qi, j)
    Box(
        Modifier.fillMaxWidth().pointerInput(qi, j) {
            awaitPointerEventScope {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    if (e.type == PointerEventType.Press) { run.touch(qi, j); if (run.hasKp(qi, j)) run.kp = qi to j }
                }
            }
        },
    ) { QT[p.item["type"].str]?.Render(p.item, run.sts[qi][j]) }
}

/* ── foot & keypad ── */

@Composable
private fun RunFoot(run: Run) {
    val c = L3.c
    Foot {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val dis = run.i == 0
            Box(
                Modifier.size(56.dp, 52.dp).press(enabled = !dis, scale = .975f, dy = 1.dp, label = tr("السابق", "Previous")) { run.go(run.i - 1) }
                    .clip(Pill).background(if (dis) c.surface3 else Color.Transparent).then(if (dis) Modifier else Modifier.border(1.5.dp, c.line2, Pill)),
                contentAlignment = Alignment.Center,
            ) { Ic("chevB", size = 20.dp, color = if (dis) c.ink3 else c.ink) }
            val last = run.i == run.n - 1
            Btn(
                if (last) (if (run.exam) tr("سلّم الامتحان", "Submit exam") else tr("راجع وسلّم", "Review & submit")) else tr("التالي", "Next"),
                Modifier.weight(1f), size = "lg", block = true,
            ) { run.go(run.i + 1) }
        }
    }
}

@Composable
private fun KpBox(run: Run, kp: Pair<Int, Int>) {
    val c = L3.c
    val (qi, j) = kp
    val p = run.part(qi, j)
    Column(
        Modifier.fillMaxWidth().pointerInput(qi, j) {
            awaitPointerEventScope { while (true) { val e = awaitPointerEvent(PointerEventPass.Initial); if (e.type == PointerEventType.Press) run.touch(qi, j) } }
        },
    ) {
        if (run.exam) Row(
            Modifier.fillMaxWidth().background(c.surface2).drawBehind { drawLine(c.line, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                .padding(start = G, end = 8.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Tx("${tr("السؤال", "Question")} ${run.cfg.qs[qi].n} · ${tr(p.k)}", Modifier.weight(1f), style = L3.t.micro, color = c.ink3)
            Btn(tr("تم", "Done"), kind = "txt", size = "sm") { run.kp = null }
        }
        Keypad(
            run.sts[qi][j].field, tabs = QT.tabs(p.item), action = if (run.exam) tr("تم", "Done") else tr("التالي", "Next"), borderTop = false,
            onEnter = { if (run.exam) run.kp = null else run.go(run.i + 1) },
        )
    }
}

/* ── quiz loading (own skeleton: the runner's top bar stays) ── */

@Composable
internal fun RunnerLoading() {
    val c = L3.c
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(top = LocalInsets.current.top, start = 8.dp, end = 16.dp).heightIn(min = 28.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IBtn("close", label = tr("إغلاق", "Close")) { EM.back() }
            Column(Modifier.weight(1f).padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth(.4f).height(12.dp).clip(r(12.dp)).background(c.surface2))
                GBar(0f, h = 6.dp, grow = false)
            }
            Spacer(Modifier.size(0.dp))
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) { com.ahmadmol.enmath.l3.ui.Skel("player") }
    }
}
