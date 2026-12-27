package app.headflip.domain

import app.headflip.domain.model.Deck
import app.headflip.domain.model.DeckJsonDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

sealed class DeckParseResult {
    data class Success(val deck: Deck) : DeckParseResult()
    data class Failure(val reason: DeckValidationError) : DeckParseResult()
}

enum class DeckValidationError {
    FILE_TOO_LARGE,
    INVALID_JSON,
    UNSUPPORTED_SCHEMA,
    MISSING_TITLE,
    TOO_FEW_WORDS,
    TOO_MANY_WORDS
}

object DeckJsonCodec {
    const val MAX_JSON_BYTES = 512 * 1024
    const val MIN_WORDS = 5
    const val MAX_WORDS_PER_LANGUAGE = 2000

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun encode(deck: Deck): String = json.encodeToString(deck.toJsonDto())

    fun decode(rawJson: String, isBuiltIn: Boolean, forceNewCustomId: Boolean = false): DeckParseResult {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_JSON_BYTES) {
            return DeckParseResult.Failure(DeckValidationError.FILE_TOO_LARGE)
        }

        val dto = try {
            json.decodeFromString<DeckJsonDto>(rawJson)
        } catch (_: Exception) {
            return DeckParseResult.Failure(DeckValidationError.INVALID_JSON)
        }

        if (dto.schemaVersion != 1) {
            return DeckParseResult.Failure(DeckValidationError.UNSUPPORTED_SCHEMA)
        }

        val cleanTitles = dto.title
            .mapKeys { it.key.lowercase().trim() }
            .mapValues { it.value.trim() }
            .filterValues { it.isNotEmpty() }

        if (cleanTitles.isEmpty()) {
            return DeckParseResult.Failure(DeckValidationError.MISSING_TITLE)
        }

        val cleanDescriptions = dto.description
            .mapKeys { it.key.lowercase().trim() }
            .mapValues { it.value.trim() }
            .filterValues { it.isNotEmpty() }

        val cleanWords = dto.words
            .mapKeys { it.key.lowercase().trim() }
            .mapValues { (_, list) ->
                list.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            }
            .filterValues { it.isNotEmpty() }

        val maxCount = cleanWords.values.maxOfOrNull { it.size } ?: 0
        if (maxCount < MIN_WORDS) {
            return DeckParseResult.Failure(DeckValidationError.TOO_FEW_WORDS)
        }
        if (cleanWords.values.any { it.size > MAX_WORDS_PER_LANGUAGE }) {
            return DeckParseResult.Failure(DeckValidationError.TOO_MANY_WORDS)
        }

        val sanitizedId = dto.id.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val resolvedId = when {
            forceNewCustomId || sanitizedId.isBlank() -> "custom_${UUID.randomUUID().toString().take(8)}"
            !isBuiltIn && !sanitizedId.startsWith("custom_") -> "custom_$sanitizedId"
            else -> sanitizedId
        }

        val cleanIcon = dto.icon.trim().ifEmpty { "🎉" }.take(8)

        val cleanOnlyLangs = dto.onlyForLanguages
            .map { it.lowercase().trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val cleanHints = dto.hints
            .mapKeys { it.key.lowercase().trim() }
            .mapValues { (_, map) ->
                map.mapKeys { it.key.trim() }
                    .mapValues { it.value.trim() }
                    .filter { it.key.isNotEmpty() && it.value.isNotEmpty() }
            }
            .filterValues { it.isNotEmpty() }

        return DeckParseResult.Success(
            Deck(
                id = resolvedId,
                title = cleanTitles,
                description = cleanDescriptions,
                icon = cleanIcon,
                theme = dto.theme,
                isAdult = dto.isAdult,
                isKidFriendly = dto.isKidFriendly,
                onlyForLanguages = cleanOnlyLangs,
                words = cleanWords,
                hints = cleanHints,
                isBuiltIn = isBuiltIn
            )
        )
    }
}
