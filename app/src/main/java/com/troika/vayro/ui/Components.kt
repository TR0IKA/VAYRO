@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.troika.vayro.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.troika.vayro.VayroApp
import com.troika.vayro.data.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIcon(app: AppInfo, size: Dp) {
    val repo = (LocalContext.current.applicationContext as VayroApp).repo
    val bitmap by produceState<ImageBitmap?>(
        initialValue = remember(app.key) { repo.cachedIcon(app) },
        key1 = app.key
    ) {
        if (value == null) value = withContext(Dispatchers.IO) { repo.icon(app) }
    }
    Box(Modifier.size(size)) {
        bitmap?.let { Image(bitmap = it, contentDescription = null, modifier = Modifier.size(size)) }
    }
}

/** An app icon with an optional label and a long-press menu. */
@Composable
fun AppIconCell(
    app: AppInfo,
    iconSize: Dp,
    showLabel: Boolean,
    onClick: () -> Unit,
    menuItems: List<Pair<Int, () -> Unit>>,
    modifier: Modifier = Modifier,
    labelColor: Color = Color.White
) {
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = { expanded = true }),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppIcon(app, iconSize)
            if (showLabel) {
                Text(
                    text = app.label,
                    color = labelColor,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.7f), blurRadius = 6f)),
                    modifier = Modifier.padding(top = 3.dp, start = 2.dp, end = 2.dp)
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            menuItems.forEach { (labelRes, action) ->
                DropdownMenuItem(
                    text = { Text(stringResource(labelRes)) },
                    onClick = {
                        expanded = false
                        action()
                    }
                )
            }
        }
    }
}
