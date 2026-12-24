[[Português|Documentos]] · [[English|en-Documentos]] · [[Español|es-Documentos]]

# Criação, Abertura, Edição e Salvamento de Documentos

## Conceito: o URI do documento é a fonte da verdade

Nenhum documento é copiado para dentro do app. O `Uri` do documento (obtido do
seletor do sistema) é a única fonte da verdade. Todas as operações de
leitura/escrita passam pelo `ContentResolver`:

- **Leitura:** `contentResolver.openInputStream(uri)`
- **Escrita:** `contentResolver.openOutputStream(uri, "wt")`

O modo `"wt"` faz truncamento: salvar um documento mais curto não deixa o
tail do conteúdo anterior.

## Abertura de um documento

1. O usuário escolhe **Abrir** — o botão "Abrir arquivo" da tela inicial, o item
   "Abrir" do menu do editor, um arquivo recente (na tela inicial ou na gaveta do
   editor) — ou recebe um arquivo de outra app.
2. `openDocument(uri)` é chamado.
3. O app pega a permissão persistente do URI (se disponível).
4. O app consulta os metadados do arquivo (`DISPLAY_NAME`, `SIZE`) via
   `ContentResolver.query`.
5. Se o tamanho reportado (quando disponível) excede o limite, aborta com uma
   mensagem de erro.
6. O documento é lido via `DocumentCodec.read(stream)`.
7. Se a leitura falhar, mostra "Could not open the file." e remove a entrada
   da lista de recentes (se aplicável).
8. O conteúdo decodido substitui o buffer do editor, `documentId` é
   incrementado (o que faz o buffer do editor ser substituído — ver
   [Arquitetura](Arquitetura)), e a entrada é registrada nos recentes
   (move para a frente, sem duplicar).

## Edição

- O texto do editor é um `TextFieldState` (Compose). Toda edição feita no
  campo (digitar, colar, desfazer, refazer, substituição) flui de volta para o
  ViewModel via `snapshotFlow`.
- `isDirty` é uma comparação: `text != savedText`. Voltar ao conteúdo salvo
  limpa o aviso de alterações não salvas.

## Salvamento

### Salvar (mesmo arquivo)

`viewModel.save()`:

- Se não há documento aberto (`currentUri == null`) → retorna `false`; o
  chamador abre o seletor de criação de arquivo.
- Se o documento foi aberto em uma codificação desconhecida → envia a mensagem
  "This file cannot be overwritten. Choose where to save the UTF-8 copy." e
  retorna `false`; o chamador abre o seletor.
- Caso contrário, escreve no URI do documento (mantendo a codificação de
  origem) e confirma que o conteúdo bateu.

### Salvar como (novo arquivo)

O seletor de criação de arquivo é aberto; o URI escolhido é passado para
`viewModel.saveAs(uri)`. O documento é **sempre** gravado em UTF-8
(mesmo que o original tivesse outra codificação). O novo URI passa a ser o
documento atual.

### Sobrescrita

Ao salvar, o arquivo de origem é **sobrescrito** (contém a nova versão). Não
existe histórico de versões.

## Fluxo de "Salvar" com documento sem URI

Ação "Salvar" quando não há URI → abre o seletor de criação de arquivo.

## Abertura de arquivos recebidos de outros apps

O app aceita intents `ACTION_VIEW` / `ACTION_EDIT` com `data scheme="content"`
e MIME `text/*`, além de alguns tipos genéricos (`application/json`,
`application/xml`, `application/javascript`). Esses arquivos são abertos
automaticamente no editor (com a mesma proteção de alterações não salvas).