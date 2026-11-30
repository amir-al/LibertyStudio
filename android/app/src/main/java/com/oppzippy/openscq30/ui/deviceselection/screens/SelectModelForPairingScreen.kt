// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.deviceselection.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.lib.bindings.deviceModels
import com.oppzippy.openscq30.lib.bindings.translateDeviceModel
import com.oppzippy.openscq30.ui.deviceselection.components.AddDeviceModelCard
import com.oppzippy.openscq30.ui.theme.LibertyArtwork
import com.oppzippy.openscq30.ui.theme.StudioButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectModelForPairingScreen(
    onModelSelected: (String) -> Unit,
    onBackClick: () -> Unit,
    legacyOnly: Boolean = false,
) {
    var showLegacy by rememberSaveable { mutableStateOf(legacyOnly) }
    var search by rememberSaveable { mutableStateOf("") }
    val allModels = remember(showLegacy) {
        if (showLegacy) {
            deviceModels().filter { it != LIBERTY_MODEL }.map { it to translateDeviceModel(it) }
        } else {
            emptyList()
        }
    }
    val matches = remember(allModels, search) {
        allModels.filter { (id, name) -> id.contains(search, true) || name.contains(search, true) }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (legacyOnly) "Other models" else "Add device") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(painterResource(R.drawable.arrow_back_24px), stringResource(R.string.back))
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = 16.dp).testTag("modelList"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!legacyOnly) {
                item {
                    Text(
                        "OPTIMIZED FOR",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Liberty 4 NC", style = MaterialTheme.typography.headlineMedium)
                            Text("Soundcore / A3947", style = MaterialTheme.typography.labelMedium)
                            LibertyArtwork(Modifier.fillMaxWidth().height(140.dp))
                            StudioButton(
                                text = "Continue",
                                onClick = { onModelSelected(LIBERTY_MODEL) },
                                modifier = Modifier.fillMaxWidth(),
                                primary = true,
                            )
                        }
                    }
                }
                item {
                    TextButton(onClick = { showLegacy = !showLegacy }) {
                        Text(if (showLegacy) "Hide other models" else "Other models (legacy interface)")
                    }
                }
            }
            if (showLegacy) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.search)) },
                        singleLine = true,
                    )
                }
                item {
                    Text(
                        "Other models retain the upstream interface.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(matches) { (id, name) ->
                    AddDeviceModelCard(
                        modifier = Modifier.clickable { onModelSelected(id) },
                        name = name,
                        model = id,
                    )
                }
            }
        }
    }
}
