// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from PairFree by Omega-Destroyer and contributors, commit e420b72761da69b70a085c4ed8d646415606e825.
// Components.kt: Panel, AppButton, StepBar, Segmented, SwitchMark, SwitchRow.
// ConnectedScreen.kt: TabBar. Original license: GPL-3.0-or-later.
// Adaptation: map Look tokens to existing MaterialTheme; omit other looks and protocol dependencies.
package com.oppzippy.openscq30.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun StudioPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
internal fun StudioButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val c = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val fill = if (primary && enabled) c.primary else Color.Transparent
    val edge = when {
        !enabled -> c.outlineVariant
        destructive -> c.error
        else -> c.primary
    }
    val ink = when {
        !enabled -> c.onSurfaceVariant
        primary -> c.onPrimary
        destructive -> c.error
        else -> c.primary
    }
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, edge, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleSmall, color = ink, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun StudioStepBar(level: Int?, steps: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(2.dp)
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (step in 1..steps) {
            Box(
                Modifier
                    .weight(1f)
                    .height(12.dp)
                    .clip(shape)
                    .background(if (level != null && step <= level) colors.primary else colors.outlineVariant),
            )
        }
    }
}

@Composable
internal fun <T> StudioSegmented(
    options: List<T>,
    selected: T?,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
) {
    val c = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .border(1.dp, c.outlineVariant, shape)
            .selectableGroup(),
    ) {
        options.forEachIndexed { i, option ->
            if (i > 0) {
                Box(
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(c.outlineVariant),
                )
            }
            val on = option == selected
            val inner = MaterialTheme.shapes.small
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 48.dp)
                    .then(
                        when {
                            on && primary -> Modifier.background(c.primary)
                            on -> Modifier.border(1.5.dp, c.primary, inner)
                            else -> Modifier
                        },
                    )
                    .selectable(selected = on, role = Role.RadioButton) { if (!on) onSelect(option) }
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(option),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = when {
                        on && primary -> c.onPrimary
                        on -> c.primary
                        else -> c.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun StudioSwitchMark(on: Boolean, enabled: Boolean = true) {
    val c = MaterialTheme.colorScheme
    val track = if (on && enabled) c.primary else Color.Transparent
    val edge = when {
        !enabled -> c.outlineVariant
        on -> c.primary
        else -> c.onSurfaceVariant
    }
    val knob = when {
        !enabled -> c.outlineVariant
        on -> c.onPrimary
        else -> c.onSurfaceVariant
    }
    Box(
        Modifier
            .size(width = 40.dp, height = 24.dp)
            .clip(CircleShape)
            .background(track)
            .border(1.dp, edge, CircleShape)
            .padding(4.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(knob),
        )
    }
}

@Composable
internal fun StudioSwitchRow(
    title: String,
    on: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = on, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, Modifier.weight(1f), color = if (enabled) c.onSurface else c.onSurfaceVariant)
        StudioSwitchMark(on, enabled)
    }
}

@Composable
internal fun <T> StudioTabBar(tabs: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.background(c.surfaceContainerLow)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(c.outlineVariant),
        )
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            for (tab in tabs) {
                val on = tab == selected
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .selectable(selected = on, role = Role.Tab) { onSelect(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(0.5f)
                            .height(2.dp)
                            .background(if (on) c.primary else Color.Transparent),
                    )
                    Text(
                        label(tab),
                        Modifier.padding(horizontal = 4.dp, vertical = 16.dp),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        color = if (on) c.primary else c.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
