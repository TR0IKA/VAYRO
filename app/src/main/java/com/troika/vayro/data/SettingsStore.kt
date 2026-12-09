package com.troika.vayro.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class VayroSettings(
    val columns: Int = 5,
    val rows: Int = 6,
    val pageCount: Int = 3,
    val iconSizeDp: Int = 56,
    val showLabels: Boolean = true,
    val dockCount: Int = 5
) {
    fun coerced() = copy(
        columns = columns.coerceIn(3, 7),
        rows = rows.coerceIn(3, 8),
        pageCount = pageCount.coerceIn(1, 9),
        iconSizeDp = iconSizeDp.coerceIn(40, 80),
        dockCount = dockCount.coerceIn(3, 6)
    )
}

private val Context.settingsDataStore by preferencesDataStore(name = "vayro_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val COLUMNS = intPreferencesKey("columns")
        val ROWS = intPreferencesKey("rows")
        val PAGES = intPreferencesKey("page_count")
        val ICON_SIZE = intPreferencesKey("icon_size_dp")
        val LABELS = booleanPreferencesKey("show_labels")
        val DOCK = intPreferencesKey("dock_count")
    }

    val settings: Flow<VayroSettings> = context.settingsDataStore.data.map { it.toSettings() }

    suspend fun replace(value: VayroSettings) {
        val n = value.coerced()
        context.settingsDataStore.edit { p ->
            p[Keys.COLUMNS] = n.columns
            p[Keys.ROWS] = n.rows
            p[Keys.PAGES] = n.pageCount
            p[Keys.ICON_SIZE] = n.iconSizeDp
            p[Keys.LABELS] = n.showLabels
            p[Keys.DOCK] = n.dockCount
        }
    }

    private fun Preferences.toSettings(): VayroSettings {
        val d = VayroSettings()
        return VayroSettings(
            columns = this[Keys.COLUMNS] ?: d.columns,
            rows = this[Keys.ROWS] ?: d.rows,
            pageCount = this[Keys.PAGES] ?: d.pageCount,
            iconSizeDp = this[Keys.ICON_SIZE] ?: d.iconSizeDp,
            showLabels = this[Keys.LABELS] ?: d.showLabels,
            dockCount = this[Keys.DOCK] ?: d.dockCount
        ).coerced()
    }
}
