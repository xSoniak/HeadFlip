package app.headflip.domain

import app.headflip.domain.model.NeonTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.random.Random

class SessionWordTrackerTest {

    @Test
    fun `does not repeat words until entire pool is exhausted then reshuffles`() {
        val tracker = SessionWordTracker(Random(1234))
        val pool = listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon")

        val firstPass = mutableListOf<String>()
        repeat(pool.size) {
            val drawn = tracker.drawNext("deck1", "en", pool)
            assertNotNull(drawn)
            assertFalse(drawn!!.poolWasReset)
            firstPass.add(drawn.word)
        }

        assertEquals(pool.toSet(), firstPass.toSet())

        // Next draw must trigger pool reset and return a valid word
        val afterExhaustion = tracker.drawNext("deck1", "en", pool)
        assertNotNull(afterExhaustion)
        assertTrue(afterExhaustion!!.poolWasReset)
        assertTrue(afterExhaustion.word in pool)
    }

    @Test
    fun `party mix draws across multiple decks without repeats and reshuffles when exhausted`() {
        val tracker = SessionWordTracker(Random(42))
        val pools = listOf(
            DeckWordPool("movies", "Movies", "🎬", NeonTheme.NEON_VIOLET, listOf("Matrix", "Dune")),
            DeckWordPool("music", "Music", "🎧", NeonTheme.NEON_CYAN, listOf("Queen", "ABBA"))
        )

        val drawnWords = mutableListOf<String>()
        val drawnDecks = mutableSetOf<String>()
        repeat(4) {
            val item = tracker.drawNextFromPools(pools, "en")
            assertNotNull(item)
            assertFalse(item!!.poolWasReset)
            drawnWords.add(item.word)
            drawnDecks.add(item.deckId)
        }

        assertEquals(setOf("Matrix", "Dune", "Queen", "ABBA"), drawnWords.toSet())
        assertEquals(setOf("movies", "music"), drawnDecks)

        val fifth = tracker.drawNextFromPools(pools, "en")
        assertNotNull(fifth)
        assertTrue(fifth!!.poolWasReset)
    }

    @Test
    fun `tracks decks and languages independently`() {
        val tracker = SessionWordTracker(Random(7))
        val enWords = listOf("Cat", "Dog", "Fox")
        val plWords = listOf("Kot", "Pies", "Lis")

        tracker.drawNext("animals", "en", enWords)
        tracker.drawNext("animals", "en", enWords)

        assertEquals(1, tracker.remainingCount("animals", "en", enWords))
        assertEquals(3, tracker.remainingCount("animals", "pl", plWords))

        tracker.resetDeck("animals")
        assertEquals(3, tracker.remainingCount("animals", "en", enWords))
    }

    @Test
    fun `returns null for empty word pool`() {
        val tracker = SessionWordTracker()
        assertNull(tracker.drawNext("empty", "en", listOf("  ", "")))
    }

    @Test
    fun `persists used words across restarts until reset or exhausted`() {
        val tempDir = Files.createTempDirectory("headflip_tracker_test").toFile()
        val storageFile = File(tempDir, "used_words_history.json")
        try {
            val pool = listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon")
            val firstSession = SessionWordTracker(Random(10), storageFile = storageFile, synchronousPersist = true)
            val drawnFirst = listOf(
                firstSession.drawNext("movies", "en", pool)!!.word,
                firstSession.drawNext("movies", "en", pool)!!.word,
                firstSession.drawNext("movies", "en", pool)!!.word
            )
            assertTrue(storageFile.isFile)

            // Simulate closing and reopening the app
            val secondSession = SessionWordTracker(Random(99), storageFile = storageFile, synchronousPersist = true)
            assertEquals(2, secondSession.remainingCount("movies", "en", pool))
            val drawnSecond = listOf(
                secondSession.drawNext("movies", "en", pool)!!.word,
                secondSession.drawNext("movies", "en", pool)!!.word
            )
            assertEquals(pool.toSet(), (drawnFirst + drawnSecond).toSet())

            // Reset persists empty history
            secondSession.resetAll()
            val thirdSession = SessionWordTracker(Random(5), storageFile = storageFile, synchronousPersist = true)
            assertEquals(5, thirdSession.remainingCount("movies", "en", pool))
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
