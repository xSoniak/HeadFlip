package app.headflip.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class TiltDetectorTest {

    private fun gravityAtAngle(deg: Double): Triple<Float, Float, Float> {
        val rad = Math.toRadians(deg)
        val g = 9.81
        val gz = (sin(rad) * g).toFloat()
        val gx = (cos(rad) * g).toFloat()
        return Triple(gx, 0f, gz)
    }

    @Test
    fun `detects correct when nodding screen down past threshold and holding`() {
        val detector = TiltDetector(triggerThresholdDeg = 40f, neutralThresholdDeg = 22f, holdDurationMs = 100L)

        // Neutral upright on forehead
        val (nx, ny, nz) = gravityAtAngle(0.0)
        val neutral = detector.onGravity(nx, ny, nz, 0L)
        assertTrue(neutral.isForeheadReady)
        assertNull(neutral.event)

        // Nod down to -55 deg -> pending first, then fires after 100ms
        val (dx, dy, dz) = gravityAtAngle(-55.0)
        val firstSample = detector.onGravity(dx, dy, dz, 100L)
        assertNull(firstSample.event)

        val stillHolding = detector.onGravity(dx, dy, dz, 150L)
        assertNull(stillHolding.event)

        val triggered = detector.onGravity(dx, dy, dz, 210L)
        assertEquals(TiltEvent.CORRECT, triggered.event)
        assertFalse(triggered.isForeheadReady)
        assertFalse(triggered.isNeutral)

        // Staying tilted down must NOT fire again (hysteresis) and must NOT report neutral
        val repeated = detector.onGravity(dx, dy, dz, 500L)
        assertNull(repeated.event)
        assertFalse(repeated.isNeutral)

        // Returning only to -30 deg is NOT enough to re-arm (must be within +-22 deg)
        val (midX, midY, midZ) = gravityAtAngle(-30.0)
        val midSample = detector.onGravity(midX, midY, midZ, 600L)
        assertNull(midSample.event)
        assertFalse(midSample.isNeutral)
        assertNull(detector.onGravity(dx, dy, dz, 800L).event)

        // Returning to neutral (5 deg) re-arms detector and reports isNeutral == true
        val (rx, ry, rz) = gravityAtAngle(5.0)
        val rearmed = detector.onGravity(rx, ry, rz, 900L)
        assertNull(rearmed.event)
        assertTrue(rearmed.isNeutral)

        // Now nodding down triggers again
        assertNull(detector.onGravity(dx, dy, dz, 1000L).event)
        assertEquals(TiltEvent.CORRECT, detector.onGravity(dx, dy, dz, 1120L).event)
    }

    @Test
    fun `detects pass when tilting screen up past threshold`() {
        val detector = TiltDetector(triggerThresholdDeg = 40f, neutralThresholdDeg = 22f, holdDurationMs = 100L)
        val (ux, uy, uz) = gravityAtAngle(52.0)

        assertNull(detector.onGravity(ux, uy, uz, 100L).event)
        assertEquals(TiltEvent.PASS, detector.onGravity(ux, uy, uz, 220L).event)
    }

    @Test
    fun `brief spike below hold duration does not trigger`() {
        val detector = TiltDetector(triggerThresholdDeg = 40f, neutralThresholdDeg = 22f, holdDurationMs = 120L)
        val (dx, dy, dz) = gravityAtAngle(-60.0)
        val (nx, ny, nz) = gravityAtAngle(0.0)

        assertNull(detector.onGravity(dx, dy, dz, 100L).event)
        assertNull(detector.onGravity(dx, dy, dz, 160L).event)
        // Return to neutral before 120ms elapsed
        assertNull(detector.onGravity(nx, ny, nz, 180L).event)
        // Next sample still needs fresh 120ms hold
        assertNull(detector.onGravity(dx, dy, dz, 250L).event)
        assertEquals(TiltEvent.CORRECT, detector.onGravity(dx, dy, dz, 380L).event)
    }
}
