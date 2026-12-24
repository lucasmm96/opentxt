[[Português|LimitesConhecidas]] · [[English|en-LimitesConhecidas]] · [[Español|es-LimitesConhecidas]]

# Known Limitations

These are real, documented limitations of the app, based on the code:

## 1. Documents > 100,000 characters do not survive process death

- **Cause**: `Bundle` is capped at ~1 MB. The Java `String` uses 2 bytes/character → 100,000 characters ≈ 200 KB (UTF-16). The code deliberately does not persist texts above 100,000 characters into `SavedStateHandle` (`MAX_PERSISTED_CHARS = 100_000`).
- **Effect**: screen rotation works (state in the process's memory). Process death (Android kills the app in the background) loses the content held in memory. The URI, name and encoding are restored, but the text comes back empty.
- **Future fix (not implemented)**: spill the working copy to a cache file.

## 2. Documents > 5 MiB cannot be opened

- **Cause**: `MAX_DOCUMENT_BYTES = 5 * 1024 * 1024`. The whole text is a `String` in the editor, mirrored in the ViewModel, copied on every keystroke by the counter. 5 MiB keeps peak memory at ~40–60 MB, fitting devices with ~128 MB of heap.
- **Effect**: the file is refused on opening (error message). The entry is not removed from recents (the file is intact).
- **Alternative**: none — there is no streaming/paging.

## 3. Encodings without a BOM are read-only

- **Cause**: without a BOM, the app has no way to know for certain what the original encoding was. Guessing wrong would corrupt the file.
- **Effect**: the app opens it as `UnknownEncoding` and uses the Windows-1252 mapping over ISO-8859-1 to display the text. The user can edit, but can only save via "Save as" (always UTF-8). The original file is not altered.
- **Alternative**: convert the file to UTF-8 (Save as) and reopen it.

## 4. Search is literal only

- **Cause**: `SearchReplace` has no regex, has no next/previous match navigation, and does not highlight matches in the text.
- **Effect**: the user can find and replace literal text, with a case-sensitive option. No regex support or match navigation.
- **Alternative**: use another tool for regex.

## 5. No backup/versioning

- **Cause**: the app overwrites the original file. There is no version history and no automatic backup.
- **Effect**: on saving, the previous content is lost.
- **Alternative**: keep backup copies by hand (see section 9.2 of the privacy policy).

## 6. Recents depend on persistent grants

- **Cause**: the app uses `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. If the provider does not support it, the permission dies with the Activity.
- **Effect**: recent files may fail to reopen later. Pruning detects this and removes the entries.
- **Alternative**: none — it depends on the provider.

## 7. No cloud sync

- **Cause**: the app has no account and no backend of its own. The network is
  used only to request and show the Google AdMob ads.
- **Effect**: no synchronisation of files or settings between devices.
- **Alternative**: none.

## 8. No support for Asian encodings

- **Cause**: without a BOM, the app only supports UTF-8 and Windows-1252/ISO-8859-1. There is no Shift-JIS, GBK, EUC-KR, Big5, EBCDIC, etc.
- **Effect**: legacy Asian files without a BOM open as UnknownEncoding with incorrect characters.
- **Alternative**: save them as UTF-8 in another tool and reopen.

## 9. Recents limited to 10 items

- **Cause**: `MAX_ENTRIES = 10` in `RecentFilesRepository`.
- **Effect**: after 10 files, the oldest is discarded.

## 10. No search highlighting

- **Cause**: there is no rendering of match highlighting in the editor.
- **Effect**: the user cannot see where the matches are in the text.

## 11. No match navigation shortcuts

- **Cause**: there is no next/previous match.
- **Effect**: the user cannot jump between occurrences.

## 12. Dependence on compatible providers

- **Cause**: SAF providers that do not implement `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` or do not report size may have problems.
- **Effect**: recents may fail; size limits may not be enforced before reading.

## 13. Mirroring the text into the ViewModel costs something per keystroke

- **Cause**: every change to the `TextFieldState` is converted to a `String` and
  sent to the ViewModel (`EditorScreen.kt:140`), so that the counters and the
  dirty flag stay live. The counting functions themselves
  (`countWords`/`countLines`, `EditorViewModel.kt:478-501`) are single-pass and
  allocation-free — the cost is the `toString()` of the whole buffer, not the
  counting.
- **Effect**: in multi-megabyte documents there may be UI lag. The code documents
  this as a "residual cost".
