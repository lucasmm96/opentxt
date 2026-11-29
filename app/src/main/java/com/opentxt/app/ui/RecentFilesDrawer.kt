package com.opentxt.app.ui

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opentxt.app.R
import com.opentxt.app.model.RecentFile

/**
 * Contents of the recents drawer. The drawer itself lives in `EditorScreen` so
 * it can sit above the whole Scaffold.
 */
@Composable
fun RecentFilesDrawer(
    recentFiles: List<RecentFile>,
    onOpen: (RecentFile) -> Unit,
    onRemove: (RecentFile) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(modifier = modifier) {
        Text(
            text = stringResource(R.string.recents_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (recentFiles.isEmpty()) {
            Text(
                text = stringResource(R.string.recents_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
            )
            return@ModalDrawerSheet
        }

        LazyColumn {
            items(recentFiles, key = { it.uri }) { file ->
                RecentFileRow(
                    file = file,
                    onOpen = { onOpen(file) },
                    onRemove = { onRemove(file) },
                )
            }
        }
    }
}

@Composable
private fun RecentFileRow(
    file: RecentFile,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 28.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = file.displayName(),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                // System-provided formatting, so "há 5 minutos" is localised for
                // free rather than hand-rolled per locale.
                text = DateUtils.getRelativeTimeSpanString(
                    file.lastOpened,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS,
                ).toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.recents_remove),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Providers do not always report a display name; fall back to the URI tail. */
private fun RecentFile.displayName(): String =
    name.takeIf { it.isNotBlank() }
        ?: uri.substringAfterLast('/').takeIf { it.isNotBlank() }
        ?: uri
