# opentxt

**Português** · [English](#english) · [Español](#español)

## Português

Um editor de texto pequeno, offline e sem complicações para Android. Abre `.txt`
e outros arquivos de texto plano diretamente de onde estiverem, usando o
Storage Access Framework — sem permissões de armazenamento, sem etapa de importação, sem cópia
deixada no armazenamento do app.

Site do projeto: <https://lucasmm96.github.io/opentxt/> ·
Documentação: [wiki](https://github.com/lucasmm96/opentxt/wiki) ·
Play Store: [OpenTxt](https://play.google.com/store/apps/details?id=io.github.lucasmm96.opentxt)

### Stack

| | |
|---|---|
| Linguagem | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arquitetura | MVVM — `ViewModel` + `StateFlow`, sem framework de DI |
| Persistência | DataStore Preferences (tema, recentes, tour, primeira abertura) + `SharedPreferences` (idioma) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |
| AGP / Gradle / Kotlin | 9.5.3 / 9.9.3 / 2.3.21 |

### Funcionalidades

**Edição**
- Editor full-screen monoespaciado
- Desfazer / refazer, com atalhos `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y` em teclado físico
- Buscar e substituir — correspondência literal, contador em tempo real, sensibilidade a maiúsculas/minúsculas opcional
- Contagem ao vivo de palavras, caracteres e linhas no rodapé
- Tema: claro, escuro ou seguir o sistema — persistido entre lançamentos

**Arquivos**
- Novo / Abrir / Salvar / Salvar como, tudo via SAF (`OpenDocument`, `CreateDocument`)
- Arquivos recentes — os últimos dez, na tela inicial e em uma gaveta do editor, cada um com timestamp relativo
- Aceita `ACTION_VIEW` / `ACTION_EDIT` para arquivos `content://` de texto de outros apps
- Proteção contra alterações não salvas em novo, abrir, recentes, voltar e arquivos recebidos
- Conteúdo do editor sobrevive a rotação e morte do processo

**Telas**
- Tela inicial, com Novo documento, Abrir arquivo e a lista de recentes
- Configurações — tema, idioma, o tour, as novidades, a política de privacidade e a versão instalada
- Tour de primeiro uso, de sete páginas, revisitável a qualquer momento em "Como usar"
- Novidades embutidas, com o histórico de 0.3.0, 0.2.0 e 0.1.0 e o selo da versão instalada
- Política de privacidade embutida, lida dos próprios recursos — sem rede

**Idioma**
- Seletor dentro do app: Português (Brasil), Español, English ou seguir o sistema, independente do idioma do aparelho
- Datas relativas e demais formatações de locale seguem a mesma escolha, não a do aparelho

**Anúncios**
- Veiculados pelo Google AdMob — ver a política de privacidade para o que isso implica
- Um anúncio em tela cheia ao abrir o app, pulado na primeiríssima abertura e fechável na hora a partir da segunda
- Um banner discreto no rodapé, ausente apenas no tour de primeiro uso e na tela de privacidade

### Layout do projeto

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt                     # ponto de entrada, idioma, configuração da janela, intents recebidos
├── data/
│   ├── AppDataStore.kt                 # a única instância do DataStore
│   ├── LanguageRepository.kt           # idioma da interface, em SharedPreferences
│   ├── OnboardingRepository.kt         # se o tour de primeiro uso já foi visto
│   ├── RecentFilesRepository.kt        # arquivos recentes, codificados em JSON
│   └── ThemeRepository.kt              # preferência de tema
├── model/
│   ├── AppLanguage.kt                  # SYSTEM / PT_BR / ES / EN
│   ├── RecentFile.kt                   # uri + nome + último acesso
│   └── ThemeMode.kt                    # LIGHT / DARK / SYSTEM
└── ui/
    ├── OpentxtApp.kt                   # a pilha de telas, sem biblioteca de navegação
    ├── Screen.kt                       # as telas que a pilha pode conter
    ├── EditorScreen.kt                 # app bar, editor, gaveta, sheet, diálogos
    ├── EditorViewModel.kt              # EditorState + leituras/escritas SAF
    ├── DocumentCodec.kt                # decodificação/codificação e detecção de BOM
    ├── DocumentWriter.kt               # escrita + confirmação por leitura de volta
    ├── IncomingFile.kt                 # arquivo enviado por outro app
    ├── PersistableDocumentContracts.kt # contratos SAF que pedem grants persistentes
    ├── RecentFilesDrawer.kt            # conteúdo da gaveta
    ├── RecentFileRow.kt                # uma linha da lista de recentes
    ├── SearchReplace.kt                # lógica pura de busca/substituição
    ├── SearchReplaceSheet.kt           # UI do sheet inferior
    ├── changelog/                      # novidades embutidas
    ├── privacy/                        # política de privacidade embutida
    ├── settings/                       # tela de configurações
    ├── start/                          # tela inicial
    ├── tutorial/                       # tour de primeiro uso
    └── theme/                          # Cores, Tipografia, Tema
```

### Telas e navegação

São seis telas — inicial, editor, configurações, privacidade, novidades e tour —
e **nenhuma biblioteca de navegação**. `OpentxtApp` mantém uma lista simples de
`Screen` em que avançar acrescenta e voltar desempilha; a pilha é salva pelas
chaves das telas, então sobrevive à morte do processo. Quando sobra uma só tela, o
`BackHandler` se desliga e o sistema fecha a Activity — é isso que faz voltar sair
da tela inicial e fechar um editor aberto direto de outro app.

A tela inicial concentra Novo documento, Abrir arquivo e a lista de recentes, e é
sempre mostrada com o buffer vazio: sair do editor fecha o documento antes de
voltar, então nenhuma dessas ações precisa do aviso de alterações não salvas.

Um arquivo empurrado por outro app abre o editor por cima do que estiver na tela.
O tour de primeiro uso só é empurrado quando a pilha está **apenas** na tela
inicial — abrir um arquivo de fora não é o momento de interromper com uma
apresentação.

### Como arquivos são lidos e escritos

Documentos nunca são copiados para dentro do app. O `Uri` do SAF é a única
fonte da verdade e toda operação passa pelo `ContentResolver`:

- leitura — `contentResolver.openInputStream(uri)`
- escrita — `contentResolver.openOutputStream(uri, "wt")`

O modo `"wt"` importa: ele trunca, então salvar um documento mais curto não
deixa o tail do conteúdo anterior para trás.

O SAF não oferece substituição atômica, então a escrita é conferida em vez de
presumida: `DocumentWriter` lê o arquivo de volta e compara byte a byte, para que
um provedor que encha o disco no meio da gravação apareça como falha em vez de
sucesso.

Permissões de leitura e escrita são concedidas pelo seletor do sistema para
o arquivo específico que o usuário escolheu. O app **não declara nenhuma**
permissão perigosa — sem `READ_EXTERNAL_STORAGE`, sem `WRITE_EXTERNAL_STORAGE`.

### Desfazer / refazer

Desfazer é do próprio Compose, não uma lista de snapshots feita à mão.
`TextFieldState` carrega um `UndoState` (`canUndo`, `canRedo`, `undo()`,
`redo()`, `clearHistory()`), então toda edição é registrada em um só lugar —
entrada digitada, substituir tudo, tudo isso.

O histórico é limpo sempre que um documento diferente é carregado. Sem isso,
`Ctrl+Z` logo após abrir um arquivo caminharia para trás no arquivo anterior.

### Arquivos recentes

Os últimos dez arquivos abertos ou criados vivem no DataStore como um array
JSON; `RecentFile` é um URI, um nome de exibição e um timestamp. Uma lista
que sempre é lida e escrita inteira não justifica um banco de dados.

Dois detalhes fazem funcionar de verdade:

- **Grants persistentes.** `PersistableDocumentContracts` reimplementa
  `OpenDocument` / `CreateDocument` com `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`
  adicionado. Os contratos padrão não pedem isso, e sem isso o grant morre
  com a Activity — reabrir um arquivo da lista falharia dias depois.
- **Poda.** Ao abrir a gaveta ou mostrar a tela inicial, cada entrada é
  verificada se ainda é legível e as que não são são removidas; uma abertura
  falha remove a entrada também. Uma lista de recentes que oferece arquivos
  deletados é pior que nenhuma lista.

### Busca e substituição

Buscar/substituir é literal — sem regex — e vive em `SearchReplace`, que é
livre de tipos Android e Compose para poder ser testado unitariamente.
Correspondências são não-sobrepostas e consumidas da esquerda para a direita,
então uma substituição que contenha o termo buscado não entra em cascata nem
loop infinito.

Substituir-tudo é aplicado via `TextFieldState.edit` em vez de atribuir novo
texto, então a operação inteira cai no histórico de desfazer como um passo
único e marca o documento sujo como qualquer outra edição.

### Testes

```bash
./gradlew testDebugUnitTest
```

Testes de JVM cobrem a lógica pura, livre de tipos Android:

- `SearchReplaceTest` — busca/substituição, incluindo casos de borda de
  não-terminação.
- `DocumentCodecTest` — detecção de BOM e as regras de decodificação.
- `DocumentWriterTest` — a confirmação por leitura de volta.

### Build

Requer **JDK 21** e Android SDK com **platform 37.2**, **build-tools 36.0.0** e
**platform-tools**:

```bash
sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

No Codespaces nada disso precisa ser instalado à mão: o dev container provisiona
o JDK 21 e o SDK automaticamente (ver
[docs/wiki/Desenvolvimento.md](docs/wiki/Desenvolvimento.md)). Fora dele, defina
`ANDROID_HOME` (ou `sdk.dir` em `local.properties`) e rode:

```bash
./gradlew assembleDebug
```

O APK cai em `app/build/outputs/apk/debug/`.

### Release e assinatura

`bundleRelease` gera o artefato de upload para a Play:

```bash
./gradlew bundleRelease     # -> app/build/outputs/bundle/release/app-release.aab
```

Detalhes de assinatura vêm de `keystore.properties` na raiz do repositório,
que é git-ignorado. Copie `keystore.properties.example` e preencha; o
exemplo também tem o comando `keytool` para gerar a chave de upload.

O arquivo é opcional: sem ele o build ainda **sucede** e produz um AAB
**não-assinado**, útil para validar o pipeline de release mas rejeitado pelo
Play Console. Guarde o keystore e as senhas onde não vai perdê-los — perdê-los
significa nunca mais conseguir atualizar este app.

### Idioma

O idioma da interface é escolhido dentro do app — Português (Brasil), Español,
English ou seguir o sistema — e não depende do idioma do aparelho. `AppLanguage`
guarda a escolha em `SharedPreferences` (`LanguageRepository`), e `MainActivity`
a aplica em `attachBaseContext`, antes de os recursos da Activity existirem. É por
isso que aplicar o idioma só em Compose não funcionaria, e por isso trocar de
idioma **recria a Activity**: a escolha só é lida no próximo `attachBaseContext`.
`Locale.setDefault` também é ajustado, para que datas relativas sigam a mesma
escolha.

O bundle de release desliga o split de idioma (`bundle.language.enableSplit =
false`). Sem isso a Play entregaria apenas o idioma do aparelho, e quem
escolhesse espanhol num telefone em português cairia no inglês.

### Localização

`res/values/` é **inglês** e é a base; `-pt` e `-es` sobrescrevem. Adicione
novas strings nas três. Plurais usam `<plurals>`, e tanto português quanto
espanhol exigem a quantidade `many` junto com `one`/`other` — o lint sinaliza
locale traduzido que omitir. Qual das três pastas é usada não vem do aparelho, e
sim da escolha feita dentro do app (ver [Idioma](#idioma)).

### Estilo

- Helpers de contagem (`countWords`, `countLines`) são funções top-level
  file-private, single-pass e sem alocação porque rodam a cada tecla.
- Prefira `LocalResources.current` a `LocalContext.getString(...)` dentro de
  composables — só o primeiro invalida em mudança de configuração, e o lint
  falha o build (`abortOnError = true`) se usar o segundo.

### Limitações conhecidas

- Documentos maiores que 100.000 caracteres não são espelhados no saved
  instance state, porque o `Bundle` do Android tem limite ~1 MB e excedê-lo
  crasheia no lado do save. Rotação não é afetada; só morte do processo perde
  a cópia de trabalho de um arquivo muito grande. A solução é despejar a cópia
  de trabalho em um arquivo de cache.
- O buffer do editor é um `TextFieldState`, mas toda mudança ainda é espelhada
  no ViewModel para que contadores e a flag dirty fiquem vivos. Esse
  `toString()` por tecla é o custo remanescente em documentos multi-megabyte.
- Busca é literal, com sensibilidade a maiúsculas/minúsculas opcional, contada
  no documento inteiro. Não há suporte a regex nem navegação próximo/anterior,
  e correspondências não são destacadas no texto.

### Licença

[MIT](LICENSE) — use, modifique e redistribua, inclusive em produto fechado,
mantendo o aviso de copyright.

O nome **OpenTxt** e o ícone do app não estão cobertos pela licença: são a
identidade do produto e não devem ser usados para identificar uma versão
modificada.

---

## English

A small, offline, no-nonsense text editor for Android. Opens `.txt` and other
plain-text files straight from wherever they live, using the Storage Access
Framework — no storage permissions, no import step, no copy left behind in app
storage.

Project site: <https://lucasmm96.github.io/opentxt/en/> ·
Documentation: [wiki](https://github.com/lucasmm96/opentxt/wiki/en-Home) ·
Play Store: [OpenTxt](https://play.google.com/store/apps/details?id=io.github.lucasmm96.opentxt&hl=en)

### Stack

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM — `ViewModel` + `StateFlow`, no DI framework |
| Persistence | DataStore Preferences (theme, recents, tour, first launch) + `SharedPreferences` (language) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |
| AGP / Gradle / Kotlin | 9.5.3 / 9.9.3 / 2.3.21 |

### Features

**Editing**
- Full-screen monospaced editor
- Undo / redo, with `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y` shortcuts on a physical keyboard
- Find and replace — literal matching, live counter, optional case sensitivity
- Live word, character and line counts in the footer
- Theme: light, dark or follow the system — persisted across launches

**Files**
- New / Open / Save / Save as, all through SAF (`OpenDocument`, `CreateDocument`)
- Recent files — the last ten, on the start screen and in a drawer in the editor, each with a relative timestamp
- Accepts `ACTION_VIEW` / `ACTION_EDIT` for `content://` text files from other apps
- Unsaved-changes guard on new, open, recents, back and incoming files
- Editor contents survive rotation and process death

**Screens**
- Start screen, with New document, Open file and the list of recents
- Settings — theme, language, the tour, what's new, the privacy policy and the installed version
- First-run tour, seven pages, revisitable at any time under "How to use"
- Built-in release notes, with the history of 0.3.0, 0.2.0 and 0.1.0 and the badge of the installed version
- Built-in privacy policy, read from the app's own resources — no network

**Language**
- Picker inside the app: Portuguese (Brazil), Español, English or follow the system, independent of the device language
- Relative dates and the other locale formatting follow that same choice, not the device's

**Ads**
- Served by Google AdMob — see the privacy policy for what that involves
- A full-screen ad when the app opens, skipped on the very first launch and closable right away from the second one on
- A small banner at the bottom, absent only from the first-run tour and the privacy screen

### Project layout

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt                     # entry point, language, window setup, incoming intents
├── data/
│   ├── AppDataStore.kt                 # the single DataStore instance
│   ├── LanguageRepository.kt           # interface language, in SharedPreferences
│   ├── OnboardingRepository.kt         # whether the first-run tour has been seen
│   ├── RecentFilesRepository.kt        # recent files, encoded as JSON
│   └── ThemeRepository.kt              # theme preference
├── model/
│   ├── AppLanguage.kt                  # SYSTEM / PT_BR / ES / EN
│   ├── RecentFile.kt                   # uri + name + last access
│   └── ThemeMode.kt                    # LIGHT / DARK / SYSTEM
└── ui/
    ├── OpentxtApp.kt                   # the screen stack, with no navigation library
    ├── Screen.kt                       # the screens the stack can hold
    ├── EditorScreen.kt                 # app bar, editor, drawer, sheet, dialogs
    ├── EditorViewModel.kt              # EditorState + SAF reads/writes
    ├── DocumentCodec.kt                # decoding/encoding and BOM detection
    ├── DocumentWriter.kt               # write + confirmation by reading back
    ├── IncomingFile.kt                 # file sent by another app
    ├── PersistableDocumentContracts.kt # SAF contracts that request persistent grants
    ├── RecentFilesDrawer.kt            # the drawer's contents
    ├── RecentFileRow.kt                # one row of the recents list
    ├── SearchReplace.kt                # pure find/replace logic
    ├── SearchReplaceSheet.kt           # bottom sheet UI
    ├── changelog/                      # built-in release notes
    ├── privacy/                        # built-in privacy policy
    ├── settings/                       # settings screen
    ├── start/                          # start screen
    ├── tutorial/                       # first-run tour
    └── theme/                          # Colors, Typography, Theme
```

### Screens and navigation

There are six screens — start, editor, settings, privacy, what's new and tour —
and **no navigation library**. `OpentxtApp` keeps a simple list of `Screen` in
which pushing adds and going back pops; the stack is saved by the screens' keys,
so it survives process death. When only one screen is left, the `BackHandler`
turns itself off and the system closes the Activity — that is what makes back
leave the start screen and close an editor opened straight from another app.

The start screen gathers New document, Open file and the list of recents, and is
always shown with an empty buffer: leaving the editor closes the document before
going back, so none of those actions needs the unsaved-changes warning.

A file pushed by another app opens the editor on top of whatever is on screen.
The first-run tour is only pushed when the stack is **only** on the start screen
— opening a file from outside is not the moment to interrupt with a
presentation.

### How files are read and written

Documents are never copied into the app. The SAF `Uri` is the single source of
truth and every operation goes through the `ContentResolver`:

- read — `contentResolver.openInputStream(uri)`
- write — `contentResolver.openOutputStream(uri, "wt")`

The `"wt"` mode matters: it truncates, so saving a shorter document does not
leave the tail of the previous content behind.

SAF offers no atomic replacement, so the write is checked rather than assumed:
`DocumentWriter` reads the file back and compares it byte by byte, so that a
provider that fills the disk mid-write shows up as a failure instead of a
success.

Read and write permissions are granted by the system picker for the specific
file the user chose. The app **declares no** dangerous permission — no
`READ_EXTERNAL_STORAGE`, no `WRITE_EXTERNAL_STORAGE`.

### Undo / redo

Undo belongs to Compose itself, not to a hand-rolled list of snapshots.
`TextFieldState` carries an `UndoState` (`canUndo`, `canRedo`, `undo()`,
`redo()`, `clearHistory()`), so every edit is recorded in one place — typed
input, replace all, all of it.

The history is cleared whenever a different document is loaded. Without that,
`Ctrl+Z` right after opening a file would walk backwards into the previous file.

### Recent files

The last ten files opened or created live in DataStore as a JSON array;
`RecentFile` is a URI, a display name and a timestamp. A list that is always
read and written whole does not justify a database.

Two details make it work for real:

- **Persistent grants.** `PersistableDocumentContracts` re-implements
  `OpenDocument` / `CreateDocument` with `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`
  added. The stock contracts do not ask for it, and without it the grant dies
  with the Activity — reopening a file from the list would fail days later.
- **Pruning.** When the drawer is opened or the start screen is shown, each
  entry is checked for still being readable and the ones that are not are
  removed; a failed open removes the entry too. A recents list that offers
  deleted files is worse than no list at all.

### Find and replace

Find/replace is literal — no regex — and lives in `SearchReplace`, which is
free of Android and Compose types so that it can be unit tested. Matches are
non-overlapping and consumed left to right, so a replacement that contains the
search term neither cascades nor loops forever.

Replace-all is applied through `TextFieldState.edit` instead of assigning new
text, so the whole operation lands in the undo history as a single step and
marks the document dirty like any other edit.

### Tests

```bash
./gradlew testDebugUnitTest
```

JVM tests cover the pure logic, free of Android types:

- `SearchReplaceTest` — find/replace, including the non-termination edge cases.
- `DocumentCodecTest` — BOM detection and the decoding rules.
- `DocumentWriterTest` — the confirmation by reading back.

### Build

Requires **JDK 21** and an Android SDK with **platform 37.2**,
**build-tools 36.0.0** and **platform-tools**:

```bash
sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

In Codespaces none of that has to be installed by hand: the dev container
provisions JDK 21 and the SDK automatically (see
[docs/wiki/en-Desenvolvimento.md](docs/wiki/en-Desenvolvimento.md)). Outside it,
set `ANDROID_HOME` (or `sdk.dir` in `local.properties`) and run:

```bash
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`.

### Release and signing

`bundleRelease` produces the upload artifact for Play:

```bash
./gradlew bundleRelease     # -> app/build/outputs/bundle/release/app-release.aab
```

Signing details come from `keystore.properties` at the repository root, which is
git-ignored. Copy `keystore.properties.example` and fill it in; the example also
has the `keytool` command to generate the upload key.

The file is optional: without it the build still **succeeds** and produces an
**unsigned** AAB, useful for validating the release pipeline but rejected by the
Play Console. Keep the keystore and the passwords somewhere you will not lose
them — losing them means never being able to update this app again.

### Language

The interface language is chosen inside the app — Portuguese (Brazil), Español,
English or follow the system — and does not depend on the device language.
`AppLanguage` stores the choice in `SharedPreferences` (`LanguageRepository`),
and `MainActivity` applies it in `attachBaseContext`, before the Activity's
resources exist. That is why applying the language in Compose alone would not
work, and why changing the language **recreates the Activity**: the choice is
only read on the next `attachBaseContext`. `Locale.setDefault` is adjusted too,
so that relative dates follow the same choice.

The release bundle turns off language splitting (`bundle.language.enableSplit =
false`). Without that, Play would deliver only the device language, and anyone
who chose Spanish on a Portuguese phone would fall back to English.

### Localisation

`res/values/` is **English** and is the base; `-pt` and `-es` override it. Add
new strings to all three. Plurals use `<plurals>`, and both Portuguese and
Spanish require the `many` quantity alongside `one`/`other` — lint flags a
translated locale that omits it. Which of the three folders is used does not
come from the device, but from the choice made inside the app (see
[Language](#language)).

### Style

- Counting helpers (`countWords`, `countLines`) are file-private top-level
  functions, single-pass and allocation-free because they run on every keystroke.
- Prefer `LocalResources.current` over `LocalContext.getString(...)` inside
  composables — only the former invalidates on a configuration change, and lint
  fails the build (`abortOnError = true`) if you use the latter.

### Known limitations

- Documents larger than 100,000 characters are not mirrored in the saved
  instance state, because Android's `Bundle` is capped near 1 MB and exceeding
  it crashes on the save side. Rotation is not affected; only process death
  loses the working copy of a very large file. The fix is to dump the working
  copy into a cache file.
- The editor buffer is a `TextFieldState`, but every change is still mirrored in
  the ViewModel so that the counters and the dirty flag stay live. That
  `toString()` per keystroke is the remaining cost on multi-megabyte documents.
- Search is literal, with optional case sensitivity, counted over the whole
  document. There is no regex support and no next/previous navigation, and
  matches are not highlighted in the text.

### Licence

[MIT](LICENSE) — use, modify and redistribute, including in a closed product,
keeping the copyright notice.

The **OpenTxt** name and the app icon are not covered by the licence: they are
the product's identity and must not be used to identify a modified version.

---

## Español

Un editor de texto pequeño, sin conexión y sin complicaciones para Android. Abre
`.txt` y otros archivos de texto plano directamente desde donde estén, usando el
Storage Access Framework — sin permisos de almacenamiento, sin paso de importación, sin copia que
quede en el almacenamiento de la app.

Sitio del proyecto: <https://lucasmm96.github.io/opentxt/es/> ·
Documentación: [wiki](https://github.com/lucasmm96/opentxt/wiki/es-Home) ·
Play Store: [OpenTxt](https://play.google.com/store/apps/details?id=io.github.lucasmm96.opentxt&hl=es)

### Stack

| | |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arquitectura | MVVM — `ViewModel` + `StateFlow`, sin framework de DI |
| Persistencia | DataStore Preferences (tema, recientes, tutorial, primera apertura) + `SharedPreferences` (idioma) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |
| AGP / Gradle / Kotlin | 9.5.3 / 9.9.3 / 2.3.21 |

### Funciones

**Edición**
- Editor monoespaciado a pantalla completa
- Deshacer / rehacer, con atajos `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y` en teclado físico
- Buscar y reemplazar — coincidencia literal, contador en tiempo real, distinción de mayúsculas y minúsculas opcional
- Recuento en vivo de palabras, caracteres y líneas en la barra de estado
- Tema: claro, oscuro o seguir el sistema — persistido entre lanzamientos

**Archivos**
- Nuevo / Abrir / Guardar / Guardar como, todo vía SAF (`OpenDocument`, `CreateDocument`)
- Archivos recientes — los últimos diez, en la pantalla inicial y en un cajón del editor, cada uno con marca de tiempo relativa
- Acepta `ACTION_VIEW` / `ACTION_EDIT` para archivos `content://` de texto de otras apps
- Protección contra cambios sin guardar al crear uno nuevo, al abrir, en recientes, al volver atrás y con archivos recibidos
- El contenido del editor sobrevive a la rotación y a la muerte del proceso

**Pantallas**
- Pantalla inicial, con Nuevo documento, Abrir archivo y la lista de recientes
- Ajustes — tema, idioma, el tutorial, las novedades, la política de privacidad y la versión instalada
- Tutorial de primer uso, de siete páginas, que se puede volver a ver en cualquier momento en «Cómo usar»
- Novedades integradas, con el historial de 0.3.0, 0.2.0 y 0.1.0 y el sello de la versión instalada
- Política de privacidad integrada, leída de los propios recursos — sin red

**Idioma**
- Selector dentro de la app: Português (Brasil), Español, English o seguir el sistema, independiente del idioma del dispositivo
- Las fechas relativas y los demás formatos de locale siguen esa misma elección, no la del dispositivo

**Anuncios**
- Servidos por Google AdMob — véase la política de privacidad para lo que eso implica
- Un anuncio a pantalla completa al abrir la app, que se omite en la primerísima apertura y se puede cerrar de inmediato a partir de la segunda
- Un banner discreto en la parte inferior, ausente solo en el tutorial de primer uso y en la pantalla de privacidad

### Estructura del proyecto

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt                     # punto de entrada, idioma, configuración de la ventana, intents recibidos
├── data/
│   ├── AppDataStore.kt                 # la única instancia del DataStore
│   ├── LanguageRepository.kt           # idioma de la interfaz, en SharedPreferences
│   ├── OnboardingRepository.kt         # si el tutorial de primer uso ya se ha visto
│   ├── RecentFilesRepository.kt        # archivos recientes, codificados en JSON
│   └── ThemeRepository.kt              # preferencia de tema
├── model/
│   ├── AppLanguage.kt                  # SYSTEM / PT_BR / ES / EN
│   ├── RecentFile.kt                   # uri + nombre + último acceso
│   └── ThemeMode.kt                    # LIGHT / DARK / SYSTEM
└── ui/
    ├── OpentxtApp.kt                   # la pila de pantallas, sin biblioteca de navegación
    ├── Screen.kt                       # las pantallas que la pila puede contener
    ├── EditorScreen.kt                 # barra superior, editor, cajón, hoja inferior, diálogos
    ├── EditorViewModel.kt              # EditorState + lecturas/escrituras SAF
    ├── DocumentCodec.kt                # decodificación/codificación y detección de BOM
    ├── DocumentWriter.kt               # escritura + confirmación por relectura
    ├── IncomingFile.kt                 # archivo enviado por otra app
    ├── PersistableDocumentContracts.kt # contratos SAF que piden concesiones persistentes
    ├── RecentFilesDrawer.kt            # contenido del cajón
    ├── RecentFileRow.kt                # una fila de la lista de recientes
    ├── SearchReplace.kt                # lógica pura de búsqueda/reemplazo
    ├── SearchReplaceSheet.kt           # UI de la hoja inferior
    ├── changelog/                      # novedades integradas
    ├── privacy/                        # política de privacidad integrada
    ├── settings/                       # pantalla de ajustes
    ├── start/                          # pantalla inicial
    ├── tutorial/                       # tutorial de primer uso
    └── theme/                          # Colores, Tipografía, Tema
```

### Pantallas y navegación

Son seis pantallas — inicial, editor, ajustes, privacidad, novedades y tutorial
— y **ninguna biblioteca de navegación**. `OpentxtApp` mantiene una lista simple de
`Screen` en la que avanzar añade y volver desapila; la pila se guarda por las
claves de las pantallas, así que sobrevive a la muerte del proceso. Cuando solo
queda una pantalla, el `BackHandler` se apaga y el sistema cierra la Activity —
eso es lo que hace que volver salga de la pantalla inicial y cierre un editor
abierto directamente desde otra app.

La pantalla inicial concentra Nuevo documento, Abrir archivo y la lista de
recientes, y siempre se muestra con el búfer vacío: salir del editor cierra el
documento antes de volver, así que ninguna de esas acciones necesita el aviso de
cambios sin guardar.

Un archivo empujado por otra app abre el editor por encima de lo que haya en
pantalla. El tutorial de primer uso solo se empuja cuando la pila está **solo**
en la pantalla inicial — abrir un archivo de fuera no es el momento de
interrumpir con una presentación.

### Cómo se leen y escriben los archivos

Los documentos nunca se copian dentro de la app. El `Uri` del SAF es la única
fuente de la verdad y toda operación pasa por el `ContentResolver`:

- lectura — `contentResolver.openInputStream(uri)`
- escritura — `contentResolver.openOutputStream(uri, "wt")`

El modo `"wt"` importa: trunca, así que guardar un documento más corto no deja
la cola del contenido anterior atrás.

El SAF no ofrece sustitución atómica, así que la escritura se comprueba en lugar
de darse por hecha: `DocumentWriter` relee el archivo y lo compara byte a byte,
para que un proveedor que llene el disco a mitad de la escritura aparezca como
fallo en lugar de como éxito.

Los permisos de lectura y escritura los concede el selector del sistema para el
archivo concreto que el usuario eligió. La app **no declara ningún** permiso
peligroso — sin `READ_EXTERNAL_STORAGE`, sin `WRITE_EXTERNAL_STORAGE`.

### Deshacer / rehacer

Deshacer es del propio Compose, no una lista de instantáneas hecha a mano.
`TextFieldState` lleva un `UndoState` (`canUndo`, `canRedo`, `undo()`,
`redo()`, `clearHistory()`), así que toda edición queda registrada en un solo
sitio — texto tecleado, reemplazar todo, todo eso.

El historial se limpia cada vez que se carga un documento distinto. Sin eso,
`Ctrl+Z` justo después de abrir un archivo caminaría hacia atrás en el archivo
anterior.

### Archivos recientes

Los últimos diez archivos abiertos o creados viven en el DataStore como un array
JSON; `RecentFile` es un URI, un nombre de presentación y una marca de tiempo.
Una lista que siempre se lee y se escribe entera no justifica una base de datos.

Dos detalles hacen que funcione de verdad:

- **Concesiones persistentes.** `PersistableDocumentContracts` reimplementa
  `OpenDocument` / `CreateDocument` con `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`
  añadido. Los contratos estándar no lo piden, y sin eso la concesión muere con
  la Activity — reabrir un archivo de la lista fallaría días después.
- **Poda.** Al abrir el cajón o mostrar la pantalla inicial, se comprueba si cada
  entrada aún se puede leer y se eliminan las que no; una apertura fallida también
  elimina la entrada. Una lista de recientes que ofrece archivos borrados es peor
  que ninguna lista.

### Buscar y reemplazar

Buscar/reemplazar es literal — sin regex — y vive en `SearchReplace`, que está
libre de tipos de Android y de Compose para poder probarse con pruebas
unitarias. Las coincidencias no se solapan y se consumen de izquierda a derecha,
así que un reemplazo que contenga el término buscado no entra en cascada ni en
bucle infinito.

Reemplazar todo se aplica vía `TextFieldState.edit` en lugar de asignar un texto
nuevo, así que la operación entera cae en el historial de deshacer como un solo
paso y marca el documento como sucio igual que cualquier otra edición.

### Pruebas

```bash
./gradlew testDebugUnitTest
```

Las pruebas de JVM cubren la lógica pura, libre de tipos de Android:

- `SearchReplaceTest` — búsqueda/reemplazo, incluidos los casos límite de no
  terminación.
- `DocumentCodecTest` — detección de BOM y las reglas de decodificación.
- `DocumentWriterTest` — la confirmación por relectura.

### Build

Requiere **JDK 21** y el Android SDK con **platform 37.2**,
**build-tools 36.0.0** y **platform-tools**:

```bash
sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

En Codespaces no hace falta instalar nada de eso a mano: el dev container
aprovisiona el JDK 21 y el SDK automáticamente (ver
[docs/wiki/es-Desenvolvimento.md](docs/wiki/es-Desenvolvimento.md)). Fuera de él,
define `ANDROID_HOME` (o `sdk.dir` en `local.properties`) y ejecuta:

```bash
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`.

### Release y firma

`bundleRelease` genera el artefacto de subida para Play:

```bash
./gradlew bundleRelease     # -> app/build/outputs/bundle/release/app-release.aab
```

Los detalles de firma vienen de `keystore.properties` en la raíz del repositorio,
que está git-ignorado. Copia `keystore.properties.example` y rellénalo; el
ejemplo también trae el comando `keytool` para generar la clave de subida.

El archivo es opcional: sin él, el build **sigue teniendo éxito** y produce un
AAB **sin firmar**, útil para validar el pipeline de release pero rechazado por
Play Console. Guarda el keystore y las contraseñas donde no vayas a perderlos —
perderlos significa no poder volver a actualizar esta app nunca más.

### Idioma

El idioma de la interfaz se elige dentro de la app — Português (Brasil),
Español, English o seguir el sistema — y no depende del idioma del dispositivo.
`AppLanguage` guarda la elección en `SharedPreferences` (`LanguageRepository`), y
`MainActivity` la aplica en `attachBaseContext`, antes de que existan los
recursos de la Activity. Es por eso que aplicar el idioma solo en Compose no
funcionaría, y por eso cambiar de idioma **recrea la Activity**: la elección solo
se lee en el siguiente `attachBaseContext`. También se ajusta
`Locale.setDefault`, para que las fechas relativas sigan la misma elección.

El bundle de release desactiva el split de idioma (`bundle.language.enableSplit =
false`). Sin eso, Play entregaría solo el idioma del dispositivo, y quien
eligiera español en un teléfono en portugués caería en inglés.

### Localización

`res/values/` es **inglés** y es la base; `-pt` y `-es` la sobrescriben. Añade
las nuevas cadenas en las tres. Los plurales usan `<plurals>`, y tanto el
portugués como el español exigen la cantidad `many` junto con `one`/`other` — el
lint señala la locale traducida que la omita. Cuál de las tres carpetas se usa no
viene del dispositivo, sino de la elección hecha dentro de la app (ver
[Idioma](#idioma-1)).

### Estilo

- Los helpers de recuento (`countWords`, `countLines`) son funciones top-level
  file-private, de una sola pasada y sin asignaciones porque se ejecutan a cada
  tecla.
- Prefiere `LocalResources.current` a `LocalContext.getString(...)` dentro de
  composables — solo el primero se invalida en un cambio de configuración, y el
  lint falla el build (`abortOnError = true`) si usas el segundo.

### Limitaciones conocidas

- Los documentos de más de 100.000 caracteres no se reflejan en el saved
  instance state, porque el `Bundle` de Android tiene un límite de ~1 MB y
  superarlo provoca un fallo en el lado del guardado. La rotación no se ve
  afectada; solo la muerte del proceso pierde la copia de trabajo de un archivo
  muy grande. La solución es volcar la copia de trabajo en un archivo de caché.
- El búfer del editor es un `TextFieldState`, pero todo cambio sigue reflejándose
  en el ViewModel para que los contadores y el indicador de cambios sin guardar
  estén vivos. Ese `toString()` por tecla es el coste que queda en documentos de
  varios megabytes.
- La búsqueda es literal, con distinción de mayúsculas y minúsculas opcional,
  contada en el documento entero. No hay soporte de regex ni navegación
  siguiente/anterior, y las coincidencias no se resaltan en el texto.

### Licencia

[MIT](LICENSE) — úsala, modifícala y redistribúyela, incluso en un producto
cerrado, manteniendo el aviso de copyright.

El nombre **OpenTxt** y el icono de la app no están cubiertos por la licencia:
son la identidad del producto y no deben usarse para identificar una versión
modificada.
