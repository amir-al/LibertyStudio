package com.oppzippy.openscq30.ui.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.ui.theme.OpenSCQ30Theme
import com.oppzippy.openscq30.ui.theme.StudioSwitchRow

@Composable
fun LabeledSwitch(
    label: String,
    isChecked: Boolean,
    onCheckedChange: (value: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    extraButtons: (@Composable () -> Unit)? = null,
) {
    if (extraButtons == null) {
        StudioSwitchRow(label, isChecked, onCheckedChange, modifier)
    } else {
        Row(
            modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StudioSwitchRow(label, isChecked, onCheckedChange, Modifier.weight(1f))
            extraButtons()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLabeledSwitch() {
    OpenSCQ30Theme {
        LabeledSwitch(label = "Switch", isChecked = true, onCheckedChange = {})
    }
}
