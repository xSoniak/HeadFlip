package app.headflip.domain

import app.headflip.domain.model.NeonTheme
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.Executors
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
    val hints: Map<String, String> = emptyMap(),
    val langCode: String? = null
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
 * Tracks used words per (deckId, langCode) across rounds and app restarts
 * so players do not see repeated words until the deck(s) are exhausted.
 */
class SessionWordTracker(
    private val random: Random = Random.Default,
    private val storageFile: File? = null,
    private val synchronousPersist: Boolean = false
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }
    private val storageSerializer = MapSerializer(String.serializer(), ListSerializer(String.serializer()))
    private val ioExecutor = if (storageFile != null && !synchronousPersist) {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "headflip-word-tracker-io").apply { isDaemon = true }
        }
    } else {
        null
    }

    private val usedWordsByKey = mutableMapOf<String, MutableSet<String>>()

    init {
        loadFromDisk()
    }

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
        schedulePersistLocked()
        return DrawnWord(word = chosen, poolWasReset = poolReset)
    }

    @Synchronized
    fun drawNextFromPools(pools: List<DeckWordPool>, langCode: String): DrawnPoolWord? {
        data class Candidate(val pool: DeckWordPool, val word: String, val effectiveLang: String)

        val allCandidates = pools.flatMap { pool ->
            val poolLang = pool.langCode?.takeIf { it.isNotBlank() } ?: langCode
            pool.words.map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .map { word -> Candidate(pool, word, poolLang) }
        }
        if (allCandidates.isEmpty()) return null

        var remaining = allCandidates.filter { candidate ->
            val used = usedWordsByKey[key(candidate.pool.deckId, candidate.effectiveLang)]
            used == null || candidate.word !in used
        }

        var poolReset = false
        if (remaining.isEmpty()) {
            pools.forEach { pool ->
                val poolLang = pool.langCode?.takeIf { it.isNotBlank() } ?: langCode
                usedWordsByKey[key(pool.deckId, poolLang)]?.clear()
            }
            remaining = allCandidates
            poolReset = true
        }

        val chosen = remaining[random.nextInt(remaining.size)]
        val used = usedWordsByKey.getOrPut(key(chosen.pool.deckId, chosen.effectiveLang)) { mutableSetOf() }
        used.add(chosen.word)
        schedulePersistLocked()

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
        val changed = usedWordsByKey.keys.removeAll { it.startsWith(prefix) }
        if (changed) schedulePersistLocked()
    }

    @Synchronized
    fun resetAll() {
        if (usedWordsByKey.isNotEmpty()) {
            usedWordsByKey.clear()
            schedulePersistLocked()
        }
    }

    fun flush() {
        ioExecutor?.submit {}?.get()
    }

    private fun loadFromDisk() {
        val file = storageFile ?: return
        if (!file.isFile) return
        runCatching {
            val raw = file.readText(Charsets.UTF_8)
            val decoded = json.decodeFromString(storageSerializer, raw)
            synchronized(this) {
                usedWordsByKey.clear()
                decoded.forEach { (k, values) ->
                    val cleaned = values.map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
                    if (cleaned.isNotEmpty()) {
                        usedWordsByKey[k] = cleaned
                    }
                }
            }
        }
    }

    private fun schedulePersistLocked() {
        val file = storageFile ?: return
        val snapshot = usedWordsByKey
            .filterValues { it.isNotEmpty() }
            .mapValues { (_, set) -> set.toList() }

        val writeTask = {
            runCatching {
                file.parentFile?.mkdirs()
                val encoded = json.encodeToString(storageSerializer, snapshot)
                val tmp = File(file.parentFile, "${file.name}.tmp")
                tmp.writeText(encoded, Charsets.UTF_8)
                if (!tmp.renameTo(file)) {
                    file.writeText(encoded, Charsets.UTF_8)
                    tmp.delete()
                }
            }
            Unit
        }

        if (synchronousPersist || ioExecutor == null) {
            writeTask()
        } else {
            ioExecutor.execute(writeTask)
        }
    }
}
