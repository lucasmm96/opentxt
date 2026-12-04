# opentxt

A small, offline, no-nonsense text editor for Android. Opens `.txt` and other
plain-text files straight from wherever they live, using the Storage Access
Framework — no permissions, no import step, no copy left behind in app storage.

## Stack

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM — `ViewModel` + `StateFlow`, no DI framework |
| Persistence | DataStore Preferences (theme + recent files) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |
| AGP / Gradle / Kotlin | 9.5.3 / 9.9.3 / 2.3.21 |

## Features

**Editing**

- Full-screen monospace editor
- Undo / redo, with `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y` on a hardware keyboard
- Find and replace — literal matching, live match count, optional case sensitivity
- Live word, character and line count in the footer
- Theme: light, dark, or follow system — persisted across launches

**Files**

- New / Open / Save / Save-as, all through SAF (`OpenDocument`, `CreateDocument`)
- Recent files — the last ten, in a drawer, each with a relative timestamp
- Accepts `ACTION_VIEW` / `ACTION_EDIT` for `content://` text files from other apps
- Unsaved-changes guard on new, open, recents, back and incoming files
- Editor contents survive rotation and process death

## Project layout

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt                     # entry point, window setup, incoming intents
├── data/
│   ├── AppDataStore.kt                 # the one DataStore instance
│   ├── RecentFilesRepository.kt        # recent files, JSON-encoded
│   └── ThemeRepository.kt              # theme preference
├── model/
│   ├── RecentFile.kt                   # uri + name + last opened
│   └── ThemeMode.kt                    # LIGHT / DARK / SYSTEM
└── ui/
    ├── EditorScreen.kt                 # app bar, editor, drawer, sheet, dialogs
    ├── EditorViewModel.kt              # EditorState + SAF reads/writes
    ├── IncomingFile.kt                 # a file pushed in by another app
    ├── PersistableDocumentContracts.kt # SAF contracts that request persistable grants
    ├── RecentFilesDrawer.kt            # drawer contents
    ├── SearchReplace.kt                # pure find/replace logic
    ├── SearchReplaceSheet.kt           # bottom sheet UI
    └── theme/                          # Colors, Typography, Theme
```

## How files are read and written

Documents are never copied into the app. The SAF `Uri` is the single source of
truth and every operation goes through `ContentResolver`:

- read — `contentResolver.openInputStream(uri)`
- write — `contentResolver.openOutputStream(uri, "wt")`

The `"wt"` mode matters: it truncates, so saving a shorter document does not
leave the tail of the previous content behind.

Read and write permissions are granted by the system picker for the specific
file the user chose. The app declares **no** dangerous permissions — no
`READ_EXTERNAL_STORAGE`, no `WRITE_EXTERNAL_STORAGE`.

## Undo / redo

Undo is Compose's own, not a hand-rolled snapshot list. `TextFieldState` carries
an `UndoState` (`canUndo`, `canRedo`, `undo()`, `redo()`, `clearHistory()`), so
every edit is recorded in one place — typed input, replace-all, all of it.

History is cleared whenever a different document is loaded. Without that,
`Ctrl+Z` just after opening a file would walk backwards into the file you left.

## Recent files

The last ten opened or created files live in DataStore as a JSON array;
`RecentFile` is a URI, a display name and a timestamp. A list that is always read
and written whole does not justify a database.

Two details make it actually work:

- **Persistable grants.** `PersistableDocumentContracts` re-implements
  `OpenDocument` / `CreateDocument` with `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`
  added. The stock contracts do not request it, and without it the grant dies
  with the Activity — reopening a file from the list would fail days later.
- **Pruning.** Opening the drawer checks that each entry is still readable and
  drops the ones that are not; a failed open removes its entry too. A recents
  list that offers deleted files is worse than no list.

## Search and replace

Find/replace is literal — no regex — and lives in `SearchReplace`, which is free
of Android and Compose types so it can be unit tested. Matches are
non-overlapping and consumed left to right, so a replacement that contains the
search term cannot cascade or loop forever.

Replace-all is applied through `TextFieldState.edit` rather than by assigning new
text, so the whole operation lands in the undo history as a single step and marks
the document dirty like any other edit.

## Tests

```bash
./gradlew testDebugUnitTest
```

Covers the find/replace logic, including the non-termination edge cases.

## Build

Requires **JDK 21** and an Android SDK with **platform 37.2** and
**build-tools 37.0.0**:

```bash
sdkmanager --install "platforms;android-37.2" "build-tools;37.0.0"
```

Point `sdk.dir` in `local.properties` at your SDK, then:

```bash
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`.

## Release and signing

`bundleRelease` builds the Play upload artifact:

```bash
./gradlew bundleRelease     # -> app/build/outputs/bundle/release/app-release.aab
```

Signing details are read from `keystore.properties` in the repository root,
which is git-ignored. Copy `keystore.properties.example` and fill it in; the
example also has the `keytool` command to generate the upload key.

The file is optional: without it the build still succeeds and produces an
**unsigned** AAB, which is useful for verifying the release pipeline but will be
rejected by the Play Console. Keep the keystore and its passwords somewhere you
will not lose them — losing them means never being able to update this listing.

## Localization

`res/values/` is English and is the base; `res/values-pt/` and `res/values-es/`
override it.

Two build-file details that are easy to get wrong on AGP 9:

- There is **no `kotlin-android` plugin**. AGP 9 compiles Kotlin itself, and
  applying the old plugin is a hard build failure. The Compose plugin is still
  applied — it is also what pins the Kotlin Gradle plugin version.
- `compileSdkMinor = 2` is required alongside `compileSdk = 37`, because the
  AndroidX libraries in use need API 37.1 or newer to compile against.

## Known limitations

- Documents larger than 100 000 characters are not mirrored into the saved
  instance state, because Android's `Bundle` is limited to roughly 1 MB and
  exceeding it crashes on the save side. Rotation is unaffected; only process
  death loses the working copy of a very large file. The fix is to spill the
  working copy to a cache file.
- The editor buffer is a `TextFieldState`, but every change is still mirrored
  into the ViewModel so the counters and the dirty flag stay live. That
  `toString()` per keystroke is the remaining cost on multi-megabyte documents.
- Search is literal, with optional case sensitivity, counted across the whole
  document. There is no regex support and no next/previous match navigation, and
  matches are not highlighted in the text itself.

---

**Outros idiomas**: [English](README.en.md) · [Español](README.es.md)
