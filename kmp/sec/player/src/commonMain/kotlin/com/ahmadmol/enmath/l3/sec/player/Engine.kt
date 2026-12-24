package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ahmadmol.enmath.l3.core.itemBase
import com.ahmadmol.enmath.l3.ex.Bank
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.Try
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ex.Answers
import com.ahmadmol.enmath.l3.ex.Items
import com.ahmadmol.enmath.l3.ex.QRes
import com.ahmadmol.enmath.l3.ex.QSt
import com.ahmadmol.enmath.l3.ex.QT

/* The station loop (EDU §4): try first → concept → faded example → practice → fix round → summary.
   Rules: hints unlock after the first attempt; 1st wrong explains what the answer means; 2nd wrong reveals and queues a twin;
   a right value in the wrong form is shown in the hint colour; invalid input never costs an attempt. */

internal typealias AE = Pair<String, String>

internal class TryOpt(val m: String? = null, val t: AE? = null, val ok: Boolean = false)

/** a station step: try | concept | example, or a question ([q] = item key, "" = chosen when its turn comes, [PlyOpts.pick]) */
internal class Step(
    val type: String? = null,
    val q: String? = null,
    val twin: Boolean = false,
    val text: AE? = null,
    val math: String? = null,
    val opts: List<TryOpt> = emptyList(),
    val fact: AE? = null,
    val fig: String? = null,
    /** the lesson's own idea and worked example; null = the site's */
    val idea: Idea? = null,
    val ex: Ex? = null,
) {
    /** the question again, with other numbers when it has a template */
    fun asTwin() = Step(type, q?.let { Bank.twin(it) }, true, text, math, opts, fact, fig, idea, ex)
}

/** [sid] = the path station being played (null: opened from elsewhere); [prior] = its answers from before it was closed: it goes on after them */
internal class PlyOpts(val noFix: Boolean = false, val sid: String? = null, val prior: List<Try> = emptyList(), val pick: ((List<Try>) -> String?)? = null, val onDone: ((Ply) -> Unit)? = null)

/** the feedback sheet on screen */
internal class Fb(val kind: String, val why: String, val first: Boolean, val final: Boolean, val key: Int, val auto: Boolean)

/** the player's session (playerMount's S + the DOM state it kept) */
internal class Ply(steps0: List<Step>, val o: PlyOpts = PlyOpts()) {
    val stage = EM.st.stage
    val steps = mutableStateListOf<Step>().apply { addAll(steps0) }
    val segs = mutableStateListOf<String>().apply { repeat(steps0.size) { add("todo") } }
    var i by mutableIntStateOf(0)
    val res = mutableListOf<String>()
    /** the answered questions, for the student's log */
    val tries = mutableListOf<Try>()
    /** the last wrong answer to the current question */
    private var wrong: String? = null
    var combo by mutableIntStateOf(0)
    var att by mutableIntStateOf(0)
    var hints by mutableIntStateOf(0)
    var locked by mutableStateOf(false)
    val queue = mutableListOf<Step>()
    var first by mutableIntStateOf(0)
    /** the step drawn on the stage (stays on the last one while the summary opens) */
    var vi by mutableIntStateOf(0)

    /** bumps on every fresh draw of the stage (next step, try again) */
    var view by mutableIntStateOf(0)
    /** 0 = a new step (scroll to top), 1 = redraw of the same question */
    var redraw by mutableStateOf(false)
    var hintOn by mutableStateOf(false)
    var qs by mutableStateOf<QSt?>(null)
    var inl by mutableStateOf<String?>(null)
    var fb by mutableStateOf<Fb?>(null)
    var whyOpen by mutableStateOf(false)
    /** the companion's peek (flashCmp): bumps per peek */
    var flash by mutableIntStateOf(0)
    /** bumps on a hint the student asked for (the new hint is brought into view) */
    var revealed by mutableIntStateOf(0)
    private var seq = 0
    /** the sheet opened without a tap (the gallery's demo states): the prototype's programmatic focus then shows its ring */
    private var autoing = false

    /* step-local state */
    var tryPick by mutableStateOf<Int?>(null)
    var num by mutableIntStateOf(12)
    var den by mutableIntStateOf(18)
    var bx by mutableStateOf(3f)
    var shown by mutableIntStateOf(1)
    val exMarks = mutableStateMapOf<Int, String>()
    var exDone by mutableStateOf(false)

    val cur: Step? get() = steps.getOrNull(vi)
    fun itemOf(s: Step): J = Items.get(stage, s.q ?: "")
    val item: J? get() = cur?.takeIf { it.type == null }?.let { itemOf(it) }
    val keypad: Boolean get() = item?.let { QT[it["type"].str]?.keypad } == true

    init { if (o.prior.isNotEmpty()) resume(); begin() }

    /** puts the earlier answers back: their segments, the mistakes waiting for a twin, and the first question not answered yet */
    private fun resume() {
        val main = o.prior.filter { !it.twin }
        // the questions already asked take the places left open for them
        steps.indices.filter { steps[it].q == "" }.zip(main).forEach { (k, t) -> steps[k] = Step(q = t.item) }
        main.forEach { t ->
            val k = steps.indexOfFirst { it.type == null && it.q == t.item }
            if (k < 0) return@forEach
            for (j in i until k) segs[j] = "done"  // the lesson's own steps before it
            segs[k] = if (t.result == "ok") "done" else "fix"
            i = k + 1
            if (t.result != "ok" && o.prior.none { it.twin && itemBase(it.item) == itemBase(t.item) }) queue += steps[k]
        }
        res += o.prior.map { it.result }; first = o.prior.count { it.first }
        // everything was answered: only the fix round is left
        if (i >= steps.size) { val tw = queue.map { it.asTwin() }; queue.clear(); steps.addAll(tw); repeat(tw.size) { segs.add("todo") } }
        if (i >= steps.size) { i = 0; res.clear(); first = 0; segs.indices.forEach { segs[it] = "todo" } }  // nothing left: play it again
    }

    /** draw the current step afresh (next() without the bookkeeping) */
    private fun begin() {
        if (steps[i].q == "") o.pick?.invoke(o.prior + tries)?.let { steps[i] = Step(q = it) }
        vi = i
        fb = null; inl = null
        tryPick = null; num = 12; den = 18; bx = 3f; shown = 1; exMarks.clear(); exDone = false
        hintOn = false
        if (cur?.type == null) newQ()
        redraw = false
        view++
    }

    private fun newQ() {
        val it = item ?: return
        qs = QSt(it)
        hintOn = !(att < 1 && hints == 0)
    }

    fun next() {
        att = 0; hints = 0; locked = false; wrong = null
        if (i >= steps.size) { finish(); return }
        begin()
    }

    fun finish() {
        val done = o.onDone
        if (done != null) { done(this); return }
        // what the earlier sittings earned is already in the log
        val xp = 10 + (first - o.prior.count { it.first }).coerceAtLeast(0) * 5
        val before = EM.me()["readiness"].int
        val old = EM.progress
        // null without a saved log: the summary then shows the site's sample gains
        val s = EM.finish("station", tries, xp, gems = if (o.sid?.let { findStation(it)["kind"].str } == "PRACTICE") 5 else 10, sid = o.sid)
        val lesson = s?.tries?.firstOrNull()?.lesson
        EM.go(
            "station-summary",
            p("correct" to res.count { it == "ok" }, "total" to res.size, "first" to first, "xp" to xp, "fixed" to queue.size) + if (s == null) emptyMap() else p(
                "sid" to s.sid, "gems" to s.gems, "l0" to (lesson?.let { old?.mastery(it) } ?: 0), "l1" to (lesson?.let { EM.progress?.mastery(it) } ?: 0),
                "r0" to before, "r1" to EM.me()["readiness"].int,
            ) + (s?.let { runStars(it) }?.let { p("stars" to it) } ?: emptyMap()),
            replace = true, anim = "up",
        )
    }

    /** the stars of this run, with the part it was left in; null = it belongs to no station */
    private fun runStars(s: com.ahmadmol.enmath.l3.core.Session): Int? = s.sid?.let { sid ->
        val own = (EM.progress?.answers(sid) ?: s.tries).filter { !it.twin }
        com.ahmadmol.enmath.l3.core.Progress.starsOf(com.ahmadmol.enmath.l3.core.Progress.share(own.count { it.first && !it.hinted }, own.size))
    }

    /** closed before the end: the answers given so far count, the station does not. After the last answer it is finished: true = the summary opened */
    fun leave(xp: Int = tries.count { it.first } * 5): Boolean {
        if (tries.isEmpty()) return false
        if (o.sid != null && queue.isEmpty() && i == steps.lastIndex && segs[i] != "todo") { finish(); return true }
        EM.finish("left", tries, xp, sid = o.sid)
        return false
    }

    private fun log(result: String, first: Boolean = false) {
        val st = steps[i]
        tries += Try(st.q ?: return, result, first, hinted = hints > 0, twin = st.twin, mine = if (result == "ok") null else wrong)
    }

    /** leave a try / concept / example step */
    fun advance() { segs[i] = "done"; i++; next() }

    fun doCheck() {
        if (locked) return
        val s = qs ?: return
        val it = item ?: return
        val h = QT[it["type"].str] ?: return
        if (!s.ready) return
        val r = h.check(it, s)
        inl = null
        if (r.v == "invalid") { inl = r.why ?: ""; return }
        locked = true
        val helped = hints >= 4
        when (r.v) {
            "ok" -> {
                val f = att == 0 && !helped
                if (f) { first++; combo++ } else combo = 0
                res += if (helped) "help" else "ok"; log(res.last(), f); segs[i] = if (helped) "fix" else "done"
                s.final = false; s.res = r
                if (helped) queue += steps[i]
                feedback("ok", r, f, false)
            }
            "form" -> { s.final = false; s.res = r; feedback("form", r, false, false) }
            else -> {
                att++; combo = 0
                wrong = Answers.of(it, s) ?: wrong
                val fin = att >= 2
                s.final = fin; s.res = r
                if (fin) { res += "bad"; log("bad"); segs[i] = "fix"; queue += steps[i] }
                feedback("bad", r, false, fin)
            }
        }
    }

    fun feedback(kind: String, r: QRes, first: Boolean, final: Boolean) {
        val it = item
        val why = if (kind == "ok") r.why.orEmpty() else r.why?.takeIf { w -> w.isNotEmpty() } ?: it?.let { j -> EM.T(j["whyBad"]) }.orEmpty()
        whyOpen = false
        fb = Fb(kind, html(why), first, final, ++seq, autoing)
        if (kind == "ok" && first) EM.buzz(12)
    }

    /** «تابع» on the sheet */
    fun fbNext() {
        i++
        if (i >= steps.size && queue.isNotEmpty() && !o.noFix) {
            val tw = queue.map { it.asTwin() }; queue.clear()
            steps.addAll(tw); repeat(tw.size) { segs.add("todo") }
        }
        next()
    }

    /** «حاول مجددًا» on the sheet: the question is drawn again, hints stay */
    fun fbRetry() {
        fb = null; locked = false; inl = null
        qs?.let { it.frozen = false; it.reset() } ?: newQ()
        hintOn = true
        redraw = true
        view++
    }

    /** the hint button */
    fun hint(onDialog: (reveal: () -> Unit) -> Unit) {
        if (item == null || hints >= 4) return
        if (hints == 3) onDialog { reveal() } else reveal()
    }

    private fun reveal() {
        hints++
        if (hints >= 4) hintOn = false
        if (full()) flash++
        revealed++
    }

    /** the gallery's demo states: answer automatically to show correct / wrong / hint */
    fun auto(state: String) { autoing = true; try { auto0(state) } finally { autoing = false } }

    private fun auto0(state: String) {
        val it = item ?: return
        val s = qs ?: return
        if (state == "hint") { att = 1; hints = 2; hintOn = true; return }
        val t = it["type"].str
        val correct = state == "correct"
        // the site answers by itself only choice, strategy and input (g9 3/8 or 375/100, BAC 4 or 0)
        if (t == "choice" || t == "strategy" || t == "input") {
            if (QT[t]?.demo(it, s, correct) == true) doCheck()
            return
        }
        // generic: show the sheet with the item's text (the answer area stays as drawn, locked)
        locked = true; s.frozen = true
        val why = if (correct) null else listOf("whyBad", "whyLine", "whyTf").map { k -> it[k] }.firstOrNull { j -> !j.isNull }?.let { j -> EM.T(j) }
        feedback(if (correct) "ok" else "bad", QRes(if (correct) "ok" else "bad", why), correct, false)
    }
}
