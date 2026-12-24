[[Português|Build]] · [[English|en-Build]] · [[Español|es-Build]]

# Build Process and Version Generation

> The commands below assume the Codespaces dev container, which provides
> **JDK 21** and the **Android SDK** (via `ANDROID_HOME`). Outside it, set
> `JAVA_HOME` (JDK 21) and `ANDROID_HOME` — see [Development](en-Desenvolvimento).

## Module configuration

Everything is in `app/build.gradle.kts`:

| Item | Value | Note |
|---|---|---|
| `namespace` | `com.opentxt.app` | Names the `R` class and the code packages. |
| `applicationId` | `io.github.lucasmm96.opentxt` | The app's public identity. Different from `namespace` on purpose. |
| `minSdk` | 26 | Android 8.0. |
| `targetSdk` | 36 | Below `compileSdk`, deliberately. |
| `compileSdk` | 37 + `compileSdkMinor = 2` | Compose requires compiling against API 37.1 or newer. |
| `versionCode` / `versionName` | `2` / `"0.2.0"` | See the Version section, below. |
| Java | 17 | `sourceCompatibility` / `targetCompatibility`. |

## Builds

### Debug

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

- `applicationIdSuffix = ".debug"` → installs side by side with release.
- `isMinifyEnabled = false`
- Signed with the debug key that AGP generates on its own (it is not the upload key).

### Release

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

- `isMinifyEnabled = true`
- `isShrinkResources = true`
- ProGuard: `proguard-android-optimize.txt` + `proguard-rules.pro`

### Bundle (AAB) for the Play Store

```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

- Same minify/shrink as the release APK.
- Signing: reads `keystore.properties` (see below).
- `bundle { language { enableSplit = false } }` — the app has its own language
  picker, so the AAB carries the three locales (`values/`, `values-pt/`,
  `values-es/`) instead of relying on the Play language split.

## Release signing

The `keystore.properties` file at the repository root (git-ignored; see
`keystore.properties.example`):

```properties
storeFile=upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

> `storeFile` is resolved from the repository root
> (`rootProject.file(...)` in `app/build.gradle.kts`).

> If `keystore.properties` does not exist, `bundleRelease` still **succeeds** and
> produces an **unsigned** AAB. The Play Console rejects unsigned AABs. Use the
> unsigned AAB only to validate the build pipeline.

### Generating an upload keystore

```bash
keytool -genkeypair -v \
  -keystore upload-keystore.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

The same command, with the names `keystore.properties.example` expects. Fill
`keystore.properties` in with the path and the passwords.

> **Keep the keystore and the passwords**. Losing the upload key prevents future
> updates in the Play Console (it is not possible to generate a new upload key).

## Version

In `app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 2
    versionName = "0.2.0"
}
```

- `versionCode`: integer, must increase with every release.
- `versionName`: semantic string, not checked by the system.
- The `versionName` also appears in `ui/changelog/ChangelogData.kt` and in the
  `string-array` `changelog_<versão>` of the three `values*/changelog.xml`: the
  "current version" badge on the What's new screen compares the entry with the
  installed version, so a bump touches all three places — see
  [Release](en-Release).

## Lint

```bash
./gradlew lint
```

Configuration in `app/lint.xml`:

- `ObsoleteSdkInt` is ignored only in `src/main/res/mipmap-anydpi-v26/`
  (needed for the adaptive icon to work).
- `checkDependencies = false` — dependencies are not part of the analysis.

`abortOnError = true` — errors stop the build; warnings do not.

## Dependencies

Managed in `gradle/libs.versions.toml`:

- AGP 9.5.3
- Gradle 9.9.3 (set in the wrapper, `gradle/wrapper/gradle-wrapper.properties`)
- Kotlin 2.3.21 (via the Compose plugin)
- Compose BOM 2026.11.01
- AndroidX Core KTX 1.19.1, Activity Compose 1.13.0, Lifecycle 2.11.1
- DataStore 1.3.0
- Material Icons Extended 1.7.8
- JUnit 4.13.2 (unit tests only)

> There is **no `kotlin-android` plugin**. The `kotlin-compose` plugin pins the
> Kotlin Gradle Plugin version.

## Generated artifacts

| Command | Output | Purpose |
|---|---|---|
| `assembleDebug` | `app-debug.apk` | Local installation/testing |
| `assembleRelease` | `app-release.apk` | Direct distribution (sideload) |
| `bundleRelease` | `app-release.aab` | Upload to the Play Console |

`app-debug.apk` is the artifact for manual testing: installation and updating on
the emulator, `pm clear`, screenshots and logcat are in
[Android emulator for manual testing](en-Emulador).

## Incremental build

The `./gradlew` wrapper uses the Gradle cache. Changes only in Kotlin/Compose
recompile only what is needed.

## Known build problems

- JDK < 21 active → failure with a class file version error. The dev container
  points `JAVA_HOME` at JDK 21.
- No `ANDROID_HOME` (nor `sdk.dir` in `local.properties`) → "SDK location not
  found". In Codespaces the dev container exports `ANDROID_HOME`.
- `compileSdkMinor = 2` missing → compilation error (the AndroidX libraries require API 37.1+).
- `kotlin-android` plugin applied → failure on AGP 9.
