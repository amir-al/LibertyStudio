// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val precisionDark = darkColorScheme(
    primary = Color(0xFFFFC16C),
    onPrimary = Color(0xFF211400),
    primaryContainer = Color(0xFF4A3213),
    onPrimaryContainer = Color(0xFFFFDDB0),
    secondary = Color(0xFFC9B89F),
    onSecondary = Color(0xFF30271B),
    secondaryContainer = Color(0xFF392D1B),
    onSecondaryContainer = Color(0xFFFFDDB0),
    background = Color(0xFF101214),
    onBackground = Color(0xFFECEAE5),
    surface = Color(0xFF101214),
    onSurface = Color(0xFFECEAE5),
    onSurfaceVariant = Color(0xFFB2B7BF),
    outline = Color(0xFF777D86),
    outlineVariant = Color(0xFF343A41),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF181B1F),
    surfaceContainer = Color(0xFF202429),
    surfaceContainerHigh = Color(0xFF282D33),
    surfaceContainerHighest = Color(0xFF323840),
)

private val precisionLight = lightColorScheme(
    primary = Color(0xFF805100),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2B6),
    onPrimaryContainer = Color(0xFF302000),
    secondary = Color(0xFF6A5940),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF2E4CD),
    onSecondaryContainer = Color(0xFF362710),
    background = Color(0xFFF3F1EB),
    onBackground = Color(0xFF21252A),
    surface = Color(0xFFF3F1EB),
    onSurface = Color(0xFF21252A),
    onSurfaceVariant = Color(0xFF515961),
    outline = Color(0xFF747C85),
    outlineVariant = Color(0xFFCDD0D0),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFBF7),
    surfaceContainer = Color(0xFFECE9E1),
    surfaceContainerHigh = Color(0xFFE4E1D9),
    surfaceContainerHighest = Color(0xFFDBD8D0),
)

private val precisionShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

/** A shared, static palette. System/app light and dark preference is retained. */
@Composable
internal fun PrecisionStudioTheme(content: @Composable () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val base = MaterialTheme.typography
    val typography = remember(base) {
        base.copy(
            labelSmall = base.labelSmall.copy(fontFamily = FontFamily.Monospace),
            labelMedium = base.labelMedium.copy(fontFamily = FontFamily.Monospace),
            headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        )
    }
    MaterialTheme(
        colorScheme = if (dark) precisionDark else precisionLight,
        shapes = precisionShapes,
        typography = typography,
        content = content,
    )
}
