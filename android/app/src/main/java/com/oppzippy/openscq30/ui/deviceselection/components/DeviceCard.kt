package com.oppzippy.openscq30.ui.deviceselection.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.ui.theme.GraphiteStudioTheme
import com.oppzippy.openscq30.ui.theme.OpenSCQ30Theme

@Composable
fun ConnectToDeviceCard(
    modifier: Modifier = Modifier,
    name: String,
    model: String,
    macAddress: String,
    isDemo: Boolean,
) {
    DeviceCardContainer(modifier, icon = { DeviceModelIcon(Modifier.size(25.dp), model) }) {
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(
            if (isDemo) stringResource(R.string.demo) else macAddress,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun AddDeviceModelCard(modifier: Modifier = Modifier, name: String, model: String) {
    DeviceCardContainer(modifier, icon = { DeviceModelIcon(Modifier.size(25.dp), model) }) {
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(model, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AddDeviceCard(modifier: Modifier = Modifier, name: String, macAddress: String) {
    DeviceCardContainer(
        modifier,
        icon = {
            Icon(
                modifier = Modifier.size(25.dp),
                painter = painterResource(R.drawable.bluetooth_24px),
                contentDescription = null,
            )
        },
    ) {
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(
            macAddress,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DeviceCardContainer(
    modifier: Modifier,
    icon: @Composable (modifier: Modifier) -> Unit,
    content: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .then(modifier).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(50.dp).clip(RoundedCornerShape(17.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            icon(Modifier.size(25.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            content()
        }
        Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DeviceModelIcon(modifier: Modifier, model: String) {
    when (model) {
        "SoundcoreA3004",
        "SoundcoreA3027",
        "SoundcoreA3028",
        "SoundcoreA3029",
        "SoundcoreA3030",
        "SoundcoreA3031",
        "SoundcoreA3033",
        "SoundcoreA3035",
        "SoundcoreA3040",
        "SoundcoreDevelopment",
        -> HeadphonesIcon(modifier)

        "SoundcoreA3116" -> SpeakerIcon(modifier)

        "SoundcoreA3926",
        "SoundcoreA3930",
        "SoundcoreA3931",
        "SoundcoreA3933",
        "SoundcoreA3935",
        "SoundcoreA3936",
        "SoundcoreA3939",
        "SoundcoreA3945",
        "SoundcoreA3947",
        "SoundcoreA3948",
        "SoundcoreA3949",
        "SoundcoreA3951",
        "SoundcoreA3955",
        "SoundcoreA3959",
        -> EarbudsIcon(modifier)

        else -> HeadphonesIcon(modifier)
    }
}

@Composable
private fun HeadphonesIcon(modifier: Modifier) {
    Icon(
        painter = painterResource(R.drawable.headphones_24px),
        contentDescription = stringResource(R.string.headphones),
        modifier = modifier,
    )
}

@Composable
private fun EarbudsIcon(modifier: Modifier) {
    Icon(
        painter = painterResource(R.drawable.earbuds_2_24px),
        contentDescription = stringResource(R.string.earbuds),
        modifier = modifier,
    )
}

@Composable
private fun SpeakerIcon(modifier: Modifier) {
    Icon(
        painter = painterResource(R.drawable.speaker_24px),
        contentDescription = stringResource(R.string.audio_speaker),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewDeviceCard() {
    OpenSCQ30Theme {
        GraphiteStudioTheme {
            ConnectToDeviceCard(
                name = "Soundcore Life Q30",
                model = "SoundcoreA3028",
                macAddress = "AC:12:2F:C8:6E:08",
                isDemo = false,
            )
        }
    }
}
