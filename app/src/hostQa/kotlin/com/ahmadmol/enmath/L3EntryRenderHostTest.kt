package com.ahmadmol.enmath

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.design.ENMathTheme
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.features.auth.LocalIdentityScreen
import com.ahmadmol.enmath.features.auth.LocalOnboarding
import com.ahmadmol.enmath.features.onboarding.SplashScreen
import com.ahmadmol.enmath.features.student.AvatarSelectionScreen
import com.ahmadmol.enmath.features.student.ProfileSuccessScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import java.io.File

/** Level 03 entry flow on the host: splash, onboarding, stage, stage entry, profile picker, character, success. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-w393dp-h852dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class L3EntryRenderHostTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private val out = File("../build/l3-renders/entry").apply { mkdirs() }

    private fun shot(name: String) {
        ui.mainClock.advanceTimeBy(1600); ui.waitForIdle()
        val view = ui.activity.window.decorView.rootView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repo(stage: StudyStage?): LocalDemoRepository {
        val files = mutableMapOf<String, FixturePreferences>()
        val r = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }
        if (stage != null) { r.createLocalProfile("نور", stage, false); StudentCatalog.scope(r.state.value)?.let { r.studentExperience.selectAvatar(it, "lama") } }
        r.setLanguage(Language.Arabic)
        return r
    }

    @Test fun entryFlow() {
        ui.mainClock.autoAdvance = false
        var screen by mutableStateOf("splash")
        var dark by mutableStateOf(false)
        val empty = repo(null)
        val g9 = repo(StudyStage.G9)
        val bac = repo(StudyStage.BAC)
        ui.setContent {
            val mode = if (dark) ThemeMode.Dark else ThemeMode.Light
            when (screen) {
                "splash" -> ENMathTheme(mode, Language.Arabic, student = true) { SplashScreen {} }
                "onboarding" -> ENMathTheme(mode, Language.Arabic, student = true) { LocalOnboarding {} }
                "onboarding3" -> ENMathTheme(mode, Language.Arabic, student = true) { LocalOnboarding(initialPage = 2) {} }
                "identity" -> ENMathTheme(mode, Language.Arabic, student = true) {
                    LocalIdentityScreen(g9.state.value.copy(storageIssue = null), { _, _, _ -> }, {}, { _, _, _ -> })
                }
                "avatar-bac" -> ENMathTheme(mode, Language.Arabic, true, StudyStage.BAC) { AvatarSelectionScreen(bac.state.value, bac.studentExperience) {} }
                "success-g9" -> ENMathTheme(mode, Language.Arabic, true, StudyStage.G9, "lama") { ProfileSuccessScreen(g9.state.value, g9.studentExperience, {}, {}) }
            }
        }
        shot("01-splash")
        screen = "onboarding"; shot("02-onboarding-1")
        screen = "onboarding3"; shot("03-onboarding-3")
        screen = "identity"; shot("04-stage")
        ui.onNodeWithTag("local-stage-BAC").performClick(); shot("05-stage-entry-bac")
        ui.onNodeWithTag("local-select-profile").performClick(); shot("06-profiles")
        screen = "avatar-bac"; shot("07-avatar-bac")
        screen = "success-g9"; shot("08-success-g9")
        dark = true; screen = "identity"; shot("09-stage-dark")
        screen = "splash"; shot("10-splash-dark")
        if (empty.state.value.localProfiles.isNotEmpty()) error("fixture")
    }
}
