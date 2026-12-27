package app.headflip.domain

import app.headflip.domain.model.NeonTheme
import kotlin.random.Random

data class DrawnWord(
    val word: String,
    val poolWasReset: Boolean
)

data class DeckWordPool(
    val deckId: String,
    val deckTitle: String,
    val deckIcon: String,
    val deckTheme: NeonTheme,
    val words: List<String>,
    val hints: Map<String, String> = emptyMap()
)

data class DrawnPoolWord(
    val deckId: String,
    val deckTitle: String,
    val deckIcon: String,
    val deckTheme: NeonTheme,
    val word: String,
    val hint: String?,
    val poolWasReset: Boolean
)

/**
 * Tracks used words per (deckId, langCode) across rounds within an app session
 * so players do not see repeated words until the deck(s) are exhausted.
 */
class SessionWordTracker(
    private val random: Random = Random.Default
) {
    private val usedWordsByKey = mutableMapOf<String, MutableSet<String>>()

    private fun key(deckId: String, langCode: String): String = "$deckId::$langCode"

    @Synchronized
    fun drawNext(deckId: String, langCode: String, allWords: List<String>): DrawnWord? {
        val uniqueWords = allWords.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (uniqueWords.isEmpty()) return null

        val mapKey = key(deckId, langCode)
        val used = usedWordsByKey.getOrPut(mapKey) { mutableSetOf() }

        var remaining = uniqueWords.filter { it !in used }
        var poolReset = false
        if (remaining.isEmpty()) {
            used.clear()
            remaining = uniqueWords
            poolReset = true
        }

        val chosen = remaining[random.nextInt(remaining.size)]
        used.add(chosen)
        return DrawnWord(word = chosen, poolWasReset = poolReset)
    }

    @Synchronized
    fun drawNextFromPools(pools: List<DeckWordPool>, langCode: String): DrawnPoolWord? {
        data class Candidate(val pool: DeckWordPool, val word: String)

        val allCandidates = pools.flatMap { pool ->
            pool.words.map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .map { word -> Candidate(pool, word) }
        }
        if (allCandidates.isEmpty()) return null

        var remaining = allCandidates.filter { candidate ->
            val used = usedWordsByKey[key(candidate.pool.deckId, langCode)]
            used == null || candidate.word !in used
        }

        var poolReset = false
        if (remaining.isEmpty()) {
            pools.forEach { pool -> usedWordsByKey[key(pool.deckId, langCode)]?.clear() }
            remaining = allCandidates
            poolReset = true
        }

        val chosen = remaining[random.nextInt(remaining.size)]
        val used = usedWordsByKey.getOrPut(key(chosen.pool.deckId, langCode)) { mutableSetOf() }
        used.add(chosen.word)

        return DrawnPoolWord(
            deckId = chosen.pool.deckId,
            deckTitle = chosen.pool.deckTitle,
            deckIcon = chosen.pool.deckIcon,
            deckTheme = chosen.pool.deckTheme,
            word = chosen.word,
            hint = chosen.pool.hints[chosen.word]?.takeIf { it.isNotBlank() },
            poolWasReset = poolReset
        )
    }

    @Synchronized
    fun remainingCount(deckId: String, langCode: String, allWords: List<String>): Int {
        val uniqueWords = allWords.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val used = usedWordsByKey[key(deckId, langCode)] ?: return uniqueWords.size
        val remaining = uniqueWords.count { it !in used }
        return if (remaining == 0) uniqueWords.size else remaining
    }

    @Synchronized
    fun resetDeck(deckId: String) {
        val prefix = "$deckId::"
        usedWordsByKey.keys.removeAll { it.startsWith(prefix) }
    }

    @Synchronized
    fun resetAll() {
        usedWordsByKey.clear()
    }
}
