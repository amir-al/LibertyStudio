package com.oppzippy.openscq30.ui.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.ui.theme.PrecisionStudioTheme
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel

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
        if (permissionState.status.isGranted) {
            onPermissionGranted()
        }
    }

    if (!permissionState.status.isGranted) {
        StudioPermissionPrompt(prompt, onRequest = { permissionState.launchPermissionRequest() })
    } else {
        content()
    }
}

@Composable
internal fun StudioPermissionPrompt(prompt: String, onRequest: () -> Unit) {
    PrecisionStudioTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    StudioPanel(spacing = 16.dp) {
                        Icon(
                            painterResource(R.drawable.bluetooth_24px),
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text("Bluetooth access", style = MaterialTheme.typography.headlineSmall)
                        Text(prompt, style = MaterialTheme.typography.bodyMedium)
                        StudioButton(
                            text = stringResource(R.string.request_permission),
                            onClick = onRequest,
                            modifier = Modifier.fillMaxWidth().testTag("studioPermissionRequest"),
                            primary = true,
                        )
                    }
                }
            }
        }
    }
}
