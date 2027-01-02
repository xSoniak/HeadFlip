package app.headflip.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.headflip.AppContainer
import app.headflip.LocaleHelper
import app.headflip.audio.SoundEffect
import app.headflip.domain.DeckWordPool
import app.headflip.domain.TiltEvent
import app.headflip.domain.model.ChallengeModifier
import app.headflip.domain.model.GameSettings
import app.headflip.domain.model.NeonTheme
import app.headflip.domain.model.PlayedWord
import app.headflip.domain.model.RoundSummary
import app.headflip.domain.model.WordOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GamePhase {
    WAITING_FOR_FOREHEAD,
    COUNTDOWN,
    PLAYING,
    FEEDBACK_CORRECT,
    FEEDBACK_PASS,
    FINISHED
}

data class GameUiState(
    val phase: GamePhase = GamePhase.WAITING_FOR_FOREHEAD,
    val isPartyMix: Boolean = false,
    val selectedDeckCount: Int = 1,
    val deckTitle: String = "",
    val deckIcon: String = "🎉",
    val deckTheme: NeonTheme = NeonTheme.NEON_VIOLET,
    val currentWord: String = "",
    val currentHint: String? = null,
    val currentWordIndex: Int = 0,
    val currentWordDeckTitle: String = "",
    val currentWordDeckIcon: String = "🎉",
    val currentChallenge: ChallengeModifier? = null,
    val countdownValue: Int = 3,
    val remainingMs: Long = 60_000L,
    val totalDurationMs: Long = 60_000L,
    val score: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val touchControlsVisible: Boolean = false,
    val hintsEnabled: Boolean = true,
    val hasTiltSensor: Boolean = true,
    val isForeheadAligned: Boolean = false,
    val isNeutral: Boolean = true,
    val waitingForNeutralToContinue: Boolean = false,
    val foreheadLockProgress: Float = 0f,
    val tiltDeg: Float = 0f,
    val poolReshuffledNotice: Boolean = false,
    val isPaused: Boolean = false,
    val isPausedForExitDialog: Boolean = false
)

class GameViewModel(
    private val container: AppContainer,
    private val requestedDeckIds: List<String>
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var activePools: List<DeckWordPool> = emptyList()
    private var resolvedDeckIds: List<String> = emptyList()
    private var settings: GameSettings = GameSettings()
    private var wordLang: String = "en"
    private var uiLang: String = "en"
    private val playedWords = mutableListOf<PlayedWord>()

    private var currentRawHint: String? = null
    private var waitingForNeutralAfterTilt: Boolean = false
    private var minFeedbackElapsed: Boolean = false
    private var sensorJob: Job? = null
    private var countdownJob: Job? = null
    private var timerJob: Job? = null
    private var feedbackJob: Job? = null
    private var foreheadSteadySinceMs: Long? = null
    private var lastWarningSecond: Int = -1

    init {
        viewModelScope.launch {
            if (container.deckRepository.decks.value.isEmpty()) {
                container.deckRepository.loadAll()
            }
            settings = container.settingsRepository.settingsFlow.first()
            uiLang = LocaleHelper.resolveLanguageCode(settings.uiLanguage)
            wordLang = LocaleHelper.resolveLanguageCode(settings.wordLanguage)

            val decks = requestedDeckIds
                .mapNotNull { container.deckRepository.getDeckById(it) }
                .ifEmpty { listOfNotNull(container.deckRepository.decks.value.firstOrNull()) }

            resolvedDeckIds = decks.map { it.id }
            activePools = decks.map { deck ->
                val effectiveLang = if (deck.onlyForLanguages.isNotEmpty()) deck.onlyForLanguages.first() else wordLang
                DeckWordPool(
                    deckId = deck.id,
                    deckTitle = deck.localizedTitle(uiLang),
                    deckIcon = deck.icon,
                    deckTheme = deck.theme,
                    words = deck.wordsForLanguage(effectiveLang),
                    hints = deck.hintsForLanguage(effectiveLang),
                    langCode = effectiveLang
                )
            }

            val isMix = decks.size > 1
            val firstDeck = decks.firstOrNull()
            val headerTitle = if (isMix) {
                if (uiLang == "pl") "Imprezowy Mix (${decks.size})" else "Party Mix (${decks.size})"
            } else {
                firstDeck?.localizedTitle(uiLang) ?: ""
            }
            val hasSensor = container.tiltController.hasTiltSensor
            val totalMs = settings.roundDurationSec * 1000L

            _uiState.value = GameUiState(
                phase = GamePhase.WAITING_FOR_FOREHEAD,
                isPartyMix = isMix,
                selectedDeckCount = decks.size,
                deckTitle = headerTitle,
                deckIcon = if (isMix) "🪩" else firstDeck?.icon ?: "🎉",
                deckTheme = firstDeck?.theme ?: NeonTheme.NEON_VIOLET,
                remainingMs = totalMs,
                totalDurationMs = totalMs,
                touchControlsVisible = settings.touchControlsEnabled || !hasSensor,
                hintsEnabled = settings.showHintsEnabled,
                hasTiltSensor = hasSensor
            )

            startSensorObservation()
        }
    }

    private fun startSensorObservation() {
        sensorJob?.cancel()
        if (!container.tiltController.hasTiltSensor) return

        sensorJob = viewModelScope.launch {
            container.tiltController.observeTilt(requireNeutralFirst = false).collect { sample ->
                val state = _uiState.value
                if (state.isPausedForExitDialog || state.isPaused) return@collect

                when (state.phase) {
                    GamePhase.WAITING_FOR_FOREHEAD -> {
                        if (sample.isForeheadReady) {
                            val now = System.currentTimeMillis()
                            val start = foreheadSteadySinceMs ?: now.also { foreheadSteadySinceMs = it }
                            val progress = ((now - start).toFloat() / 750f).coerceIn(0f, 1f)
                            _uiState.update {
                                it.copy(
                                    isForeheadAligned = true,
                                    isNeutral = sample.isNeutral,
                                    foreheadLockProgress = progress,
                                    tiltDeg = sample.tiltDeg
                                )
                            }
                            if (now - start >= 750L) {
                                foreheadSteadySinceMs = null
                                startCountdown()
                            }
                        } else {
                            foreheadSteadySinceMs = null
                            _uiState.update {
                                it.copy(
                                    isForeheadAligned = false,
                                    isNeutral = sample.isNeutral,
                                    foreheadLockProgress = 0f,
                                    tiltDeg = sample.tiltDeg
                                )
                            }
                        }
                    }

                    GamePhase.PLAYING -> {
                        _uiState.update {
                            it.copy(
                                isForeheadAligned = sample.isForeheadReady,
                                isNeutral = sample.isNeutral,
                                tiltDeg = sample.tiltDeg
                            )
                        }
                        when (sample.event) {
                            TiltEvent.CORRECT -> registerOutcome(WordOutcome.CORRECT, fromTilt = true)
                            TiltEvent.PASS -> registerOutcome(WordOutcome.PASS, fromTilt = true)
                            null -> Unit
                        }
                    }

                    GamePhase.FEEDBACK_CORRECT, GamePhase.FEEDBACK_PASS -> {
                        _uiState.update {
                            it.copy(
                                isForeheadAligned = sample.isForeheadReady,
                                isNeutral = sample.isNeutral,
                                tiltDeg = sample.tiltDeg
                            )
                        }
                        if (waitingForNeutralAfterTilt && minFeedbackElapsed && sample.isNeutral) {
                            advanceAfterFeedback()
                        }
                    }

                    else -> {
                        _uiState.update {
                            it.copy(
                                isForeheadAligned = sample.isForeheadReady,
                                isNeutral = sample.isNeutral,
                                tiltDeg = sample.tiltDeg
                            )
                        }
                    }
                }
            }
        }
    }

    fun startNowManually() {
        if (_uiState.value.phase == GamePhase.WAITING_FOR_FOREHEAD) {
            startCountdown()
        }
    }

    fun onManualOutcome(outcome: WordOutcome) {
        val state = _uiState.value
        if (state.phase == GamePhase.PLAYING && !state.isPaused && !state.isPausedForExitDialog) {
            registerOutcome(outcome, fromTilt = false)
        }
    }

    fun setPaused(paused: Boolean) {
        if (_uiState.value.phase != GamePhase.PLAYING) return
        container.soundEffectsEngine.play(
            if (paused) SoundEffect.POP_DESELECT else SoundEffect.POP_SELECT,
            settings.soundEnabled
        )
        _uiState.update { it.copy(isPaused = paused) }
    }

    fun toggleHintsInGame() {
        val next = !_uiState.value.hintsEnabled
        settings = settings.copy(showHintsEnabled = next)
        _uiState.update {
            it.copy(
                hintsEnabled = next,
                currentHint = if (next) currentRawHint else null
            )
        }
        viewModelScope.launch {
            container.settingsRepository.setShowHintsEnabled(next)
        }
    }

    fun replaceWordAndResume() {
        if (_uiState.value.phase != GamePhase.PLAYING) return
        drawNextCard()
        _uiState.update { it.copy(isPaused = false) }
    }

    fun setExitDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isPausedForExitDialog = visible) }
    }

    private fun startCountdown() {
        if (countdownJob?.isActive == true) return
        countdownJob = viewModelScope.launch {
            _uiState.update { it.copy(phase = GamePhase.COUNTDOWN, countdownValue = 3) }
            for (count in 3 downTo 1) {
                _uiState.update { it.copy(countdownValue = count) }
                container.soundEffectsEngine.play(SoundEffect.COUNTDOWN_TICK, settings.soundEnabled)
                container.hapticsEngine.vibrateTick(settings.vibrationEnabled)
                delay(850L)
            }
            container.soundEffectsEngine.play(SoundEffect.COUNTDOWN_GO, settings.soundEnabled)
            beginActiveRound()
        }
    }

    private fun beginActiveRound() {
        playedWords.clear()
        lastWarningSecond = -1
        drawNextCard()
        _uiState.update { it.copy(phase = GamePhase.PLAYING) }
        startRoundTimer()
    }

    private fun startRoundTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val tickMs = 50L
            while (true) {
                delay(tickMs)
                val state = _uiState.value
                if (state.phase == GamePhase.FINISHED) break
                if (state.isPausedForExitDialog || state.isPaused) continue
                // Timer only runs while actively guessing — frozen on Got It! / Pass! screens
                if (state.phase != GamePhase.PLAYING) continue

                val nextRemaining = (state.remainingMs - tickMs).coerceAtLeast(0L)
                _uiState.update { it.copy(remainingMs = nextRemaining) }

                val remainingSeconds = ((nextRemaining + 999L) / 1000L).toInt()
                if (remainingSeconds in 1..5 && remainingSeconds != lastWarningSecond) {
                    lastWarningSecond = remainingSeconds
                    container.soundEffectsEngine.play(SoundEffect.WARNING_TICK, settings.soundEnabled)
                    container.hapticsEngine.vibrateTick(settings.vibrationEnabled)
                }

                if (nextRemaining <= 0L) {
                    finishRound()
                    break
                }
            }
        }
    }

    private fun registerOutcome(outcome: WordOutcome, fromTilt: Boolean) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING || state.currentWord.isBlank()) return

        playedWords.add(
            PlayedWord(
                word = state.currentWord,
                outcome = outcome,
                challenge = state.currentChallenge,
                deckIcon = if (state.isPartyMix) state.currentWordDeckIcon else null,
                deckTitle = if (state.isPartyMix) state.currentWordDeckTitle else null
            )
        )

        val newScore = if (outcome == WordOutcome.CORRECT) state.score + 1 else state.score
        val newStreak = if (outcome == WordOutcome.CORRECT) state.currentStreak + 1 else 0
        val newBestStreak = maxOf(state.bestStreak, newStreak)
        val feedbackPhase = if (outcome == WordOutcome.CORRECT) {
            container.soundEffectsEngine.play(SoundEffect.CORRECT, settings.soundEnabled)
            container.hapticsEngine.vibrateCorrect(settings.vibrationEnabled)
            GamePhase.FEEDBACK_CORRECT
        } else {
            container.soundEffectsEngine.play(SoundEffect.PASS, settings.soundEnabled)
            container.hapticsEngine.vibratePass(settings.vibrationEnabled)
            GamePhase.FEEDBACK_PASS
        }

        waitingForNeutralAfterTilt = fromTilt
        minFeedbackElapsed = false

        _uiState.update {
            it.copy(
                phase = feedbackPhase,
                score = newScore,
                currentStreak = newStreak,
                bestStreak = newBestStreak,
                waitingForNeutralToContinue = fromTilt,
                poolReshuffledNotice = false
            )
        }

        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            delay(550L)
            if (_uiState.value.phase == GamePhase.FINISHED) return@launch
            minFeedbackElapsed = true
            // Touch play continues automatically; tilt play waits until phone returns upright
            if (!waitingForNeutralAfterTilt || _uiState.value.isNeutral) {
                advanceAfterFeedback()
            }
        }
    }

    private fun advanceAfterFeedback() {
        val phase = _uiState.value.phase
        if (phase != GamePhase.FEEDBACK_CORRECT && phase != GamePhase.FEEDBACK_PASS) return
        waitingForNeutralAfterTilt = false
        minFeedbackElapsed = false
        drawNextCard()
        _uiState.update {
            it.copy(
                phase = GamePhase.PLAYING,
                waitingForNeutralToContinue = false
            )
        }
    }

    private fun drawNextCard() {
        if (activePools.isEmpty()) return
        val drawn = container.sessionWordTracker.drawNextFromPools(activePools, wordLang) ?: return
        val challenge = if (settings.challengeModeEnabled) {
            ChallengeModifier.random(previous = _uiState.value.currentChallenge)
        } else {
            null
        }
        currentRawHint = drawn.hint
        _uiState.update {
            it.copy(
                currentWord = drawn.word,
                currentHint = if (it.hintsEnabled) drawn.hint else null,
                currentWordIndex = it.currentWordIndex + 1,
                currentWordDeckTitle = drawn.deckTitle,
                currentWordDeckIcon = drawn.deckIcon,
                deckTheme = drawn.deckTheme,
                currentChallenge = challenge,
                poolReshuffledNotice = drawn.poolWasReset
            )
        }
    }

    private fun finishRound() {
        sensorJob?.cancel()
        feedbackJob?.cancel()
        container.soundEffectsEngine.play(SoundEffect.TIME_UP, settings.soundEnabled)
        container.hapticsEngine.vibrateTimeUp(settings.vibrationEnabled)

        val state = _uiState.value
        container.lastRoundSummary = RoundSummary(
            deckIds = resolvedDeckIds,
            deckTitle = state.deckTitle,
            deckIcon = state.deckIcon,
            deckTheme = state.deckTheme,
            playedWords = playedWords.toList(),
            durationSec = settings.roundDurationSec,
            challengeMode = settings.challengeModeEnabled,
            isPartyMix = state.isPartyMix
        )

        _uiState.update { it.copy(phase = GamePhase.FINISHED) }
    }

    override fun onCleared() {
        sensorJob?.cancel()
        countdownJob?.cancel()
        timerJob?.cancel()
        feedbackJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val container: AppContainer,
        private val deckIds: List<String>
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GameViewModel(container, deckIds) as T
    }
}
