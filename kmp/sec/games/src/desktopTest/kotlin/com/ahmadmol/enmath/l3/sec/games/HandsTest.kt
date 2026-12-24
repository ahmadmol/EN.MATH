package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3Theme
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import org.jetbrains.skia.EncodedImageFormat
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val WRONG_COUNT = Regex("""(?<![\d.])([012]|1[1-9]|[2-9]\d|\d{3,}) (أجزاء|خطوات|أعشار|مرات)|(?<![\d.])([1-9]|10|\d{3,}) (جزءًا|خطوة|عُشرًا|دفترًا|قلمًا)""")

/** the hands-on games: every round has a right answer, only dragging wins, and mistakes never end the game (specs/games.md) */
class HandsTest {
    private fun each(g: String, seeds: Int = 300, check: (Hand) -> Unit) { for (s in 0 until seeds) handRounds(g, Random(s)).also { assertEquals(ROUNDS_N[g], it.size) }.forEach(check) }

    @Test fun race() = each("g1") { h ->
        h as RaceR
        assertTrue(h.v > h.lo && h.v < h.hi, h.tex)
        assertEquals(10, h.points(h.v)); assertTrue(h.points(h.v + .03 * (h.hi - h.lo)) in 1..9); assertEquals(0, h.points(h.v + .1 * (h.hi - h.lo)))
        assertTrue(h.tex != "0")
    }

    /** «12 جزءًا», not «12 أجزاء» */
    @Test fun countsAndNounsAgree() = listOf("g1", "g2", "g3", "g5", "g6", "g10", "g7", "g9").forEach { g -> each(g, 60) { h -> assertTrue(!WRONG_COUNT.containsMatchIn(h.prompt + " " + h.why), h.why) } }

    @Test fun balance() = each("g2", 120) { h ->
        h as BalanceR
        assertEquals(h.l.at(h.x.toDouble()), h.r.at(h.x.toDouble()), 1e-9)
        // the pieces in the tray are enough, and par is the fewest operations
        var level = setOf(h.l to h.r); var n = 0
        while (level.none { solved(it.first, it.second) }) {
            n++; assertTrue(n <= 3, "${h.l} = ${h.r}")
            level = level.flatMap { (l, r) -> opsFor(l, r).map { it.on(l) to it.on(r) } }.toSet()
        }
        assertEquals(h.par, n, "${h.l} = ${h.r}")
    }

    @Test fun bridge() = each("g3") { h ->
        h as BridgeR
        assertEquals(6, h.planks.toSet().size); assertEquals(3, h.planks.count { h.fits(it) })
        h.planks.filter { h.fits(it) }.forEach { assertEquals(h.a.toDouble() / h.b, it.first.toDouble() / it.second, 1e-12) }
    }

    @Test fun angles() = each("g5") { h -> h as AngleR; assertTrue(h.ans in 10..170 && h.ans % 5 == 0, "${h.ans}") }

    @Test fun sprint() = each("g6") { h ->
        h as SprintR
        assertEquals(h.value, h.answer.replace("−", "-").toDouble(), 1e-9)
        assertTrue(h.answer.length <= 4, h.tex)
        h.answer.groupBy { it }.forEach { (d, all) -> assertEquals(all.size, h.tiles.count { it == "$d" }, "${h.tex} ${h.tiles}") }
    }

    @Test fun chain() = each("g10") { h ->
        h as ChainR
        assertEquals(h.tray.size, h.tray.toSet().size, "${h.tray}"); assertEquals(2, h.hidden.size)
        h.hidden.forEach { assertEquals(1, h.tray.count { x -> x == h.seq[it] }) }
        assertTrue(h.tray.size >= 4)
    }

    @Test fun maze() = each("g7", 100) { h ->
        h as MazeR
        for (x in listOf(.7, 1.3, 2.1)) { val e = 1e-6; assertEquals(h.df(x), (h.f(x + e) - h.f(x - e)) / (2 * e), abs(h.df(x)) * 1e-4 + 1e-4, h.tex) }
        assertEquals(3, h.doors.toSet().size)
        for (a in 0 until h.maze.cols * h.maze.rows) {
            assertTrue(h.maze.path(h.maze.start, a).isNotEmpty())
            // through a wall the ball stays, unless the way round is one cell
            if (a + 1 < h.maze.cols * h.maze.rows && !h.maze.joined(a, a + 1) && h.maze.path(a, a + 1).size > 3) assertTrue(h.maze.move(a, a + 1).isEmpty())
            for (n in h.maze.near(a)) assertEquals(listOf(n), h.maze.move(a, n))
        }
    }

    @Test fun graphs() = each("g9") { h ->
        h as GraphR
        fun v(k: Int) = (-45..45).map { h.curves[k].f(it / 10.0 + .013).takeIf { y -> y.isFinite() } }
        for (a in 0..2) for (b in a + 1..2) assertTrue(v(a).zip(v(b)).count { (p, q) -> (p == null) != (q == null) || (p != null && q != null && abs(p - q) > .5) } > 15, h.curves[a].tex + " / " + h.curves[b].tex)
    }

    @Test fun turns() {
        val t = Turn(); repeat(9) { t.missed("x") }; assertTrue(t.open); t.win(); assertEquals(2, t.pts)
        t.missed("x"); t.win(10); assertEquals(2, t.pts); assertEquals(9, t.miss)
        assertEquals(0, Turn().also { it.show(); it.win() }.pts)
    }

    /* ── real fingers on the real screens ── */

    private class Scene(g: String, at: Int, val lang: String = "ar", theme: String = "light") {
        lateinit var b: Board; lateinit var h: Hand; lateinit var turn: Turn
        var ns = 0L
        val sc: ImageComposeScene
        init {
            installMath(); if (EM.screens["game-$g"] == null) registerGames()
            EM.st.static = true; EM.st.lang = lang; EM.st.theme = theme; EM.st.stage = GAMES.getValue(g).stage; EM.boot("game-$g", emptyMap(), "default")
            sc = ImageComposeScene(786, 1704, Density(2f)) {
                L3Theme { CompositionLocalProvider(LocalLayoutDirection provides if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr) { Box(Modifier.fillMaxSize()) { PlayHands(g, 7, at) { x, y, z -> b = x; h = y; turn = z } } } }
            }
            frames(4)
        }
        fun frames(n: Int = 2) { repeat(n) { ns += 200_000_000; sc.render(ns) } }
        fun ev(t: PointerEventType, p: Offset) { ns += 20_000_000; sc.sendPointerEvent(t, p, timeMillis = ns / 1_000_000); sc.render(ns) }
        fun drag(p: List<Offset>) { ev(PointerEventType.Press, p[0]); for (i in 1 until p.size) for (k in 1..4) ev(PointerEventType.Move, p[i - 1] + (p[i] - p[i - 1]) * (k / 4f)); ev(PointerEventType.Release, p.last()); frames() }
        fun drag(from: Offset, to: Offset) = drag(listOf(from, to))
        fun drag(id: String, zone: Any) = drag(b.homes.getValue(id).center, b.zones.getValue(zone).center)
        fun tap(p: Offset) = drag(p, p)
        fun shot(name: String) { val f = L3Render.out.resolve("hands").also { it.mkdirs() }.resolve("$name.png"); ns += 1_000_000_000; f.writeBytes(sc.render(ns).encodeToData(EncodedImageFormat.PNG)!!.bytes) }
    }
    private fun <T> on(g: String, at: Int, lang: String = "ar", theme: String = "light", f: Scene.() -> T): T { val s = Scene(g, at, lang, theme); try { return s.f() } finally { s.sc.close(); EM.st.lang = "ar"; EM.st.theme = "light" } }

    @Test fun planksMustBeDragged() {
        for (r in 0..5) on("g3", r) {
            val h = h as BridgeR; val id = { p: Pair<Int, Int> -> "${p.first}/${p.second}" }
            shot("g3-$r")
            h.planks.forEach { tap(b.homes.getValue(id(it)).center) }
            assertTrue(turn.open); assertEquals(0, turn.miss)
            drag(id(h.planks.first { !h.fits(it) }), 0); assertEquals(1, turn.miss); assertNotNull(turn.note)
            h.planks.filter { h.fits(it) }.forEachIndexed { k, p -> drag(id(p), k) }
            assertEquals(7, turn.pts); shot("g3-$r-end")
        }
    }

    @Test fun theSameOperationOnBothPans() {
        for (r in 0..5) on("g2", r) {
            val h = h as BalanceR; shot("g2-$r")
            var l = h.l; var rr = h.r; var n = 0
            while (turn.open) {
                // the first piece on the shortest way
                fun dist(a: Pan, c: Pan): Int { var lv = setOf(a to c); var k = 0; while (lv.none { solved(it.first, it.second) }) { k++; if (k > 3) return 9; lv = lv.flatMap { (x, y) -> opsFor(x, y).map { it.on(x) to it.on(y) } }.toSet() }; return k }
                val op = opsFor(l, rr).minBy { dist(it.on(l), it.on(rr)) }
                tap(b.homes.getValue(op.tex).center)
                drag(op.tex, 0); assertTrue(turn.open)
                if (n == 0) shot("g2-$r-half")
                drag(op.tex, 1); l = op.on(l); rr = op.on(rr); assertTrue(++n <= 3)
            }
            assertEquals(10, turn.pts); assertEquals(h.par, n); shot("g2-$r-end")
        }
        on("g2", 0) {
            val h = h as BalanceR; val (a, c) = opsFor(h.l, h.r)
            drag(a.tex, 0); drag(c.tex, 1); assertEquals(1, turn.miss); assertTrue(turn.open); shot("g2-wrong")
        }
    }

    @Test fun digitsAndLinks() {
        for (r in 0..7) on("g6", r) {
            val h = h as SprintR; shot("g6-$r"); val left = h.tiles.indices.toMutableList()
            h.answer.forEachIndexed { k, d -> val i = left.first { h.tiles[it] == "$d" }; left -= i; tap(b.homes.getValue("$d#$i").center); drag("$d#$i", k) }
            assertEquals(15, turn.pts); shot("g6-$r-end")
        }
        for (r in 0..5) on("g10", r) {
            val h = h as ChainR; shot("g10-$r")
            val wrong = h.tray.first { s -> h.hidden.none { h.seq[it] == s } }; drag(wrong, 0); assertEquals(1, turn.miss)
            h.hidden.forEachIndexed { k, i -> drag(h.seq[i], k) }
            assertEquals(7, turn.pts); shot("g10-$r-end")
        }
    }

    @Test fun formulasToCurves() {
        for (r in 0..4) on("g9", r) {
            val h = h as GraphR; shot("g9-$r")
            drag(h.curves[0].tex, 1); assertEquals(1, turn.miss)
            h.curves.forEachIndexed { k, c -> drag(c.tex, k) }
            assertEquals(7, turn.pts); shot("g9-$r-end")
        }
    }

    /** a canvas the student drives on ("box") and the button that checks ("go") */
    private fun Scene.box(id: String): Rect = b.zones.getValue(id)

    @Test fun carArmAndBall() {
        for (r in 0..5) on("g1", r) {
            val h = h as RaceR; shot("g1-$r"); val b = box("box")
            fun at(v: Double) = Offset(b.left + b.width * ((24 + (v - h.lo) / (h.hi - h.lo) * 272) / 320).toFloat(), b.center.y)
            val far = if (h.v - h.lo > h.hi - h.v) h.lo + .02 else h.hi - .02
            // the car must be driven: a tap on «go» alone neither wins nor counts as a miss
            tap(box("go").center); assertTrue(turn.open && turn.miss == 0 && turn.note != null)
            drag(at(h.lo.toDouble()), at(far)); tap(box("go").center); assertEquals(1, turn.miss)
            drag(at(far), at(h.v)); tap(box("go").center); assertEquals(7, turn.pts); shot("g1-$r-end")
        }
        for (r in 0..4) on("g5", r) {
            val h = h as AngleR; shot("g5-$r"); val b = box("box"); val k = b.width / 320f
            fun at(a: Int) = Offset(b.left + k * (160 + 98 * kotlin.math.cos(a * Math.PI / 180).toFloat()), b.top + k * (150 - 98 * kotlin.math.sin(a * Math.PI / 180).toFloat()))
            drag(at(20), at(h.ans + 5)); tap(box("go").center); assertEquals(1, turn.miss)
            drag(at(h.ans + 5), at(h.ans)); tap(box("go").center); assertEquals(7, turn.pts); shot("g5-$r-end")
        }
        for (r in 0..5) on("g7", r) {
            val h = h as MazeR; shot("g7-$r"); val b = box("box"); val w = b.width / h.maze.cols
            fun mid(a: Int) = Offset(b.left + w * (a % h.maze.cols + .5f), b.top + w * (.45f + a / h.maze.cols + .5f))
            fun way(d: Int): List<Offset> { val p = h.maze.path(h.maze.start, 2 * d).map { mid(it) }; return (p + (p.last() - Offset(0f, w * .75f))) }
            tap(mid(2 * h.right)); assertTrue(turn.open)
            assertEquals(0, turn.miss)
            val s = way((h.right + 1) % 3); drag(s); assertEquals(1, turn.miss)
            drag(way(h.right)); assertEquals(7, turn.pts); shot("g7-$r-end")
        }
    }

    @Test fun otherLooks() {
        for (g in listOf("g1", "g2", "g3", "g5", "g6", "g7", "g9", "g10")) { on(g, 1, theme = "dark") { shot("$g-dark") }; on(g, 1, lang = "en") { shot("$g-en") } }
        assertNull(EM.progress); assertFalse(timerOff)
    }
}
