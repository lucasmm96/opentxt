[[Português|FluxosInternos]] · [[English|en-FluxosInternos]] · [[Español|es-FluxosInternos]]

# Relevant Internal Flows

## 1. App startup

```mermaid
flowchart TD
    A["attachBaseContext: applies the chosen language<br/>Locale.setDefault + createConfigurationContext"] --> B["onCreate: enableEdgeToEdge"]
    B --> C["incomingFile.value = intent.toIncomingFile"]
    C --> D["setContent: viewModel()"]
    D --> E["EditorViewModel init: state = SavedStateHandle → withStats"]
    E --> F["init: appLanguage read synchronously"]
    F --> G["viewModelScope: themeMode.first → state.themeMode"]
    F --> H["viewModelScope: hasSeenTutorial.first → state.hasSeenTutorial"]
    G --> I["OpentxtTheme(themeMode) → OpentxtApp"]
    H --> I
    I --> J{"launchScreen"}
    J -->|"a file came in or there is restored work"| K["Screen.Editor"]
    J -->|"otherwise"| L["Screen.Start"]
    L --> M["LaunchedEffect hasSeenTutorial: not seen yet and the stack is only Start → push Tutorial"]
    K --> N["EditorScreen: LaunchedEffect documentId → setTextAndPlaceCursorAtEnd + clearHistory"]
    N --> O["LaunchedEffect textFieldState: snapshotFlow → viewModel.onTextChange"]
    N --> P["LaunchedEffect incomingFile: request OpenIncoming"]
```

Three decisions that happen before any screen appears:

- **Language.** `attachBaseContext` applies the language chosen in the app to the
  Activity's resources. Because it runs before `setContent`, every string —
  including those of the privacy policy and the changelog — already resolves in
  the right language.
- **Start screen.** `launchScreen` is computed once, from the restored state:
  `Editor` when a file arrived from another app or when there is work recovered
  from the `SavedStateHandle` (`currentUri != null || text.isNotEmpty()`);
  `Start` otherwise. It is what avoids showing the start screen on top of a
  half-written document.
- **Tutorial.** The `LaunchedEffect` observes `state.hasSeenTutorial` and only
  pushes `Tutorial` when the stored value arrives as `false` **and** the stack is
  exactly `[Start]`. While the value has not loaded it is `null`, so the tour is
  never pushed on top of a default; and when the run came from another app the
  stack is not `[Start]`, so the tour waits.

The theme, in turn, starts at `SYSTEM` and is only switched when the DataStore
emits the stored preference — that is why the window may flash from the system
scheme to the chosen one on the first composition.

## 2. Text cycle — two sources of truth

```
User types
    │
    ▼
TextFieldState (buffer in EditorScreen)
    │
    ├─ snapshotFlow push → EditorViewModel.onTextChange()
    │     └─ _state.update(text, isDirty = text != savedText).withStats()
    │     └─ persist() (SavedStateHandle, if ≤ 100k)
    │
    └─ undoState.record (Compose undo)

Wholesale replacement (new/open):
    EditorViewModel.documentId++
        └─ LaunchedEffect(documentId)
              ├─ setTextAndPlaceCursorAtEnd(state.text) if the buffer diverges
              └─ clearHistory()
```

> `isDirty` is also undone when the user undoes back to the saved text, because
> `savedText` is a snapshot, not a latch.

The session restored from the `SavedStateHandle` does not go through this path:
it arrives through the initial value of `rememberTextFieldState(state.text)`,
which is born already with the recovered text.

## 3. Saving with confirmation

```mermaid
sequenceDiagram
    participant U as User
    participant S as EditorScreen
    participant VM as EditorViewModel
    participant W as DocumentWriter
    participant CR as ContentResolver

    U->>S: Save
    S->>VM: save()
    VM->>VM: currentUri? canOverwriteInPlace?
    alt no URI or null encoding
        VM-->>S: false → CreateDocument
    else has URI and encoding
        VM-->>S: true (write in flight)
        VM->>W: write(bytes, openOutput, openInput)
        W->>CR: openOutputStream("wt").write; flush
        W->>CR: openInputStream.readBytes().contentEquals
        alt confirmed
            W-->>VM: true
            VM->>VM: savedText = snapshot; isDirty = (text != snapshot)
            VM-->>S: UiEvent.DocumentSaved, Message(msg_saved)
        else failed
            W-->>VM: false
            VM-->>S: UiEvent.SaveFailed
        end
    end
```

> `save()` answers `true` **before** the write finishes: it runs on
> `viewModelScope` + `Dispatchers.IO`. What handles the outcome is the event
> flow, and that is why `DocumentSaved` and `SaveFailed` exist separately from
> `Message`.

"Save as" (`saveAs`) always writes in UTF-8, takes the persistent permission for
the new URI, adopts the name the provider reports and only then enters the
recents list — an ordinary save of the same file does not reorder the list.

## 4. Action blocked by unsaved changes

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Blocked: request(action) with isDirty
    Idle --> Execute: request(action) clean
    Blocked --> Idle: Cancel
    Blocked --> Execute: Discard
    Blocked --> Saving: Save (actionAfterSave = action)
    Saving --> WaitPicker: save() answered false or there is no document
    Saving --> WaitSaved: save() answered true (write in flight)
    WaitPicker --> Idle: picker cancelled (actionAfterSave = null)
    WaitPicker --> WaitSaved: picker returned a URI → saveAs()
    WaitSaved --> Execute: UiEvent.DocumentSaved → run(action)
    WaitSaved --> Idle: UiEvent.SaveFailed (actionAfterSave = null)
    Execute --> Idle
```

`actionAfterSave` is cleared in three places: after running the action on
`DocumentSaved`, on `SaveFailed` and on cancellation of the `CreateDocument`
picker. The cancellation case matters as much as the failure one — without it,
giving up on the file picker would leave the action stored to fire on some later,
unrelated save.

On `SaveFailed` the Snackbar still offers **Save as**. That is necessary because
the normal path to the picker (`save()` answering `false`) is no longer
available: the answer was `true`, it was the write that failed afterwards — and
the file may have been left truncated, so writing somewhere else is the only exit
that still works.

## 5. File received from another app

```mermaid
sequenceDiagram
    participant O as Other app
    participant A as MainActivity (singleTask)
    participant P as OpentxtApp
    participant S as EditorScreen
    participant VM as EditorViewModel

    O->>A: ACTION_VIEW/EDIT (content:// text/*)
    alt Activity already exists
        A->>A: onNewIntent → setIntent; toIncomingFile()
        A->>A: incomingFile.value = IncomingFile(uri, token++)
    else Activity does not exist
        A->>A: onCreate → intent.toIncomingFile(), before setContent
    end
    A->>P: incomingFile (composable parameter)
    P->>P: top != Screen.Editor → push(Screen.Editor)
    P->>S: EditorScreen(viewModel, incomingFile, …)
    S->>VM: LaunchedEffect(incomingFile) → request(OpenIncoming(uri))
    alt isDirty
        S->>S: unsaved changes dialog blocks
        S->>VM: after saving/discarding → openDocument(uri)
    else clean
        S->>VM: openDocument(uri)
    end
```

`IncomingFile.token` increments per intent so that re-sending the same file
counts as a new request and re-reads it from disk.

`OpentxtApp` only pushes the editor when it is not the top: on a cold open the
start screen already is the editor, so nothing is pushed; if the file arrives
with another screen in front (settings, for example), the editor comes in on top
of it. The unsaved changes check is the same as for any other way of opening a
file, and lives in the `EditorScreen` — there is no separate rule for files
coming from outside.

## 6. Opening the recents list

```
User taps ☰ in the editor  —  or enters the start screen
    └─ viewModel.pruneMissingRecents()
          ├─ IO: filterNot { isReadable(uri) } → missing set
          └─ recentFilesRepository.removeAll(missing)

In the editor, the ☰ then also does, right after:
    └─ scope.launch { drawerState.open() }
```

`pruneMissingRecents` touches the `ContentResolver` once per entry — that is why
it only runs when the list is about to be shown (when the drawer opens or the
start screen is entered), not on every change of the list.

Opening a recent goes through `request(PendingAction.OpenIncoming(uri))`, that
is, it receives the same unsaved changes dialog as any other way of opening a
file.

## 7. Find and replace

- `SearchReplace.count` counts literal non-overlapping matches from left to right.
- `SearchReplace.replaceAll` consumes from left to right without rescanning, so a
  replacement that contains the search term does not loop.
- The count shown in the sheet is recomputed only when the text, the search term
  or "match case" change.
- The replacement is applied via `textFieldState.edit { replace(0, length, replaced) }`,
  so it enters the undo history as a single step and marks `isDirty` via snapshotFlow.

## 8. Language change

```
SettingsScreen: user chooses another language
    ├─ viewModel.setAppLanguage(language)
    │     ├─ state.appLanguage = language
    │     └─ LanguageRepository.set() → SharedPreferences.apply()
    └─ context.findActivity()?.recreate()
          └─ attachBaseContext runs again → new locale in the resources
```

The write to `SharedPreferences` is visible immediately in the same process, and
that is why the re-read done by the recreated Activity's `attachBaseContext`
already sees the new value.

## 9. First-run tutorial

```
Stack [Start] + hasSeenTutorial == false
    └─ OpentxtApp: push(Screen.Tutorial)
          └─ TutorialScreen(onDone)
                ├─ viewModel.markTutorialSeen()
                │     ├─ state.hasSeenTutorial = true (only if it was not already)
                │     └─ onboardingRepository.markTutorialSeen()
                └─ pop() → back to Start
```

Reaching the end, skipping and going back all lead to the same `onDone` —
whoever dismissed the tour dismissed it through any of the three doors. Because
`hasSeenTutorial` becomes `true` in the state, the effect that would push the
tutorial does not fire again in the same session, and the stored value keeps it
from coming back next time.
