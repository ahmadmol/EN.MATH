package com.ahmadmol.enmath.l3.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Screen parameters: the prototype passes small JSON objects ({u:1, n:2}). */
typealias P = Map<String, Any?>

fun P.str(k: String, d: String = ""): String = this[k]?.toString() ?: d
fun P.int(k: String, d: Int = 0): Int = when (val v = this[k]) { is Number -> v.toInt(); is String -> v.toIntOrNull() ?: d; else -> d }
fun P.dbl(k: String, d: Double = 0.0): Double = when (val v = this[k]) { is Number -> v.toDouble(); is String -> v.toDoubleOrNull() ?: d; else -> d }
fun P.bool(k: String, d: Boolean = false): Boolean = when (val v = this[k]) { is Boolean -> v; null -> d; else -> v.toString() == "true" }
fun p(vararg kv: Pair<String, Any?>): P = mapOf(*kv)

/** EM.st: the prototype's session state (stage, theme, language, text size, motion, demo state, the student's choices). */
class St {
    var stage by mutableStateOf("g9")
    var theme by mutableStateOf("light")
    var lang by mutableStateOf("ar")
    var fs by mutableStateOf(1f)
    var motion by mutableStateOf("full")
    /** the demo state of the current screen (default, loading, empty, error, success, locked, …) */
    var state by mutableStateOf("default")
    /** render for visual QA: no motion, no randomness */
    var static by mutableStateOf(false)
    val presence = mutableStateMapOf("g9" to "full", "bac" to "quiet")
    val avatar = mutableStateMapOf("g9" to "g9f", "bac" to "bacm")
    val gems = mutableStateMapOf("g9" to 120, "bac" to 85)
    val owned = mutableStateMapOf(
        "g9" to listOf("nuqta", "zawiya", "najma", "mint", "indigo", "pin"),
        "bac" to listOf("nuqta", "zawiya", "najma", "mint", "indigo", "glasses"),
    )
    var sound by mutableStateOf(true)
    var haptics by mutableStateOf(true)
    var reminder by mutableStateOf("17:30")
    /* the student's own choices, saved on the device (specs/profile-persistence.md) */
    /** the name typed in onboarding; null = none (a demo profile, and static renders, show the demo name) */
    var name by mutableStateOf<String?>(null)
    /** onboarding was finished: a relaunch goes from the splash to Home */
    var onboarded by mutableStateOf(false)
    /** daily goal in minutes, per stage */
    val goal = mutableStateMapOf("g9" to 10, "bac" to 25)
    var examM by mutableIntStateOf(4)
    var examD by mutableIntStateOf(20)
    var examUnknown by mutableStateOf(false)
    var remind by mutableStateOf(true)
    /** screen-local values that the prototype keeps on EM.st (e.g. picks made in entry); any screen may use it */
    val extra = mutableStateMapOf<String, Any?>()
}

/** What a screen renders with: the demo state and the stage. */
class Ctx(val state: String, val stage: String) {
    val bac get() = stage == "bac"
}

/** A registered screen (EM.reg). [render] draws the whole screen (top bar, body, foot); the host adds the bottom nav when [nav]. */
class ScreenDef(
    val id: String,
    val sec: String,
    val ar: String,
    val en: String? = null,
    val stages: List<String> = listOf("g9", "bac"),
    val states: List<String> = listOf("default"),
    val nav: Boolean = false,
    val tab: String? = null,
    /** opens from below, closes downward */
    val modal: Boolean = false,
    /** a bottom sheet over [base] */
    val overlay: Boolean = false,
    val base: String? = null,
    /** screen to show instead when this one does not exist for the current stage */
    val alt: String? = null,
    /** status-bar content is light (screen is dark) */
    val dark: () -> Boolean = { false },
    /** extra class of the prototype screen: pg-imm, gm-play, player, pg-calm */
    val cls: String? = null,
    /** when false, the host draws the standard skeleton / error page for the loading / error states */
    val ownLoading: Boolean = false,
    val ownError: Boolean = false,
    val render: @Composable (p: P, c: Ctx) -> Unit,
)

class Entry(val id: String, val p: P, val key: Int)

/** A dialog action (EM.dialog actions). */
class DlgAction(val label: String, val kind: String = "txt", val go: String? = null, val p: P = emptyMap(), val act: (() -> Unit)? = null)

sealed class Overlay(val key: Int) {
    class Sheet(key: Int, val def: ScreenDef?, val p: P, val content: (@Composable () -> Unit)?, val onClose: (() -> Unit)?) : Overlay(key)
    class Dialog(
        key: Int, val title: String, val body: String? = null, val icon: String? = null, val tone: String? = null,
        val actions: List<DlgAction>, val modal: Boolean = false, val extra: (@Composable () -> Unit)? = null,
    ) : Overlay(key)
}

class Toast(val key: Int, val msg: String, val icon: String? = null, val actionLabel: String? = null, val action: (() -> Unit)? = null, val ms: Int = 2600)

/**
 * The prototype runtime (js/core.js) for Compose: state, i18n, the screen registry, the router with direction-aware
 * transitions, overlays (sheet, dialog, toast). Screens call it the way the HTML screens did: EM.t(ar, en), EM.go(id, p), EM.back().
 */
object EM {
    val st = St()

    /* ── persistence (specs/profile-persistence.md) ── */
    /** local storage, injected by the app's composition root; null on desktop renders: nothing is read or written */
    var store: Store? = null

    /** test builds only: show the Grade 9 draft question bank (not reviewed, never for students). The app sets it from the debuggable flag. */
    var drafts = false

    /** the student's name: the one they typed, else the demo student's */
    fun name(): String = st.name?.takeIf { it.isNotBlank() } ?: T(me()["name"])

    /** what is saved now: plain copies, so two snapshots compare by value */
    fun saved(): Saved = with(st) {
        Saved(
            onboarded = onboarded, name = name, stage = stage, avatar = avatar.toMap(), gems = gems.toMap(), owned = owned.toMap(),
            goal = goal.toMap(), examMonth = examM, examDay = examD, examUnknown = examUnknown, remind = remind, remindAt = reminder,
            theme = theme, lang = lang, textScale = fs, motion = motion, sound = sound, haptics = haptics,
        )
    }

    /** puts saved choices back, before the first screen is drawn */
    fun restore(s: Saved) = with(st) {
        onboarded = s.onboarded; name = s.name; stage = s.stage
        avatar.putAll(s.avatar); gems.putAll(s.gems); owned.putAll(s.owned); goal.putAll(s.goal)
        examM = s.examMonth; examD = s.examDay; examUnknown = s.examUnknown; remind = s.remind; reminder = s.remindAt
        theme = s.theme; lang = s.lang; fs = s.textScale; motion = s.motion; sound = s.sound; haptics = s.haptics
    }
    val screens = LinkedHashMap<String, ScreenDef>()
    val order = mutableListOf<String>()
    val SEC = linkedMapOf(
        "entry" to ("البداية" to "Entry"), "home" to ("الرئيسية" to "Home"), "learn" to ("المنهج" to "Curriculum"),
        "player" to ("المحطة" to "Lesson player"), "ex" to ("أنواع التمارين" to "Exercise types"), "tools" to ("الأدوات" to "Tools"),
        "assess" to ("الاختبارات" to "Assessment"), "review" to ("المراجعة" to "Review"), "plan" to ("الخطة والتركيز" to "Plan & focus"),
        "progress" to ("التقدم والمكافآت" to "Progress & rewards"), "games" to ("الألعاب" to "Games"), "me" to ("أنا والإعدادات" to "Me & settings"),
        "system" to ("حالات النظام" to "System states"),
    )
    val TABS = mapOf("home" to "home", "learn" to "cur", "tools" to "tools", "me" to "me")
    val MASTERY = listOf("لم تبدأ" to "Not started", "بداية" to "Attempted", "مألوفة" to "Familiar", "ثابتة" to "Proficient", "متقنة" to "Mastered")

    /* ── i18n & formatting ── */
    fun t(ar: String, en: String? = null): String = if (st.lang == "ar") ar else en ?: ar
    fun T(o: Pair<String, String>?): String = if (o == null) "" else t(o.first, o.second)
    fun T(o: J?): String = if (o == null || o.isNull) "" else if (o.isStr) o.str else t(o["ar"].str, o["en"].strOrNull)
    val isBac get() = st.stage == "bac"
    fun <T> by(g9: T, bac: T): T = if (st.stage == "bac") bac else g9
    /** the reference student of the current stage (EM.me()) */
    fun me(): J = D["students"][st.stage]
    /** sign with a true minus: +3, −2 */
    fun sgn(v: Number, unit: String = ""): String {
        val d = v.toDouble()
        val a = kotlin.math.abs(d)
        val s = if (a == kotlin.math.floor(a)) a.toLong().toString() else a.toString()
        // <span dir="ltr">: an isolated left-to-right run, so "+6%" never flips inside Arabic text
        return "\u2066" + (if (d > 0) "+" else if (d < 0) "−" else "") + s + unit + "\u2069"
    }

    /* ── registry ── */
    fun reg(def: ScreenDef) { if (def.id !in screens) order.add(def.id); screens[def.id] = def }
    fun def(id: String) = screens[id]

    /* ── router ── */
    private var keySeq = 0
    private fun nextKey() = ++keySeq
    var stack by mutableStateOf(listOf<Entry>())
        private set
    /** transition of the last navigation: none, fwd, back, tab, up, down */
    var anim by mutableStateOf("none")
        private set
    /** bumps to force a redraw of the current screen (EM.refresh) */
    var tick by mutableIntStateOf(0)
        private set
    val overlays = mutableStateListOf<Overlay>()
    /** the system back gesture of a screen that must not just leave (a quiz, a lesson): entry key → handler (ui.BackGuard) */
    val backGuards = mutableMapOf<Int, () -> Unit>()

    /** the last value each named counter showed: a counter counts up only when its value changed since the last visit */
    private val counted = mutableMapOf<String, Int>()
    fun countFresh(id: String, to: Int): Boolean = counted.put(id, to) != to
    var toast by mutableStateOf<Toast?>(null)
        private set
    /** confetti bursts: each new value plays one */
    var confettiTick by mutableIntStateOf(0)
        private set

    fun cur(): Entry = stack.last()
    fun ctx(): Ctx = Ctx(st.state, st.stage)

    private fun rootFor(def: ScreenDef): List<Entry> {
        val tab = def.tab ?: return emptyList()
        return if (TABS[tab] == def.id) emptyList() else listOf(Entry(TABS.getValue(tab), emptyMap(), nextKey()))
    }

    /** the screen actually drawn for an entry: honours stage availability (def.alt, else home) */
    fun resolve(e: Entry): ScreenDef {
        val d = screens[e.id]
        if (d != null && st.stage in d.stages) return d
        val alt = d?.alt?.let { screens[it] }
        return alt ?: screens["home"] ?: PLACEHOLDER
    }

    /** drawn when a screen of another module is not registered (visual QA of one section) */
    private val PLACEHOLDER = ScreenDef("placeholder", "home", "—", nav = false) { _, _ -> }

    fun reqDef(id: String): ScreenDef {
        return screens[id] ?: PLACEHOLDER
    }

    fun boot(start: String = "splash", p: P = emptyMap(), state: String = "default") {
        overlays.clear(); toast = null
        val def = screens[start]
        val s0 = state
        stack = if (def == null) listOf(Entry("home", emptyMap(), nextKey())) else {
            if (def.overlay) {
                listOf(Entry(def.base ?: "home", emptyMap(), nextKey())).also { overlays.add(Overlay.Sheet(nextKey(), def, p, null, null)) }
            } else rootFor(def) + Entry(start, p, nextKey())
        }
        st.state = s0
        anim = "none"
    }

    fun go(id: String, p: P = emptyMap(), replace: Boolean = false, anim: String? = null, page: Boolean = false) {
        val def = screens[id] ?: return
        if (def.overlay && stack.isNotEmpty() && !page) { open(id, p); return }
        closeAll()
        // single top: a second tap on the same card does not stack the same screen twice (kmp-ai-kit, docs/architecture.md)
        if (!replace && stack.lastOrNull()?.let { it.id == id && it.p == p } == true) return
        st.state = "default"
        val e = Entry(id, p, nextKey())
        stack = if (replace && stack.isNotEmpty()) stack.dropLast(1) + e else stack + e
        this.anim = anim ?: if (def.modal) "up" else "fwd"
    }

    fun back() {
        if (closeTop()) return
        if (stack.size <= 1) {
            if (stack.isEmpty() || cur().id != "home") { stack = listOf(Entry("home", emptyMap(), nextKey())); anim = "tab"; st.state = "default" }
            return
        }
        val leaving = screens[cur().id]
        stack = stack.dropLast(1)
        st.state = "default"
        anim = if (leaving?.modal == true) "down" else "back"
    }

    fun tab(k: String) {
        closeAll(); st.state = "default"
        stack = listOf(Entry(TABS.getValue(k), emptyMap(), nextKey()))
        anim = "tab"
    }

    fun reset(id: String, p: P = emptyMap(), anim: String = "tab") {
        closeAll()
        val def = screens[id]
        stack = if (def != null) rootFor(def) + Entry(id, p, nextKey()) else listOf(Entry("home", emptyMap(), nextKey()))
        this.anim = anim
    }

    fun refresh() { tick++ }

    /** EM.set: change session state; the UI follows (Compose observes it) */
    fun set(block: St.() -> Unit) { st.block() }

    /* ── overlays ── */
    /** open a registered overlay screen (sheet) on top of the current screen */
    fun open(id: String, p: P = emptyMap()) {
        val def = screens[id] ?: return
        val top = overlays.lastOrNull()
        if (top is Overlay.Sheet && top.def?.id == id && top.p == p) return  // a double tap opens one sheet
        overlays.add(Overlay.Sheet(nextKey(), def, p, null, null))
    }

    /** a free-form sheet */
    fun sheet(onClose: (() -> Unit)? = null, content: @Composable () -> Unit) {
        overlays.add(Overlay.Sheet(nextKey(), null, emptyMap(), content, onClose))
    }

    fun dialog(
        title: String, body: String? = null, icon: String? = null, tone: String? = null,
        actions: List<DlgAction> = listOf(DlgAction(t("حسنًا", "OK"), "pri")), modal: Boolean = false,
        extra: (@Composable () -> Unit)? = null,
    ) {
        val top = overlays.lastOrNull()
        if (top is Overlay.Dialog && top.title == title && top.body == body) return  // a double tap opens one dialog
        overlays.add(Overlay.Dialog(nextKey(), title, body, icon, tone, actions, modal, extra))
    }

    /** run a dialog action: close, then act or navigate */
    fun dialogAct(o: Overlay.Dialog, a: DlgAction) {
        closeTop(o)
        a.act?.invoke()
        a.go?.let { go(it, a.p) }
    }

    fun closeTop(o: Overlay? = null): Boolean {
        val ov = o ?: overlays.lastOrNull() ?: return false
        if (!overlays.remove(ov)) return false
        if (ov is Overlay.Sheet) ov.onClose?.invoke()
        return true
    }

    fun closeAll() { overlays.clear() }

    fun toast(msg: String, icon: String? = null, actionLabel: String? = null, ms: Int = 2600, action: (() -> Unit)? = null) {
        toast = Toast(nextKey(), msg, icon, actionLabel, action, ms)
    }

    fun dismissToast(t: Toast) { if (toast === t) toast = null }

    /** EM.acts.soon */
    fun soon(msg: String? = null) = toast(msg ?: t("هذه الميزة في الإصدار التالي", "Comes in the next version"), icon = "info")

    /** EM.acts.retry */
    fun retry() { st.state = "default"; refresh() }

    fun confetti() { if (st.motion != "reduced" && !st.static) confettiTick++ }

    /** haptic tick (EM.buzz); wired by the platform */
    var buzzer: (Int) -> Unit = {}
    fun buzz(ms: Int) { if (st.haptics) buzzer(ms) }
}
