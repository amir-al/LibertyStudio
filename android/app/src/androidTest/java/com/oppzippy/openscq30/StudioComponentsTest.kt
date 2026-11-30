package com.oppzippy.openscq30

import android.os.ParcelFileDescriptor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.Equalizer
import com.oppzippy.openscq30.lib.wrapper.Select
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.deviceselection.screens.DeviceListingScreen
import com.oppzippy.openscq30.ui.deviceselection.screens.SelectDeviceForPairingScreen
import com.oppzippy.openscq30.ui.devicesettings.Screen
import com.oppzippy.openscq30.ui.devicesettings.StudioDestination
import com.oppzippy.openscq30.ui.devicesettings.screens.LibertyDashboard
import com.oppzippy.openscq30.ui.devicesettings.screens.MigrateLegacyEqualizerProfilesScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.PresetPicker
import com.oppzippy.openscq30.ui.devicesettings.screens.QuickPresetsScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.SettingCategoryScreen
import com.oppzippy.openscq30.ui.theme.PrecisionStudioTheme
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioSlider
import com.oppzippy.openscq30.ui.theme.StudioTabBar
import com.oppzippy.openscq30.ui.theme.graphiteDark
import com.oppzippy.openscq30.ui.theme.graphiteLight
import com.oppzippy.openscq30.ui.theme.studioPrimaryInk
import com.oppzippy.openscq30.ui.utils.LabeledSwitch
import com.oppzippy.openscq30.ui.utils.ModifiableSelect
import com.oppzippy.openscq30.ui.utils.Select
import com.oppzippy.openscq30.ui.utils.StudioPermissionPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StudioComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectedSegmentDoesNotRepeatHardwareWrite() {
        val selected = mutableIntStateOf(1)
        var writes = 0
        composeRule.setContent {
            MaterialTheme {
                StudioSegmented(listOf(1, 2, 3), selected.intValue, { it.toString() }, {
                    writes++
                    selected.intValue = it
                })
            }
        }
        composeRule.onNodeWithText("1").assertIsSelected().performClick()
        composeRule.runOnIdle { assertEquals(0, writes) }
        composeRule.onNodeWithText("2").performClick().assertIsSelected()
        composeRule.runOnIdle { assertEquals(1, writes) }
    }

    @Test
    fun tabSelectionReflectsState() {
        val selected = mutableIntStateOf(0)
        composeRule.setContent {
            MaterialTheme {
                StudioTabBar(listOf(0, 1), selected.intValue, { if (it == 0) "Home" else "Sound" }) {
                    selected.intValue = it
                }
            }
        }
        composeRule.onNodeWithTag("studioTab:Sound").performClick().assertIsSelected()
        composeRule.runOnIdle { assertEquals(1, selected.intValue) }
    }

    @Test
    fun narrowLayoutKeepsEveryNoiseModeReachable() {
        val selected = mutableIntStateOf(0)
        composeRule.setContent {
            MaterialTheme {
                Box(Modifier.width(280.dp)) {
                    StudioSegmented(
                        listOf("Normal", "ANC", "Transparency"),
                        listOf("Normal", "ANC", "Transparency")[selected.intValue],
                        { it },
                        { selected.intValue = listOf("Normal", "ANC", "Transparency").indexOf(it) },
                    )
                }
            }
        }
        composeRule.onNodeWithText("Transparency").assertIsDisplayed().performClick().assertIsSelected()
        composeRule.runOnIdle { assertEquals(2, selected.intValue) }
    }

    @Test
    fun welcomeScreenCanAddLibertyWithoutHardware() {
        var requests = 0
        composeRule.setContent {
            MaterialTheme {
                DeviceListingScreen(devices = emptyList(), onAddDeviceClick = { requests++ })
            }
        }
        composeRule.onNodeWithText("Add Liberty 4 NC").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, requests) }
    }

    @Test
    fun detailSelectorDispatchesOriginalIndex() {
        val selected = mutableIntStateOf(0)
        composeRule.setContent {
            MaterialTheme {
                Select(
                    name = "Sound mode",
                    options = listOf("Normal", "Transparency", "ANC"),
                    selectedIndex = selected.intValue,
                    onSelect = { selected.intValue = it },
                )
            }
        }
        composeRule.onNodeWithTag("Sound mode select").performClick()
        composeRule.onNodeWithText("Transparency").performClick()
        composeRule.runOnIdle { assertEquals(1, selected.intValue) }
    }

    @Test
    fun detailSwitchRetainsToggleSemantics() {
        val value = mutableStateOf(false)
        composeRule.setContent {
            MaterialTheme {
                LabeledSwitch("Wind suppression", value.value, { value.value = it })
            }
        }
        composeRule.onNodeWithText("Wind suppression").assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun nativeSliderRetainsAccessibleRange() {
        val value = mutableFloatStateOf(80f)
        composeRule.setContent {
            MaterialTheme {
                StudioSlider(
                    value = value.floatValue,
                    onValueChange = { value.floatValue = it },
                    modifier = Modifier.testTag("limitSlider"),
                    valueRange = 75f..100f,
                    steps = 4,
                )
            }
        }
        composeRule.onNodeWithTag("limitSlider").performSemanticsAction(SemanticsActions.SetProgress) { it(90f) }
        composeRule.runOnIdle { assertEquals(90f, value.floatValue, 0.001f) }
    }

    @Test
    fun detailCategoryKeepsInformationAndOriginalSettingCallback() {
        var writes = emptyList<Pair<String, Value>>()
        val serial = "ABCDEFGHIJKLMNOP"
        composeRule.setContent {
            MaterialTheme {
                SettingCategoryScreen(
                    deviceModel = "SoundcoreA3947",
                    categoryId = "deviceInformation",
                    settings = listOf(
                        "serialNumber" to Setting.InformationSetting(serial, serial),
                        "windNoiseSuppression" to Setting.ToggleSetting(false),
                    ),
                    setSettings = { writes = it },
                )
            }
        }
        composeRule.onNodeWithText(serial).assertExists()
        composeRule.onNodeWithText(translateSettingId("windNoiseSuppression")).performClick()
        composeRule.runOnIdle {
            assertEquals(listOf("windNoiseSuppression" to true.toValue()), writes)
        }
    }

    @Test
    fun permissionPromptKeepsRequestCallback() {
        var requests = 0
        composeRule.setContent {
            MaterialTheme {
                StudioPermissionPrompt("Bluetooth permission is required", onRequest = { requests++ })
            }
        }
        composeRule.onNodeWithText("Bluetooth permission is required").assertIsDisplayed()
        composeRule.onNodeWithTag("studioPermissionRequest").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, requests) }
    }

    @Test
    fun demoPairingExplainsSimulation() {
        composeRule.setContent {
            MaterialTheme {
                SelectDeviceForPairingScreen(
                    model = "SoundcoreA3947",
                    isDemoMode = true,
                    devices = emptyList(),
                    onDemoModeChange = {},
                    onDescriptorSelected = {},
                    onBackClick = {},
                )
            }
        }
        composeRule.onNodeWithText("Simulated earbuds. No physical Bluetooth connection.").assertIsDisplayed()
    }

    @Test
    fun largeTextSegmentsRemainReachable() {
        val selected = mutableIntStateOf(0)
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        StudioSegmented(
                            options = listOf(0, 1, 2),
                            selected = selected.intValue,
                            label = { listOf("Normal", "ANC", "Transparency")[it] },
                            onSelect = { selected.intValue = it },
                        )
                    }
                }
            }
        }
        val transparency = composeRule.onNodeWithText("Transparency")
        val initialHeight = transparency.fetchSemanticsNode().boundsInRoot.height
        transparency.assertIsDisplayed().performClick().assertIsSelected()
        assertEquals(initialHeight, transparency.fetchSemanticsNode().boundsInRoot.height, 0.1f)
    }

    @Test
    fun consolidatedControlsKeepHardwareSettingIds() {
        var writes = emptyList<Pair<String, Value>>()
        composeRule.setContent {
            MaterialTheme {
                LibertyDashboard(
                    screens = listOf(Screen.SettingsCategory("buttonConfiguration").screenInfo()),
                    settings = listOf(
                        "normalModeInCycle" to Setting.ToggleSetting(false),
                        "resetButtonsToDefault" to Setting.Action(),
                    ),
                    setSettings = { writes = it },
                    onNavigation = {},
                )
            }
        }
        composeRule.onNodeWithTag("studioTab:Controls").performClick()
        val page = composeRule.onNodeWithTag("studioPage")
        val cycle = translateSettingId("normalModeInCycle")
        page.performScrollToNode(hasText(cycle))
        composeRule.onNodeWithText(cycle).performClick()
        composeRule.runOnIdle { assertEquals(listOf("normalModeInCycle" to true.toValue()), writes) }
        page.performScrollToNode(hasText("Reset gestures"))
        composeRule.onNodeWithText("Reset gestures").performClick()
        composeRule.onNodeWithText("Reset").performClick()
        composeRule.runOnIdle { assertEquals(listOf("resetButtonsToDefault" to true.toValue()), writes) }
    }

    @Test
    fun equalizerDraftSurvivesTabSwitchWithoutHardwareWrite() {
        var writes = emptyList<Pair<String, Value>>()
        val values = List<Short>(8) { 0 }
        val metadata = Equalizer(
            bandHz = listOf(100u, 200u, 400u, 800u, 1600u, 3200u, 6400u, 12800u),
            fractionDigits = 1,
            min = -60,
            max = 60,
        )
        composeRule.setContent {
            MaterialTheme {
                LibertyDashboard(
                    screens = emptyList(),
                    settings = listOf("volumeAdjustments" to Setting.EqualizerSetting(metadata, false, values)),
                    setSettings = { writes = it },
                    onNavigation = {},
                )
            }
        }
        composeRule.onNodeWithTag("studioTab:Sound").performClick()
        composeRule.onNodeWithTag("studioPage").performScrollToNode(hasTestTag("studioEqGain"))
        composeRule.onNodeWithTag("studioEqGain").performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        composeRule.runOnIdle { assertEquals(emptyList<Pair<String, Value>>(), writes) }
        composeRule.onNodeWithTag("studioTab:Controls").performClick()
        composeRule.onNodeWithTag("studioTab:Sound").performClick()
        composeRule.onNodeWithText("Unsaved").assertExists()
        composeRule.onNodeWithTag("studioPage").performScrollToNode(hasText("Apply EQ"))
        composeRule.onNodeWithText("Apply EQ").performClick()
        composeRule.runOnIdle {
            assertEquals(listOf("volumeAdjustments" to (listOf<Short>(20) + values.drop(1)).toValue()), writes)
        }
    }

    @Test
    fun primaryForegroundMeetsContrastEvenWithInconsistentTheme() {
        val background = Color(0xFFFFC16C)
        val ink = studioPrimaryInk(background, Color.White)
        val ratio = (background.luminance() + 0.05f) / (ink.luminance() + 0.05f)
        assertTrue(ratio >= 4.5f)
    }

    @Test
    fun blankEqProfileNameCannotDispatch() {
        var created = ""
        composeRule.setContent {
            MaterialTheme {
                ModifiableSelect(
                    name = "Profile",
                    options = emptyList(),
                    selectedIndex = null,
                    onSelect = {},
                    onAddOption = { created = it },
                    onRemoveOption = {},
                )
            }
        }
        composeRule.onNodeWithContentDescription("Add").performClick()
        composeRule.onNodeWithTag("modifiableSelectCreate").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("Night")
        composeRule.onNodeWithTag("modifiableSelectCreate").performClick()
        composeRule.runOnIdle { assertEquals("Night", created) }
    }

    @Test
    fun blankQuickPresetNameCannotDispatch() {
        var created = ""
        composeRule.setContent {
            MaterialTheme {
                QuickPresetsScreen(
                    quickPresets = emptyList(),
                    onActivate = {},
                    onCreate = { created = it },
                    onEdit = {},
                    onDelete = {},
                )
            }
        }
        composeRule.onNodeWithTag("studioQuickPresetOpen").performClick()
        composeRule.onNodeWithTag("studioQuickPresetCreate").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("Travel")
        composeRule.onNodeWithTag("studioQuickPresetCreate").performClick()
        composeRule.runOnIdle { assertEquals("Travel", created) }
    }

    @Test
    fun presetLibraryUsesOriginalOptionValue() {
        var selected = ""
        val preset = Setting.PresetEqualizerProfileSelect(
            equalizer = Equalizer(listOf(100u, 200u), 1, -60, 60),
            select = com.oppzippy.openscq30.lib.wrapper.Select(listOf("flat", "bass"), listOf("Flat", "Bass")),
            presets = listOf(listOf<Short>(0, 0), listOf<Short>(20, 0)),
            value = "flat",
        )
        composeRule.setContent {
            MaterialTheme {
                PresetPicker(preset, onSelect = { selected = it })
            }
        }
        composeRule.onNodeWithText("EQ preset").performClick()
        composeRule.onNodeWithText("Bass").performClick()
        composeRule.runOnIdle { assertEquals("bass", selected) }
    }

    @Test
    fun destinationOwnsTitleAndBody() {
        val second = mutableStateOf(false)
        composeRule.setContent {
            MaterialTheme {
                if (second.value) {
                    StudioDestination("Equalizer", { second.value = false }, demoSession = true) {
                        Text("EQ destination content")
                    }
                } else {
                    StudioDestination("Device", {}) {
                        Column {
                            Text("Device destination content")
                            StudioButton("Go to EQ", { second.value = true })
                        }
                    }
                }
            }
        }
        composeRule.onNodeWithText("Go to EQ").performClick()
        composeRule.onNodeWithText("Equalizer").assertIsDisplayed()
        composeRule.onNodeWithText("Demo mode · simulated settings").assertIsDisplayed()
        composeRule.onNodeWithText("EQ destination content").assertIsDisplayed()
        composeRule.onNodeWithText("Device destination content").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Device").assertIsDisplayed()
        composeRule.onNodeWithText("EQ destination content").assertDoesNotExist()
    }

    @Test
    fun retryDiscoveryUsesOnlyExistingCallback() {
        var retries = 0
        composeRule.setContent {
            MaterialTheme {
                SelectDeviceForPairingScreen(
                    model = "SoundcoreA3947",
                    isDemoMode = false,
                    devices = emptyList(),
                    onDemoModeChange = {},
                    onDescriptorSelected = {},
                    onBackClick = {},
                    onRetry = { retries++ },
                )
            }
        }
        composeRule.onNodeWithText("Retry").performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun nativeSliderRespondsToRealHorizontalDrag() {
        val value = mutableFloatStateOf(0f)
        composeRule.setContent {
            MaterialTheme {
                StudioSlider(
                    value = value.floatValue,
                    onValueChange = { value.floatValue = it },
                    modifier = Modifier.width(240.dp).testTag("dragSlider"),
                    valueRange = -60f..60f,
                )
            }
        }
        composeRule.onNodeWithTag("dragSlider").performTouchInput {
            swipe(start = center, end = Offset(width * 0.8f, center.y))
        }
        composeRule.runOnIdle { assertTrue(value.floatValue > 0f) }
    }

    @Test
    fun graphiteForegroundPairsMeetContrast() {
        for (palette in listOf(graphiteDark, graphiteLight)) {
            val pairs = listOf(
                palette.background to palette.onBackground,
                palette.surfaceContainerLow to palette.onSurface,
                palette.primary to palette.onPrimary,
                palette.surfaceContainerHigh to palette.onSurfaceVariant,
                palette.tertiaryContainer to palette.onTertiaryContainer,
            )
            pairs.forEach { (fill, ink) ->
                val ratio = (maxOf(fill.luminance(), ink.luminance()) + 0.05f) /
                    (minOf(fill.luminance(), ink.luminance()) + 0.05f)
                assertTrue("Graphite color contrast: $ratio", ratio >= 4.5f)
            }
        }
    }

    @Test
    fun graphiteThemeChangeUpdatesInheritedContentColor() {
        val dark = mutableStateOf(true)
        var observed = Color.Unspecified
        composeRule.setContent {
            PrecisionStudioTheme(dark = dark.value) {
                StudioPanel {
                    observed = LocalContentColor.current
                    StudioButton("Change theme", { dark.value = false })
                }
            }
        }
        composeRule.runOnIdle { assertEquals(graphiteDark.onSurface, observed) }
        composeRule.onNodeWithText("Change theme").performClick()
        composeRule.runOnIdle { assertEquals(graphiteLight.onSurface, observed) }
    }

    @Test
    fun migrationEmptyStateIsExplicit() {
        composeRule.setContent {
            PrecisionStudioTheme(dark = false) {
                MigrateLegacyEqualizerProfilesScreen(emptyList()) {}
            }
        }
        composeRule.onNodeWithText("No legacy profiles to migrate").assertIsDisplayed()
    }

    @Test
    fun captureGraphiteScreensInBothThemes() {
        val dark = mutableStateOf(true)
        val metadata = Equalizer(
            bandHz = listOf(100u, 200u, 400u, 800u, 1600u, 3200u, 6400u, 12800u),
            fractionDigits = 1,
            min = -120,
            max = 134,
        )
        val settings = listOf(
            "ambientSoundMode" to Setting.SelectSetting(
                Select(
                    listOf("NoiseCanceling", "Transparency", "Normal"),
                    listOf("Noise canceling", "Transparency", "Normal"),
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
            "batteryLevelLeft" to Setting.InformationSetting("4/5", "4/5"),
            "batteryLevelRight" to Setting.InformationSetting("4/5", "4/5"),
            "caseBatteryLevel" to Setting.InformationSetting("3/5", "3/5"),
            "volumeAdjustments" to Setting.EqualizerSetting(
                metadata,
                false,
                listOf<Short>(20, 10, 0, -10, 0, 15, 5, 0),
            ),
            "presetEqualizerProfile" to Setting.PresetEqualizerProfileSelect(
                metadata,
                Select(listOf("signature", "bass"), listOf("Soundcore Signature", "Bass")),
                listOf(List<Short>(8) { 0 }, listOf<Short>(30, 20, 10, 0, 0, 0, 0, 0)),
                "signature",
            ),
            "leftSinglePress" to Setting.OptionalSelectSetting(
                Select(listOf("play", "next"), listOf("Play / Pause", "Next track")),
                "play",
            ),
            "leftDoublePress" to Setting.OptionalSelectSetting(
                Select(listOf("play", "next"), listOf("Play / Pause", "Next track")),
                "next",
            ),
            "leftTriplePress" to Setting.OptionalSelectSetting(
                Select(listOf("volume"), listOf("Volume up")),
                "volume",
            ),
            "leftLongPress" to Setting.OptionalSelectSetting(
                Select(listOf("noise"), listOf("Noise control")),
                "noise",
            ),
            "autoPlayPause" to Setting.ToggleSetting(true),
            "wearingTone" to Setting.ToggleSetting(false),
            "lowBatteryPrompt" to Setting.ToggleSetting(true),
            "limitHighVolume" to Setting.ToggleSetting(false),
            "resetButtonsToDefault" to Setting.Action(),
        )
        composeRule.setContent {
            PrecisionStudioTheme(dark = dark.value) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                ) {
                    LibertyDashboard(
                        screens = emptyList(),
                        settings = settings,
                        setSettings = {},
                        onNavigation = {},
                        demoSession = true,
                    )
                }
            }
        }
        for (mode in listOf("dark", "light")) {
            composeRule.runOnIdle { dark.value = mode == "dark" }
            for (page in listOf("Home", "Sound", "Controls", "Device")) {
                composeRule.onNodeWithTag("studioTab:$page").performClick()
                composeRule.waitForIdle()
                val command = "mkdir -p /data/local/tmp/graphite-screenshots && " +
                    "screencap -p /data/local/tmp/graphite-screenshots/$mode-$page.png"
                val fd = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
                ParcelFileDescriptor.AutoCloseInputStream(fd).use { it.readBytes() }
            }
        }
    }
}
