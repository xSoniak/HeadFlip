package app.headflip.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class NeonTheme {
    NEON_VIOLET,
    NEON_CYAN,
    NEON_PINK,
    NEON_LIME,
    NEON_ORANGE,
    NEON_INDIGO,
    NEON_FUCHSIA,
    NEON_MINT,
    NEON_RED
}

enum class LanguageOption(val code: String) {
    SYSTEM("system"),
    EN("en"),
    PL("pl");

    companion object {
        fun fromCode(code: String?): LanguageOption =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

@Serializable
data class DeckJsonDto(
    val schemaVersion: Int = 1,
    val id: String,
    val title: Map<String, String>,
    val description: Map<String, String> = emptyMap(),
    val icon: String = "🎉",
    val theme: NeonTheme = NeonTheme.NEON_PINK,
    val isAdult: Boolean = false,
    val isKidFriendly: Boolean = false,
    val onlyForLanguages: List<String> = emptyList(),
    val words: Map<String, List<String>>,
    val hints: Map<String, Map<String, String>> = emptyMap()
)

data class Deck(
    val id: String,
    val title: Map<String, String>,
    val description: Map<String, String>,
    val icon: String,
    val theme: NeonTheme,
    val isAdult: Boolean,
    val isKidFriendly: Boolean = false,
    val onlyForLanguages: List<String> = emptyList(),
    val words: Map<String, List<String>>,
    val hints: Map<String, Map<String, String>> = emptyMap(),
    val isBuiltIn: Boolean
) {
    fun isVisibleFor(uiLangCode: String, showAdultDecks: Boolean): Boolean {
        if (isAdult && !showAdultDecks) return false
        if (onlyForLanguages.isNotEmpty() && uiLangCode.lowercase() !in onlyForLanguages.map { it.lowercase() }) {
            return false
        }
        return true
    }

    fun localizedTitle(langCode: String): String =
        title[langCode]?.takeIf { it.isNotBlank() }
            ?: title["en"]?.takeIf { it.isNotBlank() }
            ?: title["pl"]?.takeIf { it.isNotBlank() }
            ?: title.values.firstOrNull { it.isNotBlank() }
            ?: id

    fun localizedDescription(langCode: String): String =
        description[langCode]?.takeIf { it.isNotBlank() }
            ?: description["en"]?.takeIf { it.isNotBlank() }
            ?: description["pl"]?.takeIf { it.isNotBlank() }
            ?: description.values.firstOrNull { it.isNotBlank() }
            ?: ""

    fun wordsForLanguage(langCode: String): List<String> =
        words[langCode]?.takeIf { it.isNotEmpty() }
            ?: words["en"]?.takeIf { it.isNotEmpty() }
            ?: words["pl"]?.takeIf { it.isNotEmpty() }
            ?: words.values.firstOrNull { it.isNotEmpty() }
            ?: emptyList()

    fun hintsForLanguage(langCode: String): Map<String, String> =
        hints[langCode]?.takeIf { it.isNotEmpty() }
            ?: hints["en"]?.takeIf { it.isNotEmpty() }
            ?: hints["pl"]?.takeIf { it.isNotEmpty() }
            ?: hints.values.firstOrNull { it.isNotEmpty() }
            ?: emptyMap()

    fun toJsonDto(): DeckJsonDto = DeckJsonDto(
        schemaVersion = 1,
        id = id,
        title = title,
        description = description,
        icon = icon,
        theme = theme,
        isAdult = isAdult,
        isKidFriendly = isKidFriendly,
        onlyForLanguages = onlyForLanguages,
        words = words,
        hints = hints
    )
}
