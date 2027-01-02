package ai.elimu.kukariri

import ai.elimu.kukariri.logic.UnlockHelper
import ai.elimu.model.v2.gson.content.LetterSoundGson
import ai.elimu.model.v2.gson.content.WordGson

/** Limits the number of rows, since the masteries are loaded one nonword at a time. */
internal const val MAX_NONWORDS = 100

/** One row in the table: e.g. the nonword `cag` with its mastery. */
data class NonwordItem(
    /** The IDs of the letter-sounds, in reading order. */
    val letterSoundIds: List<Long>,
    val text: String,
    /** How common the rarest of its two syllables is. */
    val usageCount: Int,
    /** Probability (0.0..1.0) that the student can still read the nonword. */
    val recallProbability: Float,
    /** 0..[MAX_STARS] */
    val masteryStars: Int,
    /** `false` if the student should not memorize this nonword yet. See [UnlockHelper]. */
    val isUnlocked: Boolean = true
)

/**
 * Invents nonwords of three letter-sounds, by joining a syllable which starts a word with a
 * syllable which ends a word, where the two share their middle letter-sound. E.g. "ca" (from "cat")
 * and "ag" (from "bag") give "cag". This follows the spelling patterns of the language without
 * any language-specific rules.
 *
 * Candidates which are spelled or pronounced like a word in [wordGsons] are skipped.
 *
 * The mastery of the returned items is not yet calculated.
 */
internal fun nonwordItemsFrom(wordGsons: List<WordGson>): List<NonwordItem> {
    val realSpellings = wordGsons.map { it.text.orEmpty().lowercase() }.toSet()
    val realPronunciations = wordGsons
        .map { word -> word.letterSounds.orEmpty().joinToString("") { it.nonwordIpa() } }
        .toSet()
    val starts = syllableUsageCounts(wordGsons) { it.first() }
    val endings = syllableUsageCounts(wordGsons) { it.last() }

    return starts.flatMap { (start, startUsageCount) ->
        endings
            .filterKeys { ending -> ending.first.id == start.second.id }
            .map { (ending, endingUsageCount) ->
                val letterSounds = listOf(start.first, start.second, ending.second)
                letterSounds to minOf(startUsageCount, endingUsageCount)
            }
    }
        .filter { (letterSounds, _) ->
            val spelling = letterSounds.joinToString("") { it.nonwordLetters() }.lowercase()
            val pronunciation = letterSounds.joinToString("") { it.nonwordIpa() }
            spelling !in realSpellings && pronunciation !in realPronunciations
        }
        .map { (letterSounds, usageCount) ->
            NonwordItem(
                letterSoundIds = letterSounds.map { it.id },
                text = letterSounds.joinToString("") { it.nonwordLetters() },
                usageCount = usageCount,
                recallProbability = 0.0f,
                masteryStars = 0
            )
        }
        .distinctBy { it.text }
        .sortedByDescending { it.usageCount }
        .take(MAX_NONWORDS)
}

/** The usage count of the syllable picked from each word, e.g. its first syllable. */
private fun syllableUsageCounts(
    wordGsons: List<WordGson>,
    pick: (List<Pair<LetterSoundGson, LetterSoundGson>>) -> Pair<LetterSoundGson, LetterSoundGson>
): Map<Pair<LetterSoundGson, LetterSoundGson>, Int> =
    wordGsons
        .filter { (it.usageCount ?: 0) > 0 }
        .mapNotNull { word ->
            val syllables = word.letterSounds.orEmpty().zipWithNext()
            if (syllables.isEmpty()) return@mapNotNull null
            val syllable = pick(syllables)
            if (syllable.first.nonwordIpa().isEmpty() || syllable.second.nonwordIpa().isEmpty()) {
                null
            } else {
                syllable to (word.usageCount ?: 0)
            }
        }
        .groupBy { (syllable, _) -> syllable.first.id to syllable.second.id }
        .values
        .associate { entries -> entries.first().first to entries.sumOf { it.second } }

private fun LetterSoundGson.nonwordIpa(): String =
    sounds.orEmpty().joinToString("") { it.valueIpa.orEmpty() }

private fun LetterSoundGson.nonwordLetters(): String =
    letters.orEmpty().joinToString("") { it.text.orEmpty() }
