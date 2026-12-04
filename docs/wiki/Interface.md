# Interface e Navegação

## Visão geral

A tela principal é composta por:

```
┌─────────────────────────────────────┐
│ ☰   título do documento    ↶ ↷ 💾 🔍 ⋮ │ ← TopAppBar
├─────────────────────────────────────┤
│                                     │
│         ÁREA DE EDIÇÃO              │ ← editor de texto (monospace)
│                                     │
├─────────────────────────────────────┤
│  X palavras   X caracteres   X linhas│ ← barra de status
└─────────────────────────────────────┘
```

## TopAppBar

| Elemento | Ação |
|---|---|
| **☰** (menu) | Abre o painel de arquivos recentes |
| **Título** | Nome do documento ou "Untitled" + "•" se houver alterações não salvas |
| **↶** (desfazer) | Desfaz a última edição |
| **↷** (refazer) | Refaz a última edição desfeita |
| **💾** (salvar) | Salva o documento atual |
| **🔍** (busca) | Abre a busca e substituição |
| **⋮** (mais) | Menu com: Novo, Abrir, Tema, Política de Privacidade |

## Barra de status (inferior)

Mostra em tempo real:

- **Palavras** — contadas a cada tecla
- **Caracteres** — contagem total de caracteres
- **Linhas** — número de linhas (`\n`)

Os contadores usam pluralização (singular/plural) em todos os idiomas suportados.

## Diálogos

- **Alterações não salvas** — aparece ao tentar sair, abrir outro arquivo ou
  criar novo documento enquanto há alterações pendentes. Opções: Salvar,
  Descartar, Cancelar.

## Tema

O tema pode ser **Claro**, **Escuro** ou **Seguir o sistema**. A escolha é
persistida em DataStore e restaurada ao reabrir o app.

A partir do Android 12, o app usa cores dinâmicas (Material You) que se
adaptam ao papel de parede do usuário.

## Atalhos de teclado (teclado físico)

| Atalho | Ação |
|---|---|
| `Ctrl+Z` | Desfazer |
| `Ctrl+Shift+Z` | Refazer |
| `Ctrl+Y` | Refazer |