[[Português|Emulador]] · [[English|en-Emulador]] · [[Español|es-Emulador]]

# Android Emulator for Manual Testing

## Overview

The emulator is for **manual testing** of OpenTxt: navigation, behaviour
verification and reproducing bugs that the unit tests do not cover (see
[Tests](en-Testes)). The script of what to check on every run — including the new
screens (start, settings, first-run tour, what's new and privacy policy) — is on
that same page; this guide handles preparing and operating the emulator.

This guide assumes a machine **without a build toolchain** — no JDK, Gradle,
`build-tools` or `platforms`. In that scenario, the APK is produced in another
environment (the Codespaces dev container or the build machine, see
[Development](en-Desenvolvimento) and [Build](en-Build)) and arrives here ready
to be installed. Nothing stops you from building on the same machine as the
emulator: you just need the JDK 21 and the Android SDK described in
[Development](en-Desenvolvimento).

> The project's dev container does **not** provision an emulator or system
> images: `.devcontainer/setup-android-sdk.sh` installs only `platform-tools`,
> `platforms;android-37.2` and `build-tools;36.0.0`. The AVD described here is
> created outside it, with the machine's own `sdkmanager`.

The commands are shown in **PowerShell (Windows)**. On macOS or Linux, replace
`$env:LOCALAPPDATA\Android\Sdk` with `$ANDROID_HOME` (or `~/Android/Sdk`) and use
`adb` / `emulator` without the `.exe` suffix.

## Prerequisites

- `cmdline-tools` (for `sdkmanager` / `avdmanager`), `emulator` and
  `platform-tools` (`adb`) — nothing beyond that is needed to test;
- a system image with Google APIs, on the host architecture (`x86_64` on PCs,
  `arm64-v8a` on Apple Silicon);
- an AVD created from that image.

> The emulator needs **neither** the JDK **nor** Gradle. Installing Android
> Studio is a convenient way to get everything, but it is not required — the
> command-line SDK is enough.

### Variables used in the commands

The snippets below assume these variables, defined once in the PowerShell
session:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$emu = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
$avd = "OpenTxt_API37"
$apk = "C:\caminho\para\app-debug.apk"
$pkg = "io.github.lucasmm96.opentxt.debug"
```

The debug build's `applicationId` carries the `.debug` suffix (see
[Build](en-Build)), so it coexists with an installed release. If the commands do
not find the app, confirm the package with
`& $adb shell pm list packages | Select-String opentxt`.

### Creating the environment from scratch

The exact package identifiers vary with the SDK revision; list the available ones
before installing:

```powershell
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$sdkmanager = "$sdk\cmdline-tools\latest\bin\sdkmanager.bat"
$avdmanager = "$sdk\cmdline-tools\latest\bin\avdmanager.bat"

& $sdkmanager --list | Select-String "system-images;android-37"

& $sdkmanager "emulator" "platform-tools" `
    "system-images;android-37.0;google_apis;x86_64"

& $avdmanager create avd -n $avd `
    -k "system-images;android-37.0;google_apis;x86_64" -d pixel_8
```

> The emulator image does not need to match the project's `compileSdk` (37.2):
> the app has `minSdk` 26 and `targetSdk` 36, so any API 36 or higher image runs
> the current build. `system-images;android-37.0;google_apis;x86_64` and the
> `-d pixel_8` profile exist in the SDK repository and are enough.

The name `OpenTxt_API37` (the value of `$avd`) is just a convention — it only
needs to be the same in the other commands. `avdmanager list device` shows the
device profiles available for the `-d` parameter.

## Installed components

Orders of magnitude of disk space, useful for sizing the machine:

| Component | Typical path | Size |
|---|---|---|
| Android SDK | `%LOCALAPPDATA%\Android\Sdk` | a few GB |
| Android Emulator | `<sdk>\emulator` | ~1 GB |
| platform-tools (`adb`) | `<sdk>\platform-tools` | tens of MB |
| System image | `<sdk>\system-images\...` | ~5 GB |
| AVD | `%USERPROFILE%\.android\avd` | ~6 GB |

> The SDK requires no environment variables. If `adb` and `emulator` are not on
> the `PATH`, use the full path — that is what this guide does.

## Hardware acceleration

The emulator needs acceleration; without it the boot is slow enough to make
testing unworkable.

| Platform | Accelerator |
|---|---|
| Windows with Hyper-V / WSL2 / Docker Desktop active | **WHPX** |
| Windows without a hypervisor | AEHD or HAXM (discontinued) |
| macOS | Hypervisor.framework |
| Linux | KVM (`/dev/kvm` accessible) |

With the Windows hypervisor running, AEHD and HAXM do not work — acceleration
has to be via WHPX, which ships with Hyper-V. Confirm before blaming the
emulator:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -accel-check
# -> WHPX(10.0.xxxxx) is installed and usable.
```

## AVD configuration

Values that work well for OpenTxt:

| Item | Value |
|---|---|
| Name | `OpenTxt_API37` (free — it only needs to be consistent across the commands) |
| Device profile | Pixel 8 (or equivalent) |
| Android | 17 (API 37), tag `google_apis` |
| Architecture | `x86_64` on PC, `arm64-v8a` on Mac |
| Resolution | 1080 × 2400, 420 dpi |
| RAM | 4 GB |
| Cores | 4 |
| Data partition | 6 GB |
| Play Store | not included |
| Directory | `%USERPROFILE%\.android\avd\OpenTxt_API37.avd` |

> The API 37 image imposes a minimum of **4096 MB** of RAM. The emulator ignores
> lower values — the log records `Increasing RAM size to 4096MB`. It is not
> configurable.

## Starting and stopping

```powershell
& $emu -avd $avd     # start
& $adb emu kill      # stop
```

Always stop via the window's X or `emu kill` — never by killing the process from
Task Manager. A clean shutdown saves the snapshot; killing it forcibly can
corrupt it and force a cold boot.

Typical boot times (they vary with the host's CPU, disk and RAM):

| Scenario | Time |
|---|---|
| Cold boot (no snapshot) | ~2 min |
| Boot from the snapshot | ~20 s |

The emulator keeps a few GB of RAM occupied even when stopped. Since coming back
from the snapshot costs a few seconds, it is worth closing it between sessions.

## Snapshot (quick boot)

Quick boot does not restart Android — it freezes and unfreezes the whole virtual
machine. Practical consequences:

- The app comes back in the state it was left in: same PID, same open file, same scroll.
- Good for resuming a test session; bad for testing a first-use flow.
- The first-run tour is state like any other: it only appears while the
  `has_seen_tutorial` flag is not written, so quick boot does **not** bring it
  back. To see it again, you need `pm clear` (or `-wipe-data`).

```powershell
& $adb shell am force-stop $pkg               # the app starts from scratch
& $emu -avd $avd -no-snapshot-load            # cold boot, Android from scratch
& $emu -avd $avd -wipe-data                   # virgin device (erases everything)
```

The RAM snapshot takes a few GB inside the AVD, and the user data a few more.
Both grow with use. Periodically a `-wipe-data` followed by reinstalling the APK
is worth it, so that you are not testing on an accumulated environment.

## Installing and updating the APK

Point `$apk` at the APK produced by the build environment (for example,
`app/build/outputs/apk/debug/app-debug.apk`).

| Goal | Command |
|---|---|
| Install / update (keeps data) | `& $adb install -r $apk` |
| Downgrade to an older version | `& $adb install -r -d $apk` |
| Clear app data | `& $adb shell pm clear $pkg` |
| Uninstall | `& $adb uninstall $pkg` |
| Show the installed version | `& $adb shell dumpsys package $pkg` |

`pm clear` erases the data without uninstalling — faster than the
uninstall/install cycle when you want to test first use, including to see the
first-run tour again.

Drag and drop works too: drag the `.apk` into the emulator window and it installs
by itself, with no terminal.

## Navigating the emulator

The mouse is equivalent to the finger: click = tap, click and drag = swipe, hold
= long press, double click = double tap. Holding **Ctrl** down activates the
pinch gesture.

The **right sidebar** holds the device buttons: power, volume, rotate, take a
screenshot, zoom, back, home and recents.

The **⋮ (More)** button opens the **Extended Controls**:

| Panel | What it is for |
|---|---|
| Location | Simulate GPS (fixed coordinate or a moving route) |
| Battery | Level, charging state, temperature |
| Cellular / Phone | Network type, signal, simulated calls and SMS |
| Microphone | Input audio |
| Fingerprint | Biometrics |
| Virtual sensors | Accelerometer, gyroscope, orientation |
| Snapshots | Save and load named snapshots |
| Help | Full list of shortcuts |

For the full list of keyboard shortcuts, press **`F1`** inside the emulator. One
shortcut documented explicitly is `Ctrl+M` (Menu button).

The emulator does **not** offer virtual hardware for Bluetooth, NFC, SD card
insertion/ejection, connected headphones and USB.

## Diagnostics: screenshots and logs

Since the app may be built in another environment, a screenshot and logcat are
the most effective way to report a bug.

### Screenshot

```powershell
& $adb shell screencap -p /sdcard/bug.png
& $adb pull /sdcard/bug.png "$env:USERPROFILE\Desktop\bug.png"
```

> Do not use `adb exec-out screencap -p > arquivo.png` in PowerShell: PowerShell
> 5.1's binary redirection corrupts the PNG. The method above (capture in the
> guest and bring the file over with `pull`) produces a valid file.

### App logs

The full Android logcat is very verbose. Filter by the app's process:

```powershell
$p = (& $adb shell pidof -s $pkg).Trim()
& $adb logcat --pid=$p
```

| Goal | Command |
|---|---|
| Errors only | `& $adb logcat *:E` |
| Crashes only | `& $adb logcat -b crash -d` |
| Clear the buffer before reproducing | `& $adb logcat -c` |

Routine: `logcat -c` → reproduce the bug → `logcat -d` → copy the relevant
excerpt.

> Do not use `2>&1` with `adb` in PowerShell — it wraps the output in
> `NativeCommandError` noise.

## Network

Two traps when testing with a server:

- **`localhost` inside the emulator is the emulator itself**, not the host. The
  host is reachable at **`10.0.2.2`**.
- To expose a host port to the app: `& $adb reverse tcp:8080 tcp:8080`.

## Common problems

| Symptom | Solution |
|---|---|
| `adb devices` empty, but the window is open | `& $adb kill-server` and then `& $adb devices` |
| `device offline` | Wait ~30 s; if it persists, `kill-server` |
| Emulator frozen or black screen | Close the window; if it will not close, `& $adb emu kill`. Last resort: start with `-no-snapshot-load` |
| Slow boot or accumulated strange behaviour | Start with `-wipe-data` and reinstall the APK |
| Host out of RAM, everything stuttering | Close heavy applications — the emulator needs several GB |
| `emulator: already running` | An instance already exists; use the open window or `& $adb emu kill` |
| Extremely slow boot, with no acceleration | Run `-accel-check` (see above); with Hyper-V active, use WHPX |

## Quick reference

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$emu = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
$avd = "OpenTxt_API37"
$apk = "C:\caminho\para\app-debug.apk"
$pkg = "io.github.lucasmm96.opentxt.debug"

& $emu -avd $avd                   # start
& $adb emu kill                    # stop (saves snapshot)

& $adb install -r $apk             # install / update
& $adb shell pm clear $pkg         # clear data
& $adb shell am force-stop $pkg    # kill the process

& $adb shell screencap -p /sdcard/bug.png ; & $adb pull /sdcard/bug.png .
& $adb logcat -c ; & $adb logcat -b crash -d
```

## Known restrictions

- **RAM fixed at 4 GB** — imposed by the API 37 image, not configurable.
- **No build on the emulator host (by assumption)** — the guide installs no JDK,
  Gradle, `build-tools` or `platforms`; the APK comes from the build environment
  ([Development](en-Desenvolvimento), [Build](en-Build)).
- **`adb` and `emulator` outside the `PATH`** — use the full path.
- **No instrumented tests** — the emulator is for manual verification; automated
  coverage is described in [Tests](en-Testes).
- **No virtual hardware** for Bluetooth, NFC, SD card, headphones and USB.

## See also

- [Tests](en-Testes) — what is automated and the manual verification script.
- [Development](en-Desenvolvimento) — toolchain, JDK 21 and Android SDK.
- [Build](en-Build) — how to produce the APK that will be installed here.
- [Troubleshooting](en-SolucaoProblemas) — app problems, not emulator ones.
