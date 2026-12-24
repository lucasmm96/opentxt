[[Português|LimitesEscrita]] · [[English|en-LimitesEscrita]] · [[Español|es-LimitesEscrita]]

# Read and Write Limitations

## Reading

### Confirmed by the code

1. **5 MiB maximum size** — enforced via `DocumentCodec.read(stream, limit)`.
   - If the provider reports a size > 5 MiB, the file is refused before reading.
   - If the provider reports no size, the limit is enforced while reading the stream.
   - Files exactly at the limit are read; one byte more is refused.

2. **Size check before reading** — `openDocument()` queries
   `OpenableColumns.SIZE` on the provider before opening the stream.

3. **Read failure** — if `openInputStream(uri)` returns `null` or throws
   an exception, `readDocument()` returns `null`, the app shows
   `error_open_failed` ("Could not open the file.") and removes the entry from
   recents.

4. **Recents persist for files unreadable because of size** — on `TooLarge`,
   the entry is **not** removed from recents (the file is intact).

### Not confirmed

- No limit on the number of open documents.
- No specification of the provider's error rate.

## Writing

### Confirmed by the code

1. **Write mode `"wt"`** — `openOutputStream(uri, "wt")` truncates the file
   before writing. Mode `"w"` would be no different on Android
   (`MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`).

2. **Post-write check** — `DocumentWriter.write()` writes and then reads the
   file back to compare it with the expected content. If it does not match:
   - Provider out of space → failure.
   - Provider drops the tail → failure.
   - Provider refuses the read-back → success (the write may have worked).

3. **Failure with no backup** — if the app cannot open the URI for writing, the
   operation fails immediately. There is no saving to a temporary file
   and no atomic replace via SAF.

4. **UTF-8 as the fallback** — "Save as" always writes in UTF-8, regardless of the
   original encoding.

5. **Attempted grant persistence** — `takePersistableUriPermission` is
   called on a best-effort basis (`runCatching`). If the provider does not support
   persistent grants, it throws an exception that is silently ignored.

### Not confirmed

- No size limit for writing (writes are unlimited through SAF).
- No automatic retry policy on network/provider failures.
- No output compression.

## Special cases

### File larger than what can be read, but smaller than 5 MiB

- Read successfully (the limit is 5 MiB).

### File larger than 5 MiB

- Refused on opening.
- Does it not enter recents? No — it does not enter because it does not open.

### File with an incorrect reported size

- The app does not trust the reported size. It enforces the limit during `read()`.

### File that does not allow a read-back after writing

- `DocumentWriter.contentMatches` returns `true` if `readBytes()` fails or
  returns `null` (the write already happened; reporting an error would be worse).
