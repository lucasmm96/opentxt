package com.opentxt.app.ui.start

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opentxt.app.R
import com.opentxt.app.ui.EditorViewModel
import com.opentxt.app.ui.PersistableDocumentContracts
import com.opentxt.app.ui.RecentFileRow

/**
 * The home screen: start a document, open a file, or pick up a recent one.
 *
 * It is only ever shown with an empty document — [com.opentxt.app.ui.OpentxtApp]
 * closes the document before popping back to here — so none of these actions
 * needs the unsaved-changes prompt the editor has.
 */
@Composable
fun StartScreen(
    viewModel: EditorViewModel,
    onDocumentReady: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recentFiles by viewModel.recentFiles.collectAsStateWithLifecycle()

    // Prune before showing the list, so it never offers a file that has since
    // been deleted. The editor's drawer does the same when it opens.
    LaunchedEffect(Unit) { viewModel.pruneMissingRecents() }

    val openLauncher = rememberLauncherForActivityResult(
        PersistableDocumentContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.openDocument(uri)
            onDocumentReady()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                        )
                    }
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Button(
                onClick = {
                    viewModel.newDocument()
                    onDocumentReady()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                    contentDescription = null,
                )
                Text(
                    text = stringResource(R.string.start_new_document),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            FilledTonalButton(
                onClick = { openLauncher.launch(arrayOf("text/*")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderOpen,
                    contentDescription = null,
                )
                Text(
                    text = stringResource(R.string.start_open_file),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            Text(
                text = stringResource(R.string.recents_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 28.dp, bottom = 4.dp),
            )

            if (recentFiles.isEmpty()) {
                Text(
                    text = stringResource(R.string.recents_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                LazyColumn {
                    items(recentFiles, key = { it.uri }) { file ->
                        RecentFileRow(
                            file = file,
                            onOpen = {
                                viewModel.openDocument(file.uri.toUri())
                                onDocumentReady()
                            },
                            onRemove = { viewModel.removeRecent(file) },
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
