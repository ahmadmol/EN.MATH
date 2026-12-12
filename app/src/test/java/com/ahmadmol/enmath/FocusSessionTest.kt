package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.navigation.Routes
import com.ahmadmol.enmath.core.navigation.showStudentNavigation
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class FocusSessionTest {
    private class FakeClock(var wall: Long = 1_700_000_000_000L, var elapsed: Long = 50_000L) : FocusClock {
        override fun wallNow() = wall
        override fun elapsedRealtime() = elapsed
        fun advance(ms: Long) { wall += ms; elapsed += ms }
        fun reboot(newElapsed: Long = 100L) { elapsed = newElapsed; wall += 60_000L }
        fun skewWall(ms: Long) { wall += ms }
    }

    private class Stores(private val clock: FakeClock = FakeClock()) {
        val files = mutableMapOf<String, FixturePreferences>()
        fun prefs(name: String) = files.getOrPut(name) { FixturePreferences() }.prefs
        fun repo() = LocalDemoRepository(false, ::prefs)
        fun focus(r: LocalDemoRepository = repo()) = FocusSessionRepository(::prefs, { r.state.value }, clock)
        fun restart(): LocalDemoRepository {
            files.replaceAll { _, old -> FixturePreferences(old.file) }
            return repo()
        }
    }

    @Test fun defaultGoalIsReducedFractionsForGrade9() {
        val goal = FocusSessionEngine.defaultGoal(StudyStage.G9)
        assertEquals(Grade9Pilot.lessonId, goal.lessonId)
        assertTrue(goal.approvedPractice)
        assertTrue(goal.title.contains("كسور") || goal.title.contains("مراجعة"))
    }

    @Test fun pauseDoesNotCountTowardFocusAndResumeContinues() {
        val clock = FakeClock()
        val stores = Stores(clock)
        val r = stores.repo()
        r.createLocalProfile("Focus", StudyStage.G9, false)
        val scope = StudentCatalog.scope(r.state.value)!!
        val focus = stores.focus(r)
        val goal = FocusSessionEngine.defaultGoal(StudyStage.G9)
        assertEquals(FocusWrite.SAVED, focus.prepare(scope, goal, FocusDefaults.FOCUS_25_MS))
        val id = (focus.read(scope) as FocusRead.Ready).store.active!!.id
        assertEquals(FocusWrite.SAVED, focus.start(scope, id))
        clock.advance(5 * 60_000L)
        assertEquals(FocusWrite.SAVED, focus.pause(scope, id))
        val paused = (focus.read(scope) as FocusRead.Ready).store.active!!
        assertEquals(FocusSessionStatus.PAUSED, paused.status)
        assertEquals(5 * 60_000L, paused.accumulatedFocusMs)
        clock.advance(10 * 60_000L) // idle pause must not count
        assertEquals(5 * 60_000L, FocusSessionEngine.currentAccumulated(paused, clock))
        assertEquals(FocusWrite.SAVED, focus.resume(scope, id))
        clock.advance(3 * 60_000L)
        assertEquals(FocusWrite.SAVED, focus.pause(scope, id))
        val again = (focus.read(scope) as FocusRead.Ready).store.active!!
        assertEquals(8 * 60_000L, again.accumulatedFocusMs)
    }

    @Test fun earlyFinishSavesActualTimeWithoutAutoMastery() {
        val clock = FakeClock()
        val stores = Stores(clock)
        val r = stores.repo()
        r.createLocalProfile("Focus", StudyStage.G9, false)
        val scope = StudentCatalog.scope(r.state.value)!!
        val focus = stores.focus(r)
        assertEquals(FocusWrite.SAVED, focus.prepare(scope, FocusSessionEngine.defaultGoal(StudyStage.G9), FocusDefaults.FOCUS_25_MS))
        val id = (focus.read(scope) as FocusRead.Ready).store.active!!.id
        focus.start(scope, id)
        clock.advance(7 * 60_000L)
        assertEquals(FocusWrite.SAVED, focus.finish(scope, id))
        val done = (focus.read(scope) as FocusRead.Ready).store.history.single()
        assertEquals(FocusSessionStatus.FINISHED, done.status)
        assertEquals(7 * 60_000L, done.accumulatedFocusMs)
        assertFalse(done.timerCompletedNaturally)
        assertNull(done.outcome)
        assertEquals(FocusWrite.SAVED, focus.recordOutcome(scope, id, FocusOutcome.PARTIAL))
        assertEquals(FocusOutcome.PARTIAL, (focus.read(scope) as FocusRead.Ready).store.history.single().outcome)
        // Self-report must not mutate learning commands / gems / streaks.
        assertTrue(r.state.value.product.learningCommands.isEmpty())
        assertTrue(r.state.value.product.pendingGemEvents.isEmpty())
        assertEquals(FocusWrite.ALREADY_SAVED, focus.recordOutcome(scope, id, FocusOutcome.PARTIAL))
        assertEquals(FocusWrite.INVALID, focus.recordOutcome(scope, id, FocusOutcome.COMPLETED))
    }

    @Test fun naturalTimerCompleteDoesNotAutoFinishGoal() {
        val clock = FakeClock()
        val stores = Stores(clock)
        val r = stores.repo()
        r.createLocalProfile("Focus", StudyStage.G9, false)
        val scope = StudentCatalog.scope(r.state.value)!!
        val focus = stores.focus(r)
        focus.prepare(scope, FocusSessionEngine.defaultGoal(StudyStage.G9), FocusDefaults.FOCUS_25_MS)
        val id = (focus.read(scope) as FocusRead.Ready).store.active!!.id
        focus.start(scope, id)
        clock.advance(FocusDefaults.FOCUS_25_MS)
        // read()/restore may already fold a completed segment; markTimerNatural stays idempotent.
        val marked = focus.markTimerNatural(scope, id)
        assertTrue(marked == FocusWrite.SAVED || marked == FocusWrite.ALREADY_SAVED)
        val active = (focus.read(scope) as FocusRead.Ready).store.active!!
        assertEquals(FocusSessionStatus.PAUSED, active.status)
        assertTrue(active.timerCompletedNaturally)
        assertNull(active.outcome)
        assertNull((focus.read(scope) as FocusRead.Ready).store.history.find { it.id == id })
    }

    @Test fun restoreSurvivesProcessRestartAndBlocksRebootCredit() {
        val clock = FakeClock()
        val stores = Stores(clock)
        var r = stores.repo()
        r.createLocalProfile("Focus", StudyStage.G9, false)
        val owner = r.state.value.user!!.localId!!
        val scope = StudentCatalog.scope(r.state.value)!!
        val focus = stores.focus(r)
        focus.prepare(scope, FocusSessionEngine.defaultGoal(StudyStage.G9), FocusDefaults.FOCUS_25_MS)
        val id = (focus.read(scope) as FocusRead.Ready).store.active!!.id
        focus.start(scope, id)
        clock.advance(4 * 60_000L)
        // Soft process death with trusted clocks — credit then continue.
        r = stores.restart()
        val restored = FocusSessionRepository(stores::prefs, { r.state.value }, clock)
        r.selectLocalProfile(owner)
        val after = (restored.read(StudentCatalog.scope(r.state.value)!!) as FocusRead.Ready).store.active!!
        assertTrue(after.accumulatedFocusMs >= 4 * 60_000L - 1)
        assertTrue(after.status == FocusSessionStatus.RUNNING || after.status == FocusSessionStatus.PAUSED)

        // Simulate reboot: elapsed realtime resets while wall advances.
        if (after.status == FocusSessionStatus.RUNNING) {
            // Force a RUNNING document with stale elapsed anchor.
        }
        clock.reboot(80L)
        val afterReboot = (restored.read(StudentCatalog.scope(r.state.value)!!) as FocusRead.Ready).store.active!!
        assertEquals(FocusSessionStatus.PAUSED, afterReboot.status)
        // Unverified reboot gap must not invent more than already credited focus.
        assertTrue(afterReboot.accumulatedFocusMs <= after.accumulatedFocusMs + FocusTimePolicy.SEGMENT_GRACE_MS)
    }

    @Test fun wallClockSkewPausesWithoutInventingFocus() {
        val clock = FakeClock()
        val session = FocusSession(
            id = UUID.randomUUID().toString(),
            ownerId = UUID.randomUUID().toString(),
            goal = FocusSessionGoal("t", FocusGoalType.PERSONAL),
            plannedFocusMs = FocusDefaults.FOCUS_25_MS,
            status = FocusSessionStatus.RUNNING,
            startedAtWall = clock.wall,
            lastResumedWall = clock.wall,
            segmentElapsedStart = clock.elapsed,
            lastElapsedRealtime = clock.elapsed,
            createdAtWall = clock.wall,
            updatedAtWall = clock.wall,
        )
        clock.elapsed += 30_000L
        clock.skewWall(10 * 60_000L) // wall jumps far beyond elapsed
        val restored = FocusSessionEngine.restore(session, clock)
        assertEquals(FocusSessionStatus.PAUSED, restored.status)
        assertEquals(0L, restored.accumulatedFocusMs)
    }

    @Test fun ownerIsolationAndSingleActiveSession() {
        val clock = FakeClock()
        val stores = Stores(clock)
        val r = stores.repo()
        val a = r.createLocalProfile("A", StudyStage.G9, false)
        val scopeA = StudentCatalog.scope(r.state.value)!!
        val focus = stores.focus(r)
        focus.prepare(scopeA, FocusSessionEngine.defaultGoal(StudyStage.G9), FocusDefaults.FOCUS_25_MS)
        val idA = (focus.read(scopeA) as FocusRead.Ready).store.active!!.id
        focus.start(scopeA, idA)
        assertEquals(FocusWrite.INVALID, focus.prepare(scopeA, FocusSessionGoal("other", FocusGoalType.PERSONAL), FocusDefaults.FOCUS_15_MS))

        val b = r.createLocalProfile("B", StudyStage.G9, false)
        val scopeB = StudentCatalog.scope(r.state.value)!!
        assertNull((focus.read(scopeB) as FocusRead.Ready).store.active)
        focus.prepare(scopeB, FocusSessionGoal("B goal", FocusGoalType.PERSONAL), FocusDefaults.FOCUS_15_MS)
        assertEquals("B goal", (focus.read(scopeB) as FocusRead.Ready).store.active!!.goal.title)

        r.selectLocalProfile(a.id)
        val back = (focus.read(StudentCatalog.scope(r.state.value)!!) as FocusRead.Ready).store.active!!
        assertEquals(idA, back.id)
        assertNotEquals(b.id, back.ownerId)
    }

    @Test fun focusRouteMapsToToolsTabAndDoesNotAddSixthTab() {
        assertEquals(5, Routes.modernStudentTabs.size)
        assertEquals(Routes.Tools, Routes.selectedTab(Routes.Focus))
        assertEquals(Routes.Tools, Routes.selectedTab("focus/lesson/${Grade9Pilot.lessonId}"))
        assertFalse(showStudentNavigation(Routes.Focus, listOf(Routes.Focus), true, StudyStage.G9))
    }

    @Test fun finishIsIdempotent() {
        val clock = FakeClock()
        val stores = Stores(clock)
        val r = stores.repo()
        r.createLocalProfile("Focus", StudyStage.G9, false)
        val scope = StudentCatalog.scope(r.state.value)!!
        val focus = stores.focus(r)
        focus.prepare(scope, FocusSessionEngine.defaultGoal(StudyStage.G9), FocusDefaults.FOCUS_25_MS)
        val id = (focus.read(scope) as FocusRead.Ready).store.active!!.id
        focus.start(scope, id)
        clock.advance(60_000L)
        assertEquals(FocusWrite.SAVED, focus.finish(scope, id))
        assertEquals(FocusWrite.ALREADY_SAVED, focus.finish(scope, id))
        assertEquals(1, (focus.read(scope) as FocusRead.Ready).store.history.size)
    }
}
