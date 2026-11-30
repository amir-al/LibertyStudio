// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.deviceselection.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import com.oppzippy.openscq30.lib.wrapper.PairedDevice
import com.oppzippy.openscq30.ui.theme.LibertyArtwork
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
) {
    val primaryDevices = remember(devices) { devices.orEmpty().filter { it.model == LIBERTY_MODEL } }
    val legacyDevices = remember(devices) { devices.orEmpty().filter { it.model != LIBERTY_MODEL } }
    var showLegacy by rememberSaveable { mutableStateOf(false) }
    var deviceToUnpair by remember { mutableStateOf<PairedDevice?>(null) }

    deviceToUnpair?.let { device ->
        AlertDialog(
            onDismissRequest = { deviceToUnpair = null },
            title = { Text(stringResource(R.string.unpair_device)) },
            text = { Text(stringResource(R.string.unpairing_from_device_name, translateDeviceModel(device.model))) },
            dismissButton = {
                TextButton(onClick = { deviceToUnpair = null }) { Text(stringResource(R.string.cancel)) }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUnpair(device)
                        deviceToUnpair = null
                    },
                ) { Text(stringResource(R.string.unpair)) }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("LIBERTY / STUDIO", style = MaterialTheme.typography.labelLarge)
                },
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
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = 16.dp)
                .testTag("studioDeviceList"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "AUDIO CONTROL / A3947",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Your earbuds",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Liberty 4 NC", style = MaterialTheme.typography.headlineMedium)
                        LibertyArtwork(Modifier.fillMaxWidth().height(112.dp))
                        Text(
                            "Noise control · Sound profiles · Touch controls",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StudioButton(
                            text = if (primaryDevices.size == 1) {
                                if (primaryDevices.single().isDemo) "Open demo controls" else "Open controls"
                            } else {
                                "Add Liberty 4 NC"
                            },
                            primary = true,
                            modifier = Modifier.fillMaxWidth().then(
                                if (primaryDevices.size == 1) Modifier else Modifier.testTag("studioAddDevice"),
                            ),
                            onClick = {
                                if (primaryDevices.size == 1) {
                                    onDeviceClick(primaryDevices.single())
                                } else {
                                    onAddDeviceClick()
                                }
                            },
                        )
                    }
                }
            }
            if (devices == null) {
                item {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Loading saved devices…", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("SAVED DEVICES", style = MaterialTheme.typography.labelMedium)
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
                        TextButton(onClick = { showLegacy = !showLegacy }) {
                            Text(if (showLegacy) "Hide other saved devices" else "Show other saved devices")
                        }
                    }
                    if (showLegacy) {
                        items(legacyDevices) { device ->
                            SavedDeviceRow(device, { onDeviceClick(device) }, { deviceToUnpair = device })
                        }
                    }
                }
            }
            item {
                if (primaryDevices.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onAddDeviceClick,
                        modifier = Modifier.fillMaxWidth().testTag("studioAddDevice"),
                    ) {
                        Text("Add another device")
                    }
                }
                Text(
                    "LOCAL CONTROL / NO ACCOUNT REQUIRED",
                    modifier = Modifier.padding(vertical = 12.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SavedDeviceRow(device: PairedDevice, onOpen: () -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(translateDeviceModel(device.model), style = MaterialTheme.typography.titleMedium)
            Text(
                if (device.isDemo) "Demo device" else device.macAddress,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioButton(
                    "Open",
                    onOpen,
                    modifier = Modifier.weight(1f).testTag("studioOpen:${translateDeviceModel(device.model)}"),
                    primary = true,
                )
                TextButton(onClick = onRemove) { Text(stringResource(R.string.unpair)) }
            }
        }
    }
}
