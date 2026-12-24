[[Português|Interface]] · [[English|en-Interface]] · [[Español|es-Interface]]

# Interface e Navegação

## Visão geral

O app é organizado em seis telas. Não há biblioteca de navegação: `OpentxtApp`
mantém uma lista simples de telas, onde avançar acrescenta ao fim e voltar
remove o último item.

| Tela | Como se chega |
|---|---|
| **Início** | Tela inicial do app |
| **Editor** | "Novo documento", "Abrir arquivo", um arquivo recente, ou um arquivo enviado por outro app |
| **Configurações** | Ícone de engrenagem na barra superior do Início |
| **Como usar** (tutorial) | Primeira execução, ou Configurações ▸ Como usar |
| **Novidades** | Configurações ▸ Novidades |
| **Política de Privacidade** | Menu **⋮** do editor, ou Configurações ▸ Política de privacidade |

```
Início ──▶ Editor ──▶ Política de Privacidade
  │
  ├──▶ Configurações ──┬──▶ Como usar (tutorial)
  │                    ├──▶ Política de Privacidade
  │                    └──▶ Novidades
  │
  └──▶ Tutorial (somente na primeira execução)
```

A tela inicial é **Início**, exceto em dois casos, em que o app abre direto no
**Editor**: quando um arquivo foi enviado por outro app e quando há um documento
restaurado após o processo ter sido encerrado. Um arquivo enviado por outro app
enquanto outra tela está aberta empilha o Editor sobre ela.

O tutorial só é empilhado quando a pilha contém exatamente a tela Início — um
app aberto a partir de outro app não é interrompido por ele.

## Pilha de telas e o botão Voltar

A pilha é salva pelas chaves das telas, então sobrevive ao encerramento do
processo: a sessão volta na mesma tela em que estava.

| Tela | O que o Voltar faz |
|---|---|
| **Início** | Sai do app (a tela inicial não tem tratamento próprio de Voltar) |
| **Editor** | Fecha o documento — com o diálogo de alterações não salvas, se houver — e volta para a tela anterior. Se o Editor for a única tela (app aberto a partir de outro app), sai do app |
| **Configurações** | Volta para a tela anterior (o mesmo que a seta ← da barra) |
| **Política de Privacidade** | Volta para a tela anterior |
| **Novidades** | Volta para a tela anterior |
| **Como usar** | Encerra o tutorial e o marca como visto |

> Fechar o documento pelo Voltar não é o mesmo que apenas sair da tela: o Editor
> limpa o conteúdo antes de voltar, para que a tela inicial nunca apareça por
> baixo de um documento com alterações pendentes.

## Tela inicial

```
┌──────────────────────────────────────────┐
│ opentxt                              ⚙  │ ← barra superior
├──────────────────────────────────────────┤
│ ┌──────────────────────────────────────┐ │
│ │         Novo documento               │ │
│ └──────────────────────────────────────┘ │
│ ┌──────────────────────────────────────┐ │
│ │          Abrir arquivo               │ │
│ └──────────────────────────────────────┘ │
│                                          │
│ Arquivos recentes                        │
│   relatorio.txt                          │
│   há 5 minutos                       ✕   │
│   notas.md                               │
│   há 2 dias                          ✕   │
└──────────────────────────────────────────┘
```

| Elemento | Ação |
|---|---|
| **opentxt** | Nome do app, sem função |
| **⚙** | Abre as Configurações |
| **Novo documento** | Cria um documento em branco e abre o Editor |
| **Abrir arquivo** | Abre o seletor de arquivos do sistema, restrito a `text/*` |
| **Arquivos recentes** | Lista de até 10 arquivos; tocar em um deles o abre no Editor |
| **✕** | Remove o arquivo da lista de recentes (não apaga o arquivo) |

Quando a lista está vazia, o lugar dela mostra "Nenhum arquivo recente". A
lista é filtrada antes de aparecer: entradas cujo arquivo foi apagado, movido ou
cuja permissão expirou não são exibidas.

A tela inicial só é mostrada com o documento vazio, então nenhuma dessas ações
precisa do aviso de alterações não salvas.

## Editor

```
┌─────────────────────────────────────────────────┐
│ nome-do-arquivo.txt •       ↶  ↷  💾  🔍  ⋮     │ ← barra superior
├─────────────────────────────────────────────────┤
│                                                 │
│              ÁREA DE EDIÇÃO                     │ ← texto monoespaçado
│                                                 │
├─────────────────────────────────────────────────┤
│ 12 palavras   48 caracteres   3 linhas          │ ← barra de status
└─────────────────────────────────────────────────┘
```

A barra superior **não** tem ícone de menu lateral nem seta de voltar: o
documento é fechado pelo botão/gesto Voltar do sistema.

| Elemento | Ação |
|---|---|
| **Título** | Nome do arquivo, ou "Sem título" quando ainda não foi salvo. Um **•** ao final indica alterações não salvas |
| **↶** (desfazer) | Desfaz a última edição; fica desabilitado quando não há o que desfazer |
| **↷** (refazer) | Refaz a última edição desfeita; fica desabilitado quando não há o que refazer |
| **💾** (salvar) | Salva o documento atual. Sem arquivo ainda, abre o seletor do sistema para escolher onde criar |
| **🔍** (buscar) | Abre a folha de busca e substituição |
| **⋮** (mais) | Abre o único menu do editor |

O menu **⋮** contém, de cima para baixo:

| Item | Ação |
|---|---|
| **Arquivos recentes** | Abre a gaveta de recentes |
| **Novo** | Cria um documento em branco |
| **Abrir** | Abre o seletor de arquivos do sistema |
| **Claro** / **Escuro** / **Seguir sistema** | Escolhe o tema; um ✓ marca o tema ativo |
| **Política de privacidade** | Abre a política de privacidade dentro do app |

Quando o documento está vazio, a área de edição mostra o texto de apoio
"Comece a digitar…".

### Barra de status (inferior)

Mostra em tempo real:

- **Palavras** — contadas a cada tecla
- **Caracteres** — contagem total de caracteres
- **Linhas** — número de linhas (`\n`)

Os contadores usam pluralização (singular/plural) em todos os idiomas suportados.

## Busca e substituição

Abre como uma folha inferior (bottom sheet), sobre o editor:

| Elemento | Ação |
|---|---|
| **Buscar** | Texto a localizar |
| **Substituir por** | Texto que entra no lugar |
| **Diferenciar maiúsculas e minúsculas** | Quando desmarcado, a busca ignora a caixa |
| Contador | Mostra "Digite algo para buscar", "Nenhuma ocorrência" ou o número de ocorrências encontradas |
| **Substituir tudo** | Substitui todas as ocorrências de uma vez; fica desabilitado enquanto não há nenhuma |

A substituição entra no mesmo histórico de edição do texto digitado, então pode
ser desfeita com Desfazer ou `Ctrl+Z`.

## Gaveta de arquivos recentes

Aberta pelo menu **⋮** do editor. É uma gaveta lateral com uma seta ← e o título
"Arquivos recentes", a mesma lista de até 10 arquivos da tela inicial e o **✕**
para remover uma entrada. Quando não há nenhum arquivo, mostra "Nenhum arquivo
recente".

Como na tela inicial, a lista é filtrada ao ser aberta. Tocar em um arquivo
passa pelo mesmo aviso de alterações não salvas que qualquer outra forma de
abrir um documento.

## Diálogo de alterações não salvas

Aparece ao criar um documento, abrir outro arquivo, abrir um recente, receber um
arquivo de outro app ou fechar o documento enquanto há alterações pendentes.

| Botão | Ação |
|---|---|
| **Salvar** | Salva e só então executa a ação que estava esperando |
| **Cancelar** | Fecha o diálogo e não faz mais nada |
| **Descartar** | Descarta as alterações e executa a ação |

> Se o documento ainda não tem arquivo, "Salvar" abre o seletor do sistema para
> escolher onde criá-lo; a ação pendente só é retomada depois que a gravação
> termina. Se o usuário desistir do seletor, a ação pendente é descartada. Se a
> gravação falhar, aparece uma mensagem com a opção "Salvar como".

## Configurações

Aberta pelo ⚙ da tela inicial. Tem uma seta ← para voltar.

| Seção | Conteúdo |
|---|---|
| **Tema** | Claro, Escuro ou Seguir sistema |
| **Idioma** | Seguir sistema, Português (Brasil), Español ou English |
| **Como usar** | Abre o tutorial |
| **Política de privacidade** | Abre a política de privacidade dentro do app |
| **Novidades** | Abre as notas de versão |
| **Sobre** | Nome do app, "Versão X" (a versão instalada, lida do sistema) e o contato |

O idioma escolhido vale só para o app e é independente do idioma do aparelho.
Como o idioma é aplicado antes de a tela existir, trocar a escolha reconstrói a
Activity para que a mudança apareça. Os nomes dos idiomas são sempre escritos no
próprio idioma, para que quem escolheu o errado consiga reconhecer o caminho de
volta.

## Como usar (tutorial)

Sete páginas deslizáveis, uma por assunto: boas-vindas, criar e abrir, editar,
buscar e substituir, arquivos recentes, tema e idioma, e privacidade. Cada
página tem um ícone, um título e um texto.

Na parte de baixo há um indicador de páginas e um botão: **Próximo** até a
última página e **Começar** nela. O botão **Pular** aparece em todas as páginas
menos na última, onde "Começar" já encerra o tutorial.

O tutorial aparece uma única vez, na primeira execução. Chegar ao fim, pular ou
voltar pelo botão do sistema dão no mesmo: o tutorial é marcado como visto e não
volta a aparecer. Ele pode ser revisto a qualquer momento em Configurações ▸
Como usar.

## Novidades

Aberta em Configurações ▸ Novidades. Tem uma seta ← para voltar.

Cada versão publicada aparece em um cartão, da mais recente para a mais antiga,
com a lista de destaques daquela versão. A versão instalada no aparelho ganha a
etiqueta "Versão atual".

## Política de Privacidade

Aberta pelo menu **⋮** do editor ou em Configurações ▸ Política de privacidade.
Tem uma seta ← para voltar.

O texto é lido dos próprios recursos do app — portanto aparece no idioma
escolhido e não depende de rede. A tela traz, na ordem:

- os dados de identificação do documento (app, pacote, responsável, data de
  vigência);
- um resumo destacado, em forma de tópicos;
- as seções numeradas da política, com subtítulos, tópicos e um destaque;
- o botão "Abrir a versão oficial no navegador", com o endereço logo abaixo.

O endereço publicado é a versão canônica; a cópia dentro do app é um espelho
mantido à mão. A única ação da tela que sai do app é o toque explícito nesse
botão: o app em si não tem acesso à rede.

## Tema

O tema pode ser **Claro**, **Escuro** ou **Seguir o sistema**. A escolha é
persistida em DataStore e restaurada ao reabrir o app, e pode ser feita tanto no
menu **⋮** do editor quanto em Configurações.

A partir do Android 12, o app usa cores dinâmicas (Material You) que se adaptam
ao papel de parede do usuário. Em versões anteriores, usa a paleta própria do
app.

## Atalhos de teclado (teclado físico)

| Atalho | Ação |
|---|---|
| `Ctrl+Z` | Desfazer |
| `Ctrl+Shift+Z` | Refazer |
| `Ctrl+Y` | Refazer |

Os atalhos valem na área de edição e agem sobre o mesmo histórico dos botões
↶ e ↷. O histórico é limpo quando um documento é substituído por inteiro
(novo documento ou arquivo aberto), então `Ctrl+Z` não alcança o documento
anterior.
