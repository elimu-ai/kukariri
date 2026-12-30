package ai.elimu.kukariri

import ai.elimu.model.v2.gson.content.LetterGson
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.SoundGson
import org.junit.Assert.assertEquals
import org.junit.Test

class LetterSoundItemsTest {

    @Test
    fun letterSoundItemsFrom_emptyList() {
        assertEquals(
            emptyList<LetterSoundItem>(),
            letterSoundItemsFrom(emptyList()) { 0.5f }
        )
    }

    @Test
    fun letterSoundItemsFrom_skipsLetterSoundsWithoutSound() {
        val withSound = letterSound(1, "e", "e")
        val withEmptySound = letterSound(2, "x", "")
        val withNullSound = LetterSoundGson().apply {
            id = 3
            letters = listOf(LetterGson().apply { text = "q" })
            sounds = null
        }

        val items = letterSoundItemsFrom(
            listOf(withSound, withEmptySound, withNullSound)
        ) { 0.5f }

        assertEquals(listOf("e"), items.map { it.sound })
        assertEquals(listOf("e"), items.map { it.letters })
    }

    private fun letterSound(letterSoundId: Long, letter: String, ipaValue: String) =
        LetterSoundGson().apply {
            id = letterSoundId
            letters = listOf(LetterGson().apply { text = letter })
            sounds = listOf(SoundGson().apply { valueIpa = ipaValue })
        }
}
