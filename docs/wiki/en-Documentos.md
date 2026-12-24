[[Português|Documentos]] · [[English|en-Documentos]] · [[Español|es-Documentos]]

# Creating, Opening, Editing and Saving Documents

## Concept: the document URI is the source of truth

No document is copied into the app. The document `Uri` (obtained from the system
picker) is the only source of truth. All read/write operations go through the
`ContentResolver`:

- **Read:** `contentResolver.openInputStream(uri)`
- **Write:** `contentResolver.openOutputStream(uri, "wt")`

The `"wt"` mode truncates: saving a shorter document does not leave the tail of
the previous content behind.

## Opening a document

1. The user picks **Open** — the "Open file" button on the start screen, the
   "Open" item in the editor's menu, a recent file (on the start screen or in the
   editor's drawer) — or receives a file from another app.
2. `openDocument(uri)` is called.
3. The app takes the persistent permission for the URI (if available).
4. The app queries the file metadata (`DISPLAY_NAME`, `SIZE`) via
   `ContentResolver.query`.
5. If the reported size (when available) exceeds the limit, it aborts with an
   error message.
6. The document is read via `DocumentCodec.read(stream)`.
7. If the read fails, it shows "Could not open the file." and removes the entry
   from the recents list (if applicable).
8. The decoded content replaces the editor buffer, `documentId` is incremented
   (which makes the editor buffer be replaced — see
   [Architecture](en-Arquitetura)), and the entry is recorded in recents (moved
   to the front, without duplicating).

## Editing

- The editor text is a `TextFieldState` (Compose). Every edit made in the field
  (typing, pasting, undo, redo, replacement) flows back to the ViewModel via
  `snapshotFlow`.
- `isDirty` is a comparison: `text != savedText`. Returning to the saved content
  clears the unsaved-changes warning.

## Saving

### Save (same file)

`viewModel.save()`:

- If no document is open (`currentUri == null`) → returns `false`; the caller
  opens the file-creation picker.
- If the document was opened in an unknown encoding → sends the message
  "This file cannot be overwritten. Choose where to save the UTF-8 copy." and
  returns `false`; the caller opens the picker.
- Otherwise, it writes to the document URI (keeping the original encoding) and
  confirms that the content matched.

### Save as (new file)

The file-creation picker opens; the chosen URI is passed to
`viewModel.saveAs(uri)`. The document is **always** written in UTF-8 (even if the
original had another encoding). The new URI becomes the current document.

### Overwrite

On save, the source file is **overwritten** (it holds the new version). There is
no version history.

## "Save" flow with a document that has no URI

"Save" action when there is no URI → opens the file-creation picker.

## Opening files received from other apps

The app accepts `ACTION_VIEW` / `ACTION_EDIT` intents with `data scheme="content"`
and `text/*` MIME, plus some generic types (`application/json`,
`application/xml`, `application/javascript`). Those files are opened
automatically in the editor (with the same unsaved-changes protection).
