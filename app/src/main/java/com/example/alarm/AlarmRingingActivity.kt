package com.example.alarm

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AlbaApplication
import com.example.R
import com.example.data.TimeFormatUtils
import com.example.engine.AlarmAudioEngine
import com.example.model.DismissChallenge
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.AlbaTheme
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DawnCoral
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.ObsidianBg
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.random.Random

class AlarmRingingActivity : ComponentActivity() {
    private var alarmId: Int = -1
    private var isEvent: Boolean = false
    private var snoozeMinutes: Int = 10
    private var label: String = "Alarma"
    private var soundId: String = "alba_amanecer"
    private var soundTitle: String = "Amanecer Dorado"
    private var isSystemSound: Boolean = false
    private var vibrate: Boolean = true
    private var gentleWake: Boolean = true
    private var dismissChallenge: DismissChallenge = DismissChallenge.NONE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockscreenFlags()

        val app = application as AlbaApplication
        alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
        isEvent = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_EVENT, false)
        snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, 10)
        label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: getString(R.string.ringing_label_fallback)
        soundId = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_ID) ?: "alba_amanecer"
        soundTitle = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_TITLE) ?: "Amanecer Dorado"
        isSystemSound = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, false)
        vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true)
        gentleWake = intent.getBooleanExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, true)
        dismissChallenge = DismissChallenge.fromId(intent.getStringExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE))

        val startAudioNow = intent.getBooleanExtra(EXTRA_START_AUDIO_IMMEDIATELY, false)
        if (startAudioNow) {
            AlarmAudioEngine.play(
                context = applicationContext,
                soundId = soundId,
                isSystemSound = isSystemSound,
                volume = app.preferences.state.value.alarmVolume,
                gentleWake = gentleWake,
                loop = true
            )
            if (vibrate) {
                AlarmVibrator.start(applicationContext)
            }
        }

        setContent {
            val prefs by app.preferences.state.collectAsStateWithLifecycle()
            val levels by AlarmAudioEngine.waveformLevels.collectAsStateWithLifecycle()

            AlbaTheme(themePreference = prefs.themePreference) {
                RingingScreen(
                    label = label,
                    soundTitle = soundTitle,
                    snoozeMinutes = snoozeMinutes,
                    use24h = prefs.use24HourFormat,
                    waveformLevels = levels,
                    challenge = dismissChallenge,
                    onSnooze = {
                        AlarmAudioEngine.stop()
                        AlarmVibrator.stop()
                        AlarmNotificationHelper.cancelNotification(this, alarmId, isEvent)
                        if (alarmId > 0) {
                            app.scheduler.scheduleSnooze(
                                alarmId = alarmId,
                                label = label,
                                soundId = soundId,
                                soundTitle = soundTitle,
                                isSystemSound = isSystemSound,
                                vibrate = vibrate,
                                gentleWake = gentleWake,
                                snoozeMinutes = snoozeMinutes,
                                dismissChallenge = dismissChallenge.id
                            )
                        }
                        finish()
                    },
                    onDismiss = {
                        AlarmAudioEngine.stop()
                        AlarmVibrator.stop()
                        AlarmNotificationHelper.cancelNotification(this, alarmId, isEvent)
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockscreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguard?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            AlarmAudioEngine.stop()
            AlarmVibrator.stop()
        }
    }

    companion object {
        const val EXTRA_START_AUDIO_IMMEDIATELY = "extra_start_audio_now"
    }
}

@Composable
private fun RingingScreen(
    label: String,
    soundTitle: String,
    snoozeMinutes: Int,
    use24h: Boolean,
    waveformLevels: List<Float>,
    challenge: DismissChallenge,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var challengeUnlocked by remember(challenge) { mutableStateOf(challenge == DismissChallenge.NONE) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val pulse = rememberInfiniteTransition(label = "ringPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "scale"
    )
    val bellScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "bell"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0F1D),
                        Color(0xFF0D2736),
                        Color(0xFF0A0F1D)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.ringing_now).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = TimeFormatUtils.formatFullDateEs(nowMillis),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB7C4DC)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(if (challengeUnlocked) 144.dp else 102.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(ringScale)
                    ) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(AmberGold.copy(alpha = 0.34f), Color.Transparent)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(if (challengeUnlocked) 82.dp else 64.dp)
                            .scale(bellScale)
                            .clip(CircleShape)
                            .background(AmberGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = ObsidianBg,
                            modifier = Modifier.size(if (challengeUnlocked) 40.dp else 32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = TimeFormatUtils.formatTime(
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        use24h
                    ),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (challengeUnlocked) 64.sp else 50.sp,
                        lineHeight = if (challengeUnlocked) 68.sp else 54.sp,
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = Color(0xFFF3F6FC)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFF3F6FC),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = soundTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberGold.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                WaveformVisualizer(
                    levels = waveformLevels,
                    isActive = true,
                    height = 30.dp,
                    activeColor = AmberGold,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            // Challenge gate OR Dismiss/Snooze buttons
            if (!challengeUnlocked) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (challenge) {
                        DismissChallenge.MATH -> MathWakeChallengeCard(
                            onSolved = {
                                challengeUnlocked = true
                                onDismiss()
                            }
                        )
                        DismissChallenge.MEMORY -> MemoryWakeChallengeCard(
                            onSolved = {
                                challengeUnlocked = true
                                onDismiss()
                            }
                        )
                        DismissChallenge.NONE -> {}
                    }
                    OutlinedButton(
                        onClick = onSnooze,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Snooze, contentDescription = null, tint = Color(0xFFF3F6FC))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ringing_snooze, snoozeMinutes),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFF3F6FC)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberGold,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("ringing_dismiss_button")
                    ) {
                        Icon(Icons.Rounded.NotificationsOff, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.ringing_dismiss),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onSnooze,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, Color(0xFF42557A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ringing_snooze_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Snooze, contentDescription = null, tint = Color(0xFFF3F6FC))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ringing_snooze, snoozeMinutes),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF3F6FC)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MathWakeChallengeCard(onSolved: () -> Unit) {
    val totalSteps = 2
    var step by remember { mutableIntStateOf(1) }
    var problem by remember { mutableStateOf(generateMathProblem()) }
    var answerText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF141D31),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.challenge_math_header, step, totalSteps),
                style = MaterialTheme.typography.labelLarge,
                color = AmberGold
            )
            Text(
                text = "${problem.first} = ?",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFFF3F6FC)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = answerText,
                    onValueChange = {
                        answerText = it.filter { ch -> ch.isDigit() || ch == '-' }
                        isError = false
                    },
                    placeholder = { Text(stringResource(R.string.challenge_math_hint)) },
                    singleLine = true,
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFF3F6FC),
                        unfocusedTextColor = Color(0xFFF3F6FC),
                        focusedBorderColor = AmberGold,
                        unfocusedBorderColor = Color(0xFF3B4D70)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("math_challenge_input")
                )
                Button(
                    onClick = {
                        val parsed = answerText.toIntOrNull()
                        if (parsed == problem.second) {
                            if (step >= totalSteps) {
                                onSolved()
                            } else {
                                step++
                                problem = generateMathProblem()
                                answerText = ""
                                isError = false
                            }
                        } else {
                            isError = true
                            answerText = ""
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("math_challenge_submit")
                ) {
                    Text(stringResource(R.string.challenge_math_check))
                }
            }
            if (isError) {
                Text(
                    text = stringResource(R.string.challenge_math_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = DawnCoral
                )
            }
        }
    }
}

private fun generateMathProblem(): Pair<String, Int> {
    val a = Random.nextInt(12, 48)
    val b = Random.nextInt(6, 29)
    return if (Random.nextBoolean()) {
        "$a + $b" to (a + b)
    } else {
        val hi = maxOf(a, b)
        val lo = minOf(a, b)
        "$hi - $lo" to (hi - lo)
    }
}

@Composable
private fun MemoryWakeChallengeCard(onSolved: () -> Unit) {
    val padColors = listOf(AmberGold, CelestialTeal, DawnCoral, MeadowGreen)
    var sequence by remember { mutableStateOf(List(4) { Random.nextInt(4) }) }
    var highlightedPad by remember { mutableIntStateOf(-1) }
    var showingSequence by remember { mutableStateOf(true) }
    var inputIndex by remember { mutableIntStateOf(0) }
    var errorFlag by remember { mutableStateOf(false) }
    var replayKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(replayKey, sequence) {
        showingSequence = true
        inputIndex = 0
        delay(500L)
        for (idx in sequence) {
            highlightedPad = idx
            delay(460L)
            highlightedPad = -1
            delay(220L)
        }
        showingSequence = false
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF141D31),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when {
                    errorFlag -> stringResource(R.string.challenge_memory_error)
                    showingSequence -> stringResource(R.string.challenge_memory_watch)
                    else -> stringResource(R.string.challenge_memory_your_turn, inputIndex, sequence.size)
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (errorFlag) DawnCoral else AmberGold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                padColors.forEachIndexed { idx, color ->
                    val lit = highlightedPad == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (lit) color else color.copy(alpha = 0.25f)
                            )
                            .border(
                                width = if (lit) 2.5.dp else 1.dp,
                                color = if (lit) Color.White else color.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable(enabled = !showingSequence) {
                                errorFlag = false
                                if (sequence[inputIndex] == idx) {
                                    inputIndex++
                                    if (inputIndex >= sequence.size) {
                                        onSolved()
                                    }
                                } else {
                                    errorFlag = true
                                    replayKey++
                                }
                            }
                            .testTag("memory_pad_$idx")
                    )
                }
            }
        }
    }
}
