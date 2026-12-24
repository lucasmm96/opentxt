# Ficha da loja (Store listing)

Onde: **Crescimento → Presença na loja → Ficha principal da loja**.
Limites da Google Play: nome até 30 caracteres, descrição curta até 80,
descrição completa até 4000.

O aplicativo suporta três idiomas (`values/`, `values-pt/`, `values-es/`), então
faz sentido preencher a ficha nos três. O idioma padrão da ficha é escolhido na
Play Console; o texto abaixo em português brasileiro é o candidato natural.

---

## Nome do aplicativo

```
OpenTxt
```

7 caracteres. O identificador interno do pacote continua
`io.github.lucasmm96.opentxt`, em minúsculas, e não aparece na ficha.

---

## Descrição curta

**Português (Brasil)** — 77 caracteres

```
Editor de texto offline: edite e salve arquivos sem conta e sem rastreamento.
```

**English (en-US)** — 77 caracteres

```
Offline text editor: open, edit and save text files. No account, no tracking.
```

**Español (es-ES)** — 72 caracteres

```
Editor de texto sin conexión: abre, edita y guarda archivos sin rastreo.
```

---

## Descrição completa

### Português (Brasil) — 3.493 caracteres

```
O OpenTxt é um editor de texto simples para Android. Ele abre, edita e salva arquivos de texto direto de onde eles estiverem, sem etapa de importação e sem criar uma biblioteca paralela dentro do aplicativo.

O aplicativo funciona sem conexão com a internet. Não é preciso criar conta e não há login. Ele exibe anúncios veiculados pelo Google AdMob — a única finalidade para a qual usa a rede.

COMO SEUS ARQUIVOS SÃO TRATADOS
Você escolhe o arquivo pelo seletor do próprio Android. O sistema concede acesso somente àquele arquivo, e o OpenTxt lê e grava nele. O conteúdo não é copiado para dentro do aplicativo: o arquivo continua exatamente onde estava, e ao salvar o conteúdo anterior daquele arquivo é substituído.

PRIVACIDADE
• O aplicativo não solicita nenhuma permissão perigosa de acesso a dados ou recursos do aparelho. Usa a internet apenas para pedir e exibir os anúncios do Google AdMob.
• Há anúncios, veiculados pelo Google AdMob. Fora isso, não há análise de uso, telemetria ou relatório de falhas.
• O conteúdo dos documentos é processado apenas no seu aparelho e não é enviado a servidores do desenvolvedor.
• Se você escolher salvar em um serviço de armazenamento externo, como uma pasta na nuvem, o arquivo é entregue ao provedor responsável por ele — como aconteceria em qualquer aplicativo do sistema. A escolha do provedor é sua, e vale a política de privacidade dele.
• O aplicativo guarda localmente apenas cinco informações: sua preferência de tema, sua escolha de idioma, se o tutorial de primeiro uso já foi exibido, se o aplicativo já foi aberto alguma vez e uma lista dos últimos dez arquivos abertos, com o nome de cada um.
• O aplicativo está fora do backup automático do Google e da transferência entre aparelhos.

RECURSOS DE EDIÇÃO
• Editor em tela cheia com fonte monoespaçada, para colunas alinhadas
• Desfazer e refazer, com atalhos de teclado: Ctrl+Z, Ctrl+Shift+Z e Ctrl+Y
• Localizar e substituir, com opção de diferenciar maiúsculas de minúsculas
• Contagem de palavras, caracteres e linhas atualizada enquanto você digita
• Lista dos últimos dez arquivos, para reabrir rapidamente o que você estava editando
• Tema claro, escuro ou seguindo o sistema
• Abre arquivos enviados por outros aplicativos, pelo menu "Abrir com"

TELA INICIAL E AJUSTES
• Tela inicial com atalhos para criar um documento, abrir um arquivo e reabrir os recentes
• Tela de configurações com tema, idioma, tutorial, histórico de versões e política de privacidade
• Seletor de idioma: português, inglês, espanhol ou o idioma do aparelho, independente da configuração do sistema
• Tutorial de primeiro uso, que pode ser revisto a qualquer momento em Configurações
• Histórico de versões e política de privacidade dentro do aplicativo, sem abrir o navegador
• Barra do editor mais enxuta, com um único menu, deixando mais espaço para o nome do arquivo

CUIDADO COM OS ARQUIVOS
• A codificação do arquivo é preservada ao salvar: arquivos em UTF-8 e em UTF-16 com marca de ordem de bytes são regravados na mesma codificação.
• Um arquivo em codificação não reconhecida abre normalmente, mas não é sobrescrito — você escolhe onde salvar uma cópia em UTF-8.
• Cada gravação é conferida relendo o arquivo, para que o aplicativo não informe um salvamento que não aconteceu.
• Arquivos acima de 5 MB são recusados com uma mensagem, em vez de travarem o aplicativo.

IDIOMAS
Português, inglês e espanhol, escolhidos dentro do aplicativo — inclusive a opção de seguir o idioma do aparelho.
```

### English (en-US) — 3.082 caracteres

```
OpenTxt is a simple text editor for Android. It opens, edits and saves text files right where they live — no import step, and no parallel library created inside the app.

The app works without an internet connection. There is no account to create and no login. It shows ads served by Google AdMob — the only purpose for which it uses the network.

HOW YOUR FILES ARE HANDLED
You pick the file through Android's own file picker. The system grants access to that one file, and OpenTxt reads and writes it. Nothing is copied into the app: the file stays exactly where it was, and saving replaces the previous contents of that file.

PRIVACY
• The app requests no dangerous permission to access data or device features. It uses the internet only to request and show Google AdMob ads.
• There are ads, served by Google AdMob. Beyond them, no usage analytics, no telemetry, no crash reporting.
• Document content is processed only on your device and is not sent to the developer's servers.
• If you choose to save to an external storage service, such as a cloud folder, the file is handed to the provider that owns it — as it would be by any system app. The choice of provider is yours, and the provider's privacy policy applies.
• The app stores five things locally: your theme preference, your language choice, whether the first-run tour has already been shown, whether the app has been opened before, and a list of the last ten files you opened, including each file name.
• The app is excluded from Google's automatic backup and from device-to-device transfer.

EDITING
• Full-screen editor in a monospaced font, so columns line up
• Undo and redo, with keyboard shortcuts: Ctrl+Z, Ctrl+Shift+Z and Ctrl+Y
• Find and replace, with an option to match case
• Word, character and line counts updated as you type
• A list of the last ten files, to get back quickly to what you were editing
• Light, dark or follow-system theme
• Opens files sent by other apps through "Open with"

START SCREEN AND SETTINGS
• A start screen with shortcuts to create a document, open a file and reopen recent files
• A settings screen for theme, language, the tour, release notes and the privacy policy
• Language picker: Portuguese, English, Spanish, or the device language, independent of the system setting
• A first-run tour you can revisit at any time from Settings
• Release notes and the privacy policy inside the app, without opening a browser
• A leaner editor bar with a single menu, leaving more room for the file name

LOOKING AFTER YOUR FILES
• The file's encoding is preserved when saving: UTF-8 and UTF-16 files with a byte order mark are written back in the same encoding.
• A file in an unrecognised encoding opens normally but is never overwritten — you choose where to save a UTF-8 copy.
• Every write is confirmed by reading the file back, so the app never reports a save that did not happen.
• Files above 5 MB are refused with a message instead of freezing the app.

LANGUAGES
Portuguese, English and Spanish, chosen inside the app — including the option to follow the device language.
```

### Español (es-ES) — 3.535 caracteres

```
OpenTxt es un editor de texto sencillo para Android. Abre, edita y guarda archivos de texto justo donde están, sin paso de importación y sin crear una biblioteca paralela dentro de la aplicación.

La aplicación funciona sin conexión a internet. No hay que crear cuenta y no hay inicio de sesión. Muestra anuncios servidos por Google AdMob, el único uso que hace de la red.

CÓMO SE TRATAN TUS ARCHIVOS
Eliges el archivo con el selector del propio Android. El sistema concede acceso solo a ese archivo, y OpenTxt lo lee y lo escribe. El contenido no se copia dentro de la aplicación: el archivo sigue exactamente donde estaba y, al guardar, se sustituye el contenido anterior de ese archivo.

PRIVACIDAD
• La aplicación no solicita ningún permiso peligroso de acceso a datos ni a recursos del dispositivo. Usa internet solo para solicitar y mostrar los anuncios de Google AdMob.
• Hay anuncios, servidos por Google AdMob. Fuera de ellos, no hay análisis de uso, telemetría ni informes de fallos.
• El contenido de los documentos se procesa solo en tu dispositivo y no se envía a servidores del desarrollador.
• Si eliges guardar en un servicio de almacenamiento externo, como una carpeta en la nube, el archivo se entrega al proveedor responsable de él, como ocurriría con cualquier aplicación del sistema. La elección del proveedor es tuya y se aplica la política de privacidad de ese proveedor.
• La aplicación guarda localmente cinco cosas: tu preferencia de tema, tu elección de idioma, si el tutorial de primer uso ya se mostró, si la app ya se ha abierto alguna vez y una lista de los últimos diez archivos abiertos, con el nombre de cada uno.
• La aplicación queda excluida de la copia de seguridad automática de Google y de la transferencia entre dispositivos.

EDICIÓN
• Editor a pantalla completa con fuente monoespaciada, para alinear columnas
• Deshacer y rehacer, con atajos de teclado: Ctrl+Z, Ctrl+Shift+Z y Ctrl+Y
• Buscar y reemplazar, con opción de distinguir mayúsculas y minúsculas
• Recuento de palabras, caracteres y líneas actualizado mientras escribes
• Lista de los últimos diez archivos, para volver rápido a lo que estabas editando
• Tema claro, oscuro o según el sistema
• Abre archivos enviados por otras aplicaciones desde "Abrir con"

PANTALLA INICIAL Y AJUSTES
• Pantalla inicial con atajos para crear un documento, abrir un archivo y reabrir los recientes
• Pantalla de ajustes con tema, idioma, tutorial, historial de versiones y política de privacidad
• Selector de idioma: portugués, inglés, español o el idioma del dispositivo, independiente de la configuración del sistema
• Tutorial de primer uso, que puedes volver a ver cuando quieras desde Ajustes
• Historial de versiones y política de privacidad dentro de la aplicación, sin abrir el navegador
• Barra del editor más compacta, con un único menú, dejando más espacio para el nombre del archivo

CUIDADO DE TUS ARCHIVOS
• La codificación del archivo se conserva al guardar: los archivos UTF-8 y UTF-16 con marca de orden de bytes se reescriben en la misma codificación.
• Un archivo con codificación no reconocida se abre con normalidad, pero nunca se sobrescribe: eliges dónde guardar una copia en UTF-8.
• Cada escritura se comprueba releyendo el archivo, para que la aplicación no informe de un guardado que no ocurrió.
• Los archivos de más de 5 MB se rechazan con un mensaje en lugar de bloquear la aplicación.

IDIOMAS
Portugués, inglés y español, elegidos dentro de la aplicación — incluida la opción de seguir el idioma del dispositivo.
```

---

## Categoria e tags

- **Categoria:** Produtividade. Alternativa defensável: Ferramentas. A Play
  permite uma categoria por aplicativo; "Produtividade" é a que melhor descreve
  um editor de documentos.
- **Tags:** a Play Console oferece uma lista fechada e sugere termos a partir da
  descrição. Não é possível definir tags livremente. Termos que a descrição já
  sustenta: editor de texto, txt, bloco de notas, offline, produtividade.

## Novidades da versão (What's new)

A Play exige este texto para cada versão enviada. A versão publicada é a 0.1.0,
então o próximo envio (0.3.0) leva de uma vez as novidades da 0.2.0 e da 0.3.0.

**Para a 0.3.0:**

```
- Anúncio em tela cheia ao abrir o app, fechável na hora e pulado na primeira abertura.
- Banner discreto no rodapé da maioria das telas.
- Política de privacidade atualizada, com o parceiro de anúncios e como cancelar a personalização.
```

**Para a 0.2.0** (caso a 0.3.0 vá em um envio separado):

```
- Tela inicial com atalhos para novo documento, abrir arquivo e recentes.
- Tela de configurações para tema, idioma, tutorial, novidades e política de privacidade.
- Seletor de idioma: português, espanhol e inglês, independente do aparelho.
- Tutorial de primeiro uso.
- Histórico de versões e política de privacidade dentro do app.
- Barra do editor mais enxuta, com mais espaço para o nome do arquivo.
- Botão de voltar na gaveta de arquivos recentes.
```

Os textos acima espelham o histórico embutido no aplicativo
(`values/changelog.xml`, `values-pt/changelog.xml`, `values-es/changelog.xml`).
As duas listas precisam descrever a mesma versão — nenhuma deve anunciar algo
que a outra não tenha.

A condensação foi necessária na 0.2.0: a Play limita este campo a 500
caracteres, e a lista embutida em português tinha 528. A da 0.3.0 tem 288, então
cabe inteira. Se o envio juntar as duas versões, os dois blocos acima vão
concatenados, ainda dentro do limite.

Para a primeira publicação (0.1.0), o texto sugerido era `Primeira versão.`

## Afirmações de privacidade — o que foi deliberadamente evitado

Estas formulações foram descartadas por não serem sustentadas pelo código:

| Não usar | Por quê | O que o texto diz |
|---|---|---|
| "Não usa nenhuma permissão" | O acesso a arquivos existe e passa pelo Storage Access Framework e por concessões de URI | "não solicita nenhuma permissão de acesso a dados ou recursos do aparelho" |
| "Nenhum dado é enviado a nenhum servidor" | Se o usuário escolher um provedor em nuvem, o conteúdo gravado chega a esse provedor | O texto separa a ausência de servidores próprios da entrega ao provedor escolhido pelo usuário |
| "Não guarda nenhuma informação" | Guarda cinco itens: preferência de tema, escolha de idioma, se o tutorial já foi exibido, se o aplicativo já foi aberto e até dez registros de arquivos recentes, com nome e data | A descrição informa exatamente esses cinco itens |
| "Sem anúncios" / "sem rastreamento de terceiros" | O aplicativo exibe anúncios do Google AdMob, que processa o identificador de publicidade | A descrição diz que há anúncios do Google AdMob e remete à política de privacidade |
| "100% seguro" / "criptografia" | O aplicativo não acrescenta criptografia própria | O texto não faz afirmação alguma sobre isso |
