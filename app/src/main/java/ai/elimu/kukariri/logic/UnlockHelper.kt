package ai.elimu.kukariri.logic

/**
 * Decides which items the student should focus on memorizing, and which are still locked.
 */
object UnlockHelper {

    /** Maximum number of items that can be unlocked for memorization at the same time. */
    const val MAX_UNLOCKED = 3

    /** Items with a recall probability at or above this value are considered mastered. */
    const val MASTERY_THRESHOLD = 0.80f

    /**
     * Finds the items that are unlocked for memorization: the first [MAX_UNLOCKED] items (in the
     * given order) whose recall probability is below [MASTERY_THRESHOLD]. Mastered items do not
     * take up any of the [MAX_UNLOCKED] slots, and are never locked.
     *
     * @param recallProbabilities The recall probability (0.0..1.0) of each item, in display order.
     * @return The indices of the items that are unlocked.
     */
    fun getUnlockedIndices(recallProbabilities: List<Float>): Set<Int> {
        val unlockedIndices = mutableSetOf<Int>()
        var numberOfUnmastered = 0
        recallProbabilities.forEachIndexed { index, recallProbability ->
            if (recallProbability >= MASTERY_THRESHOLD) {
                // Already mastered
                unlockedIndices.add(index)
            } else if (numberOfUnmastered < MAX_UNLOCKED) {
                numberOfUnmastered++
                unlockedIndices.add(index)
            }
        }
        return unlockedIndices
    }
}
