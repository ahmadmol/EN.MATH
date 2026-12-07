package com.ahmadmol.enmath

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.features.explore.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-w393dp-h850dp")
@LooperMode(LooperMode.Mode.PAUSED)
class GraphPreparationHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    @Test fun changingViewportAndVisibilityDoesNotParseCurvesAgain() {
        var parses = 0
        val delegate = DemoGraphEngine()
        val engine = object : GraphEngine {
            override fun evaluate(expression: String, x: Double) = error("Sampling must use the prepared function")
            override fun prepare(expression: String): GraphFunction? { parses++; return delegate.prepare(expression) }
        }
        val zoom = mutableFloatStateOf(1f)
        val hidden = mutableStateOf(emptyList<String>())
        val curves = listOf("x^2", "sin(x)")
        ui.setContent {
            ENMathTheme(ThemeMode.Light, Language.English, true, StudyStage.BAC) { Surface {
                InteractiveGraphCanvas(curves, hidden.value, listOf(Color.Blue, Color.Green), engine,
                    zoom.floatValue, Offset.Zero, true, true, { _, _ -> }, false)
            } }
        }
        ui.waitForIdle()
        assertEquals(2, parses)
        ui.runOnIdle { zoom.floatValue = 2f; hidden.value = listOf("sin(x)") }
        ui.waitForIdle()
        assertEquals("Viewport interactions must reuse both compiled expressions", 2, parses)
    }

    @Test fun reachingTheCurveLimitKeepsTheDraftAndNormalizedDuplicatesCanRestoreHiddenCurves() {
        openLab("x^2")

        addFunction("y = x²")
        ui.onNodeWithText("This function is already plotted.").assertExists()
        ui.onNodeWithTag("graph-input").assertTextContains("y = x²")
        val visibility = ui.onNodeWithContentDescription("Show curve for x^2")
        visibility.performScrollTo().performClick().assertIsOff()
        ui.onNodeWithTag("graph-input-feedback").assertDoesNotExist()
        addFunction("y = x²")
        visibility.assertIsOn()
        ui.onNodeWithTag("graph-function-1").assertDoesNotExist()

        for (n in 1..7) addFunction("x + $n")
        addFunction("x + 8")
        ui.onNodeWithText("You can plot up to 8 functions. Remove one to add another.").assertExists()
        ui.onNodeWithTag("graph-input").assertTextContains("x + 8")
        ui.onNodeWithTag("graph-function-8").assertDoesNotExist()

        visibility.performScrollTo().performClick().assertIsOff()
        ui.onNodeWithContentDescription("Delete function x^2").performScrollTo().performClick()
        addFunction("x^2")
        ui.onNodeWithContentDescription("Show curve for x^2").assertIsOn()
    }

    @Test fun valueTablesAnnounceUndefinedAndDefinedSamples() {
        openLab("sqrt(x)")
        ui.onNodeWithTag("graph-values-toggle").performScrollTo().performClick()
        ui.onNodeWithContentDescription("At x = -1, y is undefined.").assertExists()
        ui.onNodeWithContentDescription("At x = 1, y = 1.").assertExists()
    }

    private fun openLab(expression: String) {
        ui.setContent {
            ENMathTheme(ThemeMode.Light, Language.English, true, StudyStage.G9) {
                Surface { ExploreScreen(expression) }
            }
        }
    }

    private fun addFunction(expression: String) {
        ui.onNodeWithTag("graph-input").performScrollTo().performTextReplacement(expression)
        ui.onNodeWithText("Add function").performScrollTo().performClick()
    }
}
