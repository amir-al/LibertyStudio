// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.devicesettings.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

internal fun eqBandAt(x: Float, width: Float, count: Int): Int {
    if (count < 2 || width <= 0f || !x.isFinite() || !width.isFinite()) return 0
    return ((x / width).coerceIn(0f, 1f) * (count - 1)).roundToInt()
}

internal fun eqGainAt(y: Float, height: Float, min: Short, max: Short): Short {
    if (height <= 0f || !y.isFinite() || !height.isFinite() || max <= min) return min
    return (max - (y / height).coerceIn(0f, 1f) * (max - min)).roundToInt().toShort()
}

@Composable
internal fun EditableEqGraph(
    values: List<Short>,
    min: Short,
    max: Short,
    selected: Int,
    onSelect: (Int) -> Unit,
    onEdit: (Int, Short) -> Unit,
) {
    val count = values.size
    if (count < 2 || max <= min) return
    val accent = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outlineVariant
    val selectBand by rememberUpdatedState(onSelect)
    val editBand by rememberUpdatedState(onEdit)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(164.dp)
            .pointerInput(count) {
                detectTapGestures { point ->
                    val inset = 12.dp.toPx()
                    selectBand(eqBandAt(point.x - inset, size.width - 2 * inset, count))
                }
            }
            .pointerInput(count, min, max) {
                val inset = 12.dp.toPx()
                var band = 0
                detectDragGestures(
                    onDragStart = { point ->
                        band = eqBandAt(point.x - inset, size.width - 2 * inset, count)
                        editBand(band, eqGainAt(point.y - inset, size.height - 2 * inset, min, max))
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        editBand(band, eqGainAt(change.position.y - inset, size.height - 2 * inset, min, max))
                    },
                )
            },
    ) {
        val inset = 12.dp.toPx()
        val width = (size.width - 2 * inset).coerceAtLeast(1f)
        val height = (size.height - 2 * inset).coerceAtLeast(1f)
        fun x(index: Int): Float = inset + width * index / (count - 1)
        fun y(value: Short): Float = inset + height * (max - value.coerceIn(min, max)) / (max - min)
        for (index in 0..4) {
            val lineY = inset + height * index / 4
            drawLine(guide, Offset(inset, lineY), Offset(inset + width, lineY), strokeWidth = 1.dp.toPx())
        }
        if (min <= 0 && max >= 0) {
            drawLine(guide, Offset(inset, y(0)), Offset(inset + width, y(0)), strokeWidth = 2.dp.toPx())
        }
        drawLine(
            accent.copy(alpha = 0.35f),
            Offset(x(selected), inset),
            Offset(x(selected), inset + height),
            strokeWidth = 1.dp.toPx(),
        )
        for (index in 1 until count) {
            drawLine(
                accent,
                Offset(x(index - 1), y(values[index - 1])),
                Offset(x(index), y(values[index])),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        for (index in values.indices) {
            drawCircle(
                color = accent,
                radius = if (index == selected) 7.dp.toPx() else 4.dp.toPx(),
                center = Offset(x(index), y(values[index])),
            )
        }
    }
}
