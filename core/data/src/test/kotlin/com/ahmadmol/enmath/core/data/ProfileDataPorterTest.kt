package com.ahmadmol.enmath.core.data

import android.content.Context
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.db.SessionStateEntity
import com.ahmadmol.enmath.core.data.legacy.LegacyProfileFiles
import com.ahmadmol.enmath.core.data.store.ProfileDataPorter
import com.ahmadmol.enmath.core.localgems.GemsSchema
import com.ahmadmol.enmath.core.model.store.NewerDataReadOnlyException
import com.ahmadmol.enmath.core.model.store.ProfileId
import java.io.File
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** AC-E02-05 + QA 2.4: an exported profile re-imports; deletion removes every trace after two steps. */
@RunWith(RobolectricTestRunner::class)
class ProfileDataPorterTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    private fun ids(): List<String> = JSONObject(
        context.getSharedPreferences("enmath_local_identities_v1", Context.MODE_PRIVATE).getString("registry", null)!!
    ).getJSONArray("profiles").let { a -> (0 until a.length()).map { a.getJSONObject(it).getString("id") } }

    /** Export minus the fields that legitimately differ between two copies of one profile. */
    private fun comparable(json: String) = JSONObject(json).apply {
        remove("exportedAt")
        getJSONObject("profile").apply {
            remove("id")
            remove("createdAt")
            remove("isGuest")
        }
        remove("files")
        remove("gems")
    }.toString()

    @Test fun exportReimportsAsANewProfileWithTheSameLearningData() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        for (id in ids()) {
            val exported = data.graph.porter.export(ProfileId(id))
            val copy = data.graph.porter.import(exported)
            assertNotEquals(id, copy.value)
            assertEquals(comparable(exported), comparable(data.graph.porter.export(copy)))
            assertEquals(data.graph.database.events().responses(id).size, data.graph.database.events().responses(copy.value).size)
        }
        val bac = ids()[3]
        val gems = JSONObject(data.graph.porter.export(ProfileId(bac))).getJSONObject("gems")
        assertEquals(15, gems.getInt("balance"))
    }

    @Test fun importedGemsAreNeverGranted() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val copy = data.graph.porter.import(data.graph.porter.export(ProfileId(ids()[3])))
        assertNull(data.graph.gems.account(copy.value))
        assertEquals(1, data.graph.gems.owners().size)
    }

    @Test fun aNewerOrForeignExportIsRefused() = runBlocking {
        val data = TestData(context)
        val newer = JSONObject().put("format", ProfileDataPorter.FORMAT).put("version", 2).toString()
        try {
            data.graph.porter.import(newer)
            fail()
        } catch (_: NewerDataReadOnlyException) {
        }
        try {
            data.graph.porter.import("{\"format\":\"other\"}")
            fail()
        } catch (_: IllegalArgumentException) {
        }
        assertTrue(data.graph.profiles.profiles().isEmpty())
    }

    /** Every Room row of one profile, through the DAOs (all tables keyed by profile). */
    private suspend fun rows(db: EnMathDatabase, p: String): List<Any?> = listOf(
        db.profiles().byId(p), db.events().events(p), db.events().responses(p), db.events().mistakes(p), db.events().outboxCount(p),
        db.state().skills(p), db.state().drafts(p), db.state().tasks(p), db.state().focus(p), db.state().solver(p),
        db.state().files(p), db.state().xp(p), db.state().streak(p), db.state().quests(p), db.state().achievements(p),
        db.migration().documents(p), db.migration().journal("profile:$p"), db.migration().deleted(p)
    )

    private suspend fun gemsByOwner(data: TestData) = data.graph.gems.owners().associateWith { data.graph.gems.account(it) }

    /**
     * Owner's condition for decision 3 (DECISIONS 2026-12-09): with two other students, a guest, a second and a
     * third gems account and shared data present, deleting A changes nothing that is not A's.
     */
    @Test fun deletingOneProfileLeavesEveryOtherProfileAndTheSharedDataUnchanged() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val (a, b, guest, bac) = ids()
        val db = data.graph.database
        val ownerA = db.profiles().byId(a)!!.let { it.legacyWalletKey ?: it.id }
        data.graph.gems.activateAccount(ownerA, emptySet(), 1L)
        data.graph.gems.activateAccount(b, emptySet(), 1L)
        val others = listOf(b, guest, bac)
        val rowsBefore = others.associateWith { rows(db, it) }
        val gemsBefore = gemsByOwner(data)
        assertEquals(3, gemsBefore.size)
        val settingsBefore = data.graph.settings.current()
        val journalsBefore = db.migration().journals().filter { it.unit != "profile:$a" }
        val quarantineBefore = db.migration().quarantine()
        val prefsBefore = TestData.legacyDigests(context) - GemsSchema.FILE
        val epoch = db.profiles().session()!!.epoch

        data.graph.porter.confirmDeletion(data.graph.porter.requestDeletion(ProfileId(a)))

        assertNull(db.profiles().byId(a))
        assertEquals(rowsBefore, others.associateWith { rows(db, it) })
        assertEquals(gemsBefore - ownerA, gemsByOwner(data))
        assertEquals(settingsBefore, data.graph.settings.current())
        assertEquals(journalsBefore, db.migration().journals().filter { it.unit != "profile:$a" })
        assertEquals(quarantineBefore, db.migration().quarantine())
        assertEquals(prefsBefore, TestData.legacyDigests(context) - GemsSchema.FILE)
        assertEquals(listOf(a), data.erased)
        // Only A's own pointer is cleared.
        assertEquals(SessionStateEntity(activeProfileId = null, epoch = epoch + 1), db.profiles().session())
    }

    /** Export then import of every profile: documented data comes back under a new, inactive id; files and gems never. */
    @Test fun roundTripRestoresTheDocumentedDataAndNeverGrantsGems() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val db = data.graph.database
        val sources = ids()
        val rowsBefore = sources.associateWith { rows(db, it) }
        val gemsBefore = gemsByOwner(data)
        val active = data.graph.profiles.activeScope()
        for (id in sources) {
            val exported = JSONObject(data.graph.porter.export(ProfileId(id)))
            // A file edited to claim a large balance still grants nothing.
            if (!exported.isNull("gems")) exported.getJSONObject("gems").put("balance", 9_999)
            val copy = data.graph.porter.import(exported.toString()).value
            val again = JSONObject(data.graph.porter.export(ProfileId(copy)))
            assertEquals(comparable(exported.toString()), comparable(again.toString()))
            assertEquals(0, again.getJSONArray("files").length())
            assertTrue(again.isNull("gems"))
            assertEquals(false, again.getJSONObject("profile").getBoolean("isGuest"))
            assertEquals(db.events().events(id).size, db.events().outboxCount(copy))
            assertNull(data.graph.gems.account(copy))
        }
        assertEquals("the sources are untouched", rowsBefore, sources.associateWith { rows(db, it) })
        assertEquals(gemsBefore, gemsByOwner(data))
        assertEquals("an import never activates a profile", active, data.graph.profiles.activeScope())
        assertEquals(sources.size * 2, data.graph.profiles.profiles().size)
    }

    /** The eraser's list (exact names) covers every fixture file of each profile, and ids sharing a prefix never overlap. */
    @Test fun legacyProfileFilesAreExactNames() {
        TestData.install(context, "multi-profile")
        val files = File(context.applicationInfo.dataDir, "shared_prefs").list()!!.map { it.removeSuffix(".xml") }
        for (id in ids()) assertEquals(files.filter { id in it }.toSet(), LegacyProfileFiles.names(id).filter { it in files }.toSet())
        assertTrue(LegacyProfileFiles.names("1-1-1-1-1").intersect(LegacyProfileFiles.names("1-1-1-1-10").toSet()).isEmpty())
        assertTrue(LegacyProfileFiles.names("1-1-1-1-1").none { it.startsWith("enmath_demo") || it.startsWith("enmath_local_identities") })
    }

    @Test fun deletionNeedsTwoStepsAndRemovesEveryTrace() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val (a, b, guest, bac) = ids()
        val db = data.graph.database
        // Step 1 alone deletes nothing.
        val request = data.graph.porter.requestDeletion(ProfileId(a))
        assertEquals(1, request.summary.files)
        assertTrue(db.profiles().byId(a) != null)
        val newer = data.graph.porter.requestDeletion(ProfileId(a))
        try {
            data.graph.porter.confirmDeletion(request)
            fail("an older request is void")
        } catch (_: IllegalArgumentException) {
        }
        data.graph.porter.confirmDeletion(newer)
        assertNull(db.profiles().byId(a))
        assertTrue(db.events().events(a).isEmpty())
        assertTrue(db.events().responses(a).isEmpty())
        assertTrue(db.state().drafts(a).isEmpty() && db.state().tasks(a).isEmpty() && db.state().focus(a).isEmpty())
        assertTrue(db.state().files(a).isEmpty() && db.migration().documents(a).isEmpty())
        assertEquals(listOf("content://com.example.s00.fake.documents/document/test-worksheet-a.pdf"), data.released)
        assertEquals(listOf(a), data.erased)
        assertEquals("active profile was A: nobody is active now", null, data.graph.profiles.activeScope())
        try {
            data.graph.porter.confirmDeletion(newer)
            fail("a request works once")
        } catch (_: IllegalArgumentException) {
        }
        // Others untouched.
        for (other in listOf(b, guest, bac)) assertTrue(db.profiles().byId(other) != null)
        // Deleting the Bac profile removes its gems account; the file itself stays.
        data.graph.porter.confirmDeletion(data.graph.porter.requestDeletion(ProfileId(bac)))
        assertTrue(data.graph.gems.owners().isEmpty())
        assertTrue(context.getDatabasePath(GemsSchema.FILE).exists())
    }
}
