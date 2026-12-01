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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import com.oppzippy.openscq30.lib.wrapper.ConnectionDescriptor
import com.oppzippy.openscq30.ui.theme.LibertyArtwork
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioSwitchRow
import com.oppzippy.openscq30.ui.utils.Loading

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectDeviceForPairingScreen(
    model: String,
    isDemoMode: Boolean,
    devices: List<ConnectionDescriptor>?,
    onDemoModeChange: (Boolean) -> Unit,
    onDescriptorSelected: (ConnectionDescriptor) -> Unit,
    onBackClick: () -> Unit,
    onRetry: () -> Unit = {},
    onBluetoothSettings: (() -> Unit)? = null,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = { Text(if (model == LIBERTY_MODEL) "Connect" else translateDeviceModel(model)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(painterResource(R.drawable.arrow_back_24px), stringResource(R.string.back))
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).padding(horizontal = 18.dp).fillMaxSize()
                .testTag("studioPairingList"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (model == LIBERTY_MODEL) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Find your earbuds", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "Keep your earbuds nearby and pair them in Android Bluetooth settings.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item { LibertyArtwork(Modifier.fillMaxWidth().height(96.dp)) }
            }

            item {
                Column(
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    StudioSwitchRow(stringResource(R.string.demo_mode), isDemoMode, onDemoModeChange)
                    if (isDemoMode) {
                        Text(
                            "Simulated earbuds. No physical Bluetooth connection.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Text(
                    if (isDemoMode) "Demo device" else "Available devices",
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            if (devices == null) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Loading()
                        Text("Looking for paired devices…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else if (devices.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("No earbuds found", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Pair your earbuds in Bluetooth settings, then retry discovery.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StudioButton("Retry", onRetry, Modifier.fillMaxWidth(), primary = true)
                        if (!isDemoMode && onBluetoothSettings != null) {
                            StudioButton("Bluetooth settings", onBluetoothSettings, Modifier.fillMaxWidth())
                        }
                    }
                }
            } else {
                items(devices, key = { it.macAddress }) { descriptor ->
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .testTag("studioDiscovered:${descriptor.name}")
                            .clickable { onDescriptorSelected(descriptor) }
                            .padding(horizontal = 18.dp, vertical = 17.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            Modifier.size(50.dp).clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(R.drawable.bluetooth_24px), null, Modifier.size(24.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(descriptor.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (isDemoMode) "Simulated device" else descriptor.macAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text("›", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }
    }
}
