package com.ahmadmol.enmath

import android.content.pm.ApplicationInfo
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.LocalDemoRepository
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.ThemeMode
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.navigation.Routes
import com.ahmadmol.enmath.core.navigation.navigateToTab
import com.ahmadmol.enmath.core.navigation.restoreStudentTabState
import com.ahmadmol.enmath.core.navigation.showStudentNavigation
import com.ahmadmol.enmath.core.navigation.studentGraph
import com.ahmadmol.enmath.core.navigation.visibleScreenRoutes
import com.ahmadmol.enmath.features.solver.SolverViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

/**
 * Back stack, tab and history behaviour on the production student graph.
 * Replaces the old checks that read ProductGraphs.kt / ENMathApp.kt as text.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-w360dp-h800dp")
@LooperMode(LooperMode.Mode.PAUSED)
class StudentNavigationHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private lateinit var nav: NavHostController
    private lateinit var app: AppViewModel

    private fun mount(start: String) {
        val context = RuntimeEnvironment.getApplication()
        context.applicationInfo.flags = context.applicationInfo.flags or ApplicationInfo.FLAG_DEBUGGABLE
        ui.activity.applicationInfo.flags = ui.activity.applicationInfo.flags or ApplicationInfo.FLAG_DEBUGGABLE
        val files = mutableMapOf<String, FixturePreferences>()
        val repo = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }
        repo.createLocalProfile("طالب · Student", StudyStage.G9, false)
        app = AppViewModel(repo, ui.activity.applicationContext)
        val solver = SolverViewModel(SavedStateHandle())
        ui.setContent {
            ENMathTheme(ThemeMode.Light, Language.Arabic, true, StudyStage.G9) {
                Surface {
                    nav = rememberNavController()
                    // Same nesting as production: the student graph lives inside navigation(Routes.Main).
                    NavHost(nav, startDestination = Routes.Main) {
                        navigation(startDestination = start, route = Routes.Main) {
                            studentGraph(nav, app, solver, { nav.navigate(it) }, {}, { it() }, null)
                        }
                    }
                }
            }
        }
        ui.waitForIdle()
    }

    private fun route() = ui.runOnIdle { nav.currentDestination?.route }

    /** The production tab switch with the production restore rule for a G9 student. */
    private fun tab(destination: String) =
        nav.navigateToTab(destination, Routes.Home, restoreStudentTabState(StudyStage.G9, destination, teacher = false))

    private fun screens() = ui.runOnIdle { visibleScreenRoutes(nav.visibleEntries.value) }

    private fun click(tag: String) {
        val node = ui.onNodeWithTag(tag)
        val scrollable = ui.onAllNodes(hasTestTag(tag) and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()
        if (scrollable) node.performScrollTo()
        node.performClick()
        ui.waitForIdle()
    }

    @Test fun historyBackReturnsToTheScreenThatOpenedIt() {
        mount(Routes.Tools)
        ui.runOnIdle { nav.navigate("solver/history") }
        ui.onNodeWithTag("screen-history").assertExists()
        ui.onNode(hasTestTag("back") and hasAnyAncestor(hasTestTag("history-back"))).performClick()
        assertEquals(Routes.Tools, route())
    }

    @Test fun historyItemsOpenTheirSolutionAndGraphItemsOpenTheExplorer() {
        mount(Routes.Tools)
        val (solved, plotted) = ui.runOnIdle { app.history("2x+3=11", "equations") to app.history("x^2", "graph") }
        assertTrue(solved.isNotEmpty() && plotted.isNotEmpty())
        ui.runOnIdle { nav.navigate("solver/history") }
        click("history-item-$solved")
        assertEquals("solver/solution/{id}", route())
        assertEquals(solved, ui.runOnIdle { nav.currentBackStackEntry?.arguments?.getString("id") })
        ui.runOnIdle { nav.popBackStack() }
        click("history-item-$plotted")
        assertEquals("explore", route())
    }

    @Test fun eachTabKeepsItsOwnStackAndNeverStacksOnItself() {
        mount(Routes.Home)
        ui.runOnIdle { tab(Routes.Tools) }
        ui.runOnIdle { nav.navigate("solver/history") }
        ui.runOnIdle { tab(Routes.Home) }
        assertEquals(Routes.Home, route())
        ui.runOnIdle { tab(Routes.Tools) }
        assertEquals("Tools keeps the history screen it was on", "solver/history", route())
        ui.runOnIdle {
            tab(Routes.Home)
            tab(Routes.Home)
        }
        assertEquals(Routes.Home, route())
        assertNull("Home is never stacked on itself", ui.runOnIdle { nav.previousBackStackEntry })
    }

    @Test fun bottomBarShowsOnTabsAndHidesOnDetailsDespiteTheGraphEntry() {
        mount(Routes.Tools)
        val onTab = screens()
        assertEquals(listOf<String?>(Routes.Tools), onTab)
        assertTrue(showStudentNavigation(Routes.Tools, onTab, true, StudyStage.G9))
        ui.runOnIdle { nav.navigate("solver/history") }
        assertFalse(showStudentNavigation("solver/history", screens(), true, StudyStage.G9))
    }
}
