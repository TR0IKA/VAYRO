package com.troika.vayro.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupTest {
    @Test
    fun roundTripKeepsSettingsAndItems() {
        val settings = VayroSettings(columns = 4, rows = 5, pageCount = 2, iconSizeDp = 60, showLabels = false, dockCount = 4)
        val items = listOf(
            HomeItem(7, Containers.HOME, 1, 2, 3, "com.a", "com.a.Main"),
            HomeItem(8, Containers.DOCK, 0, 1, 0, "com.b", "com.b.Main")
        )
        val data = Backup.fromJson(Backup.toJson(settings, items, "1.0.0"))
        assertEquals(settings, data.settings)
        assertEquals(items.map { it.copy(id = 0) }, data.items)
    }

    @Test
    fun itemsOutsideTheGridAreDropped() {
        val settings = VayroSettings(columns = 3, rows = 3, pageCount = 1)
        val items = listOf(HomeItem(1, Containers.HOME, 0, 6, 0, "x", "X"))
        assertEquals(0, Backup.fromJson(Backup.toJson(settings, items, "1.0.0")).items.size)
    }

    @Test
    fun rejectsNewerFormat() {
        val json = """{"app":"VAYRO","format":99,"settings":{},"items":[]}"""
        assertThrows(IllegalArgumentException::class.java) { Backup.fromJson(json) }
    }

    @Test
    fun rejectsForeignFile() {
        assertThrows(IllegalArgumentException::class.java) { Backup.fromJson("""{"hello":1}""") }
        assertThrows(IllegalArgumentException::class.java) { Backup.fromJson("not json") }
    }
}
