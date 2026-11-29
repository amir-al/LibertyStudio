// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue

@Composable
internal fun SidePicker(side: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("Left", "Right").forEach { label ->
            val selected = side == label
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .selectable(selected, onClick = { onSelect(label) }, role = Role.RadioButton),
                shape = RoundedCornerShape(20.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
            ) {
                Column(
                    Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.earbuds_2_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text("$label earbud", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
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
        shape = RoundedCornerShape(16.dp),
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
    Column(
        Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        choices.forEach { (value, label) ->
            val selected = value == setting.value
            val icon = when (value) {
                "NoiseCanceling" -> R.drawable.headphones_24px
                "Transparency" -> R.drawable.visibility_24px
                else -> R.drawable.speaker_24px
            }
            val description = when (value) {
                "NoiseCanceling" -> "Reduce outside noise"
                "Transparency" -> "Hear your surroundings"
                else -> "Standard listening"
            }
            val colors = MaterialTheme.colorScheme
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selected,
                        onClick = { if (!selected) onSelect(value) },
                        role = Role.RadioButton,
                    ),
                shape = RoundedCornerShape(18.dp),
                color = if (selected) colors.secondaryContainer else colors.surfaceContainer,
                contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
                border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(painterResource(icon), contentDescription = null)
                    Column(Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        Text(description, style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected) {
                        Icon(painterResource(R.drawable.check_circle_24px), contentDescription = null)
                    }
                }
            }
        }
    }
}
