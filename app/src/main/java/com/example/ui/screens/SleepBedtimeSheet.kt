package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TimeFormatUtils
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Calendar

private data class SleepCycleOption(
    val cycles: Int,
    val hour: Int,
    val minute: Int,
    val durationLabel: String,
    val isOptimal: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepBedtimeSheet(
    nowMillis: Long,
    use24h: Boolean,
    onCreateAlarm: (hour: Int, minute: Int, label: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mode by remember { mutableIntStateOf(0) } // 0 = sleep now, 1 = target wake time
    var targetHour by remember { mutableIntStateOf(7) }
    var targetMinute by remember { mutableIntStateOf(0) }

    val wakeOptions = remember(nowMillis / 60_000L) {
        listOf(4, 5, 6, 3).map { cycles ->
            val totalMinutes = 15 + cycles * 90
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.MINUTE, totalMinutes)
            }
            val hrs = (cycles * 90) / 60
            val mins = (cycles * 90) % 60
            SleepCycleOption(
                cycles = cycles,
                hour = cal.get(Calendar.HOUR_OF_DAY),
                minute = cal.get(Calendar.MINUTE),
                durationLabel = if (mins > 0) "$hrs h $mins min" else "$hrs h",
                isOptimal = cycles == 5 || cycles == 6
            )
        }.sortedByDescending { it.cycles }
    }

    val bedtimeOptions = remember(targetHour, targetMinute) {
        listOf(6, 5, 4, 3).map { cycles ->
            val totalMinutesBack = 15 + cycles * 90
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, targetMinute)
                set(Calendar.SECOND, 0)
                add(Calendar.MINUTE, -totalMinutesBack)
            }
            val hrs = (cycles * 90) / 60
            val mins = (cycles * 90) % 60
            SleepCycleOption(
                cycles = cycles,
                hour = cal.get(Calendar.HOUR_OF_DAY),
                minute = cal.get(Calendar.MINUTE),
                durationLabel = if (mins > 0) "$hrs h $mins min" else "$hrs h",
                isOptimal = cycles == 5 || cycles == 6
            )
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bedtime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.sleep_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.sleep_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TabRow(
                selectedTabIndex = mode,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    text = { Text(stringResource(R.string.sleep_mode_now)) },
                    modifier = Modifier.testTag("sleep_tab_now")
                )
                Tab(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    text = { Text(stringResource(R.string.sleep_mode_wake)) },
                    modifier = Modifier.testTag("sleep_tab_wake")
                )
            }

            if (mode == 1) {
                // Target wake-up time stepper card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sleep_wake_target_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    val total = (targetHour * 60 + targetMinute - 15 + 1440) % 1440
                                    targetHour = total / 60
                                    targetMinute = total % 60
                                },
                                modifier = Modifier.testTag("sleep_wake_minus")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Menos 15 min")
                            }
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = TimeFormatUtils.formatTime(targetHour, targetMinute, use24h),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 38.sp,
                                        lineHeight = 42.sp,
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!use24h) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = TimeFormatUtils.formatAmPm(targetHour),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    val total = (targetHour * 60 + targetMinute + 15) % 1440
                                    targetHour = total / 60
                                    targetMinute = total % 60
                                },
                                modifier = Modifier.testTag("sleep_wake_plus")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Más 15 min")
                            }
                        }
                    }
                }
            }

            val options = if (mode == 0) wakeOptions else bedtimeOptions
            val actionText = if (mode == 0) {
                stringResource(R.string.sleep_create_alarm)
            } else {
                stringResource(R.string.sleep_bedtime_reminder)
            }
            val alarmLabelPrefix = if (mode == 0) "Despertar" else "Hora de dormir"

            options.forEach { opt ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (opt.isOptimal) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (opt.isOptimal) 1.3.dp else 1.dp,
                        color = if (opt.isOptimal) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (mode == 0) Icons.Outlined.WbTwilight else Icons.Outlined.Bedtime,
                                contentDescription = null,
                                tint = if (opt.isOptimal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = TimeFormatUtils.formatTime(opt.hour, opt.minute, use24h) +
                                            if (use24h) "" else " ${TimeFormatUtils.formatAmPm(opt.hour)}",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (opt.isOptimal) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.sleep_optimal_badge),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.sleep_cycles_count, opt.cycles, opt.durationLabel),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                onCreateAlarm(opt.hour, opt.minute, "$alarmLabelPrefix (${opt.durationLabel})")
                                onDismiss()
                            },
                            modifier = Modifier.testTag("sleep_create_alarm_${opt.cycles}")
                        ) {
                            Icon(Icons.Outlined.AlarmAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(actionText, maxLines = 1)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}
