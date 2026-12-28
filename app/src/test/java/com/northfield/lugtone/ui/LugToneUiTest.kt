package com.northfield.lugtone.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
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
        composeRule.onNodeWithTag("workbench_list").performScrollToNode(hasTestTag("btn_strike_sample"))
        composeRule.onNodeWithTag("btn_strike_sample").performClick()
        composeRule.onNodeWithTag("workbench_list").performScrollToNode(hasTestTag("btn_advance_star"))
        composeRule.onNodeWithTag("btn_advance_star").performClick()

        // Navigate to Kit Matrix
        composeRule.onNodeWithTag("nav_kit_matrix").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("kit_matrix_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("kit_matrix_list").performScrollToNode(hasTestTag("btn_share_csv"))
        composeRule.onNodeWithTag("btn_share_csv").assertIsDisplayed()

        // Enable Pro Preview in Settings
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("settings_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("switch_pro_preview"))
        composeRule.onNodeWithTag("switch_pro_preview").performClick()

        // Run AI Advisor with offline deterministic fallback
        composeRule.onNodeWithTag("nav_ai_advisor").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("ai_advisor_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_advisor_list").performScrollToNode(hasTestTag("btn_run_ai_advisor"))
        composeRule.onNodeWithTag("btn_run_ai_advisor").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_ai_result").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_advisor_list").performScrollToNode(hasTestTag("card_ai_result"))
        composeRule.onNodeWithTag("card_ai_result").assertIsDisplayed()
    }
}
