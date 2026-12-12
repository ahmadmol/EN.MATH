package com.ahmadmol.enmath.characterization

import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.localgems.GemReward
import com.ahmadmol.enmath.core.localgems.LocalGemsPolicy
import com.ahmadmol.enmath.core.model.*
import org.junit.Assert.*
import org.junit.Test

/** S00: every legacy-v1 fixture is readable by the current code and yields the expected state. */
class LegacyV1ReadCharacterizationTest : LegacyV1Test() {

    @Test fun fixtureInventoryCoversEveryCurrentStorageFamily() {
        val names = LegacyV1.prefsFiles(LegacyV1.MULTI_PROFILE).map { it.name.removeSuffix(".xml") }
        fun count(prefix: String) = names.count { it.startsWith(prefix) }
        assertEquals(1, count("enmath_demo"))
        assertEquals(1, count("enmath_local_identities_v1"))
        assertEquals(4, count("enmath_learner_"))
        assertEquals(3, count("enmath_plan_v1_"))
        assertEquals(2, count("enmath_focus_v1_"))
        assertEquals(3, count("enmath_g9_study_v1_"))
        assertEquals(2, count("enmath_g9_nature_pilot_v1_"))
        assertEquals(1, count("enmath_source_workspace_v1_"))
        assertEquals(1, count("enmath_student_experience_v1_"))
        assertEquals(18, names.size)
        assertTrue(java.io.File(LegacyV1.fixtureDir(LegacyV1.MULTI_PROFILE), "databases/${LegacyV1.GEMS_DB}").isFile)
        assertEquals(listOf("enmath_demo", "enmath_personal_${sha256("student:${LegacyV1.LEGACY_EMAIL}")}"),
            LegacyV1.prefsFiles(LegacyV1.LEGACY_DEMO).map { it.name.removeSuffix(".xml") })
        // Every XML file is parsed by the real SharedPreferencesImpl.
        load()
        names.forEach { assertTrue(it, prefs(it).all.isNotEmpty()) }
    }

    @Test fun registryYieldsFourProfilesStagesGuestNoticeAndActiveProfile() {
        val repo = load()
        val s = repo.state.value
        assertEquals(listOf(LegacyV1.STUDENT_A to StudyStage.G9, LegacyV1.STUDENT_B to StudyStage.G9, LegacyV1.GUEST to StudyStage.G9,
            LegacyV1.STUDENT_BAC to StudyStage.BAC), s.localProfiles.map { it.name to it.stage })
        assertEquals(listOf(false, false, true, false), s.localProfiles.map { it.guest })
        assertTrue(s.localProfiles.all { it.legacyWalletKey == null && it.legacySource == null })
        assertEquals(User(LegacyV1.STUDENT_A, "", AccountType.Student, LegacyV1.profile(repo, LegacyV1.STUDENT_A).id, StudyStage.G9), s.user)
        assertEquals(setOf(StudyStage.G9), s.acknowledgedGuestStages)
        assertEquals(ThemeMode.Dark, s.theme); assertEquals(Language.English, s.language); assertTrue(s.onboarded)
        assertTrue(s.legacyCandidates.isEmpty()); assertNull(s.storageIssue); assertTrue(s.catalogAvailable)
        assertFalse(s.reviewRequired)
        assertEquals(LegacyV1.profile(repo, LegacyV1.GUEST).id, LegacyV1.select(repo, LegacyV1.GUEST).ownerId)
        assertEquals(AccountType.Guest, repo.state.value.user?.type)
        assertEquals(repo.state.value.user?.localId, repo.state.value.localGuestId)
    }

    @Test fun bacSnapshotYieldsLessonPracticeReceiptsAndNoPendingGems() {
        val repo = load(); LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        val s = repo.state.value; val p = s.product
        assertEquals(setOf(LegacyV1.BAC_LESSON), s.completed); assertEquals(LegacyV1.BAC_LESSON, s.lastLessonId)
        assertEquals(setOf(LegacyV1.BAC_LESSON), StudentCatalog.completed(s))
        val attempt = p.attempts.single()
        assertEquals(LegacyV1.BAC_PRACTICE_COMMAND, attempt.commandId); assertEquals("limits-practice-set", attempt.setId)
        assertEquals(6, attempt.correct); assertEquals(6, attempt.total); assertEquals(LegacyV1.BAC_PRACTICE_SECONDS, attempt.seconds)
        assertEquals(StudentCatalog.BAC_EDITION, attempt.edition); assertEquals(StudyStage.BAC, attempt.stage)
        assertEquals(LegacyV1FixtureGenerator.bacAnswers(s), attempt.answers)
        assertEquals(setOf("verify:${LegacyV1.BAC_LESSON}", "lesson:${LegacyV1.BAC_LESSON}", LegacyV1.BAC_PRACTICE_COMMAND), p.learningCommands)
        assertEquals(p.learningCommands, p.commandReceipts.keys)
        assertTrue(p.commandReceipts.values.all { it.matches(Regex("[0-9a-f]{64}")) })
        assertEquals(mapOf(LegacyV1.BAC_LESSON to "BAC|bundled-bac-demo-v1|1|enmath-demo|limits-practice"), p.completionRefs)
        assertEquals(setOf(LegacyV1.BAC_LESSON), p.verifiedLessons.keys)
        assertEquals(setOf(LegacyV1.BAC_LESSON), p.savedLessons)
        assertEquals(listOf("Lesson completed", "Practice completed"), p.activity.map { it.title.en })
        assertEquals(listOf("درس مكتمل", "تدريب مكتمل"), p.activity.map { it.title.ar })
        assertTrue(p.pendingGemEvents.isEmpty())
        assertTrue(p.classes.isEmpty() && p.assignments.isEmpty() && p.submissions.isEmpty())
    }

    @Test fun grade9StudentAStudyYieldsAttemptDraftCheckpointSubjectAndSafFileReference() {
        val repo = load(); val scope = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val d = g9(repo, scope); val qs = Grade9Pilot.questions
        assertEquals(Grade9Subject.ALGEBRA, d.activeSubject); assertTrue(d.subjectChosen)
        assertEquals(2, d.section); assertEquals("3/5", d.checkpoint)
        val attempt = d.attempts.single()
        assertEquals(LegacyV1.A_ATTEMPT, attempt.record.commandId); assertEquals(4, attempt.record.correct)
        assertEquals(4, attempt.record.total); assertEquals(240, attempt.record.seconds)
        assertEquals(LegacyV1.FIXED_WALL + 240_000, attempt.record.timestamp); assertEquals(setOf(qs[1].id), attempt.hints)
        assertEquals(G9PracticeDraft(LegacyV1.A_DRAFT, mapOf(qs[0].id to "3/4", qs[1].id to "4/"), setOf(qs[0].id), emptySet(), 1,
            LegacyV1.FIXED_WALL + 3_600_000, 3), d.draft)
        assertEquals(StudentFile("s00-file-a", LegacyV1.FILE_URI, "Test Worksheet A.pdf", "application/pdf", 12_345, 3,
            "G9-ALG", "G9-ALG-U01", "G9-ALG-U01-L01", true), d.files.single())
        // The SAF reference is stored as a plain URI string; no permission grant or bytes are persisted.
        assertTrue(raw("enmath_g9_study_v1_${scope.ownerId}", "study").contains("content:\\/\\/com.example.s00.fake.documents"))
    }

    @Test fun natureStudentAFinishedAttemptAndProgressEngine() {
        val repo = load(); val scope = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val data = nature(repo, scope)
        assertNull(data.draft)
        val a = data.attempts.single()
        assertEquals(6, a.answers.size); assertEquals(mapOf("G9-A-U01-L01-Q02" to 1), a.missed)
        assertEquals(setOf("G9-A-U01-L01-Q02"), a.hints); assertTrue(a.finishedAt >= a.startedAt)
        val progress = StudentLearningProgressEngine.computeGrade9Progress(data)
        assertEquals(LessonProgressStatus.PRACTICE_COMPLETED, progress.natureLessonStatus)
        assertEquals(1, progress.completedSessionsCount); assertEquals(1, progress.totalMistakesOverTime)
        assertEquals(1, progress.totalHintsOverTime); assertEquals(5, progress.natureSessionMetrics!!.firstTryCorrectCount)
        assertEquals(ImprovementTrend.SingleSession(5, 6), progress.natureTrend)
        assertEquals(1f, progress.availablePracticeFraction)
    }

    @Test fun natureStudentBDraftInProgress() {
        val repo = load(); val scope = LegacyV1.select(repo, LegacyV1.STUDENT_B)
        val data = nature(repo, scope)
        assertTrue(data.attempts.isEmpty())
        val d = data.draft!!
        assertEquals(1, d.position); assertEquals(mapOf("G9-A-U01-L01-Q01" to "2"), d.answers)
        assertEquals(setOf("G9-A-U01-L01-Q01"), d.passed); assertEquals(mapOf("G9-A-U01-L01-Q01" to 1), d.missed)
        assertEquals(setOf("G9-A-U01-L01-Q01"), d.hints)
        val progress = StudentLearningProgressEngine.computeGrade9Progress(data)
        assertEquals(LessonProgressStatus.STARTED, progress.natureLessonStatus)
        assertEquals(1f / 6f, progress.availablePracticeFraction, 0.0001f)
        assertEquals(listOf(NatureQuestionReview("G9-A-U01-L01-Q01", 1, 1)), natureQuestionReview(data))
        assertEquals(G9PracticeDraft(LegacyV1.B_DRAFT, mapOf(Grade9Pilot.questions[0].id to "6/8"), emptySet(), emptySet(), 0,
            LegacyV1.FIXED_WALL + 7_200_000, 1), g9(repo, scope).draft)
    }

    @Test fun plannerDocumentsYieldGoalsProgressReceiptsAndHistory() {
        val repo = load()
        var scope = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val a = plan(repo, scope)
        assertEquals(2, a.revision)
        assertEquals(PlanTask(LegacyV1.A_GOAL, "Test goal: reduced fractions", "Mathematics", PlanPeriod.WEEK,
            StudyPeriods.start(LegacyV1.FIXED_WALL, PlanPeriod.WEEK), PlanMode.HYBRID, 3, 60, 1, 25), a.tasks.single())
        assertEquals(setOf("s00-a-plan-1", "s00-a-plan-2"), a.receipts.keys)
        assertEquals("manual:${LegacyV1.A_GOAL}:1:25", a.receipts["s00-a-plan-2"])
        assertEquals(listOf("SAVE:${LegacyV1.A_GOAL}", "MANUAL:${LegacyV1.A_GOAL}"), a.history.map { it.action })
        assertFalse(a.tasks.single().isAchieved())
        scope = LegacyV1.select(repo, LegacyV1.GUEST)
        val g = plan(repo, scope).tasks.single()
        assertEquals(LegacyV1.GUEST_GOAL, g.id); assertEquals(PlanMode.TIME, g.mode); assertEquals(30, g.minutes); assertEquals(PlanPeriod.DAY, g.period)
        scope = LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        val bacPlan = plan(repo, scope); val bac = bacPlan.tasks.single()
        assertEquals(LegacyV1.BAC_LESSON, bac.lesson?.lessonId); assertEquals(PlanMode.ACHIEVEMENT, bac.mode)
        assertTrue(bac.linkedBaseline)
        assertEquals("ACHIEVEMENT goal linked to an already-completed lesson is not credited", 0,
            repo.planner.measured(bac, repo.state.value).done)
    }

    @Test fun focusDocumentsYieldRunningAndPausedSessionsAndHistory() {
        val repo = load(); atFixtureFocusTime()
        var scope = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val a = focusStore(repo, scope)
        val running = a.active!!
        assertEquals(LegacyV1.A_FOCUS_RUNNING, running.id); assertEquals(FocusSessionStatus.RUNNING, running.status)
        assertEquals(10 * 60_000L, running.accumulatedFocusMs); assertEquals(FocusDefaults.FOCUS_25_MS, running.plannedFocusMs)
        val done = a.history.single()
        assertEquals(LegacyV1.A_FOCUS_DONE, done.id); assertEquals(FocusSessionStatus.FINISHED, done.status)
        assertEquals(FocusOutcome.PARTIAL, done.outcome); assertEquals(15 * 60_000L, done.accumulatedFocusMs)
        assertTrue(done.timerCompletedNaturally)
        assertEquals(25 to 1, focus(repo).summaryMinutes(a))
        scope = LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        val paused = focusStore(repo, scope).active!!
        assertEquals(LegacyV1.BAC_FOCUS_PAUSED, paused.id); assertEquals(FocusSessionStatus.PAUSED, paused.status)
        assertEquals(5 * 60_000L, paused.accumulatedFocusMs)
        assertTrue(focusStore(repo, LegacyV1.select(repo, LegacyV1.STUDENT_B)).let { it.active == null && it.history.isEmpty() })
    }

    @Test fun runningFocusSessionRestoredAfterRebootBecomesPausedWithoutUnverifiedCredit() {
        val repo = load()
        clock.wall = 1_767_227_160_000L + 3_600_000L; clock.elapsed = 1_000L // device rebooted
        val scope = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val before = raw("enmath_focus_v1_${scope.ownerId}", "document")
        val restored = focusStore(repo, scope).active!!
        assertEquals(FocusSessionStatus.PAUSED, restored.status)
        assertEquals(10 * 60_000L, restored.accumulatedFocusMs)
        assertNotEquals("Reading a RUNNING session after a reboot re-persists the document", before,
            raw("enmath_focus_v1_${scope.ownerId}", "document"))
    }

    @Test fun sourceWorkspaceAndStudentExperienceDocuments() {
        val repo = load(); val scope = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        assertEquals(SourceWorkspace("G9-ALG-U01-L01", setOf("G9-ALG-U01-L01", "G9-ALG-U01-L02"),
            mapOf("G9-ALG" to "G9-ALG-U01-L01")), workspace(repo, scope))
        val m = modern(repo, scope)
        assertEquals("lama", m.selectedAvatarId); assertTrue(m.reducedMotion); assertEquals(LegacyV1.ZONE, m.zone)
        assertTrue(m.events.isEmpty() && m.drafts.isEmpty() && m.results.isEmpty())
    }

    @Test fun gemsDatabaseYieldsBacBalanceAndLedgerEntries() {
        val repo = load()
        val bac = LegacyV1.profile(repo, LegacyV1.STUDENT_BAC)
        assertEquals(bac.id, LocalGemsPolicy.owner(bac.user()))
        val account = gems().read(bac.id)
        assertEquals(LegacyV1.FIXED_WALL, account.activatedAt)
        assertEquals(15, account.balance)
        assertEquals(listOf("LESSON:${LegacyV1.BAC_LESSON}" to 10, "PRACTICE:limits-practice-set" to 5), account.rewards.map { it.key to it.units })
        assertEquals(listOf(GemReward.LESSON, GemReward.PRACTICE), account.rewards.map { it.kind })
        account.rewards.forEach {
            assertEquals(LocalGemsPolicy.day(it.at), it.day); assertEquals(LocalGemsPolicy.week(it.at), it.week)
        }
        assertTrue(account.excluded.isEmpty()); assertTrue(account.unlocks.isEmpty())
        assertEquals(setOf(LegacyV1.BAC_LESSON), account.lessons)
        assertEquals(listOf("limits-practice-set"), account.assessments.map { it.id })
        assertEquals(1f, account.assessments.single().accuracy); assertFalse(account.assessments.single().quiz)
        app.openOrCreateDatabase(LegacyV1.GEMS_DB, 0, null).use { db ->
            assertEquals(1, db.version)
            val tables = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name LIKE 'gem_%' ORDER BY name", null)
                .use { c -> buildList { while (c.moveToNext()) add(c.getString(0)) } }
            assertEquals(listOf("gem_accounts", "gem_assessments", "gem_exclusions", "gem_lessons", "gem_rewards", "gem_unlocks"), tables)
            assertEquals(1, db.rawQuery("SELECT COUNT(*) FROM gem_accounts", null).use { it.moveToFirst(); it.getInt(0) })
        }
    }

    @Test fun legacyDemoAccountDebugBuildRestoresDemoStudentSessionAndListsCandidates() {
        val repo = load(LegacyV1.LEGACY_DEMO)
        val s = repo.state.value
        assertEquals(User(LegacyV1.LEGACY_NAME, LegacyV1.LEGACY_EMAIL, AccountType.Student), s.user)
        assertEquals(setOf(LegacyV1.BAC_LESSON), s.completed)
        assertEquals(setOf(LegacyV1.BAC_LESSON), s.product.savedLessons)
        assertEquals(Language.English, s.language)
        assertTrue(s.localProfiles.isEmpty())
        val personal = "enmath_personal_${sha256("student:${LegacyV1.LEGACY_EMAIL}")}"
        assertEquals(listOf(LegacyCandidate("enmath_demo", false, "OWNERSHIP_UNRESOLVED_PRESERVED"),
            LegacyCandidate(personal, true, "CONFIRMED_LOCAL_SCOPE_STAGE_REQUIRED")), s.legacyCandidates)
        assertEquals("student:${LegacyV1.LEGACY_EMAIL}", raw(personal, "record_owner"))
        assertEquals(setOf(personal), prefs("enmath_demo").getStringSet("student_snapshot_files", null))
    }

    @Test fun legacyDemoAccountReleaseBuildDropsDemoSessionButKeepsData() {
        load(LegacyV1.LEGACY_DEMO)
        val release = LocalDemoRepository(false, prefs)
        assertNull(release.state.value.user)
        assertEquals(2, release.state.value.legacyCandidates.size)
        assertTrue(prefs("enmath_demo").contains("name"))
    }

    @Test fun currentBehaviour_legacyImportNeedsInternalMigrateWhichHasNoProductionCaller() {
        // S00: characterizes current behaviour; revisit in E02
        // LocalLearnerStore.migrate() is only reachable from tests; importConfirmedLegacy() can only select an
        // already-migrated profile, so in the shipped app a confirmed legacy candidate cannot be imported.
        val repo = load(LegacyV1.LEGACY_DEMO)
        val source = repo.state.value.legacyCandidates.single { it.canConfirm }.source
        assertThrows(IllegalArgumentException::class.java) { repo.importConfirmedLegacy(source, StudyStage.BAC, LegacyV1.LEGACY_NAME) }
        val migrated = LocalLearnerStore(prefs).migrate(source, StudyStage.BAC, LegacyV1.LEGACY_NAME)
        assertEquals(LegacyV1.LEGACY_EMAIL, migrated.legacyWalletKey); assertEquals(source, migrated.legacySource)
        val snapshot = LocalLearnerStore(prefs).load(migrated.id)
        assertEquals(setOf(LegacyV1.BAC_LESSON), snapshot.completed)
        assertTrue(snapshot.product.classes.isEmpty() && snapshot.product.assignments.isEmpty())
        val reopened = LocalDemoRepository(app)
        reopened.importConfirmedLegacy(source, StudyStage.BAC, LegacyV1.LEGACY_NAME)
        val user = reopened.state.value.user!!
        assertEquals(migrated.id, user.localId); assertEquals(LegacyV1.LEGACY_EMAIL, LocalGemsPolicy.owner(user))
        assertTrue(reopened.state.value.reviewRequired)
        assertEquals(setOf(LegacyV1.BAC_LESSON), reopened.state.value.completed)
        assertTrue("source is preserved", prefs(source).contains("product_v1"))
    }

    private fun sha256(v: String) = java.security.MessageDigest.getInstance("SHA-256")
        .digest(v.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
