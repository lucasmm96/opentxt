[[Português|Instalacao]] · [[English|en-Instalacao]] · [[Español|es-Instalacao]]

# Instalação e Primeiros Passos

## Instalação

- **Google Play** — ainda não publicado. O checklist em
  `docs/play-store/checklist.md` registra que nenhuma etapa do Play Console foi
  executada; o processo está em [Release](Release).
- **Instalação manual** — instale um APK gerado pelo build
  ([Build](Build)). Para instalar e testar em um emulador (incluindo
  `adb install -r`, `pm clear` e logcat), ver
  [Emulador Android para teste manual](Emulador).

Requisito: **Android 8.0 (API 26)** ou superior — é o `minSdk` do app.

## Primeiros passos

1. **Tutorial de primeiro uso.** Na primeira abertura o app mostra um tour de
   sete páginas — boas-vindas, criar e abrir, editar, buscar e substituir,
   arquivos recentes, tema e idioma, privacidade. Deslize ou use **Próximo** até
   **Começar**; **Pular** encerra o tour na hora. Ele aparece **uma única vez** e
   pode ser revisto depois em **Configurações → Como usar**.
2. **Tela inicial.** É a tela que abre o app:
   - **Novo documento** — abre o editor com o documento em branco.
   - **Abrir arquivo** — abre o seletor de arquivos do Android.
   - **Arquivos recentes** — os últimos arquivos abertos ou criados; toque para
     reabrir, ou no ícone de remover para tirar da lista. Na primeira vez a lista
     está vazia.
   - **Ícone de engrenagem** na barra superior abre as **Configurações**.
3. **Editor.** Um documento em branco mostra o texto "Comece a digitar…". A barra
   superior traz o nome do arquivo — **Sem título** enquanto não foi salvo, com um
   `•` ao lado quando há alterações não salvas — e as ações Desfazer, Refazer,
   Salvar, Buscar e **⋮** (mais opções). No rodapé, a contagem de palavras,
   caracteres e linhas.
4. **Menu ⋮** do editor:
   - Arquivos recentes (abre a gaveta lateral; a própria gaveta tem um botão de
     voltar)
   - Novo
   - Abrir
   - Tema: Claro / Escuro / Seguir sistema (a opção atual aparece marcada)
   - Política de privacidade
5. **Voltar** fecha o documento e retorna à tela inicial — se houver alterações
   não salvas, o app pergunta antes. Na tela inicial, voltar fecha o aplicativo.
   Quando o editor foi aberto por outro app (um arquivo recebido), voltar fecha o
   aplicativo direto, sem passar pela tela inicial.

> Se o app foi aberto a partir de outro aplicativo — "Abrir com" ou
> compartilhar um arquivo de texto —, ele vai direto ao editor e o tutorial de
> primeiro uso não interrompe. O tour aparece na próxima abertura normal.

## Salvar um documento pela primeira vez

Se você criou um novo documento (sem URI), ao tocar em **Salvar** o seletor de
criação de arquivo do Android será aberto. Escolha onde salvar e dê um nome.
O documento será salvo em UTF-8.

> Um arquivo aberto em codificação que o app não reconhece não pode ser
> sobrescrito: salvar avisa que é preciso escolher onde gravar a cópia em UTF-8.

## Abrir um arquivo

Na tela inicial, toque em **Abrir arquivo**; dentro do editor, em **⋮ → Abrir**.
O seletor do Android será aberto. Navegue até o arquivo desejado e selecione. O
arquivo será lido e exibido no editor.

> O app usa `ACTION_OPEN_DOCUMENT` (SAF), então funciona com armazenamento
> interno, cartão SD e provedores de nuvem (Google Drive, Dropbox, etc.) que
> implementem o Storage Access Framework.

## Configurações

Aberta pela engrenagem na tela inicial:

| Seção | Conteúdo |
|---|---|
| Tema | Claro / Escuro / Seguir sistema |
| Idioma | Seguir sistema / Português (Brasil) / Español / English |
| — | Como usar (tutorial), Política de privacidade, Novidades |
| Sobre | Nome do app, versão instalada e e-mail de contato |

> Trocar o idioma recria a Activity: o locale é aplicado em `attachBaseContext`,
> antes de qualquer tela existir, então a escolha vale para o app inteiro —
> inclusive para os textos da política de privacidade e das novidades. Os nomes
> dos idiomas aparecem sempre no próprio idioma, para que quem escolheu o errado
> consiga voltar.
