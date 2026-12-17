package com.ahmadmol.enmath.l3.ex

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r

/* ═══ 4 · fill blanks: tap a token, tap a slot (tap a filled slot to clear it) ═══ */
internal class BlanksUi(n: Int) { val slots = mutableStateListOf<Int?>().apply { repeat(n) { add(null) } } }

internal object QBlanks : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val parts = q["parts"].list.map { it.str }
        val toks = q["tokens"].list.map { it.str }
        val ans = q["answer"].list.map { it.int }
        val u = s.ui("blanks") { BlanksUi(parts.count { it == "_" }) }
        @Suppress("UNCHECKED_CAST") val v = (s.value as? List<Int?>) ?: u.slots
        val res = s.res
        fun sync() { s.value = u.slots.toList(); s.ready = u.slots.all { it != null } }
        // the formula plate: math in an LTR line, blanks as wells
        val plate = r(20.dp)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            FlowRow(
                Modifier.fillMaxWidth().padding(bottom = 16.dp).elev(1, plate, c).hl(plate, c).clip(plate).background(c.surface)
                    .border(1.dp, c.line, plate).padding(horizontal = 12.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                var k = 0
                parts.forEach { p ->
                    if (p != "_") M(p, size = rem(1.5f * 1.12f))
                    else {
                        val slot = k++
                        val tv = v.getOrNull(slot)
                        val st = when {
                            res == null -> if (tv != null) "filled" else ""
                            tv == ans[slot] -> "ok"
                            s.final -> "fixed"
                            else -> "bad"
                        }
                        Slot(st, onClick = { if (!s.locked && u.slots[slot] != null) { u.slots[slot] = null; sync() } }) {
                            val show = if (st == "fixed") ans[slot] else tv
                            if (show != null) M(toks[show], size = rem(1.5f * 1.12f))
                        }
                    }
                }
            }
        }
        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            toks.forEachIndexed { i, t ->
                Tok(st = if (i in v) "used" else "", enabled = !s.locked, onClick = {
                    if (!s.locked) { val e = u.slots.indexOfFirst { it == null }; if (e >= 0) { u.slots[e] = i; sync() } }
                }) { M(t, size = rem(1.12f)) }
            }
        }
    }

    /** .q-area .slot: a well (dashed), filled (pri), ok / bad; "fixed" = the solution shown in a wrong slot */
    @Composable
    private fun Slot(st: String, onClick: () -> Unit, content: @Composable () -> Unit) {
        val c = L3.c
        val sh = r(14.dp)
        val drop = remember { Animatable(1f) }
        LaunchedEffect(st == "filled") { if (st == "filled" && !Mo.still) { drop.snapTo(0f); drop.animateTo(1f, tween(Mo.md, easing = Mo.spring2)) } }
        val (bd, bg) = when (st) { "filled" -> c.pri to c.priSoft; "ok", "fixed" -> c.ok to c.okCont; "bad" -> c.bad to c.badCont; else -> mix(c.pri, .4f, c.line2) to c.surface2 }
        var m = Modifier.graphicsLayer { val k = .82f + .18f * drop.value; scaleX = k; scaleY = k; translationY = (1f - drop.value) * (-4).dp.toPx() }
            .press(scale = 1f, onClick = onClick)
        if (st == "filled") m = m.dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 3.dp), color = mix(c.pri, .45f)))
        m = m.widthIn(min = 58.dp).heightIn(min = 52.dp).clip(sh).background(bg)
        m = if (st == "") m.innerShadow(sh, Shadow(radius = 4.dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = .07f))).dashed(2.dp, bd, 14.dp)
        else m.border(3.dp, bd, sh)
        Box(m.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) { content() }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int?> ?: return QRes("invalid")
        return if (v == q["answer"].list.map { it.int }) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val ans = q["answer"].list.map { it.int }
        val u = s.ui("blanks") { BlanksUi(ans.size) }
        val n = q["tokens"].size
        ans.forEachIndexed { i, a -> u.slots[i] = if (correct) a else if (i == 0) (a + n - 1) % n else a }
        s.value = u.slots.toList(); s.ready = true
        return true
    }
}

/* ═══ 5 · order steps: up / down buttons (the accessible alternative is the main input) ═══ */
internal object QOrder : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val items = q["items"].list
        val shuffle = q["shuffle"].list.map { it.int }
        // the player draws «تحقّق» disabled after mount (player.js drawQ: setMain(…, false)): the first move enables it
        LaunchedEffect(Unit) { if (s.value == null) s.value = shuffle }
        @Suppress("UNCHECKED_CAST") val cur = (s.value as? List<Int>) ?: shuffle
        val res = s.res
        val rows = if (res != null && s.final && res.v != "ok") items.indices.toList() else cur
        fun move(k: Int, dir: Int) {
            if (s.locked) return
            val l = cur.toMutableList(); val i = l.indexOf(k); val j = i + dir
            if (j < 0 || j >= l.size) return
            l[i] = l[j]; l[j] = k; s.value = l; s.ready = true
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEachIndexed { i, k ->
                key(k) {
                    val st = if (res == null) "" else if (k == i) "ok" else "bad"
                    val sh = r(if (isBac) 14.dp else 18.dp)
                    val (bd, bg) = when (st) { "ok" -> c.ok to c.okCont; "bad" -> c.bad to c.badCont; else -> c.line2 to c.surface }
                    var m = Modifier.fillMaxWidth().settle(st)
                    if (st == "") m = m.dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = mix(c.line2, .85f))).hl(sh, c)
                    m = m.clip(sh).background(bg).border(if (st == "") 1.5.dp else 2.5.dp, bd, sh).heightIn(min = if (isBac) 54.dp else 62.dp)
                        .padding(start = 13.5.dp, end = 7.5.dp, top = 7.5.dp, bottom = 7.5.dp)
                    Row(m, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        val nsh = r(10.dp)
                        val (nb, nf) = when (st) { "ok" -> c.ok to c.surface; "bad" -> c.bad to c.surface; else -> c.priSoft to c.pri }
                        Box(
                            Modifier.size(30.dp).clip(nsh).background(nb)
                                .innerShadow(nsh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1.5).dp), color = if (st == "") mix(c.pri, .25f) else Color.Transparent)),
                            contentAlignment = Alignment.Center,
                        ) { Tx("${i + 1}", style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = 12.sp), color = nf) }
                        Box(Modifier.weight(1f)) { Ink(c.ink, L3.t.bodyS) { TxO(items[k], rem(.875f * 1.12f)) } }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            ArrowBtn("chevU", EM.t("أعلى", "Up")) { move(k, -1) }
                            ArrowBtn("chevD", EM.t("أسفل", "Down")) { move(k, 1) }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ArrowBtn(icon: String, label: String, onClick: () -> Unit) {
        val c = L3.c
        Box(Modifier.size(44.dp, 28.dp).press(scale = .92f, label = label, onClick = onClick).clip(r(9.dp)).background(c.surface2), contentAlignment = Alignment.Center) {
            Ic(icon, size = 18.dp, color = c.ink2)
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int> ?: q["shuffle"].list.map { it.int }
        return if (v == q["items"].list.indices.toList()) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        s.value = if (correct) q["items"].list.indices.toList() else q["shuffle"].list.map { it.int }
        s.ready = true; return true
    }
}

/* ═══ 6 · match pairs: tap one on each side ═══ */
internal class MatchUi { val pairs = mutableStateMapOf<Int, Int>(); var sel by mutableStateOf<Int?>(null) }

internal object QMatch : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("match") { MatchUi() }
        val left = q["left"].list
        val right = q["right"].list
        val order = q["rightOrder"].list.map { it.int }
        @Suppress("UNCHECKED_CAST") val v = (s.value as? Map<Int, Int>) ?: u.pairs
        val res = s.res
        // pair colours follow the JS object order (integer keys ascending)
        val pairOf = HashMap<Int, Int>(); val pairOfR = HashMap<Int, Int>()
        v.keys.sorted().forEachIndexed { k, l -> pairOf[l] = k % 4; v[l]?.let { pairOfR[it] = k % 4 } }
        fun sync() { s.value = u.pairs.toMap(); s.ready = u.pairs.size == left.size }
        val pairCols = listOf(c.pri to c.priSoft, c.acc to c.accCont, c.hint to c.hintCont, c.gem to c.gemCont)
        @Composable
        fun cell(o: J, st: String, on: Boolean, pair: Int?, onClick: () -> Unit) {
            val minH = if (isBac) 52.dp else 62.dp
            if (pair != null && res == null && !on) {
                val (pc, pb) = pairCols[pair]
                val sh = r(if (isBac) 14.dp else 18.dp)
                Box(Modifier.fillMaxWidth().press(enabled = !s.locked, scale = .975f, onClick = onClick).clip(sh).background(pb).border(2.5.dp, pc, sh)) {
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = minH).padding(horizontal = 16.dp, vertical = if (isBac) 8.dp else 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Ink(c.ink, L3.t.base) { TxO(o, rem(1.3f)) } }
                    Box(Modifier.align(Alignment.TopEnd).padding(top = 7.dp, end = 7.dp).size(9.dp).clip(CircleShape).background(pc))
                }
            } else Opt(Modifier.fillMaxWidth(), st = st, on = on, minH = minH, center = true, mark = Mark.Top, enabled = !s.locked, onClick = onClick) { TxO(o, rem(1.3f)) }
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                left.forEachIndexed { i, o ->
                    val st = if (res == null) "" else if (v[i] == i || s.final) "ok" else "bad"
                    cell(o, st, res == null && u.sel == i, pairOf[i]) {
                        if (!s.locked) { u.sel = i; u.pairs.remove(i); sync() }
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                order.forEach { k ->
                    val st = if (res == null) "" else if (v[k] == k || s.final) "ok" else "bad"
                    cell(right[k], st, false, pairOfR[k]) {
                        val l = u.sel
                        if (!s.locked && l != null) {
                            u.pairs.keys.filter { u.pairs[it] == k }.forEach { u.pairs.remove(it) }
                            u.pairs[l] = k; u.sel = null; sync()
                        }
                    }
                }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? Map<Int, Int> ?: emptyMap()
        return if (q["left"].list.indices.all { v[it] == it }) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("match") { MatchUi() }
        val n = q["left"].size
        for (i in 0 until n) u.pairs[i] = if (correct || i >= 2) i else 1 - i
        s.value = u.pairs.toMap(); s.ready = true; return true
    }
}

/* ═══ 14 · find the error: tap the wrong line, then pick its fix ═══ */
internal class FindUi { var ln by mutableStateOf<Int?>(null); var fx by mutableStateOf<Int?>(null) }

internal object QFindErr : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val u = s.ui("finderr") { FindUi() }
        val lines = q["lines"].list.map { it.str }
        val fixes = q["fixes"].list
        val wrong = q["wrong"].int
        val res = s.res
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int>
        val ln = v?.get(0) ?: u.ln
        val fx = v?.get(1) ?: u.fx
        fun upd() { val a = u.ln; val b = u.fx; s.value = if (a != null && b != null) listOf(a, b) else null; s.ready = s.value != null }
        // a ruled solution sheet
        val sh = r(if (isBac) 14.dp else 18.dp)
        Column(Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)) {
            lines.forEachIndexed { i, l ->
                val st = when {
                    res == null -> ""
                    i == ln -> if (ln == wrong) "ok" else "bad"
                    s.final && i == wrong -> "ok"
                    else -> ""
                }
                val on = ln == i
                val (bg, ring) = when { st == "ok" -> c.okCont to c.ok; st == "bad" -> c.badCont to c.bad; on -> c.priSoft to c.pri; else -> Color.Transparent to null }
                val rsh = if (isBac) r(14.dp) else r(0.dp)
                Box(
                    Modifier.fillMaxWidth().settle(st).press(enabled = !s.locked, scale = .975f) { if (!s.locked) { u.ln = i; upd() } }
                        .then(if (i < lines.size - 1) Modifier.drawBehind { drawLine(c.line, Offset(0f, size.height - .5.dp.toPx()), Offset(size.width, size.height - .5.dp.toPx()), 1.dp.toPx()) } else Modifier)
                        .clip(rsh).background(bg).then(if (ring != null) Modifier.border(2.dp, ring, rsh) else Modifier)
                        .heightIn(min = if (isBac) 52.dp else 58.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = if (isBac) 52.dp else 58.dp).padding(horizontal = 16.dp, vertical = if (isBac) 8.dp else 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(26.dp).clip(r(8.dp)).background(c.surface2), contentAlignment = Alignment.Center) {
                            Tx("${i + 1}", style = TextStyle(fontFamily = L3.f.latin, fontSize = 12.sp, fontFeatureSettings = "tnum"), color = c.ink3)
                        }
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { M(l, size = rem(1.15f)) }
                    }
                    if (st == "ok" || st == "bad") MarkBadge(st == "ok", 20.dp, bg, Modifier.align(Alignment.CenterEnd).padding(end = 12.dp))
                }
            }
        }
        if (ln != null) Reasons(EM.t("ما الصواب في هذا السطر؟", "What should this line be?")) {
            OptsCol {
                fixes.forEachIndexed { i, f ->
                    val st = when {
                        res == null -> ""
                        i == fx -> if (f["ok"].bool) "ok" else "bad"
                        s.final && f["ok"].bool -> "ok"
                        else -> ""
                    }
                    Opt(
                        st = st, on = fx == i, minH = if (isBac) 58.dp else 54.dp, center = true, mark = if (fsLarge) Mark.Mid else Mark.Top, enabled = !s.locked,
                        onClick = { if (!s.locked) { u.fx = i; upd() } },
                    ) { M(f["m"].str, size = rem(1.3f)) }
                }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? List<Int> ?: return QRes("invalid")
        val wrong = q["wrong"].int
        return if (v[0] == wrong && q["fixes"][v[1]]["ok"].bool) QRes("ok")
        else QRes("bad", if (v[0] != wrong) s.why(q["whyLine"]) else s.why(q["whyFix"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val u = s.ui("finderr") { FindUi() }
        val wrong = q["wrong"].int
        val fs = q["fixes"].list
        u.ln = wrong
        u.fx = if (correct) fs.indexOfFirst { it["ok"].bool } else fs.indexOfFirst { !it["ok"].bool }
        s.value = listOf(u.ln!!, u.fx!!); s.ready = true; return true
    }
}

/* ═══ 7 · categorize: tap a chip, then a bucket ═══ */
internal class CatUi(n: Int, b: Int) {
    val pool = mutableStateListOf<Int>().apply { repeat(n) { add(it) } }
    val bins = List(b) { mutableStateListOf<Int>() }
    var sel by mutableStateOf<Int?>(null)
    fun put(): Map<Int, Int> = buildMap { bins.forEachIndexed { k, l -> l.forEach { put(it, k) } } }
}

internal object QCategorize : QType {
    @Composable override fun Render(q: J, s: QSt) { key(s.gen) { Column(Modifier.fillMaxWidth()) { body(q, s) } } }

    @Composable
    private fun body(q: J, s: QSt) {
        val c = L3.c
        val items = q["items"].list
        val buckets = q["buckets"].list
        val u = s.ui("categorize") { CatUi(items.size, buckets.size) }
        val res = s.res
        val put = u.put()
        fun sync() { s.value = u.put(); s.ready = u.put().size == items.size }
        fun chipSt(i: Int): String = when {
            res != null -> if (put[i] == items[i]["b"].int) "ok" else if (s.final) "ok" else "bad"
            u.sel == i -> "sel"
            else -> ""
        }
        // on the final attempt the wrong chips move to their bucket
        val bins: List<List<Int>> = if (res != null && s.final) buckets.indices.map { b ->
            u.bins[b].filter { items[it]["b"].int == b } + items.indices.filter { items[it]["b"].int == b && put[it] != b && put[it] != null }
        } else u.bins
        // the tray
        val tray = r(if (isBac) 14.dp else 18.dp)
        FlowRow(
            Modifier.fillMaxWidth().clip(tray).background(c.surface2)
                .innerShadow(tray, Shadow(radius = 5.dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = .06f)))
                .heightIn(min = 76.dp).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            u.pool.forEach { i ->
                key(i) {
                    Tok(st = chipSt(i), enabled = !s.locked, onClick = { if (!s.locked) u.sel = i }) { TxO(items[i], rem(1.12f)) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            buckets.forEachIndexed { b, label ->
                val armed = u.sel != null && res == null
                val sh = r(if (isBac) 14.dp else 18.dp)
                val lift by animateDpAsState(if (armed) (-2).dp else 0.dp, tween(Mo.md, easing = Mo.spring2), label = "bk")
                var m = Modifier.weight(1f).fillMaxHeight().graphicsLayer { translationY = lift.toPx() }
                    .press(enabled = !s.locked, scale = 1f) {
                        val sel = u.sel
                        if (!s.locked && sel != null) { u.pool.remove(sel); u.bins.forEach { it.remove(sel) }; u.bins[b].add(sel); u.sel = null; sync() }
                    }
                if (armed) m = m.dropShadow(sh, Shadow(radius = 0.dp, spread = 4.dp, color = mix(c.pri, .14f)))
                else m = m.elev(1, sh, c).hl(sh, c)
                m = m.clip(sh).background(if (armed) c.priSoft else c.surface)
                m = if (armed) m.border(2.dp, c.pri, sh) else m.dashed(2.dp, c.line2, if (isBac) 14.dp else 18.dp)
                Column(m.heightIn(min = 132.dp).padding(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = if (isBac) 12.dp else 16.dp, topEnd = if (isBac) 12.dp else 16.dp))
                            .background(if (armed) mix(c.pri, .14f, c.surface) else c.surface2)
                            .drawBehind { drawLine(c.line, Offset(0f, size.height - .5.dp.toPx()), Offset(size.width, size.height - .5.dp.toPx()), 1.dp.toPx()) }
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) { Tx(EM.T(label), style = L3.t.labelS.copy(fontWeight = FontWeight.W700), align = TextAlign.Center) }
                    FlowRow(
                        Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        bins[b].forEach { i ->
                            key(i) {
                                Tok(st = chipSt(i), minH = 40.dp, padH = 10.dp, under = 2.dp, hl = false, enabled = !s.locked, onClick = {
                                    if (!s.locked) { u.bins[b].remove(i); u.pool.add(i); u.sel = null; sync() }
                                }) { TxO(items[i], rem(1.12f)) }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun check(q: J, s: QSt): QRes {
        @Suppress("UNCHECKED_CAST") val v = s.value as? Map<Int, Int> ?: emptyMap()
        return if (q["items"].list.withIndex().all { (i, it) -> v[i] == it["b"].int }) QRes("ok") else QRes("bad", s.why(q["whyBad"]))
    }

    override fun demo(q: J, s: QSt, correct: Boolean): Boolean {
        val items = q["items"].list
        val u = s.ui("categorize") { CatUi(items.size, q["buckets"].size) }
        u.pool.clear(); u.bins.forEach { it.clear() }
        items.forEachIndexed { i, it -> val b = it["b"].int; u.bins[if (correct || i != 4) b else 1 - b].add(i) }
        s.value = u.put(); s.ready = true; return true
    }
}
