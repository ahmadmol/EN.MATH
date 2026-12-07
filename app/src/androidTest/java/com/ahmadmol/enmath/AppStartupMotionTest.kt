package com.ahmadmol.enmath

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AppStartupMotionTest {
    @get:Rule val ui = createEmptyComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val preferences get() = context.getSharedPreferences("enmath_demo", Context.MODE_PRIVATE)

    @Before
    fun resetBenchmarkStartup() {
        check(context.packageName == "com.ahmadmol.enmath.benchmark")
        check(preferences.edit().clear().commit())
    }

    @After
    fun cleanBenchmarkStartup() {
        check(context.packageName == "com.ahmadmol.enmath.benchmark")
        check(preferences.edit().clear().commit())
    }

    @Test
    fun startupHandsOffToOnboardingAndRestoresTheCompletedStep() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            await("onboarding-skip").performClick()
            await("local-stage-G9").assertIsDisplayed()

            scenario.recreate()
            await("local-stage-G9").assertIsDisplayed()
            ui.onNodeWithTag("screen-splash").assertDoesNotExist()
        }
    }

    @Test
    fun startupShowsRecoveryAndPreservesMalformedLocalPreferences() {
        check(preferences.edit().putInt("w1_guest_uuid", 42).commit())
        ActivityScenario.launch(MainActivity::class.java).use {
            await("startup-storage-recovery").assertIsDisplayed()
            assertEquals(42, preferences.getInt("w1_guest_uuid", 0))
        }
    }

    private fun await(tag: String) = ui.onNodeWithTag(tag).also {
        ui.waitUntil(10_000) { ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }
}
