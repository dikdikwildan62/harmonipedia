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
    primary = RoyalIndigoDark,
    onPrimary = OnRoyalIndigoDark,
    primaryContainer = RoyalIndigoContainerDark,
    onPrimaryContainer = OnRoyalIndigoContainerDark,
    secondary = WarmGoldDark,
    onSecondary = OnWarmGoldDark,
    secondaryContainer = WarmGoldContainerDark,
    onSecondaryContainer = OnWarmGoldContainerDark,
    tertiary = BrightTealDark,
    onTertiary = OnBrightTealDark,
    tertiaryContainer = BrightTealContainerDark,
    onTertiaryContainer = OnBrightTealContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigoLight,
    onPrimary = OnRoyalIndigoLight,
    primaryContainer = RoyalIndigoContainerLight,
    onPrimaryContainer = OnRoyalIndigoContainerLight,
    secondary = WarmGoldLight,
    onSecondary = OnWarmGoldLight,
    secondaryContainer = WarmGoldContainerLight,
    onSecondaryContainer = OnWarmGoldContainerLight,
    tertiary = BrightTealLight,
    onTertiary = OnBrightTealLight,
    tertiaryContainer = BrightTealContainerLight,
    onTertiaryContainer = OnBrightTealContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

val HarmoniPediaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HarmoniPediaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HarmoniPediaTypography,
        shapes = HarmoniPediaShapes,
        content = content
    )
}
