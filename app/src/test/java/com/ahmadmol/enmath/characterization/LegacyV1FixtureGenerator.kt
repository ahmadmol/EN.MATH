package com.ahmadmol.enmath.characterization

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.localgems.LocalGemsCoordinator
import com.ahmadmol.enmath.core.localgems.SQLiteLocalGems
import com.ahmadmol.enmath.core.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.TimeZone

/**
 * S00 fixture generator. Opt-in only; a normal test run skips it and never writes files.
 *
 * Regenerate (PowerShell, from D:\ENMATH\EN.MATH):
 *   $env:ENMATH_REGEN_FIXTURES='true'
 *   ./gradlew :app:testDebugUnitTest --tests 'com.ahmadmol.enmath.characterization.LegacyV1FixtureGenerator' --rerun
 * (The system property -Denmath.regenFixtures=true also works when the test JVM receives it, e.g. from an IDE.)
 *
 * Uses only the current production storage code (LocalDemoRepository and its repositories,
 * AppViewModel, LocalGemsCoordinator + SQLiteLocalGems) on a Robolectric app data dir, then copies
 * shared_prefs/ *.xml and databases/enmath_local_gems_v1.db to core/testing/src/main/resources/fixtures/legacy-v1/.
 * All names are synthetic. Varying fields are listed in the fixtures README.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class LegacyV1FixtureGenerator {
    private val enabled = System.getProperty("enmath.regenFixtures") == "true" ||
        System.getenv("ENMATH_REGEN_FIXTURES") == "true"

    @Before fun optIn() {
        assumeTrue("Fixture regeneration is opt-in (ENMATH_REGEN_FIXTURES=true)", enabled)
        TimeZone.setDefault(TimeZone.getTimeZone(LegacyV1.ZONE))
    }

    private fun outputDir(scenario: String): File {
        val root = System.getProperty("enmath.fixturesOut")?.let(::File)
            ?: LegacyV1.repoFile("core/testing/src/main/resources/${LegacyV1.ROOT}")
        return File(root, scenario).apply { deleteRecursively(); mkdirs() }
    }

    private fun export(app: Application, scenario: String) {
        val out = outputDir(scenario)
        val prefs = File(app.dataDir, "shared_prefs").listFiles().orEmpty().filter { it.name.endsWith(".xml") }
        File(out, "shared_prefs").mkdirs()
        prefs.forEach { it.copyTo(File(out, "shared_prefs/${it.name}"), overwrite = true) }
        val db = app.getDatabasePath(LegacyV1.GEMS_DB)
        if (db.exists()) {
            // Fold any WAL content into the main file so the copied .db is self-contained.
            SQLiteDatabase.openDatabase(db.path, null, SQLiteDatabase.OPEN_READWRITE).use { conn ->
                conn.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
            }
            File(out, "databases").mkdirs()
            db.copyTo(File(out, "databases/${db.name}"), overwrite = true)
        }
    }

    @Test fun generateMultiProfile() {
        val app = LegacyV1.app()
        LegacyV1.ensureGemsSchema(app)
        val prefs = LegacyV1.prefs(app)
        val repo = LegacyV1.repository(app)
        val clock = FixedFocusClock()
        val focus = FocusSessionRepository(prefs, { repo.state.value }, clock)
        val g9 = SourceCurricula.forStage(StudyStage.G9)
        val research = g9.researches.first()
        val unit = requireNotNull(g9.unit(research.unitId))

        repo.acknowledgeGuestNotice(StudyStage.G9)

        // Grade 9 student A: pilot attempt + in-progress draft + SAF file, finished nature practice,
        // source bookmarks, planner goal with progress, finished + RUNNING focus session, avatar.
        repo.createLocalProfile(LegacyV1.STUDENT_A, StudyStage.G9, false)
        var scope = StudentCatalog.scope(repo.state.value)!!
        val qs = Grade9Pilot.questions
        assertEquals(PlanWrite.SAVED, repo.grade9Study.selectSubject(scope, Grade9Subject.ALGEBRA))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.section(scope, 2))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.passCheckpoint(scope, Grade9Pilot.checkpoint.answer))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.finish(scope, G9PracticeDraft(LegacyV1.A_ATTEMPT,
            qs.associate { it.id to it.answer }, qs.map { it.id }.toSet(), setOf(qs[1].id), 3, LegacyV1.FIXED_WALL, 1),
            240, LegacyV1.FIXED_WALL + 240_000))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.saveDraft(scope, G9PracticeDraft(LegacyV1.A_DRAFT,
            mapOf(qs[0].id to qs[0].answer, qs[1].id to "4/"), setOf(qs[0].id), emptySet(), 1, LegacyV1.FIXED_WALL + 3_600_000, 3)))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.addFile(scope, StudentFile("s00-file-a", LegacyV1.FILE_URI,
            "Test Worksheet A.pdf", "application/pdf", 12_345, 3, unit.bookId, unit.id, research.id, true)))
        finishNature(repo, scope, wrongFirst = 1)
        assertEquals(PlanWrite.SAVED, repo.sourceWorkspace.visit(scope, research.ref))
        assertEquals(PlanWrite.SAVED, repo.sourceWorkspace.bookmark(scope, research.ref, true))
        assertEquals(PlanWrite.SAVED, repo.sourceWorkspace.bookmark(scope, g9.researches[1].ref, true))
        assertEquals(PlanWrite.SAVED, repo.planner.save(scope, 0, "s00-a-plan-1", PlanTask(LegacyV1.A_GOAL,
            "Test goal: reduced fractions", "Mathematics", PlanPeriod.WEEK, StudyPeriods.start(LegacyV1.FIXED_WALL, PlanPeriod.WEEK),
            PlanMode.HYBRID, 3, 60)))
        assertEquals(PlanWrite.SAVED, repo.planner.progress(scope, 1, "s00-a-plan-2", LegacyV1.A_GOAL, 1, 25))
        val goalA = FocusSessionGoal("Test focus goal A", FocusGoalType.PERSONAL)
        assertEquals(FocusWrite.SAVED, focus.prepare(scope, goalA, FocusDefaults.FOCUS_15_MS, id = LegacyV1.A_FOCUS_DONE))
        assertEquals(FocusWrite.SAVED, focus.start(scope, LegacyV1.A_FOCUS_DONE))
        clock.advance(15 * 60_000L)
        assertEquals(FocusWrite.SAVED, focus.finish(scope, LegacyV1.A_FOCUS_DONE))
        assertEquals(FocusWrite.SAVED, focus.recordOutcome(scope, LegacyV1.A_FOCUS_DONE, FocusOutcome.PARTIAL))
        clock.advance(60_000L)
        assertEquals(FocusWrite.SAVED, focus.prepare(scope, goalA, FocusDefaults.FOCUS_25_MS, id = LegacyV1.A_FOCUS_RUNNING))
        assertEquals(FocusWrite.SAVED, focus.start(scope, LegacyV1.A_FOCUS_RUNNING))
        clock.advance(10 * 60_000L)
        assertEquals(FocusWrite.SAVED, focus.pause(scope, LegacyV1.A_FOCUS_RUNNING))
        assertEquals(FocusWrite.SAVED, focus.resume(scope, LegacyV1.A_FOCUS_RUNNING))
        assertEquals(ModernWrite.SAVED, repo.studentExperience.selectAvatar(scope, "lama"))
        assertEquals(ModernWrite.SAVED, repo.studentExperience.reducedMotion(scope, true))

        // Grade 9 student B: nature practice draft (one miss + hint, then correct, moved on) and pilot draft.
        repo.createLocalProfile(LegacyV1.STUDENT_B, StudyStage.G9, false)
        scope = StudentCatalog.scope(repo.state.value)!!
        assertTrue(repo.naturePractice.start(scope) is NatureRead.Ready)
        assertEquals(false, repo.naturePractice.submit(scope, natureId(0), "0").correct)
        assertEquals(PlanWrite.SAVED, repo.naturePractice.hint(scope))
        assertEquals(true, repo.naturePractice.submit(scope, natureId(0), natureAnswers[0]).correct)
        assertEquals(PlanWrite.SAVED, repo.naturePractice.move(scope, 1))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.saveDraft(scope, G9PracticeDraft(LegacyV1.B_DRAFT,
            mapOf(qs[0].id to "6/8"), emptySet(), emptySet(), 0, LegacyV1.FIXED_WALL + 7_200_000, 1)))

        // Grade 9 guest: planner goal and pilot section only.
        repo.createLocalProfile(LegacyV1.GUEST, StudyStage.G9, true)
        scope = StudentCatalog.scope(repo.state.value)!!
        assertEquals(PlanWrite.SAVED, repo.planner.save(scope, 0, "s00-guest-plan-1", PlanTask(LegacyV1.GUEST_GOAL,
            "Test guest goal", "Mathematics", PlanPeriod.DAY, StudyPeriods.start(LegacyV1.FIXED_WALL, PlanPeriod.DAY),
            PlanMode.TIME, 0, 30)))
        assertEquals(PlanWrite.SAVED, repo.grade9Study.section(scope, 1))

        // Baccalaureate student: verified lesson + practice attempt -> pending gem events delivered to
        // the SQLite ledger; bookmark; planner goal linked to the lesson; PAUSED focus session.
        repo.createLocalProfile(LegacyV1.STUDENT_BAC, StudyStage.BAC, false)
        scope = StudentCatalog.scope(repo.state.value)!!
        val vm = AppViewModel(repo)
        val lesson = requireNotNull(repo.state.value.lesson(LegacyV1.BAC_LESSON))
        vm.verifyLesson(LegacyV1.BAC_LESSON, lesson.checkpointAnswer, LearningRules.sessionOwner(repo.state.value))
        assertTrue(vm.complete(LegacyV1.BAC_LESSON))
        val set = repo.state.value.practiceSets.first()
        assertTrue(vm.recordPractice(set.id, bacAnswers(repo.state.value), LegacyV1.BAC_PRACTICE_SECONDS,
            commandId = LegacyV1.BAC_PRACTICE_COMMAND))
        assertTrue(vm.bookmark(LegacyV1.BAC_LESSON))
        assertEquals(PlanWrite.SAVED, repo.planner.save(scope, 0, "s00-bac-plan-1", PlanTask(LegacyV1.BAC_GOAL,
            "Test goal: limits", "Mathematics", PlanPeriod.WEEK, StudyPeriods.start(LegacyV1.FIXED_WALL, PlanPeriod.WEEK),
            PlanMode.ACHIEVEMENT, 1, lesson = StudentCatalog.ref(repo.state.value, LegacyV1.BAC_LESSON))))
        val goalBac = FocusSessionGoal("Test focus goal Bac", FocusGoalType.PERSONAL)
        assertEquals(FocusWrite.SAVED, focus.prepare(scope, goalBac, FocusDefaults.FOCUS_45_MS, id = LegacyV1.BAC_FOCUS_PAUSED))
        assertEquals(FocusWrite.SAVED, focus.start(scope, LegacyV1.BAC_FOCUS_PAUSED))
        clock.advance(5 * 60_000L)
        assertEquals(FocusWrite.SAVED, focus.pause(scope, LegacyV1.BAC_FOCUS_PAUSED))
        val gemScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val gems = LocalGemsCoordinator(SQLiteLocalGems(app), gemScope, { "" }, { LegacyV1.FIXED_WALL })
            gems.bind(repo.state.value)
            LegacyV1.awaitUi(gems) { it.account != null }
            val pending = repo.state.value.product.pendingGemEvents
            assertEquals(2, pending.size)
            pending.forEach { event -> gems.deliver(repo.state.value, event) { repo.acknowledgeGem(event.owner, event.id) } }
            LegacyV1.awaitTrue("gem acknowledgements") { repo.state.value.product.pendingGemEvents.isEmpty() }
            LegacyV1.awaitUi(gems) { it.account?.rewards?.size == 2 }
        } finally { gemScope.cancel() }

        repo.setTheme(ThemeMode.Dark)
        repo.setLanguage(Language.English)
        repo.finishOnboarding()
        LegacyV1.select(repo, LegacyV1.STUDENT_A)
        export(app, LegacyV1.MULTI_PROFILE)
    }

    /** Pre-W1 demo account (debug build): signed-in demo Student with unscoped progress. */
    @Test fun generateLegacyDemoAccount() {
        val app = LegacyV1.app()
        val repo = LegacyV1.repository(app)
        repo.signIn(User(LegacyV1.LEGACY_NAME, LegacyV1.LEGACY_EMAIL, AccountType.Student))
        repo.completeLesson(LegacyV1.BAC_LESSON)
        repo.changeProduct { it.copy(savedLessons = it.savedLessons + LegacyV1.BAC_LESSON) }
        repo.setLanguage(Language.English)
        export(app, LegacyV1.LEGACY_DEMO)
    }

    private val natureAnswers = listOf("2", "٣/٨", "true", "غير منتهية|دورية", "٥|integer",
        "-3=integer|2/5=decimal|π=irrational|√49=integer|√2=irrational")
    private fun natureId(i: Int) = "G9-A-U01-L01-Q${(i + 1).toString().padStart(2, '0')}"
    private fun finishNature(repo: LocalDemoRepository, scope: StudentScope, wrongFirst: Int) {
        assertTrue(repo.naturePractice.start(scope) is NatureRead.Ready)
        natureAnswers.forEachIndexed { i, answer ->
            if (i == wrongFirst) {
                assertEquals(false, repo.naturePractice.submit(scope, natureId(i), "0").correct)
                assertEquals(PlanWrite.SAVED, repo.naturePractice.hint(scope))
            }
            assertEquals(true, repo.naturePractice.submit(scope, natureId(i), answer).correct)
            if (i < 5) assertEquals(PlanWrite.SAVED, repo.naturePractice.move(scope, i + 1))
        }
        assertEquals(PlanWrite.SAVED, repo.naturePractice.finish(scope).status)
    }

    companion object {
        fun bacAnswers(state: LearningState): Map<String, String> {
            val set = state.practiceSets.first()
            return set.questionIds.associateWith { id -> state.questions.first { it.id == id }.answer }
        }
    }
}
