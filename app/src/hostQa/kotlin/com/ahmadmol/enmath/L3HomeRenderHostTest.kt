package com.ahmadmol.enmath

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.core.navigation.*
import com.ahmadmol.enmath.features.solver.SolverViewModel
import com.ahmadmol.enmath.features.student.ModernStudentNavigation
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import java.io.File

/**
 * Level 03 visual QA of Home on the host (no device, no APK): the real student graph with local fixtures,
 * captured at the top and inside the path. Output: build/l3-renders/home/<stage>-<theme>-<lang>-<shot>.png
 * Run: gradlew :app:testDebugUnitTest -PnatureHostQa=true --tests "*L3HomeRenderHostTest*"
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-w393dp-h852dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class L3HomeRenderHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private val out = File(System.getProperty("l3.out") ?: "../build/l3-renders/home").apply { mkdirs() }

    private fun shoot(name: String) {
        ui.mainClock.advanceTimeBy(1600)
        ui.waitForIdle()
        val view = ui.activity.window.decorView.rootView
        val bmp = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        ui.runOnUiThread { view.draw(android.graphics.Canvas(bmp)) }
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun render(stage: StudyStage, theme: ThemeMode, language: Language, scrolls: List<Pair<String, Int>>) {
        val files = mutableMapOf<String, FixturePreferences>()
        val repo = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }
        repo.createLocalProfile("نور", stage, false)
        StudentCatalog.scope(repo.state.value)?.let { repo.studentExperience.selectAvatar(it, "lama") }
        repo.setLanguage(language)
        val app = AppViewModel(repo)
        val solver = SolverViewModel(SavedStateHandle())
        lateinit var nav: NavHostController
        ui.setContent {
            ENMathTheme(theme, language, true, stage, "lama") {
                nav = rememberNavController()
                val current by nav.currentBackStackEntryAsState()
                val selected = Routes.selectedTab(current?.destination?.route)
                Scaffold(bottomBar = { if (selected in Routes.modernStudentTabs) ModernStudentNavigation(selected) {} }) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        NavHost(nav, startDestination = Routes.Home) {
                            studentGraph(nav, app, solver, { nav.navigate(it) }, {}, { it() }, null)
                        }
                    }
                }
            }
        }
        ui.waitForIdle()
        val prefix = "${stage.name.lowercase()}-${theme.name.lowercase()}-${if (language == Language.Arabic) "ar" else "en"}"
        shoot("$prefix-top")
        scrolls.forEach { (shot, index) ->
            ui.onNodeWithTag("screen-home").performScrollToIndex(index)
            ui.waitForIdle()
            shoot("$prefix-$shot")
        }
    }

    // Lazy indices: G9 has 3 header rows, BAC 4; then each unit is its header row followed by its stations.
    @Test fun g9Light() = render(StudyStage.G9, ThemeMode.Light, Language.Arabic, listOf("path" to 3, "unit2" to 8))
    @Test fun bacDark() = render(StudyStage.BAC, ThemeMode.Dark, Language.Arabic, listOf("path" to 4))
    @Test @Config(qualifiers = "en-w393dp-h852dp-xhdpi")
    fun g9DarkEnglish() = render(StudyStage.G9, ThemeMode.Dark, Language.English, listOf("path" to 3))
}
