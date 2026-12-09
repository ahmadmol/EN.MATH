package com.ahmadmol.enmath.core.data

import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.store.AppendResult
import com.ahmadmol.enmath.core.model.store.ItemResponse
import com.ahmadmol.enmath.core.model.store.LearningEvent
import com.ahmadmol.enmath.core.model.store.MistakeRecord
import com.ahmadmol.enmath.core.model.store.PlannerTask
import com.ahmadmol.enmath.core.model.store.SessionDraft
import com.ahmadmol.enmath.core.model.store.StaleScopeException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** E02 step 3 + QA 2.4: persisted epoch, stale writes rejected, two profiles and a guest isolated. */
@RunWith(RobolectricTestRunner::class)
class ProfileScopeTest {
    private val data = TestData()
    private val g = data.graph

    private fun task(id: String) = PlannerTask(id, "t", "WEEK", 0, "TIME", 0, 30, 0, 0, false, "{}")

    private fun event(id: String, payload: String = "{\"x\":1}") = LearningEvent(id, "ITEM_ANSWERED", payload, "v1", 10)

    @Test fun switchingBumpsAPersistedEpochAndStaleWritesChangeNothing() = runBlocking {
        val a = g.profiles.create("A", StudyStage.G9, isGuest = false)
        g.planner.upsert(a, task("a-1"))
        val b = g.profiles.create("B", StudyStage.G9, isGuest = false)
        assertTrue(b.epoch > a.epoch)
        assertFalse(g.profiles.isCurrent(a))
        try {
            g.planner.upsert(a, task("a-late"))
            fail("stale scope must be rejected")
        } catch (_: StaleScopeException) {
        }
        assertEquals(listOf("a-1"), g.planner.tasks(a).map { it.taskId })
        // Survives process death: the epoch is a stored number, not System.nanoTime().
        val reopened = data.reopen()
        assertEquals(b, reopened.profiles.activeScope())
        try {
            reopened.drafts.save(a, SessionDraft("s", "st", 0, "{}", 1))
            fail("stale after restart too")
        } catch (_: StaleScopeException) {
        }
        val again = reopened.profiles.activate(a.profileId)
        assertNotEquals(a, again)
        reopened.planner.upsert(again, task("a-2"))
        assertEquals(listOf("a-1", "a-2"), reopened.planner.tasks(again).map { it.taskId }.sorted())
    }

    @Test fun signOutMakesEveryScopeStale() = runBlocking {
        val a = g.profiles.create("A", StudyStage.BAC, isGuest = false)
        g.profiles.deactivate()
        assertEquals(null, g.profiles.activeScope())
        try {
            g.events.append(a, event("c1"))
            fail()
        } catch (_: StaleScopeException) {
        }
    }

    @Test fun twoProfilesAndAGuestNeverSeeEachOthersData() = runBlocking {
        val a = g.profiles.create("A", StudyStage.G9, false)
        g.events.append(a, event("same-command"), listOf(ItemResponse(itemId = "q1", response = "1", verdict = "CORRECT")))
        g.planner.upsert(a, task("shared-id"))
        val b = g.profiles.create("B", StudyStage.G9, false)
        assertTrue(g.events.events(b).isEmpty())
        assertTrue(g.planner.tasks(b).isEmpty())
        // The same command id in another profile is a different fact, not a duplicate.
        assertEquals(AppendResult.APPENDED, g.events.append(b, event("same-command")))
        val guest = g.profiles.create("", StudyStage.G9, true)
        assertEquals("one guest per stage", guest.profileId, g.profiles.create("x", StudyStage.G9, true).profileId)
        val guestScope = requireNotNull(g.profiles.activeScope())
        assertTrue(g.events.events(guestScope).isEmpty())
        assertTrue(g.planner.tasks(guestScope).isEmpty())
        assertEquals(1, g.events.responses(a).size)
        assertTrue(g.events.responses(b).isEmpty())
        assertEquals(setOf("A", "B", "Guest"), g.profiles.profiles().map { it.displayName }.toSet())
    }

    @Test fun switchingProfileDuringConcurrentWritesNeverLandsAStaleWrite() = runBlocking {
        val a = g.profiles.create("A", StudyStage.G9, false)
        val b = g.profiles.create("B", StudyStage.G9, false)
        var current = g.profiles.activate(a.profileId)
        repeat(20) { round ->
            val scope = current
            val writes = (0 until 5).map { i -> async { runCatching { g.planner.upsert(scope, task("r$round-$i")) }.isSuccess } }
            val switch = async { g.profiles.activate(if (round % 2 == 0) b.profileId else a.profileId) }
            val ok = writes.awaitAll().count { it }
            current = switch.await()
            assertEquals(
                "each write either landed while its scope was current or changed nothing",
                ok,
                g.planner.tasks(scope).count {
                    it.taskId.startsWith("r$round-")
                }
            )
        }
    }

    @Test fun appendIsIdempotentConflictsAreRefusedAndProjectionsRebuild() = runBlocking {
        val a = g.profiles.create("A", StudyStage.G9, false)
        val responses = listOf(ItemResponse(itemId = "q1", response = "3/4", verdict = "INCORRECT", hintsUsed = 1, independent = false))
        val mistakes = listOf(MistakeRecord("q1", "skill-1", "m-1", 5, null))
        assertEquals(AppendResult.APPENDED, g.events.append(a, event("c1"), responses, mistakes))
        assertEquals(AppendResult.DUPLICATE, g.events.append(a, event("c1"), responses, mistakes))
        assertEquals(AppendResult.CONFLICT, g.events.append(a, event("c1", "{\"x\":2}")))
        assertEquals(1, g.events.events(a).size)
        assertEquals(1, g.database.events().outboxCount(a.profileId.value))
        g.mistakes.markFixed(a, "q1", 99)
        g.events.rebuildProjections(a)
        assertEquals(responses, g.events.responses(a))
        assertEquals("rebuilt from the log", mistakes, g.mistakes.all(a))
    }

    @Test fun everyRepositoryCallHopsToTheIoDispatcher() = runBlocking {
        val a = g.profiles.create("A", StudyStage.G9, false)
        val before = data.io.dispatches.get()
        g.planner.tasks(a)
        g.drafts.drafts(a)
        g.settings.current()
        assertTrue(data.io.dispatches.get() >= before + 3)
    }
}
