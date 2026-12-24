[[Português|Interface]] · [[English|en-Interface]] · [[Español|es-Interface]]

# Interface and Navigation

## Overview

The app is organised into six screens. There is no navigation library:
`OpentxtApp` keeps a simple list of screens, where going forward appends to the
end and going back removes the last item.

| Screen | How you get there |
|---|---|
| **Home** | The app's start screen |
| **Editor** | "New document", "Open file", a recent file, or a file sent by another app |
| **Settings** | Gear icon in the top bar of Home |
| **How to use** (tour) | First run, or Settings ▸ How to use |
| **What's new** | Settings ▸ What's new |
| **Privacy Policy** | The editor's **⋮** menu, or Settings ▸ Privacy policy |

```
Home ──▶ Editor ──▶ Privacy Policy
  │
  ├──▶ Settings ──┬──▶ How to use (tour)
  │               ├──▶ Privacy Policy
  │               └──▶ What's new
  │
  └──▶ Tour (first run only)
```

The start screen is **Home**, except in two cases, where the app opens straight
into the **Editor**: when a file was sent by another app and when there is a
document restored after the process was killed. A file sent by another app while
another screen is open pushes the Editor on top of it.

The tour is only pushed when the stack contains exactly the Home screen — an app
opened from another app is not interrupted by it.

## Screen stack and the Back button

The stack is saved by the screen keys, so it survives the process being killed:
the session comes back on the same screen it was on.

| Screen | What Back does |
|---|---|
| **Home** | Exits the app (the start screen has no Back handling of its own) |
| **Editor** | Closes the document — with the unsaved-changes dialog, if there is one — and goes back to the previous screen. If the Editor is the only screen (app opened from another app), it exits the app |
| **Settings** | Goes back to the previous screen (the same as the ← arrow in the bar) |
| **Privacy Policy** | Goes back to the previous screen |
| **What's new** | Goes back to the previous screen |
| **How to use** | Ends the tour and marks it as seen |

> Closing the document with Back is not the same as merely leaving the screen:
> the Editor clears the content before going back, so that the start screen never
> shows up underneath a document with pending changes.

## Start screen

```
┌──────────────────────────────────────────┐
│ opentxt                              ⚙  │ ← top bar
├──────────────────────────────────────────┤
│ ┌──────────────────────────────────────┐ │
│ │             New document             │ │
│ └──────────────────────────────────────┘ │
│ ┌──────────────────────────────────────┐ │
│ │               Open file              │ │
│ └──────────────────────────────────────┘ │
│                                          │
│ Recent files                             │
│   report.txt                             │
│   5 minutes ago                      ✕   │
│   notes.md                               │
│   2 days ago                         ✕   │
└──────────────────────────────────────────┘
```

| Element | Action |
|---|---|
| **opentxt** | App name, no action |
| **⚙** | Opens Settings |
| **New document** | Creates a blank document and opens the Editor |
| **Open file** | Opens the system file picker, restricted to `text/*` |
| **Recent files** | List of up to 10 files; tapping one opens it in the Editor |
| **✕** | Removes the file from the recents list (it does not delete the file) |

When the list is empty, its place shows "No recent files". The list is filtered
before it appears: entries whose file was deleted or moved, or whose permission
expired, are not shown.

The start screen is only shown with an empty document, so none of these actions
needs the unsaved-changes warning.

## Editor

```
┌─────────────────────────────────────────────────┐
│ file-name.txt •             ↶  ↷  💾  🔍  ⋮     │ ← top bar
├─────────────────────────────────────────────────┤
│                                                 │
│              EDITING AREA                       │ ← monospaced text
│                                                 │
├─────────────────────────────────────────────────┤
│ 12 words   48 characters   3 lines              │ ← status bar
└─────────────────────────────────────────────────┘
```

The top bar has **no** side menu icon and no back arrow: the document is closed
with the system Back button/gesture.

| Element | Action |
|---|---|
| **Title** | File name, or "Untitled" when it has not been saved yet. A **•** at the end indicates unsaved changes |
| **↶** (undo) | Undoes the last edit; it is disabled when there is nothing to undo |
| **↷** (redo) | Redoes the last undone edit; it is disabled when there is nothing to redo |
| **💾** (save) | Saves the current document. With no file yet, it opens the system picker to choose where to create it |
| **🔍** (find) | Opens the find and replace sheet |
| **⋮** (more) | Opens the editor's only menu |

The **⋮** menu contains, from top to bottom:

| Item | Action |
|---|---|
| **Recent files** | Opens the recents drawer |
| **New** | Creates a blank document |
| **Open** | Opens the system file picker |
| **Light** / **Dark** / **Follow system** | Chooses the theme; a ✓ marks the active theme |
| **Privacy policy** | Opens the privacy policy inside the app |

When the document is empty, the editing area shows the placeholder text
"Start typing…".

### Status bar (bottom)

Shows in real time:

- **Words** — counted on every keystroke
- **Characters** — total character count
- **Lines** — number of lines (`\n`)

The counters use pluralization (singular/plural) in every supported language.

## Find and replace

It opens as a bottom sheet, over the editor:

| Element | Action |
|---|---|
| **Find** | Text to locate |
| **Replace with** | Text that goes in its place |
| **Match case** | When unchecked, the search ignores case |
| Counter | Shows "Type something to find", "No matches" or the number of matches found |
| **Replace all** | Replaces every match at once; it is disabled while there are none |

The replacement goes into the same edit history as typed text, so it can be
undone with Undo or `Ctrl+Z`.

## Recents drawer

Opened by the editor's **⋮** menu. It is a side drawer with a ← arrow and the
title "Recent files", the same list of up to 10 files as the start screen and the
**✕** to remove an entry. When there is no file at all, it shows "No recent
files".

As on the start screen, the list is filtered when it is opened. Tapping a file
goes through the same unsaved-changes warning as any other way of opening a
document.

## Unsaved-changes dialog

It appears when creating a document, opening another file, opening a recent,
receiving a file from another app or closing the document while there are pending
changes.

| Button | Action |
|---|---|
| **Save** | Saves and only then runs the action that was waiting |
| **Cancel** | Closes the dialog and does nothing else |
| **Discard** | Discards the changes and runs the action |

> If the document has no file yet, "Save" opens the system picker to choose where
> to create it; the pending action is only resumed after the write finishes. If
> the user gives up on the picker, the pending action is discarded. If the write
> fails, a message appears with the "Save as" option.

## Settings

Opened by the ⚙ on the start screen. It has a ← arrow to go back.

| Section | Content |
|---|---|
| **Theme** | Light, Dark or Follow system |
| **Language** | Follow system, Português (Brasil), Español or English |
| **How to use** | Opens the tour |
| **Privacy policy** | Opens the privacy policy inside the app |
| **What's new** | Opens the release notes |
| **About** | App name, "Version X" (the installed version, read from the system) and the contact |

The chosen language applies to the app only and is independent of the device
language. Because the language is applied before the screen exists, changing the
choice rebuilds the Activity so that the change shows up. Language names are
always written in their own language, so that whoever picked the wrong one can
recognise the way back.

## How to use (tour)

Seven swipeable pages, one per topic: welcome, create and open, edit, find and
replace, recent files, theme and language, and privacy. Each page has an icon, a
title and a text.

At the bottom there is a page indicator and a button: **Next** up to the last
page and **Get started** on it. The **Skip** button appears on every page except
the last one, where "Get started" already ends the tour.

The tour appears only once, on the first run. Reaching the end, skipping or going
back with the system button all amount to the same thing: the tour is marked as
seen and does not appear again. It can be reviewed at any time in
Settings ▸ How to use.

## What's new

Opened in Settings ▸ What's new. It has a ← arrow to go back.

Each published version appears in a card, from the most recent to the oldest,
with the list of highlights for that version. The version installed on the device
gets the "Current version" label.

## Privacy Policy

Opened by the editor's **⋮** menu or in Settings ▸ Privacy policy. It has a ←
arrow to go back.

The text is read from the app's own resources — so it appears in the chosen
language and does not depend on the network. The screen shows, in order:

- the document identification data (app, package, owner, effective date);
- a highlighted summary, in bullet form;
- the numbered sections of the policy, with subheadings, bullets and a callout;
- the "Open the official version in a browser" button, with the address just
  below it.

The published address is the canonical version; the copy inside the app is a
mirror maintained by hand. The only action on the screen that leaves the app is
the explicit tap on that button: the app itself has no network access.

## Theme

The theme can be **Light**, **Dark** or **Follow system**. The choice is
persisted in DataStore and restored when the app is reopened, and can be made
both in the editor's **⋮** menu and in Settings.

From Android 12 onwards, the app uses dynamic colours (Material You) that adapt
to the user's wallpaper. On earlier versions, it uses the app's own palette.

## Keyboard shortcuts (physical keyboard)

| Shortcut | Action |
|---|---|
| `Ctrl+Z` | Undo |
| `Ctrl+Shift+Z` | Redo |
| `Ctrl+Y` | Redo |

The shortcuts work in the editing area and act on the same history as the ↶ and
↷ buttons. The history is cleared when a document is replaced wholesale (new
document or file opened), so `Ctrl+Z` does not reach the previous document.
