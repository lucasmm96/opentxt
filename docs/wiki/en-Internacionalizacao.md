[[Português|Internacionalizacao]] · [[English|en-Internacionalizacao]] · [[Español|es-Internacionalizacao]]

# Internationalisation and Available Languages

## Base and overrides

The app uses strings in three locales:

| Locale | Content |
|---|---|
| `res/values/` | **English** (default/base) |
| `res/values-pt/` | **Brazilian Portuguese** (override) |
| `res/values-es/` | **Spanish** (override) |

> The strings in `res/values/` are the base. `values-pt` and `values-es` replace
> the strings that have a translation. Untranslated strings keep the base value
> (English).

Each locale folder contains four translatable files, and the four go together:

| File | Content |
|---|---|
| `strings.xml` | Interface (screens, buttons, dialogs, messages, plurals) |
| `tutorial.xml` | Text of the first-run tutorial |
| `privacy.xml` | Privacy policy read inside the app |
| `changelog.xml` | Release notes (one `string-array` per version) |

> `res/values/` also has `colors.xml` and `themes.xml`, which are not
> translatable.

## Choosing the language inside the app

The interface language is chosen **inside the app** and is **independent of the
device language**. What defines it is the `AppLanguage` enum
(`model/AppLanguage.kt`):

| Option | `storageValue` | `languageTag` | Resource folder |
|---|---|---|---|
| Follow system | `system` | (none) | the device's |
| Português (Brasil) | `pt-BR` | `pt-BR` | `values-pt` |
| Español | `es` | `es` | `values-es` |
| English | `en` | `en` | `values` (base) |

- `SYSTEM` carries no tag: it means "whatever the device is using".
- An unknown `storageValue` falls back to `SYSTEM` (`AppLanguage.fromStorage`),
  so renaming a value without a migration returns the app to the system
  behaviour instead of breaking.
- Language names are always written in their own language, in every locale:
  whoever picked the wrong one still needs to recognise the way back.

### Where the choice is stored

In `SharedPreferences` (`data/LanguageRepository.kt`, file `language`, key
`app_language`) — and **not** in the shared DataStore. The reason is the moment of
the read: the choice must be read **synchronously** in `attachBaseContext`, before
the Activity's resources exist and before any DataStore `Flow` could emit. See
[Preferences](en-Preferencias) for the full storage rule.

### How the choice is applied

`MainActivity.attachBaseContext` (`MainActivity.kt`) runs before `setContent`, and
that is where the locale goes in:

1. Reads the choice with `LanguageRepository(newBase).current()`.
2. Converts `languageTag` into a `Locale` (`Locale.forLanguageTag`). For `SYSTEM`,
   it uses `Resources.getSystem().configuration.locales[0]` — the platform's raw
   resources, which keep reporting the device locale even after a previous run
   changed the process default.
3. Calls `Locale.setDefault(locale)`, so that relative dates and any other
   default-locale formatting follow the app language, and not the device's.
4. Builds a `Configuration` with `setLocale` and hands it over via
   `createConfigurationContext`.

> This cannot be done in Compose: when `setContent` runs, the Activity's resources
> have already been built, and **every** string in the app — including the privacy
> policy and the release notes — resolves against them. That is why the language
> depends neither on the device locale nor on any system setting.

### Why changing the language recreates the Activity

`SettingsScreen` calls `viewModel.setAppLanguage(...)` and then
`Activity.recreate()`. Since the locale is applied in `attachBaseContext`, the
recreation is the only path that makes the new language appear: the Activity is
rebuilt, `attachBaseContext` runs again and now reads the newly written value.

> The write uses `apply()`, which updates the in-memory map straight away, so the
> re-read during the recreation always sees the new value.

## Plurals

Plurals use the Android `<plurals>` syntax with `quantity` attributes.
**Portuguese and Spanish require the `many` quantity** alongside `one`/`other`,
and the app's four plurals already have it in both locales:

| Plural | Where it appears |
|---|---|
| `search_matches` | Search match counter |
| `status_words` | Word counter in the status bar |
| `status_chars` | Character counter in the status bar |
| `status_lines` | Line counter in the status bar |

> The `lint` tool warns when a translated locale omits `many`. English (base) uses
> only `one`/`other`, which is correct for the language.

## Accessing strings in Compose

- Compose uses `LocalResources.current` to access strings — only it invalidates on
  a configuration change, because it is recomposed when the locale changes.
- `LocalContext.getString()` does **not invalidate** on a configuration change (it
  uses the current Activity's context), and lint fails the build
  (`abortOnError = true`) if it is used inside composables.

> Example in the code: `EditorScreen` keeps `val resources = LocalResources.current`
> and builds the messages from it, precisely so that a language switch is reflected
> in the messages.

## Naming convention

- The string keys are **the same in the three files** — the three `strings.xml`
  have exactly the same set of resources, and the same goes for `tutorial.xml`,
  `privacy.xml` and `changelog.xml`.
- Only the text value changes. Some values are deliberately the same in the three
  locales: the app name and the names of the languages themselves.
- New strings must be added to the three locales simultaneously — and, in the case
  of tutorial, privacy and release notes, to the corresponding file in the three
  locales, not just to `strings.xml`.
