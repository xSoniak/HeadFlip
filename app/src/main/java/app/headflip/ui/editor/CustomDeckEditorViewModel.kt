package app.headflip.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.headflip.AppContainer
import app.headflip.LocaleHelper
import app.headflip.domain.DeckJsonCodec
import app.headflip.domain.model.Deck
import app.headflip.domain.model.NeonTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorUiState(
    val deckId: String? = null,
    val isEditing: Boolean = false,
    val title: String = "",
    val description: String = "",
    val icon: String = "🎉",
    val theme: NeonTheme = NeonTheme.NEON_PINK,
    val isAdult: Boolean = false,
    val words: List<String> = emptyList(),
    val wordInput: String = "",
    val errorKey: EditorError? = null
)

enum class EditorError {
    MISSING_NAME,
    TOO_FEW_WORDS
}

class CustomDeckEditorViewModel(
    private val container: AppContainer,
    editingDeckId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private var activeLangCode: String = "en"

    init {
        viewModelScope.launch {
            if (container.deckRepository.decks.value.isEmpty()) {
                container.deckRepository.loadAll()
            }
            val settings = container.settingsRepository.settingsFlow.first()
            activeLangCode = LocaleHelper.resolveLanguageCode(settings.wordLanguage)

            if (!editingDeckId.isNullOrBlank()) {
                val deck = container.deckRepository.getDeckById(editingDeckId)
                if (deck != null && !deck.isBuiltIn) {
                    _uiState.value = EditorUiState(
                        deckId = deck.id,
                        isEditing = true,
                        title = deck.localizedTitle(activeLangCode),
                        description = deck.localizedDescription(activeLangCode),
                        icon = deck.icon,
                        theme = deck.theme,
                        isAdult = deck.isAdult,
                        words = deck.wordsForLanguage(activeLangCode)
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) {
        _uiState.update { it.copy(title = value, errorKey = null) }
    }

    fun updateDescription(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun updateIcon(emoji: String) {
        _uiState.update { it.copy(icon = emoji) }
    }

    fun updateTheme(theme: NeonTheme) {
        _uiState.update { it.copy(theme = theme) }
    }

    fun updateAdult(isAdult: Boolean) {
        _uiState.update { it.copy(isAdult = isAdult) }
    }

    fun updateWordInput(value: String) {
        _uiState.update { it.copy(wordInput = value) }
    }

    fun addWordsFromInput() {
        val raw = _uiState.value.wordInput
        if (raw.isBlank()) return
        val newWords = raw
            .split('\n', '\r', ';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (newWords.isEmpty()) return

        _uiState.update { state ->
            val combined = (state.words + newWords).distinctBy { it.lowercase() }
            state.copy(words = combined, wordInput = "", errorKey = null)
        }
    }

    fun removeWord(word: String) {
        _uiState.update { state ->
            state.copy(words = state.words.filterNot { it == word })
        }
    }

    fun buildCurrentDeckOrNull(): Deck? {
        val state = _uiState.value
        val trimmedTitle = state.title.trim()
        if (trimmedTitle.isEmpty()) {
            _uiState.update { it.copy(errorKey = EditorError.MISSING_NAME) }
            return null
        }
        val cleanWords = state.words.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanWords.size < DeckJsonCodec.MIN_WORDS) {
            _uiState.update { it.copy(errorKey = EditorError.TOO_FEW_WORDS) }
            return null
        }

        val id = state.deckId ?: "custom_${UUID.randomUUID().toString().take(8)}"
        val titleMap = mapOf("en" to trimmedTitle, "pl" to trimmedTitle)
        val descTrimmed = state.description.trim()
        val descMap = if (descTrimmed.isNotEmpty()) {
            mapOf("en" to descTrimmed, "pl" to descTrimmed)
        } else {
            emptyMap()
        }

        return Deck(
            id = id,
            title = titleMap,
            description = descMap,
            icon = state.icon,
            theme = state.theme,
            isAdult = state.isAdult,
            words = mapOf(activeLangCode to cleanWords),
            isBuiltIn = false
        )
    }

    fun saveDeck(onSaved: () -> Unit) {
        // Also flush anything still typed in the word input field
        if (_uiState.value.wordInput.isNotBlank()) {
            addWordsFromInput()
        }
        val deck = buildCurrentDeckOrNull() ?: return
        viewModelScope.launch {
            container.deckRepository.saveCustomDeck(deck)
            onSaved()
        }
    }

    fun exportCurrentDeckJson(): String? {
        if (_uiState.value.wordInput.isNotBlank()) {
            addWordsFromInput()
        }
        val deck = buildCurrentDeckOrNull() ?: return null
        return container.deckRepository.exportDeckJson(deck)
    }

    fun deleteDeck(onDeleted: () -> Unit) {
        val id = _uiState.value.deckId ?: return
        viewModelScope.launch {
            container.deckRepository.deleteCustomDeck(id)
            onDeleted()
        }
    }

    class Factory(
        private val container: AppContainer,
        private val editingDeckId: String?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CustomDeckEditorViewModel(container, editingDeckId) as T
    }
}
