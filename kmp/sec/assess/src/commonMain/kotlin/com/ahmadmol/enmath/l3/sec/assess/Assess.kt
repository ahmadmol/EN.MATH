package com.ahmadmol.enmath.l3.sec.assess

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.zIndex
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.IcPart
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.Try
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.SignTable
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Check
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.IcReg
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.Progress
import com.ahmadmol.enmath.l3.ui.Stars
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/*
 * EN.MATH L3 · assessment (SCR-ASM-*): quiz, unit test, test-out, BAC mock exams, mark-scheme report, self-marking.
 * Rules: no feedback until the end, no hints during tests, tools locked, mock-exam score is an ESTIMATE (D-011),
 * unit test ≥ 80 % → MASTERED, test-out ≥ 90 % once per 24 h. No hearts, no leaderboards.
 */

private fun truthy(v: Any?) = v != null && v != false && v != 0 && v != "" && v != "0" && v != 0.0
private fun sidOf(p: P) = p["sid"]?.toString()?.takeIf { it.isNotEmpty() }

/** registers the screens of js/screens/assess.js */
fun registerAssess() {
    IcReg.add(
        "grid",
        listOf(
            IcPart("M6 4L9 4A2 2 0 0 1 11 6L11 9A2 2 0 0 1 9 11L6 11A2 2 0 0 1 4 9L4 6A2 2 0 0 1 6 4Z"),
            IcPart("M15 4L18 4A2 2 0 0 1 20 6L20 9A2 2 0 0 1 18 11L15 11A2 2 0 0 1 13 9L13 6A2 2 0 0 1 15 4Z"),
            IcPart("M6 13L9 13A2 2 0 0 1 11 15L11 18A2 2 0 0 1 9 20L6 20A2 2 0 0 1 4 18L4 15A2 2 0 0 1 6 13Z"),
            IcPart("M15 13L18 13A2 2 0 0 1 20 15L20 18A2 2 0 0 1 18 20L15 20A2 2 0 0 1 13 18L13 15A2 2 0 0 1 15 13Z"),
        ),
    )
    IcReg.add("paper", listOf(IcPart("M7 3.5h7l4 4V20a.5.5 0 0 1-.5.5h-10A.5.5 0 0 1 6 20V4a.5.5 0 0 1 .5-.5zM14 3.5V8h4M9 12h6M9 15.5h6")))

    /* ═══════════ QUIZ ═══════════ */
    EM.reg(ScreenDef("quiz-start", "assess", "بداية الاختبار القصير", "Quiz start", modal = true) { p, _ -> QuizStart(p) })
    EM.reg(
        ScreenDef("quiz", "assess", "الاختبار القصير", "Quiz", modal = true, cls = "player", states = listOf("default", "loading"), ownLoading = true) { p, c ->
            if (c.state == "loading") RunnerLoading() else Runner { runKind("quiz", p) }
        },
    )
    EM.reg(ScreenDef("quiz-review", "assess", "مراجعة قبل التسليم", "Review before submitting", overlay = true, base = "quiz") { _, _ -> QuizReview() })
    EM.reg(ScreenDef("quiz-result", "assess", "نتيجة الاختبار", "Quiz result", modal = true) { p, _ -> QuizResult(p) })

    /* ═══════════ UNIT TEST ═══════════ */
    EM.reg(
        ScreenDef("unit-test", "assess", "اختبار الوحدة", "Unit test", modal = true, cls = "") { p, _ ->
            if (truthy(p["go"])) Runner { runKind("unit", p) } else UnitIntro(p)
        },
    )
    EM.reg(ScreenDef("unit-result", "assess", "نتيجة اختبار الوحدة", "Unit test result", modal = true, states = listOf("default", "partial")) { p, c -> UnitResult(p, c) })

    /* ═══════════ TEST-OUT ═══════════ */
    EM.reg(
        ScreenDef("testout", "assess", "التجاوز بالاختبار", "Test out", modal = true, states = listOf("default", "locked")) { p, c ->
            when {
                truthy(p["go"]) -> Runner { runKind("testout", p) }
                c.state == "locked" -> TestoutLocked(p)
                else -> TestoutIntro(p)
            }
        },
    )

    /* ═══════════ BAC MOCK EXAMS ═══════════ */
    val bac = listOf("bac")
    EM.reg(ScreenDef("exams", "assess", "الامتحانات التجريبية", "Mock exams", stages = bac, alt = "quiz-start", states = listOf("default", "loading"), ownLoading = true) { _, c -> Exams(c) })
    EM.reg(ScreenDef("exam-intro", "assess", "قبل الامتحان", "Before the exam", stages = bac, alt = "quiz-start", modal = true) { p, _ -> ExamIntro(p) })
    EM.reg(
        ScreenDef("exam", "assess", "الامتحان", "Exam", stages = bac, alt = "quiz", modal = true, cls = "player", states = listOf("default", "warn", "expired", "restored")) { p, c ->
            ExamRun(p, c)
        },
    )
    EM.reg(ScreenDef("exam-report", "assess", "تقرير الامتحان", "Exam report", stages = bac, alt = "quiz-result", modal = true) { _, _ -> ExamReport() })
    EM.reg(ScreenDef("exam-part", "assess", "جزء من امتحان", "One exam part", stages = bac, alt = "quiz-start") { _, _ -> ExamParts() })
    EM.reg(ScreenDef("marking-sim", "assess", "محاكاة التصحيح", "Marking simulation", stages = bac, alt = "quiz-result") { p, _ -> MarkingSim(p) })
    EM.reg(ScreenDef("exam-history", "assess", "سجل الامتحانات", "Exam history", stages = bac, alt = "quiz-result", states = listOf("default", "empty")) { _, c -> ExamHistory(c) })
}

/* ═══════════ runs ═══════════ */

private fun quizQs(keys: List<String>) = keys.mapIndexed { i, k -> RQ(i + 1, key = k, parts = listOf(RP(item = itemOf(k)))) }

private fun runKind(kind: String, p: P): Cfg {
    val sid = sidOf(p)
    val keys = setFor(kind, sid)
    return Cfg("quiz", quizQs(keys), keep = Open.key(kind, sid)) { results ->
        val ok = results.count { it.firstOrNull() == "ok" }
        LAST = QuizLast(kind, keys, results.map { it.firstOrNull() ?: "none" }, sid)
        val tries = keys.mapIndexed { i, k -> val v = results[i].firstOrNull() ?: "none"; Try(k, if (v == "form") "bad" else v, first = v == "ok", lesson = com.ahmadmol.enmath.l3.ex.Bank.lessonOf(k)) }
        val pass = Progress.share(ok, keys.size) >= passOf(kind)
        // a test that is not passed keeps its answers and leaves the next station closed; the reward waits for the pass
        val s = when {
            kind == "quiz" -> EM.finish("quiz", tries, ok * 3, if (pass) 10 else 0, sid)
            !pass -> EM.finish(if (kind == "unit") "unit" else "left", tries, sid = sid)
            else -> EM.finish(if (kind == "testout") "testout" else "unit", tries, 50, 15, sid)
        }
        if (kind == "quiz") EM.go("quiz-result", p("sid" to sid), replace = true, anim = "up")
        else EM.go("unit-result", p("kind" to kind, "score" to ok, "total" to keys.size, "sid" to sid, "gems" to (s?.gems ?: 15)), replace = true, anim = "up")
    }
}

/** the % that passes: the path's rule for a student, the site's own (unit test 80 %) in the demo */
private fun passOf(kind: String): Int = when (kind) { "testout" -> 90; "quiz" -> Progress.passMark("QUIZ")!!; else -> if (EM.progress == null) 80 else Progress.passMark("UNIT_TEST")!! }

@Composable
private fun ExamRun(p: P, c: Ctx) {
    val part = partOf(p.int("part"))
    Runner {
        val qs = if (part != null) EXAM.filter { it.n in part.qs } else EXAM
        val secs = when (c.state) {
            // a student gets the whole time; the demo clock is already running
            "default" -> if (EM.progress != null) part?.let { it.min * 60 } ?: 10800 else if (part != null) part.min * 60 - 754 else 2 * 3600 + 14 * 60 + 37
            "warn" -> 599; "expired" -> 2; "restored" -> 3600 + 47 * 60 + 20
            else -> 10800
        }
        Cfg(
            "exam", qs, title = if (part != null) tr(part.name) else nextExam(), secs = secs, total = part?.let { it.min * 60 } ?: 10800,
            state = c.state, start = if (c.state == "restored") 2 else 0, pre = if (c.state == "restored" || c.state == "warn") kotlin.collections.setOf(0, 1) else emptySet(),
            keep = Open.key("exam", part?.k),
        ) { results ->
            var got = 0; var total = 0
            val per = qs.mapIndexed { i, q -> var g = 0; q.parts.forEachIndexed { j, pt -> total += pt.marks; if (results[i][j] == "ok") g += pt.marks }; got += g; g }
            LASTEXAM = ExamLast(qs, results, per, got, total, part?.k)
            val tries = qs.flatMapIndexed { i, q -> q.parts.indices.map { j -> Try("exam:${q.n}:$j", results[i][j].let { if (it == "ok" || it == "none") it else "bad" }) } }
            EM.finish("exam", tries, item = part?.k?.toString() ?: "full", score = got)
            EM.go("exam-report", emptyMap(), replace = true, anim = "up")
        }
    }
}

/* ═══════════ intro pieces ═══════════ */

/** starts a test; one that was left goes on from its question, or starts again after a confirmation */
@Composable
private fun StartBtn(key: String?, label: String, icon: String, start: () -> Unit) {
    val at = Open.at(key)
    if (at == null) { Btn(label, block = true, size = "lg", icon = icon) { start() }; return }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Btn(tr("أكمل من السؤال ${nT(at.first)}", "Continue from question ${nT(at.first)}"), block = true, size = "lg", icon = "play") { start() }
        Btn(tr("ابدأ من جديد", "Start again"), kind = "txt", block = true) {
            EM.dialog(
                icon = "refresh", title = tr("تبدأ من جديد؟", "Start again?"), body = tr("تُحذف الإجابات التي حفظناها من هذه المحاولة.", "The answers kept from this attempt are deleted."),
                actions = listOf(DlgAction(tr("ابدأ من جديد", "Start again"), act = { Open.drop(key); start() }), DlgAction(tr("أكملها", "Continue it"), "pri", act = { start() })),
            )
        }
    }
}

private val INTRO_ART = mapOf("QUIZ" to "quiz", "UNIT_TEST" to "target", "CHALLENGE" to "rocket")

/** G9 gets its character beside the art; BAC keeps the art alone (calm) */
@Composable
private fun IntroArt(kind: String) {
    Hart {
        if (!(EM.isBac || EM.st.presence["g9"] != "full")) Box(Modifier.marginEnd((-18).dp)) { Cmp("focus", 84.dp) }
        HartArt(INTRO_ART.getValue(kind), 128.dp)
    }
}

@Composable
private fun IntroHero(kind: String, title: String, metas: List<Pair<String, String>>, sub: String? = null) {
    HeroCol {
        IntroArt(kind)
        Ov(when (kind) { "QUIZ" -> tr("اختبار قصير", "Quiz"); "UNIT_TEST" -> tr("اختبار الوحدة", "Unit test"); else -> tr("تجاوز بالاختبار", "Test out") })
        H1(title)
        if (sub != null) Tx(sub, MaxW(32), style = L3.t.bodyS, color = L3.c.ink2, align = TextAlign.Center)
        MetaRow(metas)
    }
}

/* ═══════════ QUIZ ═══════════ */

@Composable
private fun QuizStart(p: P) {
    val keys = setFor("quiz", sidOf(p))
    Page(close = true, foot = { StartBtn(Open.key("quiz", sidOf(p)), tr("ابدأ الاختبار", "Start the quiz"), "play") { EM.go("quiz", p("sid" to sidOf(p))) } }) {
        IntroHero(
            "QUIZ", titleOf(sidOf(p), EM.by(A("اختبار: الكسور", "Quiz: fractions"), A("اختبار: النهايات", "Quiz: limits"))),
            listOf("edit" to "${keys.size} ${tr("أسئلة", "questions")}", "clock" to tr("نحو ${keys.size + 2} دقائق", "about ${keys.size + 2} min")) +
                (if (EM.progress != null) listOf("target" to tr("النجاح ${passOf("quiz")}%", "Pass ${passOf("quiz")}%")) else emptyList()),
        )
        Sec(tr("قبل أن تبدأ", "Before you start"))
        Rules(
            listOf(
                RuleI("bulb", tr("بلا تلميحات أثناء الاختبار", "No hints during the quiz"), tr("هو قياس لما تعرفه الآن، والتعلّم يأتي بعده.", "It measures what you know now; learning comes after."), "hint"),
                RuleI("lock", tr("الأدوات مقفلة حتى التسليم", "Tools locked until you submit"), tr("الحاسبة والمحلل يعودان بعد النهاية.", "Calculator and solver return at the end."), "mute"),
                RuleI("flag", tr("علّم ما تريد العودة إليه", "Flag what you want to revisit"), tr("ترى كل الأسئلة قبل أن تسلّم.", "You see every question before submitting."), "acc"),
                RuleI("notebook", tr("أخطاؤك تذهب إلى دفترك", "Mistakes go to your notebook"), tr("وتعود بصيغ جديدة في جولة الإصلاح.", "They return as new variants in the fix round."), "ok"),
            ),
        )
        Covers(keys)
    }
}

/** the review sheet over the quiz: palette, legend, submit */
@Composable
private fun QuizReview() {
    val c = L3.c
    Tx(tr("مراجعة قبل التسليم", "Review before submitting"), style = L3.t.h2)
    val R = RUN ?: return
    val n = R.n
    val un = n - R.count()
    Tx(
        if (un > 0) tr("$un بلا إجابة و${R.flags.size} معلّمة. اضغط رقمًا لتعود إليه.", "$un unanswered and ${R.flags.size} flagged. Tap a number to go back.")
        else tr("أجبت عن كل الأسئلة. يمكنك مراجعة المعلّمة قبل التسليم.", "Every question is answered. Check the flagged ones before submitting."),
        Modifier.padding(top = 8.dp), style = L3.t.bodyS, color = c.ink2,
    )
    Grid(n, 6, 8.dp, Modifier.padding(top = 16.dp)) { k -> PalBtn(k + 1, R.answered(k), k in R.flags, k == R.i, strip = false) { EM.closeTop(); R.go(k) } }
    FlowRow(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        @Composable
        fun item(label: String, mark: @Composable () -> Unit) = Row(verticalAlignment = Alignment.CenterVertically) {
            mark(); Box(Modifier.width(6.dp)); Tx(label, style = L3.t.micro, color = c.ink2)
        }
        item(tr("مُجاب", "Answered")) { Box(Modifier.size(14.dp).clip(r(4.dp)).background(c.priCont)) }
        item(tr("بلا إجابة", "Unanswered")) { Box(Modifier.size(14.dp).clip(r(4.dp)).border(1.5.dp, c.line2, r(4.dp))) }
        item(tr("معلّم", "Flagged")) { Box(Modifier.size(10.dp).clip(CircleShape).background(c.acc)) }
    }
    if (un > 0) Banner("info", Modifier.padding(top = 16.dp)) {
        Tx(tr("السؤال بلا إجابة يُحسب خطأً، ويعود إليك في جولة الإصلاح.", "An unanswered question counts as wrong and returns in the fix round."), style = L3.t.labelS)
    }
    Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Btn(tr("سلّم الإجابات", "Submit answers"), block = true, size = "lg") { EM.closeTop(); R.submit() }
        Btn(tr("عودة إلى الأسئلة", "Back to questions"), kind = "txt", block = true) { EM.closeTop() }
    }
}

private fun resultData(): QuizLast {
    LAST?.let { if (it.kind == "quiz") return it }
    val keys = setFor("quiz")
    return QuizLast("quiz", keys, keys.indices.map { i -> if (i == 2 || i == 5) "bad" else if (i == 4 && keys.size > 7) "none" else "ok" }, null)
}

/** .as-rvis: the result visual (character overlapping a ring or a medal) on a soft glow */
@Composable
private fun Rvis(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.radGlow(0f, -.06f, -.08f, mix(L3.c.pri, .18f)).padding(top = 8.dp),
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center, content = content,
    )
}

/** .as-score: the big figure inside a hero ring */
@Composable
private fun Score(big: String, small: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Tx(big, Modifier.lineBox(28f), style = L3.t.h1.copy(fontSize = L3.t.sz(28f), lineHeight = 1.em, fontFeatureSettings = "tnum"))
        Tx(small, Modifier.padding(top = 4.dp).lineBox(13.2f), style = L3.t.micro.copy(lineHeight = 1.1.em), color = L3.c.ink2)
    }
}

/** a result screen: no top bar, the body starts under the status bar, a pinned foot */
@Composable
private fun ResultPage(foot: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit, body: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScrBody(Modifier.weight(1f), pad = PaddingValues(top = LocalInsets.current.top + 12.dp), content = body)
        Foot(content = foot)
    }
}

@Composable
private fun QuizResult(p: P) {
    val c = L3.c
    val d = remember { resultData() }
    val n = d.keys.size
    val ok = d.results.count { it == "ok" }
    val wrong = n - ok
    val r = ok.toFloat() / n
    val live = EM.progress != null
    val pass = !live || Progress.share(ok, n) >= passOf("quiz")
    val head = if (!pass) tr("ليس بعد، ونصلح الباقي معًا", "Not yet; we'll fix the rest together") else if (r >= .8f) tr("عمل متقن", "Solid work") else if (r >= .5f) tr("نتيجة جيدة، وبقي القليل", "Good, with a little left") else tr("بداية، ونصلح الباقي معًا", "A start; we'll fix the rest together")
    val mood = if (r >= .8f) EM.by("celebrate", "success") else if (r >= .5f) "success" else "retry"
    LaunchedEffect(Unit) { if (r >= .8f) { delay(250); EM.confetti() } }
    ResultPage(foot = {
        if (wrong > 0) Btn(tr("ابدأ جولة الإصلاح", "Start the fix round"), block = true, size = "lg", icon = "wrench") { EM.go("fix-round") }
        else Btn(tr("تابع المسار", "Continue the path"), block = true, size = "lg") { EM.reset("home", emptyMap(), "down") }
        if (!pass) Btn(tr("أعد الاختبار", "Retake the quiz"), kind = "ton", block = true, icon = "refresh") { EM.go("quiz-start", p("sid" to (sidOf(p) ?: d.sid)), replace = true) }
        Btn(if (wrong > 0) tr("لاحقًا", "Later") else tr("راجع دفتر الأخطاء", "Open the notebook"), kind = "txt", block = true) {
            if (wrong > 0) EM.reset("home", emptyMap(), "down") else EM.go("mistakes")
        }
    }) {
        HeroCol {
            Rvis {
                Box(Modifier.zIndex(1f).marginEnd((-14).dp)) { Cmp(mood, EM.by(100, 88).dp) }
                Box {
                    val v = countUp(ok)
                    HeroRing(r, 136.dp, 10.dp, if (r >= .8f) "ok" else "") { Score("`$v`/$n", tr("صحيحة", "correct")) }
                    if (r >= .8f) Box(Modifier.align(Alignment.TopEnd).offset(x = 18.dp, y = (-8).dp)) {
                        ShadowIll(EM.by("trophy", "medal"), 60.dp, dy = 8.dp, blur = 10.dp, alpha = .18f, modifier = Modifier.pop(550, 600))
                    }
                }
            }
            H1(head, Modifier.rise(120))
            Tx(titleOf(sidOf(p) ?: d.sid, EM.by(A("اختبار: الكسور", "Quiz: fractions"), A("اختبار: النهايات", "Quiz: limits"))), Modifier.rise(200), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
            if (live) {
                Stars(if (pass) Progress.starsOf(Progress.share(ok, n)) else 0, 36.dp, gap = 6.dp, pop = true)
                Tx(
                    if (pass) tr("نجحت، وفُتحت المحطة التالية.", "Passed: the next station is open.")
                    else tr("تحتاج ${pctT(passOf("quiz"))} لتفتح المحطة التالية. أصلح أخطاءك ثم أعد الاختبار، بلا حد للمحاولات.", "You need ${pctT(passOf("quiz"))} to open the next station. Fix your mistakes, then retake it, as often as you like."),
                    MaxW(32), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
                )
            }
            FlowRow(Modifier.widthIn(max = 280.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                d.results.forEachIndexed { i, v ->
                    val col = when (v) { "ok" -> c.ok; "bad", "form" -> c.bad.copy(alpha = c.bad.alpha * .75f); "none" -> c.line2; else -> c.surface3 }
                    Box(Modifier.pop(i * 55 + 300, 350).size(22.dp, 8.dp).clip(r(4.dp)).background(col))
                }
            }
            StatTiles(
                listOf(
                    StatI(nT(countUp(ok)), tr("صحيحة", "correct"), "check", "cok"),
                    StatI(nT(countUp(wrong)), tr("للإصلاح", "to fix"), "wrench", "cacc"),
                    StatI("+${nT(countUp(ok * 3))}", "XP", "star", "cgold"),
                ),
            )
        }
        Sec(tr("سؤالًا سؤالًا", "Question by question"))
        LiList {
            d.keys.forEachIndexed { i, k ->
                val v = d.results[i]
                val it = itemOf(k)
                val extra = when (v) { "none" -> " · " + tr("بلا إجابة", "unanswered"); "form" -> " · " + tr("قيمة صحيحة بصيغة أخرى", "right value, another form"); else -> "" }
                Li(
                    tr(skillOf(k)), sub = "${tr("السؤال", "Question")} ${nT(i + 1)} · ${EM.T(it["kind"])}$extra",
                    icon = when (v) { "ok" -> "check"; "none" -> "minus"; else -> "close" }, tile = when (v) { "ok" -> "ok"; "none" -> "mute"; else -> "bad" }, sm = true, chev = false,
                )
            }
        }
        if (wrong > 0) Banner(
            "notebook",
            tr("أُضيف $wrong ${if (wrong > 2) "أخطاء" else "خطأ"} إلى دفترك. تعود بصيغ جديدة في جولة الإصلاح، والخطأ يُعدّ مُصلحًا عندما تحل صيغته الجديدة.", "$wrong added to your notebook. They return as new variants in the fix round; a mistake is fixed when you solve its new variant."),
            Modifier.padding(start = G, end = G, top = 16.dp), cls = "hint",
        )
    }
}

/* ═══════════ UNIT TEST ═══════════ */

@Composable
private fun UnitIntro(p: P) {
    val keys = setFor("unit", sidOf(p))
    Page(close = true, foot = { StartBtn(Open.key("unit", sidOf(p)), tr("ابدأ اختبار الوحدة", "Start the unit test"), "play") { EM.go("unit-test", p("go" to 1, "sid" to sidOf(p))) } }) {
        IntroHero(
            "UNIT_TEST", EM.by(tr("اختبار الوحدة الأولى: الأعداد والكسور", "Unit 1 test: numbers & fractions"), tr("اختبار الوحدة: النهايات والاستمرار", "Unit test: limits & continuity")),
            listOf("edit" to "${keys.size} ${tr("سؤالًا", "questions")}", "clock" to tr("نحو 20 دقيقة", "about 20 min"), "target" to tr("النجاح ${passOf("unit")}%", "Pass ${passOf("unit")}%")),
            tr("إذا حصلت على 80% أو أكثر تصبح كل مهارات الوحدة «متقنة».", "Score 80% or more and every skill in the unit becomes Mastered."),
        )
        Sec(tr("القواعد", "The rules"))
        Rules(
            listOf(
                RuleI("bulb", tr("بلا تلميحات، والأدوات مقفلة", "No hints, tools locked"), null, "hint"),
                RuleI("flag", tr("علّم وراجع قبل التسليم", "Flag and review before submitting"), null, "acc"),
                RuleI("refresh", tr("إن لم تصل إلى ${passOf("unit")}%", "If you score under ${passOf("unit")}%"), tr("نريك ما تراجعه، وتعيد الاختبار بعد مراجعته. لا شيء يضيع من تقدّمك.", "We show what to review, and you retake it after. Nothing of your progress is lost."), "ok"),
            ),
        )
        Covers(keys)
    }
}

@Composable
private fun UnitResult(p: P, ctx: Ctx) {
    val c = L3.c
    val kind = p["kind"]?.toString()?.takeIf { it.isNotEmpty() } ?: "unit"
    val need = passOf(kind) / 100f
    val total = p.int("total").takeIf { it > 0 } ?: setFor(kind).size
    val score = if (p["score"] != null) p.int("score") else if (ctx.state == "partial") floor(total * .66).toInt() else ceil(total * .92).toInt()
    val r = score.toFloat() / total
    val pass = r >= need
    // passed, but under the 80 % that masters the unit
    val near = pass && kind == "unit" && r < .8f
    LaunchedEffect(Unit) {
        val t0 = p.int("total").takeIf { it > 0 } ?: 12
        val sc = if (p["score"] != null) p.int("score") else if (ctx.state == "partial") 0 else t0
        if (sc.toFloat() / t0 >= need) { delay(250); EM.confetti() }
    }
    if (pass) {
        ResultPage(foot = { Btn(tr("تابع المسار", "Continue the path"), block = true, size = "lg") { EM.reset("home", emptyMap(), "down") } }) {
            HeroCol {
                Rvis {
                    Box(Modifier.zIndex(1f).marginEnd((-14).dp)) { Cmp(EM.by("celebrate", "success"), EM.by(100, 88).dp) }
                    ShadowIll(if (kind == "testout") "rocket" else "medal", 132.dp, dy = 16.dp, blur = 18.dp, alpha = .16f, modifier = Modifier.pop(100, 700))
                }
                Ov(if (kind == "testout") tr("تجاوزت بالاختبار", "Tested out") else tr("اختبار الوحدة", "Unit test"))
                H1(if (kind == "testout") tr("هذه المحطات صارت متقنة", "These stations are now mastered") else if (near) tr("نجحت في اختبار الوحدة", "Unit test passed") else tr("أتقنت الوحدة", "Unit mastered"), Modifier.rise(120))
                if (EM.progress != null && kind == "unit") Stars(Progress.starsOf(Progress.share(score, total)), 36.dp, gap = 6.dp, pop = true)
                Tx(
                    if (kind == "testout") tr("تخطيت ما تعرفه، ووقتك الآن لما هو جديد.", "You skipped what you already know; your time goes to what is new.")
                    else if (near) tr("فُتحت المحطة التالية. من 80% تصبح الوحدة متقنة، ويمكنك إعادة الاختبار متى شئت.", "The next station is open. From 80% the unit is mastered; retake the test whenever you like.")
                    else tr("كل مهارات الوحدة انتقلت إلى «متقنة»، وتعود في المراجعة الذكية بفواصل أطول.", "Every skill moved to Mastered and returns in smart review at longer intervals."),
                    MaxW(30).rise(200), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
                )
                StatTiles(
                    listOf(
                        StatI("${nT(countUp(score))}/$total", tr("صحيحة", "correct"), "check", "cok"),
                        StatI(pctT(countUp((r * 100).roundToInt())), tr("النتيجة", "score"), "target", "cp"),
                        StatI("+${nT(countUp(50))}", "XP", "star", "cgold"),
                    ),
                )
            }
            Column(Modifier.padding(horizontal = G), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ill("gems", 48.dp)
                        Column(Modifier.weight(1f)) {
                            Tx("${sgnT(p.int("gems", 15))} ${tr("جواهر", "gems")}", style = L3.t.label.copy(lineHeight = (24.8f / 15f).em))
                            Tx(tr("للتجميل فقط، ضمن الحد اليومي 40", "Cosmetic only, within the daily cap of 40"), style = L3.t.micro, color = c.ink2)
                        }
                    }
                }
                if (EM.isBac) Card {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ill("chart", 48.dp)
                        Column(Modifier.weight(1f)) {
                            Tx("${tr("الجاهزية", "Readiness")} ${pctT(38)} ← ${pctT(43)}", style = L3.t.label.copy(lineHeight = (24.8f / 15f).em))
                            Tx(tr("تقديرية، بحسب وزن الوحدة في الامتحان", "Estimated, by the unit’s exam weight"), style = L3.t.micro, color = c.ink2)
                        }
                    }
                    GBar(.43f, Modifier.padding(top = 12.dp))
                }
            }
        }
        return
    }
    // the student's own wrong answers name the skills to review; the demo has the site's
    val missed = LAST?.takeIf { EM.progress != null && it.kind == kind }?.let { l -> l.keys.filterIndexed { i, _ -> l.results.getOrNull(i) != "ok" } }?.map { skillOf(it) }?.distinct()?.take(3)?.takeIf { it.isNotEmpty() }
    val weak = missed ?: (if (EM.isBac) listOf("table", "finderr", "strategy") else listOf("finderr", "numline", "table")).map { skillOf(it) }
    ResultPage(foot = {
        Btn(tr("راجع هذه المهارات", "Review these skills"), block = true, size = "lg", icon = "refresh") { EM.go("smart-review") }
        Btn(tr("عودة إلى المسار", "Back to the path"), kind = "txt", block = true) { EM.reset("home", emptyMap(), "down") }
    }) {
        HeroCol {
            Rvis { Cmp("retry", 100.dp, force = true) }
            Ov(if (kind == "testout") tr("تجاوز بالاختبار", "Test out") else tr("اختبار الوحدة", "Unit test"))
            H1(tr("ليس بعد، وأنت قريب", "Not yet, and you are close"), Modifier.rise(120))
            val needP = (need * 100).roundToInt()
            Tx(
                tr("حصلت على $score من $total. المطلوب $needP%. تقدّمك في المحطات محفوظ كما هو.", "You scored $score of $total. $needP% is needed. Your station progress stays as it is."),
                MaxW(31).rise(200), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
            )
            BoxWithConstraints(Modifier.widthIn(max = 300.dp).fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    GBar(r, cls = "acc", h = 10.dp)
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Tx(pctT((r * 100).roundToInt()), style = L3.t.micro, color = c.ink3)
                        Tx("${tr("النجاح", "pass")} ${pctT(needP)}", style = L3.t.micro, color = c.ink3)
                    }
                }
                Box(Modifier.offset(x = maxWidth * need, y = (-4).dp).size(2.dp, 18.dp).clip(r(1.dp)).background(c.ink2))
            }
        }
        Sec(tr("ما تراجعه أولًا", "Review these first"))
        LiList {
            weak.forEachIndexed { i, s ->
                val k = 2 - minOf(i, 1)
                Li(tr(s), sub = tr("$k أسئلة خاطئة · نحو 6 دقائق", "$k wrong · about 6 min"), lead = { Mg(if (i > 0) 2 else 1, 30.dp) }) { EM.go("smart-review") }
            }
        }
        Banner(
            "clock",
            if (kind == "testout") tr("يمكنك محاولة التجاوز مرة كل 24 ساعة. حتى ذلك الحين، المحطات مفتوحة لك كالعادة.", "You can test out once every 24 hours. Meanwhile the stations are open as usual.")
            else tr("أعد الاختبار بعد مراجعة هذه المهارات. الأسئلة ستكون صيغًا جديدة.", "Retake the test after reviewing these skills; the questions will be new variants."),
            Modifier.padding(start = G, end = G, top = 16.dp),
        )
    }
}

/* ═══════════ TEST-OUT ═══════════ */

private fun whatOf(p: P): String = findStation(sidOf(p))?.let { EM.T(it) }
    ?: EM.by(tr("محطات «الكسور المختزلة»", "the “Reduced fractions” stations"), tr("محطات «العمليات على النهايات»", "the “Operations on limits” stations"))

@Composable
private fun TestoutIntro(p: P) {
    val keys = setFor("testout", sidOf(p))
    val what = whatOf(p)
    Page(close = true, foot = { StartBtn(Open.key("testout", sidOf(p)), tr("ابدأ التجاوز", "Start the test-out"), "bolt") { EM.go("testout", p("go" to 1, "sid" to sidOf(p))) } }) {
        IntroHero(
            "CHALLENGE", tr("تعرف هذا مسبقًا؟", "Already know this?"),
            listOf("edit" to "${keys.size} ${tr("أسئلة صعبة", "hard questions")}", "target" to tr("النجاح 90%", "Pass 90%"), "clock" to tr("مرة كل 24 ساعة", "once per 24 h")),
            tr("أثبت أنك تتقن $what وتجاوزها دفعة واحدة.", "Show you master $what and skip them in one go."),
        )
        Sec(tr("كيف يعمل", "How it works"))
        Rules(
            listOf(
                RuleI("target", tr("90% أو أكثر", "90% or more"), tr("تصبح المحطات متقنة وتُفتح التي بعدها.", "The stations become mastered and the next ones open."), "ok"),
                RuleI("refresh", tr("أقل من ذلك", "Below that"), tr("لا يتغير شيء من تقدّمك، وتتابع المحطات كالعادة.", "Nothing changes in your progress; continue the stations as usual."), "mute"),
                RuleI("hourglass", tr("محاولة واحدة كل 24 ساعة", "One attempt per 24 hours"), tr("حتى لا يصير التجاوز تخمينًا.", "So testing out never becomes guessing."), "acc"),
                RuleI("lock", tr("بلا تلميحات، والأدوات مقفلة", "No hints, tools locked"), null, "hint"),
            ),
        )
    }
}

@Composable
private fun TestoutLocked(p: P) {
    val c = L3.c
    var s by remember { mutableIntStateOf(14 * 3600 + 32 * 60 + 10) }
    LaunchedEffect(Unit) { everySecond({ true }) { s-- } }
    Page(close = true, foot = { Btn(tr("عودة إلى المسار", "Back to the path"), block = true, size = "lg", kind = "ton") { EM.back() } }) {
        HeroCol {
            Hart { HartArt("hourglass", 120.dp) }
            Ov(tr("تجاوز بالاختبار", "Test out"))
            H1(tr("المحاولة التالية بعد", "Next attempt in"))
            val sh = r(24.dp)
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                Box(Modifier.padding(top = 4.dp).elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Tx(hms(s), style = L3.t.num(41.6f, 600, 1f).copy(letterSpacing = .02.em))
                }
            }
            Tx(
                tr("حاولت التجاوز قبل أقل من 24 ساعة. القاعدة تحميك من التخمين المتكرر، والمحطات مفتوحة لك الآن كالعادة.", "You tried less than 24 hours ago. The rule guards against repeated guessing; the stations are open to you as usual."),
                MaxW(31), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
            )
        }
        Box(Modifier.padding(horizontal = G)) {
            LiList(bare = true) {
                Li(tr("آخر محاولة", "Last attempt"), sub = tr("7 من 8 · المطلوب 90%", "7 of 8 · 90% needed"), icon = "target", tile = "acc", chev = false)
                Li(tr("ادرس المحطة الأولى", "Study the first station"), sub = whatOf(p), icon = "book") { EM.go("lesson") }
            }
        }
    }
}

/* ═══════════ BAC MOCK EXAMS ═══════════ */

/** max-width: calc(100% - [d]) */
private fun Modifier.maxWMinus(d: Dp): Modifier = layout { m, c ->
    val mw = if (c.hasBoundedWidth) (c.maxWidth - d.roundToPx()).coerceAtLeast(0) else c.maxWidth
    val pl = m.measure(c.copy(minWidth = minOf(c.minWidth, mw), maxWidth = mw))
    layout(pl.width, pl.height) { pl.placeRelative(0, 0) }
}

@Composable
private fun Exams(ctx: Ctx) {
    val c = L3.c
    if (ctx.state == "loading") { Page(tr("الامتحانات التجريبية", "Mock exams"), large = true) { Skel("cards") }; return }
    val h = history()
    val last = h.lastOrNull()
    val prev = h.getOrNull(h.size - 2)
    val days = EM.me()["examDays"].int
    Page(tr("الامتحانات التجريبية", "Mock exams"), large = true, sub = tr("$days يومًا حتى امتحان البكالوريا", "$days days to the BAC exam")) {
        // an exam left half way: its time is stopped
        (listOf(null) + PARTS.map { it.k }).firstNotNullOfOrNull { k -> Open.at(Open.key("exam", k))?.let { k to it } }?.let { (k, at) ->
            Banner("pause", Modifier.padding(start = G, end = G, bottom = 12.dp).press { EM.go("exam-intro", p("part" to k)) }, cls = "acc") {
                Tx(tr("لديك امتحان متوقف عند السؤال ${nT(at.first)}، وبقي من وقته ${hms(at.second)}. اضغط لتكمله.", "An exam is paused at question ${nT(at.first)} with ${hms(at.second)} left. Tap to continue."), style = L3.t.labelS)
            }
        }
        // .next.as-hcard: the full exam, art behind the text
        val sh = r(24.dp)
        Box(Modifier.padding(horizontal = G).fillMaxWidth().press(scale = .985f) { EM.go("exam-intro") }.clip(sh).background(c.pri)) {
            Box(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 2.dp)) { ShadowIll("exam", 100.dp, dy = 12.dp, blur = 14.dp, alpha = .22f) }
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Ov(tr("امتحان كامل", "Full exam"), color = mix(c.onPri, .75f), inline = true)
                Tx(nextExam(), Modifier.padding(top = 4.dp).maxWMinus(96.dp), style = L3.t.h1.copy(lineHeight = 1.25.em), color = c.onPri)
                Tx(
                    tr("6 أسئلة بشكل امتحان البكالوريا، يُصحَّح بسلّم مشابه للرسمي.", "6 questions shaped like the BAC, marked with an official-style scheme."),
                    Modifier.padding(top = 4.dp).maxWMinus(96.dp), style = L3.t.bodyS, color = mix(c.onPri, .82f),
                )
                FlowRow(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    val mc = mix(c.onPri, .85f)
                    @Composable
                    fun meta(icon: String, txt: String) = Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ic(icon, size = 16.dp, color = mc); Tx(txt, style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = mc, maxLines = 1)
                    }
                    meta("timer", tr("3 ساعات", "3 hours"))
                    meta("paper", "${nT(200)} ${tr("علامة", "marks")}")
                    Estimate(onPri = true)
                }
            }
        }
        LiList(Modifier.padding(top = 16.dp)) {
            Li(tr("جزء واحد", "One part"), sub = tr("50 إلى 70 دقيقة، حين لا يتسع وقتك لامتحان كامل", "50–70 minutes, when a full exam does not fit"), lead = { Lead("timer") }) { EM.go("exam-part") }
            Li(tr("محاكاة التصحيح", "Marking simulation"), sub = tr("صحّح حلك بنفسك بسلّم التصحيح", "Mark your own solution with the scheme"), lead = { Lead("pencil") }) { EM.go("marking-sim") }
            if (EM.progress == null || lastExam() != null) Li(tr("تقرير آخر امتحان", "Last exam report"), sub = tr("أين خسرت العلامات", "Where the marks were lost"), lead = { Lead("chart") }) { EM.go("exam-report") }
        }
        if (last != null) Sec(tr("علاماتك التقديرية", "Your estimated marks"), link = tr("الكل", "All")) { EM.go("exam-history") }
        if (last != null) Card(Modifier.padding(horizontal = G).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Ltr {
                        Row(Modifier.lineBox(26.4f)) {
                            Tx("${last.v}", Modifier.alignByBaseline(), style = L3.t.h1.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum"))
                            Tx("/200", Modifier.alignByBaseline(), style = L3.t.labelS.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr), color = c.ink3)
                        }
                    }
                    Tx(last.name, style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em), color = c.ink2)
                }
                if (prev != null) (last.v - prev.v).let { d -> if (d >= 0) Tag(sgnT(d), "ok", icon = "trendup") else Tag(sgnT(d), "bad") }
            }
            Box(Modifier.padding(top = 12.dp)) { Trend(h) }
        }
        Banner(
            "info", tr("العلامة هنا تقدير مبني على سلّم تصحيح مشابه للرسمي، وليست علامة رسمية ولا توقعًا مضمونًا.", "The mark is an estimate from an official-style scheme, not an official mark or a guaranteed prediction."),
            Modifier.padding(start = G, end = G, top = 16.dp),
        )
    }
}

@Composable
private fun ExamIntro(p: P) {
    val part = partOf(p.int("part"))
    Page(close = true, foot = { StartBtn(Open.key("exam", part?.k), tr("ابدأ الامتحان", "Start the exam"), "play") { EM.go("exam", p("part" to part?.k)) } }) {
        HeroCol {
            Hart { HartArt(if (part != null) "hourglass" else "exam", 128.dp) }
            Ov(if (part != null) tr("جزء من امتحان", "One exam part") else tr("امتحان كامل", "Full exam"))
            H1(if (part != null) tr(part.name) else nextExam())
            MetaRow(
                listOf(
                    "timer" to (if (part != null) tr("${part.min} دقيقة", "${part.min} min") else tr("3 ساعات", "3 hours")),
                    "paper" to (if (part != null) tr("${part.qs.size} أسئلة", "${part.qs.size} questions") else tr("6 أسئلة · 200 علامة", "6 questions · 200 marks")),
                ),
            )
        }
        Sec(tr("قواعد الامتحان", "Exam rules"))
        Rules(
            listOf(
                RuleI("timer", tr("مؤقت يعدّ تنازليًا", "A countdown timer"), tr("ننبهك قبل النهاية بعشر دقائق، وعند انتهاء الوقت تُسلَّم إجاباتك كما هي.", "You are warned 10 minutes before the end; at zero your answers are submitted as they are."), "acc"),
                RuleI("lock", tr("الأدوات والتلميحات مقفلة", "Tools and hints locked"), tr("كما في قاعة الامتحان.", "As in the exam hall."), "mute"),
                RuleI("pause", tr("إيقاف مؤقت واحد", "One pause"), tr("حتى 10 دقائق. إن أُغلق التطبيق نحفظ إجاباتك والوقت المتبقي.", "Up to 10 minutes. If the app closes, your answers and remaining time are kept."), "hint"),
                RuleI("paper", tr("جهّز ورقة للمسودة", "Keep paper for drafts"), tr("اكتب الحل على الورق وأدخل النتائج هنا.", "Work on paper and enter the results here."), ""),
                RuleI("info", tr("العلامة تقديرية", "The mark is an estimate"), tr("تقرير بعد التسليم يريك أين خسرت العلامات.", "A report after submitting shows where marks were lost."), "ok"),
            ),
        )
    }
}

/* ── the report ── */

private class Lost(val q: RQ, val pt: RP, val m: Int, val none: Boolean = false)
private class Rep(val qs: List<RQ>, val per: List<Int>, val got: Int, val total: Int, val lost: List<Lost>)

private fun reportData(): Rep {
    lastExam()?.let { L ->
        val lost = mutableListOf<Lost>()
        L.qs.forEachIndexed { i, q -> q.parts.forEachIndexed { j, pt -> if (L.results[i][j] != "ok") lost.add(Lost(q, pt, pt.marks, L.results[i][j] == "none")) } }
        return Rep(L.qs, L.per, L.got, L.total, lost)
    }
    val lost = mutableListOf<Lost>()
    val per = EXAM.map { q -> var g = q.marks; q.parts.forEachIndexed { j, pt -> DEMO_LOST["${q.n}:$j"]?.let { m -> g -= m; lost.add(Lost(q, pt, m)) } }; g }
    return Rep(EXAM, per, per.sum(), 200, lost)
}

@Composable
private fun ExamReport() {
    val c = L3.c
    val d = remember { reportData() }
    val r = d.got.toFloat() / d.total
    val lostSum = d.lost.sumOf { it.m }
    /* performance by part and by unit (topic); every figure here is part of the estimate */
    val parts = PARTS.mapNotNull { pt ->
        val ix = d.qs.indices.filter { d.qs[it].n in pt.qs }
        if (ix.isEmpty()) null else pt to ix.sumOf { d.per[it] }.toFloat() / ix.sumOf { d.qs[it].marks }
    }
    val units = d.qs.mapIndexed { i, q -> tr(q.topic) to d.per[i].toFloat() / q.marks }
    val strong = units.filter { it.second >= .8f }
    val weak = units.filter { it.second < .8f }.sortedBy { it.second }
    fun pc(v: Float) = pctT((v * 100).roundToInt())
    Page(tr("تقرير الامتحان", "Exam report"), close = true, foot = {
        Btn(tr("صحّح حلّك بنفسك", "Mark your own solution"), block = true, size = "lg", icon = "clipcheck") { EM.go("marking-sim") }
        Btn(tr("أصلح هذه الأخطاء", "Fix these mistakes"), kind = "txt", block = true) { EM.go("mistakes") }
    }) {
        HeroCol(top = 8.dp) {
            Rvis { HeroRing(r, 140.dp, 10.dp) { Score(nT(countUp(d.got)), "${tr("من", "of")} ${d.total}") } }
            Estimate()
            Tx(tr("علامة تقديرية بسلّم تصحيح مشابه للرسمي. ليست علامة رسمية.", "An estimate from an official-style scheme; not an official mark."), MaxW(32).rise(200), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
        }
        if (parts.size > 1) {
            Sec(tr("بحسب الجزء", "By part"))
            Row(Modifier.padding(horizontal = G).fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                parts.forEach { (pt, v) ->
                    val sh = r(16.dp)
                    Column(
                        Modifier.weight(1f).fillMaxHeight().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 9.dp, vertical = 13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Ring(v, 58.dp, 6.dp, if (v >= .8f) "ok" else if (v < .65f) "acc" else "") { Tx(nT("${(v * 100).roundToInt()}%"), style = L3.t.micro) }
                        Tx("${tr("الجزء", "Part")} ${nT(pt.k)}", style = L3.t.micro.copy(fontWeight = FontWeight.W700, lineHeight = 1.55.em), color = c.ink2)
                        Tx(tr(pt.name), style = L3.t.micro.copy(lineHeight = 1.35.em), color = c.ink3, align = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Sec(tr("القوة والضعف بحسب الوحدة", "Strengths and weaknesses by unit"))
        Row(Modifier.padding(horizontal = G).fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            @Composable
            fun box(m: Modifier, bg: androidx.compose.ui.graphics.Color, fg: androidx.compose.ui.graphics.Color, icon: String, title: String, rows: List<Pair<String, Float>>, empty: String) {
                Column(m.clip(r(16.dp)).background(bg).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ic(icon, size = 18.dp, color = fg); Tx(title, style = L3.t.labelS.copy(fontWeight = FontWeight.W700, lineHeight = 1.55.em), color = fg)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val st = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.35.em)
                        if (rows.isEmpty()) Tx(empty, style = st, color = fg)
                        rows.forEach { (name, v) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Tx(name, Modifier.weight(1f), style = st, color = fg)
                                Tx(pc(v), style = st.copy(fontWeight = FontWeight.W700), color = fg)
                            }
                        }
                    }
                }
            }
            box(Modifier.weight(1f).fillMaxHeight(), c.okCont, c.onOkCont, "trendup", tr("نقاط قوتك", "Your strengths"), strong, tr("لا شيء بعد فوق 80%", "Nothing above 80% yet"))
            box(Modifier.weight(1f).fillMaxHeight(), c.accCont, c.onAccCont, "target", tr("تحتاج عملًا", "Needs work"), weak, tr("كل الوحدات فوق 80%", "Every unit is above 80%"))
        }
        if (weak.isNotEmpty()) Row(
            Modifier.padding(start = G, end = G, top = 12.dp).fillMaxWidth().clip(r(16.dp)).background(c.priSoft).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("target", 52.dp)
            Column(Modifier.weight(1f)) {
                Tx("${tr("ابدأ المراجعة من", "Start reviewing with")} ${weak[0].first}", style = L3.t.bodyS.copy(fontWeight = FontWeight.W600))
                Tx(tr("أكبر فرق بين ما حصلت عليه وما يمكنك حصده.", "The biggest gap between what you got and what you can earn."), Modifier.padding(top = 2.dp), style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em), color = c.ink2)
            }
        }
        Sec(tr("سؤالًا سؤالًا", "Question by question"))
        val lsh = r(16.dp)
        Column(Modifier.padding(horizontal = G).fillMaxWidth().clip(lsh).background(c.surface).border(1.dp, c.line, lsh).padding(1.dp)) {
            d.qs.forEachIndexed { i, q ->
                Row(
                    Modifier.fillMaxWidth().then(if (i > 0) Modifier.drawBehind { drawLine(c.line, Offset(0f, .5.dp.toPx()), Offset(size.width, .5.dp.toPx()), 1.dp.toPx()) } else Modifier)
                        .padding(start = 16.dp, end = 16.dp, top = if (i > 0) 13.dp else 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.fillMaxWidth(.42f)) {
                        Tx("${tr("السؤال", "Question")} ${nT(q.n)}", style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.35.em))
                        Tx(tr(q.topic), style = L3.t.micro.copy(lineHeight = 1.35.em), color = c.ink3)
                    }
                    val share = d.per[i].toFloat() / q.marks
                    GBar(share, Modifier.weight(1f), cls = if (d.per[i] == q.marks) "ok" else if (share < .6f) "acc" else "")
                    Tx(nT("${d.per[i]}/${q.marks}"), Modifier.width(50.dp), style = L3.t.labelS.copy(fontWeight = FontWeight.W600), align = TextAlign.End)
                }
            }
        }
        Sec(tr("أين خسرت العلامات", "Where the marks were lost"))
        Column(Modifier.padding(horizontal = G), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (d.lost.isEmpty()) Card(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Ic("check", size = 20.dp, color = c.ok); Tx(tr("لم تخسر أي علامة. أحسنت.", "No marks lost. Well done."), style = L3.t.bodyS)
                }
            }
            d.lost.forEach { l ->
                Card(Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        Tag(sgnT(-l.m), "bad")
                        Column(Modifier.weight(1f)) {
                            Tx("${tr("السؤال", "Question")} ${l.q.n} · ${tr(l.pt.k)}", style = L3.t.label)
                            Tx((if (l.none) tr("بلا إجابة. ", "Unanswered. ") else "") + tr(l.pt.lose), Modifier.padding(top = 4.dp), style = L3.t.bodyS.copy(lineHeight = 1.6.em), color = c.ink2)
                        }
                    }
                }
            }
        }
        if (d.lost.isNotEmpty()) Tx(
            tr("خسرت $lostSum علامة. هذه المهارات أُضيفت إلى خطتك ومراجعتك الذكية.", "$lostSum marks lost. These skills were added to your plan and smart review."),
            Modifier.padding(start = G, end = G, top = 12.dp), style = L3.t.micro, color = c.ink3,
        )
        Sec(tr("الجاهزية", "Readiness"))
        Card(Modifier.padding(horizontal = G).fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Ring(.4f, 56.dp, 6.dp) { Tx(nT("40%"), style = L3.t.labelS) }
                Column(Modifier.weight(1f)) {
                    Tx("${pctT(38)} ← ${pctT(40)}", style = L3.t.label)
                    Tx(tr("تقديرية، محسوبة من الإتقان بحسب وزن كل وحدة في الامتحان.", "Estimated from mastery weighted by each unit’s exam weight."), Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink2)
                }
            }
        }
    }
}

@Composable
private fun ExamParts() {
    val c = L3.c
    Page(tr("جزء واحد", "One part"), large = true, sub = tr("اختر جزءًا يناسب وقتك. يُصحَّح بالسلّم نفسه.", "Pick a part that fits your time; it is marked with the same scheme.")) {
        Column(Modifier.padding(horizontal = G), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PARTS.forEachIndexed { i, pt ->
                Card(Modifier.fillMaxWidth(), onClick = { EM.go("exam-intro", p("part" to pt.k)) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Lead(listOf("limit", "derivative", "function")[i], 56.dp)
                        Column(Modifier.weight(1f)) {
                            Tx(tr(pt.name), style = L3.t.label)
                            val marks = EXAM.filter { it.n in pt.qs }.sumOf { it.marks }
                            Tx(
                                "${tr("الأسئلة", "Questions")} ${pt.qs.joinToString("، ") { nT(it) }} · ${tr("${pt.min} دقيقة", "${pt.min} min")} · ${nT(marks)} ${tr("علامة", "marks")}",
                                style = L3.t.micro, color = c.ink2,
                            )
                        }
                        Ic("chevF", size = 20.dp, color = c.ink3)
                    }
                }
            }
        }
        Banner(
            "info", tr("أجزاء متفرقة لا تعطي علامة كاملة من 200، لكنها تحدّث إتقانك وجاهزيتك التقديرية.", "Single parts do not give a mark out of 200, but they update your mastery and estimated readiness."),
            Modifier.padding(start = G, end = G, top = 16.dp),
        )
    }
}

/* ── self-marking (Q6-c, the variation table) ── */

private val REF_TABLE: Map<String, Any?> = mapOf(
    "xs" to listOf("-\\infty", "-3", "-1", "1", "+\\infty"),
    "rows" to listOf(
        mapOf("label" to "f'(x)", "cells" to listOf("", "+", "0", "-", "||", "-", "0", "+", "")),
        mapOf(
            "label" to "f(x)", "kind" to "var",
            "cells" to listOf(mapOf("v" to "-\\infty", "pos" to "bot"), "up", mapOf("v" to "-6", "pos" to "top"), "down", "||", "down", mapOf("v" to "2", "pos" to "bot"), "up", mapOf("v" to "+\\infty", "pos" to "top")),
        ),
    ),
)

@Composable
private fun MarkingSim(p: P) {
    val c = L3.c
    val on = asTicks
    val mine = SCHEME.indices.sumOf { if (on[it]) SCHEME[it].m else 0 }
    val graded = truthy(p["graded"])
    Page(tr("محاكاة التصحيح", "Marking simulation"), foot = {
        if (graded) Btn(tr("تدرّب على هذا السؤال", "Practise this question"), block = true, size = "lg", icon = "play") { EM.go("ex-table") }
        else Btn(tr("قارن بتقدير المصحح", "Compare with the marker"), block = true, size = "lg", icon = "clipcheck") { EM.go("marking-sim", p("graded" to 1)) }
    }) {
        Column(Modifier.padding(horizontal = G).fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Ill("pencil", 56.dp)
                Column(Modifier.weight(1f)) {
                    Ov(tr("السؤال 6 · ج · 8 علامات", "Question 6 · c · 8 marks"), inline = true)
                    Tx(tr("ادرس تغيرات التابع ونظّم جدولًا بها:", "Study the variations of f and make its table:"), Modifier.padding(top = 4.dp), style = L3.t.bodyS)
                }
            }
            MB("f(x)=x-1+\\frac{4}{x+1}", Modifier.padding(vertical = 8.dp), size = L3.t.sz(20f))
            Card(Modifier.padding(top = 12.dp).fillMaxWidth()) {
                Ov(tr("الحل المرجعي", "Reference solution"), inline = true)
                BoxWithConstraints(Modifier.padding(top = 8.dp).fillMaxWidth()) {
                    val tw = maxWidth
                    Box(Modifier.horizontalScroll(rememberScrollState())) { SignTable(REF_TABLE, Modifier.width(tw)) }
                }
                MB("\\lim_{x\\to -1^{-}}f(x)=-\\infty,\\quad \\lim_{x\\to -1^{+}}f(x)=+\\infty", Modifier.padding(vertical = 8.dp), size = L3.t.sz(20f))
            }
        }
        Sec(tr("ضع إشارة على ما كتبته فعلًا", "Tick what you actually wrote"))
        LiList {
            SCHEME.forEachIndexed { i, s -> SchemeRow(i, s, on[i]) { asTicks = on.toMutableList().also { it[i] = !it[i] } } }
        }
        Box(Modifier.padding(start = G, end = G, top = 16.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    @Composable
                    fun tot(m: Modifier, label: String, v: Int, col: androidx.compose.ui.graphics.Color, cls: String, end: Boolean) {
                        Column(m, horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
                            Ov(label, inline = true)
                            Ltr {
                                Row(Modifier.padding(top = 4.dp).lineBox(32.5f)) {
                                    Tx("$v", Modifier.alignByBaseline(), style = L3.t.h1.copy(fontSize = L3.t.sz(32f), lineHeight = 1.em, fontFeatureSettings = "tnum"), color = col)
                                    Tx("/8", Modifier.alignByBaseline(), style = L3.t.label.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr), color = c.ink3)
                                }
                            }
                            GBar(v / 8f, Modifier.padding(top = 8.dp), cls = cls, h = 6.dp)
                        }
                    }
                    tot(Modifier.weight(1f), tr("تقديرك لحلّك", "Your marking"), mine, c.ink, "", false)
                    if (graded) tot(Modifier.weight(1f), tr("تقدير المصحح", "Marker’s estimate"), 5, c.acc, "acc", true)
                }
            }
        }
        if (graded) Banner(
            "clipcheck",
            tr("المصحح لا يعطي «القيمة الممنوعة» إن لم تظهر في الجدول، ولا «النهايات» إن نقصت النهاية عند −1 من اليمين. هاتان أكثر ما يخسره الطلاب في هذا السؤال.", "A marker gives no credit for “the forbidden value” unless it is in the table, nor “the limits” if the limit at −1 from the right is missing. These are the most common losses here."),
            Modifier.padding(start = G, end = G, top = 12.dp), cls = "hint",
        ) else Tx(tr("التصحيح الذاتي يدرّبك على قراءة السلّم كما يقرؤه المصحح.", "Self-marking trains you to read the scheme the way a marker does."), Modifier.padding(start = G, end = G, top = 12.dp), style = L3.t.micro, color = c.ink3)
    }
}

/** a scheme criterion (.as-scheme .li): tick, the criterion with its formula as a block (an inline fraction would overrun the line), marks */
@Composable
private fun SchemeRow(i: Int, s: Crit, on: Boolean, onClick: () -> Unit) {
    val c = L3.c
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    Row(
        Modifier.fillMaxWidth().press(scale = 1f, onClick = onClick)
            .drawBehind {
                if (i > 0) {
                    val inset = 16.dp.toPx()
                    if (rtl) drawLine(c.line, Offset(0f, 0f), Offset(size.width - inset, 0f), 1.dp.toPx())
                    else drawLine(c.line, Offset(inset, 0f), Offset(size.width, 0f), 1.dp.toPx())
                }
            }
            .heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Check(on)
        Column(Modifier.weight(1f)) {
            Tx(tr(s.s), style = L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em))
            if (s.tex != null) { androidx.compose.foundation.layout.Spacer(Modifier.height(2.dp)); com.ahmadmol.enmath.l3.ui.M(s.tex, size = L3.t.sz(13f * 1.12f), color = c.ink2) }
        }
        Tag(nT(s.m), if (on) "pri" else "")
    }
}

/* ── history ── */

@Composable
private fun ExamHistory(ctx: Ctx) {
    val c = L3.c
    if (ctx.state == "empty" || EM.progress?.exams?.isEmpty() == true) {
        Page(tr("سجل الامتحانات", "Exam history")) {
            EmptyState(
                tr("لا امتحانات بعد", "No exams yet"),
                tr("أول امتحان تجريبي يعطيك علامة تقديرية وخريطة بما تراجعه. جزء واحد يكفي للبداية.", "Your first mock exam gives an estimated mark and a map of what to review. One part is enough to start."),
                art = { Box(Modifier.radGlow(.12f, .08f, .04f, mix(c.pri, .18f)), contentAlignment = Alignment.Center) { Ill("exam", 140.dp) } },
                btn = tr("ابدأ بجزء واحد", "Start with one part"), btnIcon = "play", onBtn = { EM.go("exam-part") },
            )
        }
        return
    }
    val h = history()
    Page(tr("سجل الامتحانات", "Exam history"), large = true, sub = tr("كل العلامات تقديرية", "All marks are estimates")) {
        Card(Modifier.padding(horizontal = G).fillMaxWidth()) { Trend(h, 150f) }
        Sec(tr("المحاولات", "Attempts"))
        LiList {
            val rev = h.reversed()
            rev.forEachIndexed { i, e ->
                val prev = rev.getOrNull(i + 1)
                Li(
                    e.name, sub = "${e.l} · ${tr("امتحان كامل", "Full exam")}", icon = "paper", tile = if (i > 0) "mute" else "",
                    end = {
                        Tx(nT("${e.v}/200"), style = L3.t.label, color = c.ink)
                        if (prev != null) Tx(sgnT(e.v - prev.v), style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = if (e.v >= prev.v) c.ok else c.bad)
                    },
                ) { EM.go("exam-report") }
            }
        }
    }
}
