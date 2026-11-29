// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.devicesettings.Screen
import com.oppzippy.openscq30.ui.devicesettings.ScreenInfo
import com.oppzippy.openscq30.ui.devicesettings.composables.ReadOnlyEqualizer
import kotlin.math.pow
import kotlin.math.roundToInt

private enum class StudioPage(val label: String, val icon: Int) {
    Home("Home", R.drawable.earbuds_2_24px),
    Sound("Sound", R.drawable.equalizer_24px),
    Controls("Controls", R.drawable.radio_button_checked_24px),
    Device("Device", R.drawable.settings_24px),
}

/** A3947-only presentation. Every hardware write uses the existing setting callback. */
@Composable
fun LibertyDashboard(
    screens: List<ScreenInfo>,
    settings: List<Pair<String, Setting>>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
    onNavigation: (Screen) -> Unit,
) {
    val state = remember(settings) { settings.toMap() }
    val categories = remember(screens) {
        screens.mapNotNull { info ->
            (info.baseRoute as? Screen.SettingsCategory)?.let { it.categoryId to info }
        }.toMap()
    }
    var pageName by rememberSaveable { mutableStateOf(StudioPage.Home.name) }
    val page = StudioPage.valueOf(pageName)
    var controlSide by rememberSaveable { mutableStateOf("Left") }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val colorScheme = remember(dark) {
        if (dark) {
            darkColorScheme(
                primary = Color(0xFFB4E8D0),
                onPrimary = Color(0xFF10382B),
                background = Color.Black,
                surface = Color(0xFF111614),
                surfaceContainerLow = Color(0xFF141B18),
                surfaceContainer = Color(0xFF1D2622),
                onSurface = Color(0xFFE9F2ED),
                onSurfaceVariant = Color(0xFFA8BAB1),
                outlineVariant = Color(0xFF35433D),
                secondaryContainer = Color(0xFF294538),
                onSecondaryContainer = Color(0xFFC9F2DA),
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF20664B),
                onPrimary = Color.White,
                background = Color(0xFFF5F8F5),
                surface = Color(0xFFF5F8F5),
                surfaceContainerLow = Color.White,
                surfaceContainer = Color(0xFFE7EFE9),
                onSurface = Color(0xFF14251C),
                onSurfaceVariant = Color(0xFF4B6054),
                outlineVariant = Color(0xFFBCCDC2),
                secondaryContainer = Color(0xFFD1EBDD),
                onSecondaryContainer = Color(0xFF133C28),
            )
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        Column(Modifier.fillMaxSize().background(colorScheme.background)) {
            key(page) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 24.dp),
                ) {
                    if (state.isEmpty()) {
                        item {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                            Text("Waiting for device settings…", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    when (page) {
                        StudioPage.Home -> {
                            item { StudioHero(state) }
                            item {
                                NoisePanel(
                                    state = state,
                                    onWrite = { id, value -> setSettings(listOf(id to value)) },
                                    onDetails = categories["soundModes"]?.let { info ->
                                        { onNavigation(info.baseRoute) }
                                    },
                                )
                            }
                            if ("equalizer" in categories) {
                                item {
                                    StudioCard {
                                        SectionHeader("Sound profile") { pageName = StudioPage.Sound.name }
                                        EqSummary(state)
                                    }
                                }
                            }
                        }

                        StudioPage.Sound -> {
                            item { PageHeading("Sound", "Shape the way you listen.") }
                            item {
                                StudioCard {
                                    SectionHeader("Sound profile")
                                    EqSummary(state)
                                    PresetPicker(state["presetEqualizerProfile"]) { value ->
                                        setSettings(listOf("presetEqualizerProfile" to value.toValue()))
                                    }
                                    HorizontalDivider()
                                    HardwareEqEditor(
                                        setting = state["volumeAdjustments"] as? Setting.EqualizerSetting,
                                        onApply = { values ->
                                            setSettings(listOf("volumeAdjustments" to values.toValue()))
                                        },
                                    )
                                    categories["equalizer"]?.let { info ->
                                        TextButton(onClick = { onNavigation(info.baseRoute) }) {
                                            Text("All EQ presets and saved profiles")
                                        }
                                    }
                                }
                            }
                            item {
                                QuickControls(
                                    state,
                                    listOf("surroundSound", "gamingMode", "soundLeakCompensation"),
                                    onWrite = { id, value -> setSettings(listOf(id to value)) },
                                )
                            }
                        }

                        StudioPage.Controls -> {
                            item {
                                PageHeading("Controls", "Make every touch yours.")
                                SidePicker(controlSide) { controlSide = it }
                            }
                            items(listOf("Single", "Double", "Triple", "Long")) { press ->
                                val id = controlSide.lowercase() + press + "Press"
                                StudioCard {
                                    GestureChoice(
                                        title = if (press == "Long") "Press and hold" else "$press tap",
                                        setting = state[id],
                                        onChange = { value -> setSettings(listOf(id to value)) },
                                    )
                                }
                            }
                            categories["buttonConfiguration"]?.let { info ->
                                item {
                                    TextButton(onClick = { onNavigation(info.baseRoute) }) {
                                        Text("All gesture options and reset")
                                    }
                                }
                            }
                        }

                        StudioPage.Device -> {
                            item { PageHeading("Device", "Everything else, in one place.") }
                            item {
                                QuickControls(
                                    state,
                                    listOf("autoPlayPause", "touchLock", "touchTone", "wearingTone"),
                                    onWrite = { id, value -> setSettings(listOf(id to value)) },
                                )
                            }
                            item {
                                val ldac = state["ldac"] as? Setting.ToggleSetting
                                if (ldac != null) {
                                    StudioCard {
                                        SectionHeader("High-resolution audio")
                                        Text(if (ldac.value) "LDAC enabled on earbuds" else "LDAC disabled on earbuds")
                                        categories["general"]?.let { info ->
                                            TextButton(onClick = { onNavigation(info.baseRoute) }) {
                                                Text("Manage connectivity")
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Text("All device settings", style = MaterialTheme.typography.titleLarge)
                            }
                            items(screens) { screen ->
                                SettingsLink(screen) { onNavigation(screen.baseRoute) }
                            }
                        }
                    }
                }
            }
            NavigationBar(containerColor = colorScheme.surfaceContainer) {
                StudioPage.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = page == destination,
                        onClick = { pageName = destination.name },
                        icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                        label = { Text(destination.label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StudioHero(state: Map<String, Setting>) {
    StudioCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "YOUR EARBUDS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Liberty 4 NC",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.bluetooth_24px),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text("Connected", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        EarbudArtwork()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BatteryTile(
                "Left",
                state["batteryLevelLeft"],
                Modifier.weight(1f),
                charging = (state["isChargingLeft"] as? Setting.InformationSetting)?.value == "Yes",
            )
            BatteryTile(
                "Right",
                state["batteryLevelRight"],
                Modifier.weight(1f),
                charging = (state["isChargingRight"] as? Setting.InformationSetting)?.value == "Yes",
            )
            BatteryTile("Case", state["caseBatteryLevel"], Modifier.weight(1f))
        }
        val missingBattery = listOf("batteryLevelLeft", "batteryLevelRight", "caseBatteryLevel").any {
            batteryFraction((state[it] as? Setting.InformationSetting)?.value) == null
        }
        if (missingBattery) {
            Text(
                "— Battery not reported",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EarbudArtwork() {
    val accent = MaterialTheme.colorScheme.primary
    val body = MaterialTheme.colorScheme.surfaceContainer
    val edge = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.fillMaxWidth().height(118.dp)) {
        val scale = size.height / 132f
        val center = size.width / 2f
        for (side in listOf(-1f, 1f)) {
            val x = center + side * 46f * scale
            rotate(side * -18f, pivot = Offset(x, 58f * scale)) {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(edge, body)),
                    topLeft = Offset(x - 10f * scale, 48f * scale),
                    size = Size(20f * scale, 64f * scale),
                    cornerRadius = CornerRadius(10f * scale),
                )
                drawOval(
                    brush = Brush.linearGradient(listOf(edge, body, body)),
                    topLeft = Offset(x - 26f * scale, 14f * scale),
                    size = Size(52f * scale, 58f * scale),
                )
                drawOval(
                    color = body,
                    topLeft = Offset(x + side * 9f * scale - 12f * scale, 24f * scale),
                    size = Size(24f * scale, 30f * scale),
                )
                drawCircle(accent, 2.5f * scale, Offset(x, 93f * scale))
            }
        }
    }
}

@Composable
private fun NoisePanel(state: Map<String, Setting>, onWrite: (String, Value) -> Unit, onDetails: (() -> Unit)?) {
    val mode = state["ambientSoundMode"] as? Setting.SelectSetting
    if (mode == null && onDetails == null) return
    StudioCard {
        SectionHeader("Noise control", onDetails)
        mode?.let {
            AmbientModeSelector(it) { option -> onWrite("ambientSoundMode", option.toValue()) }
            if (it.value == "NoiseCanceling") {
                (state["noiseCancelingMode"] as? Setting.SelectSetting)?.let { anc ->
                    ChoiceChips(anc) { option -> onWrite("noiseCancelingMode", option.toValue()) }
                    if (anc.value == "Manual") {
                        (state["manualNoiseCanceling"] as? Setting.I32RangeSetting)?.let { range ->
                            IntensitySlider(range) { value -> onWrite("manualNoiseCanceling", value.toValue()) }
                        }
                    } else if (anc.value == "Transportation") {
                        (state["transportationMode"] as? Setting.SelectSetting)?.let { transport ->
                            Text("Travel mode", style = MaterialTheme.typography.labelLarge)
                            ChoiceChips(transport) { option -> onWrite("transportationMode", option.toValue()) }
                        }
                    } else if (anc.value == "Adaptive") {
                        (state["adaptiveNoiseCanceling"] as? Setting.InformationSetting)?.let { value ->
                            Text("Adaptive level: ${value.translatedValue}")
                        }
                        (state["environmentDetection"] as? Setting.ToggleSetting)?.let { detection ->
                            StudioToggle("environmentDetection", detection) { value ->
                                onWrite("environmentDetection", value.toValue())
                            }
                        }
                    }
                }
            }
            if (it.value == "Transparency") {
                (state["transparencyMode"] as? Setting.SelectSetting)?.let { transparency ->
                    ChoiceChips(transparency) { option -> onWrite("transparencyMode", option.toValue()) }
                }
            }
        }
        (state["windNoiseSuppression"] as? Setting.ToggleSetting)?.let {
            StudioToggle("windNoiseSuppression", it) { value -> onWrite("windNoiseSuppression", value.toValue()) }
        }
    }
}

@Composable
private fun EqSummary(state: Map<String, Setting>) {
    val preset = state["presetEqualizerProfile"] as? Setting.PresetEqualizerProfileSelect
    val custom = state["customEqualizerProfile"] as? Setting.ModifiableSelectSetting
    val eq = state["volumeAdjustments"] as? Setting.EqualizerSetting
    val index = preset?.let { it.select.options.indexOf(it.value) } ?: -1
    val label = preset?.select?.localizedOptions?.getOrNull(index) ?: custom?.value ?: "Custom equalizer"
    Text(label, style = MaterialTheme.typography.titleMedium)
    val presetValues = preset?.presets?.getOrNull(index)
    val meta = if (presetValues != null) preset?.equalizer else eq?.setting
    val values = presetValues ?: eq?.value
    if (meta != null && values != null && values.size > 1 && values.size == meta.bandHz.size && meta.max > meta.min) {
        ReadOnlyEqualizer(
            modifier = Modifier.fillMaxWidth().height(96.dp),
            color = MaterialTheme.colorScheme.primary,
            bands = meta.bandHz,
            values = values,
            minValue = meta.min,
            maxValue = meta.max,
            fractionDigits = meta.fractionDigits,
        )
    } else {
        Text("Equalizer data unavailable.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HardwareEqEditor(setting: Setting.EqualizerSetting?, onApply: (List<Short>) -> Unit) {
    if (setting == null || setting.readOnly || setting.value.size < 2) {
        Text("Custom EQ is unavailable. Connect both earbuds to edit.")
        return
    }
    val meta = setting.setting
    if (meta.bandHz.size != setting.value.size || meta.max <= meta.min) return
    var draft by remember(setting) { mutableStateOf(setting.value) }
    val changed = draft != setting.value
    val divisor = 10f.pow(meta.fractionDigits.toInt())
    var selected by remember(setting) { mutableIntStateOf(0) }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("Custom curve", style = MaterialTheme.typography.titleMedium)
        if (changed) Text("Unsaved", color = MaterialTheme.colorScheme.primary)
    }
    Text(
        "Drag a point to adjust gain, or choose a band below.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    EditableEqGraph(
        values = draft,
        min = meta.min,
        max = meta.max,
        selected = selected,
        onSelect = { selected = it },
        onEdit = { band, gain ->
            selected = band
            if (draft[band] != gain) {
                draft = draft.mapIndexed { index, old -> if (index == band) gain else old }
            }
        },
    )
    val groups = remember(meta.bandHz) { meta.bandHz.withIndex().toList().chunked(4) }
    groups.forEach { group ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            group.forEach { (index, hz) ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    selected = selected == index,
                    onClick = { selected = index },
                    label = { Text(if (hz < 1000u) "$hz" else "${hz.toFloat() / 1000f}k") },
                )
            }
        }
    }
    Text("${meta.bandHz[selected]} Hz · ${draft[selected] / divisor} dB")
    Slider(
        value = draft[selected].toFloat(),
        onValueChange = { value ->
            draft = draft.mapIndexed { index, old ->
                if (index == selected) value.roundToInt().toShort() else old
            }
        },
        valueRange = meta.min.toFloat()..meta.max.toFloat(),
        steps = (meta.max - meta.min - 1).coerceAtLeast(0),
    )
    Text(
        "Applying custom EQ may turn off HearID. Changes are sent only when you apply.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { draft = setting.value },
            enabled = changed,
            modifier = Modifier.weight(1f),
        ) { Text("Discard") }
        Button(
            onClick = { onApply(draft) },
            enabled = changed,
            modifier = Modifier.weight(1f),
        ) { Text("Apply EQ") }
    }
}

@Composable
private fun QuickControls(state: Map<String, Setting>, ids: List<String>, onWrite: (String, Value) -> Unit) {
    val controls = ids.mapNotNull { id -> (state[id] as? Setting.ToggleSetting)?.let { id to it } }
    if (controls.isEmpty()) return
    StudioCard {
        SectionHeader("Quick controls")
        controls.forEach { (id, setting) ->
            StudioToggle(id, setting) { value -> onWrite(id, value.toValue()) }
        }
    }
}

@Composable
private fun SettingsLink(screen: ScreenInfo, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(painterResource(screen.icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(screen.name.translated(), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text("›", style = MaterialTheme.typography.headlineSmall)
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
private fun BatteryTile(label: String, setting: Setting?, modifier: Modifier, charging: Boolean = false) {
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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    information?.translatedValue?.takeIf { fraction != null } ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (charging) {
                    Icon(
                        painterResource(R.drawable.bolt_24px),
                        contentDescription = "Charging",
                        modifier = Modifier.size(14.dp),
                        tint = accent,
                    )
                }
            }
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
