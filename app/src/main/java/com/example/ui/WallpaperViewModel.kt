package com.example.ui

import android.app.Application
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AetherDatabase
import com.example.data.PresetRepository
import com.example.data.WallpaperPreferences
import com.example.data.WallpaperPresetEntity
import com.example.model.SceneCategory
import com.example.model.SceneType
import com.example.model.WallpaperConfig
import com.example.wallpaper.AetherWallpaperService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab { EXPLORE, STUDIO, PRESETS }

class WallpaperViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = WallpaperPreferences(application)
    private val presetRepository = PresetRepository(AetherDatabase.getInstance(application).presetDao())

    private val _currentTab = MutableStateFlow(AppTab.EXPLORE)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(SceneCategory.ALL)
    val selectedCategory: StateFlow<SceneCategory> = _selectedCategory.asStateFlow()

    private val _activeConfig = MutableStateFlow(prefs.loadConfig())
    val activeConfig: StateFlow<WallpaperConfig> = _activeConfig.asStateFlow()

    private val _studioConfig = MutableStateFlow(_activeConfig.value)
    val studioConfig: StateFlow<WallpaperConfig> = _studioConfig.asStateFlow()

    private val _fullscreenPreview = MutableStateFlow(false)
    val fullscreenPreview: StateFlow<Boolean> = _fullscreenPreview.asStateFlow()

    private val _messages = MutableSharedFlow<Int>(extraBufferCapacity = 4)
    val messages: SharedFlow<Int> = _messages.asSharedFlow()

    val savedPresets: StateFlow<List<WallpaperPresetEntity>> = presetRepository.allPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
        if (tab != AppTab.STUDIO) {
            _fullscreenPreview.value = false
        }
    }

    fun selectCategory(category: SceneCategory) {
        _selectedCategory.value = category
    }

    fun setFullscreen(enabled: Boolean) {
        _fullscreenPreview.value = enabled
    }

    fun openSceneInStudio(scene: SceneType) {
        val current = _studioConfig.value
        _studioConfig.value = if (current.scene == scene) {
            current
        } else {
            current.copy(scene = scene, paletteId = scene.defaultPaletteId)
        }
        _currentTab.value = AppTab.STUDIO
    }

    fun selectStudioScene(scene: SceneType) {
        _studioConfig.value = _studioConfig.value.copy(
            scene = scene,
            paletteId = scene.defaultPaletteId
        )
    }

    fun selectPalette(paletteId: String) {
        _studioConfig.value = _studioConfig.value.copy(paletteId = paletteId)
    }

    fun updateSpeed(value: Float) {
        _studioConfig.value = _studioConfig.value.copy(speed = value.coerceIn(0.2f, 2.5f))
    }

    fun updateIntensity(value: Float) {
        _studioConfig.value = _studioConfig.value.copy(intensity = value.coerceIn(0.2f, 1.0f))
    }

    fun updateGlow(value: Float) {
        _studioConfig.value = _studioConfig.value.copy(glow = value.coerceIn(0.2f, 1.0f))
    }

    fun setTouchEnabled(enabled: Boolean) {
        _studioConfig.value = _studioConfig.value.copy(touchEnabled = enabled)
    }

    fun setParallaxEnabled(enabled: Boolean) {
        _studioConfig.value = _studioConfig.value.copy(parallaxEnabled = enabled)
    }

    fun setVignetteEnabled(enabled: Boolean) {
        _studioConfig.value = _studioConfig.value.copy(vignetteEnabled = enabled)
    }

    fun setParticlesEnabled(enabled: Boolean) {
        _studioConfig.value = _studioConfig.value.copy(particlesEnabled = enabled)
    }

    fun resetStudioConfig() {
        val scene = _studioConfig.value.scene
        _studioConfig.value = WallpaperConfig(scene = scene, paletteId = scene.defaultPaletteId)
    }

    fun loadPresetToStudio(preset: WallpaperPresetEntity) {
        _studioConfig.value = preset.toConfig()
        _currentTab.value = AppTab.STUDIO
        _messages.tryEmit(R.string.preset_loaded_toast)
    }

    fun saveCurrentAsPreset(name: String) {
        val cleaned = name.trim()
        val finalName = if (cleaned.isEmpty()) {
            getApplication<Application>().getString(_studioConfig.value.scene.titleRes)
        } else {
            cleaned
        }
        val config = _studioConfig.value
        viewModelScope.launch {
            presetRepository.savePreset(finalName, config)
            _messages.emit(R.string.studio_saved_toast)
        }
    }

    fun deletePreset(id: Long) {
        viewModelScope.launch {
            presetRepository.deletePreset(id)
            _messages.emit(R.string.preset_deleted_toast)
        }
    }

    fun applyConfig(context: Context, config: WallpaperConfig, launchChooser: Boolean = true) {
        prefs.saveConfig(config)
        _activeConfig.value = config
        _studioConfig.value = config

        if (launchChooser) {
            val component = ComponentName(context, AetherWallpaperService::class.java)
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)

            if (started) {
                _messages.tryEmit(R.string.studio_applied_toast)
            } else {
                // Fallback to general live wallpaper picker
                val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val fallbackStarted = runCatching {
                    context.startActivity(fallback)
                    true
                }.getOrDefault(false)
                _messages.tryEmit(
                    if (fallbackStarted) R.string.studio_applied_toast else R.string.studio_apply_fallback
                )
            }
        } else {
            _messages.tryEmit(R.string.studio_applied_toast)
        }
    }
}
