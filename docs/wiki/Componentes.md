[[Português|Componentes]] · [[English|en-Componentes]] · [[Español|es-Componentes]]

# Componentes e Responsabilidades

## Camada de dados

| Classe | Responsabilidade |
|---|---|
| `AppDataStore` | Declara o único `DataStore<Preferences>` para todo o processo (`name = "settings"`). Deve ser a única instância — criar um segundo delegate para o mesmo nome lança exceção. |
| `ThemeRepository` | Lê/grava a preferência de tema (`theme_mode`) no DataStore. Trata `IOException` (dados corrompidos → padrão). |
| `RecentFilesRepository` | Lê/grava a lista de recentes (JSON) no DataStore. Move item para a frente, dedup por URI, limita a 10, remoção individual/por conjunto. |
| `OnboardingRepository` | Lê/grava `has_seen_tutorial` no DataStore. `markTutorialSeen()` é a única escrita. |
| `LanguageRepository` | Lê/grava o idioma da interface. É a única preferência em `SharedPreferences` (`name = "language"`, chave `app_language`) e não em DataStore, porque precisa ser lida **sincronamente** em `attachBaseContext`. |

## Camada de modelo / I/O

| Classe | Responsabilidade |
|---|---|
| `EditorState` | Estado imutável do editor. `documentId` marca substituições em massa. `encoding` marca se o documento pode ser sobrescrito. `appLanguage` é a cópia que a tela de configurações marca; `hasSeenTutorial` fica `null` até o valor gravado carregar. |
| `UiEvent` | Sealed: `Message`, `DocumentSaved`, `SaveFailed`. Canal one-shot. |
| `IncomingFile` | URI + token incremental para arquivos recebidos de outras apps. |
| `RecentFile` | DTO: `uri`, `name`, `lastOpened`. |
| `ThemeMode` | Enum: `LIGHT` / `DARK` / `SYSTEM` com `storageValue` para persistência. |
| `AppLanguage` | Enum: `SYSTEM` / `PT_BR` / `ES` / `EN` com `storageValue` para persistência e `languageTag` BCP-47 para `Configuration.setLocale`. `SYSTEM` não tem tag. |
| `DocumentEncoding` | Enum com charset + BOM: UTF-8, UTF-8_BOM, UTF-16_LE, UTF-16_BE. |
| `DocumentRead` | Sealed: `Supported`, `UnknownEncoding`, `TooLarge`. |
| `DocumentCodec` | Leitura/escrita de bytes → texto, detecção de BOM, mapeamento Windows-1252 para legados. Livre de tipos Android, para poder ser testado. |
| `DocumentWriter` | Escreve bytes e confirma lendo de volta (`contentEquals`). Uma releitura impossível conta como sucesso; só uma releitura que diverge conta como falha. |
| `SearchReplace` | Busca/substituição literal, sem regex. Não-overlapping, não-cascading. |
| `PersistableDocumentContracts` | Contratos SAF customizados com `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` para recentes. |

## Camada de UI

| Classe | Responsabilidade |
|---|---|
| `OpentxtApp` | Dono da pilha de telas (`List<Screen>` salva pelas keys) e da única regra de voltar. Escolhe a tela inicial a partir do estado restaurado e empilha o tutorial uma vez, quando o valor gravado diz que ele ainda não foi visto. |
| `Screen` | Sealed interface das telas (`Start`, `Editor`, `Settings`, `Privacy`, `Changelog`, `Tutorial`), cada uma com uma `key` estável e `fromKey` para remontar a pilha após morte do processo. |
| `StartScreen` | Tela inicial: novo documento, abrir arquivo, lista de recentes e acesso às configurações. Só é mostrada com o documento vazio. |
| `EditorScreen` | Tela do editor. Possui os `rememberLauncherForActivityResult` (SAF), `BackHandler` de fechar documento, drawer de recentes, painel de busca, diálogo de unsaved changes, Snackbar. Decide quando mostrar o diálogo baseado em `isDirty`. |
| `EditorViewModel` | Owns `EditorState`, lida com leitura/escrita de documentos, recentes, tema, idioma e onboarding. Não tem referência à Activity. |
| `SettingsScreen` | Tema, idioma, tutorial, política de privacidade, changelog e a versão instalada. Trocar o idioma chama `setAppLanguage` e recria a Activity. |
| `TutorialScreen` | Tour de primeira execução: um `HorizontalPager` com uma página por recurso, indicador de página e um botão que avança e, na última, fecha. Pular, terminar e voltar dão no mesmo `onDone`. |
| `ChangelogScreen` | Notas de versão de `APP_VERSION_HISTORY`, mais recentes primeiro, marcando a entrada que casa com a versão instalada. |
| `PrivacyScreen` | Política de privacidade renderizada dos próprios recursos do app (lê no idioma escolhido e sem rede), com link para a versão publicada. |
| `EditorSurface` | Componente visual do editor (BasicTextField + placeholder). |
| `EditorStatusBar` | Barra inferior com contadores (palavras, caracteres, linhas). |
| `RecentFilesDrawer` | Conteúdo do painel lateral de recentes; o drawer em si mora no `EditorScreen` para ficar acima do Scaffold inteiro. |
| `RecentFileRow` | Linha de um recente: nome, tempo relativo desde a última abertura e botão de remover. Compartilhada pelo drawer e pela tela inicial, que aplicam insets diferentes via `modifier`. |
| `SearchReplaceSheet` | Bottom sheet de busca e substituição, com contagem ao vivo. Devolve a substituição ao chamador, porque a edição precisa passar pelo `TextFieldState`. |
| `UnsavedChangesDialog` | Alerta de alterações não salvas (Salvar / Descartar / Cancelar). |
| `TutorialPage` / `TUTORIAL_PAGES` | Dados do tour: ícone + título + corpo, na ordem em que as páginas aparecem. |
| `AppVersionEntry` / `APP_VERSION_HISTORY` | Dados do changelog: `versionName` (que precisa casar com o do Gradle) + `string-array` de destaques. |
| `EditorActions` | DTO privado de callbacks para a toolbar (undo/redo/save/new/open/recents/search/theme/privacy). |
| `PendingAction` | Sealed privada: `NewDocument`, `OpenDocument`, `Close`, `OpenIncoming(uri)`. Usada na fila de ação bloqueada. |

## Tema (UI)

| Classe | Responsabilidade |
|---|---|
| `OpentxtTheme` | Resolve `ThemeMode` contra o sistema; aplica `MaterialTheme` com light/dark/dynamic colors; atualiza ícones da barra de sistema (light/dark). |
| `LightColors` / `DarkColors` | Esquemas de cores (azul "ink on paper"). |
| `Color.kt` | Constantes de cor para light e dark. |
| `Type.kt` | Tipografia do app + `EditorTextStyle` (monospace). |

## Activity

| Classe | Responsabilidade |
|---|---|
| `MainActivity` | Ponto de entrada. `singleTask`. Aplica o idioma em `attachBaseContext`, cria `incomingFile: MutableStateFlow`, monta `OpentxtTheme` + `OpentxtApp` e passa `onFinish = { finish() }`. `onNewIntent` recebe arquivos de outras apps. |
| `Intent.toIncomingFile()` | Extensão privada da Activity: extrai URI de intents `ACTION_VIEW`/`ACTION_EDIT` com token incremental. |
