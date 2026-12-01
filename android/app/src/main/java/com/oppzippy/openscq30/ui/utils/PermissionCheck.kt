package com.oppzippy.openscq30.ui.utils

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
        StudioPermissionPrompt(
            prompt,
            onRequest = { permissionState.launchPermissionRequest() },
            forNotifications = permission == Manifest.permission.POST_NOTIFICATIONS,
        )
    } else {
        content()
    }
}

@Composable
internal fun StudioPermissionPrompt(prompt: String, onRequest: () -> Unit, forNotifications: Boolean = false) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(
            Modifier.size(64.dp).clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            val icon = if (forNotifications) R.drawable.notifications_24px else R.drawable.bluetooth_24px
            Icon(painterResource(icon), null, Modifier.size(28.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val title = if (forNotifications) "Enable notification controls" else "Allow earbud discovery"
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(prompt, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val details = if (forNotifications) {
                "Show earbud controls and quick presets in the status notification."
            } else {
                "Liberty Studio uses this permission for local device discovery."
            }
            Text(details, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        StudioButton(
            stringResource(R.string.request_permission),
            onRequest,
            Modifier.fillMaxWidth().testTag("studioPermissionRequest"),
            primary = true,
        )
    }
}
