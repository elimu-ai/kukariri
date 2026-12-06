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
    fun getUnlockedIndices_locksEverythingAfterThirdUnmastered() {
        val unlocked = UnlockHelper.getUnlockedIndices(listOf(0f, 0f, 0f, 0f, 0f))

        assertEquals(setOf(0, 1, 2), unlocked)
    }

    @Test
    fun getUnlockedIndices_masteredBetweenUnmasteredStayUnlocked() {
        // E.g. /θ/, /t/ and /æ/ are being memorized, with mastered /ɪ/, /ə/ and /n/ in between
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(0.00f, 0.00f, 1.00f, 1.00f, 1.00f, 0.00f, 1.00f, 1.00f, 0.00f)
        )

        assertEquals(setOf(0, 1, 2, 3, 4, 5), unlocked)
    }

    @Test
    fun getUnlockedIndices_masteredAfterThirdUnmasteredAreLocked() {
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(0.10f, 0.10f, 0.10f, 0.90f, 1.00f)
        )

        assertEquals(setOf(0, 1, 2), unlocked)
    }

    @Test
    fun getUnlockedIndices_fewerThanThreeUnmasteredUnlocksEverything() {
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(1.00f, 0.10f, 1.00f, 0.10f, 1.00f)
        )

        assertEquals(setOf(0, 1, 2, 3, 4), unlocked)
    }

    @Test
    fun getUnlockedIndices_thresholdIsMastered() {
        // 80% is mastered, so only the 79% items count towards the maximum
        val unlocked = UnlockHelper.getUnlockedIndices(
            listOf(0.80f, 0.79f, 0.79f, 0.79f, 0.79f)
        )

        assertEquals(setOf(0, 1, 2, 3), unlocked)
    }
}
