// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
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
                        Modifier.heightIn(min = 116.dp).selectable(selected = selected, role = Role.RadioButton) {
                            open = false
                            if (!selected) onSelect(value)
                        },
                        spacing = 6.dp,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) color.tertiary else color.onSurface,
                            minLines = 2,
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
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .clip(MaterialTheme.shapes.small)
            .background(colors.surfaceContainer)
            .clickable(enabled = options.isNotEmpty(), role = Role.Button) { open = true }
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(MaterialTheme.shapes.small).background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(
                    if (title.startsWith("Double")) R.drawable.counter_2_24px else R.drawable.counter_1_24px,
                ),
                null,
                tint = colors.onSurfaceVariant,
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text(
                options.getOrNull(selectedIndex) ?: unselectedLabel,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
        }
        Text("›", style = MaterialTheme.typography.titleLarge, color = colors.onSurfaceVariant)
    }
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
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 250.dp || LocalDensity.current.fontScale > 1.3f) {
            StudioSegmented(
                options = choices,
                selected = choices.firstOrNull { it.first == setting.value },
                label = { (value, label) ->
                    if (value == "NoiseCanceling") "ANC" else if (value == "Transparency") "Ambient" else label
                },
                onSelect = { onSelect(it.first) },
                primary = true,
            )
        } else {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                choices.forEach { (value, label) ->
                    val selected = value == setting.value
                    val ink = if (selected) colors.onPrimary else colors.onSurface
                    Column(
                        Modifier.weight(1f).fillMaxHeight().heightIn(min = 76.dp).clip(MaterialTheme.shapes.medium)
                            .background(if (selected) colors.primary else colors.surfaceContainerHigh)
                            .selectable(selected, role = Role.RadioButton) { if (!selected) onSelect(value) }
                            .padding(horizontal = 4.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painterResource(
                                when (value) {
                                    "NoiseCanceling" -> R.drawable.equalizer_24px
                                    "Transparency" -> R.drawable.visibility_24px
                                    else -> R.drawable.earbuds_2_24px
                                },
                            ),
                            contentDescription = null,
                            tint = ink,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            if (value == "NoiseCanceling") "ANC" else if (value == "Transparency") "Ambient" else label,
                            color = ink,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
