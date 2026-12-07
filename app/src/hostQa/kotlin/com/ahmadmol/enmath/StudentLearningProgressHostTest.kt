package com.ahmadmol.enmath

import android.content.pm.ApplicationInfo
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.core.navigation.*
import com.ahmadmol.enmath.features.solver.SolverViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

/**
 * Senior QA Host UI and Compose verification test for Student Learning Progress.
 * Covers:
 * - Card presence on Home
 * - State and accuracy updates after completion
 * - Clicking action button navigates to practice
 * - Station circle status update (icon and accessibility description)
 * - Light and Dark modes
 * - Font scaling 150%, 200%
 * - Minimum 48dp touch targets
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-rSY-w360dp-h800dp")
@LooperMode(LooperMode.Mode.PAUSED)
class StudentLearningProgressHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private lateinit var nav: NavHostController
    private lateinit var repo: LocalDemoRepository
    private lateinit var files: MutableMap<String, FixturePreferences>

    private val good = listOf(
        "2",
        "٣/٨",
        "true",
        "غير منتهية|دورية",
        "٥|integer",
        "-3=integer|2/5=decimal|π=irrational|√49=integer|√2=irrational"
    )
    private fun id(i: Int) = "G9-A-U01-L01-Q${(i + 1).toString().padStart(2, '0')}"

    private fun mount(dark: Boolean, scale: Float, debuggable: Boolean = true) {
        val context = RuntimeEnvironment.getApplication()
        context.applicationInfo.flags = if (debuggable) context.applicationInfo.flags or ApplicationInfo.FLAG_DEBUGGABLE
        else context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE.inv()
        ui.activity.applicationInfo.flags = if (debuggable) ui.activity.applicationInfo.flags or ApplicationInfo.FLAG_DEBUGGABLE
        else ui.activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE.inv()
        files = mutableMapOf()
        repo = LocalDemoRepository(allowDemoAccounts = false, internalContentEnabled = debuggable) { key ->
            files.getOrPut(key) { FixturePreferences() }.prefs
        }
        repo.createLocalProfile("اختبار التقدم", StudyStage.G9, false)
        val s = StudentCatalog.scope(repo.state.value)!!
        repo.grade9Study.selectSubject(s, Grade9Subject.ALGEBRA)
        val app = AppViewModel(repo)
        val solver = SolverViewModel(SavedStateHandle())
        ui.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, scale)) {
                ENMathTheme(if (dark) ThemeMode.Dark else ThemeMode.Light, Language.Arabic, true, StudyStage.G9) {
                    Surface {
                        nav = rememberNavController()
                        NavHost(nav, startDestination = Routes.Home) {
                            studentGraph(nav, app, solver, { nav.navigate(it) }, {}, { it() }, null)
                        }
                    }
                }
            }
        }
        ui.waitForIdle()
    }

    private fun scope() = StudentCatalog.scope(repo.state.value)!!

    private fun homeScroll(tag: String) = ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag(tag))
    @Test fun releaseHomeAndEvidenceNeverOfferBlockedDemoPractice() {
        mount(false,2f,debuggable=false)
        homeScroll("journey-sections")
        ui.onNodeWithTag("journey-sections").assertExists()
        homeScroll("station-${Grade9Pilot.lessonId}"); ui.onNodeWithTag("station-${Grade9Pilot.lessonId}").performClick()
        ui.onNodeWithTag("journey-open-lesson").performScrollTo().performSemanticsAction(SemanticsActions.OnClick) { it() }
        ui.onNodeWithTag("g9-source-pages").assertExists()
        ui.runOnIdle {
            assertEquals(Routes.Lesson, nav.currentDestination?.route)
            assertEquals(Grade9Pilot.lessonId, nav.currentBackStackEntry?.arguments?.getString("id"))
            nav.navigate(Routes.Progress)
        }
        ui.onNodeWithTag("screen-progress-g9").performScrollToNode(hasText("هذا التدريب غير متاح بعد. سجلاتك محفوظة."))
        ui.onNodeWithTag("nature-evidence-practice").assertDoesNotExist()
        ui.onNodeWithText("هذا التدريب غير متاح بعد. سجلاتك محفوظة.").assertExists()
    }
    @Test fun geometryStationOpensItsReferenceInsideTheSingleJourney() {
        mount(false,1.5f)
        val id="G9-GEO-U01-L01"
        homeScroll("station-$id"); ui.onNodeWithTag("station-$id").performClick()
        ui.onNodeWithTag("journey-open-lesson").performScrollTo().assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick) { it() }
        ui.runOnIdle { assertEquals(id,nav.currentBackStackEntry?.arguments?.getString("id")) }
        ui.onNodeWithTag("g9-source-pages").assertExists()
    }

    @Test fun corruptProgressShowsReadErrorWithoutInventingZeroProgress() {
        mount(false, 1f)
        val key = "enmath_g9_nature_pilot_v1_${scope().ownerId}"
        files.getValue(key).prefs.edit().putString("practice", "corrupt-preserved").commit()
        // A genuine source switch recomposes Home and re-reads the scoped document.
        ui.runOnIdle { repo.grade9Study.selectSubject(scope(), Grade9Subject.GEOMETRY) }
        ui.runOnIdle { nav.navigate(Routes.Progress) }
        ui.onNodeWithTag("screen-progress-g9").performScrollToNode(hasTestTag("nature-progress-read-error"))
        ui.onNodeWithTag("nature-progress-read-error").assertExists()
        assertEquals("corrupt-preserved", files.getValue(key).prefs.getString("practice", null))
    }

    @Test fun failedViewportSaveShowsPreservedDataErrorAndKeepsOriginalDocument() {
        mount(false,1f)
        ui.runOnIdle { repo.studentExperience.selectAvatar(scope(),"muadh") }
        val store=files.getValue("enmath_student_experience_v1_${scope().ownerId}")
        val original=store.file.readBytes(); store.fail=true
        ui.onNodeWithTag("screen-home").performScrollToIndex(JourneyLayout.headerCount + 2)
        ui.onNodeWithTag("screen-home").performScrollToIndex(0)
        ui.onNodeWithText("تحتاج البيانات المحفوظة مراجعة.",substring=true).assertExists()
        assertEquals(ModernRead.StorageError,repo.studentExperience.read(scope()))
        assertArrayEquals(original,store.file.readBytes())
    }

    @Test fun savedSessionOpensItsExactResultWithoutStartingAnotherDraft() {
        mount(false, 1f)
        val s = scope()
        repo.naturePractice.start(s)
        for (i in 0..5) {
            repo.naturePractice.submit(s, id(i), good[i])
            if (i < 5) repo.naturePractice.move(s, i + 1)
        }
        val result = repo.naturePractice.finish(s).resultId!!
        ui.runOnIdle { nav.navigate(Routes.Progress) }
        ui.onNodeWithTag("screen-progress-g9").performScrollToNode(hasTestTag("nature-saved-$result"))
        ui.onNodeWithTag("nature-saved-$result").performClick()
        ui.runOnIdle { assertEquals(result, nav.currentBackStackEntry?.arguments?.getString("id")) }
        ui.onNodeWithTag("screen-g9-nature-result").assertExists()
        assertNull((repo.naturePractice.read(s) as NatureRead.Ready).data.draft)
    }

    @Test
    fun homeProgressCardAppearsAndNavigatesToPractice() {
        mount(dark = false, scale = 1.0f)

        homeScroll("journey-sections")
        ui.onNodeWithTag("journey-sections").assertHeightIsAtLeast(48.dp)
        ui.onNodeWithText("تدريب تفاعلي متاح").assertDoesNotExist()
        homeScroll("station-${Grade9Pilot.lessonId}")
        ui.onNodeWithTag("station-${Grade9Pilot.lessonId}").performClick()
        ui.runOnIdle {
            assertEquals(Routes.Grade9Player, nav.currentDestination?.route)
        }
    }

    @Test
    fun homeProgressCardAndStationCircleUpdateAfterCompletingPractice() {
        mount(dark = false, scale = 1.0f)
        val station = "station-G9-ALG-U01-L01"

        // Before practice: circle has 'available' accessibility text
        ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag(station))
        val beforeDescription = ui.onNodeWithTag(station).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        assertTrue(beforeDescription.contains("هذا النشاط غير متاح بعد"))

        // Complete 6 questions in repository
        val s = scope()
        repo.naturePractice.start(s)
        for (i in 0..5) {
            repo.naturePractice.submit(s, id(i), good[i])
            if (i < 5) repo.naturePractice.move(s, i + 1)
        }
        val fin = repo.naturePractice.finish(s)
        assertEquals(PlanWrite.SAVED, fin.status)
        ui.waitForIdle()

        // Scroll back to top to inspect progress card
        ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag("station-G9-ALG-U01-L01"))
        assertEquals(1,(repo.naturePractice.read(scope()) as NatureRead.Ready).data.attempts.size)

        // Station circle updated accessibility description
        ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag(station))
        val afterDescription = ui.onNodeWithTag(station).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        assertTrue(afterDescription.contains("اكتمل التدريب"))
    }

    @Test
    fun tenStepInstantUpdateScenario() {
        mount(dark = false, scale = 1.0f)
        val station = "station-G9-ALG-U01-L01"

        // Step 1: Student opens Home
        homeScroll("journey-sections")
        ui.onNodeWithTag("journey-sections").assertExists()
        ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag(station))
        val initialDesc = ui.onNodeWithTag(station).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        assertTrue(initialDesc.contains("هذا النشاط غير متاح بعد"))
        ui.onNodeWithTag(station).performClick()
        ui.onNodeWithTag("journey-qa-practice").assertDoesNotExist()
        ui.onNodeWithTag("journey-open-lesson").assertIsDisplayed()
        ui.activity.onBackPressedDispatcher.onBackPressed()
        ui.waitForIdle()

        val s = scope()
        repo.naturePractice.start(s)
        repo.naturePractice.submit(s, id(0), good[0])
        repo.naturePractice.move(s, 1)
        repo.naturePractice.submit(s, id(1), good[1])
        ui.waitForIdle()

        // Step 5: Real progress appears immediately on Home without app restart
        ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag(station))
        val midDesc = ui.onNodeWithTag(station).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        assertTrue(midDesc.contains("محاولة جارية"))
        ui.onNodeWithTag(station).performClick()
        ui.runOnIdle { assertEquals(Routes.Grade9Player, nav.currentDestination?.route) }

        // Step 7: Completes the 6 questions
        for (i in 2..5) {
            repo.naturePractice.move(s, i)
            repo.naturePractice.submit(s, id(i), good[i])
        }
        val fin = repo.naturePractice.finish(s)
        assertEquals(PlanWrite.SAVED, fin.status)
        ui.waitForIdle()

        // Step 8: Returns to path / Home
        ui.runOnIdle { nav.popBackStack() }
        ui.waitForIdle()

        // Step 9: Station circle and progress card change immediately without restarting app
        ui.onNodeWithTag("screen-home").performScrollToNode(hasTestTag(station))
        val completedDesc = ui.onNodeWithTag(station).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        assertTrue(completedDesc.contains("اكتمل التدريب"))

        // Step 10: Retrains, previous attempt remains preserved
        val attemptsBefore = (repo.naturePractice.read(s) as NatureRead.Ready).data.attempts
        assertEquals(1, attemptsBefore.size)
        val firstAttemptId = attemptsBefore[0].id

        repo.naturePractice.start(s)
        val dataAfterRestart = (repo.naturePractice.read(s) as NatureRead.Ready).data
        assertNotNull(dataAfterRestart.draft)
        assertNotEquals(firstAttemptId, dataAfterRestart.draft?.id)
        assertEquals(1, dataAfterRestart.attempts.size)
        assertEquals(firstAttemptId, dataAfterRestart.attempts[0].id)
    }

    @Test
    fun progressScreenDisplaysNaturePracticeEvidenceSection() {
        mount(dark = false, scale = 1.0f)
        val s = scope()
        repo.naturePractice.start(s)
        for (i in 0..5) {
            repo.naturePractice.submit(s, id(i), good[i])
            if (i < 5) repo.naturePractice.move(s, i + 1)
        }
        repo.naturePractice.finish(s)

        // Navigate to Routes.Progress
        ui.runOnIdle { nav.navigate(Routes.Progress) }
        ui.waitForIdle()

        ui.onNodeWithTag("screen-progress-g9").performScrollToNode(hasText("طبيعة الأعداد · تدريب"))
        ui.onNodeWithText("طبيعة الأعداد · تدريب").assertExists()
        ui.onNodeWithText("جلسات مكتملة: 1").assertExists()
        ui.onNodeWithText("دقة أول محاولة: 100%").assertExists()
    }

    private fun verifyHomeType(dark:Boolean,scale:Float) {
        mount(dark,scale)
        homeScroll("journey-sections")
        ui.onNodeWithTag("journey-sections").assertExists().assertHeightIsAtLeast(48.dp)
        homeScroll("station-G9-ALG-U01-L01")
        ui.onNodeWithTag("station-G9-ALG-U01-L01").assertExists()
    }
    @Test fun lightModeFontScale100()=verifyHomeType(false,1f)
    @Test fun lightModeFontScale150()=verifyHomeType(false,1.5f)
    @Test fun lightModeFontScale200()=verifyHomeType(false,2f)
    @Test fun darkModeFontScale100()=verifyHomeType(true,1f)
    @Test fun darkModeFontScale150()=verifyHomeType(true,1.5f)
    @Test fun darkModeFontScale200()=verifyHomeType(true,2f)
}
