package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AlarmEntity
import com.example.data.TimeFormatUtils
import com.example.model.AlarmToneId
import com.example.model.SystemRingtoneItem
import com.example.ui.theme.AlarmAccentPalette
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditorSheet(
    editingAlarm: AlarmEntity?,
    defaultSoundId: String,
    defaultSoundTitle: String,
    defaultIsSystemSound: Boolean,
    use24h: Boolean,
    systemRingtones: List<SystemRingtoneItem>,
    playingSoundId: String?,
    onTogglePreview: (String, Boolean) -> Unit,
    onStopPreview: () -> Unit,
    onSave: (AlarmEntity) -> Unit,
    onDelete: ((AlarmEntity) -> Unit)?,
    onDuplicate: ((AlarmEntity) -> Unit)? = null,
    onTestAlarm: (label: String, soundId: String, soundTitle: String, isSystem: Boolean, vibrate: Boolean, gentle: Boolean, snooze: Int, challenge: String) -> Unit,
    onDismiss: () -> Unit
) {
    val nowCal = remember { Calendar.getInstance() }
    val initialHour = editingAlarm?.hour ?: nowCal.get(Calendar.HOUR_OF_DAY)
    val initialMinute = editingAlarm?.minute ?: ((nowCal.get(Calendar.MINUTE) + 5) % 60)

    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = use24h
    )
    var label by remember { mutableStateOf(editingAlarm?.label ?: "") }
    var repeatMask by remember { mutableIntStateOf(editingAlarm?.repeatDaysMask ?: 0) }
    var soundId by remember { mutableStateOf(editingAlarm?.soundId ?: defaultSoundId) }
    var soundTitle by remember { mutableStateOf(editingAlarm?.soundTitle ?: defaultSoundTitle) }
    var isSystemSound by remember { mutableStateOf(editingAlarm?.isSystemSound ?: defaultIsSystemSound) }
    var vibrate by remember { mutableStateOf(editingAlarm?.vibrate ?: true) }
    var gentleWake by remember { mutableStateOf(editingAlarm?.gentleWake ?: true) }
    var snoozeMinutes by remember { mutableIntStateOf(editingAlarm?.snoozeMinutes ?: 10) }
    var accentHex by remember { mutableLongStateOf(editingAlarm?.accentHex ?: AlarmAccentPalette.first()) }
    var dismissChallenge by remember { mutableStateOf(com.example.model.DismissChallenge.fromId(editingAlarm?.dismissChallenge)) }
    var showSoundList by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    DisposableEffect(Unit) {
        onDispose { onStopPreview() }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onStopPreview()
            onDismiss()
        },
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingAlarm == null) {
                        stringResource(R.string.alarms_new)
                    } else {
                        stringResource(R.string.alarms_edit)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (editingAlarm != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onDuplicate != null) {
                            TextButton(
                                onClick = {
                                    onStopPreview()
                                    onDuplicate(
                                        editingAlarm.copy(
                                            id = 0,
                                            hour = timeState.hour,
                                            minute = timeState.minute,
                                            label = label.trim().ifBlank { "Alarma" },
                                            repeatDaysMask = repeatMask,
                                            soundId = soundId,
                                            soundTitle = soundTitle,
                                            isSystemSound = isSystemSound,
                                            vibrate = vibrate,
                                            gentleWake = gentleWake,
                                            snoozeMinutes = snoozeMinutes,
                                            accentHex = accentHex,
                                            dismissChallenge = dismissChallenge.id,
                                            isEnabled = true,
                                            createdAt = System.currentTimeMillis()
                                        )
                                    )
                                    onDismiss()
                                },
                                modifier = Modifier.testTag("editor_duplicate_alarm")
                            ) {
                                Text(stringResource(R.string.alarms_duplicate))
                            }
                        }
                        if (onDelete != null) {
                            TextButton(
                                onClick = {
                                    onStopPreview()
                                    onDelete(editingAlarm)
                                    onDismiss()
                                },
                                modifier = Modifier.testTag("editor_delete_alarm")
                            ) {
                                Text(
                                    text = stringResource(R.string.alarms_delete),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Time picker centered
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = timeState)
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text(stringResource(R.string.alarms_label_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_label_input")
            )

            // Repeat days selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${stringResource(R.string.alarms_repeat)} · ${TimeFormatUtils.formatRepeatSummary(repeatMask)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TimeFormatUtils.WEEKDAY_SHORT_MON_FIRST.forEachIndexed { idx, letter ->
                        val selected = (repeatMask and (1 shl idx)) != 0
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Color(accentHex)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    repeatMask = repeatMask xor (1 shl idx)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color(0xFF0B0D12) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = repeatMask == 0,
                        onClick = { repeatMask = 0 },
                        label = { Text(stringResource(R.string.alarms_once)) }
                    )
                    FilterChip(
                        selected = repeatMask == 0b0011111,
                        onClick = { repeatMask = 0b0011111 },
                        label = { Text(stringResource(R.string.alarms_weekdays)) }
                    )
                    FilterChip(
                        selected = repeatMask == 0b1100000,
                        onClick = { repeatMask = 0b1100000 },
                        label = { Text(stringResource(R.string.alarms_weekends)) }
                    )
                    FilterChip(
                        selected = repeatMask == 0b1111111,
                        onClick = { repeatMask = 0b1111111 },
                        label = { Text(stringResource(R.string.alarms_every_day)) }
                    )
                }
            }

            // Sound picker card with inline preview
            Surface(
                onClick = { showSoundList = !showSoundList },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_sound_selector")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.alarms_sound),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = soundTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { onTogglePreview(soundId, isSystemSound) }) {
                        Icon(
                            imageVector = if (playingSoundId == soundId) Icons.Rounded.Stop else Icons.Outlined.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_sound),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (showSoundList) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        AlarmToneId.entries.forEach { tone ->
                            val isSelected = !isSystemSound && soundId == tone.id
                            val isPlaying = playingSoundId == tone.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        soundId = tone.id
                                        soundTitle = tone.title
                                        isSystemSound = false
                                    }
                                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tone.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = tone.durationHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onTogglePreview(tone.id, false) }) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Outlined.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play_sound),
                                        tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (systemRingtones.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                            Text(
                                text = stringResource(R.string.sounds_cat_system),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                            systemRingtones.take(8).forEach { ring ->
                                val isSelected = isSystemSound && soundId == ring.uriString
                                val isPlaying = playingSoundId == ring.uriString
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            soundId = ring.uriString
                                            soundTitle = ring.title
                                            isSystemSound = true
                                        }
                                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.width(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = ring.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onTogglePreview(ring.uriString, true) }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Outlined.PlayArrow,
                                            contentDescription = stringResource(R.string.cd_play_sound),
                                            tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Vibration & Gentle wake switches
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.alarms_vibrate),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(checked = vibrate, onCheckedChange = { vibrate = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = stringResource(R.string.alarms_gentle_wake),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.alarms_gentle_wake_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = gentleWake, onCheckedChange = { gentleWake = it })
            }

            // Snooze duration
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.alarms_snooze_duration),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 30).forEach { mins ->
                        FilterChip(
                            selected = snoozeMinutes == mins,
                            onClick = { snoozeMinutes = mins },
                            label = { Text(stringResource(R.string.alarms_min_short, mins)) }
                        )
                    }
                }
            }

            // Wake-up dismiss challenge
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.challenge_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.example.model.DismissChallenge.entries.forEach { option ->
                        FilterChip(
                            selected = dismissChallenge == option,
                            onClick = { dismissChallenge = option },
                            label = { Text(option.labelEs) },
                            modifier = Modifier.testTag("challenge_chip_${option.id}")
                        )
                    }
                }
                Text(
                    text = dismissChallenge.descriptionEs,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Accent dots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.alarms_color_tag),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AlarmAccentPalette.forEach { hex ->
                        val selected = accentHex == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { accentHex = hex }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onStopPreview()
                        onTestAlarm(
                            label,
                            soundId,
                            soundTitle,
                            isSystemSound,
                            vibrate,
                            gentleWake,
                            snoozeMinutes,
                            dismissChallenge.id
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("editor_test_alarm_button")
                ) {
                    Text(stringResource(R.string.alarms_test))
                }
                Button(
                    onClick = {
                        onStopPreview()
                        val updated = AlarmEntity(
                            id = editingAlarm?.id ?: 0,
                            hour = timeState.hour,
                            minute = timeState.minute,
                            label = label.trim().ifBlank { "Alarma" },
                            isEnabled = true,
                            repeatDaysMask = repeatMask,
                            soundId = soundId,
                            soundTitle = soundTitle,
                            isSystemSound = isSystemSound,
                            vibrate = vibrate,
                            gentleWake = gentleWake,
                            snoozeMinutes = snoozeMinutes,
                            accentHex = accentHex,
                            dismissChallenge = dismissChallenge.id,
                            createdAt = editingAlarm?.createdAt ?: System.currentTimeMillis()
                        )
                        onSave(updated)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp)
                        .testTag("editor_save_alarm_button")
                ) {
                    Text(stringResource(R.string.alarms_save))
                }
            }
        }
    }
}
