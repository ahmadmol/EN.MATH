package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.localgems.*
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.core.navigation.Routes
import com.ahmadmol.enmath.features.student.homeGameRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

private class MemoryGems : LocalGemsStorage {
    val accounts = mutableMapOf<String, GemAccount>()
    @Synchronized override fun activate(owner: String, excluded: Set<String>, at: Long) =
        accounts.getOrPut(owner) { GemAccount(owner, at, excluded = excluded) }
    @Synchronized override fun read(owner: String) = accounts.getValue(owner)
    @Synchronized override fun change(owner: String, transform: (GemAccount) -> GemAccount) =
        transform(read(owner)).also { LocalGemsPolicy.validate(it); accounts[owner] = it }
}

class MathGamesAndRewardsTest {
    private val day = 86_400_000L
    private val base = 1_767_225_600_000L // 2026-01-01T00:00:00Z

    @Test fun generatedRoundsAreValidAndOnlyTheEngineAcceptsTheRightAnswer() {
        (1L..25L).forEach { seed ->
            MathGame.entries.forEach { game ->
                val rounds = MathGames.rounds(game, seed)
                assertEquals(MathGames.ROUNDS, rounds.size)
                assertEquals(rounds.size, rounds.map { it.id }.distinct().size)
                assertEquals(rounds, MathGames.rounds(game, seed)) // a saved session id regenerates the same rounds
                rounds.forEach { r ->
                    assertTrue("$game ${r.display}", Grader.validate(r.spec).isEmpty())
                    assertTrue("$game ${r.display} ${r.answer}", MathGames.check(r, r.answer).correct)
                    assertEquals("$game ${r.display} ${r.gates}", 1, r.gates.count { MathGames.check(r, it).correct })
                    assertTrue(r.answer in r.gates)
                }
            }
            val race = MathGames.rounds(MathGame.ALGEBRA_RACE, seed)
            race.forEach { r ->
                val x = r.answer.substringAfter("=").trim().toInt()
                assertTrue(r.display, MathGames.check(r, "$x").correct) // the bare value is accepted too
                assertFalse(r.display, MathGames.check(r, "x = ${x + 1}").correct)
            }
            // Difficulty rises: x + b = c, then ax + b = c, then a(x + b) = c.
            assertTrue(race.take(3).all { it.display.startsWith("x") })
            assertTrue(race.drop(6).all { "(" in it.display })
            MathGames.rounds(MathGame.FRACTION_SHIP, seed).forEach { r ->
                when (r.id.split(":")[1]) {
                    // An equal but unreduced fraction is not the reduced form.
                    "reduce" -> {
                        assertFalse(r.display, MathGames.check(r, r.display).correct)
                        val (p, q) = r.answer.split("/").map(String::toInt)
                        if ("${p * 2}/${q * 2}" != r.display)
                            assertEquals(r.display, GradeVerdict.CORRECT_BUT_FORM, MathGames.check(r, "${p * 2}/${q * 2}").verdict)
                    }
                    "equivalent" -> assertFalse(MathGames.check(r, "${r.answer.toInt() + 1}").correct)
                    else -> assertFalse(MathGames.check(r, r.gates.single { it != r.answer }).correct)
                }
            }
        }
    }

    @Test fun gameIsSavedOncePerProfileAndCountsOneLearningDayPerDay() {
        val files = mutableMapOf<String, FixturePreferences>()
        fun prefs(name: String) = files.getOrPut(name) { FixturePreferences() }.prefs
        val demo = LocalDemoRepository(false, ::prefs)
        demo.createLocalProfile("A", StudyStage.G9, false)
        val a = StudentCatalog.scope(demo.state.value)!!
        assertTrue(MathGames.available(demo.state.value))
        val repo = demo.studentExperience
        val rounds = MathGames.rounds(MathGame.ALGEBRA_RACE, 3).map { it.id }
        val result = GameResult(UUID.randomUUID().toString(), MathGame.ALGEBRA_RACE.id, rounds, rounds.take(9).toSet(), base, base + 60_000)
        assertEquals(ModernWrite.SAVED, repo.finishGame(a, result))
        assertEquals(ModernWrite.ALREADY_SAVED, repo.finishGame(a, result)) // finishing again changes nothing
        val second = result.copy(id = UUID.randomUUID().toString(), firstTry = rounds.take(4).toSet(), finishedAt = base + 120_000)
        assertEquals(ModernWrite.SAVED, repo.finishGame(a, second))
        assertEquals(ModernWrite.INVALID, repo.finishGame(a, result.copy(id = UUID.randomUUID().toString(), firstTry = setOf("not-a-round"))))
        assertEquals(ModernWrite.SAVED, repo.refreshLearningDays(a, base + day))
        assertEquals(ModernWrite.ALREADY_SAVED, repo.refreshLearningDays(a, base + day))
        val dataA = (repo.read(a) as ModernRead.Ready).data
        assertEquals(1, dataA.events.count { it.id.startsWith("game:") })
        assertEquals(9, MathGames.best(dataA.games, MathGame.ALGEBRA_RACE))
        assertNull(MathGames.best(dataA.games, MathGame.FRACTION_SHIP))
        assertEquals(130, LearningRewards.xp(LearningRewards.sessions(demo.state.value, dataA, null, null)))

        // Another profile sees none of it.
        demo.createLocalProfile("B", StudyStage.G9, false)
        val b = StudentCatalog.scope(demo.state.value)!!
        assertNotEquals(a.ownerId, b.ownerId)
        val dataB = (repo.read(b) as ModernRead.Ready).data
        assertTrue(dataB.games.isEmpty())
        assertNull(MathGames.best(dataB.games, MathGame.ALGEBRA_RACE))
        assertEquals(ModernRead.OwnerChanged, repo.read(a))
        demo.selectLocalProfile(a.ownerId)
        val back = StudentCatalog.scope(demo.state.value)!!
        assertEquals(9, MathGames.best((repo.read(back) as ModernRead.Ready).data.games, MathGame.ALGEBRA_RACE))
    }

    @Test fun gamesStayOutOfReleaseBuilds() {
        val files = mutableMapOf<String, FixturePreferences>()
        fun prefs(name: String) = files.getOrPut(name) { FixturePreferences() }.prefs
        val release = LocalDemoRepository(false, false, ::prefs)
        release.createLocalProfile("A", StudyStage.G9, false)
        assertFalse(MathGames.available(release.state.value))
        val scope = StudentCatalog.scope(release.state.value)!!
        val rounds = MathGames.rounds(MathGame.FRACTION_SHIP, 1).map { it.id }
        assertEquals(ModernWrite.INVALID, release.studentExperience.finishGame(scope,
            GameResult(UUID.randomUUID().toString(), MathGame.FRACTION_SHIP.id, rounds, emptySet(), base, base)))
        assertEquals(Routes.FractionShip, homeGameRoute("G9-ALG-U01"))
        assertEquals(Routes.AlgebraRace, homeGameRoute("G9-ALG-U03"))
        val units = SourceCurricula.forStage(StudyStage.G9).units.map { it.id }
        assertTrue(units.containsAll(listOf("G9-ALG-U01", "G9-ALG-U03")))
    }

    @Test fun gemsAreGrantedOncePerQualifyingSessionThroughTheLedger() {
        val storage = MemoryGems()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val learner = LocalLearner("00000000-0000-4000-8000-0000000000a1", "G9", StudyStage.G9, false)
            val state = LearningState(user = learner.user())
            val gems = LocalGemsCoordinator(storage, scope, { "" }, { base + day })
            gems.bind(state)
            val owner = learner.id
            fun session(key: String, right: Int, at: Long, activity: RewardActivity = RewardActivity.GAME, eligible: Boolean = true) =
                RewardSession(key, activity, (0 until right).map { "r$it" }.toSet(), 10, at, eligible)
            val sessions = listOf(
                session("game:g1", 8, base + day),                 // 80%: qualifies
                session("qa:q1", 10, base + day + 1, RewardActivity.PRACTICE), // perfect practice: qualifies
                session("game:g2", 7, base + day + 2),             // 70%: no gems
                session("practice:bac", 10, base + day + 3, RewardActivity.PRACTICE, eligible = false), // existing BAC rule
                session("game:old", 10, base - day)                // before this profile's gems were activated
            )
            fun settled(rewards: Int) {
                val until = System.currentTimeMillis() + 5_000
                while (gems.ui.value.account?.rewards?.size != rewards && System.currentTimeMillis() < until) Thread.sleep(10)
            }
            settled(0)
            gems.sessions(state, sessions)
            settled(2)
            gems.sessions(state, sessions) // replay: nothing new
            Thread.sleep(300)
            val account = storage.read(owner)
            assertEquals(GemReward.PRACTICE.units * 2, account.balance)
            assertEquals(setOf("PRACTICE:game:g1", "PRACTICE:qa:q1"), account.rewards.map { it.key }.toSet())
            // Gems never come from a manual grant: only sessions with a qualifying first-try score.
            assertEquals(listOf("game:g1", "qa:q1"), LearningRewards.gemSessions(sessions).filter { it.finishedAt >= base }.map { it.key })
        } finally { scope.cancel() }
    }

    @Test fun xpCountsEachFirstTryOnceAndAchievementsAreDerived() {
        val zone = "UTC"
        fun events(vararg days: Long) = days.map { LearningDayEvent("e$it", base + it * day, LearningStreak.day(base + it * day, zone)) }
        val game = RewardSession("game:a", RewardActivity.GAME, setOf("r1", "r2"), 10, base, true)
        val practice = RewardSession("qa:b", RewardActivity.PRACTICE, (1..6).map { "q$it" }.toSet(), 6, base, true)
        // The same session listed twice (a replay) adds no XP.
        assertEquals(80, LearningRewards.xp(listOf(game, practice, game)))
        val empty = LearningRewards.summary(emptyList(), emptyList(), base, zone)
        assertEquals(0, empty.xp); assertEquals(0, empty.earned)
        val some = LearningRewards.summary(listOf(game, practice), events(0, 1, 2, 4), base + 4 * day, zone)
        val earned = some.achievements.filter { it.earned }.map { it.id }.toSet()
        assertEquals(setOf(AchievementId.FIRST_PRACTICE, AchievementId.FIRST_GAME, AchievementId.PERFECT_SESSION, AchievementId.STREAK_3), earned)
        assertEquals(3, some.longestStreak); assertEquals(1, some.streak)
        val many = (1..5).map { RewardSession("game:$it", RewardActivity.GAME, (1..10).map { r -> "r$r" }.toSet(), 10, base, true) }
        val full = LearningRewards.summary(many, events(0, 1, 2, 3, 4, 5, 6), base + 6 * day, zone)
        assertEquals(500, full.xp)
        assertTrue(full.achievements.single { it.id == AchievementId.CORRECT_50 }.earned)
        assertTrue(full.achievements.single { it.id == AchievementId.STREAK_7 }.earned)
        assertFalse(full.achievements.single { it.id == AchievementId.FIRST_PRACTICE }.earned)
    }

    @Test fun finishedDraftSessionsGiveXpAndCountTheirAutoCheckedQuestions() {
        val draft = QaDraft(UUID.randomUUID().toString(), "G9-ALG-U01-L02", startedAt = 0, finishedAt = 10,
            answers = mapOf("a" to "1", "b" to "2", "c" to "3"), hints = setOf("c"),
            submissions = listOf(
                QaSubmission("a", "1", DraftGrade.CORRECT, 1),
                QaSubmission("b", "0", DraftGrade.INCORRECT, 2), QaSubmission("b", "2", DraftGrade.CORRECT, 3),
                QaSubmission("c", "3", DraftGrade.CORRECT, 4),
                QaSubmission("d", "w", DraftGrade.NEEDS_TEACHER_REVIEW, 5)))
        val s = LearningRewards.sessions(LearningState(), ModernStudentData(results = listOf(draft)), null, null).single()
        assertEquals(setOf("a"), s.firstTry)
        assertEquals(3, s.total)
        assertEquals(10, LearningRewards.xp(listOf(s)))
        assertFalse(LearningRewards.qualifies(s))
    }
}
