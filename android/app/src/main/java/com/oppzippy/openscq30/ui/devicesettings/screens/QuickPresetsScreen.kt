@file:OptIn(ExperimentalMaterial3Api::class)

package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.lib.bindings.translateValue
import com.oppzippy.openscq30.lib.wrapper.QuickPreset
import com.oppzippy.openscq30.lib.wrapper.QuickPresetField
import com.oppzippy.openscq30.lib.wrapper.Select
import com.oppzippy.openscq30.lib.wrapper.Setting
import com.oppzippy.openscq30.lib.wrapper.toValue
import com.oppzippy.openscq30.ui.theme.OpenSCQ30Theme
import com.oppzippy.openscq30.ui.theme.StudioAlertDialog
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.theme.StudioSwitchRow

@Composable
fun QuickPresetsScreen(
    quickPresets: List<QuickPreset>,
    onActivate: (String) -> Unit,
    onCreate: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    val existingNames = remember(quickPresets) { quickPresets.mapTo(mutableSetOf()) { it.name } }
    var deleteDialog by remember { mutableStateOf<String?>(null) }
    deleteDialog?.let { currentDeleteDialog ->
        StudioAlertDialog(
            onDismissRequest = { deleteDialog = null },
            confirmButton = {
                StudioButton(
                    text = stringResource(R.string.delete),
                    onClick = {
                        onDelete(currentDeleteDialog)
                        deleteDialog = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    destructive = true,
                )
            },
            dismissButton = {
                StudioButton(stringResource(R.string.cancel), { deleteDialog = null }, Modifier.fillMaxWidth())
            },
            title = { Text(stringResource(R.string.delete_quick_preset)) },
            text = { Text(stringResource(R.string.delete_confirm, currentDeleteDialog)) },
        )
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "create") {
            if (quickPresets.isEmpty()) {
                StudioPanel {
                    Text("No quick presets yet", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Save your current earbud settings as a preset.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CreateQuickPresetButton(existingNames, onCreate)
                }
            } else {
                CreateQuickPresetButton(existingNames, onCreate)
            }
        }
        items(quickPresets, key = { "preset:${it.name}" }) { preset ->
            Column(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(preset.name, style = MaterialTheme.typography.titleLarge)
                        val enabledCount = remember(preset.fields) { preset.fields.count { it.isEnabled } }
                        Text(
                            "$enabledCount saved controls",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StudioButton("Use", { onActivate(preset.name) }, primary = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioButton(
                        stringResource(R.string.edit),
                        { onEdit(preset.name) },
                        modifier = Modifier.weight(1f),
                    )
                    StudioButton(
                        stringResource(R.string.delete),
                        { deleteDialog = preset.name },
                        modifier = Modifier.weight(1f),
                        destructive = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateQuickPresetButton(existingNames: Set<String>, onCreate: (String) -> Unit) {
    var isDialogShown by remember { mutableStateOf(false) }
    if (isDialogShown) {
        var name by remember { mutableStateOf("") }
        val focusRequester = remember { FocusRequester() }
        val trimmedName = name.trim()
        val duplicate = trimmedName in existingNames
        val canCreate = trimmedName.isNotEmpty() && !duplicate
        val create = {
            if (canCreate) {
                isDialogShown = false
                onCreate(trimmedName)
            }
        }
        StudioAlertDialog(
            onDismissRequest = { isDialogShown = false },
            confirmButton = {
                StudioButton(
                    text = stringResource(R.string.create),
                    onClick = create,
                    modifier = Modifier.fillMaxWidth().testTag("studioQuickPresetCreate"),
                    primary = true,
                    enabled = canCreate,
                )
            },
            dismissButton = {
                StudioButton(stringResource(R.string.cancel), { isDialogShown = false }, Modifier.fillMaxWidth())
            },
            title = { Text(stringResource(R.string.create_quick_preset)) },
            text = {
                val keyboard = LocalSoftwareKeyboardController.current
                LaunchedEffect(focusRequester) {
                    focusRequester.requestFocus()
                    keyboard?.show()
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                    isError = duplicate,
                    supportingText = if (duplicate) {
                        { Text("A preset with this name already exists.") }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { create() }),
                )
            },
        )
    }

    StudioButton(
        text = stringResource(R.string.create_quick_preset),
        onClick = { isDialogShown = true },
        modifier = Modifier.fillMaxWidth().testTag("studioQuickPresetOpen"),
        primary = true,
    )
}

@Composable
fun EditQuickPresetPage(
    settings: Map<String, Setting>,
    quickPreset: QuickPreset,
    onToggleSetting: (name: String, setting: String, isEnabled: Boolean) -> Unit,
    onLoadCurrentSettings: () -> Unit,
) {
    var isInfoDialogOpen by remember { mutableStateOf(false) }
    if (isInfoDialogOpen) {
        StudioAlertDialog(
            onDismissRequest = { isInfoDialogOpen = false },
            confirmButton = {},
            dismissButton = {
                StudioButton(stringResource(R.string.close), { isInfoDialogOpen = false }, Modifier.fillMaxWidth())
            },
            title = { Text(stringResource(R.string.load_current_settings)) },
            text = { Text(stringResource(R.string.load_current_settings_help)) },
        )
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        item {
            Row {
                StudioButton(
                    text = stringResource(R.string.load_current_settings),
                    modifier = Modifier.weight(1f),
                    onClick = onLoadCurrentSettings,
                    primary = true,
                )
                IconButton(onClick = { isInfoDialogOpen = true }) {
                    Icon(
                        painter = painterResource(R.drawable.info_24px),
                        contentDescription = stringResource(R.string.information),
                    )
                }
            }
        }
        items(quickPreset.fields) { field ->
            StudioPanel(spacing = 4.dp) {
                StudioSwitchRow(
                    title = translateSettingId(field.settingId),
                    on = field.isEnabled,
                    onChange = { onToggleSetting(quickPreset.name, field.settingId, it) },
                )
                Text(
                    text = translateValue(settings[field.settingId], field.value),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewQuickPresetsList() {
    OpenSCQ30Theme {
        QuickPresetsScreen(
            quickPresets = listOf(
                QuickPreset(name = "Preset 1", fields = emptyList()),
                QuickPreset(name = "Preset 2", fields = emptyList()),
                QuickPreset(name = "Preset 3", fields = emptyList()),
            ),
            onEdit = {},
            onActivate = {},
            onDelete = {},
            onCreate = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEditQuickPresetPage() {
    OpenSCQ30Theme {
        EditQuickPresetPage(
            settings = mapOf(
                Pair(
                    "test",
                    Setting.SelectSetting(
                        setting = Select(
                            options = listOf("a", "b", "c"),
                            localizedOptions = listOf("A", "B", "C"),
                        ),
                        value = "b",
                    ),
                ),
            ),
            quickPreset = QuickPreset(
                name = "Preset 1",
                fields = listOf(QuickPresetField("test", "b".toValue(), true)),
            ),
            onToggleSetting = { _, _, _ -> },
            onLoadCurrentSettings = {},
        )
    }
}
