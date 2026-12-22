package com.ahmadmol.enmath.l3.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** specs/progress-persistence.md: the rules, and what the screens read */
class ProgressTest {
    private val day = 20809L  // Tuesday 2026-12-22
    private fun ses(d: Long, kind: String = "station", sid: String? = null, xp: Int = 0, gems: Int = 0, min: Int = 5, tries: List<Try> = emptyList(), stage: String = "g9") =
        Session(stage, d, kind, sid, min, xp, gems, tries)
    private fun ok(n: Int, lesson: String = "alg-1-1", first: Boolean = true) = List(n) { Try("q$it", "ok", first = first, lesson = lesson) }

    private val clock0 = EM.today
    @AfterTest fun reset() { EM.today = clock0; EM.st.stage = "g9"; EM.st.gems["g9"] = 120; EM.startProgress(null) }

    @Test fun calendar() {
        assertEquals(Triple(2026, 12, 22), Progress.civil(day))
        assertEquals(Triple(2028, 2, 29), Progress.civil(21243))
        assertEquals(Triple(1970, 1, 1), Progress.civil(0))
        assertEquals(3, Progress.weekday(day))
    }

    @Test fun levelsMatchTheDemoStudents() {
        assertEquals(1, Progress.levelOf(0)); assertEquals(1, Progress.levelOf(119)); assertEquals(2, Progress.levelOf(120))
        assertEquals(7, Progress.levelOf(1240)); assertEquals(14, Progress.levelOf(3980))
    }

    @Test fun streakSurvivesUntilTodayIsOver() {
        fun s(vararg d: Long) = Progress(d.map { ses(it) }, day)
        assertEquals(3, s(day - 2, day - 1, day).streak)
        assertEquals(2, s(day - 2, day - 1).streak)
        assertEquals(0, s(day - 3, day - 2).streak)
        assertEquals(2, s(day - 3, day - 2).longest)
        assertEquals(0, Progress(listOf(ses(day, "game"), ses(day, "left"), ses(day, "focus")), day).streak)
    }

    @Test fun weekStartsOnSaturday() {
        val p = Progress(listOf(ses(day - 4, min = 9), ses(day - 3, min = 7), ses(day, min = 5), ses(day, "focus", min = 25)), day)
        assertEquals(listOf(7, 0, 0, 30, 0, 0, 0), p.week)
        assertEquals(2, p.weekDays)
    }

    @Test fun gemsStopAtTheCaps() {
        assertEquals(5, Progress(listOf(ses(day, gems = 35)), day).allowGems(10))
        assertEquals(0, Progress(listOf(ses(day - 3, gems = 40), ses(day - 2, gems = 40), ses(day - 1, gems = 40)), day).allowGems(10))
        assertEquals(10, Progress(listOf(ses(day - 1, gems = 40)), day).allowGems(10))
    }

    @Test fun masteryNeedsSixOwnAnswersAndTwoDays() {
        assertEquals(0, Progress(emptyList(), day).mastery("alg-1-1"))
        assertEquals(1, Progress(listOf(ses(day, tries = ok(5))), day).mastery("alg-1-1"))
        assertEquals(2, Progress(listOf(ses(day, tries = ok(6))), day).mastery("alg-1-1"))
        assertEquals(3, Progress(listOf(ses(day - 1, tries = ok(3)), ses(day, tries = ok(3))), day).mastery("alg-1-1"))
        val hinted = ok(6).map { it.copy(hinted = true) }
        assertEquals(1, Progress(listOf(ses(day, tries = hinted)), day).mastery("alg-1-1"))
        val two = listOf(ses(day - 1, tries = ok(4)), ses(day, tries = ok(4) + Try("z", "bad", lesson = "alg-1-1") + Try("y", "bad", lesson = "alg-1-1")))
        assertEquals(1, Progress(two, day).mastery("alg-1-1"))
    }

    @Test fun mistakeIsFixedOnlyByATwin() {
        val bad = ses(day - 1, tries = listOf(Try("choice", "bad", mine = "opt:1"), Try("tf", "help")))
        assertEquals(listOf("tf", "choice"), Progress(listOf(bad), day).open.map { it.item })
        val again = ses(day, tries = listOf(Try("choice", "ok", first = true)))
        assertEquals(2, Progress(listOf(bad, again), day).open.size)
        val fixed = Progress(listOf(bad, again, ses(day, "fix", tries = listOf(Try("choice", "ok", twin = true)))), day)
        assertEquals(listOf("tf"), fixed.open.map { it.item })
        assertEquals(1, fixed.fixedToday)
        val relapse = Progress(fixed.sessions + ses(day, tries = listOf(Try("choice", "bad"))), day)
        assertEquals(2, relapse.open.size)
        assertEquals("opt:1", relapse.open.first().mine)
    }

    private fun states(stage: String) = D["path"][stage]["sections"].list.flatMap { it["stations"].list }.map { it["state"].str }

    @Test fun screensReadTheStudentsNumbers() {
        val now = EM.today; EM.today = { day }
        try {
            EM.startProgress(emptyList())
            assertEquals(0, EM.me()["xp"].int); assertEquals(1, EM.me()["level"].int); assertEquals(120, EM.me()["xpTo"].int)
            assertEquals("نور", EM.me()["name"]["ar"].str)
            assertEquals(listOf("CURRENT", "LOCKED", "LOCKED"), states("g9").take(3))
            assertEquals("LOCKED", states("bac")[2])
            assertEquals(0, D["mistakes"]["g9"].size)

            val s = EM.finish("station", ok(3, "x").map { it.copy(lesson = null) } + Try("choice", "bad", mine = "opt:1"), xp = 25, gems = 10)!!
            assertEquals("g1", s.sid); assertEquals("alg-1-1", s.tries[0].lesson); assertEquals(1, s.minutes)
            assertEquals(130, EM.st.gems["g9"])
            assertEquals(25, EM.me()["xp"].int); assertEquals(1, EM.me()["streak"].int); assertEquals(75, EM.me()["accuracy"].int)
            assertEquals(listOf("COMPLETED", "CURRENT", "LOCKED", "LOCKED"), states("g9").take(4))
            assertEquals(1, D["mistakes"]["g9"].size)
            assertEquals(1, D["curriculum"]["g9"][0]["units"][0]["lessons"][0][2].int)
            assertEquals(1, D["quests"]["g9"][0]["done"].int)
            assertEquals(0, D["students"]["bac"]["xp"].int)
            // an activity left half way keeps its answers, not the station
            EM.finish("left", ok(1), xp = 5)
            assertEquals("CURRENT", states("g9")[1]); assertEquals(30, EM.me()["xp"].int)
            // the next day the streak still stands, today's quests start over
            EM.today = { day + 1 }; EM.syncDay()
            assertEquals(1, EM.me()["streak"].int); assertEquals(0, D["quests"]["g9"][0]["done"].int)
        } finally { EM.today = now }
    }

    @Test fun wholePathCanBeFinished() {
        EM.startProgress(emptyList())
        listOf("g9", "bac").forEach { stage ->
            val all = D.root["path"][stage]["sections"].list.flatMap { it["stations"].list }
            EM.startProgress(all.map { ses(EM.today(), when (it["kind"].str) { "QUIZ" -> "quiz"; "UNIT_TEST" -> "unit"; else -> "station" }, it["id"].str, stage = stage, tries = ok(4)) })
            assertEquals(1, states(stage).count { it == "CURRENT" })
            assertTrue(states(stage).dropLast(1).all { it == "COMPLETED" })
        }
    }

    @Test fun draftAnswersCountInTestBuildsOnly() {
        val s = ses(EM.today(), "draft", xp = 40)
        EM.drafts = false; EM.startProgress(listOf(s)); assertEquals(0, EM.me()["xp"].int)
        EM.drafts = true; EM.startProgress(listOf(s)); assertEquals(40, EM.me()["xp"].int)
        EM.drafts = false
    }

    private fun shield(d: Long) = Session("g9", d, "buy", gems = -60, item = Progress.SHIELD)

    @Test fun aShieldCoversOneMissedDay() {
        val p = Progress(listOf(ses(day - 4), shield(day - 4), ses(day - 3), ses(day - 1)), day)
        assertEquals(3, p.streak); assertEquals(0, p.shields); assertEquals(setOf(day - 2), p.shielded)
        // two missed days need two
        assertEquals(0, Progress(listOf(ses(day - 4), shield(day - 4)), day).streak)
        assertEquals(3, Progress(List(5) { shield(day) }, day).shields)
        // spending does not touch the caps
        assertEquals(10, Progress(listOf(ses(day, gems = 30), shield(day)), day).allowGems(10))
    }

    @Test fun skillsComeBackAfterOneThreeSevenDays() {
        fun due(vararg log: Pair<Long, Boolean>) = Progress(log.map { (d, ok) -> ses(d, tries = listOf(Try("a", if (ok) "ok" else "bad", first = ok, lesson = "alg-1-1"))) }, day).schedule.single()
        assertEquals(day + 1, due(day to true).due)
        assertEquals(day + 2, due(day - 2 to true, day - 1 to true).due)       // 2 on time → 3 days
        assertEquals(day - 1, due(day - 2 to true).due)
        assertEquals(day + 7, due(day - 4 to true, day - 3 to true, day to true).due)
        assertEquals(day + 1, due(day - 4 to true, day - 3 to true, day to false).due)  // a miss starts over
        assertEquals(day + 2, due(day - 2 to true, day - 1 to true, day to true).due)   // early practice changes nothing
    }

    @Test fun aClosedStationGoesOnFromItsAnswers() {
        val a = Try("choice", "ok", first = true); val b = Try("input", "bad")
        val left = ses(day, "left", "g1", tries = listOf(a)); val end = ses(day, "station", "g1", tries = listOf(b))
        assertEquals(listOf(a), Progress(listOf(left), day).unfinished("g1"))
        assertEquals(emptyList(), Progress(listOf(left), day).unfinished("g2"))
        assertEquals(emptyList(), Progress(listOf(left, end), day).unfinished("g1"))
        assertEquals(listOf(a, b), Progress(listOf(left, end), day).answers("g1"))
        assertTrue("g1" !in Progress(listOf(left), day).stations)
        // a quiz that was not passed is taken again from the start
        EM.today = { day }; EM.startProgress(listOf(ses(day, sid = "g1"), ses(day, sid = "g2"), ses(day, "left", "g3", tries = ok(5))))
        val quiz = D["path"]["g9"]["sections"][0]["stations"][2]
        assertEquals("QUIZ", quiz["kind"].str); assertEquals("CURRENT", quiz["state"].str); assertTrue(quiz["progress"].isNull)
    }

    @Test fun examsAndGamesKeepTheirScores() {
        val p = Progress(listOf(
            Session("bac", day - 1, "exam", item = "full", score = 120, tries = listOf(Try("exam:1:0", "bad"))), Session("bac", day, "exam", item = "2", score = 40),
            Session("bac", day, "game", item = "g4", score = 30), Session("bac", day, "game", item = "g4", score = 20),
        ), day)
        assertEquals(listOf(120), p.exams.map { it.score }); assertEquals(30, p.best("g4")); assertEquals(0, p.best("g7"))
        assertEquals(0, p.mistakes.size); assertEquals(0, p.answered); assertEquals(2, p.streak)
    }

    @Test fun achievementsComeFromTheLog() {
        val week = (0..6).map { ses(day - 6 + it, tries = ok(2)) } + ses(day, "focus", min = 60)
        EM.today = { day }; EM.startProgress(week)
        val a = EM.achievements().associateBy { it["id"].str }
        assertTrue("a7" !in a)
        assertTrue(a.getValue("a3")["done"].bool); assertEquals("22 كانون الأول", a.getValue("a3")["date"]["ar"].str)
        assertTrue(a.getValue("a4")["done"].bool); assertTrue(a.getValue("a8")["done"].bool); assertEquals("20 كانون الأول", a.getValue("a8")["date"]["ar"].str)
        assertEquals(0, a.getValue("a1")["p"][0].int); assertTrue(!a.getValue("a2")["done"].bool)
        EM.startProgress(null)
        assertEquals(D.root["achievements"].list.count { !it["bac"].bool }, EM.achievements().size)
    }

    @Test fun theWeekFollowsTheLogAndTheStudyDays() {
        EM.today = { day }; EM.startProgress(listOf(ses(day - 2, sid = "g1", min = 6, tries = ok(2) + Try("z", "bad", lesson = "alg-1-1"))))
        val w = EM.week()!!
        assertEquals(7, w.size)
        assertTrue(w[0].missed); assertTrue(w[1].done); assertTrue(w[2].missed); assertTrue(w[3].today); assertTrue(w[6].rest)
        assertEquals(D.root["path"]["g9"]["sections"][0]["stations"][0].ae, w[1].items.single().title)
        assertEquals("g2", w[3].items.first().p["sid"]); assertEquals("quiz-start", stationRoute(D["path"]["g9"]["sections"][0]["stations"][2].let { J.of(it.entries.associate { e -> e.first to e.second.raw } + ("state" to "CURRENT")) }).first)
        assertTrue(w[3].items.any { it.go == "fix-round" })
        EM.studyDays = List(7) { it == 3 }
        assertTrue(EM.week()!![4].rest); EM.st.prefs.clear()
    }

    @Test fun energyComesBackWithTime() {
        var t = 1000L; val clock = Energy.clock; Energy.clock = { t }
        try {
            EM.startProgress(emptyList())
            assertEquals(5, Energy.now()); repeat(6) { Energy.spend() }; assertEquals(0, Energy.now()); assertEquals(30, Energy.next())
            t += 40; assertEquals(1, Energy.now()); assertEquals(20, Energy.next())
            Energy.spend(); t += 20; assertEquals(1, Energy.now())  // the 10 minutes already waited count
            Energy.fill(); assertEquals(2, Energy.now()); t += 1000; assertEquals(5, Energy.now())
        } finally { Energy.clock = clock; EM.st.prefs.clear() }
    }

    @Test fun theDaysQuestsPayOnceAndNeverBlock() {
        fun quests() = D["quests"]["g9"].list.map { it["done"].int to it["idle"].bool }
        EM.today = { day }; EM.st.gems["g9"] = 0
        EM.startProgress(emptyList()); assertEquals(listOf(0 to false, 0 to false, 0 to false), quests())
        // a clean station: no mistake to fix, nothing due, so the day is complete
        EM.finish("station", ok(3), 25, 10, "g1", 5)
        assertEquals(listOf(1 to false, 2 to true, 1 to true), quests().mapIndexed { i, q -> q.first to (i > 0) })
        assertEquals(25, EM.st.gems["g9"]); assertEquals(15, EM.progress!!.sessions.single { it.kind == "quests" }.gems)
        // a mistake after it does not take the day back, and nothing is paid twice
        EM.finish("station", listOf(Try("z", "bad")), 10, 10, "g2", 5); EM.finish("fix", listOf(Try("z", "ok", twin = true)), 20)
        assertEquals(35, EM.st.gems["g9"]); assertEquals(1, EM.progress!!.sessions.count { it.kind == "quests" }); assertEquals(3, EM.me()["dailyDone"].int)
        // open mistakes do hold it
        EM.startProgress(emptyList()); EM.finish("station", listOf(Try("z", "bad")), 10, 10, "g1", 5)
        assertEquals(0 to false, quests()[1]); assertEquals(0, EM.progress!!.sessions.count { it.kind == "quests" })
        EM.st.gems["g9"] = 120
    }

    private fun marks(right: Int, of: Int) = List(of) { Try("q$it", if (it < right) "ok" else "bad", first = it < right) }
    private fun st(id: String) = D["path"]["g9"]["sections"].list.flatMap { it["stations"].list }.first { it["id"].str == id }

    @Test fun theNextStationOpensOnlyAfterAPass() {
        EM.today = { day }; val two = listOf(ses(day, sid = "g1"), ses(day, sid = "g2"))
        // 1 of 8 in the quiz: it stays the current station and says what it needs
        EM.startProgress(two + ses(day, "quiz", "g3", tries = marks(1, 8)))
        assertEquals(listOf("COMPLETED", "COMPLETED", "CURRENT", "LOCKED", "LOCKED"), states("g9").take(5))
        assertEquals(60, st("g3")["need"].int); assertEquals(13, st("g3")["best"].int); assertEquals(0, st("g3")["stars"].int)
        assertTrue("60%" in st("g4")["why"]["ar"].str)
        // a later try passes, and a worse one after it takes nothing back
        EM.startProgress(two + ses(day, "quiz", "g3", tries = marks(1, 8)) + ses(day, "quiz", "g3", tries = marks(5, 8)) + ses(day, "quiz", "g3", tries = marks(2, 8)))
        assertEquals(listOf("COMPLETED", "CURRENT", "LOCKED"), states("g9").subList(2, 5)); assertEquals(1, st("g3")["stars"].int)
        // skipping it with a test-out opens the next one too
        EM.startProgress(two + ses(day, "testout", "g3", tries = marks(8, 8))); assertEquals("CURRENT", states("g9")[3])
        // the unit test needs 70 %
        val p = Progress(listOf(ses(day, "unit", "g13", tries = marks(8, 12)), ses(day, "unit", "x", tries = marks(9, 12))), day)
        assertTrue(!p.passed("g13", "UNIT_TEST")); assertTrue(p.passed("x", "UNIT_TEST"))
    }

    @Test fun whatAnOlderRuleOpenedStaysOpen() {
        EM.today = { day }
        // a failed quiz with finished stations after it: the student goes on, and can still take it again
        EM.startProgress(listOf(ses(day, sid = "g1"), ses(day, sid = "g2"), ses(day, "quiz", "g3", tries = marks(1, 8)), ses(day, sid = "g4"), ses(day, "review", "g5"), ses(day, "game", "g6")))
        assertEquals(listOf("AVAILABLE", "COMPLETED", "COMPLETED", "COMPLETED", "CURRENT", "LOCKED"), states("g9").subList(2, 8))
        assertEquals("g7", EM.week()!!.first { it.today }.items.first { !it.ok }.p["sid"])
    }

    @Test fun gamesAndChallengesNeverHoldThePathBack() {
        EM.today = { day }; val to5 = listOf(ses(day, sid = "g1"), ses(day, sid = "g2"), ses(day, "quiz", "g3", tries = marks(8, 8)), ses(day, sid = "g4"), ses(day, "review", "g5"))
        EM.startProgress(to5); assertEquals(listOf("CURRENT", "AVAILABLE", "LOCKED"), states("g9").subList(5, 8))
        EM.startProgress(to5 + ses(day, sid = "g7")); assertEquals(listOf("AVAILABLE", "COMPLETED", "CURRENT", "LOCKED"), states("g9").subList(5, 9))
    }

    @Test fun starsFollowTheFirstAttempts() {
        fun stars(vararg log: Session) = Progress(log.toList(), day).stars("g1", "LEARN")
        val hint = Try("h", "ok", first = true, hinted = true); val twin = Try("q3", "ok", twin = true)
        assertEquals(0, stars()); assertEquals(3, stars(ses(day, sid = "g1", tries = marks(4, 4)))); assertEquals(2, stars(ses(day, sid = "g1", tries = marks(3, 4) + twin)))
        assertEquals(1, stars(ses(day, sid = "g1", tries = marks(2, 4)))); assertEquals(2, stars(ses(day, sid = "g1", tries = marks(3, 3) + hint)))
        // the part it was left in counts, the best run stays
        assertEquals(1, stars(ses(day, "left", "g1", tries = marks(0, 2)), ses(day, sid = "g1", tries = marks(2, 2))))
        assertEquals(3, stars(ses(day, sid = "g1", tries = marks(4, 4)), ses(day, sid = "g1", tries = marks(1, 4))))
        assertEquals(null, Progress(emptyList(), day).stars("g6", "GAME"))
    }

    @Test fun theExamDateIsTheStudentsOwn() {
        EM.today = { day }; EM.startProgress(emptyList()); EM.st.stage = "bac"
        assertEquals("الخميس 20 أيار 2027", EM.me()["examDate"]["ar"].str); assertEquals(149, EM.me()["examDays"].int)
    }

    @Test fun deletingEverythingStartsOver() {
        EM.today = { day }; EM.startProgress(listOf(ses(day, xp = 50))); EM.st.name = "س"; EM.st.onboarded = true
        EM.buy("fr-sky", 50); assertEquals(70, EM.st.gems["g9"]); assertEquals(-50, EM.progress!!.sessions.last().gems)
        while (EM.unsaved.tryReceive().isSuccess) Unit
        EM.wipe()
        assertEquals(0, EM.progress!!.xp); assertEquals(0, EM.st.gems["g9"]); assertEquals(null, EM.st.name); assertEquals(false, EM.st.onboarded)
        val last = EM.unsaved.tryReceive(); assertTrue(last.isSuccess); assertEquals(null, last.getOrNull())
        EM.st.gems["bac"] = 85
    }
}
