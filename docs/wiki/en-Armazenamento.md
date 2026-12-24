[[Português|Armazenamento]] · [[English|en-Armazenamento]] · [[Español|es-Armazenamento]]

# Local Storage and Document Provider Behaviour

## Storage architecture

OpenTxt **does not store** documents inside the app. A document's whole lifecycle
happens outside the app:

```
[File in the user's device storage]     ──[SAF Uri]──>  [OpenTxt]
                                          │            │
                                          │            │
                                  read(InputStream)   write(OutputStream)
```

### Reading

1. The app receives a URI via SAF (`content://...`).
2. `contentResolver.openInputStream(uri)` returns an `InputStream`.
3. `DocumentCodec.read(stream)` decodes the bytes into text (with BOM/encoding
   autodetect).
4. The `InputStream` and the `Decoder` are closed (use { ... }).

### Writing

1. The app receives a URI (the current one or a new one via "Save as").
2. `contentResolver.openOutputStream(uri, "wt")` returns an `OutputStream` in
   **truncate** mode (`wt`).
3. `DocumentCodec.encode(text, encoding)` serialises the text into bytes.
4. `DocumentWriter.write(bytes, openOutput, openInput)` writes, flushes, then
   reads back and compares. If confirmed, `savedText` is updated.
5. `outputStream.flush()`, `outputStream.close()` finishes.

### `"wt"` mode is mandatory

`openOutputStream(uri, "wt")` truncates the file before writing. According to the
code (`DocumentWriter`), `"w"` is not better: on Android,
`ParcelFileDescriptor.parseMode` maps both `"w"` and `"wt"` to
`MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`. `"wt"` is used for clarity and
to make the intent to truncate explicit — without truncating, saving a document
shorter than the previous one would leave the tail of the old content in the
file.

What remains as a mitigation is the read-back confirmation
(`DocumentWriter.write`), which detects a truncated or partial write.

### Document providers

The app works with:

- **Android internal storage** (app bundles).
- **External SD card** (if available and with SAF).
- **Cloud providers** (Google Drive, Dropbox, OneDrive, etc.) that implement
  Storage Access Framework.
- **Proprietary providers** of files (.txt, .md, settings, etc.).

The app **does not work** with providers that:
- Do not support `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` (recents fail).
- Do not report the file size (the app continues; the limit is then applied
  while reading the stream, and a file that is too large is rejected with the
  same message).
- Reject the `MIMETYPE text/*` (but accept other types via a generic intent).

### Write confirmation flow

`DocumentWriter.write()` has two phases:

1. **Write** — writes the bytes via `openOutput().write(bytes); flush()`.
2. **Confirmation** — reads with `openInput().readBytes().contentEquals(expected)`.

Possible results:

| Phase 1 | Phase 2 | Result |
|---|---|---|
| Success | Success | Save confirmed. |
| Success | Read failure | `SaveFailed` event + "Save as" snackbar. |
| Write failure | N/A | `SaveFailed` event. |

> If the read-back fails (the provider refuses or the stream is broken), the app
> still considers the write to have happened — the content has already been
> written. Reporting a failure would be worse for the user than accepting that
> the write occurred, but the content may have been truncated by the provider.

## Automatic backup

Not configured in the manifest:

```
android:allowBackup="false"
```

This prevents Android from including the app's data (preferences, etc.) in
Google Drive/PC backups when the user switches device or reinstalls.

> The information stored is little and all local: the theme preference, the
> recents list and the record that the first-use tour has already been seen (in
> DataStore), plus the language chosen for the interface (in `SharedPreferences` —
> see [Settings](en-Preferencias)). The content of documents is **never** copied
> into the app, so there is nothing to back up.

## Transfer between devices

There is no support. When the user switches device:

1. Uninstalling the app removes all permissions and local data.
2. Reinstall and open a new file via the picker.
3. The recents list, the theme preference, the chosen language and the tour
   record **are not restored**.

## Tips for provider developers

- **Support for `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`** is essential for the
  recents list to work after a restart.
- **Consistency in `readBytes()`** after a write: if the provider supports it,
  the write confirmation will succeed.
- **Do not silence `IOException`** when trying to read the file back after a
  write — that masks real errors.
