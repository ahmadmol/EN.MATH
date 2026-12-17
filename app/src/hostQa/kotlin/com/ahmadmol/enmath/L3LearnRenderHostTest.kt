package com.ahmadmol.enmath

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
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
 * Level 03 visual QA on the host (no device, no APK): mounts the real student graph with
 * local fixtures and saves what each screen draws. Output: build/l3-renders/<stage>-<theme>-<lang>-<route>.png
 * Run: gradlew :app:testDebugUnitTest -PnatureHostQa=true --tests "*Level3RenderHostTest*"
 * Optional filter: -Dl3.routes=home,profile
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-w393dp-h852dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class L3LearnRenderHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private val out = File(System.getProperty("l3.out") ?: "../build/l3-renders/learn").apply { mkdirs() }

    private fun render(stage: StudyStage, theme: ThemeMode, language: Language, routes: List<String>) {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        context.applicationInfo.flags = context.applicationInfo.flags or android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE
        ui.activity.applicationInfo.flags = ui.activity.applicationInfo.flags or android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE
        val files = mutableMapOf<String, FixturePreferences>()
        val repo = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }
        repo.createLocalProfile("نور", stage, false)
        StudentCatalog.scope(repo.state.value)?.let { repo.studentExperience.selectAvatar(it, "lama") }
        repo.setLanguage(language)
        val app = AppViewModel(repo)
        val solver = SolverViewModel(SavedStateHandle())
        var route by mutableStateOf(routes.first())
        lateinit var nav: NavHostController
        ui.setContent {
            ENMathTheme(theme, language, true, stage, "lama") {
                nav = rememberNavController()
                val current by nav.currentBackStackEntryAsState()
                val selected = Routes.selectedTab(current?.destination?.route)
                Scaffold(bottomBar = { if (selected in Routes.modernStudentTabs) ModernStudentNavigation(selected) {} }) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        NavHost(nav, startDestination = route) {
                            studentGraph(nav, app, solver, { nav.navigate(it) }, {}, { it() }, null)
                        }
                    }
                }
            }
        }
        ui.waitForIdle()
        routes.forEachIndexed { i, r ->
            if (i > 0) { ui.runOnUiThread { nav.navigate(r) }; ui.waitForIdle() }
            ui.mainClock.advanceTimeBy(1600)
            ui.waitForIdle()
            val view = ui.activity.window.decorView.rootView
            val bmp = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            ui.runOnUiThread { view.draw(android.graphics.Canvas(bmp)) }
            val name = "${stage.name.lowercase()}-${theme.name.lowercase()}-${if (language == Language.Arabic) "ar" else "en"}-${r.replace('/', '_').replace("{", "").replace("}", "")}.png"
            File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private val wanted: List<String>? = System.getProperty("l3.routes")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }
    private fun pick(all: List<String>) = wanted?.let { w -> all.filter { r -> w.any { r.contains(it) } } }?.ifEmpty { null } ?: all

    private val g9 = listOf("g9/player/${Grade9NatureLesson.LESSON_ID}", "lesson/${Grade9NatureLesson.LESSON_ID}",
        NaturePracticeGrader.ROUTE, "g9/player/${Grade9Pilot.lessonId}", "lesson/${Grade9Pilot.lessonId}",
        "g9/practice", Routes.AlgebraRace, Routes.FractionShip)
    private val bac = listOf("lesson/${com.ahmadmol.enmath.features.courses.interactive.LimitsLessonSequence.lessonId}",
        "practice/${com.ahmadmol.enmath.features.courses.interactive.LimitsLessonSequence.practiceId}")

    @Test fun g9Light() = render(StudyStage.G9, ThemeMode.Light, Language.Arabic, pick(g9))
    @Test fun bacDark() = render(StudyStage.BAC, ThemeMode.Dark, Language.Arabic, pick(bac))
}
