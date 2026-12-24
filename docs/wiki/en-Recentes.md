[[Português|Recentes]] · [[English|en-Recentes]] · [[Español|es-Recentes]]

# Managing Recent Documents

## What it is

The recent-files list stores up to **10** items. Each item is a `RecentFile`
with:

| Field | Description |
|---|---|
| `uri` | File address (string, from SAF) |
| `name` | File name (display name reported by the provider) |
| `lastOpened` | Time of the last open or of the write as a new file (epoch millis) |

The list is persisted in **DataStore Preferences** as a JSON array.

> When the provider does not report a display name, the row shows the end of the
> URI — and, if not even that exists, the whole URI
> (`RecentFileRow.displayName()`).

## Where the list appears

| Place | How |
|---|---|
| Start screen (`ui/start/StartScreen.kt`) | Inline list, below "New document" and "Open file" |
| Editor drawer (`ui/RecentFilesDrawer.kt`) | Opened by the "Recent files" item in the editor menu |

Both show the same list and the same row (`ui/RecentFileRow.kt`), and in both you
can open and remove items. The drawer has a **back button** (`action_back`) at
the top, which closes it; the start screen has no drawer and no back button,
because the list is already on the screen itself.

> When the list is empty, both places show `recents_empty` in place of the rows.

## Behaviour

### Addition

When a document is **opened**, or when a new file is written (Save As), the
`recordRecent` is called:

- Moves the item to the **front** of the list.
- **Removes duplicates** by URI.
- **Limits to 10 items** (`MAX_ENTRIES`).

> Saving a document that is already in the list does **not** reinsert it or
> reorder it: only a new file enters recents.

### Opening the drawer

Before showing the list, `pruneMissingRecents()` is called:

1. For each entry, the app tries `openInputStream(uri)`.
2. If it cannot read (file deleted or permission expired), the entry is removed
   via `removeAll()`.

> This happens when the drawer opens and when the start screen is composed — not
> on every change — because it touches the `ContentResolver` once per entry.

### Permission persistence

The app uses `PersistableDocumentContracts`, which adds
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION` to the SAF contracts. That allows recent
files to be reopened even after restarting the app or the device.

> If the provider does not support persistent grants, the access dies with the
> Activity. Pruning removes unreadable entries when the drawer opens.

## Limits

| Limit | Value | Source |
|---|---|---|
| Maximum items | 10 | `RecentFilesRepository.MAX_ENTRIES` |
| Persistence | DataStore Preferences | `appDataStore` (name "settings") |

## Example of a JSON record (internal)

```json
[
  {
    "uri": "content://com.example.provider/root/document/123",
    "name": "minha-nota.txt",
    "lastOpened": 1733000000000
  }
]
```

> The JSON is an implementation detail of DataStore Preferences; it is not part of
> the public interface.

## Removal

The user can remove any item with the ✕ icon, both in the editor drawer and in
the start screen list. The item is removed from the DataStore
(`recentFilesRepository.remove`).

> **Note on permissions**: removing an item from the recents list does **not
> revoke** the access permission granted by Android (Storage Access Framework).
> They are two independent things: the record the app keeps and the authorisation
> granted by the system. See [Permissions](en-Permissoes).
