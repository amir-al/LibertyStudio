package com.oppzippy.openscq30.actions

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import org.junit.rules.TestRule

fun <Rule : TestRule, A : ComponentActivity> addAndConnectToDemoDevice(
    composeRule: AndroidComposeTestRule<Rule, A>,
    modelName: String,
) {
    addDemoDevice(composeRule, modelName)
    val list = composeRule.onNodeWithTag("studioDeviceList")
    if (modelName != translateDeviceModel("SoundcoreA3947")) {
        list.performScrollToNode(hasText("Show other saved devices"))
        composeRule.onNodeWithText("Show other saved devices").performClick()
    }
    list.performScrollToNode(hasTestTag("studioOpen:$modelName"))
    composeRule.onNodeWithTag("studioOpen:$modelName").performClick()
}

fun <Rule : TestRule, A : ComponentActivity> addDemoDevice(
    composeRule: AndroidComposeTestRule<Rule, A>,
    modelName: String,
) {
    composeRule.onNodeWithTag("studioDeviceList").performScrollToNode(hasTestTag("studioAddDevice"))
    composeRule.onNodeWithTag("studioAddDevice").performClick()
    if (modelName == translateDeviceModel("SoundcoreA3947")) {
        composeRule.onNodeWithText("Continue").performClick()
    } else {
        composeRule.onNodeWithTag("modelList").performScrollToNode(hasText("Other models (legacy interface)"))
        composeRule.onNodeWithText("Other models (legacy interface)").performClick()
        composeRule.onNodeWithTag("modelList").performScrollToNode(hasText(modelName))
        composeRule.onNodeWithText(modelName).performClick()
    }
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.demo_mode)).performClick()
    composeRule.onNodeWithText(modelName).performClick()
}
