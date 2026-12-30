package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SantoralMexico
import com.example.data.TimeFormatUtils
import com.example.data.UserPreferences
import com.example.data.WorldClockEntity
import com.example.model.ClockFaceStyle
import com.example.model.WORLD_CITY_PRESETS
import com.example.model.WorldCityPreset
import com.example.ui.NextAlarmSummary
import com.example.ui.StopwatchState
import com.example.ui.TimerMode
import com.example.ui.TimerState
import com.example.ui.components.ClockFaceRenderer
import com.example.ui.theme.AuroraEnd
import com.example.ui.theme.AuroraMid
import com.example.ui.theme.AuroraStart
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockScreen(
    nowMillis: Long,
    preferences: UserPreferences,
    nextAlarm: NextAlarmSummary?,
    worldClocks: List<WorldClockEntity>,
    timerState: TimerState,
    stopwatchState: StopwatchState,
    onToggleAnalogMode: (Boolean) -> Unit,
    onSelectClockFace: (ClockFaceStyle) -> Unit,
    onOpenAlarmsTab: () -> Unit,
    onOpenTimerSheet: () -> Unit,
    onOpenStopwatchSheet: () -> Unit,
    onOpenNightstand: () -> Unit,
    onOpenSleepSheet: () -> Unit,
    onAddWorldClock: (WorldCityPreset) -> Unit,
    onRemoveWorldClock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCitySheet by remember { mutableStateOf(false) }
    var showFaceGallerySheet by remember { mutableStateOf(false) }
    val activeFace = preferences.clockFaceStyle

    val cal = remember(nowMillis / 1000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val greeting = when (hour24) {
        in 5..11 -> "Buenos días"
        in 12..19 -> "Buenas tardes"
        else -> "Buenas noches"
    }

    val todaySaint = remember(cal.get(Calendar.YEAR), cal.get(Calendar.DAY_OF_YEAR)) {
        SantoralMexico.forDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    val sleepEstimateText = remember(nextAlarm, nowMillis / 60_000L) {
        if (nextAlarm == null) null
        else {
            val diffMin = ((nextAlarm.triggerAtMillis - nowMillis) / 60_000L).coerceAtLeast(0L)
            if (diffMin in 30L..900L) {
                val h = diffMin / 60L
                val m = diffMin % 60L
                if (m > 0) "$h h $m min" else "$h h"
            } else null
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Editorial top header with greeting, date, saint pill, and quick icon actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = TimeFormatUtils.formatFullDateEs(nowMillis),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = todaySaint.primaryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(
                            onClick = onOpenNightstand,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.testTag("open_nightstand_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NightlightRound,
                                contentDescription = stringResource(R.string.nightstand_open)
                            )
                        }
                        FilledTonalIconButton(
                            onClick = { showFaceGallerySheet = true },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("open_clock_faces_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = stringResource(R.string.clock_faces_title)
                            )
                        }
                    }
                }
            }

            // Aurora hero clock showcase card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f),
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                        )
                    ),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(AuroraStart, AuroraMid, AuroraEnd)
                                )
                            )
                    ) {
                        // Subtle top-right aurora halo
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF5CE1E6).copy(alpha = 0.16f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedContent(
                                targetState = activeFace,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "clockHeroFace"
                            ) { face ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (!face.isDigital) {
                                        ClockFaceRenderer(
                                            style = face,
                                            nowMillis = nowMillis,
                                            use24h = preferences.use24HourFormat,
                                            isCompact = false,
                                            modifier = Modifier
                                                .fillMaxWidth(0.68f)
                                                .padding(vertical = 4.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = buildString {
                                                append(TimeFormatUtils.formatTime(hour24, minute, preferences.use24HourFormat))
                                                append(String.format(":%02d", second))
                                                if (!preferences.use24HourFormat) {
                                                    append(" ")
                                                    append(TimeFormatUtils.formatAmPm(hour24))
                                                }
                                            },
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                letterSpacing = 1.4.sp
                                            ),
                                            color = Color(0xFFF3F6FC)
                                        )
                                    } else {
                                        ClockFaceRenderer(
                                            style = face,
                                            nowMillis = nowMillis,
                                            use24h = preferences.use24HourFormat,
                                            isCompact = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF0A1626).copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, Color(0xFF5CE1E6).copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = face.labelEs,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF9CF3F6),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Bento Quick Dashboard Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoActionTile(
                            title = stringResource(R.string.clock_next_alarm),
                            primaryValue = if (nextAlarm != null) {
                                TimeFormatUtils.formatTime(
                                    nextAlarm.alarm.hour,
                                    nextAlarm.alarm.minute,
                                    preferences.use24HourFormat
                                ) + if (preferences.use24HourFormat) "" else " ${TimeFormatUtils.formatAmPm(nextAlarm.alarm.hour)}"
                            } else "—:—",
                            secondaryText = when {
                                nextAlarm == null -> stringResource(R.string.clock_no_alarm)
                                sleepEstimateText != null -> "${TimeFormatUtils.formatCountdownEs(nextAlarm.triggerAtMillis, nowMillis)}"
                                else -> nextAlarm.alarm.label
                            },
                            icon = if (nextAlarm != null) Icons.Rounded.AlarmOn else Icons.Outlined.Alarm,
                            accentColor = MaterialTheme.colorScheme.primary,
                            isHighlighted = nextAlarm != null,
                            onClick = onOpenAlarmsTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("next_alarm_card")
                        )

                        BentoActionTile(
                            title = stringResource(R.string.sleep_title),
                            primaryValue = sleepEstimateText ?: "90 min",
                            secondaryText = if (sleepEstimateText != null) {
                                "Si duermes ahora"
                            } else {
                                stringResource(R.string.sleep_card_cta)
                            },
                            icon = Icons.Outlined.Bedtime,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            isHighlighted = false,
                            onClick = onOpenSleepSheet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_sleep_sheet_button")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val timerValue = when {
                            timerState.isFinished -> "¡Listo!"
                            timerState.isRunning -> TimeFormatUtils.formatDurationTimer(timerState.remainingMillis)
                            else -> TimeFormatUtils.formatDurationTimer(timerState.presetSeconds * 1000L)
                        }
                        val timerSub = when {
                            timerState.mode == TimerMode.POMODORO && timerState.isBreakPhase -> "Descanso"
                            timerState.mode == TimerMode.POMODORO -> "Pomodoro"
                            timerState.isRunning -> "En curso"
                            else -> "Ajustable"
                        }
                        BentoActionTile(
                            title = stringResource(R.string.clock_timer),
                            primaryValue = timerValue,
                            secondaryText = timerSub,
                            icon = Icons.Outlined.HourglassTop,
                            accentColor = MaterialTheme.colorScheme.primary,
                            isHighlighted = timerState.isRunning || timerState.isFinished,
                            onClick = onOpenTimerSheet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_timer_button")
                        )

                        BentoActionTile(
                            title = stringResource(R.string.clock_stopwatch),
                            primaryValue = if (stopwatchState.elapsedMillis > 0L) {
                                TimeFormatUtils.formatStopwatch(stopwatchState.elapsedMillis)
                            } else {
                                "00:00.00"
                            },
                            secondaryText = if (stopwatchState.laps.isNotEmpty()) {
                                "${stopwatchState.laps.size} vueltas"
                            } else if (stopwatchState.isRunning) "Corriendo" else "Con vueltas",
                            icon = Icons.Outlined.Timer,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            isHighlighted = stopwatchState.isRunning,
                            onClick = onOpenStopwatchSheet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_stopwatch_button")
                        )
                    }
                }
            }

            // Live horizontal clock face carousel selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stringResource(R.string.clock_faces_title)} (${ClockFaceStyle.entries.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = { showFaceGallerySheet = true },
                            modifier = Modifier.testTag("see_all_faces_button")
                        ) {
                            Text(stringResource(R.string.clock_faces_see_all))
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(ClockFaceStyle.entries, key = { it.id }) { face ->
                            ClockFaceMiniCard(
                                face = face,
                                selected = face == activeFace,
                                nowMillis = nowMillis,
                                use24h = preferences.use24HourFormat,
                                onClick = { onSelectClockFace(face) }
                            )
                        }
                    }
                }
            }

            // World Clocks header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.clock_world_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    FilledTonalButton(
                        onClick = { showAddCitySheet = true },
                        modifier = Modifier.testTag("add_world_city_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.clock_add_city))
                    }
                }
            }

            items(worldClocks, key = { it.zoneId }) { city ->
                val snapshot = TimeFormatUtils.worldTimeSnapshot(
                    zoneId = city.zoneId,
                    nowMillis = nowMillis,
                    use24h = preferences.use24HourFormat
                )
                WorldClockRow(
                    city = city,
                    snapshot = snapshot,
                    onRemove = { onRemoveWorldClock(city.zoneId) }
                )
            }
        }
    }

    if (showAddCitySheet) {
        val existingIds = remember(worldClocks) { worldClocks.map { it.zoneId }.toSet() }
        AddWorldCitySheet(
            existingZoneIds = existingIds,
            onDismiss = { showAddCitySheet = false },
            onSelectCity = { preset ->
                onAddWorldClock(preset)
                showAddCitySheet = false
            }
        )
    }

    if (showFaceGallerySheet) {
        ClockFaceGallerySheet(
            activeFace = activeFace,
            nowMillis = nowMillis,
            use24h = preferences.use24HourFormat,
            onSelectFace = { style ->
                onSelectClockFace(style)
                showFaceGallerySheet = false
            },
            onDismiss = { showFaceGallerySheet = false }
        )
    }
}

@Composable
private fun BentoActionTile(
    title: String,
    primaryValue: String,
    secondaryText: String,
    icon: ImageVector,
    accentColor: Color,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (isHighlighted) {
            accentColor.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isHighlighted) 1.3.dp else 1.dp,
            color = if (isHighlighted) {
                accentColor.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = secondaryText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isHighlighted) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ClockFaceMiniCard(
    face: ClockFaceStyle,
    selected: Boolean,
    nowMillis: Long,
    use24h: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .width(96.dp)
            .testTag("clock_face_card_${face.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                ClockFaceRenderer(
                    style = face,
                    nowMillis = nowMillis,
                    use24h = use24h,
                    isCompact = true,
                    modifier = Modifier.size(62.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = face.labelEs,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockFaceGallerySheet(
    activeFace: ClockFaceStyle,
    nowMillis: Long,
    use24h: Boolean,
    onSelectFace: (ClockFaceStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.clock_faces_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.clock_faces_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ClockFaceStyle.entries.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { face ->
                            val selected = face == activeFace
                            Surface(
                                onClick = { onSelectFace(face) },
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gallery_face_${face.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ClockFaceRenderer(
                                            style = face,
                                            nowMillis = nowMillis,
                                            use24h = use24h,
                                            isCompact = true,
                                            modifier = Modifier.size(92.dp)
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = face.labelEs,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = face.subtitleEs,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}

@Composable
private fun WorldClockRow(
    city: WorldClockEntity,
    snapshot: TimeFormatUtils.WorldTimeSnapshot,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (snapshot.isDaytime) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (snapshot.isDaytime) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = if (snapshot.isDaytime) {
                        stringResource(R.string.clock_day_indicator)
                    } else {
                        stringResource(R.string.clock_night_indicator)
                    },
                    tint = if (snapshot.isDaytime) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.city,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${snapshot.dayDeltaLabel} · ${snapshot.offsetDiffLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = snapshot.timeText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (snapshot.amPm.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = snapshot.amPm,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("remove_city_${city.zoneId}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.cd_delete_city),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWorldCitySheet(
    existingZoneIds: Set<String>,
    onDismiss: () -> Unit,
    onSelectCity: (WorldCityPreset) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(query, existingZoneIds) {
        WORLD_CITY_PRESETS.filter { preset ->
            preset.zoneId !in existingZoneIds &&
                (query.isBlank() ||
                    preset.city.contains(query, ignoreCase = true) ||
                    preset.country.contains(query, ignoreCase = true))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.clock_add_city),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.clock_search_city)) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_city_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                items(filtered, key = { it.zoneId }) { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCity(preset) }
                            .padding(vertical = 14.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.city,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = preset.country,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}
