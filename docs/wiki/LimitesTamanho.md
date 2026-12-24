[[Português|LimitesTamanho]] · [[English|en-LimitesTamanho]] · [[Español|es-LimitesTamanho]]

# Limites de Tamanho de Arquivo

## Limite de leitura: 5 MiB

```
const val MAX_DOCUMENT_BYTES = 5 * 1024 * 1024  // 5,242,880 bytes
```

### Onde é aplicado

1. **Em `openDocument`** — o app consulta o tamanho via `OpenableColumns.SIZE` antes
   de ler. Se o provedor reporta tamanho > 5 MiB, o arquivo é recusado
   imediatamente (sem tentar ler).
2. **Em `DocumentCodec.read`** — o limite é aplicado **durante a leitura do
   stream**, não apenas pelo tamanho reportado. Providers podem reportar tamanho
   errado ou nenhum tamanho. O codec lê em chunks de 64 KiB e para assim que
   o total acumulado excede o limite.

### Por que 5 MiB?

- O documento inteiro vira um `String` no buffer do editor, espelhado no
  ViewModel e copiado a cada tecla pela contagem de palavras/linhas.
- Pico de memória roda várias vezes o tamanho do arquivo.
- 5 MiB mantém o pico em ~40–60 MB, cabendo no heap de ~128 MB de devices de
  entrada, e ainda é muito acima de qualquer arquivo de texto normal.

### Comportamento ao exceder

- **Tamanho reportado pelo provider > 5 MiB** → mensagem:
  `The file is too large to open. The limit is 5 MB.`
- **Stream excede 5 MiB durante a leitura** → `DocumentRead.TooLarge` → mesma
  mensagem.
- A entrada **não** é removida da lista de recentes (o arquivo continua
  intacto no armazenamento).

## Limite de estado salvo: 100.000 caracteres

```
const val MAX_PERSISTED_CHARS = 100_000
```

### Onde se aplica

No `EditorViewModel.persist()`, que salva no `SavedStateHandle` (para sobreviver
a morte do processo):

- `text` e `savedText` só são persistidos se `length <= 100_000`.
- Se passar, salvam como string vazia (mantém URI, nome, dirty flag, encoding).

### Por que existe

`SavedStateHandle` usa `Bundle`, que tem limite ~1 MB na transação Binder.
UTF-16 (Java `String`) = 2 bytes/caractere → 100.000 chars ≈ 200 KB, dentro
do limite seguro.

### Consequência

- **Rotação de tela**: sem impacto — o estado fica na memória do processo.
- **Morte do processo** (Android mata o app em background): se o documento
  tem > 100.000 caracteres, o texto **não** é restaurado. O URI, nome e
  encoding são restaurados, mas o conteúdo volta vazio.
- **Solução planejada**: escrever a cópia de trabalho em um arquivo de cache
  (ainda não implementado).

## Limite de busca e substituição

Sem limite hard-coded — usa `StringBuilder` com capacidade inicial igual ao
tamanho do texto. Em documentos muito grandes, pode haver pressão de memória
durante o `replaceAll`.

## Resumo dos limites

| Limite | Valor | Onde |
|---|---|---|
| Tamanho do arquivo (leitura) | 5 MiB | `DocumentCodec.MAX_DOCUMENT_BYTES` |
| Caracteres persistidos | 100.000 | `EditorViewModel.MAX_PERSISTED_CHARS` |
| Recentes | 10 itens | `RecentFilesRepository.MAX_ENTRIES` |