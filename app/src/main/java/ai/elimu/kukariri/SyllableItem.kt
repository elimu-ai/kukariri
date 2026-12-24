package ai.elimu.kukariri

import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.WordGson

/** One row in the table: e.g. `/kæ/` with its mastery. */
data class SyllableItem(
    /** The IDs of the two letter-sounds, in the order in which they appear in words. */
    val letterSoundIds: List<Long>,
    /** IPA value of the two sounds, e.g. "kæ" (shown as "/kæ/"). */
    val sounds: String,
    val usageCount: Int,
    /** Probability (0.0..1.0) that the student can still name the syllable. */
    val recallProbability: Float,
    /** 0..[MAX_STARS] */
    val masteryStars: Int
)

/**
 * The distinct pairs of adjacent letter-sounds within the [wordGsons], most frequently used first.
 * E.g. "cat" contains the pairs /kæ/ and /æt/. The usage count of a pair is the sum of the usage
 * counts of the words in which it occurs, counted once per occurrence.
 *
 * Pairs which include a letter-sound without a sound are skipped.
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
                sounds = first.ipa() + second.ipa(),
                usageCount = pairsWithUsageCounts.sumOf { it.second },
                recallProbability = 0.0f,
                masteryStars = 0
            )
        }
        .sortedByDescending { it.usageCount }

private fun LetterSoundGson.ipa(): String =
    sounds.orEmpty().joinToString("") { it.valueIpa.orEmpty() }
