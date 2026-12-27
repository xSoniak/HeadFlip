package app.headflip

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import app.headflip.domain.model.LanguageOption
import java.util.Locale

object LocaleHelper {
    fun applyUiLanguage(option: LanguageOption) {
        val locales = when (option) {
            LanguageOption.SYSTEM -> LocaleListCompat.getEmptyLocaleList()
            LanguageOption.EN -> LocaleListCompat.forLanguageTags("en")
            LanguageOption.PL -> LocaleListCompat.forLanguageTags("pl")
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun resolveLanguageCode(option: LanguageOption): String {
        return when (option) {
            LanguageOption.EN -> "en"
            LanguageOption.PL -> "pl"
            LanguageOption.SYSTEM -> {
                val appLocale = AppCompatDelegate.getApplicationLocales()[0]
                val lang = (appLocale ?: Locale.getDefault()).language.lowercase()
                if (lang == "pl") "pl" else "en"
            }
        }
    }
}
