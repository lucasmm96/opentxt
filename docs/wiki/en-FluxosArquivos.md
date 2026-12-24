[[Português|FluxosArquivos]] · [[English|en-FluxosArquivos]] · [[Español|es-FluxosArquivos]]

# File Creation and Saving Flows

## Overview of the flows

OpenTxt uses the **Storage Access Framework (SAF)** exclusively. There is no
direct filesystem access, no `READ/WRITE_EXTERNAL_STORAGE` permissions.

### Custom SAF contracts

The app uses `PersistableDocumentContracts` — a reimplementation of the stock
`OpenDocument` / `CreateDocument` contracts — which adds
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. That lets the file access permission
survive process death, essential for the recent-files list to still work days
later.

## Flow: New Document

```mermaid
flowchart TD
    A[User taps New] --> B{isDirty?}
    B -->|Yes| C[Dialog: Unsaved changes]
    B -->|No| D[newDocument()]
    C -->|Discard| D
    C -->|Save| E[Saves via save()/saveAs()]
    E -->|Success| D
    C -->|Cancel| F[Cancelled]
    D --> G[Editor cleared, documentId++]
```

`newDocument()`:
- Clears `savedText = ""`
- Updates state: `text = ""`, `currentUri = null`, `displayName = null`,
  `isDirty = false`, `encoding = null`, `documentId++`
- Persists the empty state

## Flow: Open Document

```mermaid
flowchart TD
    A[User taps Open or picks a recent] --> B[SAF picker opens]
    B --> C{URI returned?}
    C -->|No| D[Cancelled]
    C -->|Yes| E[takePersistableUriPermission]
    E --> F[queryMetadata: name, size]
    F --> G{size > limit?}
    G -->|Yes| H[Error: file too large]
    G -->|No| I[DocumentCodec.read(stream)]
    I --> J{Read ok?}
    J -->|No| K[Error + remove from recents]
    J -->|Yes| L[encoding supported?]
    L -->|Yes| M[State = Supported]
    L -->|No| N[State = UnknownEncoding]
    M --> O[Update state + recents]
    N --> O
```

If the encoding is not supported (UnknownEncoding), the file opens for
reading/editing, but **cannot be saved in place** — "Save as" is mandatory.

## Flow: Save (same file)

```mermaid
flowchart TD
    A[User taps Save] --> B{currentUri?}
    B -->|No| C[Opens CreateDocument → saveAs]
    B -->|Yes| D{canOverwriteInPlace?}
    D -->|No| E[Message: save as required → CreateDocument]
    D -->|Yes| F[writeDocument(uri, bytes)]
    F --> G{Write + read-back ok?}
    G -->|No| H[SaveFailed + snackbar with Save as]
    G -->|Yes| I[savedText = snapshot]
    I --> J[Updates isDirty comparing text vs snapshot]
    J --> K[DocumentSaved event]
```

> The `"wt"` mode in `openOutputStream` truncates before writing.
> `DocumentWriter.write` reads the file back and compares it byte by byte to
> confirm that the write succeeded.

## Flow: Save as (new file)

```mermaid
flowchart TD
    A[Save as or Save when there is no URI] --> B[CreateDocument picker]
    B --> C{URI returned?}
    C -->|No| D[Cancelled → actionAfterSave = null]
    C -->|Yes| E[takePersistablePermission]
    E --> F[writeDocument(uri, bytes in UTF-8)]
    F --> G{Success?}
    G -->|No| H[SaveFailed + snackbar Save as]
    G -->|Yes| I[Adopts the new URI as current]
    I --> J[Records in recents]
    J --> K[DocumentSaved]
```

## Flow: Receiving a file from another app

- `MainActivity` is `singleTask`. New intents arrive via `onNewIntent`.
- The intent is converted into `IncomingFile(uri, token)` — the `token`
  increments on every delivery, so re-sending the same file counts as a new
  request and forces a re-read.
- `EditorScreen` observes `incomingFile` and calls `request(OpenIncoming(uri))`,
  which goes through the unsaved-changes protection.

## Flow: Unsaved-changes protection

When `isDirty == true` and the user asks for a destructive action (New, Open,
Exit, open recent, open received file):

1. `blockedAction` receives the pending action.
2. The unsaved-changes dialog appears.
3. **Save** → `actionAfterSave = blockedAction`, tries `save()`; if it fails
   (no URI or unsupported encoding), it opens `CreateDocument`; on completion
   (`DocumentSaved`), it runs `actionAfterSave`.
4. **Discard** → runs the blocked action immediately.
5. **Cancel** → clears `blockedAction`, nothing happens.
