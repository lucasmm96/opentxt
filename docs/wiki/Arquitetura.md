[[Português|Arquitetura]] · [[English|en-Arquitetura]] · [[Español|es-Arquitetura]]

# Arquitetura e Organização Interna

## Visão geral

O OpenTxt usa **MVVM** (Model-View-ViewModel) com **Jetpack Compose** e
**StateFlow**, sem framework de injeção de dependências e **sem biblioteca de
navegação**: a pilha de telas é uma lista comum (ver
[Navegação](#navegação)).

```
┌──────────────────────────────────────────────────────────────┐
│ MainActivity (ComponentActivity, singleTask)                 │
│                                                              │
│  attachBaseContext → aplica o idioma escolhido no app        │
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

`EditorViewModel` estende `AndroidViewModel` e recebe `SavedStateHandle` (default
factory). Não há custom factory — o default já fornece o `SavedStateHandle`.

O ViewModel **não** retém referência à Activity. Toda interação com SAF acontece
nas telas, que são quem tem a Activity e os `rememberLauncherForActivityResult`:
`EditorScreen` (abrir/criar documento, drawer, busca) e `StartScreen`
(abrir arquivo, recentes).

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
│ Repositórios (data/)                                         │
│  - ThemeRepository (DataStore: theme_mode)                   │
│  - RecentFilesRepository (DataStore: JSON, máx. 10)          │
│  - OnboardingRepository (DataStore: has_seen_tutorial)       │
│  - LanguageRepository (SharedPreferences "language")         │
│  - appDataStore (único DataStore, "settings")                │
└──────────────────────────────────────────────────────────────┘
```

### Estado

`EditorState` é uma `data class` imutável que contém:

- `text`, `currentUri`, `displayName`, `isDirty`
- `wordCount`, `charCount`, `lineCount` (derivados, via `withStats()`)
- `themeMode`, `appLanguage`
- `hasSeenTutorial` (`Boolean?` — `null` enquanto o valor gravado não carregou)
- `documentId`, `encoding`

Derivados: `hasDocument` (`currentUri != null`) e `canOverwriteInPlace`
(`encoding != null`).

### Eventos

`UiEvent` (Message, DocumentSaved, SaveFailed) são canal one-shot (não devem
ir em StateFlow — seriam reemitidos a cada recomposição).

### Texto — duas fontes de verdade sincronizadas em uma direção

O buffer do editor (`TextFieldState` no `EditorScreen`) e o texto no
`EditorState.text` (ViewModel) são deliberadamente **ambos vivos**:

- **Editor → ViewModel**: `snapshotFlow` empurra cada mudança confirmada para cima.
- **ViewModel → Editor**: acontece **apenas** quando `state.documentId` muda.

`documentId` é incrementado em `newDocument()` e em `openDocument()` — os dois
caminhos que substituem o texto em massa. A sessão restaurada do
`SavedStateHandle` não incrementa nada: ela chega pelo valor inicial de
`rememberTextFieldState(state.text)`, que já é o primeiro estado do buffer.

> Se você adicionar um `LaunchedEffect(state.text) { ... }` ingênuo, o buffer
> faz round-trip pelo ViewModel em cada tecla e o cursor brigará com o usuário.
> Roteie novas "substituições de documento" por `documentId`.

O efeito de `documentId` também faz `setTextAndPlaceCursorAtEnd(state.text)`
apenas quando o buffer diverge do estado, para não mexer no cursor à toa.

### Desfazer/Refazer

`TextFieldState.undoState` (`canUndo`, `canRedo`, `undo`, `redo`, `clearHistory`)
backstops os botões da toolbar e o `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`. **Não**
construa uma lista de snapshots no ViewModel — duplicaria e não capturaria
chamadas `edit {}`.

`clearHistory()` é chamado no efeito de `documentId`. Remova e o `Ctrl+Z`
depois de abrir um arquivo caminharia para trás no documento anterior.

### isDirty — comparação, não latch

`isDirty = text != savedText`, onde `savedText` é o conteúdo no último
read/write bem-sucedido. Digitar de volta ao salvo limpa o aviso.

`writeTo` recalcula `isDirty` **após** o write completar, porque o usuário
pode ter continuado digitando enquanto estava em voo.

## Navegação

Não há biblioteca de navegação. `OpentxtApp` guarda uma `List<Screen>` e é o
único lugar que decide qual tela aparece:

```
┌──────────────────────────────────────────────────────────────┐
│ OpentxtApp                                                   │
│  - stack: List<Screen> (rememberSaveable, salvo pelas keys)  │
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

`Screen` é uma `sealed interface` com `Start`, `Editor`, `Settings`, `Privacy`,
`Changelog` e `Tutorial` — cada uma com uma `key` estável. A pilha é salva como
a lista dessas keys e remontada com `Screen.fromKey`, então sobrevive à morte do
processo; uma key desconhecida é simplesmente descartada.

Regras:

- Empilhar é `push`, voltar é `pop` (só se `stack.size > 1`).
- No **root** o `BackHandler` do `OpentxtApp` se desliga (`stack.size > 1` é a
  condição de `enabled`) e o voltar segue o caminho normal do sistema, fechando
  a Activity. É o que faz o voltar sair da tela inicial.
- `EditorScreen` registra o próprio `BackHandler`, que tem precedência sobre o
  do `OpentxtApp` enquanto está composto: lá o voltar significa "fechar o
  documento" (`PendingAction.Close` → `newDocument()` + `onClose()`), não
  apenas desempilhar. É esse handler que fecha um editor aberto direto de outro
  app — e, se houver alterações não salvas, ele abre o diálogo antes.
- A tela inicial é escolhida uma única vez, na primeira composição, a partir do
  estado restaurado: `Editor` se veio arquivo de outro app (`incomingFile`) ou se
  há trabalho restaurado (`currentUri != null || text.isNotEmpty()`); `Start`
  caso contrário.

## Idioma da interface

O idioma escolhido no app é aplicado **antes** de qualquer coisa ser desenhada,
em `MainActivity.attachBaseContext`:

```
attachBaseContext(newBase)
    ├─ LanguageRepository(newBase).current()   ← leitura síncrona
    ├─ locale = languageTag ?: Resources.getSystem().configuration.locales[0]
    ├─ Locale.setDefault(locale)
    └─ super.attachBaseContext(newBase.createConfigurationContext(config))
```

> A leitura tem de ser síncrona e acontecer aí: quando `setContent` roda, os
> recursos da Activity já foram construídos e toda string do app — inclusive a
> política de privacidade e as notas de versão — resolve contra eles. Por isso
> `LanguageRepository` é a única preferência em `SharedPreferences`, e não em
> DataStore: ler DataStore nesse ponto significaria bloquear a main thread em
> I/O de disco durante o cold start.

O `Locale.setDefault(locale)` ao lado do `setLocale` é o que faz as formatações
que dependem do locale padrão seguirem o idioma do app — o "há 5 minutos" da
lista de recentes (`DateUtils`), por exemplo, e não o do aparelho.

Trocar de idioma em `SettingsScreen` chama `setAppLanguage` e depois
`Activity.recreate()` — é a recriação que reexecuta o `attachBaseContext` e
torna a escolha visível.

`AppLanguage` (`model/`) tem `storageValue` para persistência e `languageTag`
BCP-47 para o `Configuration.setLocale`; `SYSTEM` não tem tag e significa "o
idioma do aparelho".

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
    └─ incomingFile ────────────────────>│ request(OpenIncoming) → openDocument()
```

## Tema

O tema é decidido **acima** das telas, em `MainActivity`:

```
MainActivity
  val state = viewModel.state.collectAsStateWithLifecycle()
  OpentxtTheme(themeMode = state.themeMode) {
      OpentxtApp(...)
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

O `IncomingFile` é passado para o `OpentxtApp`, que empilha `Screen.Editor`
quando o topo não é o editor, e daí para o `EditorScreen`, que o trata como
mais um pedido de abertura — com o mesmo diálogo de alterações não salvas que
qualquer outra forma de abrir arquivo recebe.

## Persistência

- DataStore Preferences, um único DataStore (`name = "settings"`), compartilhado
  por `ThemeRepository`, `RecentFilesRepository` e `OnboardingRepository`.
- `SharedPreferences` (`name = "language"`) apenas para o idioma, pelo motivo
  acima.
- `SavedStateHandle` para estado do documento (text/uri/name/dirty/encoding),
  limitado a 100.000 caracteres.

## Idiomas

Base em `res/values/` (inglês); overrides em `-pt` e `-es`. A escolha dentro do
app (ver [Idioma da interface](#idioma-da-interface)) seleciona um desses
conjuntos sem depender do idioma do aparelho.
