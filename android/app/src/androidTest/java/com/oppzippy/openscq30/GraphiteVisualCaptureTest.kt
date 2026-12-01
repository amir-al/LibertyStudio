package com.oppzippy.openscq30

import android.graphics.Color
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.oppzippy.openscq30.lib.wrapper.Equalizer
import com.oppzippy.openscq30.lib.wrapper.Select
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.ui.deviceselection.screens.DeviceListingScreen
import com.oppzippy.openscq30.ui.devicesettings.Screen
import com.oppzippy.openscq30.ui.devicesettings.StudioDestination
import com.oppzippy.openscq30.ui.devicesettings.screens.LibertyDashboard
import com.oppzippy.openscq30.ui.settings.Settings
import com.oppzippy.openscq30.ui.theme.GraphiteStudioTheme
import com.oppzippy.openscq30.ui.theme.ThemeType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GraphiteVisualCaptureTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun captureDarkScreens() = captureScreens(ThemeType.Dark)

    @Test
    fun captureLightScreens() = captureScreens(ThemeType.Light)

    private fun captureScreens(type: ThemeType) {
        val dark = type == ThemeType.Dark
        val theme = if (dark) "dark" else "light"
        val page = mutableStateOf(CapturePage.Settings)
        val settings = demoSettings()
        val screens = listOf("deviceInformation", "equalizerImportExport").map {
            Screen.SettingsCategory(it).screenInfo()
        }
        composeRule.setContent {
            GraphiteStudioTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                ) {
                    when (page.value) {
                        CapturePage.Settings -> {
                            StudioDestination(title = "Settings", onBack = {}) {
                                Settings(
                                    autoConnect = true,
                                    onAutoConnectChange = {},
                                    theme = type,
                                    onThemeChange = {},
                                    dynamicColorEnabled = true,
                                    onDynamicColorChange = {},
                                    onCopyLogs = {},
                                    onCopyLogsUnfiltered = {},
                                )
                            }
                        }

                        CapturePage.Welcome -> DeviceListingScreen(devices = emptyList())

                        CapturePage.Dashboard -> {
                            StudioDestination(title = "Liberty Studio", onBack = {}, demoSession = true) {
                                LibertyDashboard(
                                    screens = screens,
                                    settings = settings,
                                    setSettings = {},
                                    onNavigation = {},
                                    demoSession = true,
                                )
                            }
                        }
                    }
                }
            }
        }
        composeRule.onNodeWithText("Preferences").assertIsDisplayed()
        saveScreenshot(theme, "settings", dark)

        composeRule.runOnIdle { page.value = CapturePage.Welcome }
        composeRule.onNodeWithTag("studioDeviceList").assertIsDisplayed()
        saveScreenshot(theme, "welcome", dark)

        composeRule.runOnIdle { page.value = CapturePage.Dashboard }
        composeRule.onNodeWithText("Noise control").assertIsDisplayed()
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

    private enum class CapturePage { Settings, Welcome, Dashboard }

    private fun demoSettings(): List<Pair<String, Setting>> {
        val equalizer = Equalizer(listOf<UShort>(100u, 200u, 400u, 800u, 1600u, 3200u, 6400u, 12800u), 1, -120, 134)
        val gestures = Select(
            listOf("play", "next", "volume", "noise"),
            listOf("Play / Pause", "Next track", "Volume up", "Noise control"),
        )
        return listOf(
            "batteryLevelLeft" to Setting.InformationSetting("4/5", "4/5"),
            "batteryLevelRight" to Setting.InformationSetting("4/5", "4/5"),
            "caseBatteryLevel" to Setting.InformationSetting("3/5", "3/5"),
            "ambientSoundMode" to Setting.SelectSetting(
                Select(
                    listOf("NoiseCanceling", "Transparency", "Normal"),
                    listOf("Noise Canceling", "Transparency", "Normal"),
                ),
                "NoiseCanceling",
            ),
            "noiseCancelingMode" to Setting.SelectSetting(
                Select(listOf("Manual", "Adaptive", "Transportation"), listOf("Manual", "Adaptive", "Travel")),
                "Adaptive",
            ),
            "adaptiveNoiseCanceling" to Setting.InformationSetting("3/5", "3/5"),
            "environmentDetection" to Setting.ToggleSetting(true),
            "windNoiseSuppression" to Setting.ToggleSetting(false),
            "volumeAdjustments" to Setting.EqualizerSetting(
                equalizer,
                false,
                listOf<Short>(20, 10, 0, -10, 0, 15, 5, 0),
            ),
            "presetEqualizerProfile" to Setting.PresetEqualizerProfileSelect(
                equalizer,
                Select(listOf("signature", "bass"), listOf("Soundcore Signature", "Bass")),
                listOf(List<Short>(8) { 0 }, listOf<Short>(30, 20, 10, 0, 0, 0, 0, 0)),
                "signature",
            ),
            "leftSinglePress" to Setting.OptionalSelectSetting(gestures, "play"),
            "leftDoublePress" to Setting.OptionalSelectSetting(gestures, "next"),
            "leftTriplePress" to Setting.OptionalSelectSetting(gestures, "volume"),
            "leftLongPress" to Setting.OptionalSelectSetting(gestures, "noise"),
            "autoPlayPause" to Setting.ToggleSetting(true),
            "wearingTone" to Setting.ToggleSetting(false),
            "lowBatteryPrompt" to Setting.ToggleSetting(true),
            "limitHighVolume" to Setting.ToggleSetting(false),
            "resetButtonsToDefault" to Setting.Action(),
        )
    }
}
