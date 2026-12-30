package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogClockCanvas(
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceHigh = MaterialTheme.colorScheme.surfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.outline
    val secondary = MaterialTheme.colorScheme.secondary

    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val seconds = cal.get(Calendar.SECOND)
    val minutes = cal.get(Calendar.MINUTE) + seconds / 60f
    val hours = (cal.get(Calendar.HOUR) % 12) + minutes / 60f

    val desc = String.format(
        "Reloj analógico marcando %02d:%02d",
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE)
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = desc }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.92f

        // Subtle outer brushed bezel halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                center = center,
                radius = radius * 1.12f
            ),
            radius = radius * 1.10f,
            center = center
        )

        // Dial face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(surfaceHigh.copy(alpha = 0.92f), surfaceColor.copy(alpha = 0.96f)),
                center = Offset(center.x - radius * 0.18f, center.y - radius * 0.22f),
                radius = radius * 1.25f
            ),
            radius = radius,
            center = center
        )

        // Precision outer ring
        drawCircle(
            color = outline.copy(alpha = 0.7f),
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.018f)
        )

        // Delicate inner chapter ring
        drawCircle(
            color = primary.copy(alpha = 0.20f),
            radius = radius * 0.81f,
            center = center,
            style = Stroke(width = radius * 0.008f)
        )

        // 60 minute / 12 hour baton ticks
        for (i in 0 until 60) {
            val angleRad = ((i * 6f) - 90f) * PI / 180.0
            val isMajor = i % 15 == 0
            val isHour = i % 5 == 0
            val outer = radius * 0.92f
            val inner = when {
                isMajor -> radius * 0.76f
                isHour -> radius * 0.81f
                else -> radius * 0.875f
            }
            val start = Offset(
                x = center.x + (cos(angleRad) * inner).toFloat(),
                y = center.y + (sin(angleRad) * inner).toFloat()
            )
            val end = Offset(
                x = center.x + (cos(angleRad) * outer).toFloat(),
                y = center.y + (sin(angleRad) * outer).toFloat()
            )
            drawLine(
                color = when {
                    isMajor -> primary
                    isHour -> onSurface.copy(alpha = 0.88f)
                    else -> onSurface.copy(alpha = 0.26f)
                },
                start = start,
                end = end,
                strokeWidth = when {
                    isMajor -> radius * 0.030f
                    isHour -> radius * 0.018f
                    else -> radius * 0.009f
                },
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = (hours * 30f - 90f) * PI / 180.0
        drawLine(
            color = onSurface,
            start = Offset(
                x = center.x - (cos(hourAngle) * radius * 0.11f).toFloat(),
                y = center.y - (sin(hourAngle) * radius * 0.11f).toFloat()
            ),
            end = Offset(
                x = center.x + (cos(hourAngle) * radius * 0.48f).toFloat(),
                y = center.y + (sin(hourAngle) * radius * 0.48f).toFloat()
            ),
            strokeWidth = radius * 0.044f,
            cap = StrokeCap.Round
        )

        // Minute hand
        val minuteAngle = (minutes * 6f - 90f) * PI / 180.0
        drawLine(
            color = onSurface.copy(alpha = 0.94f),
            start = Offset(
                x = center.x - (cos(minuteAngle) * radius * 0.13f).toFloat(),
                y = center.y - (sin(minuteAngle) * radius * 0.13f).toFloat()
            ),
            end = Offset(
                x = center.x + (cos(minuteAngle) * radius * 0.70f).toFloat(),
                y = center.y + (sin(minuteAngle) * radius * 0.70f).toFloat()
            ),
            strokeWidth = radius * 0.028f,
            cap = StrokeCap.Round
        )

        // Second hand with counterweight
        val secAngle = (seconds * 6f - 90f) * PI / 180.0
        drawLine(
            color = primary,
            start = Offset(
                x = center.x - (cos(secAngle) * radius * 0.20f).toFloat(),
                y = center.y - (sin(secAngle) * radius * 0.20f).toFloat()
            ),
            end = Offset(
                x = center.x + (cos(secAngle) * radius * 0.79f).toFloat(),
                y = center.y + (sin(secAngle) * radius * 0.79f).toFloat()
            ),
            strokeWidth = radius * 0.013f,
            cap = StrokeCap.Round
        )

        // Luminous tip dot
        drawCircle(
            color = secondary.copy(alpha = 0.8f),
            radius = radius * 0.016f,
            center = Offset(
                x = center.x + (cos(secAngle) * radius * 0.79f).toFloat(),
                y = center.y + (sin(secAngle) * radius * 0.79f).toFloat()
            )
        )

        // Center pinion cap
        drawCircle(color = primary, radius = radius * 0.048f, center = center)
        drawCircle(color = surfaceColor, radius = radius * 0.020f, center = center)
    }
}
