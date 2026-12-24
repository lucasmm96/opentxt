[[Português|Desenvolvimento]] · [[English|en-Desenvolvimento]] · [[Español|es-Desenvolvimento]]

# Configuración del Entorno de Desarrollo

## Requisitos previos

- **JDK 21** (obligatorio: AGP 9 + Kotlin 2.3.21)
- **Android SDK** con `platforms;android-37.2` (compileSdk 37 + `compileSdkMinor = 2`),
  `build-tools;36.0.0` (mínimo y predeterminado de AGP 9.5), `platform-tools` y `cmdline-tools`
- **Gradle** (siempre vía el wrapper `./gradlew`; no hay Gradle global)

## GitHub Codespaces

El entorno se define en `.devcontainer/devcontainer.json`:

- imagen universal de Codespaces (`mcr.microsoft.com/devcontainers/universal:linux`);
- feature `java` con **JDK 21**, que define `JAVA_HOME`;
- `ANDROID_HOME=$HOME/android-sdk`, con `platform-tools` y
  `cmdline-tools/latest/bin` en el `PATH`;
- volumen Docker `opentxt-gradle-cache` montado en `~/.gradle`, para que el
  wrapper, las dependencias y las cachés sobrevivan a los rebuilds del contenedor;
- `hostRequirements` de 2 vCPU / 8 GB / 32 GB, dimensionado para este proyecto.

No hace falta instalar nada a mano: el aprovisionamiento se ejecuta solo en la
creación (y en cada rebuild) del Codespace.

### Aprovisionamiento automático del SDK

`.devcontainer/setup-android-sdk.sh` se ejecuta en el `onCreateCommand` y es
idempotente: descarga el `cmdline-tools` (revisión 240) cuando no está en el
disco, acepta las licencias e instala **solo** `platform-tools`,
`platforms;android-37.2` y `build-tools;36.0.0`, saltando lo que ya existe.
Cualquier error interrumpe la ejecución con un mensaje claro. Para volver a
ejecutarlo a mano:

```bash
bash .devcontainer/setup-android-sdk.sh
```

El script también confirma que el `java` activo es el JDK 21 — la imagen
universal trae más de un JDK en SDKMAN y el predeterminado puede ser uno más
nuevo.

## Fuera de Codespaces

Define `JAVA_HOME` (JDK 21) y `ANDROID_HOME` apuntando al SDK:

```bash
export JAVA_HOME=/caminho/para/o/jdk-21
export ANDROID_HOME=$HOME/android-sdk
```

Como alternativa a `ANDROID_HOME`, se puede usar `sdk.dir` en `local.properties`
(archivo git-ignored). En Codespaces eso no es necesario: el `ANDROID_HOME` ya
viene del dev container.

## Instalar componentes del SDK a mano

```bash
sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

## Comandos de build

```bash
# Debug APK
./gradlew assembleDebug

# APK de release (firmado solo si keystore.properties existe; si no, sin firmar)
./gradlew assembleRelease

# AAB de release (misma regla de firma)
./gradlew bundleRelease

# Lint
./gradlew lint

# Instalar debug en el dispositivo conectado
./gradlew installDebug

# Pruebas unitarias
./gradlew testDebugUnitTest
```

## Restricciones del build (información del proyecto)

- **No usar el plugin `kotlin-android`**: AGP 9 compila Kotlin de forma nativa. Aplicar el plugin antiguo provoca un fallo de build.
- **`compileSdkMinor = 2`** es necesario junto con `compileSdk = 37`.
- **`res/mipmap-anydpi-v26/`** debe mantener el calificador `-v26` (el aviso de lint `ObsoleteSdkInt` está acotado a esa carpeta).
- **`applicationId`** = `io.github.lucasmm96.opentxt` (app shipment ID)
- **`namespace`** = `com.opentxt.app` (nombra la R class y los paquetes generados — son intencionalmente diferentes)
- **Release signing**: `keystore.properties` (root, git-ignored) se carga de forma defensiva. Sin él, `assembleRelease` y `bundleRelease` producen artefactos **sin firmar** en lugar de fallar. Ver `keystore.properties.example`.

## Estructura de carpetas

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

`MainActivity` monta `OpentxtApp` (`ui/OpentxtApp.kt`), que mantiene la pila de
`Screen` (`ui/Screen.kt`) — no hay biblioteca de navegación.

Pruebas:

```
app/src/test/java/com/opentxt/app/ui/
├── DocumentCodecTest.kt
├── DocumentWriterTest.kt
└── SearchReplaceTest.kt
```

## Prueba manual en el emulador

Las pruebas automatizadas cubren solo la lógica pura (ver [Pruebas](es-Testes)).
Para verificar la app en ejecución — navegación entre pantallas, tutorial de
primera ejecución, flujos de SAF, codificaciones heredadas, tema, cambio de
idioma, undo/redo — hace falta un dispositivo o emulador.

El emulador puede correr en la misma máquina de build o en otra, sin ninguna
toolchain instalada: el APK generado por `assembleDebug` se instala vía `adb`. La
guía de preparación del AVD, instalación/actualización del APK, navegación y
recolección de capturas de pantalla y logcat está en
[Emulador Android para prueba manual](es-Emulador).

## Git

Rama principal: `main`. No usar commits directamente en la main sin revisión (PR).

> La única automatización en el CI es `.github/workflows/wiki-sync.yml`, que
> refleja `docs/wiki/` en la GitHub Wiki en cada push a la `main`. **No** hay CI
> de build, lint ni pruebas: el build y el lint locales son la validación
> principal.
