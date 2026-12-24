package com.opentxt.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
    onClose: () -> Unit,
    onOpen: (RecentFile) -> Unit,
    onRemove: (RecentFile) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 20.dp),
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                )
            }
            Text(
                text = stringResource(R.string.recents_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }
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
                    modifier = Modifier.padding(start = 28.dp, end = 8.dp),
                )
            }
        }
    }
}
