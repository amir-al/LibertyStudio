// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.QuickPreset
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.Value
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.devicesettings.Screen
import com.oppzippy.openscq30.ui.devicesettings.ScreenInfo
import com.oppzippy.openscq30.ui.devicesettings.composables.ReadOnlyEqualizer
import com.oppzippy.openscq30.ui.theme.LibertyArtwork
import com.oppzippy.openscq30.ui.theme.StudioAlertDialog
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.theme.StudioSegmented
import com.oppzippy.openscq30.ui.theme.StudioSlider
import com.oppzippy.openscq30.ui.theme.StudioStepBar
import com.oppzippy.openscq30.ui.theme.StudioSwitchRow
import kotlin.math.pow
import kotlin.math.roundToInt

private enum class StudioPage(val label: String, val icon: Int) {
    Home("Home", R.drawable.earbuds_2_24px),
    Sound("Sound", R.drawable.equalizer_24px),
    Controls("Controls", R.drawable.view_agenda_24px),
    Device("Device", R.drawable.settings_24px),
}

/** A3947-only presentation. Every hardware write uses the existing setting callback. */
@Composable
fun LibertyDashboard(
    screens: List<ScreenInfo>,
    settings: List<Pair<String, Setting>>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
    onNavigation: (Screen) -> Unit,
    demoSession: Boolean? = null,
    quickPresets: List<QuickPreset> = emptyList(),
    onActivatePreset: (String) -> Unit = {},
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
    val colorScheme = MaterialTheme.colorScheme
    val pageState = rememberSaveableStateHolder()
    val eqSetting = state["volumeAdjustments"] as? Setting.EqualizerSetting
    var eqDraft by remember(eqSetting) { mutableStateOf(eqSetting?.value.orEmpty()) }
    var selectedBand by remember(eqSetting) { mutableIntStateOf(0) }
    var showAdvanced by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(colorScheme.background)) {
        pageState.SaveableStateProvider(page.name) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("studioPage"),
                state = rememberLazyListState(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
            ) {
                if (state.isEmpty()) {
                    item {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("Waiting for device settings…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                when (page) {
                    StudioPage.Home -> {
                        item { StudioHero(state, demoSession) }
                        item {
                            NoisePanel(
                                state = state,
                                onWrite = { id, value -> setSettings(listOf(id to value)) },
                                onDetails = null,
                            )
                        }
                        item {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                GraphiteShortcut(
                                    title = "Equalizer",
                                    subtitle = currentEqLabel(state),
                                    icon = R.drawable.equalizer_24px,
                                    modifier = Modifier.weight(1f),
                                ) { pageName = StudioPage.Sound.name }
                                GraphiteShortcut(
                                    title = "Touch controls",
                                    subtitle = "Left & right",
                                    icon = R.drawable.earbuds_2_24px,
                                    modifier = Modifier.weight(1f),
                                ) { pageName = StudioPage.Controls.name }
                            }
                        }
                        item {
                            StudioCard(spacing = 8.dp) {
                                SectionHeader("Quick presets") { onNavigation(Screen.QuickPresets) }
                                if (quickPresets.isEmpty()) {
                                    Text(
                                        "Save a listening setup for one-tap recall.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    quickPresets.take(3).forEach { preset ->
                                        StudioButton(
                                            preset.name,
                                            { onActivatePreset(preset.name) },
                                            Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    StudioPage.Sound -> {
                        item { PageHeading("Sound", "Shape the way Liberty 4 NC sounds.") }
                        item {
                            StudioCard {
                                SectionHeader("Sound profile")
                                val dirty = eqSetting != null && eqDraft != eqSetting.value
                                PresetPicker(state["presetEqualizerProfile"], enabled = !dirty) { value ->
                                    setSettings(listOf("presetEqualizerProfile" to value.toValue()))
                                }
                                HorizontalDivider()
                                HardwareEqEditor(
                                    setting = eqSetting,
                                    draft = eqDraft,
                                    selected = selectedBand,
                                    onDraftChange = { eqDraft = it },
                                    onBandChange = { selectedBand = it },
                                    onApply = { values ->
                                        setSettings(listOf("volumeAdjustments" to values.toValue()))
                                    },
                                )
                                val profile = state["customEqualizerProfile"]
                                if (profile is Setting.ModifiableSelectSetting) {
                                    HorizontalDivider()
                                    if (dirty) {
                                        Text(
                                            "Apply or discard your curve before managing saved profiles.",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    } else {
                                        StudioSettingRow("customEqualizerProfile", profile) { id, value ->
                                            setSettings(listOf(id to value))
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SettingGroup(
                                "Audio features",
                                state,
                                listOf("ldac", "surroundSound", "gamingMode", "soundLeakCompensation"),
                                setSettings,
                            )
                        }
                        item {
                            StudioCard(spacing = 2.dp) {
                                categories["equalizerImportExport"]?.let { info ->
                                    SettingsLink(info) { onNavigation(info.baseRoute) }
                                    HorizontalDivider()
                                }
                                SettingsLink(Screen.MigrateLegacyEqualizerProfiles.screenInfo) {
                                    onNavigation(Screen.MigrateLegacyEqualizerProfiles)
                                }
                            }
                        }
                    }

                    StudioPage.Controls -> {
                        item {
                            PageHeading("Touch controls", "Choose an earbud, then assign each gesture.")
                            SidePicker(controlSide) { controlSide = it }
                        }
                        item {
                            StudioCard(spacing = 4.dp) {
                                listOf("Single", "Double", "Triple", "Long").forEachIndexed { index, press ->
                                    if (index > 0) HorizontalDivider()
                                    val id = controlSide.lowercase() + press + "Press"
                                    key(id) {
                                        GestureChoice(
                                            title = if (press == "Long") "Press and hold" else "$press tap",
                                            setting = state[id],
                                            onChange = { value -> setSettings(listOf(id to value)) },
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            SettingGroup(
                                "Noise mode cycle",
                                state,
                                listOf("normalModeInCycle", "transparencyModeInCycle", "noiseCancelingModeInCycle"),
                                setSettings,
                            )
                        }
                        item {
                            SettingGroup(
                                "Touch preferences",
                                state,
                                listOf("touchLock", "touchTone"),
                                setSettings,
                            )
                        }
                        if (state["resetButtonsToDefault"] is Setting.Action) {
                            item {
                                var confirmReset by rememberSaveable { mutableStateOf(false) }
                                StudioButton(
                                    text = "Reset gestures",
                                    onClick = { confirmReset = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    destructive = true,
                                )
                                if (confirmReset) {
                                    StudioAlertDialog(
                                        onDismissRequest = { confirmReset = false },
                                        title = { Text("Reset gestures?") },
                                        text = { Text("Restore the earbuds' default button configuration.") },
                                        confirmButton = {
                                            StudioButton(
                                                "Reset",
                                                onClick = {
                                                    confirmReset = false
                                                    setSettings(listOf("resetButtonsToDefault" to true.toValue()))
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                destructive = true,
                                            )
                                        },
                                        dismissButton = {
                                            StudioButton(
                                                stringResource(R.string.cancel),
                                                { confirmReset = false },
                                                Modifier.fillMaxWidth(),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }

                    StudioPage.Device -> {
                        item { PageHeading("Device", "Fit, power, protection and diagnostics.") }
                        item {
                            SettingGroup(
                                "Wear and power",
                                state,
                                listOf("autoPlayPause", "wearingTone", "lowBatteryPrompt", "autoPowerOff"),
                                setSettings,
                            )
                        }
                        item {
                            SettingGroup(
                                "Volume protection",
                                state,
                                listOf("limitHighVolume", "limitHighVolumeDbLimit", "limitHighVolumeRefreshRate"),
                                setSettings,
                            )
                        }
                        item {
                            StudioCard(spacing = 2.dp) {
                                categories["deviceInformation"]?.let { info ->
                                    SettingsLink(info) { onNavigation(info.baseRoute) }
                                    HorizontalDivider()
                                }
                                SettingsLink(Screen.StatusNotification.screenInfo) {
                                    onNavigation(Screen.StatusNotification)
                                }
                            }
                        }
                        item {
                            StudioButton(
                                text = if (showAdvanced) "Hide all settings" else "Advanced / all settings",
                                onClick = { showAdvanced = !showAdvanced },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (showAdvanced) {
                            item {
                                StudioCard(spacing = 2.dp) {
                                    screens.forEachIndexed { index, screen ->
                                        if (index > 0) HorizontalDivider()
                                        SettingsLink(screen) { onNavigation(screen.baseRoute) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        GraphiteBottomBar(page) { pageName = it.name }
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String? = null) {
    Column(
        Modifier.padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun GraphiteBottomBar(selected: StudioPage, onSelect: (StudioPage) -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(color = c.background) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(c.surfaceContainerHigh)
                .padding(5.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            StudioPage.entries.forEach { page ->
                val on = page == selected
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (on) c.primary else androidx.compose.ui.graphics.Color.Transparent)
                        .testTag("studioTab:${page.label}")
                        .selectable(selected = on, role = Role.Tab) { if (!on) onSelect(page) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val tint = if (on) {
                        com.oppzippy.openscq30.ui.theme.studioPrimaryInk(c.primary, c.onPrimary)
                    } else {
                        c.onSurfaceVariant
                    }
                    Icon(painterResource(page.icon), null, Modifier.size(20.dp), tint = tint)
                    Text(page.label, style = MaterialTheme.typography.labelSmall, color = tint)
                }
            }
        }
    }
}

@Composable
private fun GraphiteShortcut(
    title: String,
    subtitle: String,
    icon: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier.clip(MaterialTheme.shapes.large)
            .background(c.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), null, Modifier.size(24.dp), tint = c.onSurface)
            Text("↗", style = MaterialTheme.typography.titleLarge, color = c.onSurfaceVariant)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1)
        }
    }
}

private fun currentEqLabel(state: Map<String, Setting>): String {
    val preset = state["presetEqualizerProfile"] as? Setting.PresetEqualizerProfileSelect
    val custom = state["customEqualizerProfile"] as? Setting.ModifiableSelectSetting
    val index = preset?.select?.options?.indexOf(preset.value) ?: -1
    return preset?.select?.localizedOptions?.getOrNull(index) ?: custom?.value ?: "Custom"
}

@Composable
private fun StudioHero(state: Map<String, Setting>, demoSession: Boolean?) {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(c.surfaceContainerLow)
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("LIBERTY / STUDIO", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                Text("Liberty 4 NC", style = MaterialTheme.typography.headlineLarge)
                Text("A3947", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            Box(
                Modifier.clip(CircleShape).background(c.surfaceContainerHighest)
                    .padding(horizontal = 13.dp, vertical = 8.dp),
            ) {
                Text(
                    when (demoSession) {
                        true -> "Demo mode"
                        false -> "Connected"
                        null -> "Session"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurface,
                )
            }
        }
        LibertyArtwork(Modifier.fillMaxWidth().height(154.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BatteryTile(
                "L",
                state["batteryLevelLeft"],
                Modifier.weight(1f),
                charging = (state["isChargingLeft"] as? Setting.InformationSetting)?.value == "Yes",
            )
            BatteryTile("Case", state["caseBatteryLevel"], Modifier.weight(1f))
            BatteryTile(
                "R",
                state["batteryLevelRight"],
                Modifier.weight(1f),
                charging = (state["isChargingRight"] as? Setting.InformationSetting)?.value == "Yes",
            )
        }
        val missingBattery = listOf("batteryLevelLeft", "batteryLevelRight", "caseBatteryLevel").any {
            batteryFraction((state[it] as? Setting.InformationSetting)?.value) == null
        }
        if (missingBattery) {
            Text(
                "Battery telemetry unavailable",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
            )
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
            val (modeTitle, modeSubtitle) = when (it.value) {
                "NoiseCanceling" -> "Noise cancellation" to "Reduce outside sound."
                "Transparency" -> "Aware" to "Let the world back in."
                "Normal" -> "Off" to "No active noise processing."
                else -> "Noise control" to "Choose how much of your surroundings you hear."
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(modeTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    modeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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
private fun HardwareEqEditor(
    setting: Setting.EqualizerSetting?,
    draft: List<Short>,
    selected: Int,
    onDraftChange: (List<Short>) -> Unit,
    onBandChange: (Int) -> Unit,
    onApply: (List<Short>) -> Unit,
) {
    if (setting == null || setting.readOnly || setting.value.size < 2) {
        Text("Custom EQ is unavailable. Connect both earbuds to edit.")
        return
    }
    val meta = setting.setting
    if (meta.bandHz.size != setting.value.size || meta.max <= meta.min) return
    if (draft.size != meta.bandHz.size || selected !in draft.indices) return
    val changed = draft != setting.value
    val divisor = 10f.pow(meta.fractionDigits.toInt())
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("Custom curve", style = MaterialTheme.typography.titleMedium)
        if (changed) Text("Unsaved", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Text(
        "Choose a frequency band, then adjust its gain.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(Modifier.height(100.dp).width(50.dp)) {
            Text(
                "${meta.max / divisor}",
                Modifier.align(Alignment.TopEnd),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
            if (meta.min < 0 && meta.max > 0) {
                val zero = meta.max.toFloat() / (meta.max - meta.min)
                Text(
                    "0",
                    Modifier.align(Alignment.TopEnd).offset(y = (maxHeight - 16.dp) * zero),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                "${meta.min / divisor}",
                Modifier.align(Alignment.BottomEnd),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
        ReadOnlyEqualizer(
            modifier = Modifier.weight(1f).height(100.dp),
            color = MaterialTheme.colorScheme.primary,
            bands = meta.bandHz,
            values = draft,
            minValue = meta.min,
            maxValue = meta.max,
            fractionDigits = meta.fractionDigits,
            selectedBand = selected,
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${meta.bandHz.first()} Hz", style = MaterialTheme.typography.labelSmall)
        Text("Gain (dB)", style = MaterialTheme.typography.labelSmall)
        Text("${meta.bandHz.last()} Hz", style = MaterialTheme.typography.labelSmall)
    }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        meta.bandHz.indices.forEach { index ->
            val isSelected = index == selected
            val hz = meta.bandHz[index]
            Box(
                Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { if (!isSelected) onBandChange(index) },
                    )
                    .padding(horizontal = 15.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (hz < 1000u) "$hz" else "${hz.toFloat() / 1000f}k",
                    color = if (isSelected) {
                        com.oppzippy.openscq30.ui.theme.studioPrimaryInk(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${meta.bandHz[selected]} Hz")
        Text(
            "${draft[selected] / divisor} dB",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
        )
    }
    fun setGain(value: Int) {
        val next = value.coerceIn(meta.min.toInt(), meta.max.toInt()).toShort()
        if (next != draft[selected]) {
            onDraftChange(draft.mapIndexed { index, old -> if (index == selected) next else old })
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        StudioButton(
            "−",
            { setGain(draft[selected].toInt() - 1) },
            enabled = draft[selected] > meta.min,
        )
        StudioSlider(
            modifier = Modifier.weight(1f).testTag("studioEqGain"),
            value = draft[selected].toFloat(),
            onValueChange = { setGain(it.roundToInt()) },
            valueRange = meta.min.toFloat()..meta.max.toFloat(),
            steps = (meta.max - meta.min - 1).coerceAtLeast(0),
            origin = 0f,
        )
        StudioButton(
            "+",
            { setGain(draft[selected].toInt() + 1) },
            enabled = draft[selected] < meta.max,
        )
    }
    if (meta.min <= 0 && meta.max >= 0) {
        StudioButton(
            "Reset curve",
            { onDraftChange(List(draft.size) { 0.toShort() }) },
            modifier = Modifier.fillMaxWidth(),
            enabled = draft.any { it != 0.toShort() },
        )
    }
    Text(
        "Applying custom EQ may turn off HearID. Changes are sent only when you apply.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudioButton(
            text = "Discard",
            onClick = { onDraftChange(setting.value) },
            enabled = changed,
            modifier = Modifier.weight(1f),
        )
        StudioButton(
            text = "Apply EQ",
            onClick = { onApply(draft) },
            enabled = changed,
            modifier = Modifier.weight(1f),
            primary = true,
        )
    }
}

@Composable
private fun SettingGroup(
    title: String,
    state: Map<String, Setting>,
    ids: List<String>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
) {
    val controls = ids.mapNotNull { id -> state[id]?.let { id to it } }
    if (controls.isEmpty()) return
    StudioCard(spacing = 4.dp) {
        SectionHeader(title)
        if (ids.contains("limitHighVolume") && (state["limitHighVolume"] as? Setting.ToggleSetting)?.value == false) {
            Text(
                "Protection is off. Changes below configure the limit but do not enable it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        controls.forEachIndexed { index, (id, setting) ->
            key(id) {
                if (index > 0) HorizontalDivider()
                StudioSettingRow(id, setting) { settingId, value ->
                    setSettings(listOf(settingId to value))
                }
            }
        }
    }
}

@Composable
private fun SettingsLink(screen: ScreenInfo, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 54.dp)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painterResource(screen.icon), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        Text(screen.name.translated(), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StudioCard(spacing: Dp = 14.dp, content: @Composable () -> Unit) {
    StudioPanel(spacing = spacing) { content() }
}

@Composable
private fun SectionHeader(title: String, action: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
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
    val raw = (setting as? Setting.InformationSetting)?.value
    val fraction = remember(raw) { batteryFraction(raw) }
    val c = MaterialTheme.colorScheme
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(c.surfaceContainerHigh)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
            if (charging) {
                Icon(
                    painterResource(R.drawable.bolt_24px),
                    contentDescription = "Charging",
                    modifier = Modifier.size(14.dp),
                    tint = c.onSurface,
                )
            }
        }
        Text(
            if (fraction != null) raw ?: "—" else "—",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        StudioStepBar(fraction?.let { (it * 5).roundToInt() }, 5)
    }
}

@Composable
private fun ChoiceChips(setting: Setting.SelectSetting, onSelect: (String) -> Unit) {
    val choices = remember(setting.setting) { setting.setting.options.zip(setting.setting.localizedOptions) }
    if (choices.size <= 4) {
        StudioSegmented(
            options = choices,
            selected = choices.firstOrNull { it.first == setting.value },
            label = { if (it.first == "Transportation") "Travel" else it.second },
            onSelect = { onSelect(it.first) },
        )
    } else {
        choices.chunked(3).forEach { group ->
            StudioSegmented(
                options = group,
                selected = group.firstOrNull { it.first == setting.value },
                label = { if (it.first == "Transportation") "Travel" else it.second },
                onSelect = { onSelect(it.first) },
            )
        }
    }
}

@Composable
private fun IntensitySlider(setting: Setting.I32RangeSetting, onChange: (Int) -> Unit) {
    val range = setting.setting
    if (range.end <= range.start || range.step <= 0) return
    if (range.start == 1 && range.end == 5 && range.step == 1) {
        Text("Manual intensity", style = MaterialTheme.typography.labelLarge)
        if (setting.value !in 1..5) {
            Text("No valid level reported", style = MaterialTheme.typography.bodySmall)
        }
        StudioSegmented((1..5).toList(), setting.value, { it.toString() }, onChange)
        return
    }
    var draft by remember(setting.value, range) { mutableFloatStateOf(setting.value.toFloat()) }
    var dragging by remember(setting.value, range) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Manual intensity")
        Text("${draft.roundToInt()} / ${range.end}")
    }
    StudioSlider(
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
    StudioSwitchRow(translateSettingId(id), setting.value, onChange)
}
