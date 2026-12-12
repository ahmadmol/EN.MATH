package com.ahmadmol.enmath.characterization

import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.localgems.*
import com.ahmadmol.enmath.core.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

/** S00: local gems ledger (SQLite) behaviour on top of the legacy-v1 multi-profile fixture. */
class LegacyV1GemsCharacterizationTest : LegacyV1Test() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    @After fun cancel() = scope.cancel()

    private val day = 86_400_000L
    /** Monday 2026-03-02 12:00 Asia/Damascus: after activation, no fixture rewards in that week. */
    private val monday = 1_772_442_000_000L

    private fun bacRepo(): Pair<LocalDemoRepository, String> {
        val repo = load(); LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        return repo to repo.state.value.user!!.localId!!
    }
    private fun coordinator(repo: LocalDemoRepository) =
        LocalGemsCoordinator(gems(), scope, { "" }, { LegacyV1.FIXED_WALL }).also {
            it.bind(repo.state.value); LegacyV1.awaitUi(it) { ui -> ui.account != null }
        }
    private fun deliverAll(repo: LocalDemoRepository, g: LocalGemsCoordinator) {
        val state = repo.state.value
        state.product.pendingGemEvents.forEach { e -> g.deliver(state, e) { repo.acknowledgeGem(e.owner, e.id) } }
        LegacyV1.awaitTrue("acknowledgements") { repo.state.value.product.pendingGemEvents.isEmpty() }
    }
    private fun answers(state: LearningState, set: PracticeSet) =
        set.questionIds.associateWith { id -> state.questions.first { it.id == id }.answer }

    @Test fun policyConstantsAreTheCurrentValues() {
        assertEquals(40, LocalGemsPolicy.DAILY_CAP)
        assertEquals(120, LocalGemsPolicy.WEEKLY_CAP)
        assertEquals(mapOf("LESSON" to 10, "MASTERY" to 20, "PRACTICE" to 5, "ASSIGNMENT" to 5, "WEEKLY" to 15),
            GemReward.entries.associate { it.name to it.units })
        assertEquals(mapOf("limits-guide-v1" to 40, "enrichment-review-v1" to 120), LocalGemCatalog.items.associate { it.id to it.price })
    }

    @Test fun replayingTheSameCommandIdRecordsNothingAndCreatesNoGemEvent() {
        val (repo, owner) = bacRepo()
        val vm = AppViewModel(repo)
        val set = repo.state.value.practiceSets.first()
        val before = repo.state.value.product
        assertTrue(vm.recordPractice(set.id, answers(repo.state.value, set), LegacyV1.BAC_PRACTICE_SECONDS,
            commandId = LegacyV1.BAC_PRACTICE_COMMAND))
        assertEquals(before, repo.state.value.product)
        assertFalse("same command id with a different payload is rejected",
            vm.recordPractice(set.id, answers(repo.state.value, set), 1, commandId = LegacyV1.BAC_PRACTICE_COMMAND))
        assertEquals(before, repo.state.value.product)
        assertEquals(15, gems().read(owner).balance)
    }

    @Test fun newCommandOnTheSameContentIsRecordedButTheLedgerKeyPreventsASecondAward() {
        val (repo, owner) = bacRepo()
        val vm = AppViewModel(repo)
        val set = repo.state.value.practiceSets.first()
        assertTrue(vm.recordPractice(set.id, answers(repo.state.value, set), 120, commandId = "s00-bac-practice-2"))
        assertEquals(2, repo.state.value.product.attempts.size)
        assertEquals(listOf("s00-bac-practice-2"), repo.state.value.product.pendingGemEvents.map { it.id })
        deliverAll(repo, coordinator(repo))
        val account = gems().read(owner)
        assertEquals(15, account.balance); assertEquals(2, account.rewards.size)
    }

    @Test fun deliveringTheSameEventTwiceAwardsOnce() {
        val (repo, owner) = bacRepo()
        val vm = AppViewModel(repo)
        val set = repo.state.value.practiceSets[1]
        assertTrue(vm.recordPractice(set.id, answers(repo.state.value, set), 120, commandId = "s00-bac-practice-3"))
        val state = repo.state.value; val event = state.product.pendingGemEvents.single()
        val g = coordinator(repo)
        var acks = 0
        repeat(2) { g.deliver(state, event) { acks++; repo.acknowledgeGem(event.owner, event.id) } }
        LegacyV1.awaitTrue("two deliveries") { acks == 2 }
        val account = gems().read(owner)
        assertEquals(20, account.balance)
        assertEquals(1, account.rewards.count { it.key == "PRACTICE:${set.id}" })
        assertTrue(repo.state.value.product.pendingGemEvents.isEmpty())
    }

    @Test fun dailyCapIsFortyAndACappedAwardIsRecordedWithZeroUnits() {
        val (_, owner) = bacRepo()
        val after = gems().change(owner) { acc ->
            (1..5).fold(acc) { a, i -> LocalGemsPolicy.award(a, GemReward.LESSON, "s00-daily-$i", monday + i) }
        }
        assertEquals(listOf(10, 10, 10, 10, 0), after.rewards.drop(2).map { it.units })
        assertEquals(15 + 40, after.balance)
        // The capped achievement keeps its zero-unit entry, so replaying it on another day mints nothing.
        val nextDay = gems().change(owner) { LocalGemsPolicy.award(it, GemReward.LESSON, "s00-daily-5", monday + day) }
        assertEquals(after, nextDay)
        assertEquals(after, gems().read(owner))
    }

    @Test fun weeklyCapIsOneHundredTwentyAcrossDaysOfTheSameWeek() {
        val (_, owner) = bacRepo()
        val after = gems().change(owner) { acc ->
            (0..3).fold(acc) { a, d -> (1..4).fold(a) { b, i -> LocalGemsPolicy.award(b, GemReward.LESSON, "s00-w-$d-$i", monday + d * day + i) } }
        }
        val added = after.rewards.drop(2)
        assertEquals(setOf(LocalGemsPolicy.week(monday)), added.map { it.week }.toSet())
        assertEquals(listOf(40, 40, 40, 0), added.groupBy { it.day }.values.map { list -> list.sumOf { it.units } })
        assertEquals(15 + 120, after.balance)
        val nextWeek = gems().change(owner) { LocalGemsPolicy.award(it, GemReward.PRACTICE, "s00-next-week", monday + 7 * day) }
        assertEquals(15 + 120 + 5, nextWeek.balance)
    }

    @Test fun weeklyAndMasteryRewardsAreNeverMintedAndPreActivationOrExcludedAwardsAreIgnored() {
        val (_, owner) = bacRepo()
        val account = gems().read(owner)
        assertSame(account, LocalGemsPolicy.award(account, GemReward.WEEKLY, LocalGemsPolicy.week(monday), monday))
        assertSame(account, LocalGemsPolicy.award(account, GemReward.MASTERY, "limits", monday))
        assertSame(account, LocalGemsPolicy.award(account, GemReward.LESSON, "s00-early", account.activatedAt - 1))
        val excluded = account.copy(excluded = setOf("LESSON:s00-excluded"))
        assertSame(excluded, LocalGemsPolicy.award(excluded, GemReward.LESSON, "s00-excluded", monday))
    }

    @Test fun ledgerIsAppendOnlyAndRejectsInconsistentBalances() {
        val (_, owner) = bacRepo()
        val before = gems().read(owner)
        assertThrows(IllegalStateException::class.java) { gems().change(owner) { it.copy(balance = 99) } }
        assertThrows(IllegalStateException::class.java) { gems().change(owner) { it.copy(rewards = it.rewards.drop(1), balance = 5) } }
        assertThrows(IllegalStateException::class.java) { gems().change(owner) { it.copy(activatedAt = 0) } }
        assertEquals(before, gems().read(owner))
    }

    @Test fun unlockNeedsEarnedBalanceAndActivationIsIdempotent() {
        val (repo, owner) = bacRepo()
        assertThrows(InsufficientLocalGems::class.java) {
            gems().change(owner) { LocalGemsPolicy.unlock(it, LocalGemCatalog.items.first(), monday) }
        }
        val before = gems().read(owner)
        assertEquals(before, gems().activate(owner, setOf("LESSON:anything"), 0L))
        // Other profiles have no ledger rows until they are bound; the guest never gets an owner.
        val a = LegacyV1.profile(repo, LegacyV1.STUDENT_A)
        assertEquals(a.id, LocalGemsPolicy.owner(a.user()))
        assertThrows(IllegalStateException::class.java) { gems().read(a.id) }
        assertNull(LocalGemsPolicy.owner(LegacyV1.profile(repo, LegacyV1.GUEST).user()))
    }
}
