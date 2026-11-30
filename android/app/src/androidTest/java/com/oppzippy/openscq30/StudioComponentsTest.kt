package com.oppzippy.openscq30

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.ui.deviceselection.screens.DeviceListingScreen
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioTabBar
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
}
