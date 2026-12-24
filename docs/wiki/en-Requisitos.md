[[Português|Requisitos]] · [[English|en-Requisitos]] · [[Español|es-Requisitos]]

# Requirements and Compatibility

## Minimum Android version

- **minSdk**: 26 (Android 8.0 Oreo)
- **targetSdk**: 36
- **compileSdk**: 37.2 (API 37.1 — Android 16 QPR2)

## Build

| Component | Version |
|---|---|
| AGP (Android Gradle Plugin) | 9.5.3 |
| Gradle | 9.9.3 |
| Kotlin | 2.3.21 |
| JDK | 21 (required) |
| Android SDK Platform | 37.2 |
| Build Tools | 36.0.0 (minimum and default for AGP 9.5) |

The Codespaces dev container provisions JDK 21 and the SDK components
(`platforms;android-37.2`, `build-tools;36.0.0`, `platform-tools`,
`cmdline-tools`) automatically — see [Development](en-Desenvolvimento).

> **Important:** AGP 9 compiles Kotlin on its own. The `kotlin-android` plugin
> **must not be applied** — that causes a build failure.
> The `kotlin-compose` plugin is applied and it is what pins the Kotlin Gradle Plugin version.

## Compatibility

- **Android 8.0+** (API 26)
- Supported architectures: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`
- Dynamic themes (Material You) from Android 12 (API 31+)

## Permissions

The app **declares no dangerous permission** in the manifest. File access is
granted case by case by the Android picker (Storage Access Framework). There is
no `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE` or
`MANAGE_EXTERNAL_STORAGE`. The `INTERNET` and `ACCESS_NETWORK_STATE`
permissions are declared, but used only to request and show the Google AdMob
ads.
