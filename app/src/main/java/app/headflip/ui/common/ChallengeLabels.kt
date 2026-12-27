package app.headflip.ui.common

import androidx.annotation.StringRes
import app.headflip.R
import app.headflip.domain.DeckValidationError
import app.headflip.domain.model.ChallengeModifier

@StringRes
fun ChallengeModifier.labelRes(): Int = when (this) {
    ChallengeModifier.ACT_ONLY -> R.string.challenge_act_only
    ChallengeModifier.HUM_OR_SOUND -> R.string.challenge_hum_or_sound
    ChallengeModifier.ONE_WORD -> R.string.challenge_one_word
    ChallengeModifier.YES_NO_ONLY -> R.string.challenge_yes_no_only
    ChallengeModifier.NO_HANDS -> R.string.challenge_no_hands
    ChallengeModifier.RHYME_CLUE -> R.string.challenge_rhyme_clue
    ChallengeModifier.EXPLAIN_LIKE_FIVE -> R.string.challenge_explain_like_five
    ChallengeModifier.SLOW_MOTION -> R.string.challenge_slow_motion
}

@StringRes
fun DeckValidationError.messageRes(): Int = when (this) {
    DeckValidationError.FILE_TOO_LARGE -> R.string.import_error_size
    DeckValidationError.INVALID_JSON -> R.string.import_error_json
    DeckValidationError.UNSUPPORTED_SCHEMA -> R.string.import_error_schema
    DeckValidationError.MISSING_TITLE -> R.string.import_error_title
    DeckValidationError.TOO_FEW_WORDS -> R.string.import_error_few_words
    DeckValidationError.TOO_MANY_WORDS -> R.string.import_error_many_words
}
