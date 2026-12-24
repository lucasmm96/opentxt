[[Português|CodificacoesLegadas]] · [[English|en-CodificacoesLegadas]] · [[Español|es-CodificacoesLegadas]]

# Files with Legacy Encodings

## What they are

Legacy files are text files that do **not** use UTF-8, UTF-16 or a BOM.
Common examples:

- Windows-1252 (typical on Windows in Western languages)
- ISO-8859-1 / Latin-1
- Other single-byte encodings

## How OpenTxt handles them

### Reading

1. The app tries to detect a BOM. Without a BOM, it tries strict UTF-8.
2. If strict UTF-8 fails, the app uses the **Windows-1252 over ISO-8859-1**
   mapping (implemented by hand in `DocumentCodec.decodeLegacy`).
3. The result is a `DocumentRead.UnknownEncoding` — the text is displayed, but the
   file is marked as **not overwritable in place**.

### Why UnknownEncoding?

Without a BOM there is no way to know for certain what the original encoding was.
Guessing wrong would corrupt the file. The app chooses to:
- Display the readable content (with the Windows-1252 mapping, which covers the
  real cases of text written on Windows: €, curly quotes, dashes, etc.)
- **Forbid** writing to the original file
- Require "Save as" → writes in UTF-8

### Saving

- **Save** to the original file → **not allowed** for UnknownEncoding.
- **Save as** → writes in **UTF-8** (always).

The app warns the user in both cases:
- On opening: "Unrecognised text encoding. The file was opened, but it can only be saved as a new UTF-8 copy."
- When trying to Save: "This file cannot be overwritten. Choose where to save the UTF-8 copy."

### The Windows-1252 mapping used

| Byte | Windows-1252 | ISO-8859-1 (control) | Result in the app |
|---|---|---|---|
| 0x80 | € | C1 control | € |
| 0x81 | (undefined) | C1 control | C1 control (kept) |
| 0x82 | ‚ | C1 control | ‚ |
| 0x83 | ƒ | C1 control | ƒ |
| ... | ... | ... | ... |
| 0x91 | ‘ | C1 control | ‘ |
| 0x92 | ’ | C1 control | ’ |
| 0x93 | “ | C1 control | “ |
| 0x94 | ” | C1 control | ” |
| 0x95 | • | C1 control | • |
| 0x96 | – | C1 control | – |
| 0x97 | — | C1 control | — |
| 0x98 | ˜ | C1 control | ˜ |
| 0x99 | ™ | C1 control | ™ |
| 0x9A | š | C1 control | š |
| 0x9B | › | C1 control | › |
| 0x9C | œ | C1 control | œ |
| 0x9D | (undefined) | C1 control | C1 control (kept) |
| 0x9E | ž | C1 control | ž |
| 0x9F | Ÿ | C1 control | Ÿ |

The five positions Windows-1252 leaves undefined (`0x81`, `0x8D`, `0x8F`,
`0x90`, `0x9D`) keep their original ISO-8859-1 control character — this
preserves the byte so that "Save as" can reproduce the original without losing data.

### A practical example

Windows-1252 file: `café — “quotes” €` (bytes: `63 61 66 E9 20 97 20 93 71 75 6F 74 65 73 94 20 80`)

1. App reads → decodes as UnknownEncoding → text shown: `café — “quotes” €`
2. User edits and does **Save as** → writes in UTF-8
3. The resulting file is now valid UTF-8

### Known limitations

- Files in Asian encodings (Shift-JIS, GBK, EUC-KR, Big5, etc.)
  without a BOM are not detected correctly — they open as UnknownEncoding and
  show incorrect characters.
- EBCDIC encodings are not supported.
- There is no way to force a specific encoding when opening (no UI for it).

## Good practice

If you work with legacy files, use **Save as** to convert them
to UTF-8. After that, the file will be UTF-8 and can be saved in place
normally.
