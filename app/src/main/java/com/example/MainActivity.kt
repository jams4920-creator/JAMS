package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AlarmEntity
import com.example.ui.AlbaViewModel
import com.example.ui.screens.AlarmEditorSheet
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.NightstandScreen
import com.example.ui.screens.SleepBedtimeSheet
import com.example.ui.screens.SoundsScreen
import com.example.ui.screens.TimerStopwatchSheet
import com.example.ui.theme.AlbaTheme

enum class AlbaTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    CLOCK("clock", R.string.nav_clock, Icons.Rounded.Schedule, Icons.Outlined.Schedule),
    ALARMS("alarms", R.string.nav_alarms, Icons.Rounded.Alarm, Icons.Outlined.Alarm),
    CALENDAR("calendar", R.string.nav_calendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    SOUNDS("sounds", R.string.nav_sounds, Icons.Rounded.MusicNote, Icons.Outlined.MusicNote)
}

class MainActivity : ComponentActivity() {
    private val viewModel: AlbaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            AlbaTheme(themePreference = preferences.themePreference) {
                AlbaMainScaffold(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshExactAlarmPermission()
    }
}

@Composable
private fun AlbaMainScaffold(viewModel: AlbaViewModel) {
    val context = LocalContext.current

    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val worldClocks by viewModel.worldClocks.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val nextAlarm by viewModel.nextAlarm.collectAsStateWithLifecycle()
    val systemRingtones by viewModel.systemRingtones.collectAsStateWithLifecycle()
    val playingSoundId by viewModel.playingSoundId.collectAsStateWithLifecycle()
    val waveformLevels by viewModel.waveformLevels.collectAsStateWithLifecycle()
    val activeAmbientSound by viewModel.activeAmbientSound.collectAsStateWithLifecycle()
    val ambientTimerMinutes by viewModel.ambientTimerMinutes.collectAsStateWithLifecycle()
    val ambientRemainingMillis by viewModel.ambientRemainingMillis.collectAsStateWithLifecycle()
    val ambientVolume by viewModel.ambientVolume.collectAsStateWithLifecycle()
    val exactAlarmAllowed by viewModel.exactAlarmAllowed.collectAsStateWithLifecycle()
    val calYear by viewModel.calYear.collectAsStateWithLifecycle()
    val calMonth by viewModel.calMonth.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val stopwatchState by viewModel.stopwatchState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AlbaTab.CLOCK) }
    var showAlarmEditor by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<AlarmEntity?>(null) }
    var preselectedSoundForNewAlarm by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }

    var showUtilitySheet by remember { mutableStateOf(false) }
    var utilityTab by rememberSaveable { mutableIntStateOf(0) }
    var showNightstand by rememberSaveable { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }

    var notificationGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationGranted = granted
    }

    LaunchedEffect(Unit) {
        if (!notificationGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BackHandler(enabled = currentTab != AlbaTab.CLOCK && !showAlarmEditor && !showUtilitySheet && !showNightstand && !showSleepSheet) {
        currentTab = AlbaTab.CLOCK
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                floatingActionButton = {
                    if (currentTab == AlbaTab.ALARMS) {
                        FloatingActionButton(
                            onClick = {
                                editingAlarm = null
                                preselectedSoundForNewAlarm = null
                                showAlarmEditor = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .padding(bottom = if (useRail) 0.dp else 72.dp)
                                .testTag("fab_add_alarm")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_alarm)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            AlbaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        Crossfade(targetState = currentTab, label = "albaTabFade") { tab ->
                            when (tab) {
                                AlbaTab.CLOCK -> ClockScreen(
                                    nowMillis = nowMillis,
                                    preferences = preferences,
                                    nextAlarm = nextAlarm,
                                    worldClocks = worldClocks,
                                    timerState = timerState,
                                    stopwatchState = stopwatchState,
                                    onToggleAnalogMode = viewModel::setPreferAnalogClock,
                                    onSelectClockFace = viewModel::setClockFaceStyle,
                                    onOpenAlarmsTab = { currentTab = AlbaTab.ALARMS },
                                    onOpenTimerSheet = {
                                        utilityTab = 0
                                        showUtilitySheet = true
                                    },
                                    onOpenStopwatchSheet = {
                                        utilityTab = 1
                                        showUtilitySheet = true
                                    },
                                    onOpenNightstand = { showNightstand = true },
                                    onOpenSleepSheet = { showSleepSheet = true },
                                    onAddWorldClock = viewModel::addWorldClock,
                                    onRemoveWorldClock = viewModel::removeWorldClock
                                )

                                AlbaTab.ALARMS -> AlarmsScreen(
                                    alarms = alarms,
                                    nowMillis = nowMillis,
                                    preferences = preferences,
                                    notificationPermissionGranted = notificationGranted,
                                    exactAlarmGranted = exactAlarmAllowed,
                                    onRequestNotificationPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    },
                                    onRequestExactAlarmPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            runCatching { context.startActivity(intent) }
                                        }
                                    },
                                    onToggleAlarm = viewModel::toggleAlarm,
                                    onEditAlarm = { alarm ->
                                        editingAlarm = alarm
                                        preselectedSoundForNewAlarm = null
                                        showAlarmEditor = true
                                    },
                                    onDuplicateAlarm = viewModel::duplicateAlarm,
                                    onDeleteAlarm = viewModel::deleteAlarm,
                                    onTestAlarm = { alarm ->
                                        viewModel.launchTestAlarm(
                                            label = alarm.label,
                                            soundId = alarm.soundId,
                                            soundTitle = alarm.soundTitle,
                                            isSystemSound = alarm.isSystemSound,
                                            vibrate = alarm.vibrate,
                                            gentleWake = alarm.gentleWake,
                                            snoozeMinutes = alarm.snoozeMinutes,
                                            dismissChallenge = alarm.dismissChallenge
                                        )
                                    },
                                    onQuickPreset = { h, m, label, mask ->
                                        viewModel.createQuickPresetAlarm(h, m, label, mask)
                                    },
                                    onCreateNew = {
                                        editingAlarm = null
                                        preselectedSoundForNewAlarm = null
                                        showAlarmEditor = true
                                    }
                                )

                                AlbaTab.CALENDAR -> CalendarScreen(
                                    calYear = calYear,
                                    calMonth = calMonth,
                                    selectedDay = selectedDay,
                                    events = events,
                                    alarms = alarms,
                                    preferences = preferences,
                                    onMonthDelta = viewModel::selectMonthDelta,
                                    onJumpToday = viewModel::jumpToToday,
                                    onJumpToDate = viewModel::jumpToDate,
                                    onSelectDay = viewModel::selectDay,
                                    onSaveEvent = viewModel::saveEvent,
                                    onDeleteEvent = viewModel::deleteEvent
                                )

                                AlbaTab.SOUNDS -> SoundsScreen(
                                    preferences = preferences,
                                    systemRingtones = systemRingtones,
                                    playingSoundId = playingSoundId,
                                    waveformLevels = waveformLevels,
                                    activeAmbientSound = activeAmbientSound,
                                    ambientTimerMinutes = ambientTimerMinutes,
                                    ambientRemainingMillis = ambientRemainingMillis,
                                    ambientVolume = ambientVolume,
                                    onTogglePreview = viewModel::togglePreviewSound,
                                    onStopPreview = viewModel::stopPreview,
                                    onSetDefault = viewModel::setDefaultSound,
                                    onVolumeChange = viewModel::setVolume,
                                    onToggleAmbient = viewModel::toggleAmbientSound,
                                    onStopAmbient = viewModel::stopAmbientSound,
                                    onAmbientTimerChange = viewModel::setAmbientSleepTimerMinutes,
                                    onAmbientVolumeChange = viewModel::setAmbientVolume,
                                    onUseInNewAlarm = { sId, sTitle, isSys ->
                                        editingAlarm = null
                                        preselectedSoundForNewAlarm = Triple(sId, sTitle, isSys)
                                        showAlarmEditor = true
                                    },
                                    onThemeChange = viewModel::setThemePreference,
                                    onFormat24hChange = viewModel::setUse24HourFormat
                                )
                            }
                        }

                        // Floating pill dock navigation bar for compact screens
                        if (!useRail) {
                            FloatingDockNavBar(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Bedside / Nightstand mode overlay
        AnimatedVisibility(
            visible = showNightstand,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NightstandScreen(
                nowMillis = nowMillis,
                use24h = preferences.use24HourFormat,
                nextAlarm = nextAlarm,
                onExit = { showNightstand = false }
            )
        }
    }

    if (showAlarmEditor) {
        val pre = preselectedSoundForNewAlarm
        AlarmEditorSheet(
            editingAlarm = editingAlarm,
            defaultSoundId = pre?.first ?: preferences.defaultSoundId,
            defaultSoundTitle = pre?.second ?: preferences.defaultSoundTitle,
            defaultIsSystemSound = pre?.third ?: preferences.defaultIsSystemSound,
            use24h = preferences.use24HourFormat,
            systemRingtones = systemRingtones,
            playingSoundId = playingSoundId,
            onTogglePreview = viewModel::togglePreviewSound,
            onStopPreview = viewModel::stopPreview,
            onSave = { viewModel.saveAlarm(it) },
            onDelete = { viewModel.deleteAlarm(it) },
            onDuplicate = { viewModel.duplicateAlarm(it) },
            onTestAlarm = viewModel::launchTestAlarm,
            onDismiss = {
                showAlarmEditor = false
                editingAlarm = null
                preselectedSoundForNewAlarm = null
            }
        )
    }

    if (showUtilitySheet) {
        TimerStopwatchSheet(
            initialTab = utilityTab,
            onTabChange = { utilityTab = it },
            timerState = timerState,
            stopwatchState = stopwatchState,
            onSelectTimerPreset = viewModel::setTimerPresetSeconds,
            onAdjustTimerSeconds = viewModel::adjustTimerSeconds,
            onSwitchTimerMode = viewModel::switchTimerMode,
            onSelectPomodoroConfig = viewModel::setPomodoroConfig,
            onStartOrPauseTimer = viewModel::startOrPauseTimer,
            onResetTimer = viewModel::resetTimer,
            onDismissFinishedTimer = viewModel::dismissFinishedTimer,
            onStartOrPauseStopwatch = viewModel::startOrPauseStopwatch,
            onLapStopwatch = viewModel::lapStopwatch,
            onResetStopwatch = viewModel::resetStopwatch,
            onDismiss = { showUtilitySheet = false }
        )
    }

    if (showSleepSheet) {
        SleepBedtimeSheet(
            nowMillis = nowMillis,
            use24h = preferences.use24HourFormat,
            onCreateAlarm = { h, m, lbl ->
                viewModel.createQuickPresetAlarm(h, m, lbl, 0)
                currentTab = AlbaTab.ALARMS
            },
            onDismiss = { showSleepSheet = false }
        )
    }
}

@Composable
private fun FloatingDockNavBar(
    currentTab: AlbaTab,
    onSelectTab: (AlbaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbaTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val label = stringResource(tab.labelRes)
                val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = androidx.compose.material3.ripple(bounded = true)
                        ) { onSelectTab(tab) }
                        .padding(horizontal = if (selected) 16.dp else 12.dp, vertical = 10.dp)
                        .testTag("nav_${tab.route}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
