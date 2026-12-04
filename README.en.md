# OpenTxt

A small, offline, no-nonsense text editor for Android. Opens `.txt` and other
plain-text files straight from wherever they live, using the Storage Access
Framework — no permissions, no import step, no copy left behind in app storage.

## What is OpenTxt?

OpenTxt is a simple text editor for Android. It lets you create, open, edit,
and save plain-text files (like `.txt`, `.md`, `.json`, `.xml`, `.js`, `.html`,
and more) directly from your device storage or cloud storage providers — no
accounts, no internet, no ads.

## The problem it solves

Most Android text editors either require broad storage permissions, copy your
files into their own private folders, or need an internet connection. OpenTxt
was built to do one thing well: edit text files where they already are, using
Android's built-in file picker. You pick a file, you edit it, you save it back
to the same place. Nothing else.

## Who is it for?

- Anyone who needs to edit text files on Android — notes, code snippets,
  configuration files, Markdown, CSV, logs, scripts.
- People who prefer a lightweight, distraction-free editor that works offline.
- Users who want full control over where their files live.

## What you can do

**Editing**
- Full-screen monospace editor with live word, character, and line counts
- Undo / redo, including hardware keyboard shortcuts (`Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`)
- Find and replace — literal matching, live match count, optional case sensitivity
- Theme: light, dark, or follow system — remembered across launches

**Files**
- New / Open / Save / Save-as, all through Android's system file picker
- Recent files — the last ten, in a drawer, with relative timestamps
- Opens files sent from other apps (file managers, email, browsers) via "Open with" / "Edit with"
- Unsaved-changes guard on new, open, recents, back button, and incoming files
- Editor contents survive screen rotation and process death

## Getting started

1. Install the app (from Google Play or a trusted source).
2. Open the app — you'll see a blank editor.
3. Tap the menu (☰) → **Open** to pick an existing file, or **New** to start fresh.
4. Edit your text. The footer shows live word / character / line counts.
5. Tap **Save** to write back to the same file, or **Save as** to pick a new location.

No account, no login, no internet required.

## Key characteristics

| Feature | Detail |
|---|---|
| **Offline** | No internet permission declared |
| **No ads** | No analytics, no tracking, no crash reporting |
| **Permissions** | None — uses Android's Storage Access Framework (per-file grants) |
| **Storage** | Files never copied into app storage; edits go straight to the source |
| **Encodings** | UTF-8, UTF-8 with BOM, UTF-16 LE/BE (with BOM); legacy files opened read-only |
| **Max file size** | 5 MiB (enforced while reading) |
| **Recent files** | Last 10, persisted locally, auto-pruned if file disappears |
| **Languages** | Portuguese (BR), English, Spanish |
| **minSdk / targetSdk** | 26 / 36 |

## Relevant limitations for users

- **Files larger than 5 MiB** cannot be opened.
- **Documents over 100,000 characters** are not saved in the temporary state that
  survives process death (rotation is fine; only process death loses the working
  copy of a very large file).
- **Legacy encodings** (e.g., Windows-1252, ISO-8859-1) without a byte order mark
  are opened for reading only — saving them would change the encoding to UTF-8,
  so the app requires "Save as" to a new file.
- **Search is literal only** — no regular expressions, no next/previous match
  navigation, matches not highlighted in the text.
- **No cloud sync** — OpenTxt does not sync files or settings across devices.
- **No backup** — Saving overwrites the file; there is no version history.

## More information

- **Privacy policy**: [https://lucasmm96.github.io/opentxt/privacy/](https://lucasmm96.github.io/opentxt/privacy/) (also linked from the app menu)
- **Source code**: [GitHub](https://github.com/lucasmm96/opentxt)
- **Technical documentation (Wiki)**: [GitHub Wiki](https://github.com/lucasmm96/opentxt/wiki)

## Contact & Contribution

- **Email**: contato.lmmapps@outlook.com.br
- **GitHub**: [lucasmm96/opentxt](https://github.com/lucasmm96/opentxt)
  - Issues and pull requests are welcome.
  - The project follows a conventional commit style; see the commit history for examples.

---

**Other languages**: [Português](README.md) · [Español](README.es.md)