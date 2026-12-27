package app.headflip.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticsEngine(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun vibrateCorrect(enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(longArrayOf(0, 60, 45, 90), intArrayOf(0, 200, 0, 255))
    }

    fun vibratePass(enabled: Boolean) {
        if (!enabled) return
        vibrateOneShot(110, 160)
    }

    fun vibrateTap(enabled: Boolean) {
        if (!enabled) return
        vibrateOneShot(18, 95)
    }

    fun vibrateTick(enabled: Boolean) {
        if (!enabled) return
        vibrateOneShot(30, 110)
    }

    fun vibrateTimeUp(enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(longArrayOf(0, 140, 70, 140, 70, 220), intArrayOf(0, 220, 0, 220, 0, 255))
    }

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        }
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        }
    }
}
