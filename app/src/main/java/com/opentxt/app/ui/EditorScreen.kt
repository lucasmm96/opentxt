package com.opentxt.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opentxt.app.R
import com.opentxt.app.model.ThemeMode
import com.opentxt.app.ui.theme.EditorTextStyle
import kotlinx.coroutines.launch

/** Suggested name for a document that has never been saved. */
private const val DEFAULT_FILE_NAME = "untitled.txt"

/**
 * Where the published privacy policy lives. The same address is recorded in the
 * Play listing, and the app links to it rather than shipping a copy so the two
 * cannot drift apart.
 */
private const val PRIVACY_POLICY_URL = "https://lucasmm96.github.io/opentxt/privacy/"

/** What the user asked for that had to wait on the unsaved-changes dialog. */
private sealed interface PendingAction {
    data object NewDocument : PendingAction
    data object OpenDocument : PendingAction
    data object Exit : PendingAction
    data class OpenIncoming(val uri: Uri) : PendingAction
}

/**
 * Hosts the editor and owns everything that needs an Activity: the SAF
 * launchers, the back handling, the recents drawer and the unsaved-changes
 * dialog.
 */
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    incomingFile: IncomingFile?,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val recentFiles by viewModel.recentFiles.collectAsStateWithLifecycle()
    // LocalResources, not LocalContext.getString: only the former invalidates on
    // a configuration change, so messages pick up a new locale or theme.
    val resources = LocalResources.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // The editor buffer lives up here rather than inside EditorSurface because
    // undo/redo, the keyboard shortcuts and replace-all all need to act on it.
    val textFieldState = rememberTextFieldState(state.text)

    // The action parked behind the unsaved-changes dialog, and the action to run
    // once the "Save" branch of that dialog actually finishes writing.
    var blockedAction by remember { mutableStateOf<PendingAction?>(null) }
    var actionAfterSave by remember { mutableStateOf<PendingAction?>(null) }
    var searchVisible by rememberSaveable { mutableStateOf(false) }

    // Replacing the buffer wholesale is what "a different document" means.
    // Clearing history right after stops Ctrl+Z from reaching back into the
    // file the user just navigated away from.
    LaunchedEffect(state.documentId) {
        if (textFieldState.text.toString() != state.text) {
            textFieldState.setTextAndPlaceCursorAtEnd(state.text)
        }
        textFieldState.undoState.clearHistory()
    }

    // Edits flow one way: field -> ViewModel. Undo, redo and replace-all land on
    // the buffer rather than on EditorState, so they come back through here and
    // isDirty and the counters stay correct without any special casing.
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect(viewModel::onTextChange)
    }

    val openLauncher = rememberLauncherForActivityResult(
        PersistableDocumentContracts.OpenDocument(),
    ) { uri -> if (uri != null) viewModel.openDocument(uri) }

    val createLauncher = rememberLauncherForActivityResult(
        PersistableDocumentContracts.CreateDocument("text/plain"),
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
                    // The failed write may have truncated the file, so retrying
                    // in place is not the only thing worth offering: "save as" is
                    // the one way to get the content out to a file that still
                    // works. Without this the picker is unreachable, because the
                    // callers only launch it when save() answers false, and it
                    // answered true before the write was attempted.
                    val choice = snackbarHostState.showSnackbar(
                        message = resources.getString(R.string.error_save_failed),
                        actionLabel = resources.getString(R.string.action_save_as),
                        duration = SnackbarDuration.Long,
                    )
                    if (choice == SnackbarResult.ActionPerformed) {
                        createLauncher.launch(state.displayName ?: DEFAULT_FILE_NAME)
                    }
                }
            }
        }
    }

    ModalNavigationDrawer(
        modifier = modifier,
        drawerState = drawerState,
        drawerContent = {
            RecentFilesDrawer(
                recentFiles = recentFiles,
                onOpen = { file ->
                    scope.launch { drawerState.close() }
                    // Going through request() means a recents tap gets the same
                    // unsaved-changes prompt as any other way of opening a file.
                    request(PendingAction.OpenIncoming(file.uri.toUri()))
                },
                onRemove = viewModel::removeRecent,
            )
        },
    ) {
        EditorScaffold(
            state = state,
            textFieldState = textFieldState,
            snackbarHostState = snackbarHostState,
            actions = EditorActions(
                onUndo = textFieldState.undoState::undo,
                onRedo = textFieldState.undoState::redo,
                onSave = {
                    if (!viewModel.save()) {
                        createLauncher.launch(state.displayName ?: DEFAULT_FILE_NAME)
                    }
                },
                onNew = { request(PendingAction.NewDocument) },
                onOpen = { request(PendingAction.OpenDocument) },
                onOpenRecents = {
                    // Prune before showing the list so it never offers a file
                    // that has since been deleted.
                    viewModel.pruneMissingRecents()
                    scope.launch { drawerState.open() }
                },
                onSearch = { searchVisible = true },
                onThemeChange = viewModel::setThemeMode,
                onPrivacyPolicy = { context.openWebPage(PRIVACY_POLICY_URL) },
            ),
            modifier = Modifier.imePadding(),
        )
    }

    if (searchVisible) {
        SearchReplaceSheet(
            text = state.text,
            onReplaceAll = { query, replacement, matchCase ->
                replaceAllInBuffer(textFieldState, query, replacement, matchCase)
            },
            onDismiss = { searchVisible = false },
        )
    }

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
                // save() answers false both for a document with no file yet and
                // for one whose encoding must not be written back; either way the
                // user has to pick a destination.
                if (!state.hasDocument || !viewModel.save()) {
                    createLauncher.launch(state.displayName ?: DEFAULT_FILE_NAME)
                }
            },
        )
    }
}

/**
 * Hands [url] to whatever the system uses for web links.
 *
 * The policy is a web page, so it is opened by the browser rather than rendered
 * inside the app: the editor keeps working offline and needs no network
 * permission of its own. A device with no browser to handle the link simply does
 * nothing, which is not worth interrupting the user over.
 */
private fun Context.openWebPage(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
}

/**
 * Applies Replace All through the buffer's own edit pipeline, so the change
 * joins the undo history and flows back to the ViewModel exactly like typed
 * input would.
 */
private fun replaceAllInBuffer(
    textFieldState: TextFieldState,
    query: String,
    replacement: String,
    matchCase: Boolean,
) {
    textFieldState.edit {
        // `this` is the TextFieldBuffer being edited.
        val replaced = SearchReplace.replaceAll(
            text = toString(),
            query = query,
            replacement = replacement,
            matchCase = matchCase,
        )
        replace(0, length, replaced)
    }
}

/**
 * Ctrl+Z / Ctrl+Shift+Z / Ctrl+Y. Handled in the capture phase and consumed, so
 * the text field does not also act on the same press.
 */
private fun handleUndoRedoShortcut(event: KeyEvent, textFieldState: TextFieldState): Boolean {
    if (event.type != KeyEventType.KeyDown || !event.isCtrlPressed) return false
    val undoState = textFieldState.undoState
    return when (event.key) {
        Key.Z -> {
            if (event.isShiftPressed) undoState.redo() else undoState.undo()
            true
        }

        Key.Y -> {
            undoState.redo()
            true
        }

        else -> false
    }
}

private class EditorActions(
    val onUndo: () -> Unit,
    val onRedo: () -> Unit,
    val onSave: () -> Unit,
    val onNew: () -> Unit,
    val onOpen: () -> Unit,
    val onOpenRecents: () -> Unit,
    val onSearch: () -> Unit,
    val onThemeChange: (ThemeMode) -> Unit,
    val onPrivacyPolicy: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorScaffold(
    state: EditorState,
    textFieldState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    actions: EditorActions,
    modifier: Modifier = Modifier,
) {
    var overflowOpen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = actions.onOpenRecents) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = stringResource(R.string.recents_title),
                        )
                    }
                },
                title = {
                    Text(
                        text = state.titleText(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(
                        onClick = actions.onUndo,
                        enabled = textFieldState.undoState.canUndo,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = stringResource(R.string.action_undo),
                        )
                    }
                    IconButton(
                        onClick = actions.onRedo,
                        enabled = textFieldState.undoState.canRedo,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Redo,
                            contentDescription = stringResource(R.string.action_redo),
                        )
                    }
                    IconButton(onClick = actions.onSave) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = stringResource(R.string.action_save),
                        )
                    }
                    IconButton(onClick = actions.onSearch) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.action_search),
                        )
                    }
                    Box {
                        IconButton(onClick = { overflowOpen = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.action_more),
                            )
                        }
                        DropdownMenu(
                            expanded = overflowOpen,
                            onDismissRequest = { overflowOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_new)) },
                                onClick = {
                                    overflowOpen = false
                                    actions.onNew()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.InsertDriveFile,
                                        contentDescription = null,
                                    )
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_open)) },
                                onClick = {
                                    overflowOpen = false
                                    actions.onOpen()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.FolderOpen,
                                        contentDescription = null,
                                    )
                                },
                            )
                            HorizontalDivider()
                            ThemeMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(mode.labelRes())) },
                                    onClick = {
                                        overflowOpen = false
                                        actions.onThemeChange(mode)
                                    },
                                    leadingIcon = {
                                        if (mode == state.themeMode) {
                                            Icon(Icons.Filled.Check, contentDescription = null)
                                        }
                                    },
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_privacy_policy)) },
                                onClick = {
                                    overflowOpen = false
                                    actions.onPrivacyPolicy()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.PrivacyTip,
                                        contentDescription = null,
                                    )
                                },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = { EditorStatusBar(state) },
    ) { contentPadding ->
        EditorSurface(
            textFieldState = textFieldState,
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .onPreviewKeyEvent { handleUndoRedoShortcut(it, textFieldState) },
        )
    }
}

@Composable
private fun EditorSurface(
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
) {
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
