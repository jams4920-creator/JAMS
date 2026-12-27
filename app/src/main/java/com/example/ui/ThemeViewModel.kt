package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AetherDatabase
import com.example.data.SavedThemeEntity
import com.example.data.SystemWallpaperHelper
import com.example.data.ThemePreferences
import com.example.data.ThemeRepository
import com.example.data.WallpaperTarget
import com.example.model.ArtWallpaper
import com.example.model.ClockStyle
import com.example.model.CornerStyle
import com.example.model.CuratedTheme
import com.example.model.CuratedThemes
import com.example.model.FontStyle
import com.example.model.IconStyle
import com.example.model.SceneType
import com.example.model.ThemeCategory
import com.example.model.ThemeSpec
import com.example.model.WallFilter
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSourceType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab { THEMES, STUDIO, WALLPAPERS, SAVED }

sealed class ApplyTargetItem {
    data class Theme(val spec: ThemeSpec) : ApplyTargetItem()
    data class ArtWall(val art: ArtWallpaper) : ApplyTargetItem()
    data class LiveWall(val config: WallpaperConfig) : ApplyTargetItem()
}

class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = ThemePreferences(application)
    private val db = AetherDatabase.getInstance(application)
    private val repository = ThemeRepository(db.savedThemeDao(), db.favoriteThemeDao())

    private val _currentTab = MutableStateFlow(MainTab.THEMES)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ThemeCategory.ALL)
    val selectedCategory: StateFlow<ThemeCategory> = _selectedCategory.asStateFlow()

    private val _wallFilter = MutableStateFlow(WallFilter.ALL)
    val wallFilter: StateFlow<WallFilter> = _wallFilter.asStateFlow()

    private val _activeTheme = MutableStateFlow(prefs.loadActiveTheme())
    val activeTheme: StateFlow<ThemeSpec> = _activeTheme.asStateFlow()

    private val _studioTheme = MutableStateFlow(_activeTheme.value)
    val studioTheme: StateFlow<ThemeSpec> = _studioTheme.asStateFlow()

    private val _detailTheme = MutableStateFlow<CuratedTheme?>(null)
    val detailTheme: StateFlow<CuratedTheme?> = _detailTheme.asStateFlow()

    private val _fullscreenStudio = MutableStateFlow(false)
    val fullscreenStudio: StateFlow<Boolean> = _fullscreenStudio.asStateFlow()

    private val _fullscreenWallpaper = MutableStateFlow<ApplyTargetItem?>(null)
    val fullscreenWallpaper: StateFlow<ApplyTargetItem?> = _fullscreenWallpaper.asStateFlow()

    private val _pendingApplyItem = MutableStateFlow<ApplyTargetItem?>(null)
    val pendingApplyItem: StateFlow<ApplyTargetItem?> = _pendingApplyItem.asStateFlow()

    private val _isApplying = MutableStateFlow(false)
    val isApplying: StateFlow<Boolean> = _isApplying.asStateFlow()

    private val _messages = MutableSharedFlow<Int>(extraBufferCapacity = 6)
    val messages: SharedFlow<Int> = _messages.asSharedFlow()

    val savedThemes: StateFlow<List<SavedThemeEntity>> = repository.savedThemes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
        _detailTheme.value = null
        _fullscreenWallpaper.value = null
        if (tab != MainTab.STUDIO) {
            _fullscreenStudio.value = false
        }
    }

    fun selectCategory(category: ThemeCategory) {
        _selectedCategory.value = category
    }

    fun selectWallFilter(filter: WallFilter) {
        _wallFilter.value = filter
    }

    fun openThemeDetail(theme: CuratedTheme) {
        _detailTheme.value = theme
    }

    fun closeThemeDetail() {
        _detailTheme.value = null
    }

    fun openThemeInStudio(spec: ThemeSpec) {
        _studioTheme.value = spec
        _detailTheme.value = null
        _fullscreenWallpaper.value = null
        _currentTab.value = MainTab.STUDIO
    }

    fun openArtWallpaperInStudio(art: ArtWallpaper) {
        _studioTheme.value = _studioTheme.value.copy(
            wallpaperSource = WallpaperSourceType.STATIC_ART,
            artWallpaperId = art.id,
            paletteId = art.defaultPaletteId,
            isDark = !art.isLight
        )
        _fullscreenWallpaper.value = null
        _currentTab.value = MainTab.STUDIO
    }

    fun openLiveSceneInStudio(scene: SceneType) {
        _studioTheme.value = _studioTheme.value.copy(
            wallpaperSource = WallpaperSourceType.LIVE_SCENE,
            paletteId = scene.defaultPaletteId,
            isDark = true,
            liveConfig = _studioTheme.value.liveConfig.copy(
                scene = scene,
                paletteId = scene.defaultPaletteId
            )
        )
        _fullscreenWallpaper.value = null
        _currentTab.value = MainTab.STUDIO
    }

    fun setFullscreenStudio(enabled: Boolean) {
        _fullscreenStudio.value = enabled
    }

    fun openFullscreenWallpaper(item: ApplyTargetItem) {
        _fullscreenWallpaper.value = item
    }

    fun closeFullscreenWallpaper() {
        _fullscreenWallpaper.value = null
    }

    fun requestApplySheet(item: ApplyTargetItem) {
        _pendingApplyItem.value = item
    }

    fun dismissApplySheet() {
        _pendingApplyItem.value = null
    }

    fun toggleFavorite(themeId: String) {
        val isFav = themeId in favoriteIds.value
        viewModelScope.launch {
            repository.setFavorite(themeId, !isFav)
            _messages.emit(if (!isFav) R.string.toast_fav_added else R.string.toast_fav_removed)
        }
    }

    // Studio mutators
    fun setStudioWallpaperSource(source: WallpaperSourceType) {
        _studioTheme.value = _studioTheme.value.copy(wallpaperSource = source)
    }

    fun selectStudioArt(art: ArtWallpaper) {
        _studioTheme.value = _studioTheme.value.copy(
            wallpaperSource = WallpaperSourceType.STATIC_ART,
            artWallpaperId = art.id
        )
    }

    fun selectStudioScene(scene: SceneType) {
        _studioTheme.value = _studioTheme.value.copy(
            wallpaperSource = WallpaperSourceType.LIVE_SCENE,
            liveConfig = _studioTheme.value.liveConfig.copy(
                scene = scene,
                paletteId = _studioTheme.value.paletteId
            )
        )
    }

    fun selectStudioPalette(paletteId: String) {
        _studioTheme.value = _studioTheme.value.copy(
            paletteId = paletteId,
            liveConfig = _studioTheme.value.liveConfig.copy(paletteId = paletteId)
        )
    }

    fun setStudioDark(isDark: Boolean) {
        _studioTheme.value = _studioTheme.value.copy(isDark = isDark)
    }

    fun selectStudioIconStyle(style: IconStyle) {
        _studioTheme.value = _studioTheme.value.copy(iconStyle = style)
    }

    fun selectStudioCornerStyle(style: CornerStyle) {
        _studioTheme.value = _studioTheme.value.copy(cornerStyle = style)
    }

    fun selectStudioFontStyle(style: FontStyle) {
        _studioTheme.value = _studioTheme.value.copy(fontStyle = style)
    }

    fun selectStudioClockStyle(style: ClockStyle) {
        _studioTheme.value = _studioTheme.value.copy(clockStyle = style)
    }

    fun updateLiveSpeed(value: Float) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(
            liveConfig = current.liveConfig.copy(speed = value.coerceIn(0.2f, 2.5f))
        )
    }

    fun updateLiveIntensity(value: Float) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(
            liveConfig = current.liveConfig.copy(intensity = value.coerceIn(0.2f, 1.0f))
        )
    }

    fun updateLiveGlow(value: Float) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(
            liveConfig = current.liveConfig.copy(glow = value.coerceIn(0.2f, 1.0f))
        )
    }

    fun setLiveTouch(enabled: Boolean) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(liveConfig = current.liveConfig.copy(touchEnabled = enabled))
    }

    fun setLiveParallax(enabled: Boolean) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(liveConfig = current.liveConfig.copy(parallaxEnabled = enabled))
    }

    fun setLiveParticles(enabled: Boolean) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(liveConfig = current.liveConfig.copy(particlesEnabled = enabled))
    }

    fun setLiveVignette(enabled: Boolean) {
        val current = _studioTheme.value
        _studioTheme.value = current.copy(liveConfig = current.liveConfig.copy(vignetteEnabled = enabled))
    }

    fun resetStudio() {
        val base = CuratedThemes.byId(_studioTheme.value.id)?.spec ?: _activeTheme.value
        _studioTheme.value = base
    }

    fun importUserPhoto(context: Context, uri: Uri, openInStudio: Boolean = true) {
        viewModelScope.launch {
            val savedPath = SystemWallpaperHelper.copyPickedImageToInternal(context, uri)
            if (savedPath != null) {
                _studioTheme.value = _studioTheme.value.copy(
                    wallpaperSource = WallpaperSourceType.USER_PHOTO,
                    userPhotoPath = savedPath
                )
                if (openInStudio) {
                    _currentTab.value = MainTab.STUDIO
                }
                _messages.emit(R.string.toast_photo_loaded)
            } else {
                _messages.emit(R.string.toast_photo_error)
            }
        }
    }

    fun saveStudioTheme(name: String) {
        val cleaned = name.trim()
        val finalName = if (cleaned.isEmpty()) {
            getApplication<Application>().getString(R.string.theme_prism_name)
        } else {
            cleaned
        }
        val spec = _studioTheme.value.copy(customName = finalName)
        viewModelScope.launch {
            repository.saveTheme(finalName, spec)
            _messages.emit(R.string.toast_theme_saved)
        }
    }

    fun deleteSavedTheme(id: Long) {
        viewModelScope.launch {
            repository.deleteTheme(id)
            _messages.emit(R.string.toast_theme_deleted)
        }
    }

    fun applyAppOnly(spec: ThemeSpec) {
        val normalized = spec.copy(liveConfig = spec.liveConfig.copy(paletteId = spec.paletteId))
        prefs.saveActiveTheme(normalized)
        _activeTheme.value = normalized
        _studioTheme.value = normalized
        _pendingApplyItem.value = null
        _messages.tryEmit(R.string.toast_theme_applied)
    }

    fun applyToSystemWallpaper(context: Context, item: ApplyTargetItem, target: WallpaperTarget) {
        viewModelScope.launch {
            _isApplying.value = true
            when (item) {
                is ApplyTargetItem.Theme -> {
                    val normalized = item.spec.copy(
                        liveConfig = item.spec.liveConfig.copy(paletteId = item.spec.paletteId)
                    )
                    prefs.saveActiveTheme(normalized)
                    _activeTheme.value = normalized
                    _studioTheme.value = normalized
                    when (normalized.wallpaperSource) {
                        WallpaperSourceType.STATIC_ART -> {
                            val ok = SystemWallpaperHelper.applyArtWallpaper(
                                context,
                                normalized.artWallpaper,
                                target
                            )
                            _messages.emit(
                                if (ok) R.string.toast_wallpaper_applied else R.string.toast_wallpaper_error
                            )
                        }
                        WallpaperSourceType.USER_PHOTO -> {
                            val path = normalized.userPhotoPath
                            val ok = if (path != null) {
                                SystemWallpaperHelper.applyPhotoFileWallpaper(context, path, target)
                            } else false
                            _messages.emit(
                                if (ok) R.string.toast_wallpaper_applied else R.string.toast_wallpaper_error
                            )
                        }
                        WallpaperSourceType.LIVE_SCENE -> {
                            val ok = SystemWallpaperHelper.launchLiveWallpaperChooser(
                                context,
                                normalized.liveConfig
                            )
                            _messages.emit(
                                if (ok) R.string.toast_wallpaper_applied else R.string.toast_live_fallback
                            )
                        }
                    }
                }
                is ApplyTargetItem.ArtWall -> {
                    val ok = SystemWallpaperHelper.applyArtWallpaper(context, item.art, target)
                    _messages.emit(
                        if (ok) R.string.toast_wallpaper_applied else R.string.toast_wallpaper_error
                    )
                }
                is ApplyTargetItem.LiveWall -> {
                    val ok = SystemWallpaperHelper.launchLiveWallpaperChooser(context, item.config)
                    _messages.emit(
                        if (ok) R.string.toast_wallpaper_applied else R.string.toast_live_fallback
                    )
                }
            }
            _isApplying.value = false
            _pendingApplyItem.value = null
        }
    }
}
