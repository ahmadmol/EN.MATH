package com.ahmadmol.enmath

import android.content.SharedPreferences
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.model.AccountType
import com.ahmadmol.enmath.core.model.StudyStage
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class FoundationContractsTest {
    private class Stores {
        val files = mutableMapOf<String, FixturePreferences>()
        var beforeEdit: (String) -> Unit = {}

        fun prefs(name: String): SharedPreferences {
            val prefs = files.getOrPut(name) { FixturePreferences() }.prefs
            return object : SharedPreferences by prefs {
                override fun edit(): SharedPreferences.Editor {
                    beforeEdit(name)
                    return prefs.edit()
                }
            }
        }

        fun repository(previews: Boolean = true) = LocalDemoRepository(false, previews, ::prefs)
        fun reopenFiles() { files.replaceAll { _, previous -> FixturePreferences(previous.file) } }
    }

    @Test fun publicationManifestMatchesCatalogAndRejectsBrokenIdsOrVersions() {
        StudentContentManifest.validateCatalog()
        val reference = Grade9Pilot.ref
        StudentContentManifest.validateCatalog(setOf(reference))
        for (broken in listOf(
            reference.copy(lessonId = "missing"),
            reference.copy(stage = StudyStage.BAC),
            reference.copy(edition = "unverified"),
            reference.copy(revision = reference.revision + 1),
            reference.copy(sourceId = "foreign"),
            reference.copy(sourceSha256 = "different"),
        )) {
            assertThrows(IllegalArgumentException::class.java) {
                StudentContentManifest.validateCatalog(setOf(broken))
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            StudentContentManifest.validateCatalog(setOf(reference, reference.copy(revision = 9)))
        }
    }

    @Test fun guestsRetainUuidAndFileAcrossStageChangesAndRestart() {
        val stores = Stores()
        val initial = stores.repository()
        val g9 = initial.createLocalProfile("G9 guest", StudyStage.G9, true)
        val oldScope = requireNotNull(StudentCatalog.scope(initial.state.value))
        assertEquals(PlanWrite.SAVED, initial.grade9Study.section(oldScope, 2))
        val bac = initial.createLocalProfile("Bac guest", StudyStage.BAC, true)
        assertNotEquals(UUID.fromString(g9.id), UUID.fromString(bac.id))
        assertEquals(PlanWrite.OWNER_CHANGED, initial.grade9Study.section(oldScope, 3))
        assertEquals(g9.id, initial.createLocalProfile("Other label", StudyStage.G9, true).id)
        stores.reopenFiles()
        val restored = stores.repository()
        val scope = requireNotNull(StudentCatalog.scope(restored.state.value))
        assertEquals(g9.id, scope.ownerId)
        assertEquals(StudyStage.G9, scope.stage)
        assertNotEquals(oldScope.generation, scope.generation)
        assertEquals(2, (restored.grade9Study.read(scope) as G9StudyRead.Ready).data.section)
        assertFalse(StudentCatalog.accepts(restored.state.value, scope.copy(stage = StudyStage.BAC)))
        val state = restored.state.value
        assertNull(StudentCatalog.scope(state.copy(user = state.user!!.copy(localId = "1-1-1-1-1"))))
        assertNull(StudentCatalog.scope(state.copy(user = state.user!!.copy(studyStage = null))))
        assertNull(StudentCatalog.scope(state.copy(user = state.user!!.copy(type = AccountType.Teacher))))
    }

    @Test fun switchDuringEditorStagingRejectsCommitEvenAfterReturningToSameProfile() {
        val stores = Stores()
        val repo = stores.repository()
        val g9 = repo.createLocalProfile("A", StudyStage.G9, false)
        val scope = requireNotNull(StudentCatalog.scope(repo.state.value))
        val other = repo.createLocalProfile("B", StudyStage.G9, false)
        repo.selectLocalProfile(g9.id)
        val inFlight = requireNotNull(StudentCatalog.scope(repo.state.value))
        val key = "enmath_source_workspace_v1_${g9.id}_G9"
        stores.beforeEdit = { name ->
            if (name == key) {
                repo.selectLocalProfile(other.id)
                repo.selectLocalProfile(g9.id)
            }
        }
        assertEquals(PlanWrite.OWNER_CHANGED, repo.sourceWorkspace.visit(inFlight, Grade9Pilot.ref))
        assertEquals(0, stores.files.getValue(key).commitCount)
        assertEquals(SourceWorkspaceRead.OwnerChanged, repo.sourceWorkspace.read(scope))
        val current = requireNotNull(StudentCatalog.scope(repo.state.value))
        assertNull((repo.sourceWorkspace.read(current) as SourceWorkspaceRead.Ready).workspace.visitedId)
        repo.selectLocalProfile(other.id)
        val next = requireNotNull(StudentCatalog.scope(repo.state.value))
        assertNull((repo.sourceWorkspace.read(next) as SourceWorkspaceRead.Ready).workspace.visitedId)
    }

    @Test fun lateProductTransformCannotWriteIntoNewProfile() {
        val repo = Stores().repository()
        val other = repo.createLocalProfile("B", StudyStage.BAC, false)
        val first = repo.createLocalProfile("A", StudyStage.BAC, false)
        val ticket = requireNotNull(StudentCatalog.scope(repo.state.value))
        assertFalse(repo.changeScoped(ticket) {
            repo.selectLocalProfile(other.id)
            it.copy(searches = listOf("late"))
        })
        assertTrue(repo.state.value.product.searches.isEmpty())
        repo.selectLocalProfile(first.id)
        val current = requireNotNull(StudentCatalog.scope(repo.state.value))
        assertFalse(repo.recordCommand(current, null, "late", "late") {
            repo.selectLocalProfile(other.id)
            it.copy(searches = listOf("late"))
        })
        assertTrue(repo.state.value.product.commandReceipts.isEmpty())
        assertTrue(repo.state.value.product.searches.isEmpty())
        repo.selectLocalProfile(first.id)
        assertTrue(repo.state.value.product.searches.isEmpty())
    }

    @Test fun releaseKeepsBothIndexesAndRejectsUnpublishedPractice() {
        val repo = Stores().repository(previews = false)
        repo.createLocalProfile("G9", StudyStage.G9, true)
        val g9 = repo.state.value
        val g9Scope = requireNotNull(StudentCatalog.scope(g9))
        val catalog = requireNotNull(SourceCurricula.forState(g9))
        assertEquals(32, catalog.researches.size)
        assertTrue(StudentContentManifest.publishedReferences.isEmpty())
        assertTrue(StudentCatalog.acceptsReference(g9, Grade9Pilot.ref))
        assertFalse(StudentContentManifest.allowsGrade9Activity(g9, Grade9Pilot.lessonId))
        assertFalse(StudentContentManifest.allowsGrade9Activity(g9, Grade9NatureLesson.LESSON_ID))
        assertEquals(PlanWrite.INVALID, repo.grade9Study.passCheckpoint(g9Scope, Grade9Pilot.checkpoint.answer))
        assertEquals(NatureRead.OwnerChanged, repo.naturePractice.start(g9Scope))
        assertEquals(PlanWrite.SAVED, repo.sourceWorkspace.visit(g9Scope, Grade9Pilot.ref))
        assertTrue(repo.state.value.completed.isEmpty())
        repo.createLocalProfile("Bac", StudyStage.BAC, true)
        val bac = repo.state.value
        assertEquals(63, SourceCurricula.forState(bac)?.researches?.size)
        assertEquals(FocusWrite.INVALID, repo.focusSessions.prepare(
            requireNotNull(StudentCatalog.scope(bac)),
            FocusSessionEngine.defaultGoal(StudyStage.G9),
            FocusDefaults.FOCUS_25_MS,
        ))
        assertTrue(bac.lessons.isEmpty())
        assertTrue(bac.questions.isEmpty())
        assertTrue(bac.practiceSets.isEmpty())
        assertFalse(StudentContentManifest.allowsGrade9Activity(bac.copy(internalContentEnabled = true), Grade9Pilot.lessonId))
        assertTrue(StudentContentManifest.allowsGrade9Activity(g9.copy(internalContentEnabled = true), Grade9Pilot.lessonId))
        assertTrue(StudentContentManifest.allowsGrade9Activity(g9.copy(internalContentEnabled = true), Grade9NatureLesson.LESSON_ID))
        assertFalse(StudentContentManifest.allowsGrade9Activity(g9.copy(internalContentEnabled = true), "G9-ALG-U01-L02"))
    }

    @Test fun releasePreservesBacAttemptsAndRejectsOtherOwnersAndNewDemoWrites() {
        val stores = Stores()
        val debug = stores.repository()
        val owner = debug.createLocalProfile("Bac A", StudyStage.BAC, false)
        val set = debug.state.value.practiceSets.first()
        assertTrue(AppViewModel(debug).recordPractice(set.id, emptyMap(), 15, commandId = "saved"))
        val recorded = debug.state.value.product.attempts.single()
        debug.createLocalProfile("Bac B", StudyStage.BAC, false)
        stores.reopenFiles()
        val release = stores.repository(previews = false)
        assertNull(savedPracticeAttempt(release.state.value, set.id, "saved"))
        release.selectLocalProfile(owner.id)
        assertEquals(recorded, savedPracticeAttempt(release.state.value, set.id, "saved"))
        assertFalse(AppViewModel(release).recordPractice(set.id, emptyMap(), 15))
        assertEquals(listOf(recorded), release.state.value.product.attempts)
    }
}
