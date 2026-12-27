package com.northfield.cineslate.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.northfield.cineslate.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CineSlateRobolectricUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_showsSeededShotsAndFreeTierWithoutLoginWall() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Wet Pier Establishing").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tier_badge").assertTextContains("FREE")
        composeRule.onNodeWithText("Wet Pier Establishing").assertIsDisplayed()
        composeRule.onNodeWithTag("add_shot_button").assertIsDisplayed()
    }

    @Test
    fun addShotDialog_insertsNewShotIntoClipboard() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Wet Pier Establishing").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("add_shot_button").performClick()
        composeRule.onNodeWithTag("dialog_shot_title").performTextInput("Lighthouse Crane Push")
        composeRule.onNodeWithTag("dialog_shot_save").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Lighthouse Crane Push").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Lighthouse Crane Push").assertIsDisplayed()
    }

    @Test
    fun navigateSlateAndOpticsAndProPreviewToggle_allWorkOffline() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Wet Pier Establishing").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Slate tab and increment take
        composeRule.onNodeWithTag("nav_slate").performClick()
        composeRule.onNodeWithTag("clapperboard_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("slate_take_inc").performClick()
        composeRule.onNodeWithTag("slate_take_value").assertTextContains("02")

        // Navigate to Optics tab and switch lens chip to 50mm
        composeRule.onNodeWithTag("nav_optics").performClick()
        composeRule.onNodeWithTag("optics_fov_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("lens_chip_50").performClick()
        composeRule.onNodeWithTag("optics_hfov_value").assertIsDisplayed()

        // Navigate to Prompter tab
        composeRule.onNodeWithTag("nav_prompter").performClick()
        composeRule.onNodeWithTag("prompter_play_button").assertIsDisplayed()

        // Open Studio sheet & enable Test Pro Preview
        composeRule.onNodeWithTag("studio_button").performClick()
        composeRule.onNodeWithTag("pro_preview_toggle").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("PRO ACTIVE").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("PRO ACTIVE").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h640dp-notnight-fontScale1.5")
    fun fontScale150_rendersCompactToolbarWithoutCrash() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Wet Pier Establishing").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("add_shot_button").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_button").assertIsDisplayed()
    }
}
