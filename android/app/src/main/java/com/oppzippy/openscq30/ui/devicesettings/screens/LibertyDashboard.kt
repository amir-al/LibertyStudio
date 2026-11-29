// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.devicesettings.Screen
import com.oppzippy.openscq30.ui.devicesettings.ScreenInfo
import com.oppzippy.openscq30.ui.devicesettings.composables.ReadOnlyEqualizer
import kotlin.math.roundToInt

/** A3947-first presentation. No transport, persistence, or synthetic device state. */
@Composable
fun LibertyDashboard(
    screens: List<ScreenInfo>,
    settings: List<Pair<String, Setting>>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
    onNavigation: (Screen) -> Unit,
) {
    val state = settings.toMap()
    val categories = screens.mapNotNull { info ->
        (info.baseRoute as? Screen.SettingsCategory)?.let { it.categoryId to info }
    }.toMap()
    fun navigate(id: String) {
        categories[id]?.let { onNavigation(it.baseRoute) }
    }

    fun write(id: String, value: Value) {
        setSettings(listOf(id to value))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(8.dp, 12.dp, 8.dp, 24.dp),
    ) {
        item {
            StudioCard {
                Text(
                    "LIBERTY STUDIO  /  A3947",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Sound, refined.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Liberty 4 NC · Connected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BatteryTile("Left", state["batteryLevelLeft"], Modifier.weight(1f))
                    BatteryTile("Right", state["batteryLevelRight"], Modifier.weight(1f))
                    BatteryTile("Case", state["caseBatteryLevel"], Modifier.weight(1f))
                }
                Text(
                    "Battery levels reflect the earbuds’ reported resolution. — means unavailable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (state.isEmpty()) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                    Text("Waiting for device settings…")
                }
            }
        }
        val mode = state["ambientSoundMode"] as? Setting.SelectSetting
        if (mode != null || "soundModes" in categories) {
            item {
                StudioCard {
                    SectionHeader(
                        "Noise control",
                        if ("soundModes" in categories) ({ navigate("soundModes") }) else null,
                    )
                    mode?.let { modeSetting ->
                        ChoiceChips(modeSetting) { write("ambientSoundMode", it.toValue()) }
                        if (modeSetting.value == "NoiseCanceling") {
                            (state["noiseCancelingMode"] as? Setting.SelectSetting)?.let { anc ->
                                Text(
                                    translateSettingId("noiseCancelingMode"),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                ChoiceChips(anc) { write("noiseCancelingMode", it.toValue()) }
                                if (anc.value == "Manual") {
                                    (state["manualNoiseCanceling"] as? Setting.I32RangeSetting)?.let { range ->
                                        IntensitySlider(range) { write("manualNoiseCanceling", it.toValue()) }
                                    }
                                } else {
                                    (state["adaptiveNoiseCanceling"] as? Setting.InformationSetting)?.let {
                                        Text("Adaptive level: ${it.translatedValue}")
                                    }
                                }
                            }
                        }
                        if (modeSetting.value == "Transparency") {
                            (state["transparencyMode"] as? Setting.SelectSetting)?.let { transparency ->
                                Text(
                                    translateSettingId("transparencyMode"),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                ChoiceChips(transparency) { write("transparencyMode", it.toValue()) }
                            }
                        }
                    }
                    (state["windNoiseSuppression"] as? Setting.ToggleSetting)?.let {
                        StudioToggle("windNoiseSuppression", it) { value ->
                            write("windNoiseSuppression", value.toValue())
                        }
                    }
                }
            }
        }
        if ("equalizer" in categories) {
            item {
                StudioCard {
                    SectionHeader("Sound profile") { navigate("equalizer") }
                    val eq = state["volumeAdjustments"] as? Setting.EqualizerSetting
                    val preset = state["presetEqualizerProfile"] as? Setting.PresetEqualizerProfileSelect
                    val custom = state["customEqualizerProfile"] as? Setting.ModifiableSelectSetting
                    val presetIndex = preset?.let { it.select.options.indexOf(it.value) } ?: -1
                    val activePreset = preset?.select?.localizedOptions?.getOrNull(presetIndex)
                    Text(
                        activePreset ?: custom?.value ?: "Custom equalizer",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val presetValues = preset?.presets?.getOrNull(presetIndex)
                    val metadata = if (presetValues != null) preset?.equalizer else eq?.setting
                    val values = presetValues ?: eq?.value
                    if (metadata != null &&
                        values != null &&
                        values.size > 1 &&
                        values.size == metadata.bandHz.size &&
                        metadata.max > metadata.min
                    ) {
                        ReadOnlyEqualizer(
                            modifier = Modifier.fillMaxWidth().height(104.dp),
                            color = MaterialTheme.colorScheme.primary,
                            bands = metadata.bandHz,
                            values = values,
                            minValue = metadata.min,
                            maxValue = metadata.max,
                            fractionDigits = metadata.fractionDigits,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${metadata.bandHz.first()} Hz", style = MaterialTheme.typography.labelSmall)
                            Text("${metadata.bandHz.last()} Hz", style = MaterialTheme.typography.labelSmall)
                        }
                    } else {
                        Text(
                            "Equalizer data unavailable. Connect both earbuds to edit.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { navigate("equalizer") }) { Text("Open equalizer") }
                }
            }
        }
        val switches = listOf("ldac", "gamingMode", "autoPlayPause", "surroundSound", "touchLock")
            .mapNotNull { id -> (state[id] as? Setting.ToggleSetting)?.let { id to it } }
        if (switches.isNotEmpty()) {
            item {
                StudioCard {
                    SectionHeader(
                        "Quick controls",
                        if ("general" in categories) ({ navigate("general") }) else null,
                    )
                    switches.forEach { (id, setting) ->
                        if (id == "ldac") {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(translateSettingId(id))
                                    Text(
                                        if (setting.value) "Enabled on earbuds" else "Disabled on earbuds",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                if ("general" in categories) {
                                    TextButton(onClick = { navigate("general") }) { Text("Manage") }
                                }
                            }
                        } else {
                            StudioToggle(id, setting) { value -> write(id, value.toValue()) }
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Explore device settings",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        val prioritized = listOf(
            "buttonConfiguration",
            "soundModes",
            "equalizer",
            "general",
            "dualConnections",
            "limitHighVolume",
        )
        val ordered = screens.sortedBy {
            val index = prioritized.indexOf((it.baseRoute as? Screen.SettingsCategory)?.categoryId)
            if (index < 0) Int.MAX_VALUE else index
        }
        items(ordered) { screen ->
            Card(
                onClick = { onNavigation(screen.baseRoute) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        painterResource(screen.icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(screen.name.translated(), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "›",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioCard(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        if (action != null) TextButton(onClick = action) { Text("Details") }
    }
}

internal fun batteryFraction(raw: String?): Float? {
    val parts = raw?.split('/') ?: return null
    if (parts.size != 2) return null
    val level = parts[0].toFloatOrNull() ?: return null
    val max = parts[1].toFloatOrNull() ?: return null
    return if (level.isFinite() && max.isFinite() && max > 0 && level in 0f..max) level / max else null
}

@Composable
private fun BatteryTile(label: String, setting: Setting?, modifier: Modifier) {
    val information = setting as? Setting.InformationSetting
    val fraction = batteryFraction(information?.value)
    val track = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(70.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(track, radius = size.minDimension / 2 - 3.dp.toPx(), style = Stroke(5.dp.toPx()))
                if (fraction != null) {
                    drawArc(
                        accent,
                        -90f,
                        360f * fraction,
                        false,
                        topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                        size = Size(size.width - 6.dp.toPx(), size.height - 6.dp.toPx()),
                        style = Stroke(5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
            Text(
                information?.translatedValue?.takeIf { fraction != null } ?: "—",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ChoiceChips(setting: Setting.SelectSetting, onSelect: (String) -> Unit) {
    val choices = setting.setting.options.zip(setting.setting.localizedOptions)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        choices.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { (value, label) ->
                    FilterChip(
                        modifier = Modifier.weight(1f),
                        selected = value == setting.value,
                        onClick = { if (value != setting.value) onSelect(value) },
                        label = { Text(label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun IntensitySlider(setting: Setting.I32RangeSetting, onChange: (Int) -> Unit) {
    val range = setting.setting
    if (range.end <= range.start || range.step <= 0) return
    var draft by remember(setting.value, range) { mutableFloatStateOf(setting.value.toFloat()) }
    var dragging by remember(setting.value, range) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Manual intensity")
        Text("${draft.roundToInt()} / ${range.end}")
    }
    Slider(
        value = draft.coerceIn(range.start.toFloat(), range.end.toFloat()),
        valueRange = range.start.toFloat()..range.end.toFloat(),
        steps = ((range.end - range.start) / range.step - 1).coerceAtLeast(0),
        onValueChange = {
            draft = it
            dragging = true
        },
        onValueChangeFinished = {
            if (dragging) {
                val next = (range.start + ((draft - range.start) / range.step).roundToInt() * range.step)
                    .coerceIn(range.start, range.end)
                if (next != setting.value) onChange(next)
                draft = setting.value.toFloat()
                dragging = false
            }
        },
    )
}

@Composable
private fun StudioToggle(id: String, setting: Setting.ToggleSetting, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val label = translateSettingId(id)
        Text(label, Modifier.weight(1f))
        Switch(
            checked = setting.value,
            onCheckedChange = onChange,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}
