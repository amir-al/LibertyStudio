// SPDX-License-Identifier: GPL-3.0-only
package com.oppzippy.openscq30.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val graphiteDark = darkColorScheme(
    primary = Color(0xFFE4E4E7),
    onPrimary = Color(0xFF101012),
    primaryContainer = Color(0xFF303036),
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Color(0xFFD9DADD),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = Color(0xFF27272B),
    onSecondaryContainer = Color(0xFFF4F4F5),
    tertiary = Color(0xFFC6A9FF),
    onTertiary = Color(0xFF211637),
    tertiaryContainer = Color(0xFF30263F),
    onTertiaryContainer = Color(0xFFF0E6FF),
    background = Color(0xFF0B0B0D),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF0B0B0D),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF27272B),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF82828C),
    outlineVariant = Color(0xFF34343A),
    surfaceContainerLowest = Color(0xFF0B0B0D),
    surfaceContainerLow = Color(0xFF18181B),
    surfaceContainer = Color(0xFF202024),
    surfaceContainerHigh = Color(0xFF27272B),
    surfaceContainerHighest = Color(0xFF34343A),
    surfaceDim = Color(0xFF0B0B0D),
    surfaceBright = Color(0xFF34343A),
    inverseSurface = Color(0xFFF2F2F4),
    inverseOnSurface = Color(0xFF18181B),
    inversePrimary = Color(0xFF202024),
)

internal val graphiteLight = lightColorScheme(
    primary = Color(0xFF202024),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E5E9),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF52525B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5E5E9),
    onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF6241A0),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEFE6FF),
    onTertiaryContainer = Color(0xFF342052),
    background = Color(0xFFF2F2F4),
    onBackground = Color(0xFF18181B),
    surface = Color(0xFFF2F2F4),
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFE5E5E9),
    onSurfaceVariant = Color(0xFF62626C),
    outline = Color(0xFF73737D),
    outlineVariant = Color(0xFFD3D3D9),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFEDEDF0),
    surfaceContainerHigh = Color(0xFFE5E5E9),
    surfaceContainerHighest = Color(0xFFDADAE0),
    surfaceDim = Color(0xFFE5E5E9),
    surfaceBright = Color.White,
    inverseSurface = Color(0xFF27272B),
    inverseOnSurface = Color(0xFFF4F4F5),
    inversePrimary = Color(0xFFE4E4E7),
)

private val graphiteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Graphite palette. Keep the existing function name for compatibility with the presentation call sites. */
@Composable
internal fun PrecisionStudioTheme(
    dark: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f,
    content: @Composable () -> Unit,
) {
    val colors = if (dark) graphiteDark else graphiteLight
    val base = MaterialTheme.typography
    val typography = remember(base) {
        base.copy(
            headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp),
            headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5f).sp),
            headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Medium),
            labelSmall = base.labelSmall.copy(letterSpacing = 0.sp),
            labelMedium = base.labelMedium.copy(letterSpacing = 0.sp),
        )
    }
    MaterialTheme(colorScheme = colors, shapes = graphiteShapes, typography = typography) {
        CompositionLocalProvider(
            LocalContentColor provides colors.onSurface,
            LocalTextStyle provides typography.bodyLarge.copy(color = Color.Unspecified),
            content = content,
        )
    }
}
