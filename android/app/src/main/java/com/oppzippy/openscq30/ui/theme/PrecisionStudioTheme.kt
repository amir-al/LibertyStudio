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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Graphite is Liberty Studio's product UI. It deliberately avoids dynamic accent colours:
 * one true background, quiet tonal surfaces, bright monochrome actions, and large type.
 * Nothing/Samsung are visual benchmarks only; no proprietary assets or layouts are copied.
 */
private val graphiteDark = darkColorScheme(
    primary = Color(0xFFF6F6F2),
    onPrimary = Color(0xFF09090B),
    primaryContainer = Color(0xFF2A2A2E),
    onPrimaryContainer = Color(0xFFF6F6F2),
    secondary = Color(0xFFB7B7BD),
    onSecondary = Color(0xFF111114),
    secondaryContainer = Color(0xFF1E1E22),
    onSecondaryContainer = Color(0xFFE7E7EA),
    background = Color(0xFF080809),
    onBackground = Color(0xFFF4F4F1),
    surface = Color(0xFF080809),
    onSurface = Color(0xFFF4F4F1),
    onSurfaceVariant = Color(0xFFA3A3AA),
    outline = Color(0xFF55555D),
    outlineVariant = Color(0xFF2B2B30),
    surfaceContainerLowest = Color(0xFF050506),
    surfaceContainerLow = Color(0xFF111113),
    surfaceContainer = Color(0xFF17171A),
    surfaceContainerHigh = Color(0xFF1D1D21),
    surfaceContainerHighest = Color(0xFF27272C),
)

private val graphiteLight = lightColorScheme(
    primary = Color(0xFF111113),
    onPrimary = Color(0xFFF9F9F6),
    primaryContainer = Color(0xFFDFDFDC),
    onPrimaryContainer = Color(0xFF111113),
    secondary = Color(0xFF5C5C63),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8E8E5),
    onSecondaryContainer = Color(0xFF1B1B1E),
    background = Color(0xFFF6F6F2),
    onBackground = Color(0xFF111113),
    surface = Color(0xFFF6F6F2),
    onSurface = Color(0xFF111113),
    onSurfaceVariant = Color(0xFF66666D),
    outline = Color(0xFF8A8A90),
    outlineVariant = Color(0xFFD8D8D4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEEEEA),
    surfaceContainer = Color(0xFFE8E8E4),
    surfaceContainerHigh = Color(0xFFE1E1DD),
    surfaceContainerHighest = Color(0xFFD8D8D4),
)

private val graphiteShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp),
)

@Composable
internal fun GraphiteStudioTheme(darkTheme: Boolean? = null, content: @Composable () -> Unit) {
    val dark = darkTheme ?: (MaterialTheme.colorScheme.background.luminance() < 0.5f)
    val base = MaterialTheme.typography
    val typography = remember(base) {
        base.copy(
            displaySmall = base.displaySmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-1.1).sp),
            headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.75).sp),
            headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.45).sp),
            headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
            titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp),
            titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
            labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.15.sp),
            labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
        )
    }
    MaterialTheme(
        colorScheme = if (dark) graphiteDark else graphiteLight,
        shapes = graphiteShapes,
        typography = typography,
        content = content,
    )
}

@Composable
internal fun PrecisionStudioTheme(content: @Composable () -> Unit) {
    GraphiteStudioTheme(content = content)
}
