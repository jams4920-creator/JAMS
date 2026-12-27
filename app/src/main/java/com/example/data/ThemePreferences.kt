package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ArtWallpaper
import com.example.model.ClockStyle
import com.example.model.CornerStyle
import com.example.model.CuratedThemes
import com.example.model.FontStyle
import com.example.model.IconStyle
import com.example.model.ThemeSpec
import com.example.model.WallpaperSourceType

/**
 * Stores the active full Android theme configuration locally and keeps live
 * wallpaper settings synchronized with [WallpaperPreferences].
 */
class ThemePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val wallpaperPrefs = WallpaperPreferences(context)

    fun loadActiveTheme(): ThemeSpec {
        val defaultTheme = CuratedThemes.all.first().spec
        if (!prefs.contains(KEY_PALETTE_ID)) return defaultTheme

        return ThemeSpec(
            id = prefs.getString(KEY_ID, defaultTheme.id) ?: defaultTheme.id,
            customName = prefs.getString(KEY_CUSTOM_NAME, "") ?: "",
            paletteId = prefs.getString(KEY_PALETTE_ID, defaultTheme.paletteId) ?: defaultTheme.paletteId,
            isDark = prefs.getBoolean(KEY_IS_DARK, defaultTheme.isDark),
            iconStyle = IconStyle.fromName(prefs.getString(KEY_ICON_STYLE, defaultTheme.iconStyle.name)),
            cornerStyle = CornerStyle.fromName(prefs.getString(KEY_CORNER_STYLE, defaultTheme.cornerStyle.name)),
            fontStyle = FontStyle.fromName(prefs.getString(KEY_FONT_STYLE, defaultTheme.fontStyle.name)),
            clockStyle = ClockStyle.fromName(prefs.getString(KEY_CLOCK_STYLE, defaultTheme.clockStyle.name)),
            wallpaperSource = WallpaperSourceType.fromName(
                prefs.getString(KEY_WALLPAPER_SOURCE, defaultTheme.wallpaperSource.name)
            ),
            artWallpaperId = prefs.getString(KEY_ART_ID, ArtWallpaper.PRISM.id) ?: ArtWallpaper.PRISM.id,
            liveConfig = wallpaperPrefs.loadConfig(),
            userPhotoPath = prefs.getString(KEY_USER_PHOTO_PATH, null)
        )
    }

    fun saveActiveTheme(spec: ThemeSpec) {
        prefs.edit()
            .putString(KEY_ID, spec.id)
            .putString(KEY_CUSTOM_NAME, spec.customName)
            .putString(KEY_PALETTE_ID, spec.paletteId)
            .putBoolean(KEY_IS_DARK, spec.isDark)
            .putString(KEY_ICON_STYLE, spec.iconStyle.name)
            .putString(KEY_CORNER_STYLE, spec.cornerStyle.name)
            .putString(KEY_FONT_STYLE, spec.fontStyle.name)
            .putString(KEY_CLOCK_STYLE, spec.clockStyle.name)
            .putString(KEY_WALLPAPER_SOURCE, spec.wallpaperSource.name)
            .putString(KEY_ART_ID, spec.artWallpaperId)
            .putString(KEY_USER_PHOTO_PATH, spec.userPhotoPath)
            .apply()

        wallpaperPrefs.saveConfig(spec.liveConfig.copy(paletteId = spec.paletteId))
    }

    companion object {
        private const val PREFS_NAME = "aether_active_theme_prefs"
        private const val KEY_ID = "theme_id"
        private const val KEY_CUSTOM_NAME = "custom_name"
        private const val KEY_PALETTE_ID = "palette_id"
        private const val KEY_IS_DARK = "is_dark"
        private const val KEY_ICON_STYLE = "icon_style"
        private const val KEY_CORNER_STYLE = "corner_style"
        private const val KEY_FONT_STYLE = "font_style"
        private const val KEY_CLOCK_STYLE = "clock_style"
        private const val KEY_WALLPAPER_SOURCE = "wallpaper_source"
        private const val KEY_ART_ID = "art_wallpaper_id"
        private const val KEY_USER_PHOTO_PATH = "user_photo_path"
    }
}
