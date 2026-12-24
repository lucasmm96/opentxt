[[Português|Erros]] · [[English|en-Erros]] · [[Español|es-Erros]]

# Error Handling and Exceptional Situations

## UI events

The ViewModel emits events through a `Channel` (not through a StateFlow, so that they are not re-emitted on every recomposition). The events:

| Event | When | UI |
|---|---|---|
| `UiEvent.Message` | Error or information (e.g. "File opened: …", "Unrecognised text encoding…") | Snackbar |
| `UiEvent.DocumentSaved` | A document was written successfully | Runs the pending action (e.g. the awaited "save") |
| `UiEvent.SaveFailed` | The write failed | Snackbar "Could not save the file." with a "Save as" action |

## Specific handling

### Open failure

Message: `Could not open the file.` (`error_open_failed`).

Additional behaviour: if the file was in recents, the entry is removed.

### File too large

Message: `The file is too large to open. The limit is 5 MB.` (`error_file_too_large`).

The file is not removed from recents.

### Save failure (write)

Message: `Could not save the file.` (`error_save_failed`).

`DocumentWriter` confirms the content by reading it back. If the read-back returns bytes **different** from what was written, the event is `UiEvent.SaveFailed`. If the read-back itself fails (the provider refuses or the stream breaks), the write is considered successful: it has already happened, and reporting a failure there would be worse than not confirming.

In the response to `SaveFailed`, the app suggests "Save as" — the write may indeed have run out of space (the file may be truncated), and "Save as" is the only way to get the content into a valid file.

### Saving a document in an unknown encoding

Message: `This file cannot be overwritten. Choose where to save the UTF-8 copy.` (`msg_save_as_required`). `save()` returns `false`; the caller opens the file creation picker.

### Opening a file in UnknownEncoding

Message on opening: `Unrecognised text encoding. The file was opened, but it can only be saved as a new UTF-8 copy.` (`msg_unknown_encoding`). The document opens, it can be edited, but it can only be saved via "Save as".

## Save failure flow when there are unsaved changes

When the user chooses "Save" in the unsaved-changes guard and the write fails:

1. `actionAfterSave` is cleared (`UiEvent.SaveFailed` clears it).
2. The snackbar offers "Save as".
3. Choosing "Save as" opens the picker; the new URI replaces the current one.

## Recents

- **Manual removal** — in the drawer, the ✕ icon per file.
- **Automatic pruning** — when the drawer opens, the app checks whether each file is still readable (`isReadable`) and removes the ones that are not. A file removed from recents by the app does **not** revoke the access permission granted by the system.

## Configuration data corruption

If the DataStore data (theme, recents) is corrupted:

- `ThemeRepository` and `RecentFilesRepository` catch `IOException` and fall back to the default (`emptyPreferences()` / empty list). The app keeps working, and a later write repairs it.

## Persistent permission error

`takePersistableUriPermission` is called with `runCatching` — if the provider does not support it, the error is ignored. The app continues without the persistent permission; the recents list may fail to reopen a file later, and pruning removes the entry.
