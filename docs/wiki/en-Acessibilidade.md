[[Português|Acessibilidade]] · [[English|en-Acessibilidade]] · [[Español|es-Acessibilidade]]

# Accessibility

## Current state

The app **has no accessibility layer of its own**: what exists is what Jetpack
Compose + Material 3 provide by default, plus a few pointed decisions on the new
screens — icon labels, a semantics role in Settings and decorative icons marked
as such. There is no custom `semantics { }`, `liveRegion`, `stateDescription`,
`heading()` nor automated accessibility tests.

### What works (via Compose/Material 3)

- **Touch targets** — `IconButton` buttons have an accessible minimum size (48dp
  minimum per the Material spec).
- **Contrast** — Material 3 guarantees accessible contrast in light/dark and
  dynamic themes.
- **Semantics** — Composables such as `Text`, `IconButton`, `AlertDialog` have
  native semantics for TalkBack/screen readers.
- **Content descriptions** — every `IconButton` that has no text next to it has a
  `contentDescription`: "Back" (`action_back`), "Undo", "Redo", "Save",
  "Search", "More options", "Settings" (`settings_title`) and "Remove from list"
  (`recents_remove`). Icons that accompany already visible text — those of the
  start screen buttons, the `leadingIcon` of menu items, the icon of each
  tutorial page — use `contentDescription = null`, which is correct: repeating
  the label would make TalkBack read everything twice.
- **Form labels** — the find and replace fields use `label` (Material's
  persistent label), and not just the placeholder.
- **Semantics role in Settings** — the theme and language rows use
  `Modifier.selectable(role = Role.RadioButton)` with `RadioButton(onClick = null)`,
  so that TalkBack announces role, label and selected state in a single node.
- **Key navigation** — default focus via Tab/Arrows on the controls, and the
  editor responds to `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`, captured in
  `onPreviewKeyEvent` before the text field acts.
- **Skippable content** — no decorative content blocks navigation.
- **RTL** — the manifest declares `supportsRtl="true"` and the directional icons
  use the `AutoMirrored` variants (back, undo, redo, new document). None of the
  three bundled languages is RTL, so this is not exercised today.

### Start screen (`ui/start/StartScreen.kt`)

- The settings button is an `IconButton` with a `contentDescription` of
  `settings_title`; the two main buttons ("New document", "Open file") have
  visible text and a decorative icon.
- It is the root of the navigation stack, so it **has no back button**: the
  system back closes the Activity (`BackHandler(enabled = stack.size > 1)` in
  `ui/OpentxtApp.kt`).
- The recents use `RecentFileRow`, shared with the editor drawer: the row itself
  is `Modifier.clickable` **without a `role`**, and the remove button is an
  `IconButton` with a `contentDescription`. Because it is clickable, it forms its
  own node and is not absorbed by the row — it remains a separate target.

### Settings (`ui/settings/SettingsScreen.kt`)

- Labelled back button (`action_back`).
- The theme and language rows are the **only place in the app with an explicit
  semantics role** (see above).
- The three action rows — How to use, Privacy policy, What's new — are
  `ListItem` with `Modifier.clickable` and **no `role`**: TalkBack announces them
  as clickable text, not as buttons. It is an inconsistency with respect to the
  radio rows right above, which expose a role.
- Changing the language calls `Activity.recreate()`, which is what applies the
  locale. The side effect is that **TalkBack's focus position is lost**: anyone
  navigating by screen reader returns to the top of the screen after the switch.

### First-run tutorial (`ui/tutorial/TutorialScreen.kt`)

- **No `TopAppBar`**: there is no title and no visible back button. The exits are
  "Skip", the final button ("Get started") and the system back
  (`BackHandler { onDone() }`), which marks the tutorial as seen just like the
  others.
- The pages are a `HorizontalPager`: the content is scrollable, so it is possible
  to advance by gesture, and the "Next" button walks the same sequence.
- **The page indicator is the weak point.** They are `Box` with `background` and
  `size` and nothing else: there is no "page 2 of 7" nor even a node for TalkBack
  to focus. The distinction between active and inactive is colour (`primary`
  against `outlineVariant`) **and** size (10dp against 8dp), so it does not
  depend on colour alone — but the size difference is 2dp.
- The icon of each page is decorative (`contentDescription = null`), correct
  because title and body come as text.

### What's new (`ui/changelog/ChangelogScreen.kt`)

- Labelled back button.
- The marker of the installed version is a `Text` (`changelog_current`), not
  colour alone: it does not depend on colour to be perceived.
- The cards are `Surface` with texts; nothing is clickable, so there is nothing
  beyond the content to announce.

### Privacy policy (`ui/privacy/PrivacyScreen.kt`)

- Labelled back button.
- The blocks are `Text` and `Surface` with text; the list items carry a literal
  "•  " at the start of the text, not an icon nor colour.
- The open-in-browser button is a `TextButton` with a label, and the URL also
  appears as text.

### Editor (`ui/EditorScreen.kt`)

- Top bar: Undo, Redo, Save, Search and More options, all labelled. Undo and redo
  stay `enabled = false` when there is no history, and Compose announces
  "disabled".
- **The theme selector in the overflow menu is worse than the one in Settings.**
  The active theme is marked only by an
  `Icon(Icons.Filled.Check, contentDescription = null)`;
  `DropdownMenuItem` does not expose a selected state and the icon contributes no
  text, so anyone using a screen reader does not find out which theme is active.
  In Settings the same state is exposed correctly as `Role.RadioButton` +
  `selected`.
- The counters (words, characters, lines) are plain `Text` with
  `pluralStringResource`. They have no `accessibilityLiveRegion` configured, so
  they may not be announced automatically by TalkBack when they change.
- The placeholder ("Start typing…") is a `Text` sibling of the `BasicTextField`
  inside the same `Box`, with no `clearAndSetSemantics` nor `invisibleToUser`: it
  exposes a semantics node of its own, next to the field.
- The unsaved changes dialog is a Material 3 `AlertDialog`, with native modal
  dialog semantics and labelled buttons ("Save", "Discard", "Cancel").
- The button that closes the recents drawer uses the back arrow and the
  `action_back` label ("Back"), even though the action is to close the drawer.

### What is **not** implemented

- **Detailed descriptions** of complex elements (e.g. the text editor).
- **Live regions** for announcing changes (counters, snackbar).
- **`stateDescription`** for states that today exist only visually — the tutorial
  page indicator and the active theme in the editor menu.
- **Custom focus ordering**.
- **Automated accessibility tests** (Robolectric/Espresso with
  `AccessibilityNodeInfo`); there is no `androidTest` source set.

### Known limitations

- The editor (`BasicTextField`) is monospaced and unformatted; there is no
  support for rich text or for announcing selection/cursor position.
- Find/replace does not announce the number of matches found — the text exists on
  screen, but it is not a `liveRegion`.
- The tutorial does not expose which page the user is on to anyone using a screen
  reader.
- Changing the language restarts the Activity and, with it, TalkBack's focus
  position.
- Dynamic themes (Material You) can affect contrast if the user's wallpaper
  generates a palette with low contrast (outside the app's control).

## Recommended verification

When testing manually:

1. Turn on **TalkBack** (Settings > Accessibility > TalkBack).
2. **Start screen**: the two buttons and the settings icon; open a recent and
   remove a recent (the remove button is a separate target).
3. **Settings**: walk the theme and language rows and check that each one is read
   with an option role and a selected state; then change the language and observe
   where focus lands after the Activity restarts.
4. **Tutorial**: close it via "Skip", via the final button and via back. Check
   what TalkBack reads on the page indicator — today, nothing.
5. **Editor**: top bar, overflow menu (especially whether it is possible to tell
   which theme is active), find/replace and the unsaved changes dialog.
6. Type in the editor — TalkBack should announce typed characters (default
   `BasicTextField` behaviour).

> There are no automated accessibility tests in the current project.
