package com.oppzippy.openscq30.ui.devicesettings.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.features.soundcoredevice.service.DeviceService
import com.oppzippy.openscq30.lib.bindings.translateSettingId
import com.oppzippy.openscq30.ui.theme.StudioPanel
import com.oppzippy.openscq30.ui.utils.OptionalSelect
import com.oppzippy.openscq30.ui.utils.PermissionCheck

@Composable
fun StatusNotificationScreen(
    settingIds: List<String>,
    featuredSettingSlots: List<String?>,
    onFeaturedSettingSlotChange: (Int, String?) -> Unit,
    quickPresets: List<String>,
    quickPresetSlots: List<String?>,
    onQuickPresetSlotChange: (Int, String?) -> Unit,
) {
    val context = LocalContext.current
    val inner = @Composable {
        StatusNotificationInner(
            settingIds = settingIds,
            featuredSettingSlots = featuredSettingSlots,
            onFeaturedSettingSlotChange = onFeaturedSettingSlotChange,
            quickPresets = quickPresets,
            quickPresetSlots = quickPresetSlots,
            onQuickPresetSlotChange = onQuickPresetSlotChange,
        )
    }

    // Older android versions don't require any special permission for foreground service notifications
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        PermissionCheck(
            prompt = stringResource(R.string.notification_permission_is_required),
            permission = Manifest.permission.POST_NOTIFICATIONS,
            onPermissionGranted = {
                // Since we may have not had notification permission before this point, we need to resend the
                // notification to ensure it is visible.
                context.sendBroadcast(
                    Intent().apply {
                        action = DeviceService.ACTION_SEND_NOTIFICATION
                        `package` = context.packageName
                    },
                )
            },
        ) {
            inner()
        }
    } else {
        inner()
    }
}

@Composable
private fun StatusNotificationInner(
    settingIds: List<String>,
    featuredSettingSlots: List<String?>,
    onFeaturedSettingSlotChange: (Int, String?) -> Unit,
    quickPresets: List<String>,
    quickPresetSlots: List<String?>,
    onQuickPresetSlotChange: (Int, String?) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StudioPanel(spacing = 4.dp) {
            Text("Featured controls", style = MaterialTheme.typography.titleLarge)
            Text(
                "Choose the settings shown in the persistent status notification.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            featuredSettingSlots.forEachIndexed { index, settingId ->
                if (index > 0) HorizontalDivider()
                OptionalSelect(
                    name = stringResource(R.string.featured_setting_x, index + 1),
                    options = settingIds.map { translateSettingId(it) },
                    onSelect = { onFeaturedSettingSlotChange(index, it?.let { settingIds[it] }) },
                    selectedIndex = settingId?.let { settingIds.indexOf(it) },
                )
            }
        }
        StudioPanel(spacing = 4.dp) {
            Text("Quick preset shortcuts", style = MaterialTheme.typography.titleLarge)
            Text(
                "Optional one-tap preset actions for the status notification.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            quickPresetSlots.forEachIndexed { index, slot ->
                if (index > 0) HorizontalDivider()
                OptionalSelect(
                    name = stringResource(R.string.quick_preset_slot_x, index + 1),
                    options = quickPresets,
                    onSelect = { onQuickPresetSlotChange(index, it?.let { quickPresets[it] }) },
                    selectedIndex = slot?.let { quickPresets.indexOf(it) },
                )
            }
        }
    }
}
