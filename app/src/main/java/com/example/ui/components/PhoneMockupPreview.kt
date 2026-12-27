package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockStyle
import com.example.model.CornerStyle
import com.example.model.IconStyle
import com.example.model.ThemeSpec
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.buildColorScheme
import com.example.ui.theme.displayFontFor

enum class PhonePreviewMode(@param:androidx.annotation.StringRes val labelRes: Int) {
    HOME(R.string.preview_home),
    LOCK(R.string.preview_lock),
    UI(R.string.preview_ui)
}

/**
 * Interactive mini Android device frame displaying how a [ThemeSpec] transforms
 * the home screen icons, lock screen clock, and system UI components.
 */
@Composable
fun PhoneMockupPreview(
    spec: ThemeSpec,
    mode: PhonePreviewMode,
    modifier: Modifier = Modifier,
    interactiveWallpaper: Boolean = false,
    useTiltSensor: Boolean = false
) {
    val previewColors = remember(spec.paletteId, spec.isDark) { buildColorScheme(spec) }
    val bezelShape = RoundedCornerShape(30.dp)
    val screenShape = RoundedCornerShape(24.dp)

    val bezelColor = if (spec.isDark) Color(0xFF1A1E29) else Color(0xFFE7E8EC)
    val bezelBorder = if (spec.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.12f)

    Surface(
        modifier = modifier.aspectRatio(0.49f),
        shape = bezelShape,
        color = bezelColor,
        border = BorderStroke(1.5.dp, bezelBorder),
        shadowElevation = 14.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(screenShape)
        ) {
            if (mode == PhonePreviewMode.UI) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(previewColors.background)
                )
            } else {
                ThemeWallpaperBackground(
                    spec = spec,
                    interactive = interactiveWallpaper,
                    useTiltSensor = useTiltSensor,
                    isThumbnail = false,
                    modifier = Modifier.fillMaxSize()
                )
                // Gentle readability scrim calibrated to theme polarity
                val scrimColor = if (spec.isDark) {
                    Color.Black.copy(alpha = 0.24f)
                } else {
                    Color.White.copy(alpha = 0.12f)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    scrimColor,
                                    Color.Transparent,
                                    scrimColor.copy(alpha = scrimColor.alpha * 1.4f)
                                )
                            )
                        )
                )
            }

            // Status bar & camera cutout
            val statusInk = when {
                mode == PhonePreviewMode.UI -> previewColors.onBackground
                spec.isDark -> Color.White
                else -> Color(0xFF1A1D21)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "09:41",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusInk,
                    fontFamily = displayFontFor(spec.fontStyle)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Wifi,
                        contentDescription = null,
                        tint = statusInk,
                        modifier = Modifier.size(9.dp)
                    )
                    Icon(
                        imageVector = Icons.Outlined.BatteryChargingFull,
                        contentDescription = null,
                        tint = statusInk,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            Crossfade(
                targetState = mode,
                label = "phone_mode_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { activeMode ->
                when (activeMode) {
                    PhonePreviewMode.HOME -> HomeScreenMockup(spec = spec)
                    PhonePreviewMode.LOCK -> LockScreenMockup(spec = spec)
                    PhonePreviewMode.UI -> SystemUiMockup(spec = spec)
                }
            }

            // Home gesture indicator pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .width(48.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(statusInk.copy(alpha = 0.65f))
            )
        }
    }
}

@Composable
private fun HomeScreenMockup(spec: ThemeSpec) {
    val inkColor = if (spec.isDark) Color.White else Color(0xFF1A1D21)
    val fontFamily = displayFontFor(spec.fontStyle)
    val widgetBg = if (spec.isDark) {
        Color.Black.copy(alpha = 0.36f)
    } else {
        Color.White.copy(alpha = 0.68f)
    }
    val widgetShape = RoundedCornerShape(spec.cornerStyle.buttonDp.coerceAtMost(20).dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 28.dp, start = 10.dp, end = 10.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Weather & Time Widget
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(widgetShape)
                    .background(widgetBg)
                    .border(
                        width = 0.7.dp,
                        color = inkColor.copy(alpha = 0.14f),
                        shape = widgetShape
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "09:41",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = inkColor,
                        fontFamily = fontFamily
                    )
                    Text(
                        text = stringResource(R.string.preview_weather_city),
                        fontSize = 7.5.sp,
                        color = inkColor.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = Color(spec.palette.primary),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "22°",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = inkColor,
                        fontFamily = fontFamily
                    )
                }
            }

            // Search Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(if (spec.cornerStyle == CornerStyle.SHARP) RoundedCornerShape(6.dp) else CircleShape)
                    .background(widgetBg)
                    .border(
                        width = 0.7.dp,
                        color = inkColor.copy(alpha = 0.14f),
                        shape = if (spec.cornerStyle == CornerStyle.SHARP) RoundedCornerShape(6.dp) else CircleShape
                    )
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = Color(spec.palette.primary),
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = stringResource(R.string.preview_search_hint),
                    fontSize = 7.5.sp,
                    color = inkColor.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
        }

        // App Icon Grid + Dock
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MockAppIcon(Icons.Outlined.CameraAlt, stringResource(R.string.mock_app_camera), spec, inkColor)
                MockAppIcon(Icons.Outlined.Photo, stringResource(R.string.mock_app_gallery), spec, inkColor)
                MockAppIcon(Icons.Outlined.MusicNote, stringResource(R.string.mock_app_music), spec, inkColor)
                MockAppIcon(Icons.Outlined.WbSunny, stringResource(R.string.mock_app_weather), spec, inkColor)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MockAppIcon(Icons.Outlined.Description, stringResource(R.string.mock_app_notes), spec, inkColor)
                MockAppIcon(Icons.Outlined.CalendarToday, stringResource(R.string.mock_app_calendar), spec, inkColor)
                MockAppIcon(Icons.Outlined.LocationOn, stringResource(R.string.mock_app_maps), spec, inkColor)
                MockAppIcon(Icons.Outlined.Settings, stringResource(R.string.mock_app_settings), spec, inkColor)
            }

            // Dock bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(widgetShape)
                    .background(widgetBg)
                    .border(
                        width = 0.7.dp,
                        color = inkColor.copy(alpha = 0.14f),
                        shape = widgetShape
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StyledIconBadge(Icons.Outlined.Call, spec, size = 24.dp)
                StyledIconBadge(Icons.Outlined.ChatBubbleOutline, spec, size = 24.dp)
                StyledIconBadge(Icons.Outlined.Language, spec, size = 24.dp)
                StyledIconBadge(Icons.Outlined.CameraAlt, spec, size = 24.dp)
            }
        }
    }
}

@Composable
private fun LockScreenMockup(spec: ThemeSpec) {
    val inkColor = if (spec.isDark) Color.White else Color(0xFF191C21)
    val accent = Color(spec.palette.primary)
    val clockFont = when (spec.clockStyle) {
        ClockStyle.BOLD_STACK -> SpaceGroteskFamily
        ClockStyle.MINIMAL_CLEAN -> displayFontFor(spec.fontStyle)
        ClockStyle.EDITORIAL_SERIF -> PlayfairDisplayFamily
        ClockStyle.MONO_GRID -> JetBrainsMonoFamily
    }
    val pillBg = if (spec.isDark) Color.Black.copy(alpha = 0.44f) else Color.White.copy(alpha = 0.72f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 34.dp, start = 12.dp, end = 12.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Clock block
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "DOM, 27 DIC",
                fontSize = 8.5.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.SemiBold,
                color = inkColor.copy(alpha = 0.84f),
                fontFamily = displayFontFor(spec.fontStyle)
            )
            Spacer(Modifier.height(4.dp))
            when (spec.clockStyle) {
                ClockStyle.BOLD_STACK -> {
                    Text(
                        text = "09",
                        fontSize = 42.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = inkColor,
                        fontFamily = clockFont
                    )
                    Text(
                        text = "41",
                        fontSize = 42.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        fontFamily = clockFont
                    )
                }
                ClockStyle.MINIMAL_CLEAN -> {
                    Text(
                        text = "09:41",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Medium,
                        color = inkColor,
                        fontFamily = clockFont
                    )
                }
                ClockStyle.EDITORIAL_SERIF -> {
                    Text(
                        text = "09:41",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        color = inkColor,
                        fontFamily = clockFont
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .width(24.dp)
                            .height(2.dp)
                            .background(accent)
                    )
                }
                ClockStyle.MONO_GRID -> {
                    Text(
                        text = "09 · 41",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = accent,
                        fontFamily = clockFont
                    )
                    Text(
                        text = "2026 // 361",
                        fontSize = 7.5.sp,
                        letterSpacing = 1.2.sp,
                        color = inkColor.copy(alpha = 0.72f),
                        fontFamily = clockFont
                    )
                }
            }
        }

        // Notification pill & quick lock actions
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val notifShape = RoundedCornerShape(spec.cornerStyle.buttonDp.coerceAtMost(16).dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(notifShape)
                    .background(pillBg)
                    .border(0.7.dp, inkColor.copy(alpha = 0.14f), notifShape)
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = stringResource(R.string.preview_notif_title),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = inkColor
                    )
                }
                Text(
                    text = stringResource(R.string.preview_notif_body),
                    fontSize = 7.sp,
                    color = inkColor.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .border(0.7.dp, inkColor.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FlashlightOn,
                        contentDescription = null,
                        tint = inkColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .border(0.7.dp, inkColor.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = inkColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemUiMockup(spec: ThemeSpec) {
    val colors = remember(spec.paletteId, spec.isDark) { buildColorScheme(spec) }
    val fontFamily = displayFontFor(spec.fontStyle)
    val cardShape = RoundedCornerShape(spec.cornerStyle.buttonDp.coerceAtMost(18).dp)
    val btnShape = RoundedCornerShape(spec.cornerStyle.buttonDp.coerceAtMost(20).dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 28.dp, start = 10.dp, end = 10.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.preview_ui_sample_title),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            fontFamily = fontFamily,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Hero card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surfaceContainer)
                .border(0.8.dp, colors.outlineVariant, cardShape)
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                }
                Column {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(colors.onSurface.copy(alpha = 0.8f))
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(colors.onSurfaceVariant.copy(alpha = 0.55f))
                    )
                }
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(colors.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                )
            }
        }

        // Chips row
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .clip(btnShape)
                    .background(colors.primary)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.preview_ui_sample_chip),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onPrimary,
                    fontFamily = fontFamily
                )
            }
            Box(
                modifier = Modifier
                    .clip(btnShape)
                    .background(colors.secondaryContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(spec.iconStyle.labelRes),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSecondaryContainer,
                    fontFamily = fontFamily
                )
            }
        }

        // Toggle row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surfaceContainerHigh)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.preview_ui_sample_toggle),
                fontSize = 8.sp,
                color = colors.onSurface,
                fontFamily = fontFamily
            )
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(13.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .padding(2.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(colors.onPrimary)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Primary CTA button preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(btnShape)
                .background(colors.primary)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.preview_ui_sample_btn),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onPrimary,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun MockAppIcon(
    icon: ImageVector,
    label: String,
    spec: ThemeSpec,
    labelColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.width(30.dp)
    ) {
        StyledIconBadge(icon = icon, spec = spec, size = 25.dp)
        Text(
            text = label,
            fontSize = 6.sp,
            color = labelColor.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
fun StyledIconBadge(
    icon: ImageVector,
    spec: ThemeSpec,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val palette = spec.palette
    val primary = Color(palette.primary)
    val secondary = Color(palette.secondary)

    val shape: Shape = when {
        spec.iconStyle == IconStyle.PILL -> CircleShape
        spec.cornerStyle == CornerStyle.CAPSULE -> CircleShape
        spec.cornerStyle == CornerStyle.SHARP -> RoundedCornerShape(size * 0.2f)
        spec.cornerStyle == CornerStyle.MODERN -> RoundedCornerShape(size * 0.28f)
        else -> RoundedCornerShape(size * 0.34f)
    }

    val (bgBrush, borderStroke, iconTint) = when (spec.iconStyle) {
        IconStyle.SQUIRCLE -> Triple(
            Brush.linearGradient(listOf(primary, secondary)),
            null,
            if (spec.isDark) Color(0xFF0A1014) else Color.White
        )
        IconStyle.GLASS -> Triple(
            Brush.linearGradient(
                listOf(
                    primary.copy(alpha = 0.30f),
                    secondary.copy(alpha = 0.22f)
                )
            ),
            BorderStroke(0.9.dp, Color.White.copy(alpha = if (spec.isDark) 0.32f else 0.72f)),
            if (spec.isDark) Color.White else primary
        )
        IconStyle.OUTLINE -> Triple(
            Brush.linearGradient(
                listOf(
                    (if (spec.isDark) Color.Black else Color.White).copy(alpha = 0.45f),
                    (if (spec.isDark) Color.Black else Color.White).copy(alpha = 0.25f)
                )
            ),
            BorderStroke(1.2.dp, primary),
            primary
        )
        IconStyle.PILL -> Triple(
            Brush.linearGradient(listOf(primary.copy(alpha = 0.9f), primary)),
            null,
            if (spec.isDark) Color(0xFF0E1117) else Color.White
        )
        IconStyle.MATERIAL -> Triple(
            Brush.linearGradient(
                listOf(
                    if (spec.isDark) Color(0xFF212936) else Color(0xFFF0F4EE),
                    if (spec.isDark) Color(0xFF1A222E) else Color(0xFFE6EDE2)
                )
            ),
            BorderStroke(0.6.dp, primary.copy(alpha = 0.28f)),
            primary
        )
        IconStyle.MONO -> Triple(
            Brush.linearGradient(
                listOf(
                    if (spec.isDark) Color(0xFF1C1C20) else Color(0xFFF4F4F6),
                    if (spec.isDark) Color(0xFF141418) else Color(0xFFE9E9EE)
                )
            ),
            BorderStroke(0.7.dp, (if (spec.isDark) Color.White else Color.Black).copy(alpha = 0.16f)),
            if (spec.isDark) Color.White else Color(0xFF19191E)
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgBrush)
            .then(
                if (borderStroke != null) Modifier.border(borderStroke, shape) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}
