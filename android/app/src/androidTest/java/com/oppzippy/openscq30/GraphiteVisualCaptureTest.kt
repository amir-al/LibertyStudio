package com.oppzippy.openscq30

import android.graphics.Bitmap
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.oppzippy.openscq30.actions.addAndConnectToDemoDevice
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import dagger.hilt.android.testing.HiltAndroidTest
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertTrue
import org.junit.Test

@HiltAndroidTest
class GraphiteVisualCaptureTest : OpenSCQ30RootTestBase() {
    @Test
    fun captureGraphiteJourney() {
        composeRule.onNodeWithTag("studioDeviceList").assertExists()
        composeRule.waitForIdle()
        saveScreenshot("graphite-welcome.png")

        addAndConnectToDemoDevice(composeRule, translateDeviceModel("SoundcoreA3947"))
        captureTab("Home", "graphite-home.png")
        captureTab("Sound", "graphite-sound.png")
        captureTab("Controls", "graphite-controls.png")
        captureTab("Device", "graphite-device.png")
    }

    private fun captureTab(tab: String, name: String) {
        val node = composeRule.onNodeWithTag("studioTab:$tab")
        if (tab == "Home") {
            node.assertIsSelected()
        } else {
            node.performClick().assertIsSelected()
        }
        composeRule.waitForIdle()
        saveScreenshot(name)
    }

    private fun saveScreenshot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        val destination = File(composeRule.activity.filesDir, name)
        FileOutputStream(destination).use { output ->
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
        assertTrue(destination.isFile && destination.length() > 0)
    }
}
