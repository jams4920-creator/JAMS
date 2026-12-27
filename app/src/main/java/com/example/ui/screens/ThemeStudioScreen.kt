package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vignette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.InteractionEvent
import com.example.engine.LocalInteractionFeedback
import com.example.model.ArtWallpaper
import com.example.model.ClockStyle
import com.example.model.CornerStyle
import com.example.model.FontStyle
import com.example.model.IconStyle
import com.example.model.SceneType
import com.example.model.ThemeSpec
import com.example.model.WallpaperPalette
import com.example.model.WallpaperPalettes
import com.example.model.WallpaperSourceType
import com.example.ui.components.ArtWallpaperImage
import com.example.ui.components.PhoneMockupPreview
import com.example.ui.components.PhonePreviewMode
import com.example.ui.components.StyledIconBadge
import com.example.ui.components.ThemeWallpaperBackground
import com.example.ui.theme.displayFontFor
import kotlin.math.roundToInt

@Composable
fun ThemeStudioScreen(
    spec: ThemeSpec,
    isFullscreen: Boolean,
    onToggleFullscreen: (Boolean) -> Unit,
    onSourceSelected: (WallpaperSourceType) -> Unit,
    onArtSelected: (ArtWallpaper) -> Unit,
    onSceneSelected: (SceneType) -> Unit,
    onPickUserPhoto: (android.net.Uri) -> Unit,
    onPaletteSelected: (String) -> Unit,
    onDarkModeChanged: (Boolean) -> Unit,
    onIconStyleSelected: (IconStyle) -> Unit,
    onCornerStyleSelected: (CornerStyle) -> Unit,
    onFontStyleSelected: (FontStyle) -> Unit,
    onClockStyleSelected: (ClockStyle) -> Unit,
    onLiveSpeedChanged: (Float) -> Unit,
    onLiveIntensityChanged: (Float) -> Unit,
    onLiveGlowChanged: (Float) -> Unit,
    onLiveTouchChanged: (Boolean) -> Unit,
    onLiveParallaxChanged: (Boolean) -> Unit,
    onLiveParticlesChanged: (Boolean) -> Unit,
    onLiveVignetteChanged: (Boolean) -> Unit,
    onReset: () -> Unit,
    onSaveTheme: (String) -> Unit,
    onApplyTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val feedback = LocalInteractionFeedback.current
    val view = LocalView.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var previewMode by remember { mutableStateOf(PhonePreviewMode.HOME) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    val defaultName = stringResource(spec.palette.nameRes)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            feedback?.play(InteractionEvent.SELECT, view)
            onPickUserPhoto(uri)
        }
    }

    BackHandler(enabled = isFullscreen) {
        onToggleFullscreen(false)
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle ambient backdrop behind phone mockup
        Box(modifier = Modifier.fillMaxSize()) {
            ThemeWallpaperBackground(
                spec = spec,
                interactive = isFullscreen && spec.wallpaperSource == WallpaperSourceType.LIVE_SCENE,
                useTiltSensor = true,
                isThumbnail = false,
                modifier = Modifier.fillMaxSize()
            )
            if (!isFullscreen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f))
                )
            }
        }

        // Preview Area (Centered Phone Mockup)
        if (!isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Floating Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mini preview mode pill
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        PhonePreviewMode.entries.forEach { mode ->
                            val active = previewMode == mode
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveSize()
                                    .clip(CircleShape)
                                    .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable {
                                        feedback?.play(InteractionEvent.SELECT, view)
                                        previewMode = mode
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(mode.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = {
                                    feedback?.play(InteractionEvent.TAP, view)
                                    onReset()
                                },
                                modifier = Modifier.testTag("studio_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = stringResource(R.string.action_reset),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = {
                                    feedback?.play(InteractionEvent.TAP, view)
                                    onToggleFullscreen(true)
                                },
                                modifier = Modifier.testTag("studio_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = stringResource(R.string.action_fullscreen),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Live Phone Mockup Frame
                PhoneMockupPreview(
                    spec = spec,
                    mode = previewMode,
                    interactiveWallpaper = false,
                    useTiltSensor = false,
                    modifier = Modifier
                        .height(250.dp)
                        .padding(top = 2.dp)
                )
            }
        } else {
            // Fullscreen Exit Button
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
            ) {
                IconButton(
                    onClick = {
                        feedback?.play(InteractionEvent.TAP, view)
                        onToggleFullscreen(false)
                    },
                    modifier = Modifier.testTag("studio_exit_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = stringResource(R.string.action_exit_fullscreen),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Studio Control Sheet
        AnimatedVisibility(
            visible = !isFullscreen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, start = 14.dp, end = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Handle
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )

                    // Scrollable Tab Bar
                    val tabs = buildList {
                        add(Triple(0, R.string.studio_tab_wallpaper, Icons.Default.Wallpaper))
                        add(Triple(1, R.string.studio_tab_colors, Icons.Default.Palette))
                        add(Triple(2, R.string.studio_tab_icons, Icons.Default.GridView))
                        add(Triple(3, R.string.studio_tab_style, Icons.Default.Style))
                        if (spec.wallpaperSource == WallpaperSourceType.LIVE_SCENE) {
                            add(Triple(4, R.string.studio_tab_effects, Icons.Default.Tune))
                        }
                    }
                    val safeTab = if (tabs.any { it.first == selectedTab }) selectedTab else 0

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(tabs, key = { it.first }) { (id, labelRes, icon) ->
                            val selected = safeTab == id
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        feedback?.play(InteractionEvent.SELECT, view)
                                        selectedTab = id
                                    }
                                    .testTag("studio_tab_$id"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else Color.Transparent
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Active Tab Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 210.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (safeTab) {
                            0 -> WallpaperTabContent(
                                spec = spec,
                                onSourceSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onSourceSelected(it)
                                },
                                onArtSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onArtSelected(it)
                                },
                                onSceneSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onSceneSelected(it)
                                },
                                onLaunchPhotoPicker = {
                                    feedback?.play(InteractionEvent.TAP, view)
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )

                            1 -> ColorsTabContent(
                                spec = spec,
                                onDarkModeChanged = {
                                    feedback?.play(if (it) InteractionEvent.TOGGLE_ON else InteractionEvent.TOGGLE_OFF, view)
                                    onDarkModeChanged(it)
                                },
                                onPaletteSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onPaletteSelected(it)
                                }
                            )

                            2 -> IconsTabContent(
                                spec = spec,
                                onIconStyleSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onIconStyleSelected(it)
                                },
                                onCornerStyleSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onCornerStyleSelected(it)
                                }
                            )

                            3 -> StyleTabContent(
                                spec = spec,
                                onFontStyleSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onFontStyleSelected(it)
                                },
                                onClockStyleSelected = {
                                    feedback?.play(InteractionEvent.SELECT, view)
                                    onClockStyleSelected(it)
                                }
                            )

                            4 -> EffectsTabContent(
                                spec = spec,
                                onLiveSpeedChanged = onLiveSpeedChanged,
                                onLiveIntensityChanged = onLiveIntensityChanged,
                                onLiveGlowChanged = onLiveGlowChanged,
                                onLiveTouchChanged = {
                                    feedback?.play(if (it) InteractionEvent.TOGGLE_ON else InteractionEvent.TOGGLE_OFF, view)
                                    onLiveTouchChanged(it)
                                },
                                onLiveParallaxChanged = {
                                    feedback?.play(if (it) InteractionEvent.TOGGLE_ON else InteractionEvent.TOGGLE_OFF, view)
                                    onLiveParallaxChanged(it)
                                },
                                onLiveParticlesChanged = {
                                    feedback?.play(if (it) InteractionEvent.TOGGLE_ON else InteractionEvent.TOGGLE_OFF, view)
                                    onLiveParticlesChanged(it)
                                },
                                onLiveVignetteChanged = {
                                    feedback?.play(if (it) InteractionEvent.TOGGLE_ON else InteractionEvent.TOGGLE_OFF, view)
                                    onLiveVignetteChanged(it)
                                }
                            )
                        }
                    }

                    // Bottom Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                feedback?.play(InteractionEvent.TAP, view)
                                nameInput = spec.customName.ifBlank { defaultName }
                                showSaveDialog = true
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("studio_save_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.studio_save_preset))
                        }

                        Button(
                            onClick = {
                                feedback?.play(InteractionEvent.TAP, view)
                                onApplyTheme()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("studio_apply_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.studio_apply_wallpaper),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(stringResource(R.string.studio_save_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.studio_save_dialog_hint)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        feedback?.play(InteractionEvent.APPLY, view)
                        onSaveTheme(nameInput)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("theme_confirm_save_button")
                ) {
                    Text(stringResource(R.string.studio_save_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

private fun Modifier.minimumInteractiveSize(): Modifier = this.heightIn(min = 40.dp)

@Composable
private fun WallpaperTabContent(
    spec: ThemeSpec,
    onSourceSelected: (WallpaperSourceType) -> Unit,
    onArtSelected: (ArtWallpaper) -> Unit,
    onSceneSelected: (SceneType) -> Unit,
    onLaunchPhotoPicker: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(
            WallpaperSourceType.STATIC_ART to R.string.studio_source_art,
            WallpaperSourceType.LIVE_SCENE to R.string.studio_source_live,
            WallpaperSourceType.USER_PHOTO to R.string.studio_source_photo
        ).forEach { (source, labelRes) ->
            val selected = spec.wallpaperSource == source
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSourceSelected(source) },
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }

    when (spec.wallpaperSource) {
        WallpaperSourceType.STATIC_ART -> {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ArtWallpaper.entries, key = { it.id }) { art ->
                    val selected = spec.artWallpaperId == art.id
                    Surface(
                        modifier = Modifier
                            .width(84.dp)
                            .height(114.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onArtSelected(art) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Box {
                            ArtWallpaperImage(
                                drawableRes = art.drawableRes,
                                contentDescription = stringResource(art.titleRes),
                                modifier = Modifier.fillMaxSize()
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        WallpaperSourceType.LIVE_SCENE -> {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SceneType.entries, key = { it.id }) { scene ->
                    val selected = spec.liveConfig.scene == scene
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSceneSelected(scene) },
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(scene.titleRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        WallpaperSourceType.USER_PHOTO -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onLaunchPhotoPicker),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.studio_pick_photo_button),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (spec.userPhotoPath != null) R.string.studio_photo_selected
                                else R.string.studio_photo_empty
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorsTabContent(
    spec: ThemeSpec,
    onDarkModeChanged: (Boolean) -> Unit,
    onPaletteSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            true to (R.string.studio_polarity_dark to Icons.Default.DarkMode),
            false to (R.string.studio_polarity_light to Icons.Default.LightMode)
        ).forEach { (isDark, pair) ->
            val selected = spec.isDark == isDark
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onDarkModeChanged(isDark) },
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = pair.second,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(pair.first),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    Text(
        text = stringResource(R.string.studio_palette_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(WallpaperPalettes.all, key = { it.id }) { palette ->
            PaletteCircleItem(
                palette = palette,
                selected = spec.paletteId == palette.id,
                onClick = { onPaletteSelected(palette.id) }
            )
        }
    }
}

@Composable
private fun PaletteCircleItem(
    palette: WallpaperPalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            if (selected) 1.8.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(palette.primary), Color(palette.secondary), Color(palette.accent))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = stringResource(palette.nameRes),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun IconsTabContent(
    spec: ThemeSpec,
    onIconStyleSelected: (IconStyle) -> Unit,
    onCornerStyleSelected: (CornerStyle) -> Unit
) {
    Text(
        text = stringResource(R.string.studio_icon_style_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IconStyle.entries, key = { it.name }) { style ->
            val selected = spec.iconStyle == style
            val previewSpec = spec.copy(iconStyle = style)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onIconStyleSelected(style) },
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        StyledIconBadge(Icons.Outlined.CameraAlt, previewSpec, size = 24.dp)
                        StyledIconBadge(Icons.Outlined.Photo, previewSpec, size = 24.dp)
                    }
                    Text(
                        text = stringResource(style.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    Text(
        text = stringResource(R.string.studio_corner_style_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        CornerStyle.entries.forEach { corner ->
            val selected = spec.cornerStyle == corner
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(corner.buttonDp.coerceAtMost(18).dp))
                    .clickable { onCornerStyleSelected(corner) },
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(corner.buttonDp.coerceAtMost(18).dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = stringResource(corner.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleTabContent(
    spec: ThemeSpec,
    onFontStyleSelected: (FontStyle) -> Unit,
    onClockStyleSelected: (ClockStyle) -> Unit
) {
    Text(
        text = stringResource(R.string.studio_font_style_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FontStyle.entries.forEach { font ->
            val selected = spec.fontStyle == font
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onFontStyleSelected(font) },
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Aa",
                        fontFamily = displayFontFor(font),
                        style = MaterialTheme.typography.titleLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(font.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }

    Text(
        text = stringResource(R.string.studio_clock_style_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ClockStyle.entries, key = { it.name }) { clock ->
            val selected = spec.clockStyle == clock
            Surface(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onClockStyleSelected(clock) },
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(clock.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun EffectsTabContent(
    spec: ThemeSpec,
    onLiveSpeedChanged: (Float) -> Unit,
    onLiveIntensityChanged: (Float) -> Unit,
    onLiveGlowChanged: (Float) -> Unit,
    onLiveTouchChanged: (Boolean) -> Unit,
    onLiveParallaxChanged: (Boolean) -> Unit,
    onLiveParticlesChanged: (Boolean) -> Unit,
    onLiveVignetteChanged: (Boolean) -> Unit
) {
    val cfg = spec.liveConfig
    StudioSlider(stringResource(R.string.studio_speed_label), String.format("%.1fx", cfg.speed), cfg.speed, 0.2f..2.5f, onLiveSpeedChanged)
    StudioSlider(stringResource(R.string.studio_intensity_label), "${(cfg.intensity * 100).roundToInt()}%", cfg.intensity, 0.2f..1.0f, onLiveIntensityChanged)
    StudioSlider(stringResource(R.string.studio_glow_label), "${(cfg.glow * 100).roundToInt()}%", cfg.glow, 0.2f..1.0f, onLiveGlowChanged)
    StudioToggle(Icons.Default.TouchApp, stringResource(R.string.studio_touch_label), stringResource(R.string.studio_touch_desc), cfg.touchEnabled, onLiveTouchChanged)
    StudioToggle(Icons.Default.ScreenRotation, stringResource(R.string.studio_parallax_label), stringResource(R.string.studio_parallax_desc), cfg.parallaxEnabled, onLiveParallaxChanged)
    StudioToggle(Icons.Default.AutoAwesome, stringResource(R.string.studio_particles_label), stringResource(R.string.studio_particles_desc), cfg.particlesEnabled, onLiveParticlesChanged)
    StudioToggle(Icons.Default.Vignette, stringResource(R.string.studio_vignette_label), stringResource(R.string.studio_vignette_desc), cfg.vignetteEnabled, onLiveVignetteChanged)
}

@Composable
private fun StudioSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun StudioToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) },
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
