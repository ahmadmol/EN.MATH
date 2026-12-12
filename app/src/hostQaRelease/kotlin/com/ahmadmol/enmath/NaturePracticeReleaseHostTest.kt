package com.ahmadmol.enmath

import android.content.pm.ApplicationInfo
import com.ahmadmol.enmath.core.data.NaturePracticeBank
import com.ahmadmol.enmath.core.data.OriginalDraftBank
import com.ahmadmol.enmath.core.data.Grade9NatureLesson
import com.ahmadmol.enmath.core.data.Grade9Pilot
import com.ahmadmol.enmath.core.data.LocalDemoRepository
import com.ahmadmol.enmath.core.data.StudentContentManifest
import com.ahmadmol.enmath.core.model.StudyStage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.IOException

/** Actual Release unit-test resource package, without an Activity or any device. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-rSY")
class NaturePracticeReleaseHostTest {
    @Test fun releaseRepositoryUsesProductionEligibilityForBothStages() {
        val repo = LocalDemoRepository(RuntimeEnvironment.getApplication())
        repo.createLocalProfile("Synthetic G9", StudyStage.G9, true)
        val g9 = repo.state.value
        assertFalse(g9.internalContentEnabled)
        assertFalse(StudentContentManifest.allowsInternal(g9, StudyStage.G9))
        assertFalse(StudentContentManifest.allowsGrade9Activity(g9, Grade9NatureLesson.LESSON_ID))
        assertFalse(StudentContentManifest.allowsGrade9Activity(g9, Grade9Pilot.lessonId))
        repo.createLocalProfile("Synthetic Bac", StudyStage.BAC, true)
        val bac = repo.state.value
        assertFalse(StudentContentManifest.allowsInternal(bac, StudyStage.BAC))
        assertTrue(bac.books.isEmpty())
        assertTrue(bac.practiceSets.isEmpty())
    }

    @Test fun releaseIsNotDebuggableAndCannotLoadTheUnapprovedPilotAsset() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE)
        assertThrows(IOException::class.java) { NaturePracticeBank.load(context) }
        assertFalse(context.assets.list("content/g9").orEmpty().contains("nature_numbers_pilot.json"))
        assertNull(OriginalDraftBank.loadQa(context))
        assertThrows(IOException::class.java) { context.assets.open(OriginalDraftBank.ASSET) }
    }
}
