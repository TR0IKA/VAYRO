package com.troika.vayro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.troika.vayro.R
import com.troika.vayro.data.VayroSettings

@Composable
fun DrawerScreen(vm: LauncherViewModel, settings: VayroSettings) {
    val apps by vm.apps.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        val q = query.trim()
        if (q.isEmpty()) apps else apps.filter { it.label.contains(q, ignoreCase = true) }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding()
            .padding(horizontal = 8.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text(stringResource(R.string.search_hint)) },
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { filtered.firstOrNull()?.let { vm.launchApp(it) } }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.columns),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.key }) { app ->
                AppIconCell(
                    app = app,
                    iconSize = settings.iconSizeDp.dp,
                    showLabel = true,
                    onClick = { vm.launchApp(app) },
                    menuItems = listOf(
                        R.string.menu_add_home to { vm.addToHome(app) },
                        R.string.menu_add_dock to { vm.addToDock(app) },
                        R.string.menu_app_info to { vm.showAppInfo(app) }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(settings.iconSizeDp.dp + 32.dp)
                )
            }
        }
    }
}
}
