# Componentes e Responsabilidades

## Camada de dados

| Classe | Responsabilidade |
|---|---|
| `AppDataStore` | Declara o único `DataStore<Preferences>` para todo o processo (`name = "settings"`). Deve ser a única instância — criar um segundo delegate para o mesmo nome lança exceção. |
| `ThemeRepository` | Lê/grava a preferência de tema (`theme_mode`) no DataStore. Trata `IOException` (dados corrompidos → padrão). |
| `RecentFilesRepository` | Lê/grava a lista de recentes (JSON) no DataStore. Move item para a frente, dedup por URI, limita a 10, remoção individual/por conjunto. |
| `RecentFile` | DTO: `uri`, `name`, `lastOpened`. |
| `ThemeMode` | Enum: `LIGHT` / `DARK` / `SYSTEM` com `storageValue` para persistência. |

## Camada de UI

| Classe | Responsabilidade |
|---|---|
| `EditorScreen` | Tela principal. Possui os `rememberLauncherForActivityResult` (SAF), `BackHandler`, drawer, painel de busca, diálogo de unsaved changes, Snackbar. Decide quando mostrar o diálogo baseado em `isDirty`. |
| `EditorViewModel` | Owns `EditorState`, lida com leitura/escrita de documentos, recentes, tema. Não tem referência à Activity. |
| `EditorSurface` | Componente visual do editor (BasicTextField + placeholder). |
| `EditorStatusBar` | Barra inferior com contadores (palavras, caracteres, linhas). |
| `RecentFilesDrawer` | Painel lateral com lista de recentes, pruning quando abre. |
| `SearchReplaceSheet` | Bottom sheet de busca e substituição. |
| `UnsavedChangesDialog` | Alerta de alterações não salvas (Salvar / Descartar / Cancelar). |
| `EditorActions` | DTO de callbacks para a toolbar (undo/redo/save/new/open/search/theme/privacy). |
| `PendingAction` | Sealed interface: NovaDocumento, AbrirDocumento, Sair, AbrirEntrante. Usada na fila de ação bloqueada. |

## Camada de modelo / I/O

| Classe | Responsabilidade |
|---|---|
| `EditorState` | Estado imutável do editor. `documentId` marca substituições em massa. `encoding` marca se o documento pode ser sobrescrito. |
| `UiEvent` | Sealed: `Message`, `DocumentSaved`, `SaveFailed`. Canal one-shot. |
| `IncomingFile` | URI + token incremental para arquivos recebidos de outras apps. |
| `DocumentEncoding` | Enum com charset + BOM: UTF-8, UTF-8_BOM, UTF-16_LE, UTF-16_BE. |
| `DocumentRead` | Sealed: `Supported`, `UnknownEncoding`, `TooLarge`. |
| `DocumentCodec` | Leitura/escrita de bytes → texto, detecção de BOM, mapeamento Windows-1252 para legados. |
| `DocumentWriter` | Escreve bytes e confirma lendo de volta (contentEquals). Tratamento de falha de escrita truncada/parcial. |
| `SearchReplace` | Busca/substituição literal, sem regex. Não-overlapping, não-cascading. |
| `PersistableDocumentContracts` | Contratos SAF customizados com `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` para recentes. |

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
| `MainActivity` | Ponto de entrada. `singleTask`. Cria `incomingFile: MutableStateFlow`. `onNewIntent` recebe arquivos de outras apps. |
| `Intent.toIncomingFile()` | Extrai URI de intents `ACTION_VIEW`/`ACTION_EDIT` com token incremental. |
