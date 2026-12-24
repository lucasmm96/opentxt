[[Português|FluxosArquivos]] · [[English|en-FluxosArquivos]] · [[Español|es-FluxosArquivos]]

# Fluxos de Criação e Salvamento de Arquivos

## Visão geral dos fluxos

O OpenTxt usa o **Storage Access Framework (SAF)** exclusivamente. Não há
acesso direto ao sistema de arquivos, não há permissões `READ/WRITE_EXTERNAL_STORAGE`.

### Contratos SAF personalizados

O app usa `PersistableDocumentContracts` — reimplementação dos contratos
nativos `OpenDocument` / `CreateDocument` — que adiciona
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. Isso permite que a permissão de
acesso ao arquivo sobreviva à morte do processo, essencial para a lista de
arquivos recentes funcionar dias depois.

## Fluxo: Novo Documento

```mermaid
flowchart TD
    A[Usuário toca Novo] --> B{isDirty?}
    B -->|Sim| C[Dialog: Alterações não salvas]
    B -->|Não| D[newDocument()]
    C -->|Descartar| D
    C -->|Salvar| E[Salva via save()/saveAs()]
    E -->|Sucesso| D
    C -->|Cancelar| F[Cancelado]
    D --> G[Editor limpo, documentId++]
```

`newDocument()`:
- Limpa `savedText = ""`
- Atualiza estado: `text = ""`, `currentUri = null`, `displayName = null`,
  `isDirty = false`, `encoding = null`, `documentId++`
- Persiste o estado vazio

## Fluxo: Abrir Documento

```mermaid
flowchart TD
    A[Usuário toca Abrir ou escolhe recente] --> B[Seletor SAF abre]
    B --> C{URI retornado?}
    C -->|Não| D[Cancelado]
    C -->|Sim| E[takePersistableUriPermission]
    E --> F[queryMetadata: nome, tamanho]
    F --> G{tamanho > limite?}
    G -->|Sim| H[Erro: arquivo grande demais]
    G -->|Não| I[DocumentCodec.read(stream)]
    I --> J{Leitura ok?}
    J -->|Não| K[Erro + remove de recentes]
    J -->|Sim| L[codificação suportada?]
    L -->|Sim| M[Estado = Supported]
    L -->|Não| N[Estado = UnknownEncoding]
    M --> O[Atualiza estado + recentes]
    N --> O
```

Se a codificação não for suportada (UnknownEncoding), o arquivo abre para
leitura/edição, mas **não pode ser salvo no lugar** — "Save as" é obrigatório.

## Fluxo: Salvar (mesmo arquivo)

```mermaid
flowchart TD
    A[Usuário toca Salvar] --> B{currentUri?}
    B -->|Não| C[Abre CreateDocument → saveAs]
    B -->|Sim| D{canOverwriteInPlace?}
    D -->|Não| E[Mensagem: save as required → CreateDocument]
    D -->|Sim| F[writeDocument(uri, bytes)]
    F --> G{Escrita + leitura de volta ok?}
    G -->|Não| H[SaveFailed + snackbar com Save as]
    G -->|Sim| I[savedText = snapshot]
    I --> J[Atualiza isDirty comparando text vs snapshot]
    J --> K[DocumentSaved event]
```

> O modo `"wt"` no `openOutputStream` trunca antes de escrever.
> `DocumentWriter.write` lê o arquivo de volta e compara byte a byte para
> confirmar que a escrita foi bem-sucedida.

## Fluxo: Salvar como (novo arquivo)

```mermaid
flowchart TD
    A[Save as ou Save quando não há URI] --> B[CreateDocument picker]
    B --> C{URI retornado?}
    C -->|Não| D[Cancelado → actionAfterSave = null]
    C -->|Sim| E[takePersistablePermission]
    E --> F[writeDocument(uri, bytes em UTF-8)]
    F --> G{Sucesso?}
    G -->|Não| H[SaveFailed + snackbar Save as]
    G -->|Sim| I[Adota novo URI como atual]
    I --> J[Registra nos recentes]
    J --> K[DocumentSaved]
```

## Fluxo: Receber arquivo de outra app

- `MainActivity` é `singleTask`. Novos intents chegam via `onNewIntent`.
- O intent é convertido em `IncomingFile(uri, token)` — o `token` incrementa
  a cada entrega, então reenviar o mesmo arquivo conta como nova requisição e
  força releitura.
- O `EditorScreen` observa `incomingFile` e chama `request(OpenIncoming(uri))`,
  que passa pela proteção de alterações não salvas.

## Fluxo: Proteção de alterações não salvas

Quando `isDirty == true` e o usuário pede uma ação destrutiva (Novo, Abrir,
Sair, abrir recente, abrir arquivo recebido):

1. `blockedAction` recebe a ação pendente.
2. Dialog de alterações não salvas aparece.
3. **Salvar** → `actionAfterSave = blockedAction`, tenta `save()`; se falhar
   (sem URI ou encoding não suportado), abre `CreateDocument`; ao completar
   (`DocumentSaved`), executa `actionAfterSave`.
4. **Descartar** → executa a ação bloqueada imediatamente.
5. **Cancelar** → limpa `blockedAction`, nada acontece.