// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.deviceselection.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import com.oppzippy.openscq30.lib.wrapper.PairedDevice
import com.oppzippy.openscq30.ui.theme.LibertyArtwork
import com.oppzippy.openscq30.ui.theme.StudioAlertDialog
import com.oppzippy.openscq30.ui.theme.StudioButton

internal const val LIBERTY_MODEL = "SoundcoreA3947"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceListingScreen(
    devices: List<PairedDevice>?,
    onRefreshClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    onDeviceClick: (PairedDevice) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onUnpair: (PairedDevice) -> Unit = {},
    onAddDeviceClick: () -> Unit = {},
    onOtherModelsClick: () -> Unit = {},
) {
    val primaryDevices = remember(devices) { devices.orEmpty().filter { it.model == LIBERTY_MODEL } }
    val legacyDevices = remember(devices) { devices.orEmpty().filter { it.model != LIBERTY_MODEL } }
    var showLegacy by rememberSaveable { mutableStateOf(false) }
    var deviceToUnpair by remember { mutableStateOf<PairedDevice?>(null) }

    deviceToUnpair?.let { device ->
        StudioAlertDialog(
            onDismissRequest = { deviceToUnpair = null },
            title = { Text("Remove earbuds?") },
            text = { Text(stringResource(R.string.unpairing_from_device_name, translateDeviceModel(device.model))) },
            dismissButton = {
                StudioButton(stringResource(R.string.cancel), { deviceToUnpair = null }, Modifier.fillMaxWidth())
            },
            confirmButton = {
                StudioButton(
                    stringResource(R.string.unpair),
                    onClick = {
                        onUnpair(device)
                        deviceToUnpair = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    destructive = true,
                )
            },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = { Text("Liberty Studio", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    IconButton(onClick = onInfoClick) {
                        Icon(painterResource(R.drawable.info_24px), stringResource(R.string.info))
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(painterResource(R.drawable.settings_24px), stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = 18.dp)
                .testTag("studioDeviceList"),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Your earbuds", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Private, local control for Liberty 4 NC.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (primaryDevices.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Liberty 4 NC", style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    "A3947",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                Modifier.clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                            ) {
                                Text("Ready to add", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        LibertyArtwork(Modifier.fillMaxWidth().height(142.dp))
                        Text(
                            "Noise control, hardware EQ and touch controls — without an account.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StudioButton(
                            "Add Liberty 4 NC",
                            onAddDeviceClick,
                            Modifier.fillMaxWidth().testTag("studioAddDevice"),
                            primary = true,
                        )
                    }
                }
            }

            if (devices == null) {
                item {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Loading saved devices…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Saved devices", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = onRefreshClick) { Text("Refresh") }
                    }
                }
                if (primaryDevices.isEmpty()) {
                    item {
                        Text(
                            "Pair your earbuds in Android Bluetooth settings, then add them here.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(primaryDevices, key = { it.macAddress }) { device ->
                    SavedDeviceRow(device, { onDeviceClick(device) }, { deviceToUnpair = device })
                }
                if (legacyDevices.isNotEmpty()) {
                    item {
                        StudioButton(
                            if (showLegacy) "Hide other saved devices" else "Show other saved devices",
                            { showLegacy = !showLegacy },
                            Modifier.fillMaxWidth(),
                        )
                    }
                    if (showLegacy) {
                        items(legacyDevices, key = { it.macAddress }) { device ->
                            SavedDeviceRow(device, { onDeviceClick(device) }, { deviceToUnpair = device })
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (primaryDevices.isNotEmpty()) {
                        StudioButton(
                            "Add another device",
                            onAddDeviceClick,
                            Modifier.fillMaxWidth().testTag("studioAddDevice"),
                        )
                    }
                    TextButton(
                        onClick = onOtherModelsClick,
                        modifier = Modifier.fillMaxWidth().testTag("studioOtherModels"),
                    ) { Text("Other supported models") }
                    Text(
                        "Local control · no account · no added Internet permission",
                        modifier = Modifier.padding(vertical = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedDeviceRow(device: PairedDevice, onOpen: () -> Unit, onRemove: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onOpen).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.earbuds_2_24px),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(translateDeviceModel(device.model), style = MaterialTheme.typography.titleMedium)
            Text(
                if (device.isDemo) "Demo device" else "Saved locally",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StudioButton(
            "Open",
            onOpen,
            modifier = Modifier.testTag("studioOpen:${translateDeviceModel(device.model)}"),
            primary = true,
        )
        IconButton(onClick = onRemove) {
            Icon(painterResource(R.drawable.remove_24px), stringResource(R.string.unpair))
        }
    }
}
