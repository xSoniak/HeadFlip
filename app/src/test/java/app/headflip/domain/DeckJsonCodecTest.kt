package app.headflip.domain

import app.headflip.domain.model.Deck
import app.headflip.domain.model.NeonTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckJsonCodecTest {

    @Test
    fun `encode and decode round-trip preserves deck data`() {
        val original = Deck(
            id = "custom_friday",
            title = mapOf("en" to "Friday Crew", "pl" to "Piątkowa Ekipa"),
            description = mapOf("en" to "Fun night", "pl" to "Impreza"),
            icon = "🔥",
            theme = NeonTheme.NEON_CYAN,
            isAdult = false,
            words = mapOf(
                "en" to listOf("Pizza", "Karaoke", "Disco", "Guitar", "Laser"),
                "pl" to listOf("Pizza", "Karaoke", "Dyskoteka", "Gitara", "Laser")
            ),
            isBuiltIn = false
        )

        val raw = DeckJsonCodec.encode(original)
        val parsed = DeckJsonCodec.decode(raw, isBuiltIn = false)

        assertTrue(parsed is DeckParseResult.Success)
        val deck = (parsed as DeckParseResult.Success).deck
        assertEquals("custom_friday", deck.id)
        assertEquals("Piątkowa Ekipa", deck.localizedTitle("pl"))
        assertEquals(NeonTheme.NEON_CYAN, deck.theme)
        assertEquals(5, deck.wordsForLanguage("en").size)
    }

    @Test
    fun `rejects invalid json`() {
        val res = DeckJsonCodec.decode("{ not valid json", isBuiltIn = false)
        assertEquals(DeckParseResult.Failure(DeckValidationError.INVALID_JSON), res)
    }

    @Test
    fun `rejects deck with fewer than 5 words`() {
        val json = """
            {
              "schemaVersion": 1,
              "id": "tiny",
              "title": { "en": "Tiny" },
              "words": { "en": ["One", "Two", "Three"] }
            }
        """.trimIndent()
        val res = DeckJsonCodec.decode(json, isBuiltIn = false)
        assertEquals(DeckParseResult.Failure(DeckValidationError.TOO_FEW_WORDS), res)
    }

    @Test
    fun `rejects unsupported schema version`() {
        val json = """
            {
              "schemaVersion": 99,
              "id": "future",
              "title": { "en": "Future" },
              "words": { "en": ["A", "B", "C", "D", "E"] }
            }
        """.trimIndent()
        val res = DeckJsonCodec.decode(json, isBuiltIn = false)
        assertEquals(DeckParseResult.Failure(DeckValidationError.UNSUPPORTED_SCHEMA), res)
    }
}
