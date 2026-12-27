package app.headflip.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.headflip.ui.theme.NeonAmber
import app.headflip.ui.theme.NeonBgDark
import app.headflip.ui.theme.NeonCyan
import app.headflip.ui.theme.NeonLime
import app.headflip.ui.theme.NeonMagenta
import app.headflip.ui.theme.NeonRed
import app.headflip.ui.theme.NeonViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SparkleSpec(
    val xFrac: Float,
    val startYFrac: Float,
    val speed: Float,
    val radiusDp: Float,
    val phase: Float,
    val color: Color
)

/**
 * Animated Neon Club / Party background with drifting spotlights,
 * pulsing ambient orbs, and rising disco sparkles.
 */
@Composable
fun PartyClubBackground(
    modifier: Modifier = Modifier,
    primaryColor: Color = NeonMagenta,
    secondaryColor: Color = NeonCyan,
    tertiaryColor: Color = NeonViolet,
    energyMultiplier: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "partyBg")
    val orbPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (11000 / energyMultiplier.coerceIn(0.5f, 3f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbPhase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2600 / energyMultiplier.coerceIn(0.5f, 3f)).toInt(),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbPulse"
    )
    val sparkleProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkles"
    )

    val sparkles = remember {
        val rng = Random(2026)
        val colors = listOf(NeonCyan, NeonMagenta, NeonAmber, NeonLime, NeonViolet)
        List(24) {
            SparkleSpec(
                xFrac = rng.nextFloat(),
                startYFrac = rng.nextFloat(),
                speed = 0.35f + rng.nextFloat() * 0.75f,
                radiusDp = 1.6f + rng.nextFloat() * 2.8f,
                phase = rng.nextFloat() * (2.0 * PI).toFloat(),
                color = colors[it % colors.size]
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize().background(NeonBgDark)) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)

        // Orb 1 — Magenta / Primary spotlight drifting top-left to center
        val o1 = Offset(
            x = w * (0.22f + 0.22f * cos(orbPhase)),
            y = h * (0.18f + 0.14f * sin(orbPhase * 1.2f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.34f), Color.Transparent),
                center = o1,
                radius = minDim * 0.78f * pulse
            ),
            radius = minDim * 0.78f * pulse,
            center = o1
        )

        // Orb 2 — Cyan / Secondary spotlight drifting right-bottom
        val o2 = Offset(
            x = w * (0.80f + 0.18f * sin(orbPhase * 0.9f)),
            y = h * (0.72f + 0.18f * cos(orbPhase * 1.1f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryColor.copy(alpha = 0.28f), Color.Transparent),
                center = o2,
                radius = minDim * 0.75f * (1.9f - pulse * 0.8f)
            ),
            radius = minDim * 0.75f * (1.9f - pulse * 0.8f),
            center = o2
        )

        // Orb 3 — Violet / Tertiary glow drifting mid-left
        val o3 = Offset(
            x = w * (0.50f + 0.30f * sin(orbPhase * 0.7f + 1.4f)),
            y = h * (0.45f + 0.20f * cos(orbPhase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiaryColor.copy(alpha = 0.20f), Color.Transparent),
                center = o3,
                radius = minDim * 0.65f
            ),
            radius = minDim * 0.65f,
            center = o3
        )

        // Subtle sweeping stage light beams from top corners
        val beamSweep1 = 0.25f + 0.18f * sin(orbPhase * 0.85f)
        val leftBeam = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * (beamSweep1 + 0.24f), h * 0.88f)
            lineTo(w * (beamSweep1 - 0.10f), h * 0.88f)
            close()
        }
        drawPath(
            path = leftBeam,
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.13f), Color.Transparent),
                startY = 0f,
                endY = h * 0.88f
            )
        )

        val beamSweep2 = 0.75f + 0.18f * cos(orbPhase * 0.75f)
        val rightBeam = Path().apply {
            moveTo(w, 0f)
            lineTo(w * (beamSweep2 + 0.10f), h * 0.85f)
            lineTo(w * (beamSweep2 - 0.24f), h * 0.85f)
            close()
        }
        drawPath(
            path = rightBeam,
            brush = Brush.verticalGradient(
                colors = listOf(secondaryColor.copy(alpha = 0.11f), Color.Transparent),
                startY = 0f,
                endY = h * 0.85f
            )
        )

        // Rising disco sparkles
        for (s in sparkles) {
            val yFrac = 1.05f - ((s.startYFrac + sparkleProgress * s.speed) % 1.12f)
            val x = s.xFrac * w + sin(orbPhase + s.phase) * 14f
            val y = yFrac * h
            val twinkle = (0.35f + 0.65f * ((sin(orbPhase * 2f + s.phase) + 1f) / 2f))
            drawCircle(
                color = s.color.copy(alpha = 0.55f * twinkle),
                radius = s.radiusDp.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Shimmering, pulsing neon party CTA button with animated highlight sweep.
 */
@Composable
fun NeonPartyButton(
    onClick: () -> Unit,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    height: Dp = 56.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "partyBtn")
    val shimmer by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .drawWithContent {
                drawContent()
                val bandWidth = size.width * 0.35f
                val startX = shimmer * size.width
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        start = Offset(startX - bandWidth, 0f),
                        end = Offset(startX + bandWidth, size.height)
                    )
                )
            }
            .border(1.2.dp, Color.White.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Expanding shockwave rings triggered on each countdown tick (3, 2, 1).
 */
@Composable
fun CountdownShockwave(
    tickKey: Int,
    ringColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember(tickKey) { Animatable(0f) }
    LaunchedEffect(tickKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val maxRadius = minOf(size.width, size.height) * 0.56f
        val r1 = maxRadius * (0.22f + p * 0.95f)
        val r2 = maxRadius * (0.12f + p * 0.72f)
        val alpha1 = (1f - p).coerceIn(0f, 1f) * 0.85f
        val alpha2 = (1f - p * 0.85f).coerceIn(0f, 1f) * 0.55f

        drawCircle(
            color = ringColor.copy(alpha = alpha1),
            radius = r1,
            style = Stroke(width = (10.dp.toPx() * (1f - p * 0.6f)).coerceAtLeast(2f))
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha2),
            radius = r2,
            style = Stroke(width = (4.dp.toPx() * (1f - p * 0.5f)).coerceAtLeast(1f))
        )
    }
}

/**
 * Radial celebratory burst particles for GOT IT! / PASS! feedback screens.
 */
@Composable
fun FeedbackBurstOverlay(
    isCorrect: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember(isCorrect) { Animatable(0f) }
    LaunchedEffect(isCorrect) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
        )
    }

    val rays = remember {
        val rng = Random(99)
        List(26) { i ->
            val angle = (i.toFloat() / 26f) * (2.0 * PI).toFloat() + (rng.nextFloat() - 0.5f) * 0.18f
            val dist = 0.55f + rng.nextFloat() * 0.55f
            val sizeDp = 5f + rng.nextFloat() * 7f
            Triple(angle, dist, sizeDp)
        }
    }

    val colors = remember(isCorrect) {
        if (isCorrect) listOf(NeonLime, NeonCyan, Color.White, NeonAmber)
        else listOf(NeonRed, NeonMagenta, NeonAmber, Color.White)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxDist = minOf(size.width, size.height) * 0.65f
        val alpha = (1f - p * 0.85f).coerceIn(0f, 1f)

        // Shockwave ring
        drawCircle(
            color = colors.first().copy(alpha = alpha * 0.7f),
            radius = maxDist * (0.25f + p * 0.9f),
            center = center,
            style = Stroke(width = 8.dp.toPx() * (1f - p * 0.7f))
        )

        rays.forEachIndexed { idx, (angle, distFactor, sizeDp) ->
            val d = maxDist * distFactor * p
            val pt = Offset(center.x + cos(angle) * d, center.y + sin(angle) * d)
            val tail = Offset(center.x + cos(angle) * (d * 0.72f), center.y + sin(angle) * (d * 0.72f))
            val color = colors[idx % colors.size].copy(alpha = alpha)
            drawLine(
                color = color,
                start = tail,
                end = pt,
                strokeWidth = (sizeDp * 0.45f).dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = color,
                radius = (sizeDp * 0.55f).dp.toPx() * (1f - p * 0.35f),
                center = pt
            )
        }
    }
}

/**
 * Live tilt horizon gauge showing forehead alignment in real time.
 */
@Composable
fun TiltHorizonGauge(
    tiltDeg: Float,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth(0.42f)
            .height(22.dp)
    ) {
        val cy = size.height / 2f
        val trackLeft = 12.dp.toPx()
        val trackRight = size.width - 12.dp.toPx()
        val centerX = size.width / 2f
        val halfSpan = (trackRight - trackLeft) / 2f

        // Base track
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(trackLeft, cy),
            end = Offset(trackRight, cy),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Neutral green zone in center
        val neutralHalf = halfSpan * (24f / 65f)
        drawLine(
            color = NeonLime.copy(alpha = if (isAligned) 0.75f else 0.35f),
            start = Offset(centerX - neutralHalf, cy),
            end = Offset(centerX + neutralHalf, cy),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Live tilt dot
        val normalized = (tiltDeg / 65f).coerceIn(-1f, 1f)
        val dotX = centerX + normalized * halfSpan
        val dotColor = when {
            isAligned -> NeonLime
            tiltDeg < 0f -> NeonCyan
            else -> NeonMagenta
        }
        drawCircle(
            color = dotColor.copy(alpha = 0.35f),
            radius = 12.dp.toPx(),
            center = Offset(dotX, cy)
        )
        drawCircle(
            color = dotColor,
            radius = 6.5.dp.toPx(),
            center = Offset(dotX, cy)
        )
    }
}

/**
 * Rotating neon sweep border modifier for active/selected party cards.
 */
@Composable
fun rememberRotatingNeonAngle(): Float {
    val transition = rememberInfiniteTransition(label = "neonBorderRot")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    return angle
}

@Composable
fun RotatingNeonGlowOverlay(
    colors: List<Color>,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 2.6.dp,
    modifier: Modifier = Modifier
) {
    val angle = rememberRotatingNeonAngle()
    Canvas(modifier = modifier.fillMaxSize()) {
        val rad = Math.toRadians(angle.toDouble())
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = maxOf(size.width, size.height) * 0.72f
        val dx = (cos(rad) * radius).toFloat()
        val dy = (sin(rad) * radius).toFloat()
        val brush = Brush.linearGradient(
            colors = colors,
            start = Offset(cx + dx, cy + dy),
            end = Offset(cx - dx, cy - dy)
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx()),
            style = Stroke(width = borderWidth.toPx())
        )
    }
}

/**
 * Circular lock-on ring showing forehead alignment progress before auto-countdown.
 */
@Composable
fun ForeheadLockRing(
    lockProgress: Float,
    isAligned: Boolean,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "lockSpin")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )
    Canvas(modifier = modifier) {
        val strokePx = 6.dp.toPx()
        val inset = strokePx / 2f + 2.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color.White.copy(alpha = 0.14f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        if (isAligned && lockProgress > 0.01f) {
            drawArc(
                brush = Brush.sweepGradient(listOf(NeonLime, NeonCyan, NeonLime)),
                startAngle = -90f,
                sweepAngle = 360f * lockProgress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx + 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                brush = Brush.linearGradient(listOf(accentStart, accentEnd)),
                startAngle = spin,
                sweepAngle = 95f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Pulsing crimson edge vignette for the final 10 seconds of a round.
 */
@Composable
fun UrgencyEdgeGlow(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return
    val transition = rememberInfiniteTransition(label = "urgencyGlow")
    val alpha by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 340, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "urgencyAlpha"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val stroke = 20.dp.toPx()
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.55f to Color.Transparent,
                    1.0f to NeonRed.copy(alpha = alpha)
                ),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = maxOf(size.width, size.height) * 0.72f
            )
        )
        drawRect(
            color = NeonRed.copy(alpha = alpha * 0.75f),
            style = Stroke(width = stroke)
        )
    }
}

/**
 * Animated neon progress ring around the Round Summary score medallion.
 */
@Composable
fun AccuracyRing(
    progress: Float,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokePx = 7.dp.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color.White.copy(alpha = 0.12f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
        if (progress > 0f) {
            drawArc(
                brush = Brush.linearGradient(listOf(startColor, endColor, NeonLime)),
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}
