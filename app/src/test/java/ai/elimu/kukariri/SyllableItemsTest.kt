package ai.elimu.kukariri

import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.SoundGson
import ai.elimu.model.v2.gson.content.WordGson
import org.junit.Assert.assertEquals
import org.junit.Test

class SyllableItemsTest {

    private val k = letterSound(1, "k")
    private val a = letterSound(2, "æ")
    private val t = letterSound(3, "t")

    @Test
    fun syllableItemsFrom_emptyList() {
        assertEquals(emptyList<SyllableItem>(), syllableItemsFrom(emptyList()))
    }

    @Test
    fun syllableItemsFrom_extractsAdjacentPairs() {
        val items = syllableItemsFrom(listOf(word(10, k, a, t)))

        assertEquals(listOf("kæ", "æt"), items.map { it.sounds })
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

        assertEquals(listOf("æt", "kæ"), items.map { it.sounds })
        assertEquals(listOf(13, 10), items.map { it.usageCount })
    }

    @Test
    fun syllableItemsFrom_skipsPairsWithoutSound() {
        val silent = letterSound(4, "")

        val items = syllableItemsFrom(listOf(word(10, k, a, silent)))

        assertEquals(listOf("kæ"), items.map { it.sounds })
    }

    private fun letterSound(letterSoundId: Long, ipaValue: String) = LetterSoundGson().apply {
        id = letterSoundId
        sounds = listOf(SoundGson().apply { valueIpa = ipaValue })
    }

    private fun word(usageCount: Int, vararg letterSoundGsons: LetterSoundGson) =
        WordGson().also {
            it.usageCount = usageCount
            it.letterSounds = letterSoundGsons.toList()
        }
}
