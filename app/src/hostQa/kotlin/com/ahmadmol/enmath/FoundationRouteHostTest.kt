package com.ahmadmol.enmath

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.ThemeMode
import com.ahmadmol.enmath.core.navigation.Routes
import com.ahmadmol.enmath.core.navigation.studentGraph
import com.ahmadmol.enmath.features.solver.SolverViewModel
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-w393dp-h850dp")
class FoundationRouteHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun studentGraphRejectsDirectQaRoutesAndKeepsIndexedReferences() {
        val stores = mutableMapOf<String, FixturePreferences>()
        fun repository(previews: Boolean) = LocalDemoRepository(false, previews) {
            stores.getOrPut(it) { FixturePreferences() }.prefs
        }
        val preparation = repository(true)
        val bacOwner = preparation.createLocalProfile("Synthetic Bac", StudyStage.BAC, true)
        val savedSet = preparation.state.value.practiceSets.first()
        val savedAnswers = savedSet.questionIds.associateWith { id ->
            preparation.state.value.questions.first { it.id == id }.answer
        }
        assertTrue(AppViewModel(preparation).recordPractice(savedSet.id, savedAnswers, 15, commandId = "historical"))
        preparation.createLocalProfile("Synthetic G9", StudyStage.G9, true)
        val scope = requireNotNull(StudentCatalog.scope(preparation.state.value))
        val practice = preparation.naturePractice
        assertTrue(practice.start(scope) is NatureRead.Ready)
        val answers = listOf("2", "3/8", "true", "غير منتهية|دورية", "5|integer",
            "-3=integer|2/5=decimal|π=irrational|√49=integer|√2=irrational")
        StudentLearningProgressEngine.ALL_NATURE_IDS.zip(answers).forEachIndexed { index, (id, answer) ->
            assertEquals(true, practice.submit(scope, id, answer).correct)
            if (index < answers.lastIndex) assertEquals(PlanWrite.SAVED, practice.move(scope, index + 1))
        }
        val archived = requireNotNull(practice.finish(scope).resultId)
        val repo = repository(false)
        val app = AppViewModel(repo)
        val solver = SolverViewModel(SavedStateHandle())
        lateinit var nav: NavHostController
        ui.setContent {
            ENMathTheme(ThemeMode.Light, Language.English, true, StudyStage.G9) {
                nav = rememberNavController()
                NavHost(nav, startDestination = Routes.Study) {
                    studentGraph(nav, app, solver, { nav.navigate(it) }, {}, { it() }, null)
                }
            }
        }
        ui.onNodeWithTag("screen-study-g9").assertExists()
        val activeOwner = repo.state.value.user?.localId
        for (route in listOf(
            "g9/player/${Grade9Pilot.lessonId}", "g9/player/${Grade9NatureLesson.LESSON_ID}",
            "g9/practice", NaturePracticeGrader.ROUTE, "qa/practice/${Grade9Pilot.lessonId}",
            "qa/result/foreign", "qa/review", "g9/result/foreign", "g9/nature-result/foreign",
            Routes.AlgebraRace, Routes.FractionShip,
            SourceCurricula.forStage(StudyStage.BAC).researches.first().route,
        )) {
            ui.runOnIdle { nav.navigate(route) }
            ui.onNodeWithTag("return-to-curriculum").assertExists()
        }
        for (id in listOf(Grade9Pilot.lessonId, Grade9NatureLesson.LESSON_ID)) {
            ui.runOnIdle { nav.navigate("lesson/$id") }
            ui.onNodeWithTag("g9-source-pages").assertExists()
        }
        ui.runOnIdle { nav.navigate("search") }
        ui.onNode(hasSetTextAction()).performTextInput("كسور مختزلة")
        ui.onNodeWithTag("source-search-lesson/${Grade9Pilot.lessonId}")
            .performScrollTo().performClick()
        ui.onNodeWithTag("g9-source-pages").assertExists()
        ui.runOnIdle { nav.navigate("g9/nature-result/$archived") }
        ui.onNodeWithText("Session complete").assertExists()
        ui.onNodeWithText("Practice again").assertDoesNotExist()
        assertTrue(repo.state.value.product.attempts.isEmpty())
        assertTrue(repo.state.value.completed.isEmpty())
        assertEquals(activeOwner, repo.state.value.user?.localId)
        assertEquals(StudyStage.G9, repo.state.value.user?.studyStage)

        ui.runOnIdle { repo.selectLocalProfile(bacOwner.id) }
        ui.runOnIdle { nav.navigate("practice/${savedSet.id}/result?attempt=historical") }
        ui.onAllNodesWithText("Your answer: ${savedAnswers.values.first()}")[0]
            .performScrollTo().assertExists()
        ui.onNodeWithTag("result-retry").assertDoesNotExist()
        ui.runOnIdle { nav.navigate(Routes.Home) }
        ui.onNodeWithText("Open curriculum").performClick()
        ui.onNodeWithTag("screen-study").assertExists()
        ui.onNodeWithTag("bac-legacy-lessons").assertDoesNotExist()
        val exampleSet = StudentCatalog.catalog(StudyStage.BAC).sets.first().id
        for (route in listOf("study/demo", "lesson/limits-practice", "practice/$exampleSet")) {
            ui.runOnIdle { nav.navigate(route) }
            ui.onNodeWithTag("return-to-curriculum").assertExists()
        }
    }
}
