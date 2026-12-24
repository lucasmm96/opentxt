[[Português|FluxosInternos]] · [[English|en-FluxosInternos]] · [[Español|es-FluxosInternos]]

# Flujos Internos Relevantes

## 1. Inicialización de la app

```mermaid
flowchart TD
    A["attachBaseContext: aplica el idioma elegido<br/>Locale.setDefault + createConfigurationContext"] --> B["onCreate: enableEdgeToEdge"]
    B --> C["incomingFile.value = intent.toIncomingFile"]
    C --> D["setContent: viewModel()"]
    D --> E["EditorViewModel init: state = SavedStateHandle → withStats"]
    E --> F["init: appLanguage leído síncronamente"]
    F --> G["viewModelScope: themeMode.first → state.themeMode"]
    F --> H["viewModelScope: hasSeenTutorial.first → state.hasSeenTutorial"]
    G --> I["OpentxtTheme(themeMode) → OpentxtApp"]
    H --> I
    I --> J{"launchScreen"}
    J -->|"vino archivo o hay trabajo restaurado"| K["Screen.Editor"]
    J -->|"en caso contrario"| L["Screen.Start"]
    L --> M["LaunchedEffect hasSeenTutorial: aún no visto y la pila es solo Start → push Tutorial"]
    K --> N["EditorScreen: LaunchedEffect documentId → setTextAndPlaceCursorAtEnd + clearHistory"]
    N --> O["LaunchedEffect textFieldState: snapshotFlow → viewModel.onTextChange"]
    N --> P["LaunchedEffect incomingFile: request OpenIncoming"]
```

Tres decisiones que ocurren antes de que aparezca cualquier pantalla:

- **Idioma.** `attachBaseContext` aplica el idioma elegido en la app a los
  recursos de la Activity. Como corre antes de `setContent`, toda string —
  incluidas las de la política de privacidad y del changelog — ya resuelve en el
  idioma correcto.
- **Pantalla inicial.** `launchScreen` se calcula una única vez, a partir del
  estado restaurado: `Editor` cuando llegó archivo de otra app o cuando hay
  trabajo recuperado del `SavedStateHandle` (`currentUri != null || text.isNotEmpty()`);
  `Start` fuera de eso. Es lo que evita mostrar la pantalla inicial por encima de
  un documento a medio escribir.
- **Tutorial.** El `LaunchedEffect` observa `state.hasSeenTutorial` y solo apila
  `Tutorial` cuando el valor guardado llega como `false` **y** la pila es
  exactamente `[Start]`. Mientras el valor no carga es `null`, así que el tour
  nunca se apila encima de un valor por defecto; y cuando la ejecución vino de
  otra app la pila no es `[Start]`, así que el tour queda para después.

El tema, por su parte, empieza en `SYSTEM` y solo se cambia cuando el DataStore
emite la preferencia guardada — por eso la ventana puede parpadear del esquema
del sistema al elegido en la primera composición.

## 2. Ciclo del texto — dos fuentes de verdad

```
El usuario escribe
    │
    ▼
TextFieldState (búfer en el EditorScreen)
    │
    ├─ snapshotFlow push → EditorViewModel.onTextChange()
    │     └─ _state.update(text, isDirty = text != savedText).withStats()
    │     └─ persist() (SavedStateHandle, si ≤ 100k)
    │
    └─ undoState.record (Compose undo)

Sustitución en masa (new/open):
    EditorViewModel.documentId++
        └─ LaunchedEffect(documentId)
              ├─ setTextAndPlaceCursorAtEnd(state.text) si el búfer diverge
              └─ clearHistory()
```

> `isDirty` también se deshace cuando el usuario deshace de vuelta al texto
> guardado, porque `savedText` es un snapshot, no un latch.

La sesión restaurada del `SavedStateHandle` no pasa por ese camino: llega por el
valor inicial de `rememberTextFieldState(state.text)`, que ya nace con el texto
recuperado.

## 3. Guardado con confirmación

```mermaid
sequenceDiagram
    participant U as Usuario
    participant S as EditorScreen
    participant VM as EditorViewModel
    participant W as DocumentWriter
    participant CR as ContentResolver

    U->>S: Guardar
    S->>VM: save()
    VM->>VM: currentUri? canOverwriteInPlace?
    alt sin URI o encoding nulo
        VM-->>S: false → CreateDocument
    else tiene URI y encoding
        VM-->>S: true (escritura en vuelo)
        VM->>W: write(bytes, openOutput, openInput)
        W->>CR: openOutputStream("wt").write; flush
        W->>CR: openInputStream.readBytes().contentEquals
        alt confirmó
            W-->>VM: true
            VM->>VM: savedText = snapshot; isDirty = (text != snapshot)
            VM-->>S: UiEvent.DocumentSaved, Message(msg_saved)
        else falló
            W-->>VM: false
            VM-->>S: UiEvent.SaveFailed
        end
    end
```

> `save()` responde `true` **antes** de que la escritura termine: corre en
> `viewModelScope` + `Dispatchers.IO`. Quien trata el desenlace es el flujo de
> eventos, y por eso `DocumentSaved` y `SaveFailed` existen separados de
> `Message`.

"Guardar como" (`saveAs`) escribe siempre en UTF-8, toma el permiso persistente
de la URI nueva, adopta el nombre que reporte el proveedor y solo entonces entra
en la lista de recientes — un guardado común del mismo archivo no reordena la
lista.

## 4. Acción bloqueada por cambios sin guardar

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Blocked: request(action) con isDirty
    Idle --> Execute: request(action) limpio
    Blocked --> Idle: Cancelar
    Blocked --> Execute: Descartar
    Blocked --> Saving: Guardar (actionAfterSave = action)
    Saving --> WaitPicker: save() respondió false o no hay documento
    Saving --> WaitSaved: save() respondió true (escritura en vuelo)
    WaitPicker --> Idle: picker cancelado (actionAfterSave = null)
    WaitPicker --> WaitSaved: picker devolvió URI → saveAs()
    WaitSaved --> Execute: UiEvent.DocumentSaved → run(action)
    WaitSaved --> Idle: UiEvent.SaveFailed (actionAfterSave = null)
    Execute --> Idle
```

`actionAfterSave` se limpia en tres lugares: después de ejecutar la acción en
`DocumentSaved`, en `SaveFailed` y en la cancelación del picker `CreateDocument`.
El caso de la cancelación importa tanto como el del fallo — sin él, desistir del
selector de archivos dejaría la acción guardada para dispararse en algún guardado
posterior y no relacionado.

En `SaveFailed` el Snackbar todavía ofrece **Guardar como**. Eso es necesario
porque el camino normal hasta el picker (`save()` respondiendo `false`) ya no
está disponible: la respuesta fue `true`, la escritura es la que falló después —
y el archivo puede haber quedado truncado, así que escribir en otro sitio es la
única salida que aún funciona.

## 5. Archivo recibido de otra app

```mermaid
sequenceDiagram
    participant O as Otra app
    participant A as MainActivity (singleTask)
    participant P as OpentxtApp
    participant S as EditorScreen
    participant VM as EditorViewModel

    O->>A: ACTION_VIEW/EDIT (content:// text/*)
    alt La Activity ya existe
        A->>A: onNewIntent → setIntent; toIncomingFile()
        A->>A: incomingFile.value = IncomingFile(uri, token++)
    else La Activity no existe
        A->>A: onCreate → intent.toIncomingFile(), antes del setContent
    end
    A->>P: incomingFile (parámetro del composable)
    P->>P: tope != Screen.Editor → push(Screen.Editor)
    P->>S: EditorScreen(viewModel, incomingFile, …)
    S->>VM: LaunchedEffect(incomingFile) → request(OpenIncoming(uri))
    alt isDirty
        S->>S: el diálogo de cambios sin guardar bloquea
        S->>VM: tras guardar/descartar → openDocument(uri)
    else limpio
        S->>VM: openDocument(uri)
    end
```

`IncomingFile.token` se incrementa por intent para que reenviar el mismo archivo
cuente como nueva petición y lo relea del disco.

El `OpentxtApp` solo apila el editor cuando no es el tope: en una apertura en
frío la pantalla inicial ya es el editor, así que no se apila nada; si el archivo
llega con otra pantalla delante (ajustes, por ejemplo), el editor entra por
encima de ella. La comprobación de cambios sin guardar es la misma que en
cualquier otra forma de abrir un archivo, y vive en el `EditorScreen` — no hay
una regla separada para archivos venidos de fuera.

## 6. Apertura de la lista de recientes

```
El usuario toca ☰ en el editor  —  o entra en la pantalla inicial
    └─ viewModel.pruneMissingRecents()
          ├─ IO: filterNot { isReadable(uri) } → missing set
          └─ recentFilesRepository.removeAll(missing)

En el editor, el ☰ además hace, justo después:
    └─ scope.launch { drawerState.open() }
```

`pruneMissingRecents` toca el `ContentResolver` una vez por entrada — por eso
solo corre cuando la lista va a mostrarse (al abrir el cajón o al entrar en la
pantalla inicial), no en cada cambio de la lista.

Abrir un reciente pasa por `request(PendingAction.OpenIncoming(uri))`, es decir,
recibe el mismo diálogo de cambios sin guardar que cualquier otra forma de abrir
un archivo.

## 7. Buscar y reemplazar

- `SearchReplace.count` cuenta coincidencias literales no-overlapping de
  izquierda a derecha.
- `SearchReplace.replaceAll` consume de izquierda a derecha sin reescanear, así
  que un reemplazo que contiene la búsqueda no entra en bucle.
- El conteo mostrado en el sheet se recalcula solo cuando cambian el texto, la
  búsqueda o "distinguir mayúsculas".
- El reemplazo se aplica vía `textFieldState.edit { replace(0, length, replaced) }`,
  así que entra en el historial de undo como un único paso y marca `isDirty` vía
  snapshotFlow.

## 8. Cambio de idioma

```
SettingsScreen: el usuario elige otro idioma
    ├─ viewModel.setAppLanguage(language)
    │     ├─ state.appLanguage = language
    │     └─ LanguageRepository.set() → SharedPreferences.apply()
    └─ context.findActivity()?.recreate()
          └─ attachBaseContext corre de nuevo → nuevo locale en los recursos
```

La escritura en `SharedPreferences` es visible inmediatamente en el mismo
proceso, y por eso la relectura que hace el `attachBaseContext` de la Activity
recreada ya ve el valor nuevo.

## 9. Tutorial de primera ejecución

```
Pila [Start] + hasSeenTutorial == false
    └─ OpentxtApp: push(Screen.Tutorial)
          └─ TutorialScreen(onDone)
                ├─ viewModel.markTutorialSeen()
                │     ├─ state.hasSeenTutorial = true (solo si aún no lo era)
                │     └─ onboardingRepository.markTutorialSeen()
                └─ pop() → vuelve a Start
```

Llegar al final, omitir y atrás dan en el mismo `onDone` — quien descartó el tour
lo descartó por cualquiera de las tres puertas. Como `hasSeenTutorial` pasa a
`true` en el estado, el efecto que apilaría el tutorial no dispara de nuevo en la
misma sesión, y el valor guardado impide que vuelva en la siguiente.
