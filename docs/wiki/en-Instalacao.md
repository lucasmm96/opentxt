[[Português|Instalacao]] · [[English|en-Instalacao]] · [[Español|es-Instalacao]]

# Installation and First Steps

## Installation

- **Google Play** — not published yet. The checklist in
  `docs/play-store/checklist.md` records that no Play Console step has been
  carried out; the process is in [Release](en-Release).
- **Manual installation** — install an APK produced by the build
  ([Build](en-Build)). To install and test on an emulator (including
  `adb install -r`, `pm clear` and logcat), see
  [Android emulator for manual testing](en-Emulador).

Requirement: **Android 8.0 (API 26)** or higher — it is the app's `minSdk`.

## First steps

1. **First-run tutorial.** On first launch the app shows a seven-page tour —
   welcome, create and open, edit, find and replace, recent files, theme and
   language, privacy. Swipe or use **Next** until **Get started**; **Skip** ends
   the tour right away. It appears **only once** and can be reviewed later in
   **Settings → How to use**.
2. **Start screen.** This is the screen that opens the app:
   - **New document** — opens the editor with a blank document.
   - **Open file** — opens the Android file picker.
   - **Recent files** — the last files opened or created; tap to reopen, or tap
     the remove icon to take it off the list. On the first run the list is empty.
   - The **gear icon** in the top bar opens **Settings**.
3. **Editor.** A blank document shows the text "Start typing…". The top bar
   carries the file name — **Untitled** until it has been saved, with a `•` next
   to it when there are unsaved changes — and the Undo, Redo, Save, Find and
   **⋮** (more options) actions. In the status bar, the word, character and line
   counts.
4. **Editor ⋮ menu**:
   - Recent files (opens the side drawer; the drawer itself has a back button)
   - New
   - Open
   - Theme: Light / Dark / Follow system (the current option appears checked)
   - Privacy policy
5. **Back** closes the document and returns to the start screen — if there are
   unsaved changes, the app asks first. On the start screen, Back closes the app.
   When the editor was opened by another app (a file sent to it), Back closes the
   app directly, without going through the start screen.

> If the app was opened from another app — "Open with" or sharing a text file —
> it goes straight to the editor and the first-run tutorial does not interrupt.
> The tour appears on the next normal launch.

## Saving a document for the first time

If you created a new document (with no URI), tapping **Save** opens the Android
file creation picker. Choose where to save it and give it a name. The document
is saved as UTF-8.

> A file opened in an encoding the app does not recognise cannot be overwritten:
> saving warns that you have to choose where to write the UTF-8 copy.

## Opening a file

On the start screen, tap **Open file**; inside the editor, use **⋮ → Open**. The
Android picker opens. Navigate to the file you want and select it. The file is
read and shown in the editor.

> The app uses `ACTION_OPEN_DOCUMENT` (SAF), so it works with internal storage,
> SD cards and cloud providers (Google Drive, Dropbox, etc.) that implement the
> Storage Access Framework.

## Settings

Opened by the gear on the start screen:

| Section | Content |
|---|---|
| Theme | Light / Dark / Follow system |
| Language | Follow system / Português (Brasil) / Español / English |
| — | How to use (tour), Privacy policy, What's new |
| About | App name, installed version and contact e-mail |

> Changing the language recreates the Activity: the locale is applied in
> `attachBaseContext`, before any screen exists, so the choice applies to the
> whole app — including the text of the privacy policy and of what's new.
> Language names always appear in their own language, so that whoever picked the
> wrong one can find their way back.
