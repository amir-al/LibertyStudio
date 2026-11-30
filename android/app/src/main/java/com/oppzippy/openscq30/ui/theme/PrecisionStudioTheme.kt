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
 * the visual identity stays monochrome while the user's light/dark preference is respected.
 */
private val graphiteDark = darkColorScheme(
    primary = Color(0xFFF4F5F6),
    onPrimary = Color(0xFF0A0B0D),
    primaryContainer = Color(0xFF262A2F),
    onPrimaryContainer = Color(0xFFF5F6F7),
    secondary = Color(0xFFB8BDC5),
    onSecondary = Color(0xFF111317),
    secondaryContainer = Color(0xFF1C2025),
    onSecondaryContainer = Color(0xFFE7E9EC),
    background = Color(0xFF08090B),
    onBackground = Color(0xFFF4F5F6),
    surface = Color(0xFF08090B),
    onSurface = Color(0xFFF4F5F6),
    onSurfaceVariant = Color(0xFF9CA2AB),
    outline = Color(0xFF555C65),
    outlineVariant = Color(0xFF272C32),
    surfaceContainerLowest = Color(0xFF050607),
    surfaceContainerLow = Color(0xFF101215),
    surfaceContainer = Color(0xFF15181C),
    surfaceContainerHigh = Color(0xFF1C2025),
    surfaceContainerHighest = Color(0xFF252A30),
)

private val graphiteLight = lightColorScheme(
    primary = Color(0xFF111317),
    onPrimary = Color(0xFFF8F8F7),
    primaryContainer = Color(0xFFE5E7E9),
    onPrimaryContainer = Color(0xFF111317),
    secondary = Color(0xFF575D65),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECEEF0),
    onSecondaryContainer = Color(0xFF202328),
    background = Color(0xFFF7F7F5),
    onBackground = Color(0xFF111317),
    surface = Color(0xFFF7F7F5),
    onSurface = Color(0xFF111317),
    onSurfaceVariant = Color(0xFF626870),
    outline = Color(0xFF858B93),
    outlineVariant = Color(0xFFD8DBDE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F1F1),
    surfaceContainer = Color(0xFFE9EAEB),
    surfaceContainerHigh = Color(0xFFE2E4E5),
    surfaceContainerHighest = Color(0xFFD9DCDE),
)

private val graphiteShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
internal fun GraphiteStudioTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val dark = darkTheme ?: (MaterialTheme.colorScheme.background.luminance() < 0.5f)
    val base = MaterialTheme.typography
    val typography = remember(base) {
        base.copy(
            displaySmall = base.displaySmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp),
            headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp),
            headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.35).sp),
            headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
            labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.25.sp),
            labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.35.sp),
        )
    }
    MaterialTheme(
        colorScheme = if (dark) graphiteDark else graphiteLight,
        shapes = graphiteShapes,
        typography = typography,
        content = content,
    )
}

/** Compatibility alias while the old Precision Studio call sites are migrated. */
@Composable
internal fun PrecisionStudioTheme(content: @Composable () -> Unit) {
    GraphiteStudioTheme(content = content)
}
