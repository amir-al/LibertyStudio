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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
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
    val query = search.trim()
    val matches = remember(allModels, query) {
        if (query.isEmpty()) {
            allModels
        } else {
            allModels.filter { (id, name) ->
                id.contains(query, ignoreCase = true) || name.contains(query, ignoreCase = true)
            }
        }
    }
    val listState = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current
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
        Column(
            Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                    listState.requestScrollToItem(0)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.search)) },
                placeholder = { Text("Model name or number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            )
            if (matches.isEmpty()) {
                Text(
                    "No matching models.",
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("modelList"),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
}
