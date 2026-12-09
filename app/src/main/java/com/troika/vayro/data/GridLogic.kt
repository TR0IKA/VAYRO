package com.troika.vayro.data

data class Cell(val page: Int, val x: Int, val y: Int)

object GridLogic {

    fun findFreeCell(occupied: Set<Cell>, pages: Int, cols: Int, rows: Int): Cell? {
        for (page in 0 until pages) {
            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    val cell = Cell(page, x, y)
                    if (cell !in occupied) return cell
                }
            }
        }
        return null
    }

    fun findFreeDockSlot(occupied: Set<Int>, count: Int): Int? =
        (0 until count).firstOrNull { it !in occupied }

    /** Moves items that fall outside the new grid into free cells. Returns null if everything does not fit. */
    fun reflowHome(items: List<HomeItem>, pages: Int, cols: Int, rows: Int): List<HomeItem>? {
        fun inBounds(item: HomeItem) = item.page < pages && item.cellX < cols && item.cellY < rows
        val kept = items.filter { inBounds(it) }
        val moving = items.filterNot { inBounds(it) }
            .sortedWith(compareBy<HomeItem>({ it.page }, { it.cellY }, { it.cellX }))
        val occupied = kept.map { Cell(it.page, it.cellX, it.cellY) }.toMutableSet()
        val result = kept.toMutableList()
        for (item in moving) {
            val cell = findFreeCell(occupied, pages, cols, rows) ?: return null
            occupied += cell
            result += item.copy(page = cell.page, cellX = cell.x, cellY = cell.y)
        }
        return result
    }

    /** Keeps dock items inside the new slot count. Returns null if there are more items than slots. */
    fun reflowDock(items: List<HomeItem>, count: Int): List<HomeItem>? {
        if (items.size > count) return null
        val sorted = items.sortedBy { it.cellX }
        if (sorted.all { it.cellX < count }) return sorted
        return sorted.mapIndexed { index, item -> item.copy(cellX = index, cellY = 0, page = 0) }
    }
}
