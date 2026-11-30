// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from PairFree by Omega-Destroyer and contributors, e420b72761da69b70a085c4ed8d646415606e825.
// assets/devices/soundcore/liberty/studio/{bud,case}.svg; tools/device_art/soundcore/liberty.json.
// The upstream family art maps A3947 to a Liberty 5 bud and Liberty 4 Pro case.
// This is an illustrative family silhouette, not a model-exact A3947 rendering.
package com.oppzippy.openscq30.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

private fun path(vararg commands: String) = PathParser().parsePathString(commands.joinToString("")).toPath()

private val budOutline = path(
    "M56.5 4.6C58.7 4.5 61.7 4.6 64.1 5.5C66.5 6.3 69.1 7.9 70.9 9.5C72.6 11.2 73.8 13.1 74.9 15.3",
    "C75.9 17.6 76.8 20.8 77.1 23.0C77.4 25.1 77.1 26.6 76.7 28.4C76.3 30.2 76.4 31.2 74.9 33.7",
    "C73.4 36.3 69.3 35.2 67.7 43.6C66.1 52.0 66.3 76.5 65.5 84.0C64.6 91.5 64.1 87.5 62.8 88.5",
    "C61.4 89.6 59.2 90.3 57.4 90.3C55.6 90.3 53.4 89.6 52.0 88.5C50.6 87.4 49.7 89.3 48.9 83.6",
    "C48.0 77.8 49.2 58.5 47.1 53.9C45.0 49.4 39.4 56.0 36.3 56.2C33.2 56.3 30.7 56.1 28.2 54.8",
    "C25.7 53.6 23.1 51.0 21.5 48.6C19.9 46.1 19.0 42.6 18.8 40.0C18.6 37.5 18.9 35.7 20.1 33.3",
    "C21.3 30.9 23.7 27.7 26.0 25.7C28.3 23.7 31.7 23.3 34.0 21.2C36.4 19.1 38.0 15.2 39.9 13.1",
    "C41.8 11.0 43.5 9.8 45.3 8.6C47.1 7.4 48.8 6.6 50.7 5.9C52.5 5.2 54.2 4.6 56.5 4.6Z",
)

private val caseOutline = path(
    "M17.0 35.3C17.2 30.1 18.0 27.9 18.5 25.6C19.0 23.3 19.2 23.0 19.8 21.6",
    "C20.4 20.2 20.8 19.1 22.1 17.4C23.4 15.6 25.6 12.6 27.8 10.8C30.0 9.0 33.3 7.5 35.2 6.6",
    "C37.1 5.7 37.8 5.7 39.4 5.3C41.1 5.0 40.5 4.7 45.1 4.5C49.7 4.2 61.7 4.0 67.1 4.0",
    "C72.5 4.1 74.7 4.2 77.7 4.7C80.7 5.1 82.9 5.9 85.1 6.8C87.2 7.6 88.9 8.6 90.6 9.7",
    "C92.3 10.9 93.8 12.2 95.2 13.8C96.6 15.3 98.0 17.4 99.0 19.3C100.1 21.2 100.7 22.6 101.4 25.2",
    "C102.0 27.8 102.6 30.3 102.8 34.9C103.1 39.5 103.2 48.4 103.0 52.9",
    "C102.9 57.3 102.6 59.0 102.2 61.5C101.8 64.0 101.3 65.9 100.5 67.9C99.7 69.9 99.0 71.6 97.6 73.6",
    "C96.1 75.5 94.0 77.8 92.1 79.5C90.1 81.1 89.1 81.7 85.9 83.5C82.8 85.3 76.2 88.8 73.2 90.1",
    "C70.3 91.4 71.5 91.0 68.2 91.3C64.9 91.6 57.0 91.9 53.4 92.0C49.7 92.0 48.6 91.9 46.4 91.5",
    "C44.2 91.2 41.9 90.5 40.1 89.9C38.2 89.2 36.9 88.7 35.4 87.7C33.9 86.8 32.9 86.0 31.0 83.9",
    "C29.1 81.9 25.8 78.0 24.0 75.5C22.2 72.9 20.9 70.8 20.0 68.7C19.0 66.7 18.7 65.2 18.3 63.2",
    "C17.9 61.3 17.7 61.7 17.4 57.1C17.2 52.4 16.8 40.6 17.0 35.3Z",
)

private val caseHighlight = path(
    "M24.2 28.6C24.4 28.0 24.8 26.3 25.3 25.2C25.8 24.0 26.1 23.1 27.3 21.5",
    "C28.4 20.0 30.3 17.4 32.2 15.9C34.1 14.3 36.9 13.0 38.6 12.2C40.2 11.5 41.6 11.3 42.2 11.2",
)

private val caseAccent = path(
    "M63.1 46.3C63.1 46.9 62.9 47.4 62.7 48.0C62.4 48.6 62.0 49.2 61.6 49.7",
    "C61.2 50.1 60.7 50.5 60.1 50.7C59.6 51.0 58.8 51.2 58.2 51.2C57.6 51.2 57.1 51.0 56.5 50.7",
    "C56.0 50.5 55.5 50.1 55.1 49.7C54.6 49.2 54.3 48.6 54.0 48.0C53.8 47.4 53.6 46.9 53.6 46.3",
    "C53.6 45.7 53.8 45.0 54.0 44.4C54.3 43.8 54.6 43.3 55.1 42.9C55.5 42.5 56.0 42.1 56.5 41.9",
    "C57.1 41.6 57.6 41.4 58.2 41.4C58.8 41.4 59.6 41.6 60.1 41.9C60.7 42.1 61.2 42.5 61.6 42.9",
    "C62.0 43.3 62.4 43.8 62.7 44.4C62.9 45.0 63.1 45.7 63.1 46.3Z",
)

@Composable
internal fun LibertyArtwork(modifier: Modifier = Modifier, showCase: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val ratio = minOf(size.width / 300f, size.height / 96f)
        if (ratio <= 0f) return@Canvas
        translate((size.width - 300f * ratio) / 2f, (size.height - 96f * ratio) / 2f) {
            scale(ratio, ratio, pivot = Offset.Zero) {
                val outline = Stroke(0.7f)
                val shell = Brush.linearGradient(
                    listOf(Color(0xFF55555C), Color(0xFF232329), Color(0xFF111114)),
                    start = Offset(18f, 5f),
                    end = Offset(80f, 90f),
                )
                for (i in 0..1) {
                    val left = if (showCase) 2f else 44f
                    translate(if (i == 0) left else 300f - left, 0f) {
                        scale(if (i == 0) 1f else -1f, 1f, pivot = Offset.Zero) {
                            drawPath(budOutline, shell)
                            drawPath(budOutline, Color(0xFF777780), style = outline)
                            drawCircle(Color(0xFF101014), 9f, Offset(35f, 40f))
                            drawCircle(Color(0xFF62626A), 9f, Offset(35f, 40f), style = outline)
                            drawLine(Color(0xFF66666F), Offset(56f, 53f), Offset(56f, 78f), 1f)
                        }
                    }
                }
                if (showCase) {
                    translate(90f, 0f) {
                        drawPath(
                            caseOutline,
                            Brush.verticalGradient(
                                listOf(Color(0xFF55555D), Color(0xFF25252B), Color(0xFF111114)),
                                startY = 4f,
                                endY = 92f,
                            ),
                        )
                        drawPath(caseOutline, Color(0xFF777780), style = outline)
                        drawPath(caseHighlight, Color(0xFF909098), style = Stroke(1f))
                        drawPath(caseAccent, Color(0xFF44444B))
                        drawCircle(colors.primary, 1.7f, Offset(60f, 68f))
                    }
                }
            }
        }
    }
}
