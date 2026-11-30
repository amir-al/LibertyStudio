package com.oppzippy.openscq30.ui.deviceselection.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import com.oppzippy.openscq30.lib.wrapper.ConnectionDescriptor
import com.oppzippy.openscq30.ui.deviceselection.components.AddDeviceCard
import com.oppzippy.openscq30.ui.theme.LibertyArtwork
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.utils.LabeledSwitch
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
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (model == LIBERTY_MODEL) {
                            "Connect Liberty 4 NC"
                        } else {
                            stringResource(id = R.string.select_x, translateDeviceModel(model))
                        },
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_24px),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
        content = { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (model == LIBERTY_MODEL) {
                    item {
                        LibertyArtwork(Modifier.fillMaxWidth().height(142.dp))
                        Text("Find your earbuds", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Choose your earbuds. If missing, pair them in Android Bluetooth settings first.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                item {
                    StudioPanel(spacing = 4.dp) {
                        LabeledSwitch(
                            label = stringResource(R.string.demo_mode),
                            isChecked = isDemoMode,
                            onCheckedChange = onDemoModeChange,
                        )
                        Text(
                            if (isDemoMode) {
                                "Simulated earbuds. No physical Bluetooth connection."
                            } else {
                                "Enable only to preview controls without earbuds."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (devices != null) {
                    if (devices.isEmpty()) {
                        item {
                            StudioPanel {
                                Text("No matching devices found", style = MaterialTheme.typography.titleMedium)
                                Text("Pair your earbuds in Android Bluetooth settings, then retry.")
                                StudioButton("Retry", onRetry, Modifier.fillMaxWidth(), primary = true)
                            }
                        }
                    }
                    items(devices) { descriptor ->
                        AddDeviceCard(
                            modifier = Modifier.clickable { onDescriptorSelected(descriptor) },
                            name = descriptor.name,
                            macAddress = descriptor.macAddress,
                        )
                    }
                } else {
                    item {
                        Loading()
                        Text("Looking for paired devices…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
    )
}
