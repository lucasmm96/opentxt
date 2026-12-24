[[Português|Emulador]] · [[English|en-Emulador]] · [[Español|es-Emulador]]

# Emulador Android para Prueba Manual

## Visión general

El emulador sirve para la **prueba manual** de OpenTxt: navegación, verificación
de comportamiento y reproducción de bugs que las pruebas unitarias no cubren (ver
[Pruebas](es-Testes)). El guion de lo que hay que comprobar en cada ejecución
—incluidas las pantallas nuevas (inicial, ajustes, tutorial de primera ejecución,
novedades y política de privacidad)— está en esa misma página; esta guía se
encarga de preparar y operar el emulador.

Esta guía asume una máquina **sin toolchain de build** — sin JDK, Gradle,
`build-tools` ni `platforms`. En ese escenario, el APK se genera en otro entorno
(el dev container de Codespaces o la máquina de build, ver
[Desarrollo](es-Desenvolvimento) y [Build](es-Build)) y llega aquí listo para
instalarse. Nada impide compilar en la misma máquina del emulador: basta con
tener el JDK 21 y el Android SDK descritos en [Desarrollo](es-Desenvolvimento).

> El dev container del proyecto **no** aprovisiona emulador ni system images: el
> `.devcontainer/setup-android-sdk.sh` instala solo `platform-tools`,
> `platforms;android-37.2` y `build-tools;36.0.0`. El AVD descrito aquí se crea
> fuera de él, con el `sdkmanager` de la propia máquina.

Los comandos se muestran en **PowerShell (Windows)**. En macOS o Linux, cambia
`$env:LOCALAPPDATA\Android\Sdk` por `$ANDROID_HOME` (o `~/Android/Sdk`) y usa
`adb` / `emulator` sin el sufijo `.exe`.

## Requisitos previos

- `cmdline-tools` (para `sdkmanager` / `avdmanager`), `emulator` y
  `platform-tools` (`adb`) — no hace falta nada más para probar;
- una system image con Google APIs, en la arquitectura del host (`x86_64` en
  PCs, `arm64-v8a` en Apple Silicon);
- un AVD creado a partir de esa imagen.

> El emulador **no** necesita el JDK ni Gradle. Instalar Android Studio es una
> forma cómoda de obtenerlo todo, pero no es obligatorio — el SDK de línea de
> comandos basta.

### Variables usadas en los comandos

Los fragmentos de abajo asumen estas variables, definidas una vez en la sesión de
PowerShell:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$emu = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
$avd = "OpenTxt_API37"
$apk = "C:\caminho\para\app-debug.apk"
$pkg = "io.github.lucasmm96.opentxt.debug"
```

El `applicationId` de la build debug lleva el sufijo `.debug` (ver
[Build](es-Build)), así que convive con un release instalado. Si los comandos no
encuentran la app, confirma el paquete con
`& $adb shell pm list packages | Select-String opentxt`.

### Crear el entorno desde cero

Los identificadores exactos de los paquetes varían según la revisión del SDK;
lista los disponibles antes de instalar:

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

> La imagen del emulador no necesita coincidir con el `compileSdk` del proyecto
> (37.2): la app tiene `minSdk` 26 y `targetSdk` 36, así que cualquier imagen de
> API 36 o superior ejecuta la build actual.
> `system-images;android-37.0;google_apis;x86_64` y el perfil `-d pixel_8`
> existen en el repositorio del SDK y bastan.

El nombre `OpenTxt_API37` (valor de `$avd`) es solo una convención — solo tiene
que ser el mismo en los demás comandos. `avdmanager list device` muestra los
perfiles de dispositivo disponibles para el parámetro `-d`.

## Componentes instalados

Órdenes de magnitud de espacio en disco, útiles para dimensionar la máquina:

| Componente | Ruta típica | Tamaño |
|---|---|---|
| Android SDK | `%LOCALAPPDATA%\Android\Sdk` | algunos GB |
| Android Emulator | `<sdk>\emulator` | ~1 GB |
| platform-tools (`adb`) | `<sdk>\platform-tools` | decenas de MB |
| System image | `<sdk>\system-images\...` | ~5 GB |
| AVD | `%USERPROFILE%\.android\avd` | ~6 GB |

> El SDK no exige variables de entorno. Si `adb` y `emulator` no están en el
> `PATH`, usa la ruta completa — es lo que hace esta guía.

## Aceleración de hardware

El emulador necesita aceleración; sin ella el arranque es lento hasta el punto de
hacer inviable la prueba.

| Plataforma | Acelerador |
|---|---|
| Windows con Hyper-V / WSL2 / Docker Desktop activos | **WHPX** |
| Windows sin hypervisor | AEHD o HAXM (descontinuado) |
| macOS | Hypervisor.framework |
| Linux | KVM (`/dev/kvm` accesible) |

Con el hypervisor de Windows en ejecución, AEHD y HAXM no funcionan — la
aceleración tiene que ser vía WHPX, que acompaña al Hyper-V. Confírmalo antes de
culpar al emulador:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -accel-check
# -> WHPX(10.0.xxxxx) is installed and usable.
```

## Configuración del AVD

Valores que funcionan bien para OpenTxt:

| Ítem | Valor |
|---|---|
| Nombre | `OpenTxt_API37` (libre — solo tiene que ser consistente en los comandos) |
| Perfil de dispositivo | Pixel 8 (o equivalente) |
| Android | 17 (API 37), tag `google_apis` |
| Arquitectura | `x86_64` en PC, `arm64-v8a` en Mac |
| Resolución | 1080 × 2400, 420 dpi |
| RAM | 4 GB |
| Núcleos | 4 |
| Partición de datos | 6 GB |
| Play Store | no incluida |
| Directorio | `%USERPROFILE%\.android\avd\OpenTxt_API37.avd` |

> La imagen de la API 37 impone un mínimo de **4096 MB** de RAM. El emulador
> ignora los valores menores — el log registra `Increasing RAM size to 4096MB`.
> No es configurable.

## Iniciar y detener

```powershell
& $emu -avd $avd     # iniciar
& $adb emu kill      # detener
```

Detén siempre con la X de la ventana o con `emu kill` — nunca matando el proceso
desde el Administrador de Tareas. El cierre limpio guarda la instantánea; matarlo
a la fuerza puede corromperla y forzar un arranque en frío.

Tiempos de arranque típicos (varían con la CPU, el disco y la RAM del host):

| Escenario | Tiempo |
|---|---|
| Arranque en frío (sin instantánea) | ~2 min |
| Arranque desde la instantánea | ~20 s |

El emulador mantiene algunos GB de RAM ocupados incluso detenido. Como volver
desde la instantánea cuesta pocos segundos, vale la pena cerrarlo entre sesiones.

## Instantánea (quick boot)

El quick boot no reinicia Android — congela y descongela la máquina virtual
entera. Consecuencias prácticas:

- La app vuelve en el estado en que se dejó: mismo PID, mismo archivo abierto, mismo scroll.
- Bueno para retomar una sesión de prueba; malo para probar un flujo de primer uso.
- El tutorial de primera ejecución es estado como cualquier otro: solo aparece
  mientras la flag `has_seen_tutorial` no esté grabada, así que el quick boot
  **no** lo trae de vuelta. Para volver a verlo, hace falta `pm clear` (o `-wipe-data`).

```powershell
& $adb shell am force-stop $pkg               # la app arranca desde cero
& $emu -avd $avd -no-snapshot-load            # arranque en frío, Android desde cero
& $emu -avd $avd -wipe-data                   # dispositivo virgen (borra todo)
```

La instantánea de RAM ocupa algunos GB dentro del AVD, y los datos del usuario
algunos más. Ambos crecen con el uso. Periódicamente vale la pena un `-wipe-data`
seguido de la reinstalación del APK, para no probar sobre un entorno acumulado.

## Instalar y actualizar el APK

Apunta `$apk` al APK generado por el entorno de build (por ejemplo,
`app/build/outputs/apk/debug/app-debug.apk`).

| Objetivo | Comando |
|---|---|
| Instalar / actualizar (mantiene datos) | `& $adb install -r $apk` |
| Bajar a una versión más antigua | `& $adb install -r -d $apk` |
| Limpiar datos de la app | `& $adb shell pm clear $pkg` |
| Desinstalar | `& $adb uninstall $pkg` |
| Ver la versión instalada | `& $adb shell dumpsys package $pkg` |

`pm clear` borra los datos sin desinstalar — más rápido que el ciclo
uninstall/install cuando se quiere probar el primer uso, incluso para volver a ver
el tutorial de primera ejecución.

Arrastrar y soltar también funciona: arrastra el `.apk` dentro de la ventana del
emulador y se instala solo, sin terminal.

## Navegación en el emulador

El ratón equivale al dedo: clic = toque, clic y arrastrar = swipe, mantener =
toque largo, doble clic = doble toque. Mantener **Ctrl** pulsado activa el gesto
de pellizco.

La **barra lateral derecha** trae los botones del dispositivo: power, volumen,
rotar, tomar captura de pantalla, zoom, volver, home y recientes.

El botón **⋮ (Más)** abre los **Controles extendidos**:

| Panel | Para qué sirve |
|---|---|
| Ubicación | Simular GPS (coordenada fija o ruta en movimiento) |
| Batería | Nivel, estado de carga, temperatura |
| Telefonía / Teléfono | Tipo de red, señal, llamadas y SMS simulados |
| Micrófono | Audio de entrada |
| Huella digital | Biometría |
| Sensores virtuales | Acelerómetro, giroscopio, orientación |
| Instantáneas | Guardar y cargar instantáneas con nombre |
| Ayuda | Lista completa de atajos |

Para la lista completa de atajos de teclado, pulsa **`F1`** dentro del emulador.
Un atajo documentado explícitamente es `Ctrl+M` (botón Menu).

El emulador **no** ofrece hardware virtual para Bluetooth, NFC, inserción/expulsión
de tarjeta SD, auriculares conectados y USB.

## Diagnóstico: capturas de pantalla y logs

Como la app puede construirse en otro entorno, la captura de pantalla y el logcat
son la forma más eficaz de reportar un bug.

### Captura de pantalla

```powershell
& $adb shell screencap -p /sdcard/bug.png
& $adb pull /sdcard/bug.png "$env:USERPROFILE\Desktop\bug.png"
```

> No usar `adb exec-out screencap -p > arquivo.png` en PowerShell: la
> redirección binaria de PowerShell 5.1 corrompe el PNG. El método de arriba
> (capturar en el guest y traerlo con `pull`) produce un archivo válido.

### Logs de la app

El logcat completo de Android es muy verboso. Filtra por el proceso de la app:

```powershell
$p = (& $adb shell pidof -s $pkg).Trim()
& $adb logcat --pid=$p
```

| Objetivo | Comando |
|---|---|
| Solo errores | `& $adb logcat *:E` |
| Solo crashes | `& $adb logcat -b crash -d` |
| Limpiar el búfer antes de reproducir | `& $adb logcat -c` |

Rutina: `logcat -c` → reproducir el bug → `logcat -d` → copiar el fragmento
relevante.

> No usar `2>&1` con `adb` en PowerShell — envuelve la salida en ruido de
> `NativeCommandError`.

## Red

Dos trampas al probar con un servidor:

- **`localhost` dentro del emulador es el propio emulador**, no el host. El host
  es accesible en **`10.0.2.2`**.
- Para exponer un puerto del host a la app: `& $adb reverse tcp:8080 tcp:8080`.

## Problemas comunes

| Síntoma | Solución |
|---|---|
| `adb devices` vacío, pero la ventana está abierta | `& $adb kill-server` y después `& $adb devices` |
| `device offline` | Esperar ~30 s; si persiste, `kill-server` |
| Emulador colgado o pantalla negra | Cerrar la ventana; si no cierra, `& $adb emu kill`. Último recurso: iniciar con `-no-snapshot-load` |
| Arranque lento o comportamiento extraño acumulado | Iniciar con `-wipe-data` y reinstalar el APK |
| Host sin RAM, todo atascado | Cerrar aplicaciones pesadas — el emulador necesita varios GB |
| `emulator: already running` | Ya existe una instancia; usar la ventana abierta o `& $adb emu kill` |
| Arranque extremadamente lento, sin aceleración | Ejecutar `-accel-check` (ver arriba); con Hyper-V activo, usar WHPX |

## Referencia rápida

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$emu = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
$avd = "OpenTxt_API37"
$apk = "C:\caminho\para\app-debug.apk"
$pkg = "io.github.lucasmm96.opentxt.debug"

& $emu -avd $avd                   # iniciar
& $adb emu kill                    # detener (guarda la instantánea)

& $adb install -r $apk             # instalar / actualizar
& $adb shell pm clear $pkg         # limpiar datos
& $adb shell am force-stop $pkg    # matar el proceso

& $adb shell screencap -p /sdcard/bug.png ; & $adb pull /sdcard/bug.png .
& $adb logcat -c ; & $adb logcat -b crash -d
```

## Restricciones conocidas

- **RAM fija en 4 GB** — impuesta por la imagen de la API 37, no configurable.
- **Sin build en el host del emulador (por premisa)** — la guía no instala JDK,
  Gradle, `build-tools` ni `platforms`; el APK viene del entorno de build
  ([Desarrollo](es-Desenvolvimento), [Build](es-Build)).
- **`adb` y `emulator` fuera del `PATH`** — usar la ruta completa.
- **Sin pruebas instrumentadas** — el emulador sirve para la verificación manual;
  la cobertura automatizada está descrita en [Pruebas](es-Testes).
- **Sin hardware virtual** para Bluetooth, NFC, tarjeta SD, auriculares y USB.

## Ver también

- [Pruebas](es-Testes) — qué está automatizado y el guion de verificación manual.
- [Desarrollo](es-Desenvolvimento) — toolchain, JDK 21 y Android SDK.
- [Build](es-Build) — cómo generar el APK que se instalará aquí.
- [Solución de problemas](es-SolucaoProblemas) — problemas de la app, no del emulador.
