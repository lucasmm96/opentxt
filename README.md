# opentxt

Um editor de texto pequeno, offline e sem complicações para Android. Abre `.txt`
e outros arquivos de texto plano diretamente de onde estiverem, usando o
Storage Access Framework — sem permissões, sem etapa de importação, sem cópia
deixada no armazenamento do app.

## Stack

| | |
|---|---|
| Linguagem | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arquitetura | MVVM — `ViewModel` + `StateFlow`, sem framework de DI |
| Persistência | DataStore Preferences (tema + arquivos recentes) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |
| AGP / Gradle / Kotlin | 9.5.3 / 9.9.3 / 2.3.21 |

## Funcionalidades

**Edição**
- Editor full-screen monoespaciado
- Desfazer / refazer, com atalhos `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y` em teclado físico
- Buscar e substituir — correspondência literal, contador em tempo real, sensibilidade a maiúsculas/minúsculas opcional
- Contagem ao vivo de palavras, caracteres e linhas no rodapé
- Tema: claro, escuro ou seguir o sistema — persistido entre lançamentos

**Arquivos**
- Novo / Abrir / Salvar / Salvar como, tudo via SAF (`OpenDocument`, `CreateDocument`)
- Arquivos recentes — os últimos dez, em uma gaveta, cada um com timestamp relativo
- Aceita `ACTION_VIEW` / `ACTION_EDIT` para arquivos `content://` de texto de outros apps
- Proteção contra alterações não salvas em novo, abrir, recentes, voltar e arquivos recebidos
- Conteúdo do editor sobrevive a rotação e morte do processo

## Layout do projeto

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt                     # ponto de entrada, configuração da janela, intents recebidos
├── data/
│   ├── AppDataStore.kt                 # a única instância do DataStore
│   ├── RecentFilesRepository.kt        # arquivos recentes, codificados em JSON
│   └── ThemeRepository.kt              # preferência de tema
├── model/
│   ├── RecentFile.kt                   # uri + nome + último acesso
│   └── ThemeMode.kt                    # LIGHT / DARK / SYSTEM
└── ui/
    ├── EditorScreen.kt                 # app bar, editor, gaveta, sheet, diálogos
    ├── EditorViewModel.kt              # EditorState + leituras/escritas SAF
    ├── IncomingFile.kt                 # arquivo enviado por outro app
    ├── PersistableDocumentContracts.kt # contratos SAF que pedem grants persistentes
    ├── RecentFilesDrawer.kt            # conteúdo da gaveta
    ├── SearchReplace.kt                # lógica pura de busca/substituição
    ├── SearchReplaceSheet.kt           # UI do sheet inferior
    └── theme/                          # Cores, Tipografia, Tema
```

## Como arquivos são lidos e escritos

Documentos nunca são copiados para dentro do app. O `Uri` do SAF é a única
fonte da verdade e toda operação passa pelo `ContentResolver`:

- leitura — `contentResolver.openInputStream(uri)`
- escrita — `contentResolver.openOutputStream(uri, "wt")`

O modo `"wt"` importa: ele trunca, então salvar um documento mais curto não
deixa o tail do conteúdo anterior para trás.

Permissões de leitura e escrita são concedidas pelo seletor do sistema para
o arquivo específico que o usuário escolheu. O app **não declara nenhuma**
permissão perigosa — sem `READ_EXTERNAL_STORAGE`, sem `WRITE_EXTERNAL_STORAGE`.

## Desfazer / refazer

Desfazer é do próprio Compose, não uma lista de snapshots feita à mão.
`TextFieldState` carrega um `UndoState` (`canUndo`, `canRedo`, `undo()`,
`redo()`, `clearHistory()`), então toda edição é registrada em um só lugar —
entrada digitada, substituir tudo, tudo isso.

O histórico é limpo sempre que um documento diferente é carregado. Sem isso,
`Ctrl+Z` logo após abrir um arquivo caminharia para trás no arquivo anterior.

## Arquivos recentes

Os últimos dez arquivos abertos ou criados vivem no DataStore como um array
JSON; `RecentFile` é um URI, um nome de exibição e um timestamp. Uma lista
que sempre é lida e escrita inteira não justifica um banco de dados.

Dois detalhes fazem funcionar de verdade:

- **Grants persistentes.** `PersistableDocumentContracts` reimplementa
  `OpenDocument` / `CreateDocument` com `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`
  adicionado. Os contratos padrão não pedem isso, e sem isso o grant morre
  com a Activity — reabrir um arquivo da lista falharia dias depois.
- **Poda.** Ao abrir a gaveta, cada entrada é verificada se ainda é legível
  e as que não são são removidas; uma abertura falha remove a entrada também.
  Uma lista de recentes que oferece arquivos deletados é pior que nenhuma lista.

## Busca e substituição

Buscar/substituir é literal — sem regex — e vive em `SearchReplace`, que é
livre de tipos Android e Compose para poder ser testado unitariamente.
Correspondências são não-sobrepostas e consumidas da esquerda para a direita,
então uma substituição que contenha o termo buscado não entra em cascata nem
loop infinito.

Substituir-tudo é aplicado via `TextFieldState.edit` em vez de atribuir novo
texto, então a operação inteira cai no histórico de desfazer como um passo
único e marca o documento sujo como qualquer outra edição.

## Testes

```bash
./gradlew testDebugUnitTest
```

Cobre a lógica de busca/substituição, incluindo casos de borda de não-terminação.

## Build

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

## Release e assinatura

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

## Localização

`res/values/` é **inglês** e é a base; `-pt` e `-es` sobrescrevem. Adicione
novas strings nas três. Plurais usam `<plurals>`, e tanto português quanto
espanhol exigem a quantidade `many` junto com `one`/`other` — o lint sinaliza
locale traduzido que omitir.

## Estilo

- Helpers de contagem (`countWords`, `countLines`) são funções top-level
  file-private, single-pass e sem alocação porque rodam a cada tecla.
- Prefira `LocalResources.current` a `LocalContext.getString(...)` dentro de
  composables — só o primeiro invalida em mudança de configuração, e o lint
  falha o build (`abortOnError = true`) se usar o segundo.

## Limitações conhecidas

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

---

**Outros idiomas**: [English](README.en.md) · [Español](README.es.md)