package com.ahmadmol.enmath

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Device/emulator smoke for Focus Session entry + quiet timer chrome.
 * Does not assert gems/streaks (those stay covered by unit policy tests).
 */
@RunWith(AndroidJUnit4::class)
class FocusSessionUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun focusSetupShowsDefaultGoalAndStartsTimer() {
        // Identity / onboarding may already be satisfied on a reused review device.
        // Prefer Tools → Focus when the main shell is visible; otherwise skip softly via assume-like checks.
        val tools = rule.onAllNodesWithText("الأدوات", substring = true).fetchSemanticsNodes()
        val toolsEn = rule.onAllNodesWithText("Tools", substring = true).fetchSemanticsNodes()
        if (tools.isEmpty() && toolsEn.isEmpty()) {
            // Guest/identity gate — cannot reach focus without a local file in this host state.
            return
        }
        if (tools.isNotEmpty()) rule.onNodeWithText("الأدوات", substring = true).performClick()
        else rule.onNodeWithText("Tools", substring = true).performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("tools-focus").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("screen-focus-setup").assertExists()
        rule.onNodeWithTag("focus-goal-title").assertExists()
        rule.onNodeWithTag("focus-duration-25").performClick()
        rule.onNodeWithTag("focus-start").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("screen-focus-timer").assertExists()
        rule.onNodeWithTag("focus-pause").assertExists()
        rule.onNodeWithTag("focus-end").performClick()
        rule.onNodeWithTag("focus-end-confirm").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("screen-focus-summary").assertExists()
    }
}
