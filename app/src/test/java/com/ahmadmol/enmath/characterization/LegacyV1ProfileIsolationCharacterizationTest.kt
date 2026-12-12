package com.ahmadmol.enmath.characterization

import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.localgems.LocalGemsPolicy
import com.ahmadmol.enmath.core.model.*
import org.junit.Assert.*
import org.junit.Test

/** S00: data of one local profile never appears in another profile or the guest. */
class LegacyV1ProfileIsolationCharacterizationTest : LegacyV1Test() {

    @Test fun eachProfileReadsOnlyItsOwnDocuments() {
        val repo = load(); atFixtureFocusTime()
        val a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val aStudy = g9(repo, a)
        assertTrue(repo.state.value.product.attempts.isEmpty() && repo.state.value.completed.isEmpty())

        val b = LegacyV1.select(repo, LegacyV1.STUDENT_B)
        g9(repo, b).let {
            assertEquals(LegacyV1.B_DRAFT, it.draft?.id); assertTrue(it.attempts.isEmpty() && it.files.isEmpty())
            assertNull(it.checkpoint); assertEquals(0, it.section); assertNull(it.activeSubject)
        }
        assertTrue(nature(repo, b).attempts.isEmpty())
        assertEquals(StudyPlan(), plan(repo, b))
        assertEquals(SourceWorkspace(), workspace(repo, b))
        assertNull(modern(repo, b).selectedAvatarId)
        assertTrue(repo.state.value.product.attempts.isEmpty() && repo.state.value.completed.isEmpty())

        val guest = LegacyV1.select(repo, LegacyV1.GUEST)
        g9(repo, guest).let { assertNull(it.draft); assertTrue(it.attempts.isEmpty() && it.files.isEmpty()); assertEquals(1, it.section) }
        assertEquals(NaturePracticeData(), nature(repo, guest))
        assertEquals(listOf(LegacyV1.GUEST_GOAL), plan(repo, guest).tasks.map { it.id })
        assertEquals(FocusStore(), focusStore(repo, guest))
        assertNull(LocalGemsPolicy.owner(repo.state.value.user))

        val bac = LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        assertEquals(G9StudyRead.OwnerChanged, repo.grade9Study.read(bac))
        assertEquals(NatureRead.OwnerChanged, repo.naturePractice.read(bac))
        assertEquals(listOf(LegacyV1.BAC_GOAL), plan(repo, bac).tasks.map { it.id })
        assertTrue(focusStore(repo, bac).history.isEmpty())

        // Every per-profile file is keyed by the owner UUID and carries that owner inside the document.
        val ids = repo.state.value.localProfiles.map { it.id }.toSet()
        LegacyV1.prefsFiles(LegacyV1.MULTI_PROFILE).map { it.name.removeSuffix(".xml") }
            .filterNot { it == "enmath_demo" || it == "enmath_local_identities_v1" }.forEach { name ->
                val owner = ids.single { name.contains(it) }
                prefs(name).all.values.forEach { value -> assertTrue(name, (value as String).contains("\"owner\":\"$owner\"")) }
                ids.filterNot { it == owner }.forEach { other -> assertFalse(name, prefs(name).all.values.any { (it as String).contains(other) }) }
            }
        assertEquals(aStudy, g9(repo, LegacyV1.select(repo, LegacyV1.STUDENT_A)))
    }

    @Test fun staleScopeOfAnotherProfileIsRejectedWithoutWriting() {
        val repo = load()
        val a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val b = LegacyV1.select(repo, LegacyV1.STUDENT_B)
        val before = LegacyV1.prefsFiles(LegacyV1.MULTI_PROFILE).associate { it.name to prefs(it.name.removeSuffix(".xml")).all }
        assertEquals(G9StudyRead.OwnerChanged, repo.grade9Study.read(a))
        assertEquals(PlanWrite.OWNER_CHANGED, repo.grade9Study.section(a, 5))
        assertEquals(PlanWrite.OWNER_CHANGED, repo.planner.progress(a, 2, "s00-stale", LegacyV1.A_GOAL, 1, 0))
        assertEquals(FocusWrite.OWNER_CHANGED, focus(repo).pause(a, LegacyV1.A_FOCUS_RUNNING))
        assertEquals(NatureRead.OwnerChanged, repo.naturePractice.start(a))
        assertEquals(ModernWrite.OWNER_CHANGED, repo.studentExperience.selectAvatar(a, "omar"))
        assertFalse(repo.recordCommand(a, null, "s00-stale", "payload") { it })
        // A scope from an older activation of the same profile is stale too (generation changes on select).
        LegacyV1.select(repo, LegacyV1.STUDENT_A)
        assertEquals(PlanWrite.OWNER_CHANGED, repo.grade9Study.section(a, 5))
        assertEquals(PlanWrite.OWNER_CHANGED, repo.grade9Study.section(b, 5))
        val after = LegacyV1.prefsFiles(LegacyV1.MULTI_PROFILE).associate { it.name to prefs(it.name.removeSuffix(".xml")).all }
        assertEquals(before - "enmath_local_identities_v1.xml", after - "enmath_local_identities_v1.xml")
    }

    @Test fun switchingProfilesAndBackPreservesDraftsAndFocusSessions() {
        val repo = load(); atFixtureFocusTime()
        var a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val study = g9(repo, a); val focusA = focusStore(repo, a)
        var b = LegacyV1.select(repo, LegacyV1.STUDENT_B)
        val natureB = nature(repo, b); val studyB = g9(repo, b)
        LegacyV1.select(repo, LegacyV1.GUEST); LegacyV1.select(repo, LegacyV1.STUDENT_BAC)
        repo.logout()
        assertNull(repo.state.value.user)
        a = LegacyV1.select(repo, LegacyV1.STUDENT_A)
        assertEquals(study, g9(repo, a)); assertEquals(focusA, focusStore(repo, a))
        assertEquals(FocusSessionStatus.RUNNING, focusStore(repo, a).active?.status)
        b = LegacyV1.select(repo, LegacyV1.STUDENT_B)
        assertEquals(natureB, nature(repo, b)); assertEquals(studyB, g9(repo, b))
        // And across a process restart.
        val restarted = LocalDemoRepository(app)
        assertEquals(LegacyV1.profile(restarted, LegacyV1.STUDENT_B).id, restarted.state.value.user?.localId)
        assertEquals(natureB, nature(restarted, StudentCatalog.scope(restarted.state.value)!!))
    }

    @Test fun logoutClearsActiveProfileAndRestartShowsProfilePicker() {
        val repo = load()
        repo.logout()
        val restarted = LocalDemoRepository(app)
        assertNull(restarted.state.value.user)
        assertEquals(4, restarted.state.value.localProfiles.size)
        assertFalse(restarted.state.value.catalogAvailable)
    }

    @Test fun creatingASecondGuestForTheSameStageReusesTheExistingGuest() {
        val repo = load()
        val guest = LegacyV1.profile(repo, LegacyV1.GUEST)
        val again = repo.createLocalProfile("Another Test Guest", StudyStage.G9, true)
        assertEquals(guest, again)
        assertEquals(4, repo.state.value.localProfiles.size)
        val bacGuest = repo.createLocalProfile("Test Bac Guest", StudyStage.BAC, true)
        assertNotEquals(guest.id, bacGuest.id)
        assertEquals(5, repo.state.value.localProfiles.size)
        assertEquals(LearnerSnapshot(last = "limits-practice"), LocalLearnerStore(prefs).load(bacGuest.id))
        val g9Student = repo.createLocalProfile("Test Student C", StudyStage.G9, false)
        assertEquals(LearnerSnapshot(last = ""), LocalLearnerStore(prefs).load(g9Student.id))
    }

    @Test fun profileStageIsImmutableAndNewProfilesStartEmpty() {
        val repo = load()
        LegacyV1.select(repo, LegacyV1.STUDENT_A)
        val user = repo.state.value.user!!
        assertThrows(IllegalArgumentException::class.java) {
            repo.signIn(user.copy(studyStage = StudyStage.BAC))
        }
        val c = repo.createLocalProfile("Test Student C", StudyStage.G9, false)
        val scope = StudentCatalog.scope(repo.state.value)!!
        assertEquals(c.id, scope.ownerId)
        assertEquals(G9StudyData(), g9(repo, scope)); assertEquals(NaturePracticeData(), nature(repo, scope))
        assertEquals(StudyPlan(), plan(repo, scope)); assertEquals(FocusStore(), focusStore(repo, scope))
    }

    @Test fun appPreferencesAreDeviceWideNotPerProfile() {
        // Theme, language and onboarding live in enmath_demo and are shared by all local profiles.
        val repo = load()
        listOf(LegacyV1.STUDENT_B, LegacyV1.GUEST, LegacyV1.STUDENT_BAC).forEach {
            LegacyV1.select(repo, it)
            assertEquals(ThemeMode.Dark, repo.state.value.theme); assertEquals(Language.English, repo.state.value.language)
        }
        repo.setTheme(ThemeMode.Light)
        LegacyV1.select(repo, LegacyV1.STUDENT_A)
        assertEquals(ThemeMode.Light, repo.state.value.theme)
    }
}
