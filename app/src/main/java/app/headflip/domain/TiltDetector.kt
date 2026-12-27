package app.headflip.domain

import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.sqrt

enum class TiltEvent {
    CORRECT,
    PASS
}

data class TiltSampleResult(
    val tiltDeg: Float,
    val isForeheadReady: Boolean,
    val isNeutral: Boolean,
    val event: TiltEvent?
)

/**
 * Pure Kotlin tilt detector using gravity's Z-axis component (perpendicular to the screen).
 * Works identically in landscape and reverse-landscape:
 * - Phone vertical on forehead -> tiltDeg ~= 0 deg
 * - Nod down (screen facing floor) -> z < 0 -> tiltDeg <= -triggerThresholdDeg -> CORRECT
 * - Tilt back (screen facing ceiling) -> z > 0 -> tiltDeg >= +triggerThresholdDeg -> PASS
 */
class TiltDetector(
    private val triggerThresholdDeg: Float = 40f,
    private val neutralThresholdDeg: Float = 22f,
    private val foreheadReadyThresholdDeg: Float = 26f,
    private val holdDurationMs: Long = 100L,
    private val lowPassAlpha: Float = 0.25f
) {
    private enum class State {
        NEUTRAL,
        PENDING_CORRECT,
        PENDING_PASS,
        AWAITING_NEUTRAL
    }

    private var state: State = State.NEUTRAL
    private var pendingSinceMs: Long = 0L
    private var filteredX: Float = 0f
    private var filteredY: Float = 0f
    private var filteredZ: Float = 0f
    private var hasFilterSample: Boolean = false

    fun reset(requireNeutralFirst: Boolean = false) {
        state = if (requireNeutralFirst) State.AWAITING_NEUTRAL else State.NEUTRAL
        pendingSinceMs = 0L
        hasFilterSample = false
    }

    fun onRawAccelerometer(x: Float, y: Float, z: Float, timestampMs: Long): TiltSampleResult {
        if (!hasFilterSample) {
            filteredX = x
            filteredY = y
            filteredZ = z
            hasFilterSample = true
        } else {
            filteredX += lowPassAlpha * (x - filteredX)
            filteredY += lowPassAlpha * (y - filteredY)
            filteredZ += lowPassAlpha * (z - filteredZ)
        }
        return onGravity(filteredX, filteredY, filteredZ, timestampMs)
    }

    fun onGravity(gx: Float, gy: Float, gz: Float, timestampMs: Long): TiltSampleResult {
        val magnitude = sqrt(gx * gx + gy * gy + gz * gz)
        if (magnitude < 1e-3f) {
            return TiltSampleResult(tiltDeg = 0f, isForeheadReady = false, isNeutral = false, event = null)
        }
        val normalizedZ = (gz / magnitude).coerceIn(-1f, 1f)
        val tiltDeg = Math.toDegrees(asin(normalizedZ.toDouble())).toFloat()
        val isReady = abs(tiltDeg) <= foreheadReadyThresholdDeg

        val event = updateState(tiltDeg, timestampMs)
        val isNeutral = abs(tiltDeg) <= neutralThresholdDeg && state == State.NEUTRAL
        return TiltSampleResult(
            tiltDeg = tiltDeg,
            isForeheadReady = isReady,
            isNeutral = isNeutral,
            event = event
        )
    }

    private fun updateState(tiltDeg: Float, timestampMs: Long): TiltEvent? {
        return when (state) {
            State.AWAITING_NEUTRAL -> {
                if (abs(tiltDeg) <= neutralThresholdDeg) {
                    state = State.NEUTRAL
                }
                null
            }

            State.NEUTRAL -> {
                when {
                    tiltDeg <= -triggerThresholdDeg -> {
                        if (holdDurationMs <= 0L) {
                            state = State.AWAITING_NEUTRAL
                            TiltEvent.CORRECT
                        } else {
                            state = State.PENDING_CORRECT
                            pendingSinceMs = timestampMs
                            null
                        }
                    }

                    tiltDeg >= triggerThresholdDeg -> {
                        if (holdDurationMs <= 0L) {
                            state = State.AWAITING_NEUTRAL
                            TiltEvent.PASS
                        } else {
                            state = State.PENDING_PASS
                            pendingSinceMs = timestampMs
                            null
                        }
                    }

                    else -> null
                }
            }

            State.PENDING_CORRECT -> {
                if (tiltDeg <= -triggerThresholdDeg) {
                    if (timestampMs - pendingSinceMs >= holdDurationMs) {
                        state = State.AWAITING_NEUTRAL
                        TiltEvent.CORRECT
                    } else {
                        null
                    }
                } else {
                    state = State.NEUTRAL
                    null
                }
            }

            State.PENDING_PASS -> {
                if (tiltDeg >= triggerThresholdDeg) {
                    if (timestampMs - pendingSinceMs >= holdDurationMs) {
                        state = State.AWAITING_NEUTRAL
                        TiltEvent.PASS
                    } else {
                        null
                    }
                } else {
                    state = State.NEUTRAL
                    null
                }
            }
        }
    }
}
