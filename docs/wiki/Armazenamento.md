# Armazenamento Local e Comportamento dos Provedores de Documentos

## Arquitetura de armazenamento

O OpenTxt **não armazena** documentos dentro do app. Todo o ciclo de vida de
um documento acontece fora do app:

```
[Arquivo no armazenamento do usuário]  ──[SAF Uri]──>  [OpenTxt]
                                          │            │
                                          │            │
                                  read(InputStream)   write(OutputStream)
```

### Leitura

1. App recebe URI via SAF (`content://...`).
2. `contentResolver.openInputStream(uri)` retorna um `InputStream`.
3. `DocumentCodec.read(stream)` decodifica os bytes em texto (com autodetect
   de BOM/encoding).
4. O `InputStream` e o `Decoder` são fechados (use { ... }).

### Escrita

1. App recebe URI (atual ou novo via "Save as").
2. `contentResolver.openOutputStream(uri, "wt")` retorna um `OutputStream` com
   modo **truncate** (`wt`).
3. `DocumentCodec.encode(text, encoding)` serializa o texto em bytes.
4. `DocumentWriter.write(bytes, openOutput, openInput)` escreve, flush, depois
   lê de volta e compara. Se confirmado, `savedText` é atualizado.
5. `outputStream.flush()`, `outputStream.close()` finaliza.

### `"wt"` mode é obrigatório

`openOutputStream(uri, "wt")` trunca o arquivo antes de escrever. Segundo o
código (`DocumentWriter`), `"w"` não é melhor: no Android,
`ParcelFileDescriptor.parseMode` mapeia tanto `"w"` quanto `"wt"` para
`MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`. O `"wt"` é usado por clareza
e para deixar explícita a intenção de truncar — sem truncar, salvar um
documento menor que o anterior deixaria o tail do conteúdo antigo no arquivo.

O que resta de mitigação é a confirmação por leitura de volta
(`DocumentWriter.write`), que detecta uma escrita truncada ou parcial.

### Provedores de documentos

O app funciona com:

- **Armazenamento interno do Android** (bundles de apps).
- **Cartão SD externo** (se disponível e com SAF).
- **Provedores de nuvem** (Google Drive, Dropbox, OneDrive, etc.) que implementem
  Storage Access Framework.
- **Provedores proprietários** de arquivos (.txt, .md, configurações, etc.).

O app **não funciona** com provedores que:
- Não suportem `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` (recents falham).
- Não reportem tamanho de arquivo (o app continua, mas pode tentar ler mais
  que o limite e falhar).
- Que rejeitem `MIMETYPE text/*` (mas aceitam outros tipos via intent genérico).

### Fluxo de confirmação de escrita

`DocumentWriter.write()` tem duas fases:

1. **Escrita** — escreve os bytes via `openOutput().write(bytes); flush()`.
2. **Confirmação** — lê com `openInput().readBytes().contentEquals(expected)`.

Resultados possíveis:

| Fase 1 | Fase 2 | Resultado |
|---|---|---|
| Sucesso | Sucesso | Salvo confirmado. |
| Sucesso | Falha leitura | `SaveFailed` evento + snackbar "Save as". |
| Falha escrita | N/A | `SaveFailed` evento. |

> Se a leitura de volta falhar (provedor recusar ou stream quebrado), o app
> ainda assim considera a escrita como acontecida — o conteúdo já foi gravado.
> Reportar falha seria pior para o usuário do que aceitar que a gravação
> ocorreu, mas o conteúdo pode ter sido truncado pelo provedor.

## Backup automático

Não configurado no manifesto:

```
android:allowBackup="false"
```

Isso impede que o Android inclua os dados do app (preferências, etc.) em
backups do Google Drive/PC quando o usuário troca de aparelho ou reinstala.

> As únicas informações guardadas são a preferência de tema e a lista de
> recentes (ambas removíveis). O conteúdo dos documentos **nunca** é copiado
> para dentro do app, então não há o que fazer backup.

## Transferência entre dispositivos

Não há suporte. Quando o usuário troca de aparelho:

1. Desinstalar o app remove todas as permissões e dados locais.
2. Reinstalar e abrir um arquivo novo via seletor.
3. A lista de recentes e preferência de tema **não são restauradas**.

## Dicas para desenvolvedores de provedores

- **Suporte a `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`** é essencial para que a
  lista de recentes funcione após reinicialização.
- **Consistência no `readBytes()`** após escrita: se o provedor suportar, a
  confirmação de escrita será bem-sucedida.
- **Não silencie `IOException`** ao tentar ler o arquivo de volta após gravação —
  isso mascara erros reais.