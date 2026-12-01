package com.oppzippy.openscq30.actions

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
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
    composeRule.waitUntil(timeoutMillis = 10_000) {
        composeRule.onAllNodesWithTag("studioDeviceList").fetchSemanticsNodes().isNotEmpty()
    }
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
    val list = composeRule.onNodeWithTag("studioDeviceList")
    if (modelName == translateDeviceModel("SoundcoreA3947")) {
        list.performScrollToNode(hasTestTag("studioAddDevice"))
        composeRule.onNodeWithTag("studioAddDevice").performClick()
    } else {
        list.performScrollToNode(hasTestTag("studioOtherModels"))
        composeRule.onNodeWithTag("studioOtherModels").performClick()
        composeRule.onNodeWithTag("modelList").performScrollToNode(hasText(modelName))
        composeRule.onNodeWithText(modelName).performClick()
    }
    val pairingList = composeRule.onNodeWithTag("studioPairingList")
    val demoToggle = composeRule.activity.getString(R.string.demo_mode)
    pairingList.performScrollToNode(hasText(demoToggle))
    composeRule.onNodeWithText(demoToggle).performClick()
    val device = "studioDiscovered:$modelName"
    composeRule.waitUntil(timeoutMillis = 10_000) {
        composeRule.onAllNodesWithTag(device).fetchSemanticsNodes().isNotEmpty()
    }
    pairingList.performScrollToNode(hasTestTag(device))
    composeRule.onNodeWithTag(device).performClick()
}
