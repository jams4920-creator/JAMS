package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.SceneType
import com.example.model.WallpaperConfig

/**
 * Lightweight SharedPreferences store shared between the Compose app and
 * [com.example.wallpaper.AetherWallpaperService] for instant live updates.
 */
class WallpaperPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(): WallpaperConfig {
        val scene = SceneType.fromId(prefs.getString(KEY_SCENE, SceneType.AURORA.id))
        val paletteId = prefs.getString(KEY_PALETTE, scene.defaultPaletteId) ?: scene.defaultPaletteId
        return WallpaperConfig(
            scene = scene,
            paletteId = paletteId,
            speed = prefs.getFloat(KEY_SPEED, 1.0f).coerceIn(0.2f, 2.5f),
            intensity = prefs.getFloat(KEY_INTENSITY, 0.72f).coerceIn(0.2f, 1.0f),
            glow = prefs.getFloat(KEY_GLOW, 0.80f).coerceIn(0.2f, 1.0f),
            touchEnabled = prefs.getBoolean(KEY_TOUCH, true),
            parallaxEnabled = prefs.getBoolean(KEY_PARALLAX, true),
            vignetteEnabled = prefs.getBoolean(KEY_VIGNETTE, true),
            particlesEnabled = prefs.getBoolean(KEY_PARTICLES, true)
        )
    }

    fun saveConfig(config: WallpaperConfig) {
        prefs.edit()
            .putString(KEY_SCENE, config.scene.id)
            .putString(KEY_PALETTE, config.paletteId)
            .putFloat(KEY_SPEED, config.speed)
            .putFloat(KEY_INTENSITY, config.intensity)
            .putFloat(KEY_GLOW, config.glow)
            .putBoolean(KEY_TOUCH, config.touchEnabled)
            .putBoolean(KEY_PARALLAX, config.parallaxEnabled)
            .putBoolean(KEY_VIGNETTE, config.vignetteEnabled)
            .putBoolean(KEY_PARTICLES, config.particlesEnabled)
            .apply()
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    companion object {
        private const val PREFS_NAME = "aether_wallpaper_prefs"
        private const val KEY_SCENE = "scene_id"
        private const val KEY_PALETTE = "palette_id"
        private const val KEY_SPEED = "speed"
        private const val KEY_INTENSITY = "intensity"
        private const val KEY_GLOW = "glow"
        private const val KEY_TOUCH = "touch_enabled"
        private const val KEY_PARALLAX = "parallax_enabled"
        private const val KEY_VIGNETTE = "vignette_enabled"
        private const val KEY_PARTICLES = "particles_enabled"
    }
}
