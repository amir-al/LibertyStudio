package com.oppzippy.openscq30

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
}
