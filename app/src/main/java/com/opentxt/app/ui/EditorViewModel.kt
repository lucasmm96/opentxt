package com.opentxt.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.opentxt.app.R
import com.opentxt.app.data.LanguageRepository
import com.opentxt.app.data.OnboardingRepository
import com.opentxt.app.data.RecentFilesRepository
import com.opentxt.app.data.ThemeRepository
import com.opentxt.app.model.AppLanguage
import com.opentxt.app.model.RecentFile
import com.opentxt.app.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Everything the editor screen renders. Immutable so Compose can diff cheaply,
 * and small enough that recomposition stays cheap even on large documents.
 */
data class EditorState(
    val text: String = "",
    val currentUri: Uri? = null,
    val displayName: String? = null,
    val isDirty: Boolean = false,
    val wordCount: Int = 0,
    val charCount: Int = 0,
    val lineCount: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /**
     * The language the app's own interface is shown in. Also read synchronously
     * by `MainActivity.attachBaseContext`; this copy is what the settings screen
     * ticks.
     */
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    /**
     * Whether the first-run tour has been shown. `null` until the stored value
     * loads, so the tour is never pushed on the strength of a default.
     */
    val hasSeenTutorial: Boolean? = null,
    /**
     * Bumped whenever [text] is replaced wholesale (new, open, restore) rather
     * than typed. The editor watches this to know when to overwrite its own
     * text buffer instead of pushing its buffer back into the ViewModel.
     */
    val documentId: Int = 0,
    /**
     * How the open document is encoded, or `null` when the file is not in a
     * supported encoding. Such a document can still be read and edited, but
     * writing it back would replace the user's encoding with UTF-8, so it is
     * never saved in place.
     */
    val encoding: DocumentEncoding? = null,
) {
    val hasDocument: Boolean get() = currentUri != null

    /** Whether saving may replace the file the document was opened from. */
    val canOverwriteInPlace: Boolean get() = encoding != null

    /** Recomputes the footer counters. Call after any change to [text]. */
    fun withStats(): EditorState = copy(
        wordCount = countWords(text),
        charCount = text.length,
        lineCount = countLines(text),
    )
}

/** One-shot things the UI shows but does not keep in state. */
sealed interface UiEvent {
    data class Message(@param:StringRes val resId: Int, val arg: String? = null) : UiEvent

    /** Emitted after a document was written successfully. */
    data object DocumentSaved : UiEvent

    /**
     * Emitted when a write failed. The UI needs this as a distinct event, not
     * just a message, so it can drop any action it was holding until the save.
     */
    data object SaveFailed : UiEvent
}

/**
 * Owns the editor document. Files are never copied into app storage: the SAF
 * [Uri] is the source of truth and every read/write goes through the
 * ContentResolver, so the user's file stays where they put it.
 */
class EditorViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val themeRepository = ThemeRepository(application)
    private val recentFilesRepository = RecentFilesRepository(application)
    private val languageRepository = LanguageRepository(application)
    private val onboardingRepository = OnboardingRepository(application)

    /**
     * Kept out of [EditorState] on purpose: it changes independently of the
     * document and the editor would otherwise recompose whenever the list does.
     */
    val recentFiles: StateFlow<List<RecentFile>> = recentFilesRepository.recentFiles
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _state = MutableStateFlow(
        EditorState(
            text = savedStateHandle[KEY_TEXT] ?: "",
            currentUri = savedStateHandle.get<String>(KEY_URI)?.let(Uri::parse),
            displayName = savedStateHandle[KEY_NAME],
            isDirty = savedStateHandle[KEY_DIRTY] ?: false,
            encoding = savedStateHandle.get<String>(KEY_ENCODING)?.let(::encodingFromName),
        ).withStats(),
    )
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /**
     * The text as of the last successful read or write. The dirty flag is a
     * comparison against this rather than a one-way latch, so undoing an edit
     * back to the saved content correctly clears the "unsaved" warning.
     */
    private var savedText: String = savedStateHandle[KEY_SAVED_TEXT] ?: ""

    init {
        // Read synchronously: the Activity has already applied this choice to
        // its own resources, so there is nothing to wait for.
        _state.update { it.copy(appLanguage = languageRepository.current()) }

        viewModelScope.launch {
            val stored = themeRepository.themeMode.first()
            _state.update { it.copy(themeMode = stored) }
        }
        viewModelScope.launch {
            val stored = onboardingRepository.hasSeenTutorial.first()
            _state.update { it.copy(hasSeenTutorial = stored) }
        }
    }

    // ---------------------------------------------------------------- editing

    fun onTextChange(newText: String) {
        _state.update { current ->
            current.copy(text = newText, isDirty = newText != savedText).withStats()
        }
        persist()
    }

    /** Clears the editor and forgets the current file. */
    fun newDocument() {
        savedText = ""
        _state.update { current ->
            current.copy(
                text = "",
                currentUri = null,
                displayName = null,
                isDirty = false,
                encoding = null,
                documentId = current.documentId + 1,
            ).withStats()
        }
        persist()
    }

    // ------------------------------------------------------------------- i/o

    /** Reads [uri] and replaces the editor contents with it. */
    fun openDocument(uri: Uri) {
        viewModelScope.launch {
            // Claim the grant before reading. If the read fails we still want the
            // permission on record, and if the grant has lapsed this is where we
            // find out.
            takePersistablePermission(uri)

            // Refuse an oversized document before pulling it across, when the
            // provider is willing to say how big it is. Providers that report no
            // size are still covered: DocumentCodec enforces the same limit while
            // reading.
            val metadata = withContext(Dispatchers.IO) { queryMetadata(uri) }
            if (metadata.size != null && metadata.size > DocumentCodec.MAX_DOCUMENT_BYTES) {
                _events.send(UiEvent.Message(R.string.error_file_too_large, limitInMb()))
                return@launch
            }

            val read = withContext(Dispatchers.IO) { readDocument(uri) }
            if (read == null) {
                _events.send(UiEvent.Message(R.string.error_open_failed))
                // A recents entry pointing at a deleted file should not linger.
                recentFilesRepository.remove(uri.toString())
                return@launch
            }
            val (content, encoding) = when (read) {
                is DocumentRead.Supported -> read.text to read.encoding
                is DocumentRead.UnknownEncoding -> read.text to null
                DocumentRead.TooLarge -> {
                    // The file itself is intact, so it stays in the recents list.
                    _events.send(UiEvent.Message(R.string.error_file_too_large, limitInMb()))
                    return@launch
                }
            }

            savedText = content
            _state.update { current ->
                current.copy(
                    text = content,
                    currentUri = uri,
                    displayName = metadata.name,
                    isDirty = false,
                    encoding = encoding,
                    documentId = current.documentId + 1,
                ).withStats()
            }
            recordRecent(uri, metadata.name)
            persist()
            // Say why this document will not save over itself, before the user
            // finds out by pressing Save.
            if (encoding == null) _events.send(UiEvent.Message(R.string.msg_unknown_encoding))
            // A provider that reports no display name still opens fine; there is
            // just nothing useful to announce.
            metadata.name?.let { _events.send(UiEvent.Message(R.string.msg_opened, it)) }
        }
    }

    /**
     * Writes to the already-open document.
     *
     * @return `false` when there is no file yet, or when the open file is not in
     *   a supported encoding. Either way the caller should ask the user where to
     *   put the document via [saveAs] instead.
     */
    fun save(): Boolean {
        val current = _state.value
        val target = current.currentUri ?: return false
        if (!current.canOverwriteInPlace) {
            // Writing UTF-8 over a file we could not decode would corrupt it.
            _events.trySend(UiEvent.Message(R.string.msg_save_as_required))
            return false
        }
        writeTo(target, isSaveAs = false)
        return true
    }

    /** Writes to [uri] and adopts it as the current document. */
    fun saveAs(uri: Uri) {
        writeTo(uri, isSaveAs = true)
    }

    private fun writeTo(uri: Uri, isSaveAs: Boolean) {
        val snapshot = _state.value.text
        // "Save as" always produces a UTF-8 file; saving in place has to keep the
        // encoding the document arrived in.
        val encoding = if (isSaveAs) DocumentEncoding.UTF_8 else _state.value.encoding
        if (encoding == null) {
            _events.trySend(UiEvent.SaveFailed)
            return
        }
        if (isSaveAs) takePersistablePermission(uri)
        viewModelScope.launch {
            val written = withContext(Dispatchers.IO) {
                writeDocument(uri, DocumentCodec.encode(snapshot, encoding))
            }
            if (!written) {
                _events.send(UiEvent.SaveFailed)
                return@launch
            }
            savedText = snapshot
            val name = if (isSaveAs) {
                withContext(Dispatchers.IO) { queryMetadata(uri).name }
            } else {
                _state.value.displayName
            }
            _state.update { current ->
                current.copy(
                    currentUri = uri,
                    displayName = name,
                    encoding = encoding,
                    // The user may have kept typing while the write was in
                    // flight, so recompute instead of assuming a clean state.
                    isDirty = current.text != snapshot,
                )
            }
            // Only a brand-new file joins the recents list; a plain save of an
            // already-listed document should not reshuffle it.
            if (isSaveAs) recordRecent(uri, name)
            persist()
            _events.send(UiEvent.DocumentSaved)
            _events.send(UiEvent.Message(R.string.msg_saved))
        }
    }

    // ---------------------------------------------------------------- recents

    fun removeRecent(file: RecentFile) {
        viewModelScope.launch { recentFilesRepository.remove(file.uri) }
    }

    /**
     * Drops entries whose file was deleted or moved, or whose permission grant
     * has lapsed. Run when the drawer opens rather than on every change, since
     * it touches the ContentResolver once per entry.
     */
    fun pruneMissingRecents() {
        viewModelScope.launch {
            val missing = withContext(Dispatchers.IO) {
                recentFiles.value
                    .filterNot { isReadable(it.uri.toUri()) }
                    .map { it.uri }
                    .toSet()
            }
            recentFilesRepository.removeAll(missing)
        }
    }

    private suspend fun recordRecent(uri: Uri, name: String?) {
        recentFilesRepository.record(
            RecentFile(
                uri = uri.toString(),
                name = name.orEmpty(),
                lastOpened = System.currentTimeMillis(),
            ),
        )
    }

    private fun isReadable(uri: Uri): Boolean = runCatching {
        val stream = contentResolver().openInputStream(uri) ?: return@runCatching false
        stream.close()
        true
    }.getOrDefault(false)

    // ----------------------------------------------------------------- theme

    fun setThemeMode(mode: ThemeMode) {
        _state.update { it.copy(themeMode = mode) }
        viewModelScope.launch { themeRepository.setThemeMode(mode) }
    }

    // -------------------------------------------------------------- language

    /**
     * Records the interface language. The caller is responsible for rebuilding
     * the Activity, which is what actually applies it.
     */
    fun setAppLanguage(language: AppLanguage) {
        _state.update { it.copy(appLanguage = language) }
        languageRepository.set(language)
    }

    // ------------------------------------------------------------- onboarding

    /** Records that the first-run tour has been shown, so it does not return. */
    fun markTutorialSeen() {
        if (_state.value.hasSeenTutorial == true) return
        _state.update { it.copy(hasSeenTutorial = true) }
        viewModelScope.launch { onboardingRepository.markTutorialSeen() }
    }

    // ------------------------------------------------------------- internals

    /** @return `null` when the document could not be read at all. */
    private fun readDocument(uri: Uri): DocumentRead? = runCatching {
        contentResolver().openInputStream(uri)?.use { DocumentCodec.read(it) }
    }.getOrNull()

    /**
     * Writes [bytes] and confirms they landed. See [DocumentWriter] for why the
     * document has to be read back before the save is reported as successful.
     */
    private fun writeDocument(uri: Uri, bytes: ByteArray): Boolean = DocumentWriter.write(
        bytes = bytes,
        openOutput = { contentResolver().openOutputStream(uri, "wt") },
        openInput = { contentResolver().openInputStream(uri) },
    )

    /** Name and size as reported by the provider; either may be missing. */
    private class DocumentMetadata(val name: String?, val size: Long?)

    private fun queryMetadata(uri: Uri): DocumentMetadata = runCatching {
        contentResolver().query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null,
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@use DocumentMetadata(null, null)
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            DocumentMetadata(
                name = if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                    cursor.getString(nameIndex)
                } else {
                    null
                },
                // Providers are free to report no size, and some report a stale
                // one; it is only ever used as an early refusal, never as the
                // real limit.
                size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    cursor.getLong(sizeIndex)
                } else {
                    null
                },
            )
        }
    }.getOrNull() ?: DocumentMetadata(null, null)

    private fun limitInMb(): String = (DocumentCodec.MAX_DOCUMENT_BYTES / (1024 * 1024)).toString()

    /**
     * Best effort: keeps the grant across process death so a restored session can
     * still save. Providers that hand out non-persistable grants simply throw,
     * which is not an error worth surfacing.
     */
    private fun takePersistablePermission(uri: Uri) {
        runCatching {
            contentResolver().takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
    }

    private fun contentResolver() = getApplication<Application>().contentResolver

    /**
     * Mirrors state into [SavedStateHandle] so the document survives process
     * death, not just rotation.
     *
     * Bundles are capped at roughly 1 MB, and blowing that limit crashes on the
     * save side, so very large documents keep only their file reference. The
     * post-MVP fix is to spill the working copy to a cache file.
     */
    private fun persist() {
        val snapshot = _state.value
        savedStateHandle[KEY_TEXT] = snapshot.text.takeIf { it.length <= MAX_PERSISTED_CHARS }.orEmpty()
        savedStateHandle[KEY_SAVED_TEXT] =
            savedText.takeIf { it.length <= MAX_PERSISTED_CHARS }.orEmpty()
        savedStateHandle[KEY_URI] = snapshot.currentUri?.toString()
        savedStateHandle[KEY_NAME] = snapshot.displayName
        savedStateHandle[KEY_DIRTY] = snapshot.isDirty
        // Restored along with the document: a session that comes back from
        // process death has to save in the encoding the file arrived in.
        savedStateHandle[KEY_ENCODING] = snapshot.encoding?.name
    }

    private companion object {
        const val KEY_TEXT = "editor_text"
        const val KEY_SAVED_TEXT = "editor_saved_text"
        const val KEY_URI = "editor_uri"
        const val KEY_NAME = "editor_name"
        const val KEY_DIRTY = "editor_dirty"
        const val KEY_ENCODING = "editor_encoding"

        /** ~200 KB of UTF-16, comfortably inside the Binder transaction limit. */
        const val MAX_PERSISTED_CHARS = 100_000
    }
}

/** Reads back an encoding persisted in [EditorViewModel.KEY_ENCODING]. */
private fun encodingFromName(name: String): DocumentEncoding? =
    DocumentEncoding.entries.firstOrNull { it.name == name }

/**
 * Single pass, no intermediate list — this runs on every keystroke, so it must
 * not allocate proportional to the document size.
 */
private fun countWords(text: String): Int {
    var words = 0
    var inWord = false
    for (char in text) {
        if (char.isWhitespace()) {
            inWord = false
        } else if (!inWord) {
            inWord = true
            words++
        }
    }
    return words
}

private fun countLines(text: String): Int {
    if (text.isEmpty()) return 0
    var lines = 1
    for (char in text) if (char == '\n') lines++
    return lines
}
