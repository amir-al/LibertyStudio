// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

// Original schematic paths, not manufacturer photographs or imported assets.
private val budOutline = Path().apply {
    moveTo(40f, 9f)
    cubicTo(58f, 3f, 75f, 15f, 75f, 34f)
    cubicTo(75f, 47f, 63f, 50f, 62f, 62f)
    lineTo(59f, 110f)
    cubicTo(58f, 121f, 43f, 121f, 42f, 110f)
    lineTo(39f, 65f)
    cubicTo(38f, 56f, 16f, 63f, 12f, 48f)
    cubicTo(7f, 33f, 21f, 24f, 29f, 20f)
    cubicTo(34f, 15f, 34f, 11f, 40f, 9f)
    close()
}

@Composable
internal fun LibertyArtwork(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.onSurfaceVariant
    val fill = colors.surfaceContainerHigh
    val accent = colors.primary
    Canvas(modifier) {
        val ratio = minOf(size.width / 300f, size.height / 136f)
        if (ratio <= 0f) return@Canvas
        translate((size.width - 300f * ratio) / 2f, (size.height - 136f * ratio) / 2f) {
            scale(ratio, ratio, pivot = Offset.Zero) {
                val outline = Stroke(1.3f)
                for (i in 0..1) {
                    translate(if (i == 0) 12f else 288f, 0f) {
                        scale(if (i == 0) 1f else -1f, 1f, pivot = Offset.Zero) {
                            drawPath(budOutline, fill)
                            drawPath(budOutline, ink, style = outline)
                            drawOval(
                                colors.surfaceContainerLow,
                                topLeft = Offset(13f, 30f),
                                size = Size(26f, 25f),
                            )
                            drawOval(ink, topLeft = Offset(13f, 30f), size = Size(26f, 25f), style = outline)
                            drawLine(ink, Offset(51f, 67f), Offset(50f, 103f), strokeWidth = 0.8f)
                            drawCircle(accent, 1.8f, Offset(51f, 110f))
                        }
                    }
                }
                val caseTop = Offset(102f, 53f)
                val caseSize = Size(96f, 72f)
                val corner = CornerRadius(23f)
                drawRoundRect(fill, caseTop, caseSize, corner)
                drawRoundRect(ink, caseTop, caseSize, corner, style = outline)
                drawLine(ink, Offset(103f, 83f), Offset(197f, 83f), strokeWidth = 1f)
                drawRoundRect(accent, Offset(144f, 111f), Size(12f, 3f), CornerRadius(1.5f))
            }
        }
    }
}
