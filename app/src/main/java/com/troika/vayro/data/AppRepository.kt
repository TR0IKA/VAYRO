package com.troika.vayro.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class AppInfo(val packageName: String, val className: String, val label: String) {
    val key: String get() = "$packageName/$className"
}

class AppRepository(context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val pm = context.packageManager
    private val user: UserHandle = Process.myUserHandle()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private val iconCache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.asAndroidBitmap().byteCount
    }

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = changed(packageName)
        override fun onPackageAdded(packageName: String, user: UserHandle) = changed(packageName)
        override fun onPackageChanged(packageName: String, user: UserHandle) = changed(packageName)
        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) =
            packageNames.forEach { changed(it) }
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) =
            packageNames.forEach { changed(it) }
    }

    init {
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        refresh()
    }

    private fun changed(packageName: String) {
        iconCache.snapshot().keys
            .filter { it.startsWith("$packageName/") }
            .forEach { iconCache.remove(it) }
        refresh()
    }

    fun refresh() {
        scope.launch {
            mutex.withLock { _apps.value = loadApps() }
        }
    }

    private fun loadApps(): List<AppInfo> =
        launcherApps.getActivityList(null, user)
            .map { AppInfo(it.applicationInfo.packageName, it.componentName.className, it.label.toString()) }
            .sortedBy { it.label.lowercase() }

    fun launch(app: AppInfo): Boolean = try {
        launcherApps.startMainActivity(ComponentName(app.packageName, app.className), user, null, null)
        true
    } catch (e: Exception) {
        false
    }

    fun openAppInfo(app: AppInfo) {
        try {
            launcherApps.startAppDetailsActivity(ComponentName(app.packageName, app.className), user, null, null)
        } catch (e: Exception) {
            // The system refused to open the details screen; nothing else to do.
        }
    }

    fun isInstalled(packageName: String): Boolean = try {
        pm.getPackageInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    fun cachedIcon(app: AppInfo): ImageBitmap? = iconCache.get(app.key)

    fun icon(app: AppInfo): ImageBitmap? {
        iconCache.get(app.key)?.let { return it }
        val intent = Intent().setComponent(ComponentName(app.packageName, app.className))
        val info = launcherApps.resolveActivity(intent, user) ?: return null
        val bitmap = info.getIcon(0).toBitmap(ICON_PX, ICON_PX).asImageBitmap()
        iconCache.put(app.key, bitmap)
        return bitmap
    }

    private companion object {
        const val ICON_PX = 192
    }
}
