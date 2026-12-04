# Acessibilidade

## Estado atual

O app **não possui implementação explícita de acessibilidade** além do que o
Jetpack Compose + Material 3 fornece por padrão.

### O que funciona (via Compose/Material 3)

- **Touch targets** — botões `IconButton` têm tamanho mínimo acessível (48dp
  mínimo por especificação Material).
- **Contraste** — Material 3 garante contraste acessível em temas claro/escuro
  e dinâmicos.
- **Semântica** — Composables como `Text`, `IconButton`, `AlertDialog` têm
  semântica nativa para TalkBack/Leitores de tela.
- **Content descriptions** — ícones têm `contentDescription` (ex.: "Undo",
  "Redo", "Save", "Search", "More options", "Privacy policy", etc.).
- **Navegação por tecla** — foco padrão via Tab/Setas em botões da TopAppBar.
- **Skippable content** — nenhum conteúdo decorativo impede navegação.

### O que **não** está implementado

- **Descrições detalhadas** de elementos complexos (ex.: editor de texto).
- **Live regions** para anúncio de alterações (ex.: contadores, snackbar).
- **Rótulos de formulário** explícitos para busca/substituição (usa hint).
- **Ordering de foco** customizado.
- **Testes de acessibilidade** automatizados (Robolectric/Espresso com
  AccessibilityNodeInfo).

### Contadores na barra de status

Os contadores (palavras, caracteres, linhas) são `Text` simples com
`pluralStringResource`. Não têm `accessibilityLiveRegion` configurado, então
podem não ser anunciados automaticamente pelo TalkBack ao mudar.

### Diálogo de alterações não salvas

`AlertDialog` do Material 3 tem semântica de diálogo modal nativa. Botões têm
rótulos ("Save", "Discard", "Cancel").

### Limitações conhecidas

- O editor (`BasicTextField`) é monoespaciado e sem formatação; não há suporte
  a texto rico ou anúncio de seleção/posição de cursor.
- A busca/substituição não anuncia número de ocorrências encontradas.
- Temas dinâmicos (Material You) podem afetar contraste se o papel de parede
  do usuário gerar uma paleta com baixo contraste (fora do controle do app).

## Verificação recomendada

Ao testar manualmente:

1. Ative **TalkBack** (Config. > Acessibilidade > TalkBack).
2. Navegue por todos os elementos da tela.
3. Verifique se todos os botões/ícones são lidos corretamente.
4. Teste digitação no editor — o TalkBack deve anunciar caracteres digitados
   (comportamento padrão do `BasicTextField`).
5. Teste abrir o drawer de recentes, buscar, dialog de unsaved changes.

> Não há testes automatizados de acessibilidade no projeto atual.