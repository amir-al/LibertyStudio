@file:OptIn(ExperimentalMaterial3Api::class)

package com.oppzippy.openscq30.ui.devicesettings.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.text.format.DateFormat
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.ModifiableSelectCommandInner
import com.oppzippy.openscq30.lib.wrapper.MultiSelectWithRemoveCommandInner
import com.oppzippy.openscq30.lib.wrapper.Range
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.devicesettings.composables.Equalizer
import com.oppzippy.openscq30.ui.devicesettings.composables.ReadOnlyEqualizer
import com.oppzippy.openscq30.ui.devicesettings.screens.categoryoverrides.categoryScreenOverrides
import com.oppzippy.openscq30.ui.theme.StudioAlertDialog
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioSlider
import com.oppzippy.openscq30.ui.theme.StudioSwitchRow
import com.oppzippy.openscq30.ui.utils.ModifiableSelect
import com.oppzippy.openscq30.ui.utils.MultiSelect
import com.oppzippy.openscq30.ui.utils.OptionalSelect
import com.oppzippy.openscq30.ui.utils.Select
import com.oppzippy.openscq30.ui.utils.throttledState
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt

@Composable
fun SettingCategoryScreen(
    deviceModel: String,
    categoryId: String,
    settings: List<Pair<String, Setting>>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
) {
    val override = categoryScreenOverrides[categoryId]?.find { it.shouldOverride(deviceModel, settings) }
    if (override != null) {
        override.Screen(settings, setSettings)
    } else {
        FallbackSettingCategoryScreen(settings, setSettings)
    }
}

@Composable
private fun FallbackSettingCategoryScreen(
    settings: List<Pair<String, Setting>>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
) {
    fun setSetting(settingId: String, value: Value) {
        setSettings(listOf(Pair(settingId, value)))
    }
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (settings.isEmpty()) return@Column
        StudioPanel(spacing = 4.dp) {
            settings.forEachIndexed { index, (settingId, setting) ->
                key(settingId) {
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    StudioSettingRow(settingId, setting, ::setSetting)
                }
            }
        }
    }
}

/** Shared original settings dispatch, usable inside a Studio panel without nested scrolling. */
@Composable
internal fun StudioSettingRow(settingId: String, setting: Setting, setSetting: (String, Value) -> Unit) {
    val name = remember(settingId) {
        when (settingId) {
            "limitHighVolumeDbLimit" -> "Volume limit"
            "limitHighVolumeRefreshRate" -> "Update interval"
            else -> translateSettingId(settingId)
        }
    }
    when (setting) {
        is Setting.ToggleSetting -> Toggle(
            name = name,
            isEnabled = setting.value,
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.EqualizerSetting -> Equalizer(
            name = name,
            setting = setting,
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.I32RangeSetting -> I32Range(
            name = name,
            range = setting.setting,
            value = setting.value,
            isVolumeLimit = settingId == "limitHighVolumeDbLimit",
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.InformationSetting -> InformationSetting(name, setting.translatedValue)

        is Setting.SelectSetting -> StandardSelect(
            name = name,
            setting = setting,
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.OptionalSelectSetting -> OptionalSelect(
            name = name,
            setting = setting,
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.PresetEqualizerProfileSelect -> OptionalSelect(
            name = name,
            setting = Setting.OptionalSelectSetting(setting = setting.select, value = setting.value),
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.ModifiableSelectSetting -> ModifiableSelect(
            name = name,
            setting = setting,
            onChange = { setSetting(settingId, it) },
        )

        is Setting.MultiSelectSetting -> MultiSelect(
            name = name,
            setting = setting,
            onChange = { setSetting(settingId, it) },
        )

        is Setting.HueColorPicker -> HueColorPicker(
            name = name,
            hue = setting.hue,
            onChange = { setSetting(settingId, it.toValue()) },
        )

        is Setting.MultiSelectWithRemoveSetting -> MultiSelectWithRemove(
            name = name,
            setting = setting,
            onChange = { setSetting(settingId, it) },
        )

        is Setting.ImportStringSetting -> ImportString(
            name = name,
            confirmationMessage = setting.confirmationMessage,
            onImport = { setSetting(settingId, it.toValue()) },
        )

        is Setting.Action -> Action(
            name = name,
            onExecute = { setSetting(settingId, true.toValue()) },
        )

        is Setting.TimeOfDay -> TimeOfDay(
            name = name,
            time = setting.getLocalTime(),
            onChange = { setSetting(settingId, (it.hour * 60 + it.minute).toValue()) },
        )
    }
}

@Composable
private fun Toggle(name: String, isEnabled: Boolean, onChange: (Boolean) -> Unit) {
    StudioSwitchRow(name, isEnabled, onChange)
}

@Composable
private fun InformationSetting(name: String, text: String) {
    val context = LocalContext.current
    val stacked = text.length > 14 || LocalDensity.current.fontScale > 1.3f
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (stacked) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, style = MaterialTheme.typography.labelLarge)
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(
                text,
                Modifier.weight(0.7f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
            )
        }
        IconButton(
            onClick = {
                val clipboardManager = context.getSystemService<ClipboardManager>()
                if (clipboardManager != null) {
                    clipboardManager.setPrimaryClip(ClipData.newPlainText(name, text))
                } else {
                    Log.w("InformationSetting", "failed to acquire ClipboardManager")
                }
            },
        ) {
            Icon(
                painterResource(R.drawable.content_copy_24px),
                contentDescription = stringResource(R.string.copy_x_to_clipboard, name),
            )
        }
    }
}

@Composable
private fun I32Range(name: String, range: Range<Int>, value: Int, isVolumeLimit: Boolean, onChange: (Int) -> Unit) {
    if (range.end <= range.start || range.step <= 0) return
    if (range.start == 1 && range.end == 5 && range.step == 1) {
        Text(name)
        if (value !in 1..5) {
            Text("No valid level reported", style = MaterialTheme.typography.bodySmall)
        }
        StudioSegmented((1..5).toList(), value, { it.toString() }, onChange)
        return
    }
    val edit = if (isVolumeLimit) remember(range, value) { mutableIntStateOf(value) } else null
    val (displayedValue, setDisplayedValue) = if (edit != null) {
        edit.intValue to { next: Int -> edit.intValue = next }
    } else {
        throttledState(value = value, duration = 250, onValueChange = onChange)
    }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = name)
            Text(if (isVolumeLimit) "$displayedValue dB" else displayedValue.toString())
        }

        StudioSlider(
            modifier = Modifier.testTag("$name slider"),
            value = displayedValue.toFloat().coerceIn(range.start.toFloat(), range.end.toFloat()),
            steps = ((range.end - range.start) / range.step - 1).coerceAtLeast(0),
            valueRange = range.start.toFloat()..range.end.toFloat(),
            onValueChange = { setDisplayedValue(it.roundToInt()) },
            onValueChangeFinished = if (edit != null) {
                { if (edit.intValue != value) onChange(edit.intValue) }
            } else {
                null
            },
        )
    }
}

@Composable
private fun Equalizer(name: String, setting: Setting.EqualizerSetting, onChange: (List<Short>) -> Unit) {
    if (!setting.readOnly) {
        Equalizer(
            bands = setting.setting.bandHz,
            values = setting.value,
            minValue = setting.setting.min,
            maxValue = setting.setting.max,
            fractionDigits = setting.setting.fractionDigits,
            onValueChange = { changedIndex, newValue ->
                onChange(
                    setting.value.mapIndexed { index, oldValue ->
                        if (index == changedIndex) {
                            newValue
                        } else {
                            oldValue
                        }
                    },
                )
            },
        )
    } else {
        Surface {
            ReadOnlyEqualizer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                color = MaterialTheme.colorScheme.onSurface,
                bands = setting.setting.bandHz,
                values = setting.value,
                minValue = setting.setting.min,
                maxValue = setting.setting.max,
                fractionDigits = setting.setting.fractionDigits,
            )
        }
    }
}

@Composable
private fun StandardSelect(name: String, setting: Setting.SelectSetting, onChange: (String) -> Unit) {
    Select(
        name = name,
        options = setting.setting.localizedOptions,
        selectedIndex = setting.setting.options.indexOf(setting.value),
        onSelect = { onChange(setting.setting.options[it]) },
    )
}

@Composable
private fun OptionalSelect(name: String, setting: Setting.OptionalSelectSetting, onChange: (String?) -> Unit) {
    OptionalSelect(
        name = name,
        options = setting.setting.localizedOptions,
        selectedIndex = setting.value?.let { setting.setting.options.indexOf(it) },
        onSelect = { onChange(it?.let { setting.setting.options[it] }) },
    )
}

@Composable
private fun ModifiableSelect(name: String, setting: Setting.ModifiableSelectSetting, onChange: (Value) -> Unit) {
    ModifiableSelect(
        name = name,
        options = setting.setting.localizedOptions,
        selectedIndex = setting.value?.let { setting.setting.options.indexOf(it) },
        onSelect = { onChange(setting.setting.options[it].toValue()) },
        onAddOption = { onChange(ModifiableSelectCommandInner.Add(it).toValue()) },
        onRemoveOption = { onChange(ModifiableSelectCommandInner.Remove(setting.setting.options[it]).toValue()) },
    )
}

@Composable
private fun MultiSelect(name: String, setting: Setting.MultiSelectSetting, onChange: (Value) -> Unit) {
    val values = setting.values.toSet()
    MultiSelect(
        name = name,
        options = setting.setting.localizedOptions,
        selectedOptions = setting.setting.options.mapIndexed { index, option ->
            if (values.contains(option)) index else null
        }.filterNotNull().toSet(),
        onChange = { onChange(it.map { index -> setting.setting.options[index] }.toValue()) },
    )
}

@Composable
private fun MultiSelectWithRemove(
    name: String,
    setting: Setting.MultiSelectWithRemoveSetting,
    onChange: (Value) -> Unit,
) {
    val values = setting.values.toSet()
    MultiSelect(
        name = name,
        options = setting.setting.localizedOptions,
        selectedOptions = setting.setting.options.mapIndexed { index, option ->
            if (values.contains(option)) index else null
        }.filterNotNull().toSet(),
        onChange = { onChange(it.map { index -> setting.setting.options[index] }.toValue()) },
        onRemove = { index ->
            onChange(MultiSelectWithRemoveCommandInner.Remove(setting.setting.options[index]).toValue())
        },
    )
}

@Composable
private fun HueColorPicker(name: String, hue: Float, onChange: (Float) -> Unit) {
    val (displayedHue, setDisplayedHue) = throttledState(
        value = hue,
        duration = 250,
        onValueChange = { onChange(it) },
    )
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = name)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(displayedHue.roundToInt().toString())
                Spacer(
                    Modifier
                        .background(Color.hsv(displayedHue, 1f, 1f), CircleShape)
                        .size(24.dp),
                )
            }
        }

        StudioSlider(
            modifier = Modifier.testTag("$name hue slider"),
            value = displayedHue,
            valueRange = 0f..360f,
            onValueChange = { setDisplayedHue(it) },
        )
    }
}

@Composable
private fun ImportString(name: String, confirmationMessage: String?, onImport: (String) -> Unit) {
    var isDialogOpen by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    if (isDialogOpen && confirmationMessage != null) {
        StudioAlertDialog(
            onDismissRequest = { isDialogOpen = false },
            title = { Text(name) },
            text = { Text(confirmationMessage) },
            confirmButton = {
                StudioButton(
                    stringResource(R.string.confirm),
                    onClick = {
                        onImport(text)
                        isDialogOpen = false
                        text = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    primary = true,
                )
            },
            dismissButton = {
                StudioButton(
                    stringResource(R.string.cancel),
                    { isDialogOpen = false },
                    Modifier.fillMaxWidth(),
                )
            },
        )
    }
    Row {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(name) },
            value = text,
            onValueChange = { text = it },
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (confirmationMessage != null) {
                            isDialogOpen = true
                        } else {
                            onImport(text)
                            text = ""
                        }
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check_24px),
                        contentDescription = stringResource(R.string.import_),
                    )
                }
            },
        )
    }
}

@Composable
private fun Action(name: String, onExecute: () -> Unit) {
    StudioButton(name, onExecute, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun TimeOfDay(name: String, time: LocalTime, onChange: (LocalTime) -> Unit) {
    var timePickerState by remember { mutableStateOf<TimePickerState?>(null) }

    val userPrefers24HourTime = DateFormat.is24HourFormat(LocalContext.current)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name)
        rememberTimePickerState()
        val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        val formattedTime = time.format(formatter)
        StudioButton(
            formattedTime,
            onClick = {
                timePickerState = TimePickerState(
                    initialHour = time.hour,
                    initialMinute = time.minute,
                    is24Hour = userPrefers24HourTime,
                )
            },
        )

        timePickerState?.let { currentTimePickerState ->
            TimePickerDialog(
                onDismissRequest = { timePickerState = null },
                confirmButton = {
                    StudioButton(
                        stringResource(R.string.confirm),
                        onClick = {
                            onChange(LocalTime.of(currentTimePickerState.hour, currentTimePickerState.minute))
                            timePickerState = null
                        },
                        primary = true,
                    )
                },
                title = { Text(name) },
            ) {
                TimePicker(currentTimePickerState)
            }
        }
    }
}
