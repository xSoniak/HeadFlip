package app.headflip.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.headflip.domain.model.GameSettings
import app.headflip.domain.model.LanguageOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "headflip_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ROUND_DURATION_SEC = intPreferencesKey("round_duration_sec")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val TOUCH_CONTROLS_ENABLED = booleanPreferencesKey("touch_controls_enabled")
        val SHOW_HINTS_ENABLED = booleanPreferencesKey("show_hints_enabled")
        val SHOW_ADULT_DECKS = booleanPreferencesKey("show_adult_decks")
        val CHALLENGE_MODE_ENABLED = booleanPreferencesKey("challenge_mode_enabled")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val WORD_LANGUAGE = stringPreferencesKey("word_language")
    }

    val settingsFlow: Flow<GameSettings> = context.settingsDataStore.data.map { prefs ->
        val rawDuration = prefs[Keys.ROUND_DURATION_SEC] ?: 60
        GameSettings(
            roundDurationSec = if (rawDuration in GameSettings.ALLOWED_DURATIONS) rawDuration else 60,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            touchControlsEnabled = prefs[Keys.TOUCH_CONTROLS_ENABLED] ?: false,
            showHintsEnabled = prefs[Keys.SHOW_HINTS_ENABLED] ?: true,
            showAdultDecks = prefs[Keys.SHOW_ADULT_DECKS] ?: false,
            challengeModeEnabled = prefs[Keys.CHALLENGE_MODE_ENABLED] ?: false,
            uiLanguage = LanguageOption.fromCode(prefs[Keys.UI_LANGUAGE]),
            wordLanguage = LanguageOption.fromCode(prefs[Keys.WORD_LANGUAGE])
        )
    }

    suspend fun setRoundDuration(seconds: Int) {
        if (seconds !in GameSettings.ALLOWED_DURATIONS) return
        context.settingsDataStore.edit { it[Keys.ROUND_DURATION_SEC] = seconds }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setTouchControlsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.TOUCH_CONTROLS_ENABLED] = enabled }
    }

    suspend fun setShowHintsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_HINTS_ENABLED] = enabled }
    }

    suspend fun setShowAdultDecks(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_ADULT_DECKS] = enabled }
    }

    suspend fun setChallengeModeEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.CHALLENGE_MODE_ENABLED] = enabled }
    }

    suspend fun setUiLanguage(language: LanguageOption) {
        context.settingsDataStore.edit { it[Keys.UI_LANGUAGE] = language.code }
    }

    suspend fun setWordLanguage(language: LanguageOption) {
        context.settingsDataStore.edit { it[Keys.WORD_LANGUAGE] = language.code }
    }
}
