package com.ahmadmol.enmath.core.data

import android.content.Context
import com.ahmadmol.enmath.core.data.store.ProfileDataPorter
import com.ahmadmol.enmath.core.localgems.GemsSchema
import com.ahmadmol.enmath.core.model.store.NewerDataReadOnlyException
import com.ahmadmol.enmath.core.model.store.ProfileId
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
