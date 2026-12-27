package app.headflip.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import app.headflip.domain.TiltDetector
import app.headflip.domain.TiltSampleResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class OrientationTiltController(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val gravitySensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val hasTiltSensor: Boolean
        get() = gravitySensor != null || accelerometerSensor != null

    fun observeTilt(requireNeutralFirst: Boolean = false): Flow<TiltSampleResult> = callbackFlow {
        val manager = sensorManager
        val activeSensor = gravitySensor ?: accelerometerSensor
        if (manager == null || activeSensor == null) {
            close()
            return@callbackFlow
        }

        val detector = TiltDetector().apply { reset(requireNeutralFirst = requireNeutralFirst) }
        val isGravity = activeSensor.type == Sensor.TYPE_GRAVITY

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val tsMs = event.timestamp / 1_000_000L
                val result = if (isGravity) {
                    detector.onGravity(event.values[0], event.values[1], event.values[2], tsMs)
                } else {
                    detector.onRawAccelerometer(event.values[0], event.values[1], event.values[2], tsMs)
                }
                trySend(result)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        manager.registerListener(listener, activeSensor, SensorManager.SENSOR_DELAY_GAME)

        awaitClose {
            manager.unregisterListener(listener)
        }
    }
}
