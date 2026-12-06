package ai.elimu.kukariri.logic

/**
 * Decides which items the student should focus on memorizing, and which are still locked.
 *
 * The items are expected to be sorted by usage count (most frequent first), so that the student
 * spends as much time as possible on the most useful items.
 */
object UnlockHelper {

    /** Maximum number of items that can be unlocked for memorization at the same time. */
    const val MAX_UNLOCKED = 3

    /** Items with a recall probability at or above this value are considered mastered. */
    const val MASTERY_THRESHOLD = 0.80f

    /**
     * Finds the items that are unlocked: all items (in the given order) up to and including the
     * [MAX_UNLOCKED]th item whose recall probability is below [MASTERY_THRESHOLD]. Mastered items
     * in between those are unlocked as well.
     *
     * All items after that are locked, even if they are mastered. This keeps the student focused
     * on the most frequent items before moving on to less frequent ones.
     *
     * @param recallProbabilities The recall probability (0.0..1.0) of each item, in display order.
     * @return The indices of the items that are unlocked.
     */
    fun getUnlockedIndices(recallProbabilities: List<Float>): Set<Int> {
        var numberOfUnmastered = 0
        recallProbabilities.forEachIndexed { index, recallProbability ->
            if (recallProbability < MASTERY_THRESHOLD) {
                numberOfUnmastered++
                if (numberOfUnmastered == MAX_UNLOCKED) {
                    return (0..index).toSet()
                }
            }
        }
        // Fewer than MAX_UNLOCKED items left to memorize, so nothing is locked
        return recallProbabilities.indices.toSet()
    }
}
