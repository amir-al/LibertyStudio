// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.theme.StudioSegmented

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
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Surface(
        onClick = { open = true },
        enabled = options.isNotEmpty(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                options.getOrNull(selectedIndex) ?: unselectedLabel,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(title) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp).selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(options.size) { index ->
                        val selected = index == selectedIndex
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selected,
                                    onClick = {
                                        open = false
                                        if (!selected) onSelect(index)
                                    },
                                    role = Role.RadioButton,
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Text(options[index], modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) { Text("Close") }
            },
        )
    }
}

@Composable
internal fun AmbientModeSelector(setting: Setting.SelectSetting, onSelect: (String) -> Unit) {
    val choices = remember(setting.setting) { setting.setting.options.zip(setting.setting.localizedOptions) }
    StudioSegmented(
        options = choices,
        selected = choices.firstOrNull { it.first == setting.value },
        label = { (value, label) -> if (value == "NoiseCanceling") "ANC" else label },
        onSelect = { onSelect(it.first) },
    )
}
