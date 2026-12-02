// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.devicesettings.composables.ReadOnlyEqualizer
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioDialog
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.theme.StudioPickerDialog
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioValueRow

@Composable
internal fun SidePicker(side: String, onSelect: (String) -> Unit) {
    StudioSegmented(listOf("Left", "Right"), side, { "$it earbud" }, onSelect)
}

@Composable
internal fun PresetPicker(setting: Setting?, enabled: Boolean = true, onSelect: (String) -> Unit) {
    val preset = setting as? Setting.PresetEqualizerProfileSelect ?: return
    val choices = remember(preset.select) { preset.select.options.zip(preset.select.localizedOptions) }
    if (choices.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    val selectedIndex = choices.indexOfFirst { it.first == preset.value }
    StudioValueRow(
        title = "EQ preset",
        value = choices.getOrNull(selectedIndex)?.second ?: "Custom",
        onClick = { open = true },
        enabled = enabled,
    )
    if (open && enabled) {
        StudioDialog("Preset library", { open = false }) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(116.dp),
                modifier = Modifier.heightIn(max = 360.dp).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(choices.size) { index ->
                    val (value, label) = choices[index]
                    val selected = index == selectedIndex
                    val color = MaterialTheme.colorScheme
                    StudioPanel(
                        Modifier.selectable(selected = selected, role = Role.RadioButton) {
                            open = false
                            if (!selected) onSelect(value)
                        },
                        spacing = 6.dp,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) color.primary else color.onSurface,
                        )
                        preset.presets.getOrNull(index)?.let { curve ->
                            ReadOnlyEqualizer(
                                modifier = Modifier.fillMaxWidth().height(36.dp),
                                color = if (selected) color.primary else color.onSurfaceVariant,
                                bands = preset.equalizer.bandHz,
                                values = curve,
                                minValue = preset.equalizer.min,
                                maxValue = preset.equalizer.max,
                                fractionDigits = preset.equalizer.fractionDigits,
                                strokeWidthDp = 1.dp,
                            )
                        }
                    }
                }
            }
            StudioButton("Close", { open = false }, Modifier.fillMaxWidth())
        }
    }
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
                "Transparency" -> "Aware"
                "Normal" -> "Off"
                else -> label
            }
        },
        onSelect = { onSelect(it.first) },
    )
}
