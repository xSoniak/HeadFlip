package app.headflip.domain.model

enum class WordOutcome {
    CORRECT,
    PASS
}

data class PlayedWord(
    val word: String,
    val outcome: WordOutcome,
    val challenge: ChallengeModifier? = null,
    val deckIcon: String? = null,
    val deckTitle: String? = null
)

data class RoundSummary(
    val deckIds: List<String>,
    val deckTitle: String,
    val deckIcon: String,
    val deckTheme: NeonTheme,
    val playedWords: List<PlayedWord>,
    val durationSec: Int,
    val challengeMode: Boolean,
    val isPartyMix: Boolean = false
) {
    val correctCount: Int get() = playedWords.count { it.outcome == WordOutcome.CORRECT }
    val passCount: Int get() = playedWords.count { it.outcome == WordOutcome.PASS }
    val accuracyPercent: Int
        get() = if (playedWords.isEmpty()) 0 else ((correctCount * 100f) / playedWords.size).toInt()
    val bestStreak: Int
        get() {
            var best = 0
            var current = 0
            for (item in playedWords) {
                if (item.outcome == WordOutcome.CORRECT) {
                    current++
                    if (current > best) best = current
                } else {
                    current = 0
                }
            }
            return best
        }
}
