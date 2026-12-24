package com.ahmadmol.enmath.l3.sec.player

import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.itemBase
import com.ahmadmol.enmath.l3.ex.Bank
import com.ahmadmol.enmath.l3.ex.QT
import com.ahmadmol.enmath.l3.math.installMath
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** specs/content-bank.md: a station of the path asks its own lesson, from easy to hard, with new numbers */
class StationsTest {
    @BeforeTest fun start() {
        installMath(); registerPlayer(); EM.drafts = true
        EM.st.stage = "g9"; EM.st.static = true; EM.boot("lesson", emptyMap(), "default"); EM.startProgress(emptyList())
    }
    @AfterTest fun stop() { EM.startProgress(null); EM.drafts = false; EM.st.stage = "g9"; EM.st.gems["g9"] = 120 }

    private fun answer(ply: Ply, right: Boolean) { val it = ply.item!!; assertTrue(QT[it["type"].str]!!.demo(it, ply.qs!!, right), ply.cur?.q); ply.doCheck() }
    private fun miss(ply: Ply) { answer(ply, false); ply.fbRetry(); answer(ply, false); ply.fbNext() }
    private fun hit(ply: Ply) { answer(ply, true); ply.fbNext() }
    private fun level(ply: Ply) = Bank.of(ply.cur!!.q!!)!!.level
    private fun toQuestions(ply: Ply) { while (ply.cur?.type != null) ply.advance() }

    @Test fun everyStationOfThePathAsksItsOwnLesson() {
        val want = mapOf(
            "g9" to mapOf("g1" to "alg-1-1", "g2" to "alg-1-1", "g4" to "alg-1-2", "g7" to "alg-1-3", "g8" to "alg-1-3", "g10" to "alg-1-3", "g12" to "alg-1-4"),
            "bac" to mapOf("b1" to "p1-2-1", "b2" to "p1-2-1", "b5" to "p1-2-2", "b6" to "p1-2-2", "b8" to "p1-2-3", "b9" to "p1-2-3", "b11" to "p1-2-7"),
        )
        for ((stage, ids) in want) {
            EM.st.stage = stage
            val asks = D.root["path"][stage]["sections"].list.flatMap { it["stations"].list }.filter { it["kind"].str in listOf("LEARN", "PRACTICE", "CHALLENGE") }
            assertEquals(ids.keys, asks.map { it["id"].str }.toSet())
            for (s in asks) {
                val sid = s["id"].str; val ply = station(stage, sid)
                if (s["kind"].str == "LEARN") assertEquals(listOf("try", "concept", "example"), ply.steps.take(3).map { it.type }, sid) else assertEquals(null, ply.steps[0].type)
                toQuestions(ply); assertEquals(1, level(ply), sid); assertEquals(ids[sid], Bank.lessonOf(ply.cur!!.q!!), sid)
                assertEquals(questionsOf(s["kind"].str, sid), ply.steps.count { it.type == null })
                ply.steps.filter { it.ex != null }.forEach { assertEquals(1, it.ex!!.opts.count { o -> o.ok }, sid) }
                ply.steps.filter { it.type == "try" }.forEach { assertEquals(1, it.opts.count { o -> o.ok }, sid) }
            }
        }
    }

    @Test fun threeRightRaiseTheLevelTwoWrongLowerItAndMistakesComeBackWithOtherNumbers() {
        val ply = station("g9", "g4"); toQuestions(ply)
        val levels = ArrayList<Int>()
        repeat(3) { levels += level(ply); hit(ply) }
        repeat(2) { levels += level(ply); miss(ply) }
        levels += level(ply); hit(ply)
        assertEquals(listOf(1, 1, 1, 2, 2, 1), levels)
        // the fix round: the two missed questions, with other numbers
        val missed = ply.tries.filter { it.result == "bad" }.map { it.item }
        repeat(2) { k -> assertTrue(ply.cur!!.twin); assertEquals(itemBase(missed[k]), itemBase(ply.cur!!.q!!)); assertNotEquals(missed[k], ply.cur!!.q); hit(ply) }
        assertEquals("station-summary", EM.cur().id); assertEquals(0, EM.progress!!.open.size)
        assertEquals("alg-1-2", EM.progress!!.schedule.single().lesson)
    }

    @Test fun aStationLeftGoesOnWithTheQuestionsAlreadyAsked() {
        val a = station("g9", "g4"); toQuestions(a)
        hit(a); miss(a); hit(a); val asked = a.tries.map { it.item }
        assertTrue(!a.leave())
        assertEquals(.5, D["path"]["g9"]["sections"][1]["stations"][0]["progress"].dbl)
        val b = station("g9", "g4")
        assertEquals(asked, b.steps.filter { it.type == null }.take(3).map { it.q }); assertEquals(listOf("done", "fix", "done", "todo"), b.segs.drop(3).take(4)); assertEquals(6, b.i)
        repeat(3) { hit(b) }
        assertTrue(b.cur!!.twin); assertEquals(itemBase(asked[1]), itemBase(b.cur!!.q!!)); hit(b)
        assertEquals("station-summary", EM.cur().id); assertTrue("g4" in EM.progress!!.stations); assertEquals(0, EM.progress!!.open.size)
    }

    @Test fun withoutOpenQuestionsTheStationIsTheSites() {
        EM.drafts = false
        assertEquals(lesson("g9").map { it.q ?: it.type }, station("g9", "g4").steps.map { it.q ?: it.type }); assertEquals(4, questionsOf("LEARN", "g4"))
    }
}
