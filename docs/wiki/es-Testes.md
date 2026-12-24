[[Português|Testes]] · [[English|en-Testes]] · [[Español|es-Testes]]

# Pruebas Automatizadas

## Visión general

El proyecto tiene pruebas unitarias en JVM (`app/src/test/`) usando JUnit 4.13.2.
No hay pruebas instrumentadas (en el dispositivo/emulador) — no existe el source
set `androidTest`.

## Ejecución

```bash
./gradlew testDebugUnitTest
```

Pruebas individuales:

```bash
./gradlew testDebugUnitTest \
  --tests "com.opentxt.app.ui.SearchReplaceTest"
```

En Codespaces el JDK 21 ya es el `java` activo (ver
[Desarrollo](es-Desenvolvimento)); fuera de él, define `JAVA_HOME`.

## Archivos de prueba

| Clase | Archivo | Cubre |
|---|---|---|
| `SearchReplaceTest` | `app/src/test/java/com/opentxt/app/ui/SearchReplaceTest.kt` | Búsqueda/reemplazo literal, case-sensitive/insensitive, blank query, non-overlapping, non-cascading, reemplazo vacío, texto alrededor de las coincidencias preservado. |
| `DocumentCodecTest` | `app/src/test/java/com/opentxt/app/ui/DocumentCodecTest.kt` | Detección de BOM, UTF-8, UTF-16 LE/BE (y la distinción entre los dos), UnknownEncoding, mapeo Windows-1252 (incluso contra el charset de referencia de la JVM), round-trip, límite de 5 MiB por el stream. |
| `DocumentWriterTest` | `app/src/test/java/com/opentxt/app/ui/DocumentWriterTest.kt` | Escritura con confirmación por relectura: fallo de stream, fallo de flush, archivo truncado, contenido residual, comparación byte a byte, y las tres formas de relectura imposible. |

La regla menos obvia que fija `DocumentWriterTest`: una relectura que **no puede
hacerse** (el proveedor la rechaza, no devuelve stream, el stream se rompe a
mitad) cuenta como guardado exitoso — la escritura ocurrió, y reportar un fallo
le mentiría al usuario. Solo una relectura que diverge cuenta como fallo.

## Lo que **no** está cubierto

- `EditorViewModel` — lógica de SAF (mockear ContentResolver es inviable en una
  prueba unitaria simple), además de tema, idioma, onboarding y recientes.
- Todo Compose: `OpentxtApp` y la pila de `Screen`, `EditorScreen`,
  `StartScreen`, `SettingsScreen`, `TutorialScreen`, `ChangelogScreen` y
  `PrivacyScreen`.
- La navegación (apilar/desapilar, `Screen.fromKey`, la elección de la pantalla
  inicial) y el tutorial de primera ejecución.
- `ThemeRepository` / `RecentFilesRepository` / `OnboardingRepository`
  (requieren un Contexto de Android).
- `LanguageRepository` — en particular la aplicación del locale en
  `attachBaseContext`, que solo se verifica en ejecución.
- `DocumentCodec` con streams reales (en la prueba solo usa `ByteArrayInputStream`).

## Verificación manual

Las pruebas unitarias cubren las lógicas puras. Las pruebas de integración con
SAF exigen prueba manual en el dispositivo — en el emulador, la instalación del
APK, los atajos de navegación y la recolección de logcat están en
[Emulador Android para prueba manual](es-Emulador).

1. Instalar el APK.
2. Primera ejecución: el tutorial aparece una vez; cerrarlo con "Omitir", con el
   botón final y con el volver — en ninguno de los casos vuelve en la apertura
   siguiente.
3. Pantalla inicial: nuevo documento, abrir archivo y abrir un reciente;
   comprobar que el editor abre con el documento correcto.
4. Abrir archivo de cada codificación (UTF-8, UTF-8 BOM, UTF-16 LE/BE, heredada).
5. Editar y guardar — confirmar el round-trip.
6. Cerrar y reabrir la app — confirmar que los recientes funcionan (persist grant).
7. Abrir archivo con `ACTION_VIEW` desde otra app, con la app cerrada y ya
   abierta (incluso con cambios sin guardar).
8. Volver desde el editor con y sin cambios sin guardar.
9. Verificar tema claro/oscuro/sistema, en los ajustes y en el menú del editor.
10. Cambiar el idioma en los ajustes y comprobar que la interfaz entera, incluida
    la política de privacidad y el changelog, cambia junto con él.
11. Verificar undo/redo después de un reemplazo masivo.
12. Verificar los contadores en la barra de estado.

## Ver también

- [Emulador Android para prueba manual](es-Emulador) — cómo preparar y operar el
  emulador usado en esta verificación.
- [Solución de problemas comunes](es-SolucaoProblemas) — comportamiento de la app
  ante archivos, permisos y codificaciones.
