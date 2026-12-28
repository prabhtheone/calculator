package com.prabhjot.smartcalculator

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * UI tests on Robolectric (native graphics): real key presses through the
 * actual Compose UI. Covers spec TEST 15 (calculator <-> history switching)
 * and produces actual app screenshots for the deliverable.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComposeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun screenshot(name: String) {
        composeRule.waitForIdle()
        val view = composeRule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888
        )
        view.draw(android.graphics.Canvas(bitmap))
        val dir = File("build/screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, name)).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun press(label: String) {
        composeRule.onNodeWithContentDescription(label).performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun calculatorFlowHistoryAndScreenshots() {
        // Start clean (also exercises AC + confirm)
        composeRule.onNodeWithContentDescription("AC, clear all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Clear All").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(6000)

        // No heading on main screen
        composeRule.onNodeWithText("Smart Calculator").assertDoesNotExist()

        // Mandatory 1: 75 + 25 = 100, step stays visible
        press("7"); press("5"); press("+"); press("2"); press("5"); press("=")
        composeRule.onNodeWithText("75 + 25 = ").assertExists()
        composeRule.onNodeWithContentDescription("Result 100, tap to reuse").assertExists()

        // Mandatory 2: continue WITHOUT tapping: + 25 = -> 100 + 25 = 125
        press("+"); press("2"); press("5"); press("=")
        composeRule.onNodeWithText("75 + 25 = ").assertExists()
        composeRule.onNodeWithText("100 + 25 = ").assertExists()
        composeRule.onNodeWithContentDescription("Result 125, tap to reuse").assertExists()
        screenshot("01-calculator.png")

        // Mandatory 3+6: tap OLDER result 100, then x 25 = 2500
        composeRule.onNodeWithContentDescription("Result 100, tap to reuse").performClick()
        composeRule.waitForIdle()
        press("×"); press("2"); press("5"); press("=")
        composeRule.onNodeWithText("100 × 25 = ").assertExists()
        composeRule.onNodeWithContentDescription("Result 2500, tap to reuse").assertExists()
        // All previous steps still visible (mandatory 7)
        composeRule.onNodeWithText("75 + 25 = ").assertExists()
        composeRule.onNodeWithText("100 + 25 = ").assertExists()

        // Mandatory 8+10: History has every step independently; keypad works
        press("History")
        composeRule.onNodeWithText("Calculation History").assertExists()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("100 × 25").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("100 × 25").assertExists()
        composeRule.onNodeWithText("100 + 25").assertExists()
        composeRule.onNodeWithText("75 + 25").assertExists()
        screenshot("02-history.png")

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("History").assertExists()
        composeRule.onNodeWithContentDescription("DEL").assertExists()

        // Settings screen
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Settings").assertExists()
        composeRule.onNodeWithText("Theme").assertExists()
        composeRule.onNodeWithText("Decimal Places").assertExists()
        screenshot("03-settings.png")
    }

    // Spec TEST 17: light and dark themes both render and switch back
    // Pixel 8 dimensions (real-device regression, light theme)
    @Test
    @Config(sdk = [34], qualifiers = "w412dp-h915dp")
    fun lightThemeSwitchesAndBack() {
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Theme").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Light").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Light").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Light").assertExists()
        screenshot("04-settings-light.png")
        // Light-theme calculator (real-device regression check)
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("History").assertExists()
        screenshot("06-calculator-light.png")
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
        // Switch back to Dark so other tests/screenshots stay dark
        composeRule.onNodeWithText("Theme").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Dark").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Dark").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Dark").assertExists()
    }

    // Tall-phone regression: keypad buttons must stay large (real-device bug)
    @Test
    @Config(sdk = [34], qualifiers = "w412dp-h915dp")
    fun smallScreenShowsKeypad() {
        composeRule.onNodeWithText("Smart Calculator").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("AC, clear all").assertExists()
        composeRule.onNodeWithContentDescription("History").assertExists()
        composeRule.onNodeWithContentDescription("=").assertExists()
        // Buttons must fill space with minimal gaps and ZERO overlap
        val b7 = composeRule.onNodeWithContentDescription("7")
            .fetchSemanticsNode().boundsInRoot
        val b8 = composeRule.onNodeWithContentDescription("8")
            .fetchSemanticsNode().boundsInRoot
        val b4 = composeRule.onNodeWithContentDescription("4")
            .fetchSemanticsNode().boundsInRoot
        assert(b7.right <= b8.left) { "7 overlaps 8: $b7 $b8" }
        assert(b7.bottom <= b4.top) { "7 overlaps 4: $b7 $b4" }
        assert(b8.left - b7.right < 40f) { "gap too large: ${b8.left - b7.right}" }
        screenshot("05-calculator-pixel8-dark.png")
    }

    @Test
    fun acCancelKeepsHistory() {
        press("9"); press("×"); press("9"); press("=")
        composeRule.onNodeWithContentDescription("Result 81, tap to reuse").assertExists()

        // AC -> confirmation -> Cancel: nothing cleared (spec TEST 12)
        composeRule.onNodeWithContentDescription("AC, clear all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Clear everything?").assertExists()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitForIdle()

        press("History")
        composeRule.onNodeWithText("9 × 9").assertExists()
        composeRule.onNodeWithText("= 81").assertExists()
    }
}
