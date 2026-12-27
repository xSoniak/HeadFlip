package app.headflip.ui.result

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.headflip.R
import app.headflip.domain.model.RoundSummary
import app.headflip.domain.model.WordOutcome
import app.headflip.ui.components.AccuracyRing
import app.headflip.ui.components.NeonPartyButton
import app.headflip.ui.components.PartyClubBackground
import app.headflip.ui.theme.NeonAmber
import app.headflip.ui.theme.NeonBgDark
import app.headflip.ui.theme.NeonBorderSubtle
import app.headflip.ui.theme.NeonCyan
import app.headflip.ui.theme.NeonEmerald
import app.headflip.ui.theme.NeonLime
import app.headflip.ui.theme.NeonMagenta
import app.headflip.ui.theme.NeonRed
import app.headflip.ui.theme.NeonSurface
import app.headflip.ui.theme.NeonViolet
import app.headflip.ui.theme.TextPrimary
import app.headflip.ui.theme.TextSecondary
import app.headflip.ui.theme.palette
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val isCircle: Boolean,
    val color: Color
)

private enum class SummaryFilter {
    ALL,
    CORRECT,
    PASS
}

@Composable
fun RoundSummaryScreen(
    summary: RoundSummary?,
    onPlayAgain: (deckIds: List<String>) -> Unit,
    onBackToDecks: () -> Unit
) {
    if (summary == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeonBgDark),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = onBackToDecks) {
                Text(stringResource(R.string.summary_back_decks))
            }
        }
        return
    }

    // Live referee adjustment state — players can tap any played word to flip Got it <-> Pass
    var liveSummary by remember(summary) { mutableStateOf(summary) }
    var filter by remember(summary) { mutableStateOf(SummaryFilter.ALL) }

    val palette = liveSummary.deckTheme.palette()
    val animatedScore by animateIntAsState(
        targetValue = liveSummary.correctCount,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "scoreCount"
    )
    val animatedAccuracy by animateFloatAsState(
        targetValue = liveSummary.accuracyPercent / 100f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "accuracyRing"
    )
    val medallionScale = remember { Animatable(0.4f) }

    LaunchedEffect(summary) {
        medallionScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "medallionPulse")
    val medallionBreath by pulseTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "medallionBreath"
    )

    Box(modifier = Modifier.fillMaxSize().background(NeonBgDark)) {
        PartyClubBackground(
            primaryColor = palette.start,
            secondaryColor = palette.end,
            tertiaryColor = NeonAmber,
            energyMultiplier = 1.4f
        )

        if (liveSummary.correctCount > 0) {
            NeonConfettiOverlay(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.summary_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    brush = Brush.linearGradient(listOf(NeonCyan, NeonMagenta, NeonAmber))
                ),
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${liveSummary.deckIcon}  ${liveSummary.deckTitle}",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary
            )

            Spacer(Modifier.height(14.dp))

            // Animated Score Medallion wrapped with live Accuracy Ring
            Box(
                modifier = Modifier
                    .size(146.dp)
                    .scale(medallionScale.value * medallionBreath),
                contentAlignment = Alignment.Center
            ) {
                AccuracyRing(
                    progress = animatedAccuracy,
                    startColor = palette.start,
                    endColor = palette.end,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(NeonSurface.copy(alpha = 0.94f))
                        .background(palette.cardGradient())
                        .border(1.5.dp, palette.borderGradient(), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = animatedScore.toString(),
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            lineHeight = 56.sp
                        )
                        Text(
                            text = stringResource(R.string.summary_score_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accent,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            val rankRes = when {
                liveSummary.correctCount >= 10 -> R.string.summary_rank_legend
                liveSummary.correctCount >= 6 -> R.string.summary_rank_fire
                liveSummary.correctCount >= 3 -> R.string.summary_rank_great
                else -> R.string.summary_rank_fun
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = NeonAmber.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, NeonAmber)
                ) {
                    Text(
                        text = stringResource(rankRes),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = NeonAmber,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                if (liveSummary.bestStreak >= 2) {
                    Surface(
                        color = NeonMagenta.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, NeonMagenta)
                    ) {
                        Text(
                            text = stringResource(R.string.summary_streak_best, liveSummary.bestStreak),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                            color = NeonMagenta,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (liveSummary.playedWords.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))

                // Interactive Filter Tabs (All / Got it / Pass)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryFilterTab(
                        text = stringResource(R.string.summary_filter_all, liveSummary.playedWords.size),
                        selected = filter == SummaryFilter.ALL,
                        accent = NeonCyan,
                        onClick = { filter = SummaryFilter.ALL },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryFilterTab(
                        text = stringResource(R.string.summary_filter_correct, liveSummary.correctCount),
                        selected = filter == SummaryFilter.CORRECT,
                        accent = NeonLime,
                        onClick = { filter = SummaryFilter.CORRECT },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryFilterTab(
                        text = stringResource(R.string.summary_filter_pass, liveSummary.passCount),
                        selected = filter == SummaryFilter.PASS,
                        accent = NeonRed,
                        onClick = { filter = SummaryFilter.PASS },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${stringResource(R.string.summary_accuracy, liveSummary.accuracyPercent)} • ${stringResource(R.string.summary_referee_hint)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(10.dp))

            // Played Words List (staggered entrance + tap-to-flip referee adjustment)
            Surface(
                color = NeonSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, NeonBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val indexedItems = liveSummary.playedWords.mapIndexed { idx, item -> idx to item }
                val visibleItems = when (filter) {
                    SummaryFilter.ALL -> indexedItems
                    SummaryFilter.CORRECT -> indexedItems.filter { it.second.outcome == WordOutcome.CORRECT }
                    SummaryFilter.PASS -> indexedItems.filter { it.second.outcome == WordOutcome.PASS }
                }

                if (visibleItems.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.summary_no_words),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(visibleItems, key = { _, pair -> pair.first }) { displayIndex, (origIndex, item) ->
                            val appear = remember(origIndex) { Animatable(0f) }
                            LaunchedEffect(origIndex) {
                                delay((displayIndex * 45L).coerceAtMost(420L))
                                appear.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                )
                            }

                            val isCorrect = item.outcome == WordOutcome.CORRECT
                            val accent = if (isCorrect) NeonEmerald else NeonRed
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(appear.value.coerceIn(0f, 1f))
                                    .scale(0.92f + 0.08f * appear.value)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.14f))
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        val updated = liveSummary.playedWords.toMutableList()
                                        val flipped = if (isCorrect) WordOutcome.PASS else WordOutcome.CORRECT
                                        updated[origIndex] = item.copy(outcome = flipped)
                                        liveSummary = liveSummary.copy(playedWords = updated)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Rounded.Check else Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.word,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    if (!item.deckTitle.isNullOrBlank()) {
                                        Text(
                                            text = "${item.deckIcon.orEmpty()} ${item.deckTitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                if (item.challenge != null) {
                                    Text(text = item.challenge.icon, fontSize = 19.sp)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = TextSecondary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToDecks,
                    border = BorderStroke(1.2.dp, NeonBorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.summary_back_decks), fontWeight = FontWeight.Bold)
                }

                NeonPartyButton(
                    onClick = { onPlayAgain(liveSummary.deckIds) },
                    gradientColors = if (liveSummary.isPartyMix) {
                        listOf(NeonCyan, NeonMagenta, NeonAmber)
                    } else {
                        listOf(palette.start, palette.end)
                    },
                    shape = RoundedCornerShape(16.dp),
                    height = 54.dp,
                    modifier = Modifier.weight(1.3f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, tint = NeonBgDark)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.summary_play_again),
                            fontWeight = FontWeight.Black,
                            color = NeonBgDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryFilterTab(
    text: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.22f) else NeonSurface.copy(alpha = 0.78f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) accent else NeonBorderSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (selected) accent else TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun NeonConfettiOverlay(modifier: Modifier = Modifier) {
    val confettiColors = remember {
        listOf(NeonCyan, NeonMagenta, NeonLime, NeonAmber, NeonViolet, NeonRed)
    }
    val particles = remember {
        val rng = Random(42)
        List(52) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                startY = rng.nextFloat(),
                speed = 0.45f + rng.nextFloat() * 0.85f,
                sizeDp = 6f + rng.nextFloat() * 7f,
                rotationSpeed = 120f + rng.nextFloat() * 280f,
                isCircle = it % 4 == 0,
                color = confettiColors[it % confettiColors.size]
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiFall"
    )

    Canvas(modifier = modifier) {
        for (p in particles) {
            val yFraction = (p.startY + progress * p.speed) % 1.15f - 0.08f
            val x = p.xFraction * size.width
            val y = yFraction * size.height
            val px = p.sizeDp.dp.toPx()
            if (p.isCircle) {
                drawCircle(
                    color = p.color.copy(alpha = 0.65f),
                    radius = px * 0.42f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = progress * p.rotationSpeed, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = 0.65f),
                        topLeft = Offset(x - px / 2f, y - px / 4f),
                        size = Size(px, px * 0.55f)
                    )
                }
            }
        }
    }
}
