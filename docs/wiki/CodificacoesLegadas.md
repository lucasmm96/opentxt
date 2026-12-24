[[Português|CodificacoesLegadas]] · [[English|en-CodificacoesLegadas]] · [[Español|es-CodificacoesLegadas]]

# Arquivos com Codificações Legadas

## O que são

Arquivos legados são arquivos de texto que **não** usam UTF-8, UTF-16 ou BOM.
Exemplos comuns:

- Windows-1252 (típico no Windows em idiomas ocidentais)
- ISO-8859-1 / Latin-1
- Outras codificações single-byte

## Como o OpenTxt os trata

### Leitura

1. O app tenta detectar BOM. Sem BOM, tenta UTF-8 estrito.
2. Se UTF-8 estrito falha, o app usa o mapeamento **Windows-1252 sobre ISO-8859-1**
   (implementado manualmente em `DocumentCodec.decodeLegacy`).
3. O resultado é um `DocumentRead.UnknownEncoding` — o texto é exibido, mas o
   arquivo é marcado como **não sobrescrevível no lugar**.

### Por que UnknownEncoding?

Sem um BOM, não há como saber com certeza qual era a codificação original.
Adivinhar errado corromperia o arquivo. O app opta por:
- Exibir o conteúdo legível (com o mapeamento Windows-1252 que cobre os casos
  reais de texto no Windows: €, aspas curvas, hífens, etc.)
- **Proibir** escrita no arquivo original
- Exigir "Save as" → grava em UTF-8

### Salvamento

- **Save** no arquivo original → **não permitido** para UnknownEncoding.
- **Save as** → grava em **UTF-8** (sempre).

O app avisa o usuário em ambos os casos:
- Ao abrir: "Unrecognised text encoding. The file was opened, but it can only be saved as a new UTF-8 copy."
- Ao tentar Save: "This file cannot be overwritten. Choose where to save the UTF-8 copy."

### O mapeamento Windows-1252 usado

| Byte | Windows-1252 | ISO-8859-1 (controle) | Resultado no app |
|---|---|---|---|
| 0x80 | € | C1 control | € |
| 0x81 | (indefinido) | C1 control | C1 control (mantido) |
| 0x82 | ‚ | C1 control | ‚ |
| 0x83 | ƒ | C1 control | ƒ |
| ... | ... | ... | ... |
| 0x91 | ‘ | C1 control | ‘ |
| 0x92 | ’ | C1 control | ’ |
| 0x93 | “ | C1 control | “ |
| 0x94 | ” | C1 control | ” |
| 0x95 | • | C1 control | • |
| 0x96 | – | C1 control | – |
| 0x97 | — | C1 control | — |
| 0x98 | ˜ | C1 control | ˜ |
| 0x99 | ™ | C1 control | ™ |
| 0x9A | š | C1 control | š |
| 0x9B | › | C1 control | › |
| 0x9C | œ | C1 control | œ |
| 0x9D | (indefinido) | C1 control | C1 control (mantido) |
| 0x9E | ž | C1 control | ž |
| 0x9F | Ÿ | C1 control | Ÿ |

As cinco posições que a Windows-1252 deixa indefinidas (`0x81`, `0x8D`, `0x8F`,
`0x90`, `0x9D`) mantêm seu caractere de controle ISO-8859-1 original — isso
preserva o byte para que "Save as" possa reproduzir o original sem perder dados.

### Exemplo prático

Arquivo Windows-1252: `café — “aspas” €` (bytes: `63 61 66 E9 20 97 20 93 61 73 70 61 73 94 20 80`)

1. App lê → decodifica como UnknownEncoding → texto mostrado: `café — “aspas” €`
2. Usuário edita e faz **Save as** → grava em UTF-8
3. O arquivo resultante agora é UTF-8 válido

### Limitações conhecidas

- Arquivos em codificações asiáticas (Shift-JIS, GBK, EUC-KR, Big5, etc.)
  sem BOM não são detectados corretamente — abrem como UnknownEncoding e
  mostram caracteres incorretos.
- Codificações EBCDIC não são suportadas.
- Não há como forçar uma codificação específica ao abrir (sem UI para isso).

## Boa prática

Se você trabalha com arquivos legados, use **Save as** para convertê-los
para UTF-8. Depois disso, o arquivo será UTF-8 e poderá ser salvo no lugar
normalmente.