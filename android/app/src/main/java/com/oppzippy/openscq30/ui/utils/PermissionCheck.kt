package com.oppzippy.openscq30.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.ui.theme.StudioButton

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionCheck(
    permission: String,
    prompt: String,
    onPermissionGranted: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val permissionState = rememberPermissionState(permission)

    LaunchedEffect(permissionState.status.isGranted) {
        if (permissionState.status.isGranted) onPermissionGranted()
    }

    if (!permissionState.status.isGranted) {
        StudioPermissionPrompt(prompt, onRequest = { permissionState.launchPermissionRequest() })
    } else {
        content()
    }
}

@Composable
internal fun StudioPermissionPrompt(prompt: String, onRequest: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("Liberty Studio", style = MaterialTheme.typography.titleMedium)
            Box(
                Modifier.size(72.dp).clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.bluetooth_24px), null, Modifier.size(34.dp))
            }
            Text("Bluetooth access", style = MaterialTheme.typography.headlineLarge)
            Text(prompt, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Access is used locally to discover and control your saved earbuds.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StudioButton(
            stringResource(R.string.request_permission),
            onRequest,
            Modifier.fillMaxWidth().testTag("studioPermissionRequest"),
            primary = true,
        )
    }
}
