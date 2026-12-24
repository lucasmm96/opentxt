[[Português|Componentes]] · [[English|en-Componentes]] · [[Español|es-Componentes]]

# Components and Responsibilities

## Data layer

| Class | Responsibility |
|---|---|
| `AppDataStore` | Declares the single `DataStore<Preferences>` for the whole process (`name = "settings"`). It must be the only instance — creating a second delegate for the same name throws. |
| `ThemeRepository` | Reads/writes the theme preference (`theme_mode`) in DataStore. Handles `IOException` (corrupted data → default). |
| `RecentFilesRepository` | Reads/writes the recents list (JSON) in DataStore. Moves an item to the front, dedups by URI, caps at 10, removes individually/by set. |
| `OnboardingRepository` | Reads/writes `has_seen_tutorial` in DataStore. `markTutorialSeen()` is the only write. |
| `LanguageRepository` | Reads/writes the UI language. It is the only preference in `SharedPreferences` (`name = "language"`, key `app_language`) and not in DataStore, because it has to be read **synchronously** in `attachBaseContext`. |

## Model / I/O layer

| Class | Responsibility |
|---|---|
| `EditorState` | Immutable editor state. `documentId` marks wholesale replacements. `encoding` marks whether the document can be overwritten. `appLanguage` is the copy the settings screen marks; `hasSeenTutorial` stays `null` until the stored value loads. |
| `UiEvent` | Sealed: `Message`, `DocumentSaved`, `SaveFailed`. One-shot channel. |
| `IncomingFile` | URI + incremental token for files received from other apps. |
| `RecentFile` | DTO: `uri`, `name`, `lastOpened`. |
| `ThemeMode` | Enum: `LIGHT` / `DARK` / `SYSTEM` with `storageValue` for persistence. |
| `AppLanguage` | Enum: `SYSTEM` / `PT_BR` / `ES` / `EN` with `storageValue` for persistence and a BCP-47 `languageTag` for `Configuration.setLocale`. `SYSTEM` has no tag. |
| `DocumentEncoding` | Enum with charset + BOM: UTF-8, UTF-8_BOM, UTF-16_LE, UTF-16_BE. |
| `DocumentRead` | Sealed: `Supported`, `UnknownEncoding`, `TooLarge`. |
| `DocumentCodec` | Reading/writing bytes → text, BOM detection, Windows-1252 mapping for legacy encodings. Free of Android types, so that it can be tested. |
| `DocumentWriter` | Writes bytes and confirms by reading back (`contentEquals`). An impossible re-read counts as success; only a re-read that diverges counts as failure. |
| `SearchReplace` | Literal find/replace, no regex. Non-overlapping, non-cascading. |
| `PersistableDocumentContracts` | Custom SAF contracts with `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` for recents. |

## UI layer

| Class | Responsibility |
|---|---|
| `OpentxtApp` | Owner of the screen stack (`List<Screen>` saved by the keys) and of the single back rule. Chooses the start screen from the restored state and pushes the tutorial once, when the stored value says it has not been seen yet. |
| `Screen` | Sealed interface of the screens (`Start`, `Editor`, `Settings`, `Privacy`, `Changelog`, `Tutorial`), each with a stable `key` and `fromKey` to rebuild the stack after process death. |
| `StartScreen` | Start screen: new document, open file, recents list and access to settings. Only shown with an empty document. |
| `EditorScreen` | Editor screen. Owns the `rememberLauncherForActivityResult` (SAF), the close-document `BackHandler`, the recents drawer, the find panel, the unsaved changes dialog, the Snackbar. Decides when to show the dialog based on `isDirty`. |
| `EditorViewModel` | Owns `EditorState`, handles reading/writing documents, recents, theme, language and onboarding. Holds no reference to the Activity. |
| `SettingsScreen` | Theme, language, tutorial, privacy policy, changelog and the installed version. Changing the language calls `setAppLanguage` and recreates the Activity. |
| `TutorialScreen` | First-run tour: a `HorizontalPager` with one page per feature, a page indicator and a button that advances and, on the last one, closes. Skip, finish and back all lead to the same `onDone`. |
| `ChangelogScreen` | Release notes from `APP_VERSION_HISTORY`, most recent first, marking the entry that matches the installed version. |
| `PrivacyScreen` | Privacy policy rendered from the app's own resources (reads in the chosen language and with no network), with a link to the published version. |
| `EditorSurface` | Visual component of the editor (BasicTextField + placeholder). |
| `EditorStatusBar` | Bottom bar with counters (words, characters, lines). |
| `RecentFilesDrawer` | Content of the recents side panel; the drawer itself lives in the `EditorScreen` so that it sits above the whole Scaffold. |
| `RecentFileRow` | Row of one recent: name, relative time since it was last opened and a remove button. Shared by the drawer and the start screen, which apply different insets via `modifier`. |
| `SearchReplaceSheet` | Find and replace bottom sheet, with a live count. Returns the replacement to the caller, because the edit has to go through the `TextFieldState`. |
| `UnsavedChangesDialog` | Unsaved changes alert (Save / Discard / Cancel). |
| `TutorialPage` / `TUTORIAL_PAGES` | Tour data: icon + title + body, in the order in which the pages appear. |
| `AppVersionEntry` / `APP_VERSION_HISTORY` | Changelog data: `versionName` (which must match Gradle's) + `string-array` of highlights. |
| `EditorActions` | Private callbacks DTO for the toolbar (undo/redo/save/new/open/recents/search/theme/privacy). |
| `PendingAction` | Private sealed: `NewDocument`, `OpenDocument`, `Close`, `OpenIncoming(uri)`. Used in the blocked-action queue. |

## Theme (UI)

| Class | Responsibility |
|---|---|
| `OpentxtTheme` | Resolves `ThemeMode` against the system; applies `MaterialTheme` with light/dark/dynamic colors; updates the system bar icons (light/dark). |
| `LightColors` / `DarkColors` | Colour schemes (blue "ink on paper"). |
| `Color.kt` | Colour constants for light and dark. |
| `Type.kt` | App typography + `EditorTextStyle` (monospace). |

## Activity

| Class | Responsibility |
|---|---|
| `MainActivity` | Entry point. `singleTask`. Applies the language in `attachBaseContext`, creates `incomingFile: MutableStateFlow`, mounts `OpentxtTheme` + `OpentxtApp` and passes `onFinish = { finish() }`. `onNewIntent` receives files from other apps. |
| `Intent.toIncomingFile()` | Private Activity extension: extracts the URI from `ACTION_VIEW`/`ACTION_EDIT` intents with an incremental token. |
