# Fluxos Internos Relevantes

## 1. Inicialização do app

```mermaid
flowchart TD
    A[onCreate] --> B[enableEdgeToEdge]
    B --> C[incomingFile.value = intent.toIncomingFile]
    C --> D[setContent: viewModel()]
    D --> E[EditorViewModel init: state = SavedStateHandle → withStats]
    E --> F[viewModelScope: themeRepository.themeMode.first → state.themeMode]
    F --> G[OpentxtTheme(themeMode) → EditorScreen]
    G --> H[LaunchedEffect documentId: setTextAndPlaceCursorAtEnd + clearHistory]
    G --> I[LaunchedEffect textFieldState: snapshotFlow → viewModel.onTextChange]
    G --> J[LaunchedEffect incomingFile: request]
```

## 2. Ciclo do texto — duas fontes de verdade

```
Usuário digita
    │
    ▼
TextFieldState (buffer no EditorScreen)
    │
    ├─ snapshotFlow push → EditorViewModel.onTextChange()
    │     └─ _state.update(text, isDirty = text != savedText).withStats()
    │     └─ persist() (SavedStateHandle, se ≤ 100k)
    │
    └─ undoState.record (Compose undo)

Substituição em massa (new/open):
    EditorViewModel.documentId++
        └─ LaunchedEffect(documentId)
              ├─ setTextAndPlaceCursorAtEnd(state.text) seç当 diferente
              └─ clearHistory()
```

> `isDirty` também é desfeito quando o usuário desfaz de volta ao texto salvo,
> porque `savedText` é um snapshot, não um latch.

## 3. Salvamento com confirmação

```mermaid
sequenceDiagram
    participant U as Usuário
    participant S as EditorScreen
    participant VM as EditorViewModel
    participant W as DocumentWriter
    participant CR as ContentResolver

    U->>S: Salvar
    S->>VM: save()
    VM->>VM: currentUri? canOverwriteInPlace?
    alt sem URI ou encoding nulo
        VM-->>S: false → CreateDocument
    else tem URI e encoding
        VM->>W: write(bytes, openOutput, openInput)
        W->>CR: openOutputStream("wt").write; flush
        W->>CR: openInputStream.readBytes().contentEquals
        alt confirmou
            W-->>VM: true
            VM->>VM: savedText = snapshot; isDirty = (text != snapshot)
            VM-->>S: UiEvent.DocumentSaved, Message("File saved.")
        else falhou
            W-->>VM: false
            VM-->>S: UiEvent.SaveFailed
        end
    end
```

## 4. Ação bloqueada por alterações não salvas

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Blocked: request(action) com isDirty
    Blocked --> Idle: Cancelar / Descartar (e executa ação)
    Blocked --> Saving: Salvar
    Saving --> Idle: save()"false" → CreateDocument
    Saving --> WaitPicker: CreateDocument aberto
    WaitPicker --> Idle: Cancelar picker (actionAfterSave = null)
    WaitPicker --> WaitPicker: picker retorna URI → saveAs()
    Saving --> WaitSaved: save()"true" (escrita em voo)
    WaitSaved --> Execute: DocumentSaved → run(action)
    WaitSaved --> Idle: SaveFailed (actionAfterSave = null)
    Execute --> Idle
```

`actionAfterSave` só é limpo em `DocumentSaved` ou `SaveFailed`. Isso impede
que uma ação obsoleta dispare em algum save posterior e não relacionado.

## 5. Arquivo recebido de outra app

```mermaid
sequenceDiagram
    participant O as Outro app
    participant A as MainActivity (singleTask)
    participant VM as EditorViewModel

    O->>A: ACTION_VIEW/EDIT (content:// text/*)
    alt Activity já existe
        A->>A: onNewIntent → setIntent; toIncomingFile()
        A->>A: incomingFile.value = IncomingFile(uri, token++)
    else Activity não existe
        A->>A: onCreate → intent.toIncomingFile()
    end
    A->>VM: LaunchedEffect(incomingFile) → request(OpenIncoming(uri))
    alt isDirty
        VM-->>A: unsaved changes dialog bloqueia
        A->>VM: após salvar/descartar → openDocument(uri)
    else limpo
        A->>VM: openDocument(uri)
    end
```

`IncomingFile.token` incrementa por intent para que reenviar o mesmo arquivo
conte como nova requisição e re-leia do disco.

## 6. Abertura do drawer de recentes

```
Usuário toca ☰
    └─ actions.onOpenRecents()
          ├─ viewModel.pruneMissingRecents()
          │     ├─ IO: filterNot { isReadable(uri) } → missing set
          │     └─ recentFilesRepository.removeAll(missing)
          └─ scope.launch { drawerState.open() }
```

`pruneMissingRecents` toca o `ContentResolver` uma vez por entrada — por isso
só roda ao abrir o drawer, não a cada mudança da lista.

## 7. Busca e substituição

- `SearchReplace.count` conta ocorrências literais não-overlapping da esquerda para a direita.
- `SearchReplace.replaceAll` consome da esquerda para a direita sem reescanear,
  então uma substituição que contém a busca não entra em loop.
- A substituição é aplicada via `textFieldState.edit { replace(0, length, replaced) }`,
  então entra na história de undo como uma única etapa e marca `isDirty` via snapshotFlow.