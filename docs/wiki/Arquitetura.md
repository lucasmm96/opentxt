# Arquitetura e Organização Interna

## Visão geral

O OpenTxt usa **MVVM** (Model-View-ViewModel) com **Jetpack Compose** e
**StateFlow**, sem framework de injeção de dependências.

```
┌───────────────────────────────────────────────┐
│ MainActivity (ComponentActivity)              │
│  └─ setContent {                               │
│       viewModel: EditorViewModel = viewModel() │
│       OpentxtTheme(themeMode)                  │
│         └─ EditorScreen(viewModel, incoming)   │
│    }                                           │
│                                                 │
│  + onNewIntent → incomingFile: MutableStateFlow│
└───────────────────────────────────────────────┘

┌───────────────────────────────────────────────┐
│ EditorViewModel (AndroidViewModel)            │
│  - state: MutableStateFlow<EditorState>       │
│  - recentFiles: StateFlow<List<RecentFile>>   │
│  - events: Channel<UiEvent> (receiveAsFlow)   │
│  - savedStateHandle: SavedStateHandle         │
│  - themeRepository: ThemeRepository            │
│  - recentFilesRepository: RecentFilesRepository│
└───────────────────────────────────────────────┘

┌───────────────────────────────────────────────┐
│ Repositórios (data/)                          │
│  - ThemeRepository (DataStore: theme_mode)    │
│  - RecentFilesRepository (DataStore: JSON)    │
│  - appDataStore (único DataStore, "settings") │
└───────────────────────────────────────────────┘
```

## MVVM

### ViewModel

`EditorViewModel` estende `AndroidViewModel` e recebe `SavedStateHandle` (default factory).
Não há custom factory — o default já fornece o `SavedStateHandle`.

O ViewModel **não** retém referência à Activity. Toda interação com SAF acontece
no `EditorScreen` (que possui a Activity e os `rememberLauncherForActivityResult`).

### Estado

`EditorState` é uma `data class` imutável que contém:

- `text`, `currentUri`, `displayName`, `isDirty`
- `wordCount`, `charCount`, `lineCount` (derivados)
- `themeMode`, `documentId`, `encoding`

### Eventos

`UiEvent` (Message, DocumentSaved, SaveFailed) são canal one-shot (não devem
ir em StateFlow — seriam reemitidos a cada recomposição).

### Texto — duas fontes de verdade sincronizadas em uma direção

O buffer do editor (`TextFieldState` no `EditorScreen`) e o texto no
`EditorState.text` (ViewModel) são deliberadamente **ambos vivos**:

- **Editor → ViewModel**: `snapshotFlow` empurra cada mudança confirmada para cima.
- **ViewModel → Editor**: acontece **apenas** quando `state.documentId` muda
  (qualquer substituição em massa do texto — `newDocument()`, `openDocument()`).

> Se você adicionar um `LaunchedEffect(state.text) { ... }` ingênuo, o buffer
> faz round-trip pelo ViewModel em cada tecla e o cursor brigará com o usuário.
> Roteie novas "substituições de documento" por `documentId`.

### Desfazer/Refazer

`TextFieldState.undoState` (`canUndo`, `canRedo`, `undo`, `redo`, `clearHistory`)
backstops os botões da toolbar e o `Ctrl+Z` / `Ctrl+Y`. **Não** construa uma
lista de snapshots no ViewModel — duplicaria e não capturaria chamadas `edit {}`.

`clearHistory()` é chamado no efeito de `documentId`. Remova e o `Ctrl+Z`
depois de abrir um arquivo caminharia para trás no documento anterior.

### isDirty — comparação, não latch

`isDirty = text != savedText`, onde `savedText` é o conteúdo no último
read/write bem-sucedido. Digitar de volta ao salvo limpa o aviso.

`writeTo` recalcula `isDirty` **após** o write completar, porque o usuário
pode ter continuado digitando enquanto estava em voo.

## Fluxo de dados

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
    └─ incomingFile ────────────────────>│ openDocument()
```

## Tema

O tema é decidido **acima** do `EditorScreen`:

```
MainActivity
  val state = viewModel.state.collectAsStateWithLifecycle()
  OpentxtTheme(themeMode = state.themeMode) {
      EditorScreen(...)
  }
```

Isso faz o tema inverter a janela inteira (incluindo barras do sistema)
em vez de mudar apenas parte da árvore.

## Encaminhamento de intents

`MainActivity` é `singleTask`. Arquivos posteriores chegam via `onNewIntent`,
não via novo Activity. Ambos os caminhos (onCreate + onNewIntent) convergem
para `MutableStateFlow<IncomingFile?>`. `IncomingFile` carrega um `token` que
incrementa por intent entregue, então reenviar o mesmo arquivo conta como
nova requisição e re-lê do disco.

## Persistência

- DataStore Preferences (um único DataStore: `name = "settings"`).
- SavedStateHandle para estado do documento (text/uri/name/dirty/encoding),
  limitado a 100.000 caracteres.

## Idiomas

Base em `res/values/` (inglês); overrides em `-pt` e `-es`.