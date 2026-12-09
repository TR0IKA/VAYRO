package com.troika.vayro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.troika.vayro.R
import com.troika.vayro.data.AppInfo
import com.troika.vayro.data.Containers
import com.troika.vayro.data.HomeItem
import com.troika.vayro.data.VayroSettings

@Composable
fun HomeScreen(vm: LauncherViewModel, settings: VayroSettings) {
    val items by vm.items.collectAsStateWithLifecycle()
    val apps by vm.apps.collectAsStateWithLifecycle()
    val byKey = remember(apps) { apps.associateBy { it.key } }
    val byPackage = remember(apps) { apps.groupBy { it.packageName }.mapValues { it.value.first() } }
    val resolve: (HomeItem) -> AppInfo? = { byKey["${it.packageName}/${it.className}"] ?: byPackage[it.packageName] }

    val homeItems = items.filter { it.container == Containers.HOME }
    val dockItems = items.filter { it.container == Containers.DOCK }
    val pagerState = rememberPagerState { settings.pageCount }
    var dragSum by remember { mutableFloatStateOf(0f) }

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragSum = 0f },
                    onDragEnd = { if (dragSum < -100f) vm.openDrawer() },
                    onDragCancel = { dragSum = 0f },
                    onVerticalDrag = { _, amount -> dragSum += amount }
                )
            }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            HomePage(page, homeItems, settings, resolve, vm)
        }

        if (settings.pageCount > 1) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(settings.pageCount) { index ->
                    val active = index == pagerState.currentPage
                    Box(
                        Modifier
                            .padding(3.dp)
                            .size(if (active) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (active) 0.95f else 0.45f))
                    )
                }
            }
        }

        Dock(dockItems, settings, resolve, vm)
    }
}

@Composable
private fun HomePage(
    page: Int,
    allItems: List<HomeItem>,
    settings: VayroSettings,
    resolve: (HomeItem) -> AppInfo?,
    vm: LauncherViewModel
) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onLongPress = { vm.openSettings() }) }
    ) {
        val cellW = maxWidth / settings.columns
        val cellH = maxHeight / settings.rows
        allItems.filter { it.page == page }.forEach { item ->
            val app = resolve(item) ?: return@forEach
            AppIconCell(
                app = app,
                iconSize = settings.iconSizeDp.dp,
                showLabel = settings.showLabels,
                onClick = { vm.launchApp(app) },
                menuItems = listOf(
                    R.string.menu_remove to { vm.removeItem(item) },
                    R.string.menu_to_dock to { vm.moveToDock(item) },
                    R.string.menu_app_info to { vm.showAppInfo(app) }
                ),
                modifier = Modifier
                    .offset(x = cellW * item.cellX, y = cellH * item.cellY)
                    .size(cellW, cellH)
            )
        }
    }
}

@Composable
private fun Dock(
    dockItems: List<HomeItem>,
    settings: VayroSettings,
    resolve: (HomeItem) -> AppInfo?,
    vm: LauncherViewModel
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(8.dp)
    ) {
        for (slot in 0 until settings.dockCount) {
            val item = dockItems.firstOrNull { it.cellX == slot }
            val app = item?.let(resolve)
            Box(
                Modifier
                    .weight(1f)
                    .height(settings.iconSizeDp.dp + 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (item != null && app != null) {
                    AppIconCell(
                        app = app,
                        iconSize = settings.iconSizeDp.dp,
                        showLabel = false,
                        onClick = { vm.launchApp(app) },
                        menuItems = listOf(
                            R.string.menu_remove to { vm.removeItem(item) },
                            R.string.menu_to_home to { vm.moveToHome(item) },
                            R.string.menu_app_info to { vm.showAppInfo(app) }
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
