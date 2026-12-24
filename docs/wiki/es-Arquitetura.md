[[Português|Arquitetura]] · [[English|en-Arquitetura]] · [[Español|es-Arquitetura]]

# Arquitectura y Organización Interna

## Visión general

OpenTxt usa **MVVM** (Model-View-ViewModel) con **Jetpack Compose** y
**StateFlow**, sin framework de inyección de dependencias y **sin biblioteca de
navegación**: la pila de pantallas es una lista común (ver
[Navegación](#navegación)).

```
┌──────────────────────────────────────────────────────────────┐
│ MainActivity (ComponentActivity, singleTask)                 │
│                                                              │
│  attachBaseContext → aplica el idioma elegido en la app      │
│    └─ Locale.setDefault + createConfigurationContext         │
│                                                              │
│  onCreate → enableEdgeToEdge()                               │
│    └─ incomingFile.value = intent.toIncomingFile()           │
│                                                              │
│  setContent {                                                │
│      viewModel: EditorViewModel = viewModel()                │
│      OpentxtTheme(themeMode = state.themeMode)               │
│        └─ OpentxtApp(viewModel, incomingFile, onFinish)      │
│  }                                                           │
│                                                              │
│  onNewIntent → incomingFile.value = toIncomingFile()         │
└──────────────────────────────────────────────────────────────┘
```

## MVVM

### ViewModel

`EditorViewModel` extiende `AndroidViewModel` y recibe `SavedStateHandle` (default
factory). No hay custom factory — el default ya provee el `SavedStateHandle`.

El ViewModel **no** retiene referencia a la Activity. Toda interacción con SAF
ocurre en las pantallas, que son quienes tienen la Activity y los
`rememberLauncherForActivityResult`: `EditorScreen` (abrir/crear documento,
cajón, búsqueda) y `StartScreen` (abrir archivo, recientes).

```
┌──────────────────────────────────────────────────────────────┐
│ EditorViewModel (AndroidViewModel)                           │
│  - state: MutableStateFlow<EditorState>                      │
│  - recentFiles: StateFlow<List<RecentFile>>                  │
│  - events: Channel<UiEvent> (receiveAsFlow)                  │
│  - savedStateHandle: SavedStateHandle                        │
│  - themeRepository: ThemeRepository                          │
│  - recentFilesRepository: RecentFilesRepository              │
│  - languageRepository: LanguageRepository                    │
│  - onboardingRepository: OnboardingRepository                │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│ Repositorios (data/)                                         │
│  - ThemeRepository (DataStore: theme_mode)                   │
│  - RecentFilesRepository (DataStore: JSON, máx. 10)          │
│  - OnboardingRepository (DataStore: has_seen_tutorial)       │
│  - LanguageRepository (SharedPreferences "language")         │
│  - appDataStore (único DataStore, "settings")                │
└──────────────────────────────────────────────────────────────┘
```

### Estado

`EditorState` es una `data class` inmutable que contiene:

- `text`, `currentUri`, `displayName`, `isDirty`
- `wordCount`, `charCount`, `lineCount` (derivados, vía `withStats()`)
- `themeMode`, `appLanguage`
- `hasSeenTutorial` (`Boolean?` — `null` mientras el valor guardado no ha cargado)
- `documentId`, `encoding`

Derivados: `hasDocument` (`currentUri != null`) y `canOverwriteInPlace`
(`encoding != null`).

### Eventos

`UiEvent` (Message, DocumentSaved, SaveFailed) son canal one-shot (no deben ir en
StateFlow — serían reemitidos en cada recomposición).

### Texto — dos fuentes de verdad sincronizadas en una dirección

El búfer del editor (`TextFieldState` en el `EditorScreen`) y el texto en
`EditorState.text` (ViewModel) son deliberadamente **ambos vivos**:

- **Editor → ViewModel**: `snapshotFlow` empuja cada cambio confirmado hacia
  arriba.
- **ViewModel → Editor**: ocurre **solo** cuando cambia `state.documentId`.

`documentId` se incrementa en `newDocument()` y en `openDocument()` — los dos
caminos que sustituyen el texto en masa. La sesión restaurada del
`SavedStateHandle` no incrementa nada: llega por el valor inicial de
`rememberTextFieldState(state.text)`, que ya es el primer estado del búfer.

> Si añades un `LaunchedEffect(state.text) { ... }` ingenuo, el búfer hace
> round-trip por el ViewModel en cada tecla y el cursor peleará con el usuario.
> Encamina las nuevas "sustituciones de documento" por `documentId`.

El efecto de `documentId` también hace `setTextAndPlaceCursorAtEnd(state.text)`
solo cuando el búfer diverge del estado, para no mover el cursor sin motivo.

### Deshacer/Rehacer

`TextFieldState.undoState` (`canUndo`, `canRedo`, `undo`, `redo`, `clearHistory`)
respalda los botones de la toolbar y el `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`.
**No** construyas una lista de snapshots en el ViewModel — duplicaría y no
capturaría llamadas `edit {}`.

`clearHistory()` se llama en el efecto de `documentId`. Quítalo y el `Ctrl+Z`
después de abrir un archivo caminaría hacia atrás en el documento anterior.

### isDirty — comparación, no latch

`isDirty = text != savedText`, donde `savedText` es el contenido en la última
lectura/escritura correcta. Escribir de vuelta a lo guardado limpia el aviso.

`writeTo` recalcula `isDirty` **después** de que la escritura termine, porque el
usuario puede haber seguido escribiendo mientras estaba en vuelo.

## Navegación

No hay biblioteca de navegación. `OpentxtApp` guarda una `List<Screen>` y es el
único lugar que decide qué pantalla aparece:

```
┌──────────────────────────────────────────────────────────────┐
│ OpentxtApp                                                   │
│  - stack: List<Screen> (rememberSaveable, guardado por keys) │
│  - push() = stack + screen │ pop() = stack.dropLast(1)       │
│  - BackHandler(enabled = stack.size > 1)                     │
│                                                              │
│  when (stack.last())                                         │
│    Start     → StartScreen(viewModel, …)                     │
│    Editor    → EditorScreen(viewModel, incomingFile, …)      │
│    Settings  → SettingsScreen(viewModel, …)                  │
│    Privacy   → PrivacyScreen(onBack)                         │
│    Changelog → ChangelogScreen(onBack)                       │
│    Tutorial  → TutorialScreen(onDone)                        │
└──────────────────────────────────────────────────────────────┘
```

`Screen` es una `sealed interface` con `Start`, `Editor`, `Settings`, `Privacy`,
`Changelog` y `Tutorial` — cada una con una `key` estable. La pila se guarda como
la lista de esas keys y se remonta con `Screen.fromKey`, así que sobrevive a la
muerte del proceso; una key desconocida simplemente se descarta.

Reglas:

- Apilar es `push`, volver es `pop` (solo si `stack.size > 1`).
- En el **root** el `BackHandler` del `OpentxtApp` se apaga (`stack.size > 1` es
  la condición de `enabled`) y el atrás sigue el camino normal del sistema,
  cerrando la Activity. Es lo que hace que el atrás salga de la pantalla inicial.
- `EditorScreen` registra su propio `BackHandler`, que tiene precedencia sobre el
  del `OpentxtApp` mientras está compuesto: ahí el atrás significa "cerrar el
  documento" (`PendingAction.Close` → `newDocument()` + `onClose()`), no solo
  desapilar. Es ese handler el que cierra un editor abierto directamente desde
  otra app — y, si hay cambios sin guardar, abre el diálogo antes.
- La pantalla inicial se elige una única vez, en la primera composición, a partir
  del estado restaurado: `Editor` si vino archivo de otra app (`incomingFile`) o
  si hay trabajo restaurado (`currentUri != null || text.isNotEmpty()`); `Start`
  en caso contrario.

## Idioma de la interfaz

El idioma elegido en la app se aplica **antes** de que se dibuje nada, en
`MainActivity.attachBaseContext`:

```
attachBaseContext(newBase)
    ├─ LanguageRepository(newBase).current()   ← lectura síncrona
    ├─ locale = languageTag ?: Resources.getSystem().configuration.locales[0]
    ├─ Locale.setDefault(locale)
    └─ super.attachBaseContext(newBase.createConfigurationContext(config))
```

> La lectura tiene que ser síncrona y ocurrir ahí: cuando `setContent` corre, los
> recursos de la Activity ya se construyeron y toda string de la app — incluida
> la política de privacidad y las notas de versión — resuelve contra ellos. Por
> eso `LanguageRepository` es la única preferencia en `SharedPreferences`, y no
> en DataStore: leer DataStore en ese punto significaría bloquear el hilo
> principal en I/O de disco durante el cold start.

El `Locale.setDefault(locale)` al lado del `setLocale` es lo que hace que los
formatos que dependen del locale estándar sigan el idioma de la app — el "hace 5
minutos" de la lista de recientes (`DateUtils`), por ejemplo, y no el del
dispositivo.

Cambiar de idioma en `SettingsScreen` llama a `setAppLanguage` y después a
`Activity.recreate()` — es la recreación la que vuelve a ejecutar el
`attachBaseContext` y hace visible la elección.

`AppLanguage` (`model/`) tiene `storageValue` para persistencia y `languageTag`
BCP-47 para el `Configuration.setLocale`; `SYSTEM` no tiene tag y significa "el
idioma del dispositivo".

## Flujo de datos

```
EditorScreen (Composable)         EditorViewModel
    │                                    │
    ├─ snapshotFlow ────────────────────>│ onTextChange()
    │                                    │
    ├─ request(action)                   │
    │   ├─ isDirty? ──> blockedAction    │
    │   └─ save() / saveAs()             │
    │                                    │
    ├─ events (Channel) <───────────────┤ UiEvent
    │   └─ Message/Saved/Failed          │
    └─ incomingFile ────────────────────>│ request(OpenIncoming) → openDocument()
```

## Tema

El tema se decide **por encima** de las pantallas, en `MainActivity`:

```
MainActivity
  val state = viewModel.state.collectAsStateWithLifecycle()
  OpentxtTheme(themeMode = state.themeMode) {
      OpentxtApp(...)
  }
```

Esto hace que el tema invierta la ventana entera (incluidas las barras del
sistema) en vez de cambiar solo parte del árbol.

## Enrutado de intents

`MainActivity` es `singleTask`. Los archivos posteriores llegan vía
`onNewIntent`, no vía una Activity nueva. Ambos caminos (onCreate + onNewIntent)
convergen en un `MutableStateFlow<IncomingFile?>`. `IncomingFile` lleva un
`token` que se incrementa por intent entregado, así que reenviar el mismo archivo
cuenta como nueva petición y lo relee del disco.

El `IncomingFile` se pasa al `OpentxtApp`, que apila `Screen.Editor` cuando el
tope no es el editor, y de ahí al `EditorScreen`, que lo trata como una petición
de apertura más — con el mismo diálogo de cambios sin guardar que recibe
cualquier otra forma de abrir un archivo.

## Persistencia

- DataStore Preferences, un único DataStore (`name = "settings"`), compartido por
  `ThemeRepository`, `RecentFilesRepository` y `OnboardingRepository`.
- `SharedPreferences` (`name = "language"`) solo para el idioma, por el motivo de
  arriba.
- `SavedStateHandle` para estado del documento (text/uri/name/dirty/encoding),
  limitado a 100.000 caracteres.

## Idiomas

Base en `res/values/` (inglés); overrides en `-pt` y `-es`. La elección dentro de
la app (ver [Idioma de la interfaz](#idioma-de-la-interfaz)) selecciona uno de
esos conjuntos sin depender del idioma del dispositivo.
