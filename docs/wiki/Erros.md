[[Português|Erros]] · [[English|en-Erros]] · [[Español|es-Erros]]

# Tratamento de Erros e Situações Excepcionais

## Eventos de UI

O ViewModel emite eventos por um `Channel` (não por StateFlow, para não
reemitir a cada recomposição). Os eventos:

| Evento | Quando | UI |
|---|---|---|
| `UiEvent.Message` | Erro ou informação (ex.: "File opened: …", "Unrecognised text encoding…") | Snackbar |
| `UiEvent.DocumentSaved` | Escreveu um documento com sucesso | Executa a ação pendente (ex.: o "save" aguardado) |
| `UiEvent.SaveFailed` | Falhou a escrita | Snackbar "Could not save the file." com ação "Save as" |

## Tratamento específico

### Falha ao abrir

Mensagem: `Could not open the file.` (`error_open_failed`).

Comportamento adicional: se o arquivo estava nos recents, a entrada é removida.

### Arquivo grande demais

Mensagem: `The file is too large to open. The limit is 5 MB.` (`error_file_too_large`).

O arquivo não é removido dos recentes.

### Falha ao salvar (escrita)

Mensagem: `Could not save the file.` (`error_save_failed`).

O `DocumentWriter` confirma o conteúdo lendo de volta. Se a leitura de volta
retornar bytes **diferentes** do que foi escrito, o evento é `UiEvent.SaveFailed`.
Se a própria leitura de volta falhar (provedor recusa ou stream quebra), a escrita
é considerada bem-sucedida: ela já aconteceu, e reportar falha ali seria pior do
que não confirmar.

Na resposta a `SaveFailed`, o app sugere "Save as" — a escrita pode ter
esgotado espaço mesmo (o arquivo pode estar truncado), e "Save as" é a única
forma de obter o conteúdo em um arquivo válido.

### Salvamento de documento em codificação desconhecida

Mensagem: `This file cannot be overwritten. Choose where to save the UTF-8 copy.`
(`msg_save_as_required`). O `save()` retorna `false`; o chamador abre o
seletor de criação de arquivo.

### Abrir arquivo em UnknownEncoding

Mensagem no abertura: `Unrecognised text encoding. The file was opened, but it can only be saved as a new UTF-8 copy.` (`msg_unknown_encoding`). O documento abre, pode ser editado, mas só pode ser salvo via "Save as".

## Fluxo de falha no save quando há alterações não salvas

Quando o usuário escolhe "Salvar" na proteção de alterações não salvas e a
escrita falha:

1. `actionAfterSave` é limpo (`UiEvent.SaveFailed` limpa).
2. Snackbar oferece "Save as".
3. Ao escolher "Save as", o seletor abre; o novo URI substitui o atual.

## Recents

- **Remoção manual** — no drawer, ícone ✕ por arquivo.
- **Pruning automático** — ao abrir o drawer, o app verifica se cada arquivo
  ainda é legível (`isReadable`) e remove os que não são. Um arquivo removido
  dos recentes pelo app **não** revoga a permissão de acesso concedida pelo
  sistema.

## Corrupção de dados de configuração

Se os dados do DataStore (tema, recentes) estiverem corrompidos:

- `ThemeRepository` e `RecentFilesRepository` capturam `IOException` e caem
  para o padrão (`emptyPreferences()` / lista vazia). O app continua
  funcionando, e um próximo write repara.

## Erro de permissão persistente

`takePersistableUriPermission` é chamado com `runCatching` — se o provedor
não suportar, o erro é ignorado. O app continua sem a permissão persistente;
a lista de recentes pode falhar ao reabrir um arquivo mais tarde, e o pruning
remove a entrada.