[[Português|Build]] · [[English|en-Build]] · [[Español|es-Build]]

# Proceso de Build y Generación de Versiones

> Los comandos de abajo asumen el dev container de Codespaces, que proporciona
> el **JDK 21** y el **Android SDK** (vía `ANDROID_HOME`). Fuera de él, define
> `JAVA_HOME` (JDK 21) y `ANDROID_HOME` — ver [Desarrollo](es-Desenvolvimento).

## Configuración del módulo

Todo en `app/build.gradle.kts`:

| Ítem | Valor | Observación |
|---|---|---|
| `namespace` | `com.opentxt.app` | Nombra la clase `R` y los paquetes del código. |
| `applicationId` | `io.github.lucasmm96.opentxt` | Identidad pública de la app. Diferente del `namespace` a propósito. |
| `minSdk` | 26 | Android 8.0. |
| `targetSdk` | 36 | Por debajo del `compileSdk`, deliberadamente. |
| `compileSdk` | 37 + `compileSdkMinor = 2` | Compose exige compilar contra API 37.1 o más nueva. |
| `versionCode` / `versionName` | `2` / `"0.2.0"` | Ver la sección Versión, abajo. |
| Java | 17 | `sourceCompatibility` / `targetCompatibility`. |

## Builds

### Debug

```bash
./gradlew assembleDebug
```

Salida: `app/build/outputs/apk/debug/app-debug.apk`

- `applicationIdSuffix = ".debug"` → se instala junto al release.
- `isMinifyEnabled = false`
- Firmado con la debug key que AGP genera solo (no es la upload key).

### Release

```bash
./gradlew assembleRelease
```

Salida: `app/build/outputs/apk/release/app-release.apk`

- `isMinifyEnabled = true`
- `isShrinkResources = true`
- ProGuard: `proguard-android-optimize.txt` + `proguard-rules.pro`

### Bundle (AAB) para Play Store

```bash
./gradlew bundleRelease
```

Salida: `app/build/outputs/bundle/release/app-release.aab`

- Mismo minify/shrink que el APK de release.
- Firma: lee `keystore.properties` (ver abajo).
- `bundle { language { enableSplit = false } }` — la app tiene su propio selector
  de idioma, así que el AAB lleva los tres locales (`values/`, `values-pt/`,
  `values-es/`) en lugar de depender del split por idioma de Play.

## Firma de release

Archivo `keystore.properties` en la raíz del repositorio (git-ignored; ver
`keystore.properties.example`):

```properties
storeFile=upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

> `storeFile` se resuelve desde la raíz del repositorio
> (`rootProject.file(...)` en `app/build.gradle.kts`).

> Si `keystore.properties` no existe, `bundleRelease` igualmente **tiene éxito** y
> produce un AAB **sin firmar**. El Play Console rechaza AAB sin firmar. Usa el
> AAB sin firmar solo para validar el pipeline de build.

### Generar keystore de upload

```bash
keytool -genkeypair -v \
  -keystore upload-keystore.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

El mismo comando, con los nombres que espera `keystore.properties.example`.
Rellena `keystore.properties` con la ruta y las contraseñas.

> **Guarda el keystore y las contraseñas**. Perder la upload key impide
> actualizaciones futuras en el Play Console (no es posible generar una nueva
> upload key).

## Versión

En `app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 2
    versionName = "0.2.0"
}
```

- `versionCode`: entero, debe aumentar en cada release.
- `versionName`: string semántico, no verificado por el sistema.
- El `versionName` también aparece en `ui/changelog/ChangelogData.kt` y en el
  `string-array` `changelog_<versão>` de los tres `values*/changelog.xml`: el
  sello "versión actual" de la pantalla Novedades compara la entrada con la
  versión instalada, así que un bump toca los tres lugares — ver
  [Release](es-Release).

## Lint

```bash
./gradlew lint
```

Configuración en `app/lint.xml`:

- `ObsoleteSdkInt` se ignora solo en `src/main/res/mipmap-anydpi-v26/`
  (necesario para que funcione el adaptive icon).
- `checkDependencies = false` — las dependencias no entran en el análisis.

`abortOnError = true` — los errores detienen el build; los warnings no.

## Dependencias

Gestionadas en `gradle/libs.versions.toml`:

- AGP 9.5.3
- Gradle 9.9.3 (definido en el wrapper, `gradle/wrapper/gradle-wrapper.properties`)
- Kotlin 2.3.21 (vía el plugin Compose)
- Compose BOM 2026.11.01
- AndroidX Core KTX 1.19.1, Activity Compose 1.13.0, Lifecycle 2.11.1
- DataStore 1.3.0
- Material Icons Extended 1.7.8
- JUnit 4.13.2 (solo en las pruebas unitarias)

> **No hay `kotlin-android` plugin**. El plugin `kotlin-compose` fija la versión
> del Kotlin Gradle Plugin.

## Artefactos generados

| Comando | Output | Finalidad |
|---|---|---|
| `assembleDebug` | `app-debug.apk` | Instalación/prueba local |
| `assembleRelease` | `app-release.apk` | Distribución directa (sideload) |
| `bundleRelease` | `app-release.aab` | Subida al Play Console |

El `app-debug.apk` es el artefacto de la prueba manual: instalación y
actualización en el emulador, `pm clear`, capturas de pantalla y logcat están en
[Emulador Android para prueba manual](es-Emulador).

## Build incremental

El wrapper `./gradlew` usa la caché de Gradle. Los cambios solo en
Kotlin/Compose recompilan solo lo necesario.

## Problemas conocidos de build

- JDK < 21 activo → fallo con error de versión de class file. El dev container
  apunta `JAVA_HOME` al JDK 21.
- Sin `ANDROID_HOME` (ni `sdk.dir` en `local.properties`) → "SDK location not
  found". En Codespaces el dev container exporta `ANDROID_HOME`.
- Falta `compileSdkMinor = 2` → error de compilación (las AndroidX libraries requieren API 37.1+).
- Plugin `kotlin-android` aplicado → fallo en AGP 9.
