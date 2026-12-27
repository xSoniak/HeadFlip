package app.headflip.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.headflip.AppContainer
import app.headflip.LocaleHelper
import app.headflip.domain.DeckParseResult
import app.headflip.domain.model.Deck
import app.headflip.domain.model.GameSettings
import app.headflip.domain.model.LanguageOption
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<GameSettings> = container.settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameSettings()
    )

    val customDecks: StateFlow<List<Deck>> = container.deckRepository.decks
        .map { decks -> decks.filter { !it.isBuiltIn } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        reloadDecks()
    }

    fun reloadDecks() {
        viewModelScope.launch {
            container.deckRepository.loadAll()
        }
    }

    fun resolvedUiLang(): String = LocaleHelper.resolveLanguageCode(settings.value.uiLanguage)

    fun resolvedWordLang(): String = LocaleHelper.resolveLanguageCode(settings.value.wordLanguage)

    fun importDeckJson(rawJson: String, onResult: (DeckParseResult) -> Unit) {
        viewModelScope.launch {
            val result = container.deckRepository.importDeckJson(rawJson)
            onResult(result)
        }
    }

    fun exportDeckJson(deck: Deck): String = container.deckRepository.exportDeckJson(deck)

    fun setRoundDuration(seconds: Int) {
        viewModelScope.launch { container.settingsRepository.setRoundDuration(seconds) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setSoundEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setVibrationEnabled(enabled) }
    }

    fun setTouchControlsEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setTouchControlsEnabled(enabled) }
    }

    fun setShowHintsEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setShowHintsEnabled(enabled) }
    }

    fun setChallengeModeEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setChallengeModeEnabled(enabled) }
    }

    fun setShowAdultDecks(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setShowAdultDecks(enabled) }
    }

    fun setUiLanguage(option: LanguageOption) {
        viewModelScope.launch {
            container.settingsRepository.setUiLanguage(option)
            LocaleHelper.applyUiLanguage(option)
        }
    }

    fun setWordLanguage(option: LanguageOption) {
        viewModelScope.launch { container.settingsRepository.setWordLanguage(option) }
    }

    fun resetSessionWords() {
        container.sessionWordTracker.resetAll()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(container) as T
    }
}
