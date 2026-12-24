[[Português|Preferencias]] · [[English|en-Preferencias]] · [[Español|es-Preferencias]]

# Preferences and Settings

## Storage: DataStore Preferences

OpenTxt uses **DataStore Preferences** (not a database). There is exactly **one**
DataStore for the whole process:

```
Context.appDataStore → preferencesDataStore(name = "settings")
```

Every repository must use `Context.appDataStore` instead of declaring its own
`preferencesDataStore`. Creating a second delegate for the same file name throws
at runtime.

### The deliberate exception: the language

The interface language does **not** live in the DataStore. It is the only
preference written to `SharedPreferences` (`data/LanguageRepository.kt`, file
`language`, key `app_language`), and that is intentional:

- The choice must be read **synchronously** in `MainActivity.attachBaseContext`,
  before the Activity's resources exist.
- A DataStore `Flow` only emits after an asynchronous I/O cycle; there is no way
  to get the value from it at that point in the lifecycle. Reading it there would
  mean blocking the main thread on disk access during a cold start.

The "single DataStore" rule still holds for everything asynchronous. The language
is the exception, and it is the only one.

> The write uses `SharedPreferences.edit { }` (`apply()`), which updates the
> in-memory map immediately. That is why the re-read triggered by `recreate()`
> always sees the new value, even within the same process.

## What is stored

| Key | Type | Description | Location |
|---|---|---|---|
| `theme_mode` | String | Theme preference (light / dark / system) | DataStore |
| `recent_files` | String (JSON) | List of up to 10 recent files | DataStore |
| `has_seen_tutorial` | Boolean | Whether the first-run tutorial has already been shown | DataStore |
| `app_language` | String | Interface language (`system` / `pt-BR` / `es` / `en`) | SharedPreferences |

> `editor_*` (text, URI, name, dirty flag, encoding) are written to the
> `SavedStateHandle` (survives process death), not to DataStore Preferences.
> Documents above 100,000 characters are deliberately excluded from the
> `SavedStateHandle` (`Bundle` limit ~1 MB).

## Theme

- Options: **Light**, **Dark**, **Follow system**.
- Persisted in DataStore as `theme_mode`.
- Restored at ViewModel initialisation (`themeRepository.themeMode.first()`).
- The theme state lives in `EditorState.themeMode`.
- Two entry points, both calling `viewModel.setThemeMode(mode)`: the settings
  screen (`ui/settings/SettingsScreen.kt`) and the editor menu
  (`ui/EditorScreen.kt`).
- The theme is applied above the screens, in `MainActivity`, so that the entire
  window — including the system bar icons — flips together.

## Language

- Options: **Follow system**, **Português (Brasil)**, **Español**, **English**.
- Defined by the `AppLanguage` enum (`model/AppLanguage.kt`): `storageValue` is
  what goes to disk, `languageTag` is what becomes the locale.
- Persisted in `SharedPreferences` as `app_language`.
- Restored synchronously at ViewModel initialisation.
- The state lives in `EditorState.appLanguage`.
- Choosing a language calls `viewModel.setAppLanguage(...)` and then
  `Activity.recreate()`. The locale is only applied in `attachBaseContext`, so the
  recreation is what makes the choice visible.
- Language names are always written in their own language, so that whoever picked
  the wrong one can still recognise the way back.

> How the locale is applied and how the three resource folders are chosen is in
> [Internationalisation](en-Internacionalizacao).

## The settings screen

`ui/settings/SettingsScreen.kt` brings together, in this order:

| Section | Content |
|---|---|
| Theme | Light / Dark / Follow system |
| Language | Follow system / Português (Brasil) / Español / English |
| (no title) | How to use (tour), Privacy policy, What's new (changelog) |
| About | App name, installed version and contact |

> The displayed version is read from the `PackageManager`, not from a constant: it
> is the version actually installed on the device.

## First run

- `has_seen_tutorial` (DataStore) controls whether the tutorial has already been
  shown.
- `OpentxtApp` pushes `Screen.Tutorial` on top of the start screen when the value
  is `false`. The check requires the stack to be **only** on the start screen, so
  a file opened by another app is not interrupted by the tutorial.
- `markTutorialSeen()` writes `true` idempotently.
- The tutorial can be reviewed at any time via "How to use" in settings, even
  after being marked as seen.

## JSON format of the recents

JSON array of `RecentFile` objects:

```json
[
  {"uri":"content://...","name":"nota.txt","lastOpened":1733000000000}
]
```

Reading is tolerant: a truncated or malformed JSON produces whatever readable
entries there are instead of crashing the app.

## There are no settings for

- File size limit (fixed at 5 MiB)
- Recents limit (fixed at 10)
- Default encoding (autodetected)
- Document cache location (does not exist)
- Backup settings (backup disabled in the manifest)

## Corruption

If the preferences file is corrupted, the DataStore throws an `IOException` which
is caught and falls back to the empty default. The next write repairs it.

> The language does not go through that path, because it is not in the DataStore:
> an unknown value in `app_language` falls back to `SYSTEM` in
> `AppLanguage.fromStorage`, and the app goes back to following the device instead
> of failing.
