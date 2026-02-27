package com.magicbump.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.sqrt

class SensorFusionDetector(
    context: Context,
    private val onBumpDetected: (BumpEvent) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private var lastAccel = 0f
    private var lastGyro = 0f
    private var lastOrientation = 0f
    private var lastBumpTimestamp = 0L

    private val accelThreshold = 14f
    private val gyroThreshold = 5f
    private val orientationThreshold = 20f
    private val debounceMs = 1500L

    fun start(highRate: Boolean = false) {
        val rate = if (highRate) SensorManager.SENSOR_DELAY_GAME else SensorManager.SENSOR_DELAY_NORMAL
        accel?.also { sensorManager.registerListener(this, it, rate) }
        gyro?.also { sensorManager.registerListener(this, it, rate) }
        magnet?.also { sensorManager.registerListener(this, it, rate) }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val magnitude = sqrt(event.values.map { it * it }.sum())
                val highPass = abs(magnitude - lastAccel)
                lastAccel = magnitude
                if (highPass > accelThreshold) {
                    maybeFire(event.timestamp / 1_000_000, highPass, lastGyro, lastOrientation)
                }
            }

            Sensor.TYPE_GYROSCOPE -> {
                lastGyro = sqrt(event.values.map { it * it }.sum())
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                val orientation = sqrt(event.values.map { it * it }.sum())
                lastOrientation = abs(orientation - lastOrientation)
            }
        }
    }

    private fun maybeFire(timestampMs: Long, accelMagnitude: Float, gyroMagnitude: Float, orientationDelta: Float) {
        if (timestampMs - lastBumpTimestamp < debounceMs) return
        val eventDuration = 80L
        val isBump = accelMagnitude > accelThreshold &&
            gyroMagnitude > gyroThreshold &&
            orientationDelta > orientationThreshold &&
            eventDuration < 120

        if (isBump) {
            lastBumpTimestamp = timestampMs
            onBumpDetected(
                BumpEvent(
                    timestampMs = timestampMs,
                    accelMagnitude = accelMagnitude,
                    gyroMagnitude = gyroMagnitude,
                    deltaOrientation = orientationDelta,
                    durationMs = eventDuration
                )
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
