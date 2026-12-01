// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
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
import com.oppzippy.openscq30.ui.theme.studioPrimaryInk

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
    val selectedIndex = remember(choices, preset.value) { choices.indexOfFirst { it.first == preset.value } }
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
                state = rememberLazyGridState(initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0)),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(choices.size, key = { choices[it].first }) { index ->
                    val (value, label) = choices[index]
                    val selected = index == selectedIndex
                    val color = MaterialTheme.colorScheme
                    StudioPanel(
                        modifier = Modifier.heightIn(min = 116.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .selectable(selected = selected, role = Role.RadioButton) {
                                open = false
                                if (!selected) onSelect(value)
                            },
                        spacing = 8.dp,
                        containerColor = if (selected) color.surfaceContainerHighest else color.surfaceContainerLow,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyMedium,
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
                                drawHorizontalGuide = false,
                                strokeWidthDp = 1.dp,
                                describeCurve = false,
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
    val options = remember(setting.setting) {
        setting.setting.options.zip(setting.setting.localizedOptions).map { (value, label) ->
            when (value) {
                "NoiseCanceling" -> ListeningOption(value, "ANC", R.drawable.equalizer_24px)
                "Transparency" -> ListeningOption(value, "Ambient", R.drawable.visibility_24px)
                "Normal" -> ListeningOption(value, "Normal", R.drawable.earbuds_2_24px)
                else -> ListeningOption(value, label)
            }
        }
    }
    ListeningModeTiles(options, setting.value, columns = 3, onSelect = onSelect)
}

@Composable
internal fun TransportationModeSelector(setting: Setting.SelectSetting, onSelect: (String) -> Unit) {
    val options = remember(setting.setting) {
        setting.setting.options.zip(setting.setting.localizedOptions).map { (value, label) ->
            ListeningOption(value, label)
        }
    }
    ListeningModeTiles(options, setting.value, columns = 2, onSelect = onSelect)
}

private data class ListeningOption(val value: String, val label: String, val icon: Int? = null)

@Composable
private fun ListeningModeTiles(
    options: List<ListeningOption>,
    selectedValue: String,
    columns: Int,
    onSelect: (String) -> Unit,
) {
    if (options.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val textStyle = MaterialTheme.typography.labelLarge
    val textMeasurer = rememberTextMeasurer()
    val longest = remember(options, textMeasurer, textStyle) {
        options.maxOf { option ->
            textMeasurer.measure(AnnotatedString(option.label), style = textStyle, softWrap = false).size.width
        }
    }
    val minimumWidth = maxOf(76.dp, with(density) { longest.toDp() } + 12.dp)
    val gap = 6.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columnCount = minOf(columns, options.size)
        val requiredWidth = minimumWidth * columnCount + gap * (columnCount - 1)
        val rowSize = if (maxWidth < requiredWidth || density.fontScale > 1.3f) 1 else columnCount
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(gap)) {
            options.chunked(rowSize).forEach { row ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    row.forEach { option ->
                        val selected = option.value == selectedValue
                        val ink = if (selected) studioPrimaryInk(colors.primary, colors.onPrimary) else colors.onSurface
                        Column(
                            Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(if (selected) colors.primary else colors.surfaceContainerHigh)
                                .selectable(selected, role = Role.RadioButton) {
                                    if (!selected) onSelect(option.value)
                                }
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                        ) {
                            option.icon?.let { icon ->
                                Icon(painterResource(icon), null, Modifier.size(24.dp), tint = ink)
                            }
                            Text(
                                option.label,
                                style = textStyle,
                                color = ink,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    repeat(rowSize - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
