package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ex.Items
import com.ahmadmol.enmath.l3.ex.QRes
import com.ahmadmol.enmath.l3.ex.QSt
import com.ahmadmol.enmath.l3.ex.QT

/* The station loop (EDU §4): try first → concept → faded example → practice → fix round → summary.
   Rules: hints unlock after the first attempt; 1st wrong explains what the answer means; 2nd wrong reveals and queues a twin;
   a right value in the wrong form is shown in the hint colour; invalid input never costs an attempt. */

internal typealias AE = Pair<String, String>

internal class TryOpt(val m: String? = null, val t: AE? = null, val ok: Boolean = false)

/** a station step: try | concept | example, or a question ([q] = item key) */
internal class Step(
    val type: String? = null,
    val q: String? = null,
    val twin: Boolean = false,
    val text: AE? = null,
    val math: String? = null,
    val opts: List<TryOpt> = emptyList(),
    val fact: AE? = null,
    val fig: String? = null,
) {
    fun asTwin() = Step(type, q, true, text, math, opts, fact, fig)
}

internal class PlyOpts(val noFix: Boolean = false, val onDone: ((Ply) -> Unit)? = null)

/** the feedback sheet on screen */
internal class Fb(val kind: String, val why: String, val first: Boolean, val final: Boolean, val key: Int, val auto: Boolean)

/** the player's session (playerMount's S + the DOM state it kept) */
internal class Ply(steps0: List<Step>, val o: PlyOpts = PlyOpts()) {
    val stage = EM.st.stage
    val steps = mutableStateListOf<Step>().apply { addAll(steps0) }
    val segs = mutableStateListOf<String>().apply { repeat(steps0.size) { add("todo") } }
    var i by mutableIntStateOf(0)
    val res = mutableListOf<String>()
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

    init { begin() }

    /** draw the current step afresh (next() without the bookkeeping) */
    private fun begin() {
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
        att = 0; hints = 0; locked = false
        if (i >= steps.size) { finish(); return }
        begin()
    }

    fun finish() {
        val done = o.onDone
        if (done != null) { done(this); return }
        EM.go(
            "station-summary",
            p("correct" to res.count { it == "ok" }, "total" to res.size, "first" to first, "xp" to 10 + first * 5, "fixed" to queue.size),
            replace = true, anim = "up",
        )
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
                res += if (helped) "help" else "ok"; segs[i] = if (helped) "fix" else "done"
                s.final = false; s.res = r
                if (helped) queue += steps[i]
                feedback("ok", r, f, false)
            }
            "form" -> { s.final = false; s.res = r; feedback("form", r, false, false) }
            else -> {
                att++; combo = 0
                val fin = att >= 2
                s.final = fin; s.res = r
                if (fin) { res += "bad"; segs[i] = "fix"; queue += steps[i] }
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
