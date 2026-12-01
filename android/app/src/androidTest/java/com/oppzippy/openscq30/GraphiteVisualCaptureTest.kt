package com.oppzippy.openscq30

import android.graphics.Color
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.oppzippy.openscq30.actions.addAndConnectToDemoDevice
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Test

@HiltAndroidTest
class GraphiteVisualCaptureTest : OpenSCQ30RootTestBase() {
    @Test
    fun captureDarkJourney() = captureJourney("dark", R.string.dark, dark = true)

    @Test
    fun captureLightJourney() = captureJourney("light", R.string.light, dark = false)

    private fun captureJourney(theme: String, themeLabel: Int, dark: Boolean) {
        composeRule.onNodeWithContentDescription(getString(R.string.settings)).performClick()
        composeRule.onNodeWithTag("${getString(R.string.theme)} select").performClick()
        composeRule.onNode(hasTextExactly(getString(themeLabel)) and hasAnyAncestor(isDialog())).performClick()
        saveScreenshot(theme, "settings", dark)

        composeRule.onNodeWithContentDescription(getString(R.string.back)).performClick()
        composeRule.onNodeWithTag("studioDeviceList").assertIsDisplayed()
        saveScreenshot(theme, "welcome", dark)

        addAndConnectToDemoDevice(composeRule, translateDeviceModel("SoundcoreA3947"))
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Noise control").fetchSemanticsNodes().isNotEmpty()
        }
        captureTab("Home", theme, "home", dark)
        captureTab("Sound", theme, "sound", dark)
        captureTab("Controls", theme, "controls", dark)
        captureTab("Device", theme, "device", dark)
    }

    private fun captureTab(tab: String, theme: String, screen: String, dark: Boolean) {
        val node = composeRule.onNodeWithTag("studioTab:$tab")
        node.performClick().assertIsSelected()
        saveScreenshot(theme, screen, dark)
    }

    private fun saveScreenshot(theme: String, screen: String, dark: Boolean) {
        composeRule.waitForIdle()
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val bitmap = checkNotNull(automation.takeScreenshot())
        try {
            val background = bitmap.getPixel(8, bitmap.height / 2)
            assertEquals("$screen theme", dark, Color.luminance(background) < 0.5f)
        } finally {
            bitmap.recycle()
        }

        // The connected test task uninstalls the app before the workflow collects artifacts.
        val directory = "/data/local/tmp/graphite-screenshots"
        val destination = "$directory/graphite-$theme-$screen.png"
        val command = "mkdir -p $directory && screencap -p $destination && test -s $destination && echo captured"
        val result = ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command))
            .bufferedReader().use { it.readText().trim() }
        assertEquals("$theme $screen screenshot", "captured", result)
    }
}
