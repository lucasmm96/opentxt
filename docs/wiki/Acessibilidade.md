[[Português|Acessibilidade]] · [[English|en-Acessibilidade]] · [[Español|es-Acessibilidade]]

# Acessibilidade

## Estado atual

O app **não tem uma camada de acessibilidade própria**: o que existe é o que o
Jetpack Compose + Material 3 fornecem por padrão, mais algumas decisões pontuais
nas telas novas — rótulos de ícone, um papel de semântica em Ajustes e ícones
decorativos marcados como tal. Não há `semantics { }` customizado, `liveRegion`,
`stateDescription`, `heading()` nem testes automatizados de acessibilidade.

### O que funciona (via Compose/Material 3)

- **Touch targets** — botões `IconButton` têm tamanho mínimo acessível (48dp
  mínimo por especificação Material).
- **Contraste** — Material 3 garante contraste acessível em temas claro/escuro
  e dinâmicos.
- **Semântica** — Composables como `Text`, `IconButton`, `AlertDialog` têm
  semântica nativa para TalkBack/Leitores de tela.
- **Content descriptions** — todo `IconButton` que não tem texto ao lado tem
  `contentDescription`: "Back" (`action_back`), "Undo", "Redo", "Save",
  "Search", "More options", "Settings" (`settings_title`) e "Remove from list"
  (`recents_remove`). Ícones que acompanham texto já visível — os dos botões da
  tela inicial, os `leadingIcon` dos itens de menu, o ícone de cada página do
  tutorial — usam `contentDescription = null`, que é o correto: repetir o rótulo
  faria o TalkBack ler tudo duas vezes.
- **Rótulos de formulário** — os campos de busca e substituição usam `label`
  (rótulo persistente do Material), e não apenas o placeholder.
- **Papel de semântica em Ajustes** — as linhas de tema e de idioma usam
  `Modifier.selectable(role = Role.RadioButton)` com `RadioButton(onClick = null)`,
  de modo que o TalkBack anuncia papel, rótulo e estado selecionado num único nó.
- **Navegação por tecla** — foco padrão via Tab/Setas nos controles, e o editor
  responde a `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`, capturados em
  `onPreviewKeyEvent` antes de o campo de texto agir.
- **Skippable content** — nenhum conteúdo decorativo impede navegação.
- **RTL** — o manifest declara `supportsRtl="true"` e os ícones direcionais usam
  as variantes `AutoMirrored` (voltar, undo, redo, novo documento). Nenhum dos
  três idiomas embarcados é RTL, então isso não é exercitado hoje.

### Tela inicial (`ui/start/StartScreen.kt`)

- O botão de configurações é um `IconButton` com `contentDescription` de
  `settings_title`; os dois botões principais ("Novo documento", "Abrir
  arquivo") têm texto visível e ícone decorativo.
- É a raiz da pilha de navegação, então **não tem botão de voltar**: o voltar do
  sistema encerra a Activity (`BackHandler(enabled = stack.size > 1)` em
  `ui/OpentxtApp.kt`).
- Os recentes usam `RecentFileRow`, compartilhado com a gaveta do editor: a
  linha em si é `Modifier.clickable` **sem `role`**, e o botão de remover é um
  `IconButton` com `contentDescription`. Por ser clicável, ele forma nó próprio e
  não é absorvido pela linha — continua sendo um alvo separado.

### Configurações (`ui/settings/SettingsScreen.kt`)

- Botão de voltar rotulado (`action_back`).
- As linhas de tema e de idioma são o **único lugar do app com papel de
  semântica explícito** (ver acima).
- As três linhas de ação — Como usar, Política de privacidade, Novidades — são
  `ListItem` com `Modifier.clickable` e **sem `role`**: o TalkBack as anuncia
  como texto clicável, não como botão. É uma inconsistência em relação às linhas
  de rádio logo acima, que expõem papel.
- Trocar o idioma chama `Activity.recreate()`, que é o que aplica o locale. O
  efeito colateral é que **a posição de foco do TalkBack se perde**: quem navega
  por leitor de tela volta ao topo da tela depois da troca.

### Tutorial de primeira execução (`ui/tutorial/TutorialScreen.kt`)

- **Sem `TopAppBar`**: não há título nem botão de voltar visível. As saídas são
  "Pular", o botão final ("Começar") e o voltar do sistema
  (`BackHandler { onDone() }`), que marca o tutorial como visto igual às outras.
- As páginas são um `HorizontalPager`: o conteúdo é rolável, então dá para
  avançar por gesto, e o botão "Avançar" percorre a mesma sequência.
- **O indicador de páginas é o ponto fraco.** São `Box` com `background` e
  `size` e nada mais: não existe "página 2 de 7" nem sequer um nó para o TalkBack
  focar. A distinção entre ativo e inativo é cor (`primary` contra
  `outlineVariant`) **e** tamanho (10dp contra 8dp), então não depende só de cor
  — mas a diferença de tamanho é de 2dp.
- O ícone de cada página é decorativo (`contentDescription = null`), correto
  porque título e corpo vêm como texto.

### Novidades (`ui/changelog/ChangelogScreen.kt`)

- Botão de voltar rotulado.
- A marca da versão instalada é um `Text` (`changelog_current`), não só cor: não
  depende de cor para ser percebida.
- Os cards são `Surface` com textos; nada é clicável, então não há nada além do
  conteúdo a anunciar.

### Política de privacidade (`ui/privacy/PrivacyScreen.kt`)

- Botão de voltar rotulado.
- Os blocos são `Text` e `Surface` com texto; os itens de lista levam um "•  "
  literal no início do texto, não um ícone nem cor.
- O botão de abrir no navegador é um `TextButton` com rótulo, e a URL também
  aparece como texto.

### Editor (`ui/EditorScreen.kt`)

- Barra superior: Undo, Redo, Save, Search e More options, todos rotulados.
  Undo e redo ficam `enabled = false` quando não há histórico, e o Compose
  anuncia "desativado".
- **O seletor de tema do menu de overflow é pior que o de Ajustes.** O tema
  ativo é marcado apenas por um `Icon(Icons.Filled.Check, contentDescription = null)`;
  `DropdownMenuItem` não expõe estado de seleção e o ícone não contribui texto,
  então quem usa leitor de tela não descobre qual tema está ativo. Em Ajustes o
  mesmo estado é exposto corretamente como `Role.RadioButton` + `selected`.
- Os contadores (palavras, caracteres, linhas) são `Text` simples com
  `pluralStringResource`. Não têm `accessibilityLiveRegion` configurado, então
  podem não ser anunciados automaticamente pelo TalkBack ao mudar.
- O placeholder ("Start typing…") é um `Text` irmão do `BasicTextField` dentro do
  mesmo `Box`, sem `clearAndSetSemantics` nem `invisibleToUser`: ele expõe um nó
  de semântica próprio, ao lado do campo.
- O diálogo de alterações não salvas é um `AlertDialog` do Material 3, com
  semântica de diálogo modal nativa e botões rotulados ("Salvar", "Descartar",
  "Cancelar").
- O botão de fechar a gaveta de recentes usa a seta de voltar e o rótulo
  `action_back` ("Back"), embora a ação seja fechar a gaveta.

### O que **não** está implementado

- **Descrições detalhadas** de elementos complexos (ex.: editor de texto).
- **Live regions** para anúncio de alterações (contadores, snackbar).
- **`stateDescription`** para estados que hoje só existem visualmente — o
  indicador de páginas do tutorial e o tema ativo no menu do editor.
- **Ordering de foco** customizado.
- **Testes de acessibilidade** automatizados (Robolectric/Espresso com
  `AccessibilityNodeInfo`); não existe source set `androidTest`.

### Limitações conhecidas

- O editor (`BasicTextField`) é monoespaciado e sem formatação; não há suporte a
  texto rico ou anúncio de seleção/posição de cursor.
- A busca/substituição não anuncia o número de ocorrências encontradas — o texto
  existe na tela, mas não é `liveRegion`.
- O tutorial não expõe em que página o usuário está a quem usa leitor de tela.
- Trocar o idioma reinicia a Activity e, com ela, a posição de foco do TalkBack.
- Temas dinâmicos (Material You) podem afetar contraste se o papel de parede do
  usuário gerar uma paleta com baixo contraste (fora do controle do app).

## Verificação recomendada

Ao testar manualmente:

1. Ative **TalkBack** (Config. > Acessibilidade > TalkBack).
2. **Tela inicial**: os dois botões e o ícone de configurações; abrir um recente
   e remover um recente (o botão de remover é um alvo separado).
3. **Configurações**: percorra as linhas de tema e idioma e confira que cada uma
   é lida com papel de opção e estado selecionado; depois troque o idioma e
   observe onde o foco cai depois do reinício da Activity.
4. **Tutorial**: feche-o por "Pular", pelo botão final e pelo voltar. Verifique o
   que o TalkBack lê no indicador de páginas — hoje, nada.
5. **Editor**: barra superior, menu de overflow (em especial se dá para saber
   qual tema está ativo), busca/substituição e diálogo de alterações não salvas.
6. Digite no editor — o TalkBack deve anunciar caracteres digitados
   (comportamento padrão do `BasicTextField`).

> Não há testes automatizados de acessibilidade no projeto atual.
