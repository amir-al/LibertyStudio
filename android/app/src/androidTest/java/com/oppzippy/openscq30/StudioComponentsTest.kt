package com.oppzippy.openscq30

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.deviceselection.screens.DeviceListingScreen
import com.oppzippy.openscq30.ui.deviceselection.screens.SelectDeviceForPairingScreen
import com.oppzippy.openscq30.ui.devicesettings.screens.SettingCategoryScreen
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioSlider
import com.oppzippy.openscq30.ui.theme.StudioTabBar
import com.oppzippy.openscq30.ui.utils.LabeledSwitch
import com.oppzippy.openscq30.ui.utils.Select
import com.oppzippy.openscq30.ui.utils.StudioPermissionPrompt
import org.junit.Assert.assertEquals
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
        composeRule.onNodeWithText("Sound").performClick().assertIsSelected()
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
}
