package com.troika.vayro.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.troika.vayro.R
import com.troika.vayro.VayroApp
import com.troika.vayro.data.AppInfo
import com.troika.vayro.data.Backup
import com.troika.vayro.data.Cell
import com.troika.vayro.data.Containers
import com.troika.vayro.data.GridLogic
import com.troika.vayro.data.HomeItem
import com.troika.vayro.data.VayroSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen { Home, Drawer, Settings }

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val vayro = application as VayroApp
    private val dao = vayro.db.homeDao()
    private val store = vayro.store
    val repo = vayro.repo

    val apps: StateFlow<List<AppInfo>> = repo.apps

    /** Null until the stored settings are loaded, so the grid is never drawn with wrong values. */
    val settings: StateFlow<VayroSettings?> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val items: StateFlow<List<HomeItem>> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _screen = MutableStateFlow(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    val messages = MutableSharedFlow<Int>(extraBufferCapacity = 8)

    init {
        viewModelScope.launch {
            apps.filter { it.isNotEmpty() }.collect { pruneMissing() }
        }
    }

    private suspend fun pruneMissing() {
        dao.getAll().filter { !repo.isInstalled(it.packageName) }.forEach { dao.delete(it.id) }
    }

    fun openDrawer() { _screen.value = Screen.Drawer }
    fun openSettings() { _screen.value = Screen.Settings }
    fun goHome() { _screen.value = Screen.Home }

    fun launchApp(app: AppInfo) {
        if (repo.launch(app)) goHome() else messages.tryEmit(R.string.msg_launch_failed)
    }

    fun showAppInfo(app: AppInfo) = repo.openAppInfo(app)

    fun addToHome(app: AppInfo) {
        viewModelScope.launch {
            val s = store.settings.first()
            val occupied = dao.getAll()
                .filter { it.container == Containers.HOME }
                .map { Cell(it.page, it.cellX, it.cellY) }
                .toSet()
            val cell = GridLogic.findFreeCell(occupied, s.pageCount, s.columns, s.rows)
            if (cell == null) {
                messages.emit(R.string.msg_home_full)
                return@launch
            }
            dao.insert(HomeItem(0, Containers.HOME, cell.page, cell.x, cell.y, app.packageName, app.className))
            messages.emit(R.string.msg_added)
        }
    }

    fun addToDock(app: AppInfo) {
        viewModelScope.launch {
            val slot = freeDockSlot()
            if (slot == null) {
                messages.emit(R.string.msg_dock_full)
                return@launch
            }
            dao.insert(HomeItem(0, Containers.DOCK, 0, slot, 0, app.packageName, app.className))
            messages.emit(R.string.msg_added)
        }
    }

    fun moveToDock(item: HomeItem) {
        viewModelScope.launch {
            val slot = freeDockSlot()
            if (slot == null) {
                messages.emit(R.string.msg_dock_full)
                return@launch
            }
            dao.update(item.copy(container = Containers.DOCK, page = 0, cellX = slot, cellY = 0))
        }
    }

    fun moveToHome(item: HomeItem) {
        viewModelScope.launch {
            val s = store.settings.first()
            val occupied = dao.getAll()
                .filter { it.container == Containers.HOME }
                .map { Cell(it.page, it.cellX, it.cellY) }
                .toSet()
            val cell = GridLogic.findFreeCell(occupied, s.pageCount, s.columns, s.rows)
            if (cell == null) {
                messages.emit(R.string.msg_home_full)
                return@launch
            }
            dao.update(item.copy(container = Containers.HOME, page = cell.page, cellX = cell.x, cellY = cell.y))
        }
    }

    fun removeItem(item: HomeItem) {
        viewModelScope.launch { dao.delete(item.id) }
    }

    private suspend fun freeDockSlot(): Int? {
        val s = store.settings.first()
        val used = dao.getAll().filter { it.container == Containers.DOCK }.map { it.cellX }.toSet()
        return GridLogic.findFreeDockSlot(used, s.dockCount)
    }

    /** Applies settings that change the grid; refuses if existing items would not fit. */
    fun applySettings(new: VayroSettings) {
        viewModelScope.launch {
            val n = new.coerced()
            val all = dao.getAll()
            val home = GridLogic.reflowHome(
                all.filter { it.container == Containers.HOME }, n.pageCount, n.columns, n.rows
            )
            val dock = GridLogic.reflowDock(all.filter { it.container == Containers.DOCK }, n.dockCount)
            if (home == null || dock == null) {
                messages.emit(R.string.msg_not_fit)
                return@launch
            }
            dao.updateAll(home + dock)
            store.replace(n)
        }
    }

    fun setIconSize(value: Int) {
        viewModelScope.launch { store.replace(store.settings.first().copy(iconSizeDp = value)) }
    }

    fun setShowLabels(value: Boolean) {
        viewModelScope.launch { store.replace(store.settings.first().copy(showLabels = value)) }
    }

    fun exportTo(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val context = getApplication<Application>()
                    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
                    val json = Backup.toJson(store.settings.first(), dao.getAll(), version)
                    context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(json.toByteArray()) }
                        ?: error("No output stream")
                    true
                } catch (e: Exception) {
                    false
                }
            }
            messages.emit(if (ok) R.string.msg_export_ok else R.string.msg_export_fail)
        }
    }

    fun importFrom(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val context = getApplication<Application>()
                    val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
                        ?: error("No input stream")
                    val data = Backup.fromJson(text)
                    dao.replaceAll(data.items)
                    store.replace(data.settings)
                    pruneMissing()
                    true
                } catch (e: Exception) {
                    false
                }
            }
            messages.emit(if (ok) R.string.msg_import_ok else R.string.msg_import_fail)
        }
    }
}
