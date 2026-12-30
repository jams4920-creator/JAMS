package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BrightnessLow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TimeFormatUtils
import com.example.model.NightstandTint
import com.example.ui.NextAlarmSummary
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun NightstandScreen(
    nowMillis: Long,
    use24h: Boolean,
    nextAlarm: NextAlarmSummary?,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var showControls by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(0.72f) }
    var tint by remember { mutableStateOf(NightstandTint.AMBER) }

    BackHandler(onBack = onExit)

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val cal = remember(nowMillis / 1000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    // Subtle slow drift to feel calm and gentle on OLED screens
    val drift = rememberInfiniteTransition(label = "nightDrift")
    val driftX by drift.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "dx"
    )
    val driftY by drift.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(32_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "dy"
    )

    val accent = Color(tint.colorHex)
    val displayAlpha = brightness.coerceIn(0.20f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020307))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { showControls = !showControls }
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("nightstand_root")
    ) {
        // Gentle radial ambient glow behind the clock
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.08f * displayAlpha),
                            Color.Transparent
                        )
                    )
                )
        )

        // Centered large bedside timepiece
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(driftX.roundToInt(), driftY.roundToInt()) }
                .alpha(displayAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = TimeFormatUtils.formatFullDateEs(nowMillis),
                style = MaterialTheme.typography.titleMedium,
                color = accent.copy(alpha = 0.72f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = TimeFormatUtils.formatTime(hour24, minute, use24h),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 86.sp,
                        lineHeight = 92.sp,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2).sp
                    ),
                    color = accent
                )
                Column(
                    modifier = Modifier.padding(start = 8.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = String.format("%02d", second),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Light
                        ),
                        color = accent.copy(alpha = 0.75f)
                    )
                    if (!use24h) {
                        Text(
                            text = TimeFormatUtils.formatAmPm(hour24),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent.copy(alpha = 0.65f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Alarm,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (nextAlarm != null) {
                            val t = TimeFormatUtils.formatTime(nextAlarm.alarm.hour, nextAlarm.alarm.minute, use24h)
                            val ap = if (use24h) "" else " ${TimeFormatUtils.formatAmPm(nextAlarm.alarm.hour)}"
                            "$t$ap · ${nextAlarm.alarm.label}"
                        } else {
                            stringResource(R.string.nightstand_no_alarm)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = accent.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Top close pill
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Surface(
                onClick = onExit,
                shape = RoundedCornerShape(50),
                color = Color(0xFF141824),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("nightstand_exit_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.nightstand_exit),
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.nightstand_exit),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF3F6FC)
                    )
                }
            }
        }

        // Bottom controls bar: tint swatches + brightness dimmer
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF111622).copy(alpha = 0.94f),
                border = BorderStroke(1.dp, Color(0xFF28324B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NightstandTint.entries.forEach { option ->
                                val selected = option == tint
                                val swatchColor = Color(option.colorHex)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 0.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { tint = option }
                                        .testTag("nightstand_tint_${option.id}")
                                )
                            }
                        }
                        Text(
                            text = tint.labelEs,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.BrightnessLow,
                            contentDescription = stringResource(R.string.nightstand_brightness),
                            tint = Color(0xFFA0AEC8),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = 0.22f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(brightness * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = Color(0xFFA0AEC8)
                        )
                    }
                    Text(
                        text = stringResource(R.string.nightstand_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B7B99)
                    )
                }
            }
        }
    }
}
