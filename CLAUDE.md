# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

JDK 21 is required — AGP 9 and Kotlin 2.3.21 fail on anything older. The dev
container installs it and points `JAVA_HOME` at it, so inside a Codespace the
commands need no prefix:

```bash
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew lint
./gradlew installDebug
```

The Android SDK is provisioned into `$HOME/android-sdk` by
`.devcontainer/setup-android-sdk.sh` (idempotent; runs on container creation)
and exported as `ANDROID_HOME`, which is how AGP resolves the SDK — **no
`local.properties` is needed**. Outside a Codespace, set `JAVA_HOME` to a JDK 21
and `ANDROID_HOME` to your SDK.

`src/test` holds JVM unit tests for the pure find/replace logic; there are no
instrumented tests. Run one class with:

```bash
./gradlew testDebugUnitTest --tests "com.opentxt.app.ui.SearchReplaceTest"
```

The debug build carries `applicationIdSuffix = ".debug"`, so a debug and a
release build can be installed side by side.

## Build-file constraints

These are load-bearing and were each discovered by hitting a hard build failure:

- **Never add the `kotlin-android` plugin.** AGP 9 compiles Kotlin itself, and
  applying it fails the build outright. The `kotlin-compose` plugin *is* applied,
  and it is also what pins the Kotlin Gradle plugin version.
- **`compileSdkMinor = 2` is required** alongside `compileSdk = 37`. The AndroidX
  libraries in use refuse to compile against anything below API 37.1.
  `targetSdk` is 36, deliberately below `compileSdk`.
- **`res/mipmap-anydpi-v26/` must keep its `-v26` qualifier.** Lint advises
  dropping it since minSdk is 26, but AAPT2 then cannot link the launcher icon
  at all. `app/lint.xml` scopes that one warning away with the reason inline.
- Dependencies are pinned in `gradle/libs.versions.toml`. Compose uses a BOM, so
  individual Compose artifacts carry no version.
- **`applicationId` and `namespace` differ on purpose.** The app ships as
  `io.github.lucasmm96.opentxt`, while `namespace` stays `com.opentxt.app` —
  that one names the R class and the source packages, so aligning them would
  mean moving every file and rewriting every `import ...R`. Don't "fix" it.
- **Release signing is optional at build time.** `keystore.properties` (root,
  git-ignored) is loaded defensively: without it, `bundleRelease` still produces
  an *unsigned* AAB rather than failing. See `keystore.properties.example`.

## Architecture

MVVM with no DI framework: `EditorViewModel` is an `AndroidViewModel(Application,
SavedStateHandle)` obtained via plain `viewModel()`. The default factory supplies
the `SavedStateHandle`, so **no custom factory is needed** — don't add one.

One ViewModel is scoped to the Activity. `MainActivity` collects
`state.themeMode` itself and wraps `EditorScreen` in `OpentxtTheme`, so the entire
window — including system bar icon colours — flips theme together rather than the
theme changing partway down the tree.

### The text buffer has two owners, and they sync one way

This is the subtlest part of the codebase. `EditorState.text` in the ViewModel and
`TextFieldState` in `EditorScreen` are deliberately *both* live:

- field → ViewModel: a `snapshotFlow` pushes every committed change up.
- ViewModel → field: happens **only** when `state.documentId` changes.

`documentId` is bumped whenever text is replaced wholesale — in `newDocument()` and
`openDocument()` — and is never persisted. If you add a naive
`LaunchedEffect(state.text) { textFieldState.setTextAndPlaceCursorAtEnd(...) }`,
the buffer will round-trip through the ViewModel on every keystroke and the cursor
will fight the user. Route new "replace the document" paths through `documentId`.

The `TextFieldState` is hoisted into `EditorScreen` (not buried in
`EditorSurface`) precisely so undo/redo, the keyboard shortcuts and replace-all
can act on it. Anything that rewrites the document should go through
`textFieldState.edit { }` — that single funnel is what makes the change undoable
*and* gets `isDirty` and the counters updated for free via the `snapshotFlow`.

### Undo/redo is Compose's, not ours

`TextFieldState.undoState` (`canUndo`, `canRedo`, `undo`, `redo`,
`clearHistory`) backs the toolbar buttons and the `Ctrl+Z` / `Ctrl+Y` handler.
Do not build a snapshot list in the ViewModel — it would duplicate this and
would not capture `edit {}` calls correctly.

`clearHistory()` is called from the `documentId` effect. Remove it and `Ctrl+Z`
after opening a file walks backwards into the previous document.

### Recent files depend on persistable grants

`PersistableDocumentContracts` re-implements the stock SAF contracts with
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. The stock ones do not request it, so
`takePersistableUriPermission` has nothing to take and the grant dies with the
Activity — recents would fail to reopen. If you change how files are picked,
keep that flag.

### Dirty tracking is a comparison, not a latch

`isDirty` is `text != savedText`, where `savedText` is the content at the last
successful read or write. Typing back to the saved content therefore clears the
unsaved warning, which is the intended behaviour. `writeTo` recomputes `isDirty`
*after* the write completes, because the user may have kept typing while it was
in flight — don't replace that with an unconditional `isDirty = false`.

### Unsaved-changes flows through a two-slot state machine

`EditorScreen` parks a `PendingAction` in `blockedAction` while the dialog is up,
and moves it to `actionAfterSave` when the user picks "Save". Saving a document
that has no URI yet cannot complete synchronously — it launches the
`CreateDocument` picker and resumes later via the `UiEvent.DocumentSaved` event.
`UiEvent.SaveFailed` clears `actionAfterSave` so a failed save cannot leave a
stale action that fires on some later, unrelated save.

`UiEvent` is a `Channel`-backed one-shot stream (messages, saved, failed). These
must **not** move into `EditorState`, or they would replay on every recomposition.

### Files are never copied into app storage

The SAF `Uri` is the single source of truth. Reads use
`contentResolver.openInputStream`, writes use
`contentResolver.openOutputStream(uri, "wt")`. The `"wt"` mode truncates — without
it, saving a shorter document leaves the tail of the previous content behind.
The app declares **no** dangerous permissions; access comes from the system picker
per file, plus a best-effort `takePersistableUriPermission`.

### Incoming intents

`MainActivity` is `singleTask`, so later files arrive via `onNewIntent`, not a new
Activity. Both paths funnel into a `MutableStateFlow<IncomingFile?>`. `IncomingFile`
carries a token that increments per delivered intent so that re-sending the *same*
file still counts as a new request and re-reads it from disk — a plain `Uri` key
would be silently ignored the second time.

### Persistence

DataStore Preferences holds the theme and the recent-files list; there is no
database. There is exactly **one** DataStore, declared in `data/AppDataStore.kt`
and shared by both repositories — a second `preferencesDataStore` delegate for
the same file name throws at runtime, so add new repositories against
`Context.appDataStore` rather than declaring their own.

`SavedStateHandle` mirrors the document so it survives process death, but text
above 100 000 characters is deliberately dropped there because `Bundle` is capped
near 1 MB and exceeding it crashes on the save side. See README.md for the full
limitation and the intended cache-file fix.

### Ads

The app has a custom `Application` class, `OpentxtApplication`, solely to call
`MobileAds.initialize()` and start `ads/AppOpenAdManager` once per process —
there was no `Application` subclass before this. `AppOpenAdManager` listens to
`ProcessLifecycleOwner`, not `MainActivity`'s own lifecycle, because
`ProcessLifecycleOwner.onStart` fires once per background-to-foreground
transition and *not* on Activity recreation (rotation, theme or language
change) — hooking it to the Activity would reshow the ad on every
configuration change.

The App Open ad is shown on **every** foreground transition, the first launch
after installing included — there is no "already opened" flag in the DataStore,
and no repository behind it. Two things make that work, and both are easy to
break. The show and the load are racing: `loadAd()` runs from
`Application.onCreate`, but the ad takes a second or two to arrive while
`onStart` fires a few hundred milliseconds into a cold start. So
`showAdIfAvailable()` has to be attempted a second time from `onAdLoaded`, or a
cold start never shows anything. `isWaitingForAd` is what keeps that second
attempt from showing the ad twice, or from showing the ad that `loadAd()`
re-requests after a dismissal.

The banner is mounted once, in `ui/OpentxtApp.kt`, below the screen `when` —
not inside individual screens — and appears on every screen, with no
exceptions.

Ad unit and app IDs differ per `buildType` in `app/build.gradle.kts`: `debug`
always uses Google's published test IDs, so a clone with no AdMob account
still builds and shows test creatives; `release` carries the real AdMob IDs.
Test ads only with `debug`: tapping live ads in your own app can get the AdMob
account suspended.

The app now declares `INTERNET` and `ACCESS_NETWORK_STATE`, and
`play-services-ads` merges the signature-level `AD_ID` permission
automatically. Editing itself stays fully offline; the only network use is
requesting and showing ads, and the editor must keep working the same with no
connection at all.

## Localization

`res/values/` is **English** and is the base; `-pt` and `-es` override it. Add
new strings to all three. Plurals use `<plurals>`, and both Portuguese and
Spanish require the `many` quantity alongside `one`/`other` — lint flags a
translated locale that omits it.

## Style

- Counting helpers (`countWords`, `countLines`) are file-private top-level
  functions, single-pass and allocation-free because they run on every keystroke.
- Prefer `LocalResources.current` over `LocalContext.getString(...)` inside
  composables — only the former invalidates on a configuration change, and lint
  fails the build (`abortOnError = true`) if you use the latter.
