[[Português|FluxosInternos]] · [[English|en-FluxosInternos]] · [[Español|es-FluxosInternos]]

# Fluxos Internos Relevantes

## 1. Inicialização do app

```mermaid
flowchart TD
    A["attachBaseContext: aplica o idioma<br/>Locale.setDefault + createConfigurationContext"] --> B["onCreate: enableEdgeToEdge"]
    B --> C["incomingFile.value = intent.toIncomingFile"]
    C --> D["setContent: viewModel()"]
    D --> E["EditorViewModel init: state = SavedStateHandle → withStats"]
    E --> F["init: appLanguage lido sincronamente"]
    F --> G["viewModelScope: themeMode.first → state.themeMode"]
    F --> H["viewModelScope: hasSeenTutorial.first → state.hasSeenTutorial"]
    G --> I["OpentxtTheme(themeMode) → OpentxtApp"]
    H --> I
    I --> J{"launchScreen"}
    J -->|"veio arquivo ou há trabalho restaurado"| K["Screen.Editor"]
    J -->|"caso contrário"| L["Screen.Start"]
    L --> M["LaunchedEffect hasSeenTutorial: ainda não visto e pilha é só Start → push Tutorial"]
    K --> N["EditorScreen: LaunchedEffect documentId → setTextAndPlaceCursorAtEnd + clearHistory"]
    N --> O["LaunchedEffect textFieldState: snapshotFlow → viewModel.onTextChange"]
    N --> P["LaunchedEffect incomingFile: request OpenIncoming"]
```

Três decisões que acontecem antes de qualquer tela aparecer:

- **Idioma.** `attachBaseContext` aplica o idioma escolhido no app aos recursos da
  Activity. Como ele roda antes de `setContent`, toda string — inclusive as da
  política de privacidade e do changelog — já resolve no idioma certo.
- **Tela inicial.** `launchScreen` é calculada uma única vez, a partir do estado
  restaurado: `Editor` quando chegou arquivo de outro app ou quando há trabalho
  recuperado do `SavedStateHandle` (`currentUri != null || text.isNotEmpty()`);
  `Start` fora disso. É o que evita mostrar a tela inicial por cima de um
  documento meio escrito.
- **Tutorial.** O `LaunchedEffect` observa `state.hasSeenTutorial` e só empilha
  `Tutorial` quando o valor gravado chega como `false` **e** a pilha é
  exatamente `[Start]`. Enquanto o valor não carrega ele é `null`, então o tour
  nunca é empilhado em cima de um default; e quando a execução veio de outro app
  a pilha não é `[Start]`, então o tour fica para depois.

O tema, por sua vez, começa em `SYSTEM` e só é trocado quando o DataStore emite
a preferência gravada — por isso a janela pode piscar do esquema do sistema para
o escolhido na primeira composição.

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
              ├─ setTextAndPlaceCursorAtEnd(state.text) se o buffer divergir
              └─ clearHistory()
```

> `isDirty` também é desfeito quando o usuário desfaz de volta ao texto salvo,
> porque `savedText` é um snapshot, não um latch.

A sessão restaurada do `SavedStateHandle` não passa por esse caminho: ela chega
pelo valor inicial de `rememberTextFieldState(state.text)`, que já nasce com o
texto recuperado.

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
        VM-->>S: true (escrita em voo)
        VM->>W: write(bytes, openOutput, openInput)
        W->>CR: openOutputStream("wt").write; flush
        W->>CR: openInputStream.readBytes().contentEquals
        alt confirmou
            W-->>VM: true
            VM->>VM: savedText = snapshot; isDirty = (text != snapshot)
            VM-->>S: UiEvent.DocumentSaved, Message(msg_saved)
        else falhou
            W-->>VM: false
            VM-->>S: UiEvent.SaveFailed
        end
    end
```

> `save()` responde `true` **antes** de a escrita terminar: ela roda em
> `viewModelScope` + `Dispatchers.IO`. Quem trata o desfecho é o fluxo de
> eventos, e é por isso que `DocumentSaved` e `SaveFailed` existem separados de
> `Message`.

"Salvar como" (`saveAs`) grava sempre em UTF-8, toma a permissão persistável do
URI novo, adota o nome que o provedor reportar e só então entra na lista de
recentes — um salvamento comum do mesmo arquivo não reordena a lista.

## 4. Ação bloqueada por alterações não salvas

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Blocked: request(action) com isDirty
    Idle --> Execute: request(action) limpo
    Blocked --> Idle: Cancelar
    Blocked --> Execute: Descartar
    Blocked --> Saving: Salvar (actionAfterSave = action)
    Saving --> WaitPicker: save() respondeu false ou não há documento
    Saving --> WaitSaved: save() respondeu true (escrita em voo)
    WaitPicker --> Idle: picker cancelado (actionAfterSave = null)
    WaitPicker --> WaitSaved: picker devolveu URI → saveAs()
    WaitSaved --> Execute: UiEvent.DocumentSaved → run(action)
    WaitSaved --> Idle: UiEvent.SaveFailed (actionAfterSave = null)
    Execute --> Idle
```

`actionAfterSave` é limpo em três lugares: depois de executar a ação em
`DocumentSaved`, em `SaveFailed` e no cancelamento do picker `CreateDocument`.
O caso do cancelamento importa tanto quanto o da falha — sem ele, desistir do
seletor de arquivo deixaria a ação guardada para disparar em algum salvamento
posterior e não relacionado.

Em `SaveFailed` o Snackbar ainda oferece **Salvar como**. Isso é necessário
porque o caminho normal até o picker (`save()` respondendo `false`) já não está
disponível: a resposta foi `true`, a escrita é que falhou depois — e o arquivo
pode ter ficado truncado, então gravar em outro lugar é a única saída que ainda
funciona.

## 5. Arquivo recebido de outra app

```mermaid
sequenceDiagram
    participant O as Outro app
    participant A as MainActivity (singleTask)
    participant P as OpentxtApp
    participant S as EditorScreen
    participant VM as EditorViewModel

    O->>A: ACTION_VIEW/EDIT (content:// text/*)
    alt Activity já existe
        A->>A: onNewIntent → setIntent; toIncomingFile()
        A->>A: incomingFile.value = IncomingFile(uri, token++)
    else Activity não existe
        A->>A: onCreate → intent.toIncomingFile(), antes do setContent
    end
    A->>P: incomingFile (parâmetro do composable)
    P->>P: topo != Screen.Editor → push(Screen.Editor)
    P->>S: EditorScreen(viewModel, incomingFile, …)
    S->>VM: LaunchedEffect(incomingFile) → request(OpenIncoming(uri))
    alt isDirty
        S->>S: diálogo de alterações não salvas bloqueia
        S->>VM: após salvar/descartar → openDocument(uri)
    else limpo
        S->>VM: openDocument(uri)
    end
```

`IncomingFile.token` incrementa por intent para que reenviar o mesmo arquivo
conte como nova requisição e re-leia do disco.

O `OpentxtApp` só empilha o editor quando ele não é o topo: numa abertura a
frio a tela inicial já é o editor, então nada é empilhado; se o arquivo chegar
com outra tela à frente (configurações, por exemplo), o editor entra por cima
dela. A checagem de alterações não salvas é a mesma de qualquer outra forma de
abrir um arquivo, e mora no `EditorScreen` — não há regra separada para arquivos
vindos de fora.

## 6. Abertura da lista de recentes

```
Usuário toca ☰ no editor  —  ou entra na tela inicial
    └─ viewModel.pruneMissingRecents()
          ├─ IO: filterNot { isReadable(uri) } → missing set
          └─ recentFilesRepository.removeAll(missing)

No editor, o ☰ ainda faz, logo em seguida:
    └─ scope.launch { drawerState.open() }
```

`pruneMissingRecents` toca o `ContentResolver` uma vez por entrada — por isso
só roda quando a lista vai ser mostrada (ao abrir o drawer ou ao entrar na tela
inicial), não a cada mudança da lista.

Abrir um recente passa por `request(PendingAction.OpenIncoming(uri))`, ou seja,
recebe o mesmo diálogo de alterações não salvas que qualquer outra forma de
abrir um arquivo.

## 7. Busca e substituição

- `SearchReplace.count` conta ocorrências literais não-overlapping da esquerda para a direita.
- `SearchReplace.replaceAll` consome da esquerda para a direita sem reescanear,
  então uma substituição que contém a busca não entra em loop.
- A contagem mostrada no sheet é recalculada só quando o texto, a busca ou o
  "diferenciar maiúsculas" mudam.
- A substituição é aplicada via `textFieldState.edit { replace(0, length, replaced) }`,
  então entra na história de undo como uma única etapa e marca `isDirty` via snapshotFlow.

## 8. Troca de idioma

```
SettingsScreen: usuário escolhe outro idioma
    ├─ viewModel.setAppLanguage(language)
    │     ├─ state.appLanguage = language
    │     └─ LanguageRepository.set() → SharedPreferences.apply()
    └─ context.findActivity()?.recreate()
          └─ attachBaseContext roda de novo → novo locale nos recursos
```

A escrita em `SharedPreferences` é visível imediatamente no mesmo processo, e é
por isso que a releitura feita pelo `attachBaseContext` da Activity recriada já
enxerga o valor novo.

## 9. Tutorial de primeira execução

```
Pilha [Start] + hasSeenTutorial == false
    └─ OpentxtApp: push(Screen.Tutorial)
          └─ TutorialScreen(onDone)
                ├─ viewModel.markTutorialSeen()
                │     ├─ state.hasSeenTutorial = true (só se ainda não era)
                │     └─ onboardingRepository.markTutorialSeen()
                └─ pop() → volta para Start
```

Chegar ao fim, pular e voltar dão no mesmo `onDone` — quem dispensou o tour o
dispensou por qualquer uma das três portas. Como `hasSeenTutorial` vira `true`
no estado, o efeito que empilharia o tutorial não dispara de novo na mesma
sessão, e o valor gravado impede que ele volte na próxima.
