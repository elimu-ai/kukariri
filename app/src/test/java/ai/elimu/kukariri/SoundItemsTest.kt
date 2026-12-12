package ai.elimu.kukariri

import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.SoundGson
import org.junit.Assert.assertEquals
import org.junit.Test

class SoundItemsTest {

    @Test
    fun soundItemsFrom_emptyList() {
        assertEquals(emptyList<SoundItem>(), soundItemsFrom(emptyList()))
    }

    @Test
    fun soundItemsFrom_mergesSharedSoundsAndSortsByUsageCount() {
        val items = soundItemsFrom(
            listOf(
                letterSound(usageCount = 50, sound(1, "k")),
                letterSound(usageCount = 60, sound(2, "t")),
                // Same sound as the first letter-sound, e.g. "c" and "k"
                letterSound(usageCount = 30, sound(1, "k"))
            )
        )

        assertEquals(listOf(1L, 2L), items.map { it.id })
        assertEquals(listOf("k", "t"), items.map { it.sound })
        assertEquals(listOf(80, 60), items.map { it.usageCount })
    }

    @Test
    fun soundItemsFrom_splitsMultipleSoundsAndCountsEachOncePerLetterSound() {
        val items = soundItemsFrom(
            listOf(
                // E.g. "x"
                letterSound(usageCount = 10, sound(1, "k"), sound(2, "s")),
                letterSound(usageCount = 5, sound(2, "s"), sound(2, "s"))
            )
        )

        assertEquals(listOf(2L, 1L), items.map { it.id })
        assertEquals(listOf(15, 10), items.map { it.usageCount })
    }

    private fun sound(soundId: Long, ipaValue: String) = SoundGson().apply {
        id = soundId
        valueIpa = ipaValue
    }

    private fun letterSound(usageCount: Int, vararg soundGsons: SoundGson) =
        LetterSoundGson().also {
            it.usageCount = usageCount
            it.sounds = soundGsons.toList()
        }
}
