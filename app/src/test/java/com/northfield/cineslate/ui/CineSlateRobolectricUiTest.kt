package com.northfield.cineslate.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.northfield.cineslate.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-notnight")
class CineSlateRobolectricUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_showsSeededShotsAndFreeTierWithoutLoginWall() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Neon Harbor — Reel 01").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tier_badge").assertTextContains("FREE")
        composeRule.onNodeWithTag("add_shot_button").assertIsDisplayed()
        composeRule.onNodeWithTag("shots_list")
            .performScrollToNode(hasText("Wet Pier Establishing"))
        composeRule.onNodeWithText("Wet Pier Establishing").assertIsDisplayed()
    }

    @Test
    fun addShotDialog_insertsNewShotIntoClipboard() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Neon Harbor — Reel 01").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("add_shot_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag("dialog_shot_title").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dialog_shot_title").performTextReplacement("Lighthouse Crane Push")
        composeRule.onNodeWithTag("dialog_shot_save").performSemanticsAction(SemanticsActions.OnClick)

        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("5 SHOTS", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("shots_list")
            .performScrollToNode(hasText("Lighthouse Crane Push"))
        composeRule.onNodeWithText("Lighthouse Crane Push").assertIsDisplayed()
    }

    @Test
    fun navigateSlateAndOpticsAndProPreviewToggle_allWorkOffline() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Neon Harbor — Reel 01").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Slate tab and increment take
        composeRule.onNodeWithTag("nav_slate").performClick()
        composeRule.onNodeWithTag("clapperboard_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("slate_list").performScrollToNode(hasTestTag("slate_take_inc"))
        composeRule.onNodeWithTag("slate_take_inc").performClick()
        composeRule.onNodeWithTag("slate_list").performScrollToIndex(0)
        composeRule.onNodeWithTag("slate_take_value", useUnmergedTree = true).assertTextContains("02")

        // Navigate to Optics tab and switch lens chip to 50mm
        composeRule.onNodeWithTag("nav_optics").performClick()
        composeRule.onNodeWithTag("optics_fov_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("optics_list").performScrollToNode(hasTestTag("lens_chip_50"))
        composeRule.onNodeWithTag("lens_chip_50").performClick()
        composeRule.onNodeWithTag("optics_list").performScrollToNode(hasTestTag("optics_hfov_value"))
        composeRule.onNodeWithTag("optics_hfov_value").assertIsDisplayed()

        // Navigate to Prompter tab
        composeRule.onNodeWithTag("nav_prompter").performClick()
        composeRule.onNodeWithTag("prompter_play_button").assertIsDisplayed()

        // Open Studio sheet & enable Test Pro Preview
        composeRule.onNodeWithTag("studio_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("CineSlate Studio & Pro").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("pro_preview_toggle").performScrollTo()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pro_preview_toggle").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PRO ACTIVE").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("pro_preview_toggle").assertIsDisplayed()
        composeRule.onNodeWithText("PRO ACTIVE").assertExists()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w412dp-h915dp-notnight")
    fun fontScale150_rendersCompactToolbarWithoutCrash() {
        RuntimeEnvironment.setFontScale(1.5f)
        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Neon Harbor — Reel 01").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("add_shot_button").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_button").assertIsDisplayed()
    }
}
