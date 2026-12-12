package com.ahmadmol.enmath.characterization

import com.ahmadmol.enmath.core.data.CorruptLocalData
import com.ahmadmol.enmath.core.data.DataGraph
import com.ahmadmol.enmath.core.data.LegacySchema
import com.ahmadmol.enmath.core.data.PlanRead
import com.ahmadmol.enmath.core.data.PlanWrite
import com.ahmadmol.enmath.core.data.StudentCatalog
import com.ahmadmol.enmath.core.data.PlanMode
import com.ahmadmol.enmath.core.data.PlanPeriod
import com.ahmadmol.enmath.core.data.PlanTask
import com.ahmadmol.enmath.core.data.legacy.LegacyProfileFiles
import com.ahmadmol.enmath.core.di.AppGraph
import com.ahmadmol.enmath.core.model.store.ProfileId
import com.ahmadmol.enmath.core.testing.LegacyFixtures
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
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
 * two-step deletion removes the legacy copy of that profile and nothing else (AC-E02-05, DECISIONS 2026-12-09).
 */
class LegacyMirrorAndToleranceTest : LegacyV1Test() {
    private fun digests(): Map<String, String> = File(app.dataDir, "shared_prefs").listFiles().orEmpty()
        .associate { it.name to com.ahmadmol.enmath.core.testing.LegacyFixtures.sha256(it) }.toSortedMap()

    private fun registryIds(): List<String> = JSONObject(raw(REGISTRY, "registry")).getJSONArray("profiles")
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

    private val prefsDir get() = File(app.dataDir, "shared_prefs")

    private fun registry() = JSONObject(raw(REGISTRY, "registry"))

    /** The registry as data with one profile's entry removed, and `active` cleared if it was that profile. */
    private fun registryWithout(registry: JSONObject, id: String): Any? {
        val copy = JSONObject(registry.toString())
        val kept = JSONArray()
        copy.getJSONArray("profiles").let { a -> (0 until a.length()).map(a::getJSONObject) }.filter { it.getString("id") != id }.forEach { kept.put(it) }
        copy.put("profiles", kept)
        if (copy.getString("active") == id) copy.put("active", "")
        return LegacyV1.canonical(copy)
    }

    private fun xml(names: List<String>) = names.map { "$it.xml" }.toSet()

    private fun comparableExport(json: String) = JSONObject(json).apply { remove("exportedAt") }.toString()

    /**
     * The owner's condition for decision 3 (DECISIONS 2026-12-09). Two other students, a guest, three gems accounts and
     * the shared files are present. Deleting A changes nothing that is not A's: the other profiles' Room data and gems
     * (through their export), every other legacy file byte for byte (`enmath_demo` included), the settings DataStore,
     * and the registry except A's own entry.
     */
    @Test fun deletingOneProfileChangesNothingThatIsNotItsOwn() = runBlocking {
        app = LegacyV1.app()
        LegacyV1.install(app, LegacyV1.MULTI_PROFILE)
        val graph = AppGraph.create(app)
        requireNotNull(graph.import).await().getOrThrow()
        val data = requireNotNull(graph.data)
        val ids = registryIds()
        val (a, b, guest, bac) = ids
        val ownerA = requireNotNull(data.profiles.profiles().single { it.id.value == a }.gemsOwner)
        data.gems.activateAccount(ownerA, emptySet(), LegacyV1.FIXED_WALL)
        data.gems.activateAccount(b, emptySet(), LegacyV1.FIXED_WALL)
        val others = listOf(b, guest, bac)
        val exportsBefore = others.associateWith { comparableExport(data.porter.export(ProfileId(it))) }
        val gemsBefore = data.gems.owners().associateWith { data.gems.account(it) }
        assertEquals(3, gemsBefore.size)
        val settingsBefore = data.settings.current()
        val settingsFile = File(app.filesDir, "datastore/${DataGraph.SETTINGS_FILE}.preferences_pb")
        val settingsBytes = LegacyFixtures.sha256(settingsFile)
        val filesBefore = digests()
        val registryBefore = registry()
        val own = xml(LegacyProfileFiles.names(a))
        assertTrue(filesBefore.keys.count { it in own } >= 5)
        assertTrue("A was active", registryBefore.getString("active") == a)

        val request = data.porter.requestDeletion(ProfileId(a))
        assertEquals(1, request.summary.files)
        data.porter.confirmDeletion(request)

        assertTrue(digests().keys.none { a in it })
        assertEquals("every other legacy file, byte for byte", filesBefore.filterKeys { it !in own && it != "$REGISTRY.xml" }, digests() - "$REGISTRY.xml")
        assertEquals("the registry loses A's entry only", registryWithout(registryBefore, a), LegacyV1.canonical(registry()))
        assertEquals(exportsBefore, others.associateWith { comparableExport(data.porter.export(ProfileId(it))) })
        assertEquals(gemsBefore - ownerA, data.gems.owners().associateWith { data.gems.account(it) })
        assertEquals(settingsBefore, data.settings.current())
        assertEquals(settingsBytes, LegacyFixtures.sha256(settingsFile))
        assertEquals(others.toSet(), data.profiles.profiles().map { it.id.value }.toSet())
        assertEquals(others.toSet(), graph.repository.state.value.localProfiles.map { it.id }.toSet())
        data.close()
    }

    /**
     * The eraser deletes exact file names. The porter only passes canonical UUIDs, which cannot contain one another, but
     * the legacy registry accepts any id `UUID.fromString` parses. With the old `id in fileName` match, erasing SHORT also
     * erased LONG, because every file name of LONG starts with the matching name of SHORT.
     */
    @Test fun theEraserNeverTouchesAProfileWhoseIdStartsWithTheErasedId() {
        app = LegacyV1.app()
        LegacyV1.install(app, LegacyV1.MULTI_PROFILE)
        val short = "1-1-1-1-1"
        val long = "1-1-1-1-10"
        val registry = registry()
        // Template: a non-guest, inactive student (Test Student B in the fixture).
        val entryB = registry.getJSONArray("profiles").let { a -> (0 until a.length()).map(a::getJSONObject) }
            .first { !it.getBoolean("guest") && it.getString("id") != registry.getString("active") }
        val b = entryB.getString("id")
        for (id in listOf(short, long)) {
            prefsDir.listFiles()!!.filter { b in it.name }.forEach { File(prefsDir, it.name.replace(b, id)).writeText(it.readText().replace(b, id)) }
            registry.getJSONArray("profiles").put(JSONObject(entryB.toString()).put("id", id).put("name", "Prefix $id"))
        }
        prefs(REGISTRY).edit().putString("registry", registry.toString()).commit()
        val repo = LegacyV1.repository(app)
        assertTrue(repo.state.value.localProfiles.map { it.id }.containsAll(listOf(short, long)))
        val before = digests()
        val registryBefore = registry()
        val own = xml(LegacyProfileFiles.names(short))
        assertTrue(before.keys.count { it in own } >= 2)
        assertTrue("the old substring match would hit LONG", before.keys.any { short in it && it !in own })

        AppGraph.legacyEraser(app, repo).erase(short)

        assertTrue(digests().keys.none { it in own })
        assertEquals("LONG and everything else, byte for byte", before.filterKeys { it !in own && it != "$REGISTRY.xml" }, digests() - "$REGISTRY.xml")
        assertEquals(registryWithout(registryBefore, short), LegacyV1.canonical(registry()))
        assertTrue(repo.state.value.localProfiles.map { it.id }.let { long in it && short !in it })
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

    private companion object {
        const val REGISTRY = "enmath_local_identities_v1"
    }
}
