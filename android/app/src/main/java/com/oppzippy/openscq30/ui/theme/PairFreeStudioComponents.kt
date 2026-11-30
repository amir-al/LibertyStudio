// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from PairFree by Omega-Destroyer and contributors, commit e420b72761da69b70a085c4ed8d646415606e825.
// Components.kt: Panel, AppButton, StepBar, Segmented, SwitchMark, SwitchRow, ValueRow, Text, AppDialog, RadioMark.
// ConnectedScreen.kt: TabBar. Original license: GPL-3.0-or-later.
// Adaptation: map Look tokens to existing MaterialTheme; omit other looks and protocol dependencies.
package com.oppzippy.openscq30.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
internal fun StudioPanel(
    modifier: Modifier = Modifier,
    spacing: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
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
        primary -> studioPrimaryInk(c.primary, c.onPrimary)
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

/** Choose a readable foreground even if an enclosing theme provides an inconsistent pair. */
internal fun studioPrimaryInk(fill: Color, preferred: Color): Color {
    fun ratio(other: Color): Float {
        val a = fill.luminance()
        val b = other.luminance()
        return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
    }
    if (ratio(preferred) >= 4.5f) return preferred
    return if (ratio(Color.Black) >= ratio(Color.White)) Color.Black else Color.White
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
    primary: Boolean = false,
) {
    val c = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val labels = options.map { label(it) }
        val measurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.bodyMedium
        val longest = labels.maxOfOrNull { text ->
            measurer.measure(AnnotatedString(text), style = style, softWrap = false).size.width
        } ?: 0
        val perOption = with(density) { maxWidth.toPx() } / options.size.coerceAtLeast(1)
        val horizontalPadding = with(density) { 12.dp.toPx() }
        if (density.fontScale > 1.3f || perOption < longest + horizontalPadding) {
            Column(
                Modifier.fillMaxWidth().clip(shape).border(1.dp, c.outlineVariant, shape).selectableGroup(),
            ) {
                options.forEachIndexed { index, option ->
                    val on = option == selected
                    if (index > 0) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVariant))
                    }
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .then(if (on) Modifier.border(1.5.dp, c.primary, shape) else Modifier)
                            .selectable(selected = on, role = Role.RadioButton) { if (!on) onSelect(option) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        StudioInk(labels[index], color = if (on) c.primary else c.onSurface)
                    }
                }
            }
        } else {
            Row(
                Modifier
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
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        StudioInk(
                            labels[i],
                            style = MaterialTheme.typography.bodyMedium,
                            color = when {
                                on && primary -> studioPrimaryInk(c.primary, c.onPrimary)
                                on -> c.primary
                                else -> c.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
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
        StudioInk(title, Modifier.weight(1f), color = if (enabled) c.onSurface else c.onSurfaceVariant)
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
                        .heightIn(min = 48.dp)
                        .testTag("studioTab:${label(tab)}")
                        .selectable(selected = on, role = Role.Tab) { if (!on) onSelect(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(0.5f)
                            .height(2.dp)
                            .background(if (on) c.primary else Color.Transparent),
                    )
                    StudioInk(
                        label(tab),
                        Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = if (on) c.primary else c.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** PairFree's BasicText-based text treatment, with explicit foreground colour. */
@Composable
private fun StudioInk(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign? = null,
) {
    BasicText(text, modifier, style.copy(color = color, textAlign = textAlign ?: style.textAlign))
}

/** Adapted from PairFree Components.kt ValueRow: a setting is a row, not a filled button. */
@Composable
internal fun StudioValueRow(
    title: String?,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (title != null) {
            StudioInk(title, Modifier.weight(1f))
        }
        StudioInk(
            value,
            Modifier.weight(if (title == null) 1f else 0.9f),
            color = if (enabled) c.primary else c.onSurfaceVariant,
            textAlign = if (title == null) TextAlign.Start else TextAlign.End,
        )
        StudioInk("›", style = MaterialTheme.typography.titleLarge, color = c.onSurfaceVariant)
    }
}

/**
 * PairFree's thin track and round knob, using Material's native Slider for touch, focus,
 * snapping and accessibility. No custom pointer handlers or competing scroll gestures.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StudioSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    origin: Float = valueRange.start,
    enabled: Boolean = true,
) {
    if (valueRange.endInclusive <= valueRange.start || !value.isFinite()) return
    val c = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val accent = if (enabled) c.primary else c.outline
    Slider(
        value = value.coerceIn(valueRange),
        valueRange = valueRange,
        steps = steps.coerceAtLeast(0),
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        thumb = {
            Box(
                Modifier.size(20.dp).clip(CircleShape).background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(c.surface))
            }
        },
        track = { current ->
            val span = valueRange.endInclusive - valueRange.start
            val fraction = ((current.value - valueRange.start) / span).coerceIn(0f, 1f)
            val from = ((origin - valueRange.start) / span).coerceIn(0f, 1f)
            Canvas(Modifier.fillMaxWidth().height(4.dp)) {
                val y = size.height / 2f
                val left = Offset(0f, y)
                val right = Offset(size.width, y)
                fun x(f: Float) = size.width * (if (rtl) 1f - f else f)
                drawLine(c.outlineVariant, left, right, 4.dp.toPx(), StrokeCap.Round)
                drawLine(accent, Offset(x(from), y), Offset(x(fraction), y), 4.dp.toPx(), StrokeCap.Round)
            }
        },
    )
}

@Composable
internal fun StudioDialog(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(c.surfaceContainerHigh)
                .border(1.dp, c.outlineVariant, shape)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StudioInk(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

@Composable
private fun StudioRadioMark(on: Boolean) {
    val c = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(20.dp)
            .border(1.5.dp, if (on) c.primary else c.onSurfaceVariant, CircleShape)
            .padding(5.dp),
    ) {
        if (on) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(c.primary),
            )
        }
    }
}

/** PairFree PickerDialog adapted to lazy rows for the larger OpenSCQ30 preset catalogues. */
@Composable
internal fun StudioPickerDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
    repeatSelected: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    StudioDialog(title, onDismiss) {
        LazyColumn(Modifier.heightIn(max = 360.dp).selectableGroup()) {
            itemsIndexed(options) { index, label ->
                val selected = index == selectedIndex
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .selectable(selected = selected, role = Role.RadioButton) {
                            onDismiss()
                            if (!selected || repeatSelected) onPick(index)
                        }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StudioRadioMark(selected)
                    StudioInk(label, Modifier.weight(1f), color = if (selected) colors.primary else colors.onSurface)
                }
            }
        }
        StudioButton("Close", onDismiss, Modifier.fillMaxWidth())
    }
}

/** Slot adapter: existing confirmation callbacks remain in their original screens. */
@Composable
internal fun StudioAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit = {},
) {
    val c = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            Modifier.fillMaxWidth().clip(shape).background(c.surfaceContainerHigh)
                .border(1.dp, c.outlineVariant, shape).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CompositionLocalProvider(LocalContentColor provides c.onSurface) {
                androidx.compose.material3.ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() }
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) { text() }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dismissButton()
                    confirmButton()
                }
            }
        }
    }
}
