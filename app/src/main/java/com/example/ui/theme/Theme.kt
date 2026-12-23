package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = VetTealDark,
    onPrimary = VetTealOnContainer,
    primaryContainer = VetTealDarkContainer,
    onPrimaryContainer = VetTealContainer,
    secondary = OchreDark,
    onSecondary = OchreOnContainer,
    secondaryContainer = OchreDarkContainer,
    onSecondaryContainer = OchreContainer,
    tertiary = SlateDark,
    onTertiary = SlateOnTertiaryContainer,
    tertiaryContainer = SlateDarkContainer,
    onTertiaryContainer = SlateContainer,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    error = AlertRed,
    onError = VetTealOnPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = VetTealPrimary,
    onPrimary = VetTealOnPrimary,
    primaryContainer = VetTealContainer,
    onPrimaryContainer = VetTealOnContainer,
    secondary = OchreSecondary,
    onSecondary = OchreOnSecondary,
    secondaryContainer = OchreContainer,
    onSecondaryContainer = OchreOnContainer,
    tertiary = SlateTertiary,
    onTertiary = SlateOnTertiary,
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = SlateOnTertiaryContainer,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = AlertRed,
    onError = VetTealOnPrimary,
    errorContainer = AlertRedBg,
    onErrorContainer = AlertRed
)

val ExGratiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ExGratiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ExGratiaShapes,
        content = content
    )
}
