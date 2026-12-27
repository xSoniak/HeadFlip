package app.headflip.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.headflip.AppContainer
import app.headflip.LocaleHelper
import app.headflip.audio.SoundEffect
import app.headflip.domain.DeckParseResult
import app.headflip.domain.model.Deck
import app.headflip.domain.model.GameSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DeckFilter {
    ALL,
    HYPE,
    CLASSIC,
    ADULT_18
}

data class DeckCardUiModel(
    val deck: Deck,
    val title: String,
    val description: String,
    val totalWords: Int,
    val remainingWords: Int
)

data class HomeUiState(
    val builtInDecks: List<DeckCardUiModel> = emptyList(),
    val adultDecks: List<DeckCardUiModel> = emptyList(),
    val customDecks: List<DeckCardUiModel> = emptyList(),
    val allAvailableDecks: List<DeckCardUiModel> = emptyList(),
    val selectedDeckIds: Set<String> = emptySet(),
    val activeFilter: DeckFilter = DeckFilter.ALL,
    val settings: GameSettings = GameSettings(),
    val resolvedUiLang: String = "en",
    val resolvedWordLang: String = "en",
    val isLoading: Boolean = true
) {
    val selectedDecks: List<DeckCardUiModel>
        get() = allAvailableDecks.filter { it.deck.id in selectedDeckIds }
    val selectedTotalWords: Int
        get() = selectedDecks.sumOf { it.totalWords }
    val allAdultSelected: Boolean
        get() = adultDecks.isNotEmpty() && adultDecks.all { it.deck.id in selectedDeckIds }
}

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val refreshTick = MutableStateFlow(0)
    private val selectedIds = MutableStateFlow<Set<String>>(emptySet())
    private val filterFlow = MutableStateFlow(DeckFilter.ALL)

    val uiState: StateFlow<HomeUiState> = combine(
        container.deckRepository.decks,
        container.settingsRepository.settingsFlow,
        selectedIds,
        filterFlow,
        refreshTick
    ) { decks, settings, currentSelected, filter, _ ->
        val uiLang = LocaleHelper.resolveLanguageCode(settings.uiLanguage)
        val wordLang = LocaleHelper.resolveLanguageCode(settings.wordLanguage)
        val visibleForLang = decks.filter { it.isVisibleFor(uiLang, settings.showAdultDecks) }
        val visibleIds = visibleForLang.map { it.id }.toSet()

        fun Deck.toCard(): DeckCardUiModel {
            val effectiveWordLang = if (onlyForLanguages.isNotEmpty()) onlyForLanguages.first() else wordLang
            val words = wordsForLanguage(effectiveWordLang)
            val remaining = container.sessionWordTracker.remainingCount(id, effectiveWordLang, words)
            return DeckCardUiModel(
                deck = this,
                title = localizedTitle(uiLang),
                description = localizedDescription(uiLang),
                totalWords = words.size,
                remainingWords = remaining
            )
        }

        val effectiveFilter = if (filter == DeckFilter.ADULT_18 && !settings.showAdultDecks) {
            DeckFilter.ALL
        } else {
            filter
        }

        val allCards = visibleForLang.map { it.toCard() }
        val hypeDeckIds = setOf(
            "poland_only",
            "popculture_memes",
            "brands_logos",
            "games_tech",
            "retro_90s",
            "movies_series",
            "music",
            "emotions_vibes",
            "school_campus",
            "celebrities"
        )
        val filteredBuiltIn = allCards.filter { card ->
            card.deck.isBuiltIn && !card.deck.isAdult && when (effectiveFilter) {
                DeckFilter.ALL -> true
                DeckFilter.HYPE -> card.deck.id in hypeDeckIds
                DeckFilter.CLASSIC -> card.deck.id !in hypeDeckIds || card.deck.id in setOf(
                    "movies_series",
                    "music",
                    "poland_only",
                    "brands_logos",
                    "emotions_vibes"
                )
                DeckFilter.ADULT_18 -> false
            }
        }
        val visibleAdultCards = if (settings.showAdultDecks &&
            (effectiveFilter == DeckFilter.ALL || effectiveFilter == DeckFilter.ADULT_18)
        ) {
            allCards.filter { it.deck.isAdult }
        } else {
            emptyList()
        }
        val customCards = if (effectiveFilter == DeckFilter.ADULT_18) {
            emptyList()
        } else {
            allCards.filter { !it.deck.isBuiltIn && !it.deck.isAdult }
        }

        HomeUiState(
            builtInDecks = filteredBuiltIn,
            adultDecks = visibleAdultCards,
            customDecks = customCards,
            allAvailableDecks = allCards,
            selectedDeckIds = currentSelected.intersect(visibleIds),
            activeFilter = effectiveFilter,
            settings = settings,
            resolvedUiLang = uiLang,
            resolvedWordLang = wordLang,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    init {
        reloadDecks()
    }

    fun reloadDecks() {
        viewModelScope.launch {
            container.deckRepository.loadAll()
            refreshTick.value += 1
        }
    }

    fun setFilter(filter: DeckFilter) {
        val settings = uiState.value.settings
        filterFlow.value = filter
        container.soundEffectsEngine.play(SoundEffect.POP_SELECT, settings.soundEnabled)
        container.hapticsEngine.vibrateTap(settings.vibrationEnabled)
    }

    fun toggleDeckSelection(deckId: String) {
        val settings = uiState.value.settings
        val willSelect = deckId !in selectedIds.value
        selectedIds.update { current ->
            if (deckId in current) current - deckId else current + deckId
        }
        container.soundEffectsEngine.play(
            if (willSelect) SoundEffect.POP_SELECT else SoundEffect.POP_DESELECT,
            settings.soundEnabled
        )
        container.hapticsEngine.vibrateTap(settings.vibrationEnabled)
    }

    fun surpriseMix() {
        val state = uiState.value
        val candidates = when (state.activeFilter) {
            DeckFilter.ADULT_18 -> state.adultDecks.map { it.deck.id }
            else -> (state.builtInDecks + state.customDecks).map { it.deck.id }
        }.distinct()
        if (candidates.isEmpty()) return
        val pickCount = minOf(3, candidates.size)
        val picked = candidates.shuffled().take(pickCount).toSet()
        selectedIds.value = picked
        container.soundEffectsEngine.play(SoundEffect.SURPRISE_SHUFFLE, state.settings.soundEnabled)
        container.hapticsEngine.vibrateCorrect(state.settings.vibrationEnabled)
    }

    fun selectAllVisible() {
        val state = uiState.value
        val allIds = when (state.activeFilter) {
            DeckFilter.ADULT_18 -> state.adultDecks.map { it.deck.id }.toSet()
            else -> (state.builtInDecks + state.customDecks).map { it.deck.id }.toSet()
        }
        selectedIds.value = allIds
        container.soundEffectsEngine.play(SoundEffect.POP_SELECT, state.settings.soundEnabled)
        container.hapticsEngine.vibrateTap(state.settings.vibrationEnabled)
    }

    fun toggleSelectAllAdult() {
        val state = uiState.value
        val adultIds = state.adultDecks.map { it.deck.id }.toSet()
        if (adultIds.isEmpty()) return
        val shouldClear = state.allAdultSelected
        selectedIds.update { current ->
            if (shouldClear) current - adultIds else current + adultIds
        }
        container.soundEffectsEngine.play(
            if (shouldClear) SoundEffect.POP_DESELECT else SoundEffect.POP_SELECT,
            state.settings.soundEnabled
        )
        container.hapticsEngine.vibrateTap(state.settings.vibrationEnabled)
    }

    fun clearSelection() {
        val state = uiState.value
        selectedIds.value = emptySet()
        container.soundEffectsEngine.play(SoundEffect.POP_DESELECT, state.settings.soundEnabled)
        container.hapticsEngine.vibrateTap(state.settings.vibrationEnabled)
    }

    fun toggleChallengeMode(enabled: Boolean) {
        val settings = uiState.value.settings
        container.soundEffectsEngine.play(
            if (enabled) SoundEffect.POP_SELECT else SoundEffect.POP_DESELECT,
            settings.soundEnabled
        )
        container.hapticsEngine.vibrateTap(settings.vibrationEnabled)
        viewModelScope.launch {
            container.settingsRepository.setChallengeModeEnabled(enabled)
        }
    }

    fun setRoundDuration(seconds: Int) {
        viewModelScope.launch {
            container.settingsRepository.setRoundDuration(seconds)
        }
    }

    fun cycleRoundDuration() {
        val settings = uiState.value.settings
        val allowed = GameSettings.ALLOWED_DURATIONS
        val idx = allowed.indexOf(settings.roundDurationSec)
        val next = allowed[(idx + 1) % allowed.size]
        container.soundEffectsEngine.play(SoundEffect.POP_SELECT, settings.soundEnabled)
        container.hapticsEngine.vibrateTap(settings.vibrationEnabled)
        viewModelScope.launch {
            container.settingsRepository.setRoundDuration(next)
        }
    }

    fun setTouchControls(enabled: Boolean) {
        val settings = uiState.value.settings
        container.soundEffectsEngine.play(
            if (enabled) SoundEffect.POP_SELECT else SoundEffect.POP_DESELECT,
            settings.soundEnabled
        )
        container.hapticsEngine.vibrateTap(settings.vibrationEnabled)
        viewModelScope.launch {
            container.settingsRepository.setTouchControlsEnabled(enabled)
        }
    }

    fun setShowHints(enabled: Boolean) {
        val settings = uiState.value.settings
        container.soundEffectsEngine.play(
            if (enabled) SoundEffect.POP_SELECT else SoundEffect.POP_DESELECT,
            settings.soundEnabled
        )
        container.hapticsEngine.vibrateTap(settings.vibrationEnabled)
        viewModelScope.launch {
            container.settingsRepository.setShowHintsEnabled(enabled)
        }
    }

    fun importDeckJson(rawJson: String, onResult: (DeckParseResult) -> Unit) {
        viewModelScope.launch {
            val result = container.deckRepository.importDeckJson(rawJson)
            refreshTick.value += 1
            onResult(result)
        }
    }

    fun exportDeckJson(deck: Deck): String = container.deckRepository.exportDeckJson(deck)

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(container) as T
    }
}
