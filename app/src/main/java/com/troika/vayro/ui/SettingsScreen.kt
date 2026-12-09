package com.troika.vayro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.troika.vayro.R
import com.troika.vayro.data.VayroSettings
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    vm: LauncherViewModel,
    s: VayroSettings,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: ""
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.systemBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)

        Section(R.string.section_home) {
            Stepper(R.string.columns, s.columns) { vm.applySettings(s.copy(columns = it)) }
            Stepper(R.string.rows, s.rows) { vm.applySettings(s.copy(rows = it)) }
            Stepper(R.string.pages, s.pageCount) { vm.applySettings(s.copy(pageCount = it)) }
            var size by remember(s.iconSizeDp) { mutableFloatStateOf(s.iconSizeDp.toFloat()) }
            Text(stringResource(R.string.icon_size) + ": " + size.roundToInt() + " dp")
            Slider(
                value = size,
                onValueChange = { size = it },
                onValueChangeFinished = { vm.setIconSize(size.roundToInt()) },
                valueRange = 40f..80f
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.show_labels), Modifier.weight(1f))
                Switch(checked = s.showLabels, onCheckedChange = { vm.setShowLabels(it) })
            }
        }

        Section(R.string.section_dock) {
            Stepper(R.string.dock_slots, s.dockCount) { vm.applySettings(s.copy(dockCount = it)) }
        }

        Section(R.string.section_backup) {
            Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.export_settings))
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.import_settings))
            }
        }

        Section(R.string.section_about) {
            Text(stringResource(R.string.version_label, version))
            Text(stringResource(R.string.authors_label))
        }
    }
}

@Composable
private fun Section(titleRes: Int, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.padding(top = 20.dp)) {
        Text(
            stringResource(titleRes).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(6.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
private fun Stepper(labelRes: Int, value: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(labelRes), Modifier.weight(1f))
        FilledTonalIconButton(onClick = { onChange(value - 1) }) { Text("−") }
        Text(value.toString(), Modifier.width(36.dp), textAlign = TextAlign.Center)
        FilledTonalIconButton(onClick = { onChange(value + 1) }) { Text("+") }
    }
}
