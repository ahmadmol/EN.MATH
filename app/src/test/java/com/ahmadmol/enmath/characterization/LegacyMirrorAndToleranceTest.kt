package com.ahmadmol.enmath.characterization

import com.ahmadmol.enmath.core.data.CorruptLocalData
import com.ahmadmol.enmath.core.data.LegacySchema
import com.ahmadmol.enmath.core.data.PlanRead
import com.ahmadmol.enmath.core.data.PlanWrite
import com.ahmadmol.enmath.core.data.StudentCatalog
import com.ahmadmol.enmath.core.data.PlanMode
import com.ahmadmol.enmath.core.data.PlanPeriod
import com.ahmadmol.enmath.core.data.PlanTask
import com.ahmadmol.enmath.core.di.AppGraph
import com.ahmadmol.enmath.core.model.store.ProfileId
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * E02 wiring in the app: the graph mirrors the legacy files into Room in the background without touching
 * them (AC-E02-02), newer-version documents are preserved and never overwritten (AC-E02-03), and a
 * two-step deletion also removes the legacy copy (AC-E02-05).
 */
class LegacyMirrorAndToleranceTest : LegacyV1Test() {
    private fun digests(): Map<String, String> = File(app.dataDir, "shared_prefs").listFiles().orEmpty()
        .associate { it.name to com.ahmadmol.enmath.core.testing.LegacyFixtures.sha256(it) }.toSortedMap()

    private fun registryIds(): List<String> = JSONObject(raw("enmath_local_identities_v1", "registry")).getJSONArray("profiles")
        .let { a -> (0 until a.length()).map { a.getJSONObject(it).getString("id") } }

    @Test fun graphMirrorsLegacyIntoRoomInTheBackgroundAndChangesNoSourceFile() = runBlocking {
        app = LegacyV1.app()
        LegacyV1.install(app, LegacyV1.MULTI_PROFILE)
        val before = digests()
        val graph = AppGraph.create(app)
        val report = requireNotNull(graph.import).await().getOrThrow()
        assertEquals(4, report.imported.size)
        assertEquals(before, digests())
        val data = requireNotNull(graph.data)
        assertEquals(registryIds().toSet(), data.profiles.profiles().map { it.id.value }.toSet())
        // The legacy store still drives the current screens, unchanged.
        assertEquals(LegacyV1.STUDENT_A, graph.repository.state.value.user?.name)
        data.close()
    }

    @Test fun warmupLoadsEveryLegacyFileOffTheMainThreadPath() {
        app = LegacyV1.app()
        LegacyV1.install(app, LegacyV1.MULTI_PROFILE)
        assertEquals(LegacyV1.prefsFiles(LegacyV1.MULTI_PROFILE).size, AppGraph.warmLegacyPreferences(app))
    }

    @Test fun aNewerPlannerDocumentIsShownAsUnavailableAndNeverOverwritten() {
        val repo = load()
        val scope = requireNotNull(StudentCatalog.scope(repo.state.value))
        val file = "enmath_plan_v1_${scope.ownerId}_${scope.stage.name}"
        val newer = JSONObject(raw(file, "plan")).put("version", 2).put("futureField", "x").toString()
        prefs(file).edit().putString("plan", newer).commit()
        assertEquals(PlanRead.StorageError, repo.planner.read(scope))
        val task = PlanTask("e02-x", "x", "Mathematics", PlanPeriod.DAY, 1_767_214_800_000, PlanMode.TIME, 0, minutes = 30)
        assertEquals(PlanWrite.STORAGE_ERROR, repo.planner.save(scope, 1, "e02-newer-1", task))
        assertEquals("the newer document is untouched", newer, raw(file, "plan"))
    }

    @Test fun aNewerRegistryStopsStartupWithTheNewerVersionReason() {
        app = LegacyV1.app()
        LegacyV1.install(app, LegacyV1.MULTI_PROFILE)
        val registry = JSONObject(raw("enmath_local_identities_v1", "registry")).put("version", 2).toString()
        prefs("enmath_local_identities_v1").edit().putString("registry", registry).commit()
        try {
            LegacyV1.repository(app)
            fail("a registry from a newer version cannot be interpreted")
        } catch (e: CorruptLocalData) {
            assertTrue(LegacySchema.isNewer(e))
        }
        assertEquals(registry, raw("enmath_local_identities_v1", "registry"))
    }

    @Test fun corruptDataIsNotMistakenForNewerData() {
        assertFalse(LegacySchema.isNewer(CorruptLocalData(IllegalArgumentException("bad json"))))
        assertFalse(LegacySchema.supported(JSONObject("{}"), "x"))
        assertTrue(LegacySchema.supported(JSONObject("{\"version\":1}"), "x"))
    }

    @Test fun twoStepDeletionAlsoRemovesTheLegacyCopy() = runBlocking {
        app = LegacyV1.app()
        LegacyV1.install(app, LegacyV1.MULTI_PROFILE)
        val graph = AppGraph.create(app)
        requireNotNull(graph.import).await().getOrThrow()
        val data = requireNotNull(graph.data)
        val (a, b) = registryIds()
        data.porter.confirmDeletion(data.porter.requestDeletion(ProfileId(b)))
        assertFalse(b in registryIds())
        assertTrue(File(app.dataDir, "shared_prefs").list()!!.none { b in it })
        assertTrue("others untouched", File(app.dataDir, "shared_prefs").list()!!.any { a in it })
        assertTrue(graph.repository.state.value.localProfiles.none { it.id == b })
        assertNotNull(graph.repository.state.value.user)
        // A later import never brings it back.
        data.importer.run()
        assertTrue(data.profiles.profiles().none { it.id.value == b })
        data.close()
    }
}
