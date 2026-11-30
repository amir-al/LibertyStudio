package com.oppzippy.openscq30.ui.devicesettings.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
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
) {
    if (values.size < 2 || maxValue <= minValue) return
    val contentDescription = bands.take(values.size).map { bandHz ->
        if (bandHz < 1000.toUShort()) {
            stringResource(R.string.hz, bandHz.toInt())
        } else {
            stringResource(
                R.string.khz,
                BigDecimal(bandHz.toInt()).scaleByPowerOfTen(-3).stripTrailingZeros().toPlainString(),
            )
        }
    }.withIndex().joinToString(separator = ", ") { (index, bandHz) ->
        "$bandHz: ${BigDecimal(values[index].toInt()).scaleByPowerOfTen(-fractionDigits)}"
    }

    Canvas(modifier, contentDescription) {
        val strokeWidth = strokeWidthDp.toPx()
        val inset = if (selectedBand != null) strokeWidth * 3f else strokeWidth
        val left = inset
        val right = (size.width - inset).coerceAtLeast(left)
        val top = inset
        val bottom = (size.height - inset).coerceAtLeast(top)
        val range = (maxValue - minValue).toFloat()
        fun x(index: Int) = left + (right - left) * index / (values.size - 1)
        fun y(value: Short) = bottom - (bottom - top) * (value.coerceIn(minValue, maxValue) - minValue) / range

        if (drawHorizontalGuide) {
            for (index in 0..4) {
                val guideY = top + (bottom - top) * index / 4
                drawLine(color.copy(alpha = 0.18f), Offset(left, guideY), Offset(right, guideY), 1.dp.toPx())
            }
            if (minValue <= 0 && maxValue >= 0) {
                drawLine(color.copy(alpha = 0.4f), Offset(left, y(0)), Offset(right, y(0)), 1.dp.toPx())
            }
        }
        if (selectedBand != null && minValue <= 0 && maxValue >= 0) {
            val area = Path().apply {
                moveTo(x(0), y(0))
                values.forEachIndexed { index, value -> lineTo(x(index), y(value)) }
                lineTo(x(values.lastIndex), y(0))
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.18f), color.copy(alpha = 0.04f))))
        }
        for (index in 1 until values.size) {
            drawLine(
                color,
                Offset(x(index - 1), y(values[index - 1])),
                Offset(x(index), y(values[index])),
                strokeWidth,
                StrokeCap.Round,
            )
        }
        for (index in values.indices) {
            val center = Offset(x(index), y(values[index]))
            drawCircle(color, strokeWidth * 1.1f, center)
            if (index == selectedBand) {
                drawCircle(
                    color,
                    strokeWidth * 2.5f,
                    center,
                    style = Stroke(strokeWidth),
                )
            }
        }
    }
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
