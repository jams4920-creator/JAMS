package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TimeFormatUtils
import com.example.model.ClockFaceStyle
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DawnCoral
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ROMAN_NUMERALS = listOf(
    "XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"
)

@Composable
fun ClockFaceRenderer(
    style: ClockFaceStyle,
    nowMillis: Long,
    use24h: Boolean,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    when (style) {
        ClockFaceStyle.SWISS_AMBER -> AnalogClockCanvas(
            nowMillis = nowMillis,
            modifier = modifier
        )

        ClockFaceStyle.ROMAN_CLASSIC -> RomanClassicClock(
            nowMillis = nowMillis,
            isCompact = isCompact,
            modifier = modifier
        )

        ClockFaceStyle.CHRONOGRAPH -> ChronographClock(
            nowMillis = nowMillis,
            isCompact = isCompact,
            modifier = modifier
        )

        ClockFaceStyle.NEON_NOCTURNE -> NeonNocturneClock(
            nowMillis = nowMillis,
            use24h = use24h,
            isCompact = isCompact,
            modifier = modifier
        )

        ClockFaceStyle.ZEN_MINIMAL -> ZenMinimalClock(
            nowMillis = nowMillis,
            modifier = modifier
        )

        ClockFaceStyle.DIGITAL_MONO -> DigitalMonoClock(
            nowMillis = nowMillis,
            use24h = use24h,
            isCompact = isCompact,
            modifier = modifier
        )

        ClockFaceStyle.DIGITAL_FLIP -> DigitalFlipClock(
            nowMillis = nowMillis,
            use24h = use24h,
            isCompact = isCompact,
            modifier = modifier
        )
    }
}

/**
 * Classic brushed champagne-ivory dial with double brass bezel, railroad track, and Roman numerals.
 */
@Composable
fun RomanClassicClock(
    nowMillis: Long,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val seconds = cal.get(Calendar.SECOND)
    val minutes = cal.get(Calendar.MINUTE) + seconds / 60f
    val hours = (cal.get(Calendar.HOUR) % 12) + minutes / 60f

    val desc = String.format(
        "Carátula romana clásica marcando %02d:%02d",
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE)
    )

    val brass = Color(0xFFC99335)
    val brassDark = Color(0xFF7D5514)
    val ink = Color(0xFF1F1912)
    val creamLight = Color(0xFFFAF4E8)
    val creamEdge = Color(0xFFE5DAC4)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = desc }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.92f

        // Warm champagne face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(creamLight, creamEdge),
                center = Offset(center.x - radius * 0.2f, center.y - radius * 0.25f),
                radius = radius * 1.25f
            ),
            radius = radius,
            center = center
        )

        // Outer polished brass bezel
        drawCircle(
            brush = Brush.linearGradient(listOf(brass, brassDark, brass)),
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.048f)
        )

        // Railroad minute track rings
        drawCircle(
            color = ink.copy(alpha = 0.28f),
            radius = radius * 0.90f,
            center = center,
            style = Stroke(width = radius * 0.008f)
        )
        drawCircle(
            color = ink.copy(alpha = 0.28f),
            radius = radius * 0.84f,
            center = center,
            style = Stroke(width = radius * 0.008f)
        )

        // Railroad ticks
        for (i in 0 until 60) {
            val angle = ((i * 6f) - 90f) * PI / 180.0
            val isHour = i % 5 == 0
            val inner = radius * 0.84f
            val outer = radius * 0.90f
            drawLine(
                color = if (isHour) brassDark else ink.copy(alpha = 0.45f),
                start = Offset(
                    center.x + (cos(angle) * inner).toFloat(),
                    center.y + (sin(angle) * inner).toFloat()
                ),
                end = Offset(
                    center.x + (cos(angle) * outer).toFloat(),
                    center.y + (sin(angle) * outer).toFloat()
                ),
                strokeWidth = if (isHour) radius * 0.020f else radius * 0.008f
            )
        }

        // Roman numerals (skip tight inner labels in tiny preview thumbnails)
        if (!isCompact) {
            val numeralRadius = radius * 0.69f
            val fontSizeSp = (radius * 0.14f / density).coerceIn(9f, 20f).sp
            val style = TextStyle(
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = fontSizeSp,
                color = ink
            )
            ROMAN_NUMERALS.forEachIndexed { idx, numeral ->
                val angle = ((idx * 30f) - 90f) * PI / 180.0
                val measured = textMeasurer.measure(numeral, style)
                val x = center.x + (cos(angle) * numeralRadius).toFloat() - measured.size.width / 2f
                val y = center.y + (sin(angle) * numeralRadius).toFloat() - measured.size.height / 2f
                drawText(measured, topLeft = Offset(x, y))
            }
        } else {
            for (idx in 0 until 12) {
                val angle = ((idx * 30f) - 90f) * PI / 180.0
                drawCircle(
                    color = if (idx % 3 == 0) brassDark else ink.copy(alpha = 0.55f),
                    radius = if (idx % 3 == 0) radius * 0.038f else radius * 0.020f,
                    center = Offset(
                        center.x + (cos(angle) * radius * 0.70f).toFloat(),
                        center.y + (sin(angle) * radius * 0.70f).toFloat()
                    )
                )
            }
        }

        // Subtle inner medallion ring
        drawCircle(
            color = brass.copy(alpha = 0.30f),
            radius = radius * 0.36f,
            center = center,
            style = Stroke(width = radius * 0.008f)
        )

        // Hour hand
        val hourAngle = (hours * 30f - 90f) * PI / 180.0
        drawLine(
            color = ink,
            start = Offset(
                center.x - (cos(hourAngle) * radius * 0.12f).toFloat(),
                center.y - (sin(hourAngle) * radius * 0.12f).toFloat()
            ),
            end = Offset(
                center.x + (cos(hourAngle) * radius * 0.46f).toFloat(),
                center.y + (sin(hourAngle) * radius * 0.46f).toFloat()
            ),
            strokeWidth = radius * 0.044f,
            cap = StrokeCap.Round
        )

        // Minute hand
        val minAngle = (minutes * 6f - 90f) * PI / 180.0
        drawLine(
            color = ink,
            start = Offset(
                center.x - (cos(minAngle) * radius * 0.14f).toFloat(),
                center.y - (sin(minAngle) * radius * 0.14f).toFloat()
            ),
            end = Offset(
                center.x + (cos(minAngle) * radius * 0.68f).toFloat(),
                center.y + (sin(minAngle) * radius * 0.68f).toFloat()
            ),
            strokeWidth = radius * 0.026f,
            cap = StrokeCap.Round
        )

        // Brass second sweep
        val secAngle = (seconds * 6f - 90f) * PI / 180.0
        drawLine(
            color = brass,
            start = Offset(
                center.x - (cos(secAngle) * radius * 0.20f).toFloat(),
                center.y - (sin(secAngle) * radius * 0.20f).toFloat()
            ),
            end = Offset(
                center.x + (cos(secAngle) * radius * 0.80f).toFloat(),
                center.y + (sin(secAngle) * radius * 0.80f).toFloat()
            ),
            strokeWidth = radius * 0.012f,
            cap = StrokeCap.Round
        )

        // Center pinion
        drawCircle(color = brassDark, radius = radius * 0.052f, center = center)
        drawCircle(color = creamLight, radius = radius * 0.022f, center = center)
    }
}

/**
 * Aviation / Motorsport chronograph dial with outer tachymeter scale, live seconds subdial,
 * and 24-hour day/night subdial.
 */
@Composable
fun ChronographClock(
    nowMillis: Long,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val seconds = cal.get(Calendar.SECOND)
    val minutes = cal.get(Calendar.MINUTE) + seconds / 60f
    val hour24 = cal.get(Calendar.HOUR_OF_DAY) + minutes / 60f
    val hours12 = (cal.get(Calendar.HOUR) % 12) + minutes / 60f

    val desc = String.format(
        "Carátula cronógrafo marcando %02d:%02d",
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE)
    )

    val dialCenter = Color(0xFF1A212E)
    val dialEdge = Color(0xFF0D1118)
    val bezel = Color(0xFF394254)
    val subBg = Color(0xFF0E131B)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = desc }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.93f

        // Dial surface
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(dialCenter, dialEdge),
                center = center,
                radius = radius * 1.1f
            ),
            radius = radius,
            center = center
        )

        // Technical metallic bezel
        drawCircle(
            color = bezel,
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.042f)
        )
        drawCircle(
            color = AmberGold.copy(alpha = 0.25f),
            radius = radius * 0.94f,
            center = center,
            style = Stroke(width = radius * 0.008f)
        )

        // Outer ticks + 5-min labels
        for (i in 0 until 60) {
            val angle = ((i * 6f) - 90f) * PI / 180.0
            val isHour = i % 5 == 0
            val isCardinal = i % 15 == 0
            val outer = radius * 0.91f
            val inner = when {
                isCardinal -> radius * 0.77f
                isHour -> radius * 0.80f
                else -> radius * 0.86f
            }
            drawLine(
                color = when {
                    isCardinal -> DawnCoral
                    isHour -> IvoryText
                    else -> IvoryText.copy(alpha = 0.35f)
                },
                start = Offset(
                    center.x + (cos(angle) * inner).toFloat(),
                    center.y + (sin(angle) * inner).toFloat()
                ),
                end = Offset(
                    center.x + (cos(angle) * outer).toFloat(),
                    center.y + (sin(angle) * outer).toFloat()
                ),
                strokeWidth = when {
                    isCardinal -> radius * 0.028f
                    isHour -> radius * 0.020f
                    else -> radius * 0.008f
                },
                cap = StrokeCap.Round
            )
        }

        // Left subdial: live seconds
        val leftCenter = Offset(center.x - radius * 0.37f, center.y + radius * 0.06f)
        val subRadius = radius * 0.23f
        drawCircle(color = subBg, radius = subRadius, center = leftCenter)
        drawCircle(
            color = CelestialTeal.copy(alpha = 0.55f),
            radius = subRadius,
            center = leftCenter,
            style = Stroke(width = radius * 0.012f)
        )
        for (k in 0 until 12) {
            val a = ((k * 30f) - 90f) * PI / 180.0
            drawLine(
                color = IvoryText.copy(alpha = if (k % 3 == 0) 0.9f else 0.4f),
                start = Offset(leftCenter.x + (cos(a) * subRadius * 0.74f).toFloat(), leftCenter.y + (sin(a) * subRadius * 0.74f).toFloat()),
                end = Offset(leftCenter.x + (cos(a) * subRadius * 0.90f).toFloat(), leftCenter.y + (sin(a) * subRadius * 0.90f).toFloat()),
                strokeWidth = radius * 0.009f
            )
        }
        val secSubAngle = (seconds * 6f - 90f) * PI / 180.0
        drawLine(
            color = DawnCoral,
            start = leftCenter,
            end = Offset(
                leftCenter.x + (cos(secSubAngle) * subRadius * 0.76f).toFloat(),
                leftCenter.y + (sin(secSubAngle) * subRadius * 0.76f).toFloat()
            ),
            strokeWidth = radius * 0.016f,
            cap = StrokeCap.Round
        )
        drawCircle(color = DawnCoral, radius = radius * 0.022f, center = leftCenter)

        // Right subdial: 24h day/night indicator
        val rightCenter = Offset(center.x + radius * 0.37f, center.y + radius * 0.06f)
        drawCircle(color = subBg, radius = subRadius, center = rightCenter)
        // Day semicircle arc (06:00 -> 18:00)
        drawArc(
            color = AmberGold.copy(alpha = 0.7f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(rightCenter.x - subRadius * 0.84f, rightCenter.y - subRadius * 0.84f),
            size = Size(subRadius * 1.68f, subRadius * 1.68f),
            style = Stroke(width = radius * 0.018f, cap = StrokeCap.Round)
        )
        // Night semicircle arc
        drawArc(
            color = CelestialTeal.copy(alpha = 0.45f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(rightCenter.x - subRadius * 0.84f, rightCenter.y - subRadius * 0.84f),
            size = Size(subRadius * 1.68f, subRadius * 1.68f),
            style = Stroke(width = radius * 0.018f, cap = StrokeCap.Round)
        )
        val h24Angle = ((hour24 / 24f) * 360f - 90f) * PI / 180.0
        drawLine(
            color = AmberGlow,
            start = rightCenter,
            end = Offset(
                rightCenter.x + (cos(h24Angle) * subRadius * 0.72f).toFloat(),
                rightCenter.y + (sin(h24Angle) * subRadius * 0.72f).toFloat()
            ),
            strokeWidth = radius * 0.016f,
            cap = StrokeCap.Round
        )
        drawCircle(color = AmberGold, radius = radius * 0.022f, center = rightCenter)

        if (!isCompact) {
            val tinyStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = (radius * 0.08f / density).coerceIn(7f, 11f).sp,
                color = IvoryText.copy(alpha = 0.65f),
                fontWeight = FontWeight.Medium
            )
            val sLabel = textMeasurer.measure("SEG", tinyStyle)
            drawText(sLabel, topLeft = Offset(leftCenter.x - sLabel.size.width / 2f, leftCenter.y + subRadius * 0.25f))
            val hLabel = textMeasurer.measure("24H", tinyStyle)
            drawText(hLabel, topLeft = Offset(rightCenter.x - hLabel.size.width / 2f, rightCenter.y + subRadius * 0.25f))

            val numStyle = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontSize = (radius * 0.115f / density).coerceIn(8f, 15f).sp,
                color = IvoryText.copy(alpha = 0.88f),
                fontWeight = FontWeight.Bold
            )
            listOf(0 to "60", 3 to "15", 6 to "30", 9 to "45").forEach { (idx, txt) ->
                val a = ((idx * 30f) - 90f) * PI / 180.0
                val m = textMeasurer.measure(txt, numStyle)
                val r = radius * 0.66f
                drawText(
                    m,
                    topLeft = Offset(
                        center.x + (cos(a) * r).toFloat() - m.size.width / 2f,
                        center.y + (sin(a) * r).toFloat() - m.size.height / 2f
                    )
                )
            }
        }

        // Sword hour hand
        val hourAngle = (hours12 * 30f - 90f) * PI / 180.0
        drawLine(
            color = IvoryText,
            start = Offset(
                center.x - (cos(hourAngle) * radius * 0.10f).toFloat(),
                center.y - (sin(hourAngle) * radius * 0.10f).toFloat()
            ),
            end = Offset(
                center.x + (cos(hourAngle) * radius * 0.45f).toFloat(),
                center.y + (sin(hourAngle) * radius * 0.45f).toFloat()
            ),
            strokeWidth = radius * 0.052f,
            cap = StrokeCap.Round
        )

        // Sword minute hand
        val minAngle = (minutes * 6f - 90f) * PI / 180.0
        drawLine(
            color = IvoryText,
            start = Offset(
                center.x - (cos(minAngle) * radius * 0.12f).toFloat(),
                center.y - (sin(minAngle) * radius * 0.12f).toFloat()
            ),
            end = Offset(
                center.x + (cos(minAngle) * radius * 0.72f).toFloat(),
                center.y + (sin(minAngle) * radius * 0.72f).toFloat()
            ),
            strokeWidth = radius * 0.032f,
            cap = StrokeCap.Round
        )

        // Chronograph center orange-coral sweep hand
        val secAngle = (seconds * 6f - 90f) * PI / 180.0
        drawLine(
            color = DawnCoral,
            start = Offset(
                center.x - (cos(secAngle) * radius * 0.18f).toFloat(),
                center.y - (sin(secAngle) * radius * 0.18f).toFloat()
            ),
            end = Offset(
                center.x + (cos(secAngle) * radius * 0.84f).toFloat(),
                center.y + (sin(secAngle) * radius * 0.84f).toFloat()
            ),
            strokeWidth = radius * 0.014f,
            cap = StrokeCap.Round
        )

        drawCircle(color = DawnCoral, radius = radius * 0.052f, center = center)
        drawCircle(color = dialEdge, radius = radius * 0.022f, center = center)
    }
}

/**
 * Modern concentric radial activity-inspired rings for hours, minutes, and seconds.
 */
@Composable
fun NeonNocturneClock(
    nowMillis: Long,
    use24h: Boolean,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val sec = cal.get(Calendar.SECOND)
    val min = cal.get(Calendar.MINUTE)
    val hr = cal.get(Calendar.HOUR_OF_DAY)

    val hrSweep = ((hr % 12) + min / 60f) / 12f * 360f
    val minSweep = (min + sec / 60f) / 60f * 360f
    val secSweep = (sec / 60f) * 360f

    val desc = String.format("Carátula de arcos nocturnos marcando %02d:%02d", hr, min)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = desc }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.90f
        val strokeW = radius * 0.085f

        // Deep obsidian backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF141824), Color(0xFF07090F))
            ),
            radius = radius * 1.04f,
            center = center
        )

        val rOuter = radius * 0.88f
        val rMid = radius * 0.72f
        val rInner = radius * 0.56f

        // Track rings
        drawCircle(color = AmberGold.copy(alpha = 0.14f), radius = rOuter, center = center, style = Stroke(strokeW))
        drawCircle(color = CelestialTeal.copy(alpha = 0.14f), radius = rMid, center = center, style = Stroke(strokeW))
        drawCircle(color = DawnCoral.copy(alpha = 0.14f), radius = rInner, center = center, style = Stroke(strokeW))

        // Active glowing arcs
        drawArc(
            color = AmberGold,
            startAngle = -90f,
            sweepAngle = hrSweep.coerceAtLeast(8f),
            useCenter = false,
            topLeft = Offset(center.x - rOuter, center.y - rOuter),
            size = Size(rOuter * 2f, rOuter * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawArc(
            color = CelestialTeal,
            startAngle = -90f,
            sweepAngle = minSweep.coerceAtLeast(6f),
            useCenter = false,
            topLeft = Offset(center.x - rMid, center.y - rMid),
            size = Size(rMid * 2f, rMid * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawArc(
            color = DawnCoral,
            startAngle = -90f,
            sweepAngle = secSweep.coerceAtLeast(4f),
            useCenter = false,
            topLeft = Offset(center.x - rInner, center.y - rInner),
            size = Size(rInner * 2f, rInner * 2f),
            style = Stroke(width = strokeW * 0.82f, cap = StrokeCap.Round)
        )

        // Central digital time readout
        if (!isCompact) {
            val timeStr = TimeFormatUtils.formatTime(hr, min, use24h)
            val mainStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (radius * 0.25f / density).coerceIn(14f, 28f).sp,
                color = IvoryText
            )
            val measured = textMeasurer.measure(timeStr, mainStyle)
            drawText(
                measured,
                topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height * 0.62f)
            )
            val secStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (radius * 0.13f / density).coerceIn(9f, 15f).sp,
                color = DawnCoral
            )
            val secText = String.format(":%02d", sec)
            val mSec = textMeasurer.measure(secText, secStyle)
            drawText(
                mSec,
                topLeft = Offset(center.x - mSec.size.width / 2f, center.y + measured.size.height * 0.20f)
            )
        } else {
            drawCircle(color = IvoryText, radius = radius * 0.10f, center = center)
        }
    }
}

/**
 * Serene minimalist sunrise sphere with 12 whisper dots, ultra-slim hands, and orbiting amber sun dot.
 */
@Composable
fun ZenMinimalClock(
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val sec = cal.get(Calendar.SECOND)
    val min = cal.get(Calendar.MINUTE) + sec / 60f
    val hr = (cal.get(Calendar.HOUR) % 12) + min / 60f
    val isDay = cal.get(Calendar.HOUR_OF_DAY) in 6..18

    val desc = String.format(
        "Carátula minimalista zen marcando %02d:%02d",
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

        // Serene sunrise gradient face
        drawCircle(
            brush = Brush.verticalGradient(
                colors = if (isDay) {
                    listOf(Color(0xFF1F2A3E), Color(0xFF3E2B1E), Color(0xFFB36D1D))
                } else {
                    listOf(Color(0xFF0A0F1D), Color(0xFF172038), Color(0xFF28223C))
                },
                startY = center.y - radius,
                endY = center.y + radius
            ),
            radius = radius,
            center = center
        )

        // Delicate rim
        drawCircle(
            color = IvoryText.copy(alpha = 0.22f),
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.012f)
        )

        // 12 minimal floating dots
        for (i in 0 until 12) {
            val a = ((i * 30f) - 90f) * PI / 180.0
            val major = i % 3 == 0
            drawCircle(
                color = if (major) AmberGlow else IvoryText.copy(alpha = 0.45f),
                radius = if (major) radius * 0.026f else radius * 0.013f,
                center = Offset(
                    center.x + (cos(a) * radius * 0.84f).toFloat(),
                    center.y + (sin(a) * radius * 0.84f).toFloat()
                )
            )
        }

        // Horizon ornament bar
        drawLine(
            color = IvoryText.copy(alpha = 0.16f),
            start = Offset(center.x - radius * 0.50f, center.y + radius * 0.34f),
            end = Offset(center.x + radius * 0.50f, center.y + radius * 0.34f),
            strokeWidth = radius * 0.008f,
            cap = StrokeCap.Round
        )

        // Slender ivory hour hand
        val hAngle = (hr * 30f - 90f) * PI / 180.0
        drawLine(
            color = IvoryText,
            start = center,
            end = Offset(
                center.x + (cos(hAngle) * radius * 0.48f).toFloat(),
                center.y + (sin(hAngle) * radius * 0.48f).toFloat()
            ),
            strokeWidth = radius * 0.024f,
            cap = StrokeCap.Round
        )

        // Slender ivory minute hand
        val mAngle = (min * 6f - 90f) * PI / 180.0
        drawLine(
            color = IvoryText.copy(alpha = 0.90f),
            start = center,
            end = Offset(
                center.x + (cos(mAngle) * radius * 0.72f).toFloat(),
                center.y + (sin(mAngle) * radius * 0.72f).toFloat()
            ),
            strokeWidth = radius * 0.016f,
            cap = StrokeCap.Round
        )

        // Orbiting golden sun/moon seconds dot
        val sAngle = (sec * 6f - 90f) * PI / 180.0
        val orbOffset = Offset(
            center.x + (cos(sAngle) * radius * 0.84f).toFloat(),
            center.y + (sin(sAngle) * radius * 0.84f).toFloat()
        )
        drawCircle(color = AmberGold.copy(alpha = 0.35f), radius = radius * 0.08f, center = orbOffset)
        drawCircle(color = AmberGlow, radius = radius * 0.036f, center = orbOffset)

        // Tiny center pearl
        drawCircle(color = IvoryText, radius = radius * 0.030f, center = center)
    }
}

/**
 * Monumental digital clock with amber seconds readout and sleek 24h dawn-to-dusk progress bar.
 */
@Composable
fun DigitalMonoClock(
    nowMillis: Long,
    use24h: Boolean,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cal = remember(nowMillis / 1000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)
    val dayProgress = ((hour24 * 60 + minute) / 1440f).coerceIn(0f, 1f)

    if (isCompact) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(Color(0xFF0E121B)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = TimeFormatUtils.formatTime(hour24, minute, use24h),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IvoryText
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(34.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(IvoryText.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(dayProgress)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AmberGold)
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = TimeFormatUtils.formatTime(hour24, minute, use24h),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 68.sp,
                    lineHeight = 72.sp,
                    fontFamily = JetBrainsMonoFamily
                ),
                color = IvoryText
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(
                modifier = Modifier.padding(bottom = 10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = String.format("%02d", second),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = AmberGold
                )
                if (!use24h) {
                    Text(
                        text = TimeFormatUtils.formatAmPm(hour24),
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryText.copy(alpha = 0.65f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth(0.76f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "00:00",
                style = MaterialTheme.typography.labelSmall,
                color = IvoryText.copy(alpha = 0.45f)
            )
            Text(
                text = "${(dayProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = AmberGold
            )
            Text(
                text = "24:00",
                style = MaterialTheme.typography.labelSmall,
                color = IvoryText.copy(alpha = 0.45f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(IvoryText.copy(alpha = 0.16f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(dayProgress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(CelestialTeal, AmberGold))
                    )
            )
        }
    }
}

/**
 * Tactile retro airport split-flap flip clock cards with horizontal crease and hinges.
 */
@Composable
fun DigitalFlipClock(
    nowMillis: Long,
    use24h: Boolean,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cal = remember(nowMillis / 1000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val hourText = if (use24h) {
        String.format("%02d", hour24)
    } else {
        val h12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        String.format("%02d", h12)
    }
    val minText = String.format("%02d", minute)
    val amPm = TimeFormatUtils.formatAmPm(hour24)

    if (isCompact) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E121B)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlipTile(text = hourText, isCompact = true, badge = null)
                FlipTile(text = minText, isCompact = true, badge = null)
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlipTile(
                text = hourText,
                isCompact = false,
                badge = if (!use24h) amPm else null
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val dotAlpha = if (second % 2 == 0) 1f else 0.25f
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AmberGold.copy(alpha = dotAlpha))
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AmberGold.copy(alpha = dotAlpha))
                )
            }
            FlipTile(
                text = minText,
                isCompact = false,
                badge = String.format("%02d", second)
            )
        }
    }
}

@Composable
private fun FlipTile(
    text: String,
    isCompact: Boolean,
    badge: String?
) {
    val tileColor = Color(0xFF1A202D)
    val tileBorder = Color(0xFF343E52)

    Surface(
        shape = RoundedCornerShape(if (isCompact) 8.dp else 20.dp),
        color = tileColor,
        border = BorderStroke(1.dp, tileBorder),
        modifier = if (isCompact) {
            Modifier.size(width = 28.dp, height = 34.dp)
        } else {
            Modifier.size(width = 112.dp, height = 128.dp)
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = if (isCompact) {
                    MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                } else {
                    MaterialTheme.typography.displayLarge.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 62.sp,
                        lineHeight = 64.sp
                    )
                },
                color = IvoryText
            )
            // Classic split-flap horizontal crease line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompact) 1.dp else 2.5.dp)
                    .background(ObsidianBg.copy(alpha = 0.85f))
            )
            // Subtle hinge markers on sides
            if (!isCompact) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(width = 5.dp, height = 12.dp)
                        .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                        .background(ObsidianBg)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 5.dp, height = 12.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                        .background(ObsidianBg)
                )
            }
            if (badge != null) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AmberGold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 8.dp)
                )
            }
        }
    }
}
