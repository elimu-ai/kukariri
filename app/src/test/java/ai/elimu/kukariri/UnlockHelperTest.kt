package ai.elimu.kukariri

import ai.elimu.kukariri.logic.UnlockHelper
import org.junit.Assert.assertEquals
import org.junit.Test

class UnlockHelperTest {

    @Test
    fun getUnlockedIndices_emptyList() {
        assertEquals(emptySet<Int>(), UnlockHelper.getUnlockedIndices(emptyList()))
    }

    @Test
    fun getUnlockedIndices_unlocksAtMostThreeUnmastered() {
        val unlocked = UnlockHelper.getUnlockedIndices(listOf(0f, 0f, 0f, 0f, 0f))

        assertEquals(setOf(0, 1, 2), unlocked)
    }

    @Test
    fun getUnlockedIndices_masteredDoNotTakeUpSlots() {
        // E.g. /e/ is mastered, then /k/, /a/, /h/ are being memorized, and the rest are locked
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(1.00f, 0.55f, 0.55f, 0.25f, 0.00f, 0.70f, 0.00f)
        )

        assertEquals(setOf(0, 1, 2, 3), unlocked)
    }

    @Test
    fun getUnlockedIndices_masteredAfterLockedItemsStayUnlocked() {
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(0.10f, 0.10f, 0.10f, 0.10f, 0.90f)
        )

        assertEquals(setOf(0, 1, 2, 4), unlocked)
    }

    @Test
    fun getUnlockedIndices_thresholdIsMastered() {
        // 80% is mastered, and does not take up a slot
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(0.80f, 0.79f, 0.79f, 0.79f, 0.79f)
        )

        assertEquals(setOf(0, 1, 2, 3), unlocked)
    }
}
