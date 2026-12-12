package com.ahmadmol.enmath.core.data

import android.content.Context
import com.ahmadmol.enmath.core.data.legacy.LegacyImporter
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.ThemeMode
import java.io.File
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** AC-E02-02: every S00 snapshot migrates with field-by-field equal results; the source is never changed. */
@RunWith(RobolectricTestRunner::class)
class LegacyImporterTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    private fun prefs(name: String) = context.getSharedPreferences(name, Context.MODE_PRIVATE)

    private fun doc(name: String, key: String) = JSONObject(requireNotNull(prefs(name).getString(key, null)) { "$name/$key" })

    private fun registry() = doc(LegacyImporter.REGISTRY, "registry")

    private fun profileIds(): List<String> = registry().getJSONArray("profiles").let { a ->
        (0 until a.length()).map { a.getJSONObject(it).getString("id") }
    }

    @Test fun multiProfileMigratesFieldByFieldAndLeavesSourceUntouched() = runBlocking {
        TestData.install(context, "multi-profile")
        val before = TestData.legacyDigests(context)
        val data = TestData(context)
        val report = data.graph.importer.run()
        assertEquals(TestData.legacyDigests(context), before)
        assertEquals(4, report.imported.size)
        assertTrue(report.preserved.isEmpty())
        val lines = FieldComparison(context, data.graph).compareAll(profileIds())
        File(TestData.repoRoot(), "core/data/build/reports/e02").apply { mkdirs() }.resolve("migration-fields-multi-profile.tsv")
            .writeText(lines.joinToString("\n") { it.tsv() })
        val mismatches = lines.filterNot { it.equal }
        assertTrue("Mismatched fields:\n" + mismatches.joinToString("\n") { it.tsv() }, mismatches.isEmpty())
        // Guards against a comparison silently dropping out: 124 fields across every family of the scenario.
        assertEquals(
            setOf("registry", "document", "learner", "plan", "focus", "g9-study", "nature", "experience", "settings"),
            lines.map {
                it.family
            }.toSet()
        )
        assertTrue(lines.size >= 124)
    }

    @Test fun settingsAndActiveProfileFollowTheLegacyStore() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val s = data.graph.settings.current()
        assertEquals(ThemeMode.Dark, s.theme)
        assertEquals(Language.English, s.language)
        assertTrue(s.onboarded)
        assertEquals(setOf(StudyStage.G9), s.acknowledgedGuestStages)
        assertTrue("reduced motion of the active profile (A)", s.reducedMotion)
        val active = requireNotNull(data.graph.profiles.activeScope())
        assertEquals(registry().getString("active"), active.profileId.value)
        assertEquals("lama", data.graph.profiles.profiles().single { it.id == active.profileId }.companionId)
    }

    @Test fun secondRunChangesNothingAndAChangedSourceRefreshesOnlyThatProfile() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val counts = rowCounts(data)
        val again = data.graph.importer.run()
        assertEquals(4, again.unchanged.size)
        assertTrue(again.imported.isEmpty())
        assertEquals(counts, rowCounts(data))
        // The legacy UI writes a new planner task for the guest; only that profile is re-derived, without duplicates.
        val guest = profileIds()[2]
        val file = "enmath_plan_v1_${guest}_G9"
        val plan = doc(file, "plan")
        plan.getJSONArray("tasks").put(JSONObject(plan.getJSONArray("tasks").getJSONObject(0).toString()).put("id", "s00-guest-goal-2"))
        prefs(file).edit().putString("plan", plan.toString()).commit()
        val third = data.graph.importer.run()
        assertEquals(listOf(guest), third.imported)
        val after = rowCounts(data)
        assertEquals(counts["planner_task"]!! + 1, after["planner_task"])
        assertEquals(counts - "planner_task", after - "planner_task")
    }

    @Test fun processDeathMidImportRollsBackThatProfileAndResumesWithoutDuplicates() = runBlocking {
        TestData.install(context, "multi-profile")
        val second = profileIds()[1]
        val crashing = TestData(context, checkpoint = { if (it == "profile:$second:written") throw IllegalStateException("killed") })
        try {
            crashing.graph.importer.run()
            fail("expected the injected crash")
        } catch (_: IllegalStateException) {
        }
        val db = crashing.graph.database
        assertNotNull(db.migration().journal("profile:${profileIds()[0]}"))
        assertNull("rolled back", db.profiles().byId(second))
        assertNull(db.migration().journal("profile:$second"))
        val resumed = crashing.reopen().importer.run()
        assertEquals(listOf(profileIds()[0]), resumed.unchanged)
        assertEquals(3, resumed.imported.size)
        // Exactly the rows a clean import produces: nothing doubled by the retry.
        assertEquals(registryCounts(), rowCounts(crashing).filterKeys { it in registryCounts().keys })
    }

    @Test fun newerCorruptAndForeignDocumentsArePreservedNotInterpreted() = runBlocking {
        TestData.install(context, "multi-profile")
        val (a, b, guest) = profileIds()
        prefs(
            "enmath_plan_v1_${a}_G9"
        ).edit().putString("plan", doc("enmath_plan_v1_${a}_G9", "plan").put("version", 2).toString()).commit()
        prefs("enmath_focus_v1_$a").edit().putString("document", "{not json").commit()
        prefs(
            "enmath_g9_study_v1_$b"
        ).edit().putString("study", doc("enmath_g9_study_v1_$b", "study").put("owner", guest).toString()).commit()
        val before = TestData.legacyDigests(context)
        val data = TestData(context)
        val report = data.graph.importer.run()
        assertEquals(before, TestData.legacyDigests(context))
        assertEquals("NEWER_READ_ONLY", report.preserved["enmath_plan_v1_${a}_G9/plan"])
        assertEquals("CORRUPT_PRESERVED", report.preserved["enmath_focus_v1_$a/document"])
        assertEquals("CORRUPT_PRESERVED", report.preserved["enmath_g9_study_v1_$b/study"])
        val db = data.graph.database
        assertTrue(db.state().tasks(a).isEmpty())
        assertTrue(db.state().focus(a).isEmpty())
        assertTrue("never attributed to the wrong profile", db.state().drafts(guest).none { it.sessionId == "s00-b-g9-draft-1" })
        val kept = db.migration().documents(a).single { it.sourceKey == "enmath_focus_v1_$a/document" }
        assertEquals("{not json", kept.json)
        assertEquals("DONE_WITH_PRESERVED", db.migration().journal("profile:$a")!!.status)
        // The rest of profile A still imported.
        assertEquals(1, db.state().drafts(a).size)
    }

    @Test fun mojibakeNamesAreRepairedInTypedRowsAndKeptVerbatimInTheDocument() = runBlocking {
        TestData.install(context, "multi-profile")
        val broken = String("طالب".toByteArray(Charsets.UTF_8), charset("windows-1252"))
        val reg = registry()
        reg.getJSONArray("profiles").getJSONObject(1).put("name", broken)
        prefs(LegacyImporter.REGISTRY).edit().putString("registry", reg.toString()).commit()
        val data = TestData(context)
        data.graph.importer.run()
        assertEquals("طالب", data.graph.database.profiles().byId(profileIds()[1])!!.displayName)
    }

    @Test fun legacyDemoAccountIsQuarantinedNotImported() = runBlocking {
        TestData.install(context, "legacy-demo-account")
        val before = TestData.legacyDigests(context)
        val data = TestData(context)
        val report = data.graph.importer.run()
        assertEquals(before, TestData.legacyDigests(context))
        assertTrue(data.graph.profiles.profiles().isEmpty())
        assertEquals("ABSENT", report.registryStatus)
        val rows = data.graph.database.migration().quarantine().associateBy { it.source }
        assertEquals(2, rows.size)
        assertFalse(rows.getValue("enmath_demo").canConfirm)
        val personal = rows.keys.single { it.startsWith("enmath_personal_") }
        assertTrue("record owner + matching storage key", rows.getValue(personal).canConfirm)
        assertTrue(rows.values.all { it.decision == "PENDING" })
    }

    @Test fun deletedProfileIsNeverRecreated() = runBlocking {
        TestData.install(context, "multi-profile")
        val data = TestData(context)
        data.graph.importer.run()
        val b = profileIds()[1]
        val porter = data.graph.porter
        porter.confirmDeletion(porter.requestDeletion(com.ahmadmol.enmath.core.model.store.ProfileId(b)))
        val again = data.graph.importer.run()
        assertEquals(listOf(b), again.skippedDeleted)
        assertNull(data.graph.database.profiles().byId(b))
    }

    private suspend fun rowCounts(data: TestData): Map<String, Int> {
        val db = data.graph.database
        val ids = db.profiles().all().map { it.id }
        return mapOf(
            "profile" to ids.size,
            "learning_event" to ids.sumOf { db.events().events(it).size },
            "item_response" to ids.sumOf { db.events().responses(it).size },
            "mistake" to ids.sumOf { db.events().mistakes(it).size },
            "outbox" to ids.sumOf { db.events().outboxCount(it) },
            "session_draft" to ids.sumOf { db.state().drafts(it).size },
            "planner_task" to ids.sumOf { db.state().tasks(it).size },
            "focus_session" to ids.sumOf { db.state().focus(it).size },
            "solver_history" to ids.sumOf { db.state().solver(it).size },
            "saved_file" to ids.sumOf { db.state().files(it).size },
            "legacy_document" to ids.sumOf { db.migration().documents(it).size }
        )
    }

    /** Expected counts for the multi-profile scenario, derived from the fixture README. */
    private fun registryCounts() = mapOf(
        "profile" to 4,
        // A: 1 G9 attempt + 1 Nature attempt; Bac: 1 practice attempt + 1 completed lesson + 1 other command (verify).
        "learning_event" to 5,
        "session_draft" to 3, // A: G9 draft; B: G9 draft + Nature draft
        "planner_task" to 3,
        "focus_session" to 3,
        "saved_file" to 1,
        "mistake" to 1 // A: Nature Q02 missed once
    )
}
