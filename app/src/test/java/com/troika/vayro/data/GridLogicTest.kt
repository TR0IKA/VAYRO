package com.troika.vayro.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GridLogicTest {
    private fun item(id: Long, page: Int, x: Int, y: Int) =
        HomeItem(id, Containers.HOME, page, x, y, "pkg$id", "Cls")

    @Test
    fun freeCellSkipsOccupied() {
        val cell = GridLogic.findFreeCell(setOf(Cell(0, 0, 0), Cell(0, 1, 0)), 1, 2, 2)
        assertEquals(Cell(0, 0, 1), cell)
    }

    @Test
    fun freeCellIsNullWhenFull() {
        assertNull(GridLogic.findFreeCell(setOf(Cell(0, 0, 0)), 1, 1, 1))
    }

    @Test
    fun freeCellUsesNextPage() {
        assertEquals(Cell(1, 0, 0), GridLogic.findFreeCell(setOf(Cell(0, 0, 0)), 2, 1, 1))
    }

    @Test
    fun reflowMovesOutOfBoundsItems() {
        val result = GridLogic.reflowHome(listOf(item(1, 0, 0, 0), item(2, 0, 4, 0)), 1, 2, 2)
        assertNotNull(result)
        assertEquals(2, result!!.size)
        assertTrue(result.all { it.page == 0 && it.cellX < 2 && it.cellY < 2 })
        assertEquals(2, result.map { Cell(it.page, it.cellX, it.cellY) }.toSet().size)
    }

    @Test
    fun reflowFailsWhenNoRoom() {
        val items = (1L..5L).map { item(it, 0, it.toInt() - 1, 0) }
        assertNull(GridLogic.reflowHome(items, 1, 2, 2))
    }

    @Test
    fun dockCompactsAndRejectsOverflow() {
        val dock = listOf(
            HomeItem(1, Containers.DOCK, 0, 0, 0, "a", "A"),
            HomeItem(2, Containers.DOCK, 0, 5, 0, "b", "B")
        )
        val compact = GridLogic.reflowDock(dock, 3)
        assertEquals(listOf(0, 1), compact!!.map { it.cellX })
        assertNull(GridLogic.reflowDock(dock, 1))
    }

    @Test
    fun dockSlotFindsFirstFree() {
        assertEquals(1, GridLogic.findFreeDockSlot(setOf(0, 2), 3))
        assertNull(GridLogic.findFreeDockSlot(setOf(0, 1, 2), 3))
    }
}
