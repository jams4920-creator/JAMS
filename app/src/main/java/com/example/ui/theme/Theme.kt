package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.model.CornerStyle
import com.example.model.ThemeSpec

private fun onColorFor(color: Color): Color =
    if (color.luminance() > 0.45f) Color(0xFF0A1014) else Color(0xFFFAFBFD)

fun buildColorScheme(spec: ThemeSpec): ColorScheme {
    val palette = spec.palette
    val rawPrimary = Color(palette.primary)
    val rawSecondary = Color(palette.secondary)
    val rawAccent = Color(palette.accent)

    return if (spec.isDark) {
        val bg = lerp(Color(0xFF07090F), Color(palette.bgTop), 0.35f)
        val surface = lerp(bg, Color(0xFF171E2E), 0.42f)
        val surfaceVar = lerp(bg, Color(0xFF212B42), 0.48f)
        val surfaceHigh = lerp(bg, Color(0xFF2C3854), 0.56f)
        val outline = lerp(surfaceHigh, Color(0xFF6B7B9E), 0.45f)
        val outlineSubtle = lerp(surfaceVar, outline, 0.40f)
        val primary = if (rawPrimary.luminance() < 0.25f) lerp(rawPrimary, Color.White, 0.35f) else rawPrimary
        val secondary = if (rawSecondary.luminance() < 0.22f) lerp(rawSecondary, Color.White, 0.35f) else rawSecondary
        val primaryContainer = lerp(bg, primary, 0.22f)
        val secondaryContainer = lerp(bg, secondary, 0.22f)

        darkColorScheme(
            primary = primary,
            onPrimary = onColorFor(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(primary, Color.White, 0.25f),
            secondary = secondary,
            onSecondary = onColorFor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(secondary, Color.White, 0.25f),
            tertiary = rawAccent,
            onTertiary = onColorFor(rawAccent),
            background = bg,
            onBackground = Color(0xFFF3F6FC),
            surface = surface,
            onSurface = Color(0xFFF3F6FC),
            surfaceVariant = surfaceVar,
            onSurfaceVariant = Color(0xFFA7B2CC),
            surfaceContainerLowest = bg,
            surfaceContainerLow = surface,
            surfaceContainer = surfaceVar,
            surfaceContainerHigh = surfaceHigh,
            outline = outline,
            outlineVariant = outlineSubtle,
            error = DangerRose,
            onError = bg
        )
    } else {
        val bg = if (Color(palette.bgTop).luminance() > 0.7f) {
            Color(palette.bgTop)
        } else {
            lerp(Color(0xFFF9F8F5), rawPrimary, 0.04f)
        }
        val surface = Color(0xFFFFFFFF)
        val surfaceVar = lerp(bg, rawPrimary, 0.07f)
        val surfaceHigh = lerp(bg, rawPrimary, 0.13f)
        val outline = lerp(bg, Color(0xFF6B7280), 0.38f)
        val outlineSubtle = lerp(bg, Color(0xFF6B7280), 0.16f)
        val primary = if (rawPrimary.luminance() > 0.55f) lerp(rawPrimary, Color(0xFF151922), 0.45f) else rawPrimary
        val secondary = if (rawSecondary.luminance() > 0.55f) lerp(rawSecondary, Color(0xFF1D222E), 0.42f) else rawSecondary
        val primaryContainer = lerp(Color.White, primary, 0.16f)
        val secondaryContainer = lerp(Color.White, secondary, 0.16f)

        lightColorScheme(
            primary = primary,
            onPrimary = onColorFor(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(primary, Color.Black, 0.35f),
            secondary = secondary,
            onSecondary = onColorFor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(secondary, Color.Black, 0.35f),
            tertiary = rawAccent,
            onTertiary = onColorFor(rawAccent),
            background = bg,
            onBackground = Color(0xFF181C21),
            surface = surface,
            onSurface = Color(0xFF181C21),
            surfaceVariant = surfaceVar,
            onSurfaceVariant = Color(0xFF565E6B),
            surfaceContainerLowest = bg,
            surfaceContainerLow = lerp(bg, surface, 0.6f),
            surfaceContainer = surfaceVar,
            surfaceContainerHigh = surfaceHigh,
            outline = outline,
            outlineVariant = outlineSubtle,
            error = Color(0xFFC6394F),
            onError = Color.White
        )
    }
}

fun buildShapes(cornerStyle: CornerStyle): Shapes = Shapes(
    small = RoundedCornerShape((cornerStyle.iconDp / 2).coerceAtLeast(4).dp),
    medium = RoundedCornerShape(cornerStyle.buttonDp.dp),
    large = RoundedCornerShape(cornerStyle.cardDp.dp),
    extraLarge = RoundedCornerShape((cornerStyle.cardDp + 6).dp)
)

@Composable
fun AetherTheme(
    activeTheme: ThemeSpec = ThemeSpec(),
    content: @Composable () -> Unit
) {
    val colorScheme = remember(activeTheme.paletteId, activeTheme.isDark) {
        buildColorScheme(activeTheme)
    }
    val typography = remember(activeTheme.fontStyle) {
        buildAppTypography(activeTheme.fontStyle)
    }
    val shapes = remember(activeTheme.cornerStyle) {
        buildShapes(activeTheme.cornerStyle)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}
