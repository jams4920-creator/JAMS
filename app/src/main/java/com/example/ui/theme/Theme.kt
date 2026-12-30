package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.ThemePreference

private val AlbaDarkColors = darkColorScheme(
    primary = AmberGold,
    onPrimary = ObsidianBg,
    primaryContainer = AmberContainer,
    onPrimaryContainer = AmberGlow,
    secondary = CelestialTeal,
    onSecondary = ObsidianBg,
    secondaryContainer = CelestialTealContainer,
    onSecondaryContainer = CelestialTeal,
    tertiary = DawnCoral,
    onTertiary = ObsidianBg,
    tertiaryContainer = DawnCoralContainer,
    onTertiaryContainer = DawnCoral,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = IvoryMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianSurfaceHighest,
    error = DawnCoral,
    onError = ObsidianBg
)

private val AlbaLightColors = lightColorScheme(
    primary = AmberLightPrimary,
    onPrimary = PaperSurface,
    primaryContainer = AmberLightContainer,
    onPrimaryContainer = InkText,
    secondary = TealLightAccent,
    onSecondary = PaperSurface,
    secondaryContainer = PaperSurfaceHigh,
    onSecondaryContainer = TealLightAccent,
    tertiary = DawnCoral,
    onTertiary = PaperSurface,
    background = PaperBg,
    onBackground = InkText,
    surface = PaperSurface,
    onSurface = InkText,
    surfaceVariant = PaperSurfaceHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperBg,
    surfaceContainer = PaperSurfaceHigh,
    surfaceContainerHigh = PaperSurfaceHighest,
    surfaceContainerHighest = PaperSurfaceHighest,
    outline = PaperOutline,
    outlineVariant = PaperSurfaceHighest,
    error = DawnCoral,
    onError = PaperSurface
)

val AlbaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AlbaTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDark) AlbaDarkColors else AlbaLightColors,
        typography = AlbaTypography,
        shapes = AlbaShapes,
        content = content
    )
}
