// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.deviceselection.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectModelForPairingScreen(
    onModelSelected: (String) -> Unit,
    onBackClick: () -> Unit,
    legacyOnly: Boolean = false,
) {
    var search by rememberSaveable { mutableStateOf("") }
    val allModels = remember {
        deviceModels().filter { it != LIBERTY_MODEL }.map { it to translateDeviceModel(it) }
    }
    val matches = remember(allModels, search) {
        allModels.filter { (id, name) -> id.contains(search, true) || name.contains(search, true) }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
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
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = 10.dp).testTag("modelList"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(
                    Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("Other supported devices", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Liberty Studio is optimized for Liberty 4 NC. These models keep OpenSCQ30 feature coverage.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    label = { Text(stringResource(R.string.search)) },
                    singleLine = true,
                )
            }
            items(matches, key = { it.first }) { (id, name) ->
                AddDeviceModelCard(
                    modifier = Modifier.clickable { onModelSelected(id) },
                    name = name,
                    model = id,
                )
            }
        }
    }
}
