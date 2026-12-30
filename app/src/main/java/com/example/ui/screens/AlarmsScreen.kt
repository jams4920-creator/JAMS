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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AlarmEntity
import com.example.data.TimeFormatUtils
import com.example.data.UserPreferences
import com.example.model.DismissChallenge
import com.example.ui.theme.AuroraEnd
import com.example.ui.theme.AuroraStart
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmsScreen(
    alarms: List<AlarmEntity>,
    nowMillis: Long,
    preferences: UserPreferences,
    notificationPermissionGranted: Boolean,
    exactAlarmGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onEditAlarm: (AlarmEntity) -> Unit,
    onDuplicateAlarm: (AlarmEntity) -> Unit,
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onTestAlarm: (AlarmEntity) -> Unit,
    onQuickPreset: (hour: Int, minute: Int, label: String, repeatMask: Int) -> Unit,
    onCreateNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCount = alarms.count { it.isEnabled }
    val nextTrigger = remember(alarms, nowMillis / 60_000L) {
        alarms.filter { it.isEnabled }
            .minOfOrNull {
                TimeFormatUtils.computeNextTriggerMillis(it.hour, it.minute, it.repeatDaysMask, nowMillis)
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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Refreshed summary hero header card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(AuroraStart, AuroraEnd)))
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = stringResource(R.string.alarms_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color(0xFFF3F6FC)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    nextTrigger != null -> "${stringResource(R.string.alarms_active_count, activeCount)} · ${TimeFormatUtils.formatCountdownEs(nextTrigger, nowMillis)}"
                                    else -> stringResource(R.string.alarms_none_active)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF9CF3F6)
                            )
                        }
                        Surface(
                            onClick = onCreateNew,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("header_add_alarm_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.alarms_new),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (!notificationPermissionGranted) {
                item {
                    PermissionBanner(
                        icon = Icons.Outlined.NotificationsActive,
                        message = stringResource(R.string.alarms_permission_notif),
                        actionLabel = stringResource(R.string.alarms_enable),
                        onClick = onRequestNotificationPermission,
                        tag = "request_notif_permission_button"
                    )
                }
            }

            if (!exactAlarmGranted) {
                item {
                    PermissionBanner(
                        icon = Icons.Rounded.Schedule,
                        message = stringResource(R.string.alarms_permission_exact),
                        actionLabel = stringResource(R.string.alarms_enable),
                        onClick = onRequestExactAlarmPermission,
                        tag = "request_exact_alarm_button"
                    )
                }
            }

            if (alarms.isEmpty()) {
                item {
                    EmptyAlarmsCard(onQuickPreset = onQuickPreset)
                }
            } else {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmItemCard(
                        alarm = alarm,
                        nowMillis = nowMillis,
                        use24h = preferences.use24HourFormat,
                        onToggle = { enabled -> onToggleAlarm(alarm, enabled) },
                        onClick = { onEditAlarm(alarm) },
                        onDuplicate = { onDuplicateAlarm(alarm) },
                        onDelete = { onDeleteAlarm(alarm) },
                        onTest = { onTestAlarm(alarm) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.alarms_quick_presets),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetChip("06:30 Mañana", 6, 30, "Mañana", 0b0011111, onQuickPreset)
                        PresetChip("07:30 Trabajo", 7, 30, "Trabajo", 0b0011111, onQuickPreset)
                        PresetChip("09:00 Domingo", 9, 0, "Domingo tranquilo", 0b1000000, onQuickPreset)
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    actionLabel: String,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onClick,
                modifier = Modifier.testTag(tag)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyAlarmsCard(
    onQuickPreset: (Int, Int, String, Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AlarmOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.alarms_empty_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.alarms_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChip("07:00 Despertar", 7, 0, "Despertar", 0b0011111, onQuickPreset)
                PresetChip("08:30 Energía", 8, 30, "Energía", 0b1100000, onQuickPreset)
                PresetChip("22:30 Descanso", 22, 30, "Descanso", 0b1111111, onQuickPreset)
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    hour: Int,
    minute: Int,
    alarmLabel: String,
    mask: Int,
    onQuickPreset: (Int, Int, String, Int) -> Unit
) {
    AssistChip(
        onClick = { onQuickPreset(hour, minute, alarmLabel, mask) },
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    )
}

@Composable
private fun AlarmItemCard(
    alarm: AlarmEntity,
    nowMillis: Long,
    use24h: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onTest: () -> Unit
) {
    val accent = Color(alarm.accentHex)
    val contentAlpha = if (alarm.isEnabled) 1f else 0.56f
    val triggerAt = TimeFormatUtils.computeNextTriggerMillis(
        hour = alarm.hour,
        minute = alarm.minute,
        repeatDaysMask = alarm.repeatDaysMask,
        nowMillis = nowMillis
    )
    val challenge = DismissChallenge.fromId(alarm.dismissChallenge)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alarm_card_${alarm.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (alarm.isEnabled) 1.2.dp else 1.dp,
            color = if (alarm.isEnabled) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
        )
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left vertical accent pill strip
            Box(
                modifier = Modifier
                    .padding(start = 10.dp, top = 18.dp, bottom = 18.dp)
                    .width(4.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (alarm.isEnabled) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = alarm.label.ifBlank { stringResource(R.string.alarms_label_default) },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .alpha(contentAlpha)
                    )
                    if (alarm.isEnabled) {
                        Text(
                            text = TimeFormatUtils.formatCountdownEs(triggerAt, nowMillis),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.alpha(contentAlpha)
                    ) {
                        Text(
                            text = TimeFormatUtils.formatTime(alarm.hour, alarm.minute, use24h),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 42.sp,
                                lineHeight = 46.sp,
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!use24h) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = TimeFormatUtils.formatAmPm(alarm.hour),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                    }
                    Switch(
                        checked = alarm.isEnabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.testTag("alarm_switch_${alarm.id}")
                    )
                }

                // Meta tags (repeat pills + sound + challenge badge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).alpha(contentAlpha)) {
                        if (alarm.repeatDaysMask != 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                TimeFormatUtils.WEEKDAY_SHORT_MON_FIRST.forEachIndexed { idx, letter ->
                                    val active = alarm.repeatsOnDayIndex(idx)
                                    Box(
                                        modifier = Modifier
                                            .size(21.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (active) accent.copy(alpha = 0.22f)
                                                else Color.Transparent
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 10.sp
                                            ),
                                            color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.alarms_once),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = alarm.soundTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (alarm.vibrate) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Vibration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            if (challenge != DismissChallenge.NONE) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Psychology,
                                    contentDescription = challenge.labelEs,
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = onTest,
                            modifier = Modifier.testTag("alarm_test_${alarm.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = stringResource(R.string.alarms_test),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onDuplicate,
                            modifier = Modifier.testTag("alarm_duplicate_${alarm.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.alarms_duplicate),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("alarm_delete_${alarm.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.alarms_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
