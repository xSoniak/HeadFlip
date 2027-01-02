package app.headflip.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BuiltInDecksIntegrityTest {

    @Test
    fun `all 27 built-in decks have 500+ unique short words (max 3 words) and full explainer hints`() {
        val candidateDirs = listOf(
            File("src/main/assets/decks"),
            File("app/src/main/assets/decks")
        )
        val decksDir = candidateDirs.firstOrNull { it.isDirectory }
            ?: error("Could not locate assets/decks directory from ${File(".").absolutePath}")

        val files = decksDir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            .orEmpty()
            .sortedBy { it.name }

        assertEquals("Expected 27 built-in decks", 27, files.size)

        var adultCount = 0
        var polandDeckFound = false

        fun verifyLanguage(fileName: String, lang: String, words: List<String>, hints: Map<String, String>) {
            assertTrue("Expected >= 500 $lang words in $fileName, got ${words.size}", words.size >= 500)
            assertEquals(
                "Duplicate $lang words in $fileName",
                words.size,
                words.map { it.lowercase() }.distinct().size
            )
            for (word in words) {
                val wordCount = word.trim().split(Regex("\\s+")).size
                assertTrue(
                    "Word '$word' in $fileName ($lang) has $wordCount words (max 3 allowed)",
                    wordCount in 1..3
                )
                val hint = hints[word]
                assertTrue(
                    "Missing or blank hint for '$word' in $fileName ($lang)",
                    !hint.isNullOrBlank()
                )
            }
            val wordSet = words.toSet()
            assertTrue(
                "Orphan hint keys found in $fileName ($lang)",
                hints.keys.all { it in wordSet }
            )
        }

        for (file in files) {
            val raw = file.readText(Charsets.UTF_8)
            val parsed = DeckJsonCodec.decode(raw, isBuiltIn = true)
            assertTrue("Failed to parse ${file.name}: $parsed", parsed is DeckParseResult.Success)
            val deck = (parsed as DeckParseResult.Success).deck

            assertTrue("Missing PL title in ${file.name}", !deck.title["pl"].isNullOrBlank())
            assertTrue("Missing EN title in ${file.name}", !deck.title["en"].isNullOrBlank())

            verifyLanguage(file.name, "pl", deck.words["pl"].orEmpty(), deck.hints["pl"].orEmpty())

            if (deck.id == "poland_only") {
                polandDeckFound = true
                assertEquals(listOf("pl"), deck.onlyForLanguages)
                assertTrue(deck.isVisibleFor("pl", showAdultDecks = false))
                assertFalse(deck.isVisibleFor("en", showAdultDecks = false))
            } else {
                verifyLanguage(file.name, "en", deck.words["en"].orEmpty(), deck.hints["en"].orEmpty())
            }

            if (deck.isAdult) adultCount++
        }

        assertTrue("Expected poland_only deck to exist", polandDeckFound)
        assertEquals("Expected exactly 8 opt-in 18+ built-in decks", 8, adultCount)
    }
}
