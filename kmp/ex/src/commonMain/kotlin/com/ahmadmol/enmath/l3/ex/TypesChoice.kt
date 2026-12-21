package com.ahmadmol.enmath.l3.ex

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.math.MFieldView
import com.ahmadmol.enmath.l3.math.equiv
import com.ahmadmol.enmath.l3.math.evalLin
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import com.ahmadmol.enmath.l3.ui.toneColors
import kotlinx.coroutines.delay

/* ═══ 1 · choice (single): distractors are misconceptions; a right value in the wrong form is "form", not wrong ═══ */
internal object QChoice : QType {
    @Composable
    override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val opts = q["opts"].list
        val v = s.value as? Int
        val res = s.res
        val g2 = q["grid"].bool
        fun stOf(i: Int): String {
            if (res == null) return ""
            if (i == v) return when (res.v) { "ok" -> "ok"; "form" -> "form"; else -> "bad" }
            return if (res.v == "ok" || s.final) (if (opts[i]["ok"].bool) "ok" else "dim") else ""
        }
        val fx = res?.takeIf { it.v != "form" }?.v
        val m = Modifier.pulse(if (fx == "ok") fx else null).shake(if (fx == "bad") fx else null)
        val cell: @Composable (Int, Modifier) -> Unit = { i, cm ->
            val st = stOf(i)
            Opt(cm, st = st, on = v == i, minH = if (g2) (if (isBac) 58.dp else 64.dp) else (if (isBac) 52.dp else 58.dp), mark = null, enabled = !s.locked, onClick = { pick(s, i) }) {
                KeyCap(i, st, v == i)
                Box(Modifier.weight(1f)) { TxO(opts[i], rem(1.3f)) }
            }
        }
        OptsGrid(opts.size, m, cols = if (g2 && !fsLarge) 2 else 1, cell = cell)
    }

    fun pick(s: QSt, i: Int) { if (s.locked) return; s.value = i; s.ready = true }

    override fun check(q: J, s: QSt): QRes {
        val v = s.value as? Int ?: return QRes("invalid")
        val o = q["opts"][v]
        return QRes(if (o["ok"].bool) "ok" else if (o["form"].bool) "form" else "bad", s.why(o["why"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val k = q["opts"].list.indexOfFirst { if (correct) it["ok"].bool else !it["ok"].bool && !it["form"].bool }
        if (k < 0) return false
        s.value = k; s.ready = true; return true
    }
}

/* ═══ 16 · choose strategy: a choice whose options are methods ═══ */
internal object QStrategy : QType {
    private val TONES = listOf("", "acc", "hint", "mute")

    @Composable
    override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val opts = q["opts"].list
        val v = s.value as? Int
        val res = s.res
        fun stOf(i: Int): String {
            if (res == null) return ""
            if (i == v) return when (res.v) { "ok" -> "ok"; "form" -> "form"; else -> "bad" }
            return if (res.v == "ok" || s.final) (if (opts[i]["ok"].bool) "ok" else "dim") else ""
        }
        val fx = res?.takeIf { it.v != "form" }?.v
        OptsCol(Modifier.pulse(if (fx == "ok") fx else null).shake(if (fx == "bad") fx else null)) {
            opts.forEachIndexed { i, o ->
                Opt(st = stOf(i), on = v == i, enabled = !s.locked, onClick = { QChoice.pick(s, i) }) {
                    val (bg, fg) = toneColors(TONES.getOrElse(i) { "" }, c)
                    val sh = r(10.dp)
                    Box(
                        Modifier.size(36.dp).clip(sh).background(bg)
                            .innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1.5).dp), color = Color.Black.copy(alpha = .06f))),
                        contentAlignment = Alignment.Center,
                    ) { Ic(o["icon"].strOrNull ?: "steps", size = 20.dp, color = fg) }
                    Column(Modifier.weight(1f).padding(end = if (stOf(i) == "ok" || stOf(i) == "bad") 22.dp else 0.dp)) {
                        Tx(EM.T(o["t"]), style = L3.t.base.copy(fontWeight = FontWeight.W600))
                        // <small> sits on the 16 / 1.55 line of its parent
                        if (o.has("d")) Tx(EM.T(o["d"]), style = L3.t.labelS.copy(lineHeight = L3.t.sz(24.8f)), color = c.ink2)
                    }
                }
            }
        }
    }

    override fun check(q: J, s: QSt) = QChoice.check(q, s)
    override fun demo(q: J, s: QSt, correct: Boolean) = QChoice.demo(q, s, correct)
}

/* ═══ 2 · true / false + reason ═══ */
internal class TfUi { var a by mutableStateOf<Int?>(null); var r by mutableStateOf<Int?>(null) }

internal object QTf : QType {
    @Composable
    override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("tf") { TfUi() }
        val res = s.res
        val ans = if (q["answer"].bool) 1 else 0
        val reasons = q["reasons"].list
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int>
        val a = v?.get(0) ?: u.a
        val rr = v?.get(1) ?: u.r
        fun upd() { val x = u.a; val y = u.r; s.value = if (x != null && y != null) listOf(x, y) else null; s.ready = s.value != null }
        fun tfSt(k: Int): String = when {
            res == null -> ""
            k == a -> if (a == ans) "ok" else "bad"
            s.final && k == ans -> "ok"
            else -> ""
        }
        fun rSt(i: Int): String = when {
            res == null -> ""
            i == rr -> if (res.v == "ok" || reasons[i]["ok"].bool) "ok" else "bad"
            s.final && reasons[i]["ok"].bool -> "ok"
            else -> ""
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (k in listOf(1, 0)) {
                val st = tfSt(k)
                val on = a == k
                Opt(
                    Modifier.weight(1f), st = st, on = on, minH = if (isBac) 58.dp else 68.dp, gap = 8.dp, center = true, mark = null,
                    enabled = !s.locked, onClick = { if (!s.locked) { u.a = k; upd() } },
                ) {
                    val (bg, fg) = when {
                        st == "ok" -> c.ok to c.surface; st == "bad" -> c.bad to c.surface
                        on -> c.pri to c.onPri
                        k == 1 -> c.okCont to c.ok; else -> c.badCont to c.bad
                    }
                    val sc by animateFloatAsState(if (on) 1.08f else 1f, tween(Mo.md, easing = Mo.spring2), label = "tfi")
                    Box(Modifier.graphicsLayer { scaleX = sc; scaleY = sc }.size(34.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                        Ic(if (k == 1) "check" else "close", size = 20.dp, color = fg)
                    }
                    Tx(if (k == 1) EM.t("صح", "True") else EM.t("خطأ", "False"), style = L3.t.base.copy(fontSize = rem(1f), fontWeight = FontWeight.W600))
                }
            }
        }
        if (a != null) Reasons(EM.t("لماذا؟ اختر السبب", "Why? Pick the reason")) {
            OptsCol {
                reasons.forEachIndexed { i, o ->
                    val st = rSt(i)
                    Opt(st = st, on = rr == i, mark = null, enabled = !s.locked, onClick = { if (!s.locked) { u.r = i; upd() } }) {
                        KeyCap(i, st, rr == i)
                        Box(Modifier.weight(1f)) { TxO(o, rem(1.3f)) }
                    }
                }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int> ?: return QRes("invalid")
        val ans = if (q["answer"].bool) 1 else 0
        val r = q["reasons"][v[1]]
        return if (v[0] == ans && r["ok"].bool) QRes("ok")
        else QRes("bad", if (v[0] != ans) s.why(q["whyTf"]) else s.why(r["why"]) ?: s.why(q["whyReason"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("tf") { TfUi() }
        val ans = if (q["answer"].bool) 1 else 0
        val rs = q["reasons"].list
        u.a = if (correct) ans else 1 - ans
        u.r = if (correct) rs.indexOfFirst { it["ok"].bool } else rs.indexOfFirst { !it["ok"].bool }
        s.value = listOf(u.a!!, u.r!!); s.ready = true
        return true
    }
}

/* ═══ 3 · math input (the one keypad: the player draws Keypad(s.field)) ═══ */
internal object QInput : QType {
    override val keypad get() = true

    @Composable
    override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val f = s.field
        val res = s.res
        SideEffect { f.mark = res?.let { it.v == "ok" } }
        LaunchedEffect(f) {
            snapshotFlow { f.empty }.collect { e -> if (!s.locked) { s.ready = !e; s.value = if (e) null else f.lin() } }
        }
        Column(Modifier.fillMaxWidth()) {
            // .q-area .mfield: 68 high, radius 18, the inset shadow; .mfield { direction: ltr } (the caret starts on the left)
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                MFieldView(f, Modifier.fillMaxWidth(), qArea = true, minHeight = LocalQFieldMin.current)
            }
            if (q.has("unit")) Tx(EM.T(q["unit"]), Modifier.fillMaxWidth().padding(top = 8.dp), style = L3.t.micro, color = c.ink3, align = TextAlign.Center)
            if (s.final && res != null && res.v != "ok") {
                val sh = r(16.dp)
                Row(
                    Modifier.padding(top = 12.dp).fillMaxWidth().fadeUp().clip(sh).background(c.okCont)
                        .border(1.dp, mix(c.ok, .35f), sh).padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Ink(c.onOkCont, L3.t.base) {
                        Ic("check", size = 24.dp, color = c.onOkCont)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tx(EM.t("الإجابة", "Answer") + ": ")
                            M(q["show"].str, size = rem(1.4f), color = c.onOkCont)
                        }
                    }
                }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        val f = s.fieldOrNull
        val v = (if (f != null && !f.empty) f.lin() else null) ?: (s.value as? String) ?: return QRes("invalid")
        val x = evalLin(v, 1.37)
        if (!x.isFinite()) {
            // 0/0 is the very misconception a limit question aims at: answer it, not with "type a number"
            val bare = v.filterNot { it == ' ' || it == '(' || it == ')' }
            if (bare == "0/0") return QRes("invalid", EM.t("$0/0$ ليست ناتجًا: هي حالة عدم تعيين، أي أن التعويض المباشر لا يكفي. حلّل واختصر، ثم عوّض. هذه المحاولة لا تُحتسب.", "$0/0$ is not a result: it is an indeterminate form, so direct substitution is not enough. Factor and simplify, then substitute. This try does not count."))
            if (x.isInfinite()) return QRes("invalid", EM.t("لا نقسم على صفر: المقام هنا يساوي $0$. راجع ما كتبته. هذه المحاولة لا تُحتسب.", "We never divide by zero: the denominator here is $0$. Check what you typed. This try does not count."))
        }
        if (!x.isFinite()) return QRes("invalid", EM.t("اكتب عددًا أو كسرًا أو تعبيرًا كاملًا. هذه المحاولة لا تُحتسب.", "Type a number, fraction or complete expression. This try does not count."))
        val ok = q["accept"].list.any { equiv(v, it.str) }
        if (ok && q["form"].str == "reduced") {
            Regex("""^\((\d+)\)/\((\d+)\)$""").find(v)?.let { m ->
                if (gcd(m.groupValues[1].toLong(), m.groupValues[2].toLong()) != 1L) return QRes("form", s.why(q["whyForm"]))
            }
        }
        if (ok) return QRes("ok")
        val mis = q["mis"].list.firstOrNull { equiv(v, it["v"].str) }
        return QRes("bad", if (mis != null) s.why(mis["why"]) else s.why(q["whyBad"]))
    }

    /** player.js S.auto: g9 types 3/8 or 375/100, BAC 4 or 0 — i.e. the first accepted answer or the first misconception */
    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val src = if (correct) q["accept"][0].str else q["mis"][0]["v"].strOrNull ?: "0"
        s.field.set(keysOf(src))
        s.value = s.field.lin(); s.ready = true
        return true
    }

    /** "3/8" → 3 frac 8 (the field pulls the numerator in); "375/100" → 3 7 5 frac 1 0 0 */
    private fun keysOf(a: String): List<String> {
        val i = a.indexOf('/')
        return if (i < 0) a.map { it.toString() } else a.substring(0, i).map { it.toString() } + "frac" + a.substring(i + 1).map { it.toString() }
    }
}

internal fun gcd(a: Long, b: Long): Long = if (b == 0L) kotlin.math.abs(a) else gcd(b, a % b)
internal fun gcd(a: Int, b: Int): Int = if (b == 0) kotlin.math.abs(a) else gcd(b, a % b)

/* ═══ 18 · multipart (BAC): parts with their own marks ═══ */
internal class MultiUi { var cur by mutableStateOf(0); val ans = mutableStateMapOf<Int, Int>(); var pending by mutableStateOf<Int?>(null) }

internal object QMulti : QType {
    @Composable
    override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("multi") { MultiUi() }
        val parts = q["parts"].list
        @Suppress("UNCHECKED_CAST") val ext = s.value as? Map<Int, Int>
        val ans: Map<Int, Int> = ext ?: u.ans
        val res = s.res
        // .q-area .parts: segmented part tabs
        val tabs = r(16.dp)
        Row(
            Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(tabs).background(c.surface2).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            parts.forEachIndexed { i, p ->
                val on = i == u.cur
                val sh = r(12.dp)
                val bd = if (res != null) { val o = p["opts"][ans[i] ?: -1]; if (!o.isNull && o["ok"].bool) c.ok else c.bad } else Color.Transparent
                var m = Modifier.weight(1f).heightIn(min = 42.dp)
                if (on) m = m.elev(1, sh, c).hl(sh, c)
                m = m.clip(sh).background(if (on) c.surface else Color.Transparent).border(1.5.dp, bd, sh)
                Row(
                    m.press { u.cur = i }, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (ans[i] != null) Box(Modifier.size(7.dp).clip(CircleShape).background(c.ok))
                    Tx(EM.T(p["k"]) + " ", style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = if (on) c.ink else c.ink2)
                    Tx("/${p["marks"].int}", style = L3.t.num(13f), color = c.ink3)
                }
            }
        }
        val p = parts[u.cur]
        Tx(EM.T(p["q"]), Modifier.padding(bottom = 12.dp), style = L3.t.bodyS)
        OptsCol {
            p["opts"].list.forEachIndexed { i, o ->
                val on = ans[u.cur] == i
                Opt(on = on, mark = null, enabled = !s.locked, onClick = {
                    if (!s.locked) {
                        u.ans[u.cur] = i
                        s.value = u.ans.toMap(); s.ready = u.ans.size == parts.size
                        if (u.cur < parts.size - 1) u.pending = u.cur
                    }
                }) {
                    KeyCap(i, "", on)
                    Box(Modifier.weight(1f)) { TxO(o, rem(1.3f)) }
                }
            }
        }
        // after a pick the next part opens (220 ms later, as the JS does)
        val pend = u.pending
        LaunchedEffect(pend) { if (pend != null) { if (!Mo.still) delay(220); if (u.cur == pend) u.cur = pend + 1; u.pending = null } }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? Map<Int, Int> ?: emptyMap()
        var got = 0; var tot = 0
        q["parts"].list.forEachIndexed { i, p -> tot += p["marks"].int; val o = p["opts"][v[i] ?: -1]; if (!o.isNull && o["ok"].bool) got += p["marks"].int }
        return if (got == tot) QRes("ok", EM.t("$got/$tot علامات.", "$got/$tot marks."))
        else QRes("bad", EM.t("$got/$tot علامات. الأجزاء الخاطئة معلّمة بالأحمر، وتعود في جولة الإصلاح.", "$got/$tot marks. Wrong parts are marked and return in the fix round."))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("multi") { MultiUi() }
        q["parts"].list.forEachIndexed { i, p ->
            val os = p["opts"].list
            u.ans[i] = if (correct || i == 0) os.indexOfFirst { it["ok"].bool } else os.indexOfFirst { !it["ok"].bool }
        }
        s.value = u.ans.toMap(); s.ready = true
        return true
    }
}
