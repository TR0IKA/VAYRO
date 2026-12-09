package com.troika.vayro.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class BackupData(val settings: VayroSettings, val items: List<HomeItem>)

object Backup {
    const val FORMAT_VERSION = 1

    fun toJson(settings: VayroSettings, items: List<HomeItem>, appVersion: String): String {
        val root = JSONObject()
        root.put("app", "VAYRO")
        root.put("format", FORMAT_VERSION)
        root.put("appVersion", appVersion)
        val so = JSONObject()
        so.put("columns", settings.columns)
        so.put("rows", settings.rows)
        so.put("pageCount", settings.pageCount)
        so.put("iconSizeDp", settings.iconSizeDp)
        so.put("showLabels", settings.showLabels)
        so.put("dockCount", settings.dockCount)
        root.put("settings", so)
        val arr = JSONArray()
        for (item in items) {
            val o = JSONObject()
            o.put("container", item.container)
            o.put("page", item.page)
            o.put("cellX", item.cellX)
            o.put("cellY", item.cellY)
            o.put("packageName", item.packageName)
            o.put("className", item.className)
            arr.put(o)
        }
        root.put("items", arr)
        return root.toString(2)
    }

    /** Throws IllegalArgumentException for files that are not a supported VAYRO backup. */
    fun fromJson(text: String): BackupData {
        try {
            val root = JSONObject(text)
            require(root.optString("app") == "VAYRO") { "Not a VAYRO backup" }
            val format = root.optInt("format", -1)
            require(format in 1..FORMAT_VERSION) { "Unsupported backup format: $format" }
            val data = migrate(root, format)

            val so = data.optJSONObject("settings") ?: JSONObject()
            val d = VayroSettings()
            val settings = VayroSettings(
                columns = so.optInt("columns", d.columns),
                rows = so.optInt("rows", d.rows),
                pageCount = so.optInt("pageCount", d.pageCount),
                iconSizeDp = so.optInt("iconSizeDp", d.iconSizeDp),
                showLabels = so.optBoolean("showLabels", d.showLabels),
                dockCount = so.optInt("dockCount", d.dockCount)
            ).coerced()

            val items = mutableListOf<HomeItem>()
            val arr = data.optJSONArray("items") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val container = o.optString("container")
                val pkg = o.optString("packageName")
                val cls = o.optString("className")
                if (pkg.isEmpty() || cls.isEmpty()) continue
                val page = o.optInt("page", 0)
                val x = o.optInt("cellX", 0)
                val y = o.optInt("cellY", 0)
                val valid = when (container) {
                    Containers.HOME -> page in 0 until settings.pageCount &&
                        x in 0 until settings.columns && y in 0 until settings.rows
                    Containers.DOCK -> x in 0 until settings.dockCount
                    else -> false
                }
                if (valid) items += HomeItem(0, container, page, x, y, pkg, cls)
            }
            return BackupData(settings, items)
        } catch (e: JSONException) {
            throw IllegalArgumentException("Invalid backup file", e)
        }
    }

    /** Upgrades older backup formats to the current one. Format 1 is current, so nothing to change yet. */
    private fun migrate(root: JSONObject, from: Int): JSONObject = root
}
