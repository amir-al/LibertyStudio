package com.oppzippy.openscq30.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.ui.theme.OpenSCQ30Theme
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.theme.StudioSwitchRow
import com.oppzippy.openscq30.ui.theme.ThemeType
import com.oppzippy.openscq30.ui.utils.Select

@Composable
fun Settings(viewModel: SettingsViewModel = hiltViewModel()) {
    val autoConnect by viewModel.autoConnect.collectAsState()
    val theme by viewModel.theme.collectAsState()
    val dynamicColorEnabled by viewModel.dynamicColorEnabled.collectAsState()
    Settings(
        autoConnect = autoConnect,
        onAutoConnectChange = { viewModel.setAutoConnect(it) },
        theme = theme,
        onThemeChange = { viewModel.setTheme(it) },
        dynamicColorEnabled = dynamicColorEnabled,
        onDynamicColorChange = { viewModel.setDynamicColor(it) },
        onCopyLogs = { viewModel.copyLogs() },
        onCopyLogsUnfiltered = { viewModel.copyLogsUnfiltered() },
    )
}

@Composable
private fun Settings(
    autoConnect: Boolean,
    onAutoConnectChange: (Boolean) -> Unit,
    theme: ThemeType?,
    onThemeChange: (ThemeType?) -> Unit,
    dynamicColorEnabled: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    onCopyLogs: () -> Unit,
    onCopyLogsUnfiltered: () -> Unit,
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Preferences", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Connection and appearance.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StudioPanel(spacing = 6.dp) {
            StudioSwitchRow(
                title = stringResource(R.string.auto_connect),
                on = autoConnect,
                onChange = onAutoConnectChange,
            )

            val themes = listOf(
                null to stringResource(R.string.system_theme),
                ThemeType.Light to stringResource(R.string.light),
                ThemeType.Dark to stringResource(R.string.dark),
            )
            Select(
                name = stringResource(R.string.theme),
                options = themes.map { (_, themeName) -> themeName },
                onSelect = { onThemeChange(themes[it].first) },
                selectedIndex = themes.indexOfFirst { it.first == theme },
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                StudioSwitchRow(
                    title = stringResource(R.string.dynamic_color),
                    on = dynamicColorEnabled,
                    onChange = onDynamicColorChange,
                )
                Text(
                    "Graphite keeps its monochrome palette. This preference only affects legacy surfaces.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Diagnostics", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Copy logs when reporting a problem. Unfiltered logs may include device details.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioButton(
                text = stringResource(R.string.copy_logs_to_clipboard),
                modifier = Modifier.weight(1f),
                onClick = onCopyLogs,
            )
            StudioButton(
                text = stringResource(R.string.copy_logs_to_clipboard_unfiltered),
                modifier = Modifier.weight(1f),
                onClick = onCopyLogsUnfiltered,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSettings() {
    OpenSCQ30Theme {
        Settings(
            autoConnect = false,
            onAutoConnectChange = {},
            theme = null,
            onThemeChange = {},
            dynamicColorEnabled = true,
            onDynamicColorChange = {},
            onCopyLogsUnfiltered = {},
            onCopyLogs = {},
        )
    }
}
