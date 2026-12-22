package com.ahmadmol.enmath.l3.sec.player

import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.ex.Answers
import com.ahmadmol.enmath.l3.ex.Drafts
import com.ahmadmol.enmath.l3.ex.Items
import com.ahmadmol.enmath.l3.ex.QT
import com.ahmadmol.enmath.l3.math.installMath
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** specs/progress-persistence.md: what the player hands to the student's log */
class PlyProgressTest {
    @BeforeTest fun start() {
        installMath(); registerPlayer()
        EM.st.stage = "g9"; EM.st.static = true; EM.boot("lesson", emptyMap(), "default"); EM.startProgress(emptyList())
    }
    @AfterTest fun stop() { EM.startProgress(null); EM.st.gems["g9"] = 120 }

    private fun answer(ply: Ply, right: Boolean) {
        val it = ply.item!!
        assertTrue(QT[it["type"].str]!!.demo(it, ply.qs!!, right))
        ply.doCheck()
    }

    @Test fun wrongTwiceIsAMistakeAndTheTwinFixesIt() {
        val ply = Ply(listOf(Step(q = "choice"), Step(q = "input")), PlyOpts(sid = "g1"))
        answer(ply, false); ply.fbRetry(); answer(ply, false); ply.fbNext()
        assertEquals(listOf("bad"), ply.tries.map { it.result })
        val q = Items.get("g9", "choice")
        assertNotNull(Answers.mine(q, ply.tries[0].mine)); assertNotNull(Answers.right(q))
        answer(ply, true); ply.fbNext()
        assertTrue(ply.tries[1].first)
        answer(ply, true)
        ply.fbNext()  // the twin, then the summary
        assertEquals(listOf("bad", "ok", "ok"), ply.tries.map { it.result })
        assertTrue(ply.tries[2].twin)
        assertEquals("station-summary", EM.cur().id)
        assertEquals("g1", EM.cur().p["sid"])
        val pr = EM.progress!!
        assertEquals(10 + 5 * ply.first, pr.xp)
        assertEquals(1, pr.streak); assertEquals(0, pr.open.size); assertEquals(1, pr.fixedToday)
        assertEquals("COMPLETED", D["path"]["g9"]["sections"][0]["stations"][0]["state"].str)
    }

    @Test fun leavingKeepsTheAnswersNotTheStation() {
        val ply = Ply(listOf(Step(q = "choice"), Step(q = "input")), PlyOpts(sid = "g1"))
        answer(ply, true); ply.fbNext(); ply.leave()
        val pr = EM.progress!!
        assertEquals(5, pr.xp); assertEquals(1, pr.answered); assertEquals(0, pr.streak)
        assertEquals("CURRENT", D["path"]["g9"]["sections"][0]["stations"][0]["state"].str)
    }

    /** closed after two answers, one wrong: opened again it goes on from the third, and the wrong one still comes back as a twin */
    @Test fun aStationGoesOnFromTheSameQuestion() {
        val steps = listOf(Step("concept"), Step(q = "choice"), Step(q = "input"), Step(q = "tf"))
        val a = Ply(steps, PlyOpts(sid = "g1"))
        a.advance(); answer(a, false); a.fbRetry(); answer(a, false); a.fbNext(); answer(a, true); a.fbNext()
        assertTrue(!a.leave())
        assertEquals(.5, D["path"]["g9"]["sections"][0]["stations"][0]["progress"].dbl)
        listOf("g9", "bac").forEach { st -> assertEquals(com.ahmadmol.enmath.l3.core.STATION_QUESTIONS, lesson(st).count { it.q != null }) }
        val b = Ply(steps, PlyOpts(sid = "g1", prior = EM.progress!!.unfinished("g1")))
        assertEquals("tf", b.cur?.q); assertEquals(listOf("done", "fix", "done", "todo"), b.segs.toList()); assertEquals(1, b.first)
        // closed again without answering: nothing is lost or counted twice
        assertTrue(!b.leave()); assertEquals(2, EM.progress!!.answered)
        b.auto("correct"); b.fb = null; b.res += "ok"; b.segs[3] = "done"; b.first++; b.fbNext()
        assertEquals("choice", b.cur?.q); assertTrue(b.cur!!.twin)
        answer(b, true); b.fbNext()
        val pr = EM.progress!!
        assertEquals("station-summary", EM.cur().id); assertEquals(4, EM.cur().p["total"]); assertEquals(0, pr.open.size)
        assertEquals(10 + 5 * b.first, pr.xp)
        assertEquals("COMPLETED", D["path"]["g9"]["sections"][0]["stations"][0]["state"].str)
        assertEquals(emptyList(), pr.unfinished("g1"))
    }

    /** closing on the sheet of the last answer finishes the station: there is nothing left to go on with */
    @Test fun leavingAfterTheLastAnswerFinishes() {
        val ply = Ply(listOf(Step(q = "choice")), PlyOpts(sid = "g1"))
        answer(ply, true)
        assertTrue(ply.leave()); assertEquals("station-summary", EM.cur().id); assertTrue("g1" in EM.progress!!.stations)
    }

    /** closed when only the fix round was left: it starts with the twin */
    @Test fun onlyTheTwinIsLeft() {
        val ply = Ply(listOf(Step(q = "choice"), Step(q = "input")), PlyOpts(sid = "g1", prior = listOf(com.ahmadmol.enmath.l3.core.Try("choice", "bad"), com.ahmadmol.enmath.l3.core.Try("input", "ok", first = true))))
        assertEquals("choice", ply.cur?.q); assertTrue(ply.cur!!.twin); assertEquals(3, ply.steps.size)
    }

    /** every draft lesson points at a lesson of the app's outline, except the three the outline does not list */
    @Test fun draftLessonsAreCurriculumLessons() {
        val lessons = Drafts.root["lessons"].list
        assertTrue(lessons.isNotEmpty())
        assertEquals(listOf("G9-H-U01-L01", "G9-H-U01-L04", "G9-H-U04-L01"), lessons.map { it["id"].str }.filter { Drafts.curriculumId(it) == null })
        lessons.forEach { l ->
            val (b, u, n) = (Drafts.curriculumId(l["id"].str) ?: return@forEach).split("-")
            val unit = D.root["curriculum"]["g9"].list.first { it["id"].str == b }["units"].list.first { it["n"].str == u }
            assertTrue(!unit["lessons"][n.toInt() - 1].isNull, l["id"].str)
        }
    }

    /** every wrong option of the draft bank can be shown again in the notebook */
    @Test fun draftAnswersCanBeShown() {
        Drafts.root["lessons"].list.flatMap { Drafts.playable(it["id"].str) }.forEach { key ->
            val q = Items.get("g9", key)
            if (q["type"].str in listOf("choice", "strategy", "tf", "input")) assertNotNull(Answers.right(q), key)
        }
    }
}
