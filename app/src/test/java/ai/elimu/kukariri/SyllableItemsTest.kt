package ai.elimu.kukariri

import ai.elimu.model.v2.gson.content.LetterGson
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.SoundGson
import ai.elimu.model.v2.gson.content.WordGson
import org.junit.Assert.assertEquals
import org.junit.Test

class SyllableItemsTest {

    private val k = letterSound(1, "c", "k")
    private val a = letterSound(2, "a", "æ")
    private val t = letterSound(3, "t", "t")

    @Test
    fun syllableItemsFrom_emptyList() {
        assertEquals(emptyList<SyllableItem>(), syllableItemsFrom(emptyList()))
    }

    @Test
    fun syllableItemsFrom_extractsAdjacentPairs() {
        val items = syllableItemsFrom(listOf(word(10, k, a, t)))

        assertEquals(listOf("c + a", "a + t"), items.map { it.letters })
        assertEquals(listOf(listOf(1L, 2L), listOf(2L, 3L)), items.map { it.letterSoundIds })
    }

    @Test
    fun syllableItemsFrom_sumsUsageCountsAndSortsByThem() {
        val items = syllableItemsFrom(
            listOf(
                word(10, k, a),
                word(8, a, t),
                word(5, a, t)
            )
        )

        assertEquals(listOf("a + t", "c + a"), items.map { it.letters })
        assertEquals(listOf(13, 10), items.map { it.usageCount })
    }

    @Test
    fun syllableItemsFrom_skipsPairsWithoutSound() {
        val silent = letterSound(4, "e", "")

        val items = syllableItemsFrom(listOf(word(10, k, a, silent)))

        assertEquals(listOf("c + a"), items.map { it.letters })
    }

    @Test
    fun syllableItemsFrom_excludesPairsWithZeroUsageCount() {
        val items = syllableItemsFrom(
            listOf(
                word(10, k, a),
                word(0, a, t)
            )
        )

        assertEquals(listOf("c + a"), items.map { it.letters })
    }

    private fun letterSound(letterSoundId: Long, letter: String, ipaValue: String) =
        LetterSoundGson().apply {
            id = letterSoundId
            letters = listOf(LetterGson().apply { text = letter })
            sounds = listOf(SoundGson().apply { valueIpa = ipaValue })
        }

    private fun word(usageCount: Int, vararg letterSoundGsons: LetterSoundGson) =
        WordGson().also {
            it.usageCount = usageCount
            it.letterSounds = letterSoundGsons.toList()
        }
}
