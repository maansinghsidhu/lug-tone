package com.northfield.lugtone.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LugToneUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun coldStartWorkbench_strikeSample_andProAiAdvisorFlow() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = LugToneViewModel(app)

        composeRule.setContent {
            LugToneApp(viewModel = viewModel)
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("radial_drumhead_canvas").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("radial_drumhead_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_strike_sample").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_advance_star").performScrollTo().performClick()

        // Navigate to Kit Matrix
        composeRule.onNodeWithTag("nav_kit_matrix").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("kit_matrix_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_share_csv").assertIsDisplayed()

        // Enable Pro Preview in Settings
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()

        // Run AI Advisor with offline deterministic fallback
        composeRule.onNodeWithTag("nav_ai_advisor").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_run_ai_advisor").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_run_ai_advisor").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_ai_result").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_ai_result").assertIsDisplayed()
    }
}
