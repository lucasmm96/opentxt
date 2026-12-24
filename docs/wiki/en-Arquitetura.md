[[Português|Arquitetura]] · [[English|en-Arquitetura]] · [[Español|es-Arquitetura]]

# Architecture and Internal Organization

## Overview

OpenTxt uses **MVVM** (Model-View-ViewModel) with **Jetpack Compose** and
**StateFlow**, with no dependency injection framework and **no navigation
library**: the screen stack is an ordinary list (see
[Navigation](#navigation)).

```
┌──────────────────────────────────────────────────────────────┐
│ MainActivity (ComponentActivity, singleTask)                 │
│                                                              │
│  attachBaseContext → applies the chosen language in the app  │
│    └─ Locale.setDefault + createConfigurationContext         │
│                                                              │
│  onCreate → enableEdgeToEdge()                               │
│    └─ incomingFile.value = intent.toIncomingFile()           │
│                                                              │
│  setContent {                                                │
│      viewModel: EditorViewModel = viewModel()                │
│      OpentxtTheme(themeMode = state.themeMode)               │
│        └─ OpentxtApp(viewModel, incomingFile, onFinish)      │
│  }                                                           │
│                                                              │
│  onNewIntent → incomingFile.value = toIncomingFile()         │
└──────────────────────────────────────────────────────────────┘
```

## MVVM

### ViewModel

`EditorViewModel` extends `AndroidViewModel` and receives `SavedStateHandle`
(default factory). There is no custom factory — the default already supplies the
`SavedStateHandle`.

The ViewModel does **not** hold a reference to the Activity. All interaction with
SAF happens in the screens, which are the ones that have the Activity and the
`rememberLauncherForActivityResult`: `EditorScreen` (open/create document,
drawer, find) and `StartScreen` (open file, recents).

```
┌──────────────────────────────────────────────────────────────┐
│ EditorViewModel (AndroidViewModel)                           │
│  - state: MutableStateFlow<EditorState>                      │
│  - recentFiles: StateFlow<List<RecentFile>>                  │
│  - events: Channel<UiEvent> (receiveAsFlow)                  │
│  - savedStateHandle: SavedStateHandle                        │
│  - themeRepository: ThemeRepository                          │
│  - recentFilesRepository: RecentFilesRepository              │
│  - languageRepository: LanguageRepository                    │
│  - onboardingRepository: OnboardingRepository                │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│ Repositories (data/)                                         │
│  - ThemeRepository (DataStore: theme_mode)                   │
│  - RecentFilesRepository (DataStore: JSON, max. 10)          │
│  - OnboardingRepository (DataStore: has_seen_tutorial)       │
│  - LanguageRepository (SharedPreferences "language")         │
│  - appDataStore (single DataStore, "settings")               │
└──────────────────────────────────────────────────────────────┘
```

### State

`EditorState` is an immutable `data class` that contains:

- `text`, `currentUri`, `displayName`, `isDirty`
- `wordCount`, `charCount`, `lineCount` (derived, via `withStats()`)
- `themeMode`, `appLanguage`
- `hasSeenTutorial` (`Boolean?` — `null` while the stored value has not loaded)
- `documentId`, `encoding`

Derived: `hasDocument` (`currentUri != null`) and `canOverwriteInPlace`
(`encoding != null`).

### Events

`UiEvent` (Message, DocumentSaved, SaveFailed) are a one-shot channel (they must
not go in a StateFlow — they would be re-emitted on every recomposition).

### Text — two sources of truth synced in one direction

The editor buffer (`TextFieldState` in `EditorScreen`) and the text in
`EditorState.text` (ViewModel) are deliberately **both alive**:

- **Editor → ViewModel**: `snapshotFlow` pushes every committed change up.
- **ViewModel → Editor**: happens **only** when `state.documentId` changes.

`documentId` is incremented in `newDocument()` and in `openDocument()` — the two
paths that replace the text wholesale. The session restored from the
`SavedStateHandle` does not increment anything: it arrives through the initial
value of `rememberTextFieldState(state.text)`, which is already the buffer's
first state.

> If you add a naive `LaunchedEffect(state.text) { ... }`, the buffer round-trips
> through the ViewModel on every keystroke and the cursor will fight the user.
> Route new "document replacements" through `documentId`.

The `documentId` effect also calls `setTextAndPlaceCursorAtEnd(state.text)` only
when the buffer diverges from the state, so as not to move the cursor for no
reason.

### Undo/Redo

`TextFieldState.undoState` (`canUndo`, `canRedo`, `undo`, `redo`, `clearHistory`)
backs the toolbar buttons and `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`. Do **not**
build a list of snapshots in the ViewModel — it would duplicate this and would
not capture `edit {}` calls.

`clearHistory()` is called in the `documentId` effect. Remove it and `Ctrl+Z`
after opening a file would walk backwards into the previous document.

### isDirty — a comparison, not a latch

`isDirty = text != savedText`, where `savedText` is the content at the last
successful read/write. Typing back to the saved content clears the warning.

`writeTo` recomputes `isDirty` **after** the write completes, because the user may
have kept typing while it was in flight.

## Navigation

There is no navigation library. `OpentxtApp` keeps a `List<Screen>` and is the
only place that decides which screen appears:

```
┌──────────────────────────────────────────────────────────────┐
│ OpentxtApp                                                   │
│  - stack: List<Screen> (rememberSaveable, saved by the keys) │
│  - push() = stack + screen │ pop() = stack.dropLast(1)       │
│  - BackHandler(enabled = stack.size > 1)                     │
│                                                              │
│  when (stack.last())                                         │
│    Start     → StartScreen(viewModel, …)                     │
│    Editor    → EditorScreen(viewModel, incomingFile, …)      │
│    Settings  → SettingsScreen(viewModel, …)                  │
│    Privacy   → PrivacyScreen(onBack)                         │
│    Changelog → ChangelogScreen(onBack)                       │
│    Tutorial  → TutorialScreen(onDone)                        │
└──────────────────────────────────────────────────────────────┘
```

`Screen` is a `sealed interface` with `Start`, `Editor`, `Settings`, `Privacy`,
`Changelog` and `Tutorial` — each with a stable `key`. The stack is saved as the
list of those keys and rebuilt with `Screen.fromKey`, so it survives process
death; an unknown key is simply discarded.

Rules:

- Pushing is `push`, going back is `pop` (only if `stack.size > 1`).
- At the **root** the `OpentxtApp`'s `BackHandler` turns off (`stack.size > 1` is
  the `enabled` condition) and back follows the system's normal path, closing the
  Activity. That is what makes back leave the start screen.
- `EditorScreen` registers its own `BackHandler`, which takes precedence over the
  `OpentxtApp`'s while it is composed: there back means "close the document"
  (`PendingAction.Close` → `newDocument()` + `onClose()`), not just popping. It is
  this handler that closes an editor opened straight from another app — and, if
  there are unsaved changes, it opens the dialog first.
- The start screen is chosen once, on the first composition, from the restored
  state: `Editor` if a file came from another app (`incomingFile`) or if there is
  restored work (`currentUri != null || text.isNotEmpty()`); `Start` otherwise.

## UI language

The language chosen in the app is applied **before** anything is drawn, in
`MainActivity.attachBaseContext`:

```
attachBaseContext(newBase)
    ├─ LanguageRepository(newBase).current()   ← synchronous read
    ├─ locale = languageTag ?: Resources.getSystem().configuration.locales[0]
    ├─ Locale.setDefault(locale)
    └─ super.attachBaseContext(newBase.createConfigurationContext(config))
```

> The read has to be synchronous and happen there: when `setContent` runs, the
> Activity's resources have already been built and every string in the app —
> including the privacy policy and the release notes — resolves against them.
> That is why `LanguageRepository` is the only preference in `SharedPreferences`,
> and not in DataStore: reading DataStore at that point would mean blocking the
> main thread on disk I/O during cold start.

The `Locale.setDefault(locale)` next to the `setLocale` is what makes the formats
that depend on the default locale follow the app's language — the "5 minutes ago"
of the recents list (`DateUtils`), for example, and not the device's.

Changing the language in `SettingsScreen` calls `setAppLanguage` and then
`Activity.recreate()` — it is the recreation that re-runs `attachBaseContext` and
makes the choice visible.

`AppLanguage` (`model/`) has `storageValue` for persistence and a BCP-47
`languageTag` for `Configuration.setLocale`; `SYSTEM` has no tag and means "the
device's language".

## Data flow

```
EditorScreen (Composable)         EditorViewModel
    │                                    │
    ├─ snapshotFlow ────────────────────>│ onTextChange()
    │                                    │
    ├─ request(action)                   │
    │   ├─ isDirty? ──> blockedAction    │
    │   └─ save() / saveAs()             │
    │                                    │
    ├─ events (Channel) <───────────────┤ UiEvent
    │   └─ Message/Saved/Failed          │
    └─ incomingFile ────────────────────>│ request(OpenIncoming) → openDocument()
```

## Theme

The theme is decided **above** the screens, in `MainActivity`:

```
MainActivity
  val state = viewModel.state.collectAsStateWithLifecycle()
  OpentxtTheme(themeMode = state.themeMode) {
      OpentxtApp(...)
  }
```

This makes the theme flip the entire window (including system bars) instead of
changing only part of the tree.

## Intent forwarding

`MainActivity` is `singleTask`. Later files arrive via `onNewIntent`, not via a
new Activity. Both paths (onCreate + onNewIntent) converge into a
`MutableStateFlow<IncomingFile?>`. `IncomingFile` carries a `token` that
increments per delivered intent, so re-sending the same file counts as a new
request and re-reads it from disk.

The `IncomingFile` is passed to the `OpentxtApp`, which pushes `Screen.Editor`
when the top is not the editor, and from there to the `EditorScreen`, which
treats it as one more open request — with the same unsaved changes dialog that
any other way of opening a file receives.

## Persistence

- DataStore Preferences, a single DataStore (`name = "settings"`), shared by
  `ThemeRepository`, `RecentFilesRepository` and `OnboardingRepository`.
- `SharedPreferences` (`name = "language"`) only for the language, for the reason
  above.
- `SavedStateHandle` for document state (text/uri/name/dirty/encoding), capped at
  100,000 characters.

## Languages

Base in `res/values/` (English); overrides in `-pt` and `-es`. The choice inside
the app (see [UI language](#ui-language)) selects one of those sets without
depending on the device's language.
