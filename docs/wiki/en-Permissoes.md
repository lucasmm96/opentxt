[[Português|Permissoes]] · [[English|en-Permissoes]] · [[Español|es-Permissoes]]

# Permissions and File Access

## Permissions declared in the manifest

**No dangerous permissions.** The manifest declares only:

```xml
<manifest ...>
    <!-- nenhuma permissão de armazenamento ou internet -->
</manifest>
```

- No `READ_EXTERNAL_STORAGE`
- No `WRITE_EXTERNAL_STORAGE`
- No `INTERNET`
- No `MANAGE_EXTERNAL_STORAGE`

## How access works

### Storage Access Framework (SAF)

1. The user chooses a file via the **system picker** (`ACTION_OPEN_DOCUMENT` /
   `ACTION_CREATE_DOCUMENT`).
2. Android grants the app **temporary permission** for that specific `Uri`.
3. The app uses `contentResolver.openInputStream(uri)` / `openOutputStream(uri)`.

The permission is **per file**, not broad.

### Persistent permission (recents)

For the recents list to work after the app is closed/restarted:

1. The app uses `PersistableDocumentContracts` (a re-implementation of the stock
   contracts) which adds `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`.
2. When opening/creating a file, the app calls:
   ```kotlin
   contentResolver.takePersistableUriPermission(
       uri,
       Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
   )
   ```
3. If the provider supports it, the permission survives process death.

> If the provider does **not** support persistent grants, the permission dies
> with the Activity. The app ignores the error silently. When trying to reopen
> later, `pruneMissingRecents` detects that the file is not readable and removes
> the entry from the list.

### Incoming intents (`ACTION_VIEW` / `ACTION_EDIT`)

When another app sends a file via "Open with" / "Edit with":

- `MainActivity` (`singleTask`) receives it via `onNewIntent`.
- The `Uri` arrives in `Intent.data` with the MIME `text/*` (and some generic
  ones).
- The app reads the file using the same SAF pipeline.
- The permission granted is the intent's — typically **not persistent**.
- If the user saves, the app requests a persistent permission if it is a "Save
  as".

## What the app CANNOT do

- Scan the storage (no `QUERY_ALL_PACKAGES`, no direct access to the file
  system).
- Access files without the user choosing via the picker.
- Sync/back up files (no `INTERNET`, no account).
- Revoke the system permission when removing from the recents list.

> **Important**: removing a file from the recents list **deletes only the app's
> record** (URI, name, date). The **Android permission remains valid** until it
> is revoked manually in the system settings or the app is uninstalled.

## Permissions table

| Type | Status | Details |
|---|---|---|
| `READ_EXTERNAL_STORAGE` | Not declared | |
| `WRITE_EXTERNAL_STORAGE` | Not declared | |
| `INTERNET` | Not declared | 100% offline app |
| `MANAGE_EXTERNAL_STORAGE` | Not declared | |
| SAF grants | Per file | Via `ACTION_OPEN_DOCUMENT` / `ACTION_CREATE_DOCUMENT` |
| Persistable grants | Best effort | `takePersistableUriPermission` if the provider supports it |
| Incoming intents | Implicit | `Intent.data` with a temporary grant |
