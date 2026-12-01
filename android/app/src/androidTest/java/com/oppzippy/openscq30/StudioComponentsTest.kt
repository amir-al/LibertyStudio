package com.oppzippy.openscq30

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.oppzippy.openscq30.lib.bindings.translateCategoryId
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.Equalizer
import com.oppzippy.openscq30.lib.wrapper.Range
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.deviceselection.screens.DeviceListingScreen
import com.oppzippy.openscq30.ui.deviceselection.screens.SelectDeviceForPairingScreen
import com.oppzippy.openscq30.ui.devicesettings.Screen
import com.oppzippy.openscq30.ui.devicesettings.StudioDestination
import com.oppzippy.openscq30.ui.devicesettings.screens.AmbientModeSelector
import com.oppzippy.openscq30.ui.devicesettings.screens.LibertyDashboard
import com.oppzippy.openscq30.ui.devicesettings.screens.MigrateLegacyEqualizerProfilesScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.PresetPicker
import com.oppzippy.openscq30.ui.devicesettings.screens.QuickPresetsScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.SettingCategoryScreen
import com.oppzippy.openscq30.ui.theme.GraphiteStudioTheme
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioSlider
import com.oppzippy.openscq30.ui.theme.StudioTabBar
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
    fun listeningTilesKeepOriginalValuesAtCompactAndStandardWidths() {
        val width = mutableIntStateOf(340)
        val selected = mutableStateOf("NoiseCanceling")
        val options = com.oppzippy.openscq30.lib.wrapper.Select(
            listOf("NoiseCanceling", "Transparency", "Normal"),
            listOf("Noise Canceling", "Transparency", "Normal"),
        )
        val writes = mutableListOf<String>()
        composeRule.setContent {
            GraphiteStudioTheme(darkTheme = true) {
                Box(Modifier.width(width.intValue.dp)) {
                    AmbientModeSelector(Setting.SelectSetting(options, selected.value)) {
                        writes.add(it)
                        selected.value = it
                    }
                }
            }
        }
        composeRule.onNodeWithText("ANC").assertIsSelected().performClick()
        composeRule.runOnIdle { assertTrue(writes.isEmpty()) }
        composeRule.onNodeWithText("Ambient").assertIsDisplayed().performClick().assertIsSelected()
        composeRule.runOnIdle { width.intValue = 190 }
        composeRule.onNodeWithText("Normal").assertIsDisplayed().performClick().assertIsSelected()
        composeRule.runOnIdle { assertEquals(listOf("Transparency", "Normal"), writes) }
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
    fun volumeLimitCommitsOnlyOnceOnReleaseAndSupportsAccessibility() {
        val writes = mutableListOf<Pair<String, Value>>()
        composeRule.setContent {
            MaterialTheme {
                SettingCategoryScreen(
                    deviceModel = "SoundcoreA3947",
                    categoryId = "limitHighVolume",
                    settings = listOf("limitHighVolumeDbLimit" to Setting.I32RangeSetting(Range(75, 100, 5), 80)),
                    setSettings = { writes.addAll(it) },
                )
            }
        }
        val slider = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
        slider.performTouchInput {
            down(Offset(width * 0.2f, centerY))
            moveTo(Offset(width * 0.6f, centerY))
        }
        composeRule.runOnIdle { assertTrue(writes.isEmpty()) }
        slider.performTouchInput {
            moveTo(Offset(width * 0.96f, centerY))
            up()
        }
        composeRule.runOnIdle { assertEquals(listOf("limitHighVolumeDbLimit" to 100.toValue()), writes) }
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(85f) }
        composeRule.runOnIdle {
            assertEquals(
                listOf("limitHighVolumeDbLimit" to 100.toValue(), "limitHighVolumeDbLimit" to 85.toValue()),
                writes,
            )
        }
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
                    settings = mapOf(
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
    fun equalizerDraftAndScrollSurviveTabSwitchAndDetailNavigation() {
        val writes = mutableListOf<Pair<String, Value>>()
        val values = List<Short>(8) { 0 }
        val metadata = Equalizer(
            bandHz = listOf(100u, 200u, 400u, 800u, 1600u, 3200u, 6400u, 12800u),
            fractionDigits = 1,
            min = -60,
            max = 60,
        )
        val imports = Screen.SettingsCategory("equalizerImportExport")
        val importLabel = translateCategoryId(imports.categoryId)
        val settings = mapOf("volumeAdjustments" to Setting.EqualizerSetting(metadata, false, values))
        composeRule.setContent {
            MaterialTheme {
                val navigation = rememberNavController()
                NavHost(navigation, startDestination = Screen.ScreenSelection) {
                    composable<Screen.ScreenSelection> {
                        LibertyDashboard(
                            screens = listOf(imports.screenInfo()),
                            settings = settings,
                            setSettings = { writes.addAll(it) },
                            onNavigation = { navigation.navigate(it) },
                        )
                    }
                    composable<Screen.SettingsCategory> {
                        StudioButton("Return to Sound", { navigation.popBackStack() })
                    }
                }
            }
        }
        composeRule.onNodeWithTag("studioTab:Sound").performClick()
        composeRule.onNodeWithTag("studioPage").performScrollToNode(hasText("Custom curve"))
        composeRule.onNodeWithTag("studioEqGain").performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        composeRule.runOnIdle { assertTrue(writes.isEmpty()) }
        composeRule.onNodeWithTag("studioTab:Controls").performClick()
        composeRule.onNodeWithTag("studioTab:Sound").performClick()
        composeRule.onNodeWithText("Apply EQ").assertIsDisplayed()
        composeRule.onNodeWithTag("studioPage").performScrollToNode(hasText(importLabel))
        val importLink = composeRule.onNodeWithText(importLabel)
        val scrollPosition = importLink.fetchSemanticsNode().boundsInRoot.top
        importLink.performClick()
        composeRule.onNodeWithText("Return to Sound").performClick()
        composeRule.onNodeWithTag("studioTab:Sound").assertIsSelected()
        importLink.assertIsDisplayed()
        assertEquals(scrollPosition, importLink.fetchSemanticsNode().boundsInRoot.top, 1f)
        composeRule.runOnIdle { assertTrue(writes.isEmpty()) }
        composeRule.onNodeWithText("Apply EQ").assertIsDisplayed().performClick()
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
        composeRule.onNodeWithTag("studioQuickPresetOpen").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("studioQuickPresetCreate").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).assertIsFocused().performTextInput("Travel")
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
    fun graphiteLightThemeMaintainsReadableForegrounds() {
        var background = Color.Unspecified
        var foreground = Color.Unspecified
        var surface = Color.Unspecified
        var surfaceForeground = Color.Unspecified
        composeRule.setContent {
            GraphiteStudioTheme(darkTheme = false) {
                background = MaterialTheme.colorScheme.background
                foreground = MaterialTheme.colorScheme.onBackground
                surface = MaterialTheme.colorScheme.surfaceContainerLow
                surfaceForeground = MaterialTheme.colorScheme.onSurface
                Text("Graphite light")
            }
        }
        composeRule.runOnIdle {
            assertTrue(contrastRatio(background, foreground) >= 4.5f)
            assertTrue(contrastRatio(surface, surfaceForeground) >= 4.5f)
        }
    }

    @Test
    fun graphiteDarkThemeMaintainsReadableForegrounds() {
        var background = Color.Unspecified
        var foreground = Color.Unspecified
        var surface = Color.Unspecified
        var surfaceForeground = Color.Unspecified
        composeRule.setContent {
            GraphiteStudioTheme(darkTheme = true) {
                background = MaterialTheme.colorScheme.background
                foreground = MaterialTheme.colorScheme.onBackground
                surface = MaterialTheme.colorScheme.surfaceContainerLow
                surfaceForeground = MaterialTheme.colorScheme.onSurface
                Text("Graphite dark")
            }
        }
        composeRule.runOnIdle {
            assertTrue(contrastRatio(background, foreground) >= 4.5f)
            assertTrue(contrastRatio(surface, surfaceForeground) >= 4.5f)
        }
    }

    @Test
    fun emptyLegacyMigrationExplainsState() {
        composeRule.setContent {
            GraphiteStudioTheme(darkTheme = true) {
                MigrateLegacyEqualizerProfilesScreen(
                    legacyEqualizerProfiles = emptyList(),
                    onMigrateLegacyEqualizerProfile = {},
                )
            }
        }
        composeRule.onNodeWithText("Nothing to migrate").assertIsDisplayed()
        composeRule.onNodeWithText("No legacy equalizer profiles were found on this device.").assertIsDisplayed()
    }

    private fun contrastRatio(a: Color, b: Color): Float {
        val lighter = maxOf(a.luminance(), b.luminance())
        val darker = minOf(a.luminance(), b.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
