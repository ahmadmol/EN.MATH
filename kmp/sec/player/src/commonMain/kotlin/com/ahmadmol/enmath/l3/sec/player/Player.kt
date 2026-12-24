package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.Sp
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.bool
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.ErrorState
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Stars
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tx
import kotlinx.coroutines.delay
import kotlin.math.pow
import kotlin.math.roundToInt

/* ═══════════ js/screens/player.js: the station player, its 18 exercise showcases, fix round, summary, resume, exit ═══════════ */

/** the 18 exercise types, in the gallery's order (EM.EXTYPES) */
internal val TYPES = listOf(
    Triple("choice", "اختيار من متعدد", "Multiple choice"),
    Triple("tf", "صح أم خطأ مع السبب", "True/false + reason"),
    Triple("input", "إدخال رياضي", "Math input"),
    Triple("blanks", "أكمل الفراغ", "Fill blanks"),
    Triple("order", "رتّب الخطوات", "Order steps"),
    Triple("match", "طابق الأزواج", "Match pairs"),
    Triple("finderr", "اكتشف الخطأ", "Find the error"),
    Triple("strategy", "اختر الطريقة", "Choose strategy"),
    Triple("categorize", "صنّف", "Categorize"),
    Triple("numline", "مستقيم الأعداد", "Number line"),
    Triple("plot", "عيّن النقاط", "Plot points"),
    Triple("graph", "حرّك المنحنى", "Manipulate graph"),
    Triple("fraction", "نموذج الكسر", "Fraction model"),
    Triple("balance", "الميزان", "Balance"),
    Triple("steps", "ابنِ الحل", "Step builder"),
    Triple("construct", "إنشاء هندسي", "Geometry construct"),
    Triple("table", "جدول الإشارات", "Sign table"),
    Triple("multi", "مسألة متعددة الأجزاء", "Multipart"),
)

/** one station per stage: try → concept → worked example → practice */
internal fun lesson(stage: String): List<Step> = if (stage == "g9") listOf(
    Step(
        "try",
        text = "قبل أي شرح: أيهما أكبر؟" to "Before any explanation: which is bigger?",
        opts = listOf(TryOpt("\\frac{6}{8}"), TryOpt("\\frac{3}{4}"), TryOpt(t = "متساويان" to "They are equal", ok = true)),
        fact = "هما متساويان. 6/8 هو 3/4 نفسه مكتوبًا بأجزاء أصغر. الانتقال من 6/8 إلى 3/4 يسمى <b>اختزال الكسر</b>." to
            "They are equal. 6/8 is 3/4 written with smaller parts. Going from 6/8 to 3/4 is called <b>reducing the fraction</b>.",
        fig = "bars",
    ),
    Step("concept"), Step("example"),
    Step(q = "choice"), Step(q = "input"), Step(q = "match"), Step(q = "fraction"),
) else listOf(
    Step(
        "try",
        text = "عوّض x = 2 مباشرة. ماذا تحصل؟" to "Substitute x = 2 directly. What do you get?",
        math = "\\frac{x^{2}-4}{x-2}",
        opts = listOf(TryOpt("0"), TryOpt("4"), TryOpt("\\frac{0}{0}", ok = true)),
        fact = "التعويض يعطي 0/0، وهي ليست عددًا بل <b>حالة عدم تعيين</b>. ومع ذلك، القيم القريبة من 2 تقترب من 4:" to
            "Substitution gives 0/0, which is not a number but an <b>indeterminate form</b>. Yet values near 2 approach 4:",
        fig = "vals",
    ),
    Step("concept"), Step("example"),
    Step(q = "input"), Step(q = "choice"), Step(q = "finderr"), Step(q = "steps"),
)

/** EM.findStation */
internal fun findStation(id: String): J {
    for (st in listOf("g9", "bac")) for (sec in D["path"][st]["sections"].list) for (s in sec["stations"].list) if (s["id"].str == id) return s
    return J.NULL
}

internal fun pathArt(): String = if (EM.isBac) "u-bac-${D["path"]["bac"]["unit"]["n"].str}" else "u-g9-alg-${D["path"]["g9"]["unit"]["n"].str}"

/* ── dialogs with art above the title (dlgArt) ── */

/**
 * EM.dialog with the player's art (.pl-dlg-art, 96 × 96 pulled 8 px up and 6 px to the start) before the title.
 * The host draws title / body itself; the art must come first, so the whole head goes into extra and the host's empty title line is taken back.
 */
internal fun artDialog(title: String, body: String, art: @Composable () -> Unit, actions: List<DlgAction>) {
    EM.dialog("", actions = actions, extra = {
        val tm = rememberTextMeasurer()
        val h2 = L3.t.h2
        val lineH = remember(h2) { tm.measure("", h2).size.height }
        Column(
            Modifier.fillMaxWidth().layout { m, cs ->
                val pl = m.measure(cs)
                layout(pl.width, (pl.height - lineH).coerceAtLeast(0)) { pl.placeRelative(0, -lineH) }
            },
        ) {
            // margin: −8 (top) −4 (bottom), −6 at the start: the art takes 84 of its 96
            Box(
                Modifier.layout { m, cs ->
                    val pl = m.measure(cs)
                    layout(pl.width, pl.height - 12.dp.roundToPx()) { pl.placeRelative((-6).dp.roundToPx(), (-8).dp.roundToPx()) }
                }.size(96.dp),
                contentAlignment = Alignment.Center,
            ) { art() }
            Tx(title, Modifier.padding(top = 12.dp), style = L3.t.h2)
            Tx(body, Modifier.padding(top = 8.dp), style = L3.t.bodyS, color = L3.c.ink2)
        }
    })
}

/** the exit confirmation (exitAct) */
internal fun exitDialog(onLeave: () -> Unit) {
    val st = EM.st.stage
    artDialog(
        EM.t("تخرج من المحطة؟", "Leave the station?"),
        EM.t("تقدّمك محفوظ على الجهاز، وستكمل من السؤال نفسه.", "Your progress is saved on this device; you'll continue from the same question."),
        art = { if (EM.st.presence[st] == "full") Char(EM.st.avatar[st] ?: "g9f", "rest", 96.dp, "half") else Ill("notebook", 80.dp) },
        actions = listOf(DlgAction(EM.t("اخرج", "Leave"), act = onLeave), DlgAction(EM.t("تابع الدراسة", "Keep studying"), "pri")),
    )
}

/* ═══════════ public entry for other modules ═══════════ */

/**
 * The station player as a composable for other screens (e.g. the smart review's "go" mode): plays the items [keys] of
 * the current stage (Items.get(stage, key)) with the full loop (check, hints, feedback sheet, twins at the end unless
 * [noFix]). [onExit] = the close button, with the answers given so far; [onDone] gets the count of right answers, of answered questions, and the
 * answers themselves (for EM.finish) when the last step is left. [twin] draws every question as a fix-round twin.
 */
@Composable
fun PlayerHost(keys: List<String>, noFix: Boolean = false, onExit: (tries: List<com.ahmadmol.enmath.l3.core.Try>) -> Unit, onDone: (ok: Int, total: Int, tries: List<com.ahmadmol.enmath.l3.core.Try>) -> Unit, twin: Boolean = false) {
    val done = rememberUpdatedState(onDone)
    val ply = remember(keys, noFix, twin, EM.st.stage, EM.st.lang) {
        Ply(keys.map { Step(q = it, twin = twin) }, PlyOpts(noFix = noFix, onDone = { s -> done.value(s.res.count { it == "ok" }, s.res.size, s.tries) }))
    }
    PlayerView(ply) { onExit(ply.tries) }
}

/* ═══════════ registration ═══════════ */

fun registerPlayer() {
    com.ahmadmol.enmath.l3.core.stationQuestions = ::questionsOf
    EM.reg(ScreenDef(
        "lesson", "player", "مشغّل المحطة", "Station player", states = listOf("default", "loading", "error"),
        modal = true, cls = "player", ownLoading = true, ownError = true,
    ) { p, c ->
        when (c.state) {
            "loading" -> Column(Modifier.fillMaxSize()) { PlayerTopEmpty(); Skel("player") }
            "error" -> Page(close = true) {
                ErrorState(
                    EM.t("تعذّر فتح المحطة", "The station could not open"),
                    EM.t("محتوى هذه المحطة لم يُحمَّل كاملًا. تقدّمك السابق محفوظ.", "This station's content did not fully load. Your earlier progress is saved."),
                )
            }
            else -> {
                val ply = remember(c.stage, EM.st.lang) { station(c.stage, playing(p["sid"]?.toString())) }
                PlayerView(ply) { exitDialog { if (!ply.leave()) EM.back() } }
            }
        }
    })

    TYPES.forEachIndexed { idx, (k, ar, en) ->
        EM.reg(ScreenDef(
            "ex-$k", "ex", "${idx + 1} · $ar", "${idx + 1} · $en", states = listOf("default", "correct", "wrong", "hint"),
            modal = true, cls = "player",
        ) { _, c ->
            val ply = remember(c.stage, c.state, EM.st.lang) {
                Ply(listOf(Step(q = k)), PlyOpts(noFix = true, onDone = { EM.back() })).also { if (c.state == "correct" || c.state == "wrong") it.auto(c.state) }
            }
            PlayerView(ply) { EM.back() }
            // the hints arrive after the question is drawn (and a keypad question has scrolled its field into view)
            if (c.state == "hint") LaunchedEffect(ply) { withFrameNanos { }; withFrameNanos { }; ply.auto("hint") }
        })
    }

    EM.reg(ScreenDef(
        "fix-round", "player", "جولة الإصلاح", "Fix round", states = listOf("default", "empty"), modal = true, cls = "player",
    ) { p, c ->
        // the student's own open mistakes; null = the site's sample round. Read once: finishing the round changes the list under it
        val mine = remember {
            EM.progress?.open?.filter { m -> !com.ahmadmol.enmath.l3.ex.Items.get(c.stage, m.item).isNull && (p["id"] == null || p["id"] == m.item) }?.take(FIX_ROUND)
        }
        when {
            c.state == "empty" || mine?.isEmpty() == true -> Page(EM.t("جولة الإصلاح", "Fix round"), close = true) {
                EmptyState(
                    EM.t("لا أخطاء تنتظر الإصلاح", "No mistakes waiting"),
                    EM.t("كل أخطائك أُصلحت بصيغ جديدة. محطة الإصلاح تظهر وحدها عندما تتجمع 5 أخطاء.", "Every mistake was fixed on a new variant. A fix station appears on its own when 5 gather."),
                    mood = "success", btn = EM.t("عودة إلى المسار", "Back to the path"), onBtn = { EM.back() },
                )
            }
            p.bool("go") || p.int("go") != 0 -> {
                val ply = remember(c.stage, EM.st.lang) {
                    val keys = mine?.map { com.ahmadmol.enmath.l3.ex.Bank.twin(it.item) } ?: if (c.bac) listOf("input", "tf", "table") else listOf("tf", "choice", "blanks")
                    Ply(keys.map { Step(q = it, twin = true) }, PlyOpts(noFix = true, onDone = { s ->
                        val ok = s.res.count { it == "ok" }
                        val done = EM.finish("fix", s.tries, 20 * ok, sid = p["sid"]?.toString())
                        EM.go(
                            "station-summary",
                            p("fix" to 1, "correct" to ok, "total" to s.res.size, "first" to s.first, "xp" to 20 * ok) + if (done == null) emptyMap() else p("gems" to 0, "sid" to done.sid),
                            replace = true, anim = "up",
                        )
                    }))
                }
                PlayerView(ply) { exitDialog { ply.leave(20 * ply.res.count { it == "ok" }); EM.back() } }
            }
            else -> FixIntro()
        }
    })

    // the Grade 9 draft bank (test builds only, opened from the curriculum's draft lesson): the auto-graded questions in the real player
    EM.reg(ScreenDef("draft-practice", "player", "تدريب على المسودة", "Draft practice", modal = true, cls = "player") { p, _ ->
        val id = p["id"]?.toString() ?: com.ahmadmol.enmath.l3.ex.Drafts.root["lessons"][0]["id"].str
        val keys = remember(id) { com.ahmadmol.enmath.l3.ex.Drafts.playable(id) }
        val les = remember(id) { com.ahmadmol.enmath.l3.ex.Drafts.curriculumId(id) }
        PlayerHost(keys, noFix = true, onExit = { tries ->
            if (tries.isNotEmpty()) EM.finish("left", tries.map { it.copy(lesson = les) }, 5 * tries.count { it.first })
            EM.back()
        }, onDone = { ok, total, tries ->
            val s = EM.finish("draft", tries.map { it.copy(lesson = les) }, 10 + 5 * tries.count { it.first })
            EM.back()
            EM.toast(
                if (s == null) EM.t("$ok من $total صحيحة · مسودة، لا تُحتسب", "$ok of $total right · draft, not counted")
                else EM.t("$ok من $total صحيحة · مسودة، تُحتسب في نسخة التجربة فقط", "$ok of $total right · draft, counted in test builds only"),
                icon = "check",
            )
        })
    })

    EM.reg(ScreenDef("station-summary", "player", "ملخص المحطة", "Station summary", modal = true) { p, _ -> Summary(p) })

    EM.reg(ScreenDef("lesson-resume", "player", "استئناف الجلسة", "Resume session", overlay = true, base = "home") { _, _ -> Resume() })

    EM.reg(ScreenDef("lesson-exit", "player", "الخروج من المحطة", "Leave station", modal = true, cls = "player") { _, c ->
        val ply = remember(c.stage, EM.st.lang) { Ply(lesson(c.stage)) }
        val leave = { exitDialog { EM.back() } }
        LaunchedEffect(Unit) { if (!static) delay(200); leave() }
        PlayerView(ply) { leave() }
    })
}

/* ═══════════ fix round: the intro ═══════════ */

/** the most mistakes one round brings back */
const val FIX_ROUND = 5

@Composable
private fun FixIntro() {
    val c = L3.c
    val live = EM.progress != null
    val mis = D["mistakes"][EM.st.stage].list.filter { !it["fixed"].bool }.let { if (live) it.take(FIX_ROUND) else it }
    val show = EM.st.presence[EM.st.stage] != "hidden"
    Page(
        close = true,
        foot = { Btn(EM.t("ابدأ الإصلاح", "Start fixing"), kind = "pri", size = "lg", block = true, icon = "play") { EM.go("fix-round", p("go" to 1)) } },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = Sp.gutter, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(180.dp, 150.dp).heroGlow(c), contentAlignment = Alignment.BottomCenter) {
                if (show) {
                    Char(EM.st.avatar[EM.st.stage] ?: "g9f", "focus", 140.dp, "half")
                    Box(Modifier.align(Alignment.BottomStart).offset(x = (-6).dp, y = (-4).dp).pop(200, Mo.xl, Mo.spring2)) { Ill("magnifier", 64.dp) }
                } else Box(Modifier.align(Alignment.Center)) { Ill("magnifier", 120.dp) }
            }
            Tx(EM.t("جولة الإصلاح", "Fix round"), style = L3.t.h1, align = TextAlign.Center)
            Tx(
                if (live) EM.t("أسئلة أخطأت فيها تعود إليك الآن. الخطأ يُعدّ مُصلحًا عندما تحلّه وحدك.", "Questions you got wrong come back now. A mistake counts as fixed when you solve it on your own.")
                else EM.t("${mis.size} أخطاء تعود بصيغ جديدة. الخطأ يُعدّ مُصلحًا عندما تحل صيغة جديدة منه، لا السؤال نفسه.", "${mis.size} mistakes return as new variants. A mistake counts as fixed when you solve a new variant, not the same question."),
                Modifier.widthIn(max = ch30()), style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center,
            )
        }
        Sec(EM.t("ما سنصلحه", "What we'll fix"))
        LiList {
            mis.forEach { m ->
                Li(
                    EM.T(m["skill"]), icon = "wrench", tile = "acc", chev = false,
                    sub = if (live) fixSub(m) else "${EM.t("إجابتك", "You wrote")} ${mm(m["mine"].str)} · ${if (m["sure"].bool) EM.t("كنت متأكدًا", "you were sure") else EM.t("كنت تخمّن", "you guessed")}",
                )
            }
        }
        if (!live) Tx(EM.t("الأخطاء التي كنت متأكدًا منها تأتي أولًا، لأنها الأهم.", "Mistakes you were sure about come first: they matter most."), Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 12.dp), style = L3.t.micro, color = c.ink3)
    }
}

/** a real mistake's line: the answer the student gave, and when */
private fun fixSub(m: J): String {
    val a = com.ahmadmol.enmath.l3.ex.Answers.mine(com.ahmadmol.enmath.l3.ex.Items.get(EM.st.stage, m["item"].str), m["mine"].strOrNull)
    val mine = a?.tex?.let(::mm) ?: a?.text?.let { EM.T(it) }
    return (if (mine == null) "" else "${EM.t("إجابتك", "You wrote")} $mine · ") + EM.T(m["when"])
}

/** the station a lesson finishes: [sid], or the open one when it was opened without a station, or from a sample plan that names one still locked */
private fun playing(sid: String?): String? =
    sid?.takeUnless { EM.progress != null && findStation(it)["state"].str == "LOCKED" } ?: EM.openStation("station")

/** max-width: 30ch of the body-s text */
@Composable
private fun ch30(): androidx.compose.ui.unit.Dp {
    val tm = rememberTextMeasurer()
    val st = L3.t.bodyS
    val px = remember(st) { tm.measure("0", st).size.width }
    return with(androidx.compose.ui.platform.LocalDensity.current) { (px * 30).toDp() }
}

/* ═══════════ station summary: the character celebrates, rewards count up ═══════════ */

@Composable
private fun Summary(p: com.ahmadmol.enmath.l3.core.P) {
    val c = L3.c
    val bac = EM.isBac
    val correct = if (p.containsKey("correct")) p.int("correct") else 4
    val total = if (p.containsKey("total")) p.int("total") else 5
    val first = if (p.containsKey("first")) p.int("first") else 3
    val xp = if (p.containsKey("xp")) p.int("xp") else 25
    val fix = p.bool("fix") || p.int("fix") != 0
    val great = total > 0 && correct.toFloat() / total >= .8f
    val head = if (great) (if (fix) EM.t("أصلحت أخطاءك", "Mistakes fixed") else EM.t("أنهيت المحطة", "Station complete")) else if (fix) EM.t("أنهيت الجولة، وبقي ما نراجعه", "Round done, with a little to review") else EM.t("أنهيت المحطة، وبقي ما نراجعه", "Station done, with a little to review")
    val mood = if (!great) "cheer" else if (fix) "achieve" else if (bac) "success" else "celebrate"
    val show = EM.st.presence[EM.st.stage] != "hidden"
    // the student's own gains (EM.finish), or the site's sample ones
    val live = p.containsKey("gems")
    val gems = if (live) p.int("gems") else 10
    val l0 = if (live) p.int("l0") else 2
    val l1 = if (live) p.int("l1") else 3
    val r0 = if (live) p.int("r0") else 38
    val r1 = if (live) p.int("r1") else 40
    val s = findStation(p["sid"]?.toString() ?: if (bac) "b5" else "g7")
    val arrow = if (EM.st.lang == "ar") "←" else "→"
    LaunchedEffect(Unit) { if (great) { delay(250); EM.confetti() } }
    // counters roll up once the reward cards have landed (260 ms + 120 ms each, 820 ms, ease-out cubic)
    val roll = !static && EM.st.motion != "reduced"
    @Composable fun count(to: Int, i: Int): String {
        if (!roll || to <= 0) return "$to"
        var v by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            delay(260L + i * 120L)
            val t0 = androidx.compose.runtime.withFrameMillis { it }
            while (true) {
                val k = androidx.compose.runtime.withFrameMillis { ((it - t0) / 820f).coerceIn(0f, 1f) }
                v = (to * (1 - (1 - k).pow(3))).roundToInt()
                if (k >= 1f) break
            }
        }
        return "$v"
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = LocalInsets.current.top + 12.dp, bottom = 32.dp)) {
            Column(
                Modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, top = 8.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.size(230.dp, 196.dp).heroGlow(c), contentAlignment = Alignment.BottomCenter) {
                    if (great) Rays(Modifier.align(Alignment.Center))
                    if (show) {
                        Char(EM.st.avatar[EM.st.stage] ?: "g9f", mood, 184.dp, "half", Modifier.pop(0, Mo.xl, Mo.spring2))
                        Box(Modifier.align(Alignment.BottomEnd).offset(x = 10.dp, y = (-6).dp).pop(350, Mo.xl, Mo.spring2)) {
                            Ill(if (fix) "medal" else if (great) "trophy" else "target", 74.dp)
                        }
                    } else Box(Modifier.align(Alignment.Center)) { Ill(if (fix) "medal" else if (great) "trophy" else "target", 132.dp) }
                }
                Tx(head, Modifier.padding(top = 12.dp), style = L3.t.h1, align = TextAlign.Center)
                if (live && !fix && p.containsKey("stars")) {
                    Stars(p.int("stars"), 40.dp, Modifier.padding(vertical = 4.dp), gap = 6.dp, pop = true)
                    if (p.int("stars") < 3) Tx(
                        if (p.int("stars") == 2) EM.t("النجمة الثالثة: 90% من أول محاولة وبلا تلميح.", "The third star: 90% on the first try, no hints.")
                        else EM.t("النجمة الثانية: 70% من أول محاولة وبلا تلميح.", "The second star: 70% on the first try, no hints."),
                        style = L3.t.micro, color = c.ink3, align = TextAlign.Center,
                    )
                }
                // a fix round opened from the notebook belongs to no station
                val sub = if (!live || p["sid"] != null) EM.T(s) else if (fix) EM.t("جولة الإصلاح", "Fix round") else ""
                if (sub.isNotEmpty()) Tx(sub, style = L3.t.bodyS, color = c.ink2, align = TextAlign.Center)
            }
            val large = EM.st.fs >= 1.3f
            val toks: List<@Composable (Modifier) -> Unit> = listOf(
                { m -> RwTok(m, "target", 0, { "${count(correct, 0)}{c3|/$total}" }, EM.t("صحيحة", "correct")) },
                { m -> RwTok(m, "flame", 1, { count(first, 1) }, EM.t("من أول مرة", "first try")) },
                { m -> RwTok(m, "star", 2, { (if (xp > 0) "+" else "") + count(xp, 2) }, "XP") },
            )
            if (large) Column(Modifier.fillMaxWidth().padding(horizontal = Sp.gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) { toks.forEach { it(Modifier.fillMaxWidth()) } }
            else Row(Modifier.fillMaxWidth().padding(horizontal = Sp.gutter), horizontalArrangement = Arrangement.spacedBy(8.dp)) { toks.forEach { it(Modifier.weight(1f)) } }
            Column(Modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val today = if (live) EM.progress?.gemsToday ?: gems else 30
                if (!live || !fix) Gain("gems", 46.dp, "{num|${ltr("+" + count(gems, 3))}} ${EM.t("جواهر", "gems")}", EM.t("المجموع اليوم $today من 40 (الحد اليومي)", "Today $today of 40 (daily cap)"))
                if (l1 > l0) Card(Modifier.fillMaxWidth(), pad = PaddingValues(17.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Mg(l0, 32.dp)
                            Ic("arrow", Modifier.graphicsLayer { scaleX = if (EM.st.lang == "ar") 1f else -1f }, size = 18.dp, color = c.ink3, noflip = true)
                            Mg(l1, 32.dp)
                        }
                        Column(Modifier.weight(1f)) {
                            Tx(EM.t("ارتفع مستوى المهارة", "Skill level up"), style = cardTitle())
                            Tx("${EM.T(EM.MASTERY[l0])} $arrow ${EM.T(EM.MASTERY[l1])}", style = L3.t.micro, color = c.ink2)
                        }
                    }
                }
                if (!live && correct < total) Gain(
                    "hourglass", 44.dp, EM.t("مهارة للمراجعة", "A skill to review"),
                    (if (bac) EM.t("اختصار العوامل لا الحدود", "Cancel factors, not terms") else EM.t("الكسر غير المختزل", "Unreduced fractions")) + " · " + EM.t("بعد 3 أيام", "in 3 days"),
                )
                if (bac && r1 > r0) Gain("chart", 44.dp, "${EM.t("الجاهزية", "Readiness")} {num|${ltr("$r0%")}} $arrow {num|${ltr("$r1%")}}", EM.t("تقديرية", "Estimated"))
            }
        }
        Foot {
            Btn(EM.t("تابع المسار", "Continue the path"), kind = "pri", size = "lg", block = true) { EM.reset("home", emptyMap(), "down"); EM.askReminderOnce() }
            if (correct < total) Btn(EM.t("راجع أخطائي الآن", "Review my mistakes now"), kind = "txt", block = true) { EM.go("mistakes") }
        }
    }
}

/** .pl-rw > div: one reward token */
@Composable
private fun RwTok(modifier: Modifier, art: String, i: Int, v: @Composable () -> String, label: String) {
    val c = L3.c
    val sh = com.ahmadmol.enmath.l3.ui.r(20.dp)
    Column(
        modifier.pop(200 + listOf(0, 120, 240)[i], Mo.xl, Mo.spring2, from = .8f).e1hl(sh, c)
            .clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) { Ill(art, 46.dp) }
        Tx(ltr(v()), style = TextStyle(fontFamily = L3.f.display, fontWeight = FontWeight.W600, fontSize = L3.t.h2.fontSize, lineHeight = 1.15.em, fontFeatureSettings = "tnum"), align = TextAlign.Center, maxLines = 1)
        Tx(label, style = L3.t.micro.w(500).lh(1.55f), color = c.ink2, align = TextAlign.Center)
    }
}

/** b.t-label inline in a block: its line box is the body strut (16 × 1.55) */
@Composable
private fun cardTitle(): TextStyle = L3.t.label.w(600).copy(lineHeight = L3.t.sz(16f * 1.55f))

/** .card.pl-gain: art slot + label + micro line */
@Composable
private fun Gain(art: String, size: androidx.compose.ui.unit.Dp, title: String, sub: String) {
    val c = L3.c
    Card(Modifier.fillMaxWidth(), pad = PaddingValues(17.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { Ill(art, size) }
            Column(Modifier.weight(1f)) {
                Tx(title, style = cardTitle())
                Tx(sub, style = L3.t.micro, color = c.ink2)
            }
        }
    }
}

/** .pl-sum-rays: gold rays turning slowly behind the character */
@Composable
private fun Rays(modifier: Modifier) {
    val c = L3.c
    val bac = EM.isBac
    val inf = rememberInfiniteTransition(label = "rays")
    val rot = if (Mo.still || static) null else inf.animateFloat(0f, 360f, infiniteRepeatable(tween(if (bac) 120000 else 60000, easing = LinearEasing)), label = "rot")
    val ray = mix(c.gold, .26f)
    Canvas(modifier.requiredSize(360.dp).graphicsLayer { alpha = if (bac) .45f else 1f; compositingStrategy = CompositingStrategy.Offscreen }) {
        val o = Offset(size.width / 2, size.height / 2)
        val rr = size.width / 2
        rotate(rot?.value ?: 0f, o) {
            for (k in 0 until 16) {
                // repeating-conic-gradient from 0deg (12 o'clock, clockwise): 8° ray, 14.5° gap
                drawArc(ray, -90f + k * 22.5f, 8f, true, Offset(o.x - rr, o.y - rr), androidx.compose.ui.geometry.Size(2 * rr, 2 * rr))
            }
        }
        // mask: radial-gradient(closest-side, #000 22%, transparent 72%)
        drawCircle(Brush.radialGradient(0f to Color.Black, .22f to Color.Black, .72f to Color.Transparent, center = o, radius = rr), rr, o, blendMode = BlendMode.DstIn)
    }
}

/* ═══════════ resume a session (sheet over home) ═══════════ */

@Composable
private fun Resume() {
    val c = L3.c
    val s = findStation(if (EM.isBac) "b5" else "g7")
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(84.dp).heroGlow(c), contentAlignment = Alignment.Center) {
                Ill(pathArt(), 80.dp)
                MiniTile(s["kind"].str, 38.dp, Modifier.align(Alignment.BottomStart).offset(x = (-4).dp, y = 4.dp))
            }
            Column(Modifier.weight(1f)) {
                Overline(EM.t("لم تكتمل", "Unfinished"))
                Tx(EM.T(s), style = L3.t.h2)
            }
        }
        Tx(EM.t("توقفت عند السؤال 3 من 7 قبل ساعتين. إجاباتك السابقة محفوظة.", "You stopped at question 3 of 7 two hours ago. Your earlier answers are saved."), Modifier.padding(top = 16.dp), style = L3.t.bodyS, color = c.ink2)
        Row(Modifier.padding(top = 12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(7) { k -> SegI(if (k < 2) "done" else if (k == 2) "now" else "", Modifier.weight(1f), ringNow = true) }
            }
            Tx(ltr("3/7"), style = L3.t.num(L3.t.labelS.fontSize.value / EM.st.fs, 400, 1.3f).copy(fontSize = L3.t.labelS.fontSize), color = c.ink2)
        }
        Column(Modifier.padding(top = 24.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Btn(EM.t("تابع من السؤال 3", "Continue from question 3"), kind = "pri", size = "lg", block = true, icon = "play") { EM.go("lesson", p("sid" to s["id"].str)) }
            Btn(EM.t("ابدأ المحطة من جديد", "Restart the station"), kind = "txt", block = true) { EM.go("lesson", p("sid" to s["id"].str)) }
        }
    }
}
