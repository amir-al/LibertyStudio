package com.oppzippy.openscq30.ui.devicesettings.composables

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oppzippy.openscq30.R
import com.oppzippy.openscq30.ui.theme.OpenSCQ30Theme
import java.math.BigDecimal

@Composable
fun ReadOnlyEqualizer(
    modifier: Modifier,
    color: Color,
    bands: List<UShort>,
    values: List<Short>,
    minValue: Short,
    maxValue: Short,
    fractionDigits: Short,
    drawHorizontalGuide: Boolean = true,
    strokeWidthDp: Dp = 2.dp,
    selectedBand: Int? = null,
    describeCurve: Boolean = true,
) {
    if (values.size < 2 || maxValue <= minValue) return
    val accessibility = if (describeCurve) {
        val resources = LocalContext.current.resources
        val locales = LocalConfiguration.current.locales
        val labels = remember(bands, resources, locales) {
            bands.map { frequency ->
                val hz = frequency.toInt()
                if (hz < 1000) {
                    resources.getString(R.string.hz, hz)
                } else {
                    val khz = BigDecimal(hz).scaleByPowerOfTen(-3).stripTrailingZeros().toPlainString()
                    resources.getString(R.string.khz, khz)
                }
            }
        }
        val description = remember(labels, values, fractionDigits) {
            buildString {
                for (index in 0 until minOf(labels.size, values.size)) {
                    if (index > 0) append(", ")
                    append(labels[index]).append(": ")
                    append(BigDecimal(values[index].toInt()).scaleByPowerOfTen(-fractionDigits))
                }
            }
        }
        Modifier.semantics { contentDescription = description }
    } else {
        Modifier
    }

    Spacer(
        modifier.then(accessibility).drawWithCache {
            val strokeWidth = strokeWidthDp.toPx()
            val inset = if (selectedBand != null) strokeWidth * 3f else strokeWidth
            val left = inset
            val right = (size.width - inset).coerceAtLeast(left)
            val top = inset
            val bottom = (size.height - inset).coerceAtLeast(top)
            val range = (maxValue - minValue).toFloat()
            fun x(index: Int) = left + (right - left) * index / (values.size - 1)
            fun y(value: Short) = bottom - (bottom - top) * (value.coerceIn(minValue, maxValue) - minValue) / range

            val points = values.mapIndexed { index, value -> Offset(x(index), y(value)) }
            val curve = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (index in 1 until points.size) lineTo(points[index].x, points[index].y)
            }
            val hasZero = minValue <= 0 && maxValue >= 0
            val area = if (selectedBand != null && hasZero) {
                Path().apply {
                    moveTo(x(0), y(0))
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(x(values.lastIndex), y(0))
                    close()
                }
            } else {
                null
            }
            val lineStyle = Stroke(strokeWidth, cap = StrokeCap.Round)
            val markerStyle = Stroke(strokeWidth)
            onDrawBehind {
                if (drawHorizontalGuide) {
                    for (index in 0..4) {
                        val guideY = top + (bottom - top) * index / 4
                        drawLine(color.copy(alpha = 0.18f), Offset(left, guideY), Offset(right, guideY), 1.dp.toPx())
                    }
                    if (hasZero) {
                        drawLine(
                            color.copy(alpha = 0.4f),
                            Offset(left, y(0)),
                            Offset(right, y(0)),
                            1.dp.toPx(),
                        )
                    }
                }
                if (area != null) drawPath(area, color.copy(alpha = 0.12f))
                drawPath(curve, color, style = lineStyle)
                if (describeCurve) points.forEach { drawCircle(color, strokeWidth * 1.1f, it) }
                selectedBand?.let { points.getOrNull(it) }?.let { center ->
                    drawCircle(
                        color,
                        strokeWidth * 2.5f,
                        center,
                        style = markerStyle,
                    )
                }
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewEqualizer() {
    val bands = listOf<UShort>(100u, 200u, 400u, 800u, 1600u, 3200u, 6400u, 12000u)
    OpenSCQ30Theme {
        Surface {
            ReadOnlyEqualizer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                color = MaterialTheme.colorScheme.onSurface,
                bands = bands,
                values = listOf(60, -60, 30, -30, 120, -120, 0, 0),
                minValue = -120,
                maxValue = 134,
                fractionDigits = 1,
            )
        }
    }
}
