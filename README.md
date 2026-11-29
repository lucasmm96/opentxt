# openTxt

A small, offline, no-nonsense text editor for Android. Opens `.txt` and other
plain-text files straight from wherever they live, using the Storage Access
Framework — no permissions, no import step, no copy left behind in app storage.

## Stack

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM — `ViewModel` + `StateFlow`, no DI framework |
| Persistence | DataStore Preferences (theme only) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |
| AGP / Gradle / Kotlin | 9.5.3 / 9.9.3 / 2.3.21 |

## Features (MVP)

- Full-screen monospace editor
- New / Open / Save / Save-as, all through SAF (`OpenDocument`, `CreateDocument`)
- Theme: light, dark, or follow system — persisted across launches
- Live word, character and line count in the footer
- Unsaved-changes guard on new, open, back and incoming files
- Accepts `ACTION_VIEW` / `ACTION_EDIT` for `content://` text files from other apps
- Editor contents survive rotation and process death

## Project layout

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt            # entry point, window setup, incoming-intent handling
├── data/
│   └── ThemeRepository.kt     # DataStore-backed theme preference
├── model/
│   └── ThemeMode.kt           # LIGHT / DARK / SYSTEM
└── ui/
    ├── EditorScreen.kt        # Compose UI: app bar, editor, footer, dialogs
    ├── EditorViewModel.kt     # EditorState + SAF reads/writes
    ├── IncomingFile.kt        # a file pushed in by another app
    └── theme/                 # Colors, Typography, Theme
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
- No recent-files list — deliberately out of scope for the MVP.
