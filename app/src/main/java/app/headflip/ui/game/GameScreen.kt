package app.headflip.ui.game

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.headflip.R
import app.headflip.domain.model.WordOutcome
import app.headflip.ui.common.labelRes
import app.headflip.ui.components.CountdownShockwave
import app.headflip.ui.components.FeedbackBurstOverlay
import app.headflip.ui.components.ForeheadLockRing
import app.headflip.ui.components.NeonPartyButton
import app.headflip.ui.components.PartyClubBackground
import app.headflip.ui.components.RotatingNeonGlowOverlay
import app.headflip.ui.components.TiltHorizonGauge
import app.headflip.ui.components.UrgencyEdgeGlow
import app.headflip.ui.theme.NeonAmber
import app.headflip.ui.theme.NeonBgDark
import app.headflip.ui.theme.NeonBorderSubtle
import app.headflip.ui.theme.NeonCyan
import app.headflip.ui.theme.NeonEmerald
import app.headflip.ui.theme.NeonLime
import app.headflip.ui.theme.NeonMagenta
import app.headflip.ui.theme.NeonRed
import app.headflip.ui.theme.NeonSurface
import app.headflip.ui.theme.NeonSurfaceVariant
import app.headflip.ui.theme.TextPrimary
import app.headflip.ui.theme.TextSecondary
import app.headflip.ui.theme.palette

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onRoundFinished: () -> Unit,
    onExitToHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val activity = context as? Activity
        val previousOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = activity?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = previousOrientation
        }
    }

    LaunchedEffect(state.phase) {
        if (state.phase == GamePhase.FINISHED) {
            onRoundFinished()
        }
    }

    BackHandler {
        when {
            state.phase == GamePhase.WAITING_FOR_FOREHEAD -> onExitToHome()
            state.isPaused -> viewModel.setPaused(false)
            state.phase == GamePhase.PLAYING -> viewModel.setPaused(true)
            else -> viewModel.setExitDialogVisible(true)
        }
    }

    val targetPalette = state.deckTheme.palette()
    val animatedStart by animateColorAsState(targetPalette.start, tween(450), label = "bgStart")
    val animatedEnd by animateColorAsState(targetPalette.end, tween(450), label = "bgEnd")
    val secondsLeft = ((state.remainingMs + 999L) / 1000L).toInt()
    val isUrgent = state.phase == GamePhase.PLAYING && secondsLeft <= 10

    Box(modifier = Modifier.fillMaxSize().background(NeonBgDark)) {
        when (state.phase) {
            GamePhase.FEEDBACK_CORRECT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF00D65B), Color(0xFF004F22)))
                        )
                )
                FeedbackBurstOverlay(isCorrect = true)
                FeedbackOverlayView(
                    title = stringResource(R.string.game_correct),
                    word = state.currentWord,
                    accent = NeonLime,
                    frozenSeconds = secondsLeft,
                    waitingForNeutral = state.waitingForNeutralToContinue,
                    tiltDeg = state.tiltDeg,
                    isAligned = state.isForeheadAligned
                )
            }

            GamePhase.FEEDBACK_PASS -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(listOf(NeonRed, Color(0xFF6B001F)))
                        )
                )
                FeedbackBurstOverlay(isCorrect = false)
                FeedbackOverlayView(
                    title = stringResource(R.string.game_pass),
                    word = state.currentWord,
                    accent = Color(0xFFFFC1D3),
                    frozenSeconds = secondsLeft,
                    waitingForNeutral = state.waitingForNeutralToContinue,
                    tiltDeg = state.tiltDeg,
                    isAligned = state.isForeheadAligned
                )
            }

            else -> {
                PartyClubBackground(
                    primaryColor = if (isUrgent) NeonRed else animatedStart,
                    secondaryColor = if (isUrgent) NeonAmber else animatedEnd,
                    tertiaryColor = NeonCyan,
                    energyMultiplier = when {
                        isUrgent -> 2.5f
                        state.currentStreak >= 3 -> 2.0f
                        state.phase == GamePhase.COUNTDOWN -> 1.8f
                        else -> 1.3f
                    }
                )

                UrgencyEdgeGlow(active = isUrgent && !state.isPaused)

                when (state.phase) {
                    GamePhase.WAITING_FOR_FOREHEAD -> {
                        WaitingForForeheadView(
                            state = state,
                            accentStart = animatedStart,
                            accentEnd = animatedEnd,
                            onStartNow = { viewModel.startNowManually() }
                        )
                    }

                    GamePhase.COUNTDOWN -> {
                        CountdownView(count = state.countdownValue)
                    }

                    GamePhase.PLAYING -> {
                        ActivePlayingView(
                            state = state,
                            accentStart = animatedStart,
                            accentEnd = animatedEnd,
                            onManualPass = { viewModel.onManualOutcome(WordOutcome.PASS) },
                            onManualCorrect = { viewModel.onManualOutcome(WordOutcome.CORRECT) }
                        )
                    }

                    else -> Unit
                }
            }
        }

        // Top-right Pause + Close controls
        if (state.phase != GamePhase.FEEDBACK_CORRECT && state.phase != GamePhase.FEEDBACK_PASS && !state.isPaused) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.phase == GamePhase.PLAYING) {
                    IconButton(
                        onClick = { viewModel.setPaused(true) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NeonSurface.copy(alpha = 0.78f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.game_action_pause),
                            tint = NeonCyan
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (state.phase == GamePhase.WAITING_FOR_FOREHEAD) {
                            onExitToHome()
                        } else {
                            viewModel.setExitDialogVisible(true)
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NeonSurface.copy(alpha = 0.78f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextPrimary
                    )
                }
            }
        }

        // Fullscreen Party Pause Overlay
        if (state.isPaused && state.phase == GamePhase.PLAYING) {
            PauseOverlayView(
                hintsEnabled = state.hintsEnabled,
                onToggleHints = { viewModel.toggleHintsInGame() },
                onResume = { viewModel.setPaused(false) },
                onReplaceWord = { viewModel.replaceWordAndResume() },
                onExit = onExitToHome
            )
        }
    }

    if (state.isPausedForExitDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setExitDialogVisible(false) },
            containerColor = NeonSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.game_exit_title)) },
            text = { Text(stringResource(R.string.game_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setExitDialogVisible(false)
                    onExitToHome()
                }) {
                    Text(stringResource(R.string.game_exit_confirm), color = NeonRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setExitDialogVisible(false) }) {
                    Text(stringResource(R.string.game_exit_cancel), color = NeonCyan)
                }
            }
        )
    }
}

@Composable
private fun WaitingForForeheadView(
    state: GameUiState,
    accentStart: Color,
    accentEnd: Color,
    onStartNow: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Left: Live Forehead Lock-On Ring with Deck Icon
        Box(
            modifier = Modifier.size(164.dp),
            contentAlignment = Alignment.Center
        ) {
            ForeheadLockRing(
                lockProgress = state.foreheadLockProgress,
                isAligned = state.isForeheadAligned,
                accentStart = accentStart,
                accentEnd = accentEnd,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(NeonSurface.copy(alpha = 0.9f))
                    .border(
                        1.5.dp,
                        if (state.isForeheadAligned) NeonLime else accentEnd.copy(alpha = 0.6f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = state.deckIcon, fontSize = 52.sp)
            }
        }

        // Right: Instructions, Live Tilt Gauge, Gestures & Instant Start CTA
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = accentStart.copy(alpha = 0.2f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, accentEnd.copy(alpha = 0.65f))
            ) {
                Text(
                    text = state.deckTitle.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                    color = accentEnd,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (state.isForeheadAligned) {
                    stringResource(R.string.game_hold_steady)
                } else {
                    stringResource(R.string.game_place_on_forehead)
                },
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                ),
                color = if (state.isForeheadAligned) NeonLime else TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (state.touchControlsVisible || !state.hasTiltSensor) R.string.game_touch_ready_hint
                    else R.string.game_forehead_hint
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            if (state.hasTiltSensor) {
                Spacer(Modifier.height(10.dp))
                TiltHorizonGauge(
                    tiltDeg = state.tiltDeg,
                    isAligned = state.isForeheadAligned,
                    modifier = Modifier.fillMaxWidth(0.75f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GesturePill(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    text = stringResource(R.string.game_tilt_hint_down),
                    color = NeonEmerald
                )
                GesturePill(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    text = stringResource(R.string.game_tilt_hint_up),
                    color = NeonMagenta
                )
            }

            Spacer(Modifier.height(14.dp))

            NeonPartyButton(
                onClick = onStartNow,
                gradientColors = if (state.isForeheadAligned) listOf(NeonLime, NeonCyan) else listOf(accentStart, accentEnd),
                shape = RoundedCornerShape(999.dp),
                height = 48.dp,
                modifier = Modifier.width(230.dp)
            ) {
                Text(
                    text = stringResource(R.string.game_start_now),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = NeonBgDark
                )
            }
        }
    }
}

@Composable
private fun GesturePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color
) {
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = color)
        }
    }
}

@Composable
private fun CountdownView(count: Int) {
    val ringColor = when (count) {
        3 -> NeonCyan
        2 -> NeonAmber
        else -> NeonLime
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CountdownShockwave(tickKey = count, ringColor = ringColor)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.game_get_ready),
                style = MaterialTheme.typography.headlineMedium,
                color = NeonCyan,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.height(10.dp))
            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    (scaleIn(
                        initialScale = 0.45f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    ) + fadeIn(tween(180))) togetherWith
                        (scaleOut(targetScale = 1.45f, animationSpec = tween(160)) + fadeOut(tween(140)))
                },
                label = "countdown"
            ) { value ->
                Text(
                    text = value.toString(),
                    fontSize = 148.sp,
                    fontWeight = FontWeight.Black,
                    color = when (value) {
                        3 -> NeonCyan
                        2 -> NeonAmber
                        else -> NeonLime
                    }
                )
            }
        }
    }
}

@Composable
private fun ActivePlayingView(
    state: GameUiState,
    accentStart: Color,
    accentEnd: Color,
    onManualPass: () -> Unit,
    onManualCorrect: () -> Unit
) {
    val progress = (state.remainingMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L).toFloat())
        .coerceIn(0f, 1f)
    val secondsLeft = ((state.remainingMs + 999L) / 1000L).toInt()
    val isUrgent = secondsLeft <= 10

    val pulseTransition = rememberInfiniteTransition(label = "timerPulse")
    val timerScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgent) 1.22f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(320),
            repeatMode = RepeatMode.Reverse
        ),
        label = "timerScale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Optional left / right touch zones
        if (state.touchControlsVisible) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onManualPass
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NeonRed.copy(alpha = 0.16f))
                            .border(1.2.dp, NeonRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.game_tap_pass),
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonRed.copy(alpha = 0.95f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onManualCorrect
                        ),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = 18.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NeonEmerald.copy(alpha = 0.16f))
                            .border(1.2.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.game_tap_correct),
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonLime.copy(alpha = 0.95f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Top Neon Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .background(NeonSurfaceVariant)
                .align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(
                        if (isUrgent) Brush.horizontalGradient(listOf(NeonRed, NeonAmber))
                        else Brush.horizontalGradient(listOf(accentStart, accentEnd, NeonCyan))
                    )
            )
        }

        // Top HUD: score + streak badge + timer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, start = 24.dp, end = 124.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = NeonSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, NeonEmerald.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = "✓ ${state.score}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = NeonLime,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)
                    )
                }

                if (state.currentStreak >= 2) {
                    Surface(
                        color = NeonAmber.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.3.dp, NeonAmber)
                    ) {
                        Text(
                            text = stringResource(R.string.game_streak_badge, state.currentStreak),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = NeonAmber,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Surface(
                color = if (isUrgent) NeonRed.copy(alpha = 0.22f) else NeonSurface.copy(alpha = 0.72f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.3.dp, if (isUrgent) NeonRed else Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.scale(timerScale)
            ) {
                Text(
                    text = formatTimer(secondsLeft),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = if (isUrgent) NeonRed else TextPrimary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
                )
            }

            Spacer(Modifier.width(12.dp))
        }

        // Animated 3D Stage Card reacting live to phone tilt
        val tiltNormalized = (state.tiltDeg / 45f).coerceIn(-1f, 1f)
        val stageBorderColors = when {
            state.tiltDeg < -18f -> listOf(NeonLime, NeonEmerald, NeonCyan, NeonLime)
            state.tiltDeg > 18f -> listOf(NeonRed, NeonMagenta, NeonAmber, NeonRed)
            else -> listOf(accentStart, accentEnd, NeonCyan, accentStart)
        }
        val cardSnapshot = remember(
            state.currentWordIndex,
            state.currentWord,
            state.currentHint,
            state.currentWordDeckTitle,
            state.currentWordDeckIcon,
            state.currentChallenge
        ) {
            ActiveCardSnapshot(
                index = state.currentWordIndex,
                word = state.currentWord,
                hint = state.currentHint,
                deckTitle = state.currentWordDeckTitle,
                deckIcon = state.currentWordDeckIcon,
                challenge = state.currentChallenge
            )
        }

        AnimatedContent(
            targetState = cardSnapshot,
            contentKey = { it.index },
            transitionSpec = {
                (slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                ) + scaleIn(
                    initialScale = 0.82f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ) + fadeIn(tween(220))) togetherWith
                    (slideOutVertically(targetOffsetY = { -it / 4 }) + fadeOut(tween(150)))
            },
            label = "wordTransition",
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (state.touchControlsVisible) 114.dp else 56.dp,
                    vertical = 64.dp
                )
                .align(Alignment.Center)
                .graphicsLayer {
                    rotationX = (tiltNormalized * 10f).coerceIn(-10f, 10f)
                    translationY = tiltNormalized * 14f
                    cameraDistance = 18f * density
                }
        ) { card ->
            val cardShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                NeonSurface.copy(alpha = 0.84f),
                                Color(0xFF121028).copy(alpha = 0.88f)
                            )
                        )
                    )
            ) {
                RotatingNeonGlowOverlay(
                    colors = stageBorderColors,
                    cornerRadius = 26.dp,
                    borderWidth = 2.4.dp,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (state.isPartyMix && card.deckTitle.isNotBlank()) {
                        Surface(
                            color = accentStart.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, accentEnd.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = "${card.deckIcon}  ${card.deckTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    val challenge = card.challenge
                    if (challenge != null) {
                        Surface(
                            color = NeonAmber.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.5.dp, NeonAmber)
                        ) {
                            Text(
                                text = "${challenge.icon}  ${stringResource(challenge.labelRes())}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = NeonAmber,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    val wordFontSize = computeWordFontSize(card.word)
                    Text(
                        text = card.word,
                        fontSize = wordFontSize,
                        lineHeight = wordFontSize * 1.1f,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    val hint = card.hint
                    if (!hint.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = NeonBgDark.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "💡  $hint",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom live tilt horizon or reshuffle notice
        if (state.poolReshuffledNotice) {
            Surface(
                color = NeonCyan.copy(alpha = 0.22f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, NeonCyan),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.game_pool_reshuffled),
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        } else if (state.hasTiltSensor) {
            TiltHorizonGauge(
                tiltDeg = state.tiltDeg,
                isAligned = state.isForeheadAligned,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            )
        }
    }
}

@Composable
private fun PauseOverlayView(
    hintsEnabled: Boolean,
    onToggleHints: () -> Unit,
    onResume: () -> Unit,
    onReplaceWord: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonBgDark.copy(alpha = 0.88f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = NeonSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(NeonCyan, NeonMagenta))),
            modifier = Modifier.width(460.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.game_pause_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    ),
                    color = NeonCyan
                )
                Text(
                    text = stringResource(R.string.game_pause_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                // Live hints toggle right inside pause
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NeonSurfaceVariant)
                        .clickable(onClick = onToggleHints)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "💡  ${stringResource(R.string.settings_hints)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Switch(
                        checked = hintsEnabled,
                        onCheckedChange = { onToggleHints() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonBgDark,
                            checkedTrackColor = NeonAmber
                        )
                    )
                }

                NeonPartyButton(
                    onClick = onResume,
                    gradientColors = listOf(NeonLime, NeonCyan),
                    shape = RoundedCornerShape(14.dp),
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NeonBgDark)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.game_pause_resume),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = NeonBgDark
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplaceWord,
                        border = BorderStroke(1.1.dp, NeonCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.game_pause_skip_word), fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onExit,
                        border = BorderStroke(1.1.dp, NeonRed.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.game_pause_exit), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackOverlayView(
    title: String,
    word: String,
    accent: Color,
    frozenSeconds: Int,
    waitingForNeutral: Boolean,
    tiltDeg: Float,
    isAligned: Boolean
) {
    val popScale = remember(title, word) { Animatable(0.55f) }
    LaunchedEffect(title, word) {
        popScale.snapTo(0.55f)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Frozen timer pill so players clearly see the clock is paused during feedback
        Surface(
            color = NeonBgDark.copy(alpha = 0.55f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        ) {
            Text(
                text = "⏸  ${formatTimer(frozenSeconds)}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .scale(popScale.value)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 76.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = word,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (waitingForNeutral) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = NeonBgDark.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(R.string.game_return_neutral),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                    )
                }
                TiltHorizonGauge(
                    tiltDeg = tiltDeg,
                    isAligned = isAligned
                )
            }
        }
    }
}

private data class ActiveCardSnapshot(
    val index: Int,
    val word: String,
    val hint: String?,
    val deckTitle: String,
    val deckIcon: String,
    val challenge: app.headflip.domain.model.ChallengeModifier?
)

private fun formatTimer(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "%d:%02d".format(mins, secs) else "%02d".format(secs)
}

private fun computeWordFontSize(word: String): TextUnit {
    val len = word.length
    return when {
        len <= 10 -> 66.sp
        len <= 16 -> 56.sp
        len <= 24 -> 46.sp
        len <= 34 -> 38.sp
        else -> 32.sp
    }
}
