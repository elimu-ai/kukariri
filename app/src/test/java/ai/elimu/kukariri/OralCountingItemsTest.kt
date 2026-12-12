package ai.elimu.kukariri

import org.junit.Assert.assertEquals
import org.junit.Test

class OralCountingItemsTest {

    @Test
    fun oralCountingItems_countToTwoThroughTwenty() {
        assertEquals((2..20).toList(), oralCountingItems().map { it.countTo })
    }

    @Test
    fun numberValues_startAtOne() {
        assertEquals(listOf(1, 2, 3, 4, 5), OralCountingItem(5).numberValues)
    }
}
