package com.ahmadmol.enmath.characterization

import com.ahmadmol.enmath.core.data.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/**
 * S00: read -> write -> read is stable for every legacy-v1 document; re-serialising loses no field.
 * Note: ProductCodec now repairs Arabic mojibake on read (ArabicMojibake.kt). The fixtures hold valid
 * Arabic, so the repair is an identity here and the round trips below must stay lossless.
 */
class LegacyV1RoundTripCharacterizationTest : LegacyV1Test() {
    private fun canon(file: String, key: String) = LegacyV1.canonical(raw(file, key))

    @Test fun sharedPreferencesXmlRoundTripKeepsEveryKeyValueAndType() {
        app = LegacyV1.app()
        val dir = java.io.File(app.dataDir, "shared_prefs").apply { mkdirs() }
        listOf(LegacyV1.MULTI_PROFILE, LegacyV1.LEGACY_DEMO).forEach { scenario ->
            LegacyV1.prefsFiles(scenario).forEach { file ->
                val name = "s00_${scenario}_${file.name.removeSuffix(".xml")}"
                file.copyTo(java.io.File(dir, "$name.xml"))
                val original = prefs(name).all
                assertTrue(name, original.isNotEmpty())
                val copy = "${name}_copy"
                val editor = prefs(copy).edit()
                original.forEach { (k, v) ->
                    @Suppress("UNCHECKED_CAST")
                    when (v) {
                        is String -> editor.putString(k, v); is Boolean -> editor.putBoolean(k, v)
                        is Int -> editor.putInt(k, v); is Long -> editor.putLong(k, v); is Float -> editor.putFloat(k, v)
                        is Set<*> -> editor.putStringSet(k, v as Set<String>); else -> fail("Unexpected type ${v?.javaClass} in $name/$k")
                    }
                }
                assertTrue(editor.commit())
                assertEquals(name, original, prefs(copy).all)
            }
        }
    }

    @Test fun learnerSnapshotsAndRegistryReencodeLosslessly() {
        val repo = load()
        val store = LocalLearnerStore(prefs)
        repo.state.value.localProfiles.forEach { p ->
            val file = "enmath_learner_${p.id}"
            val before = canon(file, "snapshot"); val decoded = store.load(p.id)
            store.save(p.id, decoded)
            assertEquals(p.name, before, canon(file, "snapshot"))
            assertEquals(decoded, store.load(p.id))
        }
        val registry = canon("enmath_local_identities_v1", "registry")
        repo.selectLocalProfile(LegacyV1.profile(repo, LegacyV1.STUDENT_A).id) // rewrites the registry
        assertEquals(registry, canon("enmath_local_identities_v1", "registry"))
    }

    @Test fun repositoryWritesThroughLocalDemoRepositoryKeepTheSnapshotOtherwiseUnchanged() {
        val repo = load(); LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        val id = repo.state.value.user!!.localId!!
        val before = JSONObject(raw("enmath_learner_$id", "snapshot"))
        repo.setTheme(com.ahmadmol.enmath.core.model.ThemeMode.Light) // forces update() -> local.save()
        val after = JSONObject(raw("enmath_learner_$id", "snapshot"))
        assertEquals(LegacyV1.canonical(before), LegacyV1.canonical(after))
    }

    @Test fun grade9StudyNatureWorkspaceAndStudentExperienceReencodeLosslessly() {
        val repo = load()
        val a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val study = "enmath_g9_study_v1_${a.ownerId}"; val studyBefore = canon(study, "study"); val dataBefore = g9(repo, a)
        assertEquals(PlanWrite.SAVED, repo.grade9Study.section(a, 3)); assertEquals(PlanWrite.SAVED, repo.grade9Study.section(a, 2))
        assertEquals(studyBefore, canon(study, "study")); assertEquals(dataBefore, g9(repo, a))

        val ws = "enmath_source_workspace_v1_${a.ownerId}_G9"; val wsBefore = canon(ws, "workspace")
        val extra = SourceCurricula.forStage(com.ahmadmol.enmath.core.model.StudyStage.G9).researches[2].ref
        assertEquals(PlanWrite.SAVED, repo.sourceWorkspace.bookmark(a, extra, true))
        assertEquals(PlanWrite.SAVED, repo.sourceWorkspace.bookmark(a, extra, false))
        assertEquals(wsBefore, canon(ws, "workspace"))

        val modern = "enmath_student_experience_v1_${a.ownerId}"; val modernBefore = canon(modern, "document")
        assertEquals(ModernWrite.SAVED, repo.studentExperience.selectAvatar(a, "sara"))
        assertEquals(ModernWrite.SAVED, repo.studentExperience.selectAvatar(a, "lama"))
        assertEquals(modernBefore, canon(modern, "document"))

        val b = LegacyV1.select(repo, LegacyV1.STUDENT_B)
        val nat = "enmath_g9_nature_pilot_v1_${b.ownerId}"; val natBefore = canon(nat, "practice")
        assertEquals(PlanWrite.SAVED, repo.naturePractice.move(b, 0)); assertEquals(PlanWrite.SAVED, repo.naturePractice.move(b, 1))
        assertEquals(natBefore, canon(nat, "practice"))
    }

    @Test fun plannerReencodeKeepsTasksHistoryAndReceipts() {
        val repo = load(); val a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val file = "enmath_plan_v1_${a.ownerId}_G9"
        val before = JSONObject(raw(file, "plan")); val planBefore = plan(repo, a)
        val extra = PlanTask("s00-extra", "Test extra goal", "Mathematics", PlanPeriod.MONTH,
            StudyPeriods.start(LegacyV1.FIXED_WALL, PlanPeriod.MONTH), PlanMode.ACHIEVEMENT, 1)
        assertEquals(PlanWrite.SAVED, repo.planner.save(a, 2, "s00-rt-1", extra))
        assertEquals(PlanWrite.SAVED, repo.planner.remove(a, 3, "s00-rt-2", extra.id))
        val after = JSONObject(raw(file, "plan"))
        assertEquals(LegacyV1.canonical(before.getJSONArray("tasks")), LegacyV1.canonical(after.getJSONArray("tasks")))
        val history = after.getJSONArray("history")
        assertEquals(LegacyV1.canonical(before.getJSONArray("history")),
            LegacyV1.canonical(org.json.JSONArray().apply { (0 until before.getJSONArray("history").length()).forEach { put(history.get(it)) } }))
        val receipts = LegacyV1.canonical(after.getJSONObject("receipts")) as Map<*, *>
        assertEquals(LegacyV1.canonical(before.getJSONObject("receipts")), receipts - setOf("s00-rt-1", "s00-rt-2"))
        assertEquals(planBefore.tasks, plan(repo, a).tasks); assertEquals(4, plan(repo, a).revision)
        // Replaying a stored receipt is idempotent; a changed payload under the same id is a conflict.
        assertEquals(PlanWrite.ALREADY_SAVED, repo.planner.progress(a, 2, "s00-a-plan-2", LegacyV1.A_GOAL, 1, 25))
        assertEquals(PlanWrite.CONFLICT, repo.planner.progress(a, 4, "s00-a-plan-2", LegacyV1.A_GOAL, 2, 25))
    }

    @Test fun focusReencodeKeepsHistoryAndSessionIdentity() {
        val repo = load(); atFixtureFocusTime()
        val a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val file = "enmath_focus_v1_${a.ownerId}"
        val rawBefore = raw(file, "document"); val before = JSONObject(rawBefore)
        focusStore(repo, a)
        assertEquals("Reading at the fixture clock does not rewrite the document", rawBefore, raw(file, "document"))
        clock.advance(60_000L)
        assertEquals(FocusWrite.SAVED, focus(repo).pause(a, LegacyV1.A_FOCUS_RUNNING))
        val after = JSONObject(raw(file, "document"))
        assertEquals(LegacyV1.canonical(before.getJSONArray("history")), LegacyV1.canonical(after.getJSONArray("history")))
        val (b, c) = before.getJSONObject("active") to after.getJSONObject("active")
        listOf("id", "owner", "goal", "plannedFocusMs", "plannedBreakMs", "phase", "createdAtWall", "startedAtWall").forEach {
            assertEquals(it, LegacyV1.canonical(b.get(it)), LegacyV1.canonical(c.get(it)))
        }
        assertEquals("PAUSED", c.getString("status")); assertEquals(11 * 60_000L, c.getLong("accumulatedFocusMs"))
    }

    @Test fun gemsLedgerReadWriteReadIsStable() {
        val repo = load()
        val owner = LegacyV1.profile(repo, LegacyV1.STUDENT_BAC).id
        val before = gems().read(owner)
        assertEquals(before, gems().change(owner) { it })
        assertEquals(before, gems().read(owner))
        fun rows() = app.openOrCreateDatabase(LegacyV1.GEMS_DB, 0, null).use { db ->
            listOf("gem_accounts", "gem_exclusions", "gem_rewards", "gem_unlocks", "gem_lessons", "gem_assessments").map { t ->
                db.rawQuery("SELECT * FROM $t ORDER BY rowid", null).use { c ->
                    buildList { while (c.moveToNext()) add((0 until c.columnCount).map { c.getString(it) }) }
                }
            }
        }
        val dbBefore = rows()
        gems().change(owner) { it }
        assertEquals(dbBefore, rows())
    }

    @Test fun legacyProductCodecRoundTripIsLossless() {
        load(LegacyV1.LEGACY_DEMO)
        val personal = LegacyV1.prefsFiles(LegacyV1.LEGACY_DEMO).map { it.name.removeSuffix(".xml") }
        personal.forEach { name ->
            val decoded = ProductCodec.load(prefs(name))
            ProductCodec.save(prefs("s00_copy_$name"), decoded)
            assertEquals(name, canon(name, "product_v1"), canon("s00_copy_$name", "product_v1"))
            assertEquals(decoded, ProductCodec.load(prefs("s00_copy_$name")))
        }
    }
}
