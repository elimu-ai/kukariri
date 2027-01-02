package ai.elimu.kukariri

import org.junit.Assert.assertEquals
import org.junit.Test

class OneToOneCorrespondenceItemsTest {

    @Test
    fun oneToOneCorrespondenceItems_oneThroughTwentyObjects() {
        assertEquals((1..20).toList(), oneToOneCorrespondenceItems().map { it.objectCount })
    }

    @Test
    fun numberValues_containsOnlyTheObjectCount() {
        assertEquals(listOf(5), OneToOneCorrespondenceItem(5).numberValues)
    }
}
