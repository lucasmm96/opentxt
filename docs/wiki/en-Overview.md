[[Português|Overview]] · [[English|en-Overview]] · [[Español|es-Overview]]

# Overview and Goals

## What OpenTxt is

OpenTxt is a simple text editor for Android, focused on:

- **Editing files in place** — without importing, copying or duplicating.
- **Working offline for editing** — the network is only used to request and show ads.
- **Respecting privacy** — no accounts, no telemetry; ads are served by Google AdMob.
- **Being lightweight** — minimal dependencies, UI in Jetpack Compose + Material 3.

## Problem it solves

Most Android text editors require broad storage permissions
(`READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`) or copy the files into a
private area of the app. OpenTxt uses Android's **Storage Access Framework
(SAF)**: the user picks the file through the system picker, Android grants
permission only for that file, and the app reads/writes directly at the original
location.

## Target audience

Anyone who needs to edit plain text files on Android: notes, code,
configuration files, Markdown, CSV, logs, scripts.

## Non-goals

- Cloud sync
- Automatic backup/versioning
- Rich formatting (RTF, DOCX)
- Regular expressions in search
- Real-time collaboration

## Project status

Current version: `0.2.0` (`versionCode` 2), in active development.

Version 0.2.0 organised the app into screens: a start screen with new document,
open file and recent files; a settings screen; a language picker (Portuguese,
Spanish and English, independent of the device language); a first-run tutorial;
and version history and privacy policy inside the app. The version history lives
in `res/values*/changelog.xml` and is shown in
**Settings → What's new**.

The app is published on Google Play
(`io.github.lucasmm96.opentxt`), at version **0.1.0**. Version 0.2.0 is already
in the repository and has its store listing prepared in `docs/play-store/`, but
it has not been submitted to the store yet — see
[Release and publishing process](en-Release).

> The store listing is independent of the code: what is published is the version
> that went through the Play Console, not necessarily the one on `main`.
