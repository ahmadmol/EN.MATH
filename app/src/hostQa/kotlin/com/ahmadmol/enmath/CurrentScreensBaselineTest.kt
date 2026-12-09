package com.ahmadmol.enmath

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.core.navigation.*
import com.ahmadmol.enmath.features.solver.SolverViewModel
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/**
 * E01 baseline of the current (pre-redesign) student screens: production Compose and navigation, isolated
 * stores, 360x800 dp. These are the "before" images that I-scripts compare against L3. Re-record only on an
 * intended UI change: `gradlew :app:testDebugUnitTest -Proborazzi.test.record=true --tests *CurrentScreensBaselineTest*`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSY-w360dp-h800dp-xhdpi")
@LooperMode(LooperMode.Mode.PAUSED)
class CurrentScreensBaselineTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private val files = mutableMapOf<String, FixturePreferences>()
    // Font hinting differs slightly between host OSes; 1% of pixels is far below any real layout change.
    private val options = RoborazziOptions(compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.01f))

    private fun shot(name: String, route: String, stage: StudyStage = StudyStage.G9, dark: Boolean = false,
        language: Language = Language.Arabic, scale: Float = 1f) {
        val repo = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }
        repo.createLocalProfile("نور", stage, false)
        if (stage == StudyStage.G9) repo.grade9Study.selectSubject(StudentCatalog.scope(repo.state.value)!!, Grade9Subject.ALGEBRA)
        val app = AppViewModel(repo)
        val solver = SolverViewModel(SavedStateHandle())
        ui.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                ENMathTheme(if (dark) ThemeMode.Dark else ThemeMode.Light, language, true, stage) {
                    Surface {
                        val nav = rememberNavController()
                        NavHost(nav, startDestination = route) { studentGraph(nav, app, solver, { nav.navigate(it) }, {}, { it() }, null) }
                    }
                }
            }
        }
        ui.waitForIdle()
        ui.onRoot().captureRoboImage("src/test/screenshots/current_$name.png", roborazziOptions = options)
    }

    @Test fun homeG9Light() = shot("home_g9_ar_light", Routes.Home)
    @Test fun homeG9Dark() = shot("home_g9_ar_dark", Routes.Home, dark = true)
    @Test fun homeG9Large() = shot("home_g9_ar_light_200", Routes.Home, scale = 2f)
    @Test fun homeG9English() = shot("home_g9_en_light", Routes.Home, language = Language.English)
    @Test fun homeBacLight() = shot("home_bac_ar_light", Routes.Home, stage = StudyStage.BAC)
    @Test fun study() = shot("study_g9_ar_light", Routes.Study)
    @Test fun tools() = shot("tools_g9_ar_light", Routes.Tools)
    @Test fun progress() = shot("progress_g9_ar_light", Routes.Progress)
    @Test fun profile() = shot("profile_g9_ar_light", Routes.Profile)
}
