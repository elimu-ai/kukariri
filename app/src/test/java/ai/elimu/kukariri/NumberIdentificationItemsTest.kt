package ai.elimu.kukariri

import org.junit.Assert.assertEquals
import org.junit.Test

class NumberIdentificationItemsTest {

    @Test
    fun numberIdentificationItems_zeroThroughTwenty() {
        assertEquals((0..20).toList(), numberIdentificationItems().map { it.number })
    }

    @Test
    fun numberValues_containsOnlyTheNumber() {
        assertEquals(listOf(12), NumberIdentificationItem(12).numberValues)
    }
}
