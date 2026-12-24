[[Português|Codificacoes]] · [[English|en-Codificacoes]] · [[Español|es-Codificacoes]]

# Text Encodings and Identification Rules

## Supported encodings

The app identifies and handles the following encodings:

| Encoding | Charset | BOM | How it reaches the app | How it leaves |
|---|---|---|---|---|
| **UTF-8** | StandardCharsets.UTF_8 | Optional (0xEF 0xBB 0xBF) | Detected automatically | If it was already UTF-8 it is kept; if it was another encoding and the user chooses "Save as", it is written as UTF-8 |
| **UTF-8 with BOM** | StandardCharsets.UTF_8 | Required (3 bytes) | Detected via the BOM | Keeps the BOM when writing |
| **UTF-16 LE** | StandardCharsets.UTF_16LE | Optional (2 bytes: 0xFF 0xFE) | Detected via the BOM | Keeps the BOM when writing |
| **UTF-16 BE** | StandardCharsets.UTF_16BE | Optional (2 bytes: 0xFE 0xFF) | Detected via the BOM | Keeps the BOM when writing |

## How detection works

1. **BOM detection** (`DocumentCodec.detectBom`): checks the first bytes
   of the file.
   - `0xEF 0xBB 0xBF` → UTF-8 BOM (3 bytes)
   - `0xFF 0xFE` → UTF-16 LE (2 bytes)
   - `0xFE 0xFF` → UTF-16 BE (2 bytes)

2. **No BOM** → The app tries to decode as strict UTF-8 (`decodeStrict`):
   - If it succeeds → UTF-8 (with or without a BOM, depending on what was there).
   - If it fails → it decodes with the Windows-1252 mapping over ISO-8859-1
     (`decodeLegacy`) and the result is `DocumentRead.UnknownEncoding`.

3. `decodeLegacy` is total — it maps all 256 byte values, without producing
   U+FFFD — so the path with no BOM always ends in `Supported` (UTF-8) or in
   `UnknownEncoding`. There is never a third case.

## Legacy files (Windows-1252, ISO-8859-1)

- When the app finds bytes that do not form a valid UTF-8 sequence and there is no BOM,
  it uses a hand-written Windows-1252 mapping over ISO-8859-1 (`WINDOWS_1252_HIGH`).
- That mapping covers the `0x80`-`0x9F` positions, where ISO-8859-1 has C1
  controls and Windows-1252 has printable characters (euro sign €, curly quotes, dashes,
  at signs, etc.).
- If the file has a BOM, the source encoding is kept.
- If the file does **not** have a BOM and is not UTF-8, it is opened as
  `UnknownEncoding` — **"read-only"**.

## Saving with a different encoding

- **Save in place** (`save()`): only works when the encoding is known —
  that is, `DocumentRead.Supported`, which is what becomes `EditorState.encoding`. In
  `UnknownEncoding` the state holds `encoding = null`, so `save()` sends the
  message "This file cannot be overwritten…" and returns `false`, and the caller
  opens the file creation picker.
- **Save as** (`saveAs()`): **always** writes the file as UTF-8. The decoded
  content (even from a legacy encoding) is converted to UTF-8.

## Detection limitations

- "Guessing" single-byte legacy encodings (CP437, pure Latin-1,
  etc.) are not supported — without a BOM, UTF-8 or Windows-1252+ISO-8859-1 is
  assumed.
- Delphi / Kylix legacy (`CP437`, `CP850`) is not supported.
- Documents that start with random bytes (no BOM) may be opened as
  UnknownEncoding if the strict UTF-8 read fails.

## Finding out the encoding once the file is open

- There is no dedicated visual encoding indicator in the interface.
- When a file is opened in `UnknownEncoding`, the app shows the message
  "Unrecognised text encoding. The file was opened, but it can only be saved as
  a new UTF-8 copy." on opening, and "This file cannot be overwritten. Choose where
  to save the UTF-8 copy." when trying to save.
- The current document's encoding lives in the internal state (`EditorState.encoding`),
  but it is not rendered as a separate UI element.
