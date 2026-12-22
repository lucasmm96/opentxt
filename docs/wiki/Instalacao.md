# Instalação e Primeiros Passos

## Instalação

- **Google Play** — disponível para Android 8.0+.
- **Instalação manual** — baixe o APK (debug ou release) e instale. Para
  instalar e testar em um emulador (incluindo `adb install -r`, `pm clear` e
  logcat), ver [Emulador Android para teste manual](Emulador).

## Primeiros passos

1. Abra o aplicativo. Você verá uma tela de editor em branco com o texto "Start typing…".
2. **Menu (☰)** no canto superior esquerdo abre o painel de arquivos recentes.
3. **Menu de três pontos (⋮)** no canto superior direito abre:
   - Novo
   - Abrir
   - Tema: Claro / Escuro / Seguir sistema
   - Política de privacidade
4. **Ícone de salvar (💾)** na barra superior salva o documento atual.
5. **Ícone de busca (🔍)** abre a busca e substituição.
6. **Ícones de desfazer (↶) / refazer (↷)** na barra superior.

## Salvar um documento pela primeira vez

Se você criou um novo documento (sem URI), ao tocar em **Salvar** o seletor de
criação de arquivo do Android será aberto. Escolha onde salvar e dê um nome.
O documento será salvo em UTF-8.

## Abrir um arquivo

Toque em **⋮ → Abrir**. O seletor do Android será aberto. Navegue até o arquivo
desejado e selecione. O arquivo será lido e exibido no editor.

> O app usa `ACTION_OPEN_DOCUMENT` (SAF), então funciona com armazenamento
> interno, cartão SD e provedores de nuvem (Google Drive, Dropbox, etc.) que
> implementem o Storage Access Framework.