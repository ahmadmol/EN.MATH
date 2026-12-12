package com.ahmadmol.enmath.core.data

import com.ahmadmol.enmath.core.model.Copy

enum class RewardActivity { PRACTICE, GAME }

/**
 * One finished, saved session of one profile. [firstTry] holds the question or round ids right on the first try.
 * [gemEligible] marks the sessions the gems rule below covers (BAC practice keeps its existing per-set grant;
 * the G9 pilots state that they award no gems).
 */
data class RewardSession(val key: String, val activity: RewardActivity, val firstTry: Set<String>, val total: Int,
    val finishedAt: Long, val gemEligible: Boolean) {
    val perfect get() = total > 0 && firstTry.size == total
}

enum class AchievementId(val title: Copy, val target: Int) {
    FIRST_PRACTICE(Copy("First practice finished", "أول تدريب مكتمل"), 1),
    STREAK_3(Copy("3 learning days in a row", "3 أيام تعلّم متتالية"), 3),
    STREAK_7(Copy("7 learning days in a row", "7 أيام تعلّم متتالية"), 7),
    CORRECT_50(Copy("50 answers right on the first try", "50 إجابة صحيحة من أول محاولة"), 50),
    FIRST_GAME(Copy("First game finished", "أول لعبة مكتملة"), 1),
    PERFECT_SESSION(Copy("A perfect session", "جلسة كاملة بلا أخطاء"), 1)
}

data class Achievement(val id: AchievementId, val progress: Int) {
    val earned get() = progress >= id.target
}

data class RewardSummary(val xp: Int, val correct: Int, val streak: Int, val longestStreak: Int, val achievements: List<Achievement>) {
    val earned get() = achievements.count { it.earned }
}

/**
 * XP and achievements are derived from the profile's saved sessions, so they cannot be granted twice and need no
 * store of their own. Gems go through the existing ledger with its idempotent `PRACTICE:<key>` entries.
 */
object LearningRewards {
    const val XP_PER_CORRECT = 10

    fun sessions(state: LearningState, modern: ModernStudentData?, g9: G9StudyData?, nature: NaturePracticeData?): List<RewardSession> = buildList {
        StudentCatalog.attempts(state).filter { it.answers.values.any(String::isNotBlank) }.forEach { a ->
            // The saved score is already first-attempt scored.
            add(RewardSession("practice:${a.commandId ?: "${a.setId}:${a.timestamp}"}", RewardActivity.PRACTICE,
                (0 until a.correct.coerceIn(0, a.total)).map { "q$it" }.toSet(), a.total, a.timestamp, gemEligible = false))
        }
        g9?.attempts?.filter { it.record.answers.values.any(String::isNotBlank) }?.forEach { a ->
            add(RewardSession("g9-pilot:${a.record.commandId ?: a.record.timestamp}", RewardActivity.PRACTICE,
                (0 until a.record.correct.coerceIn(0, a.record.total)).map { "q$it" }.toSet(), a.record.total, a.record.timestamp, gemEligible = false))
        }
        nature?.attempts?.filter { it.answers.values.any(String::isNotBlank) }?.forEach { a ->
            add(RewardSession("nature:${a.id}", RewardActivity.PRACTICE, a.answers.keys - a.missed.keys - a.hints,
                a.answers.size, a.finishedAt, gemEligible = false))
        }
        modern?.results?.filter { r -> r.answers.values.any(String::isNotBlank) }?.forEach { r ->
            add(RewardSession("qa:${r.id}", RewardActivity.PRACTICE, r.independentCorrectIds, r.autoChecked.size,
                requireNotNull(r.finishedAt), gemEligible = true))
        }
        modern?.games?.forEach { g ->
            add(RewardSession("game:${g.id}", RewardActivity.GAME, g.firstTry, g.rounds.size, g.finishedAt, gemEligible = true))
        }
    }

    /** One XP key per (activity session, question or round): replaying a session cannot add XP. */
    fun xpKeys(sessions: List<RewardSession>): Set<String> = sessions.flatMap { s -> s.firstTry.map { "${s.key}:$it" } }.toSet()

    fun xp(sessions: List<RewardSession>) = xpKeys(sessions).size * XP_PER_CORRECT

    /** Same threshold as the existing BAC practice grant ([com.ahmadmol.enmath.core.localgems.LocalGemsPolicy.qualified]). */
    fun qualifies(session: RewardSession) = session.total > 0 && session.firstTry.size * 100L >= session.total * 80L

    fun gemSessions(sessions: List<RewardSession>) = sessions.filter { it.gemEligible && qualifies(it) }

    fun longestStreak(events: List<LearningDayEvent>): Int {
        var best = 0; var run = 0; var previous: Long? = null
        events.map { it.day }.distinct().sorted().forEach { day ->
            run = if (previous != null && day == previous!! + 1) run + 1 else 1
            best = maxOf(best, run); previous = day
        }
        return best
    }

    fun summary(sessions: List<RewardSession>, events: List<LearningDayEvent>, now: Long, zone: String): RewardSummary {
        val correct = xpKeys(sessions).size
        val longest = longestStreak(events)
        val achievements = listOf(
            Achievement(AchievementId.FIRST_PRACTICE, sessions.count { it.activity == RewardActivity.PRACTICE }),
            Achievement(AchievementId.STREAK_3, longest),
            Achievement(AchievementId.STREAK_7, longest),
            Achievement(AchievementId.CORRECT_50, correct),
            Achievement(AchievementId.FIRST_GAME, sessions.count { it.activity == RewardActivity.GAME }),
            Achievement(AchievementId.PERFECT_SESSION, sessions.count { it.perfect })
        )
        return RewardSummary(correct * XP_PER_CORRECT, correct, LearningStreak.current(events, now, zone), longest, achievements)
    }
}
