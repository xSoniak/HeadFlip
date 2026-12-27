package app.headflip.data

import android.content.Context
import app.headflip.domain.DeckJsonCodec
import app.headflip.domain.DeckParseResult
import app.headflip.domain.model.Deck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

class DeckRepository(private val context: Context) {

    private val customDecksDir: File
        get() = File(context.filesDir, "custom_decks").apply { mkdirs() }

    private val builtInOrder = listOf(
        "poland_only",
        "popculture_memes",
        "brands_logos",
        "games_tech",
        "retro_90s",
        "movies_series",
        "music",
        "emotions_vibes",
        "actions_mime",
        "school_campus",
        "cars_motors",
        "celebrities",
        "superheroes_fantasy",
        "food",
        "sports_travel",
        "animals",
        "jobs_professions",
        "objects",
        "cartoons_fairytales",
        // Dedicated After Dark 18+ zone
        "party_18plus",
        "adult_drinks_bars",
        "adult_dating_ex",
        "adult_spicy_bedroom",
        "adult_party_slang",
        "adult_dark_humor",
        "adult_casino_hustle",
        "adult_life_corpo"
    )

    private val _decks = MutableStateFlow<List<Deck>>(emptyList())
    val decks: StateFlow<List<Deck>> = _decks.asStateFlow()

    suspend fun loadAll(): List<Deck> = withContext(Dispatchers.IO) {
        val builtIn = loadBuiltInDecks()
        val custom = loadCustomDecks()
        val combined = builtIn + custom
        _decks.value = combined
        combined
    }

    fun getDeckById(deckId: String): Deck? = _decks.value.firstOrNull { it.id == deckId }

    suspend fun saveCustomDeck(deck: Deck): Deck = withContext(Dispatchers.IO) {
        val normalizedId = if (deck.id.startsWith("custom_")) deck.id else "custom_${deck.id}"
        val customDeck = deck.copy(id = normalizedId, isBuiltIn = false)
        val encoded = DeckJsonCodec.encode(customDeck)
        val targetFile = File(customDecksDir, "$normalizedId.json")
        val tmpFile = File(customDecksDir, "$normalizedId.json.tmp")
        tmpFile.writeText(encoded, Charsets.UTF_8)
        if (!tmpFile.renameTo(targetFile)) {
            targetFile.writeText(encoded, Charsets.UTF_8)
            tmpFile.delete()
        }
        loadAll()
        customDeck
    }

    suspend fun deleteCustomDeck(deckId: String): Boolean = withContext(Dispatchers.IO) {
        val deck = getDeckById(deckId)
        if (deck == null || deck.isBuiltIn) return@withContext false
        val file = File(customDecksDir, "$deckId.json")
        val deleted = !file.exists() || file.delete()
        loadAll()
        deleted
    }

    suspend fun importDeckJson(rawJson: String): DeckParseResult = withContext(Dispatchers.IO) {
        when (val result = DeckJsonCodec.decode(rawJson, isBuiltIn = false, forceNewCustomId = true)) {
            is DeckParseResult.Success -> {
                val saved = saveCustomDeck(result.deck)
                DeckParseResult.Success(saved)
            }
            is DeckParseResult.Failure -> result
        }
    }

    fun exportDeckJson(deck: Deck): String = DeckJsonCodec.encode(deck)

    private fun loadBuiltInDecks(): List<Deck> {
        val assetFiles = context.assets.list("decks").orEmpty()
            .filter { it.endsWith(".json") }
        val loaded = assetFiles.mapNotNull { fileName ->
            runCatching {
                val raw = context.assets.open("decks/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
                (DeckJsonCodec.decode(raw, isBuiltIn = true) as? DeckParseResult.Success)?.deck
            }.getOrNull()
        }
        return loaded.sortedBy { deck ->
            val idx = builtInOrder.indexOf(deck.id)
            if (idx >= 0) idx else Int.MAX_VALUE
        }
    }

    private fun loadCustomDecks(): List<Deck> {
        val files = customDecksDir.listFiles { file ->
            file.isFile && file.name.endsWith(".json")
        }.orEmpty()
        return files.sortedByDescending { it.lastModified() }.mapNotNull { file ->
            runCatching {
                val raw = file.readText(Charsets.UTF_8)
                (DeckJsonCodec.decode(raw, isBuiltIn = false) as? DeckParseResult.Success)?.deck
            }.getOrNull()
        }
    }
}
