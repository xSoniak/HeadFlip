package app.headflip.domain.model

enum class ChallengeModifier(val icon: String) {
    ACT_ONLY("🎭"),
    HUM_OR_SOUND("🎵"),
    ONE_WORD("☝️"),
    YES_NO_ONLY("❓"),
    NO_HANDS("🙅"),
    RHYME_CLUE("🎤"),
    EXPLAIN_LIKE_FIVE("🧒"),
    SLOW_MOTION("🐌");

    companion object {
        fun random(previous: ChallengeModifier? = null): ChallengeModifier {
            val candidates = if (previous != null) entries.filter { it != previous } else entries
            return candidates.random()
        }
    }
}
