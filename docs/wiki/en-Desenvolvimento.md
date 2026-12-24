[[Português|Desenvolvimento]] · [[English|en-Desenvolvimento]] · [[Español|es-Desenvolvimento]]

# Development Environment Setup

## Prerequisites

- **JDK 21** (required: AGP 9 + Kotlin 2.3.21)
- **Android SDK** with `platforms;android-37.2` (compileSdk 37 + `compileSdkMinor = 2`),
  `build-tools;36.0.0` (AGP 9.5's minimum and default), `platform-tools` and `cmdline-tools`
- **Gradle** (always via the `./gradlew` wrapper; there is no global Gradle)

## GitHub Codespaces

The environment is defined in `.devcontainer/devcontainer.json`:

- the Codespaces universal image (`mcr.microsoft.com/devcontainers/universal:linux`);
- the `java` feature with **JDK 21**, which sets `JAVA_HOME`;
- `ANDROID_HOME=$HOME/android-sdk`, with `platform-tools` and
  `cmdline-tools/latest/bin` on the `PATH`;
- the Docker volume `opentxt-gradle-cache` mounted at `~/.gradle`, so that the
  wrapper, dependencies and caches survive container rebuilds;
- `hostRequirements` of 2 vCPU / 8 GB / 32 GB, sized for this project.

Nothing needs to be installed by hand: provisioning runs on its own when the
Codespace is created (and on every rebuild).

### Automatic SDK provisioning

`.devcontainer/setup-android-sdk.sh` runs in `onCreateCommand` and is idempotent:
it downloads `cmdline-tools` (revision 240) when it is not on disk, accepts the
licences and installs **only** `platform-tools`, `platforms;android-37.2` and
`build-tools;36.0.0`, skipping whatever already exists. Any error stops execution
with a clear message. To run it again by hand:

```bash
bash .devcontainer/setup-android-sdk.sh
```

The script also confirms that the active `java` is JDK 21 — the universal image
brings more than one JDK in SDKMAN and the default may be a newer one.

## Outside Codespaces

Set `JAVA_HOME` (JDK 21) and `ANDROID_HOME` pointing at the SDK:

```bash
export JAVA_HOME=/caminho/para/o/jdk-21
export ANDROID_HOME=$HOME/android-sdk
```

As an alternative to `ANDROID_HOME`, you can use `sdk.dir` in `local.properties`
(a git-ignored file). In Codespaces that is not necessary: `ANDROID_HOME` already
comes from the dev container.

## Installing SDK components by hand

```bash
sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

## Build commands

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (signed only if keystore.properties exists; otherwise unsigned)
./gradlew assembleRelease

# Release AAB (same signing rule)
./gradlew bundleRelease

# Lint
./gradlew lint

# Install debug on the connected device
./gradlew installDebug

# Unit tests
./gradlew testDebugUnitTest
```

## Build constraints (project information)

- **Do not use the `kotlin-android` plugin**: AGP 9 compiles Kotlin natively. Applying the old plugin causes a build failure.
- **`compileSdkMinor = 2`** is required alongside `compileSdk = 37`.
- **`res/mipmap-anydpi-v26/`** must keep the `-v26` qualifier (the lint `ObsoleteSdkInt` warning is scoped to that folder).
- **`applicationId`** = `io.github.lucasmm96.opentxt` (app shipment ID)
- **`namespace`** = `com.opentxt.app` (names the R class and the generated packages — they are intentionally different)
- **Release signing**: `keystore.properties` (root, git-ignored) is loaded defensively. Without it, `assembleRelease` and `bundleRelease` produce **unsigned** artifacts instead of failing. See `keystore.properties.example`.

## Folder structure

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt
├── data/
│   ├── AppDataStore.kt
│   ├── LanguageRepository.kt
│   ├── OnboardingRepository.kt
│   ├── RecentFilesRepository.kt
│   └── ThemeRepository.kt
├── model/
│   ├── AppLanguage.kt
│   ├── RecentFile.kt
│   └── ThemeMode.kt
└── ui/
    ├── DocumentCodec.kt
    ├── DocumentWriter.kt
    ├── EditorScreen.kt
    ├── EditorViewModel.kt
    ├── IncomingFile.kt
    ├── OpentxtApp.kt
    ├── PersistableDocumentContracts.kt
    ├── RecentFileRow.kt
    ├── RecentFilesDrawer.kt
    ├── Screen.kt
    ├── SearchReplace.kt
    ├── SearchReplaceSheet.kt
    ├── changelog/
    │   ├── ChangelogData.kt
    │   └── ChangelogScreen.kt
    ├── privacy/
    │   └── PrivacyScreen.kt
    ├── settings/
    │   └── SettingsScreen.kt
    ├── start/
    │   └── StartScreen.kt
    ├── tutorial/
    │   ├── TutorialData.kt
    │   └── TutorialScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

`MainActivity` mounts `OpentxtApp` (`ui/OpentxtApp.kt`), which holds the `Screen`
stack (`ui/Screen.kt`) — there is no navigation library.

Tests:

```
app/src/test/java/com/opentxt/app/ui/
├── DocumentCodecTest.kt
├── DocumentWriterTest.kt
└── SearchReplaceTest.kt
```

## Manual testing on the emulator

The automated tests cover only the pure logic (see [Tests](en-Testes)). To verify
the app while it runs — navigation between screens, the first-run tour, SAF
flows, legacy encodings, theme, language switching, undo/redo — you need a
device or emulator.

The emulator can run on the same build machine or on another one with no
toolchain installed at all: the APK produced by `assembleDebug` is installed via
`adb`. The guide to preparing the AVD, installing/updating the APK, navigation
and collecting screenshots and logcat is in
[Android emulator for manual testing](en-Emulador).

## Git

Main branch: `main`. Do not commit directly to main without review (PR).

> The only automation in CI is `.github/workflows/wiki-sync.yml`, which mirrors
> `docs/wiki/` to the GitHub Wiki on every push to `main`. There is **no** CI for
> build, lint or tests: local build and lint are the main validation.
