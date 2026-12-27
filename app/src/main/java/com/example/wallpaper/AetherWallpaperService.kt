package com.example.wallpaper

import android.content.SharedPreferences
import android.graphics.Canvas
import android.os.Build
import android.service.wallpaper.WallpaperService
import android.view.Choreographer
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.data.WallpaperPreferences
import com.example.engine.TiltSensorHelper
import com.example.engine.WallpaperRenderer
import com.example.model.WallpaperConfig

/**
 * System live wallpaper service rendering the exact same visual effects configured in Aether Studio.
 */
class AetherWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = AetherEngine()

    private inner class AetherEngine : Engine(), Choreographer.FrameCallback,
        SharedPreferences.OnSharedPreferenceChangeListener {

        private val prefs = WallpaperPreferences(this@AetherWallpaperService)
        private val renderer = WallpaperRenderer()
        private val tiltHelper = TiltSensorHelper(this@AetherWallpaperService)
        private val choreographer = Choreographer.getInstance()

        private var config: WallpaperConfig = prefs.loadConfig()
        private var visible = false
        private var surfaceReady = false
        private var lastFrameNanos = 0L
        private var width = 0f
        private var height = 0f

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            prefs.registerListener(this)
        }

        override fun onDestroy() {
            super.onDestroy()
            prefs.unregisterListener(this)
            stopLoop()
            tiltHelper.stop()
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            surfaceReady = true
            if (visible) startLoop()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            this.width = width.toFloat()
            this.height = height.toFloat()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            surfaceReady = false
            stopLoop()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible && surfaceReady) {
                config = prefs.loadConfig()
                if (config.parallaxEnabled) tiltHelper.start() else tiltHelper.stop()
                startLoop()
            } else {
                stopLoop()
                tiltHelper.stop()
            }
        }

        override fun onTouchEvent(event: MotionEvent?) {
            super.onTouchEvent(event)
            if (event == null || !config.touchEnabled) return
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> renderer.onTouch(event.x, event.y, true, true, config)
                MotionEvent.ACTION_MOVE -> renderer.onTouch(event.x, event.y, true, false, config)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> renderer.releaseTouch()
            }
        }

        override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
            config = prefs.loadConfig()
            if (visible) {
                if (config.parallaxEnabled) tiltHelper.start() else tiltHelper.stop()
            }
        }

        private fun startLoop() {
            lastFrameNanos = 0L
            choreographer.removeFrameCallback(this)
            choreographer.postFrameCallback(this)
        }

        private fun stopLoop() {
            choreographer.removeFrameCallback(this)
        }

        override fun doFrame(frameTimeNanos: Long) {
            if (!visible || !surfaceReady) return
            val dt = if (lastFrameNanos == 0L) 0.016f else ((frameTimeNanos - lastFrameNanos) / 1_000_000_000f)
            lastFrameNanos = frameTimeNanos

            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    holder.lockHardwareCanvas()
                } else {
                    holder.lockCanvas()
                }
                if (canvas != null) {
                    val w = if (width > 1f) width else canvas.width.toFloat()
                    val h = if (height > 1f) height else canvas.height.toFloat()
                    renderer.draw(
                        canvas = canvas,
                        width = w,
                        height = h,
                        deltaSec = dt,
                        config = config,
                        tiltX = tiltHelper.tiltX,
                        tiltY = tiltHelper.tiltY,
                        isThumbnail = false
                    )
                }
            } catch (_: Throwable) {
                // Gracefully skip frame if surface is mid-transition
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Throwable) {
                        // Surface already released
                    }
                }
            }

            if (visible && surfaceReady) {
                choreographer.postFrameCallback(this)
            }
        }
    }
}
