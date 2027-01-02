package ai.elimu.kukariri

import ai.elimu.model.v2.gson.content.LetterGson
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.SoundGson
import ai.elimu.model.v2.gson.content.WordGson
import org.junit.Assert.assertEquals
import org.junit.Test

class NonwordItemsTest {

    private val c = letterSound(1, "c", "k")
    private val a = letterSound(2, "a", "æ")
    private val t = letterSound(3, "t", "t")
    private val b = letterSound(4, "b", "b")
    private val g = letterSound(5, "g", "g")

    @Test
    fun nonwordItemsFrom_emptyList() {
        assertEquals(emptyList<NonwordItem>(), nonwordItemsFrom(emptyList()))
    }

    @Test
    fun nonwordItemsFrom_joinsStartsAndEndingsAndSkipsRealWords() {
        val items = nonwordItemsFrom(
            listOf(
                word(10, c, a, t).apply { text = "cat" },
                word(4, b, a, g).apply { text = "bag" }
            )
        )

        assertEquals(listOf("cag", "bat"), items.map { it.text })
        assertEquals(listOf(listOf(1L, 2L, 5L), listOf(4L, 2L, 3L)), items.map { it.letterSoundIds })
        assertEquals(listOf(4, 4), items.map { it.usageCount })
    }

    @Test
    fun nonwordItemsFrom_skipsCandidatesPronouncedLikeRealWords() {
        val k = letterSound(6, "k", "k")

        val items = nonwordItemsFrom(
            listOf(
                word(10, c, a, t).apply { text = "cat" },
                word(5, k, a, g).apply { text = "kag" }
            )
        )

        // "kat" sounds like "cat", and "cag" sounds like "kag"
        assertEquals(emptyList<NonwordItem>(), items)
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
