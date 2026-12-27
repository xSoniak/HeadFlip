package app.headflip.domain.model

data class GameSettings(
    val roundDurationSec: Int = 60,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val touchControlsEnabled: Boolean = false,
    val showHintsEnabled: Boolean = true,
    val showAdultDecks: Boolean = false,
    val challengeModeEnabled: Boolean = false,
    val uiLanguage: LanguageOption = LanguageOption.SYSTEM,
    val wordLanguage: LanguageOption = LanguageOption.SYSTEM
) {
    companion object {
        val ALLOWED_DURATIONS = listOf(30, 60, 90, 120)
    }
}
