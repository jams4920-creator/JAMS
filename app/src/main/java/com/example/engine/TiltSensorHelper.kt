package com.example.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface

/**
 * Reads device tilt via accelerometer/gravity sensor with DisplayManager rotation remapping
 * and low-pass smoothing for fluid parallax depth inside both Compose and WallpaperService.
 */
class TiltSensorHelper(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val displayManager = appContext.getSystemService(DisplayManager::class.java)
    private val sensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    @Volatile
    var tiltX: Float = 0f
        private set

    @Volatile
    var tiltY: Float = 0f
        private set

    private var registered = false

    fun start() {
        if (registered || sensor == null || sensorManager == null) return
        registered = sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        if (!registered || sensorManager == null) return
        sensorManager.unregisterListener(this)
        registered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val values = event?.values ?: return
        if (values.size < 2) return

        val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        val rawX: Float
        val rawY: Float
        when (rotation) {
            Surface.ROTATION_90 -> {
                rawX = -values[1]
                rawY = values[0]
            }
            Surface.ROTATION_180 -> {
                rawX = -values[0]
                rawY = -values[1]
            }
            Surface.ROTATION_270 -> {
                rawX = values[1]
                rawY = -values[0]
            }
            else -> {
                rawX = values[0]
                rawY = values[1]
            }
        }

        val targetX = (-rawX / 6.5f).coerceIn(-1f, 1f)
        val targetY = ((rawY - 4.0f) / 6.5f).coerceIn(-1f, 1f)
        val alpha = 0.08f
        tiltX += (targetX - tiltX) * alpha
        tiltY += (targetY - tiltY) * alpha
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
