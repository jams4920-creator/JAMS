package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.engine.InteractionEvent
import com.example.engine.LocalAppSettings
import com.example.engine.LocalInteractionFeedback
import com.example.engine.TiltSensorHelper
import com.example.engine.WallpaperRenderer
import com.example.model.WallpaperConfig

/**
 * Interactive Compose live preview powered by [WallpaperRenderer] so in-app previews
 * match the real system live wallpaper frame-for-frame, honoring advanced FPS,
 * parallax sensitivity, motion settings, and shimmer interaction sounds.
 */
@Composable
fun LiveWallpaperPreview(
    config: WallpaperConfig,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    useTiltSensor: Boolean = false,
    isThumbnail: Boolean = false
) {
    val currentConfig by rememberUpdatedState(config)
    val appSettings = LocalAppSettings.current
    val currentSettings by rememberUpdatedState(appSettings)
    val feedback = LocalInteractionFeedback.current
    val view = LocalView.current

    val renderer = remember { WallpaperRenderer() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val tiltHelper = remember(useTiltSensor) {
        if (useTiltSensor) TiltSensorHelper(context) else null
    }

    var deltaSec by remember { mutableFloatStateOf(0.016f) }
    var frameTick by remember { mutableFloatStateOf(0f) }

    DisposableEffect(tiltHelper, lifecycleOwner, config.parallaxEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (tiltHelper != null) {
                when (event) {
                    Lifecycle.Event.ON_RESUME -> if (currentConfig.parallaxEnabled) tiltHelper.start()
                    Lifecycle.Event.ON_PAUSE -> tiltHelper.stop()
                    else -> Unit
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (tiltHelper != null && config.parallaxEnabled) {
            tiltHelper.start()
        } else {
            tiltHelper?.stop()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            tiltHelper?.stop()
        }
    }

    LaunchedEffect(isThumbnail, appSettings.liveFpsCap, appSettings.animationsEnabled) {
        if (!appSettings.animationsEnabled && isThumbnail) {
            deltaSec = 0.016f
            frameTick += 0.016f
            return@LaunchedEffect
        }
        var lastNanos = 0L
        var accum = 0f
        val minFrameStep = when {
            isThumbnail -> 0.033f
            appSettings.liveFpsCap <= 30 -> 0.033f
            else -> 0.0f
        }
        while (true) {
            withFrameNanos { nanos ->
                val rawDt = if (lastNanos == 0L) 0.016f else (nanos - lastNanos) / 1_000_000_000f
                lastNanos = nanos
                if (!currentSettings.animationsEnabled) return@withFrameNanos
                if (minFrameStep > 0f) {
                    accum += rawDt
                    if (accum >= minFrameStep) {
                        deltaSec = accum.coerceAtMost(0.05f)
                        accum = 0f
                        frameTick += deltaSec
                    }
                } else {
                    deltaSec = rawDt.coerceAtMost(0.05f)
                    frameTick += deltaSec
                }
            }
        }
    }

    val gestureModifier = if (interactive) {
        Modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    feedback?.play(InteractionEvent.SHIMMER, view)
                    renderer.onTouch(offset.x, offset.y, isDownOrMove = true, isTap = true, config = currentConfig)
                    renderer.releaseTouch()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        feedback?.play(InteractionEvent.SHIMMER, view)
                        renderer.onTouch(offset.x, offset.y, isDownOrMove = true, isTap = true, config = currentConfig)
                    },
                    onDrag = { change, _ ->
                        feedback?.play(InteractionEvent.SHIMMER, view)
                        renderer.onTouch(
                            change.position.x,
                            change.position.y,
                            isDownOrMove = true,
                            isTap = false,
                            config = currentConfig
                        )
                    },
                    onDragEnd = { renderer.releaseTouch() },
                    onDragCancel = { renderer.releaseTouch() }
                )
            }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(gestureModifier)) {
        if (frameTick >= 0f) {
            val sens = currentSettings.parallaxSensitivity
            drawIntoCanvas { canvas ->
                renderer.draw(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    deltaSec = if (currentSettings.animationsEnabled) deltaSec else 0f,
                    config = currentConfig,
                    tiltX = (tiltHelper?.tiltX ?: 0f) * sens,
                    tiltY = (tiltHelper?.tiltY ?: 0f) * sens,
                    isThumbnail = isThumbnail
                )
            }
        }
    }
}
