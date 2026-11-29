package com.opentxt.app.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.PluralsRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opentxt.app.R
import com.opentxt.app.model.ThemeMode
import com.opentxt.app.ui.theme.EditorTextStyle

/** Suggested name for a document that has never been saved. */
private const val DEFAULT_FILE_NAME = "untitled.txt"

/** What the user asked for that had to wait on the unsaved-changes dialog. */
private sealed interface PendingAction {
    data object NewDocument : PendingAction
    data object OpenDocument : PendingAction
    data object Exit : PendingAction
    data class OpenIncoming(val uri: Uri) : PendingAction
}

/**
 * Hosts the editor and owns everything that needs an Activity: the SAF
 * launchers, the back handling and the unsaved-changes dialog.
 */
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    incomingFile: IncomingFile?,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // LocalResources, not LocalContext.getString: only the former invalidates on
    // a configuration change, so messages pick up a new locale or theme.
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }

    // The action parked behind the unsaved-changes dialog, and the action to run
    // once the "Save" branch of that dialog actually finishes writing.
    var blockedAction by remember { mutableStateOf<PendingAction?>(null) }
    var actionAfterSave by remember { mutableStateOf<PendingAction?>(null) }

    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) viewModel.openDocument(uri) }

    val createLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) {
            viewModel.saveAs(uri)
        } else {
            // The user backed out of the system picker.
            actionAfterSave = null
        }
    }

    fun run(action: PendingAction) {
        when (action) {
            PendingAction.NewDocument -> viewModel.newDocument()
            PendingAction.OpenDocument -> openLauncher.launch(arrayOf("text/*"))
            PendingAction.Exit -> onExit()
            is PendingAction.OpenIncoming -> viewModel.openDocument(action.uri)
        }
    }

    /** Runs [action] now, or asks about unsaved changes first. */
    fun request(action: PendingAction) {
        if (state.isDirty) blockedAction = action else run(action)
    }

    BackHandler { request(PendingAction.Exit) }

    // Files pushed in from other apps (file managers, mail clients…).
    LaunchedEffect(incomingFile) {
        incomingFile?.let { request(PendingAction.OpenIncoming(it.uri)) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> snackbarHostState.showSnackbar(
                    if (event.arg != null) {
                        resources.getString(event.resId, event.arg)
                    } else {
                        resources.getString(event.resId)
                    },
                )

                UiEvent.DocumentSaved -> {
                    actionAfterSave?.let(::run)
                    actionAfterSave = null
                }

                UiEvent.SaveFailed -> {
                    actionAfterSave = null
                    snackbarHostState.showSnackbar(resources.getString(R.string.error_save_failed))
                }
            }
        }
    }

    EditorScaffold(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = EditorActions(
            onTextChange = viewModel::onTextChange,
            onNew = { request(PendingAction.NewDocument) },
            onOpen = { request(PendingAction.OpenDocument) },
            onSave = {
                if (!viewModel.save()) {
                    createLauncher.launch(state.displayName ?: DEFAULT_FILE_NAME)
                }
            },
            onThemeChange = viewModel::setThemeMode,
        ),
        modifier = modifier.imePadding(),
    )

    blockedAction?.let { action ->
        UnsavedChangesDialog(
            displayName = state.displayName ?: stringResource(R.string.untitled),
            onCancel = { blockedAction = null },
            onDiscard = {
                blockedAction = null
                run(action)
            },
            onSave = {
                blockedAction = null
                actionAfterSave = action
                if (state.hasDocument) {
                    viewModel.save()
                } else {
                    createLauncher.launch(state.displayName ?: DEFAULT_FILE_NAME)
                }
            },
        )
    }
}

private class EditorActions(
    val onTextChange: (String) -> Unit,
    val onNew: () -> Unit,
    val onOpen: () -> Unit,
    val onSave: () -> Unit,
    val onThemeChange: (ThemeMode) -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorScaffold(
    state: EditorState,
    snackbarHostState: SnackbarHostState,
    actions: EditorActions,
    modifier: Modifier = Modifier,
) {
    var themeMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.titleText(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(onClick = actions.onNew) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                            contentDescription = stringResource(R.string.action_new),
                        )
                    }
                    IconButton(onClick = actions.onOpen) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = stringResource(R.string.action_open),
                        )
                    }
                    IconButton(onClick = actions.onSave) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = stringResource(R.string.action_save),
                        )
                    }
                    Box {
                        IconButton(onClick = { themeMenuOpen = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Brightness6,
                                contentDescription = stringResource(R.string.action_theme),
                            )
                        }
                        DropdownMenu(
                            expanded = themeMenuOpen,
                            onDismissRequest = { themeMenuOpen = false },
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(mode.labelRes())) },
                                    onClick = {
                                        actions.onThemeChange(mode)
                                        themeMenuOpen = false
                                    },
                                    leadingIcon = {
                                        if (mode == state.themeMode) {
                                            Icon(Icons.Filled.Check, contentDescription = null)
                                        }
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
        bottomBar = { EditorStatusBar(state) },
    ) { contentPadding ->
        EditorSurface(
            state = state,
            onTextChange = actions.onTextChange,
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize(),
        )
    }
}

@Composable
private fun EditorSurface(
    state: EditorState,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textFieldState = rememberTextFieldState(state.text)

    // Only overwrite the buffer when a *different* document is loaded. Normal
    // typing must not round-trip through the ViewModel and back, or the cursor
    // would fight the user on every keystroke.
    LaunchedEffect(state.documentId) {
        if (textFieldState.text.toString() != state.text) {
            textFieldState.setTextAndPlaceCursorAtEnd(state.text)
        }
    }

    // Edits flow one way: field -> ViewModel.
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { onTextChange(it) }
    }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
    ) {
        if (textFieldState.text.isEmpty()) {
            Text(
                text = stringResource(R.string.editor_placeholder),
                style = EditorTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        BasicTextField(
            state = textFieldState,
            textStyle = EditorTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun EditorStatusBar(state: EditorState) {
    Surface(tonalElevation = 3.dp) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StatusCount(R.plurals.status_words, state.wordCount)
                StatusCount(R.plurals.status_chars, state.charCount)
                StatusCount(R.plurals.status_lines, state.lineCount)
            }
        }
    }
}

@Composable
private fun StatusCount(@PluralsRes resId: Int, count: Int) {
    Text(
        text = pluralStringResource(resId, count, count),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}

@Composable
private fun UnsavedChangesDialog(
    displayName: String,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.dialog_unsaved_title)) },
        text = { Text(stringResource(R.string.dialog_unsaved_message, displayName)) },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.dialog_cancel))
                }
                TextButton(onClick = onDiscard) {
                    Text(stringResource(R.string.dialog_discard))
                }
            }
        },
    )
}

@Composable
private fun EditorState.titleText(): String {
    val name = displayName ?: stringResource(R.string.untitled)
    return if (isDirty) "$name •" else name
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.SYSTEM -> R.string.theme_system
}
