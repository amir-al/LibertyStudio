// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.wrapper.Equalizer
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
import com.oppzippy.openscq30.ui.theme.StudioTabBar
import com.oppzippy.openscq30.ui.theme.studioPrimaryInk
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

private enum class StudioPage(val label: String, val icon: Int) {
    Home("Home", R.drawable.earbuds_2_24px),
    Sound("Sound", R.drawable.equalizer_24px),
    Controls("Controls", R.drawable.view_agenda_24px),
    Device("Device", R.drawable.settings_24px),
}

private val gestures = listOf("Single", "Double", "Triple", "Long")
private val audioFeatures = listOf("ldac", "surroundSound", "gamingMode", "soundLeakCompensation")
private val noiseModeCycle = listOf("normalModeInCycle", "transparencyModeInCycle", "noiseCancelingModeInCycle")
private val touchPreferences = listOf("touchLock", "touchTone")
private val wearAndPower = listOf("autoPlayPause", "wearingTone", "lowBatteryPrompt", "autoPowerOff")
private val volumeProtection = listOf("limitHighVolume", "limitHighVolumeDbLimit", "limitHighVolumeRefreshRate")
private val resetGesturesAction = Setting.Action()
private val dashboardSettingIds = buildList {
    addAll(
        listOf(
            "batteryLevelLeft", "batteryLevelRight", "caseBatteryLevel", "isChargingLeft", "isChargingRight",
            "ambientSoundMode", "noiseCancelingMode", "transparencyMode", "manualNoiseCanceling", "transportationMode",
            "adaptiveNoiseCanceling", "environmentDetection", "windNoiseSuppression",
            "volumeAdjustments", "presetEqualizerProfile", "customEqualizerProfile", "resetButtonsToDefault",
        ),
    )
    listOf("left", "right").forEach { side -> gestures.forEach { add("$side${it}Press") } }
    addAll(audioFeatures)
    addAll(noiseModeCycle)
    addAll(touchPreferences)
    addAll(wearAndPower)
    addAll(volumeProtection)
}

internal fun Flow<Int>.observeLibertySettings(readSetting: (String) -> Setting?): Flow<Map<String, Setting>> = map {
    try {
        buildMap(dashboardSettingIds.size) {
            dashboardSettingIds.forEach { id ->
                val setting = readSetting(id)
                // Action settings are stateless and decoded with a new identity on every read.
                if (setting != null) put(id, if (setting is Setting.Action) resetGesturesAction else setting)
            }
        }
    } catch (_: IllegalStateException) {
        // The currently observed device may close while a snapshot is being read.
        emptyMap()
    }
}.distinctUntilChanged().flowOn(Dispatchers.Default)

/** A3947-only presentation. Every hardware write uses the existing setting callback. */
@Composable
fun LibertyDashboard(
    screens: List<ScreenInfo>,
    settings: Map<String, Setting>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
    onNavigation: (Screen) -> Unit,
    demoSession: Boolean? = null,
    quickPresets: List<QuickPreset> = emptyList(),
    onActivatePreset: (String) -> Unit = {},
) {
    val state = settings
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
    val eqSetting = (state["volumeAdjustments"] as? Setting.EqualizerSetting)?.takeIf {
        !it.readOnly && it.value.size >= 2 && it.setting.bandHz.size == it.value.size && it.setting.max > it.setting.min
    }
    // Include the device curve in the saved state key so Back cannot restore a draft over a changed curve.
    val eqDraft = key(eqSetting) { rememberSaveable { mutableStateOf<ShortArray?>(null) } }
    val selectedBand = key(eqSetting?.setting) { rememberSaveable { mutableIntStateOf(0) } }
    val hasEqEdits = remember(eqDraft) { derivedStateOf { eqDraft.value != null } }
    Column(Modifier.fillMaxSize().background(colorScheme.background)) {
        pageState.SaveableStateProvider(page.name) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("studioPage"),
                state = rememberLazyListState(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
            ) {
                when (page) {
                    StudioPage.Home -> {
                        item(key = "product") { StudioHero(state, demoSession) }
                        item(key = "listening") {
                            NoisePanel(
                                state = state,
                                onWrite = { id, value -> setSettings(listOf(id to value)) },
                            )
                        }
                        item(key = "shortcuts") {
                            Row(
                                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                GraphiteShortcut(
                                    title = "Equalizer",
                                    subtitle = currentEqLabel(state),
                                    icon = R.drawable.equalizer_24px,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                ) { pageName = StudioPage.Sound.name }
                                GraphiteShortcut(
                                    title = "Touch controls",
                                    subtitle = "Left & right",
                                    icon = R.drawable.earbuds_2_24px,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                ) { pageName = StudioPage.Controls.name }
                            }
                        }
                        item(key = "presets") {
                            StudioCard(spacing = 8.dp) {
                                SectionHeader(
                                    "Quick presets",
                                    if (quickPresets.isEmpty()) "Set up" else "Manage",
                                ) { onNavigation(Screen.QuickPresets) }
                                if (quickPresets.isEmpty()) {
                                    Text(
                                        "Save your current earbud settings as a preset.",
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
                        item(key = "equalizer") {
                            StudioCard(spacing = 10.dp) {
                                SectionHeader("Equalizer")
                                EqualizerPresetRow(state["presetEqualizerProfile"], hasEqEdits) { value ->
                                    setSettings(listOf("presetEqualizerProfile" to value.toValue()))
                                }
                                HorizontalDivider()
                                HardwareEqEditor(eqSetting, eqDraft, selectedBand)
                            }
                        }
                        item {
                            SettingGroup(
                                "Audio features",
                                state,
                                audioFeatures,
                                setSettings,
                            )
                        }
                        item(key = "profiles") {
                            StudioCard(spacing = 6.dp) {
                                SectionHeader("Saved profiles")
                                val profile = state["customEqualizerProfile"] as? Setting.ModifiableSelectSetting
                                if (profile != null) {
                                    CustomEqualizerProfileRow(profile, hasEqEdits, setSettings)
                                }
                                categories["equalizerImportExport"]?.let { info ->
                                    if (profile != null) HorizontalDivider()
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
                                gestures.forEachIndexed { index, press ->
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
                                noiseModeCycle,
                                setSettings,
                            )
                        }
                        item {
                            SettingGroup(
                                "Touch preferences",
                                state,
                                touchPreferences,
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
                        item { PageHeading("Device") }
                        item {
                            SettingGroup(
                                "Wear and power",
                                state,
                                wearAndPower,
                                setSettings,
                            )
                        }
                        item {
                            SettingGroup(
                                "Volume protection",
                                state,
                                volumeProtection,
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
                        item(key = "allSettings") {
                            StudioCard(spacing = 2.dp) {
                                SettingsLink(Screen.AdvancedSettings.screenInfo) {
                                    onNavigation(Screen.AdvancedSettings)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (page == StudioPage.Sound) {
            EqualizerActions(eqDraft, hasEqEdits) { values ->
                setSettings(listOf("volumeAdjustments" to values.toValue()))
            }
        }
        StudioTabBar(StudioPage.entries, page, label = { it.label }, icon = { it.icon }) {
            pageName = it.name
        }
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
private fun GraphiteShortcut(
    title: String,
    subtitle: String?,
    icon: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier.clip(MaterialTheme.shapes.large)
            .background(c.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(icon), null, Modifier.size(24.dp), tint = c.onSurface)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
    }
}

private fun currentEqLabel(state: Map<String, Setting>): String? {
    val preset = state["presetEqualizerProfile"] as? Setting.PresetEqualizerProfileSelect
    val custom = state["customEqualizerProfile"] as? Setting.ModifiableSelectSetting
    val index = preset?.select?.options?.indexOf(preset.value) ?: -1
    return preset?.select?.localizedOptions?.getOrNull(index) ?: custom?.value
}

@Composable
private fun StudioHero(state: Map<String, Setting>, demoSession: Boolean?) {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
            .background(c.surfaceContainerLow)
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (demoSession == false) {
            Text("Connected", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
        }
        Text("Liberty 4 NC", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        LibertyArtwork(Modifier.fillMaxWidth().height(128.dp))
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BatteryTile(
                "Left",
                state["batteryLevelLeft"],
                Modifier.weight(1f).fillMaxHeight(),
                charging = (state["isChargingLeft"] as? Setting.InformationSetting)?.value == "Yes",
            )
            BatteryTile("Case", state["caseBatteryLevel"], Modifier.weight(1f).fillMaxHeight())
            BatteryTile(
                "Right",
                state["batteryLevelRight"],
                Modifier.weight(1f).fillMaxHeight(),
                charging = (state["isChargingRight"] as? Setting.InformationSetting)?.value == "Yes",
            )
        }
    }
}

@Composable
private fun NoisePanel(state: Map<String, Setting>, onWrite: (String, Value) -> Unit) {
    val mode = state["ambientSoundMode"] as? Setting.SelectSetting ?: return
    StudioCard {
        SectionHeader("Noise control")
        AmbientModeSelector(mode) { option -> onWrite("ambientSoundMode", option.toValue()) }
        if (mode.value == "NoiseCanceling") {
            (state["noiseCancelingMode"] as? Setting.SelectSetting)?.let { anc ->
                ChoiceChips(anc) { option -> onWrite("noiseCancelingMode", option.toValue()) }
                when (anc.value) {
                    "Manual" -> {
                        (state["manualNoiseCanceling"] as? Setting.I32RangeSetting)?.let { range ->
                            IntensitySlider(range) { value -> onWrite("manualNoiseCanceling", value.toValue()) }
                        }
                    }

                    "Transportation" -> {
                        (state["transportationMode"] as? Setting.SelectSetting)?.let { transport ->
                            Text("Travel mode", style = MaterialTheme.typography.labelLarge)
                            TransportationModeSelector(transport) { option ->
                                onWrite("transportationMode", option.toValue())
                            }
                        }
                    }

                    "Adaptive" -> {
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
        }
        if (mode.value == "Transparency") {
            (state["transparencyMode"] as? Setting.SelectSetting)?.let { transparency ->
                ChoiceChips(transparency) { option -> onWrite("transparencyMode", option.toValue()) }
            }
        }
        (state["windNoiseSuppression"] as? Setting.ToggleSetting)?.let {
            StudioToggle("windNoiseSuppression", it) { value -> onWrite("windNoiseSuppression", value.toValue()) }
        }
    }
}

@Composable
private fun EqualizerPresetRow(setting: Setting?, hasEdits: State<Boolean>, onSelect: (String) -> Unit) {
    PresetPicker(setting, enabled = !hasEdits.value, onSelect = onSelect)
}

@Composable
private fun CustomEqualizerProfileRow(
    setting: Setting.ModifiableSelectSetting,
    hasEdits: State<Boolean>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
) {
    if (hasEdits.value) {
        Text(
            "Apply or discard your curve before managing saved profiles.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        StudioSettingRow("customEqualizerProfile", setting) { id, value ->
            setSettings(listOf(id to value))
        }
    }
}

@Composable
private fun HardwareEqEditor(
    setting: Setting.EqualizerSetting?,
    draft: MutableState<ShortArray?>,
    selectedBand: MutableIntState,
) {
    if (setting == null) {
        Text("Custom EQ is unavailable. Connect both earbuds to edit.")
        return
    }
    val meta = setting.setting
    val values = draft.value?.let { edits -> remember(edits) { edits.asList() } } ?: setting.value
    val selected = selectedBand.intValue.coerceIn(values.indices)
    val divisor = 10f.pow(meta.fractionDigits.toInt())
    Text("Custom curve", style = MaterialTheme.typography.titleMedium)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(Modifier.height(80.dp).width(46.dp)) {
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
            modifier = Modifier.weight(1f).height(80.dp),
            color = MaterialTheme.colorScheme.primary,
            bands = meta.bandHz,
            values = values,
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
    EqBandPicker(meta, values, selected) { selectedBand.intValue = it }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${meta.bandHz[selected]} Hz")
        Text(
            "${values[selected] / divisor} dB",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
        )
    }
    fun storeEdits(edits: ShortArray) {
        draft.value = edits.takeUnless { curve -> curve.indices.all { curve[it] == setting.value[it] } }
    }
    fun setGain(value: Int) {
        val next = value.coerceIn(meta.min.toInt(), meta.max.toInt()).toShort()
        val edits = draft.value
        if (next != (edits?.get(selected) ?: setting.value[selected])) {
            val updated = edits?.copyOf() ?: setting.value.toShortArray()
            updated[selected] = next
            storeEdits(updated)
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        StudioButton(
            "−",
            { setGain(values[selected].toInt() - 1) },
            enabled = values[selected] > meta.min,
        )
        StudioSlider(
            modifier = Modifier.weight(1f).testTag("studioEqGain"),
            value = values[selected].toFloat(),
            onValueChange = { setGain(it.roundToInt()) },
            valueRange = meta.min.toFloat()..meta.max.toFloat(),
            origin = 0f,
        )
        StudioButton(
            "+",
            { setGain(values[selected].toInt() + 1) },
            enabled = values[selected] < meta.max,
        )
    }
    if (meta.min <= 0 && meta.max >= 0 && values.any { it != 0.toShort() }) {
        StudioButton(
            "Flatten curve",
            { storeEdits(ShortArray(values.size)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun EqualizerActions(
    draft: MutableState<ShortArray?>,
    hasEdits: State<Boolean>,
    onApply: (List<Short>) -> Unit,
) {
    if (!hasEdits.value) return
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().background(colors.surfaceContainerLow).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            "Unsaved EQ · Applying may turn off HearID",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioButton("Discard", { draft.value = null }, Modifier.weight(1f))
            StudioButton(
                "Apply EQ",
                { draft.value?.let { onApply(it.asList()) } },
                Modifier.weight(1f),
                primary = true,
            )
        }
    }
}

@Composable
private fun EqBandPicker(equalizer: Equalizer, draft: List<Short>, selected: Int, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val span = (equalizer.max - equalizer.min).toFloat()
    val origin = ((0f - equalizer.min) / span).coerceIn(0f, 1f)
    val divisor = 10f.pow(equalizer.fractionDigits.toInt())
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = minOf(
            draft.size,
            when {
                maxWidth >= 420.dp && fontScale <= 1.15f -> 8
                maxWidth >= 242.dp && fontScale <= 1.3f -> 4
                else -> 2
            },
        )
        val rows = remember(draft.size, columns) { draft.indices.chunked(columns) }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { row ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    row.forEach { index ->
                        val hz = equalizer.bandHz[index]
                        val value = draft[index]
                        val active = index == selected
                        val ink = if (active) studioPrimaryInk(colors.primary, colors.onPrimary) else colors.onSurface
                        val description = "${stringResource(R.string.hz, hz.toInt())}, ${value / divisor} dB"
                        Column(
                            Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(if (active) colors.primary else colors.surfaceContainerHigh)
                                .selectable(active, role = Role.RadioButton) { if (!active) onSelect(index) }
                                .semantics { contentDescription = description }
                                .padding(vertical = 5.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                        ) {
                            Canvas(Modifier.width(20.dp).height(18.dp)) {
                                val x = size.width / 2f
                                val inset = 3.dp.toPx()
                                val range = size.height - 2f * inset
                                val fraction = ((value - equalizer.min) / span).coerceIn(0f, 1f)
                                val point = Offset(x, inset + (1f - fraction) * range)
                                val zero = Offset(x, inset + (1f - origin) * range)
                                drawLine(
                                    ink.copy(alpha = 0.24f),
                                    Offset(x, inset),
                                    Offset(x, size.height - inset),
                                    4.dp.toPx(),
                                    StrokeCap.Round,
                                )
                                drawLine(ink, zero, point, 3.dp.toPx(), StrokeCap.Round)
                                drawCircle(ink, 3.dp.toPx(), point)
                            }
                            Text(
                                if (hz < 1000u) "$hz" else "${hz.toFloat() / 1000f}k",
                                style = MaterialTheme.typography.labelMedium,
                                color = ink,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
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
                "The limit takes effect when protection is on.",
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
private fun SectionHeader(title: String, actionLabel: String? = null, action: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
        )
        if (action != null && actionLabel != null) TextButton(onClick = action) { Text(actionLabel) }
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
    val percentage = fraction?.let { (it * 100).roundToInt() }
    val c = MaterialTheme.colorScheme
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(c.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 12.dp),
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
            percentage?.let { "≈$it%" } ?: "—",
            modifier = Modifier.semantics {
                contentDescription = percentage?.let { "$label battery approximately $it percent" }
                    ?: "$label battery level unavailable"
            },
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
            label = { (value, label) ->
                when (value) {
                    "Transportation" -> "Travel"
                    "FullyTransparent" -> "Full ambient"
                    "VocalMode" -> "Voice"
                    else -> label
                }
            },
            onSelect = { onSelect(it.first) },
        )
    } else {
        choices.chunked(3).forEach { group ->
            StudioSegmented(
                options = group,
                selected = group.firstOrNull { it.first == setting.value },
                label = { it.second },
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
            Text("Choose a level to set manual ANC.", style = MaterialTheme.typography.bodySmall)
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
