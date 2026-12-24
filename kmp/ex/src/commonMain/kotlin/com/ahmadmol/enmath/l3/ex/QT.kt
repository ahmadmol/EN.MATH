package com.ahmadmol.enmath.l3.ex

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.math.MField

/*
 * The 18 question types of js/exercises.js (EM.QT) and the reference items (EM.items).
 * Handler contract (from the JS): render(q) + mount → Render(q, s); value(el) → s.value; check(q, v) → QRes; show(el, q, v, res, final) → Render
 * draws the feedback when s.res != null (and the full solution when s.final). api.ready(bool) → s.ready (enables «تحقّق»).
 *
 * The player owns the flow, as in js/screens/player.js drawQ/doCheck:
 *   val s = QSt(q); QT[q["type"].str]!!.Render(q, s)            // the answer area (.pl-ans), full width inside the q-area gutter
 *   on «تحقّق» (enabled by s.ready): val r = h.check(q, s)
 *     r.v == "invalid" → show r.why inline, keep answering (s.res stays null)
 *     else             → s.final = (r.v == "bad" && attempts >= 2); s.res = r   // Render now draws the feedback / solution
 *   «حاول مجددًا» → s.reset()  (the JS re-renders the answer area from scratch)
 * Input questions (h.keypad) type into s.field: the player draws Keypad(s.field, tabs = QT.tabs(q), onEnter = check).
 */

/** a check result: v = ok | bad | form (right idea, wrong form) | invalid; why = the reason shown (already in the current language) */
class QRes(val v: String, val why: String? = null)

/** the live state of one question on screen */
/**
 * The min-height of an input question's maths field: `.q-area .mfield` is 68; a frame may set its own
 * (the player's `.pl-q.kp .mfield { min-height: 60px }`). null = 68.
 */
val LocalQFieldMin = androidx.compose.runtime.compositionLocalOf<androidx.compose.ui.unit.Dp?> { null }

class QSt(val q: J) {
    /** the student's answer, in the shape the type keeps it (null while incomplete) */
    var value by mutableStateOf<Any?>(null)
    /** «تحقّق» enabled */
    var ready by mutableStateOf(false)
    /** the result being shown (null while answering) */
    var res by mutableStateOf<QRes?>(null)
    /** the last attempt: show the full solution */
    var final by mutableStateOf(false)
    /** the runner locks every answer area (an exam after submit), without a result */
    var frozen by mutableStateOf(false)
    /** inputs locked */
    val locked get() = res != null || frozen
    /** free per-type scratch values (the handlers keep their observable UI state here) */
    val scratch = HashMap<String, Any?>()

    /** bumps on [reset]: the answer area redraws from scratch */
    var gen by mutableIntStateOf(0)
        private set

    private var mf: MField? = null
    /** the maths field of an input question (EM.mfield): the answer area shows it, the player's Keypad types into it */
    val field: MField
        get() = mf ?: MField(q["ph"].let { if (it.isNull) null else EM.T(it) }).also { f ->
            mf = f
            q["prefill"].list.takeIf { it.isNotEmpty() }?.let { keys -> f.set(keys.map { it.str }) }
        }
    internal val fieldOrNull: MField? get() = mf

    /** a fresh attempt at the same question («حاول مجددًا» re-renders the answer area in the JS) */
    fun reset() {
        value = null; ready = false; res = null; final = false
        scratch.clear(); mf = null
        gen++
    }
}

interface QType {
    @Composable fun Render(q: J, s: QSt)
    fun check(q: J, s: QSt): QRes
    /** the type answers on the maths keypad (QT.input.keypad) */
    val keypad: Boolean get() = false
    /**
     * the gallery's demo answer (player.js S.auto): puts a right ([correct]) or a typical wrong answer into [s] and makes it ready.
     * Returns false when the type has none. The site itself only auto-answers choice, strategy and input.
     */
    fun demo(q: J, s: QSt, correct: Boolean): Boolean = false
}

object QT {
    val handlers = LinkedHashMap<String, QType>()
    operator fun get(type: String): QType? = handlers[type]

    /** multipart: open part [i] (api.goPart, the fix round) */
    fun goPart(s: QSt, i: Int) { s.ui("multi") { MultiUi() }.cur = i }

    /** the keypad tabs of an input question (q.tabs || ['123']) */
    fun tabs(q: J): List<String> = q["tabs"].list.map { it.str }.ifEmpty { listOf("123") }

    init {
        handlers["choice"] = QChoice
        handlers["strategy"] = QStrategy
        handlers["tf"] = QTf
        handlers["input"] = QInput
        handlers["blanks"] = QBlanks
        handlers["order"] = QOrder
        handlers["match"] = QMatch
        handlers["finderr"] = QFindErr
        handlers["categorize"] = QCategorize
        handlers["numline"] = QNumLine
        handlers["plot"] = QPlot
        handlers["graph"] = QGraph
        handlers["fraction"] = QFraction
        handlers["balance"] = QBalance
        handlers["steps"] = QSteps
        handlers["construct"] = QConstruct
        handlers["table"] = QTable
        handlers["multi"] = QMulti
    }
}

/** EM.items: items[stage][key] (falls back to g9), items.ar = the {ar, en} helper */
object Items {
    fun get(stage: String, key: String): J =
        if (key.startsWith(Drafts.KEY)) Drafts.item(key)
        else if (key.startsWith(Bank.KEY)) Bank.item(key)
        else ItemBank.root[stage][key].takeUnless { it.isNull } ?: ItemBank.root["g9"][key]
    /** the item keys of a stage, in the order of EM.items */
    fun keys(stage: String): List<String> = ItemBank.root[stage].keys
    /** EM.items.ar: a bilingual node */
    fun ar(ar: String, en: String): J = J.of(linkedMapOf("ar" to ar, "en" to en))
}

/** registers the 18 «ex-*» showcase screens (sec "ex") — the player module registers them (js/screens/player.js TYPES) */
fun registerEx() {}
