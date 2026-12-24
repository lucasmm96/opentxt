[[Português|LimitesEscrita]] · [[English|en-LimitesEscrita]] · [[Español|es-LimitesEscrita]]

# Limitações de Leitura e Escrita

## Leitura

### Confirmada pelo código

1. **Tamanho máximo de 5 MiB** — aplicado via `DocumentCodec.read(stream, limit)`.
   - Se o provedor reporta tamanho > 5 MiB, o arquivo é recusado antes da leitura.
   - Se o provedor não reporta tamanho, o limite é aplicado durante a leitura do stream.
   - Arquivos exatamente no limite são lidos; um byte a mais é recusado.

2. **Verificação de tamanho antes de ler** — `openDocument()` consulta
   `OpenableColumns.SIZE` no provedor antes de abrir o stream.

3. **Falha de leitura** — se `openInputStream(uri)` retornar `null` ou lançar
   exceção, `readDocument()` retorna `null`, o app mostra
   `error_open_failed` ("Could not open the file.") e remove a entrada dos
   recentes.

4. **Recentes persistem para arquivos ilegíveis por tamanho** — se `TooLarge`,
   a entrada **não** é removida dos recentes (o arquivo está intacto).

### Não confirmadas

- Nenhum limite de número de documentos abertos.
- Nenhuma especificação de taxa de erro do provedor.

## Escrita

### Confirmada pelo código

1. **Modo de escrita `"wt"`** — `openOutputStream(uri, "wt")` trunca o arquivo
   antes de escrever. Modo `"w"` não seria diferente no Android
   (`MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`).

2. **Verificação pós-escrita** — `DocumentWriter.write()` escreve e depois lê o
   arquivo de volta para comparar com o conteúdo esperado. Se não bater:
   - Provedor sem espaço → falha.
   - Provedor descarta tail → falha.
   - Provedor recusa leitura de volta → sucesso (a escrita pode ter dado certo).

3. **Falha sem backup** — se o app não consegue abrir o URI para escrita, a
   operação falha imediatamente. Não existe salvamento em arquivo temporário
   nem atomic replace via SAF.

4. **UTF-8 como fallback** — "Save as" grava sempre em UTF-8, independente da
   codificação original.

5. **Tentativa de persistência de grant** — `takePersistableUriPermission` é
   chamada no melhor esforço (`runCatching`). Se o provedor não suportar grants
   persistentes, lança exceção que é ignorada silenciosamente.

### Não confirmadas

- Nenhum limite de tamanho para escrita (escrita ilimitada pelo SAF).
- Nenhuma política de retentativa automática em falhas de rede/provedor.
- Nenhuma compressão de saída.

## Casos especiais

### Arquivo maior que o pode ser lido mas menor que 5 MiB

- Lido com sucesso (o limite é 5 MiB).

### Arquivo maior que 5 MiB

- Recusado na abertura.
- Não entra nos recentes? Não — não entra porque não abre.

### Arquivo com tamanho reportado incorreto

- O app não confia no tamanho reportado. Aplica o limite durante o `read()`.

### Arquivo que não permite leitura de volta após escrita

- `DocumentWriter.contentMatches` retorna `true` se `readBytes()` falhar ou
  retornar `null` (o write já aconteceu; reportar erro seria pior).
