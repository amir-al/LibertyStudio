package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.features.equalizer.storage.LegacyEqualizerProfile
import com.oppzippy.openscq30.ui.theme.StudioButton
import com.oppzippy.openscq30.ui.theme.StudioPanel

@Composable
fun MigrateLegacyEqualizerProfilesScreen(
    legacyEqualizerProfiles: List<LegacyEqualizerProfile>,
    onMigrateLegacyEqualizerProfile: (LegacyEqualizerProfile) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(legacyEqualizerProfiles) { profile ->
            StudioPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(modifier = Modifier.weight(1f), text = profile.name)
                    StudioButton(
                        stringResource(R.string.migrate),
                        { onMigrateLegacyEqualizerProfile(profile) },
                    )
                }
            }
        }
    }
}
