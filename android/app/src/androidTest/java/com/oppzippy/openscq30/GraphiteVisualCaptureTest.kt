package com.oppzippy.openscq30

import android.graphics.Bitmap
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
    fun captureGraphiteHomeAndSound() {
        addAndConnectToDemoDevice(composeRule, translateDeviceModel("SoundcoreA3947"))
        composeRule.onNodeWithTag("studioTab:Home").assertIsSelected()
        composeRule.waitForIdle()
        saveScreenshot("graphite-home.png")

        composeRule.onNodeWithTag("studioTab:Sound").performClick().assertIsSelected()
        composeRule.waitForIdle()
        saveScreenshot("graphite-sound.png")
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
