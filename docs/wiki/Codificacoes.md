[[Português|Codificacoes]] · [[English|en-Codificacoes]] · [[Español|es-Codificacoes]]

# Codificações de Texto e Regras de Identificação

## Codificações suportadas

O app identifica e manipula as seguintes codificações:

| Codificação | Charset | BOM | Como chega ao app | Como sai |
|---|---|---|---|---|
| **UTF-8** | StandardCharsets.UTF_8 | Opcional (0xEF 0xBB 0xBF) | Automaticamente detectado | Se já era UTF-8 mantém; se era outra codificação e o usuário escolhe "Save as", escreve em UTF-8 |
| **UTF-8 com BOM** | StandardCharsets.UTF_8 | Obrigatório (3 bytes) | Detectado via BOM | Mantém o BOM ao escrever |
| **UTF-16 LE** | StandardCharsets.UTF_16LE | Opcional (2 bytes: 0xFF 0xFE) | Detectado via BOM | Mantém o BOM ao escrever |
| **UTF-16 BE** | StandardCharsets.UTF_16BE | Opcional (2 bytes: 0xFE 0xFF) | Detectado via BOM | Mantém o BOM ao escrever |

## Como a detecção funciona

1. **Detecção de BOM** (`DocumentCodec.detectBom`): verifica os primeiros bytes
   do arquivo.
   - `0xEF 0xBB 0xBF` → UTF-8 BOM (3 bytes)
   - `0xFF 0xFE` → UTF-16 LE (2 bytes)
   - `0xFE 0xFF` → UTF-16 BE (2 bytes)

2. **Sem BOM** → O app tenta decodificar em UTF-8 estrito (`decodeStrict`):
   - Se der certo → UTF-8 (com ou sem BOM, dependendo do que tinha).
   - Se falhar → decodifica com o mapeamento Windows-1252 sobre ISO-8859-1
     (`decodeLegacy`) e o resultado é `DocumentRead.UnknownEncoding`.

3. `decodeLegacy` é total — mapeia todos os 256 valores de byte, sem produzir
   U+FFFD — então o caminho sem BOM sempre termina em `Supported` (UTF-8) ou em
   `UnknownEncoding`. Nunca há um terceiro caso.

## Arquivos legados (Windows-1252, ISO-8859-1)

- Quando o app encontra bytes que não formam uma sequência UTF-8 válida e não há BOM,
  ele usa um mapeamento manual de Windows-1252 sobre ISO-8859-1 (`WINDOWS_1252_HIGH`).
- Esse mapeamento cobre as posições `0x80`-`0x9F`, onde a ISO-8859-1 tem controles
  C1 e a Windows-1252 tem caracteres imprimíveis (centavo €, aspas curvas, hífens,
  arrobas etc.).
- Se o arquivo tem BOM, a codificação de origem é mantida.
- Se o arquivo **não** tem BOM e não é UTF-8, ele é aberto como
  `UnknownEncoding` — **"somente leitura"**.

## Salvando com codificação diferente

- **Salvar no lugar** (`save()`): só funciona quando a codificação é conhecida —
  isto é, `DocumentRead.Supported`, que é o que vira `EditorState.encoding`. Em
  `UnknownEncoding` o estado guarda `encoding = null`, então `save()` envia a
  mensagem "This file cannot be overwritten…" e retorna `false`, e o chamador
  abre o seletor de criação de arquivo.
- **Salvar como** (`saveAs()`): **sempre** grava o arquivo em UTF-8. O conteúdo
  decodido (mesmo que de uma codificação legacy) é convertido para UTF-8.

## Limitações de detecção

- Codificações "guessing" (adivinhação) de single-byte legacy (CP437, Latin-1 puro,
  etc.) não são suportadas — sem BOM, assume-se UTF-8 ou Windows-1252+ISO-8859-1.
- O Delphi / Kylix legacy (`CP437`, `CP850`) não tem suporte.
- Documentos que começam com bytes aleatórios (sem BOM) podem ser abertos como
  UnknownEncoding se a leitura UTF-8 estrita falhar.

## Detectando a codificação depois que o arquivo está aberto

- Não há um indicador visual dedicado de codificação na interface.
- Quando um arquivo é aberto em `UnknownEncoding`, o app exibe a mensagem
  "Unrecognised text encoding. The file was opened, but it can only be saved as
  a new UTF-8 copy." ao abrir, e "This file cannot be overwritten. Choose where
  to save the UTF-8 copy." ao tentar salvar.
- A codificação do documento atual vive no estado interno (`EditorState.encoding`),
  mas não é renderizada como um elemento de UI separado.