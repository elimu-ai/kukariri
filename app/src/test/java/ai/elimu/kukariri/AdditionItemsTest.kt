package ai.elimu.kukariri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdditionItemsTest {

    @Test
    fun additionItems_allFactsWithSumUpToTen() {
        val items = additionItems()

        assertEquals(45, items.map { it.numberValues }.distinct().size)
        assertTrue(items.all { it.firstAddend >= 1 && it.secondAddend >= 1 })
        assertTrue(items.all { it.firstAddend + it.secondAddend <= 10 })
    }

    @Test
    fun additionItems_easiestSumsFirst() {
        assertEquals(
            listOf(listOf(1, 1), listOf(1, 2), listOf(2, 1)),
            additionItems().take(3).map { it.numberValues }
        )
    }

    @Test
    fun numberValues_keepsAddendOrder() {
        assertEquals(listOf(2, 3), AdditionItem(2, 3).numberValues)
    }
}
