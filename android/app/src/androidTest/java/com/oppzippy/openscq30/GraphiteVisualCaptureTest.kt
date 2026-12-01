package com.oppzippy.openscq30

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.oppzippy.openscq30.actions.addAndConnectToDemoDevice
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import dagger.hilt.android.testing.HiltAndroidTest
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        composeRule.onNodeWithText(getString(themeLabel)).performClick()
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
        val bitmap = checkNotNull(InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot())
        val destination = File(composeRule.activity.filesDir, "graphite-$theme-$screen.png")
        try {
            val background = bitmap.getPixel(8, bitmap.height / 2)
            assertEquals("$screen theme", dark, Color.luminance(background) < 0.5f)
            destination.outputStream().use { output ->
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
            }
        } finally {
            bitmap.recycle()
        }
        assertTrue(destination.isFile && destination.length() > 0)
    }
}
