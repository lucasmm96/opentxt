[[Português|Testes]] · [[English|en-Testes]] · [[Español|es-Testes]]

# Automated Tests

## Overview

The project has JVM unit tests (`app/src/test/`) using JUnit 4.13.2. There are no
instrumented tests (on device/emulator) — there is no `androidTest` source set.

## Running

```bash
./gradlew testDebugUnitTest
```

Individual tests:

```bash
./gradlew testDebugUnitTest \
  --tests "com.opentxt.app.ui.SearchReplaceTest"
```

In Codespaces JDK 21 is already the active `java` (see
[Development](en-Desenvolvimento)); outside it, set `JAVA_HOME`.

## Test files

| Class | File | Covers |
|---|---|---|
| `SearchReplaceTest` | `app/src/test/java/com/opentxt/app/ui/SearchReplaceTest.kt` | Literal search/replace, case-sensitive/insensitive, blank query, non-overlapping, non-cascading, empty replacement, text around the matches preserved. |
| `DocumentCodecTest` | `app/src/test/java/com/opentxt/app/ui/DocumentCodecTest.kt` | BOM detection, UTF-8, UTF-16 LE/BE (and the distinction between the two), UnknownEncoding, Windows-1252 mapping (including against the JVM reference charset), round-trip, 5 MiB limit by the stream. |
| `DocumentWriterTest` | `app/src/test/java/com/opentxt/app/ui/DocumentWriterTest.kt` | Write with confirmation by reading back: stream failure, flush failure, truncated file, residual content, byte-by-byte comparison, and the three forms of impossible re-read. |

The least obvious rule that `DocumentWriterTest` pins down: a re-read that
**cannot be done** (provider refuses, returns no stream, stream breaks midway)
counts as a successful save — the write happened, and reporting a failure would
lie to the user. Only a re-read that diverges counts as a failure.

## What is **not** covered

- `EditorViewModel` — SAF logic (mocking ContentResolver is unworkable in a
  simple unit test), plus theme, language, onboarding and recents.
- All of Compose: `OpentxtApp` and the `Screen` stack, `EditorScreen`,
  `StartScreen`, `SettingsScreen`, `TutorialScreen`, `ChangelogScreen` and
  `PrivacyScreen`.
- Navigation (pushing/popping, `Screen.fromKey`, the choice of start screen) and
  the first-run tour.
- `ThemeRepository` / `RecentFilesRepository` / `OnboardingRepository` (they
  require an Android Context).
- `LanguageRepository` — in particular the application of the locale in
  `attachBaseContext`, which can only be verified at runtime.
- `DocumentCodec` with real streams (the tests only use `ByteArrayInputStream`).

## Manual verification

The unit tests cover the pure logic. Integration tests with SAF require manual
testing on a device — on the emulator, APK installation, the navigation
shortcuts and collecting logcat are in
[Android emulator for manual testing](en-Emulador).

1. Install the APK.
2. First run: the tour appears once; close it with "Skip", with the final button
   and with back — in none of the cases does it come back on the next launch.
3. Start screen: new document, open file and open a recent one; check that the
   editor opens the right document.
4. Open a file of each encoding (UTF-8, UTF-8 BOM, UTF-16 LE/BE, legacy).
5. Edit and save — confirm the round-trip.
6. Close and reopen the app — confirm that recents work (persist grant).
7. Open a file with `ACTION_VIEW` from another app, with the app closed and
   already open (including with unsaved changes).
8. Go back from the editor with and without unsaved changes.
9. Check light/dark/system theme, in settings and in the editor menu.
10. Change the language in settings and check that the whole interface, including
    the privacy policy and the changelog, changes with it.
11. Check undo/redo after a bulk replace.
12. Check the counters in the status bar.

## See also

- [Android emulator for manual testing](en-Emulador) — how to prepare and operate
  the emulator used in this verification.
- [Common troubleshooting](en-SolucaoProblemas) — how the app behaves with files,
  permissions and encodings.
