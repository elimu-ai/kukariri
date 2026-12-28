package ai.elimu.kukariri

import ai.elimu.kukariri.logic.UnlockHelper
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.WordGson

/** One row in the table: e.g. `c + a` with its mastery. */
data class SyllableItem(
    /** The IDs of the two letter-sounds, in the order in which they appear in words. */
    val letterSoundIds: List<Long>,
    /** The letters of the two letter-sounds, e.g. "c + a". */
    val letters: String,
    val usageCount: Int,
    /** Probability (0.0..1.0) that the student can still name the syllable. */
    val recallProbability: Float,
    /** 0..[MAX_STARS] */
    val masteryStars: Int,
    /** `false` if the student should not memorize this syllable yet. See [UnlockHelper]. */
    val isUnlocked: Boolean = true
)

/**
 * The distinct pairs of adjacent letter-sounds within the [wordGsons], most frequently used first.
 * E.g. "cat" contains the pairs "c + a" and "a + t". The usage count of a pair is the sum of the usage
 * counts of the words in which it occurs, counted once per occurrence.
 *
 * Pairs which include a letter-sound without a sound are skipped, as are pairs with a usage count of
 * zero, since there is no need to teach syllables which aren't used.
 *
 * The mastery of the returned items is not yet calculated.
 */
internal fun syllableItemsFrom(wordGsons: List<WordGson>): List<SyllableItem> =
    wordGsons
        .flatMap { wordGson ->
            wordGson.letterSounds.orEmpty()
                .zipWithNext()
                .filter { (first, second) -> first.ipa().isNotEmpty() && second.ipa().isNotEmpty() }
                .map { pair -> pair to (wordGson.usageCount ?: 0) }
        }
        .groupBy { (pair, _) -> listOf(pair.first.id, pair.second.id) }
        .map { (letterSoundIds, pairsWithUsageCounts) ->
            val (first, second) = pairsWithUsageCounts.first().first
            SyllableItem(
                letterSoundIds = letterSoundIds,
                letters = "${first.letterText()} + ${second.letterText()}",
                usageCount = pairsWithUsageCounts.sumOf { it.second },
                recallProbability = 0.0f,
                masteryStars = 0
            )
        }
        .filter { it.usageCount > 0 }
        .sortedByDescending { it.usageCount }

private fun LetterSoundGson.ipa(): String =
    sounds.orEmpty().joinToString("") { it.valueIpa.orEmpty() }

private fun LetterSoundGson.letterText(): String =
    letters.orEmpty().joinToString("") { it.text.orEmpty() }
