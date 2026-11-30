// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.theme.StudioPickerDialog
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioValueRow

@Composable
internal fun SidePicker(side: String, onSelect: (String) -> Unit) {
    StudioSegmented(listOf("Left", "Right"), side, { "$it earbud" }, onSelect)
}

@Composable
internal fun PresetPicker(setting: Setting?, onSelect: (String) -> Unit) {
    val preset = setting as? Setting.PresetEqualizerProfileSelect ?: return
    val choices = remember(preset.select) { preset.select.options.zip(preset.select.localizedOptions) }
    if (choices.isEmpty()) return
    StudioChoice(
        title = "EQ preset",
        options = choices.map { it.second },
        selectedIndex = choices.indexOfFirst { it.first == preset.value },
        unselectedLabel = "Choose a preset",
        onSelect = { index -> choices.getOrNull(index)?.first?.let(onSelect) },
    )
}

@Composable
internal fun GestureChoice(title: String, setting: Setting?, onChange: (Value) -> Unit) {
    when (setting) {
        is Setting.OptionalSelectSetting -> {
            val choices = remember(setting.setting) {
                listOf(null to "None") + setting.setting.options.zip(setting.setting.localizedOptions)
            }
            StudioChoice(
                title = title,
                options = choices.map { it.second },
                selectedIndex = choices.indexOfFirst { it.first == setting.value },
                unselectedLabel = "Unknown action",
                onSelect = { index ->
                    choices.getOrNull(index)?.let { onChange(it.first.toValue()) }
                },
            )
        }

        is Setting.SelectSetting -> {
            val choices = remember(setting.setting) { setting.setting.options.zip(setting.setting.localizedOptions) }
            StudioChoice(
                title = title,
                options = choices.map { it.second },
                selectedIndex = choices.indexOfFirst { it.first == setting.value },
                unselectedLabel = "Unknown action",
                onSelect = { index -> choices.getOrNull(index)?.first?.let { onChange(it.toValue()) } },
            )
        }

        else -> {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("Unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StudioChoice(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    unselectedLabel: String,
    onSelect: (Int) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    StudioValueRow(
        title = title,
        value = options.getOrNull(selectedIndex) ?: unselectedLabel,
        onClick = { if (options.isNotEmpty()) open = true },
    )
    if (open) {
        StudioPickerDialog(
            title = title,
            options = options,
            selectedIndex = selectedIndex,
            onPick = onSelect,
            onDismiss = { open = false },
        )
    }
}

@Composable
internal fun AmbientModeSelector(setting: Setting.SelectSetting, onSelect: (String) -> Unit) {
    val choices = remember(setting.setting) { setting.setting.options.zip(setting.setting.localizedOptions) }
    StudioSegmented(
        options = choices,
        selected = choices.firstOrNull { it.first == setting.value },
        label = { (value, label) ->
            when (value) {
                "NoiseCanceling" -> "ANC"
                "Transparency" -> "Ambient"
                else -> label
            }
        },
        onSelect = { onSelect(it.first) },
    )
}
