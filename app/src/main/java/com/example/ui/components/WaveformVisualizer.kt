package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun WaveformVisualizer(
    levels: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
) {
    val barCount = levels.size.coerceAtLeast(1)
    val animatedLevels = levels.map { level ->
        val target = if (isActive) level.coerceIn(0.14f, 1f) else 0.14f
        animateFloatAsState(
            targetValue = target,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
            label = "waveBar"
        ).value
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val gap = size.width * 0.022f
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
        val color = if (isActive) activeColor else inactiveColor
        animatedLevels.forEachIndexed { idx, value ->
            val barH = (size.height * value).coerceAtLeast(barWidth)
            val left = idx * (barWidth + gap)
            val top = (size.height - barH) / 2f
            drawRoundRect(
                color = color.copy(alpha = if (isActive) (0.55f + 0.45f * value) else 0.5f),
                topLeft = Offset(left, top),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
