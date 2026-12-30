package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TimeFormatUtils
import com.example.data.UserPreferences
import com.example.model.AlarmToneId
import com.example.model.AmbientSoundId
import com.example.model.SleepTimerOption
import com.example.model.SoundCategory
import com.example.model.SystemRingtoneItem
import com.example.model.ThemePreference
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.AuroraEnd
import com.example.ui.theme.AuroraMid
import com.example.ui.theme.AuroraStart
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundsScreen(
    preferences: UserPreferences,
    systemRingtones: List<SystemRingtoneItem>,
    playingSoundId: String?,
    waveformLevels: List<Float>,
    activeAmbientSound: AmbientSoundId?,
    ambientTimerMinutes: Int,
    ambientRemainingMillis: Long?,
    ambientVolume: Float,
    onTogglePreview: (soundId: String, isSystem: Boolean) -> Unit,
    onStopPreview: () -> Unit,
    onSetDefault: (soundId: String, title: String, isSystem: Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleAmbient: (AmbientSoundId) -> Unit,
    onStopAmbient: () -> Unit,
    onAmbientTimerChange: (Int) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onUseInNewAlarm: (soundId: String, title: String, isSystem: Boolean) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onFormat24hChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0 = Alarmas, 1 = Ambiente
    var selectedCategory by remember { mutableStateOf(SoundCategory.ALL) }

    DisposableEffect(Unit) {
        onDispose { onStopPreview() }
    }

    val builtInFiltered = remember(selectedCategory) {
        when (selectedCategory) {
            SoundCategory.ALL -> AlarmToneId.entries
            SoundCategory.SYSTEM -> emptyList()
            else -> AlarmToneId.entries.filter { it.category == selectedCategory }
        }
    }

    val showSystemSection = selectedCategory == SoundCategory.ALL || selectedCategory == SoundCategory.SYSTEM

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column {
                        Text(
                            text = stringResource(R.string.sounds_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (selectedSection == 0) {
                                stringResource(R.string.sounds_subtitle)
                            } else {
                                stringResource(R.string.ambient_section_subtitle)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Sleek segmented studio switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StudioSegmentPill(
                            label = "Alarmas",
                            selected = selectedSection == 0,
                            onClick = { selectedSection = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sounds_tab_alarms")
                        )
                        StudioSegmentPill(
                            label = "Ambiente",
                            selected = selectedSection == 1,
                            onClick = {
                                onStopPreview()
                                selectedSection = 1
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sounds_tab_ambient")
                        )
                    }
                }
            }

            if (selectedSection == 1) {
                // Sleep ambient soundscapes studio
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(AuroraStart, AuroraMid, AuroraEnd)))
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.NightlightRound,
                                        contentDescription = null,
                                        tint = Color(0xFFFFB067),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (activeAmbientSound != null) {
                                            stringResource(R.string.ambient_playing_badge)
                                        } else {
                                            stringResource(R.string.ambient_section_title)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFFFB067)
                                    )
                                }
                                if (activeAmbientSound != null) {
                                    TextButton(
                                        onClick = onStopAmbient,
                                        modifier = Modifier.testTag("ambient_stop_button")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.ambient_stop),
                                            color = Color(0xFFF3F6FC)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = activeAmbientSound?.title ?: "Elige un paisaje sonoro",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFF3F6FC)
                            )

                            if (ambientRemainingMillis != null && activeAmbientSound != null) {
                                Text(
                                    text = stringResource(
                                        R.string.ambient_remaining,
                                        TimeFormatUtils.formatDurationTimer(ambientRemainingMillis)
                                    ),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = Color(0xFF9CF3F6)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = Color(0xFFF3F6FC),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = ambientVolume,
                                    onValueChange = onAmbientVolumeChange,
                                    valueRange = 0.08f..1f,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${(ambientVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = Color(0xFFF3F6FC)
                                )
                            }

                            Text(
                                text = stringResource(R.string.ambient_sleep_timer),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFB7C4DC)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SleepTimerOption.entries.forEach { opt ->
                                    val selected = ambientTimerMinutes == opt.minutes
                                    Surface(
                                        onClick = { onAmbientTimerChange(opt.minutes) },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) Color(0xFFFFB067) else Color(0xFF1D2840),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) Color(0xFFFFB067) else Color(0xFF334265)
                                        )
                                    ) {
                                        Text(
                                            text = opt.labelEs,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) Color(0xFF0E1320) else Color(0xFFF3F6FC),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(AmbientSoundId.entries, key = { it.id }) { sound ->
                    val isPlaying = activeAmbientSound == sound
                    AmbientSoundCard(
                        sound = sound,
                        icon = ambientIconFor(sound),
                        isPlaying = isPlaying,
                        onToggle = { onToggleAmbient(sound) }
                    )
                }
            } else {
                // Hero audio studio banner with live waveform visualizer
                item {
                    val isPlayingAnything = playingSoundId != null
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(AuroraStart, AuroraMid, AuroraEnd)))
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GraphicEq,
                                    contentDescription = null,
                                    tint = Color(0xFF5CE1E6),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isPlayingAnything) {
                                        stringResource(R.string.sounds_previewing)
                                    } else {
                                        stringResource(R.string.sounds_default_badge)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF5CE1E6)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preferences.defaultSoundTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF3F6FC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            WaveformVisualizer(
                                levels = waveformLevels,
                                isActive = isPlayingAnything,
                                height = 34.dp,
                                activeColor = Color(0xFF5CE1E6),
                                inactiveColor = Color(0xFFF3F6FC).copy(alpha = 0.25f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = Color(0xFFF3F6FC),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = preferences.alarmVolume,
                                    onValueChange = onVolumeChange,
                                    valueRange = 0.1f..1f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("alarm_volume_slider")
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${(preferences.alarmVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = Color(0xFFF3F6FC)
                                )
                            }
                        }
                    }
                }

                // Category filter chips
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SoundCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.labelEs) },
                                modifier = Modifier.testTag("sound_cat_${cat.name}")
                            )
                        }
                    }
                }

                items(builtInFiltered, key = { it.id }) { tone ->
                    val isPlaying = playingSoundId == tone.id
                    val isDefault = !preferences.defaultIsSystemSound && preferences.defaultSoundId == tone.id
                    SoundLibraryCard(
                        title = tone.title,
                        subtitle = "${tone.subtitle} · ${tone.durationHint}",
                        isPlaying = isPlaying,
                        isDefault = isDefault,
                        isSystem = false,
                        onTogglePlay = { onTogglePreview(tone.id, false) },
                        onSetDefault = { onSetDefault(tone.id, tone.title, false) },
                        onUseInAlarm = { onUseInNewAlarm(tone.id, tone.title, false) }
                    )
                }

                if (showSystemSection) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tonos del dispositivo",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    if (systemRingtones.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.sounds_system_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(systemRingtones, key = { it.uriString }) { ring ->
                            val isPlaying = playingSoundId == ring.uriString
                            val isDefault = preferences.defaultIsSystemSound && preferences.defaultSoundId == ring.uriString
                            SoundLibraryCard(
                                title = ring.title,
                                subtitle = "Tono de alarma del sistema",
                                isPlaying = isPlaying,
                                isDefault = isDefault,
                                isSystem = true,
                                onTogglePlay = { onTogglePreview(ring.uriString, true) },
                                onSetDefault = { onSetDefault(ring.uriString, ring.title, true) },
                                onUseInAlarm = { onUseInNewAlarm(ring.uriString, ring.title, true) }
                            )
                        }
                    }
                }
            }

            // Appearance & format settings card (always visible at bottom of Sounds)
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.sounds_theme_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val labels = mapOf(
                                ThemePreference.DARK to "Boreal",
                                ThemePreference.LIGHT to "Niebla",
                                ThemePreference.SYSTEM to "Sistema"
                            )
                            ThemePreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = preferences.themePreference == pref,
                                    onClick = { onThemeChange(pref) },
                                    label = { Text(labels[pref] ?: pref.labelEs) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.sounds_format_24h),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = preferences.use24HourFormat,
                                onCheckedChange = onFormat24hChange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun ambientIconFor(sound: AmbientSoundId): ImageVector = when (sound) {
    AmbientSoundId.LLUVIA_SUAVE -> Icons.Outlined.WaterDrop
    AmbientSoundId.RUIDO_MARRON -> Icons.Outlined.Spa
    AmbientSoundId.OLAS_MAR -> Icons.Outlined.Waves
    AmbientSoundId.BRISA_NOCTURNA -> Icons.Rounded.Air
    AmbientSoundId.CHIMENEA_CALIDA -> Icons.Outlined.LocalFireDepartment
}

@Composable
private fun AmbientSoundCard(
    sound: AmbientSoundId,
    icon: ImageVector,
    isPlaying: Boolean,
    onToggle: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.secondary
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("ambient_card_${sound.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isPlaying) 1.4.dp else 1.dp,
            color = if (isPlaying) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isPlaying) accent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPlaying) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = sound.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = sound.moodTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = sound.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
                onClick = onToggle,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (isPlaying) accent else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isPlaying) Color(0xFF0E1320) else accent
                )
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(
                        if (isPlaying) R.string.cd_stop_sound else R.string.cd_play_sound
                    )
                )
            }
        }
    }
}

@Composable
private fun SoundLibraryCard(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    isDefault: Boolean,
    isSystem: Boolean,
    onTogglePlay: () -> Unit,
    onSetDefault: () -> Unit,
    onUseInAlarm: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTogglePlay),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isPlaying || isDefault) 1.2.dp else 1.dp,
            color = when {
                isPlaying -> MaterialTheme.colorScheme.primary
                isDefault -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isPlaying) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (isPlaying) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (isPlaying) R.string.cd_stop_sound else R.string.cd_play_sound
                        )
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isDefault) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.sounds_default_badge),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isSystem) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isDefault) {
                    TextButton(onClick = onSetDefault) {
                        Text(stringResource(R.string.sounds_set_default))
                    }
                }
                TextButton(onClick = onUseInAlarm) {
                    Icon(
                        imageVector = Icons.Outlined.AlarmAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.sounds_use_in_alarm))
                }
            }
        }
    }
}
