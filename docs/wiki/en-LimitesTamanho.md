[[Português|LimitesTamanho]] · [[English|en-LimitesTamanho]] · [[Español|es-LimitesTamanho]]

# File Size Limits

## Read limit: 5 MiB

```
const val MAX_DOCUMENT_BYTES = 5 * 1024 * 1024  // 5,242,880 bytes
```

### Where it is enforced

1. **In `openDocument`** — the app queries the size via `OpenableColumns.SIZE` before
   reading. If the provider reports a size > 5 MiB, the file is refused
   immediately (without trying to read).
2. **In `DocumentCodec.read`** — the limit is enforced **while the stream is being
   read**, not only from the reported size. Providers may report the wrong size
   or no size at all. The codec reads in 64 KiB chunks and stops as soon as
   the running total exceeds the limit.

### Why 5 MiB?

- The whole document becomes a `String` in the editor buffer, mirrored in the
  ViewModel and copied on every keystroke by the word/line count.
- Peak memory runs several times the file size.
- 5 MiB keeps that peak around ~40–60 MB, fitting the ~128 MB heap of low-end
  devices, and is still far above any ordinary text file.

### Behaviour when exceeded

- **Size reported by the provider > 5 MiB** → message:
  `The file is too large to open. The limit is 5 MB.`
- **Stream exceeds 5 MiB while reading** → `DocumentRead.TooLarge` → the same
  message.
- The entry is **not** removed from the recents list (the file stays
  intact in storage).

## Saved state limit: 100,000 characters

```
const val MAX_PERSISTED_CHARS = 100_000
```

### Where it applies

In `EditorViewModel.persist()`, which saves into `SavedStateHandle` (to survive
process death):

- `text` and `savedText` are only persisted if `length <= 100_000`.
- If they go over, they are saved as an empty string (the URI, name, dirty flag and encoding are kept).

### Why it exists

`SavedStateHandle` uses a `Bundle`, which is capped at ~1 MB in the Binder
transaction. UTF-16 (Java `String`) = 2 bytes/character → 100,000 chars ≈ 200 KB, inside
the safe limit.

### Consequence

- **Screen rotation**: no impact — the state stays in the process's memory.
- **Process death** (Android kills the app in the background): if the document
  has > 100,000 characters, the text is **not** restored. The URI, name and
  encoding are restored, but the content comes back empty.
- **Planned fix**: write the working copy to a cache file
  (not implemented yet).

## Find and replace limit

No hard-coded limit — it uses a `StringBuilder` with an initial capacity equal to the
text size. In very large documents there may be memory pressure
during `replaceAll`.

## Summary of the limits

| Limit | Value | Where |
|---|---|---|
| File size (read) | 5 MiB | `DocumentCodec.MAX_DOCUMENT_BYTES` |
| Persisted characters | 100,000 | `EditorViewModel.MAX_PERSISTED_CHARS` |
| Recents | 10 items | `RecentFilesRepository.MAX_ENTRIES` |
