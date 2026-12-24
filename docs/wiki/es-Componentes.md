[[Português|Componentes]] · [[English|en-Componentes]] · [[Español|es-Componentes]]

# Componentes y Responsabilidades

## Capa de datos

| Clase | Responsabilidad |
|---|---|
| `AppDataStore` | Declara el único `DataStore<Preferences>` para todo el proceso (`name = "settings"`). Debe ser la única instancia — crear un segundo delegate para el mismo nombre lanza excepción. |
| `ThemeRepository` | Lee/escribe la preferencia de tema (`theme_mode`) en DataStore. Trata `IOException` (datos corruptos → valor por defecto). |
| `RecentFilesRepository` | Lee/escribe la lista de recientes (JSON) en DataStore. Mueve el ítem al frente, dedup por URI, limita a 10, eliminación individual/por conjunto. |
| `OnboardingRepository` | Lee/escribe `has_seen_tutorial` en DataStore. `markTutorialSeen()` es la única escritura. |
| `LanguageRepository` | Lee/escribe el idioma de la interfaz. Es la única preferencia en `SharedPreferences` (`name = "language"`, clave `app_language`) y no en DataStore, porque necesita leerse **síncronamente** en `attachBaseContext`. |

## Capa de modelo / I/O

| Clase | Responsabilidad |
|---|---|
| `EditorState` | Estado inmutable del editor. `documentId` marca sustituciones en masa. `encoding` marca si el documento puede sobrescribirse. `appLanguage` es la copia que marca la pantalla de ajustes; `hasSeenTutorial` queda `null` hasta que cargue el valor guardado. |
| `UiEvent` | Sealed: `Message`, `DocumentSaved`, `SaveFailed`. Canal one-shot. |
| `IncomingFile` | URI + token incremental para archivos recibidos de otras apps. |
| `RecentFile` | DTO: `uri`, `name`, `lastOpened`. |
| `ThemeMode` | Enum: `LIGHT` / `DARK` / `SYSTEM` con `storageValue` para persistencia. |
| `AppLanguage` | Enum: `SYSTEM` / `PT_BR` / `ES` / `EN` con `storageValue` para persistencia y `languageTag` BCP-47 para `Configuration.setLocale`. `SYSTEM` no tiene tag. |
| `DocumentEncoding` | Enum con charset + BOM: UTF-8, UTF-8_BOM, UTF-16_LE, UTF-16_BE. |
| `DocumentRead` | Sealed: `Supported`, `UnknownEncoding`, `TooLarge`. |
| `DocumentCodec` | Lectura/escritura de bytes → texto, detección de BOM, mapeo Windows-1252 para heredadas. Libre de tipos Android, para poder ser probado. |
| `DocumentWriter` | Escribe bytes y confirma leyendo de vuelta (`contentEquals`). Una relectura imposible cuenta como éxito; solo una relectura que diverge cuenta como fallo. |
| `SearchReplace` | Búsqueda/reemplazo literal, sin regex. No-overlapping, no-cascading. |
| `PersistableDocumentContracts` | Contratos SAF personalizados con `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` para recientes. |

## Capa de UI

| Clase | Responsabilidad |
|---|---|
| `OpentxtApp` | Dueño de la pila de pantallas (`List<Screen>` guardada por las keys) y de la única regla de atrás. Elige la pantalla inicial a partir del estado restaurado y apila el tutorial una vez, cuando el valor guardado dice que aún no se ha visto. |
| `Screen` | Sealed interface de las pantallas (`Start`, `Editor`, `Settings`, `Privacy`, `Changelog`, `Tutorial`), cada una con una `key` estable y `fromKey` para remontar la pila tras la muerte del proceso. |
| `StartScreen` | Pantalla inicial: nuevo documento, abrir archivo, lista de recientes y acceso a los ajustes. Solo se muestra con el documento vacío. |
| `EditorScreen` | Pantalla del editor. Posee los `rememberLauncherForActivityResult` (SAF), `BackHandler` de cerrar documento, cajón de recientes, panel de búsqueda, diálogo de cambios sin guardar, Snackbar. Decide cuándo mostrar el diálogo según `isDirty`. |
| `EditorViewModel` | Owns `EditorState`, se encarga de la lectura/escritura de documentos, recientes, tema, idioma y onboarding. No tiene referencia a la Activity. |
| `SettingsScreen` | Tema, idioma, tutorial, política de privacidad, changelog y la versión instalada. Cambiar el idioma llama a `setAppLanguage` y recrea la Activity. |
| `TutorialScreen` | Tour de primera ejecución: un `HorizontalPager` con una página por recurso, indicador de página y un botón que avanza y, en la última, cierra. Omitir, terminar y atrás dan en el mismo `onDone`. |
| `ChangelogScreen` | Notas de versión de `APP_VERSION_HISTORY`, más recientes primero, marcando la entrada que coincide con la versión instalada. |
| `PrivacyScreen` | Política de privacidad renderizada de los propios recursos de la app (lee en el idioma elegido y sin red), con enlace a la versión publicada. |
| `EditorSurface` | Componente visual del editor (BasicTextField + placeholder). |
| `EditorStatusBar` | Barra inferior con contadores (palabras, caracteres, líneas). |
| `RecentFilesDrawer` | Contenido del panel lateral de recientes; el cajón en sí vive en el `EditorScreen` para quedar por encima del Scaffold entero. |
| `RecentFileRow` | Fila de un reciente: nombre, tiempo relativo desde la última apertura y botón de quitar. Compartida por el cajón y la pantalla inicial, que aplican insets diferentes vía `modifier`. |
| `SearchReplaceSheet` | Bottom sheet de buscar y reemplazar, con conteo en vivo. Devuelve el reemplazo al llamador, porque la edición tiene que pasar por el `TextFieldState`. |
| `UnsavedChangesDialog` | Alerta de cambios sin guardar (Guardar / Descartar / Cancelar). |
| `TutorialPage` / `TUTORIAL_PAGES` | Datos del tour: icono + título + cuerpo, en el orden en que aparecen las páginas. |
| `AppVersionEntry` / `APP_VERSION_HISTORY` | Datos del changelog: `versionName` (que tiene que coincidir con el de Gradle) + `string-array` de destacados. |
| `EditorActions` | DTO privado de callbacks para la toolbar (undo/redo/save/new/open/recents/search/theme/privacy). |
| `PendingAction` | Sealed privada: `NewDocument`, `OpenDocument`, `Close`, `OpenIncoming(uri)`. Usada en la cola de acción bloqueada. |

## Tema (UI)

| Clase | Responsabilidad |
|---|---|
| `OpentxtTheme` | Resuelve `ThemeMode` contra el sistema; aplica `MaterialTheme` con light/dark/dynamic colors; actualiza los iconos de la barra del sistema (light/dark). |
| `LightColors` / `DarkColors` | Esquemas de colores (azul "ink on paper"). |
| `Color.kt` | Constantes de color para light y dark. |
| `Type.kt` | Tipografía de la app + `EditorTextStyle` (monospace). |

## Activity

| Clase | Responsabilidad |
|---|---|
| `MainActivity` | Punto de entrada. `singleTask`. Aplica el idioma en `attachBaseContext`, crea `incomingFile: MutableStateFlow`, monta `OpentxtTheme` + `OpentxtApp` y pasa `onFinish = { finish() }`. `onNewIntent` recibe archivos de otras apps. |
| `Intent.toIncomingFile()` | Extensión privada de la Activity: extrae la URI de intents `ACTION_VIEW`/`ACTION_EDIT` con token incremental. |
