package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TimeFormatUtils
import com.example.ui.StopwatchState
import com.example.ui.TimerMode
import com.example.ui.TimerState
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TimerStopwatchSheet(
    initialTab: Int,
    onTabChange: (Int) -> Unit,
    timerState: TimerState,
    stopwatchState: StopwatchState,
    onSelectTimerPreset: (Int) -> Unit,
    onAdjustTimerSeconds: (Int) -> Unit,
    onSwitchTimerMode: (TimerMode) -> Unit,
    onSelectPomodoroConfig: (focusMin: Int, breakMin: Int) -> Unit,
    onStartOrPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDismissFinishedTimer: () -> Unit,
    onStartOrPauseStopwatch: () -> Unit,
    onLapStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = initialTab,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = initialTab == 0,
                    onClick = { onTabChange(0) },
                    text = { Text(stringResource(R.string.timer_title)) },
                    modifier = Modifier.testTag("tab_timer")
                )
                Tab(
                    selected = initialTab == 1,
                    onClick = { onTabChange(1) },
                    text = { Text(stringResource(R.string.stopwatch_title)) },
                    modifier = Modifier.testTag("tab_stopwatch")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (initialTab == 0) {
                // Mode switcher: Simple | Pomodoro
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModePill(
                        label = stringResource(R.string.timer_mode_simple),
                        selected = timerState.mode == TimerMode.SIMPLE,
                        onClick = { onSwitchTimerMode(TimerMode.SIMPLE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_mode_simple")
                    )
                    ModePill(
                        label = stringResource(R.string.timer_mode_pomodoro),
                        selected = timerState.mode == TimerMode.POMODORO,
                        onClick = { onSwitchTimerMode(TimerMode.POMODORO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_mode_pomodoro")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val progress = (timerState.remainingMillis.toFloat() / (timerState.presetSeconds * 1000f).coerceAtLeast(1f))
                    .coerceIn(0f, 1f)
                val primary = when {
                    timerState.isFinished -> MaterialTheme.colorScheme.tertiary
                    timerState.mode == TimerMode.POMODORO && timerState.isBreakPhase -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.primary
                }
                val track = MaterialTheme.colorScheme.surfaceVariant

                Box(
                    modifier = Modifier.size(204.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(204.dp)) {
                        val stroke = 13.dp.toPx()
                        drawArc(
                            color = track,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primary,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (timerState.mode == TimerMode.POMODORO) {
                            Text(
                                text = if (timerState.isBreakPhase) {
                                    stringResource(R.string.timer_phase_break, timerState.completedCycles)
                                } else {
                                    stringResource(R.string.timer_phase_focus, timerState.completedCycles + 1)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(
                            text = TimeFormatUtils.formatDurationTimer(timerState.remainingMillis),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 36.sp,
                                lineHeight = 42.sp,
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (timerState.isFinished) {
                            Text(
                                text = stringResource(R.string.timer_finished),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (timerState.mode == TimerMode.SIMPLE) {
                    // Quick delta adjust buttons
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(-60 to "-1 min", -10 to "-10 s", 30 to "+30 s", 60 to "+1 min", 300 to "+5 min").forEach { (delta, lbl) ->
                            FilterChip(
                                selected = false,
                                enabled = !timerState.isRunning,
                                onClick = { onAdjustTimerSeconds(delta) },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            60 to "1 min",
                            180 to "3 min",
                            300 to "5 min",
                            600 to "10 min",
                            900 to "15 min",
                            1800 to "30 min"
                        ).forEach { (secs, label) ->
                            FilterChip(
                                selected = timerState.presetSeconds == secs && !timerState.isRunning,
                                onClick = { onSelectTimerPreset(secs) },
                                label = { Text(label) }
                            )
                        }
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = timerState.focusSeconds == 25 * 60 && timerState.breakSeconds == 5 * 60,
                            onClick = { onSelectPomodoroConfig(25, 5) },
                            label = { Text(stringResource(R.string.timer_pomodoro_25)) }
                        )
                        FilterChip(
                            selected = timerState.focusSeconds == 45 * 60 && timerState.breakSeconds == 10 * 60,
                            onClick = { onSelectPomodoroConfig(45, 10) },
                            label = { Text(stringResource(R.string.timer_pomodoro_45)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = onResetTimer,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("timer_reset_button")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.timer_reset))
                    }
                    if (timerState.isFinished) {
                        Button(
                            onClick = onDismissFinishedTimer,
                            modifier = Modifier
                                .weight(1.4f)
                                .height(52.dp)
                                .testTag("timer_stop_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsOff, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (timerState.mode == TimerMode.POMODORO) {
                                    if (timerState.isBreakPhase) "Siguiente enfoque" else "Ir a descanso"
                                } else {
                                    stringResource(R.string.ringing_dismiss)
                                }
                            )
                        }
                    } else {
                        Button(
                            onClick = onStartOrPauseTimer,
                            modifier = Modifier
                                .weight(1.4f)
                                .height(52.dp)
                                .testTag("timer_toggle_button")
                        ) {
                            Icon(
                                if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                when {
                                    timerState.isRunning -> stringResource(R.string.timer_pause)
                                    timerState.remainingMillis < timerState.presetSeconds * 1000L -> stringResource(R.string.timer_resume)
                                    else -> stringResource(R.string.timer_start)
                                }
                            )
                        }
                    }
                }
            } else {
                // Stopwatch tab
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = TimeFormatUtils.formatStopwatch(stopwatchState.elapsedMillis),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 44.sp,
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onResetStopwatch,
                        enabled = stopwatchState.elapsedMillis > 0L,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("stopwatch_reset_button")
                    ) {
                        Text(stringResource(R.string.timer_reset))
                    }
                    FilledTonalButton(
                        onClick = onLapStopwatch,
                        enabled = stopwatchState.isRunning || stopwatchState.elapsedMillis > 0L,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("stopwatch_lap_button")
                    ) {
                        Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.stopwatch_lap))
                    }
                    Button(
                        onClick = onStartOrPauseStopwatch,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(52.dp)
                            .testTag("stopwatch_toggle_button")
                    ) {
                        Text(
                            if (stopwatchState.isRunning) stringResource(R.string.timer_pause)
                            else stringResource(R.string.timer_start)
                        )
                    }
                }

                if (stopwatchState.laps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.stopwatch_laps),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        items(stopwatchState.laps, key = { it.index }) { lap ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "#${lap.index}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "+${TimeFormatUtils.formatStopwatch(lap.splitMillis)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = TimeFormatUtils.formatStopwatch(lap.totalMillis),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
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
